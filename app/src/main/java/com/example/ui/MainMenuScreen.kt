package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileEntity
import com.example.game.GameCatalog
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GlassTint
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MainMenuScreen(
    profile: PlayerProfileEntity,
    earnedCertificatesCount: Int,
    onPlay: () -> Unit,
    onShowroom: () -> Unit,
    onGarage: () -> Unit,
    onMissions: () -> Unit,
    onCertificates: () -> Unit,
    onSettings: () -> Unit,
    onOpenLeaderboard: () -> Unit = {},
    onShareApp: () -> Unit = {},
) {
    val activeCar = GameCatalog.carById(profile.selectedCarId)
    val nextRound = GameCatalog.roundByNumber(profile.highestUnlockedRound.coerceIn(1, 50))
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_menu_hero_1798569398882)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(AsphaltBg)) {
        // Full-bleed Dhaka golden-hour hero artwork
        AsyncImage(
            model = R.drawable.img_menu_hero_1798569398882,
            contentDescription = "Dhaka Drive hero scene",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        // Atmospheric gradient scrim so buttons & title always pop cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB808120F),
                            Color(0x6608120F),
                            Color(0xD908120F),
                            Color(0xF508120F),
                        ),
                    ),
                ),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            val isWide = maxWidth > maxHeight

            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar: Driver Tag & Coin Balance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        color = GlassTint,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(SignalRed, CircleShape),
                            )
                            Text(
                                text = profile.playerName,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                maxLines = 1,
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = GlassTint,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, SurfaceOutline),
                        ) {
                            IconButton(
                                onClick = onOpenLeaderboard,
                                modifier = Modifier.testTag("menu_leaderboard_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Leaderboard,
                                    contentDescription = "Rankings",
                                    tint = CoinGold,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Surface(
                            color = GlassTint,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, SurfaceOutline),
                        ) {
                            IconButton(
                                onClick = onShareApp,
                                modifier = Modifier.testTag("menu_share_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Share game link",
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        CoinPill(coins = profile.coins)
                    }
                }

                Spacer(modifier = Modifier.height(if (isWide) 8.dp else 18.dp))

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1.05f),
                            verticalArrangement = Arrangement.Center,
                        ) {
                            BrandTitleBlock(activeCarName = activeCar.name, nextRoundTitle = "Round ${nextRound.number}: ${nextRound.title}")
                            Spacer(modifier = Modifier.height(16.dp))
                            PlayPrimaryButton(roundNumber = nextRound.number, onClick = onPlay)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MenuTileButton(
                                    label = stringResource(R.string.menu_showroom),
                                    subtitle = "12 Vehicles",
                                    icon = Icons.Filled.DirectionsCar,
                                    accent = CoinGold,
                                    onClick = onShowroom,
                                    testTag = "menu_showroom_button",
                                    modifier = Modifier.weight(1f),
                                )
                                MenuTileButton(
                                    label = stringResource(R.string.menu_garage),
                                    subtitle = "Paint & Tune",
                                    icon = Icons.Filled.Build,
                                    accent = EmeraldBright,
                                    onClick = onGarage,
                                    testTag = "menu_garage_button",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MenuTileButton(
                                    label = stringResource(R.string.menu_missions),
                                    subtitle = "50 Rounds",
                                    icon = Icons.Filled.Flag,
                                    accent = SignalRed,
                                    onClick = onMissions,
                                    testTag = "menu_missions_button",
                                    modifier = Modifier.weight(1f),
                                )
                                MenuTileButton(
                                    label = stringResource(R.string.menu_certificates),
                                    subtitle = "$earnedCertificatesCount / 50 Earned",
                                    icon = Icons.Filled.WorkspacePremium,
                                    accent = CoinGold,
                                    onClick = onCertificates,
                                    testTag = "menu_certificates_button",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            MenuTileButton(
                                label = stringResource(R.string.menu_settings),
                                subtitle = "Controls, Audio & Graphics",
                                icon = Icons.Filled.Settings,
                                accent = TextSecondary,
                                onClick = onSettings,
                                testTag = "menu_settings_button",
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(14.dp))
                            BrandTitleBlock(activeCarName = activeCar.name, nextRoundTitle = "Round ${nextRound.number}: ${nextRound.title}")
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Spacer(modifier = Modifier.height(24.dp))
                            PlayPrimaryButton(roundNumber = nextRound.number, onClick = onPlay)

                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                MenuTileButton(
                                    label = stringResource(R.string.menu_showroom),
                                    subtitle = "12 Vehicles",
                                    icon = Icons.Filled.DirectionsCar,
                                    accent = CoinGold,
                                    onClick = onShowroom,
                                    testTag = "menu_showroom_button",
                                    modifier = Modifier.weight(1f),
                                )
                                MenuTileButton(
                                    label = stringResource(R.string.menu_garage),
                                    subtitle = "Paint & Tune",
                                    icon = Icons.Filled.Build,
                                    accent = EmeraldBright,
                                    onClick = onGarage,
                                    testTag = "menu_garage_button",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                MenuTileButton(
                                    label = stringResource(R.string.menu_missions),
                                    subtitle = "50 Rounds",
                                    icon = Icons.Filled.Flag,
                                    accent = SignalRed,
                                    onClick = onMissions,
                                    testTag = "menu_missions_button",
                                    modifier = Modifier.weight(1f),
                                )
                                MenuTileButton(
                                    label = stringResource(R.string.menu_certificates),
                                    subtitle = "$earnedCertificatesCount / 50 Earned",
                                    icon = Icons.Filled.WorkspacePremium,
                                    accent = CoinGold,
                                    onClick = onCertificates,
                                    testTag = "menu_certificates_button",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            MenuTileButton(
                                label = stringResource(R.string.menu_settings),
                                subtitle = "Driver Name, Controls & Graphics",
                                icon = Icons.Filled.Settings,
                                accent = TextSecondary,
                                onClick = onSettings,
                                testTag = "menu_settings_button",
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandTitleBlock(activeCarName: String, nextRoundTitle: String) {
    Column {
        Surface(
            color = EmeraldDeep.copy(alpha = 0.85f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.6f)),
        ) {
            Text(
                text = "BANGLADESH 2D SIMULATOR",
                style = MaterialTheme.typography.labelSmall,
                color = EmeraldBright,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "DHAKA DRIVE",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 44.sp,
                letterSpacing = 2.sp,
            ),
            color = TextPrimary,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            color = GlassTint,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, SurfaceOutline),
        ) {
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                Text(
                    text = "Active Car: $activeCarName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoinGold,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = nextRoundTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PlayPrimaryButton(roundNumber: Int, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .testTag("menu_play_button"),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = EmeraldBright,
            contentColor = AsphaltBg,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
        contentPadding = PaddingValues(horizontal = 24.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "Play",
            modifier = Modifier.size(32.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "PLAY  •  ROUND $roundNumber",
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
private fun MenuTileButton(
    label: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(74.dp)
            .testTag(testTag),
        color = GlassTint,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.2.dp, SurfaceOutline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(accent.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}
