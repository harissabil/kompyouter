package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.DrawStyle
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.SceneFlip
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath
import kotlin.math.abs
import kotlin.math.sin

private const val FAKE_HALF_WIDTH = 92f
private const val FAKE_HALF_HEIGHT = 34f
private const val JUNK_PIECES = 14
private const val JUNK_SIZE = 16f
private const val JUNK_SPAN = 1_400f
private const val BLINK_FLASH_MILLIS = 180L
private const val BLINK_STEP_MILLIS = 80L
private const val BLINK_CELL = 40f
private val junkLanes = listOf(175f, 625f)

private val fakeSpots =
    mapOf(
        MicrogameId.Sweep to listOf(ScenePoint(190f, 570f), ScenePoint(625f, 160f)),
        MicrogameId.CacheCatch to listOf(ScenePoint(420f, 600f), ScenePoint(860f, 600f)),
        MicrogameId.Defrag to listOf(ScenePoint(300f, 615f), ScenePoint(880f, 615f)),
        MicrogameId.StackTower to listOf(ScenePoint(240f, 560f), ScenePoint(1100f, 200f)),
    )

fun fakeButtons(id: MicrogameId): List<ScenePoint> = fakeSpots[id].orEmpty()

private class EffectScope(
    private val base: DrawScope,
    override val flipX: Boolean,
    override val flipY: Boolean,
    private val swap: Pair<Color, Color>?,
) : DrawScope by base,
    SceneFlip {
    private fun Color.swapped(): Color = swap?.takeIf { it.first == this }?.second ?: this

    override fun drawLine(
        color: Color,
        start: Offset,
        end: Offset,
        strokeWidth: Float,
        cap: StrokeCap,
        pathEffect: PathEffect?,
        alpha: Float,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawLine(color.swapped(), start, end, strokeWidth, cap, pathEffect, alpha, colorFilter, blendMode)

    override fun drawRect(
        color: Color,
        topLeft: Offset,
        size: Size,
        alpha: Float,
        style: DrawStyle,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawRect(color.swapped(), topLeft, size, alpha, style, colorFilter, blendMode)

    override fun drawRoundRect(
        color: Color,
        topLeft: Offset,
        size: Size,
        cornerRadius: CornerRadius,
        style: DrawStyle,
        alpha: Float,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawRoundRect(color.swapped(), topLeft, size, cornerRadius, style, alpha, colorFilter, blendMode)

    override fun drawCircle(
        color: Color,
        radius: Float,
        center: Offset,
        alpha: Float,
        style: DrawStyle,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawCircle(color.swapped(), radius, center, alpha, style, colorFilter, blendMode)

    override fun drawOval(
        color: Color,
        topLeft: Offset,
        size: Size,
        alpha: Float,
        style: DrawStyle,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawOval(color.swapped(), topLeft, size, alpha, style, colorFilter, blendMode)

    override fun drawArc(
        color: Color,
        startAngle: Float,
        sweepAngle: Float,
        useCenter: Boolean,
        topLeft: Offset,
        size: Size,
        alpha: Float,
        style: DrawStyle,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawArc(
        color.swapped(),
        startAngle,
        sweepAngle,
        useCenter,
        topLeft,
        size,
        alpha,
        style,
        colorFilter,
        blendMode,
    )

    override fun drawPath(
        path: Path,
        color: Color,
        alpha: Float,
        style: DrawStyle,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawPath(path, color.swapped(), alpha, style, colorFilter, blendMode)

    override fun drawPoints(
        points: List<Offset>,
        pointMode: PointMode,
        color: Color,
        strokeWidth: Float,
        cap: StrokeCap,
        pathEffect: PathEffect?,
        alpha: Float,
        colorFilter: ColorFilter?,
        blendMode: BlendMode,
    ) = base.drawPoints(points, pointMode, color.swapped(), strokeWidth, cap, pathEffect, alpha, colorFilter, blendMode)
}

fun DrawScope.drawWithEffect(
    effect: GlitchEffect?,
    id: MicrogameId,
    nowMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
    durationMillis: Long = 0L,
    blinkFlashMillis: Long = Long.MAX_VALUE,
    reduceMotion: Boolean = false,
    coverBlink: Boolean = true,
    drawScene: DrawScope.() -> Unit,
) {
    when (effect) {
        null, GlitchEffect.DoubleTime -> {
            drawScene()
        }

        GlitchEffect.Mirror -> {
            scale(-1f, 1f, Offset(STAGE_WIDTH / 2, STAGE_HEIGHT / 2)) {
                EffectScope(this, flipX = true, flipY = false, swap = null).drawScene()
            }
        }

        GlitchEffect.UpsideDown -> {
            scale(1f, -1f, Offset(STAGE_WIDTH / 2, STAGE_HEIGHT / 2)) {
                EffectScope(this, flipX = false, flipY = true, swap = null).drawScene()
            }
        }

        GlitchEffect.Blink -> {
            drawScene()
            if (coverBlink && durationMillis > 0L && nowMillis >= GlitchEffect.blinkShowMillis(durationMillis)) {
                drawBlinkStatic(if (reduceMotion) 0L else nowMillis, Size(STAGE_WIDTH, STAGE_HEIGHT))
                if (blinkFlashMillis in 0L..BLINK_FLASH_MILLIS) {
                    val alpha = (1f - blinkFlashMillis.toFloat() / BLINK_FLASH_MILLIS) * 0.45f
                    drawRect(Palette.KompyLime, Offset.Zero, Size(STAGE_WIDTH, STAGE_HEIGHT), alpha = alpha)
                }
            }
        }

        GlitchEffect.ColourSwap -> {
            EffectScope(
                this,
                flipX = false,
                flipY = false,
                swap = Palette.BitsyYellow to Palette.GlitchPink,
            ).drawScene()
        }

        GlitchEffect.FakeButtons -> {
            drawScene()
            drawFakeButtons(id, measurer, type)
        }

        GlitchEffect.Junk -> {
            drawScene()
            drawJunk(nowMillis)
        }
    }
}

fun DrawScope.drawBlinkStatic(
    nowMillis: Long,
    area: Size,
) {
    drawRect(Palette.Ink, Offset.Zero, area)
    val frame = (nowMillis / BLINK_STEP_MILLIS).toInt()
    val cols = (area.width / BLINK_CELL).toInt()
    val rows = (area.height / BLINK_CELL).toInt()
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            val hash = ((col * 73 + row * 151 + frame * 37) and 0x7FFFFFFF) % 11
            val color =
                when (hash) {
                    0, 1 -> Palette.GlitchPink
                    2, 3 -> Palette.GlitchCyan
                    4 -> Palette.RemixCard
                    else -> null
                }
            if (color != null) {
                drawRect(color, Offset(col * BLINK_CELL, row * BLINK_CELL), Size(BLINK_CELL - 6f, BLINK_CELL - 6f))
            }
        }
    }
}

private fun DrawScope.drawFakeButtons(
    id: MicrogameId,
    measurer: TextMeasurer,
    type: GameType,
) {
    fakeButtons(id).forEachIndexed { index, spot ->
        val center = Offset(spot.x, spot.y)
        rotate(if (index % 2 == 0) -6f else 5f, center) {
            drawRoundRect(
                Palette.Ink,
                Offset(center.x - FAKE_HALF_WIDTH, center.y - FAKE_HALF_HEIGHT + 6f),
                Size(FAKE_HALF_WIDTH * 2, FAKE_HALF_HEIGHT * 2),
                CornerRadius(16f),
            )
            inkRect(
                center.x - FAKE_HALF_WIDTH,
                center.y - FAKE_HALF_HEIGHT,
                FAKE_HALF_WIDTH * 2,
                FAKE_HALF_HEIGHT * 2,
                Palette.GlitchPink,
                6f,
                radius = 16f,
            )
            drawSticker(
                measurer,
                Labels.Kernel.fakeButtons[index % Labels.Kernel.fakeButtons.size],
                Sticker(type.display, 28f, Palette.Cream, outline = 6f, shadow = 0f),
                center,
            )
        }
    }
}

private fun DrawScope.drawJunk(nowMillis: Long) {
    repeat(JUNK_PIECES) { piece ->
        val lane = junkLanes[piece % junkLanes.size]
        val x = (piece * 211f + nowMillis * (0.12f + piece % 3 * 0.04f)) % JUNK_SPAN - 60f
        val y = lane + sin((nowMillis / 260.0 + piece).toFloat()) * 8f
        drawRect(
            if (piece % 4 ==
                0
            ) {
                Palette.GlitchCyan
            } else {
                Palette.GlitchPink
            },
            Offset(x, y - JUNK_SIZE / 2),
            Size(JUNK_SIZE, JUNK_SIZE),
        )
    }
}

sealed interface EffectTap {
    data class Pass(
        val gesture: Gesture,
    ) : EffectTap

    data object Laugh : EffectTap
}

fun effectOffset(
    effect: GlitchEffect?,
    offset: Offset,
): Offset = effectPoint(effect, ScenePoint(offset.x, offset.y)).let { Offset(it.x, it.y) }

fun effectPoint(
    effect: GlitchEffect?,
    point: ScenePoint,
): ScenePoint =
    when (effect) {
        GlitchEffect.Mirror -> ScenePoint(STAGE_WIDTH - point.x, point.y)

        GlitchEffect.UpsideDown -> ScenePoint(point.x, STAGE_HEIGHT - point.y)

        null, GlitchEffect.Blink, GlitchEffect.DoubleTime, GlitchEffect.ColourSwap, GlitchEffect.FakeButtons,
        GlitchEffect.Junk,
        -> point
    }

fun effectTap(
    effect: GlitchEffect?,
    id: MicrogameId,
    gesture: Gesture,
): EffectTap =
    when (effect) {
        GlitchEffect.Mirror, GlitchEffect.UpsideDown -> {
            EffectTap.Pass(
                when (gesture) {
                    is Gesture.Tap -> {
                        Gesture.Tap(effectPoint(effect, gesture.at))
                    }

                    is Gesture.Swipe -> {
                        Gesture.Swipe(
                            effectPoint(effect, gesture.from),
                            effectPoint(effect, gesture.to),
                        )
                    }
                },
            )
        }

        GlitchEffect.FakeButtons -> {
            val at = (gesture as? Gesture.Tap)?.at
            val fake =
                at != null &&
                    fakeButtons(id).any { abs(it.x - at.x) < FAKE_HALF_WIDTH && abs(it.y - at.y) < FAKE_HALF_HEIGHT }
            if (fake) EffectTap.Laugh else EffectTap.Pass(gesture)
        }

        null, GlitchEffect.Blink, GlitchEffect.DoubleTime, GlitchEffect.ColourSwap, GlitchEffect.Junk -> {
            EffectTap.Pass(gesture)
        }
    }
