package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.art.drawGlitchSmug
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.story.CutscenePlayer
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.spring

private val boltPoints =
    listOf(
        Offset(760f, -20f),
        Offset(640f, 250f),
        Offset(735f, 270f),
        Offset(560f, 520f),
        Offset(650f, 540f),
        Offset(520f, 740f),
    )
private const val BOLT_INK = 58f
private const val BOLT_YELLOW = 34f
private const val DOT_STEP = 40f
private const val DOT_RADIUS = 5f
private const val PIXEL_STEP = 48f
private const val PIXEL_SIZE = 8f
private const val TITLE_TILT = -5f
private const val HOST_SIZE = 236f
private const val BUBBLE_WIDTH = 250f
private const val GLITCH_BOX_WIDTH = 360f
private const val LINE_GAP_MILLIS = 250L
private val glitchAnchor = Offset(124f, 304f)

private fun boltLine(screen: Rect): List<Offset> {
    val first = boltPoints.first()
    val second = boltPoints[1]
    val last = boltPoints.last()
    val beforeLast = boltPoints[boltPoints.size - 2]
    val top = first + (first - second) * ((first.y - screen.top + 40f) / (second.y - first.y))
    val bottom = last + (last - beforeLast) * ((screen.bottom - last.y + 40f) / (last.y - beforeLast.y))
    return listOf(top) + boltPoints + bottom
}

private fun side(
    line: List<Offset>,
    edgeX: Float,
): Path =
    Path().apply {
        moveTo(edgeX, line.first().y)
        line.forEach { lineTo(it.x, it.y) }
        lineTo(edgeX, line.last().y)
        close()
    }

private fun polyline(line: List<Offset>): Path =
    Path().apply {
        moveTo(line.first().x, line.first().y)
        line.drop(1).forEach { lineTo(it.x, it.y) }
    }

fun DrawScope.drawBossIntro(
    host: Host,
    district: District,
    beatMillis: Long,
    bossName: String,
    lines: List<Line>,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val screen = viewport.screen
    val idle = if (reduceMotion) 0L else beatMillis
    val enter = if (reduceMotion) 1f else easeOut(progress(beatMillis, Motion.SHRINK_MILLIS))
    val line = boltLine(screen)
    val hostSide = side(line, screen.left - 40f)
    val glitchSide = side(line, screen.right + 40f)
    drawPath(glitchSide, Palette.RemixCard)
    clipPath(glitchSide) {
        var y = PIXEL_STEP / 2f
        while (y < screen.bottom) {
            var x = 28f + PIXEL_STEP * ((screen.left / PIXEL_STEP).toInt() - 1)
            while (x < screen.right) {
                drawRect(Palette.GlitchPink, Offset(x, y), Size(PIXEL_SIZE, PIXEL_SIZE), alpha = 0.25f)
                x += PIXEL_STEP
            }
            y += PIXEL_STEP
        }
    }
    drawPath(hostSide, host.colors.lightStage)
    clipPath(hostSide) {
        var y = DOT_STEP / 2f - DOT_STEP * ((-screen.top / DOT_STEP).toInt() + 1)
        while (y < screen.bottom) {
            var x = DOT_STEP / 2f - DOT_STEP * ((-screen.left / DOT_STEP).toInt() + 1)
            while (x < screen.right) {
                drawCircle(districtFill(district), DOT_RADIUS, Offset(x, y), alpha = 0.18f)
                x += DOT_STEP
            }
            y += DOT_STEP
        }
    }
    val bolt = polyline(line)
    val drawn =
        if (enter >= 1f) {
            bolt
        } else {
            Path().also {
                PathMeasure().apply { setPath(bolt, false) }.let { measure ->
                    measure.getSegment(
                        0f,
                        measure.length * enter,
                        it,
                    )
                }
            }
        }
    drawPath(drawn, Palette.Ink, style = Stroke(BOLT_INK, join = StrokeJoin.Miter, cap = StrokeCap.Butt, miter = 10f))
    drawPath(
        drawn,
        Palette.BitsyYellow,
        style = Stroke(BOLT_YELLOW, join = StrokeJoin.Miter, cap = StrokeCap.Butt, miter = 10f),
    )
    translate(lerp(-480f, 0f, enter), bob(idle, 4f, Motion.BOB_PERIOD_MILLIS)) {
        drawHostStage(
            host,
            HostMood.Panicked,
            Offset(410f - HOST_SIZE / 2f, 660f - HOST_SIZE),
            HOST_SIZE,
            1f,
            idle > 0 && blinking(idle, seed = 9),
            0f,
            measurer,
            type,
        )
    }
    translate(lerp(520f, 0f, enter), bob(idle + 400, 4f, Motion.BOB_PERIOD_MILLIS)) {
        posed(Offset(1010f, 660f), 0f, 1.3768f, 1.3768f, glitchAnchor) { drawGlitchSmug(echoShift(idle)) }
    }
    val slam =
        if (reduceMotion) {
            1f
        } else {
            lerp(
                2.4f,
                1f,
                spring(beatMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS),
            )
        }
    drawSticker(
        measurer,
        Labels.Stage.BOSS,
        Sticker(type.display, 150f, Palette.White, outline = 22f, shadow = 12f),
        Offset(STAGE_WIDTH / 2, 110f),
        rotationDegrees = TITLE_TILT,
        scale = slam,
    )
    drawSticker(
        measurer,
        bossName,
        Sticker(type.display, 56f, Palette.BitsyYellow, outline = 12f, shadow = 0f),
        Offset(STAGE_WIDTH / 2, 222f),
        rotationDegrees = TITLE_TILT,
    )
    val speaking = beatMillis - Motion.SHRINK_MILLIS
    var startsAt = 0L
    listOf(
        lines.firstOrNull { it.speaker == host.speaker } to
            BubbleSpot(Offset(26f, 360f), BUBBLE_WIDTH, 28f, TailSpot.Right(40f)),
        lines.firstOrNull { it.speaker == Speaker.Glitch } to
            BubbleSpot(Offset(860f, 196f), GLITCH_BOX_WIDTH, 32f, TailSpot.None),
    ).forEach { (line, spot) ->
        if (line == null) return@forEach
        val lineMillis = speaking - startsAt
        if (reduceMotion || lineMillis >= 0) {
            val typed =
                if (reduceMotion) {
                    line.text.length
                } else {
                    minOf(
                        line.text.length,
                        (
                            lineMillis *
                                CutscenePlayer.CHARACTERS_PER_SECOND /
                                1000
                        ).toInt(),
                    )
                }
            drawStoryBubble(line, typed, spot, measurer, type)
        }
        startsAt += line.text.length * 1000L / CutscenePlayer.CHARACTERS_PER_SECOND + LINE_GAP_MILLIS
    }
}
