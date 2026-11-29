package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.drawPaxIcon
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.microgames.network.PacketRush
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import id.harissabil.kompyouter.core.story.StageCopy
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.FrameState
import id.harissabil.kompyouter.microgames.drawMicrogameFrame
import id.harissabil.kompyouter.microgames.drawPacketRush
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.viewport
import kotlin.random.Random

@Composable
fun StageScene(
    modifier: Modifier = Modifier,
    holder: StageHolder = viewModel { StageHolder(Random.Default) },
) {
    val state by holder.state.collectAsStateWithLifecycle()
    val focus = remember { FocusRequester() }
    LaunchedEffect(holder) {
        focus.requestFocus()
        while (true) withFrameMillis(holder::onFrame)
    }
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val cutout = WindowInsets.displayCutout
    val direction = LocalLayoutDirection.current
    Canvas(
        modifier
            .fillMaxSize()
            .focusRequester(
                focus,
            ).focusable()
            .sceneGestures(onTap = holder::onTap, onSwipe = holder::onSwipe),
    ) {
        val viewport = viewport(size, cutout, this, direction)
        onStage(viewport) { drawStage(state, viewport, measurer, type, reduceMotion) }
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
    when (val beat = run.beat) {
        is Beat.Between -> {
            val between =
                BetweenState(
                    cleared = run.cleared,
                    lives = run.lives,
                    face = if (beat.speedUp) PaxFace.Speedy else paxFace(beat.reaction),
                    banner = if (beat.speedUp) Banner.SpeedUp(StageCopy.SPEED_UP) else null,
                    beatMillis = beatMillis,
                )
            drawBetweenBeat(between, viewport, measurer, type, reduceMotion)
        }

        is Beat.Play -> {
            drawPacketRushBeat(beat.round, beatMillis, outcome = null, viewport, measurer, type, reduceMotion)
        }

        is Beat.Result -> {
            drawPacketRushBeat(beat.round, beatMillis, beat.outcome, viewport, measurer, type, reduceMotion)
        }

        is Beat.GameOver -> {
            val between =
                BetweenState(
                    cleared = run.cleared,
                    lives = run.lives,
                    face = PaxFace.Lost,
                    banner = Banner.GameOver(StageCopy.GAME_OVER, StageCopy.PLAY_AGAIN),
                    beatMillis = beatMillis,
                )
            drawBetweenBeat(between, viewport, measurer, type, reduceMotion)
        }
    }
}

private fun DrawScope.drawPacketRushBeat(
    round: PacketRushRound,
    beatMillis: Long,
    outcome: Outcome?,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    drawPacketRush(round, viewport.screen)
    val frame =
        FrameState(
            command = StageCopy.command(PacketRush.id),
            beatMillis = beatMillis,
            fuseLeft = 1f - round.elapsedMillis.toFloat() / round.durationMillis,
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
