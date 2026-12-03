package id.harissabil.kompyouter.core.party

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.story.Labels
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class PartyRoomTest {
    private val room =
        Party.open(
            "K7QX",
            seed = 42,
            ClientMessage.Host(rounds = 10, districts = listOf(District.SiliconStreet)),
        )

    private fun PartyRoom.with(vararg names: String): PartyRoom =
        names.foldIndexed(this) { index, current, name ->
            Party.join(current, ClientMessage.Join("p$index", name, CursorColor.Lime)).room
        }

    @Test
    fun playersJoinWithTrimmedNamesAndDistinctColours() {
        val joined = room.with("Rina", "  Bayu  ", "Dimas123456")
        assertEquals(listOf("Rina", "Bayu", "Dimas123"), joined.players.map { it.name })
        assertEquals(
            3,
            joined.players
                .map { it.color }
                .toSet()
                .size,
        )
    }

    @Test
    fun joiningIsRefusedWhenFullStartedOrNameless() {
        val full = room.with("a", "b", "c", "d", "e", "f", "g", "h")
        val refused =
            Party
                .join(full, ClientMessage.Join("p9", "late", CursorColor.Pink))
                .out
                .single()
                .message
        assertEquals(ServerMessage.Refused(JoinRefusal.Full), refused)
        val blank =
            Party
                .join(room, ClientMessage.Join("x", "   ", CursorColor.Pink))
                .out
                .single()
                .message
        assertEquals(ServerMessage.Refused(JoinRefusal.BadName), blank)
        val started = Party.start(room.with("Rina"), 0).room
        assertEquals(
            ServerMessage.Refused(JoinRefusal.Started),
            Party
                .join(started, ClientMessage.Join("new", "Sari", CursorColor.Pink))
                .out
                .single()
                .message,
        )
    }

    @Test
    fun aDroppedPlayerRejoinsMidMatchWithTheSameId() {
        val playing = Party.start(room.with("Rina", "Bayu"), 0).room
        val dropped = Party.leave(playing, "p1").room
        assertEquals(false, dropped.players.single { it.id == "p1" }.connected)
        val back = Party.join(dropped, ClientMessage.Join("p1", "Bayu", CursorColor.Pink)).room
        assertEquals(true, back.players.single { it.id == "p1" }.connected)
    }

    @Test
    fun aRoundStartsForEveryoneAndEndsWhenAllResultsAreIn() {
        val start = Party.start(room.with("Rina", "Bayu"), 1_000)
        val round = assertIs<ServerMessage.RoundStart>(start.out.single().message)
        assertEquals(Recipient.Everyone, start.out.single().to)
        assertTrue(round.game in Microgames.plans.getValue(District.SiliconStreet).pool)
        val first = Party.result(start.room, "p0", ClientMessage.Result(0, Outcome.Won, millisLeft = 4_000), 6_000)
        assertIs<PartyPhase.Playing>(first.room.phase)
        assertIs<ServerMessage.RoundProgress>(first.out.single().message)
        val second = Party.result(first.room, "p1", ClientMessage.Result(0, Outcome.Lost, millisLeft = 0), 7_000)
        val results = assertIs<ServerMessage.RoundResults>(second.out.last().message)
        assertEquals(listOf("p0", "p1"), results.gains.map { it.playerId })
        assertEquals(0, results.gains.last().points)
        assertTrue(results.players.single { it.id == "p0" }.score > 100)
    }

    @Test
    fun aPlayerWhoNeverAnswersScoresZeroWhenTheRoundTimesOut() {
        val start = Party.start(room.with("Rina", "Bayu"), 0).room
        val playing = assertIs<PartyPhase.Playing>(start.phase)
        val answered = Party.result(start, "p0", ClientMessage.Result(0, Outcome.Won, 1_000), 5_000).room
        assertIs<PartyPhase.Playing>(Party.tick(answered, playing.endsAtMillis - 1).room.phase)
        val ended = Party.tick(answered, playing.endsAtMillis)
        val results = assertIs<ServerMessage.RoundResults>(ended.out.single().message)
        assertEquals(RoundGain("p1", Outcome.Lost, 0), results.gains.last())
    }

    @Test
    fun resultsHoldFiveSecondsThenTheNextRoundStartsWithADifferentGame() {
        val start = Party.start(room.with("Rina"), 0).room
        val playing = assertIs<PartyPhase.Playing>(start.phase)
        val ended = Party.result(start, "p0", ClientMessage.Result(0, Outcome.Won, 1_000), 5_000).room
        assertIs<PartyPhase.Results>(Party.tick(ended, 5_000 + Party.RESULTS_MILLIS - 1).room.phase)
        val next = Party.tick(ended, 5_000 + Party.RESULTS_MILLIS)
        val round = assertIs<ServerMessage.RoundStart>(next.out.single().message)
        assertEquals(1, round.round)
        assertTrue(round.game != playing.game)
    }

    @Test
    fun scoringGivesOneHundredPlusUpToFourHundredForTimeLeft() {
        assertEquals(500, Party.score(Outcome.Won, 8_000, 8_000))
        assertEquals(300, Party.score(Outcome.Won, 4_000, 8_000))
        assertEquals(100, Party.score(Outcome.Won, 0, 8_000))
        assertEquals(0, Party.score(Outcome.Lost, 8_000, 8_000))
    }

    @Test
    fun tempoRisesEveryThreeRoundsUpToOnePointFiveAndTheSecondHalfIsLevelTwo() {
        assertEquals(
            listOf(1f, 1f, 1f, 1.25f, 1.25f, 1.25f, 1.5f, 1.5f, 1.5f, 1.5f),
            (0 until 10).map {
                Party.tempo(it).speed
            },
        )
        assertEquals(listOf(Level.One, Level.One, Level.Two, Level.Two), listOf(0, 4, 5, 9).map { Party.level(it, 10) })
    }

    @Test
    fun theSameRoomSeedGivesTheSameRoundsAndCodesUseNoLookalikes() {
        val other = Party.open("ABCD", seed = 42, ClientMessage.Host(10, listOf(District.SiliconStreet)))
        assertEquals((0 until 5).map { Party.game(room, it, null) }, (0 until 5).map { Party.game(other, it, null) })
        assertEquals(Party.roundSeed(room, 3), Party.roundSeed(other, 3))
        repeat(200) { seed ->
            val code = Party.newCode(Random(seed))
            assertEquals(4, code.length)
            assertTrue(code.none { it in "01IOL" }, code)
        }
    }

    @Test
    fun messagesSurviveTheWireAndBrokenInputIsRejected() {
        val message = ClientMessage.Join("p1", "Rina", CursorColor.Pink)
        assertEquals(message, PartyJson.decodeClient(PartyJson.encode(message)))
        val results = ServerMessage.RoundResults(0, 10, listOf(RoundGain("p1", Outcome.Won, 420)), emptyList())
        assertEquals(results, PartyJson.decodeServer(PartyJson.encode(results)))
        assertEquals(null, PartyJson.decodeClient("""{"type":"join","name":3}"""))
        assertEquals(null, PartyJson.decodeClient("not json"))
    }

    @Test
    fun aPlayerMarksThemselvesReadyInTheLobbyOnly() {
        val lobby = room.with("Rina", "Bayu")
        val ready = Party.ready(lobby, "p1")
        assertEquals(listOf(false, true), ready.room.players.map { it.ready })
        assertIs<ServerMessage.Lobby>(ready.out.single().message)
        val playing = Party.start(lobby, 0).room
        assertEquals(playing, Party.ready(playing, "p0").room)
    }

    @Test
    fun standingsReadNaturally() {
        assertEquals("1st place, 420 pts", Labels.Party.standing(1, 420))
        assertEquals("2nd place, 1,240 pts", Labels.Party.standing(2, 1_240))
        assertEquals("3rd place, 0 pts", Labels.Party.standing(3, 0))
        assertEquals("8th place, 12,000 pts", Labels.Party.standing(8, 12_000))
    }
}
