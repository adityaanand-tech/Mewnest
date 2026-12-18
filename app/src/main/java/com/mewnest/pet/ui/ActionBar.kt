package com.mewnest.pet.ui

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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mewnest.pet.game.FoodType

enum class ActiveTool {
    NONE,
    FEED,
    BALL,
    CLEAN
}

/**
 * Cozy illustrated bottom care action bar with Feed tray, Play Ball, Clean Sponge, and Sleep/Wake.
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
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(22.dp),
            tonalElevation = 2.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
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
                    label = "Feed",
                    description = "Feed pet",
                    selected = activeTool == ActiveTool.FEED,
                    onClick = {
                        onSelectTool(if (activeTool == ActiveTool.FEED) ActiveTool.NONE else ActiveTool.FEED)
                    },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = CareIconType.BALL,
                    label = "Ball",
                    description = "Play ball with pet",
                    selected = activeTool == ActiveTool.BALL,
                    onClick = {
                        onSelectTool(if (activeTool == ActiveTool.BALL) ActiveTool.NONE else ActiveTool.BALL)
                    },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = CareIconType.CLEAN,
                    label = "Clean",
                    description = "Clean pet with sponge",
                    selected = activeTool == ActiveTool.CLEAN,
                    onClick = {
                        onSelectTool(if (activeTool == ActiveTool.CLEAN) ActiveTool.NONE else ActiveTool.CLEAN)
                    },
                    modifier = Modifier.weight(1f)
                )
                ActionButton(
                    icon = if (isSleeping) CareIconType.WAKE else CareIconType.SLEEP,
                    label = if (isSleeping) "Wake" else "Sleep",
                    description = if (isSleeping) "Wake pet up" else "Put pet to sleep",
                    selected = isSleeping,
                    onClick = {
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Drag food onto your pet, or tap food then tap pet",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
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
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var lastRootPosition by remember { mutableStateOf(Offset.Zero) }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
        } else {
            MaterialTheme.colorScheme.background
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f)
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInRoot()
            }
            .pointerInput(food) {
                detectDragGestures(
                    onDragStart = { localOffset ->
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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = food.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "+${food.hungerGain.toInt()} hunger",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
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
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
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
