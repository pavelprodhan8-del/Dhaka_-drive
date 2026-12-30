package com.example.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProfileEntity
import com.example.game.CameraMode
import com.example.game.ControlMode
import com.example.game.GameAudio
import com.example.game.GameCatalog
import com.example.game.GameEngine
import com.example.game.GraphicsQuality
import com.example.game.HudSnapshot
import com.example.game.OwnedCarSnapshot
import com.example.game.RoadSceneRenderer.renderScene
import com.example.game.RoundEndReason
import com.example.game.SignalLight
import com.example.game.TrafficType
import com.example.game.rememberVehicleSprites
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.FuelAmber
import com.example.ui.theme.GlassTint
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.PoliceBlue
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.atan2

@Composable
fun GameplayScreen(
    roundNumber: Int,
    sessionId: Int = 0,
    profile: PlayerProfileEntity,
    ownedCar: OwnedCarSnapshot,
    onRoundComplete: (
        roundNumber: Int,
        distanceMeters: Int,
        collectedCoins: Int,
        timeSeconds: Int,
        violationsCount: Int,
        damagePercent: Float,
        fuelPercent: Float,
        carId: String,
    ) -> Unit,
    onFineOrFuelDeduct: (Int) -> Unit,
    onSaveCondition: (String, Float, Float) -> Unit,
    onEmergencyRecover: () -> Unit,
    onExitToMenu: () -> Unit,
    onRestart: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity

    // Lock landscape orientation strictly during Gameplay
    DisposableEffect(Unit) {
        val originalOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose {
            activity?.requestedOrientation = originalOrientation
        }
    }

    val audio = remember { GameAudio(context) }
    val sprites = rememberVehicleSprites(context)
    DisposableEffect(Unit) {
        audio.startEngineAudio()
        onDispose { audio.release() }
    }

    val roundSpec = remember(roundNumber) { GameCatalog.roundByNumber(roundNumber) }
    val carSpec = remember(ownedCar.carId) { GameCatalog.carById(ownedCar.carId) }
    val paintSpec = remember(ownedCar.paintIndex) { GameCatalog.paintByIndex(ownedCar.paintIndex) }
    val wheelStyle = remember(ownedCar.wheelIndex) { GameCatalog.wheelByIndex(ownedCar.wheelIndex) }
    val controlMode = remember(profile.controlMode) {
        runCatching { ControlMode.valueOf(profile.controlMode) }.getOrDefault(ControlMode.WHEEL)
    }
    val graphicsQuality = remember(profile.graphicsQuality) {
        runCatching { GraphicsQuality.valueOf(profile.graphicsQuality) }.getOrDefault(GraphicsQuality.HIGH)
    }

    val engine = remember(roundNumber, ownedCar.carId, sessionId) {
        GameEngine(round = roundSpec, carSpec = carSpec, ownedCar = ownedCar)
    }

    var frameTick by remember(sessionId) { mutableLongStateOf(0L) }
    var hud by remember(sessionId) { mutableStateOf(engine.snapshotHud()) }
    var cameraMode by remember { mutableStateOf(CameraMode.CHASE) }
    var isPaused by remember(sessionId) { mutableStateOf(false) }
    var wheelAngleDeg by remember(sessionId) { mutableFloatStateOf(0f) }
    var arrowLeftHeld by remember(sessionId) { mutableStateOf(false) }
    var arrowRightHeld by remember(sessionId) { mutableStateOf(false) }
    var completionDispatched by remember(sessionId) { mutableStateOf(false) }

    BackHandler {
        isPaused = !isPaused
        engine.isPaused = isPaused
    }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        var hudAccum = 0f
        while (true) {
            withFrameNanos { nanos ->
                val dt = if (lastNanos == 0L) 0.016f else ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos

                if (controlMode == ControlMode.ARROWS) {
                    engine.steerInput = when {
                        arrowLeftHeld && !arrowRightHeld -> -1f
                        arrowRightHeld && !arrowLeftHeld -> 1f
                        else -> 0f
                    }
                } else {
                    engine.steerInput = (wheelAngleDeg / 68f).coerceIn(-1f, 1f)
                }

                engine.update(dt)

                // Drive live RPM-reactive engine sound, gear shifts, nitro roar, tire screech & siren
                audio.updateDrivingState(
                    speedKmh = engine.speedKmh,
                    gasPressed = engine.gasPressed,
                    brakePressed = engine.brakePressed,
                    nitroPressed = engine.nitroPressed,
                    policeChase = engine.isPoliceChase,
                    soundEnabled = profile.soundEnabled,
                    isPaused = isPaused || engine.endReason != null,
                )

                // Handle audio & coin fine side effects
                if (engine.evtCoin) {
                    engine.evtCoin = false
                    audio.playCoin(profile.soundEnabled)
                }
                if (engine.evtCrash) {
                    engine.evtCrash = false
                    audio.playCrash(profile.soundEnabled, profile.vibrationEnabled)
                }
                if (engine.evtPolice) {
                    engine.evtPolice = false
                    audio.playPoliceAlert(profile.soundEnabled, profile.vibrationEnabled)
                }
                if (engine.pendingFineCallback > 0) {
                    val fine = engine.pendingFineCallback
                    engine.pendingFineCallback = 0
                    onFineOrFuelDeduct(fine)
                }
                if (engine.evtWin && !completionDispatched) {
                    engine.evtWin = false
                    completionDispatched = true
                    audio.playWin(profile.soundEnabled, profile.vibrationEnabled)
                    onRoundComplete(
                        roundNumber,
                        roundSpec.distanceTargetMeters,
                        engine.sessionCoins,
                        engine.elapsedSec.toInt().coerceAtLeast(1),
                        engine.violationsCount,
                        engine.damagePercent,
                        engine.fuelPercent,
                        carSpec.id,
                    )
                }

                frameTick = nanos
                hudAccum += dt
                if (hudAccum >= 0.08f || engine.endReason != null) {
                    hudAccum = 0f
                    hud = engine.snapshotHud()
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBg),
    ) {
        // 1. Full-bleed Ultra-Realistic 2D Perspective Driving Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read frameTick so Canvas redraws smoothly every frame
            if (frameTick >= 0L) {
                renderScene(
                    engine = engine,
                    sprites = sprites,
                    paint = paintSpec,
                    cameraMode = cameraMode,
                    quality = graphicsQuality,
                )
            }
        }

        // 2. HUD Overlay respecting safe cutouts
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // --- TOP BAR ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Left: Speedometer + Fuel + Damage
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    SpeedometerMini(speedKmh = hud.speedKmh)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        HudMiniBar(
                            label = if (hud.isLowFuel) "LOW FUEL" else "FUEL",
                            value = hud.fuelPercent / 100f,
                            color = if (hud.isLowFuel) SignalRed else FuelAmber,
                        )
                        HudMiniBar(
                            label = "HP ${(100f - hud.damagePercent).toInt()}%",
                            value = (100f - hud.damagePercent) / 100f,
                            color = if (hud.damagePercent > 60f) SignalRed else EmeraldBright,
                        )
                    }
                }

                // Center: Distance Progress + Timer + Signal Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.width(210.dp),
                ) {
                    Surface(
                        color = GlassTint,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SurfaceOutline),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    "R${roundSpec.number}  ${hud.distanceMeters}/${hud.targetDistanceMeters}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "${hud.remainingTimeSec}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hud.remainingTimeSec < 15) SignalRed else CoinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(SurfaceCard),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((hud.distanceMeters.toFloat() / hud.targetDistanceMeters.coerceAtLeast(1)).coerceIn(0f, 1f))
                                        .height(5.dp)
                                        .background(EmeraldBright),
                                )
                            }
                        }
                    }

                    // Signal ahead alert badge
                    if (hud.upcomingSignalLight != null && hud.upcomingSignalMeters in 1..120) {
                        val sigColor = when (hud.upcomingSignalLight) {
                            SignalLight.RED -> SignalRed
                            SignalLight.YELLOW -> CoinGold
                            SignalLight.GREEN -> EmeraldBright
                            null -> EmeraldBright
                        }
                        Surface(
                            color = GlassTint,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, sigColor),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Box(modifier = Modifier.size(8.dp).background(sigColor, CircleShape))
                                Text(
                                    text = "${hud.upcomingSignalLight?.name} ${hud.upcomingSignalMeters}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }

                // Right: Coins + Mini-Map + Pause
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Surface(
                            color = GlassTint,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.7f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                                Text("+${hud.sessionCoins}", style = MaterialTheme.typography.labelLarge, color = CoinGold, fontSize = 12.sp)
                            }
                        }
                        MiniMapStrip(hud = hud)
                    }
                    Surface(
                        color = GlassTint,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, SurfaceOutline),
                    ) {
                        IconButton(
                            onClick = {
                                isPaused = true
                                engine.isPaused = true
                            },
                            modifier = Modifier.testTag("gameplay_pause_button"),
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = "Pause", tint = TextPrimary)
                        }
                    }
                }
            }

            // --- CENTER ALERTS / REFUEL PROMPT ---
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (engine.elapsedSec < 4.2f) {
                    Surface(
                        color = GlassTint,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, roundSpec.roadAccentColor),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "STAGE ${roundSpec.number}  •  ${roundSpec.roadName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${roundSpec.landmarkName} (${roundSpec.bridgeStyle.displayName})",
                                style = MaterialTheme.typography.labelSmall,
                                color = roundSpec.roadAccentColor,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
                if (hud.isWrongSide) {
                    Surface(
                        color = SignalRed.copy(alpha = 0.9f),
                        shape = CircleShape,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("WRONG SIDE! MOVE RIGHT", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
                if (hud.isPoliceChase) {
                    Surface(
                        color = GlassTint,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, PoliceBlue),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp).width(220.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("POLICE CHASE — DRIVE FAST!", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8AB4FF), fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(modifier = Modifier.fillMaxWidth().height(5.dp).background(SurfaceCard, RoundedCornerShape(3.dp))) {
                                Box(modifier = Modifier.fillMaxWidth(hud.policeChaseProgress).height(5.dp).background(SignalRed, RoundedCornerShape(3.dp)))
                            }
                        }
                    }
                }
                if (hud.nearbyFuelStation) {
                    val fuelCost = GameCatalog.refuelCost(hud.fuelPercent).coerceAtLeast(30)
                    Button(
                        onClick = {
                            if (engine.refuelAtStation()) {
                                onFineOrFuelDeduct(fuelCost)
                                audio.playRefuel(profile.soundEnabled)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = FuelAmber, contentColor = AsphaltBg),
                        shape = CircleShape,
                        modifier = Modifier.height(48.dp).testTag("station_refuel_button"),
                    ) {
                        Icon(Icons.Filled.LocalGasStation, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PETROL/CNG  •  REFUEL ($fuelCost C)", style = MaterialTheme.typography.labelLarge)
                    }
                }
                if (hud.toastMessage != null) {
                    Surface(
                        color = GlassTint,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.6f)),
                    ) {
                        Text(
                            text = hud.toastMessage ?: "",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // --- BOTTOM DRIVING CONTROLS ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                // Left: Steering Wheel (or Arrows) + Camera / Horn / Police
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (controlMode == ControlMode.WHEEL) {
                        InteractiveSteeringWheel(
                            angleDeg = wheelAngleDeg,
                            onAngleChange = { wheelAngleDeg = it },
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            HoldPadButton(
                                icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Steer Left",
                                containerColor = GlassTint,
                                activeColor = EmeraldBright,
                                onHoldChange = { arrowLeftHeld = it },
                                testTag = "steer_left_button",
                            )
                            HoldPadButton(
                                icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Steer Right",
                                containerColor = GlassTint,
                                activeColor = EmeraldBright,
                                onHoldChange = { arrowRightHeld = it },
                                testTag = "steer_right_button",
                            )
                        }
                    }

                    // Utility trio: Camera, Horn, Police Alert
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        UtilityCircleButton(
                            icon = Icons.Filled.Videocam,
                            contentDescription = "Change camera",
                            tint = TextPrimary,
                            borderColor = SurfaceOutline,
                            onClick = {
                                cameraMode = CameraMode.entries[(cameraMode.ordinal + 1) % CameraMode.entries.size]
                                engine.showToast("Camera: ${cameraMode.displayName}")
                            },
                            testTag = "gameplay_camera_button",
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HoldCircleHornButton(
                                soundEnabled = profile.soundEnabled,
                                onPressStart = {
                                    engine.triggerHorn()
                                    audio.setHornHeld(true, profile.soundEnabled)
                                },
                                onPressEnd = {
                                    audio.setHornHeld(false, profile.soundEnabled)
                                },
                            )
                            UtilityCircleButton(
                                icon = Icons.Filled.LocalPolice,
                                contentDescription = "Police status",
                                tint = if (hud.isPoliceChase) SignalRed else Color(0xFF64B5F6),
                                borderColor = if (hud.isPoliceChase) SignalRed else PoliceBlue,
                                onClick = { engine.triggerPoliceAlertCheck() },
                                testTag = "gameplay_police_button",
                            )
                        }
                    }
                }

                // Right: Nitro + Brake Pedal + Gas Pedal
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(52.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(SurfaceCard),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((hud.nitroPercent / 100f).coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .background(NitroCyan),
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        PedalButton(
                            label = "NOS",
                            accent = NitroCyan,
                            widthDp = 60,
                            heightDp = 68,
                            onHoldChange = { engine.nitroPressed = it },
                            testTag = "gameplay_nitro_button",
                            icon = Icons.Filled.Bolt,
                        )
                    }
                    PedalButton(
                        label = "BRAKE",
                        accent = SignalRed,
                        widthDp = 70,
                        heightDp = 82,
                        onHoldChange = { engine.brakePressed = it },
                        testTag = "gameplay_brake_button",
                    )
                    PedalButton(
                        label = "GAS",
                        accent = EmeraldBright,
                        widthDp = 78,
                        heightDp = 104,
                        onHoldChange = { engine.gasPressed = it },
                        testTag = "gameplay_gas_button",
                    )
                }
            }
        }
    }

    // Pause Dialog
    if (isPaused && hud.endReason == null) {
        Dialog(onDismissRequest = {
            isPaused = false
            engine.isPaused = false
        }) {
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, EmeraldBright.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("PAUSED", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text("Round ${roundSpec.number}: ${roundSpec.title}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    Button(
                        onClick = {
                            isPaused = false
                            engine.isPaused = false
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                    ) {
                        Text("RESUME", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = {
                            onSaveCondition(carSpec.id, engine.fuelPercent, engine.damagePercent)
                            onRestart()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        Text("RESTART ROUND", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                    OutlinedButton(
                        onClick = {
                            onSaveCondition(carSpec.id, engine.fuelPercent, engine.damagePercent)
                            onExitToMenu()
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        Text("MAIN MENU", style = MaterialTheme.typography.labelLarge, color = SignalRed)
                    }
                }
            }
        }
    }

    // Round Failed Dialog (Out of Fuel / Wrecked / Time Up)
    val failReason = hud.endReason
    if (failReason != null && failReason != RoundEndReason.COMPLETED) {
        val (title, desc) = when (failReason) {
            RoundEndReason.OUT_OF_FUEL -> "OUT OF FUEL" to "Stop at Padma Petrol / CNG stations or refuel in the Garage before driving!"
            RoundEndReason.CAR_WRECKED -> "CAR DAMAGED" to "Too many collisions! Repair your vehicle to continue driving."
            RoundEndReason.TIME_UP -> "TIME'S UP" to "Use Gas & Nitro wisely to reach ${roundSpec.distanceTargetMeters}m in time."
            RoundEndReason.COMPLETED -> "" to ""
        }
        Dialog(onDismissRequest = {}) {
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.5.dp, SignalRed),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(title, style = MaterialTheme.typography.headlineMedium, color = SignalRed)
                    Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, textAlign = TextAlign.Center)
                    Button(
                        onClick = onEmergencyRecover,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("retry_round_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBright, contentColor = AsphaltBg),
                    ) {
                        Icon(Icons.Filled.Build, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("RECOVER & RETRY", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = {
                            onSaveCondition(carSpec.id, engine.fuelPercent, engine.damagePercent)
                            onExitToMenu()
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Text("MAIN MENU", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedometerMini(speedKmh: Int) {
    Surface(
        color = GlassTint,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.2.dp, EmeraldBright.copy(alpha = 0.65f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "$speedKmh",
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "KM/H",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = EmeraldBright,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HudMiniBar(label: String, value: Float, color: Color) {
    Surface(
        color = GlassTint,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, SurfaceOutline),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp).width(78.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = color, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Box(modifier = Modifier.fillMaxWidth().height(5.dp).background(SurfaceCard, RoundedCornerShape(3.dp))) {
                Box(modifier = Modifier.fillMaxWidth(value.coerceIn(0f, 1f)).height(5.dp).background(color, RoundedCornerShape(3.dp)))
            }
        }
    }
}

@Composable
private fun MiniMapStrip(hud: HudSnapshot) {
    Surface(
        color = GlassTint,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, SurfaceOutline),
    ) {
        Canvas(
            modifier = Modifier
                .width(64.dp)
                .height(68.dp)
                .padding(4.dp),
        ) {
            // Road background
            drawRect(Color(0xFF283034), Offset(size.width * 0.14f, 0f), Size(size.width * 0.72f, size.height))
            // Center yellow divider
            drawLine(
                Color(0xFFF5B700),
                Offset(size.width * 0.5f, 0f),
                Offset(size.width * 0.5f, size.height),
                strokeWidth = 1.5f,
            )
            // Traffic blips
            hud.miniMapVehicles.forEach { (laneX, ahead, type) ->
                val ny = 1f - ((ahead + 10f) / 150f).coerceIn(0f, 1f)
                val nx = 0.5f + laneX * 0.30f
                val dotColor = if (type == TrafficType.POLICE) PoliceBlue else SignalRed
                drawCircle(dotColor, radius = 2.6f, center = Offset(size.width * nx, size.height * ny))
            }
            // Fuel station dot
            hud.miniMapFuelMeters?.let { fm ->
                if (fm in 0f..140f) {
                    val ny = 1f - ((fm + 10f) / 150f).coerceIn(0f, 1f)
                    drawCircle(FuelAmber, radius = 4f, center = Offset(size.width * 0.90f, size.height * ny))
                }
            }
            // Player dot near bottom
            drawCircle(EmeraldBright, radius = 4f, center = Offset(size.width * 0.65f, size.height * 0.88f))
        }
    }
}

@Composable
private fun InteractiveSteeringWheel(
    angleDeg: Float,
    onAngleChange: (Float) -> Unit,
) {
    Surface(
        color = Color(0x660B1110),
        shape = CircleShape,
        modifier = Modifier
            .size(116.dp)
            .testTag("steering_wheel")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    var prevAngle = atan2((down.position.y - cy).toDouble(), (down.position.x - cx).toDouble()) * (180.0 / PI)
                    var current = 0f
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        val nowAngle = atan2((change.position.y - cy).toDouble(), (change.position.x - cx).toDouble()) * (180.0 / PI)
                        var delta = (nowAngle - prevAngle).toFloat()
                        if (delta > 180f) delta -= 360f
                        if (delta < -180f) delta += 360f
                        prevAngle = nowAngle
                        current = (current + delta).coerceIn(-75f, 75f)
                        onAngleChange(current)
                        change.consume()
                    }
                    onAngleChange(0f)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val r = size.minDimension / 2f - 4f
            val c = center
            rotate(degrees = angleDeg, pivot = c) {
                // Outer leather rim
                drawCircle(Color(0xFF1D2225), radius = r, center = c, style = Stroke(width = 16f))
                drawCircle(Color(0xFF3E484D), radius = r + 5f, center = c, style = Stroke(width = 2f))
                // Top center marker (Dhaka red stripe)
                drawLine(SignalRed, Offset(c.x, c.y - r - 6f), Offset(c.x, c.y - r + 8f), strokeWidth = 7f, cap = StrokeCap.Round)
                // Spokes
                drawLine(Color(0xFF4F5C62), Offset(c.x - r + 6f, c.y + 4f), Offset(c.x + r - 6f, c.y + 4f), strokeWidth = 10f)
                drawLine(Color(0xFF4F5C62), Offset(c.x, c.y), Offset(c.x, c.y + r - 6f), strokeWidth = 12f)
                // Center hub
                drawCircle(Color(0xFF12181A), radius = r * 0.30f, center = c)
                drawCircle(EmeraldBright, radius = r * 0.30f, center = c, style = Stroke(width = 2.5f))
                drawCircle(CoinGold, radius = r * 0.08f, center = c)
            }
        }
    }
}

@Composable
private fun HoldPadButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    containerColor: Color,
    activeColor: Color,
    onHoldChange: (Boolean) -> Unit,
    testTag: String,
) {
    var held by remember { mutableStateOf(false) }
    Surface(
        color = if (held) activeColor.copy(alpha = 0.85f) else containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (held) activeColor else SurfaceOutline),
        modifier = Modifier
            .size(64.dp)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    held = true
                    onHoldChange(true)
                    waitForUpOrCancellation()
                    held = false
                    onHoldChange(false)
                }
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = if (held) AsphaltBg else TextPrimary, modifier = Modifier.size(34.dp))
        }
    }
}

@Composable
private fun UtilityCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = GlassTint,
        shape = CircleShape,
        border = BorderStroke(1.2.dp, borderColor),
    ) {
        IconButton(onClick = onClick, modifier = Modifier.testTag(testTag)) {
            Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun PedalButton(
    label: String,
    accent: Color,
    widthDp: Int,
    heightDp: Int,
    onHoldChange: (Boolean) -> Unit,
    testTag: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    var held by remember { mutableStateOf(false) }
    Surface(
        color = if (held) accent.copy(alpha = 0.90f) else Color(0xCC17211F),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, accent),
        modifier = Modifier
            .width(widthDp.dp)
            .height(heightDp.dp)
            .testTag(testTag)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    held = true
                    onHoldChange(true)
                    waitForUpOrCancellation()
                    held = false
                    onHoldChange(false)
                }
            },
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = label, tint = if (held) AsphaltBg else accent, modifier = Modifier.size(24.dp))
            } else {
                // Realistic pedal grip grooves
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.68f)
                            .height(4.dp)
                            .background(if (held) AsphaltBg.copy(alpha = 0.4f) else accent.copy(alpha = 0.4f), RoundedCornerShape(2.dp)),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (held) AsphaltBg else TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun HoldCircleHornButton(
    soundEnabled: Boolean,
    onPressStart: () -> Unit,
    onPressEnd: () -> Unit,
) {
    var held by remember { mutableStateOf(false) }
    Surface(
        color = if (held) CoinGold else GlassTint,
        shape = CircleShape,
        border = BorderStroke(1.5.dp, CoinGold.copy(alpha = if (soundEnabled) 0.9f else 0.45f)),
        modifier = Modifier
            .size(48.dp)
            .testTag("gameplay_horn_button")
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    held = true
                    onPressStart()
                    waitForUpOrCancellation()
                    held = false
                    onPressEnd()
                }
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Filled.Campaign,
                contentDescription = "Hold for car horn",
                tint = if (held) AsphaltBg else CoinGold,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

