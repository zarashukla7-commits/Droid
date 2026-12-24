package com.glori.ai.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun GloriHolographicOrb(
    sizeDp: Int = 140,
    onTap: () -> Unit = {},
    onLongPress: () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "glori_orb")

    val rotationFast by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4500, easing = LinearEasing)),
        label = "rot_fast"
    )
    val rotationSlow by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing)),
        label = "rot_slow"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(
        modifier = Modifier
            .size(sizeDp.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onTap() },
                    onLongPress = { onLongPress() }
                )
            }
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = (size.minDimension / 2f) * 0.72f * pulse

        // Outer volumetric glow (Cyan + Electric Blue + Violet)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x8800F5FF),
                    Color(0x445E60CE),
                    Color(0x117B2CBF),
                    Color.Transparent
                ),
                center = center,
                radius = size.minDimension / 2f
            ),
            radius = size.minDimension / 2f,
            center = center
        )

        // Outer holographic dashed ring
        rotate(degrees = rotationSlow, pivot = center) {
            drawArc(
                color = Color(0xCC00F5FF),
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - baseRadius * 1.15f, center.y - baseRadius * 1.15f),
                size = Size(baseRadius * 2.3f, baseRadius * 2.3f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xAA9D4EDD),
                startAngle = 160f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(center.x - baseRadius * 1.15f, center.y - baseRadius * 1.15f),
                size = Size(baseRadius * 2.3f, baseRadius * 2.3f),
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )
        }

        // Inner high-speed ring
        rotate(degrees = rotationFast, pivot = center) {
            drawArc(
                color = Color(0xFF38BDF8),
                startAngle = 30f,
                sweepAngle = 210f,
                useCenter = false,
                topLeft = Offset(center.x - baseRadius * 0.85f, center.y - baseRadius * 0.85f),
                size = Size(baseRadius * 1.7f, baseRadius * 1.7f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }

        // Glowing central intelligence core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White,
                    Color(0xFF00F5FF),
                    Color(0xFF3B82F6),
                    Color(0x004C1D95)
                ),
                center = center,
                radius = baseRadius * 0.62f
            ),
            radius = baseRadius * 0.62f,
            center = center
        )

        // Orbiting energy particles
        for (i in 0 until 8) {
            val angle = Math.toRadians((rotationFast + i * 45).toDouble())
            val px = center.x + cos(angle).toFloat() * baseRadius * 0.98f
            val py = center.y + sin(angle).toFloat() * baseRadius * 0.98f
            drawCircle(
                color = if (i % 2 == 0) Color(0xFF00F5FF) else Color(0xFFE0AAFF),
                radius = 4f,
                center = Offset(px, py)
            )
        }
    }
}
