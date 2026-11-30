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
            MicrogameId.PacketRush to listOf(1 to 12, 2 to 13),
            MicrogameId.Firewall to listOf(1 to 14),
            MicrogameId.LostPacket to listOf(1 to 15),
            MicrogameId.NameLookup to listOf(1 to 16),
            MicrogameId.TrafficJam to listOf(1 to 17, 1 to 43),
        )
    private val fragments = mapOf(District.SiliconStreet to 47, District.NetworkDocks to 49)
    private val hosts = mapOf(District.SiliconStreet to 35, District.NetworkDocks to 37)

    fun earned(save: SaveData): Set<Int> =
        buildSet {
            byClears.forEach { (id, rules) ->
                val count = save.clears[id] ?: 0
                rules.filter { (needed, _) -> count >= needed }.forEach { (_, card) -> add(card) }
            }
            fragments.filterKeys(save::cleared).values.forEach(::add)
            hosts.filterKeys { it in save.hostsMet }.values.forEach(::add)
        }
}
