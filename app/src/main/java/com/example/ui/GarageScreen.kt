package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OwnedCarEntity
import com.example.data.PlayerProfileEntity
import com.example.game.GameCatalog
import com.example.game.VehicleArt.drawShowroomVehicle
import com.example.game.rememberVehicleSprites
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.FuelAmber
import com.example.ui.theme.GlassTint
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GarageScreen(
    profile: PlayerProfileEntity,
    ownedCar: OwnedCarEntity,
    onBuyPaint: (Int) -> Unit,
    onBuyWheel: (Int) -> Unit,
    onUpgradeEngine: () -> Unit,
    onUpgradeBrake: () -> Unit,
    onUpgradeNitro: () -> Unit,
    onRefuel: () -> Unit,
    onRepair: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val carSpec = GameCatalog.carById(ownedCar.carId)
    val paint = GameCatalog.paintByIndex(ownedCar.paintIndex)
    val wheelStyle = GameCatalog.wheelByIndex(ownedCar.wheelIndex)
    var selectedTab by remember { mutableIntStateOf(0) } // 0 Paint, 1 Wheels, 2 Upgrades, 3 Service

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_garage_bg_1798569399074)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(AsphaltBg)) {
        AsyncImage(
            model = R.drawable.img_garage_bg_1798569399074,
            contentDescription = "Tuning garage bay",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xB808120F), Color(0x3308120F), Color(0xE808120F)),
                    ),
                ),
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isWide = maxWidth > maxHeight

            Column(modifier = Modifier.fillMaxSize()) {
                ScreenHeaderBar(
                    title = "GARAGE",
                    coins = profile.coins,
                    onBack = onBack,
                )

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.1f)
                                .fillMaxSize(),
                        ) {
                            GarageCarPreview(carSpec, paint, wheelStyle, ownedCar)
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            color = GlassTint,
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, SurfaceOutline),
                        ) {
                            GarageControlsColumn(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it },
                                profile = profile,
                                ownedCar = ownedCar,
                                onBuyPaint = onBuyPaint,
                                onBuyWheel = onBuyWheel,
                                onUpgradeEngine = onUpgradeEngine,
                                onUpgradeBrake = onUpgradeBrake,
                                onUpgradeNitro = onUpgradeNitro,
                                onRefuel = onRefuel,
                                onRepair = onRepair,
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.95f),
                        ) {
                            GarageCarPreview(carSpec, paint, wheelStyle, ownedCar)
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1.05f),
                            color = GlassTint,
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                            border = BorderStroke(1.dp, SurfaceOutline),
                        ) {
                            GarageControlsColumn(
                                selectedTab = selectedTab,
                                onSelectTab = { selectedTab = it },
                                profile = profile,
                                ownedCar = ownedCar,
                                onBuyPaint = onBuyPaint,
                                onBuyWheel = onBuyWheel,
                                onUpgradeEngine = onUpgradeEngine,
                                onUpgradeBrake = onUpgradeBrake,
                                onUpgradeNitro = onUpgradeNitro,
                                onRefuel = onRefuel,
                                onRepair = onRepair,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GarageCarPreview(
    carSpec: com.example.game.CarSpec,
    paint: com.example.game.PaintSpec,
    wheelStyle: com.example.game.WheelStyle,
    ownedCar: OwnedCarEntity,
) {
    val context = LocalContext.current
    val sprites = rememberVehicleSprites(context)
    val sprite = sprites.showroomSpriteFor(carSpec.bodyStyle)
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawShowroomVehicle(
                sprite = sprite,
                spec = carSpec,
                paint = paint,
                wheelStyle = wheelStyle,
                nitroLevel = ownedCar.nitroLevel,
                damagePercent = ownedCar.damagePercent,
                centerX = size.width * 0.5f,
                groundY = size.height * 0.74f,
                maxWidth = size.width * 0.80f,
                maxHeight = size.height * 0.60f,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 16.dp, vertical = 4.dp),
        ) {
            Text(
                text = carSpec.name,
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
            )
            Text(
                text = "${paint.name}  •  ${wheelStyle.displayName}",
                style = MaterialTheme.typography.labelSmall,
                color = CoinGold,
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatusChip("FUEL ${ownedCar.fuelPercent.toInt()}%", if (ownedCar.fuelPercent < 30f) SignalRed else FuelAmber)
            StatusChip("HEALTH ${(100f - ownedCar.damagePercent).toInt()}%", if (ownedCar.damagePercent > 50f) SignalRed else EmeraldBright)
        }
    }
}

@Composable
private fun StatusChip(text: String, color: Color) {
    Surface(
        color = AsphaltBg.copy(alpha = 0.8f),
        shape = CircleShape,
        border = BorderStroke(1.dp, color),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun GarageControlsColumn(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    profile: PlayerProfileEntity,
    ownedCar: OwnedCarEntity,
    onBuyPaint: (Int) -> Unit,
    onBuyWheel: (Int) -> Unit,
    onUpgradeEngine: () -> Unit,
    onUpgradeBrake: () -> Unit,
    onUpgradeNitro: () -> Unit,
    onRefuel: () -> Unit,
    onRepair: () -> Unit,
) {
    val tabs = listOf("PAINT", "WHEELS", "UPGRADES", "SERVICE")
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tabs.indices.toList()) { i ->
                FilterChip(
                    selected = selectedTab == i,
                    onClick = { onSelectTab(i) },
                    label = { Text(tabs[i], style = MaterialTheme.typography.labelLarge, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldBright,
                        selectedLabelColor = AsphaltBg,
                        containerColor = SurfaceCard,
                        labelColor = TextSecondary,
                    ),
                    modifier = Modifier.testTag("garage_tab_${tabs[i].lowercase()}"),
                )
            }
        }

        when (selectedTab) {
            0 -> {
                Text("Select Body Paint (12 Finishes)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                ) {
                    items(GameCatalog.paints) { paint ->
                        val active = ownedCar.paintIndex == paint.index
                        Surface(
                            color = SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) EmeraldBright else SurfaceOutline),
                            modifier = Modifier
                                .width(102.dp)
                                .clickable { onBuyPaint(paint.index) }
                                .testTag("paint_option_${paint.index}"),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(paint.highlightColor, paint.primaryColor, paint.shadowColor))),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (active) {
                                        Icon(Icons.Filled.Check, contentDescription = "Applied", tint = AsphaltBg, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Text(paint.name, style = MaterialTheme.typography.labelSmall, color = TextPrimary, maxLines = 1)
                                Text(
                                    text = if (active) "APPLIED" else if (paint.price == 0) "FREE" else "${paint.price} C",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) EmeraldBright else CoinGold,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                Text("Custom Rim Designs (6 Styles)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                GameCatalog.wheels.forEachIndexed { idx, wheel ->
                    val active = ownedCar.wheelIndex == idx
                    Surface(
                        color = SurfaceCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(if (active) 2.dp else 1.dp, if (active) EmeraldBright else SurfaceOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBuyWheel(idx) }
                            .testTag("wheel_option_$idx"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(wheel.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = if (active) "EQUIPPED" else if (wheel.price == 0) "FREE" else "${formatCoins(wheel.price)} Coins",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) EmeraldBright else CoinGold,
                            )
                        }
                    }
                }
            }

            2 -> {
                UpgradeCard(
                    title = "Engine Turbo",
                    subtitle = "Higher top speed & stronger acceleration",
                    level = ownedCar.engineLevel,
                    cost = GameCatalog.engineUpgradeCost(ownedCar.engineLevel),
                    canAfford = profile.coins >= GameCatalog.engineUpgradeCost(ownedCar.engineLevel),
                    accent = EmeraldBright,
                    icon = Icons.Filled.Speed,
                    onUpgrade = onUpgradeEngine,
                    testTag = "upgrade_engine_button",
                )
                UpgradeCard(
                    title = "Carbon Brakes",
                    subtitle = "Shorter stopping distance for red lights & traffic",
                    level = ownedCar.brakeLevel,
                    cost = GameCatalog.brakeUpgradeCost(ownedCar.brakeLevel),
                    canAfford = profile.coins >= GameCatalog.brakeUpgradeCost(ownedCar.brakeLevel),
                    accent = SignalRed,
                    icon = Icons.Filled.Tune,
                    onUpgrade = onUpgradeBrake,
                    testTag = "upgrade_brake_button",
                )
                UpgradeCard(
                    title = "Nitro Boost System",
                    subtitle = "Longer burst duration & faster recharge",
                    level = ownedCar.nitroLevel,
                    cost = GameCatalog.nitroUpgradeCost(ownedCar.nitroLevel),
                    canAfford = profile.coins >= GameCatalog.nitroUpgradeCost(ownedCar.nitroLevel),
                    accent = NitroCyan,
                    icon = Icons.Filled.Build,
                    onUpgrade = onUpgradeNitro,
                    testTag = "upgrade_nitro_button",
                )
            }

            3 -> {
                val fuelCost = GameCatalog.refuelCost(ownedCar.fuelPercent)
                val repairCost = GameCatalog.repairCost(ownedCar.damagePercent)
                ServiceCard(
                    title = "Refill Petrol / CNG Tank",
                    status = "Current: ${ownedCar.fuelPercent.toInt()}%",
                    cost = fuelCost,
                    icon = Icons.Filled.LocalGasStation,
                    accent = FuelAmber,
                    onClick = onRefuel,
                    testTag = "garage_refuel_button",
                )
                ServiceCard(
                    title = "Full Body Repair",
                    status = "Damage: ${ownedCar.damagePercent.toInt()}%",
                    cost = repairCost,
                    icon = Icons.Filled.Build,
                    accent = EmeraldBright,
                    onClick = onRepair,
                    testTag = "garage_repair_button",
                )
            }
        }
    }
}

@Composable
private fun UpgradeCard(
    title: String,
    subtitle: String,
    level: Int,
    cost: Int,
    canAfford: Boolean,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onUpgrade: () -> Unit,
    testTag: String,
) {
    val isMax = level >= GameCatalog.maxUpgradeLevel
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SurfaceOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(accent.copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("$title  •  Lv $level / 5", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 1..5) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (i <= level) accent else SurfaceOutline),
                        )
                    }
                }
            }
            Button(
                onClick = onUpgrade,
                enabled = !isMax && canAfford,
                modifier = Modifier.height(48.dp).testTag(testTag),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoinGold, contentColor = AsphaltBg),
                contentPadding = PaddingValues(horizontal = 12.dp),
            ) {
                Text(if (isMax) "MAX" else "${formatCoins(cost)}", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun ServiceCard(
    title: String,
    status: String,
    cost: Int,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = SurfaceCard,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SurfaceOutline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(30.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(status, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Button(
                onClick = onClick,
                enabled = cost > 0,
                modifier = Modifier.height(48.dp).testTag(testTag),
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = AsphaltBg),
                shape = RoundedCornerShape(12.dp),
            ) {
                Text(if (cost > 0) "${formatCoins(cost)} C" else "FULL", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
