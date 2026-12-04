package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.progress.SaveData

enum class DistrictState { Cleared, Open, Corrupted }

object CityMap {
    const val CORRUPTED_TAPPED = "That one's still locked. One district at a time!"
    private const val START = "Start with Silicon Street. Bitsy is... loud. You'll see."

    private val clearedLines =
        mapOf(
            District.SiliconStreet to "One fragment! Only four to go. The diner's next.",
            District.OsDiner to "Two! I can feel my brightness coming back.",
            District.NetworkDocks to "Three fragments. Pax says Glitch went toward Memory Lane.",
            District.MemoryLane to "Four! Gary smiled. I didn't know he could do that.",
            District.CodeLibrary to "All five! Put them together and open the Kernel!",
        )

    fun hostedBy(district: District): String =
        Labels.Map.hostedBy(
            when (district) {
                District.SiliconStreet -> "Bitsy"
                District.OsDiner -> "Sched"
                District.NetworkDocks -> "Pax"
                District.MemoryLane -> "Gary"
                District.CodeLibrary -> "Inter"
            },
        )

    fun backOnline(save: SaveData): String =
        Labels.Map.backOnline(District.entries.count(save::cleared), District.entries.size)

    fun state(
        district: District,
        save: SaveData,
        built: Set<District>,
    ): DistrictState =
        when {
            district !in built -> DistrictState.Corrupted
            save.cleared(district) -> DistrictState.Cleared
            District.entries.getOrNull(district.ordinal - 1)?.let(save::cleared) == false -> DistrictState.Corrupted
            else -> DistrictState.Open
        }

    fun kompyLine(save: SaveData): String =
        District.entries
            .lastOrNull(save::cleared)
            ?.let(clearedLines::getValue) ?: START
}
