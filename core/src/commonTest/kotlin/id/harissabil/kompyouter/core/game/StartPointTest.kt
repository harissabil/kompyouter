package id.harissabil.kompyouter.core.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StartPointTest {
    @Test
    fun aDistrictAndCheckpointParse() {
        assertEquals(StartPoint(District.NetworkDocks, Checkpoint.Boss), StartPoints.parse("docks:boss"))
        assertEquals(StartPoint(District.SiliconStreet, Checkpoint.Boss), StartPoints.parse(" Silicon:BOSS "))
    }

    @Test
    fun anythingElseIsIgnored() {
        listOf("", "docks", "docks:", "harbour:boss", "docks:phase9", "docks:boss:extra").forEach {
            assertNull(StartPoints.parse(it), it)
        }
    }
}
