package id.harissabil.kompyouter.daily

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.PlayMusic
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.audio.districtTracks
import id.harissabil.kompyouter.core.daily.DailyPlan
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.Drag
import id.harissabil.kompyouter.microgames.tally
import id.harissabil.kompyouter.scenes.drawHostIcon
import id.harissabil.kompyouter.scenes.hostOf
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion

private const val TWIST_X = 320f
private const val TWIST_Y = 40f

@Composable
fun DailyScene(
    plan: DailyPlan,
    met: Set<MicrogameId>,
    runs: Int,
    bonus: DailyBonus?,
    onFinished: (List<DailyResult>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val key = if (bonus == null) "daily-${plan.day}" else "bonus-${plan.day}"
    val holder = viewModel(key = key) { DailyHolder(plan, bonus?.bug, onFinished) }
    val state by holder.state.collectAsStateWithLifecycle()
    val sounds = LocalSoundPlayer.current
    var drag by remember { mutableStateOf<Drag?>(null) }
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    LaunchedEffect(holder) {
        holder.onFramesStart()
        while (true) withFrameMillis(holder::onFrame)
    }
    LaunchedEffect(runs) { if (runs > 1) holder.onPractice() }
    val playing = state.phase == DailyPhase.Playing
    LaunchedEffect(state.results.size, playing) { if (playing) sounds.play(SoundId.GameCommand) }
    val musicGame =
        when (state.phase) {
            DailyPhase.Playing, is DailyPhase.Result -> plan.games[state.results.size]
            is DailyPhase.Between -> plan.games[state.results.size - 1]
            DailyPhase.Finished -> null
        }
    PlayMusic(musicGame?.let { districtTracks(it.district).first }, musicGame?.tempo?.speed ?: 1f)
    val between = state.phase is DailyPhase.Between
    LaunchedEffect(between, state.results.size) {
        if (between) sounds.playJingle(plan.games[state.results.size].tempo.speed)
    }
    LaunchedEffect(state.outcome) {
        state.outcome?.let { sounds.play(if (it == Outcome.Won) SoundId.GameWin else SoundId.GameFail) }
    }
    val good = state.play.tally().good
    val lastGood = remember(state.results.size) { intArrayOf(good) }
    LaunchedEffect(good) {
        if (good > lastGood[0]) sounds.playVaried(SoundId.GameTick)
        lastGood[0] = good
    }
    StageBox(modifier, stage = PortraitStage) { viewport ->
        Canvas(
            Modifier
                .fillMaxSize()
                .sceneGestures(
                    viewport,
                    onGesture = holder::onGesture,
                    onDrag = { from, at -> drag = at?.let { Drag(from, it) } },
                ),
        ) {
            onStage(viewport) {
                val pause = state.pause
                if (pause != null) {
                    drawDailyBetween(pause, viewport.screen, measurer, type, reduceMotion)
                    drawDailyHud(state.hud, measurer, type)
                    return@onStage
                }
                val play = state.play
                val twist = plan.games[state.results.size.coerceAtMost(plan.games.size - 1)].twist
                drawTwisted(twist, play.elapsedMillis, play.durationMillis, reduceMotion) {
                    val held = drag?.let { Drag(untwisted(twist, it.from), untwisted(twist, it.at)) }
                    drawDailyGame(play, viewport.screen, state.playMillis, measurer, type, reduceMotion, held)
                }
                if (bonus == null) drawDailyHud(state.hud, measurer, type) else drawBonusCredit(bonus, measurer, type)
                val phase = state.phase
                if (playing && state.outcome == null) {
                    drawDailyCommand(Labels.command(play), state.playMillis, measurer, type, reduceMotion)
                    twist?.let {
                        drawSticker(
                            measurer,
                            Labels.Kernel.trick(it),
                            Sticker(type.display, 18f, Palette.GlitchPink, outline = 6f, shadow = 3f),
                            Offset(TWIST_X, TWIST_Y),
                            rotationDegrees = 4f,
                        )
                    }
                    Labels.Daily.hint(play.microgame.id)?.takeIf { play.microgame.id !in met }?.let { hint ->
                        drawDailyHint(hint, state.hintAlpha, measurer, type)
                    }
                }
                val millisLeft = play.durationMillis - play.elapsedMillis
                drawDailyFuse(
                    fuseLeft = if (playing && state.outcome == null) millisLeft.toFloat() / play.durationMillis else 0f,
                    millisLeft = millisLeft,
                    viewport = viewport,
                    reduceMotion = reduceMotion,
                ) {
                    drawHostIcon(
                        hostOf(plan.games[state.results.size.coerceAtMost(plan.games.size - 1)].district),
                        it,
                    )
                }
                if (phase is DailyPhase.Result) drawDailyResult(phase.result.outcome, phase.millis, reduceMotion)
            }
        }
    }
}
