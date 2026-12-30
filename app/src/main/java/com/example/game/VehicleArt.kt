package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import kotlin.math.sin

object VehicleArt {

    /**
     * Draws a photorealistic PNG showroom/garage vehicle with real-time metallic paint tinting,
     * floor contact shadow, subtle reflection, and damage scuffs.
     */
    fun DrawScope.drawShowroomVehicle(
        sprite: ImageBitmap,
        spec: CarSpec,
        paint: PaintSpec,
        wheelStyle: WheelStyle,
        nitroLevel: Int = 1,
        damagePercent: Float = 0f,
        centerX: Float = size.width * 0.5f,
        groundY: Float = size.height * 0.76f,
        maxWidth: Float = size.width * 0.80f,
        maxHeight: Float = size.height * 0.58f,
    ) {
        val aspect = sprite.width.toFloat() / sprite.height.coerceAtLeast(1).toFloat()
        var drawW = maxWidth
        var drawH = drawW / aspect
        if (drawH > maxHeight) {
            drawH = maxHeight
            drawW = drawH * aspect
        }
        val left = (centerX - drawW / 2f).roundToInt()
        val top = (groundY - drawH).roundToInt()
        val dstW = drawW.roundToInt().coerceAtLeast(1)
        val dstH = drawH.roundToInt().coerceAtLeast(1)

        // Realistic soft grounded studio shadow directly underneath tires
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xD8000000), Color(0x70000000), Color.Transparent),
                center = Offset(centerX, groundY + drawH * 0.02f),
                radius = drawW * 0.52f,
            ),
            topLeft = Offset(centerX - drawW * 0.50f, groundY - drawH * 0.09f),
            size = Size(drawW, drawH * 0.22f),
        )

        // Subtle flipped mirror reflection on polished marble showroom/garage floor
        scale(scaleX = 1f, scaleY = -0.32f, pivot = Offset(centerX, groundY)) {
            drawImage(
                image = sprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprite.width, sprite.height),
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(dstW, dstH),
                alpha = 0.22f,
                colorFilter = buildPaintFilter(paint),
            )
        }

        // Real photorealistic PNG base vehicle sprite
        drawImage(
            image = sprite,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(sprite.width, sprite.height),
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(dstW, dstH),
        )

        // Dynamic metallic custom paint overlay (SrcAtop tints only opaque pixels while keeping highlights crisp)
        val overlayAlpha = paintTintAlpha(paint)
        if (overlayAlpha > 0f) {
            drawImage(
                image = sprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprite.width, sprite.height),
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(dstW, dstH),
                alpha = overlayAlpha,
                colorFilter = ColorFilter.tint(paint.primaryColor, BlendMode.SrcAtop),
            )
        }

        // Subtle rim glow indicator reflecting custom wheel accent
        val rimGlowColor = when (wheelStyle) {
            WheelStyle.GOLD_FORGED -> Color(0x55FFD54F)
            WheelStyle.AERO_CARBON -> Color(0x5500E5FF)
            WheelStyle.TWIN_CHROME -> Color(0x44FFFFFF)
            else -> Color.Transparent
        }
        if (rimGlowColor != Color.Transparent) {
            val wheelY = groundY - drawH * 0.22f
            drawCircle(rimGlowColor, radius = drawH * 0.16f, center = Offset(centerX - drawW * 0.29f, wheelY))
            drawCircle(rimGlowColor, radius = drawH * 0.16f, center = Offset(centerX + drawW * 0.30f, wheelY))
        }

        // Subtle nitro exhaust glow hint if upgraded
        if (nitroLevel >= 2) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x8800E5FF), Color.Transparent),
                    center = Offset(left.toFloat() + drawW * 0.04f, groundY - drawH * 0.24f),
                    radius = drawH * (0.14f + nitroLevel * 0.025f),
                ),
                radius = drawH * (0.14f + nitroLevel * 0.025f),
                center = Offset(left.toFloat() + drawW * 0.04f, groundY - drawH * 0.24f),
            )
        }

        // Subtle dark damage scuff indicator if damaged
        if (damagePercent > 20f) {
            drawOval(
                color = Color(0xFF1A120E).copy(alpha = ((damagePercent - 15f) / 140f).coerceIn(0f, 0.45f)),
                topLeft = Offset(centerX - drawW * 0.08f, groundY - drawH * 0.42f),
                size = Size(drawW * 0.22f, drawH * 0.18f),
            )
        }
    }

    /**
     * Renders the player's photorealistic rear-view PNG vehicle during gameplay,
     * with real brake-light blooms, animated dual nitro flames, and steering roll.
     */
    fun DrawScope.drawPlayerCarRear(
        sprite: ImageBitmap,
        spec: CarSpec,
        paint: PaintSpec,
        centerX: Float,
        bottomY: Float,
        width: Float,
        steerTilt: Float,
        isBraking: Boolean,
        isNitroActive: Boolean,
        timeSec: Float,
    ) {
        val aspect = sprite.width.toFloat() / sprite.height.coerceAtLeast(1).toFloat()
        val drawW = width
        val drawH = drawW / aspect
        val shiftX = steerTilt * drawW * 0.03f
        val left = (centerX - drawW / 2f + shiftX).roundToInt()
        val top = (bottomY - drawH).roundToInt()

        // Realistic dark contact shadow anchoring tires to asphalt
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xD0000000), Color(0x66000000), Color.Transparent),
                center = Offset(centerX + shiftX * 0.5f, bottomY - drawH * 0.03f),
                radius = drawW * 0.56f,
            ),
            topLeft = Offset(centerX - drawW * 0.54f + shiftX * 0.5f, bottomY - drawH * 0.12f),
            size = Size(drawW * 1.08f, drawH * 0.22f),
        )

        // Real photorealistic PNG vehicle sprite
        drawImage(
            image = sprite,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(sprite.width, sprite.height),
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
        )

        // Metallic custom paint layer matching Garage color choice
        val overlayAlpha = paintTintAlpha(paint)
        if (overlayAlpha > 0f) {
            drawImage(
                image = sprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprite.width, sprite.height),
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
                alpha = overlayAlpha,
                colorFilter = ColorFilter.tint(paint.primaryColor, BlendMode.SrcAtop),
            )
        }

        // Dynamic bright red LED brake light glow blooms
        if (isBraking) {
            val ly = bottomY - drawH * (if (spec.bodyStyle == CarBodyStyle.SUV) 0.56f else 0.48f)
            val lx = centerX - drawW * 0.34f + shiftX
            val rx = centerX + drawW * 0.34f + shiftX
            listOf(lx, rx).forEach { bx ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xDDFF1744), Color(0x55FF1744), Color.Transparent),
                        center = Offset(bx, ly),
                        radius = drawW * 0.22f,
                    ),
                    radius = drawW * 0.22f,
                    center = Offset(bx, ly),
                )
            }
        }

        // Dual/center cyan exhaust flames during Nitro Boost
        if (isNitroActive) {
            val flicker = 0.85f + 0.35f * sin(timeSec * 52f)
            val flameH = drawH * 0.34f * flicker
            val flameY = bottomY - drawH * 0.16f
            val offsets = if (spec.bodyStyle == CarBodyStyle.SUPERCAR) {
                listOf(-0.08f, 0f, 0.08f)
            } else {
                listOf(-0.30f, 0.30f)
            }
            offsets.forEach { ox ->
                val fx = centerX + drawW * ox + shiftX
                drawOval(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFF00E5FF), Color.Transparent),
                        startY = flameY,
                        endY = flameY + flameH,
                    ),
                    topLeft = Offset(fx - drawW * 0.055f, flameY),
                    size = Size(drawW * 0.11f, flameH),
                )
            }
        }
    }

    /**
     * Draws authentic photorealistic Bangladesh traffic PNG sprites with grounded shadows,
     * oncoming headlight glare, and animated police siren halos!
     */
    fun DrawScope.drawTrafficVehicle(
        sprite: ImageBitmap,
        type: TrafficType,
        tintColor: Color?,
        centerX: Float,
        bottomY: Float,
        width: Float,
        isOncoming: Boolean,
        isNightLike: Boolean,
        timeSec: Float,
    ) {
        val aspect = sprite.width.toFloat() / sprite.height.coerceAtLeast(1).toFloat()
        val drawW = width
        val drawH = drawW / aspect
        val left = (centerX - drawW / 2f).roundToInt()
        val top = (bottomY - drawH).roundToInt()

        // Contact shadow
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xBF000000), Color.Transparent),
                center = Offset(centerX, bottomY - drawH * 0.02f),
                radius = drawW * 0.54f,
            ),
            topLeft = Offset(centerX - drawW * 0.52f, bottomY - drawH * 0.10f),
            size = Size(drawW * 1.04f, drawH * 0.20f),
        )

        // Real photorealistic PNG vehicle sprite
        drawImage(
            image = sprite,
            srcOffset = IntOffset.Zero,
            srcSize = IntSize(sprite.width, sprite.height),
            dstOffset = IntOffset(left, top),
            dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
        )

        // Subtle color variation for private cars so traffic feels diverse
        if (type == TrafficType.PRIVATE_CAR && tintColor != null) {
            drawImage(
                image = sprite,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(sprite.width, sprite.height),
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(drawW.roundToInt().coerceAtLeast(1), drawH.roundToInt().coerceAtLeast(1)),
                alpha = 0.24f,
                colorFilter = ColorFilter.tint(tintColor, BlendMode.SrcAtop),
            )
        }

        // Animated red/blue emergency LED glow halos on Bangladesh Police Patrol roof lightbar
        if (type == TrafficType.POLICE && drawW > 14f) {
            val flashRed = ((timeSec * 8f).toInt() % 2 == 0)
            val barY = top + drawH * 0.06f
            val lx = centerX - drawW * 0.16f
            val rx = centerX + drawW * 0.16f
            val glowColor = if (flashRed) Color(0xBBFF1744) else Color(0xBB2979FF)
            val gx = if (flashRed) lx else rx
            drawCircle(
                brush = Brush.radialGradient(listOf(glowColor, Color.Transparent), Offset(gx, barY), drawW * 0.44f),
                radius = drawW * 0.44f,
                center = Offset(gx, barY),
            )
        }

        // Bright oncoming headlight beams during night / dusk / rain / fog
        if (isOncoming && isNightLike && drawW > 12f) {
            val hy = top + drawH * 0.46f
            listOf(centerX - drawW * 0.34f, centerX + drawW * 0.34f).forEach { hx ->
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x99FFF7D6), Color(0x33FFF7D6), Color.Transparent),
                        center = Offset(hx, hy),
                        radius = drawW * 0.48f,
                    ),
                    radius = drawW * 0.48f,
                    center = Offset(hx, hy),
                )
            }
        }
    }

    private fun paintTintAlpha(paint: PaintSpec): Float = when (paint.index) {
        0 -> 0f    // Pure original pearl/silver studio finish
        6 -> 0.05f // Titanium silver
        3 -> 0.42f // Midnight Onyx
        else -> 0.28f
    }

    private fun buildPaintFilter(paint: PaintSpec): ColorFilter? {
        val a = paintTintAlpha(paint)
        return if (a > 0f) ColorFilter.tint(paint.primaryColor.copy(alpha = a), BlendMode.SrcAtop) else null
    }
}
