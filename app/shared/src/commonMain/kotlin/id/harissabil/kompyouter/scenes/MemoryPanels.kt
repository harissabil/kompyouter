package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.GaryMood
import id.harissabil.kompyouter.art.drawGary
import id.harissabil.kompyouter.art.drawGlitchStanding
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.microgames.drawChalkboard
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.inkStroke
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.sin

private val garyAnchor = Offset(120f, 316f)
private val garyBroomAnchor = Offset(104.5f, 324f)
private val youAnchor = Offset(56.5f, 292f)
private val tangledArrows =
    listOf(
        svgPath("M120 300 C300 200 500 420 760 300 S1100 220 1180 360") to Palette.White,
        svgPath("M200 360 C420 300 600 200 900 380") to Palette.White,
        svgPath("M300 260 Q700 460 1100 300") to Palette.GlitchPink,
    )
private val fakeArrows =
    listOf(
        svgPath("M710 160 Q580 210 520 310"),
        svgPath("M810 310 Q680 360 620 460"),
        svgPath("M650 430 Q520 480 460 580"),
    )
private val neatArrows = svgPath("M200 450 Q270 400 340 450 M340 450 Q410 400 480 450")
private val buriedBroomHead = svgPath("M-58 -270 H-20 L-28 -310 H-50 Z")
private val bigBroomHead = svgPath("M-40 0 H40 L52 70 H-52 Z")
private val glitchHappyEyes = svgPath("M84 146 Q98 132 112 146 M156 146 Q170 132 184 146")
private val glitchGrin = svgPath("M74 176 Q134 252 194 176 Z")
private val glitchTeeth = svgPath("M86 182 L98 196 L110 184 L122 200 L134 184 L146 200 L158 184 L170 196 L182 182")
private val shard = svgPath("M-34 -44 L30 -52 L48 6 L14 50 L-40 30 Z")
private val shardLines = svgPath("M-18 -28 L22 -34 M-20 -6 H30 M-24 16 L10 26")
private val shardSparkles = svgPath("M-60 -60 l14 14 M62 -60 l-14 14 M70 40 l-16 -6")
private val slideLines = svgPath("M650 610 H710 M610 630 H670")
private val pinkTail = svgPath("M-20 -120 Q30 -160 60 -100 Q80 -60 50 -40")
private val chalkDots = floatArrayOf(2f, 10f)

private data class Crate(
    val center: Offset,
    val rotation: Float,
    val junk: Boolean,
)

private val pile =
    listOf(
        Crate(Offset(160f, 500f), -6f, true),
        Crate(Offset(300f, 520f), 8f, false),
        Crate(Offset(230f, 430f), -14f, false),
        Crate(Offset(380f, 440f), 4f, true),
        Crate(Offset(520f, 510f), -4f, false),
        Crate(Offset(460f, 380f), 12f, false),
        Crate(Offset(640f, 470f), -10f, true),
        Crate(Offset(760f, 510f), 6f, false),
        Crate(Offset(700f, 400f), 14f, false),
        Crate(Offset(880f, 470f), -6f, true),
        Crate(Offset(980f, 520f), 10f, false),
        Crate(Offset(1100f, 480f), -12f, false),
        Crate(Offset(1040f, 400f), 6f, true),
    )

private fun DrawScope.drawWarehouse(screen: Rect) {
    drawChalkboard(screen)
    drawRect(Palette.WarehouseFloor, Offset(screen.left, 560f), Size(screen.width, screen.bottom - 560f))
    drawLine(Palette.Ink, Offset(screen.left, 560f), Offset(screen.right, 560f), strokeWidth = 7f)
}

private fun DrawScope.drawCrate(
    center: Offset,
    rotation: Float,
    size: Size,
    junk: Boolean,
) {
    rotate(rotation, center) {
        val topLeft = Offset(center.x - size.width / 2f, center.y - size.height / 2f)
        drawRoundRect(Palette.LampOff, topLeft, size, CornerRadius(8f))
        drawRoundRect(
            if (junk) Palette.GlitchPink else Palette.White,
            topLeft,
            size,
            CornerRadius(8f),
            style = inkStroke(5f, if (junk) floatArrayOf(12f, 8f) else null),
        )
    }
}

private fun DrawScope.drawChalkDots(path: Path) {
    drawPath(path, Palette.White, style = inkStroke(5f, chalkDots))
}

private fun DrawScope.drawBroomOnStick(
    at: Offset,
    rotation: Float,
    stickEnd: Offset,
    head: Path,
    headStroke: Float,
) {
    translate(at.x, at.y) {
        rotate(rotation, Offset.Zero) {
            drawLine(Palette.LampPost, Offset.Zero, stickEnd, strokeWidth = 14f, cap = StrokeCap.Round)
            inkPath(head, Palette.BitsyYellow, headStroke)
        }
    }
}

internal fun DrawScope.drawBuriedWarehouse(
    screen: Rect,
    bounce: Float,
) {
    drawWarehouse(screen)
    val crate = Size(130f, 86f)
    pile.forEach { drawCrate(it.center, it.rotation, crate, it.junk) }
    tangledArrows.forEach { (path, color) -> drawPath(path, color, style = inkStroke(5f, chalkDots)) }
    drawBroomOnStick(Offset(590f, 380f + bounce), 18f, Offset(-40f, -260f), buriedBroomHead, 6f)
}

internal fun DrawScope.drawGaryClimbsOut(
    screen: Rect,
    bounce: Float,
) {
    drawWarehouse(screen)
    drawCrate(Offset(800f, 600f), -8f, Size(200f, 120f), junk = true)
    drawCrate(Offset(1000f, 620f), 10f, Size(180f, 110f), junk = false)
    drawCrate(Offset(200f, 640f), 6f, Size(220f, 120f), junk = true)
    posed(Offset(400f, 720f + bounce), -6f, 1.732f, 1.732f, Offset(119.4f, 316f)) {
        drawGary(GaryMood.StillInUse, blink = false, broom = false)
    }
}

internal fun DrawScope.drawGlitchFakeArrows(
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawBurst(screen, Offset(450f, 420f), Palette.GlitchPink, Palette.GlitchBurstRay)
    val giggle = if (idle == 0L) 0f else sin(idle / 90.0).toFloat() * 3f
    posed(Offset(440f, 720f + giggle), 0f, 1.471f, 1.471f, Offset(132.9f, 321.6f)) {
        rotate(-10f, Offset(130f, 160f)) {
            drawGlitchStanding(Offset.Zero)
            inkLine(glitchHappyEyes, 8f)
            inkPath(glitchGrin, Palette.Ink, 7f)
            inkPath(glitchTeeth, Palette.Cream, 4f)
        }
        val laugh = Sticker(type.display, 34f, Palette.GlitchCyan, outline = 5f, shadow = 0f)
        drawSticker(measurer, Labels.Art.LAUGH, laugh, Offset(240f, 28f))
        drawSticker(measurer, Labels.Art.LAUGH, laugh, Offset(256f, 78f))
    }
    val crate = Size(120f, 80f)
    drawCrate(Offset(780f, 150f), -20f, crate, junk = true)
    drawCrate(Offset(880f, 300f), 16f, crate, junk = true)
    drawCrate(Offset(720f, 420f), -8f, crate, junk = true)
    fakeArrows.forEach { drawChalkDots(it) }
}

internal fun DrawScope.drawBigBroom(
    screen: Rect,
    bounce: Float,
) {
    drawWarehouse(screen)
    posed(Offset(400f, 640f), 0f, 1.364f, 1.364f, garyBroomAnchor) {
        drawGary(GaryMood.Grumpy, blink = false, broom = true)
    }
    posed(Offset(860f, 640f + bounce), 0f, 0.685f, 0.685f, youAnchor) { drawYouStanding(blink = false) }
    drawBroomOnStick(Offset(930f, 620f + bounce), -14f, Offset(0f, -360f), bigBroomHead, 7f)
}

internal fun DrawScope.drawGaryGlares(
    screen: Rect,
    bounce: Float,
) {
    drawBurst(screen, Offset(520f, 420f), Palette.WarehouseFloor, Palette.WarehouseRay)
    posed(Offset(560f, 740f + bounce), 8f, 2.033f, 2.033f, garyAnchor) {
        drawGary(GaryMood.Grumpy, blink = false, broom = false)
    }
}

internal fun DrawScope.drawSpotlessWarehouse(
    screen: Rect,
    bounce: Float,
) {
    drawWarehouse(screen)
    listOf(200f, 340f, 480f).forEach { x -> drawCrate(Offset(x, 500f), 0f, Size(120f, 80f), junk = false) }
    drawChalkDots(neatArrows)
    drawLine(Palette.LampPost, Offset(760f, 640f), Offset(700f, 320f), strokeWidth = 14f, cap = StrokeCap.Round)
    posed(Offset(860f, 640f + bounce), 0f, 1.382f, 1.382f, garyAnchor) {
        drawGary(GaryMood.Smile, blink = false, broom = false)
    }
}

internal fun DrawScope.drawFragmentSlide(
    screen: Rect,
    bounce: Float,
) {
    drawWarehouse(screen)
    posed(
        Offset(340f, 640f),
        0f,
        -1.382f,
        1.382f,
        garyAnchor,
    ) { drawGary(GaryMood.Grumpy, blink = false, broom = false) }
    translate(790f, 600f + bounce) {
        scale(0.9f, Offset.Zero) {
            drawCircle(Palette.GaryPurple, 74f, Offset.Zero, alpha = 0.22f)
            inkPath(shard, Palette.GaryPurple, 8f)
            inkLine(shardLines, 5f)
            drawPath(shardSparkles, Palette.Cream, style = Stroke(6f, cap = StrokeCap.Round))
        }
    }
    inkLine(slideLines, 6f, Palette.White)
    posed(Offset(1040f, 640f), 0f, 0.719f, 0.719f, youAnchor) { drawYouStanding(blink = false) }
}

internal fun DrawScope.drawGaryArmsFolded(
    screen: Rect,
    bounce: Float,
) {
    drawBurst(screen, Offset(560f, 420f), Palette.WarehouseFloor, Palette.WarehouseRay)
    posed(Offset(520f, 740f + bounce), -4f, -2.114f, 2.114f, garyAnchor) {
        drawGary(GaryMood.Grumpy, blink = false, broom = false)
    }
}

internal fun DrawScope.drawBroomAtLibrary(
    screen: Rect,
    idle: Long,
    bounce: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawWarehouse(screen)
    translate(1100f, 560f) {
        inkRect(-110f, -360f, 220f, 360f, Palette.LibraryDoor, 8f, radius = 20f)
        inkRect(-80f, -320f, 160f, 320f, Palette.Ink, 6f, radius = 80f)
        inkRect(-110f, -420f, 220f, 56f, Palette.InterTeal, 7f, radius = 10f)
        drawSticker(
            measurer,
            Labels.Art.LIBRARY,
            Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(0f, -392f),
        )
        val wag = if (idle == 0L) 0f else sin(idle / 160.0).toFloat() * 6f
        rotate(wag, Offset(50f, -40f)) {
            drawPath(pinkTail, Palette.GlitchPink, style = Stroke(22f, cap = StrokeCap.Round))
        }
    }
    posed(Offset(380f, 640f + bounce), 0f, -1.288f, 1.288f, garyBroomAnchor) {
        drawGary(GaryMood.Grumpy, blink = false, broom = true)
    }
}
