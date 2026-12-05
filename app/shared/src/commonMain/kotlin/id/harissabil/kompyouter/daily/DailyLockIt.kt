package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.os.LockIt
import id.harissabil.kompyouter.core.microgames.os.LockItRound
import id.harissabil.kompyouter.core.microgames.os.Side
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawPadlock
import id.harissabil.kompyouter.microgames.drawPointingHand
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.svgPath

private const val LANE_X = 220f
private const val BOX_Y = 418f
private const val TOP_STOP = 300f
private const val BOTTOM_STOP = 600f
private const val WALK = 170f
private val padlockCenter = Offset(366f, 431f)
private const val PADLOCK_SIZE = 0.5f
private val padlockTouch = Rect(290f, 330f, 440f, 540f)
private val topSmile = svgPath("M-9 22 Q0 29 9 22")
private val bottomSmile = svgPath("M-9 10 Q0 17 9 10")

private fun LockItRound.threadY(side: Side): Float {
    val left = (arrives(side) - elapsedMillis).coerceAtLeast(0).toFloat() / walkMillis * WALK
    return when (side) {
        Side.Left -> TOP_STOP - left
        Side.Right -> BOTTOM_STOP + left
    }
}

fun DrawScope.drawDailyLockIt(
    round: LockItRound,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.DinerMint, screen.topLeft, screen.size)
    drawDots(screen, 26f, 3f, Palette.DinerMintDot, Offset.Zero)
    inkRect(130f, 470f, 180f, 70f, Palette.Counter, 8f, radius = 12f)
    inkRect(130f, 470f, 180f, 20f, Palette.SchedOrange, 8f)
    val outcome = LockIt.outcome(round)
    val scrambled = outcome == Outcome.Lost
    translate(LANE_X, BOX_Y) {
        inkRect(-70f, -56f, 140f, 112f, if (scrambled) Palette.TicketWorried else Palette.Case, 8f, radius = 16f)
        drawSticker(
            measurer,
            Labels.Art.DATA,
            Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(0f, -16f),
        )
        drawSticker(
            measurer,
            if (scrambled) Labels.Art.CASH_SCRAMBLED else Labels.Art.CASH,
            Sticker(type.terminal, 36f, if (scrambled) Palette.GlitchPink else Palette.Ink, outline = 0f, shadow = 0f),
            Offset(0f, 22f),
        )
    }
    val fill =
        when {
            outcome == Outcome.Won -> Palette.KompyLime
            outcome == Outcome.Lost -> Palette.GlitchPink
            round.windowOpen -> Palette.BitsyYellow
            else -> Palette.RailGrey
        }
    val waiting = round.windowOpen && outcome == null
    val bounce = if (waiting) bob(idleMillis, Motion.PADLOCK_BOUNCE_UNITS, Motion.PADLOCK_BOUNCE_MILLIS) else 0f
    drawPadlock(padlockCenter + Offset(0f, bounce), PADLOCK_SIZE, open = outcome != Outcome.Won, fill = fill)
    drawThread(Side.Left, round, Palette.PaxBlue, measurer, type)
    drawThread(Side.Right, round, Palette.SchedOrange, measurer, type)
    if (waiting) drawPointingHand(Offset(392f, 470f + bounce), -24f, 0.6f)
}

private fun DrawScope.drawThread(
    side: Side,
    round: LockItRound,
    color: Color,
    measurer: TextMeasurer,
    type: GameType,
) {
    val y = round.threadY(side)
    val trail = if (side == Side.Left) -1f else 1f
    if (round.elapsedMillis < round.arrives(side)) {
        listOf(60f to 80f, 100f to 116f).forEach { (near, far) ->
            drawLine(
                color.copy(alpha = 0.6f),
                Offset(LANE_X, y + trail * near),
                Offset(LANE_X, y + trail * far),
                strokeWidth = 8f,
                cap = StrokeCap.Round,
            )
        }
    }
    val eyeY = if (side == Side.Left) 2f else -10f
    translate(LANE_X, y) {
        drawOval(Palette.Ink, Offset(-38f, 49f), Size(76f, 18f), alpha = 0.2f)
        inkRect(-36f, -36f, 72f, 88f, color, 7f, radius = 30f)
        inkOval(-11f, eyeY, 6f, 9f, Palette.Ink)
        inkOval(11f, eyeY, 6f, 9f, Palette.Ink)
        inkLine(if (side == Side.Left) topSmile else bottomSmile, 5f)
        val label = Sticker(type.body, 22f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        val text = Labels.Art.thread(if (side == Side.Left) 1 else 2)
        drawSticker(measurer, text, label, Offset(-50f - measureSticker(measurer, text, label).width / 2, 4f))
    }
}

fun dailyLockItTap(at: Offset): Gesture? = if (padlockTouch.contains(at)) Gesture.Tap(LockIt.padlock) else null
