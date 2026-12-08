package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.kompydex.Unlocks
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.story.Labels
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

@Serializable
data class DailyStats(
    val streak: Int,
    val best: Int,
    val played: Boolean,
    val fresh: Boolean = false,
    val guest: Boolean = false,
    val muted: Boolean = false,
    val met: List<String> = emptyList(),
    val score: Int? = null,
    val rank: Int? = null,
    val marks: String? = null,
)

@Serializable
data class DailyToday(
    val day: Long,
    val number: Long,
    val players: Int,
    val you: DailyStats,
    val breaks: List<DailyBreakWire> = emptyList(),
    val bonus: DailyBonusWire? = null,
    val schedule: DailyScheduleWire? = null,
) {
    val metGames: Set<MicrogameId>
        get() = MicrogameId.entries.filter { it.name in you.met }.toSet()

    val brokenDistricts: Map<District, GlitchEffect>
        get() = brokenOf(breaks)

    val breakSchedule: Schedule?
        get() = schedule?.let { wire -> Schedule(wire.from, wire.breaks.map(::brokenOf)) }
}

@Serializable
data class DailyScheduleWire(
    val from: Long,
    val breaks: List<List<DailyBreakWire>>,
)

private fun brokenOf(breaks: List<DailyBreakWire>): Map<District, GlitchEffect> =
    breaks
        .mapNotNull { wire ->
            val district = District.entries.firstOrNull { it.name == wire.district }
            val twist = DailyBoot.twists.firstOrNull { it.name == wire.twist }
            if (district != null && twist != null) district to twist else null
        }.toMap()

@Serializable
data class DailyBreakWire(
    val district: String,
    val twist: String,
)

@Serializable
data class DailyRunGame(
    val won: Boolean,
    val millisLeft: Long,
)

@Serializable
data class DailyRunRequest(
    val day: Long,
    val results: List<DailyRunGame>,
    val games: List<String>,
)

@Serializable
data class DailyCardWire(
    val number: Int,
    val title: String,
    val explanation: String,
    val inRealLife: String,
    val district: String,
)

@Serializable
data class DailyCards(
    val today: DailyCardWire,
    val all: List<DailyCardWire>,
)

object DailyJson {
    private val json = Json { ignoreUnknownKeys = true }

    fun request(
        plan: DailyPlan,
        results: List<DailyResult>,
    ): String =
        json.encodeToString(
            DailyRunRequest.serializer(),
            DailyRunRequest(
                plan.day,
                results.map { DailyRunGame(it.outcome == Outcome.Won, it.millisLeft) },
                plan.games.map { it.id.name },
            ),
        )

    fun games(plan: DailyPlan): String =
        json.encodeToString(ListSerializer(String.serializer()), plan.games.map { Labels.microgame(it.id) })

    fun cards(plan: DailyPlan): String {
        val all =
            (1..Unlocks.LAST_CONCEPT).map { number ->
                val concept = Cards.details.getValue(number) as CardDetail.Concept
                val district =
                    MicrogameId.entries
                        .firstOrNull {
                            number in
                                Unlocks.conceptsOf(
                                    it,
                                )
                        }?.let(Microgames::districtOf)
                DailyCardWire(
                    number = number,
                    title = concept.title,
                    explanation = concept.explanation,
                    inRealLife = concept.inRealLife,
                    district = (district ?: District.CodeLibrary).name,
                )
            }
        val today = DailyBoot.card(plan)
        return json.encodeToString(DailyCards.serializer(), DailyCards(all.first { it.number == today }, all))
    }

    fun today(text: String): DailyToday? = decode(text, DailyToday.serializer())

    fun bugs(): String = json.encodeToString(ListSerializer(BugProgramWire.serializer()), DailyBugs.catalog())

    private fun <T> decode(
        text: String,
        serializer: KSerializer<T>,
    ): T? =
        try {
            json.decodeFromString(serializer, text)
        } catch (broken: SerializationException) {
            null
        } catch (broken: IllegalArgumentException) {
            null
        }
}
