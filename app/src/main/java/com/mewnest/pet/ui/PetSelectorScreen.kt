package com.mewnest.pet.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.art.PetPreset
import com.mewnest.pet.art.PetSpecies
import com.mewnest.pet.game.PetIdlePose
import com.mewnest.pet.game.PetMood

private enum class SpeciesFilter(val label: String) {
    CATS("Cats (10)"),
    DOGS("Dogs (10)")
}

/**
 * Interactive pet gallery with a `<` `>` carousel preview and a grid of all 10 cats and 10 dogs.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetSelectorScreen(
    activePreset: PetPreset,
    onSelectPreset: (PetPreset) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember(activePreset.species) {
        mutableStateOf(if (activePreset.species == PetSpecies.DOG) SpeciesFilter.DOGS else SpeciesFilter.CATS)
    }
    val list = remember(filter) {
        if (filter == SpeciesFilter.CATS) PetCatalog.cats else PetCatalog.dogs
    }
    var previewPreset by remember(activePreset, filter) {
        mutableStateOf(if (activePreset in list) activePreset else list.first())
    }
    val previewIndex = list.indexOfFirst { it.id == previewPreset.id }.coerceAtLeast(0)
    val rows = remember(list) { list.chunked(2) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Choose Pet (20)") },
                navigationIcon = {
                    TextButton(
                        onClick = onBack,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Back to pet screen" }
                    ) {
                        Text(text = "Back")
                    }
                }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpeciesFilter.entries.forEach { tab ->
                        FilterChip(
                            selected = filter == tab,
                            onClick = { filter = tab },
                            label = { Text(text = tab.label) },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }
                }
            }

            item {
                PetCarouselCard(
                    preset = previewPreset,
                    index = previewIndex,
                    total = list.size,
                    isActive = previewPreset.id == activePreset.id,
                    onPrevious = {
                        val prev = (previewIndex - 1 + list.size) % list.size
                        previewPreset = list[prev]
                    },
                    onNext = {
                        val next = (previewIndex + 1) % list.size
                        previewPreset = list[next]
                    },
                    onSelect = {
                        onSelectPreset(previewPreset)
                        onBack()
                    }
                )
            }

            item {
                Text(
                    text = if (filter == SpeciesFilter.CATS) "All 10 Cat Breeds" else "All 10 Dog Breeds",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(rows, key = { row -> row.joinToString("-") { it.id } }) { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPresets.forEach { item ->
                        PresetGridCard(
                            preset = item,
                            isActive = item.id == activePreset.id,
                            onClick = {
                                previewPreset = item
                                onSelectPreset(item)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPresets.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun PetCarouselCard(
    preset: PetPreset,
    index: Int,
    total: Int,
    isActive: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelect: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "${preset.displayName} (${index + 1} / $total)",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Default name: ${preset.defaultPetName}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
                        .semantics { contentDescription = "Previous pet" }
                ) {
                    Text(text = "<", fontWeight = FontWeight.Bold)
                }

                PetCanvas(
                    mood = PetMood.HAPPY,
                    pose = PetIdlePose(),
                    preset = preset,
                    modifier = Modifier.size(168.dp)
                )

                OutlinedButton(
                    onClick = onNext,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
                        .semantics { contentDescription = "Next pet" }
                ) {
                    Text(text = ">", fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = onSelect,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .semantics { contentDescription = "Select ${preset.displayName}" }
            ) {
                Text(text = if (isActive) "Active Pet · Done" else "Choose ${preset.displayName}")
            }
        }
    }
}

@Composable
private fun PresetGridCard(
    preset: PetPreset,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .semantics { contentDescription = "Select ${preset.displayName}" }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PetCanvas(
                mood = PetMood.NEUTRAL,
                pose = PetIdlePose(),
                preset = preset,
                modifier = Modifier.size(96.dp)
            )
            Text(
                text = preset.displayName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
            if (isActive) {
                Text(
                    text = "Selected",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }
    }
}
