package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProfileEntity
import com.example.data.RoundCertificateEntity
import com.example.game.GameCatalog
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MissionsScreen(
    profile: PlayerProfileEntity,
    certificates: List<RoundCertificateEntity>,
    onPlayRound: (Int) -> Unit,
    onOpenCertificate: (Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val certMap = certificates.associateBy { it.roundNumber }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(EmeraldDeep, AsphaltBg, AsphaltBg)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeaderBar(
                title = "50 DRIVING MISSIONS",
                coins = profile.coins,
                onBack = onBack,
            )

            Text(
                text = "Unlocked: ${profile.highestUnlockedRound} / 50  •  Completed: ${certificates.size} / 50",
                style = MaterialTheme.typography.bodyMedium,
                color = EmeraldBright,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(GameCatalog.rounds, key = { it.number }) { round ->
                    val unlocked = round.number <= profile.highestUnlockedRound
                    val cert = certMap[round.number]
                    Surface(
                        color = if (unlocked) SurfaceCard else AsphaltBg.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = 1.2.dp,
                            color = when {
                                cert != null -> CoinGold.copy(alpha = 0.65f)
                                unlocked -> EmeraldBright.copy(alpha = 0.45f)
                                else -> SurfaceOutline.copy(alpha = 0.4f)
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Round badge circle
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(
                                        if (cert != null) CoinGold else if (unlocked) EmeraldBright else SurfaceOutline,
                                        CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (!unlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = TextMuted)
                                } else {
                                    Text(
                                        text = "${round.number}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = AsphaltBg,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = round.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (unlocked) TextPrimary else TextMuted,
                                    maxLines = 1,
                                )
                                Text(
                                    text = "${round.environment.displayName}  •  ${round.weather.displayName}  •  ${round.distanceTargetMeters}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (unlocked) CoinGold else TextMuted,
                                    maxLines = 1,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = round.missionDescription,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                                    color = TextSecondary,
                                    maxLines = 2,
                                )
                                if (cert != null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        repeat(3) { s ->
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = if (s < cert.stars) CoinGold else SurfaceOutline,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Reward +${formatCoins(round.coinReward)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EmeraldBright,
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Reward: +${formatCoins(round.coinReward)} Coins",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) EmeraldBright else TextMuted,
                                    )
                                }
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.End,
                            ) {
                                Button(
                                    onClick = { onPlayRound(round.number) },
                                    enabled = unlocked,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("mission_play_${round.number}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = EmeraldBright,
                                        contentColor = AsphaltBg,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("DRIVE", style = MaterialTheme.typography.labelLarge, fontSize = 12.sp)
                                }
                                if (cert != null) {
                                    Surface(
                                        onClick = { onOpenCertificate(round.number) },
                                        color = CoinGold.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.6f)),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Filled.WorkspacePremium, contentDescription = "View certificate", tint = CoinGold, modifier = Modifier.size(16.dp))
                                            Text("CERT", style = MaterialTheme.typography.labelSmall, color = CoinGold, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
