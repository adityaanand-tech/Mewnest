package com.mewnest.pet.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mewnest.pet.R
import com.mewnest.pet.game.FoodType

enum class ActiveTool {
    NONE,
    FEED,
    BALL,
    CLEAN
}

/**
 * Floating rounded pill dock with spring physics and soft haptic feedback for care tools.
 */
@Composable
fun ActionBar(
    activeTool: ActiveTool,
    selectedFood: FoodType,
    isSleeping: Boolean,
    onSelectTool: (ActiveTool) -> Unit,
    onSelectFood: (FoodType) -> Unit,
    onFoodDragStart: (FoodType, Offset) -> Unit,
    onFoodDragMove: (Offset) -> Unit,
    onFoodDragEnd: (FoodType, Offset) -> Unit,
    onFoodDragCancel: () -> Unit,
    onToggleSleep: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (activeTool == ActiveTool.FEED) {
            FoodTray(
                selectedFood = selectedFood,
                onSelectFood = onSelectFood,
                onFoodDragStart = onFoodDragStart,
                onFoodDragMove = onFoodDragMove,
                onFoodDragEnd = onFoodDragEnd,
                onFoodDragCancel = onFoodDragCancel
            )
        }

        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shape = RoundedCornerShape(28.dp),
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActionButton(
                    icon = CareIconType.FEED,
                    label = stringResource(id = R.string.action_feed),
                    description = "Feed pet",
                    selected = activeTool == ActiveTool.FEED,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTool(if (activeTool == ActiveTool.FEED) ActiveTool.NONE else ActiveTool.FEED)
                    },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = CareIconType.BALL,
                    label = stringResource(id = R.string.action_ball),
                    description = "Play ball with pet",
                    selected = activeTool == ActiveTool.BALL,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTool(if (activeTool == ActiveTool.BALL) ActiveTool.NONE else ActiveTool.BALL)
                    },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = CareIconType.CLEAN,
                    label = stringResource(id = R.string.action_clean),
                    description = "Clean pet with sponge",
                    selected = activeTool == ActiveTool.CLEAN,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectTool(if (activeTool == ActiveTool.CLEAN) ActiveTool.NONE else ActiveTool.CLEAN)
                    },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = if (isSleeping) CareIconType.WAKE else CareIconType.SLEEP,
                    label = if (isSleeping) stringResource(id = R.string.action_wake) else stringResource(id = R.string.action_sleep),
                    description = if (isSleeping) "Wake pet up" else "Put pet to sleep",
                    selected = isSleeping,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSelectTool(ActiveTool.NONE)
                        onToggleSleep()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FoodTray(
    selectedFood: FoodType,
    onSelectFood: (FoodType) -> Unit,
    onFoodDragStart: (FoodType, Offset) -> Unit,
    onFoodDragMove: (Offset) -> Unit,
    onFoodDragEnd: (FoodType, Offset) -> Unit,
    onFoodDragCancel: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.feed_tray_hint),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FoodType.entries.forEach { food ->
                    FoodChip(
                        food = food,
                        selected = food == selectedFood,
                        onSelect = { onSelectFood(food) },
                        onDragStart = { rootPos -> onFoodDragStart(food, rootPos) },
                        onDragMove = onFoodDragMove,
                        onDragEnd = { rootPos -> onFoodDragEnd(food, rootPos) },
                        onDragCancel = onFoodDragCancel,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun FoodChip(
    food: FoodType,
    selected: Boolean,
    onSelect: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var lastRootPosition by remember { mutableStateOf(Offset.Zero) }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "FoodChipScale"
    )

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onSelect()
        },
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)
        } else {
            MaterialTheme.colorScheme.background
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
        ),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 48.dp)
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInRoot()
            }
            .pointerInput(food) {
                detectDragGestures(
                    onDragStart = { localOffset ->
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val startRoot = rootOrigin + localOffset
                        lastRootPosition = startRoot
                        onDragStart(startRoot)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        lastRootPosition += dragAmount
                        onDragMove(lastRootPosition)
                    },
                    onDragEnd = {
                        onDragEnd(lastRootPosition)
                    },
                    onDragCancel = onDragCancel
                )
            }
            .semantics { contentDescription = "Feed ${food.label}" }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            FoodVectorIcon(
                food = food,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = food.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "+${food.hungerGain.toInt()} hunger",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f)
            )
        }
    }
}

@Composable
private fun ActionButton(
    icon: CareIconType,
    label: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ActionButtonScale"
    )

    FilledTonalButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.background
            },
            contentColor = MaterialTheme.colorScheme.onBackground
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .defaultMinSize(minHeight = 56.dp)
            .semantics { contentDescription = description }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            CareVectorIcon(
                type = icon,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}
