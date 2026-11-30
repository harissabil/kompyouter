package id.harissabil.kompyouter.microgames

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.FirewallPlay
import id.harissabil.kompyouter.core.microgames.LostPacketPlay
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.NameLookupPlay
import id.harissabil.kompyouter.core.microgames.PacketRushPlay
import id.harissabil.kompyouter.core.microgames.TrafficJamPlay
import id.harissabil.kompyouter.core.microgames.network.Cargo
import id.harissabil.kompyouter.core.microgames.network.Flight
import id.harissabil.kompyouter.core.microgames.network.Incoming
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.Visitor
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Viewport

fun DrawScope.drawMicrogame(
    play: MicrogamePlay<*>,
    viewport: Viewport,
    effectsMillis: Long,
    drag: Drag?,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    when (play) {
        is PacketRushPlay -> drawPacketRush(play.round, viewport.screen, effectsMillis, reduceMotion)
        is FirewallPlay -> drawFirewall(play.round, viewport.screen, effectsMillis, reduceMotion)
        is LostPacketPlay -> drawLostPacket(play.round, viewport.screen, measurer, type)
        is NameLookupPlay -> drawNameLookup(play.round, viewport.screen, drag, measurer, type)
        is TrafficJamPlay -> drawTrafficJam(play.round, viewport, effectsMillis, measurer, type, reduceMotion)
    }
}

data class Tally(
    val good: Int,
    val bad: Int,
)

fun MicrogamePlay<*>.tally(): Tally =
    when (this) {
        is PacketRushPlay -> {
            val delivered = round.packets.filterIsInstance<Packet.Delivered>()
            Tally(delivered.count { it.correct }, delivered.count { !it.correct })
        }

        is FirewallPlay -> {
            Tally(round.incoming.count(::blockedSpiky), round.incoming.count(::firewallMistake))
        }

        is LostPacketPlay -> {
            Tally(round.resent.size, if (round.wrongTap == null) 0 else 1)
        }

        is NameLookupPlay -> {
            val chosen = round.chosen
            when {
                chosen == null -> Tally(0, 0)
                chosen.name == round.target -> Tally(1, 0)
                else -> Tally(0, 1)
            }
        }

        is TrafficJamPlay -> {
            Tally(round.packets.count(::jamSuccess), round.wrong)
        }
    }

private fun blockedSpiky(packet: Incoming): Boolean = packet.visitor is Visitor.Spiky && packet.flight is Flight.Blocked

private fun firewallMistake(packet: Incoming): Boolean =
    when (packet.visitor) {
        is Visitor.Friend -> packet.flight is Flight.Blocked
        is Visitor.Spiky -> packet.flight is Flight.Arrived
    }

private fun jamSuccess(packet: Packet): Boolean =
    when (packet) {
        is Packet.Delivered -> packet.correct
        is Packet.Blocked -> packet.cargo == Cargo.Spiky
        is Packet.Waiting, is Packet.Riding, is Packet.Flying, is Packet.Dropped -> false
    }
