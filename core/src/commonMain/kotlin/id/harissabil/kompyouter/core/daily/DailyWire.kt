package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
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
    val testGame: String? = null,
) {
    val forcedGame: MicrogameId?
        get() = MicrogameId.entries.firstOrNull { it.name == testGame }

    val brokenDistricts: Map<District, GlitchEffect>
        get() =
            breaks
                .mapNotNull { wire ->
                    val district = District.entries.firstOrNull { it.name == wire.district }
                    val twist = DailyBoot.twists.firstOrNull { it.name == wire.twist }
                    if (district != null && twist != null) district to twist else null
                }.toMap()
}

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
)

object DailyJson {
    private val json = Json { ignoreUnknownKeys = true }

    fun request(
        day: Long,
        results: List<DailyResult>,
    ): String =
        json.encodeToString(
            DailyRunRequest.serializer(),
            DailyRunRequest(day, results.map { DailyRunGame(it.outcome == Outcome.Won, it.millisLeft) }),
        )

    fun games(plan: DailyPlan): String =
        json.encodeToString(ListSerializer(String.serializer()), plan.games.map { Labels.microgame(it.id) })

    fun today(text: String): DailyToday? = decode(text, DailyToday.serializer())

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
