package com.vloik.strummeter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted

/**
 * A neon line graph with a scale.
 * [yLabels] go from the bottom to the top, one for each grid line, spread evenly from 0 to [yMax].
 * [xLabels] go from the left to the right, spread evenly. The first is left-aligned, the last right-aligned.
 */
@Composable
fun NeonGraph(
    points: List<GraphPoint>,
    yMax: Float,
    yLabels: List<String>,
    xLabels: List<String>,
    modifier: Modifier = Modifier,
) {
    val flag = StrumTheme.flag
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = TextMuted)

    Canvas(modifier = modifier) {
        val yTexts = yLabels.map { textMeasurer.measure(it, labelStyle) }
        val xTexts = xLabels.map { textMeasurer.measure(it, labelStyle) }
        val gap = 6.dp.toPx()
        val labelHeight = (yTexts + xTexts).maxOfOrNull { it.size.height } ?: 0
        val plot = Rect(
            left = (yTexts.maxOfOrNull { it.size.width } ?: 0) + gap,
            // Half a label above the top line, so the top label is not cut.
            top = labelHeight / 2f,
            right = size.width,
            bottom = size.height - labelHeight - gap,
        )

        drawGrid(plot, yTexts, gap)
        drawTimeLabels(plot, xTexts, gap)
        if (points.size >= 2) drawLine(plot, points, yMax, flag.gradient, flag.primary)
    }
}

private fun DrawScope.drawGrid(plot: Rect, yTexts: List<TextLayoutResult>, gap: Float) {
    if (yTexts.size < 2) return
    val dash = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()))
    yTexts.forEachIndexed { index, text ->
        val y = plot.bottom - plot.height * index / (yTexts.size - 1)
        drawLine(TextMuted.copy(alpha = 0.25f), Offset(plot.left, y), Offset(plot.right, y), 1.dp.toPx(), pathEffect = dash)
        drawText(text, topLeft = Offset(plot.left - gap - text.size.width, y - text.size.height / 2f))
    }
}

private fun DrawScope.drawTimeLabels(plot: Rect, xTexts: List<TextLayoutResult>, gap: Float) {
    if (xTexts.isEmpty()) return
    xTexts.forEachIndexed { index, text ->
        val fraction = if (xTexts.size == 1) 1f else index / (xTexts.size - 1f)
        val x = plot.left + plot.width * fraction
        // Left edge: the text starts at x. Right edge: the text ends at x. Between: the text is centered.
        val textLeft = x - text.size.width * fraction
        drawText(text, topLeft = Offset(textLeft, plot.bottom + gap))
    }
}

private fun DrawScope.drawLine(
    plot: Rect,
    points: List<GraphPoint>,
    yMax: Float,
    gradient: List<Color>,
    fillColor: Color,
) {
    val offsets = points.map {
        Offset(plot.left + plot.width * it.x, plot.bottom - plot.height * (it.y / yMax).coerceIn(0f, 1f))
    }
    val line = Path().apply {
        moveTo(offsets.first().x, offsets.first().y)
        offsets.drop(1).forEach { lineTo(it.x, it.y) }
    }
    val fill = Path().apply {
        addPath(line)
        lineTo(offsets.last().x, plot.bottom)
        lineTo(offsets.first().x, plot.bottom)
        close()
    }
    drawPath(
        fill,
        Brush.verticalGradient(listOf(fillColor.copy(alpha = 0.35f), fillColor.copy(alpha = 0f)), plot.top, plot.bottom),
    )
    val lineBrush = Brush.horizontalGradient(gradient)
    // A wide, faint stroke under the main stroke makes the neon glow.
    drawPath(line, lineBrush, alpha = 0.25f, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(line, lineBrush, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}
