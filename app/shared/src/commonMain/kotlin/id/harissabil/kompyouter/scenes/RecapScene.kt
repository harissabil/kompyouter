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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.input.youCursor
import id.harissabil.kompyouter.kompydex.diagramFor
import id.harissabil.kompyouter.kompydex.drawDiagram
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawRichParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.easeIn
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.spring
import kotlin.math.abs

private val nextBounds = Rect(1060f, 616f, 1220f, 682f)
private val card = Rect(420f, 150f, 860f, 600f)
private const val TURN_MILLIS = 300
private const val RETURN_MILLIS = 240
private const val TURN_DISTANCE = 110f
private const val FLY_DISTANCE = 820f
private const val DECK_SHIFT = 300f
private const val DECK_FAN_SHIFT = 22f
private const val DECK_FAN_TILT = 5f
private const val DECK_MAX_SHOWN = 3
private const val DECK_TILT = 8f
private const val DECK_SCALE = 0.9f
private const val TILT_PER_PIXEL = 0.03f
private const val EXIT_TILT = 16f
private const val CARD_DAMPING = 0.55f
private const val CARD_STIFFNESS = 420f

private data class Turn(
    val from: Int,
    val forward: Boolean,
    val startShift: Float,
    val atMillis: Long,
)

private data class Release(
    val shift: Float,
    val atMillis: Long,
)

private data class CardPose(
    val shift: Float,
    val tilt: Float,
    val scale: Float,
)

@Composable
fun RecapScene(
    played: List<MicrogameId>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> RecapContent(viewport, played.distinct(), onDone) }
}

@Composable
private fun RecapContent(
    viewport: Viewport,
    microgames: List<MicrogameId>,
    onDone: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val sounds = LocalSoundPlayer.current
    val time by rememberSceneMillis()
    var index by remember { mutableIntStateOf(0) }
    var turn by remember { mutableStateOf<Turn?>(null) }
    var held by remember { mutableStateOf<Float?>(null) }
    var release by remember { mutableStateOf<Release?>(null) }
    val nextFocus = remember { FocusRequester() }
    LaunchedEffect(microgames) { if (microgames.isEmpty()) onDone() else nextFocus.requestFocus() }
    val turnTo = { forward: Boolean, startShift: Float ->
        val target = if (forward) index + 1 else index - 1
        when {
            target > microgames.lastIndex -> {
                onDone()
            }

            target < 0 -> {
                release = Release(startShift, time)
            }

            else -> {
                sounds.play(SoundId.UiWhoosh)
                turn = Turn(index, forward, startShift, time)
                index = target
            }
        }
    }
    val onDrag = { from: Offset, at: Offset? ->
        if (card.contains(from)) {
            if (at != null) {
                held = at.x - from.x
            } else {
                held?.let { release = Release(it, time) }
                held = null
            }
        }
    }
    val onGesture = { gesture: Gesture ->
        if (card.contains(gesture.start)) {
            when (gesture) {
                is Gesture.Tap -> turnTo(true, 0f)
                is Gesture.Swipe -> if (abs(gesture.dx) >= TURN_DISTANCE) turnTo(gesture.dx < 0f, gesture.dx)
            }
        }
    }
    Box(Modifier.fillMaxSize().backKey(onDone).youCursor(viewport)) {
        Canvas(Modifier.fillMaxSize().sceneGestures(viewport, onGesture = onGesture, onDrag = onDrag)) {
            val idle = if (reduceMotion) 0L else time
            onStage(viewport) {
                drawRecapBackdrop(viewport, idle, measurer, type)
                drawDecks(index, microgames.size)
                val active = turn?.takeIf { !reduceMotion && time - it.atMillis < TURN_MILLIS }
                microgames.getOrNull(index)?.let { current ->
                    if (active == null) {
                        drawRecapCard(current, restingPose(held, release, time, reduceMotion), idle, measurer, type)
                    } else {
                        val elapsed = time - active.atMillis
                        drawRecapCard(current, incomingPose(active, elapsed), idle, measurer, type)
                        val leaving = microgames[active.from]
                        drawRecapCard(
                            leaving,
                            outgoingPose(active, progress(elapsed, TURN_MILLIS)),
                            idle,
                            measurer,
                            type,
                        )
                    }
                }
                drawPageDots(index, microgames.size)
            }
        }
        StickerButton(
            label = Labels.Story.NEXT,
            labelSticker = Sticker(type.display, 32f, Palette.White, outline = 0f, shadow = 0f),
            fill = Palette.GlitchPink,
            bounds = nextBounds,
            viewport = viewport,
            onClick = { turnTo(true, 0f) },
            primary = true,
            focusRequester = nextFocus,
        )
    }
}

private val Gesture.start: Offset
    get() =
        when (this) {
            is Gesture.Tap -> at.offset
            is Gesture.Swipe -> from.offset
        }

private val ScenePoint.offset: Offset
    get() = Offset(x, y)

private fun restingPose(
    held: Float?,
    release: Release?,
    time: Long,
    reduceMotion: Boolean,
): CardPose {
    if (held != null) return CardPose(held, held * TILT_PER_PIXEL, 1f)
    if (release == null || reduceMotion) return CardPose(0f, 0f, 1f)
    val shift = lerp(release.shift, 0f, easeOut(progress(time - release.atMillis, RETURN_MILLIS)))
    return CardPose(shift, shift * TILT_PER_PIXEL, 1f)
}

private fun outgoingPose(
    turn: Turn,
    t: Float,
): CardPose {
    val side = if (turn.forward) -1f else 1f
    val eased = easeIn(t)
    return CardPose(
        shift = lerp(turn.startShift, side * FLY_DISTANCE, eased),
        tilt = lerp(turn.startShift * TILT_PER_PIXEL, side * EXIT_TILT, eased),
        scale = 1f,
    )
}

private fun incomingPose(
    turn: Turn,
    millis: Long,
): CardPose {
    val side = if (turn.forward) 1f else -1f
    val settle = spring(millis, CARD_DAMPING, CARD_STIFFNESS)
    return CardPose(
        shift = lerp(side * DECK_SHIFT, 0f, settle),
        tilt = lerp(side * DECK_TILT, 0f, settle),
        scale = lerp(DECK_SCALE, 1f, settle),
    )
}

private fun DrawScope.drawRecapBackdrop(
    viewport: Viewport,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val screen = viewport.screen
    drawRect(Palette.InterTeal, screen.topLeft, screen.size)
    drawDots(screen, 30f, 3f, Palette.TealDot, Offset(idle / 80f, 0f))
    drawSticker(
        measurer,
        Labels.Story.WHAT_JUST_HAPPENED,
        Sticker(type.display, 64f, Palette.White, outline = 12f, shadow = 8f),
        Offset(640f, 76f),
    )
}

private fun DrawScope.drawDecks(
    index: Int,
    count: Int,
) {
    val unread = (count - 1 - index).coerceAtMost(DECK_MAX_SHOWN)
    (unread - 1 downTo 0).forEach { depth ->
        val center = Offset(card.center.x + DECK_SHIFT + depth * DECK_FAN_SHIFT, card.center.y)
        rotate(DECK_TILT + depth * DECK_FAN_TILT, center) {
            inkRect(center.x - 200f, center.y - 200f, 400f, 400f, Palette.TealLight, Ink.REGULAR, radius = 26f)
        }
    }
}

private fun DrawScope.drawRecapCard(
    microgame: MicrogameId,
    pose: CardPose,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    translate(pose.shift, bob(idle, 3f, Motion.BOB_PERIOD_MILLIS)) {
        rotate(pose.tilt, card.center) {
            scale(pose.scale, card.center) {
                drawRoundRect(Palette.Ink, card.topLeft + Offset(0f, 12f), card.size, CornerRadius(26f))
                inkRect(card.left, card.top, card.width, card.height, Palette.Cream, Ink.REGULAR, radius = 26f)
                drawDiagram(
                    diagramFor(microgame),
                    Rect(card.left + 28f, card.top + 28f, card.right - 28f, card.top + 178f),
                    measurer,
                    type,
                )
                drawStickerFrom(
                    measurer,
                    Labels.microgame(microgame),
                    Sticker(type.display, 38f, Palette.Ink, outline = 0f, shadow = 0f),
                    Offset(card.left + 30f, card.top + 196f),
                )
                drawRichParagraph(
                    measurer,
                    Cards.whatJustHappened.getValue(microgame),
                    Sticker(type.body, 22f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.SemiBold),
                    Offset(card.left + 30f, card.top + 250f),
                    width = card.width - 60f,
                    lineHeight = 1.25f,
                )
            }
        }
    }
}

private fun DrawScope.drawPageDots(
    index: Int,
    count: Int,
) {
    repeat(count) { dot ->
        val center = Offset(640f + (dot - (count - 1) / 2f) * 28f, 640f)
        drawCircle(if (dot == index) Palette.White else Palette.TealLight, 8f, center)
        drawCircle(Palette.Ink, 8f, center, style = Stroke(3f))
    }
}
