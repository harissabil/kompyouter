package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.microgames.os.DinnerRush
import id.harissabil.kompyouter.core.microgames.os.DinnerRushRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect

fun DrawScope.drawDinnerRush(
    round: DinnerRushRound,
    viewport: Viewport,
    drag: Drag?,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val kitchen = round.kitchen
    val now = round.elapsedMillis
    drawDinerBackdrop(viewport.screen)
    drawLine(Palette.RailGrey, Offset(60f, 250f), Offset(1000f, 250f), strokeWidth = 8f, cap = StrokeCap.Round)
    drawCounter(Rect(60f, 440f, 960f, 560f))
    kitchen.layout.stoveXs.forEachIndexed { core, x ->
        drawStove(Offset(x, kitchen.layout.stoveY), kitchen.cookingOn(core, now), wide = true, idle = idle)
        drawDinerLabel(Labels.Art.core(core + 1), Offset(x, 510f), Palette.Ink, 26f, measurer, type)
    }
    val ringing = round.rings.firstOrNull { it.ringing(now) }
    drawDevice(round.phone.device, Offset(round.phone.center.x, round.phone.center.y), ringing?.left(now), idle)
    val pad = Offset(DinnerRush.lockPad.x, DinnerRush.lockPad.y)
    val window = round.locks.firstOrNull { it.open(now) }
    window?.let { drawCountdownRing(pad, it.left(now)) }
    val lockedRecently = round.locks.any { lock -> lock.lockedAt?.let { now - it < LOCK_GLOW_MILLIS } == true }
    inkRect(
        pad.x - 56f,
        pad.y - 46f,
        112f,
        100f,
        if (lockedRecently) Palette.KompyLime else Palette.Case,
        7f,
        radius = 12f,
    )
    drawPadlockShackle(pad, closed = window == null)
    drawSticker(
        measurer,
        Labels.Art.LOCK,
        Sticker(type.display, 26f, Palette.Ink, outline = 0f, shadow = 0f),
        pad + Offset(0f, 6f),
    )
    drawKitchenTickets(kitchen, now, heldTicket(kitchen, now, drag), 1f, measurer, type)
    drawBossTag(viewport, measurer, type, Labels.microgame(MicrogameId.DinnerRush))
}

private fun DrawScope.drawPadlockShackle(
    pad: Offset,
    closed: Boolean,
) {
    val lift = if (closed) 0f else -14f
    drawArc(
        Palette.Ink,
        180f,
        180f,
        false,
        Offset(pad.x - 18f, pad.y - 80f + lift),
        Size(36f, 36f),
        style = Stroke(8f),
    )
    drawLine(Palette.Ink, Offset(pad.x - 18f, pad.y - 62f + lift), Offset(pad.x - 18f, pad.y - 46f), strokeWidth = 8f)
    drawLine(Palette.Ink, Offset(pad.x + 18f, pad.y - 62f + lift), Offset(pad.x + 18f, pad.y - 46f), strokeWidth = 8f)
}

private const val LOCK_GLOW_MILLIS = 600L
