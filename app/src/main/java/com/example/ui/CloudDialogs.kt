package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.BuildConfig
import com.example.cloud.AppReleaseConfig
import com.example.cloud.LeaderboardEntry
import com.example.cloud.SHARE_APP_LINK
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceCardHigh
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun shareGameInvite(context: Context, directApkUrl: String? = null) {
    val cleanApk = directApkUrl?.trim()?.takeIf { it.startsWith("https://") }
    val shareText = if (cleanApk != null) {
        "Download Dhaka Drive (50 Bangladesh roads & bridges — Padma Bridge, Jamuna Bridge, Karnaphuli Tunnel) APK directly:\n$cleanApk"
    } else {
        "Play Dhaka Drive across 50 Bangladesh roads & iconic bridges!\n$SHARE_APP_LINK"
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Download Dhaka Drive APK")
        putExtra(Intent.EXTRA_TEXT, shareText)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share Dhaka Drive"))
    }
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
    clipboard?.setPrimaryClip(android.content.ClipData.newPlainText(label, text))
}

fun openExternalUpdateUrl(context: Context, url: String) {
    if (url.isBlank() || !url.startsWith("https://")) return
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

@Composable
fun UpdateAvailableDialog(
    release: AppReleaseConfig,
    onUpdateNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = { if (!release.mandatory) onDismiss() }) {
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, CoinGold),
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Filled.SystemUpdate, contentDescription = null, tint = CoinGold, modifier = Modifier.size(38.dp))
                Text("UPDATE AVAILABLE", style = MaterialTheme.typography.headlineMedium, color = CoinGold)
                Text(
                    text = "Version ${release.latestVersionName} is ready (current: v${BuildConfig.VERSION_NAME})",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )
                if (release.releaseNotes.isNotBlank()) {
                    Surface(
                        color = SurfaceCardHigh,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SurfaceOutline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = release.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
                Button(
                    onClick = onUpdateNow,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("update_now_button"),
                ) {
                    Text("DIRECT APK DOWNLOAD", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                if (!release.mandatory) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("LATER", color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun PublishReleaseDialog(
    currentRelease: AppReleaseConfig?,
    onPublish: (versionCode: Int, versionName: String, apkUrl: String, notes: String, mandatory: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var versionCodeText by remember {
        mutableStateOf(((currentRelease?.latestVersionCode ?: BuildConfig.VERSION_CODE) + 1).toString())
    }
    var versionName by remember {
        mutableStateOf(currentRelease?.latestVersionName ?: "1.1")
    }
    var apkUrl by remember {
        mutableStateOf(currentRelease?.apkDownloadUrl ?: "")
    }
    var releaseNotes by remember {
        mutableStateOf(currentRelease?.releaseNotes ?: "New roads, bridges & performance boost!")
    }
    var mandatory by remember {
        mutableStateOf(currentRelease?.mandatory ?: false)
    }
    var validationError by remember {
        mutableStateOf<String?>(null)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, CoinGold),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("PUBLISH DIRECT APK UPDATE", style = MaterialTheme.typography.titleLarge, color = CoinGold)
                Text(
                    "Paste your direct HTTPS APK link (GitHub Releases / Drive / Storage). All players' Share & Update buttons switch to this link immediately.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = versionCodeText,
                        onValueChange = { versionCodeText = it.filter(Char::isDigit).take(6) },
                        label = { Text("Code") },
                        singleLine = true,
                        modifier = Modifier.weight(0.4f).testTag("publish_version_code_input"),
                    )
                    OutlinedTextField(
                        value = versionName,
                        onValueChange = { if (it.length <= 32) versionName = it },
                        label = { Text("Version") },
                        singleLine = true,
                        modifier = Modifier.weight(0.6f).testTag("publish_version_name_input"),
                    )
                }
                OutlinedTextField(
                    value = apkUrl,
                    onValueChange = { apkUrl = it.take(500) },
                    label = { Text("Direct APK URL (https://...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("publish_apk_url_input"),
                )
                OutlinedTextField(
                    value = releaseNotes,
                    onValueChange = { releaseNotes = it.take(500) },
                    label = { Text("Release Notes") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("publish_notes_input"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Force update prompt", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = mandatory,
                        onCheckedChange = { mandatory = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = EmeraldBright),
                    )
                }
                val err = validationError
                if (err != null) {
                    Text(err, style = MaterialTheme.typography.labelSmall, color = SignalRed)
                }
                Button(
                    onClick = {
                        val code = versionCodeText.toIntOrNull()
                        val trimmedUrl = apkUrl.trim()
                        when {
                            code == null || code < 1 -> validationError = "Enter a valid version code (>= 1)"
                            trimmedUrl.isNotEmpty() && !trimmedUrl.startsWith("https://") -> validationError = "APK link must start with https://"
                            else -> {
                                validationError = null
                                onPublish(code, versionName.trim().ifEmpty { "1.1" }, trimmedUrl, releaseNotes.trim(), mandatory)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("publish_release_confirm_button"),
                ) {
                    Text("PUBLISH TO PLAYERS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("CANCEL", color = TextPrimary)
                }
            }
        }
    }
}

@Composable
fun LeaderboardDialog(
    entries: List<LeaderboardEntry>,
    currentUid: String?,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = SurfaceCard,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(1.5.dp, EmeraldBright.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = CoinGold, modifier = Modifier.size(26.dp))
                    Text("BANGLADESH RANKINGS", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
                if (entries.isEmpty()) {
                    Text(
                        text = "No cloud rankings yet. Complete a stage to claim #1!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        itemsIndexed(entries, key = { _, e -> e.userId }) { index, entry ->
                            val isMe = entry.userId == currentUid
                            Surface(
                                color = if (isMe) EmeraldBright.copy(alpha = 0.16f) else SurfaceCardHigh,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isMe) EmeraldBright else SurfaceOutline),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(if (index < 3) CoinGold else SurfaceOutline, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "#${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (index < 3) AsphaltBg else TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.displayName + if (isMe) " (You)" else "",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = TextPrimary,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = "${entry.selectedCarName} • Stage ${entry.highestRound}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = CoinGold, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${entry.totalStars}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = CoinGold,
                                            fontSize = 12.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("close_leaderboard_button"),
                ) {
                    Text("CLOSE", color = TextPrimary)
                }
            }
        }
    }
}
