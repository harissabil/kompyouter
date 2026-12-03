package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.art.drawGlitchPostmanFace
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.PlayMusic
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.audio.Track
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.KernelBeat
import id.harissabil.kompyouter.core.game.KernelPanic
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.FrameState
import id.harissabil.kompyouter.microgames.drawBossTag
import id.harissabil.kompyouter.microgames.drawEffectSticker
import id.harissabil.kompyouter.microgames.drawMicrogame
import id.harissabil.kompyouter.microgames.drawMicrogameFrame
import id.harissabil.kompyouter.microgames.drawWithEffect
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.svgPath
import kotlin.random.Random

private val window = Rect(120f, 175f, 920f, 625f)
private val windowScale = window.width / STAGE_WIDTH
private val sceneViewport = Rect(0f, 0f, STAGE_WIDTH, STAGE_HEIGHT)
private val phaseColors =
    listOf(Palette.BitsyYellow, Palette.SchedOrange, Palette.PaxBlue, Palette.GaryPurple, Palette.InterTeal)
private val glitchFeet = Offset(1085f, 650f)
private const val GLITCH_LINE_CHARACTERS = 17
private const val GLITCH_LINE_RIGHT = 1240f
private const val GLITCH_LINE_BOTTOM = 250f
private const val GLITCH_LINE_HEIGHT = 34f
private val effectStickerSpot = Offset(520f, 520f)
private val glitchIconFace = svgPath("M-12 -6 L-5 -2 L-12 2 M12 -6 L5 -2 L12 2 M-11 9 L-5 5 L0 9 L5 5 L11 9")

@Composable
fun KernelScene(
    replay: Boolean,
    startPhase: Int?,
    runKey: Int,
    onDefeated: () -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val holder = viewModel(key = "kernel-$runKey") { KernelHolder(replay, startPhase, Random.Default) }
    StageBox(modifier) { viewport -> KernelContent(viewport, holder, onDefeated, onQuit) }
}

@Composable
private fun KernelContent(
    viewport: Viewport,
    holder: KernelHolder,
    onDefeated: () -> Unit,
    onQuit: () -> Unit,
) {
    val state by holder.state.collectAsStateWithLifecycle()
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val sounds = LocalSoundPlayer.current
    val focus = remember { FocusRequester() }
    val defeated by rememberUpdatedState(onDefeated)
    LaunchedEffect(holder) {
        holder.onFramesStart()
        while (true) withFrameMillis(holder::onFrame)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { holder.onPause() }
    BackPress(holder::onBack)
    PlayMusic(Track.Kernel)
    LaunchedEffect(state.laughs) { if (state.laughs > 0) sounds.play(SoundId.GlitchLaugh) }
    LaunchedEffect(state.run.beat::class, state.run.beat.startedAtMillis) {
        when (val beat = state.run.beat) {
            is KernelBeat.Play -> sounds.play(SoundId.GameCommand)
            is KernelBeat.Result -> sounds.play(if (beat.outcome == Outcome.Won) SoundId.GameWin else SoundId.GameFail)
            is KernelBeat.Defeated -> defeated()
            is KernelBeat.Break, is KernelBeat.Between, is KernelBeat.GameOver -> Unit
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
    Box(
        Modifier
            .fillMaxSize()
            .onKeyEvent { event ->
                val pauseKey = event.key == Key.Escape || event.key == Key.P
                if (pauseKey && event.type == KeyEventType.KeyDown) holder.onBack()
                pauseKey
            },
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                .focusRequester(focus)
                .focusable()
                .sceneGestures(viewport, onGesture = { gesture ->
                    inWindow(gesture)?.let(holder::onGesture)
                }, onDrag = { _, _ -> }),
        ) {
            onStage(viewport) { drawKernel(state, viewport, measurer, type, reduceMotion) }
        }
        val run = state.run
        if (run.beat is KernelBeat.GameOver) {
            StickerButton(
                label = Labels.Kernel.retryPhase(run.phase + 1),
                labelSticker = Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f),
                fill = Palette.KompyLime,
                bounds = Rect(380f, 470f, 900f, 550f),
                viewport = viewport,
                onClick = holder::onRetry,
                primary = true,
            )
            StickerButton(
                label = Labels.Story.CITY_MAP,
                labelSticker = Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
                fill = Palette.Cream,
                bounds = Rect(480f, 570f, 800f, 640f),
                viewport = viewport,
                onClick = onQuit,
            )
        }
        when (state.overlay) {
            Overlay.None -> {
                if (run.playing) PauseChip(viewport, onPause = holder::onPause)
            }

            Overlay.Paused, Overlay.ConfirmQuit -> {
                PauseOverlay(
                    overlay = state.overlay,
                    viewport = viewport,
                    dropProgress = 1f,
                    firstFocus = remember { FocusRequester() },
                    onChoice = { choice ->
                        when (choice) {
                            MenuChoice.Resume -> holder.onResume()
                            MenuChoice.Restart -> holder.onRetry()
                            MenuChoice.Quit -> holder.onAskQuit()
                            MenuChoice.KeepPlaying -> holder.onBack()
                            MenuChoice.ConfirmQuit -> onQuit()
                        }
                    },
                )
            }
        }
    }
}

private fun ScenePoint.inWindowPoint(): ScenePoint? =
    if (x in window.left..window.right && y in window.top..window.bottom) {
        ScenePoint((x - window.left) / windowScale, (y - window.top) / windowScale)
    } else {
        null
    }

private fun inWindow(gesture: Gesture): Gesture? =
    when (gesture) {
        is Gesture.Tap -> {
            gesture.at.inWindowPoint()?.let { Gesture.Tap(it) }
        }

        is Gesture.Swipe -> {
            gesture.from.inWindowPoint()?.let { from ->
                Gesture.Swipe(
                    from,
                    ScenePoint((gesture.to.x - window.left) / windowScale, (gesture.to.y - window.top) / windowScale),
                )
            }
        }
    }

private fun DrawScope.drawKernel(
    state: KernelState,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val run = state.run
    val beat = run.beat
    val beatMillis = state.nowMillis - beat.startedAtMillis
    drawRect(Palette.KernelDark, viewport.screen.topLeft, viewport.screen.size)
    val playing =
        when (beat) {
            is KernelBeat.Play -> beat.id to beat.play
            is KernelBeat.Result -> beat.id to beat.play
            is KernelBeat.Break, is KernelBeat.Between, is KernelBeat.Defeated, is KernelBeat.GameOver -> null
        }
    drawGlitch(run.phase, beat is KernelBeat.Break, measurer, type)
    drawRoundRect(Palette.Ink, window.topLeft + Offset(0f, 10f), window.size, CornerRadius(26f))
    drawRoundRect(
        Palette.Cream,
        window.topLeft - Offset(8f, 8f),
        Size(window.width + 16f, window.height + 16f),
        CornerRadius(30f),
    )
    if (playing != null) {
        val (id, play) = playing
        val effects = play.elapsedMillis + if (beat is KernelBeat.Result) beatMillis else 0L
        clipRect(window.left, window.top, window.right, window.bottom) {
            translate(window.left, window.top) {
                scale(windowScale, Offset.Zero) {
                    drawWithEffect(run.effect, id, effects, measurer, type) {
                        drawMicrogame(
                            play,
                            Viewport(1f, Offset.Zero, sceneViewport, sceneViewport),
                            effects,
                            null,
                            measurer,
                            type,
                            reduceMotion,
                        )
                    }
                }
            }
        }
        val frame =
            FrameState(
                command = Labels.command(play),
                beatMillis = beatMillis,
                fuseLeft = 1f - play.elapsedMillis.toFloat() / play.durationMillis,
                fuseMillisLeft = play.durationMillis - play.elapsedMillis,
                result = (beat as? KernelBeat.Result)?.outcome,
            )
        drawMicrogameFrame(
            frame,
            viewport,
            measurer,
            type,
            reduceMotion,
            commandFill = Palette.GlitchPink,
            commandY = 112f,
        ) {
            drawGlitchIcon(it)
        }
    } else {
        drawRoundRect(Palette.KernelMound, window.topLeft, window.size, CornerRadius(22f))
        drawLives(run.lives)
    }
    drawBossTag(viewport, measurer, type, Labels.Kernel.progress(run.phase + 1, KernelPanic.phases.size))
    drawPhaseLights(run.phase, viewport)
    if (beat is KernelBeat.Break &&
        run.phase > 0
    ) {
        drawKompyShout(Script.kernelBreaks[run.phase - 1].kompy, measurer, type)
        run.effect?.let { drawEffectSticker(it, effectStickerSpot) }
    }
    if (beat is KernelBeat.GameOver) {
        drawRect(Palette.CrashBlue, viewport.screen.topLeft, viewport.screen.size, alpha = 0.85f)
        drawSticker(
            measurer,
            Labels.Kernel.NAME,
            Sticker(type.display, 72f, Palette.Cream, outline = 12f, shadow = 6f),
            Offset(640f, 300f),
        )
    }
}

private fun DrawScope.drawGlitch(
    phase: Int,
    breaking: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val size = if (breaking) 1.25f else 1f
    posed(glitchFeet, -4f, size, size, Offset(130f, 300f)) {
        drawGlitchStanding(Offset.Zero)
        drawGlitchPostmanFace()
    }
    val text =
        if (phase == 0) {
            Script.kernelIntro
                .last()
                .lines
                .last()
                .text
        } else {
            Script.kernelBreaks[phase - 1].glitch
        }
    val lines = if (text.length > GLITCH_LINE_CHARACTERS) twoLines(text) else listOf(text)
    val style = Sticker(type.terminal, 34f, Palette.GlitchPink, outline = 0f, shadow = 0f)
    lines.forEachIndexed { index, line ->
        val width = measureSticker(measurer, line, style).width
        val center =
            Offset(
                GLITCH_LINE_RIGHT - width / 2f,
                GLITCH_LINE_BOTTOM - (lines.size - 1 - index) * GLITCH_LINE_HEIGHT,
            )
        drawSticker(measurer, line, style.copy(fill = Palette.GlitchCyan), center + Offset(-3f, 2f))
        drawSticker(measurer, line, style, center)
    }
}

private fun twoLines(text: String): List<String> {
    val words = text.split(" ")
    return (1 until words.size)
        .map { split -> listOf(words.take(split).joinToString(" "), words.drop(split).joinToString(" ")) }
        .minWith(compareBy<List<String>> { lines -> lines.maxOf { it.length } }.thenBy { lines -> lines[0].length })
}

private fun DrawScope.drawPhaseLights(
    phase: Int,
    viewport: Viewport,
) {
    phaseColors.forEachIndexed { index, color ->
        val center = Offset(viewport.safe.left + 60f + index * 52f, viewport.safe.top + 118f)
        when {
            index < phase -> inkCircle(center.x, center.y, 13f, color, 5f)
            index == phase -> inkCircle(center.x, center.y, 18f, color, 5f, Palette.Cream)
            else -> inkCircle(center.x, center.y, 13f, Palette.DotIdle, 5f)
        }
    }
}

private fun DrawScope.drawLives(lives: Int) {
    repeat(KernelPanic.STARTING_LIVES) { index ->
        val left = window.center.x - 130f + index * 70f
        if (index < lives) {
            inkRect(left, window.center.y - 24f, 52f, 44f, Palette.KompyLime, 6f, radius = 10f)
        } else {
            inkRect(
                left,
                window.center.y - 24f,
                52f,
                44f,
                Palette.KernelMound,
                5f,
                radius = 10f,
                dashes = floatArrayOf(4f, 10f),
            )
        }
    }
}

private fun DrawScope.drawKompyShout(
    shout: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSpeech(Line(Speaker.Kompy, shout), Offset(180f, 250f), 520f, Tail.Down, measurer, type, 30f)
}

private fun DrawScope.drawGlitchIcon(center: Offset) {
    inkCircle(center.x, center.y, 27f, Palette.GlitchPink, 5f, Palette.Cream)
    translate(center.x, center.y) { inkLine(glitchIconFace, 3f) }
}
