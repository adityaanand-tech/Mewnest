package com.mewnest.pet.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mewnest.pet.PetApp
import com.mewnest.pet.R
import com.mewnest.pet.game.FoodType
import com.mewnest.pet.game.GameBalance
import com.mewnest.pet.game.PetIdlePose
import com.mewnest.pet.game.PetMood
import com.mewnest.pet.game.PetPosition
import com.mewnest.pet.game.PetState
import com.mewnest.pet.game.PetStats
import com.mewnest.pet.game.SafeRect
import com.mewnest.pet.ui.theme.CocoaOutline
import com.mewnest.pet.ui.theme.CoralCheek
import com.mewnest.pet.ui.theme.MewnestTheme
import com.mewnest.pet.ui.theme.PeachFur
import com.mewnest.pet.ui.theme.SunAccent
import com.mewnest.pet.work.Notifications
import com.mewnest.pet.work.PetOverlayService
import kotlinx.coroutines.isActive
import kotlin.math.hypot
import kotlin.math.roundToInt

private val StatHealthyGreen = Color(0xFF66BB6A)

private enum class ActiveScreen {
    PET,
    PETS,
    SETTINGS,
    PARTS_KIT
}

/**
 * Main pet screen hosting stat bars, day/night SVG background, interactive playfield,
 * bottom care [ActionBar], onboarding, settings, and lifecycle-aware 60 fps frame clock.
 */
@Composable
fun PetScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val app = context.applicationContext as PetApp
    val viewModel: PetViewModel = viewModel(factory = PetViewModel.factory(app.container))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var activeScreen by rememberSaveable { mutableStateOf(ActiveScreen.PET) }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        PetOverlayService.stop(context)
        viewModel.onAppForeground()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        val isRotating = context.findActivity()?.isChangingConfigurations == true
        viewModel.onAppBackground {
            if (!isRotating && viewModel.uiState.value.settings.overlayEnabled) {
                PetOverlayService.start(context)
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            var lastTickNanos = 0L
            while (isActive) {
                withFrameNanos { frameNanos ->
                    if (lastTickNanos == 0L) {
                        lastTickNanos = frameNanos
                        return@withFrameNanos
                    }
                    val elapsedNanos = frameNanos - lastTickNanos
                    if (elapsedNanos < GameBalance.MIN_FRAME_INTERVAL_NANOS) {
                        return@withFrameNanos
                    }
                    lastTickNanos = frameNanos
                    viewModel.onFrameTick(elapsedNanos / 1_000_000_000f)
                }
            }
        }
    }

    when (activeScreen) {
        ActiveScreen.PARTS_KIT -> {
            Column(modifier = modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = { activeScreen = ActiveScreen.SETTINGS },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Back to settings" }
                    ) {
                        Text(text = "Back to Settings")
                    }
                }
                PartsPreviewScreen(modifier = Modifier.weight(1f))
            }
        }

        ActiveScreen.PETS -> {
            PetSelectorScreen(
                activePreset = uiState.preset,
                onSelectPreset = { preset -> viewModel.onEvent(PetEvent.SelectPreset(preset)) },
                onBack = { activeScreen = ActiveScreen.PET },
                modifier = modifier
            )
        }

        ActiveScreen.SETTINGS -> {
            SettingsScreen(
                petName = uiState.petName,
                settings = uiState.settings,
                onSetSoundEnabled = { viewModel.onEvent(PetEvent.SetSoundEnabled(it)) },
                onSetNotificationsEnabled = { viewModel.onEvent(PetEvent.SetNotificationsEnabled(it)) },
                onSetQuietHours = { start, end -> viewModel.onEvent(PetEvent.SetQuietHours(start, end)) },
                onSetOverlayEnabled = { viewModel.onEvent(PetEvent.SetOverlayEnabled(it)) },
                onResetPet = { viewModel.onEvent(PetEvent.ResetPet) },
                onOpenPartsKit = { activeScreen = ActiveScreen.PARTS_KIT },
                onBack = { activeScreen = ActiveScreen.PET },
                modifier = modifier
            )
        }

        ActiveScreen.PET -> {
            PetScreenContent(
                uiState = uiState,
                onUpdateBounds = viewModel::onUpdateBounds,
                onEvent = viewModel::onEvent,
                onOpenPets = { activeScreen = ActiveScreen.PETS },
                onOpenSettings = { activeScreen = ActiveScreen.SETTINGS },
                modifier = modifier
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PetScreenContent(
    uiState: PetUiState,
    onUpdateBounds: (SafeRect) -> Unit,
    onEvent: (PetEvent) -> Unit,
    onOpenPets: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTool by remember { mutableStateOf(ActiveTool.NONE) }
    var selectedFood by remember { mutableStateOf(FoodType.KIBBLE) }
    var draggingFood by remember { mutableStateOf<Pair<FoodType, Offset>?>(null) }
    var playfieldRootOffset by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PetCanvas(
                            mood = uiState.mood,
                            pose = PetIdlePose(),
                            preset = uiState.preset,
                            modifier = Modifier.size(34.dp)
                        )
                        Column {
                            Text(
                                text = uiState.petName.ifBlank { stringResource(id = R.string.app_name) },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = uiState.preset.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f)
                            )
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = onOpenPets,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Choose cat or dog preset" }
                    ) {
                        Text(text = "Pets", fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Open settings" }
                    ) {
                        Text(text = "Settings", fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBarsCard(stats = uiState.stats)

                PlayfieldArea(
                    uiState = uiState,
                    activeTool = activeTool,
                    selectedFood = selectedFood,
                    onUpdateBounds = onUpdateBounds,
                    onEvent = onEvent,
                    onPlayfieldPositioned = { playfieldRootOffset = it },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                )

                val stateName = uiState.frameState?.let { stateLabel(it.state) } ?: "Loading"
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = "$stateName · ${uiState.mood.label}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }

                ActionBar(
                    activeTool = activeTool,
                    selectedFood = selectedFood,
                    isSleeping = uiState.isSleeping,
                    onSelectTool = { activeTool = it },
                    onSelectFood = { selectedFood = it },
                    onFoodDragStart = { food, rootPos ->
                        selectedFood = food
                        draggingFood = food to rootPos
                    },
                    onFoodDragMove = { rootPos ->
                        draggingFood = draggingFood?.first?.let { it to rootPos }
                    },
                    onFoodDragEnd = { food, rootPos ->
                        val local = rootPos - playfieldRootOffset
                        val xDp = with(density) { local.x.toDp().value }
                        val yDp = with(density) { local.y.toDp().value }
                        onEvent(PetEvent.Feed(food = food, targetX = xDp, targetY = yDp))
                        draggingFood = null
                        activeTool = ActiveTool.NONE
                    },
                    onFoodDragCancel = {
                        draggingFood = null
                    },
                    onToggleSleep = {
                        onEvent(PetEvent.ToggleSleep)
                    }
                )
            }

            draggingFood?.let { (food, rootPos) ->
                Surface(
                    color = SunAccent,
                    shape = RoundedCornerShape(16.dp),
                    shadowElevation = 6.dp,
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (rootPos.x - 40.dp.toPx()).roundToInt(),
                            y = (rootPos.y - 90.dp.toPx()).roundToInt()
                        )
                    }
                ) {
                    Text(
                        text = food.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CocoaOutline,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            if (uiState.showOnboarding) {
                OnboardingOverlay(
                    initialName = uiState.petName,
                    initialPreset = uiState.preset,
                    onComplete = { name, preset ->
                        onEvent(PetEvent.CompleteOnboarding(name, preset))
                    }
                )
            }

            NotificationPermissionPrompt(
                pending = uiState.pendingNotificationPrompt,
                petName = uiState.petName,
                onHandled = { onEvent(PetEvent.NotificationPermissionHandled) }
            )
        }
    }
}

@Composable
private fun NotificationPermissionPrompt(
    pending: Boolean,
    petName: String,
    onHandled: () -> Unit
) {
    if (!pending) return

    val context = LocalContext.current
    val needsRuntimePrompt = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        !Notifications.hasNotificationPermission(context)

    LaunchedEffect(pending, needsRuntimePrompt) {
        if (pending && !needsRuntimePrompt) {
            onHandled()
        }
    }

    if (!needsRuntimePrompt) return

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onHandled()
    }

    AlertDialog(
        onDismissRequest = onHandled,
        title = { Text(text = "Care reminders for $petName") },
        text = {
            Text(
                text = "Allow notifications so $petName can gently remind you when hungry or lonely? We send at most one reminder every 4 hours and stay quiet at night."
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onHandled()
                    }
                },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = "Allow care reminder notifications" }
            ) {
                Text(text = "Allow")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onHandled,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = "Decline care reminder notifications" }
            ) {
                Text(text = "Not now")
            }
        }
    )
}

@Composable
private fun PlayfieldArea(
    uiState: PetUiState,
    activeTool: ActiveTool,
    selectedFood: FoodType,
    onUpdateBounds: (SafeRect) -> Unit,
    onEvent: (PetEvent) -> Unit,
    onPlayfieldPositioned: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    var spongeOffsetPx by remember { mutableStateOf<Offset?>(null) }
    var scrubAccumulatedDp by remember { mutableFloatStateOf(0f) }
    var ballDragOffsetPx by remember { mutableStateOf<Offset?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .onGloballyPositioned { coords ->
                onPlayfieldPositioned(coords.positionInRoot())
            }
            .pointerInput(activeTool, selectedFood, uiState.frameState?.position) {
                if (activeTool == ActiveTool.NONE || activeTool == ActiveTool.FEED) {
                    detectTapGestures { tapPx ->
                        val tapXDp = with(density) { tapPx.x.toDp().value }
                        val tapYDp = with(density) { tapPx.y.toDp().value }
                        if (activeTool == ActiveTool.FEED) {
                            onEvent(PetEvent.Feed(selectedFood, tapXDp, tapYDp))
                        } else {
                            val petPos = uiState.frameState?.position
                            if (petPos != null && isNearPet(tapXDp, tapYDp, petPos)) {
                                onEvent(PetEvent.PetTapped)
                            }
                        }
                    }
                }
            }
            .pointerInput(activeTool, uiState.frameState?.position) {
                if (activeTool == ActiveTool.CLEAN) {
                    detectDragGestures(
                        onDragStart = { startPx ->
                            spongeOffsetPx = startPx
                            scrubAccumulatedDp = 0f
                        },
                        onDrag = { change, dragPx ->
                            change.consume()
                            val next = (spongeOffsetPx ?: change.position) + dragPx
                            spongeOffsetPx = next

                            val petPos = uiState.frameState?.position
                            if (petPos != null) {
                                val nextXDp = with(density) { next.x.toDp().value }
                                val nextYDp = with(density) { next.y.toDp().value }
                                if (isNearPet(nextXDp, nextYDp, petPos)) {
                                    scrubAccumulatedDp += with(density) {
                                        hypot(dragPx.x, dragPx.y).toDp().value
                                    }
                                    if (scrubAccumulatedDp >= GameBalance.CLEAN_SCRUB_THRESHOLD_DP) {
                                        scrubAccumulatedDp = 0f
                                        onEvent(PetEvent.CleanPet)
                                    }
                                }
                            }
                        },
                        onDragEnd = {
                            spongeOffsetPx = null
                            scrubAccumulatedDp = 0f
                        },
                        onDragCancel = {
                            spongeOffsetPx = null
                            scrubAccumulatedDp = 0f
                        }
                    )
                }
            }
            .pointerInput(activeTool) {
                if (activeTool == ActiveTool.BALL) {
                    val tracker = VelocityTracker()
                    detectDragGestures(
                        onDragStart = { startPx ->
                            tracker.resetTracking()
                            ballDragOffsetPx = startPx
                        },
                        onDrag = { change, dragPx ->
                            change.consume()
                            tracker.addPosition(change.uptimeMillis, change.position)
                            ballDragOffsetPx = (ballDragOffsetPx ?: change.position) + dragPx
                        },
                        onDragEnd = {
                            val releasePx = ballDragOffsetPx
                            if (releasePx != null) {
                                val velocity = tracker.calculateVelocity()
                                val startXDp = with(density) { releasePx.x.toDp().value }
                                val startYDp = with(density) { releasePx.y.toDp().value }
                                val vxDp = with(density) { velocity.x.toDp().value }
                                val vyDp = with(density) { velocity.y.toDp().value }
                                onEvent(PetEvent.FlickBall(startXDp, startYDp, vxDp, vyDp))
                            }
                            ballDragOffsetPx = null
                        },
                        onDragCancel = {
                            ballDragOffsetPx = null
                        }
                    )
                }
            }
    ) {
        val petSizeDp = remember(maxWidth, maxHeight) {
            minOf(
                GameBalance.PET_BASE_SIZE_DP,
                maxHeight.value * 0.52f,
                maxWidth.value * 0.42f
            ).coerceAtLeast(64f)
        }
        val safeRect = remember(maxWidth, maxHeight, petSizeDp) {
            computeSafeRect(maxWidth.value, maxHeight.value, petSizeDp)
        }

        LaunchedEffect(safeRect) {
            onUpdateBounds(safeRect)
        }

        BackgroundCanvas(
            isNight = uiState.isNight,
            modifier = Modifier.fillMaxSize()
        )

        val isSleeping = uiState.isSleeping
        val droppedFood = uiState.droppedFood
        val activeBall = uiState.activeBallPosition
        val itemOutlineStroke = remember(density) {
            Stroke(width = with(density) { 2.5.dp.toPx() })
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            droppedFood?.let { dropped ->
                val fx = dropped.position.x.dp.toPx()
                val fy = dropped.position.y.dp.toPx()
                drawFoodDot(center = Offset(fx, fy), food = dropped.food, stroke = itemOutlineStroke)
            }

            if (activeTool == ActiveTool.BALL && activeBall == null) {
                val readyCenter = ballDragOffsetPx ?: Offset(size.width * 0.5f, size.height * 0.85f)
                drawBall(center = readyCenter, radiusPx = 16.dp.toPx(), stroke = itemOutlineStroke)
            }

            activeBall?.let { ballPos ->
                drawBall(
                    center = Offset(ballPos.x.dp.toPx(), ballPos.y.dp.toPx()),
                    radiusPx = 14.dp.toPx(),
                    stroke = itemOutlineStroke
                )
            }

            if (activeTool == ActiveTool.CLEAN) {
                val spongeCenter = spongeOffsetPx ?: Offset(size.width * 0.5f, size.height * 0.85f)
                drawSponge(center = spongeCenter, stroke = itemOutlineStroke)
            }

            if (isSleeping) {
                drawRect(color = Color.Black.copy(alpha = 0.2f))
            }
        }

        val frame = uiState.frameState
        if (frame != null) {
            val baseSizeDp = petSizeDp.dp
            PetCanvas(
                mood = frame.visualMood,
                pose = frame.idlePose,
                preset = uiState.preset,
                facingLeft = frame.facingLeft,
                isStepping = frame.isStepping,
                state = frame.state,
                modifier = Modifier
                    .offset {
                        val baseSizePx = baseSizeDp.toPx()
                        val xPx = frame.position.x.dp.toPx() - baseSizePx * 0.5f
                        val yPx = (frame.position.y + frame.walkBobOffsetY).dp.toPx() - baseSizePx * 0.87f
                        IntOffset(xPx.roundToInt(), yPx.roundToInt())
                    }
                    .size(baseSizeDp)
                    .graphicsLayer {
                        transformOrigin = TransformOrigin(0.5f, 0.87f)
                        scaleX = frame.depthScale
                        scaleY = frame.depthScale
                    }
                    .semantics { contentDescription = "Your pet ${uiState.petName}" }
            )
        }

        val toolHint = when (activeTool) {
            ActiveTool.BALL -> "Flick the ball to throw!"
            ActiveTool.CLEAN -> "Scrub the sponge over your pet!"
            else -> null
        }
        if (toolHint != null) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = toolHint,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}

private fun isNearPet(tapXDp: Float, tapYDp: Float, petPos: PetPosition): Boolean {
    val dx = tapXDp - petPos.x
    val dy = tapYDp - (petPos.y - GameBalance.PET_BASE_SIZE_DP * 0.35f)
    return hypot(dx, dy) <= 68f
}

private fun DrawScope.drawFoodDot(center: Offset, food: FoodType, stroke: Stroke) {
    val fill = when (food) {
        FoodType.TREAT -> SunAccent
        FoodType.KIBBLE -> PeachFur
        FoodType.FISH -> CoralCheek
    }
    val r = 10.dp.toPx()
    drawCircle(color = fill, radius = r, center = center)
    drawCircle(color = CocoaOutline, radius = r, center = center, style = stroke)
}

private fun DrawScope.drawBall(center: Offset, radiusPx: Float, stroke: Stroke) {
    drawCircle(color = CoralCheek, radius = radiusPx, center = center)
    drawCircle(color = SunAccent, radius = radiusPx * 0.45f, center = center)
    drawCircle(color = CocoaOutline, radius = radiusPx, center = center, style = stroke)
}

private fun DrawScope.drawSponge(center: Offset, stroke: Stroke) {
    val width = 44.dp.toPx()
    val height = 28.dp.toPx()
    val topLeft = Offset(center.x - width * 0.5f, center.y - height * 0.5f)
    val radius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
    drawRoundRect(color = SunAccent, topLeft = topLeft, size = Size(width, height), cornerRadius = radius)
    drawRoundRect(color = CocoaOutline, topLeft = topLeft, size = Size(width, height), cornerRadius = radius, style = stroke)
}

@Composable
private fun StatBarsCard(
    stats: PetStats,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBarItem(
                    icon = CareIconType.HUNGER,
                    label = "Hunger",
                    value = stats.hunger,
                    modifier = Modifier.weight(1f)
                )
                StatBarItem(
                    icon = CareIconType.HAPPINESS,
                    label = "Happiness",
                    value = stats.happiness,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBarItem(
                    icon = CareIconType.ENERGY,
                    label = "Energy",
                    value = stats.energy,
                    modifier = Modifier.weight(1f)
                )
                StatBarItem(
                    icon = CareIconType.CLEANLINESS,
                    label = "Cleanliness",
                    value = stats.cleanliness,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatBarItem(
    icon: CareIconType,
    label: String,
    value: Float,
    modifier: Modifier = Modifier
) {
    val clamped = value.coerceIn(0f, GameBalance.STAT_MAX)
    val barColor = when {
        clamped < GameBalance.LOW_STAT_THRESHOLD -> CoralCheek
        clamped < 55f -> SunAccent
        else -> StatHealthyGreen
    }

    Column(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "$label ${clamped.roundToInt()} percent"
        },
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                CareVectorIcon(
                    type = icon,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "${clamped.roundToInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
            )
        }
        LinearProgressIndicator(
            progress = { clamped / GameBalance.STAT_MAX },
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .clip(RoundedCornerShape(5.dp)),
            color = barColor,
            trackColor = MaterialTheme.colorScheme.background,
            strokeCap = StrokeCap.Round
        )
    }
}

private fun computeSafeRect(
    widthDp: Float,
    heightDp: Float,
    petSizeDp: Float = GameBalance.PET_BASE_SIZE_DP
): SafeRect {
    val marginX = maxOf(petSizeDp * 0.55f, minOf(GameBalance.ROAM_MARGIN_HORIZONTAL_DP, widthDp * 0.35f))
    val left = marginX.coerceAtMost(widthDp * 0.5f)
    val right = (widthDp - marginX).coerceAtLeast(left)
    val minHeadClearance = (petSizeDp * 0.88f).coerceAtMost(heightDp * 0.85f)
    val top = maxOf(heightDp * GameBalance.ROAM_BAND_TOP_FRACTION, minHeadClearance).coerceAtLeast(0f)
    val bottom = (heightDp * GameBalance.ROAM_BAND_BOTTOM_FRACTION)
        .coerceAtMost((heightDp - 8f).coerceAtLeast(top))
        .coerceAtLeast(top)
    return SafeRect(left = left, top = top, right = right, bottom = bottom)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun stateLabel(state: PetState): String = when (state) {
    is PetState.Idle -> "Idle"
    is PetState.Walking -> "Walking"
    is PetState.Eating -> "Eating"
    is PetState.Playing -> "Playing"
    PetState.Sleeping -> "Sleeping"
    is PetState.BeingPetted -> "Being Petted"
    is PetState.BeingCleaned -> "Being Cleaned"
}

@Preview(showBackground = true)
@Composable
private fun PetScreenPreview() {
    MewnestTheme {
        PetScreenContent(
            uiState = PetUiState(isLoading = false),
            onUpdateBounds = {},
            onEvent = {},
            onOpenPets = {},
            onOpenSettings = {}
        )
    }
}
