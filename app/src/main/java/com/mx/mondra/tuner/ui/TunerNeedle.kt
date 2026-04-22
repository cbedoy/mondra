package com.mx.mondra.tuner.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

private val ColorTuned = Color(0xFF4CAF50)
private val ColorClose = Color(0xFFFFC107)
private val ColorOff = Color(0xFFF44336)

@Composable
fun TunerNeedle(
    cents: Float,
    modifier: Modifier = Modifier
) {
    val animatedCents = remember { Animatable(0f) }

    LaunchedEffect(cents) {
        animatedCents.animateTo(
            targetValue = cents,
            animationSpec = tween(durationMillis = 120)
        )
    }

    Canvas(modifier = modifier) {
        drawArc(animatedCents.value)
        drawNeedle(animatedCents.value)
        drawCenterDot()
    }
}

private fun DrawScope.drawArc(cents: Float) {
    val centerX = size.width / 2f
    val centerY = size.height * 0.85f
    val radius = size.width * 0.42f

    // Background arc
    for (angle in -90..90 step 1) {
        val rad = Math.toRadians(angle.toDouble() - 90.0)
        val x = centerX + radius * cos(rad).toFloat()
        val y = centerY + radius * sin(rad).toFloat()
        drawCircle(
            color = Color(0xFFE0E0E0),
            radius = 2f,
            center = Offset(x, y)
        )
    }

    // Tick marks at -50, -25, 0, +25, +50 cents
    listOf(-50f, -25f, 0f, 25f, 50f).forEach { mark ->
        val angle = (mark / 50f) * 90.0
        val rad = Math.toRadians(angle - 90.0)
        val innerR = radius - 14f
        val outerR = radius + 4f
        val color = if (mark == 0f) ColorTuned else Color(0xFF9E9E9E)
        drawLine(
            color = color,
            start = Offset(
                centerX + innerR * cos(rad).toFloat(),
                centerY + innerR * sin(rad).toFloat()
            ),
            end = Offset(
                centerX + outerR * cos(rad).toFloat(),
                centerY + outerR * sin(rad).toFloat()
            ),
            strokeWidth = if (mark == 0f) 4f else 2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawNeedle(cents: Float) {
    val centerX = size.width / 2f
    val centerY = size.height * 0.85f
    val needleLength = size.width * 0.40f

    val angle = (cents / 50f) * 90.0
    val rad = Math.toRadians(angle - 90.0)

    val needleColor = when {
        Math.abs(cents) <= 5f -> ColorTuned
        Math.abs(cents) <= 20f -> ColorClose
        else -> ColorOff
    }

    drawLine(
        color = needleColor,
        start = Offset(centerX, centerY),
        end = Offset(
            centerX + needleLength * cos(rad).toFloat(),
            centerY + needleLength * sin(rad).toFloat()
        ),
        strokeWidth = 5f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawCenterDot() {
    drawCircle(
        color = Color(0xFF616161),
        radius = 10f,
        center = Offset(size.width / 2f, size.height * 0.85f)
    )
}
