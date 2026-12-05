package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.Outcome
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class DailyStats(
    val streak: Int,
    val best: Int,
    val played: Boolean,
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

@Serializable
data class DailyRunReceipt(
    val counted: Boolean,
    val score: Int,
    val rank: Int,
    val players: Int,
    val streak: Int,
    val best: Int,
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

    fun today(text: String): DailyToday? = decode(text, DailyToday.serializer())

    fun receipt(text: String): DailyRunReceipt? = decode(text, DailyRunReceipt.serializer())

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
