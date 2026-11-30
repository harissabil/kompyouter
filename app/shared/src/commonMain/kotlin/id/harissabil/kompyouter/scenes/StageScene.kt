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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.drawPaxIcon
import id.harissabil.kompyouter.art.drawYouCursor
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.game.Run
import id.harissabil.kompyouter.core.microgames.network.PacketRush
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.StageCopy
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.input.OnFullscreenExit
import id.harissabil.kompyouter.input.hiddenSystemCursor
import id.harissabil.kompyouter.input.mouseTracking
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.FrameState
import id.harissabil.kompyouter.microgames.drawMicrogameFrame
import id.harissabil.kompyouter.microgames.drawPacketRush
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawStripeWipe
import id.harissabil.kompyouter.theme.easeIn
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.shake
import id.harissabil.kompyouter.theme.withStage
import kotlin.random.Random

@Composable
fun StageScene(
    onQuit: () -> Unit,
    modifier: Modifier = Modifier,
    holder: StageHolder = viewModel { StageHolder(Random.Default) },
) {
    StageBox(modifier) { viewport -> StageSceneContent(viewport, onQuit, holder = holder) }
}

@Composable
private fun StageSceneContent(
    viewport: Viewport,
    onQuit: () -> Unit,
    holder: StageHolder,
) {
    val state by holder.state.collectAsStateWithLifecycle()
    val stageFocus = remember { FocusRequester() }
    val menuFocus = remember { FocusRequester() }
    LaunchedEffect(holder) {
        holder.onFramesStart()
        while (true) withFrameMillis(holder::onFrame)
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { holder.onPause() }
    BackPress(holder::onBack)
    OnFullscreenExit(holder::onPause)
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    var mouse by remember { mutableStateOf<Offset?>(null) }
    val onMouse = remember { { at: Offset? -> mouse = at } }
    val onStageTap = remember(holder) { { _: Offset -> holder.onTap() } }
    val save = LocalGameSave.current
    val sounds = LocalSoundPlayer.current
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(holder) {
        var last = holder.state.value
        if (last.run.beat is Beat.Between) sounds.playJingle(last.run.tempo.speed)
        holder.state.collect { current ->
            stageCues(last, current).forEach { cue ->
                when (cue) {
                    is Cue.Effect -> {
                        sounds.play(cue.id)
                        val felt = cue.id == SoundId.GameWin || cue.id == SoundId.GameFail
                        if (felt &&
                            save.data.value.settings.vibration
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        }
                    }

                    is Cue.Jingle -> {
                        sounds.playJingle(cue.tempoSpeed)
                    }
                }
            }
            last = current
        }
    }
    val gameOver = state.run.beat is Beat.GameOver
    LaunchedEffect(gameOver) {
        if (gameOver) {
            save.update {
                it.recordRun(PacketRush.id, state.run.cleared).recordDistrictRun(PacketRush.district, state.run.cleared)
            }
        }
    }
    val drop = remember { Animatable(0f) }
    val overlay = state.overlay
    LaunchedEffect(overlay) {
        when (overlay) {
            Overlay.None -> {
                drop.snapTo(0f)
                stageFocus.requestFocus()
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
        }
    }
    Box(
        Modifier
            .fillMaxSize()
            .hiddenSystemCursor()
            .mouseTracking(viewport, onMouse)
            .onKeyEvent { event ->
                val pauseKey = event.key == Key.Escape || event.key == Key.P
                if (pauseKey && event.type == KeyEventType.KeyDown) holder.onBack()
                pauseKey
            },
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                .focusRequester(stageFocus)
                .focusable()
                .sceneGestures(viewport, onTap = onStageTap, onSwipe = holder::onSwipe),
        ) {
            onStage(viewport) { drawStage(state, viewport, measurer, type, reduceMotion) }
        }
        when (overlay) {
            Overlay.None -> {
                PauseChip(viewport, onPause = holder::onPause)
            }

            Overlay.Paused, Overlay.ConfirmQuit -> {
                PauseOverlay(
                    overlay = overlay,
                    viewport = viewport,
                    dropProgress = drop.value,
                    firstFocus = menuFocus,
                    onChoice = { choice ->
                        when (choice) {
                            MenuChoice.Resume -> {
                                holder.onResume()
                            }

                            MenuChoice.Restart -> {
                                holder.onRestart()
                            }

                            MenuChoice.Quit -> {
                                holder.onAskQuit()
                            }

                            MenuChoice.KeepPlaying -> {
                                holder.onBack()
                            }

                            MenuChoice.ConfirmQuit -> {
                                holder.onQuit()
                                onQuit()
                            }
                        }
                    },
                )
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            withStage(viewport) { mouse?.let { drawYouCursor(it) } }
        }
    }
}

private fun DrawScope.drawStage(
    state: StageState,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val run = state.run
    val beatMillis = state.nowMillis - run.beat.startedAtMillis
    val previous = state.previousBeat
    when (val beat = run.beat) {
        is Beat.Between -> {
            val half = Motion.STAGE_WIPE_MILLIS / 2
            if (previous is Beat.Result && beatMillis < half) {
                drawResultBeat(
                    previous,
                    Motion.HIT_STOP_MILLIS + Motion.FAIL_SHAKE_MILLIS.toLong(),
                    viewport,
                    measurer,
                    type,
                    reduceMotion,
                )
                drawStripeWipe(viewport.screen, beatMillis.toFloat() / half, Palette.PaxBlue, reduceMotion)
            } else {
                drawBetweenBeat(betweenState(run, beat, beatMillis), viewport, measurer, type, reduceMotion)
                if (previous is Beat.Result && beatMillis < half * 2) {
                    drawStripeWipe(
                        viewport.screen,
                        1f + (beatMillis - half).toFloat() / half,
                        Palette.PaxBlue,
                        reduceMotion,
                    )
                }
            }
        }

        is Beat.Play -> {
            val slam = if (reduceMotion) 1f else lerp(1.12f, 1f, progress(beatMillis, Motion.SLIDE_OUT_MILLIS))
            scale(slam, Offset(STAGE_WIDTH / 2, STAGE_HEIGHT / 2)) {
                drawPacketRushBeat(
                    beat.round,
                    beatMillis,
                    outcome = null,
                    beat.round.elapsedMillis,
                    viewport,
                    measurer,
                    type,
                    reduceMotion,
                )
            }
            if (previous is Beat.Between && beatMillis < Motion.SLIDE_OUT_MILLIS) {
                val out = easeIn(progress(beatMillis, Motion.SLIDE_OUT_MILLIS))
                val shift = if (reduceMotion) 0f else -viewport.screen.width * out
                translate(shift, 0f) {
                    val held = betweenState(run, previous, Motion.LIFE_FALL_MILLIS.toLong())
                    drawBetweenBeat(held, viewport, measurer, type, reduceMotion)
                }
            }
        }

        is Beat.Result -> {
            drawResultBeat(beat, beatMillis, viewport, measurer, type, reduceMotion)
        }

        is Beat.GameOver -> {
            val flickering = previous is Beat.Result && beatMillis < Motion.GAME_OVER_FLICKER_MILLIS && !reduceMotion
            if (flickering && (beatMillis / (Motion.GAME_OVER_FLICKER_MILLIS / 4)) % 2 == 0L) {
                drawResultBeat(previous, Long.MAX_VALUE / 2, viewport, measurer, type, reduceMotion)
            } else if (flickering) {
                drawRect(Palette.Ink, viewport.screen.topLeft, viewport.screen.size)
            } else {
                val between =
                    BetweenState(
                        cleared = run.cleared,
                        lives = run.lives,
                        face = PaxFace.Lost,
                        banner = Banner.GameOver(Labels.Stage.GAME_OVER, Labels.Stage.PLAY_AGAIN),
                        beatMillis = beatMillis,
                        rolledFrom = null,
                        lifeLost = false,
                    )
                drawBetweenBeat(between, viewport, measurer, type, reduceMotion)
            }
        }
    }
}

private fun betweenState(
    run: Run<PacketRushRound>,
    beat: Beat.Between,
    beatMillis: Long,
): BetweenState =
    BetweenState(
        cleared = run.cleared,
        lives = run.lives,
        face = if (beat.speedUp) PaxFace.Speedy else paxFace(beat.reaction),
        banner = if (beat.speedUp) Banner.SpeedUp(Labels.Stage.SPEED_UP) else null,
        beatMillis = beatMillis,
        rolledFrom = if (beat.reaction == Reaction.Happy) run.cleared - 1 else null,
        lifeLost = beat.reaction == Reaction.Panicked,
    )

private fun DrawScope.drawResultBeat(
    beat: Beat.Result<PacketRushRound>,
    beatMillis: Long,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val quake =
        if (beat.outcome == Outcome.Lost &&
            !reduceMotion
        ) {
            shake(beatMillis, 10f, Motion.FAIL_SHAKE_MILLIS)
        } else {
            0f
        }
    translate(quake, quake * 0.6f) {
        drawPacketRushBeat(
            beat.round,
            beatMillis,
            beat.outcome,
            beat.round.elapsedMillis + beatMillis,
            viewport,
            measurer,
            type,
            reduceMotion,
        )
    }
}

private fun DrawScope.drawPacketRushBeat(
    round: PacketRushRound,
    beatMillis: Long,
    outcome: Outcome?,
    effectsMillis: Long,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    drawPacketRush(round, viewport.screen, effectsMillis, reduceMotion)
    val frame =
        FrameState(
            command = StageCopy.command(PacketRush.id),
            beatMillis = beatMillis,
            fuseLeft = 1f - round.elapsedMillis.toFloat() / round.durationMillis,
            fuseMillisLeft = round.durationMillis - round.elapsedMillis,
            result = outcome,
        )
    drawMicrogameFrame(frame, viewport, measurer, type, reduceMotion) { drawPaxIcon(it) }
}

private fun paxFace(reaction: Reaction): PaxFace =
    when (reaction) {
        Reaction.Ready -> PaxFace.Speedy
        Reaction.Happy -> PaxFace.Delivered
        Reaction.Panicked -> PaxFace.Lost
    }
