package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.drawPaxOnSkateboard
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.anchor
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

sealed interface Banner {
    data class SpeedUp(
        val text: String,
    ) : Banner

    data class GameOver(
        val text: String,
        val hint: String,
    ) : Banner
}

data class BetweenState(
    val cleared: Int,
    val lives: Int,
    val face: PaxFace,
    val banner: Banner?,
    val beatMillis: Long,
)

private const val HALFTONE_STEP = 30f
private const val PAX_SIZE = 230f
private const val PAX_TOP = 452f
private val lifeFlap = svgPath("M7 8 L32 26 L57 8")
private val lostLifeCross = svgPath("M22 14 L42 32 M42 14 L22 32")
private val flyingLetters =
    listOf(Offset(105f, 114f) to -18f, Offset(1155f, 134f) to 14f) +
        listOf(Offset(185f, 584f) to 10f, Offset(1095f, 584f) to -12f)

fun DrawScope.drawBetweenBeat(
    between: BetweenState,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val screen = viewport.screen
    val safe = viewport.safe
    drawRect(Palette.PaxBlue, screen.topLeft, screen.size)
    drawPoints(halftone(screen), PointMode.Points, Palette.PaxBlueLight, strokeWidth = 10f, cap = StrokeCap.Round)
    flyingLetters.forEach { (stagePoint, angle) ->
        val center = screen.anchor(stagePoint)
        rotate(angle, center) { inkRect(center.x - 35f, center.y - 24f, 70f, 48f, Palette.Cream, Ink.REGULAR, 8f) }
    }
    drawLives(between.lives, safe)
    drawSticker(
        measurer = measurer,
        text = between.cleared.toString(),
        sticker = Sticker(type.display, fontSize = 120f, fill = Palette.BitsyYellow, outline = 18f, shadow = 10f),
        center = Offset(STAGE_WIDTH / 2, safe.top + 96f),
    )
    val entering = progress(between.beatMillis, Motion.SHRINK_MILLIS)
    when (val banner = between.banner) {
        is Banner.SpeedUp -> drawSpeedUp(banner.text, entering, screen, measurer, type, reduceMotion)
        is Banner.GameOver -> drawGameOver(banner, entering, screen, measurer, type, reduceMotion)
        null -> Unit
    }
    val bounce = progress(between.beatMillis, Motion.SQUASH_MILLIS * 2)
    val squash = if (reduceMotion) 1f else 1f + 0.14f * (1f - bounce) * sin(bounce * PI.toFloat() * 3f)
    drawPaxOnSkateboard(
        face = between.face,
        topLeft = Offset((STAGE_WIDTH - PAX_SIZE) / 2, screen.bottom - (STAGE_HEIGHT - PAX_TOP)),
        size = PAX_SIZE,
        squash = squash,
    )
}

private fun halftone(screen: Rect): List<Offset> {
    val columns = floor(screen.left / HALFTONE_STEP).toInt()..floor(screen.right / HALFTONE_STEP).toInt()
    val rows = floor(screen.top / HALFTONE_STEP).toInt()..floor(screen.bottom / HALFTONE_STEP).toInt()
    return columns.flatMap { column ->
        rows.map { row -> Offset(15f + column * HALFTONE_STEP, 15f + row * HALFTONE_STEP) }
    }
}

private fun DrawScope.drawLives(
    lives: Int,
    safe: Rect,
) {
    repeat(Stage.STARTING_LIVES) { slot ->
        translate(safe.left + 40f + slot * 74f, safe.top + 40f) {
            if (slot < lives) {
                inkRect(4f, 4f, 56f, 38f, Palette.Cream, 5f, radius = 7f)
                inkLine(lifeFlap, 5f)
            } else {
                inkRect(4f, 4f, 56f, 38f, Palette.PaxBlueDeep, 5f, radius = 7f, dashes = floatArrayOf(4f, 10f))
                inkLine(lostLifeCross, 5f)
            }
        }
    }
}

private fun DrawScope.drawSpeedUp(
    text: String,
    entering: Float,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val slide = if (reduceMotion) 0f else lerp(screen.width, 0f, easeOut(entering))
    val alpha = if (reduceMotion) entering else 1f
    translate(slide, 0f) {
        rotate(-6f, Offset(640f, 330f)) {
            inkRect(screen.left - 200f, 268f, screen.width + 400f, 30f, Palette.KompyLime, Ink.REGULAR)
            inkRect(screen.left - 200f, 392f, screen.width + 400f, 22f, Palette.GlitchPink, Ink.REGULAR)
            drawRoundRect(Palette.Cream, Offset(120f, 244f), Size(220f, 14f), CornerRadius(7f))
            drawRoundRect(Palette.Cream, Offset(900f, 426f), Size(260f, 14f), CornerRadius(7f))
        }
        drawSticker(
            measurer = measurer,
            text = text,
            sticker = Sticker(type.display, fontSize = 168f, fill = Palette.White, outline = 24f, shadow = 14f),
            center = Offset(STAGE_WIDTH / 2, 340f),
            rotationDegrees = -6f,
            alpha = alpha,
        )
    }
}

private fun DrawScope.drawGameOver(
    banner: Banner.GameOver,
    entering: Float,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val alpha = if (reduceMotion) entering else 1f
    val scale = if (reduceMotion) 1f else lerp(0.4f, 1f, easeOut(entering))
    rotate(-6f, Offset(640f, 330f)) {
        inkRect(screen.left - 200f, 392f, screen.width + 400f, 22f, Palette.GlitchPink, Ink.REGULAR)
    }
    drawSticker(
        measurer = measurer,
        text = banner.text,
        sticker = Sticker(type.display, fontSize = 150f, fill = Palette.GlitchPink, outline = 22f, shadow = 12f),
        center = Offset(STAGE_WIDTH / 2, 280f),
        rotationDegrees = -6f,
        scale = scale,
        alpha = alpha,
    )
    drawSticker(
        measurer = measurer,
        text = banner.hint,
        sticker = Sticker(type.body, 40f, Palette.Cream, outline = 10f, shadow = 4f, weight = FontWeight.ExtraBold),
        center = Offset(STAGE_WIDTH / 2, 420f),
        alpha = alpha,
    )
}
