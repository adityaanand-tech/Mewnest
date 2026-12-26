package com.mewnest.pet.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.art.PetPreset
import com.mewnest.pet.art.PetSpecies
import com.mewnest.pet.data.PetEntity
import com.mewnest.pet.game.FoodType
import com.mewnest.pet.game.PetIdlePose
import com.mewnest.pet.game.PetMood
import com.mewnest.pet.game.PetNameSanitizer
import com.mewnest.pet.ui.theme.CocoaOutline
import com.mewnest.pet.ui.theme.PeachFur
import com.mewnest.pet.ui.theme.SunAccent

/**
 * Three-step first-launch onboarding flow:
 * 1) Choose from 10 cats / 10 dogs and name your pet, 2) How to feed, 3) How to play & care.
 */
@Composable
fun OnboardingOverlay(
    initialName: String,
    initialPreset: PetPreset,
    onComplete: (petName: String, preset: PetPreset) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by rememberSaveable { mutableIntStateOf(1) }
    var selectedSpeciesName by rememberSaveable { mutableStateOf(initialPreset.species.name) }
    var selectedPresetId by rememberSaveable { mutableStateOf(initialPreset.id) }
    var petName by rememberSaveable { mutableStateOf(initialName.ifBlank { initialPreset.defaultPetName }) }

    val selectedSpecies = PetSpecies.valueOf(selectedSpeciesName)
    val selectedPreset = PetCatalog.byId(selectedPresetId)
    val speciesList = remember(selectedSpecies) {
        if (selectedSpecies == PetSpecies.CAT) PetCatalog.cats else PetCatalog.dogs
    }
    val currentIndex = speciesList.indexOfFirst { it.id == selectedPreset.id }.coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.5.dp, CocoaOutline.copy(alpha = 0.14f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (1..3).forEach { dot ->
                        val active = dot == step
                        Surface(
                            color = if (active) PeachFur else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, CocoaOutline.copy(alpha = if (active) 0.45f else 0.15f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(if (active) 24.dp else 10.dp)
                                    .height(8.dp)
                            )
                        }
                    }
                }

                Text(
                    text = "Welcome to Mewnest ($step / 3)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.72f)
                )

                if (step == 1) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedSpecies == PetSpecies.CAT,
                            onClick = {
                                val next = PetCatalog.cats.first()
                                selectedSpeciesName = PetSpecies.CAT.name
                                selectedPresetId = next.id
                                petName = next.defaultPetName
                            },
                            label = { Text("10 Cats") },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                        FilterChip(
                            selected = selectedSpecies == PetSpecies.DOG,
                            onClick = {
                                val next = PetCatalog.dogs.first()
                                selectedSpeciesName = PetSpecies.DOG.name
                                selectedPresetId = next.id
                                petName = next.defaultPetName
                            },
                            label = { Text("10 Dogs") },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, CocoaOutline.copy(alpha = 0.10f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val prev = (currentIndex - 1 + speciesList.size) % speciesList.size
                                    val next = speciesList[prev]
                                    selectedPresetId = next.id
                                    petName = next.defaultPetName
                                },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .semantics { contentDescription = "Previous breed" }
                            ) {
                                Text("<", fontWeight = FontWeight.Bold)
                            }

                            PetCanvas(
                                mood = PetMood.HAPPY,
                                pose = PetIdlePose(),
                                preset = selectedPreset,
                                modifier = Modifier.size(120.dp)
                            )

                            OutlinedButton(
                                onClick = {
                                    val nextIdx = (currentIndex + 1) % speciesList.size
                                    val next = speciesList[nextIdx]
                                    selectedPresetId = next.id
                                    petName = next.defaultPetName
                                },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .semantics { contentDescription = "Next breed" }
                            ) {
                                Text(">", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text(
                        text = "${selectedPreset.displayName} (${currentIndex + 1}/${speciesList.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = petName,
                        onValueChange = { raw ->
                            val clean = raw.filterNot { Character.isISOControl(it) }
                            if (clean.length <= 20) petName = clean
                        },
                        singleLine = true,
                        label = { Text(text = "Pet name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    PetCanvas(
                        mood = if (step == 2) PetMood.EATING else PetMood.HAPPY,
                        pose = PetIdlePose(),
                        preset = selectedPreset,
                        modifier = Modifier.size(120.dp)
                    )

                    if (step == 2) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodType.entries.forEach { food ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, CocoaOutline.copy(alpha = 0.12f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FoodVectorIcon(food = food, modifier = Modifier.size(22.dp))
                                        Text(
                                            text = food.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "How to feed ${petName.trim().ifEmpty { PetEntity.DEFAULT_PET_NAME }}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tap Feed at the bottom, then drag Treat, Kibble, or Fish onto your pet — or tap food then tap where to drop it.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                CareIconType.BALL,
                                CareIconType.CLEAN,
                                CareIconType.SLEEP,
                                CareIconType.HAPPINESS
                            ).forEach { icon ->
                                Surface(
                                    color = SunAccent.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, CocoaOutline.copy(alpha = 0.12f))
                                ) {
                                    CareVectorIcon(
                                        type = icon,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(24.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "Play, clean, and rest",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Pet your buddy to grow your friendship level! Play ball, scrub clean, tuck them into bed, and switch between all 20 cats & dogs anytime — 100% offline and ad-free.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 1) {
                        OutlinedButton(
                            onClick = { step -= 1 },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .semantics { contentDescription = "Previous onboarding step" }
                        ) {
                            Text(text = "Back")
                        }
                    }
                    Button(
                        onClick = {
                            if (step < 3) {
                                step += 1
                            } else {
                                onComplete(
                                    PetNameSanitizer.sanitize(petName, fallback = selectedPreset.defaultPetName),
                                    selectedPreset
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics {
                                contentDescription = if (step < 3) "Next onboarding step" else "Finish onboarding"
                            }
                    ) {
                        Text(text = if (step < 3) "Next" else "Let's Play!")
                    }
                }
            }
        }
    }
}
