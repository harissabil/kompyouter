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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.art.GLITCH_PEEK_HEIGHT
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.art.drawPaxOnSkateboard
import id.harissabil.kompyouter.core.game.RunMode
import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.input.youCursor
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
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawParagraph
import id.harissabil.kompyouter.theme.drawRichParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.spring
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val replayBounds = Rect(370f, 616f, 560f, 686f)
private val cityBounds = Rect(594f, 616f, 910f, 686f)
private val rebootBounds = Rect(566f, 594f, 772f, 664f)
private val mapBounds = Rect(802f, 594f, 1024f, 664f)
private val crossEyes = svgPath("M64 60 L84 80 M84 60 L64 80 M120 56 L140 76 M140 56 L120 76")
private val flatMouth = svgPath("M80 106 H128")
private val cable = svgPath("M30 190 Q10 240 30 290")
private const val RAY_COUNT = 14
private const val SMOKE_RISE = 80L

@Composable
fun ResultsScene(
    summary: RunSummary,
    onReplay: () -> Unit,
    onCity: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> ResultsContent(viewport, summary, onReplay, onCity) }
}

@Composable
private fun ResultsContent(
    viewport: Viewport,
    summary: RunSummary,
    onReplay: () -> Unit,
    onCity: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val time by rememberSceneMillis()
    val firstFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { firstFocus.requestFocus() }
    val crashed = summary.mode == RunMode.Story && !summary.stageCleared
    val label = Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f)
    Box(Modifier.fillMaxSize().backKey(onCity).youCursor(viewport)) {
        Canvas(Modifier.fillMaxSize()) {
            val shown = if (reduceMotion) Long.MAX_VALUE / 4 else time
            if (crashed) {
                drawCrash(
                    summary,
                    viewport,
                    shown,
                    measurer,
                    type,
                )
            } else {
                drawCelebration(summary, viewport, shown, measurer, type)
            }
        }
        if (crashed) {
            StickerButton(
                Labels.Story.REBOOT,
                label,
                Palette.KompyLime,
                rebootBounds,
                viewport,
                onReplay,
                primary = true,
                focusRequester = firstFocus,
            )
            StickerButton(Labels.Story.CITY_MAP, label, Palette.Cream, mapBounds, viewport, onCity)
        } else {
            StickerButton(Labels.Story.REPLAY, label, Palette.Cream, replayBounds, viewport, onReplay)
            StickerButton(
                Labels.Story.BACK_TO_CITY,
                label,
                Palette.KompyLime,
                cityBounds,
                viewport,
                onCity,
                primary = true,
                focusRequester = firstFocus,
            )
        }
    }
}

private fun DrawScope.drawCelebration(
    summary: RunSummary,
    viewport: Viewport,
    time: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val screen = viewport.screen
    val enter = easeOut(progress(time, Motion.SQUASH_MILLIS))
    onStage(viewport) {
        drawRect(Palette.BitsyYellow, screen.topLeft, screen.size)
        val center = Offset(640f, 420f)
        rotate(time / 60f, center) {
            repeat(RAY_COUNT) { index ->
                val from = index * 2f * PI.toFloat() / RAY_COUNT
                val to = from + PI.toFloat() / RAY_COUNT
                val ray =
                    Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x + cos(from) * 1600f, center.y + sin(from) * 1600f)
                        lineTo(center.x + cos(to) * 1600f, center.y + sin(to) * 1600f)
                        close()
                    }
                drawPath(ray, Palette.YellowRay)
            }
        }
        val banner =
            when {
                summary.stageCleared -> Script.STAGE_CLEAR_BANNER
                summary.newBest -> Script.NEW_BEST
                else -> Script.RUN_OVER
            }
        drawSticker(
            measurer,
            banner,
            Sticker(type.display, 110f, Palette.White, outline = 20f, shadow = 12f),
            Offset(640f, 100f),
            rotationDegrees = -3f,
            scale = lerp(2f, 1f, spring(time, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS)),
        )
        drawClearedCard(summary, lerp(-400f, 0f, enter), measurer, type)
        val host = hostOf(summary.district)
        drawHostStage(
            host,
            HostMood.Happy,
            Offset(530f, 300f + bob(time, 10f, 700)),
            220f,
            1f,
            blinking(time, seed = 6),
            0f,
            measurer,
            type,
        )
        if (summary.stageCleared) {
            val line =
                Line(
                    host.speaker,
                    Script.districts
                        .getValue(summary.district)
                        .lines.stageClear,
                )
            drawSpeech(line, Offset(410f, 196f), 460f, Tail.Down, measurer, type, 24f)
        }
        summary.newCards
            .firstNotNullOfOrNull { Cards.details[it] as? CardDetail.Concept }
            ?.let { card -> translate(lerp(500f, 0f, enter), 0f) { drawNewCard(card, measurer, type) } }
    }
}

private fun DrawScope.drawClearedCard(
    summary: RunSummary,
    shift: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    translate(shift, 0f) {
        rotate(-4f, Offset(235f, 405f)) {
            drawRoundRect(Palette.Ink, Offset(70f, 290f), Size(330f, 230f), CornerRadius(22f))
            drawStickerFrom(
                measurer,
                Labels.Story.MICROGAMES_CLEARED,
                Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                Offset(94f, 312f),
            )
            drawStickerFrom(
                measurer,
                summary.cleared.toString(),
                Sticker(type.display, 110f, Palette.KompyLime, outline = 0f, shadow = 0f),
                Offset(94f, 348f),
            )
            if (summary.newBest) {
                drawStickerFrom(
                    measurer,
                    Labels.Story.NEW_BEST_FOR_DISTRICT,
                    Sticker(
                        type.body,
                        18f,
                        Palette.BitsyYellow,
                        outline = 0f,
                        shadow = 0f,
                        weight = FontWeight.ExtraBold,
                    ),
                    Offset(94f, 472f),
                )
            }
        }
    }
}

private fun DrawScope.drawNewCard(
    card: CardDetail.Concept,
    measurer: TextMeasurer,
    type: GameType,
) {
    rotate(6f, Offset(1030f, 440f)) {
        drawRoundRect(Palette.Ink, Offset(880f, 272f), Size(310f, 350f), CornerRadius(22f))
        inkRect(872f, 262f, 310f, 350f, Palette.Cream, Ink.BOLD, radius = 22f)
        val pill = Sticker(type.body, 18f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        inkRect(892f, 282f, 108f, 36f, Palette.GlitchPink, 5f, radius = 18f)
        drawSticker(measurer, Labels.Story.NEW_CARD, pill, Offset(946f, 300f))
        drawDiagram(card.diagram, Rect(892f, 332f, 1162f, 432f), measurer, type)
        drawStickerFrom(
            measurer,
            card.title,
            Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(894f, 444f),
        )
        drawRichParagraph(
            measurer,
            card.explanation,
            Sticker(type.body, 15f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.SemiBold),
            Offset(894f, 486f),
            width = 270f,
            lineHeight = 1.2f,
        )
    }
}

private fun DrawScope.drawCrash(
    summary: RunSummary,
    viewport: Viewport,
    time: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val screen = viewport.screen
    onStage(viewport) {
        drawRect(Palette.CrashDeep, screen.topLeft, screen.size)
        var y = screen.top
        while (y < screen.bottom) {
            drawRect(Palette.CrashLine, Offset(screen.left, y), Size(screen.width, 4f))
            y += 12f
        }
        drawStickerFrom(
            measurer,
            Labels.Story.SYSTEM_CRASH,
            Sticker(type.display, 110f, Palette.White, outline = 20f, shadow = 12f),
            Offset(80f, 50f),
            rotationDegrees = -3f,
        )
        val cause =
            summary.played
                .lastOrNull()
                ?.let(Labels::microgame)
                .orEmpty()
        val log = Script.gameOverLog(Labels.district(summary.district), summary.cleared, cause)
        val terminal = Sticker(type.terminal, 34f, Palette.Cream, outline = 0f, shadow = 0f)
        log.forEachIndexed { index, line ->
            if (time > 300L + index * 220L) drawStickerFrom(measurer, line, terminal, Offset(84f, 222f + index * 44f))
        }
        drawCrashedKompy(time)
        val glitchLine = Script.glitchGameOverLines[Random(summary.seed).nextInt(Script.glitchGameOverLines.size)]
        val glitchText = Sticker(type.terminal, 34f, Palette.GlitchPink, outline = 0f, shadow = 0f)
        drawParagraph(measurer, glitchLine, glitchText.copy(fill = Palette.GlitchCyan), Offset(817f, 302f), 300f, 1.1f)
        drawParagraph(measurer, glitchLine, glitchText, Offset(820f, 300f), 300f, 1.1f)
        drawGlitchPeeking(
            Offset(960f, 600f - GLITCH_PEEK_HEIGHT + bob(time, 6f, 400)),
            Offset((time / 90 % 3) - 1f, 1f),
        )
    }
}

private fun DrawScope.drawCrashedKompy(time: Long) {
    translate(200f, 430f) {
        rotate(-8f, Offset(110f, 130f)) {
            inkLine(cable, Ink.REGULAR)
            inkRect(10f, 40f, 220f, 190f, Palette.Case, Ink.BOLD, radius = 28f)
            inkRect(30f, 60f, 180f, 140f, Palette.CrashBlue, Ink.BOLD, radius = 18f)
            translate(20f, 50f) {
                inkLine(crossEyes, Ink.BOLD, Palette.White)
                inkLine(flatMouth, Ink.BOLD, Palette.White)
            }
        }
        repeat(3) { index ->
            val rise = (time / 12 + index * 40) % SMOKE_RISE
            drawCircle(
                Palette.WallCap,
                18f + index * 4f,
                Offset(100f + index * 26f, 10f - rise * 0.4f),
                alpha =
                    1f - rise.toFloat() / SMOKE_RISE,
            )
        }
    }
}
