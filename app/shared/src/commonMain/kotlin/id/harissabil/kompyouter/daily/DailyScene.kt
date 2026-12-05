package id.harissabil.kompyouter.daily

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.art.drawBitsyIcon
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.daily.DailyPlan
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.daily.DailyRunReceipt
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.BitFlipPlay
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.tally
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion

sealed interface DailyEnding {
    data object Sending : DailyEnding

    data object Practice : DailyEnding

    data class Counted(
        val receipt: DailyRunReceipt,
    ) : DailyEnding
}

@Composable
fun DailyScene(
    plan: DailyPlan,
    ending: DailyEnding?,
    onFinished: (List<DailyResult>) -> Unit,
    onPractice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val holder = viewModel(key = "daily-${plan.day}") { DailyHolder(plan, onFinished) }
    val state by holder.state.collectAsStateWithLifecycle()
    val sounds = LocalSoundPlayer.current
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    LaunchedEffect(holder) {
        holder.onFramesStart()
        while (true) withFrameMillis(holder::onFrame)
    }
    LaunchedEffect(state.game, state.results.size) { sounds.play(SoundId.GameCommand) }
    LaunchedEffect(state.outcome) {
        state.outcome?.let { sounds.play(if (it == Outcome.Won) SoundId.GameWin else SoundId.GameFail) }
    }
    val good = state.play.tally().good
    val lastGood = remember(state.game, state.results.size) { intArrayOf(good) }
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
                    onGesture = { gesture ->
                        when {
                            gesture !is Gesture.Tap -> {
                                Unit
                            }

                            state.finished && ending != null && ending != DailyEnding.Sending -> {
                                holder.onPractice()
                                onPractice()
                            }

                            else -> {
                                holder.onTap(Offset(gesture.at.x, gesture.at.y))
                            }
                        }
                    },
                    onDrag = { _, _ -> },
                ),
        ) {
            onStage(viewport) {
                val play = state.play
                if (play is BitFlipPlay) drawDailyBitFlip(play.round, viewport.screen, state.playMillis, measurer, type)
                drawDailyHud(state.hud, measurer, type)
                val outcome = state.outcome
                if (outcome == null) {
                    drawDailyCommand(Labels.command(state.play), state.playMillis, measurer, type, reduceMotion)
                }
                val millisLeft = state.play.durationMillis - state.play.elapsedMillis
                drawDailyFuse(
                    fuseLeft = if (outcome == null) millisLeft.toFloat() / state.play.durationMillis else 0f,
                    millisLeft = millisLeft,
                    viewport = viewport,
                    reduceMotion = reduceMotion,
                ) { drawBitsyIcon(it) }
                if (state.finished) {
                    ending?.let { drawDailyEnding(it, state.score, viewport.screen, measurer, type) }
                } else {
                    outcome?.let { drawDailyResult(it, state.resultMillis, reduceMotion) }
                }
            }
        }
    }
}
