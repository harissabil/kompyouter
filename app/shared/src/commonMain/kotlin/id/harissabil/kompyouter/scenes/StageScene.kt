package id.harissabil.kompyouter.scenes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.PlayMusic
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.audio.Track
import id.harissabil.kompyouter.audio.districtTracks
import id.harissabil.kompyouter.core.game.Announcement
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Checkpoint
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.Lineup
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.game.RunMode
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.story.DistrictScript
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.input.OnFullscreenExit
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.Drag
import id.harissabil.kompyouter.microgames.FrameState
import id.harissabil.kompyouter.microgames.drawMicrogame
import id.harissabil.kompyouter.microgames.drawMicrogameFrame
import id.harissabil.kompyouter.microgames.drawWithEffect
import id.harissabil.kompyouter.microgames.effectOffset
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
import kotlinx.coroutines.delay
import kotlin.random.Random

data class RunSummary(
    val district: District,
    val mode: RunMode,
    val cleared: Int,
    val played: List<MicrogameId>,
    val stageCleared: Boolean,
    val newCards: List<Int>,
    val newBest: Boolean,
    val seed: Long,
    val score: Int = 0,
    val longestCombo: Int = 0,
)

private const val END_HOLD_MILLIS = 700L
private const val RESULT_HOLD_MILLIS = 1_000L

@Composable
fun StageScene(
    lineup: Lineup,
    mode: RunMode,
    runKey: Int,
    checkpoint: Checkpoint?,
    onFinished: (RunSummary) -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val holder =
        viewModel(key = "stage-$runKey") {
            StageHolder(lineup, mode, checkpoint, Random.Default)
        }
    val home =
        when (lineup) {
            is Lineup.Home -> lineup.plan.district
            Lineup.Remix -> null
        }
    StageBox(modifier) { viewport ->
        StageSceneContent(viewport, home, onFinished, onQuit, holder)
    }
}

@Composable
private fun StageSceneContent(
    viewport: Viewport,
    home: District?,
    onFinished: (RunSummary) -> Unit,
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
    var drag by remember { mutableStateOf<Drag?>(null) }
    val onDrag = remember { { from: Offset, at: Offset? -> drag = at?.let { Drag(from, it) } } }
    val save = LocalGameSave.current
    val sounds = LocalSoundPlayer.current
    val haptics = LocalHapticFeedback.current
    val finish by rememberUpdatedState(onFinished)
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
    val ended = state.run.ended
    LaunchedEffect(ended) {
        if (!ended) return@LaunchedEffect
        val run = state.run
        val stageCleared = run.beat is Beat.StageClear
        val district = home ?: Microgames.districtOf(run.played.last())
        val before = save.data.value
        save.update {
            it.recordRunEnd(district, run.mode, run.cleared, run.wins, run.played, stageCleared, score = run.score)
        }
        val after = save.data.value
        val mode = run.mode
        val previousBest =
            when (mode) {
                is RunMode.Arcade -> before.highScores[mode.game] ?: 0
                RunMode.Remix -> before.remixBestScore
                RunMode.Story, RunMode.Endless -> before.districts[district]?.bestRuns?.firstOrNull() ?: 0
            }
        val isNewBest =
            when (mode) {
                RunMode.Story -> false
                RunMode.Remix -> run.score > previousBest
                RunMode.Endless, is RunMode.Arcade -> run.cleared > previousBest
            }
        delay(END_HOLD_MILLIS)
        finish(
            RunSummary(
                district = district,
                mode = run.mode,
                cleared = run.cleared,
                played = run.played,
                stageCleared = stageCleared,
                newCards = (after.kompydex - before.kompydex).sorted(),
                newBest = isNewBest,
                seed = run.seed,
                score = run.score,
                longestCombo = run.longestCombo,
            ),
        )
    }
    val drop = remember { Animatable(0f) }
    val overlay = state.overlay
    PlayMusic(home?.let { stageTrack(it, state.run.beat) } ?: remixTrack(state.run.beat), state.run.tempo.speed)
    LaunchedEffect(overlay) { sounds.pauseScene(overlay != Overlay.None) }
    DisposableEffect(sounds) { onDispose { sounds.pauseScene(false) } }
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

            Overlay.Settings -> {
                Unit
            }
        }
    }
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
                .focusRequester(stageFocus)
                .focusable()
                .blur(if (overlay == Overlay.None) 0.dp else PAUSE_BLUR)
                .sceneGestures(viewport, onGesture = holder::onGesture, onDrag = onDrag),
        ) {
            onStage(viewport) { drawStage(home, state, drag, viewport, measurer, type, reduceMotion) }
        }
        if (state.run.beat is Beat.Gamble && overlay == Overlay.None) {
            RemixGambleControls(viewport, onChoice = holder::onGamble)
        }
        when (overlay) {
            Overlay.None -> {
                if (!ended) PauseChip(viewport, onPause = holder::onPause)
            }

            Overlay.Paused, Overlay.ConfirmQuit -> {
                PauseOverlay(
                    overlay = overlay,
                    quitTo = state.run.mode.quitTarget,
                    viewport = viewport,
                    dropProgress = drop.value,
                    firstFocus = menuFocus,
                    onChoice = { choice ->
                        when (choice) {
                            MenuChoice.Resume -> holder.onResume()
                            MenuChoice.Restart -> holder.onRestart()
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

private fun hostFor(game: MicrogameId): Host = hostOf(Microgames.districtOf(game))

private fun DrawScope.drawBetween(
    home: District?,
    state: StageState,
    beat: Beat.Between,
    beatMillis: Long,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    if (home == null) {
        drawRemixBetween(state.run, beat, beatMillis, viewport, measurer, type, reduceMotion)
    } else {
        val host = hostOf(home)
        drawBetweenBeat(
            betweenState(host, state, Script.districts.getValue(home), beat, beatMillis),
            viewport,
            measurer,
            type,
            reduceMotion,
        )
    }
}

private fun DrawScope.drawStage(
    home: District?,
    state: StageState,
    drag: Drag?,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val run = state.run
    val beatMillis = state.nowMillis - run.beat.startedAtMillis
    val previous = state.previousBeat
    val wipeColor = home?.let { hostOf(it).colors.back } ?: Palette.GlitchPink
    when (val beat = run.beat) {
        is Beat.Between -> {
            val half = Motion.STAGE_WIPE_MILLIS / 2
            if (previous is Beat.Result && beatMillis < half) {
                drawResultBeat(
                    hostFor(previous.id),
                    previous,
                    Motion.HIT_STOP_MILLIS + Motion.FAIL_SHAKE_MILLIS.toLong(),
                    viewport,
                    measurer,
                    type,
                    reduceMotion,
                )
                drawStripeWipe(viewport.screen, beatMillis.toFloat() / half, wipeColor, reduceMotion)
            } else {
                drawBetween(home, state, beat, beatMillis, viewport, measurer, type, reduceMotion)
                if (previous is Beat.Result && beatMillis < half * 2) {
                    drawStripeWipe(viewport.screen, 1f + (beatMillis - half).toFloat() / half, wipeColor, reduceMotion)
                }
            }
        }

        is Beat.Gamble -> {
            drawRemixGamble(beatMillis, viewport, measurer, type, reduceMotion)
        }

        is Beat.BossIntro -> {
            val district = Microgames.districtOf(beat.boss)
            drawBossIntro(
                hostOf(district),
                district,
                beatMillis,
                Labels.microgame(beat.boss),
                Script.districts.getValue(district).bossIntro,
                viewport,
                measurer,
                type,
                reduceMotion,
            )
        }

        is Beat.Play -> {
            val slam = if (reduceMotion) 1f else lerp(1.12f, 1f, progress(beatMillis, Motion.SLIDE_OUT_MILLIS))
            val blinkFlashMillis = state.blinkFlashAtMillis?.let { state.nowMillis - it } ?: Long.MAX_VALUE
            scale(slam, Offset(STAGE_WIDTH / 2, STAGE_HEIGHT / 2)) {
                drawPlay(
                    hostFor(beat.id),
                    beat.id,
                    beat.play,
                    beatMillis,
                    null,
                    beat.play.elapsedMillis,
                    blinkFlashMillis,
                    drag,
                    beat.effect,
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
                    drawBetween(
                        home,
                        state,
                        previous,
                        Motion.LIFE_FALL_MILLIS.toLong(),
                        viewport,
                        measurer,
                        type,
                        reduceMotion,
                    )
                }
            }
        }

        is Beat.Result -> {
            drawResultBeat(hostFor(beat.id), beat, beatMillis, viewport, measurer, type, reduceMotion)
        }

        is Beat.StageClear -> {
            val last = previous as? Beat.Result
            if (last != null) {
                drawResultBeat(
                    hostFor(last.id),
                    last,
                    beatMillis + RESULT_HOLD_MILLIS,
                    viewport,
                    measurer,
                    type,
                    reduceMotion,
                )
            }
            drawStripeWipe(
                viewport.screen,
                progress(beatMillis, Motion.STAGE_WIPE_MILLIS),
                Palette.BitsyYellow,
                reduceMotion,
            )
        }

        is Beat.GameOver -> {
            val last = previous as? Beat.Result
            val flickering = last != null && beatMillis < Motion.GAME_OVER_FLICKER_MILLIS && !reduceMotion
            when {
                flickering && (beatMillis / (Motion.GAME_OVER_FLICKER_MILLIS / 4)) % 2 == 0L -> {
                    drawResultBeat(hostFor(last.id), last, Long.MAX_VALUE / 2, viewport, measurer, type, reduceMotion)
                }

                else -> {
                    drawRect(
                        if (flickering) {
                            Palette.Ink
                        } else if (home == null) {
                            Palette.RemixNight
                        } else {
                            Palette.CrashBlue
                        },
                        viewport.screen.topLeft,
                        viewport.screen.size,
                    )
                }
            }
        }
    }
}

private fun betweenState(
    host: Host,
    state: StageState,
    script: DistrictScript,
    beat: Beat.Between,
    beatMillis: Long,
): BetweenState {
    val run = state.run
    val lines = script.lines
    val turn = run.played.size
    val line =
        when {
            beat.announcement == Announcement.Boss -> null
            beat.announcement == Announcement.SpeedUp -> lines.speedUp
            beat.reaction == Reaction.Panicked && run.lives == 1 -> lines.lastLife
            beat.reaction == Reaction.Happy -> Script.pick(lines.win, run.seed, turn)
            beat.reaction == Reaction.Panicked -> Script.pick(lines.loss, run.seed, turn)
            else -> null
        }
    return BetweenState(
        cleared = run.cleared,
        lives = run.lives,
        host = host,
        mood = if (beat.announcement == Announcement.SpeedUp) HostMood.Speedy else hostMood(beat.reaction),
        banner =
            when (beat.announcement) {
                Announcement.None -> null
                Announcement.SpeedUp -> Banner.SpeedUp(Labels.Stage.SPEED_UP)
                Announcement.Boss -> Banner.Boss(Labels.Stage.BOSS)
            },
        beatMillis = beatMillis,
        rolledFrom = if (beat.reaction == Reaction.Happy) run.cleared - 1 else null,
        lifeLost = beat.reaction == Reaction.Panicked,
        line = line?.let { Line(script.host, it) },
    )
}

private fun DrawScope.drawResultBeat(
    host: Host,
    beat: Beat.Result<MicrogamePlay<*>>,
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
        drawPlay(
            host,
            beat.id,
            beat.play,
            beatMillis,
            beat.outcome,
            beat.play.elapsedMillis + beatMillis,
            Long.MAX_VALUE,
            null,
            beat.effect,
            viewport,
            measurer,
            type,
            reduceMotion,
        )
    }
}

private fun DrawScope.drawPlay(
    host: Host,
    id: MicrogameId,
    play: MicrogamePlay<*>,
    beatMillis: Long,
    outcome: Outcome?,
    effectsMillis: Long,
    blinkFlashMillis: Long,
    drag: Drag?,
    effect: GlitchEffect?,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val sceneDrag = drag?.let { Drag(effectOffset(effect, it.from), effectOffset(effect, it.at)) }
    drawWithEffect(
        effect,
        id,
        effectsMillis,
        measurer,
        type,
        durationMillis = play.durationMillis,
        blinkFlashMillis = blinkFlashMillis,
        reduceMotion = reduceMotion,
        coverBlink = outcome == null,
    ) {
        drawMicrogame(play, viewport, effectsMillis, sceneDrag, measurer, type, reduceMotion, hud = true)
    }
    val frame =
        FrameState(
            command = Labels.command(play),
            beatMillis = beatMillis,
            fuseLeft = 1f - play.elapsedMillis.toFloat() / play.durationMillis,
            fuseMillisLeft = play.durationMillis - play.elapsedMillis,
            result = outcome,
        )
    drawMicrogameFrame(frame, viewport, measurer, type, reduceMotion) { drawHostIcon(host, it) }
}

private fun stageTrack(
    district: District,
    beat: Beat<MicrogamePlay<*>>,
): Track? {
    val (loop, boss) = districtTracks(district)
    return when (beat) {
        is Beat.BossIntro -> boss
        is Beat.Play -> if (beat.boss) boss else loop
        is Beat.Result -> if (beat.boss) boss else loop
        is Beat.Between, is Beat.Gamble, is Beat.StageClear -> loop
        is Beat.GameOver -> null
    }
}

private fun remixTrack(beat: Beat<MicrogamePlay<*>>): Track? =
    when (beat) {
        is Beat.GameOver -> {
            null
        }

        is Beat.Between, is Beat.Gamble, is Beat.BossIntro, is Beat.Play, is Beat.Result, is Beat.StageClear -> {
            Track.Kernel
        }
    }

private fun hostMood(reaction: Reaction): HostMood =
    when (reaction) {
        Reaction.Ready -> HostMood.Ready
        Reaction.Happy -> HostMood.Happy
        Reaction.Panicked -> HostMood.Panicked
    }
