package id.harissabil.kompyouter.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.floor

fun DrawScope.drawDots(
    screen: Rect,
    step: Float,
    radius: Float,
    color: Color,
) {
    val columns = floor(screen.left / step).toInt()..floor(screen.right / step).toInt()
    val rows = floor(screen.top / step).toInt()..floor(screen.bottom / step).toInt()
    val dots = columns.flatMap { column -> rows.map { row -> Offset(step / 2 + column * step, step / 2 + row * step) } }
    drawPoints(dots, PointMode.Points, color, strokeWidth = radius * 2, cap = StrokeCap.Round)
}
