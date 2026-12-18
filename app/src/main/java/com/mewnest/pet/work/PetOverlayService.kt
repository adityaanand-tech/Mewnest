package com.mewnest.pet.work

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.annotation.Keep
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.mewnest.pet.AppContainer
import com.mewnest.pet.PetApp
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.art.PetPreset
import com.mewnest.pet.data.PetEntity
import com.mewnest.pet.game.PetAction
import com.mewnest.pet.game.PetBehavior
import com.mewnest.pet.game.PetFrameState
import com.mewnest.pet.game.PetMood
import com.mewnest.pet.game.PetPosition
import com.mewnest.pet.game.PetSound
import com.mewnest.pet.game.PetStats
import com.mewnest.pet.game.SafeRect
import com.mewnest.pet.ui.PetCanvas
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Clock
import kotlin.math.roundToInt

/**
 * Foreground service that renders the floating roaming pet overlay over other apps
 * while Mewnest is in the background.
 */
@Keep
class PetOverlayService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val ioSaveScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private lateinit var windowManager: WindowManager
    private lateinit var windowLayoutParams: WindowManager.LayoutParams
    private var overlayView: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null
    private var behavior: PetBehavior? = null
    private var currentSafeRect: SafeRect = SafeRect(0f, 48f, 240f, 480f)
    private var currentDensity: Float = 1f

    private var currentFrame by mutableStateOf<PetFrameState?>(null)
    private var currentPreset by mutableStateOf(PetCatalog.byId(PetEntity.DEFAULT_SKIN_ID))
    private var currentPetEntity: PetEntity? = null
    private var currentStats: PetStats = PetStats()
    private var isSleeping: Boolean = false
    private var lastPetTapMillis: Long = 0L
    private var isDragging: Boolean = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WindowManager::class.java)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            persistSnapshotOnBackground()
            stopSelf()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        startOverlayForeground(currentPetEntity?.name ?: PetEntity.DEFAULT_PET_NAME)
        if (overlayView == null) {
            attachOverlay()
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val (density, safeRect) = computeScreenSafeRect()
        currentDensity = density
        currentSafeRect = safeRect
        behavior?.updateBounds(safeRect)

        if (::windowLayoutParams.isInitialized) {
            windowLayoutParams.x = windowLayoutParams.x
                .coerceIn(0, (safeRect.right * density).roundToInt())
            windowLayoutParams.y = windowLayoutParams.y
                .coerceIn((safeRect.top * density).roundToInt(), (safeRect.bottom * density).roundToInt())
            safeUpdateOverlayLayout()
        }
    }

    override fun onDestroy() {
        persistSnapshotOnBackground()
        super.onDestroy()
        serviceScope.cancel()
        detachOverlay()
    }

    private fun computeScreenSafeRect(): Pair<Float, SafeRect> {
        val metrics = resources.displayMetrics
        val density = metrics.density.coerceAtLeast(1f)
        val screenWidthDp = metrics.widthPixels / density
        val screenHeightDp = metrics.heightPixels / density

        val maxX = (screenWidthDp - OVERLAY_PET_SIZE_DP).coerceAtLeast(0f)
        val minY = 48f.coerceAtMost(screenHeightDp * 0.35f)
        val maxY = (screenHeightDp - OVERLAY_PET_SIZE_DP - 32f).coerceAtLeast(minY)
        return density to SafeRect(left = 0f, top = minY, right = maxX, bottom = maxY)
    }

    private fun startOverlayForeground(petName: String) {
        val stopIntent = Intent(this, PetOverlayService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            2,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = Notifications.buildOverlayNotification(
            context = this,
            petName = petName,
            stopPendingIntent = stopPendingIntent
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                Notifications.OVERLAY_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(Notifications.OVERLAY_NOTIFICATION_ID, notification)
        }
    }

    private fun attachOverlay() {
        val container = resolveContainer()
        val (density, safeRect) = computeScreenSafeRect()
        currentDensity = density
        currentSafeRect = safeRect

        val petBehavior = PetBehavior(
            initialBounds = safeRect,
            initialPosition = PetPosition(safeRect.right * 0.5f, safeRect.bottom)
        )
        behavior = petBehavior
        val initialFrame = petBehavior.update(0f, PetMood.HAPPY)
        currentFrame = initialFrame

        windowLayoutParams = WindowManager.LayoutParams(
            (OVERLAY_PET_SIZE_DP * density).roundToInt(),
            (OVERLAY_PET_SIZE_DP * density).roundToInt(),
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (initialFrame.position.x * density).roundToInt()
            y = (initialFrame.position.y * density).roundToInt()
        }

        val owner = OverlayLifecycleOwner().also {
            it.onCreate()
            it.onResume()
        }
        lifecycleOwner = owner

        val composeView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                val frame = currentFrame
                if (frame != null) {
                    PetCanvas(
                        mood = frame.visualMood,
                        pose = frame.idlePose,
                        preset = currentPreset,
                        facingLeft = frame.facingLeft,
                        isStepping = frame.isStepping,
                        state = frame.state,
                        modifier = Modifier
                            .size(OVERLAY_PET_SIZE_DP.dp)
                            .pointerInput(Unit) {
                                detectTapGestures {
                                    isSleeping = false
                                    val result = PetAction.apply(
                                        stats = currentStats,
                                        nowMillis = container.clock.millis(),
                                        lastPetMillis = lastPetTapMillis
                                    )
                                    currentStats = result.stats
                                    lastPetTapMillis = result.lastPetMillis
                                    petBehavior.startBeingPetted()
                                    container.soundManager.play(PetSound.PURR)
                                    persistSnapshotOnBackground()
                                }
                            }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val bounds = currentSafeRect
                                        val d = currentDensity
                                        val nextX = (windowLayoutParams.x + dragAmount.x)
                                            .coerceIn(0f, bounds.right * d)
                                        val nextY = (windowLayoutParams.y + dragAmount.y)
                                            .coerceIn(bounds.top * d, bounds.bottom * d)
                                        windowLayoutParams.x = nextX.roundToInt()
                                        windowLayoutParams.y = nextY.roundToInt()
                                        petBehavior.setPosition(nextX / d, nextY / d)
                                        safeUpdateOverlayLayout()
                                    },
                                    onDragEnd = { isDragging = false },
                                    onDragCancel = { isDragging = false }
                                )
                            }
                    )
                }
            }
        }
        overlayView = composeView
        try {
            windowManager.addView(composeView, windowLayoutParams)
        } catch (_: RuntimeException) {
            detachOverlay()
            stopSelf()
            return
        }

        serviceScope.launch {
            val loaded = container.petRepository.loadOrCreatePet()
            val settings = container.petRepository.getOrCreateSettings()
            currentPetEntity = loaded
            currentPreset = PetCatalog.byId(loaded.skinId)
            currentStats = loaded.toStats()
            isSleeping = loaded.isSleeping
            container.soundManager.isMuted = !settings.soundOn
            if (isSleeping) {
                petBehavior.startSleeping()
            } else {
                petBehavior.wakeUp()
            }
            startOverlayForeground(loaded.name)

            var lastStepMillis = container.clock.millis()
            var lastSaveMillis = lastStepMillis
            while (isActive) {
                delay(OVERLAY_FRAME_DELAY_MS)
                if (!Settings.canDrawOverlays(this@PetOverlayService)) {
                    persistSnapshotOnBackground()
                    detachOverlay()
                    stopSelf()
                    break
                }
                val now = container.clock.millis()
                val elapsedMillis = now - lastStepMillis
                lastStepMillis = now

                if (elapsedMillis > 0L) {
                    currentStats = currentStats.applyDecay(elapsedMillis, isSleeping)
                }
                val dt = (elapsedMillis / 1000f).coerceIn(0f, 0.05f)
                val mood = currentStats.mood(isSleeping = isSleeping)
                val frame = petBehavior.update(dt, mood)
                currentFrame = frame

                if (!isDragging) {
                    val d = currentDensity
                    val targetXPx = (frame.position.x * d).roundToInt()
                    val targetYPx = ((frame.position.y + frame.walkBobOffsetY) * d).roundToInt()
                    if (targetXPx != windowLayoutParams.x || targetYPx != windowLayoutParams.y) {
                        windowLayoutParams.x = targetXPx
                        windowLayoutParams.y = targetYPx
                        safeUpdateOverlayLayout()
                    }
                }

                if (now - lastSaveMillis >= 10_000L) {
                    lastSaveMillis = now
                    persistSnapshotOnBackground()
                }
            }
        }
    }

    private fun safeUpdateOverlayLayout() {
        val view = overlayView ?: return
        if (!view.isAttachedToWindow) return
        try {
            windowManager.updateViewLayout(view, windowLayoutParams)
        } catch (_: RuntimeException) {
            // View detached concurrently during teardown
        }
    }

    private fun resolveContainer(): AppContainer =
        (applicationContext as? PetApp)?.container
            ?: AppContainer(applicationContext, Clock.systemDefaultZone())

    private fun persistSnapshotOnBackground() {
        val entity = currentPetEntity ?: return
        val statsSnapshot = currentStats
        val sleepingSnapshot = isSleeping
        val container = resolveContainer()
        ioSaveScope.launch(NonCancellable) {
            currentPetEntity = container.petRepository.savePet(
                current = entity,
                stats = statsSnapshot,
                isSleeping = sleepingSnapshot
            )
        }
    }

    private fun detachOverlay() {
        overlayView?.let { view ->
            if (view.isAttachedToWindow) {
                try {
                    windowManager.removeViewImmediate(view)
                } catch (_: RuntimeException) {
                    // Already removed
                }
            }
        }
        overlayView = null
        lifecycleOwner?.onDestroy()
        lifecycleOwner = null
    }

    private class OverlayLifecycleOwner :
        LifecycleOwner,
        ViewModelStoreOwner,
        SavedStateRegistryOwner {

        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateController = SavedStateRegistryController.create(this)
        override val viewModelStore = ViewModelStore()

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val savedStateRegistry: SavedStateRegistry
            get() = savedStateController.savedStateRegistry

        fun onCreate() {
            savedStateController.performRestore(null)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }

        fun onResume() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun onDestroy() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            viewModelStore.clear()
        }
    }

    companion object {
        private const val ACTION_STOP = "com.mewnest.pet.action.STOP_OVERLAY"
        private const val OVERLAY_PET_SIZE_DP = 104f
        private const val OVERLAY_FRAME_DELAY_MS = 33L

        fun start(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, PetOverlayService::class.java)
            try {
                context.startForegroundService(intent)
            } catch (_: RuntimeException) {
                // Background start restrictions on certain OEMs/Android versions
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, PetOverlayService::class.java))
        }
    }
}
