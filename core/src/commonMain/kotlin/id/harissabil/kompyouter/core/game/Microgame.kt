package id.harissabil.kompyouter.core.game

interface Timed {
    val elapsedMillis: Long
    val durationMillis: Long
}

interface Microgame<Round : Timed> {
    val id: MicrogameId
    val district: District

    fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): Round

    fun tick(
        round: Round,
        elapsedMillis: Long,
    ): Round

    fun handle(
        round: Round,
        gesture: Gesture,
    ): Round

    fun outcome(round: Round): Outcome?
}

interface Rules<P : Timed> {
    fun start(
        id: MicrogameId,
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): P

    fun tick(
        play: P,
        elapsedMillis: Long,
    ): P

    fun handle(
        play: P,
        gesture: Gesture,
    ): P

    fun outcome(play: P): Outcome?
}

enum class MicrogameId {
    BitFlip,
    GateKeeper,
    ClockTick,
    PixelMix,
    FullAdder,
    CoreJuggle,
    LockIt,
    Interrupt,
    Untangle,
    DinnerRush,
    PacketRush,
    Firewall,
    LostPacket,
    NameLookup,
    TrafficJam,
    Sweep,
    CacheCatch,
    Defrag,
    StackTower,
    MemoryLeak,
    SameList,
    FindTheBug,
    LoopCount,
    MissingPiece,
    InfiniteLoop,
}

enum class District { SiliconStreet, OsDiner, NetworkDocks, MemoryLane, CodeLibrary }

enum class Outcome { Won, Lost }

data class DistrictPlan(
    val district: District,
    val pool: List<MicrogameId>,
    val boss: MicrogameId,
) {
    val games: List<MicrogameId>
        get() = pool + boss
}

enum class QuitTarget { Map, Gallery, Remix }

sealed interface RunMode {
    data object Story : RunMode

    data object Endless : RunMode

    data class Arcade(
        val game: MicrogameId,
    ) : RunMode

    data object Remix : RunMode

    val quitTarget: QuitTarget
        get() =
            when (this) {
                Story, Endless -> QuitTarget.Map
                is Arcade -> QuitTarget.Gallery
                Remix -> QuitTarget.Remix
            }
}
