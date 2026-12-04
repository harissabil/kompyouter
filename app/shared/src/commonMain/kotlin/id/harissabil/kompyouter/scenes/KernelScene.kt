package id.harissabil.kompyouter.scenes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.drawGlitchPostmanFace
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.PlayMusic
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.audio.Track
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.KernelBeat
import id.harissabil.kompyouter.core.game.KernelPanic
import id.harissabil.kompyouter.core.game.KernelPhase
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.QuitTarget
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.Drag
import id.harissabil.kompyouter.microgames.FrameState
import id.harissabil.kompyouter.microgames.drawBossTag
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
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.overshoot
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.svgPath
import kotlin.random.Random

private val window = Rect(120f, 175f, 920f, 625f)
private val windowScale = window.width / STAGE_WIDTH
private val sceneViewport = Rect(0f, 0f, STAGE_WIDTH, STAGE_HEIGHT)
private val phaseColors =
    listOf(
        Palette.BitsyYellow,
        Palette.SchedOrange,
        Palette.PaxBlue,
        Palette.GaryPurple,
        Palette.InterTeal,
        Palette.White,
    )
private val glitchFeet = Offset(1085f, 650f)
private const val GLITCH_LINE_CHARACTERS = 17
private const val GLITCH_LINE_RIGHT = 1240f
private const val GLITCH_LINE_BOTTOM = 250f
private const val GLITCH_LINE_HEIGHT = 34f
private const val TERMINAL_TEXT_WIDTH = 244f
private const val BREAK_ENTER_MILLIS = 320
private const val BREAK_EXIT_MILLIS = 260
private const val STICKER_DELAY_MILLIS = 120L
private const val STICKER_POP_MILLIS = 380
private const val WINDOW_SLAM_MILLIS = 250
private val nextPhaseCenter = Offset(620f, 235f)
private const val NEXT_PHASE_TEXT_WIDTH = 560f
private const val TERMINAL_LINE_HEIGHT = 38f
private const val BREAK_GLITCH_SCALE = 1.2156f
private val breakInset = Rect(40f, 420f, 210f, 590f)
private val lifeCursor = svgPath("M0 0 L0 220 L54 172 L92 254 L136 234 L98 154 L170 154 Z")
private val laughEyes = svgPath("M84 146 Q98 132 112 146 M156 146 Q170 132 184 146")
private val laughMouth = svgPath("M74 176 Q134 252 194 176 Z")
private val laughTeeth = svgPath("M86 182 L98 196 L110 184 L122 200 L134 184 L146 200 L158 184 L170 196 L182 182")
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
    val drop = remember { Animatable(0f) }
    val menuFocus = remember { FocusRequester() }
    LaunchedEffect(state.overlay) {
        when (state.overlay) {
            Overlay.None -> {
                drop.snapTo(0f)
                focus.requestFocus()
            }

            Overlay.Paused, Overlay.ConfirmQuit -> {
                menuFocus.requestFocus()
                if (reduceMotion) {
                    drop.snapTo(1f)
                } else {
                    drop.snapTo(0f)
                    drop.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 900f))
                }
            }

            Overlay.Settings -> {
                Unit
            }
        }
    }
    var drag by remember { mutableStateOf<Drag?>(null) }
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
                .blur(if (state.overlay == Overlay.None) 0.dp else PAUSE_BLUR)
                .sceneGestures(viewport, onGesture = { gesture ->
                    inWindow(gesture)?.let(holder::onGesture)
                }, onDrag = { from, at -> drag = at?.let { windowDrag(from, it, state.run.effect) } }),
        ) {
            onStage(viewport) { drawKernel(state, drag, viewport, measurer, type, reduceMotion) }
        }
        val run = state.run
        if (run.beat is KernelBeat.GameOver) {
            if (run.patchOffered) {
                StickerButton(
                    label = Labels.Kernel.retryPhase(run.phase + 1),
                    labelSticker = Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f),
                    fill = Palette.KompyLime,
                    bounds = Rect(220f, 460f, 620f, 540f),
                    viewport = viewport,
                    onClick = holder::onRetry,
                    primary = true,
                )
                StickerButton(
                    label = Labels.Kernel.PATCH_IT,
                    labelSticker = Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f),
                    fill = Palette.BitsyYellow,
                    bounds = Rect(660f, 460f, 1060f, 540f),
                    viewport = viewport,
                    onClick = holder::onPatch,
                )
                StickerButton(
                    label = Labels.Story.CITY_MAP,
                    labelSticker = Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
                    fill = Palette.Cream,
                    bounds = Rect(480f, 565f, 800f, 635f),
                    viewport = viewport,
                    onClick = onQuit,
                )
            } else {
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
        }
        when (state.overlay) {
            Overlay.None -> {
                if (run.playing) PauseChip(viewport, onPause = holder::onPause)
            }

            Overlay.Paused, Overlay.ConfirmQuit -> {
                PauseOverlay(
                    overlay = state.overlay,
                    quitTo = QuitTarget.Map,
                    viewport = viewport,
                    dropProgress = drop.value,
                    firstFocus = menuFocus,
                    onChoice = { choice ->
                        when (choice) {
                            MenuChoice.Resume -> holder.onResume()
                            MenuChoice.Restart -> holder.onRetry()
                            MenuChoice.Settings -> holder.onSettings()
                            MenuChoice.Quit -> holder.onAskQuit()
                            MenuChoice.KeepPlaying -> holder.onBack()
                            MenuChoice.ConfirmQuit -> onQuit()
                        }
                    },
                )
            }

            Overlay.Settings -> {
                SettingsOverPause(viewport, onBack = holder::onBack)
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

private fun windowDrag(
    from: Offset,
    at: Offset,
    effect: GlitchEffect?,
): Drag? {
    val start = ScenePoint(from.x, from.y).inWindowPoint() ?: return null

    fun scene(point: ScenePoint): Offset {
        val y = if (effect == GlitchEffect.UpsideDown) STAGE_HEIGHT - point.y else point.y
        return Offset(point.x, y)
    }
    return Drag(scene(start), scene(ScenePoint((at.x - window.left) / windowScale, (at.y - window.top) / windowScale)))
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
    drag: Drag?,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val run = state.run
    val beat = run.beat
    val beatMillis = state.nowMillis - beat.startedAtMillis
    drawRect(Palette.KernelDark, viewport.screen.topLeft, viewport.screen.size)
    drawDots(viewport.screen, 30f, 3f, Palette.KernelMound, Offset.Zero)
    if (beat is KernelBeat.Break) {
        drawBreak(run, beatMillis, reduceMotion, viewport, measurer, type)
        return
    }
    val playing =
        when (beat) {
            is KernelBeat.Play -> beat.id to beat.play
            is KernelBeat.Result -> beat.id to beat.play
            is KernelBeat.Break, is KernelBeat.Between, is KernelBeat.Defeated, is KernelBeat.GameOver -> null
        }
    drawGlitch(run.phase, measurer, type)
    val slam = if (beat is KernelBeat.Play && !reduceMotion) windowSlam(beatMillis) else 1f
    scale(slam, window.center) {
        drawRoundRect(Palette.Ink, window.topLeft + Offset(0f, 10f), window.size, CornerRadius(26f))
        drawRoundRect(
            Palette.Cream,
            window.topLeft - Offset(8f, 8f),
            Size(window.width + 16f, window.height + 16f),
            CornerRadius(30f),
        )
    }
    if (playing != null) {
        val (id, play) = playing
        val effects = play.elapsedMillis + if (beat is KernelBeat.Result) beatMillis else 0L
        scale(slam, window.center) {
            clipRect(window.left, window.top, window.right, window.bottom) {
                translate(window.left, window.top) {
                    scale(windowScale, Offset.Zero) {
                        drawWithEffect(run.effect, id, effects, measurer, type) {
                            drawMicrogame(
                                play,
                                Viewport(1f, Offset.Zero, sceneViewport, sceneViewport),
                                effects,
                                drag,
                                measurer,
                                type,
                                reduceMotion,
                                hud = true,
                            )
                        }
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
        drawLives(run.lives, Offset(window.center.x - 110f, window.center.y - 40f))
    }
    drawBossTag(viewport, measurer, type, Labels.Kernel.progress(run.phase + 1, KernelPanic.phases.size))
    drawPhaseLights(run.phase, viewport)
    if (beat is KernelBeat.GameOver) {
        drawRect(Palette.CrashBlue, viewport.screen.topLeft, viewport.screen.size, alpha = 0.85f)
        drawSticker(
            measurer,
            Labels.Kernel.NAME,
            Sticker(type.display, 72f, Palette.Cream, outline = 12f, shadow = 6f),
            Offset(640f, if (run.patchOffered) 165f else 300f),
        )
        if (run.patchOffered) {
            drawKompyInset(KompyFace.Unsure, Rect(260f, 255f, 410f, 405f))
            drawSpeech(
                Script.kernelPatchOffer,
                Offset(440f, 275f),
                560f,
                Tail.Left,
                measurer,
                type,
                32f,
            )
        }
    }
}

private fun glitchLine(phase: Int): String =
    if (phase == 0) {
        Script.kernelIntro
            .last()
            .lines
            .last()
            .text
    } else {
        Script.kernelBreaks[phase - 1].glitch
    }

private fun phaseName(phase: Int): String =
    when (val current = KernelPanic.phases[phase]) {
        is KernelPhase.Home -> Labels.district(current.district)
        KernelPhase.Core -> Labels.Kernel.CORE
    }

private fun windowSlam(beatMillis: Long): Float = 0.85f + 0.15f * overshoot(progress(beatMillis, WINDOW_SLAM_MILLIS))

private fun DrawScope.drawBreak(
    run: KernelPlayRun,
    beatMillis: Long,
    reduceMotion: Boolean,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
) {
    val leftMillis = KernelPanic.breakMillis(run.phase) - beatMillis
    val shown =
        if (reduceMotion) {
            1f
        } else {
            minOf(easeOut(progress(beatMillis, BREAK_ENTER_MILLIS)), easeOut(progress(leftMillis, BREAK_EXIT_MILLIS)))
        }
    val pop =
        if (reduceMotion) {
            1f
        } else {
            overshoot(progress(beatMillis - STICKER_DELAY_MILLIS, STICKER_POP_MILLIS)) *
                shown
        }
    val away = 1f - shown
    drawRect(Palette.TerminalShadow, viewport.screen.topLeft, viewport.screen.size, alpha = 0.35f * shown)
    translate(0f, -away * 140f) { drawBreakTitle(run, viewport, measurer, type) }
    translate(away * 600f, 0f) {
        drawLaughingGlitch(measurer, type)
        drawTerminalLine(glitchLine(run.phase), measurer, type)
    }
    translate(0f, away * 160f) { drawLives(run.lives, Offset(60f, 600f)) }
    if (run.phase == 0) return
    scale(
        pop,
        nextPhaseCenter,
    ) { drawNextPhase(Labels.Kernel.trick(KernelPanic.phases[run.phase].effect), measurer, type) }
    translate(-away * 600f, 0f) {
        drawKompyInset(KompyFace.Shocked, breakInset)
        drawSpeech(
            Line(Speaker.Kompy, Script.kernelBreaks[run.phase - 1].kompy),
            Offset(240f, 420f),
            380f,
            Tail.Left,
            measurer,
            type,
            32f,
        )
    }
}

private fun DrawScope.drawBreakTitle(
    run: KernelPlayRun,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
) {
    val title = Labels.Kernel.phaseTitle(run.phase + 1, KernelPanic.phases.size, phaseName(run.phase))
    val titleStyle = Sticker(type.display, 44f, Palette.Cream, outline = 10f, shadow = 0f)
    val titleWidth = measureSticker(measurer, title, titleStyle).width
    drawSticker(
        measurer,
        title,
        titleStyle,
        Offset(viewport.safe.left + 60f + titleWidth / 2f, viewport.safe.top + 66f),
    )
    if (run.patched) {
        drawPatchedSticker(
            Offset(viewport.safe.left + 60f + titleWidth + 24f, viewport.safe.top + 66f),
            measurer,
            type,
        )
    }
    drawPhaseLights(run.phase, viewport)
}

private fun DrawScope.drawPatchedSticker(
    leftCenter: Offset,
    measurer: TextMeasurer,
    type: GameType,
) {
    val style = Sticker(type.display, 26f, Palette.Ink, outline = 0f, shadow = 0f)
    val textSize = measureSticker(measurer, Labels.Kernel.PATCHED, style)
    val box =
        Rect(
            leftCenter.x,
            leftCenter.y - textSize.height / 2f - 6f,
            leftCenter.x + textSize.width + 32f,
            leftCenter.y + textSize.height / 2f + 6f,
        )
    rotate(-4f, box.center) {
        drawRoundRect(Palette.Ink, box.topLeft + Offset(0f, 5f), box.size, CornerRadius(14f))
        inkRect(box.left, box.top, box.width, box.height, Palette.KompyLime, 5f, radius = 14f)
        drawSticker(measurer, Labels.Kernel.PATCHED, style, box.center)
    }
}

private fun DrawScope.drawNextPhase(
    trick: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    val label = Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f)
    val full = Sticker(type.display, 96f, Palette.Cream, outline = 14f, shadow = 0f)
    val fullWidth = measureSticker(measurer, trick, full).width
    val name = full.copy(fontSize = full.fontSize * minOf(1f, NEXT_PHASE_TEXT_WIDTH / fullWidth))
    val nameSize = measureSticker(measurer, trick, name)
    val labelWidth = measureSticker(measurer, Labels.Kernel.NEXT_PHASE, label).width
    val box = Rect(300f, 150f, 300f + nameSize.width + 72f, 150f + 40f + nameSize.height + 6f)
    rotate(-5f, box.center) {
        drawRoundRect(Palette.Ink, box.topLeft + Offset(0f, 12f), box.size, CornerRadius(26f))
        inkRect(box.left, box.top, box.width, box.height, Palette.GlitchPink, 9f, radius = 26f)
        drawSticker(measurer, Labels.Kernel.NEXT_PHASE, label, Offset(box.left + 36f + labelWidth / 2f, box.top + 26f))
        drawSticker(measurer, trick, name, Offset(box.center.x, box.top + 40f + nameSize.height / 2f))
    }
}

private fun DrawScope.drawTerminalLine(
    text: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    val style = Sticker(type.terminal, 36f, Palette.GlitchPink, outline = 0f, shadow = 0f)
    val lines = if (measureSticker(measurer, text, style).width > TERMINAL_TEXT_WIDTH) twoLines(text) else listOf(text)
    val box = Rect(960f, 200f, 1260f, 200f + 26f + lines.size * TERMINAL_LINE_HEIGHT + 6f)
    drawRoundRect(Palette.TerminalShadow, box.topLeft + Offset(0f, 8f), box.size, CornerRadius(14f))
    drawRoundRect(Palette.Ink, box.topLeft, box.size, CornerRadius(14f))
    drawRoundRect(Palette.GlitchPink, box.topLeft, box.size, CornerRadius(14f), style = Stroke(6f))
    lines.forEachIndexed { index, line ->
        val width = measureSticker(measurer, line, style).width
        val center =
            Offset(
                box.left + 22f + width / 2f,
                box.top + 16f + TERMINAL_LINE_HEIGHT / 2f + index * TERMINAL_LINE_HEIGHT,
            )
        drawSticker(measurer, line, style.copy(fill = Palette.GlitchCyan), center + Offset(-3f, 2f))
        drawSticker(measurer, line, style, center)
    }
}

private fun DrawScope.drawLaughingGlitch(
    measurer: TextMeasurer,
    type: GameType,
) {
    posed(Offset(900f, 620f), 0f, BREAK_GLITCH_SCALE, BREAK_GLITCH_SCALE, Offset(132.9f, 321.6f)) {
        rotate(-10f, Offset(130f, 160f)) {
            drawGlitchStanding(Offset.Zero)
            inkLine(laughEyes, 8f)
            inkPath(laughMouth, Palette.Ink, 7f)
            inkPath(laughTeeth, Palette.Cream, 4f)
        }
        val laugh = Sticker(type.display, 34f, Palette.GlitchCyan, outline = 5f, shadow = 0f)
        val width = measureSticker(measurer, Labels.Kernel.LAUGH, laugh).width
        listOf(Offset(220f, 28f), Offset(236f, 78f)).forEach { at ->
            drawSticker(measurer, Labels.Kernel.LAUGH, laugh, at + Offset(width / 2f, 0f))
        }
    }
}

private fun DrawScope.drawGlitch(
    phase: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    posed(glitchFeet, -4f, 1f, 1f, Offset(130f, 300f)) {
        drawGlitchStanding(Offset.Zero)
        drawGlitchPostmanFace()
    }
    val text = glitchLine(phase)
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
            else -> inkCircle(center.x, center.y, 13f, Palette.InkSoft, 5f)
        }
        if (index == phaseColors.lastIndex) {
            drawCircle(
                Palette.GlitchPink,
                if (index == phase) 25f else 20f,
                center,
                style = Stroke(4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 5f))),
            )
        }
    }
}

private fun DrawScope.drawLives(
    lives: Int,
    origin: Offset,
) {
    repeat(KernelPanic.STARTING_LIVES) { index ->
        translate(origin.x + index * 58f, origin.y) {
            scale(0.36f, Offset.Zero) {
                inkPath(lifeCursor, if (index < lives) Palette.White else Palette.LifeLost, 20f)
            }
        }
    }
}

private fun DrawScope.drawGlitchIcon(center: Offset) {
    inkCircle(center.x, center.y, 27f, Palette.GlitchPink, 5f, Palette.Cream)
    translate(center.x, center.y) { inkLine(glitchIconFace, 3f) }
}
