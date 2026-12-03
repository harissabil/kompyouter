package id.harissabil.kompyouter.core.kompydex

import id.harissabil.kompyouter.core.game.District

enum class KompydexTab(
    val district: District?,
    val cards: List<Int>,
) {
    Silicon(District.SiliconStreet, (1..5) + listOf(41, 47, 35)),
    Os(District.OsDiner, (6..11) + listOf(42, 48, 36)),
    Network(District.NetworkDocks, (12..17) + listOf(43, 49, 37)),
    Memory(District.MemoryLane, (18..23) + listOf(44, 50, 38)),
    Code(District.CodeLibrary, (24..30) + listOf(45, 51, 39)),
    Cast(null, listOf(33, 34, 40)),
    Story(null, listOf(31, 32, 46, 52, 53, 54)),
    Remix(null, (55..62).toList()),
}
