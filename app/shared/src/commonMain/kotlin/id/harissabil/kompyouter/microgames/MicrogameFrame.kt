package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.overshoot
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.spring
import id.harissabil.kompyouter.theme.svgPath

private const val FUSE_BAR_HEIGHT = 70f
private const val FUSE_START = 90f
private const val COMMAND_Y = 228f
private const val FUSE_END_MARGIN = 30f
private val fuseY = FUSE_BAR_HEIGHT / 2
private val spark = svgPath("M0 -26 L7 -8 L26 -10 L11 2 L20 20 L0 9 L-20 20 L-11 2 L-26 -10 L-7 -8 Z")
private val check = svgPath("M-46 4 L-14 36 L50 -34")
private val cross = svgPath("M-36 -36 L36 36 M36 -36 L-36 36")

data class FrameState(
    val command: String,
    val beatMillis: Long,
    val fuseLeft: Float,
    val fuseMillisLeft: Long,
    val result: Outcome?,
)

fun DrawScope.drawMicrogameFrame(
    frame: FrameState,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
    commandFill: Color = Palette.White,
    commandY: Float = COMMAND_Y,
    drawHostIcon: DrawScope.(Offset) -> Unit,
) {
    if (frame.result == null) drawCommand(frame, viewport.screen, measurer, type, reduceMotion, commandFill, commandY)
    val warning = frame.result == null && frame.fuseMillisLeft < Motion.FUSE_WARNING_MILLIS && !reduceMotion
    val sparkScale = if (warning) lerp(1.6f, 1f, frame.fuseMillisLeft.toFloat() / Motion.FUSE_WARNING_MILLIS) else 1f
    drawFuse(frame.fuseLeft, sparkScale, viewport.screen, viewport.safe, drawHostIcon)
    frame.result?.let { drawResult(it, frame.beatMillis, viewport.screen, reduceMotion) }
}

private fun DrawScope.drawCommand(
    frame: FrameState,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
    fill: Color,
    centerY: Float,
) {
    val leaving = progress(frame.beatMillis - Stage.COMMAND_MILLIS, Motion.SHRINK_MILLIS)
    if (leaving >= 1f) return
    val arriving = progress(frame.beatMillis, Motion.FADE_MILLIS)
    val slam = lerp(1.6f, 1f, spring(frame.beatMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS))
    val scale = if (reduceMotion) 1f else slam * lerp(1f, 0.5f, leaving)
    val alpha = if (reduceMotion) arriving * (1f - leaving) else 1f - leaving
    if (!reduceMotion &&
        frame.beatMillis < Motion.COMMAND_FLASH_MILLIS
    ) {
        drawRect(Palette.White, screen.topLeft, screen.size, alpha = 0.7f)
    }
    drawSticker(
        measurer = measurer,
        text = frame.command,
        sticker = Sticker(type.display, fontSize = 150f, fill = fill, outline = 22f, shadow = 12f),
        center = Offset(STAGE_WIDTH / 2, centerY),
        rotationDegrees = -4f,
        scale = scale,
        alpha = alpha,
    )
}

private fun DrawScope.drawFuse(
    fuseLeft: Float,
    sparkScale: Float,
    screen: Rect,
    safe: Rect,
    drawHostIcon: DrawScope.(Offset) -> Unit,
) {
    val barTop = safe.bottom - FUSE_BAR_HEIGHT
    drawRect(Palette.Ink, Offset(screen.left, barTop), Size(screen.width, screen.bottom - barTop))
    translate(safe.left, barTop) {
        val fuseEnd = safe.width - FUSE_END_MARGIN
        val sparkX = lerp(FUSE_START, fuseEnd, fuseLeft)
        inkLine(svgPath("M$sparkX $fuseY H$fuseEnd"), Ink.BOLD, Palette.InkSoft)
        if (fuseLeft > 0f) {
            val burning = svgPath("M$FUSE_START $fuseY H$sparkX")
            inkLine(burning, 12f, Palette.Copper)
            inkLine(burning, Ink.THIN, dashes = floatArrayOf(6f, 14f))
            translate(sparkX, fuseY) {
                scale(sparkScale, Offset.Zero) {
                    drawPath(spark, Palette.BitsyYellow)
                    inkLine(spark, Ink.THIN, Palette.SchedOrange)
                }
            }
        }
        drawHostIcon(Offset(44f, fuseY))
    }
}

private fun DrawScope.drawResult(
    outcome: Outcome,
    beatMillis: Long,
    screen: Rect,
    reduceMotion: Boolean,
) {
    if (outcome == Outcome.Lost && beatMillis < Motion.CRASH_FLASH_MILLIS && !reduceMotion) {
        drawRect(Palette.CrashBlue, screen.topLeft, screen.size, alpha = 0.85f)
    }
    val landMillis = if (outcome == Outcome.Won) beatMillis - Motion.HIT_STOP_MILLIS else beatMillis
    if (landMillis < 0) return
    val center = Offset(STAGE_WIDTH / 2, 330f)
    val landed = spring(landMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS)
    val scale = if (reduceMotion) 1f else lerp(2f, 1f, landed)
    val tilt = if (reduceMotion) 0f else -8f * landed
    rotate(tilt, center) {
        scale(scale, center) {
            inkCircle(center.x, center.y + Ink.SHADOW_OFFSET, 96f, Palette.Ink, Ink.HEAVY)
            when (outcome) {
                Outcome.Won -> {
                    inkCircle(center.x, center.y, 96f, Palette.KompyLime, Ink.HEAVY)
                    translate(center.x, center.y) { inkLine(check, 22f) }
                }

                Outcome.Lost -> {
                    inkCircle(center.x, center.y, 96f, Palette.GlitchPink, Ink.HEAVY)
                    translate(center.x, center.y) { inkLine(cross, 22f) }
                }
            }
        }
    }
}
