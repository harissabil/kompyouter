package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.drawPaxOnSkateboard
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.anchor
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.spring
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.sin

sealed interface Banner {
    data class SpeedUp(
        val text: String,
    ) : Banner

    data class Boss(
        val text: String,
    ) : Banner
}

data class BetweenState(
    val cleared: Int,
    val lives: Int,
    val face: PaxFace,
    val banner: Banner?,
    val beatMillis: Long,
    val rolledFrom: Int?,
    val lifeLost: Boolean,
    val line: Line?,
)

private const val HALFTONE_STEP = 30f
private const val PAX_SIZE = 230f
private const val PAX_TOP = 452f
private const val BUBBLE_TOP = 446f
private const val BUBBLE_WIDTH = 380f
private val lifeFlap = svgPath("M7 8 L32 26 L57 8")
private val lostLifeCross = svgPath("M22 14 L42 32 M42 14 L22 32")
private val lifeCrack = svgPath("M30 4 L26 16 L36 22 L28 34 L32 42")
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
    val t = between.beatMillis
    val idle = if (reduceMotion) 0L else t
    val pulse =
        if (between.banner is Banner.SpeedUp && !reduceMotion) {
            1f + 0.03f * sin(PI.toFloat() * progress(t - 120, Motion.BEAT_PULSE_MILLIS))
        } else {
            1f
        }
    scale(pulse, Offset(STAGE_WIDTH / 2, STAGE_HEIGHT / 2)) {
        drawRect(Palette.PaxBlue, screen.topLeft, screen.size)
        val drift = Motion.DOT_DRIFT_PER_SECOND * idle / 1000f
        drawDots(screen, HALFTONE_STEP, 5f, Palette.PaxBlueLight, Offset(drift, 0f))
        flyingLetters.forEach { (stagePoint, angle) ->
            val center =
                screen.anchor(stagePoint) +
                    Offset(0f, bob(idle + angle.toLong() * 97, 4f, Motion.BOB_PERIOD_MILLIS * 2))
            rotate(angle, center) { inkRect(center.x - 35f, center.y - 24f, 70f, 48f, Palette.Cream, Ink.REGULAR, 8f) }
        }
        drawLives(between.lives, between.lifeLost, safe, if (reduceMotion) Long.MAX_VALUE else t)
        drawCounter(between, safe, measurer, type, reduceMotion)
        val entering = progress(t, Motion.SHRINK_MILLIS)
        when (val banner = between.banner) {
            is Banner.SpeedUp -> {
                drawBanner(
                    banner.text,
                    Palette.White,
                    entering,
                    t,
                    screen,
                    measurer,
                    type,
                    reduceMotion,
                )
            }

            is Banner.Boss -> {
                drawBanner(
                    banner.text,
                    Palette.GlitchPink,
                    entering,
                    t,
                    screen,
                    measurer,
                    type,
                    reduceMotion,
                )
            }

            null -> {
                Unit
            }
        }
        val bounce = progress(t, Motion.SQUASH_MILLIS * 2)
        val squash =
            if (reduceMotion ||
                between.lifeLost
            ) {
                1f
            } else {
                1f + 0.14f * (1f - bounce) * sin(bounce * PI.toFloat() * 3f)
            }
        val wobble = if (reduceMotion || !between.lifeLost) 0f else 8f * (1f - bounce) * sin(bounce * PI.toFloat() * 5f)
        drawPaxOnSkateboard(
            face = between.face,
            topLeft =
                Offset(
                    (STAGE_WIDTH - PAX_SIZE) / 2,
                    screen.bottom - (STAGE_HEIGHT - PAX_TOP) + bob(idle, Motion.BOB_UNITS, Motion.BOB_PERIOD_MILLIS),
                ),
            size = PAX_SIZE,
            squash = squash,
            blink = idle > 0 && blinking(idle, seed = 3),
            wobbleDegrees = wobble,
        )
        between.line?.let { line ->
            if (t >= Motion.SHRINK_MILLIS || reduceMotion) {
                drawSpeech(
                    line,
                    Offset(790f, screen.bottom - (STAGE_HEIGHT - BUBBLE_TOP)),
                    BUBBLE_WIDTH,
                    Tail.Left,
                    measurer,
                    type,
                )
            }
        }
    }
}

private fun DrawScope.drawCounter(
    between: BetweenState,
    safe: Rect,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val counter = Sticker(type.display, fontSize = 120f, fill = Palette.BitsyYellow, outline = 18f, shadow = 10f)
    val center = Offset(STAGE_WIDTH / 2, safe.top + 96f)
    val from = between.rolledFrom
    val roll = progress(between.beatMillis, Motion.COUNTER_ROLL_MILLIS)
    if (from == null || reduceMotion || roll >= 1f) {
        drawSticker(measurer, between.cleared.toString(), counter, center)
        return
    }
    val travel = 150f * easeOut(roll)
    clipRect(center.x - 200f, center.y - 80f, center.x + 200f, center.y + 85f) {
        drawSticker(measurer, from.toString(), counter, center + Offset(0f, -travel))
        drawSticker(measurer, between.cleared.toString(), counter, center + Offset(0f, 150f - travel))
    }
}

private fun DrawScope.drawLives(
    lives: Int,
    lifeLost: Boolean,
    safe: Rect,
    beatMillis: Long,
) {
    val hop =
        if (lifeLost &&
            beatMillis < Motion.BEAT_PULSE_MILLIS
        ) {
            -10f * sin(PI.toFloat() * beatMillis / Motion.BEAT_PULSE_MILLIS)
        } else {
            0f
        }
    repeat(Stage.STARTING_LIVES) { slot ->
        translate(safe.left + 40f + slot * 74f, safe.top + 40f) {
            if (slot < lives) {
                translate(0f, hop) {
                    inkRect(4f, 4f, 56f, 38f, Palette.Cream, 5f, radius = 7f)
                    inkLine(lifeFlap, 5f)
                }
            } else {
                inkRect(4f, 4f, 56f, 38f, Palette.PaxBlueDeep, 5f, radius = 7f, dashes = floatArrayOf(4f, 10f))
                inkLine(lostLifeCross, 5f)
            }
            if (lifeLost && slot == lives && beatMillis < Motion.LIFE_FALL_MILLIS) drawFallingLife(beatMillis)
        }
    }
}

private fun DrawScope.drawFallingLife(millis: Long) {
    val seconds = millis / 1000f
    val drop = 0.5f * 2600f * seconds * seconds
    val spin = 420f * seconds
    translate(18f * seconds * 10f, drop) {
        rotate(spin, Offset(32f, 23f)) {
            inkRect(4f, 4f, 56f, 38f, Palette.Cream, 5f, radius = 7f)
            inkLine(lifeFlap, 5f)
            inkLine(lifeCrack, 4f)
        }
    }
}

private fun DrawScope.drawBanner(
    text: String,
    fill: Color,
    entering: Float,
    beatMillis: Long,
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
            sticker = Sticker(type.display, fontSize = 168f, fill = fill, outline = 24f, shadow = 14f),
            center = Offset(STAGE_WIDTH / 2, 340f),
            rotationDegrees = -6f,
            scale =
                if (reduceMotion) {
                    1f
                } else {
                    lerp(
                        3f,
                        1f,
                        spring(beatMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS),
                    )
                },
            alpha = alpha,
        )
    }
}
