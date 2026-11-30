package id.harissabil.kompyouter.core.story

object MenuCopy {
    const val TITLE = "Main menu"
    const val STORY = "Story"
    const val PARTY = "Party"
    const val ARCADE = "Arcade"
    const val KOMPYDEX = "Kompydex"
    const val REMIX = "Remix"
    const val REMIX_LOCKED_MARK = "?"

    const val STORY_TAGLINE = "Get the YOU back"
    const val PARTY_TAGLINE = "Up to 8 phones, one screen"
    const val ARCADE_TAGLINE = "Replay any game you've met"
    const val REMIX_LOCKED_TAGLINE = "Fix the whole city first"

    fun kompydexTagline(
        found: Int,
        total: Int,
    ): String = "$found of $total cards found"

    private const val REMIX_LOCKED_TIP = "Remix opens once the whole city is back online. No pressure. Some pressure."

    private val tips =
        listOf(
            "Every microgame teaches a real part of a computer. Check the Kompydex!",
            "Party mode: up to eight phones, one big screen, zero mercy.",
            "Arcade lets you replay any microgame you've met. Beat your best!",
            "If it's pink and spiky, don't let it in.",
            "I'm a monitor. I watch everything. Mostly cat videos.",
            "Gary says hello. Gary did not say hello.",
        )

    val lockedRemixTips: List<String> = tips + REMIX_LOCKED_TIP
}
