package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.lang.Bug
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Piece
import id.harissabil.kompyouter.core.lang.Program
import id.harissabil.kompyouter.core.lang.Token
import id.harissabil.kompyouter.core.lang.bugsIn
import id.harissabil.kompyouter.core.lang.print
import id.harissabil.kompyouter.core.microgames.library.FindTheBug
import kotlinx.serialization.Serializable
import kotlin.random.Random

@Serializable
data class BugTokenWire(
    val text: String,
    val slot: Int? = null,
)

@Serializable
data class BugLineWire(
    val indent: Int,
    val tokens: List<BugTokenWire>,
)

@Serializable
data class BugChipWire(
    val slot: Int,
    val pieces: List<String>,
)

@Serializable
data class BugProgramWire(
    val lines: List<BugLineWire>,
    val chips: List<BugChipWire>,
)

@Serializable
data class BugPlant(
    val program: Int,
    val chip: Int,
    val piece: Int,
)

@Serializable
data class DailyBonusWire(
    val name: String,
    val plant: BugPlant,
)

data class PlantChoice(
    val chip: Int,
    val bugs: List<Bug>,
)

object DailyBugs {
    private const val PROGRAMS = 10
    private const val PIECES = 3

    val programs: List<Program> =
        generateSequence(0L) { it + 1 }
            .map { seed -> FindTheBug.correct(Random(seed), if (seed % 2 == 0L) Level.Two else Level.Three) }
            .distinct()
            .take(PROGRAMS)
            .toList()

    fun choices(program: Int): List<PlantChoice> =
        bugsIn(programs[program], { it !is Piece.Picture }, endless = false)
            .groupBy { it.chip }
            .map { (chip, bugs) -> PlantChoice(chip, bugs.take(PIECES)) }

    fun bug(plant: BugPlant): Bug? =
        plant.program
            .takeIf { it in programs.indices }
            ?.let { program -> choices(program).firstOrNull { it.chip == plant.chip } }
            ?.bugs
            ?.getOrNull(plant.piece)

    fun catalog(): List<BugProgramWire> =
        programs.indices.map { program ->
            BugProgramWire(
                programs[program].print().map { line -> BugLineWire(line.indent, line.tokens.map(::wire)) },
                choices(program).map { choice ->
                    BugChipWire(choice.chip, choice.bugs.map { bug -> textAt(bug, choice.chip) })
                },
            )
        }

    private fun textAt(
        bug: Bug,
        slot: Int,
    ): String =
        bug.shown
            .print()
            .flatMap { it.tokens }
            .first { it.chip && it.slot == slot }
            .let { wire(it).text }

    private fun wire(token: Token): BugTokenWire =
        when (token) {
            is Token.Text -> BugTokenWire(token.text, token.slot?.takeIf { token.chip })
            is Token.Picture -> BugTokenWire(glyph(token.icon), token.slot?.takeIf { token.chip })
        }

    private fun glyph(icon: Icon): String =
        when (icon) {
            Icon.Apple -> "🍎"
            Icon.Banana -> "🍌"
            Icon.Grapes -> "🍇"
            Icon.Star -> "★"
        }
}
