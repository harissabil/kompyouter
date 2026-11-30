package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.silicon.BitFlip
import id.harissabil.kompyouter.core.microgames.silicon.BitFlipRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkCircle

private val panel = Rect(140f, 230f, 1140f, 630f)
private val digitLefts = listOf(232f, 342f)
private const val SEGMENT_TOP = 282f
private val digitSegments =
    listOf(
        "abcdef",
        "bc",
        "abdeg",
        "abcdg",
        "bcfg",
        "acdfg",
        "acdefg",
        "abc",
        "abcdefg",
        "abcdfg",
    )

fun DrawScope.drawBitFlip(
    round: BitFlipRound,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawSiliconBackdrop(screen)
    drawLedPanel(panel)
    drawRoundRect(Palette.ClockFace, Offset(200f, 262f), Size(300f, 180f), CornerRadius(14f))
    val digits = round.target.toString().padStart(2, ' ')
    digits.forEachIndexed { index, digit -> drawSegments(digit, digitLefts[index]) }
    drawStickerFrom(
        measurer,
        Labels.Art.NOW_SHOWING,
        Sticker(type.terminal, 34f, Palette.WallCap, outline = 0f, shadow = 0f),
        Offset(560f, 270f),
    )
    drawStickerFrom(
        measurer,
        round.total.toString(),
        Sticker(type.terminal, 84f, Palette.KompyLime, outline = 0f, shadow = 0f),
        Offset(560f, 302f),
    )
    drawStickerFrom(
        measurer,
        round.switches.joinToString(" ") { if (it) Labels.Art.BIT_ONE else Labels.Art.BIT_ZERO },
        Sticker(type.terminal, 30f, Palette.WallCap, outline = 0f, shadow = 0f),
        Offset(560f, 394f),
    )
    val spacing = BitFlip.SWITCHES_SPAN / round.switches.size
    val weightFont = 40f * (spacing / 180f).coerceAtLeast(0.8f)
    round.switches.forEachIndexed { index, on ->
        val center = round.switchCenter(index)
        drawSwitch(Offset(center.x, center.y), on)
        drawSticker(
            measurer,
            round.weights[index].toString(),
            Sticker(type.display, weightFont, Palette.Cream, outline = 0f, shadow = 0f),
            Offset(center.x + spacing * 0.39f, 528f),
        )
    }
    val won = BitFlip.outcome(round) == Outcome.Won
    drawPanelFace(Offset(900f, 300f), 1f, if (won || round.total < round.target) PanelFace.Calm else PanelFace.Alarm)
    round.hint.takeIf { !round.fused }?.let { index ->
        val center = round.switchCenter(index)
        drawPointingHand(Offset(center.x + 22f, 600f + bob(idleMillis, 6f, 700)), -12f, 0.9f)
    }
}

private fun DrawScope.drawSwitch(
    center: Offset,
    on: Boolean,
) {
    inkCircle(
        center.x,
        490f,
        14f,
        if (on) Palette.KompyLime else Palette.SiliconBack,
        5f,
        strokeColor = Palette.ClockFace,
    )
    drawRoundRect(Palette.ClockFace, Offset(center.x - 40f, 512f), Size(80f, 96f), CornerRadius(40f))
    inkCircle(center.x, if (on) 548f else 572f, 30f, if (on) Palette.Case else Palette.WallCap, 6f)
}

private fun DrawScope.drawSegments(
    digit: Char,
    left: Float,
) {
    val lit = digitSegments.getOrNull(digit.digitToIntOrNull() ?: -1).orEmpty()
    val segments =
        mapOf(
            'a' to Rect(left + 12f, SEGMENT_TOP, left + 68f, SEGMENT_TOP + 12f),
            'b' to Rect(left + 68f, SEGMENT_TOP + 10f, left + 80f, SEGMENT_TOP + 72f),
            'c' to Rect(left + 68f, SEGMENT_TOP + 82f, left + 80f, SEGMENT_TOP + 144f),
            'd' to Rect(left + 12f, SEGMENT_TOP + 142f, left + 68f, SEGMENT_TOP + 154f),
            'e' to Rect(left, SEGMENT_TOP + 82f, left + 12f, SEGMENT_TOP + 144f),
            'f' to Rect(left, SEGMENT_TOP + 10f, left + 12f, SEGMENT_TOP + 72f),
            'g' to Rect(left + 12f, SEGMENT_TOP + 72f, left + 68f, SEGMENT_TOP + 84f),
        )
    segments.forEach { (name, rect) ->
        drawRoundRect(
            if (name in
                lit
            ) {
                Palette.LedAmber
            } else {
                Palette.LedAmberDim
            },
            rect.topLeft,
            rect.size,
            CornerRadius(4f),
        )
    }
}
