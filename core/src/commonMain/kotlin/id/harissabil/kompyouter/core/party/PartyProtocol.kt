package id.harissabil.kompyouter.core.party

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
enum class CursorColor { Lime, Pink, Blue, Yellow, Orange, Purple, Teal, Cream }

@Serializable
enum class PartySpeed { Chill, Normal, Spicy }

@Serializable
data class MatchSettings(
    val rounds: Int,
    val speed: PartySpeed,
    val districts: List<District>,
)

@Serializable
data class PartyPlayer(
    val id: String,
    val name: String,
    val color: CursorColor,
    val score: Int,
    val connected: Boolean,
    val ready: Boolean = false,
)

@Serializable
data class RoundGain(
    val playerId: String,
    val outcome: Outcome,
    val points: Int,
)

@Serializable
enum class JoinRefusal { NoRoom, Started, Full, BadName }

@Serializable
sealed interface ClientMessage {
    @Serializable
    @SerialName("host")
    data class Host(
        val unlocked: List<District>,
    ) : ClientMessage

    @Serializable
    @SerialName("settings")
    data class Settings(
        val settings: MatchSettings,
    ) : ClientMessage

    @Serializable
    @SerialName("join")
    data class Join(
        val playerId: String,
        val name: String,
        val color: CursorColor,
    ) : ClientMessage

    @Serializable
    @SerialName("ready")
    data object Ready : ClientMessage

    @Serializable
    @SerialName("start")
    data object Start : ClientMessage

    @Serializable
    @SerialName("playAgain")
    data object PlayAgain : ClientMessage

    @Serializable
    @SerialName("leave")
    data object Leave : ClientMessage

    @Serializable
    @SerialName("result")
    data class Result(
        val round: Int,
        val outcome: Outcome,
        val millisLeft: Long,
    ) : ClientMessage
}

@Serializable
sealed interface ServerMessage {
    @Serializable
    @SerialName("lobby")
    data class Lobby(
        val code: String,
        val settings: MatchSettings,
        val unlocked: List<District>,
        val players: List<PartyPlayer>,
        val started: Boolean,
    ) : ServerMessage

    @Serializable
    @SerialName("round")
    data class RoundStart(
        val round: Int,
        val settings: MatchSettings,
        val game: MicrogameId,
        val seed: Long,
        val inMillis: Long,
    ) : ServerMessage

    @Serializable
    @SerialName("progress")
    data class RoundProgress(
        val round: Int,
        val finished: Map<String, Outcome>,
    ) : ServerMessage

    @Serializable
    @SerialName("results")
    data class RoundResults(
        val round: Int,
        val rounds: Int,
        val game: MicrogameId,
        val gains: List<RoundGain>,
        val players: List<PartyPlayer>,
        val nextInMillis: Long,
    ) : ServerMessage {
        val last: Boolean
            get() = round + 1 >= rounds
    }

    @Serializable
    @SerialName("podium")
    data class Podium(
        val players: List<PartyPlayer>,
    ) : ServerMessage

    @Serializable
    @SerialName("refused")
    data class Refused(
        val reason: JoinRefusal,
    ) : ServerMessage

    @Serializable
    @SerialName("hostLeft")
    data object HostLeft : ServerMessage
}

object PartyJson {
    val json =
        Json {
            ignoreUnknownKeys = true
            classDiscriminator = "type"
        }

    fun encode(message: ServerMessage): String = json.encodeToString(ServerMessage.serializer(), message)

    fun encode(message: ClientMessage): String = json.encodeToString(ClientMessage.serializer(), message)

    fun decodeClient(text: String): ClientMessage? = decode(text, ClientMessage.serializer())

    fun decodeServer(text: String): ServerMessage? = decode(text, ServerMessage.serializer())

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
