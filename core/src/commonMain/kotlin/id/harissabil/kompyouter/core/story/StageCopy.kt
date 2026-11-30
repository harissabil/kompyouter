package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.MicrogameId

object StageCopy {
    fun command(microgame: MicrogameId): String =
        when (microgame) {
            MicrogameId.PacketRush -> "Route it!"
        }
}
