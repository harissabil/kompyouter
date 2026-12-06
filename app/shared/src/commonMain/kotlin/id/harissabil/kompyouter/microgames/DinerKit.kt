package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.core.microgames.os.Device
import id.harissabil.kompyouter.core.microgames.os.Dish
import id.harissabil.kompyouter.core.microgames.os.Kitchen
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

private const val FLOOR_TOP = 560f
private const val CHECK = 45f
private const val COUNTER_TOP = 330f
private const val IMPATIENT_HUNGER = 0.4f
private const val ANGRY_HUNGER = 0.75f
private const val WOBBLE_MILLIS = 320L
private val ringArcs = svgPath("M-70 -50 q-14 20 0 40 M-86 -64 q-22 34 0 68 M70 -50 q14 20 0 40 M86 -64 q22 34 0 68")
private val phoneHandset = svgPath("M-40 -18 Q-40 -40 0 -40 Q40 -40 40 -18 L26 -12 Q0 -24 -26 -12 Z")
private val keyRows = svgPath("M-34 -10 H34 M-34 4 H34 M-20 16 H20")
private val mouseSeam = svgPath("M0 -36 V-6 M-26 -6 H26")
private val closedShackle = svgPath("M-46 -45 V-105 a46 46 0 0 1 92 0 V-45")
private val openShackle = svgPath("M-46 -25 V-145 a46 46 0 0 1 92 0 V-109")
private val keyholeStem = svgPath("M-7 -7 H7 L4 27 H-4 Z")
private const val SHACKLE_TURN_DEGREES = -14f
private val steam = svgPath("M-26 -34 q10 -16 0 -30 M0 -38 q10 -16 0 -30 M26 -34 q10 -16 0 -30")
private val freeGlow = svgPath("M-40 -2 q40 -24 80 0")
private val calmMouth = svgPath("M-12 16 H12")
private val impatientBrows = svgPath("M-24 -24 l14 4 M24 -24 l-14 4")
private val impatientMouth = svgPath("M-12 20 Q0 12 12 20")
private val angryBrows = svgPath("M-26 -30 l18 10 M26 -30 l-18 10")
private val angrySteam = svgPath("M30 -46 q8 -10 0 -20 M40 -40 q10 -8 4 -20")
private val angryMouth = svgPath("M-14 22 Q0 8 14 22")

private const val STOOL_DROP = 63f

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

fun DrawScope.drawDinerCounterBand(screen: Rect) {
    inkRect(screen.left - 10f, COUNTER_TOP, screen.width + 20f, FLOOR_TOP - COUNTER_TOP, Palette.Counter, 8f)
    inkRect(screen.left - 10f, COUNTER_TOP, screen.width + 20f, 24f, Palette.SchedOrange, 8f)
}

fun DrawScope.drawKitchen(
    kitchen: Kitchen,
    now: Long,
    idle: Long,
) {
    val refusedAgo = kitchen.refusedAt?.let { now - it }
    val wobble =
        if (refusedAgo != null && refusedAgo in 0 until WOBBLE_MILLIS) {
            val left = 1f - refusedAgo.toFloat() / WOBBLE_MILLIS
            sin(refusedAgo.toFloat() / WOBBLE_MILLIS * 4f * PI.toFloat()) * 4f * left
        } else {
            0f
        }
    kitchen.layout.stoves.forEachIndexed { index, stove ->
        val center = Offset(stove.x, stove.y)
        rotate(wobble, center) { drawStove(center, kitchen.cookingOn(index, now)?.customer?.dish, idle) }
    }
    kitchen.layout.seats.forEach { seat ->
        inkRect(seat.x - 43f, seat.y + STOOL_DROP, 86f, 42f, Palette.Brick, 6f, radius = 10f)
    }
    val showDish = kitchen.hasBigDishes()
    kitchen.waiting.forEach { seated ->
        val seat = kitchen.layout.seats[seated.seat]
        drawCustomer(Offset(seat.x, seat.y), kitchen.hunger(seated, now), seated.customer.dish, showDish)
    }
}

private fun Kitchen.hasBigDishes(): Boolean =
    (arriving + waiting.map { it.customer } + served.map { it.customer }).any { it.dish == Dish.Big }

private fun DrawScope.drawStove(
    center: Offset,
    cooking: Dish?,
    idle: Long,
) {
    inkOval(center.x, center.y, 92f, 20f, Palette.Pot, 7f)
    if (cooking == null) {
        translate(center.x, center.y) {
            drawPath(
                freeGlow,
                Palette.KompyLime,
                style =
                    Stroke(
                        6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 10f)),
                    ),
            )
        }
        return
    }
    val panWidth = if (cooking == Dish.Big) 72f else 58f
    inkOval(center.x, center.y - 12f, panWidth, 13f, Palette.RailGrey, 6f)
    val rise = if (idle == 0L) 0f else (idle / 60 % 10).toFloat()
    translate(center.x, center.y - rise) { drawPath(steam, Palette.White, style = Stroke(6f, cap = StrokeCap.Round)) }
}

private fun DrawScope.drawCustomer(
    center: Offset,
    hunger: Float,
    dish: Dish,
    showDish: Boolean,
) {
    val angry = hunger >= ANGRY_HUNGER
    val impatient = hunger >= IMPATIENT_HUNGER
    translate(center.x, center.y) {
        drawCircle(Palette.White, 62f, Offset.Zero, alpha = 0.8f, style = Stroke(9f))
        drawArc(
            if (angry) Palette.GlitchPink else Palette.SchedOrange,
            -90f,
            360f * (1f - hunger),
            false,
            Offset(-62f, -62f),
            Size(124f, 124f),
            style = Stroke(9f, cap = StrokeCap.Round),
        )
        val face: Color =
            when {
                angry -> Palette.CustomerAngry
                impatient -> Palette.CustomerImpatient
                else -> Palette.CustomerMint
            }
        inkCircle(0f, 0f, 46f, face, 7f)
        inkOval(-14f, -4f, 6f, 9f, Palette.Ink)
        inkOval(14f, -4f, 6f, 9f, Palette.Ink)
        when {
            angry -> {
                inkLine(angryBrows, 6f)
                inkLine(angrySteam, 5f, Palette.GlitchPink)
                inkLine(angryMouth, 6f)
            }

            impatient -> {
                inkLine(impatientBrows, 5f)
                inkLine(impatientMouth, 6f)
            }

            else -> {
                inkLine(calmMouth, 6f)
            }
        }
        if (showDish) {
            val plate = if (dish == Dish.Big) 20f else 12f
            inkCircle(46f, 40f, plate, Palette.White, 5f)
            inkCircle(46f, 40f, plate * 0.5f, Palette.Case, 3f)
        }
    }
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
    size: Float,
    open: Boolean,
    fill: Color,
) {
    translate(center.x, center.y) {
        scale(size, Offset.Zero) {
            if (open) {
                rotate(SHACKLE_TURN_DEGREES, Offset(-46f, -65f)) { drawShackle(openShackle) }
            } else {
                drawShackle(closedShackle)
            }
            drawRoundRect(Palette.Ink, Offset(-80f, -57f), Size(160f, 130f), CornerRadius(26f))
            inkRect(-80f, -65f, 160f, 130f, fill, 9f, radius = 26f)
            drawCircle(Palette.Ink, 14f, Offset(0f, -13f))
            drawPath(keyholeStem, Palette.Ink)
            if (open) drawOval(Palette.Ink, Offset(29f, -70f), Size(34f, 14f))
        }
    }
}

private fun DrawScope.drawShackle(shackle: Path) {
    drawPath(shackle, Palette.Ink, style = Stroke(32f, cap = StrokeCap.Round))
    drawPath(shackle, Palette.Stud, style = Stroke(15f, cap = StrokeCap.Round))
}
