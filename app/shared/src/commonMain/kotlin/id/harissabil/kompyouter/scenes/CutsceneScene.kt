package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.audio.ENDING_CLIMAX_STEP
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.story.CutscenePlayer
import id.harissabil.kompyouter.core.story.CutsceneState
import id.harissabil.kompyouter.core.story.CutsceneStep
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Layout
import id.harissabil.kompyouter.core.story.Panel
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.core.story.StoryCue
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.input.touchPoints
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.LocalStageMouse
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.pressable
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberPressFeedback
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.shake
import id.harissabil.kompyouter.theme.withStage

private val skipBounds = Rect(1142f, 28f, 1250f, 76f)
private const val SLIDE_MILLIS = 300
private const val PUNCH_MILLIS = 250
private const val WIPE_MILLIS = 200
private const val FLASH_MILLIS = 120
private const val IMPACT_SHAKE_MILLIS = 240
private const val BUBBLE_POP_MILLIS = 140
private const val HINT_BLINK_MILLIS = 600L
private const val DOTS_TOP = 679f
private val hintArrow =
    Path().apply {
        moveTo(0f, 0f)
        lineTo(22f, 14f)
        lineTo(0f, 28f)
        close()
    }

@Composable
fun CutsceneScene(
    panels: List<Panel>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    pageOffset: Int = 0,
    pageCount: Int = panels.size,
) {
    StageBox(modifier) { viewport -> CutsceneContent(viewport, panels, pageOffset, pageCount, onDone) }
}

@Composable
private fun CutsceneContent(
    viewport: Viewport,
    panels: List<Panel>,
    pageOffset: Int,
    pageCount: Int,
    onDone: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val sounds = LocalSoundPlayer.current
    val time by rememberSceneMillis()
    var state by remember { mutableStateOf(CutscenePlayer.start(0)) }
    var previous by remember { mutableStateOf<Int?>(null) }
    var blipped by remember { mutableIntStateOf(0) }
    val tapFocus = remember { FocusRequester() }
    val press = rememberPressFeedback()
    val mouse = LocalStageMouse.current
    var glance by remember { mutableStateOf<Pair<Offset, Long>?>(null) }
    val now by rememberUpdatedState(time)
    val look = mouse ?: glance?.takeIf { (_, at) -> time - at < GLANCE_MILLIS }?.first
    LaunchedEffect(Unit) { tapFocus.requestFocus() }
    LaunchedEffect(state.panel) {
        when (panels[state.panel].cue) {
            StoryCue.CrashSting -> sounds.play(SoundId.CrashSting)
            StoryCue.MusicClimax -> sounds.skipMusicTo(ENDING_CLIMAX_STEP)
            null -> Unit
        }
    }
    val typed = CutscenePlayer.typed(panels, state, time)
    LaunchedEffect(state.panel, state.line, typed) {
        val text =
            panels[state.panel]
                .lines
                .getOrNull(state.line)
                ?.text
                .orEmpty()
        val newLetter = typed > blipped && text.getOrNull(typed - 1)?.isWhitespace() == false
        if (newLetter) sounds.playVaried(SoundId.StoryBlip)
        blipped = typed
    }
    val tap = {
        when (val step = CutscenePlayer.tap(panels, state, time)) {
            is CutsceneStep.Showing -> {
                if (step.state.panel != state.panel) previous = state.panel
                if (step.state.line != state.line || step.state.panel != state.panel) blipped = 0
                state = step.state
            }

            CutsceneStep.Done -> {
                onDone()
            }
        }
    }
    Box(Modifier.fillMaxSize().backKey(onDone)) {
        Box(
            Modifier
                .fillMaxSize()
                .touchPoints(viewport) { glance = it to now }
                .focusRequester(tapFocus)
                .pressable(press, tap),
        )
        Canvas(Modifier.fillMaxSize()) {
            onStage(viewport) {
                drawCutscene(panels, state, previous, typed, time, look, viewport, reduceMotion, measurer, type)
            }
            withStage(viewport) { drawChrome(pageCount, pageOffset + state.panel, time, reduceMotion, measurer, type) }
        }
        StickerButton(
            label = Labels.Story.SKIP,
            labelSticker = Sticker(type.display, 28f, Palette.Ink, outline = 0f, shadow = 0f),
            fill = Palette.Cream,
            bounds = skipBounds,
            viewport = viewport,
            onClick = onDone,
        )
    }
}

private fun DrawScope.drawCutscene(
    panels: List<Panel>,
    state: CutsceneState,
    previous: Int?,
    typed: Int,
    time: Long,
    look: Offset?,
    viewport: Viewport,
    reduceMotion: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val screen = viewport.screen
    val panel = panels[state.panel]
    val age = time - state.panelStartedAtMillis
    val idle = if (reduceMotion) 0L else time
    val lineAge = time - state.lineStartedAtMillis
    val current: DrawScope.() -> Unit = {
        drawPanel(panel, state.line, typed, lineAge, screen, idle, reduceMotion, look, measurer, type)
    }
    val behind = previous?.takeIf { it != state.panel }?.let(panels::get)
    val drawBehind: DrawScope.() -> Unit = {
        behind?.let {
            drawPanel(
                it,
                it.lines.lastIndex,
                Int.MAX_VALUE,
                Long.MAX_VALUE / 4,
                screen,
                idle,
                true,
                null,
                measurer,
                type,
            )
        }
    }
    if (reduceMotion) {
        current()
        return
    }
    when (panel.layout) {
        Layout.Wide -> {
            val slide = easeOut(progress(age, SLIDE_MILLIS))
            if (slide < 1f) drawBehind()
            translate(screen.width * (1f - slide), 0f) { current() }
        }

        Layout.Close -> {
            val punch = lerp(1.08f, 1f, easeOut(progress(age, PUNCH_MILLIS)))
            scale(punch, Offset(STAGE_WIDTH / 2, STAGE_HEIGHT / 2)) { current() }
        }

        Layout.Impact -> {
            val quake = shake(age, 14f, IMPACT_SHAKE_MILLIS)
            translate(quake, quake * 0.5f) { current() }
            val flash = 1f - progress(age, FLASH_MILLIS)
            if (flash > 0f) drawRect(Palette.White, screen.topLeft, screen.size, alpha = flash)
        }

        Layout.Two, Layout.Caption -> {
            val wipe = progress(age, WIPE_MILLIS)
            if (wipe < 1f) drawBehind()
            clipRect(screen.left, screen.top, screen.left + screen.width * wipe, screen.bottom) { current() }
        }
    }
}

private fun DrawScope.drawPanel(
    panel: Panel,
    line: Int,
    typed: Int,
    lineAge: Long,
    screen: Rect,
    idle: Long,
    reduceMotion: Boolean,
    look: Offset?,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPanelArt(panel.art, screen, idle, measurer, type, look)
    panel.captions.forEachIndexed { index, caption -> drawCaptionBox(caption, index, measurer, type) }
    panel.soundWord?.let { word ->
        drawStickerFrom(
            measurer,
            word,
            Sticker(type.display, 190f, Palette.GlitchPink, outline = 24f, shadow = 14f),
            Offset(360f, 60f),
            rotationDegrees = -8f,
        )
    }
    if (panel.inset == Speaker.Kompy) drawKompyInset(insetFace(panel.art))
    val spots = bubbleSpots(panel.art)
    panel.lines.take(line + 1).forEachIndexed { index, speech ->
        val spot = spots[index]
        val shown = if (index < line) speech.text.length else typed
        val pop =
            if (index == line &&
                !reduceMotion
            ) {
                lerp(0.85f, 1f, easeOut(progress(lineAge, BUBBLE_POP_MILLIS)))
            } else {
                1f
            }
        scale(pop, spot.topLeft + Offset(spot.width / 2, 40f)) {
            when (speech.speaker) {
                Speaker.Glitch -> {
                    drawTerminalLine(speech, shown, spot, measurer, type)
                }

                Speaker.Kompy, Speaker.Bitsy, Speaker.Sched, Speaker.Pax, Speaker.Gary, Speaker.Inter -> {
                    drawStoryBubble(
                        speech,
                        shown,
                        spot,
                        measurer,
                        type,
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawChrome(
    count: Int,
    current: Int,
    time: Long,
    reduceMotion: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val widths = List(count) { if (it == current) 22f else 14f }
    var left = STAGE_WIDTH / 2 - (widths.sum() + 10f * count) / 2 + 5f
    widths.forEachIndexed { index, width ->
        val fill = if (index == current) Palette.Cream else Palette.DotIdle
        drawRoundRect(fill, Offset(left, DOTS_TOP), Size(width, 14f), CornerRadius(7f))
        drawRoundRect(Palette.Ink, Offset(left, DOTS_TOP), Size(width, 14f), CornerRadius(7f), style = Stroke(3f))
        left += width + 10f
    }
    val visible = reduceMotion || (time / HINT_BLINK_MILLIS) % 2 == 0L
    if (visible) {
        val word = Sticker(type.display, 30f, Palette.Cream, outline = 7f, shadow = 0f)
        val size = measureSticker(measurer, Labels.Story.TAP, word)
        val right = STAGE_WIDTH - 36f
        drawSticker(measurer, Labels.Story.TAP, word, Offset(right - 34f - size.width / 2, DOTS_TOP + 3f))
        translate(right - 24f, DOTS_TOP - 11f) { inkPath(hintArrow, Palette.Cream, Ink.REGULAR) }
    }
}

private const val GLANCE_MILLIS = 700L
