package id.harissabil.kompyouter.core.lang

import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.ScenePoint
import kotlin.math.abs

data class TokenBox(
    val line: Int,
    val token: Int,
    val center: ScenePoint,
    val halfWidth: Float,
)

data class CodeCard(
    val textLeft: Float,
    val firstLineY: Float,
) {
    fun lineY(line: Int): Float = firstLineY + line * LINE_STEP

    fun boxes(
        lines: List<CodeLine>,
        padded: Set<Pair<Int, Int>> = emptySet(),
    ): List<TokenBox> =
        lines.flatMapIndexed { lineIndex, line ->
            var cells = line.indent * INDENT_CELLS.toFloat()
            line.tokens.mapIndexed { tokenIndex, token ->
                val width = token.cells()
                val pad = if (token.chip || lineIndex to tokenIndex in padded) CHIP_CELLS else 0f
                cells += pad
                val box =
                    TokenBox(
                        lineIndex,
                        tokenIndex,
                        ScenePoint(textLeft + (cells + width / 2f) * CELL, lineY(lineIndex)),
                        width * CELL / 2f,
                    )
                cells += width + pad
                box
            }
        }

    fun chipAt(
        lines: List<CodeLine>,
        point: ScenePoint,
    ): Int? =
        boxes(lines)
            .firstOrNull { box ->
                val token = lines[box.line].tokens[box.token]
                token.chip &&
                    abs(point.x - box.center.x) < box.halfWidth + CHIP_PAD &&
                    abs(point.y - box.center.y) < CHIP_HALF_HEIGHT
            }?.let { lines[it.line].tokens[it.token].slot }

    fun cellsWide(lines: List<CodeLine>): Float =
        lines.maxOf { line ->
            line.indent * INDENT_CELLS +
                line.tokens.sumOf { (it.cells() + if (it.chip) CHIP_CELLS * 2 else 0f).toDouble() }.toFloat()
        }

    private fun Token.cells(): Float =
        when (this) {
            is Token.Text -> text.length.toFloat()
            is Token.Picture -> ICON_CELLS
        }

    companion object {
        const val CELL = 17f
        const val ICON_CELLS = 3f
        const val CHIP_CELLS = 0.7f
        const val INDENT_CELLS = 4
        const val LINE_STEP = 67f
        const val CHIP_PAD = 10f
        const val CHIP_HALF_HEIGHT = 32f
        const val MAX_LINE_LENGTH = 25
    }
}

fun maxLines(level: Level): Int = level.ordinal + 2
