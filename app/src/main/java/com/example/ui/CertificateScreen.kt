package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.PlayerProfileEntity
import com.example.data.RoundCertificateEntity
import com.example.game.GameCatalog
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.Parchment
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CertificateScreen(
    certificate: RoundCertificateEntity,
    fromGameplay: Boolean,
    onNextRound: (Int) -> Unit,
    onMainMenu: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val roundSpec = GameCatalog.roundByNumber(certificate.roundNumber)
    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(certificate.completedAtMillis))
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_certificate_seal_1798569400715)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(EmeraldDeep, AsphaltBg)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Ornate Parchment Digital Certificate Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Parchment),
            ) {
                // Guilloche double border & corner accents drawn on Canvas
                Canvas(modifier = Modifier.matchParentSize()) {
                    val pad = 10.dp.toPx()
                    val innerPad = 17.dp.toPx()
                    drawRect(
                        color = EmeraldPrimary,
                        topLeft = Offset(pad, pad),
                        size = Size(size.width - pad * 2, size.height - pad * 2),
                        style = Stroke(width = 3.5.dp.toPx()),
                    )
                    drawRect(
                        color = ParchmentBorder,
                        topLeft = Offset(innerPad, innerPad),
                        size = Size(size.width - innerPad * 2, size.height - innerPad * 2),
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                    // Corner diamond accents
                    val corners = listOf(
                        Offset(pad + 6f, pad + 6f),
                        Offset(size.width - pad - 6f, pad + 6f),
                        Offset(pad + 6f, size.height - pad - 6f),
                        Offset(size.width - pad - 6f, size.height - pad - 6f),
                    )
                    corners.forEach { c ->
                        drawCircle(CoinGoldDark, radius = 6.dp.toPx(), center = c)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Header academy ribbon
                    Text(
                        text = stringResource(R.string.certificate_academy).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.certificate_heading),
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = ParchmentInk,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Embossed gold & emerald seal medallion
                    AsyncImage(
                        model = R.drawable.img_certificate_seal_1798569400715,
                        contentDescription = "Official driving completion seal",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(90.dp).clip(CircleShape),
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "This proudly certifies that",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentInk.copy(alpha = 0.72f),
                    )
                    Text(
                        text = certificate.playerName,
                        fontFamily = PlayfairDisplayFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = EmeraldPrimary,
                        textAlign = TextAlign.Center,
                    )
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(1.5.dp)
                            .background(ParchmentBorder),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "has successfully completed Round ${certificate.roundNumber}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ParchmentInk.copy(alpha = 0.85f),
                    )
                    Text(
                        text = roundSpec.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = ParchmentInk,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    // Status pill + stars
                    Surface(
                        color = EmeraldPrimary,
                        shape = CircleShape,
                    ) {
                        Text(
                            text = stringResource(R.string.certificate_status_passed),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) { i ->
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = if (i < certificate.stars) CoinGoldDark else ParchmentInk.copy(alpha = 0.2f),
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    // Metrics row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmeraldPrimary.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        CertMetric("DISTANCE", "${certificate.distanceMeters}m")
                        CertMetric("REWARD", "+${formatCoins(certificate.coinsEarned)} C")
                        CertMetric("TIME", "${certificate.bestTimeSeconds}s")
                        CertMetric("VIOLATIONS", "${certificate.violationsCount}")
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Date: $dateStr", style = MaterialTheme.typography.labelSmall, color = ParchmentInk.copy(alpha = 0.65f))
                        Text("Cert ID: BD-R${certificate.roundNumber}", style = MaterialTheme.typography.labelSmall, color = ParchmentInk.copy(alpha = 0.65f))
                    }
                }
            }

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onMainMenu,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("certificate_menu_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, SurfaceOutline),
                ) {
                    Icon(Icons.Filled.Home, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MAIN MENU", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                }

                if (certificate.roundNumber < 50 && fromGameplay) {
                    Button(
                        onClick = { onNextRound(certificate.roundNumber + 1) },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(52.dp)
                            .testTag("certificate_next_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("NEXT ROUND", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CertMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = EmeraldPrimary, fontWeight = FontWeight.Bold)
        Text(value, style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp), color = ParchmentInk, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CertificatesGalleryScreen(
    profile: PlayerProfileEntity,
    certificates: List<RoundCertificateEntity>,
    onInspectCertificate: (Int) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(EmeraldDeep, AsphaltBg, AsphaltBg)))
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeaderBar(
                title = "CERTIFICATES",
                coins = profile.coins,
                onBack = onBack,
            )
            Text(
                text = "Earned ${certificates.size} of 50 official driving certificates",
                style = MaterialTheme.typography.bodyMedium,
                color = CoinGold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )

            if (certificates.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = CoinGold.copy(alpha = 0.5f), modifier = Modifier.size(64.dp))
                        Text("No Certificates Yet", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(
                            "Complete Round 1 to earn your first official Bangladesh Private Driving Certificate!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 156.dp),
                    contentPadding = PaddingValues(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(certificates, key = { it.roundNumber }) { cert ->
                        val spec = GameCatalog.roundByNumber(cert.roundNumber)
                        Surface(
                            color = Parchment,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, ParchmentBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onInspectCertificate(cert.roundNumber) }
                                .testTag("cert_card_${cert.roundNumber}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text("ROUND ${cert.roundNumber}", style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
                                Text(spec.title, style = MaterialTheme.typography.bodyMedium, color = ParchmentInk, fontWeight = FontWeight.Bold, maxLines = 1)
                                Row {
                                    repeat(3) { s ->
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = if (s < cert.stars) CoinGoldDark else ParchmentInk.copy(alpha = 0.2f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Text("+${formatCoins(cert.coinsEarned)} C", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
