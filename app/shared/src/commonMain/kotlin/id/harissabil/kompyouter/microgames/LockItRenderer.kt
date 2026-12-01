package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.os.LockIt
import id.harissabil.kompyouter.core.microgames.os.LockItRound
import id.harissabil.kompyouter.core.microgames.os.Side
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

private const val THREAD_Y = 370f
private val smile = svgPath("M-10 18 Q0 26 10 18")
private val reachLeft = svgPath("M30 10 L70 -4")
private val reachRight = svgPath("M-30 10 L-70 -4")

fun DrawScope.drawLockIt(
    round: LockItRound,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawDinerBackdrop(screen)
    drawCounter(Rect(420f, 430f, 860f, 560f))
    val outcome = LockIt.outcome(round)
    val scrambled = outcome == Outcome.Lost
    translate(LockIt.BOX_X, 360f) {
        inkRect(-80f, -60f, 160f, 130f, if (scrambled) Palette.TicketWorried else Palette.Case, 8f, radius = 16f)
        drawSticker(
            measurer,
            Labels.Art.DATA,
            Sticker(type.display, 34f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(0f, -16f),
        )
        drawSticker(
            measurer,
            if (scrambled) Labels.Art.CASH_SCRAMBLED else Labels.Art.CASH,
            Sticker(type.terminal, 40f, if (scrambled) Palette.GlitchPink else Palette.Ink, outline = 0f, shadow = 0f),
            Offset(0f, 28f),
        )
    }
    val padlock = Offset(LockIt.padlock.x, LockIt.padlock.y)
    if (round.windowOpen) drawCountdownRing(padlock + Offset(0f, 4f), round.windowLeft())
    val fill =
        when {
            outcome == Outcome.Won -> Palette.KompyLime
            outcome == Outcome.Lost -> Palette.GlitchPink
            round.windowOpen -> Palette.BitsyYellow
            else -> Palette.RailGrey
        }
    drawPadlock(Offset(LockIt.BOX_X, 230f), closed = round.lockedAt != null, fill = fill)
    drawThread(Side.Left, round, Palette.PaxBlue, measurer, type)
    drawThread(Side.Right, round, Palette.SchedOrange, measurer, type)
}

private fun DrawScope.drawThread(
    side: Side,
    round: LockItRound,
    color: Color,
    measurer: TextMeasurer,
    type: GameType,
) {
    val x = round.threadX(side)
    val walking = round.elapsedMillis < round.arrives(side)
    val trail = if (side == Side.Left) -1f else 1f
    if (walking) {
        drawLine(
            color.copy(alpha = 0.6f),
            Offset(x + trail * 50f, 330f),
            Offset(x + trail * 100f, 330f),
            strokeWidth = 8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color.copy(alpha = 0.6f),
            Offset(x + trail * 120f, 330f),
            Offset(x + trail * 130f, 330f),
            strokeWidth = 8f,
            cap = StrokeCap.Round,
        )
    }
    translate(x, THREAD_Y) {
        drawOval(Palette.Ink, Offset(-44f, 60f), Size(88f, 20f), alpha = 0.2f)
        inkRect(-40f, -40f, 80f, 100f, color, 7f, radius = 34f)
        inkOval(-12f, -6f, 7f, 10f, Palette.Ink)
        inkOval(12f, -6f, 7f, 10f, Palette.Ink)
        inkLine(smile, 5f)
        inkLine(if (side == Side.Left) reachLeft else reachRight, 8f)
        drawSticker(
            measurer,
            Labels.Art.thread(if (side == Side.Left) 1 else 2),
            Sticker(type.body, 24f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            Offset(0f, -66f),
        )
    }
}
