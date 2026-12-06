package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class NameLookupTest {
    private val slowest = Tempo.forCleared(0)

    private fun NameLookupRound.drop(
        row: PhonebookRow,
        from: ScenePoint = NameLookup.CARD_CENTER,
    ) = NameLookup.handle(this, Gesture.Swipe(from, ScenePoint(800f, row.centerY + 10f)))

    @Test
    fun draggingTheNameToItsRowWins() {
        val round = NameLookup.start(5, slowest, Level.One)
        assertEquals(Outcome.Won, NameLookup.outcome(round.drop(round.rows.first { it.name == round.target })))
    }

    @Test
    fun draggingToAnotherRowLoses() {
        val round = NameLookup.start(5, slowest, Level.Two)
        assertEquals(Outcome.Lost, NameLookup.outcome(round.drop(round.rows.first { it.name != round.target })))
    }

    @Test
    fun dragsThatMissTheCardOrTheBookChangeNothing() {
        val round = NameLookup.start(5, slowest, Level.Two)
        assertEquals(round, round.drop(round.rows.first(), from = ScenePoint(640f, 100f)))
        assertEquals(round, NameLookup.handle(round, Gesture.Swipe(NameLookup.CARD_CENTER, ScenePoint(500f, 600f))))
        assertEquals(Outcome.Lost, NameLookup.outcome(NameLookup.tick(round, slowest.microgameMillis)))
    }

    @Test
    fun levelThreeUsesLookalikeNames() {
        val round = NameLookup.start(5, slowest, Level.Three)
        assertEquals(
            4,
            round.rows
                .map { it.name }
                .toSet()
                .size,
        )
        assertTrue(round.rows.all { row -> row.name.zip(round.target).count { (a, b) -> a == b } >= 3 })
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(NameLookup.start(9, slowest, Level.Three), NameLookup.start(9, slowest, Level.Three))
        assertNotEquals(NameLookup.start(9, slowest, Level.One), NameLookup.start(13, slowest, Level.One))
    }

    @Test
    fun noTwoRowsShareAName() {
        Level.entries.forEach { level ->
            (0L until 200L).forEach { seed ->
                val names = NameLookup.start(seed, slowest, level).rows.map { it.name }
                assertEquals(names.size, names.toSet().size, "seed $seed at $level")
            }
        }
    }
}
