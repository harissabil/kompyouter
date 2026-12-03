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
        assertEquals(StartPoint.Kernel(phase = null), StartPoints.parse("kernel"))
        assertEquals(StartPoint.Kernel(phase = 2), StartPoints.parse("kernel:3"))
        assertEquals(StartPoint.Kernel(phase = 5), StartPoints.parse("kernel:6"))
        assertEquals(StartPoint.Ending, StartPoints.parse("ending"))
        assertEquals(StartPoint.Credits, StartPoints.parse("credits"))
        assertEquals(StartPoint.Remix, StartPoints.parse("remix"))
    }

    @Test
    fun anythingElseIsIgnored() {
        listOf(
            "",
            "docks",
            "docks:",
            "harbour:boss",
            "docks:phase9",
            "docks:boss:extra",
            "prologue:boss",
            "kernel:0",
            "kernel:7",
            "kernel:x",
        ).forEach {
            assertNull(StartPoints.parse(it), it)
        }
    }
}
