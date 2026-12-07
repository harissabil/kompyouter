package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.scenes.districtFill
import id.harissabil.kompyouter.scenes.districtText
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.spring
import id.harissabil.kompyouter.theme.svgPath

private const val PIP_Y = 38f
private const val CURRENT_PIP_RADIUS = 26f
private const val PIP_RADIUS = 19f
private const val DONE_PIP_RADIUS = 21f
private const val PIP_MARK_STROKE = 3.5f
private const val PIP_GAP = 7f
private const val FIRST_PIP_LEFT = 14f
private const val COMMAND_Y = 112f
private const val FUSE_HEIGHT = 60f
private const val FUSE_START = 64f
private const val FUSE_END = 410f
private const val RESULT_Y = 400f
private const val RESULT_RADIUS = 70f
private val spark = svgPath("M0 9 L7 27 L26 25 L11 37 L20 55 L0 44 L-20 55 L-11 37 L-26 25 L-7 27 Z")
private val check = svgPath("M-34 3 L-10 27 L37 -25")
private val cross = svgPath("M-26 -26 L26 26 M26 -26 L-26 26")
private val pipTick = svgPath("M-7 0 L-2 5 L7 -5")
private val pipCross = svgPath("M-5 -5 L5 5 M5 -5 L-5 5")

enum class Pip { Waiting, Current, Won, Lost }

data class DailyHud(
    val pips: List<Pip>,
    val districts: List<District>,
    val score: Int,
)

fun DrawScope.drawDailyHud(
    hud: DailyHud,
    measurer: TextMeasurer,
    type: GameType,
) {
    var left = FIRST_PIP_LEFT
    hud.pips.forEachIndexed { index, pip ->
        val radius =
            when (pip) {
                Pip.Current -> CURRENT_PIP_RADIUS
                Pip.Won, Pip.Lost -> DONE_PIP_RADIUS
                Pip.Waiting -> PIP_RADIUS
            }
        val center = Offset(left + radius, PIP_Y)
        when (pip) {
            Pip.Current -> {
                inkCircle(center.x, center.y + 4f, radius - 2.5f, Palette.Ink, 5f)
                inkCircle(center.x, center.y, radius - 2.5f, Palette.Cream, 5f)
                drawSticker(
                    measurer,
                    (index + 1).toString(),
                    Sticker(type.display, 22f, Palette.Ink, outline = 0f, shadow = 0f),
                    center,
                )
            }

            Pip.Waiting -> {
                drawCircle(Palette.Ink.copy(alpha = 0.35f), radius - 2f, center)
                inkCircle(center.x, center.y, radius - 2f, Palette.Ink.copy(alpha = 0f), 4f)
            }

            Pip.Won -> {
                val district = hud.districts[index]
                inkCircle(center.x, center.y, radius - 2f, districtFill(district), 4f)
                translate(center.x, center.y) { inkLine(pipTick, PIP_MARK_STROKE, districtText(district)) }
            }

            Pip.Lost -> {
                inkCircle(center.x, center.y, radius - 2f, Palette.InkMuted, 4f)
                translate(center.x, center.y) { inkLine(pipCross, PIP_MARK_STROKE, Palette.GlitchPink) }
            }
        }
        left += radius * 2 + PIP_GAP
    }
    val scoreSticker = Sticker(type.terminal, 30f, Palette.Cream, outline = 0f, shadow = 0f)
    val text = hud.score.toString()
    val width = measureSticker(measurer, text, scoreSticker).width + 24f
    val right = PortraitStage.width - 14f
    drawRoundRect(Palette.Ink, Offset(right - width, 14f), Size(width, 34f), CornerRadius(12f))
    drawSticker(measurer, text, scoreSticker, Offset(right - width / 2, 32f))
}

private const val COMMAND_WIDTH = 380f

fun DrawScope.drawDailyCommand(
    command: String,
    beatMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val leaving = progress(beatMillis - Stage.COMMAND_MILLIS, Motion.SHRINK_MILLIS)
    if (leaving >= 1f) return
    val slam = lerp(1.6f, 1f, spring(beatMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS))
    val sticker = Sticker(type.display, fontSize = 72f, fill = Palette.BitsyYellow, outline = 16f, shadow = 9f)
    val fit = minOf(1f, COMMAND_WIDTH / measureSticker(measurer, command, sticker).width)
    drawSticker(
        measurer = measurer,
        text = command,
        sticker = sticker.copy(fontSize = sticker.fontSize * fit),
        center = Offset(PortraitStage.width / 2, COMMAND_Y),
        rotationDegrees = -4f,
        scale = if (reduceMotion) 1f else slam * lerp(1f, 0.6f, leaving),
        alpha = 1f - leaving,
    )
}

fun DrawScope.drawDailyFuse(
    fuseLeft: Float,
    millisLeft: Long,
    viewport: Viewport,
    reduceMotion: Boolean,
    drawHostIcon: DrawScope.(Offset) -> Unit,
) {
    val top = viewport.safe.bottom - FUSE_HEIGHT
    drawRect(Palette.Ink, Offset(viewport.screen.left, top), Size(viewport.screen.width, viewport.screen.bottom - top))
    val y = top + FUSE_HEIGHT / 2
    val sparkX = lerp(FUSE_START, FUSE_END, fuseLeft)
    inkLine(svgPath("M$sparkX $y H$FUSE_END"), 7f, Palette.InkSoft)
    if (fuseLeft > 0f) {
        val burning = svgPath("M$FUSE_START $y H$sparkX")
        inkLine(burning, 10f, Palette.Copper)
        inkLine(burning, 3f, dashes = floatArrayOf(5f, 11f))
        val warning = millisLeft < Motion.FUSE_WARNING_MILLIS && !reduceMotion
        val grow = if (warning) lerp(1.5f, 1f, millisLeft.toFloat() / Motion.FUSE_WARNING_MILLIS) else 1f
        translate(sparkX, top - 4f) {
            scale(0.85f * grow, Offset(0f, 34f)) {
                drawPath(spark, Palette.BitsyYellow)
                inkLine(spark, 4f, Palette.SchedOrange)
            }
        }
    }
    drawHostIcon(Offset(22f, y - 7f))
}

fun DrawScope.drawDailyResult(
    outcome: Outcome,
    beatMillis: Long,
    reduceMotion: Boolean,
) {
    if (outcome == Outcome.Lost && beatMillis < Motion.CRASH_FLASH_MILLIS && !reduceMotion) {
        drawRect(Palette.CrashBlue, Offset.Zero, PortraitStage, alpha = 0.85f)
    }
    val landMillis = if (outcome == Outcome.Won) beatMillis - Motion.HIT_STOP_MILLIS else beatMillis
    if (landMillis < 0) return
    val center = Offset(PortraitStage.width / 2, RESULT_Y)
    val landed = spring(landMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS)
    rotate(if (reduceMotion) 0f else -8f * landed, center) {
        scale(if (reduceMotion) 1f else lerp(2f, 1f, landed), center) {
            inkCircle(center.x, center.y + Ink.SHADOW_OFFSET, RESULT_RADIUS, Palette.Ink, Ink.HEAVY)
            inkCircle(
                center.x,
                center.y,
                RESULT_RADIUS,
                if (outcome ==
                    Outcome.Won
                ) {
                    Palette.KompyLime
                } else {
                    Palette.GlitchPink
                },
                Ink.HEAVY,
            )
            translate(center.x, center.y) { inkLine(if (outcome == Outcome.Won) check else cross, 17f) }
        }
    }
}

private const val HINT_Y = 180f
private const val HINT_PAD_X = 18f
private const val HINT_HEIGHT = 40f

fun DrawScope.drawDailyHint(
    text: String,
    alpha: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    if (alpha <= 0f) return
    val sticker =
        Sticker(type.body, 20f, Palette.Cream.copy(alpha = alpha), outline = 0f, shadow = 0f, weight = FontWeight.Bold)
    val width = measureSticker(measurer, text, sticker).width + HINT_PAD_X * 2
    drawRoundRect(
        Palette.Ink.copy(alpha = alpha),
        Offset(PortraitStage.width / 2 - width / 2, HINT_Y - HINT_HEIGHT / 2),
        Size(width, HINT_HEIGHT),
        CornerRadius(HINT_HEIGHT / 2),
    )
    drawSticker(measurer, text, sticker, Offset(PortraitStage.width / 2, HINT_Y))
}
