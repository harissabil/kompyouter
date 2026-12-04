package id.harissabil.kompyouter.core.progress

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.RunMode
import kotlin.test.Test
import kotlin.test.assertEquals

class SaveCodecTest {
    private val played =
        SaveData(
            districts = mapOf(District.NetworkDocks to DistrictProgress(cleared = true, bestRuns = listOf(14, 9))),
            kompydex = setOf(12, 13, 37),
            highScores = mapOf(MicrogameId.PacketRush to 9),
            settings =
                Settings(
                    musicVolume = 0.3f,
                    effectsVolume = 0.5f,
                    vibration = false,
                    reduceMotion = true,
                ),
        )

    @Test
    fun aSaveRoundTripsThroughJson() {
        assertEquals(played, SaveCodec.decode(SaveCodec.encode(played)))
    }

    @Test
    fun noSaveYetGivesAFreshSave() {
        assertEquals(SaveData(), SaveCodec.decode(null))
        assertEquals(SaveData(), SaveCodec.decode(""))
    }

    @Test
    fun brokenDataGivesAFreshSave() {
        assertEquals(SaveData(), SaveCodec.decode("{not json"))
        assertEquals(SaveData(), SaveCodec.decode("""{"version":1,"highScores":{"NotAGame":3}}"""))
        assertEquals(SaveData(), SaveCodec.decode("""{"version":1,"settings":{"vibration":"maybe"}}"""))
    }

    @Test
    fun aSaveFromAnotherVersionGivesAFreshSave() {
        val future = SaveCodec.encode(played).replace("\"version\":1", "\"version\":99")
        assertEquals(SaveData(), SaveCodec.decode(future))
    }

    @Test
    fun missingFieldsTakeTheirDefaultsAndUnknownFieldsAreIgnored() {
        val decoded = SaveCodec.decode("""{"version":1,"kompydex":[1],"somethingNew":true}""")
        assertEquals(SaveData(kompydex = setOf(1)), decoded)
    }

    @Test
    fun endingARunCountsWinsClearsTheDistrictAndUnlocksCards() {
        val docks = District.NetworkDocks
        val met = SaveData().meetHost(docks)
        assertEquals(setOf(37), met.kompydex)
        val first =
            met.recordRunEnd(
                docks,
                RunMode.Story,
                5,
                listOf(MicrogameId.PacketRush, MicrogameId.Firewall),
                listOf(MicrogameId.PacketRush, MicrogameId.Firewall),
                stageCleared = false,
            )
        assertEquals(setOf(37, 12, 14), first.kompydex)
        assertEquals(false, first.cleared(docks))
        val second =
            first.recordRunEnd(
                docks,
                RunMode.Story,
                13,
                listOf(MicrogameId.PacketRush, MicrogameId.TrafficJam),
                listOf(MicrogameId.PacketRush, MicrogameId.TrafficJam),
                stageCleared = true,
            )
        assertEquals(setOf(37, 12, 13, 14, 17, 43, 49), second.kompydex)
        assertEquals(2, second.clears[MicrogameId.PacketRush])
        assertEquals(true, second.cleared(docks))
        assertEquals(emptyList(), second.districts.getValue(docks).bestRuns)
    }

    @Test
    fun onlyEndlessRunsCountAsBestRuns() {
        val docks = District.NetworkDocks
        val story = SaveData().recordRunEnd(docks, RunMode.Story, 12, emptyList(), emptyList(), stageCleared = true)
        val endless = story.recordRunEnd(docks, RunMode.Endless, 20, emptyList(), emptyList(), stageCleared = false)
        assertEquals(emptyList(), story.districts.getValue(docks).bestRuns)
        assertEquals(listOf(20), endless.districts.getValue(docks).bestRuns)
    }

    @Test
    fun aDistrictKeepsItsThreeBestRunsHighestFirstAndIgnoresEmptyRuns() {
        val save =
            listOf(4, 0, 14, 9, 2, 11).fold(SaveData()) { saved, cleared ->
                saved.recordDistrictRun(District.NetworkDocks, cleared)
            }
        assertEquals(listOf(14, 11, 9), save.districts.getValue(District.NetworkDocks).bestRuns)
        assertEquals(SaveData(), SaveData().recordDistrictRun(District.OsDiner, 0))
    }

    @Test
    fun startingTheStoryIsRemembered() {
        val started = SaveData().startStory()
        assertEquals(true, SaveCodec.decode(SaveCodec.encode(started)).storyStarted)
        assertEquals(false, SaveData().storyStarted)
    }

    @Test
    fun anOlderSaveWithTheRemovedTextSizeSettingStillLoads() {
        val old = """{"version":1,"settings":{"musicVolume":0.3,"textSize":"Large"}}"""
        assertEquals(0.3f, SaveCodec.decode(old).settings.musicVolume)
    }

    @Test
    fun erasingForgetsAllProgressButKeepsSettingsAndPartyIdentity() {
        val identified = played.copy(partyPlayerId = "p1", partyName = "Rina", remixBest = 12, kernelCleared = true)
        val erased = identified.erased()
        assertEquals(SaveData(settings = played.settings, partyPlayerId = "p1", partyName = "Rina"), erased)
    }
}
