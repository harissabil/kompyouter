package id.harissabil.kompyouter.core.lang

import kotlin.random.Random

data class Bug(
    val shown: Program,
    val want: List<Item>,
    val got: Run,
    val chip: Int,
)

fun planBug(
    random: Random,
    correct: Program,
    canBreak: (Piece) -> Boolean,
    endless: Boolean,
): Bug? = bugsIn(correct, canBreak, endless).randomOrNull(random)

fun bugsIn(
    correct: Program,
    canBreak: (Piece) -> Boolean,
    endless: Boolean,
): List<Bug> {
    val want = correct.run().output
    if (want.isEmpty()) return emptyList()
    val names = correct.names()
    val slots = correct.slots()
    return correct.chips().filter { canBreak(slots[it].piece) }.flatMap { chip ->
        alternatives(slots[chip].piece, names).mapNotNull { alternative ->
            val shown = correct.replaced(chip, alternative)
            val got = shown.run()
            val broken = if (endless) got.endless else !got.endless && got.output.isNotEmpty() && got.output != want
            Bug(shown, want, got, chip).takeIf { broken && shown.fixesFor(want) == listOf(chip) }
        }
    }
}
