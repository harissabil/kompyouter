package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.kompydex.Unlocks
import id.harissabil.kompyouter.core.microgames.Microgames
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

data class Schedule(
    val from: Long,
    val breaks: List<Map<District, GlitchEffect>>,
) {
    fun breaksOn(day: Long): Map<District, GlitchEffect> = breaks.getOrElse((day - from).toInt()) { emptyMap() }
}

data class DailyResult(
    val outcome: Outcome,
    val millisLeft: Long,
)

object DailyBoot {
    const val GAMES = 5
    const val PERFECT_POINTS = 2_500

    private const val DAY_SEED = 86_400_013L
    private const val WEDNESDAY = 3
    private const val WEEK = 7

    fun featured(day: Long): District? =
        District.entries
            .takeIf { ((day + 4) % WEEK).toInt() == WEDNESDAY }
            ?.let { it[((day / WEEK) % it.size).toInt()] }

    val pool: Map<District, List<MicrogameId>> =
        Microgames.plans.mapValues { (_, plan) -> plan.games }

    val twists = listOf(GlitchEffect.Mirror, GlitchEffect.UpsideDown, GlitchEffect.Blink)

    fun card(plan: DailyPlan): Int {
        val game = plan.games[(plan.day % GAMES).toInt()]
        val concepts = Unlocks.conceptsOf(game.id)
        return concepts[((plan.day / GAMES) % concepts.size).toInt()]
    }

    fun fairBreaks(pools: Map<District, List<MicrogameId>>): Map<District, List<GlitchEffect>> =
        pools
            .mapValues { (_, games) -> twists.filter { twist -> games.any(twist::fairOn) } }
            .filterValues { it.isNotEmpty() }

    fun plan(
        day: Long,
        pools: Map<District, List<MicrogameId>>,
        breaks: Map<District, GlitchEffect> = emptyMap(),
        schedule: Schedule? = null,
    ): DailyPlan {
        if (schedule == null || day < schedule.from) {
            return planned(day, pools, breaks, previous = null, next = emptyMap())
        }
        val start = planned(schedule.from, pools, schedule.breaksOn(schedule.from), previous = null, next = emptyMap())
        if (day == schedule.from) return start
        var previous = start
        for (earlier in schedule.from + 1 until day) {
            previous = planned(earlier, pools, schedule.breaksOn(earlier), previous, schedule.breaksOn(earlier + 1))
        }
        return planned(day, pools, schedule.breaksOn(day), previous, schedule.breaksOn(day + 1))
    }

    private fun planned(
        day: Long,
        pools: Map<District, List<MicrogameId>>,
        breaks: Map<District, GlitchEffect>,
        previous: DailyPlan?,
        next: Map<District, GlitchEffect>,
    ): DailyPlan {
        val random = Random(day * DAY_SEED)
        val difficulty = Difficulty.of(day)
        val featured = featured(day)
        val featuredGames = featured?.let { pools.getValue(it).shuffled(random) }
        val games =
            List(GAMES) { index ->
                val district = featured ?: District.entries[index]
                val twist = breaks[district]?.takeIf { it in twists }
                val id =
                    featuredGames?.let { it[index % it.size] }
                        ?: pools.getValue(district).let { all ->
                            val yesterday =
                                previous
                                    ?.games
                                    .orEmpty()
                                    .filter { it.district == district }
                                    .map { it.id }
                            val forcedTomorrow =
                                next[district]?.takeIf { it in twists }?.let { all.filter(it::fairOn).singleOrNull() }
                            val fresh = (all - yesterday.toSet()).ifEmpty { all }
                            val fair = fresh.filter { twist?.fairOn(it) == true }
                            val choices =
                                (fair - setOfNotNull(forcedTomorrow))
                                    .ifEmpty { fair }
                                    .ifEmpty { (fresh - setOfNotNull(forcedTomorrow)).ifEmpty { fresh } }
                            choices[random.nextInt(choices.size)]
                        }
                DailyGame(
                    id = id,
                    district = district,
                    seed = random.nextLong(),
                    tempo = Tempo.forParty(difficulty.steps[index]),
                    level = difficulty.levels[index],
                    twist = twist?.takeIf { it.fairOn(id) },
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
