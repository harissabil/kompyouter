package id.harissabil.kompyouter.core.kompydex

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.progress.SaveData

object Unlocks {
    private val byClears: Map<MicrogameId, List<Pair<Int, Int>>> =
        mapOf(
            MicrogameId.PacketRush to listOf(1 to 12, 2 to 13),
            MicrogameId.Firewall to listOf(1 to 14),
            MicrogameId.LostPacket to listOf(1 to 15),
            MicrogameId.NameLookup to listOf(1 to 16),
            MicrogameId.TrafficJam to listOf(1 to 17, 1 to 43),
        )
    private val fragments = mapOf(District.NetworkDocks to 49)
    private val hosts = mapOf(District.NetworkDocks to 37)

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
