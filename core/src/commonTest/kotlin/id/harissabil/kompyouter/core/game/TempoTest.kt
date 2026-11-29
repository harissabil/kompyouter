package id.harissabil.kompyouter.core.game

import kotlin.test.Test
import kotlin.test.assertEquals

class TempoTest {
    @Test
    fun tempoRisesOneStepEveryFourClears() {
        assertEquals(listOf(1, 1, 2, 2, 3, 5, 6), listOf(0, 3, 4, 7, 8, 16, 20).map { Tempo.forCleared(it).step })
    }

    @Test
    fun microgameTimeShrinksWithTempoAndStopsAtFourSeconds() {
        assertEquals(
            listOf(8_000L, 6_400L, 5_333L, 4_571L, 4_000L, 4_000L),
            listOf(0, 4, 8, 12, 16, 40).map { Tempo.forCleared(it).microgameMillis },
        )
    }

    @Test
    fun levelRisesAtEightAndSixteenClears() {
        assertEquals(
            listOf(Level.One, Level.One, Level.Two, Level.Two, Level.Three),
            listOf(0, 7, 8, 15, 16).map { Level.forCleared(it) },
        )
    }
}
