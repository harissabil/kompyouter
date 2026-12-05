package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.microgames.memory.StackTower
import id.harissabil.kompyouter.core.microgames.memory.StackTowerRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.crashShake
import id.harissabil.kompyouter.microgames.drawChalkboard
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private const val HALF_WIDTH = 92f
private const val HALF_HEIGHT = 32f
private const val TOUCH_MARGIN = 12f
private const val SLOT_TOP = 660f
private const val SLOT_LEFT = 24f
private const val SLOT_WIDTH = 92f
private const val SLOT_STEP = 100f
private const val SLOT_HEIGHT = 46f
private const val STACK_X = 330f
private const val STACK_BOTTOM = 600f
private const val STACK_WIDTH = 150f
private const val STACK_HEIGHT = 34f
private const val STACK_STEP = 38f
private const val HEAD = 16f
private const val HEAD_ANGLE = 0.5f

private fun seat(center: Offset): Offset =
    when {
        center.x < 300f -> Offset(220f, 230f)
        center.y > 300f -> Offset(320f, 380f)
        center.x < 600f -> Offset(120f, 380f)
        else -> Offset(120f, 530f)
    }

fun DrawScope.drawDailyStackTower(
    round: StackTowerRound,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    val seats = round.calls.map { seat(Offset(it.center.x, it.center.y)) }
    val order = Sticker(type.terminal, 26f, Palette.BitsyYellow, outline = 0f, shadow = 0f)
    round.calls.indices.forEach { callee ->
        val caller = round.calls[callee].caller ?: return@forEach
        drawArrow(seats[caller] + Offset(0f, HALF_HEIGHT + 4f), seats[callee] - Offset(0f, HALF_HEIGHT + 10f))
        val siblings = round.callees(caller)
        if (siblings.size > 1) {
            drawSticker(
                measurer,
                Labels.Memory.callOrder[siblings.indexOf(callee)],
                order,
                seats[callee] + Offset(-70f, -56f),
            )
        }
    }
    round.calls.forEachIndexed { index, call ->
        val returnedAt = round.returned.indexOf(index)
        val wrong = round.wrong == index
        val center = seats[index] + Offset(if (wrong) crashShake(idleMillis) else 0f, 0f)
        val fill =
            when {
                wrong -> Palette.GlitchPink
                returnedAt >= 0 -> Palette.DotIdle
                else -> Palette.Case
            }
        inkRect(
            center.x - HALF_WIDTH,
            center.y - HALF_HEIGHT - 3f,
            HALF_WIDTH * 2,
            HALF_HEIGHT * 2 + 6f,
            fill,
            7f,
            radius = 14f,
        )
        drawSticker(
            measurer,
            call.name,
            Sticker(type.terminal, 36f, Palette.Ink, 0f, 0f),
            center,
            alpha = if (returnedAt >= 0) 0.5f else 1f,
        )
        if (returnedAt >= 0) {
            val badge = center + Offset(HALF_WIDTH - 6f, -HALF_HEIGHT)
            inkCircle(badge.x, badge.y, 20f, Palette.KompyLime, 5f)
            drawSticker(
                measurer,
                (returnedAt + 1).toString(),
                Sticker(type.display, 26f, Palette.Ink, 0f, 0f),
                badge + Offset(0f, 2f),
            )
        }
    }
    drawStack(round, measurer, type)
    drawReturnOrder(round, measurer, type)
}

private fun DrawScope.drawArrow(
    start: Offset,
    end: Offset,
) {
    drawLine(Palette.White, start, end, strokeWidth = 5f, cap = StrokeCap.Round)
    val angle = atan2(end.y - start.y, end.x - start.x)
    listOf(angle - HEAD_ANGLE, angle + HEAD_ANGLE).forEach {
        drawLine(
            Palette.White,
            end,
            end - Offset(HEAD * cos(it), HEAD * sin(it)),
            strokeWidth = 5f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawStack(
    round: StackTowerRound,
    measurer: TextMeasurer,
    type: GameType,
) {
    round.stack.forEachIndexed { level, call ->
        val top = STACK_BOTTOM - (level + 1) * STACK_STEP
        inkRect(STACK_X - STACK_WIDTH / 2f, top, STACK_WIDTH, STACK_HEIGHT, Palette.Case, 5f, radius = 8f)
        drawSticker(
            measurer,
            round.calls[call].name,
            Sticker(type.terminal, 24f, Palette.Ink, 0f, 0f),
            Offset(
                STACK_X,
                top + STACK_HEIGHT / 2f,
            ),
        )
    }
}

private fun DrawScope.drawReturnOrder(
    round: StackTowerRound,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSticker(
        measurer,
        Labels.Memory.RETURN_ORDER,
        Sticker(type.body, 22f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(PortraitStage.width / 2f, SLOT_TOP - 24f),
    )
    round.calls.indices.forEach { slot ->
        val left = SLOT_LEFT + slot * SLOT_STEP
        val center = Offset(left + SLOT_WIDTH / 2f, SLOT_TOP + SLOT_HEIGHT / 2f + 2f)
        val returned = round.returned.getOrNull(slot)
        if (returned !=
            null
        ) {
            drawRoundRect(Palette.CacheHit, Offset(left, SLOT_TOP), Size(SLOT_WIDTH, SLOT_HEIGHT), CornerRadius(8f))
        }
        drawRoundRect(
            Palette.White,
            Offset(left, SLOT_TOP),
            Size(SLOT_WIDTH, SLOT_HEIGHT),
            CornerRadius(8f),
            style = if (returned == null) inkStroke(4f, floatArrayOf(10f, 8f)) else inkStroke(4f),
        )
        val text = returned?.let { round.calls[it].name } ?: (slot + 1).toString()
        val color = if (returned == null) Palette.RailGrey else Palette.Ink
        drawSticker(measurer, text, Sticker(type.terminal, 26f, color, 0f, 0f), center)
    }
}

fun dailyStackTowerTap(
    round: StackTowerRound,
    at: Offset,
): Gesture? =
    round.calls
        .firstOrNull { call ->
            val seat = seat(Offset(call.center.x, call.center.y))
            abs(seat.x - at.x) < HALF_WIDTH + TOUCH_MARGIN && abs(seat.y - at.y) < HALF_HEIGHT + TOUCH_MARGIN
        }?.let { Gesture.Tap(it.center) }
