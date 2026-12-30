package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.PlayerProfileEntity
import com.example.game.ControlMode
import com.example.game.GraphicsQuality
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    profile: PlayerProfileEntity,
    signedInEmail: String? = null,
    isAdmin: Boolean = false,
    directApkUrl: String? = null,
    onSaveName: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSelectControlMode: (ControlMode) -> Unit,
    onSelectGraphics: (GraphicsQuality) -> Unit,
    onCheckUpdates: () -> Unit = {},
    onDownloadApk: () -> Unit = {},
    onCopyShareLink: () -> Unit = {},
    onOpenPublishDialog: () -> Unit = {},
    onSyncCloud: () -> Unit = {},
    onShareApp: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onResetProgress: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    var nameDraft by remember(profile.playerName) { mutableStateOf(profile.playerName) }
    var showResetConfirm by remember { mutableStateOf(false) }

    val currentControl = runCatching { ControlMode.valueOf(profile.controlMode) }.getOrDefault(ControlMode.WHEEL)
    val currentGraphics = runCatching { GraphicsQuality.valueOf(profile.graphicsQuality) }.getOrDefault(GraphicsQuality.HIGH)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(EmeraldDeep, AsphaltBg, AsphaltBg)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            ScreenHeaderBar(
                title = "SETTINGS",
                coins = profile.coins,
                onBack = onBack,
            )

            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Driver Name card (shown on Certificates)
                SettingsCard(title = "Driver Profile") {
                    Text(
                        "Your name appears on every official driving certificate.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { if (it.length <= 24) nameDraft = it },
                            label = { Text("Player Name") },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("settings_name_input"),
                        )
                        Button(
                            onClick = { onSaveName(nameDraft) },
                            modifier = Modifier.height(54.dp).testTag("settings_save_name_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("SAVE", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Controls
                SettingsCard(title = "Driving Controls") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ControlMode.entries.forEach { mode ->
                            FilterChip(
                                selected = currentControl == mode,
                                onClick = { onSelectControlMode(mode) },
                                label = { Text(mode.displayName, style = MaterialTheme.typography.labelLarge) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldBright,
                                    selectedLabelColor = AsphaltBg,
                                ),
                                modifier = Modifier.testTag("control_mode_${mode.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Graphics optimization for low-end Android devices
                SettingsCard(title = "Graphics Quality") {
                    Text(
                        "Choose Low-End Saver for smooth FPS on budget Android phones.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GraphicsQuality.entries.forEach { q ->
                            FilterChip(
                                selected = currentGraphics == q,
                                onClick = { onSelectGraphics(q) },
                                label = { Text(q.displayName, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldBright,
                                    selectedLabelColor = AsphaltBg,
                                ),
                                modifier = Modifier.testTag("graphics_${q.name.lowercase()}"),
                            )
                        }
                    }
                }

                // Audio & Haptics
                SettingsCard(title = "Audio & Feedback") {
                    ToggleRow("Sound Effects (Horn, Siren, Coins)", profile.soundEnabled, onToggleSound, "settings_sound_switch")
                    ToggleRow("Collision & Alert Vibration", profile.vibrationEnabled, onToggleVibration, "settings_vibration_switch")
                }

                // Cloud Save, Share & Auto-Update System
                SettingsCard(title = "Cloud, Share & Updates (v${BuildConfig.VERSION_NAME})") {
                    if (!signedInEmail.isNullOrBlank()) {
                        Text(
                            "Signed in: $signedInEmail (Auto-continue enabled)",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldBright,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    val hasDirectApk = !directApkUrl.isNullOrBlank() && directApkUrl.startsWith("https://")
                    Text(
                        if (hasDirectApk) "Direct APK link ready — Share & Update buttons download the APK directly."
                        else "Set a direct HTTPS APK link via Publish Update (Admin) or share the app link below.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (hasDirectApk) {
                        Button(
                            onClick = onDownloadApk,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_direct_apk_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("DIRECT APK DOWNLOAD", style = MaterialTheme.typography.labelLarge)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onCheckUpdates,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_check_update_button"),
                        ) {
                            Text("CHECK UPDATE", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                        OutlinedButton(
                            onClick = onSyncCloud,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_sync_cloud_button"),
                        ) {
                            Text("SYNC CLOUD", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onShareApp,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_share_link_button"),
                        ) {
                            Text("SHARE LINK", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                        }
                        OutlinedButton(
                            onClick = onCopyShareLink,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("settings_copy_link_button"),
                        ) {
                            Text("COPY LINK", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                        }
                    }
                    if (isAdmin) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onOpenPublishDialog,
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_publish_update_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.CoinGold, contentColor = AsphaltBg),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text("ADMIN: PUBLISH APK UPDATE LINK", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_sign_out_button"),
                    ) {
                        Text("SIGN OUT", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                }

                // Danger zone
                SettingsCard(title = "Save Data") {
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        border = BorderStroke(1.2.dp, SignalRed),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("settings_reset_button"),
                    ) {
                        Text("RESET ALL PROGRESS", style = MaterialTheme.typography.labelLarge, color = SignalRed)
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Game Progress?") },
            text = { Text("This clears all coins, purchased cars, garage upgrades, unlocked rounds, and earned certificates.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                ) {
                    Text("RESET", color = SignalRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("CANCEL")
                }
            },
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, SurfaceOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, color = EmeraldBright)
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit, testTag: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = EmeraldBright),
            modifier = Modifier.testTag(testTag),
        )
    }
}
