package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.TitleCopy
import id.harissabil.kompyouter.input.prefersTouch
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.overshoot
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.svgPath
import id.harissabil.kompyouter.theme.withStage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val LOGO_SIZE = 176f
private const val LOGO_TILT = -4f
private const val LOGO_CENTER_Y = 278f
private const val START_Y = 526f
private const val PULSE_MILLIS = 1_200f
private const val SQUASH_MILLIS = 180
private const val FLICKER_MILLIS = 160L
private const val HALFTONE_ROWS = 8
private const val HALFTONE_STEP = 26f

private val pointer = svgPath("M0 0 L0 64 L16 49 L28 75 L40 70 L28 44 L50 44 Z")
private val youAnchor = Offset(56.5f, 292f)
private val youBeside = Offset(778f, 612f)
private val tonalCursors =
    listOf(
        Triple(Offset(110f, 120f), -12f, 2.2f),
        Triple(Offset(1080f, 90f), 14f, 1.6f),
        Triple(Offset(1150f, 470f), -8f, 2.6f),
        Triple(Offset(40f, 470f), 18f, 1.4f),
        Triple(Offset(930f, 300f), 6f, 1f),
    )
private val tonalSquares =
    listOf(
        Rect(300f, 60f, 370f, 130f),
        Rect(760f, 150f, 806f, 196f),
        Rect(210f, 300f, 250f, 340f),
        Rect(1000f, 600f, 1060f, 660f),
        Rect(560f, 40f, 590f, 70f),
    )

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
    val sounds = LocalSoundPlayer.current
    val start by rememberUpdatedState(onStart)
    val focus = remember { FocusRequester() }
    var timeMillis by remember { mutableLongStateOf(0L) }
    var pressedAt by remember { mutableLongStateOf(Long.MIN_VALUE) }
    LaunchedEffect(Unit) {
        focus.requestFocus()
        val origin = withFrameMillis { it }
        while (true) withFrameMillis { timeMillis = it - origin }
    }
    val press = {
        pressedAt = timeMillis
        sounds.playVaried(SoundId.UiDown)
    }
    val release = {
        sounds.playVaried(SoundId.UiUp)
        start()
    }
    val idleMillis = if (reduceMotion) 0L else timeMillis
    Box(
        Modifier
            .fillMaxSize()
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { event ->
                val startKey = event.key == Key.Enter || event.key == Key.Spacebar || event.key == Key.NumPadEnter
                if (startKey && event.type == KeyEventType.KeyDown) press()
                if (startKey && event.type == KeyEventType.KeyUp) release()
                startKey
            }.pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        press()
                        tryAwaitRelease()
                    },
                    onTap = { release() },
                )
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            onStage(viewport) {
                val squash = if (reduceMotion) 0f else startSquash(timeMillis - pressedAt)
                drawTitle(viewport, measurer, type, idleMillis, timeMillis, squash, prefersTouch)
            }
        }
    }
}

private fun startSquash(millis: Long): Float {
    if (millis !in 0 until SQUASH_MILLIS) return 0f
    return sin(millis.toFloat() / SQUASH_MILLIS * PI.toFloat())
}

private fun DrawScope.drawTitle(
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    idleMillis: Long,
    timeMillis: Long,
    squash: Float,
    touch: Boolean,
) {
    val screen = viewport.screen
    drawRect(Palette.Board, screen.topLeft, screen.size)
    drawTonalShapes()
    drawHalftone(screen)
    rotate(LOGO_TILT, Offset(640f, 360f)) {
        val width = wordmarkWidth(measurer, type, LOGO_SIZE)
        drawWordmark(
            measurer,
            type,
            Offset(640f - width / 2f, LOGO_CENTER_Y),
            LOGO_SIZE,
            youWobble = 0f,
            backing = Palette.White,
        )
        val flicker = glitchFlickering(timeMillis)
        val jitter = if (flicker) Offset(if (timeMillis / 40 % 2 == 0L) 5f else -4f, -3f) else Offset.Zero
        val (echo, body) =
            if (flicker) {
                Palette.GlitchPink to Palette.GlitchCyan
            } else {
                Palette.GlitchCyan to
                    Palette.GlitchPink
            }
        drawRect(echo, Offset(1150f, 200f) + jitter, Size(18f, 18f))
        inkRect(1156f + jitter.x, 194f + jitter.y, 18f, 18f, body, 4f)
    }
    val pulse =
        if (idleMillis ==
            0L
        ) {
            1f
        } else {
            1f + 0.04f * (sin(idleMillis / PULSE_MILLIS * 2f * PI.toFloat()) + 1f) / 2f
        }
    scale(
        pulse * (1f + 0.1f * squash),
        pulse * (1f - 0.12f * squash),
        Offset(640f, START_Y),
    ) { drawStart(measurer, type) }
    if (touch) {
        val lift = bob(idleMillis, Motion.BOB_UNITS, Motion.BOB_PERIOD_MILLIS)
        posed(youBeside + Offset(0f, lift), -24f, 0.3425f, 0.3425f, youAnchor) {
            drawYouStanding(blink = idleMillis > 0 && blinking(idleMillis, seed = 2))
        }
    }
    val note = Sticker(type.body, 22f, Palette.BoardText, outline = 0f, shadow = 0f, weight = FontWeight.Bold)
    drawSticker(measurer, Labels.Title.MADE_WITH, note, Offset(640f, screen.bottom - 30f))
}

private fun glitchFlickering(timeMillis: Long): Boolean {
    var start = 0L
    var cycle = 0L
    while (true) {
        val length = 4_000L + ((cycle * 2_654_435_761L) ushr 7).mod(2_000L)
        if (timeMillis < start + length) return timeMillis >= start + length - FLICKER_MILLIS
        start += length
        cycle += 1
    }
}

private fun DrawScope.drawTonalShapes() {
    tonalCursors.forEach { (at, tilt, size) ->
        translate(at.x, at.y) {
            rotate(
                tilt,
                Offset.Zero,
            ) { scale(size, Offset.Zero) { drawPath(pointer, Palette.BoardTone, alpha = 0.55f) } }
        }
    }
    tonalSquares.forEach { square ->
        drawRoundRect(Palette.BoardTone, square.topLeft, square.size, CornerRadius(6f), alpha = 0.55f)
    }
}

private fun DrawScope.drawHalftone(screen: Rect) {
    repeat(HALFTONE_ROWS) { row ->
        val size = 2f + row * 2f
        val y = 537f + row * 25f
        val shift = if (row % 2 == 0) 13f else 0f
        var x = screen.left - HALFTONE_STEP + shift
        while (x < screen.right + HALFTONE_STEP) {
            drawRect(Palette.BoardTone, Offset(x - size / 2f, y), Size(size, size))
            x += HALFTONE_STEP
        }
    }
}

private fun DrawScope.tinted(
    color: Color,
    draw: DrawScope.() -> Unit,
) {
    val paint = Paint().apply { colorFilter = ColorFilter.tint(color, BlendMode.SrcIn) }
    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), paint)
    draw()
    drawContext.canvas.restore()
}

private fun DrawScope.drawStart(
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSticker(
        measurer,
        Labels.Title.START,
        Sticker(type.display, 66f, Palette.White, outline = 12f, shadow = 5f),
        Offset(640f, START_Y),
    )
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
    backing: Color? = null,
) {
    val (cream, pink) = wordmarkParts(type, fontSize)
    val startWidth = measureSticker(measurer, TitleCopy.LOGO_START, cream).width
    val youWidth = measureSticker(measurer, TitleCopy.LOGO_YOU, pink).width
    val endWidth = measureSticker(measurer, TitleCopy.LOGO_END, cream).width
    val raise = 16f * fontSize / LOGO_SIZE
    val centers =
        listOf(
            Offset(leftCenter.x + startWidth / 2, leftCenter.y),
            Offset(leftCenter.x + startWidth + youWidth / 2, leftCenter.y - raise),
            Offset(leftCenter.x + startWidth + youWidth + endWidth / 2, leftCenter.y),
        )
    val words = listOf(TitleCopy.LOGO_START, TitleCopy.LOGO_YOU, TitleCopy.LOGO_END)
    if (backing != null) {
        val edge = cream.copy(outline = 48f * fontSize / LOGO_SIZE, shadow = 0f)
        val drawEdge = {
            words.forEachIndexed { index, word ->
                drawSticker(
                    measurer,
                    word,
                    edge,
                    centers[index],
                    rotationDegrees =
                        if (index ==
                            1
                        ) {
                            6f + youWobble
                        } else {
                            0f
                        },
                )
            }
        }
        tinted(Palette.Ink) { translate(0f, 12f * fontSize / LOGO_SIZE) { drawEdge() } }
        tinted(backing) { drawEdge() }
    }
    val faces = listOf(cream, pink, cream).map { if (backing == null) it else it.copy(shadow = 0f) }
    words.forEachIndexed { index, word ->
        drawSticker(
            measurer,
            word,
            faces[index],
            centers[index],
            rotationDegrees =
                if (index ==
                    1
                ) {
                    6f + youWobble
                } else {
                    0f
                },
        )
    }
}
