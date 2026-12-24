package com.mewnest.pet.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.Scaffold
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
import com.mewnest.pet.data.SettingsEntity
import com.mewnest.pet.ui.theme.CoralCheek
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
    onResetPet: () -> Unit,
    onOpenPartsKit: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showResetDialog by remember { mutableStateOf(false) }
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
                        text = "Pet & Art Tools",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(
                        onClick = onOpenPartsKit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .semantics { contentDescription = "Open SVG parts preview screen" }
                    ) {
                        Text(text = "Inspect SVG Parts Kit")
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
                        Text(text = "Reset $petName", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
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
                                Uri.parse("package:${context.packageName}")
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
                            Uri.parse("package:${context.packageName}")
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
