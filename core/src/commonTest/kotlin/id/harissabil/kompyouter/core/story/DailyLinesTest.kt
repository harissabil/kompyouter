package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import kotlin.test.Test
import kotlin.test.assertEquals

class DailyLinesTest {
    @Test
    fun kompyHasItsOwnWinAndFailLineForEveryDistrict() {
        val lines = District.entries.flatMap { listOf(DailyLines.kompy(it, true), DailyLines.kompy(it, false)) }
        assertEquals(District.entries.size * 2, lines.toSet().size)
    }
}
