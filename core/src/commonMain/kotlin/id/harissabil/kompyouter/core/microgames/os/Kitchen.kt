package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.ScenePoint
import kotlin.math.hypot
import kotlin.math.max

enum class Dish { Small, Big }

data class Customer(
    val id: Int,
    val arrivesAt: Long,
    val dish: Dish,
)

data class Seated(
    val customer: Customer,
    val seat: Int,
)

data class Serving(
    val customer: Customer,
    val stove: Int,
    val seat: Int,
    val startedAt: Long,
)

data class KitchenLayout(
    val seats: List<ScenePoint>,
    val stoves: List<ScenePoint>,
)

data class Kitchen(
    val layout: KitchenLayout,
    val hungerMillis: Long,
    val smallCookMillis: Long,
    val bigCookMillis: Long,
    val arriving: List<Customer>,
    val waiting: List<Seated>,
    val served: List<Serving>,
    val refusedAt: Long?,
) {
    private fun cookMillis(dish: Dish): Long =
        when (dish) {
            Dish.Small -> smallCookMillis
            Dish.Big -> bigCookMillis
        }

    fun fairlySpaced(marginMillis: Long): Kitchen {
        val stoveFreeAt = MutableList(layout.stoves.size) { 0L }
        val spaced =
            arriving.sortedBy { it.arrivesAt }.map { customer ->
                val stove = stoveFreeAt.indices.minBy { stoveFreeAt[it] }
                val arrivesAt = max(customer.arrivesAt, stoveFreeAt[stove] - (hungerMillis - marginMillis))
                stoveFreeAt[stove] = max(arrivesAt, stoveFreeAt[stove]) + cookMillis(customer.dish)
                customer.copy(arrivesAt = arrivesAt)
            }
        return copy(arriving = spaced)
    }

    fun cookingOn(
        stove: Int,
        nowMillis: Long,
    ): Serving? = served.lastOrNull { it.stove == stove && it.startedAt + cookMillis(it.customer.dish) > nowMillis }

    fun hunger(
        seated: Seated,
        nowMillis: Long,
    ): Float = ((nowMillis - seated.customer.arrivesAt).toFloat() / hungerMillis).coerceIn(0f, 1f)

    fun emptied(nowMillis: Long): Boolean =
        arriving.isEmpty() && waiting.isEmpty() && layout.stoves.indices.none { cookingOn(it, nowMillis) != null }

    fun stormedOff(nowMillis: Long): Boolean = waiting.any { nowMillis - it.customer.arrivesAt >= hungerMillis }

    fun seatArrivals(nowMillis: Long): Kitchen {
        val (due, later) = arriving.partition { it.arrivesAt <= nowMillis }
        val seated =
            due.fold(waiting) { taken, customer ->
                val seats = layout.seats.size
                val free =
                    (0 until seats)
                        .map { (customer.id + it) % seats }
                        .first { seat -> taken.none { it.seat == seat } }
                taken + Seated(customer, free)
            }
        return copy(arriving = later, waiting = seated)
    }

    fun tap(
        at: ScenePoint,
        nowMillis: Long,
    ): Kitchen {
        val tapped =
            waiting.firstOrNull {
                val seat = layout.seats[it.seat]
                hypot(seat.x - at.x, seat.y - at.y) < CUSTOMER_RADIUS
            } ?: return this
        val stove =
            layout.stoves.indices.firstOrNull { cookingOn(it, nowMillis) == null } ?: return copy(refusedAt = nowMillis)
        return copy(
            waiting = waiting - tapped,
            served = served + Serving(tapped.customer, stove, tapped.seat, nowMillis),
        )
    }

    companion object {
        private const val CUSTOMER_RADIUS = 66f
        const val SEAT_Y = 455f
        const val STOVE_Y = 326f
    }
}
