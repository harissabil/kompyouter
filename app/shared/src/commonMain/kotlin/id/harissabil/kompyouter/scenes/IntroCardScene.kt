package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.art.drawPaxHero
import id.harissabil.kompyouter.core.story.IntroCard
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.input.youCursor
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawParagraph
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureParagraph
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.svgPath

private val nextBounds = Rect(1074f, 612f, 1218f, 676f)
private const val SPLIT_TOP_X = 630f
private const val SPLIT_SLOPE = 0.333f
private val letterFlap = svgPath("M76 84 L102 104 L128 84")
private val speedLines = listOf(Offset(40f, 330f) to 150f, Offset(70f, 380f) to 190f, Offset(30f, 430f) to 140f)

@Composable
fun IntroCardScene(
    card: IntroCard,
    host: Host,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> IntroCardContent(viewport, card, host, onNext) }
}

@Composable
private fun IntroCardContent(
    viewport: Viewport,
    card: IntroCard,
    host: Host,
    onNext: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val time by rememberSceneMillis()
    val nextFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { nextFocus.requestFocus() }
    Box(Modifier.fillMaxSize().backKey(onNext).youCursor(viewport)) {
        Canvas(Modifier.fillMaxSize()) {
            drawIntroCard(
                card,
                host,
                viewport,
                if (reduceMotion) Long.MAX_VALUE / 4 else time,
                reduceMotion,
                measurer,
                type,
            )
        }
        StickerButton(
            label = Labels.Story.NEXT,
            labelSticker = Sticker(type.display, 32f, Palette.White, outline = 0f, shadow = 0f),
            fill = Palette.GlitchPink,
            bounds = nextBounds,
            viewport = viewport,
            onClick = onNext,
            primary = true,
            focusRequester = nextFocus,
        )
    }
}

private fun DrawScope.drawIntroCard(
    card: IntroCard,
    host: Host,
    viewport: Viewport,
    time: Long,
    reduceMotion: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    val screen = viewport.screen
    val idle = if (reduceMotion) 0L else time
    val enter = easeOut(progress(time, Motion.SQUASH_MILLIS))
    onStage(viewport) {
        val colors = host.colors
        drawRect(colors.back, screen.topLeft, screen.size)
        val slide = (1f - enter) * 900f

        fun edgeX(y: Float) = SPLIT_TOP_X - SPLIT_SLOPE * y + slide
        val split =
            Path().apply {
                moveTo(edgeX(screen.top - 10f), screen.top - 10f)
                lineTo(screen.right + 10f, screen.top - 10f)
                lineTo(screen.right + 10f, screen.bottom + 10f)
                lineTo(edgeX(screen.bottom + 10f), screen.bottom + 10f)
                close()
            }
        drawPath(split, colors.card)
        clipPath(split) { drawDots(screen, 26f, 4f, colors.cardDot, Offset.Zero) }
        drawPath(split, Palette.Ink, style = Stroke(Ink.HEAVY))
        drawHostCardDecor(host, measurer, type) {
            rotate(-16f, Offset(102f, 102f)) {
                inkRect(70f, 80f, 64f, 44f, Palette.Cream, 7f, radius = 8f)
                drawPath(letterFlap, Palette.Ink, style = Stroke(7f))
            }
        }
        rotate(14f, Offset(456f, 88f)) { inkRect(430f, 70f, 52f, 36f, Palette.GlitchPink, 7f, radius = 7f) }
        rotate(10f, Offset(89f, 580f)) { inkRect(60f, 560f, 58f, 40f, Palette.KompyLime, 7f, radius = 7f) }
        speedLines.forEach { (start, length) ->
            drawRoundRect(
                Palette.Cream,
                start - Offset(0f, 5f),
                Size(length - bob(idle, 10f, 400) - 10f, 10f),
                CornerRadius(5f),
            )
        }
        drawHostHero(
            host,
            Offset(lerp(-600f, 150f, enter), 110f + bob(idle, Motion.BOB_UNITS * 2, Motion.BOB_PERIOD_MILLIS)),
            tiltDegrees = -6f,
            waveDegrees = bob(idle, 10f, Motion.BOB_PERIOD_MILLIS / 2),
            blink = idle > 0 && blinking(idle, seed = 5),
            measurer = measurer,
            type = type,
        )
        rotate(-8f, Offset(840f, 170f)) {
            val tag = Sticker(type.body, 22f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
            val tagSize = measureSticker(measurer, card.tag, tag)
            drawRoundRect(
                Palette.Ink,
                Offset(700f, 70f),
                Size(tagSize.width + 32f, tagSize.height + 16f),
                CornerRadius(99f),
            )
            drawStickerFrom(measurer, card.tag, tag, Offset(716f, 78f))
            drawStickerFrom(
                measurer,
                card.name,
                Sticker(type.display, 150f, Palette.White, outline = 20f, shadow = 12f),
                Offset(700f, 112f),
            )
        }
        val bio = Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        val text = measureParagraph(measurer, card.bio, bio, 470f - 72f, lineHeight = 1.3f)
        val box = Rect(724f, 364f, 724f + 462f, 364f + text.height + 52f)
        drawRoundRect(Palette.Ink, box.topLeft + Offset(10f, 10f), box.size, CornerRadius(30f))
        inkRect(box.left, box.top, box.width, box.height, Palette.Cream, Ink.BOLD, radius = 30f)
        drawParagraph(measurer, card.bio, bio, Offset(box.left + 28f, box.top + 24f), 470f - 72f, lineHeight = 1.3f)
    }
}
