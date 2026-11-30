package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.ScenePoint

fun Kitchen.serveOldest(nowMillis: Long): Kitchen {
    val free = layout.stoveXs.indices.firstOrNull { cookingOn(it, nowMillis) == null } ?: return this
    if (waiting(nowMillis).isEmpty()) return this
    val from = layout.slot(0)
    val to = ScenePoint(layout.stoveXs[free], layout.stoveY)
    return drop(from, to, nowMillis)
}
