package id.harissabil.kompyouter.core.progress

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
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
                    textSize = TextSize.Large,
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
    fun recordingARunKeepsTheBestScore() {
        val save = SaveData().recordRun(MicrogameId.PacketRush, 7).recordRun(MicrogameId.PacketRush, 3)
        assertEquals(7, save.highScores[MicrogameId.PacketRush])
        assertEquals(12, save.recordRun(MicrogameId.PacketRush, 12).highScores[MicrogameId.PacketRush])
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
}
