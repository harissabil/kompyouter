package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.art.drawKompyFront
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.floor

private data class Building(
    val bounds: Rect,
    val litRows: Set<Int>,
)

private val skyline =
    listOf(
        Building(Rect(-260f, 350f, -80f, 560f), setOf(2)),
        Building(Rect(-40f, 260f, 190f, 560f), setOf(2, 3)),
        Building(Rect(240f, 380f, 410f, 560f), setOf(2)),
        Building(Rect(760f, 300f, 1020f, 560f), setOf(2, 3)),
        Building(Rect(1060f, 230f, 1250f, 560f), setOf(2, 3)),
        Building(Rect(1290f, 330f, 1510f, 560f), setOf(2, 3)),
    )
private val cityStars =
    listOf(
        Offset(90f, 70f),
        Offset(330f, 160f),
        Offset(610f, 50f),
        Offset(900f, 120f),
        Offset(1190f, 90f),
        Offset(1240f, 260f),
    )
private val groundTraces =
    listOf(
        svgPath("M-400 640 H200 L250 600 H700"),
        svgPath("M560 700 H900 L950 650 H1680"),
        svgPath("M-400 690 H120 L160 720"),
    )
private val lampPost = svgPath("M0 160 V20 Q0 0 30 0")
private val sneakBody =
    svgPath("M40 270 L30 150 L60 166 L72 96 L102 128 L130 70 L152 120 L192 90 L198 160 L232 140 L222 270 Z")
private val sneakEyes = svgPath("M88 170 Q100 162 112 172 M156 172 Q168 162 180 170")
private val sneakMouth = svgPath("M108 214 Q134 200 160 214")
private val grabArm = svgPath("M226 170 Q262 150 270 110")
private val otherArm = svgPath("M36 180 Q6 186 -6 216")
private val grabBrows = svgPath("M78 128 L112 142 M190 128 L156 142")
private val grabEyes = svgPath("M86 150 L110 148 L106 164 Z M182 150 L158 148 L162 164 Z")
private val grabMouth = svgPath("M78 186 Q134 236 190 186 Z")
private val grabTeeth = svgPath("M90 192 L102 206 L114 194 L126 210 L138 194 L150 210 L162 194 L174 206 L184 194")
private val stolenCursor = svgPath("M0 0 L0 220 L54 172 L92 254 L136 234 L98 154 L170 154 Z")
private val stolenWink = svgPath("M58 80 q8 12 16 0")
private val scrapMound = svgPath("M-260 0 Q-200 -150 -40 -170 Q120 -180 240 0 Z")
private val ribbonCable = svgPath("M-200 -60 C-120 -140 -40 -40 40 -120 S160 -60 200 -90")
private val spring = svgPath("M70 -150 q20 -10 0 -20 q-20 -10 0 -20 q20 -10 0 -20 q-20 -10 0 -20")
private val halfMouse = svgPath("M-150 -110 Q-150 -170 -100 -170 Q-60 -170 -60 -110 Z")
private val mouseSeam = svgPath("M-105 -170 V-140")
private val sparks = svgPath("M520 260 l-40 -40 M640 220 V170 M760 260 l40 -40 M500 360 h-50 M780 360 h50")
private val glitchMarks = svgPath("M20 -6 l12 -14 l8 10 M150 130 l12 12 l10 -8")
private val mapTiles =
    listOf(
        District.SiliconStreet to Offset(410f, 140f),
        District.OsDiner to Offset(670f, 100f),
        District.NetworkDocks to Offset(950f, 160f),
        District.MemoryLane to Offset(530f, 360f),
        District.CodeLibrary to Offset(830f, 380f),
    )

internal fun DrawScope.drawCity(
    screen: Rect,
    lightsOn: Boolean,
) {
    drawRect(Palette.CityNight, screen.topLeft, screen.size)
    cityStars.forEach { drawCircle(Palette.Cream, 3f, it) }
    drawRect(Palette.Board, Offset(screen.left, 560f), Size(screen.width, screen.bottom - 560f))
    groundTraces.forEach {
        drawPath(it, Palette.BoardTrace, style = Stroke(16f, cap = StrokeCap.Round))
        drawPath(it, Palette.Copper, style = Stroke(6f, cap = StrokeCap.Round))
    }
    skyline.forEach { drawBuilding(it, lightsOn) }
    listOf(436f, 526f).forEach { left ->
        inkRect(left, 430f, 68f, 130f, Palette.CrashBlue, 7f, radius = 10f)
        inkOval(left + 34f, 430f, 34f, 12f, Palette.WallCap, Ink.REGULAR)
    }
    translate(660f, 560f) {
        inkRect(-34f, -330f, 68f, 330f, Palette.Tower, 7f)
        inkRect(-60f, -420f, 120f, 100f, Palette.Case, Ink.BOLD, radius = 14f)
        drawRoundRect(Palette.ClockFace, Offset(-46f, -404f), Size(92f, 66f), CornerRadius(8f))
    }
    listOf(120f, 1000f).forEach { x ->
        translate(x, 400f) { drawPath(lampPost, Palette.LampPost, style = Stroke(10f, cap = StrokeCap.Round)) }
        inkCircle(x + 36f, 406f, 14f, if (lightsOn) Palette.BitsyYellow else Palette.LampOff, 5f)
    }
}

internal fun DrawScope.drawClock(
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSticker(
        measurer,
        Labels.Art.CLOCK,
        Sticker(type.terminal, 44f, Palette.KompyLime, outline = 0f, shadow = 0f),
        Offset(660f, 189f),
    )
}

private fun DrawScope.drawBuilding(
    building: Building,
    lightsOn: Boolean,
) {
    val box = building.bounds
    inkRect(box.left, box.top, box.width, box.height, Palette.Building, 7f, radius = 10f)
    val studs = floor((box.width - 28f) / 28f).toInt() + 1
    repeat(studs) { inkRect(box.left + 14f + it * 28f, box.top - 12f, 10f, 14f, Palette.Stud, 3f) }
    val columns = floor((box.width - 46f) / 50f).toInt() + 1
    val rows = floor((box.height - 56f) / 56f).toInt() + 1
    repeat(rows) { row ->
        val lit = lightsOn && row in building.litRows
        repeat(columns) { column ->
            inkRect(
                box.left + 24f + column * 50f,
                box.top + 30f + row * 56f,
                22f,
                26f,
                if (lit) Palette.BitsyYellow else Palette.WindowDark,
                3f,
                radius = 4f,
            )
        }
    }
}

internal fun DrawScope.drawCityAsleep(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawCity(screen, lightsOn = true)
    drawClock(measurer, type)
    val sneak = if (idle == 0L) 0f else ((idle / 40) % 120 - 60) * 0.3f
    translate(515f + sneak, 560f) {
        scale(0.28f, Offset.Zero) {
            translate(-130f, -270f) {
                inkPath(sneakBody, Palette.GlitchPink, Ink.HEAVY)
                inkRect(80f, 40f, 22f, 22f, Palette.GlitchPink, 5f)
                inkRect(150f, 20f, 18f, 18f, Palette.GlitchCyan, 5f)
                inkRect(196f, 56f, 14f, 14f, Palette.GlitchPink, 5f)
                inkRect(40f, 70f, 14f, 14f, Palette.GlitchCyan, 5f)
                inkLine(sneakEyes, 7f)
                inkLine(sneakMouth, 7f)
            }
        }
    }
}

internal fun DrawScope.drawKompyAsleep(
    screen: Rect,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.CityNight, screen.topLeft, screen.size)
    drawRect(Palette.Board, Offset(screen.left, 600f), Size(screen.width, screen.bottom - 600f))
    posed(Offset(420f, 720f), 0f, 2.381f, 2.381f, Offset(152f, 282f)) { drawKompyFront(KompyFace.Asleep) }
    drawStickerFrom(
        measurer,
        Labels.Art.SLEEP,
        Sticker(type.display, 70f, Palette.Cream.copy(alpha = 0.7f), outline = 0f, shadow = 0f),
        Offset(
            760f,
            140f + bounce,
        ),
    )
    drawStickerFrom(
        measurer,
        Labels.Art.SLEEP,
        Sticker(type.display, 50f, Palette.Cream.copy(alpha = 0.5f), outline = 0f, shadow = 0f),
        Offset(
            820f,
            98f - bounce,
        ),
    )
}

internal fun DrawScope.drawYoink(
    screen: Rect,
    idle: Long,
    bounce: Float,
) {
    drawBurst(screen, Offset(640f, 420f), Palette.BitsyYellow, Palette.YoinkRay)
    posed(Offset(260f, 640f + bounce), -10f, 1.033f, 1.033f, Offset(150f, 282f)) { drawKompyFront(KompyFace.Shocked) }
    val jitter = if (idle == 0L) Offset.Zero else Offset(((idle / 160) % 3 - 1).toFloat(), 0f)
    posed(Offset(820f, 720f), 0f, 1.630f, 1.630f, Offset(151.1f, 304f)) {
        drawGlitchStanding(jitter)
        inkLine(grabArm, Ink.HEAVY)
        translate(250f, 30f) {
            rotate(18f, Offset.Zero) {
                scale(0.36f, Offset.Zero) {
                    inkPath(stolenCursor, Palette.White, 20f)
                    inkOval(32f, 96f, 14f, 20f, Palette.Ink)
                    inkLine(stolenWink, Ink.HEAVY)
                }
            }
        }
        inkLine(otherArm, Ink.HEAVY)
        inkLine(grabBrows, 9f)
        inkPath(grabEyes, Palette.Cream, Ink.REGULAR)
        inkPath(grabMouth, Palette.Ink, 7f)
        inkPath(grabTeeth, Palette.Cream, Ink.THIN)
    }
}

internal fun DrawScope.drawKompyCrash(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawCity(screen, lightsOn = false)
    drawClock(measurer, type)
    drawRect(Palette.ClockFace, screen.topLeft, screen.size, alpha = 0.45f)
    val puff = if (idle == 0L) 0f else ((idle / 30) % 40).toFloat()
    posed(Offset(440f, 720f), 0f, 2f, 2f, Offset(152f, 282f)) {
        translate(0f, -puff * 0.3f) {
            inkCircle(120f, 6f, 18f, Palette.Smoke, Ink.REGULAR)
            inkCircle(146f, -6f, 22f, Palette.Smoke, Ink.REGULAR)
            inkCircle(174f, 8f, 16f, Palette.Smoke, Ink.REGULAR)
        }
        drawKompyFront(KompyFace.Crashed)
    }
}

internal fun DrawScope.drawSafeMode(
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.SafeNight, screen.topLeft, screen.size)
    var y = floor(screen.top / 8f) * 8f
    while (y < screen.bottom) {
        drawLine(Palette.SafeScanline, Offset(screen.left, y), Offset(screen.right, y), strokeWidth = 3f)
        y += 8f
    }
    posed(Offset(420f, 720f), 0f, 2.381f, 2.381f, Offset(152f, 282f)) {
        drawKompyFront(KompyFace.SafeMode)
        val label = Sticker(type.terminal, 15f, Palette.KompyLime, outline = 0f, shadow = 0f)
        val width = measureSticker(measurer, Labels.Art.SAFE_MODE, label).width
        listOf(Offset(62f, 59f), Offset(218f - width, 59f), Offset(62f, 177f), Offset(218f - width, 177f)).forEach {
            drawStickerFrom(measurer, Labels.Art.SAFE_MODE, label, it)
        }
    }
}

private fun DrawScope.drawWorkshop(
    screen: Rect,
    shelf: Boolean,
) {
    drawRect(Palette.Workshop, screen.topLeft, screen.size)
    var y = 40f - floor((40f - screen.top) / 80f) * 80f
    while (y < 540f) {
        drawLine(Palette.WorkshopLine, Offset(screen.left, y), Offset(screen.right, y), strokeWidth = 4f)
        y += 80f
    }
    inkRect(screen.left - 10f, 540f, screen.width + 20f, screen.bottom - 530f, Palette.Pier, 7f)
    drawLine(Palette.Bench, Offset(screen.left, 560f), Offset(screen.right, 560f), strokeWidth = 6f)
    if (shelf) inkRect(screen.left - 10f, 430f, screen.width + 20f, 40f, Palette.Bench, 7f)
}

internal fun DrawScope.drawPartsPile(
    screen: Rect,
    bounce: Float,
) {
    drawWorkshop(screen, shelf = false)
    posed(Offset(380f, 560f), 0f, 1.255f, 1.255f, Offset(150f, 282f)) { drawKompyFront(KompyFace.Shocked) }
    translate(860f, 560f) {
        inkPath(scrapMound, Palette.Scrap, 7f)
        drawPath(ribbonCable, Palette.Stud, style = Stroke(16f, cap = StrokeCap.Round))
        drawPath(
            ribbonCable,
            Palette.Ink,
            style = Stroke(3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f))),
        )
        inkRect(-40f, -210f + bounce, 34f, 34f, Palette.GlitchPink, 5f)
        drawPath(spring, Palette.Stud, style = Stroke(Ink.BOLD, cap = StrokeCap.Round))
        inkPath(halfMouse, Palette.Case, Ink.REGULAR)
        inkLine(mouseSeam, 5f)
    }
}

internal fun DrawScope.drawYouBuilt(
    screen: Rect,
    idle: Long,
    bounce: Float,
) {
    drawWorkshop(screen, shelf = true)
    val flicker = idle == 0L || (idle / 200) % 4 != 0L
    if (flicker) drawPath(sparks, Palette.BitsyYellow, style = Stroke(10f, cap = StrokeCap.Round))
    posed(Offset(640f, 440f + bounce * 0.4f), 0f, 0.685f, 0.685f, Offset(56.5f, 292f)) {
        drawYouStanding(
            blink =
                idle > 0 && (idle / 2600) % 3 == 2L,
        )
    }
}

internal fun DrawScope.drawKompyClose(
    screen: Rect,
    bounce: Float,
) {
    drawBurst(screen, Offset(640f, 400f), Palette.KompyLime, Palette.LimeRay)
    posed(Offset(470f, 860f + bounce), 0f, 3.571f, 3.571f, Offset(152f, 282f)) { drawKompyFront(KompyFace.Happy) }
}

internal fun DrawScope.drawCityMapReveal(
    screen: Rect,
    idle: Long,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.Board, screen.topLeft, screen.size)
    inkRect(360f, 70f, 860f, 520f, Palette.BoardTrace, 9f, radius = 26f)
    val buzz = if (idle == 0L) 0f else ((idle / 90) % 3 - 1).toFloat()
    mapTiles.forEach { (district, at) ->
        val open = district == District.SiliconStreet
        val fill: Color = if (open) Palette.BitsyYellow else Palette.Tower
        val label: Color = if (open) Palette.Ink else Palette.WallCap
        val shake = if (open) 0f else buzz
        inkRect(at.x + shake, at.y, 180f, 120f, fill, 7f, radius = 18f)
        drawSticker(
            measurer,
            Labels.Art.shortDistrict(district),
            Sticker(type.display, 32f, label, outline = 0f, shadow = 0f),
            Offset(at.x + 90f + shake, at.y + 61f),
        )
        if (!open) {
            translate(at.x, at.y) {
                drawPath(glitchMarks, Palette.GlitchPink, style = Stroke(5f, cap = StrokeCap.Round))
            }
        }
    }
    posed(Offset(220f, 700f + bounce), 0f, 1.358f, 1.358f, Offset(141f, 282f)) { drawKompyFront(KompyFace.Cheer) }
}
