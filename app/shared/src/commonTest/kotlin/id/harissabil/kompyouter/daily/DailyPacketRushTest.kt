package id.harissabil.kompyouter.daily

import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.microgames.PacketRushPlay
import id.harissabil.kompyouter.core.microgames.network.Cargo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DailyPacketRushTest {
    @Test
    fun portraitPacketRushAlwaysHasThreeHousesForEveryLetter() {
        Level.entries.forEach { level ->
            (0L until 50L).forEach { seed ->
                val started = Microgames.start(MicrogameId.PacketRush, seed, Tempo.forCleared(0), level)
                val round = assertIs<PacketRushPlay>(portraitStart(started)).round
                val original = assertIs<PacketRushPlay>(started).round
                assertEquals(3, round.houses.size)
                assertEquals(original.packets.size, round.packets.size)
                val marks = round.houses.map { it.mark }
                round.packets.forEach { packet ->
                    val cargo = packet.cargo
                    assertTrue(cargo !is Cargo.Letter || cargo.mark in marks, "seed $seed at $level")
                }
            }
        }
    }
}
