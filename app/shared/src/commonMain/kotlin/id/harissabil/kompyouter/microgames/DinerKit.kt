package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.microgames.os.Device
import id.harissabil.kompyouter.core.microgames.os.Kitchen
import id.harissabil.kompyouter.core.microgames.os.Order
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.abs
import kotlin.math.floor

private const val FLOOR_TOP = 560f
private const val CHECK = 45f
private val ticketLines = svgPath("M-20 -14 H20 M-20 2 H14")
private val flames = svgPath("M-40 -8 Q-30 -28 -20 -8 M-10 -10 Q0 -34 10 -10 M20 -8 Q30 -28 40 -8")
private val ringArcs = svgPath("M-70 -50 q-14 20 0 40 M-86 -64 q-22 34 0 68 M70 -50 q14 20 0 40 M86 -64 q22 34 0 68")
private val phoneHandset = svgPath("M-40 -18 Q-40 -40 0 -40 Q40 -40 40 -18 L26 -12 Q0 -24 -26 -12 Z")
private val keyRows = svgPath("M-34 -10 H34 M-34 4 H34 M-20 16 H20")
private val mouseSeam = svgPath("M0 -36 V-6 M-26 -6 H26")
private val shackle = svgPath("M-30 0 V-22 a30 30 0 0 1 60 0 V0")
private val foodColors = listOf(Palette.PaxBlue, Palette.BitsyYellow, Palette.KompyLime, Palette.GaryPurple)

fun DrawScope.drawDinerBackdrop(screen: Rect) {
    drawRect(Palette.DinerMint, screen.topLeft, screen.size)
    drawDots(screen, 26f, 3f, Palette.DinerMintDot, Offset.Zero)
    drawRect(Palette.White, Offset(screen.left, FLOOR_TOP), Size(screen.width, screen.bottom - FLOOR_TOP))
    val firstColumn = floor(screen.left / CHECK).toInt()
    var row = 0
    var y = FLOOR_TOP
    while (y < screen.bottom) {
        var column = firstColumn
        while (column * CHECK < screen.right) {
            if ((column + row) % 2 == 0) drawRect(Palette.Ink, Offset(column * CHECK, y), Size(CHECK, CHECK))
            column += 1
        }
        y += CHECK
        row += 1
    }
}

fun DrawScope.drawCounter(bounds: Rect) {
    inkRect(bounds.left, bounds.top, bounds.width, bounds.height, Palette.Counter, 8f, radius = 14f)
    inkRect(bounds.left, bounds.top, bounds.width, 24f, Palette.SchedOrange, 8f, radius = 12f)
}

fun foodColor(order: Order): Color = foodColors[order.ticket.id % foodColors.size]

fun DrawScope.drawTicket(
    center: Offset,
    tilt: Float,
    hunger: Float,
    dots: Int,
    scale: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    val fill =
        when {
            hunger >= ALERT_HUNGER -> Palette.GlitchPink
            hunger >= WORRY_HUNGER -> Palette.TicketWorried
            else -> Palette.White
        }
    translate(center.x, center.y) {
        rotate(tilt, Offset.Zero) {
            drawRect(Palette.Ink, Offset(-9f * scale, -50f * scale), Size(18f * scale, 14f * scale))
            inkRect(-36f * scale, -40f * scale, 72f * scale, 92f * scale, fill, 6f, radius = 8f * scale)
            inkLine(ticketLines, 5f)
            if (hunger >= ALERT_HUNGER) {
                drawSticker(
                    measurer,
                    Labels.Art.ALERT,
                    Sticker(type.display, 40f * scale, Palette.White, outline = 6f, shadow = 0f),
                    Offset(0f, 26f * scale),
                )
            } else {
                repeat(dots) { dot ->
                    drawCircle(Palette.Ink, 6f * scale, Offset((dot - (dots - 1) / 2f) * 18f * scale, 30f * scale))
                }
            }
        }
    }
}

fun DrawScope.drawStove(
    center: Offset,
    cooking: Order.Cooking?,
    wide: Boolean,
    idle: Long,
) {
    val radius = if (wide) 110f else 100f
    inkOval(center.x, center.y + 10f, radius, 22f, Palette.Stove, 7f)
    if (cooking == null) {
        val flicker = if (idle > 0 && (idle / 140) % 2 == 0L) 2f else 0f
        translate(center.x, center.y + 2f - flicker) {
            drawPath(flames, Palette.SchedOrange, style = Stroke(7f, cap = StrokeCap.Round))
        }
    } else {
        inkOval(center.x, center.y - 16f, radius * 0.76f, 22f, Palette.Pot, 7f)
        inkRect(center.x - 32f, center.y - 66f, 64f, 46f, foodColor(cooking), 5f, radius = 5f)
    }
}

fun DrawScope.drawKitchenTickets(
    kitchen: Kitchen,
    now: Long,
    held: Pair<Int, Offset>?,
    ticketScale: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    kitchen.waiting(now).forEachIndexed { index, waiting ->
        if (held?.first == index) return@forEachIndexed
        val slot = kitchen.layout.slot(index)
        val tilt = ((waiting.ticket.id * 37) % 7 - 3).toFloat()
        drawTicket(
            Offset(slot.x, slot.y),
            tilt,
            kitchen.hunger(waiting, now),
            waiting.ticket.dots,
            ticketScale,
            measurer,
            type,
        )
    }
    held?.let { (index, at) ->
        kitchen.waiting(now).getOrNull(index)?.let { waiting ->
            drawTicket(at, -8f, kitchen.hunger(waiting, now), waiting.ticket.dots, ticketScale * 1.08f, measurer, type)
        }
    }
}

fun DrawScope.drawServeHint(
    kitchen: Kitchen,
    now: Long,
    ticketScale: Float,
) {
    val free =
        kitchen.layout.stoveXs.indices
            .firstOrNull { kitchen.cookingOn(it, now) == null } ?: return
    if (kitchen.waiting(now).isEmpty()) return
    val slot = kitchen.layout.slot(0)
    val from = Offset(slot.x, slot.y + 60f * ticketScale)
    val to = Offset(kitchen.layout.stoveXs[free], kitchen.layout.stoveY - 34f)
    val bend = Offset((from.x + to.x) / 2f, from.y + (to.y - from.y) * 0.2f)
    val hint =
        Path().apply {
            moveTo(from.x, from.y)
            quadraticTo(bend.x, bend.y, to.x, to.y)
        }
    drawPath(
        hint,
        Palette.Ink,
        style = Stroke(6f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 16f))),
    )
}

fun heldTicket(
    kitchen: Kitchen,
    now: Long,
    drag: Drag?,
): Pair<Int, Offset>? {
    if (drag == null) return null
    val index =
        kitchen.waiting(now).indices.firstOrNull { index ->
            val slot = kitchen.layout.slot(index)
            abs(slot.x - drag.from.x) < Kitchen.TICKET_HALF_WIDTH + 14f &&
                abs(slot.y - drag.from.y) < Kitchen.TICKET_HALF_HEIGHT + 14f
        } ?: return null
    val slot = kitchen.layout.slot(index)
    return index to Offset(slot.x, slot.y) + (drag.at - drag.from)
}

fun DrawScope.drawDevice(
    device: Device,
    center: Offset,
    ringLeft: Float?,
    idle: Long,
) {
    val shake = if (ringLeft != null && idle > 0) ((idle / 40) % 3 - 1) * 3f else 0f
    translate(center.x + shake, center.y) {
        if (ringLeft != null) {
            drawPath(ringArcs, Palette.GlitchPink, style = Stroke(6f, cap = StrokeCap.Round))
            drawCircle(Palette.White, 60f, Offset.Zero, alpha = 0.8f, style = Stroke(10f))
            drawArc(
                Palette.GlitchPink,
                -90f,
                360f * ringLeft,
                false,
                Offset(-60f, -60f),
                Size(120f, 120f),
                style = Stroke(10f, cap = StrokeCap.Round),
            )
        }
        when (device) {
            Device.Phone -> {
                inkRect(-34f, -20f, 68f, 44f, Palette.SchedOrange, 6f, radius = 10f)
                inkPath(phoneHandset, Palette.SchedOrange, 6f)
                drawCircle(Palette.Ink, 10f, Offset(0f, 2f))
            }

            Device.Keyboard -> {
                inkRect(-48f, -26f, 96f, 52f, Palette.Case, 6f, radius = 8f)
                inkLine(keyRows, 5f, dashes = floatArrayOf(8f, 6f))
            }

            Device.Mouse -> {
                inkRect(-26f, -36f, 52f, 74f, Palette.Case, 6f, radius = 26f)
                drawPath(mouseSeam, Palette.Ink, style = Stroke(5f))
            }
        }
    }
}

fun DrawScope.drawPadlock(
    center: Offset,
    closed: Boolean,
    fill: Color,
) {
    translate(center.x, center.y) {
        translate(if (closed) 0f else 14f, if (closed) 0f else -18f) {
            drawPath(shackle, Palette.Ink, style = Stroke(12f))
            drawPath(shackle, Palette.RailGrey, style = Stroke(5f))
        }
        inkRect(-46f, -4f, 92f, 70f, fill, 8f, radius = 12f)
        drawCircle(Palette.Ink, 9f, Offset(0f, 26f))
        drawRect(Palette.Ink, Offset(-4f, 28f), Size(8f, 20f))
    }
}

fun DrawScope.drawDinerLabel(
    text: String,
    center: Offset,
    color: Color,
    size: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSticker(
        measurer,
        text,
        Sticker(type.body, size, color, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        center,
    )
}

fun DrawScope.drawCountdownRing(
    center: Offset,
    left: Float,
) {
    drawCircle(Palette.White, 70f, center, alpha = 0.8f, style = Stroke(10f))
    drawArc(
        Palette.GlitchPink,
        -90f,
        360f * left,
        false,
        center - Offset(70f, 70f),
        Size(140f, 140f),
        style = Stroke(10f, cap = StrokeCap.Round),
    )
}

const val WORRY_HUNGER = 0.5f
const val ALERT_HUNGER = 0.75f
