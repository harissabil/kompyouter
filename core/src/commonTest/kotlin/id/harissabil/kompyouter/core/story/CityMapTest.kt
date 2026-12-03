package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.progress.DistrictProgress
import id.harissabil.kompyouter.core.progress.SaveData
import kotlin.test.Test
import kotlin.test.assertEquals

class CityMapTest {
    private val allBuilt = District.entries.toSet()

    private fun clearedSave(vararg districts: District) =
        SaveData(
            districts =
                districts.associateWith {
                    DistrictProgress(cleared = true)
                },
        )

    @Test
    fun unbuiltDistrictsStayCorruptedEvenWhenTheirTurnComes() {
        val docksOnly = setOf(District.SiliconStreet, District.OsDiner)
        val save = clearedSave(District.SiliconStreet, District.OsDiner)
        assertEquals(DistrictState.Corrupted, CityMap.state(District.NetworkDocks, save, docksOnly))
    }

    @Test
    fun districtsOpenOneAtATimeInStoryOrder() {
        val fresh = SaveData()
        assertEquals(
            listOf(DistrictState.Open) + List(4) { DistrictState.Corrupted },
            District.entries.map { CityMap.state(it, fresh, allBuilt) },
        )
        val twoCleared = clearedSave(District.SiliconStreet, District.OsDiner)
        assertEquals(
            listOf(
                DistrictState.Cleared,
                DistrictState.Cleared,
                DistrictState.Open,
                DistrictState.Corrupted,
                DistrictState.Corrupted,
            ),
            District.entries.map { CityMap.state(it, twoCleared, allBuilt) },
        )
    }

    @Test
    fun aDistrictClearedOutOfOrderStaysReplayable() {
        val skipped = clearedSave(District.SiliconStreet, District.CodeLibrary)
        assertEquals(DistrictState.Cleared, CityMap.state(District.CodeLibrary, skipped, allBuilt))
        assertEquals(DistrictState.Open, CityMap.state(District.OsDiner, skipped, allBuilt))
        assertEquals(DistrictState.Corrupted, CityMap.state(District.NetworkDocks, skipped, allBuilt))
    }

    @Test
    fun kompysLineFollowsTheLatestClearedDistrictInStoryOrder() {
        assertEquals("Start with Silicon Street. Bitsy is... loud. You'll see.", CityMap.kompyLine(SaveData()))
        assertEquals(
            "Three fragments. Pax says Glitch went toward Memory Lane.",
            CityMap.kompyLine(clearedSave(District.NetworkDocks)),
        )
        assertEquals(
            "Three fragments. Pax says Glitch went toward Memory Lane.",
            CityMap.kompyLine(clearedSave(District.OsDiner, District.NetworkDocks, District.SiliconStreet)),
        )
        assertEquals(
            "All five! Put them together and open the Kernel!",
            CityMap.kompyLine(clearedSave(*District.entries.toTypedArray())),
        )
    }

    @Test
    fun theHeaderCountsClearedDistricts() {
        assertEquals("0 of 5 districts back online", CityMap.backOnline(SaveData()))
        assertEquals(
            "2 of 5 districts back online",
            CityMap.backOnline(clearedSave(District.SiliconStreet, District.OsDiner)),
        )
    }
}
