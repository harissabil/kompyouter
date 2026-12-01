package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.ScenePoint

fun Kitchen.hungriestSeat(nowMillis: Long): ScenePoint? {
    if (layout.stoves.indices.none { cookingOn(it, nowMillis) == null }) return null
    val hungriest = waiting.maxByOrNull { hunger(it, nowMillis) } ?: return null
    return layout.seats[hungriest.seat]
}
