package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.microgames.os.Device
import id.harissabil.kompyouter.core.microgames.os.DinnerRush
import id.harissabil.kompyouter.core.microgames.os.DinnerRushRound
import id.harissabil.kompyouter.core.microgames.os.RushEvent
import id.harissabil.kompyouter.core.microgames.os.RushEventKind
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private const val LOCK_GLOW_MILLIS = 600L
private const val THREAD_Y = 230f
private const val PADLOCK_Y = 142f
private const val PADLOCK_SIZE = 0.425f
private val register = Offset(1140f, 220f)
private val threadSmile = svgPath("M-10 18 Q0 26 10 18")
private val threadReach = svgPath("M30 10 L70 -4")

fun DrawScope.drawDinnerRush(
    round: DinnerRushRound,
    viewport: Viewport,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
    hud: Boolean,
) {
    val now = round.elapsedMillis
    drawDinerBackdrop(viewport.screen)
    drawDinerCounterBand(viewport.screen)
    val running = round.running
    val ringing = running?.takeIf { it.kind == RushEventKind.Phone }
    drawDevice(Device.Phone, Offset(DinnerRush.phone.x, DinnerRush.phone.y), ringing?.left(now), idle)
    drawRegister(round, running?.takeIf { it.kind == RushEventKind.Thread }, now, idle, measurer, type)
    drawKitchen(round.kitchen, now, idle)
    if (hud) drawBossTag(viewport, measurer, type, Labels.microgame(MicrogameId.DinnerRush))
}

private fun DrawScope.drawRegister(
    round: DinnerRushRound,
    walking: RushEvent.Running?,
    now: Long,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    inkRect(register.x - 70f, register.y - 50f, 140f, 100f, Palette.Case, 7f, radius = 14f)
    drawSticker(
        measurer,
        Labels.Art.REGISTER_CASH,
        Sticker(type.terminal, 34f, Palette.Ink, outline = 0f, shadow = 0f),
        register,
    )
    val locked =
        round.events
            .filterIsInstance<RushEvent.Handled>()
            .lastOrNull { it.kind == RushEventKind.Thread && now - it.handledAt < LOCK_GLOW_MILLIS }
    val reached = walking != null && now >= walking.endsAt
    val fill =
        when {
            reached -> Palette.GlitchPink
            locked != null -> Palette.KompyLime
            walking != null -> Palette.BitsyYellow
            else -> Palette.RailGrey
        }
    val pop =
        locked?.let {
            1f +
                0.25f * (1f - ((now - it.handledAt).toFloat() / Motion.PADLOCK_POP_MILLIS).coerceIn(0f, 1f))
        }
    val bounce =
        if (walking != null &&
            !reached
        ) {
            bob(idle, Motion.PADLOCK_BOUNCE_UNITS, Motion.PADLOCK_BOUNCE_MILLIS)
        } else {
            0f
        }
    drawPadlock(
        Offset(DinnerRush.padlock.x, PADLOCK_Y + bounce),
        PADLOCK_SIZE * (pop ?: 1f),
        open = locked == null,
        fill = fill,
    )
    walking?.let { event ->
        val x = lerp(DinnerRush.THREAD_FROM_X, DinnerRush.THREAD_TO_X, 1f - event.left(now))
        translate(x, THREAD_Y) {
            scale(0.6f, Offset.Zero) {
                drawOval(Palette.Ink, Offset(-44f, 60f), Size(88f, 20f), alpha = 0.2f)
                inkRect(-40f, -40f, 80f, 100f, Palette.PaxBlue, 7f, radius = 34f)
                inkOval(-12f, -6f, 7f, 10f, Palette.Ink)
                inkOval(12f, -6f, 7f, 10f, Palette.Ink)
                inkLine(threadSmile, 5f)
                inkLine(threadReach, 8f)
            }
        }
    }
}
