package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.microgames.memory.StackTower
import id.harissabil.kompyouter.core.microgames.memory.StackTowerRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke

private const val LIST_LEFT = 1000f
private const val LIST_WIDTH = 160f
private const val LIST_TOP = 400f
private const val LIST_ROW = 44f
private const val LIST_STEP = 52f
private const val STACK_X = 860f
private const val STACK_BOTTOM = 600f
private const val STACK_WIDTH = 150f
private const val STACK_HEIGHT = 36f
private const val STACK_STEP = 40f

fun DrawScope.drawStackTower(
    round: StackTowerRound,
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawChalkboard(screen)
    val order = Sticker(type.terminal, 28f, Palette.BitsyYellow, outline = 0f, shadow = 0f)
    round.calls.indices.forEach { callee ->
        val caller = round.calls[callee].caller ?: return@forEach
        val from = round.calls[caller].center
        val to = round.calls[callee].center
        drawChalkArrow(from, StackTower.CALL_HALF_WIDTH + 2f, to, StackTower.CALL_HALF_WIDTH + 2f, paired = false)
        val siblings = round.callees(caller)
        if (siblings.size > 1) {
            val rank = siblings.indexOf(callee)
            val below = to.y > from.y
            drawSticker(
                measurer,
                Labels.Memory.callOrder[rank],
                order,
                if (below) Offset(to.x - 154f, to.y - 40f) else Offset(to.x - 132f, to.y - 8f),
            )
        }
    }
    round.calls.forEachIndexed { index, call ->
        val returnedAt = round.returned.indexOf(index)
        val wrong = round.wrong == index
        val shake = if (wrong) crashShake(idle) else 0f
        val left = call.center.x - StackTower.CALL_HALF_WIDTH + shake
        val top = call.center.y - StackTower.CALL_HALF_HEIGHT - 3f
        val fill =
            when {
                wrong -> Palette.GlitchPink
                returnedAt >= 0 -> Palette.DotIdle
                else -> Palette.Case
            }
        inkRect(left, top, StackTower.CALL_HALF_WIDTH * 2, StackTower.CALL_HALF_HEIGHT * 2 + 6f, fill, 7f, radius = 14f)
        drawSticker(
            measurer,
            call.name,
            Sticker(type.terminal, 40f, Palette.Ink, 0f, 0f),
            Offset(call.center.x + shake, call.center.y),
            alpha = if (returnedAt >= 0) 0.5f else 1f,
        )
        if (returnedAt >= 0) {
            val badge =
                Offset(
                    call.center.x + StackTower.CALL_HALF_WIDTH - 6f,
                    call.center.y - StackTower.CALL_HALF_HEIGHT,
                )
            inkCircle(badge.x, badge.y, 22f, Palette.KompyLime, 5f)
            drawSticker(
                measurer,
                (returnedAt + 1).toString(),
                Sticker(type.display, 28f, Palette.Ink, 0f, 0f),
                badge + Offset(0f, 2f),
            )
        }
    }
    drawReturnOrder(round, measurer, type)
    drawStack(round, measurer, type)
}

private fun DrawScope.drawReturnOrder(
    round: StackTowerRound,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSticker(
        measurer,
        Labels.Memory.RETURN_ORDER,
        Sticker(type.body, 24f, Palette.White, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(LIST_LEFT + LIST_WIDTH / 2f, LIST_TOP - 26f),
    )
    round.calls.indices.forEach { row ->
        val top = LIST_TOP + row * LIST_STEP
        val center = Offset(LIST_LEFT + LIST_WIDTH / 2f, top + LIST_ROW / 2f + 2f)
        val returned = round.returned.getOrNull(row)
        if (returned == null) {
            drawRoundRect(
                Palette.White,
                Offset(LIST_LEFT, top),
                Size(LIST_WIDTH, LIST_ROW),
                CornerRadius(8f),
                style = inkStroke(4f, floatArrayOf(10f, 8f)),
            )
            drawSticker(measurer, (row + 1).toString(), Sticker(type.terminal, 30f, Palette.RailGrey, 0f, 0f), center)
        } else {
            drawRoundRect(Palette.CacheHit, Offset(LIST_LEFT, top), Size(LIST_WIDTH, LIST_ROW), CornerRadius(8f))
            drawRoundRect(
                Palette.White,
                Offset(LIST_LEFT, top),
                Size(LIST_WIDTH, LIST_ROW),
                CornerRadius(8f),
                style = inkStroke(4f),
            )
            drawSticker(measurer, round.calls[returned].name, Sticker(type.terminal, 30f, Palette.Ink, 0f, 0f), center)
        }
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
            Sticker(type.terminal, 26f, Palette.Ink, 0f, 0f),
            Offset(STACK_X, top + STACK_HEIGHT / 2f),
        )
    }
}
