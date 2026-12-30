package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.OwnedCarEntity
import com.example.data.PlayerProfileEntity
import com.example.game.CarTier
import com.example.game.GameCatalog
import com.example.game.VehicleArt.drawShowroomVehicle
import com.example.game.rememberVehicleSprites
import androidx.compose.ui.platform.LocalContext
import com.example.ui.theme.AsphaltBg
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.GlassTint
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.SignalRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceOutline
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ShowroomScreen(
    profile: PlayerProfileEntity,
    ownedCars: List<OwnedCarEntity>,
    onBuyOrSelect: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sprites = rememberVehicleSprites(context)
    val cars = GameCatalog.cars
    val initialIndex = cars.indexOfFirst { it.id == profile.selectedCarId }.coerceAtLeast(0)
    var index by remember { mutableIntStateOf(initialIndex) }
    val car = cars[index]
    val ownedEntity = ownedCars.find { it.carId == car.id }
    val isOwned = ownedEntity != null
    val isEquipped = profile.selectedCarId == car.id
    val paint = GameCatalog.paintByIndex(ownedEntity?.paintIndex ?: car.defaultPaintIndex)
    val wheelStyle = GameCatalog.wheelByIndex(ownedEntity?.wheelIndex ?: 0)
    val canAfford = profile.coins >= car.price

    val infiniteTransition = rememberInfiniteTransition(label = "showroom_wheel")
    val shimmerWheel by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "wheel_spin",
    )

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_showroom_bg_1798569398764)
    } else null

    Box(modifier = Modifier.fillMaxSize().background(AsphaltBg)) {
        AsyncImage(
            model = R.drawable.img_showroom_bg_1798569398764,
            contentDescription = "Car showroom interior",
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
                        colors = listOf(Color(0xB8081210), Color(0x33081210), Color(0xE0081210)),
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
                    title = "CAR SHOWROOM",
                    coins = profile.coins,
                    onBack = onBack,
                )

                // Tier quick-indicator badge row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = tierColor(car.tier).copy(alpha = 0.2f),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, tierColor(car.tier)),
                    ) {
                        Text(
                            text = car.tier.displayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = tierColor(car.tier),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = "${index + 1} / ${cars.size}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                }

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Left: Car preview + Left/Right arrows
                        Box(
                            modifier = Modifier
                                .weight(1.25f)
                                .fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            ShowroomCarStage(
                                car = car,
                                sprite = sprites.showroomSpriteFor(car.bodyStyle),
                                paint = paint,
                                wheelStyle = wheelStyle,
                                ownedEntity = ownedEntity,
                                onPrev = { index = (index - 1 + cars.size) % cars.size },
                                onNext = { index = (index + 1) % cars.size },
                            )
                        }

                        // Right: Specs & BUY button
                        ShowroomInfoCard(
                            carName = car.name,
                            subtitle = car.subtitle,
                            price = car.price,
                            isOwned = isOwned,
                            isEquipped = isEquipped,
                            canAfford = canAfford,
                            topSpeedKmh = GameCatalog.effectiveTopSpeedKmh(car, ownedEntity?.engineLevel ?: 1).toInt(),
                            accelProgress = GameCatalog.effectiveAcceleration(car, ownedEntity?.engineLevel ?: 1),
                            fuelEfficiency = car.fuelEfficiency,
                            braking = GameCatalog.effectiveBraking(car, ownedEntity?.brakeLevel ?: 1),
                            onAction = { onBuyOrSelect(car.id) },
                            modifier = Modifier.weight(0.95f),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            ShowroomCarStage(
                                car = car,
                                sprite = sprites.showroomSpriteFor(car.bodyStyle),
                                paint = paint,
                                wheelStyle = wheelStyle,
                                ownedEntity = ownedEntity,
                                onPrev = { index = (index - 1 + cars.size) % cars.size },
                                onNext = { index = (index + 1) % cars.size },
                            )
                        }

                        ShowroomInfoCard(
                            carName = car.name,
                            subtitle = car.subtitle,
                            price = car.price,
                            isOwned = isOwned,
                            isEquipped = isEquipped,
                            canAfford = canAfford,
                            topSpeedKmh = GameCatalog.effectiveTopSpeedKmh(car, ownedEntity?.engineLevel ?: 1).toInt(),
                            accelProgress = GameCatalog.effectiveAcceleration(car, ownedEntity?.engineLevel ?: 1),
                            fuelEfficiency = car.fuelEfficiency,
                            braking = GameCatalog.effectiveBraking(car, ownedEntity?.brakeLevel ?: 1),
                            onAction = { onBuyOrSelect(car.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowroomCarStage(
    car: com.example.game.CarSpec,
    sprite: androidx.compose.ui.graphics.ImageBitmap,
    paint: com.example.game.PaintSpec,
    wheelStyle: com.example.game.WheelStyle,
    ownedEntity: OwnedCarEntity?,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawShowroomVehicle(
                sprite = sprite,
                spec = car,
                paint = paint,
                wheelStyle = wheelStyle,
                nitroLevel = ownedEntity?.nitroLevel ?: 1,
                damagePercent = ownedEntity?.damagePercent ?: 0f,
                centerX = size.width * 0.5f,
                groundY = size.height * 0.72f,
                maxWidth = size.width * 0.80f,
                maxHeight = size.height * 0.58f,
            )
        }

        // Left navigation button
        Surface(
            color = GlassTint,
            shape = CircleShape,
            border = BorderStroke(1.dp, SurfaceOutline),
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            IconButton(
                onClick = onPrev,
                modifier = Modifier.testTag("showroom_prev_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous car",
                    tint = TextPrimary,
                    modifier = Modifier.size(30.dp),
                )
            }
        }

        // Right navigation button
        Surface(
            color = GlassTint,
            shape = CircleShape,
            border = BorderStroke(1.dp, SurfaceOutline),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            IconButton(
                onClick = onNext,
                modifier = Modifier.testTag("showroom_next_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next car",
                    tint = TextPrimary,
                    modifier = Modifier.size(30.dp),
                )
            }
        }

        // Price tag directly below vehicle
        Surface(
            color = GlassTint,
            shape = CircleShape,
            border = BorderStroke(1.2.dp, CoinGold.copy(alpha = 0.8f)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.MonetizationOn,
                    contentDescription = null,
                    tint = CoinGold,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (car.price == 0) "STARTER CAR" else "${formatCoins(car.price)} COINS",
                    style = MaterialTheme.typography.labelLarge,
                    color = CoinGold,
                )
            }
        }
    }
}

@Composable
private fun ShowroomInfoCard(
    carName: String,
    subtitle: String,
    price: Int,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    topSpeedKmh: Int,
    accelProgress: Float,
    fuelEfficiency: Float,
    braking: Float,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = GlassTint,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, SurfaceOutline),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = carName,
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                maxLines = 1,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                maxLines = 2,
            )
            StatBarRow("TOP SPEED", "$topSpeedKmh KM/H", topSpeedKmh / 360f, EmeraldBright)
            StatBarRow("ACCELERATION", "${(accelProgress * 100).toInt()}%", accelProgress / 1.25f, NitroCyan)
            StatBarRow("FUEL EFFICIENCY", "${(fuelEfficiency * 100).toInt()}%", fuelEfficiency, CoinGold)
            StatBarRow("BRAKING", "${(braking * 100).toInt()}%", braking / 1.3f, SignalRed)

            Spacer(modifier = Modifier.height(2.dp))
            Button(
                onClick = onAction,
                enabled = isOwned || canAfford,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("showroom_buy_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isEquipped -> SurfaceCard
                        isOwned -> EmeraldBright
                        else -> CoinGold
                    },
                    contentColor = if (isEquipped) EmeraldBright else AsphaltBg,
                ),
            ) {
                if (isEquipped) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("EQUIPPED", style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
                } else if (isOwned) {
                    Text("EQUIP CAR", style = MaterialTheme.typography.labelLarge, fontSize = 16.sp)
                } else {
                    Text(
                        text = if (canAfford) "BUY  •  ${formatCoins(price)} COINS" else "NEED ${formatCoins(price)} COINS",
                        style = MaterialTheme.typography.labelLarge,
                        fontSize = 15.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

private fun tierColor(tier: CarTier): Color = when (tier) {
    CarTier.ECONOMY -> EmeraldBright
    CarTier.MID_RANGE -> NitroCyan
    CarTier.SUV -> Color(0xFFFF9F1C)
    CarTier.LUXURY -> Color(0xFFD6A000)
    CarTier.SPORTS -> SignalRed
    CarTier.SUPERCAR -> Color(0xFFFF52A2)
}
