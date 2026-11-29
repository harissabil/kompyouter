package id.harissabil.kompyouter.scenes

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import id.harissabil.kompyouter.art.GLITCH_PEEK_HEIGHT
import id.harissabil.kompyouter.art.KOMPY_SIZE
import id.harissabil.kompyouter.art.YOU_HEIGHT
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.art.drawKompyWaving
import id.harissabil.kompyouter.art.drawYouArrow
import id.harissabil.kompyouter.art.drawYouCursor
import id.harissabil.kompyouter.core.game.Swipe
import id.harissabil.kompyouter.core.story.TitleCopy
import id.harissabil.kompyouter.input.hiddenSystemCursor
import id.harissabil.kompyouter.input.mouseTracking
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.anchor
import id.harissabil.kompyouter.theme.currentViewport
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage

private const val BAND_TOP = 196f
private const val BAND_HEIGHT = 200f
private const val BAND_TILT = -5f
private const val STRIPE_WIDTH = 44f
private const val STRIPE_LEAN = 0.466f
private const val LOGO_LEFT = 70f
private const val LOGO_CENTER_Y = 232f
private const val TAGLINE_TOP = 335f
private const val CURSOR_BLINK_MILLIS = 530

private val bandPivot = Offset(640f, BAND_TOP + BAND_HEIGHT / 2)
private val pads = listOf(Offset(330f, 170f), Offset(240f, 470f), Offset(990f, 130f), Offset(1060f, 600f))

@Composable
fun TitleScene(
    onStart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    var size by remember { mutableStateOf(IntSize.Zero) }
    val latestOnStart by rememberUpdatedState(onStart)
    var mouse by remember { mutableStateOf<Offset?>(null) }
    val onMouse = remember { { at: Offset? -> mouse = at } }
    val onTap = remember { { _: Offset -> latestOnStart() } }
    val ignoreSwipe = remember { { _: Swipe -> } }
    val viewport = currentViewport(size)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val cursorOn by rememberInfiniteTransition().animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(CURSOR_BLINK_MILLIS * 2, easing = LinearEasing), RepeatMode.Restart),
    )
    Canvas(
        modifier
            .fillMaxSize()
            .onSizeChanged { size = it }
            .hiddenSystemCursor()
            .mouseTracking(viewport, onMouse)
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { event ->
                val startKey = event.key == Key.Enter || event.key == Key.Spacebar
                if (startKey && event.type == KeyEventType.KeyDown) onStart()
                startKey
            }.sceneGestures(viewport, onTap = onTap, onSwipe = ignoreSwipe),
    ) {
        drawTitle(viewport, measurer, type, showCursor = cursorOn < 1f, mouse = mouse)
    }
}

private fun DrawScope.drawTitle(
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    showCursor: Boolean,
    mouse: Offset?,
) {
    val screen = viewport.screen
    onStage(viewport) {
        drawRect(Palette.Board, screen.topLeft, screen.size)
        drawDots(screen, 22f, 2.5f, Palette.BoardDot)
        drawTraces(screen)
        drawBand(screen)
        drawLogo(measurer, type, showCursor)
        drawKompyWaving(Offset(880f, 320f), KOMPY_SIZE, tiltDegrees = 4f)
        drawGlitchPeeking(screen.anchor(Offset(40f, STAGE_HEIGHT + 34f - GLITCH_PEEK_HEIGHT)))
        drawPressStart(measurer, type)
        drawMadeWith(screen, measurer, type)
        if (mouse == null) drawYouArrow(Offset(796f, 470f), YOU_HEIGHT, tiltDegrees = -10f) else drawYouCursor(mouse)
    }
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
    pads.forEach { inkCircle(it.x, it.y, 14f, Palette.BoardPad, Ink.REGULAR) }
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

private fun DrawScope.drawLogo(
    measurer: TextMeasurer,
    type: GameType,
    showCursor: Boolean,
) {
    val cream = Sticker(type.display, 172f, Palette.Cream, outline = 22f, shadow = 14f)
    val pink = cream.copy(fill = Palette.GlitchPink)
    val startWidth = measureSticker(measurer, TitleCopy.LOGO_START, cream).width
    val youWidth = measureSticker(measurer, TitleCopy.LOGO_YOU, pink).width
    val endWidth = measureSticker(measurer, TitleCopy.LOGO_END, cream).width
    rotate(BAND_TILT, Offset(LOGO_LEFT, LOGO_CENTER_Y)) {
        drawSticker(measurer, TitleCopy.LOGO_START, cream, Offset(LOGO_LEFT + startWidth / 2, LOGO_CENTER_Y))
        drawSticker(
            measurer,
            TitleCopy.LOGO_YOU,
            pink,
            Offset(LOGO_LEFT + startWidth + youWidth / 2, LOGO_CENTER_Y - 14f),
            rotationDegrees = 6f,
        )
        drawSticker(
            measurer,
            TitleCopy.LOGO_END,
            cream,
            Offset(LOGO_LEFT + startWidth + youWidth + endWidth / 2, LOGO_CENTER_Y),
        )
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

private fun DrawScope.drawPressStart(
    measurer: TextMeasurer,
    type: GameType,
) {
    val label = Sticker(type.display, 44f, Palette.Ink, outline = 0f, shadow = 0f)
    val text = measureSticker(measurer, TitleCopy.PRESS_START, label)
    val width = text.width + 108f
    val height = text.height + 26f
    val center = Offset(632f, 600f)
    rotate(-2f, center) {
        translate(0f, 9f) {
            inkRect(center.x - width / 2, center.y - height / 2, width, height, Palette.Ink, 7f, radius = height / 2)
        }
        inkRect(
            center.x - width / 2,
            center.y - height / 2,
            width,
            height,
            Palette.BitsyYellow,
            7f,
            radius = height / 2,
        )
        drawSticker(measurer, TitleCopy.PRESS_START, label, center)
    }
}

private fun DrawScope.drawMadeWith(
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    val note = Sticker(type.body, 15f, Palette.BoardText, outline = 0f, shadow = 0f, weight = FontWeight.SemiBold)
    val size = measureSticker(measurer, TitleCopy.MADE_WITH, note)
    drawSticker(
        measurer,
        TitleCopy.MADE_WITH,
        note,
        Offset(
            screen.right - 24f - size.width / 2,
            screen.bottom - 14f - size.height / 2,
        ),
    )
}
