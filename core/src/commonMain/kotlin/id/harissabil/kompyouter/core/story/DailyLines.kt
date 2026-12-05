package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.District

object DailyLines {
    fun kompy(
        district: District,
        won: Boolean,
    ): String =
        when (district) {
            District.SiliconStreet -> {
                if (won) "Bits flipped! Bitsy is doing a happy blink!" else "Wrong bits! Bitsy is blinking in panic!"
            }

            District.OsDiner -> {
                if (won) "Order up! Sched didn't even drop a plate!" else "The diner's on fire! Metaphorically! I hope!"
            }

            District.NetworkDocks -> {
                if (won) "Delivered! Pax is doing a kickflip!" else "Packets everywhere! Pax, catch them!"
            }

            District.MemoryLane -> {
                if (won) "Clean! Gary almost smiled. Almost." else "Memory's full! Gary is NOT happy!"
            }

            District.CodeLibrary -> {
                if (won) "It runs! Inter adjusted his glasses proudly!" else "Syntax error! Inter is sighing loudly!"
            }
        }
}
