package id.harissabil.kompyouter.party

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.party.ClientMessage
import id.harissabil.kompyouter.core.party.CursorColor
import id.harissabil.kompyouter.core.party.JoinRefusal
import id.harissabil.kompyouter.core.party.Party
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.party.ServerMessage
import id.harissabil.kompyouter.core.story.PartyLines
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

sealed interface HostView {
    data object Connecting : HostView

    data object Lost : HostView

    data class Lobby(
        val lobby: ServerMessage.Lobby,
    ) : HostView

    data class Round(
        val start: ServerMessage.RoundStart,
        val startsAtMillis: Long,
        val players: List<PartyPlayer>,
        val finished: Map<String, Outcome>,
    ) : HostView

    data class Results(
        val results: ServerMessage.RoundResults,
        val comment: String,
    ) : HostView
}

data class HostState(
    val view: HostView,
    val nowMillis: Long,
)

class PartyHostHolder(
    districts: List<District>,
) : ViewModel() {
    private val link = PartyLink(viewModelScope)
    private val mutableState = MutableStateFlow(HostState(HostView.Connecting, 0))
    val state: StateFlow<HostState> = mutableState.asStateFlow()
    private var players: List<PartyPlayer> = emptyList()

    init {
        link.open("host", ClientMessage.Host(DEFAULT_ROUNDS, districts), ::onMessage) {
            mutableState.update { it.copy(view = HostView.Lost) }
        }
    }

    private fun onMessage(message: ServerMessage) {
        mutableState.update { state ->
            val view =
                when (message) {
                    is ServerMessage.Lobby -> {
                        players = message.players
                        when (val current = state.view) {
                            is HostView.Round -> current.copy(players = message.players)
                            is HostView.Results -> current
                            HostView.Connecting, HostView.Lost, is HostView.Lobby -> HostView.Lobby(message)
                        }
                    }

                    is ServerMessage.RoundStart -> {
                        HostView.Round(message, state.nowMillis + message.inMillis, players, emptyMap())
                    }

                    is ServerMessage.RoundProgress -> {
                        (state.view as? HostView.Round)?.copy(finished = message.finished) ?: state.view
                    }

                    is ServerMessage.RoundResults -> {
                        players = message.players
                        HostView.Results(
                            message,
                            PartyLines.roundComment(message.round, message.gains, message.players),
                        )
                    }

                    is ServerMessage.Refused, ServerMessage.HostLeft -> {
                        state.view
                    }
                }
            state.copy(view = view)
        }
    }

    fun onFrame(nowMillis: Long) {
        mutableState.update { it.copy(nowMillis = nowMillis) }
    }

    fun onStart() {
        link.send(ClientMessage.Start)
    }

    override fun onCleared() {
        link.close()
    }

    private companion object {
        const val DEFAULT_ROUNDS = 10
    }
}

sealed interface PhoneView {
    data class Form(
        val code: String,
        val name: String,
        val color: CursorColor,
        val refusal: JoinRefusal?,
    ) : PhoneView

    data object Connecting : PhoneView

    data object Lost : PhoneView

    data object HostLeft : PhoneView

    data class Lobby(
        val players: List<PartyPlayer>,
        val rounds: Int,
    ) : PhoneView

    data class Playing(
        val start: ServerMessage.RoundStart,
        val startsAtMillis: Long,
        val play: MicrogamePlay<*>,
        val outcome: Outcome?,
        val players: List<PartyPlayer>,
    ) : PhoneView

    data class Results(
        val results: ServerMessage.RoundResults,
    ) : PhoneView
}

data class PhoneState(
    val view: PhoneView,
    val nowMillis: Long,
)

class PartyPhoneHolder(
    private val playerId: String,
    name: String,
) : ViewModel() {
    private val link = PartyLink(viewModelScope)
    private val mutableState = MutableStateFlow(PhoneState(PhoneView.Form("", name, CursorColor.Lime, null), 0))
    private var players: List<PartyPlayer> = emptyList()
    val state: StateFlow<PhoneState> = mutableState.asStateFlow()

    fun onCode(code: String) =
        updateForm {
            it.copy(code = code.uppercase().filter(Char::isLetterOrDigit).take(CODE_LENGTH))
        }

    fun onName(name: String) = updateForm { it.copy(name = name.take(Party.NAME_LIMIT)) }

    fun onColor(color: CursorColor) = updateForm { it.copy(color = color) }

    private fun updateForm(change: (PhoneView.Form) -> PhoneView.Form) {
        mutableState.update { state -> (state.view as? PhoneView.Form)?.let { state.copy(view = change(it)) } ?: state }
    }

    fun onJoin() {
        val form = mutableState.value.view as? PhoneView.Form ?: return
        if (form.code.length != CODE_LENGTH || form.name.isBlank()) return
        mutableState.update { it.copy(view = PhoneView.Connecting) }
        link.open(form.code, ClientMessage.Join(playerId, form.name.trim(), form.color), { onMessage(it, form) }) {
            mutableState.update { state ->
                when (state.view) {
                    PhoneView.HostLeft, is PhoneView.Form -> state
                    else -> state.copy(view = PhoneView.Lost)
                }
            }
        }
    }

    private fun onMessage(
        message: ServerMessage,
        form: PhoneView.Form,
    ) {
        mutableState.update { state ->
            val view =
                when (message) {
                    is ServerMessage.Lobby -> {
                        players = message.players
                        if (state.view is PhoneView.Playing ||
                            state.view is PhoneView.Results
                        ) {
                            state.view
                        } else {
                            PhoneView.Lobby(message.players, message.rounds)
                        }
                    }

                    is ServerMessage.RoundStart -> {
                        val play =
                            Microgames.start(
                                message.game,
                                message.seed,
                                Party.tempo(message.round),
                                Party.level(message.round, message.rounds),
                            )
                        PhoneView.Playing(message, state.nowMillis + message.inMillis, play, outcome = null, players)
                    }

                    is ServerMessage.RoundResults -> {
                        players = message.players
                        PhoneView.Results(message)
                    }

                    is ServerMessage.Refused -> {
                        form.copy(refusal = message.reason)
                    }

                    ServerMessage.HostLeft -> {
                        PhoneView.HostLeft
                    }

                    is ServerMessage.RoundProgress -> {
                        state.view
                    }
                }
            state.copy(view = view)
        }
    }

    fun onReady() {
        link.send(ClientMessage.Ready)
    }

    fun onFrame(nowMillis: Long) {
        mutableState.update { state ->
            val playing = state.view as? PhoneView.Playing
            if (playing == null || playing.outcome != null ||
                nowMillis < playing.startsAtMillis
            ) {
                return@update state.copy(nowMillis = nowMillis)
            }
            val play = Microgames.tick(playing.play, nowMillis - playing.startsAtMillis)
            val outcome = Microgames.outcome(play)
            if (outcome != null) {
                link.send(ClientMessage.Result(playing.start.round, outcome, play.durationMillis - play.elapsedMillis))
            }
            state.copy(view = playing.copy(play = play, outcome = outcome), nowMillis = nowMillis)
        }
    }

    fun onGesture(gesture: Gesture) {
        mutableState.update { state ->
            val playing = state.view as? PhoneView.Playing
            if (playing == null || playing.outcome != null ||
                state.nowMillis < playing.startsAtMillis
            ) {
                return@update state
            }
            state.copy(view = playing.copy(play = Microgames.handle(playing.play, gesture)))
        }
    }

    override fun onCleared() {
        link.close()
    }

    private companion object {
        const val CODE_LENGTH = 4
    }
}
