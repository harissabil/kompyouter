package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.backKey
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
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis

private val nextBounds = Rect(1060f, 616f, 1220f, 682f)
private val card = Rect(420f, 150f, 860f, 600f)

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
    val time by rememberSceneMillis()
    var index by remember { mutableIntStateOf(0) }
    var turnedAt by remember { mutableLongStateOf(0L) }
    val nextFocus = remember { FocusRequester() }
    LaunchedEffect(microgames) { if (microgames.isEmpty()) onDone() else nextFocus.requestFocus() }
    val next = {
        if (index < microgames.lastIndex) {
            index += 1
            turnedAt = time
        } else {
            onDone()
        }
    }
    Box(Modifier.fillMaxSize().backKey(onDone).youCursor(viewport)) {
        Canvas(Modifier.fillMaxSize()) {
            val idle = if (reduceMotion) 0L else time
            val slide = if (reduceMotion) 1f else easeOut(progress(time - turnedAt, Motion.SQUASH_MILLIS))
            microgames
                .getOrNull(
                    index,
                )?.let { drawRecap(it, index, microgames.size, viewport, idle, slide, measurer, type) }
        }
        StickerButton(
            label = Labels.Story.NEXT,
            labelSticker = Sticker(type.display, 32f, Palette.White, outline = 0f, shadow = 0f),
            fill = Palette.GlitchPink,
            bounds = nextBounds,
            viewport = viewport,
            onClick = next,
            primary = true,
            focusRequester = nextFocus,
        )
    }
}

private fun DrawScope.drawRecap(
    microgame: MicrogameId,
    index: Int,
    count: Int,
    viewport: Viewport,
    idle: Long,
    slide: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    val screen = viewport.screen
    onStage(viewport) {
        drawRect(Palette.InterTeal, screen.topLeft, screen.size)
        drawDots(screen, 30f, 3f, Palette.TealDot, Offset(idle / 80f, 0f))
        drawSticker(
            measurer,
            Labels.Story.WHAT_JUST_HAPPENED,
            Sticker(type.display, 64f, Palette.White, outline = 12f, shadow = 8f),
            Offset(640f, 76f),
        )
        if (index < count - 1) {
            rotate(
                8f,
                Offset(940f, 400f),
            ) { inkRect(720f, 190f, 400f, 400f, Palette.TealLight, Ink.REGULAR, radius = 26f) }
        }
        rotate(
            -8f,
            Offset(340f, 400f),
        ) { inkRect(160f, 190f, 400f, 400f, Palette.TealLight, Ink.REGULAR, radius = 26f) }
        translate(lerp(700f, 0f, slide), bob(idle, 3f, Motion.BOB_PERIOD_MILLIS)) {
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
        repeat(count) { dot ->
            val center = Offset(640f + (dot - (count - 1) / 2f) * 28f, 640f)
            drawCircle(if (dot == index) Palette.White else Palette.TealLight, 8f, center)
            drawCircle(Palette.Ink, 8f, center, style = Stroke(3f))
        }
    }
}
