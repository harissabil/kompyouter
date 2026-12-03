package id.harissabil.kompyouter.core.game

import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.progress.SaveData

object Arcade {
    val tiles: Map<District, List<MicrogameId>> = Microgames.plans.mapValues { (_, plan) -> plan.pool + plan.boss }

    fun open(
        game: MicrogameId,
        save: SaveData,
    ): Boolean =
        if (game in
            Microgames.bosses
        ) {
            (save.clears[game] ?: 0) > 0
        } else {
            game in save.metGames || (save.clears[game] ?: 0) > 0
        }

    fun openCount(save: SaveData): Int = tiles.values.flatten().count { open(it, save) }

    fun best(
        game: MicrogameId,
        save: SaveData,
    ): Int = save.highScores[game] ?: 0
}
