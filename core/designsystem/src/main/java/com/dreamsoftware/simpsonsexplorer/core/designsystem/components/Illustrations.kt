package com.dreamsoftware.simpsonsexplorer.core.designsystem.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dreamsoftware.simpsonsexplorer.core.designsystem.SimpsonsColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original donut motif. Drawn with primitives so it renders identically on every
 * platform and in Roborazzi without bitmap assets.
 */
@Composable
fun DonutIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val center = this.center
        drawCircle(color = SimpsonsColors.ink, radius = radius, center = center)
        drawCircle(color = SimpsonsColors.donut, radius = radius * 0.94f, center = center)
        drawCircle(color = SimpsonsColors.cream, radius = radius * 0.34f, center = center)
        drawCircle(
            color = SimpsonsColors.ink,
            radius = radius * 0.34f,
            center = center,
            style = Stroke(width = radius * 0.08f),
        )

        val sprinkleColors = listOf(
            SimpsonsColors.sky,
            SimpsonsColors.mint,
            SimpsonsColors.yellowDeep,
            Color.White,
        )
        repeat(8) { index ->
            val angle = (Math.PI / 4.0 * index).toFloat()
            val start = Offset(
                x = center.x + cos(angle) * radius * 0.55f,
                y = center.y + sin(angle) * radius * 0.55f,
            )
            val end = Offset(
                x = center.x + cos(angle) * radius * 0.78f,
                y = center.y + sin(angle) * radius * 0.78f,
            )
            drawLine(
                color = sprinkleColors[index % sprinkleColors.size],
                start = start,
                end = end,
                strokeWidth = radius * 0.09f,
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Cloud motif used by empty states.
 */
@Composable
fun CloudIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val width = this.size.width
        val height = this.size.height
        val ink = SimpsonsColors.ink
        val fill = SimpsonsColors.paper

        fun blob(centerX: Float, centerY: Float, radius: Float) {
            drawCircle(color = ink, radius = radius + 3f, center = Offset(centerX, centerY))
            drawCircle(color = fill, radius = radius, center = Offset(centerX, centerY))
        }

        drawRoundRect(
            color = ink,
            topLeft = Offset(width * 0.08f, height * 0.5f - 3f),
            size = androidx.compose.ui.geometry.Size(width * 0.84f, height * 0.38f + 6f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(height * 0.19f),
        )
        drawRoundRect(
            color = fill,
            topLeft = Offset(width * 0.08f, height * 0.5f),
            size = androidx.compose.ui.geometry.Size(width * 0.84f, height * 0.38f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(height * 0.19f),
        )
        blob(width * 0.32f, height * 0.48f, height * 0.2f)
        blob(width * 0.5f, height * 0.38f, height * 0.26f)
        blob(width * 0.68f, height * 0.5f, height * 0.19f)
    }
}

/**
 * Star burst used by error states.
 */
@Composable
fun StarBurstIllustration(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val outer = this.size.minDimension / 2f
        val inner = outer * 0.52f
        val center = this.center
        val points = 8
        val path = Path()
        repeat(points * 2) { index ->
            val radius = if (index % 2 == 0) outer else inner
            val angle = (Math.PI / points * index - Math.PI / 2).toFloat()
            val x = center.x + cos(angle) * radius
            val y = center.y + sin(angle) * radius
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = SimpsonsColors.tomato)
        drawPath(path = path, color = SimpsonsColors.ink, style = Stroke(width = 4f))
    }
}

/**
 * Animated progress ring for physical devices and interactive use.
 */
@Composable
fun LoadingRing(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "LoadingRingTransition")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "LoadingRingAngle",
    )
    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer(rotationZ = angle),
    ) {
        val stroke = this.size.minDimension * 0.12f
        drawCircle(
            color = SimpsonsColors.ink.copy(alpha = 0.15f),
            radius = this.size.minDimension / 2f - stroke,
            style = Stroke(width = stroke),
        )
        drawArc(
            color = SimpsonsColors.skyDeep,
            startAngle = -90f,
            sweepAngle = 260f,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
        drawCircle(
            color = SimpsonsColors.yellow,
            radius = this.size.minDimension * 0.16f,
        )
    }
}
