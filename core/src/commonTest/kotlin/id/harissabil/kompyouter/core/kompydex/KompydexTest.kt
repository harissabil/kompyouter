package id.harissabil.kompyouter.core.kompydex

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.progress.SaveCodec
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

    @Test
    fun everyCardSitsInExactlyOneTabAndHasDetails() {
        val placed = KompydexTab.entries.flatMap { it.cards }
        assertEquals(Kompydex.cards.map { it.number }.sorted(), placed.sorted())
        Kompydex.cards.forEach { assertTrue(it.number in Cards.details, "card ${it.number} has details") }
        assertEquals(listOf(19, 20, 21, 22, 23, 44, 50, 38), KompydexTab.Memory.cards.drop(1))
    }

    @Test
    fun kompyAndTheStoryCardsUnlockAfterThePrologueAndYouAfterTheTutorial() {
        val afterPrologue = SaveData().finishPrologue()
        assertTrue(afterPrologue.kompydex.containsAll(listOf(33, 53, 54)))
        assertTrue(34 !in afterPrologue.kompydex)
        assertTrue(34 in afterPrologue.finishTutorial().kompydex)
        val older = SaveCodec.encode(SaveData().meetHost(District.SiliconStreet))
        assertTrue(SaveCodec.decode(older).kompydex.containsAll(listOf(33, 34, 53, 54)))
    }

    @Test
    fun yousBioChangesOnceTheKernelIsCleared() {
        val before = Cards.detail(34, SaveData()) as CardDetail.Character
        val after = Cards.detail(34, SaveData().clearKernel()) as CardDetail.Character
        assertEquals("Small, brand new, and somehow always knows what to do.", before.bio)
        assertEquals("It was you all along. Yes, you.", after.bio)
    }

    @Test
    fun openingANewCardClearsItsSticker() {
        val save = SaveData().finishPrologue()
        assertEquals(setOf(33, 53, 54), save.newCards)
        assertEquals(setOf(53, 54), save.openCard(33).newCards)
    }
}
