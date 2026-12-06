package id.harissabil.kompyouter.daily

import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.memory.Sweep
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DailyHeapTest {
    @Test
    fun sweepArrowsNeverCrossAndBoxesNeverShareASeat() {
        Level.entries.forEach { level ->
            (0L until 300L).forEach { seed ->
                val heap = Sweep.start(seed, Tempo.forCleared(0), level).heap
                val seats = portraitSeats(heap, Sweep.columnX)
                assertEquals(seats.size, seats.toSet().size, "seed $seed at $level")
                val edges =
                    heap.pointers.map { seats[it.from] to seats[it.to] }.map { (a, b) ->
                        if (a.y <
                            b.y
                        ) {
                            a to b
                        } else {
                            b to a
                        }
                    }
                edges.forEach { (upper, lower) ->
                    edges.forEach { (otherUpper, otherLower) ->
                        val sameBand = upper.y == otherUpper.y && lower.y == otherLower.y
                        assertTrue(
                            !sameBand || (upper.x - otherUpper.x) * (lower.x - otherLower.x) >= 0f,
                            "seed $seed at $level",
                        )
                    }
                }
            }
        }
    }
}
