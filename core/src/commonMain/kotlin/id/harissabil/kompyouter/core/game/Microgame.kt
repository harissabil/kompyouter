package id.harissabil.kompyouter.core.game

interface Microgame<Round, Input> {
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
        input: Input,
    ): Round

    fun outcome(round: Round): Outcome?
}

enum class MicrogameId { PacketRush }

enum class District { SiliconStreet, OsDiner, NetworkDocks, MemoryLane, CodeLibrary }

enum class Outcome { Won, Lost }
