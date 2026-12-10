package com.vloik.strummeter.ui.meter

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vloik.strummeter.ui.theme.NightSurface
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted

private const val START_ANGLE = 135f
private const val SWEEP_ANGLE = 270f

/** A round speedometer with a neon arc in the flag colors. */
@Composable
fun NeonGauge(
    value: Float,
    maxValue: Float,
    label: String,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val fraction by animateFloatAsState(
        targetValue = (value / maxValue).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "gauge",
    )
    val flag = StrumTheme.flag
    // The first color again at the end, so the sweep gradient has no hard edge.
    val brush = Brush.sweepGradient(flag.gradient + flag.gradient.first())

    Box(modifier = modifier.aspectRatio(1f), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = size.minDimension * 0.07f
            drawGaugeArc(SWEEP_ANGLE, Brush.linearGradient(listOf(NightSurface, NightSurface)), strokeWidth)
            // Wide, faint strokes under the main stroke make the neon glow.
            drawGaugeArc(SWEEP_ANGLE * fraction, brush, strokeWidth * 2.2f, alpha = 0.12f)
            drawGaugeArc(SWEEP_ANGLE * fraction, brush, strokeWidth * 1.5f, alpha = 0.25f)
            drawGaugeArc(SWEEP_ANGLE * fraction, brush, strokeWidth)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "%.1f".format(value),
                fontSize = 64.sp,
                fontWeight = FontWeight.Black,
                color = flag.accent,
            )
            Text(text = unit, style = MaterialTheme.typography.titleMedium, color = flag.primary)
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        }
    }
}

private fun DrawScope.drawGaugeArc(sweep: Float, brush: Brush, strokeWidth: Float, alpha: Float = 1f) {
    val inset = size.minDimension * 0.1f
    drawArc(
        brush = brush,
        startAngle = START_ANGLE,
        sweepAngle = sweep,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2, size.height - inset * 2),
        alpha = alpha,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
    )
}
