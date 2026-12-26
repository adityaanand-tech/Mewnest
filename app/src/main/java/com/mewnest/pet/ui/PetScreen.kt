package com.mewnest.pet.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.mewnest.pet.game.PetBond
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
    SETTINGS
}

/**
 * Full-bleed edge-to-edge pet playground hosting floating sky HUD pills, day/night SVG diorama,
 * tactile care [ActionBar], onboarding, settings, and lifecycle-aware 60 fps frame clock.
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
                onRenamePet = { viewModel.onEvent(PetEvent.RenamePet(it)) },
                onResetPet = { viewModel.onEvent(PetEvent.ResetPet) },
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
    var showBondPanel by rememberSaveable { mutableStateOf(false) }
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed edge-to-edge garden diorama
        BackgroundCanvas(
            isNight = uiState.isNight,
            modifier = Modifier.fillMaxSize()
        )

        if (uiState.isSleeping) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CozyTopHeader(
                uiState = uiState,
                onToggleBondPanel = { showBondPanel = !showBondPanel },
                onOpenPets = onOpenPets,
                onOpenSettings = onOpenSettings
            )

            FloatingStatHud(
                stats = uiState.stats,
                onClick = { showBondPanel = !showBondPanel }
            )

            AnimatedVisibility(visible = showBondPanel) {
                BondProgressCard(
                    petName = uiState.petName,
                    bondLevel = uiState.bondLevel,
                    bondPoints = uiState.bondPoints,
                    bondProgress = uiState.bondProgress
                )
            }

            PlayfieldArea(
                uiState = uiState,
                activeTool = activeTool,
                selectedFood = selectedFood,
                onUpdateBounds = onUpdateBounds,
                onEvent = onEvent,
                onClearTool = { activeTool = ActiveTool.NONE },
                onPlayfieldPositioned = { playfieldRootOffset = it },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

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
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.5.dp, CocoaOutline.copy(alpha = 0.3f)),
                modifier = Modifier.offset {
                    IntOffset(
                        x = (rootPos.x - 42.dp.toPx()).roundToInt(),
                        y = (rootPos.y - 96.dp.toPx()).roundToInt()
                    )
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    FoodVectorIcon(
                        food = food,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = food.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CocoaOutline
                    )
                }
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

@Composable
private fun CozyTopHeader(
    uiState: PetUiState,
    onToggleBondPanel: () -> Unit,
    onOpenPets: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val moodLine = deduplicatedMoodLabel(uiState.frameState?.state, uiState.mood)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            modifier = Modifier
                .weight(1f, fill = false)
                .clickable(onClick = onToggleBondPanel)
                .semantics { contentDescription = "Toggle friendship level details" }
        ) {
            Row(
                modifier = Modifier.padding(start = 8.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PetCanvas(
                    mood = uiState.mood,
                    pose = PetIdlePose(),
                    preset = uiState.preset,
                    modifier = Modifier.size(34.dp)
                )
                Column(modifier = Modifier.weight(1f, fill = false)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = uiState.petName.ifBlank { stringResource(id = R.string.app_name) },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            color = SunAccent.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Lv.${uiState.bondLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CocoaOutline,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${uiState.preset.displayName} · $moodLine",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onOpenPets,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Choose cat or dog preset" }
                    ) {
                        Text(
                            text = stringResource(id = R.string.nav_pets),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Open settings" }
                    ) {
                        Text(
                            text = stringResource(id = R.string.nav_settings),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingStatHud(
    stats: PetStats,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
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

@Composable
private fun BondProgressCard(
    petName: String,
    bondLevel: Int,
    bondPoints: Int,
    bondProgress: Float
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 3.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Friendship with $petName · Lv.$bondLevel",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${bondPoints % PetBond.POINTS_PER_LEVEL}/${PetBond.POINTS_PER_LEVEL} care XP",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                )
            }
            LinearProgressIndicator(
                progress = { bondProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PeachFur,
                trackColor = MaterialTheme.colorScheme.background,
                strokeCap = StrokeCap.Round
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
    onClearTool: () -> Unit,
    onPlayfieldPositioned: (Offset) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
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
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            onEvent(PetEvent.Feed(selectedFood, tapXDp, tapYDp))
                            onClearTool()
                        } else {
                            val petPos = uiState.frameState?.position
                            if (petPos != null && isNearPet(tapXDp, tapYDp, petPos)) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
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
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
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
        val widthDp = maxWidth.value
        val heightDp = maxHeight.value
        val petSizeDp = remember(widthDp, heightDp) {
            minOf(
                GameBalance.PET_BASE_SIZE_DP,
                heightDp * 0.50f,
                widthDp * 0.42f
            ).coerceAtLeast(64f)
        }
        val safeRect = remember(widthDp, heightDp, petSizeDp) {
            computeSafeRect(widthDp, heightDp, petSizeDp)
        }

        LaunchedEffect(safeRect) {
            onUpdateBounds(safeRect)
        }

        val droppedFood = uiState.droppedFood
        val activeBall = uiState.activeBallPosition

        Canvas(modifier = Modifier.fillMaxSize()) {
            droppedFood?.let { dropped ->
                val fx = dropped.position.x.dp.toPx()
                val fy = dropped.position.y.dp.toPx()
                drawFoodIllustration(
                    center = Offset(fx, fy),
                    sizePx = 38.dp.toPx(),
                    food = dropped.food,
                    withShadow = true
                )
            }

            if (activeTool == ActiveTool.BALL && activeBall == null) {
                val readyCenter = ballDragOffsetPx ?: Offset(size.width * 0.5f, size.height * 0.85f)
                drawKawaiiBall(center = readyCenter, radiusPx = 18.dp.toPx(), withShadow = true)
            }

            activeBall?.let { ballPos ->
                drawKawaiiBall(
                    center = Offset(ballPos.x.dp.toPx(), ballPos.y.dp.toPx()),
                    radiusPx = 16.dp.toPx(),
                    withShadow = true
                )
            }

            if (activeTool == ActiveTool.CLEAN) {
                val spongeCenter = spongeOffsetPx ?: Offset(size.width * 0.5f, size.height * 0.85f)
                drawKawaiiSponge(
                    center = spongeCenter,
                    widthPx = 52.dp.toPx(),
                    heightPx = 36.dp.toPx(),
                    withShadow = true
                )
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

            val bubble = uiState.petBubble
            if (bubble != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, CocoaOutline.copy(alpha = 0.14f)),
                    modifier = Modifier.offset {
                        val baseSizePx = baseSizeDp.toPx() * frame.depthScale
                        val maxX = (maxWidth.toPx() - 160.dp.toPx()).coerceAtLeast(8f)
                        val xPx = (frame.position.x.dp.toPx() - 70.dp.toPx()).coerceIn(8f, maxX)
                        val yPx = ((frame.position.y + frame.walkBobOffsetY).dp.toPx() - baseSizePx - 28.dp.toPx())
                            .coerceAtLeast(8f)
                        IntOffset(xPx.roundToInt(), yPx.roundToInt())
                    }
                ) {
                    Text(
                        text = bubble,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CocoaOutline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        if (activeTool == ActiveTool.BALL || activeTool == ActiveTool.CLEAN) {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (activeTool == ActiveTool.BALL) {
                            "Flick ball to throw"
                        } else {
                            "Scrub sponge on pet"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FilledTonalButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (activeTool == ActiveTool.BALL) {
                                onEvent(
                                    PetEvent.FlickBall(
                                        startX = widthDp * 0.5f,
                                        startY = heightDp * 0.78f,
                                        velocityX = 240f,
                                        velocityY = -360f
                                    )
                                )
                            } else {
                                onEvent(PetEvent.CleanPet)
                            }
                        },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Text(
                            text = if (activeTool == ActiveTool.BALL) "Toss Ball" else "Quick Wash",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private fun isNearPet(tapXDp: Float, tapYDp: Float, petPos: PetPosition): Boolean {
    val dx = tapXDp - petPos.x
    val dy = tapYDp - (petPos.y - GameBalance.PET_BASE_SIZE_DP * 0.35f)
    return hypot(dx, dy) <= 68f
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
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CareVectorIcon(
                type = icon,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${clamped.roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        LinearProgressIndicator(
            progress = { clamped / GameBalance.STAT_MAX },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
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
    val top = maxOf(heightDp * 0.36f, minHeadClearance).coerceAtLeast(0f)
    val bottom = (heightDp * 0.84f)
        .coerceAtMost((heightDp - 8f).coerceAtLeast(top))
        .coerceAtLeast(top)
    return SafeRect(left = left, top = top, right = right, bottom = bottom)
}

private fun deduplicatedMoodLabel(state: PetState?, mood: PetMood): String = when (state) {
    is PetState.Eating -> "Eating"
    is PetState.Playing -> "Playing ball"
    is PetState.BeingPetted -> "Happy"
    is PetState.BeingCleaned -> "Fresh & clean"
    PetState.Sleeping -> "Napping"
    else -> mood.label
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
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
