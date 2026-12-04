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
import id.harissabil.kompyouter.core.microgames.library.InfiniteLoop
import id.harissabil.kompyouter.core.microgames.library.chipCenter
import id.harissabil.kompyouter.core.microgames.memory.Defrag
import id.harissabil.kompyouter.core.microgames.network.Belt
import id.harissabil.kompyouter.core.microgames.network.Cargo
import id.harissabil.kompyouter.core.microgames.network.Flight
import id.harissabil.kompyouter.core.microgames.network.NameLookup
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.Visitor
import id.harissabil.kompyouter.core.microgames.os.DinnerRush
import id.harissabil.kompyouter.core.microgames.os.LockIt
import id.harissabil.kompyouter.core.microgames.os.RushEventKind
import id.harissabil.kompyouter.core.microgames.os.hungriestSeat
import id.harissabil.kompyouter.core.microgames.silicon.Channel
import id.harissabil.kompyouter.core.microgames.silicon.FullAdder
import id.harissabil.kompyouter.core.microgames.silicon.PixelMix
import id.harissabil.kompyouter.core.microgames.silicon.value
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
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

        is FullAdderPlay -> {
            val round = play.round
            (0 until round.bits)
                .firstOrNull { round.answer[it] != round.bitOf(round.sum, it) }
                ?.let { tap(ScenePoint(round.columnX(it), FullAdder.ANSWER_Y)) }
        }

        is DinnerRushPlay -> {
            val round = play.round
            val running = round.running
            val target =
                if (running != null && now - running.startedAt >= 300) {
                    when (running.kind) {
                        RushEventKind.Phone -> DinnerRush.phone
                        RushEventKind.Thread -> DinnerRush.padlock
                    }
                } else {
                    round.kitchen.hungriestSeat(now)
                }
            target?.let(::tap)
        }

        is TrafficJamPlay -> {
            val round = play.round
            val front = round.packets.filterIsInstance<Packet.Riding>().firstOrNull { it.x >= Belt.STOP_X - 1f }
            front?.let { packet ->
                when (val cargo = packet.cargo) {
                    is Cargo.Letter -> {
                        val house = round.houses.first { it.mark == cargo.mark }
                        Gesture.Swipe(Belt.JUNCTION, house.center)
                    }

                    Cargo.Spiky -> {
                        tap(ScenePoint(packet.x, Belt.PACKET_Y))
                    }
                }
            }
        }

        is MemoryLeakPlay -> {
            val round = play.round
            round.heap
                .garbage()
                .firstOrNull()
                ?.let { tap(round.heap.boxes[it].center) }
        }

        is InfiniteLoopPlay -> {
            val round = play.round
            val loop = round.loop
            if (loop != null && round.fixedAt == null && now - round.openedAt >= 1_500L) {
                val bug = loop.bug
                tap(if (bug == null) InfiniteLoop.itStops else InfiniteLoop.card.chipCenter(loop.lines, bug))
            } else {
                null
            }
        }
    }
}

class KernelPanicTest {
    private val kernel = KernelPanic(Microgames, Microgames.plans)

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
    fun perfectPlayClearsAllSixPhasesIncludingFinaleAtFirstClearReplayAndPatchedTempos() {
        val bossesSeen = mutableSetOf<MicrogameId>()
        listOf(false, true).forEach { replay ->
            (0L until 25L).forEach { seed ->
                val finished = playOut(kernel.start(seed, replay, 0), perfect = true)
                assertIs<KernelBeat.Defeated>(finished.beat, "replay $replay seed $seed")
                assertEquals(KernelPanic.STARTING_LIVES, finished.lives, "replay $replay seed $seed")
                bossesSeen += finished.games.last()
            }
            KernelPanic.phases.indices.forEach { phase ->
                (0L until 5L).forEach { seed ->
                    val patched = kernel.startAt(seed, phase, 0, replay = replay, patched = true)
                    val finished =
                        playOut(patched, perfect = true) { it.phase > phase }
                    assertTrue(
                        finished.phase > phase || finished.beat is KernelBeat.Defeated,
                        "patched replay $replay phase $phase seed $seed",
                    )
                    assertEquals(
                        KernelPanic.STARTING_LIVES,
                        finished.lives,
                        "patched replay $replay phase $phase seed $seed",
                    )
                }
            }
        }
        assertEquals(Microgames.bosses, bossesSeen)
    }

    @Test
    fun eachDistrictPhasePlaysThreeDifferentGamesFromItsDistrict() {
        KernelPanic.phases.forEachIndexed { phase, kernelPhase ->
            if (kernelPhase !is KernelPhase.Home) return@forEachIndexed
            val run = kernel.startAt(11, phase, 0)
            assertEquals(3, run.games.toSet().size)
            assertTrue(run.games.all { it in Microgames.plans.getValue(kernelPhase.district).pool })
        }
    }

    @Test
    fun theCorePlaysOneGameFromEachDistrictThenARandomDistrictBoss() {
        val core = KernelPanic.phases.indexOf(KernelPhase.Core)
        assertEquals(KernelPanic.phases.lastIndex, core)
        val bossesSeen = mutableSetOf<MicrogameId>()
        (0L until 200L).forEach { seed ->
            val games = kernel.startAt(seed, core, 0).games
            assertEquals(District.entries.size + 1, games.size, "seed $seed")
            val microgames = games.dropLast(1)
            val finale = games.last()
            assertEquals(District.entries.toSet(), microgames.map(Microgames::districtOf).toSet(), "seed $seed")
            assertTrue(microgames.none { it in Microgames.bosses }, "seed $seed")
            assertTrue(finale in Microgames.bosses, "seed $seed")
            bossesSeen += finale
        }
        assertEquals(Microgames.bosses, bossesSeen)
        assertEquals(null, kernel.startAt(1, core, 0).effect)
    }

    @Test
    fun tempoAndLevelFollowThePhasesWithReplayAndPatchSteps() {
        val speeds = KernelPanic.phases.indices.map { kernel.startAt(1, it, 0).tempo.speed }
        assertEquals(listOf(1.25f, 1.5f, 1.5f, 1.75f, 1.75f, 2f), speeds)
        val levels = KernelPanic.phases.indices.map { kernel.startAt(1, it, 0).level }
        assertEquals(listOf(Level.One, Level.Two, Level.Two, Level.Two, Level.Two, Level.Two), levels)
        assertEquals(
            listOf(1.5f, 1.75f, 1.75f, 2f, 2f, 2f),
            KernelPanic.phases.indices.map { Tempo.forKernel(it, replay = true).speed },
        )
        assertEquals(
            listOf(1f, 1.25f, 1.25f, 1.5f, 1.5f, 1.75f),
            KernelPanic.phases.indices.map { Tempo.forKernel(it, replay = false, patched = true).speed },
        )
        assertEquals(1.5f, Tempo.forKernel(5, replay = false, boss = true).speed)
        assertEquals(1.5f, Tempo.forKernel(5, replay = true, boss = true).speed)
        assertEquals(1.25f, Tempo.forKernel(5, replay = false, patched = true, boss = true).speed)
    }

    @Test
    fun losingTheFinaleReplaysItUntilWonOrOutOfLives() {
        val core = kernel.startAt(2, KernelPanic.phases.lastIndex, 0)
        val atFinale = playOut(core, perfect = true) { it.isFinale && it.beat is KernelBeat.Play }
        assertTrue(atFinale.isFinale)
        assertEquals(1.5f, atFinale.tempo.speed)
        val finaleId = atFinale.games.last()
        val afterLoss = playOut(atFinale, perfect = false) { it.beat is KernelBeat.Between }
        assertEquals(KernelPanic.STARTING_LIVES - 1, afterLoss.lives)
        assertTrue(afterLoss.isFinale)
        assertEquals(1, afterLoss.finaleTries)
        val replayed = playOut(afterLoss, perfect = true) { it.beat is KernelBeat.Play }
        val play = assertIs<KernelBeat.Play<MicrogamePlay<*>>>(replayed.beat)
        assertEquals(finaleId, play.id)
        val finished = playOut(replayed, perfect = true)
        assertIs<KernelBeat.Defeated>(finished.beat)
        assertEquals(KernelPanic.STARTING_LIVES - 1, finished.lives)
    }

    @Test
    fun retryingAPhaseGivesPhaseStartLivesMinimumTwo() {
        val phaseZero = kernel.start(5, replay = false, 0)
        val afterOneLoss = playOut(phaseZero, perfect = false) { it.beat is KernelBeat.Result }
        assertEquals(3, afterOneLoss.lives)
        val atPhaseOne = playOut(afterOneLoss, perfect = true) { it.phase == 1 }
        assertEquals(3, atPhaseOne.lives)
        assertEquals(3, atPhaseOne.phaseLives)
        val failedPhaseOne = playOut(atPhaseOne, perfect = false)
        assertIs<KernelBeat.GameOver>(failedPhaseOne.beat)
        assertEquals(1, failedPhaseOne.phase)
        val retriedWithThree = kernel.retry(failedPhaseOne, 0)
        assertEquals(1, retriedWithThree.phase)
        assertEquals(3, retriedWithThree.lives)
        assertIs<KernelBeat.Break>(retriedWithThree.beat)

        val enteredWithOne = atPhaseOne.copy(lives = 1, phaseLives = 1)
        val failedWithOne = playOut(enteredWithOne, perfect = false)
        assertIs<KernelBeat.GameOver>(failedWithOne.beat)
        val retriedMinimumTwo = kernel.retry(failedWithOne, 0)
        assertEquals(KernelPanic.MIN_RETRY_LIVES, retriedMinimumTwo.lives)
    }

    @Test
    fun patchIsOfferedAfterThreeFailuresAndLastsUntilPhaseCleared() {
        var run = kernel.startAt(5, 2, 0).copy(lives = 2, phaseLives = 2)
        assertFalse(run.patchOffered)
        repeat(2) {
            run = playOut(run, perfect = false)
            assertIs<KernelBeat.GameOver>(run.beat)
            assertEquals(2, run.phase)
            assertFalse(run.patchOffered)
            run = kernel.retry(run, 0)
        }
        run = playOut(run, perfect = false)
        assertIs<KernelBeat.GameOver>(run.beat)
        assertEquals(2, run.phase)
        assertTrue(run.patchOffered)

        val patched = kernel.retry(run, 0, patch = true)
        assertEquals(2, patched.phase)
        assertTrue(patched.patched)
        assertFalse(patched.patchOffered)
        assertEquals(1.25f, patched.tempo.speed)
        val nextPhase = playOut(patched, perfect = true) { it.phase == 3 }
        assertEquals(3, nextPhase.phase)
        assertFalse(nextPhase.patched)
        assertEquals(0, nextPhase.failures)
        assertEquals(1.75f, nextPhase.tempo.speed)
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
