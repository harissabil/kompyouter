package id.harissabil.kompyouter.core.game

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StartPointTest {
    @Test
    fun aDistrictAndCheckpointParse() {
        assertEquals(StartPoint.Boss(District.NetworkDocks), StartPoints.parse("docks:boss"))
        assertEquals(StartPoint.Boss(District.SiliconStreet), StartPoints.parse(" Silicon:BOSS "))
        assertEquals(StartPoint.Intro(District.NetworkDocks), StartPoints.parse("docks:intro"))
        assertEquals(StartPoint.Outro(District.NetworkDocks), StartPoints.parse("docks:outro"))
    }

    @Test
    fun storyMomentsParse() {
        assertEquals(StartPoint.Prologue, StartPoints.parse("prologue"))
        assertEquals(StartPoint.Tutorial, StartPoints.parse("Tutorial"))
    }

    @Test
    fun anythingElseIsIgnored() {
        listOf("", "docks", "docks:", "harbour:boss", "docks:phase9", "docks:boss:extra", "prologue:boss").forEach {
            assertNull(StartPoints.parse(it), it)
        }
    }
}
