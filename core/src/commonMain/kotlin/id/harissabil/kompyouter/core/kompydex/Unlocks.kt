package id.harissabil.kompyouter.core.kompydex

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.progress.SaveData

object Unlocks {
    private val byClears: Map<MicrogameId, List<Pair<Int, Int>>> =
        mapOf(
            MicrogameId.BitFlip to listOf(1 to 1),
            MicrogameId.GateKeeper to listOf(1 to 2),
            MicrogameId.ClockTick to listOf(1 to 3),
            MicrogameId.PixelMix to listOf(1 to 4),
            MicrogameId.FullAdder to listOf(1 to 5, 1 to 41),
            MicrogameId.CoreJuggle to listOf(1 to 6, 2 to 7),
            MicrogameId.LockIt to listOf(1 to 8),
            MicrogameId.Interrupt to listOf(1 to 9),
            MicrogameId.Untangle to listOf(1 to 10),
            MicrogameId.DinnerRush to listOf(1 to 11, 1 to 42),
            MicrogameId.PacketRush to listOf(1 to 12, 2 to 13),
            MicrogameId.Firewall to listOf(1 to 14),
            MicrogameId.LostPacket to listOf(1 to 15),
            MicrogameId.NameLookup to listOf(1 to 16),
            MicrogameId.TrafficJam to listOf(1 to 17, 1 to 43),
            MicrogameId.Sweep to listOf(1 to 18, 2 to 19),
            MicrogameId.CacheCatch to listOf(1 to 20),
            MicrogameId.Defrag to listOf(1 to 21),
            MicrogameId.StackTower to listOf(1 to 22),
            MicrogameId.MemoryLeak to listOf(1 to 23, 1 to 44),
            MicrogameId.SameList to listOf(1 to 24, 2 to 25),
            MicrogameId.FindTheBug to listOf(1 to 26),
            MicrogameId.LoopCount to listOf(1 to 27),
            MicrogameId.MissingPiece to listOf(1 to 28),
            MicrogameId.InfiniteLoop to listOf(1 to 29, 1 to 45),
        )
    private val clearCards =
        mapOf(
            District.SiliconStreet to listOf(47),
            District.OsDiner to listOf(48),
            District.NetworkDocks to listOf(49),
            District.MemoryLane to listOf(50),
            District.CodeLibrary to listOf(51, 30, 52),
        )
    private val hosts =
        mapOf(
            District.SiliconStreet to 35,
            District.OsDiner to 36,
            District.NetworkDocks to 37,
            District.MemoryLane to 38,
            District.CodeLibrary to 39,
        )

    private val prologueCards = listOf(33, 53, 54)
    private val tutorialCards = listOf(34)
    private val kernelReachedCards = listOf(31, 40)
    private val kernelClearedCards = listOf(32, 46)

    val remixCards: List<Pair<Int, Int>> =
        listOf(4, 8, 12, 16, 20, 24, 28, 36).zip(55..62)

    fun nextRemixCard(best: Int): Int? = remixCards.firstOrNull { (needed, _) -> best < needed }?.first

    fun conceptOf(game: MicrogameId): Int? = byClears[game]?.firstOrNull()?.second

    fun conceptsOf(game: MicrogameId): List<Int> =
        byClears[game].orEmpty().map { it.second }.filter {
            it <=
                LAST_CONCEPT
        }

    const val LAST_CONCEPT = 30

    fun earned(save: SaveData): Set<Int> =
        buildSet {
            byClears.forEach { (id, rules) ->
                val count = save.clears[id] ?: 0
                rules.filter { (needed, _) -> count >= needed }.forEach { (_, card) -> add(card) }
            }
            clearCards
                .filterKeys(save::cleared)
                .values
                .flatten()
                .forEach(::add)
            hosts.filterKeys { it in save.hostsMet }.values.forEach(::add)
            if (save.prologueDone) addAll(prologueCards)
            if (save.tutorialDone) addAll(tutorialCards)
            if (save.kernelReached) addAll(kernelReachedCards)
            if (save.kernelCleared) addAll(kernelClearedCards)
            remixCards.filter { (needed, _) -> save.remixBest >= needed }.forEach { (_, card) -> add(card) }
        }
}
