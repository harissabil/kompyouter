package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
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
    val twist: GlitchEffect? = null,
)

data class DailyPlan(
    val day: Long,
    val difficulty: Difficulty,
    val games: List<DailyGame>,
)

enum class Difficulty(
    val steps: List<Int>,
    val levels: List<Level>,
    val percent: Int,
    val glitchedDistricts: Int,
) {
    WarmBoot(listOf(2, 2, 3, 3, 3), listOf(Level.One, Level.One, Level.Two, Level.Two, Level.Two), 100, 1),
    Normal(listOf(3, 3, 3, 4, 4), listOf(Level.One, Level.Two, Level.Two, Level.Two, Level.Three), 115, 1),
    Hard(listOf(3, 3, 4, 4, 5), listOf(Level.Two, Level.Two, Level.Three, Level.Three, Level.Three), 130, 1),
    Harder(listOf(3, 4, 4, 5, 5), listOf(Level.Two, Level.Three, Level.Three, Level.Three, Level.Three), 140, 2),
    Brutal(listOf(3, 4, 4, 5, 5), List(5) { Level.Three }, 150, 2),
    ;

    val maxScore: Int
        get() = DailyBoot.PERFECT_POINTS * percent / 100

    companion object {
        private val week = listOf(Brutal, WarmBoot, Normal, Normal, Hard, Hard, Harder)

        fun of(day: Long): Difficulty = week[((day + 4) % 7).toInt()]
    }
}

data class DailyResult(
    val outcome: Outcome,
    val millisLeft: Long,
)

object DailyBoot {
    const val GAMES = 5
    const val FIRST_DAY = 20_793L
    const val PERFECT_POINTS = 2_500

    private const val DAY_SEED = 86_400_013L

    val pool: Map<District, List<MicrogameId>> =
        mapOf(
            District.SiliconStreet to listOf(MicrogameId.BitFlip, MicrogameId.PixelMix),
            District.OsDiner to listOf(MicrogameId.LockIt, MicrogameId.Interrupt),
            District.NetworkDocks to listOf(MicrogameId.Firewall, MicrogameId.LostPacket),
            District.MemoryLane to listOf(MicrogameId.StackTower, MicrogameId.Defrag),
            District.CodeLibrary to listOf(MicrogameId.MissingPiece, MicrogameId.LoopCount),
        )

    val twists = listOf(GlitchEffect.Mirror, GlitchEffect.UpsideDown, GlitchEffect.Blink)

    fun fairBreaks(pools: Map<District, List<MicrogameId>>): Map<District, List<GlitchEffect>> =
        pools
            .mapValues { (_, games) -> twists.filter { twist -> games.all(twist::fairOn) } }
            .filterValues { it.isNotEmpty() }

    fun number(day: Long): Long = day - FIRST_DAY + 1

    fun plan(
        day: Long,
        pools: Map<District, List<MicrogameId>>,
        breaks: Map<District, GlitchEffect> = emptyMap(),
    ): DailyPlan {
        val random = Random(day * DAY_SEED)
        val difficulty = Difficulty.of(day)
        val games =
            District.entries.mapIndexed { index, district ->
                val choices = pools.getValue(district)
                val id = choices[random.nextInt(choices.size)]
                DailyGame(
                    id = id,
                    district = district,
                    seed = random.nextLong(),
                    tempo = Tempo.forParty(difficulty.steps[index]),
                    level = difficulty.levels[index],
                    twist = breaks[district]?.takeIf { it in twists && it.fairOn(id) },
                )
            }
        return DailyPlan(day, difficulty, games)
    }

    fun score(
        result: DailyResult,
        game: DailyGame,
        difficulty: Difficulty,
    ): Int =
        (Party.score(result.outcome, result.millisLeft, game.tempo.microgameMillis) * difficulty.percent + 50) / 100

    fun total(
        plan: DailyPlan,
        results: List<DailyResult>,
    ): Int =
        plan.games
            .zip(results)
            .sumOf { (game, result) -> score(result, game, plan.difficulty) }
            .coerceAtMost(plan.difficulty.maxScore)
}
