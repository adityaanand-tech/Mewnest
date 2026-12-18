package com.mewnest.pet.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.mewnest.pet.art.DefaultCatPalette
import com.mewnest.pet.art.PetPalette
import com.mewnest.pet.art.PetPartCatalog
import com.mewnest.pet.art.PetPartSpec
import com.mewnest.pet.art.PetPathCache
import com.mewnest.pet.art.PetPaths
import com.mewnest.pet.art.drawPetPart
import com.mewnest.pet.ui.theme.MewnestTheme

private enum class PreviewMood(val label: String) {
    HAPPY("Happy"),
    NEUTRAL("Neutral"),
    HUNGRY("Hungry"),
    SLEEPY("Sleepy"),
    SAD("Sad"),
    SLEEPING("Sleeping"),
    EATING("Eating")
}

/**
 * Phase 1 alignment preview screen showing the stacked cat by mood recipe
 * and every individual SVG layer part on its shared 200x200 viewBox.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartsPreviewScreen(
    modifier: Modifier = Modifier,
    palette: PetPalette = DefaultCatPalette
) {
    var selectedMood by remember { mutableStateOf(PreviewMood.HAPPY) }
    var useStepPose by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(true) }

    val pathCache = remember { PetPathCache() }

    val stackedParts = remember(selectedMood, useStepPose) {
        buildStackedParts(selectedMood, useStepPose)
    }

    val partRows = remember { PetPartCatalog.allParts.chunked(2) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Mewnest · Parts Preview") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StackedPreviewCard(
                    selectedMood = selectedMood,
                    onSelectMood = { selectedMood = it },
                    useStepPose = useStepPose,
                    onToggleStep = { useStepPose = it },
                    showGrid = showGrid,
                    onToggleGrid = { showGrid = it },
                    stackedParts = stackedParts,
                    palette = palette,
                    pathCache = pathCache
                )
            }

            item {
                Text(
                    text = "Individual Parts (${PetPartCatalog.allParts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(partRows, key = { row -> row.joinToString("-") { it.id } }) { rowParts ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowParts.forEach { part ->
                        PartPreviewCard(
                            part = part,
                            palette = palette,
                            pathCache = pathCache,
                            showGrid = showGrid,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowParts.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StackedPreviewCard(
    selectedMood: PreviewMood,
    onSelectMood: (PreviewMood) -> Unit,
    useStepPose: Boolean,
    onToggleStep: (Boolean) -> Unit,
    showGrid: Boolean,
    onToggleGrid: (Boolean) -> Unit,
    stackedParts: List<PetPartSpec>,
    palette: PetPalette,
    pathCache: PetPathCache
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Stacked Cat (200x200 ViewBox)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, palette.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showGrid) {
                        drawAlignmentGrid()
                    }
                    drawPetViewBox(
                        parts = stackedParts,
                        palette = palette,
                        pathCache = pathCache
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PreviewMood.entries.forEach { mood ->
                    FilterChip(
                        selected = mood == selectedMood,
                        onClick = { onSelectMood(mood) },
                        label = { Text(mood.label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Step paws", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = useStepPose, onCheckedChange = onToggleStep)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "200x200 grid", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = showGrid, onCheckedChange = onToggleGrid)
                }
            }
        }
    }
}

@Composable
private fun PartPreviewCard(
    part: PetPartSpec,
    palette: PetPalette,
    pathCache: PetPathCache,
    showGrid: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .border(1.dp, palette.outline.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (showGrid) {
                        drawAlignmentGrid()
                    }
                    drawPetViewBox(
                        parts = listOf(part),
                        palette = palette,
                        pathCache = pathCache
                    )
                }
            }

            Text(
                text = part.label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Pivot ${part.pivot}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

private fun buildStackedParts(
    mood: PreviewMood,
    useStepPose: Boolean
): List<PetPartSpec> {
    val backPaws = if (useStepPose) PetPartCatalog.backPawsStep else PetPartCatalog.backPawsStand
    val frontPaws = if (useStepPose) PetPartCatalog.frontPawsStep else PetPartCatalog.frontPawsStand

    val eyes = when (mood) {
        PreviewMood.HAPPY -> PetPartCatalog.eyesHappy
        PreviewMood.NEUTRAL, PreviewMood.HUNGRY -> PetPartCatalog.eyesOpen
        PreviewMood.SLEEPY -> PetPartCatalog.eyesSleepy
        PreviewMood.SAD -> PetPartCatalog.eyesSad
        PreviewMood.SLEEPING, PreviewMood.EATING -> PetPartCatalog.eyesClosed
    }

    val mouth = when (mood) {
        PreviewMood.HAPPY -> PetPartCatalog.mouthSmile
        PreviewMood.NEUTRAL, PreviewMood.SLEEPY, PreviewMood.SLEEPING -> PetPartCatalog.mouthNeutral
        PreviewMood.HUNGRY, PreviewMood.SAD -> PetPartCatalog.mouthFrown
        PreviewMood.EATING -> PetPartCatalog.mouthChew
    }

    val extra = when (mood) {
        PreviewMood.HAPPY -> listOf(PetPartCatalog.effectHeart, PetPartCatalog.effectSparkle)
        PreviewMood.HUNGRY -> listOf(PetPartCatalog.effectSweat)
        PreviewMood.SLEEPY, PreviewMood.SLEEPING -> listOf(PetPartCatalog.effectZzz)
        PreviewMood.EATING -> listOf(PetPartCatalog.effectCrumbs)
        PreviewMood.NEUTRAL, PreviewMood.SAD -> emptyList()
    }

    val showCheeks = mood == PreviewMood.HAPPY || mood == PreviewMood.EATING

    return buildList {
        add(PetPartCatalog.shadow)
        add(PetPartCatalog.tail)
        add(backPaws)
        add(PetPartCatalog.body)
        add(PetPartCatalog.belly)
        add(frontPaws)
        add(PetPartCatalog.ears)
        add(PetPartCatalog.head)
        if (showCheeks) {
            add(PetPartCatalog.cheeks)
        }
        add(PetPartCatalog.nose)
        add(eyes)
        add(mouth)
        addAll(extra)
    }
}

private fun DrawScope.drawAlignmentGrid() {
    val gridColor = Color(0xFF3B2A20).copy(alpha = 0.08f)
    val axisColor = Color(0xFF3B2A20).copy(alpha = 0.16f)
    val step = size.minDimension / 4f
    val offsetX = (size.width - size.minDimension) / 2f
    val offsetY = (size.height - size.minDimension) / 2f

    for (i in 1..3) {
        val color = if (i == 2) axisColor else gridColor
        val x = offsetX + step * i
        val y = offsetY + step * i
        drawLine(color = color, start = Offset(x, offsetY), end = Offset(x, offsetY + size.minDimension))
        drawLine(color = color, start = Offset(offsetX, y), end = Offset(offsetX + size.minDimension, y))
    }
}

private fun DrawScope.drawPetViewBox(
    parts: List<PetPartSpec>,
    palette: PetPalette,
    pathCache: PetPathCache
) {
    val viewBox = PetPaths.VIEWBOX_SIZE
    val side = size.minDimension
    val scale = side / viewBox
    val dx = (size.width - side) / 2f
    val dy = (size.height - side) / 2f

    withTransform({
        translate(left = dx, top = dy)
        scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
    }) {
        parts.forEach { part ->
            drawPetPart(part = part, palette = palette, cache = pathCache)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PartsPreviewScreenPreview() {
    MewnestTheme {
        PartsPreviewScreen()
    }
}
