package com.vloik.strummeter.ui.meter

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.vloik.strummeter.ui.theme.StrumTheme

/** A neon line graph of the last values. The highest value touches the top. */
@Composable
fun LiveGraph(values: List<Float>, capacity: Int, modifier: Modifier = Modifier) {
    val flag = StrumTheme.flag
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val top = values.max().coerceAtLeast(1f)
        val stepX = size.width / (capacity - 1)
        val startX = size.width - stepX * (values.size - 1)

        val line = Path()
        values.forEachIndexed { index, value ->
            val point = Offset(startX + stepX * index, size.height * (1 - value / top))
            if (index == 0) line.moveTo(point.x, point.y) else line.lineTo(point.x, point.y)
        }

        val fill = Path().apply {
            addPath(line)
            lineTo(size.width, size.height)
            lineTo(startX, size.height)
            close()
        }
        drawPath(fill, Brush.verticalGradient(listOf(flag.primary.copy(alpha = 0.35f), flag.primary.copy(alpha = 0f))))

        val lineBrush = Brush.horizontalGradient(flag.gradient)
        drawPath(line, lineBrush, alpha = 0.25f, style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(line, lineBrush, style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}
