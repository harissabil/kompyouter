package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.MicrogameId

object StageCopy {
    const val SPEED_UP = "Speed up!"
    const val GAME_OVER = "Game over!"
    const val PLAY_AGAIN = "Tap to play again"

    fun command(microgame: MicrogameId): String =
        when (microgame) {
            MicrogameId.PacketRush -> "Route it!"
        }
}
