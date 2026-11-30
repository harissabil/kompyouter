package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.silicon.BitFlip
import id.harissabil.kompyouter.core.microgames.silicon.BitFlipRound

sealed interface GuidedStep {
    data class Showing(
        val round: BitFlipRound,
        val line: String,
    ) : GuidedStep

    data object Done : GuidedStep
}

object GuidedBitFlip {
    private val lines = Script.guidedBitFlip

    fun start(): GuidedStep.Showing = GuidedStep.Showing(BitFlip.guided(), lines.start)

    fun tap(
        step: GuidedStep.Showing,
        tap: Gesture.Tap,
    ): GuidedStep {
        val round = step.round
        if (BitFlip.outcome(round) == Outcome.Won) {
            val next = lines.after.indexOf(step.line) + 1
            return lines.after.getOrNull(next)?.let { step.copy(line = it) } ?: GuidedStep.Done
        }
        val flipped = BitFlip.handle(round, tap)
        if (flipped == round) return step
        val line =
            when {
                BitFlip.outcome(flipped) == Outcome.Won -> lines.correct
                mismatches(flipped) > mismatches(round) -> lines.wrongTotal
                else -> lines.pointAt
            }
        return GuidedStep.Showing(flipped, line)
    }

    private fun mismatches(round: BitFlipRound): Int =
        round.switches.indices.count { round.switches[it] != (round.target and round.weights[it] != 0) }
}
