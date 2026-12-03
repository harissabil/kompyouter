package id.harissabil.kompyouter.core.game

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
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.microgames.MissingPiecePlay
import id.harissabil.kompyouter.core.microgames.NameLookupPlay
import id.harissabil.kompyouter.core.microgames.PacketRushPlay
import id.harissabil.kompyouter.core.microgames.PixelMixPlay
import id.harissabil.kompyouter.core.microgames.SameListPlay
import id.harissabil.kompyouter.core.microgames.StackTowerPlay
import id.harissabil.kompyouter.core.microgames.SweepPlay
import id.harissabil.kompyouter.core.microgames.TrafficJamPlay
import id.harissabil.kompyouter.core.microgames.UntanglePlay
import id.harissabil.kompyouter.core.microgames.library.FindTheBug
import id.harissabil.kompyouter.core.microgames.library.chipCenter
import id.harissabil.kompyouter.core.microgames.memory.Defrag
import id.harissabil.kompyouter.core.microgames.network.Belt
import id.harissabil.kompyouter.core.microgames.network.Cargo
import id.harissabil.kompyouter.core.microgames.network.Flight
import id.harissabil.kompyouter.core.microgames.network.NameLookup
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.Visitor
import id.harissabil.kompyouter.core.microgames.os.LockIt
import id.harissabil.kompyouter.core.microgames.os.hungriestSeat
import id.harissabil.kompyouter.core.microgames.silicon.Channel
import id.harissabil.kompyouter.core.microgames.silicon.PixelMix
import id.harissabil.kompyouter.core.microgames.silicon.value
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

private const val READ_MILLIS = 250L

private fun tap(point: ScenePoint) = Gesture.Tap(point)

private fun allInputs(count: Int) = (0 until (1 shl count)).map { bits -> List(count) { bits and (1 shl it) != 0 } }

fun perfectMove(play: MicrogamePlay<*>): Gesture? {
    val now = play.elapsedMillis
    if (now < READ_MILLIS) return null
    return when (play) {
        is BitFlipPlay -> {
            play.round.hint?.let { tap(play.round.switchCenter(it)) }
        }

        is GateKeeperPlay -> {
            val round = play.round
            val answer = allInputs(round.inputs.size).first { round.circuit.value(it) }
            answer.indices.firstOrNull { answer[it] != round.inputs[it] }?.let { tap(round.inputCenter(it)) }
        }

        is ClockTickPlay -> {
            val round = play.round
            round.arrivals
                .getOrNull(round.hits)
                ?.takeIf { now >= it + 40 }
                ?.let { tap(ScenePoint(640f, 360f)) }
        }

        is PixelMixPlay -> {
            val round = play.round
            Channel.entries.firstOrNull { round.pixel[it] != round.target[it] }?.let {
                tap(ScenePoint(PixelMix.buttonX.getValue(it), PixelMix.BUTTON_Y))
            }
        }

        is CoreJugglePlay -> {
            play.round.kitchen
                .hungriestSeat(now)
                ?.let(::tap)
        }

        is LockItPlay -> {
            if (now >= play.round.firstArrives && play.round.lockedAt == null) tap(LockIt.padlock) else null
        }

        is InterruptPlay -> {
            val round = play.round
            round.rings.firstOrNull { it.answeredAt == null && it.ringing(now) && now >= it.startsAt + 100 }?.let {
                tap(round.spots[it.spot].center)
            }
        }

        is UntanglePlay -> {
            tap(
                play.round.diners
                    .first { it.inLoop }
                    .center,
            )
        }

        is PacketRushPlay -> {
            val round = play.round
            val front = round.packets.firstOrNull { it is Packet.Riding } as? Packet.Riding
            front?.let { packet ->
                val house = round.houses.first { it.mark == (packet.cargo as Cargo.Letter).mark }
                Gesture.Swipe(
                    ScenePoint(500f, 300f),
                    ScenePoint(500f + house.center.x - Belt.JUNCTION.x, 300f + house.center.y - Belt.JUNCTION.y),
                )
            }
        }

        is FirewallPlay -> {
            val round = play.round
            round.incoming
                .firstOrNull { it.flight == Flight.Flying && it.visitor is Visitor.Spiky && round.xOf(it) > 200f }
                ?.let { tap(ScenePoint(round.xOf(it), it.laneY)) }
        }

        is LostPacketPlay -> {
            val round = play.round
            (round.missing - round.resent.toSet()).firstOrNull()?.let { number ->
                tap(round.buttons.first { it.number == number }.center)
            }
        }

        is NameLookupPlay -> {
            val row = play.round.rows.first { it.name == play.round.target }
            Gesture.Swipe(NameLookup.CARD_CENTER, ScenePoint(800f, row.centerY + 10f))
        }

        is SweepPlay -> {
            val round = play.round
            (round.heap.garbage() - round.swept).firstOrNull()?.let { tap(round.heap.boxes[it].center) }
        }

        is CacheCatchPlay -> {
            val round = play.round
            val best =
                round.requests
                    .groupingBy { it }
                    .eachCount()
                    .entries
                    .sortedByDescending { it.value }
                    .map { it.key }
                    .take(round.slots)
            (best - round.cached.toSet()).firstOrNull()?.let { tap(round.itemCenter(it)) }
        }

        is DefragPlay -> {
            val round = play.round
            round.files.firstOrNull { round.slideStart(it) != it.start }?.let {
                tap(ScenePoint(Defrag.slotX(it.start), Defrag.ROW_Y))
            }
        }

        is StackTowerPlay -> {
            val round = play.round
            round.returnOrder.getOrNull(round.returned.size)?.let { tap(round.calls[it].center) }
        }

        is SameListPlay -> {
            tap(play.round.optionCenter(play.round.answer))
        }

        is FindTheBugPlay -> {
            tap(FindTheBug.card.chipCenter(play.round.lines, play.round.bug))
        }

        is LoopCountPlay -> {
            tap(play.round.optionCenter(play.round.options.indexOf(play.round.answer)))
        }

        is MissingPiecePlay -> {
            val round = play.round
            round.gaps.getOrNull(round.filled)?.let { gap ->
                tap(round.trayCenter(round.tray.indices.first { it !in round.used && round.tray[it] == gap.piece }))
            }
        }

        is FullAdderPlay, is DinnerRushPlay, is TrafficJamPlay, is MemoryLeakPlay, is InfiniteLoopPlay -> {
            error("bosses never play in the Kernel")
        }
    }
}

class KernelPanicTest {
    private val pools = Microgames.plans.mapValues { it.value.pool }
    private val kernel = KernelPanic(Microgames, pools)

    private fun playOut(
        start: KernelRun<MicrogamePlay<*>>,
        perfect: Boolean,
        stopAt: (KernelRun<MicrogamePlay<*>>) -> Boolean = { false },
    ): KernelRun<MicrogamePlay<*>> {
        var run = start
        var now = 0L
        while (run.beat !is KernelBeat.Defeated && run.beat !is KernelBeat.GameOver && !stopAt(run)) {
            now += 16
            run = kernel.tick(run, now)
            val beat = run.beat
            if (perfect && beat is KernelBeat.Play) perfectMove(beat.play)?.let { run = kernel.handle(run, it) }
        }
        return run
    }

    @Test
    fun perfectPlayClearsAllSixPhasesAtFirstClearAndReplayTempos() {
        listOf(false, true).forEach { replay ->
            (0L until 25L).forEach { seed ->
                val finished = playOut(kernel.start(seed, replay, 0), perfect = true)
                assertIs<KernelBeat.Defeated>(finished.beat, "replay $replay seed $seed")
                assertEquals(KernelPanic.STARTING_LIVES, finished.lives, "replay $replay seed $seed")
            }
        }
    }

    @Test
    fun eachDistrictPhasePlaysThreeDifferentGamesFromItsDistrict() {
        KernelPanic.phases.forEachIndexed { phase, kernelPhase ->
            if (kernelPhase !is KernelPhase.Home) return@forEachIndexed
            val run = kernel.startAt(11, phase, 0)
            assertEquals(3, run.games.toSet().size)
            assertTrue(run.games.all { it in pools.getValue(kernelPhase.district) })
        }
    }

    @Test
    fun theCorePlaysFourDifferentNonBossGamesNeverTwoFromOneDistrictInARow() {
        val core = KernelPanic.phases.indexOf(KernelPhase.Core)
        assertEquals(KernelPanic.phases.lastIndex, core)
        val districtOf = pools.flatMap { (district, pool) -> pool.map { it to district } }.toMap()
        (0L until 200L).forEach { seed ->
            val games = kernel.startAt(seed, core, 0).games
            assertEquals(4, games.toSet().size, "seed $seed")
            assertTrue(games.all { it in districtOf }, "seed $seed")
            games.zipWithNext().forEach { (a, b) ->
                assertTrue(districtOf.getValue(a) != districtOf.getValue(b), "seed $seed")
            }
        }
        assertEquals(null, kernel.startAt(1, core, 0).effect)
    }

    @Test
    fun tempoAndLevelFollowThePhasesAndReplaysGoOneStepFaster() {
        val speeds = KernelPanic.phases.indices.map { kernel.startAt(1, it, 0).tempo.speed }
        assertEquals(listOf(1.25f, 1.25f, 1.5f, 1.5f, 1.75f, 1.75f), speeds)
        val levels = KernelPanic.phases.indices.map { kernel.startAt(1, it, 0).level }
        assertEquals(listOf(Level.One, Level.One, Level.Two, Level.Two, Level.Two, Level.Two), levels)
        val replay = kernel.start(1, replay = true, 0)
        assertEquals(1.5f, replay.tempo.speed)
        assertEquals(
            listOf(1.5f, 1.5f, 1.75f, 1.75f, 2f, 2f),
            KernelPanic.phases.indices.map {
                Tempo.forKernel(it, true).speed
            },
        )
    }

    @Test
    fun losingEveryLifeRestartsOnlyTheCurrentPhaseWithFourLives() {
        val atPhase = kernel.startAt(5, 2, 0)
        val over = playOut(atPhase, perfect = false)
        assertIs<KernelBeat.GameOver>(over.beat)
        assertEquals(3, over.phase)
        val retried = kernel.retry(over, 0)
        assertEquals(3, retried.phase)
        assertEquals(1, retried.attempt)
        assertEquals(KernelPanic.STARTING_LIVES, retried.lives)
        assertIs<KernelBeat.Break>(retried.beat)
    }

    @Test
    fun livesCarryAcrossPhasesWithoutRefills() {
        val run = kernel.start(3, replay = false, 0)
        val firstPlay = playOut(run, perfect = false) { it.beat is KernelBeat.Result }
        assertEquals(KernelPanic.STARTING_LIVES - 1, firstPlay.lives)
    }

    @Test
    fun eachEffectLastsOnlyItsOwnPhaseAndIsFairThere() {
        val effects = KernelPanic.phases.indices.map { kernel.startAt(1, it, 0).effect }
        assertEquals(
            listOf(
                null,
                GlitchEffect.UpsideDown,
                GlitchEffect.ColourSwap,
                GlitchEffect.FakeButtons,
                GlitchEffect.Junk,
                null,
            ),
            effects,
        )
        KernelPanic.phases.filterIsInstance<KernelPhase.Home>().forEach { phase ->
            phase.effect?.let { assertTrue(it.fairOn(phase.district), "$it on ${phase.district}") }
        }
        assertTrue(!GlitchEffect.UpsideDown.fairOn(District.CodeLibrary))
    }
}
