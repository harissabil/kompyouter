package id.harissabil.kompyouter.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

@Composable
actual fun rememberSaveStore(): SaveStore =
    remember {
        val file = File(appDataFolder(), "save.json")
        object : SaveStore {
            override fun read(): String? = if (file.isFile) file.readText() else null

            override fun write(text: String) {
                file.parentFile.mkdirs()
                val pending = File(file.parentFile, "save.json.tmp")
                pending.writeText(text)
                Files.move(
                    pending.toPath(),
                    file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            }
        }
    }

private fun appDataFolder(): File {
    val home = System.getProperty("user.home")
    val os = System.getProperty("os.name").lowercase()
    return when {
        os.contains("win") -> File(System.getenv("APPDATA")?.let(::File) ?: File(home, "AppData/Roaming"), "Kompyouter")
        os.contains("mac") -> File(home, "Library/Application Support/Kompyouter")
        else -> File(System.getenv("XDG_DATA_HOME") ?: "$home/.local/share", "kompyouter")
    }
}
