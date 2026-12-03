package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.art.InterMood
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Item
import id.harissabil.kompyouter.core.microgames.library.InfiniteLoop
import id.harissabil.kompyouter.core.microgames.library.InfiniteLoopRound
import id.harissabil.kompyouter.core.microgames.library.Verdict
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect
import kotlin.math.sin

private val panel = Rect(850f, 210f, 1150f, 410f)
private val meter = Rect(1162f, 190f, 1222f, 490f)
private const val PILE_STARS = 36
private const val SHAKE_UNITS = 7f

fun DrawScope.drawInfiniteLoop(
    round: InfiniteLoopRound,
    viewport: Viewport,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
    hud: Boolean,
) {
    val now = round.elapsedMillis
    val fill = round.meter(now).coerceIn(0f, 1f)
    val running = round.fixedAt == null
    val shake = if (running && idle > 0) sin(idle / 30.0).toFloat() * SHAKE_UNITS * fill else 0f
    val mood = if (running) InterMood.Confused else InterMood.Eureka
    translate(shake, 0f) {
        drawLibraryBackdrop(viewport.screen, measurer, type, mood, Offset(960f, 640f))
        repeat((fill * PILE_STARS).toInt()) { star ->
            val x = 110f + (star * 211 % 980)
            val y = 548f + (star * 37 % 60)
            drawCodeIcon(Icon.Star, Offset(x, y), 40f)
        }
        val loop = round.loop ?: return@translate
        drawCodeCard(
            InfiniteLoop.card,
            loop.lines,
            cardRect(
                InfiniteLoop.card,
                loop.lines,
                640f,
                rows = 4,
            ),
            measurer,
            type,
            chipLook = { slot ->
                if (!running && slot == loop.bug) fixedChip else plainChip
            },
        )
        val printed = round.printed(now)
        val got = List(printed) { Item.Picture(Icon.Star) }
        val word =
            when (round.verdict(now)) {
                Verdict.Done -> Labels.Code.DONE
                Verdict.Forever -> Labels.Code.FOREVER
                null -> null
            }
        drawWantGot(panel, loop.want, got, word, measurer, type)
        if (round.itStopsShown) {
            val center = Offset(InfiniteLoop.itStops.x, InfiniteLoop.itStops.y)
            val width = InfiniteLoop.IT_STOPS_HALF_WIDTH * 2
            val height = InfiniteLoop.IT_STOPS_HALF_HEIGHT * 2
            val chipFill = if (!running && loop.fine) Palette.KompyLime else Palette.RowHighlight
            drawRoundRect(
                Palette.Ink,
                Offset(center.x - width / 2f, center.y - height / 2f + 6f),
                Size(width, height),
                CornerRadius(14f),
            )
            inkRect(center.x - width / 2f, center.y - height / 2f, width, height, chipFill, 5f, radius = 14f)
            drawSticker(
                measurer,
                Labels.Code.IT_STOPS,
                Sticker(type.body, 30f, Palette.Ink, 0f, 0f, weight = FontWeight.ExtraBold),
                center + Offset(0f, 2f),
            )
        }
        drawRoundRect(Palette.Ink, meter.topLeft, meter.size, CornerRadius(14f))
        val height = (meter.height - 16f) * fill
        if (height > 0f) {
            inkRect(
                meter.left + 8f,
                meter.bottom - 8f - height,
                meter.width - 16f,
                height,
                Palette.SchedOrange,
                4f,
                radius = 8f,
            )
        }
        drawSticker(
            measurer,
            Labels.Code.SHAKE,
            Sticker(type.body, 20f, Palette.Cream, 0f, 0f, weight = FontWeight.ExtraBold),
            Offset(meter.center.x, meter.bottom + 26f),
        )
    }
    if (hud) {
        val title =
            Labels.Code.bossProgress(
                Labels.microgame(MicrogameId.InfiniteLoop),
                minOf(round.current + 1, round.loops.size),
                round.loops.size,
            )
        drawBossTag(viewport, measurer, type, title)
    }
    round.loops.indices.forEach { index ->
        val color =
            when {
                index < round.current || (index == round.current && !running) -> Palette.KompyLime
                index == round.current -> Palette.Cream
                else -> Palette.DotIdle
            }
        inkCircle(viewport.safe.left + 50f + index * 38f, viewport.safe.top + 108f, 14f, color, 5f)
    }
}
