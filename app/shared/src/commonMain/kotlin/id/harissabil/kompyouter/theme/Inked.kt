package id.harissabil.kompyouter.theme

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser

fun svgPath(data: String): Path = PathParser().parsePathString(data).toPath()

fun inkStroke(
    width: Float,
    dashes: FloatArray? = null,
) = Stroke(
    width = width,
    cap = StrokeCap.Round,
    join = StrokeJoin.Round,
    pathEffect = dashes?.let { PathEffect.dashPathEffect(it) },
)

fun DrawScope.inkPath(
    path: Path,
    fill: Color,
    strokeWidth: Float,
) {
    drawPath(path, fill)
    drawPath(path, Palette.Ink, style = inkStroke(strokeWidth))
}

fun DrawScope.inkLine(
    path: Path,
    strokeWidth: Float,
    color: Color = Palette.Ink,
    dashes: FloatArray? = null,
) {
    drawPath(path, color, style = inkStroke(strokeWidth, dashes))
}

fun DrawScope.inkRect(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    fill: Color,
    strokeWidth: Float,
    radius: Float = 0f,
    dashes: FloatArray? = null,
) {
    val topLeft = Offset(left, top)
    val size = Size(width, height)
    val corner = CornerRadius(radius)
    drawRoundRect(fill, topLeft, size, corner)
    drawRoundRect(Palette.Ink, topLeft, size, corner, style = inkStroke(strokeWidth, dashes))
}

fun DrawScope.inkCircle(
    centerX: Float,
    centerY: Float,
    radius: Float,
    fill: Color,
    strokeWidth: Float,
    strokeColor: Color = Palette.Ink,
) {
    val center = Offset(centerX, centerY)
    drawCircle(fill, radius, center)
    drawCircle(strokeColor, radius, center, style = inkStroke(strokeWidth))
}

fun DrawScope.inkOval(
    centerX: Float,
    centerY: Float,
    radiusX: Float,
    radiusY: Float,
    fill: Color,
    strokeWidth: Float? = null,
) {
    val topLeft = Offset(centerX - radiusX, centerY - radiusY)
    val size = Size(radiusX * 2, radiusY * 2)
    drawOval(fill, topLeft, size)
    if (strokeWidth != null) drawOval(Palette.Ink, topLeft, size, style = inkStroke(strokeWidth))
}
