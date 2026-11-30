package id.harissabil.kompyouter.core.game

sealed interface Checkpoint {
    data object Boss : Checkpoint
}

data class StartPoint(
    val district: District,
    val checkpoint: Checkpoint,
)

object StartPoints {
    private val districts =
        mapOf(
            "silicon" to District.SiliconStreet,
            "diner" to District.OsDiner,
            "docks" to District.NetworkDocks,
            "memory" to District.MemoryLane,
            "code" to District.CodeLibrary,
        )
    private val checkpoints = mapOf("boss" to Checkpoint.Boss)

    fun parse(text: String): StartPoint? {
        val parts = text.trim().lowercase().split(":")
        if (parts.size != 2) return null
        val district = districts[parts[0]] ?: return null
        val checkpoint = checkpoints[parts[1]] ?: return null
        return StartPoint(district, checkpoint)
    }
}
