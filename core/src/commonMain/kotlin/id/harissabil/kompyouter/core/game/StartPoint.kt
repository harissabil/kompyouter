package id.harissabil.kompyouter.core.game

sealed interface Checkpoint {
    data object Boss : Checkpoint
}

sealed interface StartPoint {
    data object Prologue : StartPoint

    data object Tutorial : StartPoint

    data class Intro(
        val district: District,
    ) : StartPoint

    data class Boss(
        val district: District,
    ) : StartPoint

    data class Outro(
        val district: District,
    ) : StartPoint

    data class Kernel(
        val phase: Int?,
    ) : StartPoint

    data object Ending : StartPoint

    data object Credits : StartPoint

    data object Remix : StartPoint
}

object StartPoints {
    private val districts =
        mapOf(
            "silicon" to District.SiliconStreet,
            "diner" to District.OsDiner,
            "docks" to District.NetworkDocks,
            "memory" to District.MemoryLane,
            "code" to District.CodeLibrary,
        )
    private val checkpoints: Map<String, (District) -> StartPoint> =
        mapOf(
            "intro" to StartPoint::Intro,
            "boss" to StartPoint::Boss,
            "outro" to StartPoint::Outro,
        )

    fun parse(text: String): StartPoint? {
        val parts = text.trim().lowercase().split(":")
        return when (parts.size) {
            1 -> {
                when (parts[0]) {
                    "prologue" -> StartPoint.Prologue
                    "tutorial" -> StartPoint.Tutorial
                    "kernel" -> StartPoint.Kernel(phase = null)
                    "ending" -> StartPoint.Ending
                    "credits" -> StartPoint.Credits
                    "remix" -> StartPoint.Remix
                    else -> null
                }
            }

            2 -> {
                if (parts[0] == "kernel") {
                    return parts[1].toIntOrNull()?.takeIf { it in 1..KernelPanic.phases.size }?.let {
                        StartPoint.Kernel(it - 1)
                    }
                }
                val district = districts[parts[0]] ?: return null
                checkpoints[parts[1]]?.invoke(district)
            }

            else -> {
                null
            }
        }
    }
}
