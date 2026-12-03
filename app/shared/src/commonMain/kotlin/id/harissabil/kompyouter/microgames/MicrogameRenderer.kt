package id.harissabil.kompyouter.microgames

import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.microgames.BitFlipPlay
import id.harissabil.kompyouter.core.microgames.CacheCatchPlay
import id.harissabil.kompyouter.core.microgames.ClockTickPlay
import id.harissabil.kompyouter.core.microgames.CoreJugglePlay
import id.harissabil.kompyouter.core.microgames.DefragPlay
import id.harissabil.kompyouter.core.microgames.DinnerRushPlay
import id.harissabil.kompyouter.core.microgames.FindTheBugPlay
import id.harissabil.kompyouter.core.microgames.FirewallPlay
import id.harissabil.kompyouter.core.microgames.FullAdderPlay
import id.harissabil.kompyouter.core.microgames.GateKeeperPlay
import id.harissabil.kompyouter.core.microgames.InfiniteLoopPlay
import id.harissabil.kompyouter.core.microgames.InterruptPlay
import id.harissabil.kompyouter.core.microgames.LockItPlay
import id.harissabil.kompyouter.core.microgames.LoopCountPlay
import id.harissabil.kompyouter.core.microgames.LostPacketPlay
import id.harissabil.kompyouter.core.microgames.MemoryLeakPlay
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.MissingPiecePlay
import id.harissabil.kompyouter.core.microgames.NameLookupPlay
import id.harissabil.kompyouter.core.microgames.PacketRushPlay
import id.harissabil.kompyouter.core.microgames.PixelMixPlay
import id.harissabil.kompyouter.core.microgames.SameListPlay
import id.harissabil.kompyouter.core.microgames.StackTowerPlay
import id.harissabil.kompyouter.core.microgames.SweepPlay
import id.harissabil.kompyouter.core.microgames.TrafficJamPlay
import id.harissabil.kompyouter.core.microgames.UntanglePlay
import id.harissabil.kompyouter.core.microgames.network.Cargo
import id.harissabil.kompyouter.core.microgames.network.Flight
import id.harissabil.kompyouter.core.microgames.network.Incoming
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.Visitor
import id.harissabil.kompyouter.core.microgames.os.RushEvent
import id.harissabil.kompyouter.core.microgames.silicon.Channel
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
    hud: Boolean,
) {
    when (play) {
        is BitFlipPlay -> drawBitFlip(play.round, viewport.screen, effectsMillis, measurer, type)
        is GateKeeperPlay -> drawGateKeeper(play.round, viewport.screen, measurer, type)
        is ClockTickPlay -> drawClockTick(play.round, viewport.screen, measurer, type)
        is PixelMixPlay -> drawPixelMix(play.round, viewport.screen, measurer, type)
        is FullAdderPlay -> drawFullAdder(play.round, viewport, measurer, type, hud)
        is CoreJugglePlay -> drawCoreJuggle(play.round, viewport.screen, effectsMillis)
        is LockItPlay -> drawLockIt(play.round, viewport.screen, effectsMillis, measurer, type)
        is InterruptPlay -> drawInterrupt(play.round, viewport.screen, effectsMillis)
        is UntanglePlay -> drawUntangle(play.round, viewport.screen, effectsMillis, measurer, type)
        is DinnerRushPlay -> drawDinnerRush(play.round, viewport, effectsMillis, measurer, type, hud)
        is PacketRushPlay -> drawPacketRush(play.round, viewport.screen, effectsMillis, reduceMotion)
        is FirewallPlay -> drawFirewall(play.round, viewport.screen, effectsMillis, reduceMotion)
        is LostPacketPlay -> drawLostPacket(play.round, viewport.screen, measurer, type)
        is NameLookupPlay -> drawNameLookup(play.round, viewport.screen, drag, measurer, type)
        is TrafficJamPlay -> drawTrafficJam(play.round, viewport, effectsMillis, measurer, type, reduceMotion, hud)
        is SweepPlay -> drawSweep(play.round, viewport.screen, effectsMillis, measurer, type)
        is CacheCatchPlay -> drawCacheCatch(play.round, viewport.screen, measurer, type)
        is DefragPlay -> drawDefrag(play.round, viewport.screen, measurer, type)
        is StackTowerPlay -> drawStackTower(play.round, viewport.screen, effectsMillis, measurer, type)
        is MemoryLeakPlay -> drawMemoryLeak(play.round, viewport, effectsMillis, measurer, type, hud)
        is SameListPlay -> drawSameList(play.round, viewport.screen, measurer, type)
        is FindTheBugPlay -> drawFindTheBug(play.round, viewport.screen, measurer, type)
        is LoopCountPlay -> drawLoopCount(play.round, viewport.screen, effectsMillis, measurer, type)
        is MissingPiecePlay -> drawMissingPiece(play.round, viewport.screen, measurer, type)
        is InfiniteLoopPlay -> drawInfiniteLoop(play.round, viewport, effectsMillis, measurer, type, hud)
    }
}

data class Tally(
    val good: Int,
    val bad: Int,
)

fun MicrogamePlay<*>.tally(): Tally =
    when (this) {
        is BitFlipPlay -> {
            Tally(round.switches.indices.count { round.switches[it] == (round.target and round.weights[it] != 0) }, 0)
        }

        is GateKeeperPlay -> {
            Tally(round.inputs.count { it }, 0)
        }

        is ClockTickPlay -> {
            Tally(round.hits, if (round.mistimed) 1 else 0)
        }

        is PixelMixPlay -> {
            Tally(Channel.entries.count { round.pixel[it] == round.target[it] }, 0)
        }

        is FullAdderPlay -> {
            Tally((0 until round.bits).count(round::correct), 0)
        }

        is CoreJugglePlay -> {
            Tally(round.kitchen.served.size, 0)
        }

        is LockItPlay -> {
            Tally(
                if (round.lockedAt != null &&
                    round.inTime
                ) {
                    1
                } else {
                    0
                },
                if (round.lockedAt != null && !round.inTime) 1 else 0,
            )
        }

        is InterruptPlay -> {
            Tally(round.rings.count { it.answeredAt != null }, 0)
        }

        is UntanglePlay -> {
            Tally(if (round.released?.inLoop == true) 1 else 0, if (round.released?.inLoop == false) 1 else 0)
        }

        is DinnerRushPlay -> {
            Tally(round.kitchen.served.size + round.events.count { it is RushEvent.Handled }, 0)
        }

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

        is SweepPlay -> {
            Tally(round.swept.size, if (round.crashed == null) 0 else 1)
        }

        is CacheCatchPlay -> {
            val answered = round.requests.take(round.answered(round.elapsedMillis))
            Tally(round.cached.size + answered.count { it in round.cached }, answered.count { it !in round.cached })
        }

        is DefragPlay -> {
            Tally(round.files.count { round.slideStart(it) == it.start }, 0)
        }

        is StackTowerPlay -> {
            Tally(round.returned.size, if (round.wrong == null) 0 else 1)
        }

        is MemoryLeakPlay -> {
            Tally(round.swept, if (round.crashed == null) 0 else 1)
        }

        is SameListPlay -> {
            Tally(
                if (round.chosen ==
                    round.answer
                ) {
                    1
                } else {
                    0
                },
                if (round.chosen != null && round.chosen != round.answer) 1 else 0,
            )
        }

        is FindTheBugPlay -> {
            Tally(
                if (round.tapped ==
                    round.bug
                ) {
                    1
                } else {
                    0
                },
                if (round.tapped != null && round.tapped != round.bug) 1 else 0,
            )
        }

        is LoopCountPlay -> {
            val picked = round.chosen?.let { round.options[it] }
            Tally(if (picked == round.answer) 1 else 0, if (picked != null && picked != round.answer) 1 else 0)
        }

        is MissingPiecePlay -> {
            Tally(round.filled, if (round.wrong == null) 0 else 1)
        }

        is InfiniteLoopPlay -> {
            Tally(round.current + if (round.fixedAt == null) 0 else 1, round.wrongs)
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
