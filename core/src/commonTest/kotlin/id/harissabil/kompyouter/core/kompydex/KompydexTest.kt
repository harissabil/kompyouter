package id.harissabil.kompyouter.core.kompydex

import kotlin.test.Test
import kotlin.test.assertEquals

class KompydexTest {
    @Test
    fun cardsAreNumberedOneToSixtyTwoInOrder() {
        assertEquals((1..62).toList(), Kompydex.cards.map { it.number })
        assertEquals("Packets", Kompydex.cards[11].title)
    }
}
