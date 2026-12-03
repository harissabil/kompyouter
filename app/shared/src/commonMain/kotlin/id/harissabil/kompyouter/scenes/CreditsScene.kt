package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.BitsyMood
import id.harissabil.kompyouter.art.GLITCH_PEEK_HEIGHT
import id.harissabil.kompyouter.art.GaryMood
import id.harissabil.kompyouter.art.InterMood
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.PAX_WIDTH
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.SchedMood
import id.harissabil.kompyouter.art.drawBitsy
import id.harissabil.kompyouter.art.drawGaryAt
import id.harissabil.kompyouter.art.drawGlitchPeeking
import id.harissabil.kompyouter.art.drawInterAt
import id.harissabil.kompyouter.art.drawKompyFront
import id.harissabil.kompyouter.art.drawPaxOnSkateboard
import id.harissabil.kompyouter.art.drawYouStanding
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private const val LINE_HEIGHT = 44f
private const val SCROLL_PER_MILLI = 0.05f
private const val LEFT = 180f
private const val TITLE_LINE = 2
private const val CORRUPT_EVERY_MILLIS = 1_400L
private const val CORRUPT_FOR_MILLIS = 220L
private const val PULSE_MILLIS = 1_200f
private val skipBounds = Rect(1142f, 28f, 1250f, 76f)
private val tapHint = Offset(170f, 680f)

@Composable
fun CreditsScene(
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val time by rememberSceneMillis()
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    var skipped by remember { mutableStateOf(false) }
    StageBox(modifier) { viewport ->
        val scrollEnd = ((Script.credits.size * LINE_HEIGHT + viewport.screen.height) / SCROLL_PER_MILLI).toLong()
        val endCard = skipped || time >= scrollEnd
        BackPress { if (endCard) onDone() else skipped = true }
        Box(Modifier.fillMaxSize()) {
            Canvas(
                if (endCard) {
                    Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onDone,
                        )
                } else {
                    Modifier.fillMaxSize()
                },
            ) {
                onStage(viewport) {
                    if (endCard) {
                        drawEndCard(viewport, if (reduceMotion) 0L else time, measurer, type)
                    } else {
                        drawScroll(viewport, time, measurer, type)
                    }
                }
            }
            if (!endCard) {
                StickerButton(
                    label = Labels.Story.SKIP,
                    labelSticker = Sticker(type.display, 28f, Palette.Ink, outline = 0f, shadow = 0f),
                    fill = Palette.Cream,
                    bounds = skipBounds,
                    viewport = viewport,
                    onClick = { skipped = true },
                )
            }
        }
    }
}

private fun DrawScope.drawScroll(
    viewport: Viewport,
    time: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.TerminalShadow, viewport.screen.topLeft, viewport.screen.size)
    val lines = Script.credits
    val scroll = time * SCROLL_PER_MILLI
    val style = Sticker(type.terminal, 34f, Palette.KompyLime, outline = 0f, shadow = 0f)
    val corrupting = (time / CORRUPT_EVERY_MILLIS).toInt()
    val corruptNow = time % CORRUPT_EVERY_MILLIS < CORRUPT_FOR_MILLIS
    lines.forEachIndexed { index, line ->
        val y = viewport.screen.bottom + index * LINE_HEIGHT - scroll
        val visible = y in (viewport.screen.top - LINE_HEIGHT)..(viewport.screen.bottom + LINE_HEIGHT)
        if (!visible || line.isEmpty()) return@forEachIndexed
        val shown =
            if (corruptNow && index == corrupting % lines.size && line.isNotBlank()) {
                val at = line.indexOfFirst { it != ' ' } + corrupting % line.trim().length
                line.replaceRange(at, at + 1, Labels.Art.CORRUPT)
            } else {
                line
            }
        val fill = if (index == TITLE_LINE) Palette.Cream else Palette.KompyLime
        val width = measureSticker(measurer, shown, style).width
        drawSticker(measurer, shown, style.copy(fill = fill), Offset(LEFT + width / 2f, y))
    }
    drawGlitchPeeking(
        Offset(viewport.screen.right - 240f, viewport.screen.bottom - GLITCH_PEEK_HEIGHT + 20f),
        Offset.Zero,
    )
}

private val painting = Rect(240f, 56f, 1040f, 506f)
private val buildings =
    listOf(
        Rect(224f, 290f, 304f, 384f),
        Rect(296f, 254f, 352f, 384f),
        Rect(360f, 304f, 432f, 384f),
        Rect(440f, 272f, 488f, 384f),
        Rect(928f, 299f, 976f, 384f),
        Rect(984f, 268f, 1056f, 384f),
    )
private val stars =
    listOf(
        Triple(280f, 86f, 1.6f),
        Triple(377f, 139f, 2.6f),
        Triple(474f, 192f, 3.6f),
        Triple(571f, 245f, 1.6f),
        Triple(668f, 95.5f, 2.6f),
        Triple(765f, 148.5f, 3.6f),
        Triple(862f, 201.5f, 1.6f),
        Triple(959f, 254.5f, 2.6f),
        Triple(336f, 105f, 3.6f),
        Triple(433f, 158f, 1.6f),
        Triple(530f, 211f, 2.6f),
        Triple(627f, 264f, 3.6f),
        Triple(724f, 114.5f, 1.6f),
        Triple(821f, 167.5f, 2.6f),
    )
private val farHill = svgPath("M240 380 Q480 366 640 376 Q800 386 1040 372 V506 H240 Z")
private val nearHill = svgPath("M230 506 Q440 420 640 426 Q840 432 1050 416 V516 Z")
private val grain =
    Random(4).let { random ->
        List(GRAIN_SPECKS) {
            Offset(
                240f + random.nextFloat() * 800f,
                56f + random.nextFloat() * 450f,
            )
        }
    }
private val youAnchorPoint = Offset(56.5f, 292f)
private const val GRAIN_SPECKS = 1_400
private const val HINT_PERIOD_MILLIS = 2_400f
private const val CAST_FEET_Y = 434f

private fun DrawScope.drawEndCard(
    viewport: Viewport,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.StorybookPlum, viewport.screen.topLeft, viewport.screen.size)
    clipPath(Path().apply { addRoundRect(RoundRect(painting, CornerRadius(6f))) }) {
        drawPainting(measurer, type)
    }
    drawFrame()
    drawRect(Palette.GlitchCyan, Offset(1033f, 493f), Size(10f, 10f), alpha = 0.6f)
    drawRect(Palette.GlitchPink, Offset(1036f, 490f), Size(10f, 10f))
    val thanks = Sticker(type.storybook, 64f, Palette.Cream, outline = 0f, shadow = 0f)
    drawSticker(measurer, Labels.Credits.THANKS, thanks, Offset(640f, 566f))
    drawLine(Palette.StorybookGold, Offset(376f, 626f), Offset(496f, 626f), strokeWidth = 2f)
    drawLine(Palette.StorybookGold, Offset(784f, 626f), Offset(904f, 626f), strokeWidth = 2f)
    val markSize = 44f
    val markWidth = wordmarkWidth(measurer, type, markSize)
    rotate(-3f, Offset(640f, 626f)) {
        drawWordmark(measurer, type, Offset(640f - markWidth / 2f, 626f), markSize, youWobble = 0f)
    }
    val fade = if (idle == 0L) 1f else 0.35f + 0.65f * (sin(idle / HINT_PERIOD_MILLIS * 2f * PI.toFloat()) + 1f) / 2f
    drawSticker(
        measurer,
        Labels.Credits.TAP_TO_CONTINUE,
        Sticker(type.storybook, 22f, Palette.StorybookMuted.copy(alpha = fade), outline = 0f, shadow = 0f),
        Offset(640f, 688f),
    )
}

private fun DrawScope.drawPainting(
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(
        Brush.verticalGradient(
            0f to Palette.DawnHigh,
            0.5f to Palette.DawnMid,
            0.85f to Palette.DawnLow,
            startY = painting.top,
            endY = painting.bottom,
        ),
        painting.topLeft,
        painting.size,
    )
    drawRect(
        Brush.radialGradient(
            0f to Palette.DawnGlow.copy(alpha = 0.95f),
            1f to Palette.DawnGlow.copy(alpha = 0f),
            center = Offset(864f, 362f),
            radius = 480f,
        ),
        painting.topLeft,
        painting.size,
    )
    drawCircle(Palette.Cream, 96f, Offset(860f, 354f), alpha = 0.25f)
    drawCircle(Palette.Cream, 62f, Offset(860f, 354f))
    buildings.forEach { building ->
        drawRect(Palette.DawnBuilding, building.topLeft, building.size, alpha = 0.75f)
        var y = building.top + 34f
        while (y < building.bottom - 24f) {
            var x = building.left + 8f
            while (x < building.right - 12f) {
                drawRect(Palette.DawnWindow, Offset(x, y), Size(7f, 9f), alpha = 0.8f)
                x += 18f
            }
            y += 30f
        }
    }
    drawPath(farHill, Palette.DawnHill)
    drawPath(nearHill, Palette.DawnShadow)
    silhouette(Palette.DawnShadow) { drawCast(measurer, type) }
    stars.forEachIndexed { index, (x, y, radius) ->
        drawCircle(
            Palette.Cream,
            radius,
            Offset(x, y),
            alpha =
                0.35f + (index % 4) * 0.12f,
        )
    }
    grain.forEach { drawRect(Palette.PaperGrain, it, Size(1.4f, 1.4f), alpha = 0.2f) }
}

private fun DrawScope.drawCast(
    measurer: TextMeasurer,
    type: GameType,
) {
    translate(310f, CAST_FEET_Y) {
        scale(
            0.2955f,
            Offset.Zero,
        ) { translate(-120f, -251f) { drawBitsy(BitsyMood.Cheer, blink = false, measurer, type) } }
    }
    drawSchedFeetAt(Offset(385f, CAST_FEET_Y), 0.322f, SchedMood.Happy, blink = false)
    drawPaxOnSkateboard(
        PaxFace.Cheer,
        Offset(475f - 156.2f * 0.269f, CAST_FEET_Y - 360f * 0.269f),
        0.269f * PAX_WIDTH,
        squash = 1f,
        blink = false,
        wobbleDegrees = 0f,
    )
    posed(Offset(545f, CAST_FEET_Y), 0f, 0.1918f, 0.1918f, youAnchorPoint) { drawYouStanding(blink = false) }
    posed(Offset(620f, CAST_FEET_Y), 0f, 0.566f, 0.566f, Offset(141f, 282f)) { drawKompyFront(KompyFace.Cheer) }
    posed(Offset(695f, CAST_FEET_Y), 0f, 0.1918f, 0.1918f, youAnchorPoint) { drawYouStanding(blink = false) }
    drawInterAt(
        Offset(760f, CAST_FEET_Y),
        0.2645f,
        InterMood.Eureka,
        blink = false,
        arms = true,
        measurer = measurer,
        type = type,
    )
    drawGaryAt(Offset(970f, CAST_FEET_Y), 0.39f, GaryMood.Smile, blink = false, broom = false)
}

private fun DrawScope.silhouette(
    color: Color,
    draw: DrawScope.() -> Unit,
) {
    val paint = Paint().apply { colorFilter = ColorFilter.tint(color, BlendMode.SrcIn) }
    drawContext.canvas.saveLayer(Rect(Offset.Zero, size), paint)
    draw()
    drawContext.canvas.restore()
}

private fun DrawScope.drawFrame() {
    drawRoundRect(Palette.StorybookGold, Offset(226f, 42f), Size(828f, 478f), CornerRadius(12f), style = Stroke(5f))
    drawRoundRect(
        Palette.StorybookGold,
        Offset(235f, 51f),
        Size(810f, 460f),
        CornerRadius(8f),
        style = Stroke(2f),
        alpha = 0.7f,
    )
    listOf(Offset(226f, 42f), Offset(1054f, 42f), Offset(226f, 520f), Offset(1054f, 520f)).forEach { corner ->
        rotate(45f, corner) {
            drawRect(Palette.StorybookPlum, corner - Offset(9f, 9f), Size(18f, 18f))
            drawRect(Palette.StorybookGold, corner - Offset(9f, 9f), Size(18f, 18f), style = Stroke(3f))
        }
    }
}
