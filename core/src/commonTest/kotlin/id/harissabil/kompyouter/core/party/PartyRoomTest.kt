package id.harissabil.kompyouter.core.party

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.PartyLines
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
            ClientMessage.Host(listOf(District.SiliconStreet)),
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
    fun leavingTheLobbyOnPurposeRemovesThePlayerAtOnce() {
        val left = Party.leave(room.with("Rina", "Bayu"), "p1")
        assertEquals(listOf("Rina"), left.room.players.map { it.name })
        assertEquals(left.room.lobby, left.out.single().message)
    }

    @Test
    fun aPlayerWhoDropsInTheLobbyStaysGreyedForThirtySecondsThenGoes() {
        val dropped = Party.drop(room.with("Rina", "Bayu"), "p1", nowMillis = 1_000).room
        assertEquals(false, dropped.players.single { it.id == "p1" }.connected)
        val waiting = Party.tick(dropped, 1_000 + Party.REJOIN_MILLIS - 1)
        assertEquals(dropped, waiting.room)
        assertTrue(waiting.out.isEmpty())
        val gone = Party.tick(dropped, 1_000 + Party.REJOIN_MILLIS)
        assertEquals(listOf("Rina"), gone.room.players.map { it.name })
        assertEquals(gone.room.lobby, gone.out.single().message)
    }

    @Test
    fun aPlayerWhoRejoinsTheLobbyInTimeIsKept() {
        val dropped = Party.drop(room.with("Rina", "Bayu"), "p1", nowMillis = 0).room
        val back = Party.join(dropped, ClientMessage.Join("p1", "Bayu", CursorColor.Pink)).room
        val later = Party.tick(back, Party.REJOIN_MILLIS * 2).room
        assertEquals(listOf(true, true), later.players.map { it.connected })
    }

    @Test
    fun aPlayerWhoDropsMidMatchKeepsTheirScoreUntilThePodium() {
        val playing = Party.start(room.with("Rina", "Bayu"), 0).room
        val round = playing.phase as PartyPhase.Playing
        val won = Party.result(playing, "p1", ClientMessage.Result(0, Outcome.Won, 1_000), 100).room
        val dropped = Party.drop(won, "p1", nowMillis = 200).room
        val ended = Party.tick(dropped, round.endsAtMillis).room
        val bayu = ended.players.single { it.id == "p1" }
        assertEquals(false, bayu.connected)
        assertTrue(bayu.score > 0)
        val muchLater = Party.tick(ended, round.endsAtMillis + Party.REJOIN_MILLIS).room
        assertEquals(bayu, muchLater.players.single { it.id == "p1" })
    }

    @Test
    fun theLobbyMessageSaysWhetherAMatchIsOn() {
        val lobby = room.with("Rina")
        assertEquals(false, lobby.lobby.started)
        assertEquals(
            true,
            Party
                .start(lobby, 0)
                .room.lobby.started,
        )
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
    fun speedPresetsSetTheTempoRangeAndLevels() {
        fun speeds(speed: PartySpeed) = (0 until 10).map { Party.tempo(speed, it).speed }
        assertEquals(listOf(1f, 1f, 1f, 1.25f, 1.25f, 1.25f, 1.5f, 1.5f, 1.5f, 1.5f), speeds(PartySpeed.Chill))
        assertEquals(
            listOf(1.25f, 1.25f, 1.25f, 1.5f, 1.5f, 1.5f, 1.75f, 1.75f, 1.75f, 1.75f),
            speeds(PartySpeed.Normal),
        )
        assertEquals(listOf(1.5f, 1.5f, 1.5f, 1.75f, 1.75f, 1.75f, 2f, 2f, 2f, 2f), speeds(PartySpeed.Spicy))
        assertEquals(
            listOf(Level.One, Level.One, Level.Two, Level.Two),
            listOf(0, 4, 5, 9).map {
                Party.level(PartySpeed.Chill, it, 10)
            },
        )
        assertEquals(
            listOf(Level.One, Level.One, Level.Two, Level.Two),
            listOf(0, 1, 2, 9).map {
                Party.level(PartySpeed.Normal, it, 10)
            },
        )
        assertEquals(
            listOf(Level.Two, Level.Two, Level.Three, Level.Three),
            listOf(0, 6, 7, 9).map {
                Party.level(PartySpeed.Spicy, it, 10)
            },
        )
    }

    @Test
    fun theSameRoomSeedGivesTheSameRoundsAndCodesUseNoLookalikes() {
        val other = Party.open("ABCD", seed = 42, ClientMessage.Host(listOf(District.SiliconStreet)))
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
        val results =
            ServerMessage.RoundResults(
                0,
                10,
                MicrogameId.BitFlip,
                listOf(RoundGain("p1", Outcome.Won, 420)),
                emptyList(),
                5_000,
            )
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
        assertEquals("1st place · +420 · 420 pts", Labels.Party.roundStanding(1, 420, 420))
        assertEquals("2nd place · +0 · 1,240 pts", Labels.Party.roundStanding(2, 0, 1_240))
        assertEquals("3rd place · +100 · 0 pts", Labels.Party.roundStanding(3, 100, 0))
        assertEquals("You placed 11th!", Labels.Party.placed(11))
        assertEquals("12,000", Labels.Party.total(12_000))
    }

    private fun PartyRoom.playOut(nowMillis: Long): Step {
        var step = Party.start(this, nowMillis)
        var now = nowMillis
        while (step.room.phase != PartyPhase.Podium) {
            now += 1_000
            val phase = step.room.phase
            step =
                if (phase is PartyPhase.Playing && now >= phase.startsAtMillis) {
                    step.room.players.fold(Step(step.room, emptyList())) { current, player ->
                        Party.result(
                            current.room,
                            player.id,
                            ClientMessage.Result(phase.round, Outcome.Won, 1_000),
                            now,
                        )
                    }
                } else {
                    Party.tick(step.room, now)
                }
        }
        return step
    }

    @Test
    fun theLastResultsCountDownToThePodiumAndPlayAgainReturnsToTheLobbyReady() {
        val five =
            Party
                .settings(
                    room.with("Rina", "Bayu"),
                    MatchSettings(5, PartySpeed.Chill, listOf(District.SiliconStreet)),
                ).room
        val podium = five.playOut(0)
        assertIs<ServerMessage.Podium>(podium.out.single().message)
        val again = Party.playAgain(podium.room)
        assertEquals(PartyPhase.Lobby, again.room.phase)
        assertEquals(listOf(0, 0), again.room.players.map { it.score })
        assertTrue(again.room.players.all { it.ready })
        assertEquals(5, again.room.settings.rounds)
        val late =
            Party
                .join(podium.room, ClientMessage.Join("new", "Sari", CursorColor.Pink))
                .out
                .single()
                .message
        assertEquals(ServerMessage.Refused(JoinRefusal.Started), late)
        assertIs<ServerMessage.Lobby>(
            Party
                .join(again.room, ClientMessage.Join("new", "Sari", CursorColor.Pink))
                .out
                .single()
                .message,
        )
    }

    @Test
    fun resultsAlwaysCarryACountdownAndKnowWhenTheyAreTheLast() {
        val one =
            Party
                .settings(
                    room.with("Rina"),
                    MatchSettings(5, PartySpeed.Normal, listOf(District.SiliconStreet)),
                ).room
        val started = Party.start(one, 0).room
        val message =
            Party
                .result(started, "p0", ClientMessage.Result(0, Outcome.Won, 1_000), 4_000)
                .out
                .last()
                .message
        val results = assertIs<ServerMessage.RoundResults>(message)
        assertEquals(Party.RESULTS_MILLIS, results.nextInMillis)
        assertEquals(false, results.last)
        assertEquals(true, results.copy(round = 4).last)
    }

    @Test
    fun settingsOnlyChangeInTheLobbyAndKeepAtLeastOneUnlockedDistrict() {
        val host = Party.open("ABCD", 1, ClientMessage.Host(listOf(District.SiliconStreet, District.OsDiner)))
        assertEquals(
            MatchSettings(10, PartySpeed.Normal, listOf(District.SiliconStreet, District.OsDiner)),
            host.settings,
        )
        val picked =
            Party
                .settings(
                    host,
                    MatchSettings(15, PartySpeed.Spicy, listOf(District.OsDiner, District.CodeLibrary)),
                ).room
        assertEquals(MatchSettings(15, PartySpeed.Spicy, listOf(District.OsDiner)), picked.settings)
        assertEquals(picked, Party.settings(picked, MatchSettings(15, PartySpeed.Spicy, emptyList())).room)
        assertEquals(picked, Party.settings(picked, MatchSettings(7, PartySpeed.Spicy, listOf(District.OsDiner))).room)
        val playing = Party.start(picked.with("Rina"), 0)
        assertEquals(
            playing.room,
            Party.settings(playing.room, MatchSettings(5, PartySpeed.Chill, listOf(District.OsDiner))).room,
        )
        val round = assertIs<ServerMessage.RoundStart>(playing.out.single().message)
        assertEquals(PartySpeed.Spicy, round.settings.speed)
        assertTrue(round.game in Microgames.plans.getValue(District.OsDiner).pool)
    }

    @Test
    fun tiesSharePlacesAndNamesStayUnique() {
        val players =
            listOf(300, 500, 300, 100).mapIndexed {
                index,
                score,
                ->
                PartyPlayer("p$index", "n$index", CursorColor.Lime, score, true)
            }
        assertEquals(mapOf("p0" to 2, "p1" to 1, "p2" to 2, "p3" to 4), Party.places(players))
        assertEquals("Rina2", Party.uniqueName("Rina", setOf("Rina")))
        assertEquals("Spaceba2", Party.uniqueName("Spacebar", PartyLines.diceNames.toSet()))
        assertEquals("Bitbot", Party.uniqueName("Pixel", setOf("Pixel")))
        assertEquals(listOf("Rina", "Rina2"), room.with("Rina", "Rina").players.map { it.name })
    }

    private fun standings(vararg scores: Pair<String, Int>) =
        scores.map { (name, score) -> PartyPlayer(name.lowercase(), name, CursorColor.Lime, score, true) }

    @Test
    fun aPhoneShowsTheGapToTheNearestPlayerAheadOrBehind() {
        val players = standings("Dongle" to 733, "Rina" to 613, "Sari" to 533, "Bayu" to 533)
        assertEquals(ScoreGap.Ahead(120, "Rina"), Party.gap(players, "dongle"))
        assertEquals(ScoreGap.Behind(120, "Dongle"), Party.gap(players, "rina"))
        assertEquals(ScoreGap.Behind(80, "Rina"), Party.gap(players, "sari"))
        assertEquals(ScoreGap.Behind(80, "Rina"), Party.gap(players, "bayu"))
        assertEquals("120 ahead of Rina", Labels.Party.gap(ScoreGap.Ahead(120, "Rina")))
        assertEquals("1,200 behind Sari", Labels.Party.gap(ScoreGap.Behind(1200, "Sari")))
    }

    @Test
    fun aGapNeedsSomeoneWithADifferentScore() {
        assertEquals(null, Party.gap(standings("Solo" to 400), "solo"))
        assertEquals(null, Party.gap(standings("A" to 0, "B" to 0), "a"))
    }

    @Test
    fun placeChangesReadAsUpOrDown() {
        assertEquals(
            listOf("up 1 place", "up 3 places", "down 1 place", "down 2 places"),
            listOf(1, 3, -1, -2).map(Labels.Party::placeChange),
        )
        assertEquals(listOf("1st", "2nd", "3rd", "4th", "8th"), listOf(1, 2, 3, 4, 8).map(Labels.Party::ordinal))
    }
}
