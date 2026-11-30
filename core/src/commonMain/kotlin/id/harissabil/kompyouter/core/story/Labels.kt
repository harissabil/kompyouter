package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District

object Labels {
    object Title {
        const val PRESS_START = "Press start"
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
        const val QUIT = "Quit to map"
        const val QUIT_QUESTION = "Quit to the map?"
        const val KEEP_PLAYING = "Keep playing"
    }

    object Stage {
        const val SPEED_UP = "Speed up!"
        const val GAME_OVER = "Game over!"
        const val PLAY_AGAIN = "Tap to play again"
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
}
