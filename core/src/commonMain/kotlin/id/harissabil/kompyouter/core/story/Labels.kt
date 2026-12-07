package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.QuitTarget
import id.harissabil.kompyouter.core.kompydex.KompydexTab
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
import id.harissabil.kompyouter.core.microgames.silicon.Channel
import id.harissabil.kompyouter.core.party.JoinRefusal
import id.harissabil.kompyouter.core.party.PartySpeed
import id.harissabil.kompyouter.core.party.ScoreGap

object Labels {
    object Title {
        const val START = "Start"
        const val MADE_WITH = "Made with Kotlin Multiplatform"
    }

    object Menu {
        const val TITLE = "Main menu"
        const val STORY = "Story"
        const val PARTY = "Party"
        const val ARCADE = "Arcade"
        const val KOMPYDEX = "Kompydex"
        const val REMIX = "Remix"
        const val REMIX_LOCKED_MARK = "?"
    }

    object Map {
        const val TITLE = "Story"
        const val CLEARED = "Cleared"
        const val CORRUPTED = "Corrupted"
        const val NEW = "New"
        const val BEST_RUNS = "Best runs"
        const val NO_RUN = "-"
        const val PLAY = "Play"
        const val ENDLESS = "Endless"
        val places = listOf("1st", "2nd", "3rd")

        fun backOnline(
            cleared: Int,
            total: Int,
        ): String = "$cleared of $total districts back online"

        fun hostedBy(host: String): String = "Hosted by $host"
    }

    object Pause {
        const val PAUSE = "Pause"
        const val PAUSED = "Paused"
        const val RESUME = "Resume"
        const val RESTART = "Restart"
        const val SETTINGS = "Settings"

        fun quit(target: QuitTarget): String =
            when (target) {
                QuitTarget.Map -> "Quit to map"
                QuitTarget.Gallery -> "Quit to gallery"
                QuitTarget.Remix -> "Quit to Remix"
            }

        fun quitQuestion(target: QuitTarget): String =
            when (target) {
                QuitTarget.Map -> "Quit to the map?"
                QuitTarget.Gallery -> "Quit to the gallery?"
                QuitTarget.Remix -> "Quit to Remix?"
            }

        const val KEEP_PLAYING = "Keep playing"
    }

    object Stage {
        const val SPEED_UP = "Speed up!"
        const val BOSS = "Boss!"
        const val BOSS_TAG = "BOSS"
        const val DELIVER_TO = "deliver to"
        const val NAME = "NAME"
        const val ADDRESS = "ADDRESS"
        const val MISSING_MARK = "?"
        const val SAMPLE_NAME = "pizza.town"
        const val SAMPLE_ADDRESS = "10.0.4.2"

        fun message(total: Int): String = "message: $total packets"

        fun jamTally(
            wrong: Int,
            limit: Int,
            badIn: Int,
        ): String = "wrong: $wrong / $limit   bad in: $badIn"
    }

    object Art {
        const val SCRAMBLED = "p!zz@.t0wn??"
        const val GLITCH_STAMP = "GLITCH"
        const val OK_STAMP = "OK"
        const val MEMORY_SIGN = "MEMORY"
        const val CLOCK = "03:14"
        const val SAFE_MODE = "SAFE MODE"
        const val SLEEP = "z"
        const val BIT_ONE = "1"
        const val BIT_ZERO = "0"
        const val PLUS = "+"
        const val NOW_SHOWING = "now showing"
        const val TARGET = "target"
        const val YOUR_PIXEL = "your pixel"
        const val BEATS = "beats"
        const val TAP_ON_THE_GATE = "tap when the pulse hits the gate"
        const val GATE_AND = "AND"
        const val GATE_OR = "OR"
        const val GATE_NOT = "NOT"
        const val LAUGH = "ha"
        const val LIBRARY = "LIBRARY"
        const val QUESTION = "?"
        const val DOTS = ". . ."
        const val CORRUPT = "#"
        const val EXCLAIM = "!"
        const val SAMPLE_CALL = "println(\"hi\""
        val sampleNames = listOf("a", "b")
        val scribbledCode = listOf("fun light() {", "  on()", "  oN()!!")
        val glitchCode = listOf("while (true) {", "  glitch()", "}")
        const val SIGN_OPEN = "OPEN"
        const val SIGN_OPEN_FLIPPED = "0PEN"
        const val SIGN_OPEN_GLITCHED = "O9EN"
        const val SIGN_SALE = "SALE"
        const val SIGN_CLOSED = "CLOSED"
        const val SIGN_CLOSED_FLIPPED = "CL05ED"
        const val SAMPLE_TOTAL = "= 11"
        const val SAMPLE_ADDEND = "0110"
        const val SAMPLE_AUGEND = "+0011"
        const val SAMPLE_SUM = "1001"
        const val DATA = "DATA"
        const val CASH = "cash: 42"
        const val CASH_SCRAMBLED = "c@$#: ?!"
        const val REGISTER_CASH = "$42"

        fun thread(number: Int): String = "Thread $number"

        fun process(number: Int): String = "P$number"

        fun inputName(index: Int): String = "ABC"[index].toString()

        fun channelName(channel: Channel): String =
            when (channel) {
                Channel.Red -> "R"
                Channel.Green -> "G"
                Channel.Blue -> "B"
            }

        fun shortDistrict(district: District): String =
            when (district) {
                District.SiliconStreet -> "Silicon"
                District.OsDiner -> "Diner"
                District.NetworkDocks -> "Docks"
                District.MemoryLane -> "Memory"
                District.CodeLibrary -> "Library"
            }
    }

    object Story {
        const val TAP = "tap"
        const val NEXT = "Next"
        const val SKIP = "Skip"
        const val REPLAY = "Replay"
        const val BACK_TO_CITY = "Back to the city"
        const val REBOOT = "Reboot"
        const val CITY_MAP = "City map"
        const val MICROGAMES_CLEARED = "Microgames cleared"
        const val NEW_BEST_FOR_DISTRICT = "New best for this district"
        const val NEW_CARD = "New card"
        const val SYSTEM_CRASH = "System crash"
        const val WHAT_JUST_HAPPENED = "What just happened?"
    }

    object Memory {
        const val START = "start"
        const val CPU = "CPU"
        const val WILL_ASK_FOR = "will ask for"
        const val TAP_TO_KEEP = "memory: tap to keep"
        const val RETURN_ORDER = "return order"
        const val FULL = "FULL"
        val callOrder = listOf("1st", "2nd")

        fun cacheSlots(slots: Int): String = "cache: $slots slots"

        fun hitsNeeded(
            target: Int,
            total: Int,
        ): String = "need $target of $total"

        fun hitCount(
            hits: Int,
            target: Int,
        ): String = "$hits of $target"

        fun newFileNeeds(blocks: Int): String = "new file needs $blocks blocks in a row"
    }

    object Code {
        const val ASKED = "a = ?"
        const val WANT = "want"
        const val GOT = "got"
        const val DONE = "done"
        const val FOREVER = "forever"
        const val IT_STOPS = "It stops!"
        const val SHAKE = "shake"
        const val OUTPUT = "output:"
        const val CURSOR = "_"
        const val BRACES = "{ }"
        const val LIST_OPEN = "["
        const val LIST_CLOSE = "]"
        val optionLetters = listOf("A", "B", "C")

        fun bossProgress(
            name: String,
            loop: Int,
            loops: Int,
        ): String = "$name  $loop/$loops"
    }

    object Kompydex {
        const val NEW = "NEW!"
        const val IN_REAL_LIFE = "In real life"

        fun found(
            found: Int,
            total: Int,
        ): String = "$found of $total found"

        fun foundIn(place: String): String = "Found in: $place"

        fun tab(tab: KompydexTab): String =
            when (tab) {
                KompydexTab.Silicon -> "Silicon"
                KompydexTab.Os -> "OS"
                KompydexTab.Network -> "Network"
                KompydexTab.Memory -> "Memory"
                KompydexTab.Code -> "Code"
                KompydexTab.Cast -> "Cast"
                KompydexTab.Story -> "Story"
                KompydexTab.Remix -> "Remix"
            }
    }

    object Party {
        const val TITLE = "Party"
        const val BIG_SCREEN = "Big screen"
        const val BIG_SCREEN_LINE = "Show the match here."
        const val BIG_SCREEN_NOTE = "One big screen, up to 8 phones."
        const val JOIN = "Join with a code"
        const val JOIN_LINE = "Play on this phone."
        const val JOIN_NOTE = "Phones join with the code."
        const val HOST_TITLE = "Party time"
        const val HOST_HINT = "Open **kompyouter.dev** on your phone, tap Party, and type this code."
        const val OPEN_SLOT = "Open slot"
        const val READY = "Ready"
        const val NOT_READY = "Picking a name"
        const val AWAY = "Away"
        const val START = "Start"
        const val JOIN_TITLE = "Join a party"
        const val JOIN_BUTTON = "Join"
        const val NAME = "Name"
        const val EYES = "Eyes on the big screen. The next game starts there, and you play it here."
        const val IM_READY = "I'm ready"
        const val DONE = "done"
        const val FAILED = "failed"
        const val PLAYING = "playing"
        const val AWAY_IN_ROUND = "away"
        const val CONNECTING = "Connecting..."
        const val LOST = "Lost the connection"
        const val HOST_LEFT = "The big screen left"
        const val MENU = "Menu"
        const val OK = "OK"
        const val REJOIN = "Rejoin"
        const val ROUNDS = "Rounds"
        const val SPEED = "Speed"
        const val GAMES = "Games"
        const val LOCKED_HINT = "Locked districts can't be picked yet."
        const val EVERYONE_ELSE = "Everyone else"
        const val PLAY_AGAIN = "Play again"
        const val LEAVE = "Leave"
        const val WAITING = "Waiting for the big screen"
        const val EYES_UP = "Eyes on the big screen"
        const val THIS_ROUND = "This round"
        const val TOTAL = "Total"

        fun placeChange(places: Int): String =
            when {
                places > 0 -> "up $places ${if (places == 1) "place" else "places"}"
                else -> "down ${-places} ${if (places == -1) "place" else "places"}"
            }

        fun gap(gap: ScoreGap): String =
            when (gap) {
                is ScoreGap.Ahead -> "${grouped(gap.points)} ahead of ${gap.of}"
                is ScoreGap.Behind -> "${grouped(gap.points)} behind ${gap.of}"
            }

        fun speed(speed: PartySpeed): String =
            when (speed) {
                PartySpeed.Chill -> "Chill"
                PartySpeed.Normal -> "Normal"
                PartySpeed.Spicy -> "Spicy"
            }

        fun district(district: District): String =
            when (district) {
                District.SiliconStreet -> "Silicon"
                District.OsDiner -> "OS"
                District.NetworkDocks -> "Network"
                District.MemoryLane -> "Memory"
                District.CodeLibrary -> "Code"
            }

        fun nextRound(seconds: Int): String = "Next round in $seconds"

        fun finalResults(seconds: Int): String = "Final results in $seconds"

        fun ofRounds(rounds: Int): String = "of $rounds"

        fun wins(name: String): String = "$name wins!"

        fun roundStanding(
            place: Int,
            gain: Int,
            total: Int,
        ): String = "${ordinal(place)} place · +$gain · ${grouped(total)} pts"

        fun placed(place: Int): String = "You placed ${ordinal(place)}!"

        fun total(points: Int): String = grouped(points)

        fun everyoneElse(
            place: Int,
            name: String,
        ): String = "$place. $name"

        fun rounds(
            rounds: Int,
            districts: Int,
        ): String =
            if (districts ==
                District.entries.size
            ) {
                "$rounds rounds, all districts"
            } else {
                "$rounds rounds, $districts of 5 districts"
            }

        fun lobbyRounds(rounds: Int): String = "$rounds rounds"

        fun round(
            round: Int,
            rounds: Int,
        ): String = "Round $round of $rounds"

        fun roundTitle(round: Int): String = "Round $round"

        fun playerRound(
            name: String,
            round: Int,
        ): String = "$name, round $round"

        fun roundPoints(points: Int): String = "+$points"

        fun ordinal(place: Int): String {
            val suffix =
                when {
                    place % 100 in 11..13 -> "th"
                    place % 10 == 1 -> "st"
                    place % 10 == 2 -> "nd"
                    place % 10 == 3 -> "rd"
                    else -> "th"
                }
            return "$place$suffix"
        }

        private fun grouped(points: Int): String =
            points
                .toString()
                .reversed()
                .chunked(3)
                .joinToString(",")
                .reversed()

        fun refusal(reason: JoinRefusal): String =
            when (reason) {
                JoinRefusal.NoRoom -> "No party with that code"
                JoinRefusal.Started -> "That party already started"
                JoinRefusal.Full -> "That party is full"
                JoinRefusal.BadName -> "Pick a name first"
            }
    }

    object Arcade {
        const val RULES = "4 lives, gets faster every 4 wins"
        const val BEST = "Best"
        const val SCORE = "Score"
        const val NEW_BEST = "New best!"
        const val GAME_OVER = "Game over"
        const val AGAIN = "Again"
        const val GALLERY = "Gallery"

        fun open(
            open: Int,
            total: Int,
        ): String = "$open of $total open"

        fun best(points: Int): String = "Best $points"
    }

    object Remix {
        const val TITLE = "Remix"
        const val TAGLINE = "same games. my rules_"
        const val BEST_SCORE = "Best score"
        const val SCORE_LOWER = "score"
        const val GLITCHY_BADGE = "GLITCHY ×2"
        const val GAMBLE_SAFE = "Safe"
        const val GAMBLE_SAFE_DESC = "Next 3 games: normal."
        const val GAMBLE_GLITCHY = "Glitchy"
        const val GAMBLE_GLITCHY_DESC = "Next 3 games: a rule on every one.\nPoints ×2"
        const val BOOTH = "REMIX"
        const val OVER = "remix over_"
        const val NEW_CARD = "New card"
        const val CONTINUE = "Continue"
        const val PLAY = "Play"
        const val FLIPPED_COMMAND = "Sort it!"

        fun cards(
            found: Int,
            total: Int,
        ): String = "Remix cards: $found of $total"

        fun nextCard(wins: Int): String = "Next card at $wins wins"

        fun bestRun(wins: Int): String = "best run: $wins wins"

        fun combo(count: Int): String = "combo $count"

        fun multiplier(value: Int): String = "×$value"

        fun best(points: Int): String = "Best ${formatScore(points)}"

        fun summary(
            wins: Int,
            longestCombo: Int,
        ): String = "$wins wins · longest combo $longestCombo"

        fun formatScore(points: Int): String {
            val digits = points.toString()
            return buildString {
                digits.forEachIndexed { index, ch ->
                    val remaining = digits.length - index
                    if (index > 0 && remaining % 3 == 0) append(',')
                    append(ch)
                }
            }
        }
    }

    object Settings {
        const val TITLE = "Settings"
        const val MUSIC = "Music"
        const val EFFECTS = "Effects"
        const val VIBRATION = "Vibration"
        const val REDUCE_MOTION = "Reduce motion"
        const val FULLSCREEN = "Fullscreen"
        const val CREDITS = "Credits"
        const val RESET = "Reset progress"
        const val REALLY = "Really?"
        const val RESET_WARNING = "Kompy will forget you. All districts, cards and best scores are erased."
        const val KEEP = "Keep it"
        const val ERASE = "Erase"
    }

    object Credits {
        const val THANKS = "Thank you for playing"
        const val TAP_TO_CONTINUE = "tap to continue"
    }

    object Daily {
        const val FASTER = "Faster!"

        fun hint(game: MicrogameId): String? =
            when (game) {
                MicrogameId.BitFlip -> "Tap switches to make the number"

                MicrogameId.GateKeeper -> "Flip the switches to light the lamp"

                MicrogameId.ClockTick -> "Tap when the pulse hits the gate"

                MicrogameId.PixelMix -> "Mix R, G and B to match the target"

                MicrogameId.CoreJuggle -> "Serve the hungriest customer first"

                MicrogameId.LockIt -> "Tap the lock as the first thread arrives"

                MicrogameId.Interrupt -> "Tap each device while it rings"

                MicrogameId.Untangle -> "Tap one diner inside the loop"

                MicrogameId.PacketRush -> "Swipe each packet to its house"

                MicrogameId.Firewall -> "Tap only the spiky packets"

                MicrogameId.LostPacket -> "Tap the missing numbers"

                MicrogameId.NameLookup -> "Drag the name onto its address"

                MicrogameId.Sweep -> "Tap the boxes main can't reach"

                MicrogameId.CacheCatch -> "Keep the items asked for next"

                MicrogameId.Defrag -> "Swipe files up to close the gaps"

                MicrogameId.StackTower -> "Tap functions in the order they return"

                MicrogameId.SameList -> "Pick what the list holds at the end"

                MicrogameId.FindTheBug -> "Tap the piece that breaks the output"

                MicrogameId.LoopCount -> "Count what the loop prints"

                MicrogameId.MissingPiece -> "Tap the piece that fills the gap"

                MicrogameId.FullAdder,
                MicrogameId.DinnerRush,
                MicrogameId.TrafficJam,
                MicrogameId.MemoryLeak,
                MicrogameId.InfiniteLoop,
                -> null
            }

        fun done(games: Int): String = "$games of 5 done"

        fun nextUp(district: District): String = "Next up: ${district(district)}"

        fun bugBy(name: String): String = "Bonus bug by u/$name"
    }

    object Kernel {
        const val NAME = "Kernel Panic"
        const val COMPLETE_START = "Komp·"
        const val COMPLETE_YOU = "you"
        const val COMPLETE_END = "·ter."
        const val COMPLETE_STAMP = "COMPLETE"
        val fakeButtons = listOf("PRESS ME", "no, me")

        fun progress(
            phase: Int,
            phases: Int,
        ): String = "$NAME  $phase/$phases"

        fun retryPhase(phase: Int): String = "Retry phase $phase"

        const val PATCH_IT = "Patch it"
        const val PATCHED = "patched"
        const val CORE = "Kernel Core"
        const val NEXT_PHASE = "next phase"
        const val LAUGH = "ha"

        fun phaseTitle(
            phase: Int,
            phases: Int,
            name: String,
        ): String = "Phase $phase of $phases: $name"

        fun trick(effect: GlitchEffect?): String =
            when (effect) {
                GlitchEffect.Mirror -> "Mirror!"
                GlitchEffect.UpsideDown -> "Upside down!"
                GlitchEffect.Blink -> "Blink!"
                GlitchEffect.DoubleTime -> "Double time!"
                GlitchEffect.ColourSwap -> "Pink swap!"
                GlitchEffect.FakeButtons -> "Fake buttons!"
                GlitchEffect.Junk -> "Junk!"
                null -> "No more tricks!"
            }
    }

    object System {
        const val ROTATE_DEVICE = "Turn your device sideways"
    }

    fun district(district: District): String =
        when (district) {
            District.SiliconStreet -> "Silicon Street"
            District.OsDiner -> "OS Diner"
            District.NetworkDocks -> "Network Docks"
            District.MemoryLane -> "Memory Lane"
            District.CodeLibrary -> "Code Library"
        }

    fun command(play: MicrogamePlay<*>): String =
        when (play) {
            is BitFlipPlay -> "Make ${play.round.target}!"
            is GateKeeperPlay -> "Light it!"
            is ClockTickPlay -> "On the beat!"
            is PixelMixPlay -> "Match it!"
            is FullAdderPlay -> "Add them!"
            is CoreJugglePlay -> "Serve!"
            is LockItPlay -> "Lock it!"
            is InterruptPlay -> "Answer it!"
            is UntanglePlay -> "Break the loop!"
            is DinnerRushPlay -> "Rush hour!"
            is PacketRushPlay -> "Route it!"
            is FirewallPlay -> "Block it!"
            is LostPacketPlay -> "Resend!"
            is NameLookupPlay -> "Look it up!"
            is TrafficJamPlay -> "Clear the jam!"
            is SweepPlay -> "Sweep!"
            is CacheCatchPlay -> "Keep it close!"
            is DefragPlay -> "Defrag!"
            is StackTowerPlay -> "Return!"
            is MemoryLeakPlay -> "Plug the leak!"
            is SameListPlay -> "Predict!"
            is FindTheBugPlay -> "Find the bug!"
            is LoopCountPlay -> "How many?"
            is MissingPiecePlay -> "Fix it!"
            is InfiniteLoopPlay -> "Break it!"
        }

    fun microgame(microgame: MicrogameId): String =
        when (microgame) {
            MicrogameId.BitFlip -> "Bit Flip"
            MicrogameId.GateKeeper -> "Gate Keeper"
            MicrogameId.ClockTick -> "Clock Tick"
            MicrogameId.PixelMix -> "Pixel Mix"
            MicrogameId.FullAdder -> "Full Adder"
            MicrogameId.CoreJuggle -> "Core Juggle"
            MicrogameId.LockIt -> "Lock It"
            MicrogameId.Interrupt -> "Interrupt!"
            MicrogameId.Untangle -> "Untangle"
            MicrogameId.DinnerRush -> "Dinner Rush"
            MicrogameId.PacketRush -> "Packet Rush"
            MicrogameId.Firewall -> "Firewall"
            MicrogameId.LostPacket -> "Lost Packet"
            MicrogameId.NameLookup -> "Name Lookup"
            MicrogameId.TrafficJam -> "Traffic Jam"
            MicrogameId.Sweep -> "Sweep"
            MicrogameId.CacheCatch -> "Cache Catch"
            MicrogameId.Defrag -> "Defrag"
            MicrogameId.StackTower -> "Stack Tower"
            MicrogameId.MemoryLeak -> "Memory Leak"
            MicrogameId.SameList -> "Same List?"
            MicrogameId.FindTheBug -> "Find the Bug"
            MicrogameId.LoopCount -> "Loop Count"
            MicrogameId.MissingPiece -> "Missing Piece"
            MicrogameId.InfiniteLoop -> "Infinite Loop"
        }
}
