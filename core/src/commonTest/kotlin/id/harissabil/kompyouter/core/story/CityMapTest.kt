package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.progress.DistrictProgress
import id.harissabil.kompyouter.core.progress.SaveData
import kotlin.test.Test
import kotlin.test.assertEquals

class CityMapTest {
    private val built = setOf(District.NetworkDocks)

    private fun clearedSave(vararg districts: District) =
        SaveData(
            districts =
                districts.associateWith {
                    DistrictProgress(cleared = true)
                },
        )

    @Test
    fun unbuiltDistrictsAreCorruptedAndBuiltOnesOpenUntilCleared() {
        val fresh = SaveData()
        assertEquals(DistrictState.Open, CityMap.state(District.NetworkDocks, fresh, built))
        assertEquals(DistrictState.Corrupted, CityMap.state(District.SiliconStreet, fresh, built))
        assertEquals(
            DistrictState.Cleared,
            CityMap.state(District.NetworkDocks, clearedSave(District.NetworkDocks), built),
        )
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
