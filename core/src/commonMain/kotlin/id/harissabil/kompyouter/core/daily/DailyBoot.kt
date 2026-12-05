package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.party.Party
import kotlin.random.Random

data class DailyGame(
    val id: MicrogameId,
    val district: District,
    val seed: Long,
    val tempo: Tempo,
    val level: Level,
)

data class DailyPlan(
    val day: Long,
    val games: List<DailyGame>,
)

data class DailyResult(
    val outcome: Outcome,
    val millisLeft: Long,
)

object DailyBoot {
    const val GAMES = 5
    const val FIRST_DAY = 20_793L
    const val MAX_SCORE = 2_500

    private const val DAY_SEED = 86_400_013L
    private val clearedForTempo = listOf(0, 0, 4, 4, 8)
    private val levels = listOf(Level.One, Level.One, Level.One, Level.Two, Level.Two)

    val pool: Map<District, List<MicrogameId>> =
        mapOf(
            District.SiliconStreet to listOf(MicrogameId.BitFlip, MicrogameId.PixelMix),
            District.OsDiner to listOf(MicrogameId.LockIt, MicrogameId.Interrupt),
            District.NetworkDocks to listOf(MicrogameId.Firewall, MicrogameId.LostPacket),
            District.MemoryLane to listOf(MicrogameId.StackTower, MicrogameId.Defrag),
            District.CodeLibrary to listOf(MicrogameId.MissingPiece, MicrogameId.LoopCount),
        )

    fun number(day: Long): Long = day - FIRST_DAY + 1

    fun plan(
        day: Long,
        pools: Map<District, List<MicrogameId>>,
    ): DailyPlan {
        val random = Random(day * DAY_SEED)
        val games =
            District.entries.mapIndexed { index, district ->
                val choices = pools.getValue(district)
                DailyGame(
                    id = choices[random.nextInt(choices.size)],
                    district = district,
                    seed = random.nextLong(),
                    tempo = Tempo.forCleared(clearedForTempo[index]),
                    level = levels[index],
                )
            }
        return DailyPlan(day, games)
    }

    fun score(
        result: DailyResult,
        game: DailyGame,
    ): Int = Party.score(result.outcome, result.millisLeft, game.tempo.microgameMillis)

    fun total(
        plan: DailyPlan,
        results: List<DailyResult>,
    ): Int =
        plan.games
            .zip(results)
            .sumOf { (game, result) -> score(result, game) }
            .coerceAtMost(MAX_SCORE)
}
