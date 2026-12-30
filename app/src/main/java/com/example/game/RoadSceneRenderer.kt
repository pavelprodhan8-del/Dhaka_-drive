package com.example.game

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import com.example.game.VehicleArt.drawPlayerCarRear
import com.example.game.VehicleArt.drawTrafficVehicle
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

object RoadSceneRenderer {

    private data class WeatherPalette(
        val skyTop: Color,
        val skyHorizon: Color,
        val grassNear: Color,
        val grassFar: Color,
        val asphaltNear: Color,
        val asphaltFar: Color,
        val shoulderColor: Color,
        val hazeColor: Color,
        val isNightLike: Boolean,
        val sunColor: Color,
        val sunHalo: Color,
    )

    private fun paletteFor(weather: WeatherType, env: EnvironmentType): WeatherPalette {
        val nearGround = when (env) {
            EnvironmentType.COASTAL -> Color(0xFFBBA06B)
            EnvironmentType.DHAKA_CITY -> Color(0xFF474C49)
            else -> Color(0xFF2F5632)
        }
        val farGround = when (env) {
            EnvironmentType.COASTAL -> Color(0xFF8C7A58)
            EnvironmentType.DHAKA_CITY -> Color(0xFF333938)
            else -> Color(0xFF234229)
        }
        return when (weather) {
            WeatherType.DAY -> WeatherPalette(
                skyTop = Color(0xFF1F6AB8),
                skyHorizon = Color(0xFFBCE1FA),
                grassNear = nearGround,
                grassFar = farGround,
                asphaltNear = Color(0xFF2D3135),
                asphaltFar = Color(0xFF565E66),
                shoulderColor = Color(0xFF6B6F6C),
                hazeColor = Color(0x55DCECF8),
                isNightLike = false,
                sunColor = Color(0xFFFFF8D6),
                sunHalo = Color(0x55FFE999),
            )
            WeatherType.DUSK -> WeatherPalette(
                skyTop = Color(0xFF22254B),
                skyHorizon = Color(0xFFE88654),
                grassNear = nearGround.copy(red = nearGround.red * 0.68f, green = nearGround.green * 0.62f, blue = nearGround.blue * 0.65f),
                grassFar = farGround.copy(red = farGround.red * 0.65f, green = farGround.green * 0.58f),
                asphaltNear = Color(0xFF20222A),
                asphaltFar = Color(0xFF4B4550),
                shoulderColor = Color(0xFF4A484D),
                hazeColor = Color(0x3BE8925A),
                isNightLike = true,
                sunColor = Color(0xFFFFD07A),
                sunHalo = Color(0x55FF8844),
            )
            WeatherType.NIGHT -> WeatherPalette(
                skyTop = Color(0xFF040812),
                skyHorizon = Color(0xFF182A3E),
                grassNear = Color(0xFF101915),
                grassFar = Color(0xFF0C1414),
                asphaltNear = Color(0xFF14171C),
                asphaltFar = Color(0xFF222830),
                shoulderColor = Color(0xFF262B30),
                hazeColor = Color(0x30101D2E),
                isNightLike = true,
                sunColor = Color(0xFFE8F0FF),
                sunHalo = Color(0x4488AADD),
            )
            WeatherType.RAIN -> WeatherPalette(
                skyTop = Color(0xFF26333D),
                skyHorizon = Color(0xFF6B7E8C),
                grassNear = Color(0xFF22362B),
                grassFar = Color(0xFF2F3F3D),
                asphaltNear = Color(0xFF181D22),
                asphaltFar = Color(0xFF3E4A54),
                shoulderColor = Color(0xFF3B4246),
                hazeColor = Color(0x44607484),
                isNightLike = true,
                sunColor = Color(0xFFC0D0DA),
                sunHalo = Color(0x339AB0C0),
            )
            WeatherType.FOG -> WeatherPalette(
                skyTop = Color(0xFF83949B),
                skyHorizon = Color(0xFFDDE6E5),
                grassNear = Color(0xFF445A4A),
                grassFar = Color(0xFF9EB0A8),
                asphaltNear = Color(0xFF3A4044),
                asphaltFar = Color(0xFF9BA6A6),
                shoulderColor = Color(0xFF6F7574),
                hazeColor = Color(0x77DCE6E5),
                isNightLike = true,
                sunColor = Color(0xFFF4F8F7),
                sunHalo = Color(0x44FFFFFF),
            )
        }
    }

    fun DrawScope.renderScene(
        engine: GameEngine,
        sprites: VehicleSpriteSheet,
        paint: PaintSpec,
        cameraMode: CameraMode,
        quality: GraphicsQuality,
    ) {
        val w = size.width
        val h = size.height
        val pal = paletteFor(engine.round.weather, engine.round.environment)

        val horizonFrac = when (cameraMode) {
            CameraMode.LOW -> 0.43f
            CameraMode.HIGH -> 0.30f
            CameraMode.CHASE -> 0.37f
        }
        val horizonY = h * horizonFrac

        val shakeX = if (engine.cameraShake > 0.01f) sin(engine.elapsedSec * 72f) * engine.cameraShake * 10f else 0f
        val shakeY = if (engine.cameraShake > 0.01f) sin(engine.elapsedSec * 58f) * engine.cameraShake * 7f else 0f

        translate(left = shakeX, top = shakeY) {
            // 1. Atmospheric Sky Gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(pal.skyTop, pal.skyHorizon),
                    startY = 0f,
                    endY = horizonY + 8f,
                ),
                size = Size(w, horizonY + 12f),
            )

            // Soft cloud wisps in daytime / dusk / fog
            if (engine.round.weather != WeatherType.NIGHT) {
                drawClouds(w, horizonY, engine.round.weather, engine.elapsedSec)
            }

            // Sun / Moon orb
            val orbX = w * 0.72f - engine.currentCurve * w * 0.04f
            val orbY = horizonY * (if (engine.round.weather == WeatherType.DUSK) 0.80f else 0.36f)
            val orbR = w * 0.038f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(pal.sunHalo, Color.Transparent),
                    center = Offset(orbX, orbY),
                    radius = orbR * 3.8f,
                ),
                radius = orbR * 3.8f,
                center = Offset(orbX, orbY),
            )
            drawCircle(pal.sunColor, radius = orbR, center = Offset(orbX, orbY))

            // 2. Distant Skyline / Iconic Bangladesh Bridge / Sea / Green Hills
            drawHorizonBackdrop(w, horizonY, engine.round, pal, engine.currentCurve, engine.elapsedSec)

            // 3. Projection Helper
            val roadBottomWidth = w * (when (cameraMode) {
                CameraMode.LOW -> 1.18f
                CameraMode.HIGH -> 0.88f
                CameraMode.CHASE -> 1.04f
            })
            val roadTopWidth = w * 0.055f
            val centerShift = -engine.playerX * w * 0.14f

            fun projectZ(zNorm: Float): Triple<Float, Float, Float> {
                val perspective = (1f - zNorm).pow(1.9f)
                val y = horizonY + (h - horizonY) * perspective
                val roadW = roadTopWidth + (roadBottomWidth - roadTopWidth) * perspective
                val curveOffset = engine.currentCurve * w * 0.15f * zNorm * zNorm
                val cx = w * 0.5f + centerShift * perspective + curveOffset
                return Triple(cx, y, roadW)
            }

            // Ground / verge gradient
            drawRect(
                brush = Brush.verticalGradient(listOf(pal.grassFar, pal.grassNear), horizonY, h),
                topLeft = Offset(0f, horizonY),
                size = Size(w, h - horizonY + 12f),
            )

            // 4. Continuous Realistic Asphalt Highway Surface (NO cartoonish alternating checker stripes!)
            val strips = if (quality == GraphicsQuality.LOW) 28 else 44
            val scrollMeters = engine.roadScrollMeters
            val dashCycle = 12f

            // Build smooth outer road & raised concrete shoulders in one crisp pass
            val roadLeftNear = projectZ(0f).let { it.first - it.third * 0.5f }
            val roadRightNear = projectZ(0f).let { it.first + it.third * 0.5f }
            val roadLeftFar = projectZ(1f).let { it.first - it.third * 0.5f }
            val roadRightFar = projectZ(1f).let { it.first + it.third * 0.5f }

            val asphaltSurface = Path().apply {
                moveTo(roadLeftFar, horizonY)
                for (i in strips downTo 1) {
                    val z = i.toFloat() / strips
                    val (cx, y, rw) = projectZ(z)
                    lineTo(cx - rw * 0.5f, y)
                }
                lineTo(roadLeftNear, h)
                lineTo(roadRightNear, h)
                for (i in 1..strips) {
                    val z = i.toFloat() / strips
                    val (cx, y, rw) = projectZ(z)
                    lineTo(cx + rw * 0.5f, y)
                }
                lineTo(roadRightFar, horizonY)
                close()
            }

            // Realistic depth-graded asphalt body
            drawPath(
                path = asphaltSurface,
                brush = Brush.verticalGradient(
                    colors = listOf(pal.asphaltFar, pal.asphaltNear, pal.asphaltNear.copy(red = pal.asphaltNear.red * 0.90f, green = pal.asphaltNear.green * 0.90f, blue = pal.asphaltNear.blue * 0.90f)),
                    startY = horizonY,
                    endY = h,
                ),
            )

            // Subtle worn dark twin tire tracks along each of the 4 lanes
            val laneTrackFracs = floatArrayOf(-0.40f, -0.30f, -0.19f, -0.09f, 0.09f, 0.19f, 0.30f, 0.40f)
            for (frac in laneTrackFracs) {
                val trackPath = Path()
                for (i in strips downTo 0) {
                    val z = i.toFloat() / strips
                    val (cx, y, rw) = projectZ(z)
                    val x = cx + rw * frac
                    if (i == strips) trackPath.moveTo(x, y) else trackPath.lineTo(x, y)
                }
                drawPath(
                    path = trackPath,
                    color = Color(0x1C000000),
                    style = Stroke(width = if (quality == GraphicsQuality.LOW) 10f else 18f),
                )
            }

            // Realistic scrolling asphalt grain bands, dashed lane markings, concrete curbs & median reflectors
            val bandStep = 1f / strips
            for (i in strips - 1 downTo 0) {
                val z0 = i * bandStep
                val z1 = (i + 1) * bandStep
                val (cx0, y0, rw0) = projectZ(z0)
                val (cx1, y1, rw1) = projectZ(z1)
                val worldZ = scrollMeters + z0 * 145f
                val dashPhase = (worldZ % dashCycle)
                val isDash = dashPhase < 5.2f
                val isJoint = (worldZ % 16f) < 1.3f

                // Very subtle road tar expansion seam for real highway motion cue
                if (isJoint && !pal.isNightLike) {
                    drawLine(
                        color = Color(0x14000000),
                        start = Offset(cx0 - rw0 * 0.49f, y0),
                        end = Offset(cx0 + rw0 * 0.49f, y0),
                        strokeWidth = 1.4f,
                    )
                }

                // Concrete stone shoulder curb edges with stage-specific accent dash
                val curbW0 = (rw0 * 0.036f).coerceAtLeast(1.4f)
                val curbW1 = (rw1 * 0.036f).coerceAtLeast(0.8f)
                val accentCurb = engine.round.roadAccentColor.copy(alpha = if (pal.isNightLike) 0.72f else 0.85f)
                val leftCurbCol = if (isDash) accentCurb else Color(0xFF6B706E)
                val rightCurbCol = leftCurbCol
                drawPath(
                    Path().apply {
                        moveTo(cx1 - rw1 * 0.5f - curbW1, y1)
                        lineTo(cx1 - rw1 * 0.5f, y1)
                        lineTo(cx0 - rw0 * 0.5f, y0 + 1f)
                        lineTo(cx0 - rw0 * 0.5f - curbW0, y0 + 1f)
                        close()
                    },
                    color = leftCurbCol,
                )
                drawPath(
                    Path().apply {
                        moveTo(cx1 + rw1 * 0.5f, y1)
                        lineTo(cx1 + rw1 * 0.5f + curbW1, y1)
                        lineTo(cx0 + rw0 * 0.5f + curbW0, y0 + 1f)
                        lineTo(cx0 + rw0 * 0.5f, y0 + 1f)
                        close()
                    },
                    color = rightCurbCol,
                )

                // Continuous crisp white outer shoulder lines
                drawLine(
                    color = Color(0xCCE6EBE8),
                    start = Offset(cx1 - rw1 * 0.475f, y1),
                    end = Offset(cx0 - rw0 * 0.475f, y0 + 1f),
                    strokeWidth = (rw0 * 0.008f).coerceAtLeast(0.8f),
                )
                drawLine(
                    color = Color(0xCCE6EBE8),
                    start = Offset(cx1 + rw1 * 0.475f, y1),
                    end = Offset(cx0 + rw0 * 0.475f, y0 + 1f),
                    strokeWidth = (rw0 * 0.008f).coerceAtLeast(0.8f),
                )

                // Realistic double yellow center line + subtle raised divider markers (oncoming | legal)
                val divW0 = (rw0 * 0.008f).coerceAtLeast(0.9f)
                val divOffset0 = rw0 * 0.015f
                val divOffset1 = rw1 * 0.015f
                drawLine(
                    color = Color(0xFFE5AE1A),
                    start = Offset(cx1 - divOffset1, y1),
                    end = Offset(cx0 - divOffset0, y0 + 1f),
                    strokeWidth = divW0,
                )
                drawLine(
                    color = Color(0xFFE5AE1A),
                    start = Offset(cx1 + divOffset1, y1),
                    end = Offset(cx0 + divOffset0, y0 + 1f),
                    strokeWidth = divW0,
                )
                if (isDash) {
                    // Cat-eye reflective amber road stud at center divider
                    drawCircle(
                        color = if (pal.isNightLike) Color(0xFFFFD84D) else Color(0xFFD69F00),
                        radius = (rw0 * 0.007f).coerceAtLeast(0.9f),
                        center = Offset(cx0, y0),
                    )
                }

                // Weathered dashed white lane dividers between inner lanes
                if (isDash) {
                    listOf(-0.245f, 0.245f).forEach { frac ->
                        drawLine(
                            color = Color(0xD8EEF3F0),
                            start = Offset(cx1 + rw1 * frac, y1),
                            end = Offset(cx0 + rw0 * frac, y0 + 1f),
                            strokeWidth = (rw0 * 0.009f).coerceAtLeast(0.9f),
                        )
                    }
                }

                // Wet rain specular reflection sheen across asphalt
                if (engine.round.weather == WeatherType.RAIN && isJoint && quality != GraphicsQuality.LOW) {
                    drawLine(
                        color = Color(0x18B5D8FF),
                        start = Offset(cx0 - rw0 * 0.35f, y0),
                        end = Offset(cx0 + rw0 * 0.35f, y0),
                        strokeWidth = 6f,
                    )
                }
            }

            // Realistic mineral asphalt noise aggregate specks (fast deterministic pattern)
            if (quality != GraphicsQuality.LOW) {
                val specks = 56
                for (s in 0 until specks) {
                    val zRaw = ((s * 0.071f + scrollMeters * 0.0085f) % 1f)
                    val z = zRaw * zRaw // denser near bottom, natural perspective
                    val (cx, y, rw) = projectZ(1f - z)
                    val spread = (((s * 37) % 100) / 100f - 0.5f) * 0.90f
                    val gx = cx + spread * rw
                    val rad = (1f + z * 2.2f)
                    val col = if (s % 2 == 0) Color(0x1CFFFFFF) else Color(0x28000000)
                    drawCircle(col, radius = rad, center = Offset(gx, y))
                }
            }

            // 5. Roadside Scenery (Buildings, Trees, Lamps, Highway Signs)
            drawRoadsideScenery(engine, pal, quality) { zNorm -> projectZ(zNorm) }

            // 6. Fuel Stations (Padma / Meghna Petrol & CNG)
            for (station in engine.fuelStations) {
                if (station.distanceAhead !in -6f..140f) continue
                val z = (station.distanceAhead / 140f).coerceIn(0f, 1f)
                val (cx, y, rw) = projectZ(z)
                val scale = (1f - z).pow(1.45f)
                drawFuelStation(cx + rw * 0.5f + rw * 0.16f, y, rw * 0.42f, scale, !station.refueledThisPass)
            }

            // 7. Traffic Signals & Crosswalk Zebra Stripes
            for (sig in engine.signals) {
                if (sig.distanceAhead !in 0f..140f) continue
                val z = (sig.distanceAhead / 140f).coerceIn(0f, 1f)
                val (cx, y, rw) = projectZ(z)
                drawSignalGantry(cx, y, rw, engine.signalLightAt(sig))
            }

            // 8. Collectible Gold Coins
            for (coin in engine.coins) {
                if (coin.collected || coin.distanceAhead !in 0f..135f) continue
                val z = (coin.distanceAhead / 140f).coerceIn(0f, 1f)
                val (cx, y, rw) = projectZ(z)
                val coinX = cx + coin.laneX * (rw * 0.42f)
                val r = (rw * 0.042f).coerceIn(4f, 22f)
                val spinW = (0.35f + 0.65f * abs(sin(engine.elapsedSec * 5f + coin.distanceAhead * 0.1f)))
                val bob = sin(engine.elapsedSec * 6f + coin.distanceAhead) * r * 0.22f
                drawOval(Color(0x66000000), Offset(coinX - r * spinW, y - r * 0.2f), Size(r * 2f * spinW, r * 0.45f))
                drawOval(
                    brush = Brush.verticalGradient(listOf(Color(0xFFFFF39C), Color(0xFFF5B700), Color(0xFFB8860B))),
                    topLeft = Offset(coinX - r * spinW, y - r * 2.15f + bob),
                    size = Size(r * 2f * spinW, r * 2f),
                )
                drawOval(
                    color = Color(0xFFFFF9C4),
                    topLeft = Offset(coinX - r * spinW * 0.62f, y - r * 1.85f + bob),
                    size = Size(r * 1.24f * spinW, r * 1.24f),
                    style = Stroke(width = 1.4f),
                )
            }

            // 9. Photorealistic Bangladesh Traffic PNG Sprites (sorted far-to-near)
            val sortedTraffic = engine.traffic.sortedByDescending { it.distanceAhead }
            for (v in sortedTraffic) {
                if (v.distanceAhead !in -4f..145f) continue
                val z = (v.distanceAhead / 140f).coerceIn(0f, 1f)
                val (cx, y, rw) = projectZ(z)
                val lanePos = (v.laneX + v.yieldedOffset).coerceIn(-0.92f, 0.92f)
                val vx = cx + lanePos * (rw * 0.42f)
                val vw = rw * 0.28f * v.type.widthFactor
                val sprite = sprites.trafficSpriteFor(v.type, v.isOncoming)
                drawTrafficVehicle(
                    sprite = sprite,
                    type = v.type,
                    tintColor = if (v.type == TrafficType.PRIVATE_CAR) v.color else null,
                    centerX = vx,
                    bottomY = y,
                    width = vw,
                    isOncoming = v.isOncoming,
                    isNightLike = pal.isNightLike,
                    timeSec = engine.elapsedSec,
                )
            }

            // 10. Player Photorealistic Rear-View PNG Vehicle + Headlight Cones
            val playerZ = 0.055f
            val (pRoadCx, pBottomY, pRoadW) = projectZ(playerZ)
            val playerScreenX = pRoadCx + engine.playerX * (pRoadW * 0.42f)
            val playerWidth = (pRoadW * 0.24f).coerceIn(82f, w * 0.24f)

            if (pal.isNightLike) {
                val beamPath = Path().apply {
                    moveTo(playerScreenX - playerWidth * 0.42f, pBottomY - playerWidth * 0.22f)
                    lineTo(playerScreenX - playerWidth * 1.45f, horizonY + (h - horizonY) * 0.28f)
                    lineTo(playerScreenX + playerWidth * 1.45f, horizonY + (h - horizonY) * 0.28f)
                    lineTo(playerScreenX + playerWidth * 0.42f, pBottomY - playerWidth * 0.22f)
                    close()
                }
                drawPath(
                    path = beamPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0x00FFF2B2), Color(0x42FFF2B2)),
                        startY = horizonY + (h - horizonY) * 0.28f,
                        endY = pBottomY,
                    ),
                )
            }

            val nitroActive = engine.nitroPressed && engine.nitroPercent > 2f && engine.gasPressed
            val playerSprite = sprites.playerRearSpriteFor(engine.carSpec.bodyStyle)
            drawPlayerCarRear(
                sprite = playerSprite,
                spec = engine.carSpec,
                paint = paint,
                centerX = playerScreenX,
                bottomY = pBottomY + 8f,
                width = playerWidth,
                steerTilt = engine.steerTilt,
                isBraking = engine.brakePressed,
                isNitroActive = nitroActive,
                timeSec = engine.elapsedSec,
            )

            // 11. Subtle Speed Lines during Nitro
            if (nitroActive && quality != GraphicsQuality.LOW) {
                for (i in 0 until 12) {
                    val phase = ((engine.elapsedSec * 9f + i * 0.37f) % 1f)
                    val sx = if (i % 2 == 0) w * (0.04f + (i % 5) * 0.04f) else w * (0.96f - (i % 5) * 0.04f)
                    val sy = horizonY + phase * (h - horizonY)
                    drawLine(
                        color = Color(0x8800E5FF),
                        start = Offset(sx, sy),
                        end = Offset(sx, sy + 44f),
                        strokeWidth = 2.4f,
                    )
                }
            }

            // 12. Monsoon Rain Streaks
            if (engine.round.weather == WeatherType.RAIN) {
                val rainCount = if (quality == GraphicsQuality.LOW) 28 else 72
                for (i in 0 until rainCount) {
                    val rx = ((i * 97f + engine.elapsedSec * 240f) % (w + 100f)) - 50f
                    val ry = ((i * 151f + engine.elapsedSec * 860f) % (h + 80f)) - 40f
                    drawLine(
                        color = Color(0x55DCEBFF),
                        start = Offset(rx, ry),
                        end = Offset(rx - 10f, ry + 30f),
                        strokeWidth = 1.5f,
                    )
                }
            }

            // 13. Realistic Horizon Atmospheric Haze Band blending road/buildings cleanly into sky
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, pal.hazeColor, Color.Transparent),
                    startY = horizonY - h * 0.08f,
                    endY = horizonY + h * 0.14f,
                ),
                topLeft = Offset(0f, horizonY - h * 0.08f),
                size = Size(w, h * 0.22f),
            )

            // 14. Crash Flash Vignette
            if (engine.crashFlash > 0.02f) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color(0xFFD92638).copy(alpha = engine.crashFlash * 0.65f)),
                        center = Offset(w / 2f, h / 2f),
                        radius = w * 0.65f,
                    ),
                    size = Size(w, h),
                )
            }

            // 15. Police Chase Flashing Red/Blue Vignette
            if (engine.isPoliceChase) {
                val isRed = ((engine.elapsedSec * 7f).toInt() % 2 == 0)
                val edgeColor = if (isRed) Color(0x55FF1E34) else Color(0x552979FF)
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(edgeColor, Color.Transparent, Color.Transparent, edgeColor),
                    ),
                    size = Size(w, h),
                )
            }
        }
    }

    private fun DrawScope.drawClouds(w: Float, horizonY: Float, weather: WeatherType, timeSec: Float) {
        val alpha = if (weather == WeatherType.RAIN) 0.24f else 0.34f
        val tint = if (weather == WeatherType.DUSK) Color(0xFFFFC194) else Color.White
        for (i in 0..4) {
            val cx = ((i * w * 0.28f + timeSec * 4.5f) % (w + 180f)) - 90f
            val cy = horizonY * (0.20f + (i % 3) * 0.14f)
            drawOval(tint.copy(alpha = alpha), Offset(cx, cy), Size(160f + i * 18f, 28f))
            drawOval(tint.copy(alpha = alpha * 0.85f), Offset(cx + 35f, cy - 12f), Size(95f, 26f))
        }
    }

    private fun DrawScope.drawHorizonBackdrop(
        w: Float,
        horizonY: Float,
        round: RoundSpec,
        pal: WeatherPalette,
        curve: Float,
        timeSec: Float,
    ) {
        val shift = -curve * w * 0.08f
        val env = round.environment
        val steelCol = if (pal.isNightLike) Color(0xFF1E2D38) else Color(0xFF3E4E59)
        val lightCol = if (pal.isNightLike) Color(0xCCFFE082) else Color(0x55FFFFFF)
        // Base river/sea/city skyline layer
        when (env) {
            EnvironmentType.DHAKA_CITY -> {
                val bldgFar = if (pal.isNightLike) Color(0xFF0E1822) else Color(0xFF6B8192)
                val bldgMid = if (pal.isNightLike) Color(0xFF152430) else Color(0xFF4F6474)
                val heights = floatArrayOf(0.30f, 0.48f, 0.34f, 0.58f, 0.32f, 0.64f, 0.42f, 0.52f, 0.36f, 0.48f, 0.31f, 0.44f, 0.28f)
                val bw = w / heights.size
                heights.forEachIndexed { i, hf ->
                    val bx = i * bw + shift * 0.35f
                    val bh = horizonY * hf
                    drawRect(if (i % 2 == 0) bldgFar else bldgMid, Offset(bx - 2f, horizonY - bh), Size(bw + 4f, bh))
                    if (pal.isNightLike) {
                        for (r in 0 until 5) {
                            for (c in 0 until 2) {
                                if ((i + r + c) % 3 == 0) {
                                    drawRect(
                                        color = Color(0xAAFFE082),
                                        topLeft = Offset(bx + bw * (0.20f + c * 0.36f), horizonY - bh + 8f + r * (bh / 6f)),
                                        size = Size(bw * 0.16f, 3.5f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            EnvironmentType.COASTAL -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF0A668A), Color(0xFF1C92B8))),
                    topLeft = Offset(0f, horizonY - horizonY * 0.16f),
                    size = Size(w, horizonY * 0.16f),
                )
                for (i in 0..7) {
                    val wx = ((i * w / 7f + timeSec * 14f) % w)
                    drawLine(Color(0x55FFFFFF), Offset(wx, horizonY - 7f), Offset(wx + 34f, horizonY - 7f), strokeWidth = 2f)
                }
            }
            EnvironmentType.BRIDGE -> {
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF285F75), Color(0xFF194252))),
                    topLeft = Offset(0f, horizonY - 14f),
                    size = Size(w, 14f),
                )
            }
            else -> {
                val hillColor = if (pal.isNightLike) Color(0xFF0E2119) else Color(0xFF2B5E38)
                val hillPath = Path().apply {
                    moveTo(0f, horizonY)
                    for (i in 0..12) {
                        val hx = i * (w / 12f)
                        val hy = horizonY - (16f + sin(i * 1.15f + shift * 0.02f) * 14f + if (i % 2 == 0) 10f else 0f)
                        lineTo(hx, hy)
                    }
                    lineTo(w, horizonY)
                    close()
                }
                drawPath(hillPath, color = hillColor)
            }
        }

        // Overlay signature bridge silhouette unique to this stage's BridgeStyle
        val deckY = horizonY - horizonY * 0.15f
        when (round.bridgeStyle) {
            BridgeStyle.PADMA_TRUSS -> {
                drawRect(steelCol, Offset(0f, deckY), Size(w, 7f))
                drawRect(steelCol, Offset(0f, deckY - horizonY * 0.25f), Size(w, 4f))
                val seg = w / 7f
                for (i in -1..8) {
                    val x = i * seg + shift * 0.3f
                    drawLine(steelCol, Offset(x, deckY), Offset(x + seg * 0.5f, deckY - horizonY * 0.25f), strokeWidth = 3.6f)
                    drawLine(steelCol, Offset(x + seg * 0.5f, deckY - horizonY * 0.25f), Offset(x + seg, deckY), strokeWidth = 3.6f)
                    // Twin concrete river piers
                    drawRect(Color(0xFF7B858A), Offset(x - 4f, deckY + 6f), Size(8f, horizonY * 0.15f))
                }
            }
            BridgeStyle.CABLE_STAYED -> {
                val cableCol = if (pal.isNightLike) round.roadAccentColor.copy(alpha = 0.72f) else Color(0xFFE0ECE8)
                drawRect(steelCol, Offset(0f, deckY), Size(w, 6f))
                listOf(0.28f, 0.72f).forEach { pf ->
                    val px = w * pf + shift * 0.3f
                    val topY = deckY - horizonY * 0.52f
                    // Diamond A-frame pylon
                    drawLine(Color(0xFFCED8DB), Offset(px - 14f, horizonY), Offset(px, topY), strokeWidth = 5f)
                    drawLine(Color(0xFFCED8DB), Offset(px + 14f, horizonY), Offset(px, topY), strokeWidth = 5f)
                    for (k in 1..6) {
                        val span = w * 0.036f * k
                        drawLine(cableCol, Offset(px, topY + k * 7f), Offset(px - span, deckY), strokeWidth = 1.6f)
                        drawLine(cableCol, Offset(px, topY + k * 7f), Offset(px + span, deckY), strokeWidth = 1.6f)
                    }
                    if (pal.isNightLike) {
                        drawCircle(round.roadAccentColor.copy(alpha = 0.85f), radius = 4f, center = Offset(px, topY))
                    }
                }
            }
            BridgeStyle.JAMUNA_ARCH -> {
                drawRect(steelCol, Offset(0f, deckY), Size(w, 6f))
                val span = w / 3f
                for (i in 0..2) {
                    val ax = i * span + shift * 0.25f
                    drawArc(
                        color = if (pal.isNightLike) round.roadAccentColor.copy(alpha = 0.7f) else Color(0xFFBFD0D6),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(ax + span * 0.08f, deckY - horizonY * 0.36f),
                        size = Size(span * 0.84f, horizonY * 0.72f),
                        style = Stroke(width = 4.5f),
                    )
                    for (hanger in 1..5) {
                        val hx = ax + span * (0.14f + hanger * 0.12f)
                        drawLine(Color(0x88DCE6E8), Offset(hx, deckY), Offset(hx, deckY - horizonY * 0.24f), strokeWidth = 1.4f)
                    }
                }
            }
            BridgeStyle.STEEL_GIRDERS -> {
                val rustSteel = if (pal.isNightLike) Color(0xFF4F2224) else Color(0xFF8C2F33)
                drawRect(rustSteel, Offset(0f, deckY), Size(w, 6f))
                val seg = w / 6f
                for (i in 0..6) {
                    val x = i * seg + shift * 0.28f
                    drawLine(rustSteel, Offset(x, deckY), Offset(x, deckY - horizonY * 0.22f), strokeWidth = 3.5f)
                    drawLine(rustSteel, Offset(x, deckY - horizonY * 0.22f), Offset(x + seg, deckY), strokeWidth = 2.4f)
                    drawLine(rustSteel, Offset(x, deckY), Offset(x + seg, deckY - horizonY * 0.22f), strokeWidth = 2.4f)
                }
            }
            BridgeStyle.FLYOVER_CURVE -> {
                val deckCol = if (pal.isNightLike) Color(0xFF2B353C) else Color(0xFFB5BEC2)
                drawRect(deckCol, Offset(0f, deckY - 6f), Size(w, 9f))
                drawRect(round.roadAccentColor.copy(alpha = 0.7f), Offset(0f, deckY - 8f), Size(w, 2.5f))
                for (i in 0..7) {
                    val px = i * (w / 7f) + shift * 0.26f
                    drawRect(deckCol, Offset(px, deckY + 2f), Size(8f, horizonY * 0.16f))
                }
            }
            BridgeStyle.TUNNEL_PORTAL -> {
                val rx = w * 0.5f + shift * 0.25f
                drawArc(
                    color = if (pal.isNightLike) Color(0xFF39464E) else Color(0xFF6B777D),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(rx - w * 0.19f, horizonY - horizonY * 0.52f),
                    size = Size(w * 0.38f, horizonY * 0.96f),
                    style = Stroke(width = 18f),
                )
                drawArc(
                    color = lightCol,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(rx - w * 0.16f, horizonY - horizonY * 0.45f),
                    size = Size(w * 0.32f, horizonY * 0.84f),
                    style = Stroke(width = 3f),
                )
            }
            BridgeStyle.COASTAL_CAUSEWAY -> {
                drawRect(Color(0xFFD5DCE0), Offset(0f, deckY + 4f), Size(w, 5f))
                for (i in 0..10) {
                    val px = i * (w / 10f) + shift * 0.25f
                    drawRect(Color(0xFF9EB0B8), Offset(px, deckY + 8f), Size(6f, 16f))
                }
            }
            BridgeStyle.NONE -> Unit
        }
    }

    private fun DrawScope.drawRoadsideScenery(
        engine: GameEngine,
        pal: WeatherPalette,
        quality: GraphicsQuality,
        projectZ: (Float) -> Triple<Float, Float, Float>,
    ) {
        val spacing = if (quality == GraphicsQuality.LOW) 24f else 18f
        val startOffset = engine.roadScrollMeters % spacing
        var dist = 135f - startOffset
        var idx = (engine.roadScrollMeters / spacing).toInt()
        while (dist > 6f) {
            val z = (dist / 140f).coerceIn(0f, 1f)
            val (cx, y, rw) = projectZ(z)
            val scale = (1f - z).pow(1.45f)
            val propSize = (size.width * 0.145f * scale).coerceAtLeast(6f)
            val leftX = cx - rw * 0.56f - propSize * 0.45f
            val rightX = cx + rw * 0.56f + propSize * 0.45f

            when (engine.round.bridgeStyle) {
                BridgeStyle.PADMA_TRUSS, BridgeStyle.STEEL_GIRDERS -> {
                    val steel = if (engine.round.bridgeStyle == BridgeStyle.STEEL_GIRDERS) Color(0xFF8C2F33) else Color(0xFF5D6B73)
                    drawLine(steel, Offset(cx - rw * 0.53f, y), Offset(cx - rw * 0.53f, y - propSize * 1.45f), strokeWidth = (scale * 9f).coerceAtLeast(2f))
                    drawLine(steel, Offset(cx + rw * 0.53f, y), Offset(cx + rw * 0.53f, y - propSize * 1.45f), strokeWidth = (scale * 9f).coerceAtLeast(2f))
                    if (idx % 2 == 0) {
                        drawLine(steel, Offset(cx - rw * 0.53f, y - propSize * 1.40f), Offset(cx + rw * 0.53f, y - propSize * 1.40f), strokeWidth = (scale * 6f).coerceAtLeast(1.8f))
                    }
                }
                BridgeStyle.CABLE_STAYED -> {
                    drawStreetLamp(cx - rw * 0.53f, y, propSize * 1.0f, pal.isNightLike)
                    drawStreetLamp(cx + rw * 0.53f, y, propSize * 1.0f, pal.isNightLike)
                    if (idx % 2 == 0) {
                        val cableCol = if (pal.isNightLike) engine.round.roadAccentColor.copy(alpha = 0.65f) else Color(0xFFD5E1DE)
                        drawLine(cableCol, Offset(cx - rw * 0.55f, y), Offset(cx - rw * 0.42f, y - propSize * 2.1f), strokeWidth = (scale * 3.5f).coerceAtLeast(1.2f))
                        drawLine(cableCol, Offset(cx + rw * 0.55f, y), Offset(cx + rw * 0.42f, y - propSize * 2.1f), strokeWidth = (scale * 3.5f).coerceAtLeast(1.2f))
                    }
                }
                BridgeStyle.TUNNEL_PORTAL -> {
                    if (idx % 2 == 0) {
                        val archCol = if (pal.isNightLike) Color(0xFF39464E) else Color(0xFF6B777D)
                        drawArc(
                            color = archCol,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(cx - rw * 0.55f, y - propSize * 1.9f),
                            size = Size(rw * 1.10f, propSize * 3.2f),
                            style = Stroke(width = (scale * 12f).coerceAtLeast(2.5f)),
                        )
                    }
                }
                else -> Unit
            }

            when (engine.round.environment) {
                EnvironmentType.DHAKA_CITY -> {
                    drawRealisticBuilding(leftX - propSize * 0.36f, y, propSize * 0.92f, propSize * 1.65f, pal.isNightLike, idx)
                    drawRealisticBuilding(rightX + propSize * 0.36f, y, propSize * 0.92f, propSize * 1.55f, pal.isNightLike, idx + 3)
                    drawStreetLamp(cx - rw * 0.53f, y, propSize * 0.92f, pal.isNightLike)
                    drawStreetLamp(cx + rw * 0.53f, y, propSize * 0.92f, pal.isNightLike)
                }
                EnvironmentType.VILLAGE_ROAD, EnvironmentType.COASTAL -> {
                    drawRealisticTree(leftX, y, propSize * 1.25f, pal.isNightLike, idx)
                    drawRealisticTree(rightX, y, propSize * 1.20f, pal.isNightLike, idx + 1)
                    if (idx % 3 == 0) {
                        drawHighwaySign(rightX + propSize * 0.12f, y, propSize * 0.72f)
                    }
                }
                else -> {
                    drawStreetLamp(cx - rw * 0.53f, y, propSize * 0.88f, pal.isNightLike)
                    drawStreetLamp(cx + rw * 0.53f, y, propSize * 0.88f, pal.isNightLike)
                    if (idx % 2 == 0) {
                        drawRealisticTree(leftX - propSize * 0.2f, y, propSize * 1.0f, pal.isNightLike, idx)
                        drawRealisticTree(rightX + propSize * 0.2f, y, propSize * 0.96f, pal.isNightLike, idx + 2)
                    } else if (idx % 3 == 0) {
                        drawHighwaySign(leftX - propSize * 0.15f, y, propSize * 0.75f)
                    }
                }
            }
            dist -= spacing
            idx--
        }
    }

    private fun DrawScope.drawRealisticBuilding(x: Float, groundY: Float, bw: Float, bh: Float, isNight: Boolean, seed: Int) {
        val facades = listOf(Color(0xFF9EAAB0), Color(0xFFC5B9A6), Color(0xFF8E9F9E), Color(0xFFB5A49B))
        val base = if (isNight) Color(0xFF1A252C) else facades[abs(seed) % facades.size]
        val sideShade = base.copy(red = base.red * 0.72f, green = base.green * 0.72f, blue = base.blue * 0.75f)
        drawRect(base, Offset(x - bw / 2f, groundY - bh), Size(bw, bh))
        drawRect(sideShade, Offset(x + bw * 0.22f, groundY - bh), Size(bw * 0.28f, bh))
        // Rooftop parapet trim
        drawRect(Color(0x55000000), Offset(x - bw / 2f, groundY - bh), Size(bw, (bh * 0.04f).coerceAtLeast(2f)))
        if (bw > 18f) {
            val winColor = if (isNight) Color(0xCCFFE082) else Color(0xFF2B4452)
            for (r in 0 until 4) {
                for (c in 0 until 2) {
                    val wx = x - bw * 0.36f + c * (bw * 0.34f)
                    val wy = groundY - bh * (0.84f - r * 0.19f)
                    drawRect(winColor, Offset(wx, wy), Size(bw * 0.22f, bh * 0.09f))
                    drawRect(Color(0x28FFFFFF), Offset(wx, wy), Size(bw * 0.22f, bh * 0.025f))
                }
            }
        }
    }

    private fun DrawScope.drawRealisticTree(x: Float, groundY: Float, h: Float, isNight: Boolean, seed: Int) {
        val trunk = if (isNight) Color(0xFF261C14) else Color(0xFF5A402E)
        val leafDark = if (isNight) Color(0xFF0B2418) else Color(0xFF1F4E29)
        val leafMid = if (isNight) Color(0xFF123322) else Color(0xFF2E6B38)
        val leafLight = if (isNight) Color(0xFF18422C) else Color(0xFF458749)

        drawLine(trunk, Offset(x, groundY), Offset(x + (if (seed % 2 == 0) 2f else -2f), groundY - h * 0.56f), strokeWidth = (h * 0.09f).coerceAtLeast(2f))
        val cy = groundY - h * 0.66f
        val r = h * 0.28f
        drawCircle(leafDark, r, Offset(x - r * 0.38f, cy + r * 0.18f))
        drawCircle(leafDark, r * 0.92f, Offset(x + r * 0.42f, cy + r * 0.16f))
        drawCircle(leafMid, r * 1.05f, Offset(x, cy - r * 0.12f))
        drawCircle(leafLight, r * 0.55f, Offset(x - r * 0.18f, cy - r * 0.42f))
    }

    private fun DrawScope.drawStreetLamp(x: Float, groundY: Float, h: Float, isNight: Boolean) {
        drawLine(Color(0xFF3E464B), Offset(x, groundY), Offset(x, groundY - h), strokeWidth = (h * 0.045f).coerceAtLeast(1.4f))
        if (isNight) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xAAFFE49C), Color.Transparent),
                    center = Offset(x, groundY - h),
                    radius = h * 0.38f,
                ),
                radius = h * 0.38f,
                center = Offset(x, groundY - h),
            )
            drawCircle(Color(0xFFFFF6D6), radius = (h * 0.06f).coerceAtLeast(2f), center = Offset(x, groundY - h))
        }
    }

    private fun DrawScope.drawHighwaySign(x: Float, groundY: Float, s: Float) {
        drawLine(Color(0xFF5D727D), Offset(x, groundY), Offset(x, groundY - s * 1.15f), strokeWidth = (s * 0.06f).coerceAtLeast(1.5f))
        drawRoundRect(Color(0xFF006A4E), Offset(x - s * 0.45f, groundY - s * 1.35f), Size(s * 0.9f, s * 0.44f), CornerRadius(3f, 3f))
        drawRoundRect(Color(0xFFFFFFFF), Offset(x - s * 0.45f, groundY - s * 1.35f), Size(s * 0.9f, s * 0.44f), CornerRadius(3f, 3f), style = Stroke(width = 1.4f))
    }

    private fun DrawScope.drawFuelStation(x: Float, groundY: Float, w: Float, scale: Float, active: Boolean) {
        val h = w * 0.72f
        drawOval(if (active) Color(0x5500E676) else Color(0x22888888), Offset(x - w * 0.75f, groundY - h * 0.14f), Size(w * 1.1f, h * 0.28f))
        val pCol = Color(0xFFDDE6E3)
        drawRect(pCol, Offset(x - w * 0.34f, groundY - h * 0.78f), Size(w * 0.08f, h * 0.78f))
        drawRect(pCol, Offset(x + w * 0.22f, groundY - h * 0.78f), Size(w * 0.08f, h * 0.78f))
        drawRoundRect(Color(0xFFD92638), Offset(x - w * 0.12f, groundY - h * 0.34f), Size(w * 0.22f, h * 0.34f), CornerRadius(4f, 4f))
        drawRoundRect(Color(0xFF007A57), Offset(x - w * 0.50f, groundY - h), Size(w, h * 0.24f), CornerRadius(6f * scale, 6f * scale))
        drawRect(Color(0xFFF5B700), Offset(x - w * 0.50f, groundY - h * 0.80f), Size(w, h * 0.06f))
    }

    private fun DrawScope.drawSignalGantry(cx: Float, groundY: Float, rw: Float, light: SignalLight) {
        val stripeCount = 6
        val sw = rw / (stripeCount * 2f)
        for (i in 0 until stripeCount) {
            val sx = cx - rw * 0.42f + i * sw * 1.75f
            drawRect(Color(0xBBFFFFFF), Offset(sx, groundY - 4f), Size(sw * 0.85f, 5f))
        }
        val gH = rw * 0.46f
        val poleX = cx + rw * 0.52f
        drawRect(Color(0xFF3A444A), Offset(poleX - 3f, groundY - gH), Size(6f, gH))
        drawRect(Color(0xFF3A444A), Offset(cx - rw * 0.35f, groundY - gH), Size(rw * 0.87f, (gH * 0.05f).coerceAtLeast(3f)))

        val boxW = (rw * 0.14f).coerceAtLeast(10f)
        val boxH = (boxW * 0.42f).coerceAtLeast(5f)
        val bx = cx + rw * 0.10f - boxW / 2f
        val by = groundY - gH + boxH * 0.2f
        drawRoundRect(Color(0xFF15191C), Offset(bx, by), Size(boxW, boxH), CornerRadius(3f, 3f))

        val r = boxH * 0.28f
        val ly = by + boxH / 2f
        drawCircle(if (light == SignalLight.RED) Color(0xFFFF1744) else Color(0xFF42151B), r, Offset(bx + boxW * 0.20f, ly))
        drawCircle(if (light == SignalLight.YELLOW) Color(0xFFFFD600) else Color(0xFF423A12), r, Offset(bx + boxW * 0.50f, ly))
        drawCircle(if (light == SignalLight.GREEN) Color(0xFF00E676) else Color(0xFF123D24), r, Offset(bx + boxW * 0.80f, ly))

        val activeColor = when (light) {
            SignalLight.RED -> Color(0x88FF1744)
            SignalLight.YELLOW -> Color(0x88FFD600)
            SignalLight.GREEN -> Color(0x8800E676)
        }
        val ax = when (light) {
            SignalLight.RED -> bx + boxW * 0.20f
            SignalLight.YELLOW -> bx + boxW * 0.50f
            SignalLight.GREEN -> bx + boxW * 0.80f
        }
        drawCircle(
            brush = Brush.radialGradient(listOf(activeColor, Color.Transparent), Offset(ax, ly), boxH * 1.4f),
            radius = boxH * 1.4f,
            center = Offset(ax, ly),
        )
    }
}
