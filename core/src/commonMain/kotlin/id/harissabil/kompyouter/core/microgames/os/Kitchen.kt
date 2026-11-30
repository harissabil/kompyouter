package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.ScenePoint
import kotlin.math.abs

data class Ticket(
    val id: Int,
    val dots: Int,
    val arrivesAt: Long,
    val cookMillis: Long,
)

sealed interface Order {
    val ticket: Ticket

    data class Waiting(
        override val ticket: Ticket,
    ) : Order

    data class Cooking(
        override val ticket: Ticket,
        val core: Int,
        val startedAt: Long,
    ) : Order {
        fun doneAt(): Long = startedAt + ticket.cookMillis
    }
}

data class KitchenLayout(
    val stoveXs: List<Float>,
    val stoveY: Float,
    val firstSlotX: Float,
    val slotStep: Float,
    val slotY: Float,
) {
    fun slot(index: Int): ScenePoint = ScenePoint(firstSlotX + index * slotStep, slotY)
}

data class Kitchen(
    val layout: KitchenLayout,
    val starveMillis: Long,
    val orders: List<Order>,
) {
    fun waiting(nowMillis: Long): List<Order.Waiting> =
        orders
            .filterIsInstance<Order.Waiting>()
            .filter {
                it.ticket.arrivesAt <= nowMillis
            }.sortedBy { it.ticket.arrivesAt }

    fun cookingOn(
        core: Int,
        nowMillis: Long,
    ): Order.Cooking? =
        orders.filterIsInstance<Order.Cooking>().firstOrNull {
            it.core == core &&
                it.doneAt() > nowMillis
        }

    fun hunger(
        waiting: Order.Waiting,
        nowMillis: Long,
    ): Float = ((nowMillis - waiting.ticket.arrivesAt).toFloat() / starveMillis).coerceIn(0f, 1f)

    fun starved(nowMillis: Long): Boolean = waiting(nowMillis).any { nowMillis - it.ticket.arrivesAt >= starveMillis }

    fun drop(
        from: ScenePoint,
        to: ScenePoint,
        nowMillis: Long,
    ): Kitchen {
        val queue = waiting(nowMillis)
        val picked =
            queue.indices.firstOrNull { index ->
                val slot = layout.slot(index)
                abs(slot.x - from.x) < TICKET_HALF_WIDTH + GRAB_MARGIN &&
                    abs(slot.y - from.y) < TICKET_HALF_HEIGHT + GRAB_MARGIN
            } ?: return this
        val landing = layout.slot(picked).let { ScenePoint(it.x + to.x - from.x, it.y + to.y - from.y) }
        val core =
            layout.stoveXs.indices.firstOrNull { core ->
                abs(layout.stoveXs[core] - landing.x) < STOVE_HALF_WIDTH && abs(layout.stoveY - landing.y) < STOVE_REACH
            } ?: return this
        if (cookingOn(core, nowMillis) != null) return this
        val ticket = queue[picked].ticket
        return copy(orders = orders.map { if (it.ticket == ticket) Order.Cooking(ticket, core, nowMillis) else it })
    }

    companion object {
        const val TICKET_HALF_WIDTH = 46f
        const val TICKET_HALF_HEIGHT = 56f
        const val STOVE_HALF_WIDTH = 140f
        const val STOVE_REACH = 150f
        private const val GRAB_MARGIN = 14f
    }
}
