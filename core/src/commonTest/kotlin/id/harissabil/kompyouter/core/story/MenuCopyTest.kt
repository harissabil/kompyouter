package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.kompydex.Kompydex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MenuCopyTest {
    @Test
    fun theKompydexTaglineCountsRealCards() {
        assertEquals("3 of 62 cards found", MenuCopy.kompydexTagline(found = 3, total = Kompydex.cards.size))
    }

    @Test
    fun theLockedRemixTipJoinsTheSixMenuTips() {
        assertEquals(7, MenuCopy.lockedRemixTips.size)
        assertTrue(MenuCopy.lockedRemixTips.last().startsWith("Remix opens once the whole city is back online."))
    }
}
