package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District
import kotlin.random.Random

enum class Speaker { Kompy, Pax, Glitch }

data class Line(
    val speaker: Speaker,
    val text: String,
)

enum class Layout { Wide, Close, Two, Impact, Caption }

enum class StoryCue { CrashSting }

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
    DocksNight,
    ScribbledLabel,
    GlitchPostman,
    PaxOffersBoard,
    MailInLines,
    FragmentToss,
    PinkFootprints,
}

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
            Speaker.Pax -> "Pax"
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

    val districts: Map<District, DistrictScript> = mapOf(District.NetworkDocks to networkDocks)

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
