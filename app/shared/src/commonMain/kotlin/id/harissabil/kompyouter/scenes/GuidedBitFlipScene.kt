package id.harissabil.kompyouter.scenes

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.silicon.BitFlip
import id.harissabil.kompyouter.core.story.GuidedBitFlip
import id.harissabil.kompyouter.core.story.GuidedStep
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.input.youCursor
import id.harissabil.kompyouter.microgames.drawBitFlip
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis

private val skipBounds = Rect(1142f, 28f, 1250f, 76f)
private val guideBubble = BubbleSpot(Offset(240f, 50f), 620f, 32f, TailSpot.Left(40f))
private const val INSET_LIFT = 440f

@Composable
fun GuidedBitFlipScene(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> GuidedBitFlipContent(viewport, onDone) }
}

@Composable
private fun GuidedBitFlipContent(
    viewport: Viewport,
    onDone: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val sounds = LocalSoundPlayer.current
    val time by rememberSceneMillis()
    var step by remember { mutableStateOf(GuidedBitFlip.start()) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    val onGesture = { gesture: Gesture ->
        if (gesture is Gesture.Tap) {
            when (val next = GuidedBitFlip.tap(step, gesture)) {
                is GuidedStep.Showing -> {
                    if (next.round != step.round) {
                        val won = BitFlip.outcome(next.round) == Outcome.Won
                        sounds.play(if (won) SoundId.GameWin else SoundId.GameTick)
                    }
                    step = next
                }

                GuidedStep.Done -> {
                    onDone()
                }
            }
        }
    }
    Box(Modifier.fillMaxSize().backKey(onDone).youCursor(viewport)) {
        Canvas(
            Modifier
                .fillMaxSize()
                .focusRequester(focus)
                .focusable()
                .sceneGestures(viewport, onGesture = onGesture, onDrag = { _, _ -> }),
        ) {
            onStage(viewport) {
                drawBitFlip(step.round, viewport.screen, if (reduceMotion) 0L else time, measurer, type)
                translate(0f, -INSET_LIFT) { drawKompyInset(KompyFace.Happy) }
                drawStoryBubble(Line(Speaker.Kompy, step.line), Int.MAX_VALUE, guideBubble, measurer, type)
            }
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
