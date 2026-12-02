package id.harissabil.kompyouter.core.kompydex

import id.harissabil.kompyouter.core.progress.SaveData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KompydexTest {
    @Test
    fun cardsAreNumberedOneToSixtyTwoInOrder() {
        assertEquals((1..62).toList(), Kompydex.cards.map { it.number })
        assertEquals("Packets", Kompydex.cards[11].title)
    }

    @Test
    fun theKernelUnlocksItsCardsWhenReachedAndWhenBeaten() {
        val reached = SaveData().reachKernel()
        assertTrue(reached.kompydex.containsAll(listOf(31, 40)))
        assertTrue(32 !in reached.kompydex && 46 !in reached.kompydex)
        assertTrue(reached.clearKernel().kompydex.containsAll(listOf(31, 32, 40, 46)))
        listOf(31, 32, 40, 46, 52).forEach { assertTrue(it in Cards.details, "card $it has details") }
    }
}
