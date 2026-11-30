package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.progress.SaveData

enum class DistrictState { Cleared, Open, Corrupted }

object CityMap {
    const val TITLE = "Story"
    const val CLEARED = "Cleared"
    const val CORRUPTED = "Corrupted"
    const val NEW = "New"
    const val BEST_RUNS = "Best runs"
    const val NO_RUN = "-"
    const val PLAY = "Play"
    val places = listOf("1st", "2nd", "3rd")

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

    fun name(district: District): String =
        when (district) {
            District.SiliconStreet -> "Silicon Street"
            District.OsDiner -> "OS Diner"
            District.NetworkDocks -> "Network Docks"
            District.MemoryLane -> "Memory Lane"
            District.CodeLibrary -> "Code Library"
        }

    fun hostedBy(district: District): String =
        "Hosted by " +
            when (district) {
                District.SiliconStreet -> "Bitsy"
                District.OsDiner -> "Sched"
                District.NetworkDocks -> "Pax"
                District.MemoryLane -> "Gary"
                District.CodeLibrary -> "Inter"
            }

    fun backOnline(save: SaveData): String =
        "${District.entries.count(save::cleared)} of ${District.entries.size} districts back online"

    fun state(
        district: District,
        save: SaveData,
        built: Set<District>,
    ): DistrictState =
        when {
            district !in built -> DistrictState.Corrupted
            save.cleared(district) -> DistrictState.Cleared
            else -> DistrictState.Open
        }

    fun kompyLine(save: SaveData): String =
        District.entries
            .lastOrNull(save::cleared)
            ?.let(clearedLines::getValue) ?: START
}
