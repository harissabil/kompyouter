package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.microgames.os.DinnerRush
import id.harissabil.kompyouter.core.microgames.os.DinnerRushRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkOval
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
        val cooking = kitchen.cookingOn(core, now)
        drawStove(Offset(x, kitchen.layout.stoveY), cooking, wide = true, idle = idle)
        drawDinerLabel(Labels.Art.core(core + 1), Offset(x, 500f), Palette.Ink, 26f, measurer, type)
        drawDinerLabel(
            if (cooking == null) Labels.Art.FREE else Labels.Art.BUSY,
            Offset(x, 528f),
            if (cooking == null) Palette.FreeText else Palette.BusyText,
            20f,
            measurer,
            type,
        )
    }
    inkRect(CORNER.left, CORNER.top, CORNER.width, CORNER.height, Palette.DinerMintDot, 7f, radius = 22f)
    val ringing = round.rings.firstOrNull { it.ringing(now) }
    drawDevice(round.phone.device, Offset(round.phone.center.x, round.phone.center.y), ringing?.left(now), idle)
    drawLockCorner(round, now, measurer, type)
    val held = heldTicket(kitchen, now, drag)
    if (held == null) drawServeHint(kitchen, now, 1f)
    drawKitchenTickets(kitchen, now, held, 1f, measurer, type)
    drawBossTag(viewport, measurer, type, Labels.microgame(MicrogameId.DinnerRush))
}

private fun DrawScope.drawLockCorner(
    round: DinnerRushRound,
    now: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    val pad = Offset(DinnerRush.lockPad.x, DinnerRush.lockPad.y)
    val open = round.locks.firstOrNull { it.open(now) }
    val coming = round.locks.firstOrNull { it.lockedAt == null && now in it.approachAt until it.closesAt }
    val justLocked = round.locks.any { lock -> lock.lockedAt?.let { now - it < LOCK_GLOW_MILLIS } == true }
    coming?.let { lock ->
        val walked = ((now - lock.approachAt).toFloat() / (lock.opensAt - lock.approachAt)).coerceIn(0f, 1f)
        drawMiniThread(pad + Offset(-lerp(160f, 96f, walked), 0f), Palette.PaxBlue, facingRight = true)
        val second = ((now - lock.approachAt).toFloat() / (lock.closesAt - lock.approachAt)).coerceIn(0f, 1f)
        drawMiniThread(pad + Offset(lerp(190f, 96f, second), 0f), Palette.SchedOrange, facingRight = false)
    }
    inkRect(pad.x - 56f, pad.y - 26f, 112f, 80f, Palette.Case, 7f, radius = 12f)
    drawSticker(
        measurer,
        Labels.Art.DATA,
        Sticker(type.display, 24f, Palette.Ink, outline = 0f, shadow = 0f),
        pad + Offset(0f, 14f),
    )
    val padlock = pad + Offset(0f, -84f)
    open?.let { scale(0.72f, padlock) { drawCountdownRing(padlock + Offset(0f, 30f), it.left(now)) } }
    val fill =
        when {
            justLocked -> Palette.KompyLime
            open != null -> Palette.BitsyYellow
            else -> Palette.RailGrey
        }
    scale(0.72f, padlock) { drawPadlock(padlock, closed = open == null, fill = fill) }
}

private fun DrawScope.drawMiniThread(
    at: Offset,
    color: Color,
    facingRight: Boolean,
) {
    translate(at.x, at.y) {
        scale(0.62f, Offset.Zero) {
            inkRect(-40f, -40f, 80f, 100f, color, 7f, radius = 34f)
            inkOval(-12f, -6f, 7f, 10f, Palette.Ink)
            inkOval(12f, -6f, 7f, 10f, Palette.Ink)
            drawLine(
                Palette.Ink,
                Offset(if (facingRight) 30f else -30f, 10f),
                Offset(if (facingRight) 70f else -70f, -4f),
                strokeWidth = 8f,
                cap = StrokeCap.Round,
            )
        }
    }
}

private const val LOCK_GLOW_MILLIS = 600L
private val CORNER = Rect(990f, 196f, 1230f, 600f)
