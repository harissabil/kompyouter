package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.os.CoreJuggleRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette

fun DrawScope.drawCoreJuggle(
    round: CoreJuggleRound,
    screen: Rect,
    drag: Drag?,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val kitchen = round.kitchen
    val now = round.elapsedMillis
    drawDinerBackdrop(screen)
    drawRect(Palette.SchedOrange, Offset(screen.left, screen.top), Size(screen.width, 40f - screen.top))
    drawLine(Palette.Ink, Offset(screen.left, 40f), Offset(screen.right, 40f), strokeWidth = 6f)
    drawLine(Palette.TraceDead, Offset(120f, 240f), Offset(1160f, 240f), strokeWidth = 10f, cap = StrokeCap.Round)
    drawCounter(Rect(60f, 430f, 1220f, 570f))
    kitchen.layout.stoveXs.forEachIndexed { core, x ->
        val cooking = kitchen.cookingOn(core, now)
        drawStove(Offset(x, kitchen.layout.stoveY), cooking, wide = true, idle = idle)
        drawDinerLabel(Labels.Art.core(core + 1), Offset(x, 518f), Palette.Ink, 26f, measurer, type)
        drawDinerLabel(
            if (cooking == null) Labels.Art.FREE else Labels.Art.BUSY,
            Offset(x, 546f),
            if (cooking == null) Palette.FreeText else Palette.BusyText,
            20f,
            measurer,
            type,
        )
    }
    val held = heldTicket(kitchen, now, drag)
    if (held == null) drawServeHint(kitchen, now, 1.2f)
    drawKitchenTickets(kitchen, now, held, 1.2f, measurer, type)
}
