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
import id.harissabil.kompyouter.core.party.MatchSettings
import id.harissabil.kompyouter.core.party.Party
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.party.PartySpeed
import id.harissabil.kompyouter.core.party.ServerMessage
import id.harissabil.kompyouter.core.story.PartyLines
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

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
        val placesBefore: Map<String, Int>,
        val nextAtMillis: Long,
    ) : HostView

    data class Podium(
        val players: List<PartyPlayer>,
    ) : HostView
}

data class HostState(
    val view: HostView,
    val nowMillis: Long,
)

class PartyHostHolder(
    unlocked: List<District>,
) : ViewModel() {
    private val link = PartyLink(viewModelScope)
    private val mutableState = MutableStateFlow(HostState(HostView.Connecting, 0))
    val state: StateFlow<HostState> = mutableState.asStateFlow()
    private var players: List<PartyPlayer> = emptyList()
    private var previousLast: String? = null

    init {
        link.open("host", ClientMessage.Host(unlocked), ::onMessage) {
            mutableState.update { it.copy(view = HostView.Lost) }
        }
    }

    private fun onMessage(message: ServerMessage) {
        mutableState.update { state ->
            val view =
                when (message) {
                    is ServerMessage.Lobby -> {
                        players = message.players
                        if (!message.started) {
                            HostView.Lobby(message)
                        } else {
                            when (val current = state.view) {
                                is HostView.Round -> {
                                    current.copy(players = message.players)
                                }

                                is HostView.Results -> {
                                    val standings =
                                        current.results.players.map { player ->
                                            message.players.firstOrNull { it.id == player.id } ?: player
                                        }
                                    current.copy(results = current.results.copy(players = standings))
                                }

                                HostView.Connecting, HostView.Lost, is HostView.Lobby, is HostView.Podium -> {
                                    current
                                }
                            }
                        }
                    }

                    is ServerMessage.RoundStart -> {
                        if (message.round == 0) previousLast = null
                        HostView.Round(message, state.nowMillis + message.inMillis, players, emptyMap())
                    }

                    is ServerMessage.RoundProgress -> {
                        (state.view as? HostView.Round)?.copy(finished = message.finished) ?: state.view
                    }

                    is ServerMessage.RoundResults -> {
                        val before = Party.places(players)
                        val comment =
                            PartyLines.roundComment(
                                message.round,
                                message.rounds,
                                message.gains,
                                message.players,
                                previousLast,
                            )
                        previousLast = PartyLines.lastPlace(message.players)
                        players = message.players
                        HostView.Results(message, comment, before, state.nowMillis + message.nextInMillis)
                    }

                    is ServerMessage.Podium -> {
                        HostView.Podium(message.players)
                    }

                    is ServerMessage.Refused, ServerMessage.HostLeft -> {
                        state.view
                    }
                }
            state.copy(view = view)
        }
    }

    private fun changeSettings(change: (MatchSettings) -> MatchSettings) {
        val lobby = (mutableState.value.view as? HostView.Lobby)?.lobby ?: return
        link.send(ClientMessage.Settings(change(lobby.settings)))
    }

    fun onRounds(rounds: Int) = changeSettings { it.copy(rounds = rounds) }

    fun onSpeed(speed: PartySpeed) = changeSettings { it.copy(speed = speed) }

    fun onDistrict(district: District) =
        changeSettings { settings ->
            val districts =
                if (district in
                    settings.districts
                ) {
                    settings.districts - district
                } else {
                    settings.districts + district
                }
            settings.copy(districts = District.entries.filter { it in districts })
        }

    fun onFrame(nowMillis: Long) {
        mutableState.update { it.copy(nowMillis = nowMillis) }
    }

    fun onStart() {
        link.send(ClientMessage.Start)
    }

    fun onPlayAgain() {
        link.send(ClientMessage.PlayAgain)
    }

    fun onLeave() {
        link.leave()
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
        val settings: MatchSettings,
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
        val placesBefore: Map<String, Int>,
    ) : PhoneView

    data class Podium(
        val players: List<PartyPlayer>,
    ) : PhoneView
}

data class PhoneState(
    val view: PhoneView,
    val nowMillis: Long,
)

class PartyPhoneHolder(
    private val playerId: String,
    name: String,
    private val random: Random,
) : ViewModel() {
    private val link = PartyLink(viewModelScope)
    private val mutableState = MutableStateFlow(PhoneState(PhoneView.Form("", name, CursorColor.Lime, null), 0))
    val state: StateFlow<PhoneState> = mutableState.asStateFlow()
    private var players: List<PartyPlayer> = emptyList()
    private var joined: PhoneView.Form? = null

    fun onCode(code: String) =
        updateForm {
            it.copy(code = code.uppercase().filter(Char::isLetterOrDigit).take(CODE_LENGTH))
        }

    fun onName(name: String) = updateForm { it.copy(name = name.take(Party.NAME_LIMIT)) }

    fun onDice(): String {
        val name = (PartyLines.diceNames - (mutableState.value.view as? PhoneView.Form)?.name.orEmpty()).random(random)
        onName(name)
        return name
    }

    fun onColor(color: CursorColor) = updateForm { it.copy(color = color) }

    private fun updateForm(change: (PhoneView.Form) -> PhoneView.Form) {
        mutableState.update { state -> (state.view as? PhoneView.Form)?.let { state.copy(view = change(it)) } ?: state }
    }

    fun onJoin() {
        val form = mutableState.value.view as? PhoneView.Form ?: return
        if (form.code.length != CODE_LENGTH || form.name.isBlank()) return
        joined = form
        connect(form)
    }

    fun onRejoin() {
        joined?.let(::connect)
    }

    private fun connect(form: PhoneView.Form) {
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
                        val view = state.view
                        val inMatch = view is PhoneView.Playing || view is PhoneView.Results || view is PhoneView.Podium
                        if (message.started && inMatch) view else PhoneView.Lobby(message.players, message.settings)
                    }

                    is ServerMessage.RoundStart -> {
                        val speed = message.settings.speed
                        val level = Party.level(speed, message.round, message.settings.rounds)
                        val play =
                            Microgames.start(
                                message.game,
                                message.seed,
                                Party.tempo(speed, message.round),
                                level,
                            )
                        PhoneView.Playing(message, state.nowMillis + message.inMillis, play, outcome = null, players)
                    }

                    is ServerMessage.RoundResults -> {
                        val before = Party.places(players)
                        players = message.players
                        PhoneView.Results(message, before)
                    }

                    is ServerMessage.Podium -> {
                        PhoneView.Podium(message.players)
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

    fun onLeave() {
        link.leave()
    }

    private companion object {
        const val CODE_LENGTH = 4
    }
}
