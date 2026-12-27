package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.model.ChestType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Canvas ornate treasure chest renderer supporting all 8 chest tiers,
 * shake offset, light-ray pulse, lid-open angle, and glowing core bursts!
 */
@Composable
fun TreasureChestArt(
    chestType: ChestType,
    modifier: Modifier = Modifier,
    openProgress: Float = 0f, // 0 = closed, 1 = wide open
    shakePhase: Float = 0f,
    showRays: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "chest_rays")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "pulse",
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f + shakePhase * w * 0.035f
        val cy = h * 0.56f
        val boxW = minOf(w, h) * 0.66f
        val boxH = boxW * 0.44f
        val lidH = boxW * 0.30f

        // Magical light rays behind chest
        if (showRays) {
            val rayRadius = minOf(w, h) * (0.48f + openProgress * 0.14f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        chestType.accentColor.copy(alpha = 0.42f + openProgress * 0.35f),
                        chestType.primaryColor.copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy - boxH * 0.2f),
                    radius = rayRadius,
                ),
                center = Offset(cx, cy - boxH * 0.2f),
                radius = rayRadius,
            )
            val rays = if (chestType.ordinal >= ChestType.LEGENDARY.ordinal) 10 else 6
            for (i in 0 until rays) {
                val ang = (pulse * 2 * PI) + i * (2 * PI / rays)
                val endX = cx + cos(ang).toFloat() * rayRadius
                val endY = cy - boxH * 0.2f + sin(ang).toFloat() * rayRadius
                drawLine(
                    color = chestType.accentColor.copy(alpha = 0.24f + openProgress * 0.32f),
                    start = Offset(cx, cy - boxH * 0.2f),
                    end = Offset(endX, endY),
                    strokeWidth = (6f + openProgress * 8f),
                )
            }
        }

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.52f),
            topLeft = Offset(cx - boxW * 0.52f, cy + boxH * 0.46f),
            size = Size(boxW * 1.04f, boxH * 0.32f),
        )

        // Glowing treasure interior visible when lid opens
        if (openProgress > 0.05f) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White, chestType.accentColor, chestType.primaryColor),
                ),
                topLeft = Offset(cx - boxW * 0.46f, cy - boxH * 0.38f),
                size = Size(boxW * 0.92f, boxH * 0.58f),
                cornerRadius = CornerRadius(12f, 12f),
            )
        }

        // Chest Base Body
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(chestType.primaryColor, chestType.primaryColor.copy(alpha = 0.55f), Color(0xFF0A0D16)),
            ),
            topLeft = Offset(cx - boxW / 2f, cy - boxH * 0.1f),
            size = Size(boxW, boxH * 0.78f),
            cornerRadius = CornerRadius(16f, 16f),
        )
        drawRoundRect(
            color = chestType.accentColor,
            topLeft = Offset(cx - boxW / 2f, cy - boxH * 0.1f),
            size = Size(boxW, boxH * 0.78f),
            cornerRadius = CornerRadius(16f, 16f),
            style = Stroke(width = 4f),
        )

        // Vertical metallic reinforcement bands
        val bandPositions = listOf(-0.34f, 0.34f)
        for (bp in bandPositions) {
            drawRect(
                color = chestType.accentColor.copy(alpha = 0.85f),
                topLeft = Offset(cx + boxW * bp - 6f, cy - boxH * 0.1f),
                size = Size(12f, boxH * 0.78f),
            )
        }

        // Lid tilted open based on openProgress
        val lidAngle = -openProgress * 58f
        val lidPivot = Offset(cx - boxW / 2f, cy - boxH * 0.1f)
        rotate(degrees = lidAngle, pivot = lidPivot) {
            val lidPath = Path().apply {
                moveTo(cx - boxW / 2f, cy - boxH * 0.1f)
                quadraticTo(cx, cy - boxH * 0.1f - lidH * 1.35f, cx + boxW / 2f, cy - boxH * 0.1f)
                close()
            }
            drawPath(
                path = lidPath,
                brush = Brush.verticalGradient(
                    colors = listOf(chestType.accentColor.copy(alpha = 0.85f), chestType.primaryColor),
                ),
            )
            drawPath(lidPath, color = chestType.accentColor, style = Stroke(width = 4f))
        }

        // Central Ornate Gem Lock
        val lockCenter = Offset(cx, cy - boxH * 0.04f)
        drawCircle(color = Color(0xFF0A0D18), radius = boxW * 0.105f, center = lockCenter)
        drawCircle(color = chestType.accentColor, radius = boxW * 0.092f, center = lockCenter, style = Stroke(3.5f))
        val gem = Path().apply {
            moveTo(lockCenter.x, lockCenter.y - boxW * 0.055f)
            lineTo(lockCenter.x + boxW * 0.042f, lockCenter.y)
            lineTo(lockCenter.x, lockCenter.y + boxW * 0.055f)
            lineTo(lockCenter.x - boxW * 0.042f, lockCenter.y)
            close()
        }
        drawPath(gem, color = if (chestType == ChestType.WOODEN) Color(0xFFFDE68A) else chestType.accentColor)
    }
}
