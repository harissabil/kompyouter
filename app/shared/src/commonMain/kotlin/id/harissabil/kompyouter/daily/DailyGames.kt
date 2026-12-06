package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.MicrogameId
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
import id.harissabil.kompyouter.microgames.Drag
import id.harissabil.kompyouter.theme.GameType

val portraitGames =
    setOf(
        MicrogameId.BitFlip,
        MicrogameId.LockIt,
        MicrogameId.Firewall,
        MicrogameId.StackTower,
        MicrogameId.MissingPiece,
        MicrogameId.PixelMix,
        MicrogameId.GateKeeper,
        MicrogameId.ClockTick,
        MicrogameId.Interrupt,
        MicrogameId.CoreJuggle,
        MicrogameId.Untangle,
        MicrogameId.PacketRush,
        MicrogameId.LostPacket,
        MicrogameId.NameLookup,
        MicrogameId.Sweep,
        MicrogameId.CacheCatch,
        MicrogameId.Defrag,
        MicrogameId.SameList,
        MicrogameId.FindTheBug,
        MicrogameId.LoopCount,
    )

fun DrawScope.drawDailyGame(
    play: MicrogamePlay<*>,
    screen: Rect,
    idleMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
    drag: Drag?,
) {
    when (play) {
        is BitFlipPlay -> drawDailyBitFlip(play.round, screen, idleMillis, measurer, type)

        is LockItPlay -> drawDailyLockIt(play.round, screen, idleMillis, measurer, type)

        is FirewallPlay -> drawDailyFirewall(play.round, screen, idleMillis, reduceMotion)

        is StackTowerPlay -> drawDailyStackTower(play.round, screen, idleMillis, measurer, type)

        is MissingPiecePlay -> drawDailyMissingPiece(play.round, screen, measurer, type)

        is PixelMixPlay -> drawDailyPixelMix(play.round, screen, measurer, type)

        is GateKeeperPlay -> drawDailyGateKeeper(play.round, screen, measurer, type)

        is ClockTickPlay -> drawDailyClockTick(play.round, screen, measurer, type)

        is InterruptPlay -> drawDailyInterrupt(play.round, screen, idleMillis)

        is CoreJugglePlay -> drawDailyCoreJuggle(play.round, screen, idleMillis)

        is UntanglePlay -> drawDailyUntangle(play.round, screen, idleMillis, measurer, type)

        is PacketRushPlay -> drawDailyPacketRush(play.round, screen, idleMillis, reduceMotion)

        is LostPacketPlay -> drawDailyLostPacket(play.round, screen, measurer, type)

        is NameLookupPlay -> drawDailyNameLookup(play.round, screen, drag, measurer, type)

        is SweepPlay -> drawDailySweep(play.round, screen, idleMillis, measurer, type)

        is CacheCatchPlay -> drawDailyCacheCatch(play.round, screen, measurer, type)

        is DefragPlay -> drawDailyDefrag(play.round, screen, measurer, type)

        is SameListPlay -> drawDailySameList(play.round, screen, measurer, type)

        is FindTheBugPlay -> drawDailyFindTheBug(play.round, screen, measurer, type)

        is LoopCountPlay -> drawDailyLoopCount(play.round, screen, idleMillis, measurer, type)

        is FullAdderPlay,
        is DinnerRushPlay,
        is TrafficJamPlay,
        is MemoryLeakPlay,
        is InfiniteLoopPlay,
        -> Unit
    }
}

fun dailyTap(
    play: MicrogamePlay<*>,
    at: Offset,
): Gesture? =
    when (play) {
        is BitFlipPlay -> dailyBitFlipTap(play.round, at)

        is LockItPlay -> dailyLockItTap(at)

        is FirewallPlay -> dailyFirewallTap(play.round, at)

        is StackTowerPlay -> dailyStackTowerTap(play.round, at)

        is MissingPiecePlay -> dailyMissingPieceTap(play.round, at)

        is PixelMixPlay -> dailyPixelMixTap(at)

        is GateKeeperPlay -> dailyGateKeeperTap(play.round, at)

        is ClockTickPlay -> dailyClockTickTap()

        is InterruptPlay -> dailyInterruptTap(play.round, at)

        is CoreJugglePlay -> dailyCoreJuggleTap(play.round, at)

        is UntanglePlay -> dailyUntangleTap(play.round, at)

        is LostPacketPlay -> dailyLostPacketTap(play.round, at)

        is SweepPlay -> dailySweepTap(play.round, at)

        is CacheCatchPlay -> dailyCacheCatchTap(play.round, at)

        is DefragPlay -> dailyDefragTap(at)

        is SameListPlay -> dailySameListTap(play.round, at)

        is FindTheBugPlay -> dailyFindTheBugTap(play.round, at)

        is LoopCountPlay -> dailyLoopCountTap(play.round, at)

        is FullAdderPlay,
        is DinnerRushPlay,
        is PacketRushPlay,
        is NameLookupPlay,
        is TrafficJamPlay,
        is MemoryLeakPlay,
        is InfiniteLoopPlay,
        -> null
    }

fun dailySwipe(
    play: MicrogamePlay<*>,
    from: Offset,
    to: Offset,
): Gesture? =
    when (play) {
        is PacketRushPlay -> dailyPacketRushSwipe(play.round, from, to)

        is NameLookupPlay -> dailyNameLookupSwipe(play.round, from, to)

        is DefragPlay -> dailyDefragSwipe(from, to)

        is BitFlipPlay,
        is GateKeeperPlay,
        is ClockTickPlay,
        is PixelMixPlay,
        is FullAdderPlay,
        is CoreJugglePlay,
        is LockItPlay,
        is InterruptPlay,
        is UntanglePlay,
        is DinnerRushPlay,
        is FirewallPlay,
        is LostPacketPlay,
        is TrafficJamPlay,
        is SweepPlay,
        is CacheCatchPlay,
        is StackTowerPlay,
        is MemoryLeakPlay,
        is SameListPlay,
        is FindTheBugPlay,
        is LoopCountPlay,
        is MissingPiecePlay,
        is InfiniteLoopPlay,
        -> null
    }

fun dailyInput(
    play: MicrogamePlay<*>,
    gesture: Gesture,
): Gesture? =
    when (gesture) {
        is Gesture.Tap -> dailyTap(play, Offset(gesture.at.x, gesture.at.y))
        is Gesture.Swipe -> dailySwipe(play, Offset(gesture.from.x, gesture.from.y), Offset(gesture.to.x, gesture.to.y))
    }
