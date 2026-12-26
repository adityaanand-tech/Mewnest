package com.mewnest.pet.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.provider.Settings
import androidx.core.net.toUri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.mewnest.pet.art.PetCatalog
import com.mewnest.pet.data.SettingsEntity
import com.mewnest.pet.game.PetIdlePose
import com.mewnest.pet.game.PetMood
import com.mewnest.pet.game.PetNameSanitizer
import com.mewnest.pet.ui.theme.CocoaOutline
import com.mewnest.pet.ui.theme.CoralCheek
import com.mewnest.pet.ui.theme.SunAccent
import com.mewnest.pet.work.PetOverlayService

/**
 * Accessible app settings screen for sound, notifications, quiet hours, and pet reset.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    petName: String,
    settings: SettingsEntity,
    onSetSoundEnabled: (Boolean) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetQuietHours: (startHour: Int, endHour: Int) -> Unit,
    onSetOverlayEnabled: (Boolean) -> Unit,
    onRenamePet: (String) -> Unit,
    onResetPet: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameDraft by remember(petName) { mutableStateOf(petName) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showOverlayPermissionDialog by remember { mutableStateOf(false) }
    var awaitingOverlayGrant by remember { mutableStateOf(false) }
    var hasOverlayPermission by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val granted = Settings.canDrawOverlays(context)
        hasOverlayPermission = granted
        if (awaitingOverlayGrant) {
            awaitingOverlayGrant = false
            if (granted) {
                onSetOverlayEnabled(true)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Settings") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SettingsToggleCard(
                title = "Sound effects",
                subtitle = "Play short sounds when feeding, petting, playing, or sleeping",
                checked = settings.soundOn,
                switchDescription = "Toggle sound effects",
                onCheckedChange = onSetSoundEnabled
            )

            SettingsToggleCard(
                title = "Care reminders",
                subtitle = "Remind you gently when $petName gets hungry or lonely",
                checked = settings.notificationsOn,
                switchDescription = "Toggle care reminders",
                onCheckedChange = onSetNotificationsEnabled
            )

            SettingsToggleCard(
                title = "Display pet in background",
                subtitle = "Keep $petName roaming over other apps when Mewnest is minimized",
                checked = settings.overlayEnabled && hasOverlayPermission,
                switchDescription = "Toggle background floating pet overlay",
                onCheckedChange = { enabled ->
                    if (!enabled) {
                        onSetOverlayEnabled(false)
                        PetOverlayService.stop(context)
                    } else if (Settings.canDrawOverlays(context)) {
                        hasOverlayPermission = true
                        onSetOverlayEnabled(true)
                    } else {
                        showOverlayPermissionDialog = true
                    }
                }
            )

            QuietHoursCard(
                startHour = settings.quietHoursStart,
                endHour = settings.quietHoursEnd,
                onChangeHours = onSetQuietHours
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Your Companion",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = {
                            renameDraft = petName
                            showRenameDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics { contentDescription = "Rename $petName" }
                    ) {
                        Text(text = "Rename $petName")
                    }
                    FilledTonalButton(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = CoralCheek.copy(alpha = 0.25f),
                            contentColor = MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics { contentDescription = "Reset pet stats" }
                    ) {
                        Text(text = "Reset $petName's stats", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.background,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            PetCanvas(
                                mood = PetMood.HAPPY,
                                pose = PetIdlePose(),
                                preset = PetCatalog.byId("cat_tabby_ginger"),
                                modifier = Modifier
                                    .padding(4.dp)
                                    .size(44.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "About Mewnest · v1.0.2",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Crafted by Aditya Anand",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = CocoaOutline
                            )
                        }
                    }

                    Text(
                        text = "Mewnest is a calm, ad-free virtual companion app with 20 hand-crafted vector cats and dogs that live in your meadow and can roam over your screen.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f)
                    )

                    Surface(
                        color = SunAccent.copy(alpha = 0.25f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Developer: Aditya Anand",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = CocoaOutline
                            )
                            Text(
                                text = "Built independently with Kotlin & Jetpack Compose to be joyful, lightweight on battery, and 100% offline.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showAboutDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .semantics { contentDescription = "Open about Mewnest and developer info" }
                        ) {
                            Text(text = "About App")
                        }
                        OutlinedButton(
                            onClick = { showPrivacyDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .semantics { contentDescription = "Read privacy promise" }
                        ) {
                            Text(text = "Privacy")
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(text = "Rename $petName") },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { raw ->
                        val clean = raw.filterNot { Character.isISOControl(it) }
                        if (clean.length <= 20) renameDraft = clean
                    },
                    singleLine = true,
                    label = { Text(text = "Pet name") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = PetNameSanitizer.sanitize(renameDraft, fallback = petName)
                        showRenameDialog = false
                        onRenamePet(cleaned)
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Save pet name" }
                ) {
                    Text(text = "Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRenameDialog = false },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Cancel rename pet" }
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text(text = "About Mewnest") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Mewnest brings 20 cute vector cats and dogs right onto your phone. Feed, play ball, bathe, tuck your buddy into bed, and grow your friendship level every day."
                    )
                    Text(
                        text = "Developer: Aditya Anand",
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Designed by Aditya Anand as an ad-free, offline-first virtual pet that respects your battery, screen space, and privacy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showAboutDialog = false },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Close about dialog" }
                ) {
                    Text(text = "Close")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text(text = "Privacy & Offline Promise") },
            text = {
                Text(
                    text = "Mewnest never requests internet permission, includes no ads or analytics SDKs, and saves your pet name, stats, and preferences strictly on your device."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showPrivacyDialog = false },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Close privacy dialog" }
                ) {
                    Text(text = "Got it")
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(text = "Reset $petName?") },
            text = { Text(text = "This resets all stats back to 85% and wakes $petName up.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetPet()
                        onBack()
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Confirm reset pet" }
                ) {
                    Text(text = "Reset")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Cancel reset pet" }
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }

    if (showOverlayPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showOverlayPermissionDialog = false },
            title = { Text(text = "Allow display over other apps") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "To show $petName roaming on screen while Mewnest is in the background, allow \"Display over other apps\" in Android settings."
                    )
                    Text(
                        text = "On Android 13+, if that switch says \"Restricted setting\", open App Info, tap the top-right menu (⋮), and tap \"Allow restricted settings\" first.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    )
                    OutlinedButton(
                        onClick = {
                            val appInfoIntent = Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                "package:${context.packageName}".toUri()
                            )
                            try {
                                awaitingOverlayGrant = true
                                showOverlayPermissionDialog = false
                                context.startActivity(appInfoIntent)
                            } catch (_: ActivityNotFoundException) {
                                awaitingOverlayGrant = false
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics { contentDescription = "Open Mewnest App Info to allow restricted settings" }
                    ) {
                        Text(text = "Open App Info (Android 13+ Restricted Setting)")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showOverlayPermissionDialog = false
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            "package:${context.packageName}".toUri()
                        )
                        try {
                            awaitingOverlayGrant = true
                            context.startActivity(intent)
                        } catch (_: ActivityNotFoundException) {
                            awaitingOverlayGrant = false
                        }
                    },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Open overlay permission settings" }
                ) {
                    Text(text = "Open Settings")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showOverlayPermissionDialog = false },
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .semantics { contentDescription = "Cancel overlay permission" }
                ) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}

@Composable
private fun SettingsToggleCard(
    title: String,
    subtitle: String,
    checked: Boolean,
    switchDescription: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = switchDescription }
            )
        }
    }
}

@Composable
private fun QuietHoursCard(
    startHour: Int,
    endHour: Int,
    onChangeHours: (startHour: Int, endHour: Int) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Quiet hours",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "No reminder notifications between ${formatHour(startHour)} and ${formatHour(endHour)}.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            )

            HourStepperRow(
                label = "Start",
                hour = startHour,
                onStep = { delta -> onChangeHours((startHour + delta + 24) % 24, endHour) }
            )
            HourStepperRow(
                label = "End",
                hour = endHour,
                onStep = { delta -> onChangeHours(startHour, (endHour + delta + 24) % 24) }
            )
        }
    }
}

@Composable
private fun HourStepperRow(
    label: String,
    hour: Int,
    onStep: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: ${formatHour(hour)}",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onStep(-1) },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = "Decrease $label quiet hour" }
            ) {
                Text(text = "-")
            }
            OutlinedButton(
                onClick = { onStep(1) },
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = "Increase $label quiet hour" }
            ) {
                Text(text = "+")
            }
        }
    }
}

private fun formatHour(hour: Int): String = "${hour.toString().padStart(2, '0')}:00"
