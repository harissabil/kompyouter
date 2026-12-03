package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import kotlin.random.Random

enum class Speaker { Kompy, Bitsy, Sched, Pax, Gary, Inter, Glitch }

data class Line(
    val speaker: Speaker,
    val text: String,
)

enum class Layout { Wide, Close, Two, Impact, Caption }

enum class StoryCue { CrashSting, MusicClimax }

enum class PanelArt {
    CityAsleep,
    KompyAsleep,
    Yoink,
    KompyCrash,
    SafeMode,
    PartsPile,
    YouBuilt,
    KompyClose,
    CityMapReveal,
    SiliconNight,
    CoveredEars,
    GlitchedSign,
    BitsyGrabsYou,
    SignsFixed,
    ChipShard,
    BuzzingStreetlight,
    DinerSwamped,
    JammedRail,
    MilkshakeBooth,
    NameTagTicket,
    TuesdayTrays,
    StovesSizzling,
    AlmostSat,
    NapkinFragment,
    DocksNight,
    ScribbledLabel,
    GlitchPostman,
    PaxOffersBoard,
    MailInLines,
    FragmentToss,
    PinkFootprints,
    BuriedWarehouse,
    GaryClimbsOut,
    GlitchFakeArrows,
    BigBroom,
    GaryGlares,
    SpotlessWarehouse,
    FragmentSlide,
    GaryArmsFolded,
    BroomAtLibrary,
    FlappingBooks,
    PinkScribbles,
    GlitchCrayon,
    InterPeers,
    BooksShelved,
    BookmarkFragment,
    KernelKey,
    KernelStairs,
    GlitchNest,
    GlitchRising,
    GlitchPatched,
    JarCracks,
    YouFliesHome,
    YouStill,
    KompyLooksOut,
    KompyWarm,
    Sunrise,
    PinkPixel,
    RemixBooth,
    RemixUpsideDown,
}

data class KernelBreak(
    val glitch: String,
    val kompy: String,
)

data class Panel(
    val layout: Layout,
    val art: PanelArt,
    val lines: List<Line>,
    val captions: List<String> = emptyList(),
    val inset: Speaker? = null,
    val soundWord: String? = null,
    val cue: StoryCue? = null,
)

data class IntroCard(
    val name: String,
    val tag: String,
    val bio: String,
)

data class HostLines(
    val win: List<String>,
    val loss: List<String>,
    val speedUp: String,
    val lastLife: String,
    val stageClear: String,
)

data class GuidedLines(
    val start: String,
    val pointAt: String,
    val wrongTotal: String,
    val correct: String,
    val after: List<String>,
)

data class DistrictScript(
    val host: Speaker,
    val introCard: IntroCard,
    val intro: List<Panel>,
    val bossIntro: List<Line>,
    val outro: List<Panel>,
    val lines: HostLines,
)

object Script {
    fun name(speaker: Speaker): String =
        when (speaker) {
            Speaker.Kompy -> "Kompy"
            Speaker.Bitsy -> "Bitsy"
            Speaker.Sched -> "Sched"
            Speaker.Pax -> "Pax"
            Speaker.Gary -> "Gary"
            Speaker.Inter -> "Inter"
            Speaker.Glitch -> "Glitch"
        }

    const val STAGE_CLEAR_BANNER = "Back online!"
    const val NEW_BEST = "New best!"
    const val RUN_OVER = "Run over"

    val glitchGameOverLines =
        listOf(
            "crashed_",
            "have you tried turning it off and on again_",
            "that's my favourite sound_",
            "again? again_",
        )

    fun gameOverLog(
        district: String,
        cleared: Int,
        cause: String,
    ): List<String> =
        listOf(
            "*** FATAL ERROR in $district.exe ***",
            "lives remaining: 0",
            "games cleared: $cleared",
            "cause: $cause",
        )

    val siliconStreet =
        DistrictScript(
            host = Speaker.Bitsy,
            introCard =
                IntroCard(
                    name = "Bitsy",
                    tag = "Silicon Street · one bit",
                    bio = "Can say yes. Can say no. Says both, constantly.",
                ),
            intro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.SiliconNight,
                        listOf(Line(Speaker.Bitsy, "1! 0! 1! 1! 0!")),
                        captions = listOf("Silicon Street. 03:20 AM."),
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.CoveredEars,
                        listOf(Line(Speaker.Kompy, "Bitsy! BITSY! Use your words!"), Line(Speaker.Bitsy, "...1?")),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.GlitchedSign,
                        listOf(Line(Speaker.Glitch, "flipped a few bits. you're welcome_")),
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.BitsyGrabsYou,
                        listOf(
                            Line(Speaker.Bitsy, "YES! YES YES!"),
                            Line(Speaker.Kompy, "I think that means \"please help.\""),
                        ),
                        inset = Speaker.Kompy,
                    ),
                ),
            bossIntro =
                listOf(
                    Line(Speaker.Bitsy, "1 + 1 = ...?!"),
                    Line(Speaker.Glitch, "carry the one. if you can_"),
                ),
            outro =
                listOf(
                    Panel(Layout.Wide, PanelArt.SignsFixed, listOf(Line(Speaker.Bitsy, "1. 1. 1!"))),
                    Panel(
                        Layout.Two,
                        PanelArt.ChipShard,
                        listOf(
                            Line(Speaker.Kompy, "A key fragment! Bitsy, you're amazing!"),
                            Line(Speaker.Bitsy, "YES."),
                        ),
                        inset = Speaker.Kompy,
                    ),
                    Panel(
                        Layout.Caption,
                        PanelArt.BuzzingStreetlight,
                        listOf(Line(Speaker.Glitch, "one down. four to go. i'm counting too_")),
                    ),
                ),
            lines =
                HostLines(
                    win = listOf("1!", "YES!", "1 1 1!"),
                    loss = listOf("0!", "NO!", "0 0 0..."),
                    speedUp = "1 1 1 1 1!",
                    lastLife = "...1?",
                    stageClear = "1! 1! YES!",
                ),
        )

    val osDiner =
        DistrictScript(
            host = Speaker.Sched,
            introCard =
                IntroCard(
                    name = "Sched",
                    tag = "OS Diner · scheduler",
                    bio = "Four cores, ninety orders, zero chairs.",
                ),
            intro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.DinerSwamped,
                        listOf(Line(Speaker.Sched, "Order 41, order 42, order 43, order 41 AGAIN...")),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.JammedRail,
                        listOf(Line(Speaker.Sched, "Someone jammed my rail! Nothing reaches the stoves!")),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.MilkshakeBooth,
                        listOf(Line(Speaker.Glitch, "i ordered everything. at once_")),
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.NameTagTicket,
                        listOf(
                            Line(Speaker.Sched, "You. New hire. Three cores, ninety orders. Go!"),
                            Line(Speaker.Kompy, "That's a lot of orders."),
                        ),
                        inset = Speaker.Kompy,
                    ),
                    Panel(Layout.Close, PanelArt.TuesdayTrays, listOf(Line(Speaker.Sched, "That's a Tuesday."))),
                ),
            bossIntro =
                listOf(
                    Line(Speaker.Sched, "Doors open in three, two..."),
                    Line(Speaker.Glitch, "i brought friends. hungry ones_"),
                ),
            outro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.StovesSizzling,
                        listOf(Line(Speaker.Sched, "Order up! Order up! Order... all done?")),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.AlmostSat,
                        listOf(Line(Speaker.Sched, "I nearly sat down. Don't tell anyone.")),
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.NapkinFragment,
                        listOf(
                            Line(Speaker.Sched, "Your tip. Fragment number two."),
                            Line(Speaker.Kompy, "Two! We're unstoppable!"),
                        ),
                        inset = Speaker.Kompy,
                    ),
                ),
            lines =
                HostLines(
                    win = listOf("Order up!", "Next ticket!", "Table four is happy!"),
                    loss = listOf("Order cancelled!", "Customer left!", "We'll comp that one."),
                    speedUp = "Lunch rush!",
                    lastLife = "Last table. Make it count.",
                    stageClear = "Kitchen's running! Take a bow!",
                ),
        )

    val networkDocks =
        DistrictScript(
            host = Speaker.Pax,
            introCard =
                IntroCard(
                    name = "Pax",
                    tag = "Network Docks · router",
                    bio = "Delivers anything, anywhere. Mostly the right place.",
                ),
            intro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.DocksNight,
                        listOf(Line(Speaker.Pax, "Delivery! Delivery! Delivery to... uh...")),
                        captions = listOf("Network Docks. 03:31 AM."),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.ScribbledLabel,
                        listOf(Line(Speaker.Pax, "Somebody scrambled every address on the docks!")),
                    ),
                    Panel(Layout.Close, PanelArt.GlitchPostman, listOf(Line(Speaker.Glitch, "i am the postman now_"))),
                    Panel(
                        Layout.Two,
                        PanelArt.PaxOffersBoard,
                        listOf(
                            Line(Speaker.Pax, "You read shapes? Sweet. Match the shape, match the house."),
                            Line(Speaker.Pax, "Easy. I've done it a million times. Today. Badly."),
                        ),
                    ),
                ),
            bossIntro =
                listOf(
                    Line(Speaker.Pax, "That's... a LOT of packets."),
                    Line(Speaker.Glitch, "some of them bite_"),
                ),
            outro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.MailInLines,
                        listOf(
                            Line(Speaker.Pax, "Zero wrong deliveries! New record!"),
                            Line(Speaker.Kompy, "The record was... zero?"),
                        ),
                        inset = Speaker.Kompy,
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.FragmentToss,
                        listOf(Line(Speaker.Pax, "Signed, sealed, delivered. That's three.")),
                    ),
                    Panel(
                        Layout.Wide,
                        PanelArt.PinkFootprints,
                        listOf(Line(Speaker.Pax, "Trail goes to Memory Lane. Gary's not gonna like that.")),
                    ),
                ),
            lines =
                HostLines(
                    win = listOf("Delivered!", "Sweet!", "Right house, first try!"),
                    loss = listOf("Wrong house!", "Return to sender!", "Oops. Happens."),
                    speedUp = "Express delivery!",
                    lastLife = "Last envelope! Don't drop it!",
                    stageClear = "Every packet home! You're a legend!",
                ),
        )

    val memoryLane =
        DistrictScript(
            host = Speaker.Gary,
            introCard =
                IntroCard(
                    name = "Gary",
                    tag = "Memory Lane · garbage collector",
                    bio = "Cleans up after everyone. Tells everyone about it.",
                ),
            intro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.BuriedWarehouse,
                        listOf(Line(Speaker.Gary, "Who. Left. All. This. Here.")),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.GaryClimbsOut,
                        listOf(
                            Line(Speaker.Gary, "Half of this is junk. Half is in use."),
                            Line(Speaker.Gary, "Someone mixed them up on purpose."),
                        ),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.GlitchFakeArrows,
                        listOf(Line(Speaker.Glitch, "everything is important. trust me_")),
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.BigBroom,
                        listOf(
                            Line(Speaker.Gary, "Rule one: if main can't reach it, it's junk."),
                            Line(Speaker.Gary, "Sweep something in use and we crash. Then I'm angry."),
                        ),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.GaryGlares,
                        listOf(Line(Speaker.Kompy, "He's always angry."), Line(Speaker.Gary, "I heard that.")),
                        inset = Speaker.Kompy,
                    ),
                ),
            bossIntro =
                listOf(
                    Line(Speaker.Gary, "It's leaking faster than I can sweep."),
                    Line(Speaker.Glitch, "drip drip_"),
                ),
            outro =
                listOf(
                    Panel(Layout.Wide, PanelArt.SpotlessWarehouse, listOf(Line(Speaker.Gary, "Hm. Not bad."))),
                    Panel(
                        Layout.Two,
                        PanelArt.FragmentSlide,
                        listOf(
                            Line(Speaker.Gary, "Found this in the junk. Probably yours."),
                            Line(Speaker.Kompy, "That's Gary for \"thank you.\""),
                        ),
                        inset = Speaker.Kompy,
                    ),
                    Panel(Layout.Close, PanelArt.GaryArmsFolded, listOf(Line(Speaker.Gary, "It is not."))),
                    Panel(
                        Layout.Wide,
                        PanelArt.BroomAtLibrary,
                        listOf(Line(Speaker.Gary, "Your bug went into the Code Library. Wipe your feet.")),
                    ),
                ),
            lines =
                HostLines(
                    win = listOf("Hm.", "Fine.", "That'll do."),
                    loss = listOf("Ugh.", "Crashed it.", "I'm not cleaning that."),
                    speedUp = "Oh, now it gets busy.",
                    lastLife = "Careful. I mean it.",
                    stageClear = "Clean. Clean enough.",
                ),
        )

    val codeLibrary =
        DistrictScript(
            host = Speaker.Inter,
            introCard =
                IntroCard(
                    name = "Inter",
                    tag = "Code Library · interpreter",
                    bio = "Has read every program in the city. Twice. Out loud.",
                ),
            intro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.FlappingBooks,
                        listOf(Line(Speaker.Inter, "Line one. Line two. Line... that wasn't there yesterday.")),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.PinkScribbles,
                        listOf(
                            Line(Speaker.Inter, "Someone has edited the books. Every program now has a bug."),
                            Line(Speaker.Inter, "When I read them, the city does what they say."),
                        ),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.GlitchCrayon,
                        listOf(Line(Speaker.Glitch, "while true. you're welcome_")),
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.InterPeers,
                        listOf(
                            Line(Speaker.Inter, "You can read code? Wonderful. Read it exactly as written."),
                            Line(Speaker.Inter, "Not as you hope it is. Computers don't hope."),
                        ),
                    ),
                ),
            bossIntro =
                listOf(
                    Line(Speaker.Inter, "This loop has no way out. The shelves are shaking."),
                    Line(Speaker.Glitch, "round and round_"),
                ),
            outro =
                listOf(
                    Panel(
                        Layout.Wide,
                        PanelArt.BooksShelved,
                        listOf(Line(Speaker.Inter, "Every program reads correctly. As it should.")),
                    ),
                    Panel(
                        Layout.Two,
                        PanelArt.BookmarkFragment,
                        listOf(Line(Speaker.Inter, "The final fragment. It was a bookmark, of course.")),
                    ),
                    Panel(
                        Layout.Close,
                        PanelArt.KernelKey,
                        listOf(
                            Line(Speaker.Kompy, "The KERNEL KEY! We can go down there! Into the dark!"),
                            Line(Speaker.Kompy, "...after you."),
                        ),
                        inset = Speaker.Kompy,
                    ),
                ),
            lines =
                HostLines(
                    win = listOf("Correct.", "As written.", "Precisely."),
                    loss = listOf("Incorrect.", "Read it again.", "That is not what it says."),
                    speedUp = "Reading speed: doubled.",
                    lastLife = "One error remaining.",
                    stageClear = "Every line, correct.",
                ),
        )

    val kernelIntro =
        listOf(
            Panel(
                Layout.Wide,
                PanelArt.KernelStairs,
                listOf(Line(Speaker.Kompy, "Kernel. Deepest part of the system. Nobody comes down here.")),
                inset = Speaker.Kompy,
            ),
            Panel(
                Layout.Wide,
                PanelArt.GlitchNest,
                listOf(Line(Speaker.Kompy, "MY YOU! In a JAR!")),
                inset = Speaker.Kompy,
            ),
            Panel(
                Layout.Close,
                PanelArt.GlitchRising,
                listOf(
                    Line(Speaker.Glitch, "you fixed my mess. rude_"),
                    Line(Speaker.Glitch, "let's see you fix all of it at once_"),
                ),
            ),
        )

    val kernelBreaks =
        listOf(
            KernelBreak("which way is up_", "Hang in there!"),
            KernelBreak("pink is the new everything_", "Don't panic! I'm panicking enough for both of us!"),
            KernelBreak("press me. or me. or me_", "Almost there!"),
            KernelBreak("cleanup on every aisle_", "Last one! Last one!"),
            KernelBreak("no more tricks. just me_", "This is it! Everything you've got!"),
        )

    val kernelPatchOffer = Line(Speaker.Kompy, "That phase is nasty. Need a patch?")

    val kernelEnd =
        listOf(
            Panel(Layout.Close, PanelArt.GlitchPatched, listOf(Line(Speaker.Glitch, "ok. ok. patched. fine_"))),
            Panel(Layout.Caption, PanelArt.JarCracks, emptyList()),
        )

    val remixIntro =
        listOf(
            Panel(Layout.Wide, PanelArt.RemixBooth, listOf(Line(Speaker.Glitch, "i'm reformed. mostly_"))),
            Panel(
                Layout.Close,
                PanelArt.RemixUpsideDown,
                listOf(
                    Line(Speaker.Glitch, "same games. new rules. my rules_"),
                    Line(Speaker.Kompy, "It's allowed to do this now?!"),
                ),
                inset = Speaker.Kompy,
            ),
        )

    val remixWin = listOf("lucky_", "ok fine_", "hm_")
    val remixLoss = listOf("hehe_", "again?_", "classic_")
    const val REMIX_SPEED_UP = "speed is a setting_"
    const val REMIX_GAMBLE_OFFER = "safe or glitchy?_"
    const val REMIX_GAMBLE_SAFE = "boring_"
    const val REMIX_GAMBLE_GLITCHY = "now we're talking_"
    const val REMIX_COMBO_MAX = "ok that's kind of impressive_"
    const val REMIX_BOSS = "boss time. good luck. not really_"
    const val REMIX_FINISH = "ok. you win. for real_"

    val ending =
        listOf(
            Panel(Layout.Two, PanelArt.YouFliesHome, listOf(Line(Speaker.Kompy, "Welcome home, YOU!"))),
            Panel(Layout.Close, PanelArt.YouStill, listOf(Line(Speaker.Kompy, "...YOU? Why aren't you moving?"))),
            Panel(
                Layout.Impact,
                PanelArt.KompyLooksOut,
                listOf(
                    Line(Speaker.Kompy, "Oh."),
                    Line(Speaker.Kompy, "A cursor can't move by itself. Somebody has to hold it."),
                ),
                cue = StoryCue.MusicClimax,
            ),
            Panel(
                Layout.Close,
                PanelArt.KompyWarm,
                listOf(
                    Line(Speaker.Kompy, "It was YOU. Out there. The whole time."),
                    Line(Speaker.Kompy, "Thanks for steering."),
                ),
            ),
            Panel(Layout.Wide, PanelArt.Sunrise, emptyList()),
            Panel(Layout.Caption, PanelArt.PinkPixel, listOf(Line(Speaker.Glitch, "good game_"))),
        )

    val credits =
        listOf(
            "C:\\> credits.exe",
            "",
            "KOMPYOUTER",
            "",
            "design, code, art ........ Muhammad Haris Sabil Al Karim",
            "made with ................ Kotlin Multiplatform",
            "                           Compose Multiplatform",
            "                           Ktor",
            "fonts .................... Lilita One, Baloo 2, VT323 (SIL OFL)",
            "music and sound .......... synthesized in code",
            "inspired by .............. the microgame format of",
            "                           Nintendo's WarioWare series",
            "                           and CS Unplugged",
            "",
            "cast",
            "  Kompy .................. the monitor",
            "  YOU .................... you. yes, you.",
            "  Bitsy .................. one bit",
            "  Sched .................. the scheduler",
            "  Pax .................... the router",
            "  Gary ................... the garbage collector",
            "  Inter .................. the interpreter",
            "  Glitch ................. itself",
        )

    val prologue =
        listOf(
            Panel(
                Layout.Wide,
                PanelArt.CityAsleep,
                emptyList(),
                captions = listOf("Inside every computer, there is a city.", "At 3:14 AM, the city is asleep."),
            ),
            Panel(Layout.Close, PanelArt.KompyAsleep, listOf(Line(Speaker.Kompy, "Mmm... five more frames..."))),
            Panel(
                Layout.Impact,
                PanelArt.Yoink,
                listOf(Line(Speaker.Glitch, "this one is mine now_")),
                soundWord = "YOINK!",
            ),
            Panel(
                Layout.Close,
                PanelArt.KompyCrash,
                listOf(Line(Speaker.Kompy, "WHAT. WHO. WHERE IS MY YOU?!")),
                cue = StoryCue.CrashSting,
            ),
            Panel(
                Layout.Close,
                PanelArt.SafeMode,
                listOf(
                    Line(Speaker.Kompy, "Safe mode. I'm in safe mode. This is fine."),
                    Line(Speaker.Kompy, "This is NOT fine."),
                ),
            ),
        )

    val tutorialStart =
        listOf(
            Panel(
                Layout.Wide,
                PanelArt.PartsPile,
                listOf(
                    Line(Speaker.Kompy, "Okay. Okay okay okay. If I can't find my YOU..."),
                    Line(Speaker.Kompy, "...I'll BUILD one!"),
                ),
            ),
            Panel(
                Layout.Close,
                PanelArt.YouBuilt,
                listOf(Line(Speaker.Kompy, "Hello! You're small. Very small. Smaller than I planned.")),
                inset = Speaker.Kompy,
            ),
            Panel(
                Layout.Close,
                PanelArt.KompyClose,
                listOf(
                    Line(Speaker.Kompy, "But a cursor can do ANY job in the city."),
                    Line(Speaker.Kompy, "Let's try one. No pressure. The whole city is broken."),
                ),
            ),
        )

    val guidedBitFlip =
        GuidedLines(
            start = "See the number? Make the lights add up to it!",
            pointAt = "Tap this one!",
            wrongTotal = "Close! Bits are picky. Try another.",
            correct = "YES! That's binary! You're a natural!",
            after =
                listOf(
                    "Real microgames have a fuse. When it burns out, you lose a life.",
                    "Funny. I built you, but who's steering you?",
                    "Ready? Of course you're ready. I built you.",
                ),
        )

    val tutorialEnd =
        listOf(
            Panel(
                Layout.Wide,
                PanelArt.CityMapReveal,
                listOf(
                    Line(Speaker.Kompy, "Every district is broken. Glitch hid in the Kernel."),
                    Line(Speaker.Kompy, "Fix them all, find the key, get my YOU back. Go, YOU!"),
                ),
            ),
        )

    val districts: Map<District, DistrictScript> =
        mapOf(
            District.SiliconStreet to siliconStreet,
            District.OsDiner to osDiner,
            District.NetworkDocks to networkDocks,
            District.MemoryLane to memoryLane,
            District.CodeLibrary to codeLibrary,
        )

    fun pick(
        lines: List<String>,
        seed: Long,
        turn: Int,
    ): String = lines[pickIndex(lines.size, seed, turn)]

    private fun pickIndex(
        size: Int,
        seed: Long,
        turn: Int,
    ): Int {
        val index = Random(seed + turn * 7919L).nextInt(size)
        return if (turn > 0 && index == pickIndex(size, seed, turn - 1)) (index + 1) % size else index
    }
}
