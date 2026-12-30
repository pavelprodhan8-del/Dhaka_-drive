package com.example.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.cloud.GoogleAuthHelper
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GlassTint
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onSignedIn: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var isCheckingSaved by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isCheckingSaved = true
        val auto = GoogleAuthHelper.attemptAutoSignIn(context)
        isCheckingSaved = false
        if (auto.isSuccess) {
            onSignedIn()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(AsphaltBg)) {
        AsyncImage(
            model = R.drawable.img_menu_hero_1798569398882,
            contentDescription = "Dhaka Drive hero background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xBB08120F), Color(0x8808120F), Color(0xF008120F)),
                    ),
                ),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                color = GlassTint,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.2.dp, EmeraldBright.copy(alpha = 0.55f)),
                modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        color = EmeraldDeep,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = "CLOUD EDITION  •  50 STAGES",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }

                    Text(
                        text = "DHAKA DRIVE",
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 36.sp, letterSpacing = 1.5.sp),
                        color = TextPrimary,
                    )
                    Text(
                        text = if (isCheckingSaved) {
                            "Checking your saved Gmail to continue automatically without a password..."
                        } else {
                            "Select your Gmail once (no password needed) to auto-save your garage, 50 stages & bridges, and receive direct APK updates."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        AuthFeatureChip(Icons.Filled.CloudDone, "Cloud Save")
                        AuthFeatureChip(Icons.Filled.Leaderboard, "Rankings")
                        AuthFeatureChip(Icons.Filled.SystemUpdate, "Direct APK")
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    if (errorMsg != null) {
                        Surface(
                            color = SignalRed.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SignalRed.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = errorMsg ?: "",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isLoading || isCheckingSaved) return@Button
                            isLoading = true
                            errorMsg = null
                            scope.launch {
                                val res = GoogleAuthHelper.signInWithGoogleButton(context)
                                isLoading = false
                                res.onSuccess {
                                    onSignedIn()
                                }.onFailure { err ->
                                    if (err.message != "Sign-in cancelled") {
                                        errorMsg = err.message ?: "Could not sign in. Please try again."
                                    }
                                }
                            }
                        },
                        enabled = !isLoading && !isCheckingSaved,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                        modifier = Modifier.fillMaxWidth().height(56.dp).testTag("google_sign_in_button"),
                    ) {
                        if (isLoading || isCheckingSaved) {
                            CircularProgressIndicator(
                                color = AsphaltBg,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isCheckingSaved) "AUTO-CHECKING GMAIL..." else "SIGNING IN...",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        } else {
                            Icon(Icons.Filled.DirectionsCar, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CONTINUE WITH GMAIL",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    Text(
                        text = "Auto-continues with your saved Gmail • No password needed",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoinGold.copy(alpha = 0.85f),
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureChip(icon: ImageVector, label: String) {
    Surface(
        color = AsphaltBg.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SurfaceOutline),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = EmeraldBright, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary, fontSize = 10.sp)
        }
    }
}
