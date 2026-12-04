package id.harissabil.kompyouter.core.microgames

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.DistrictPlan
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Rules
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import id.harissabil.kompyouter.core.microgames.library.FindTheBug
import id.harissabil.kompyouter.core.microgames.library.FindTheBugRound
import id.harissabil.kompyouter.core.microgames.library.InfiniteLoop
import id.harissabil.kompyouter.core.microgames.library.InfiniteLoopRound
import id.harissabil.kompyouter.core.microgames.library.LoopCount
import id.harissabil.kompyouter.core.microgames.library.LoopCountRound
import id.harissabil.kompyouter.core.microgames.library.MissingPiece
import id.harissabil.kompyouter.core.microgames.library.MissingPieceRound
import id.harissabil.kompyouter.core.microgames.library.SameList
import id.harissabil.kompyouter.core.microgames.library.SameListRound
import id.harissabil.kompyouter.core.microgames.memory.CacheCatch
import id.harissabil.kompyouter.core.microgames.memory.CacheCatchRound
import id.harissabil.kompyouter.core.microgames.memory.Defrag
import id.harissabil.kompyouter.core.microgames.memory.DefragRound
import id.harissabil.kompyouter.core.microgames.memory.MemoryLeak
import id.harissabil.kompyouter.core.microgames.memory.MemoryLeakRound
import id.harissabil.kompyouter.core.microgames.memory.StackTower
import id.harissabil.kompyouter.core.microgames.memory.StackTowerRound
import id.harissabil.kompyouter.core.microgames.memory.Sweep
import id.harissabil.kompyouter.core.microgames.memory.SweepRound
import id.harissabil.kompyouter.core.microgames.network.Firewall
import id.harissabil.kompyouter.core.microgames.network.FirewallRound
import id.harissabil.kompyouter.core.microgames.network.LostPacket
import id.harissabil.kompyouter.core.microgames.network.LostPacketRound
import id.harissabil.kompyouter.core.microgames.network.NameLookup
import id.harissabil.kompyouter.core.microgames.network.NameLookupRound
import id.harissabil.kompyouter.core.microgames.network.PacketRush
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import id.harissabil.kompyouter.core.microgames.network.TrafficJam
import id.harissabil.kompyouter.core.microgames.network.TrafficJamRound
import id.harissabil.kompyouter.core.microgames.os.CoreJuggle
import id.harissabil.kompyouter.core.microgames.os.CoreJuggleRound
import id.harissabil.kompyouter.core.microgames.os.DinnerRush
import id.harissabil.kompyouter.core.microgames.os.DinnerRushRound
import id.harissabil.kompyouter.core.microgames.os.Interrupt
import id.harissabil.kompyouter.core.microgames.os.InterruptRound
import id.harissabil.kompyouter.core.microgames.os.LockIt
import id.harissabil.kompyouter.core.microgames.os.LockItRound
import id.harissabil.kompyouter.core.microgames.os.Untangle
import id.harissabil.kompyouter.core.microgames.os.UntangleRound
import id.harissabil.kompyouter.core.microgames.silicon.BitFlip
import id.harissabil.kompyouter.core.microgames.silicon.BitFlipRound
import id.harissabil.kompyouter.core.microgames.silicon.ClockTick
import id.harissabil.kompyouter.core.microgames.silicon.ClockTickRound
import id.harissabil.kompyouter.core.microgames.silicon.FullAdder
import id.harissabil.kompyouter.core.microgames.silicon.FullAdderRound
import id.harissabil.kompyouter.core.microgames.silicon.GateKeeper
import id.harissabil.kompyouter.core.microgames.silicon.GateKeeperRound
import id.harissabil.kompyouter.core.microgames.silicon.PixelMix
import id.harissabil.kompyouter.core.microgames.silicon.PixelMixRound

sealed class MicrogamePlay<R : Timed> : Timed {
    abstract val microgame: Microgame<R>
    abstract val round: R

    protected abstract fun next(round: R): MicrogamePlay<R>

    val outcome: Outcome?
        get() = microgame.outcome(round)

    override val elapsedMillis: Long
        get() = round.elapsedMillis

    override val durationMillis: Long
        get() = round.durationMillis

    fun tick(elapsedMillis: Long): MicrogamePlay<R> = next(microgame.tick(round, elapsedMillis))

    fun handle(gesture: Gesture): MicrogamePlay<R> = next(microgame.handle(round, gesture))
}

data class BitFlipPlay(
    override val round: BitFlipRound,
) : MicrogamePlay<BitFlipRound>() {
    override val microgame = BitFlip

    override fun next(round: BitFlipRound) = BitFlipPlay(round)
}

data class GateKeeperPlay(
    override val round: GateKeeperRound,
) : MicrogamePlay<GateKeeperRound>() {
    override val microgame = GateKeeper

    override fun next(round: GateKeeperRound) = GateKeeperPlay(round)
}

data class ClockTickPlay(
    override val round: ClockTickRound,
) : MicrogamePlay<ClockTickRound>() {
    override val microgame = ClockTick

    override fun next(round: ClockTickRound) = ClockTickPlay(round)
}

data class PixelMixPlay(
    override val round: PixelMixRound,
) : MicrogamePlay<PixelMixRound>() {
    override val microgame = PixelMix

    override fun next(round: PixelMixRound) = PixelMixPlay(round)
}

data class FullAdderPlay(
    override val round: FullAdderRound,
) : MicrogamePlay<FullAdderRound>() {
    override val microgame = FullAdder

    override fun next(round: FullAdderRound) = FullAdderPlay(round)
}

data class CoreJugglePlay(
    override val round: CoreJuggleRound,
) : MicrogamePlay<CoreJuggleRound>() {
    override val microgame = CoreJuggle

    override fun next(round: CoreJuggleRound) = CoreJugglePlay(round)
}

data class LockItPlay(
    override val round: LockItRound,
) : MicrogamePlay<LockItRound>() {
    override val microgame = LockIt

    override fun next(round: LockItRound) = LockItPlay(round)
}

data class InterruptPlay(
    override val round: InterruptRound,
) : MicrogamePlay<InterruptRound>() {
    override val microgame = Interrupt

    override fun next(round: InterruptRound) = InterruptPlay(round)
}

data class UntanglePlay(
    override val round: UntangleRound,
) : MicrogamePlay<UntangleRound>() {
    override val microgame = Untangle

    override fun next(round: UntangleRound) = UntanglePlay(round)
}

data class DinnerRushPlay(
    override val round: DinnerRushRound,
) : MicrogamePlay<DinnerRushRound>() {
    override val microgame = DinnerRush

    override fun next(round: DinnerRushRound) = DinnerRushPlay(round)
}

data class PacketRushPlay(
    override val round: PacketRushRound,
) : MicrogamePlay<PacketRushRound>() {
    override val microgame = PacketRush

    override fun next(round: PacketRushRound) = PacketRushPlay(round)
}

data class FirewallPlay(
    override val round: FirewallRound,
) : MicrogamePlay<FirewallRound>() {
    override val microgame = Firewall

    override fun next(round: FirewallRound) = FirewallPlay(round)
}

data class LostPacketPlay(
    override val round: LostPacketRound,
) : MicrogamePlay<LostPacketRound>() {
    override val microgame = LostPacket

    override fun next(round: LostPacketRound) = LostPacketPlay(round)
}

data class NameLookupPlay(
    override val round: NameLookupRound,
) : MicrogamePlay<NameLookupRound>() {
    override val microgame = NameLookup

    override fun next(round: NameLookupRound) = NameLookupPlay(round)
}

data class TrafficJamPlay(
    override val round: TrafficJamRound,
) : MicrogamePlay<TrafficJamRound>() {
    override val microgame = TrafficJam

    override fun next(round: TrafficJamRound) = TrafficJamPlay(round)
}

data class SweepPlay(
    override val round: SweepRound,
) : MicrogamePlay<SweepRound>() {
    override val microgame = Sweep

    override fun next(round: SweepRound) = SweepPlay(round)
}

data class CacheCatchPlay(
    override val round: CacheCatchRound,
) : MicrogamePlay<CacheCatchRound>() {
    override val microgame = CacheCatch

    override fun next(round: CacheCatchRound) = CacheCatchPlay(round)
}

data class DefragPlay(
    override val round: DefragRound,
) : MicrogamePlay<DefragRound>() {
    override val microgame = Defrag

    override fun next(round: DefragRound) = DefragPlay(round)
}

data class StackTowerPlay(
    override val round: StackTowerRound,
) : MicrogamePlay<StackTowerRound>() {
    override val microgame = StackTower

    override fun next(round: StackTowerRound) = StackTowerPlay(round)
}

data class MemoryLeakPlay(
    override val round: MemoryLeakRound,
) : MicrogamePlay<MemoryLeakRound>() {
    override val microgame = MemoryLeak

    override fun next(round: MemoryLeakRound) = MemoryLeakPlay(round)
}

data class SameListPlay(
    override val round: SameListRound,
) : MicrogamePlay<SameListRound>() {
    override val microgame = SameList

    override fun next(round: SameListRound) = SameListPlay(round)
}

data class FindTheBugPlay(
    override val round: FindTheBugRound,
) : MicrogamePlay<FindTheBugRound>() {
    override val microgame = FindTheBug

    override fun next(round: FindTheBugRound) = FindTheBugPlay(round)
}

data class LoopCountPlay(
    override val round: LoopCountRound,
) : MicrogamePlay<LoopCountRound>() {
    override val microgame = LoopCount

    override fun next(round: LoopCountRound) = LoopCountPlay(round)
}

data class MissingPiecePlay(
    override val round: MissingPieceRound,
) : MicrogamePlay<MissingPieceRound>() {
    override val microgame = MissingPiece

    override fun next(round: MissingPieceRound) = MissingPiecePlay(round)
}

data class InfiniteLoopPlay(
    override val round: InfiniteLoopRound,
) : MicrogamePlay<InfiniteLoopRound>() {
    override val microgame = InfiniteLoop

    override fun next(round: InfiniteLoopRound) = InfiniteLoopPlay(round)
}

object Microgames : Rules<MicrogamePlay<*>> {
    val siliconStreet =
        DistrictPlan(
            district = District.SiliconStreet,
            pool = listOf(MicrogameId.BitFlip, MicrogameId.GateKeeper, MicrogameId.ClockTick, MicrogameId.PixelMix),
            boss = MicrogameId.FullAdder,
        )

    val osDiner =
        DistrictPlan(
            district = District.OsDiner,
            pool = listOf(MicrogameId.CoreJuggle, MicrogameId.LockIt, MicrogameId.Interrupt, MicrogameId.Untangle),
            boss = MicrogameId.DinnerRush,
        )

    val networkDocks =
        DistrictPlan(
            district = District.NetworkDocks,
            pool = listOf(MicrogameId.PacketRush, MicrogameId.Firewall, MicrogameId.LostPacket, MicrogameId.NameLookup),
            boss = MicrogameId.TrafficJam,
        )

    val memoryLane =
        DistrictPlan(
            district = District.MemoryLane,
            pool = listOf(MicrogameId.Sweep, MicrogameId.CacheCatch, MicrogameId.Defrag, MicrogameId.StackTower),
            boss = MicrogameId.MemoryLeak,
        )

    val codeLibrary =
        DistrictPlan(
            district = District.CodeLibrary,
            pool =
                listOf(
                    MicrogameId.SameList,
                    MicrogameId.FindTheBug,
                    MicrogameId.LoopCount,
                    MicrogameId.MissingPiece,
                ),
            boss = MicrogameId.InfiniteLoop,
        )

    val plans: Map<District, DistrictPlan> =
        mapOf(
            District.SiliconStreet to siliconStreet,
            District.OsDiner to osDiner,
            District.NetworkDocks to networkDocks,
            District.MemoryLane to memoryLane,
            District.CodeLibrary to codeLibrary,
        )

    val bosses: Set<MicrogameId>
        get() = plans.values.map { it.boss }.toSet()

    fun districtOf(game: MicrogameId): District = plans.values.first { game in it.games }.district

    override fun start(
        id: MicrogameId,
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): MicrogamePlay<*> =
        when (id) {
            MicrogameId.BitFlip -> BitFlipPlay(BitFlip.start(seed, tempo, level))
            MicrogameId.GateKeeper -> GateKeeperPlay(GateKeeper.start(seed, tempo, level))
            MicrogameId.ClockTick -> ClockTickPlay(ClockTick.start(seed, tempo, level))
            MicrogameId.PixelMix -> PixelMixPlay(PixelMix.start(seed, tempo, level))
            MicrogameId.FullAdder -> FullAdderPlay(FullAdder.start(seed, tempo, level))
            MicrogameId.CoreJuggle -> CoreJugglePlay(CoreJuggle.start(seed, tempo, level))
            MicrogameId.LockIt -> LockItPlay(LockIt.start(seed, tempo, level))
            MicrogameId.Interrupt -> InterruptPlay(Interrupt.start(seed, tempo, level))
            MicrogameId.Untangle -> UntanglePlay(Untangle.start(seed, tempo, level))
            MicrogameId.DinnerRush -> DinnerRushPlay(DinnerRush.start(seed, tempo, level))
            MicrogameId.PacketRush -> PacketRushPlay(PacketRush.start(seed, tempo, level))
            MicrogameId.Firewall -> FirewallPlay(Firewall.start(seed, tempo, level))
            MicrogameId.LostPacket -> LostPacketPlay(LostPacket.start(seed, tempo, level))
            MicrogameId.NameLookup -> NameLookupPlay(NameLookup.start(seed, tempo, level))
            MicrogameId.TrafficJam -> TrafficJamPlay(TrafficJam.start(seed, tempo, level))
            MicrogameId.Sweep -> SweepPlay(Sweep.start(seed, tempo, level))
            MicrogameId.CacheCatch -> CacheCatchPlay(CacheCatch.start(seed, tempo, level))
            MicrogameId.Defrag -> DefragPlay(Defrag.start(seed, tempo, level))
            MicrogameId.StackTower -> StackTowerPlay(StackTower.start(seed, tempo, level))
            MicrogameId.MemoryLeak -> MemoryLeakPlay(MemoryLeak.start(seed, tempo, level))
            MicrogameId.SameList -> SameListPlay(SameList.start(seed, tempo, level))
            MicrogameId.FindTheBug -> FindTheBugPlay(FindTheBug.start(seed, tempo, level))
            MicrogameId.LoopCount -> LoopCountPlay(LoopCount.start(seed, tempo, level))
            MicrogameId.MissingPiece -> MissingPiecePlay(MissingPiece.start(seed, tempo, level))
            MicrogameId.InfiniteLoop -> InfiniteLoopPlay(InfiniteLoop.start(seed, tempo, level))
        }

    override fun tick(
        play: MicrogamePlay<*>,
        elapsedMillis: Long,
    ): MicrogamePlay<*> = play.tick(elapsedMillis)

    override fun handle(
        play: MicrogamePlay<*>,
        gesture: Gesture,
    ): MicrogamePlay<*> = play.handle(gesture)

    override fun outcome(play: MicrogamePlay<*>): Outcome? = play.outcome
}
