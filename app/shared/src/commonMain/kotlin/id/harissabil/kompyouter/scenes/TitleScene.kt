package id.harissabil.kompyouter.scenes

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.GLITCH_PEEK_HEIGHT
import id.harissabil.kompyouter.art.KOMPY_SIZE
import id.harissabil.kompyouter.art.YOU_HEIGHT
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.art.drawKompyWaving
import id.harissabil.kompyouter.art.drawYouArrow
import id.harissabil.kompyouter.art.drawYouCursor
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.TitleCopy
import id.harissabil.kompyouter.input.hiddenSystemCursor
import id.harissabil.kompyouter.input.mouseTracking
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.anchor
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.withStage

private const val BAND_TOP = 196f
private const val BAND_HEIGHT = 200f
private const val BAND_TILT = -5f
private const val STRIPE_WIDTH = 44f
private const val STRIPE_LEAN = 0.466f
private const val LOGO_LEFT = 70f
private const val LOGO_SIZE = 172f
private const val LOGO_CENTER_Y = 232f
private const val TAGLINE_TOP = 335f
private const val CURSOR_BLINK_MILLIS = 530

private val bandPivot = Offset(640f, BAND_TOP + BAND_HEIGHT / 2)
private val pads = listOf(Offset(330f, 170f), Offset(240f, 470f), Offset(990f, 130f), Offset(1060f, 600f))

private val pressStartBounds = Rect(470f, 560f, 795f, 644f)

@Composable
fun TitleScene(
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> TitleSceneContent(viewport, onStart) }
}

@Composable
private fun TitleSceneContent(
    viewport: Viewport,
    onStart: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    var mouse by remember { mutableStateOf<Offset?>(null) }
    val onMouse = remember { { at: Offset? -> mouse = at } }
    val startFocus = remember { FocusRequester() }
    var timeMillis by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        startFocus.requestFocus()
        val origin = withFrameMillis { it }
        while (true) withFrameMillis { timeMillis = it - origin }
    }
    val idleMillis = if (reduceMotion) 0L else timeMillis
    Box(
        Modifier
            .fillMaxSize()
            .hiddenSystemCursor()
            .mouseTracking(viewport, onMouse),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawTitle(
                viewport,
                measurer,
                type,
                idleMillis,
                showCursor =
                    timeMillis % (CURSOR_BLINK_MILLIS * 2) < CURSOR_BLINK_MILLIS,
            )
        }
        StickerButton(
            label = Labels.Title.PRESS_START,
            labelSticker = Sticker(type.display, 44f, Palette.Ink, outline = 0f, shadow = 0f),
            fill = Palette.BitsyYellow,
            bounds = pressStartBounds,
            viewport = viewport,
            onClick = onStart,
            tiltDegrees = -2f,
            primary = true,
            focusRequester = startFocus,
        )
        Canvas(Modifier.fillMaxSize()) {
            withStage(viewport) {
                val at = mouse
                if (at == null) {
                    drawYouArrow(
                        Offset(796f, 470f + bob(idleMillis, Motion.BOB_UNITS, Motion.BOB_PERIOD_MILLIS)),
                        YOU_HEIGHT,
                        -10f,
                    )
                } else {
                    drawYouCursor(at)
                }
            }
        }
    }
}

private fun DrawScope.drawTitle(
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    idleMillis: Long,
    showCursor: Boolean,
) {
    val screen = viewport.screen
    val drift = Motion.DOT_DRIFT_PER_SECOND * idleMillis / 1000f
    onStage(viewport) {
        drawRect(Palette.Board, screen.topLeft, screen.size)
        drawDots(screen, 22f, 2.5f, Palette.BoardDot, Offset(drift, drift / 2))
        drawTraces(screen)
        drawBand(screen)
        drawLogo(
            measurer,
            type,
            showCursor,
            youWobble = bob(idleMillis, Motion.LOGO_WOBBLE_DEGREES, Motion.LOGO_WOBBLE_PERIOD_MILLIS),
        )
        drawKompyWaving(
            Offset(880f, 320f + bob(idleMillis, Motion.BOB_UNITS, Motion.BOB_PERIOD_MILLIS)),
            KOMPY_SIZE,
            tiltDegrees = 4f,
            blink = idleMillis > 0 && blinking(idleMillis, seed = 1),
        )
        drawGlitchPeeking(screen.anchor(Offset(40f, STAGE_HEIGHT + 34f - GLITCH_PEEK_HEIGHT)), echoJitter(idleMillis))
        drawMadeWith(screen, measurer, type)
    }
}

private fun echoJitter(idleMillis: Long): Offset {
    if (idleMillis == 0L) return Offset.Zero
    val step = idleMillis / 180
    val jitters = (step * 2654435761L).toInt()
    return Offset((jitters and 3) - 1.5f, ((jitters shr 2) and 3) - 1.5f)
}

private fun DrawScope.drawTraces(screen: Rect) {
    val traces =
        listOf(
            listOf(Offset(screen.left - 20f, 120f), Offset(140f, 120f), Offset(190f, 170f), Offset(330f, 170f)),
            listOf(
                Offset(screen.left - 20f, 600f),
                Offset(90f, 600f),
                Offset(150f, 540f),
                Offset(240f, 540f),
                Offset(240f, 470f),
            ),
            listOf(Offset(screen.right + 20f, 80f), Offset(1130f, 80f), Offset(1080f, 130f), Offset(990f, 130f)),
            listOf(Offset(screen.right + 20f, 650f), Offset(1180f, 650f), Offset(1180f, 600f), Offset(1060f, 600f)),
        )
    traces.forEach { points ->
        val trace =
            Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
        inkLine(trace, 18f, Palette.BoardTrace)
        inkLine(trace, Ink.BOLD, Palette.Copper)
    }
    pads.forEach { inkCircle(it.x, it.y, 14f, Palette.Sand, Ink.REGULAR) }
}

private fun DrawScope.drawBand(screen: Rect) {
    val left = screen.left - 200f
    val right = screen.right + 200f
    rotate(BAND_TILT, bandPivot) {
        drawRect(Palette.KompyLime, Offset(left, BAND_TOP), Size(right - left, BAND_HEIGHT))
        clipRect(left, BAND_TOP, right, BAND_TOP + BAND_HEIGHT) {
            var x = left - BAND_HEIGHT * STRIPE_LEAN
            while (x < right) {
                val stripe =
                    Path().apply {
                        moveTo(x, BAND_TOP + BAND_HEIGHT)
                        lineTo(x + STRIPE_WIDTH, BAND_TOP + BAND_HEIGHT)
                        lineTo(x + STRIPE_WIDTH + BAND_HEIGHT * STRIPE_LEAN, BAND_TOP)
                        lineTo(x + BAND_HEIGHT * STRIPE_LEAN, BAND_TOP)
                        close()
                    }
                drawPath(stripe, Palette.KompyLimeDeep)
                x += STRIPE_WIDTH * 2
            }
        }
        drawRect(Palette.Ink, Offset(left, BAND_TOP - Ink.BOLD), Size(right - left, Ink.BOLD))
        drawRect(Palette.Ink, Offset(left, BAND_TOP + BAND_HEIGHT), Size(right - left, Ink.BOLD))
    }
}

private fun wordmarkParts(
    type: GameType,
    fontSize: Float,
): Pair<Sticker, Sticker> {
    val unit = fontSize / LOGO_SIZE
    val cream = Sticker(type.display, fontSize, Palette.Cream, outline = 22f * unit, shadow = 14f * unit)
    return cream to cream.copy(fill = Palette.GlitchPink)
}

fun DrawScope.wordmarkWidth(
    measurer: TextMeasurer,
    type: GameType,
    fontSize: Float,
): Float {
    val (cream, pink) = wordmarkParts(type, fontSize)
    return measureSticker(measurer, TitleCopy.LOGO_START, cream).width +
        measureSticker(measurer, TitleCopy.LOGO_YOU, pink).width +
        measureSticker(measurer, TitleCopy.LOGO_END, cream).width
}

fun DrawScope.drawWordmark(
    measurer: TextMeasurer,
    type: GameType,
    leftCenter: Offset,
    fontSize: Float,
    youWobble: Float,
) {
    val (cream, pink) = wordmarkParts(type, fontSize)
    val startWidth = measureSticker(measurer, TitleCopy.LOGO_START, cream).width
    val youWidth = measureSticker(measurer, TitleCopy.LOGO_YOU, pink).width
    val endWidth = measureSticker(measurer, TitleCopy.LOGO_END, cream).width
    val raise = 14f * fontSize / LOGO_SIZE
    drawSticker(measurer, TitleCopy.LOGO_START, cream, Offset(leftCenter.x + startWidth / 2, leftCenter.y))
    drawSticker(
        measurer,
        TitleCopy.LOGO_YOU,
        pink,
        Offset(leftCenter.x + startWidth + youWidth / 2, leftCenter.y - raise),
        rotationDegrees = 6f + youWobble,
    )
    drawSticker(
        measurer,
        TitleCopy.LOGO_END,
        cream,
        Offset(leftCenter.x + startWidth + youWidth + endWidth / 2, leftCenter.y),
    )
}

private fun DrawScope.drawLogo(
    measurer: TextMeasurer,
    type: GameType,
    showCursor: Boolean,
    youWobble: Float,
) {
    rotate(BAND_TILT, Offset(LOGO_LEFT, LOGO_CENTER_Y)) {
        drawWordmark(measurer, type, Offset(LOGO_LEFT, LOGO_CENTER_Y), LOGO_SIZE, youWobble)
        val tagline = Sticker(type.terminal, 34f, Palette.Cream, outline = 0f, shadow = 0f)
        val full = measureSticker(measurer, TitleCopy.TAGLINE + "_", tagline)
        val chip =
            Rect(
                LOGO_LEFT + 18f,
                TAGLINE_TOP,
                LOGO_LEFT + 18f + full.width + 36f,
                TAGLINE_TOP + full.height + 14f,
            )
        rotate(2f, chip.center) {
            inkRect(chip.left, chip.top, chip.width, chip.height, Palette.Ink, 0f, radius = 10f)
            val text = if (showCursor) TitleCopy.TAGLINE + "_" else TitleCopy.TAGLINE
            val width = measureSticker(measurer, text, tagline).width
            drawSticker(measurer, text, tagline, Offset(chip.left + 18f + width / 2, chip.center.y + 1f))
        }
    }
}

private fun DrawScope.drawMadeWith(
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val note = Sticker(type.body, 15f, Palette.BoardText, outline = 0f, shadow = 0f, weight = FontWeight.SemiBold)
    val size = measureSticker(measurer, Labels.Title.MADE_WITH, note)
    drawSticker(
        measurer,
        Labels.Title.MADE_WITH,
        note,
        Offset(
            screen.right - 24f - size.width / 2,
            screen.bottom - 14f - size.height / 2,
        ),
    )
}
