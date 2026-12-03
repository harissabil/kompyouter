package id.harissabil.kompyouter

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SceneCursorTest {
    private val sources = File("src/commonMain/kotlin").walk().filter { it.extension == "kt" }.toList()
    private val sceneDeclaration = Regex("""@Composable\s+fun (\w+Scene)\(""")

    @Test
    fun everySceneRendersThroughStageBoxSoItDrawsTheYouCursor() {
        val scenes =
            sources.flatMap { file ->
                sceneDeclaration.findAll(file.readText()).map { it.groupValues[1] to file }
            }
        assertTrue(scenes.size >= 15, "found ${scenes.size} scenes")
        scenes.forEach { (name, file) ->
            val body = file.readText().substringAfter("fun $name(").substringBefore("\n}\n")
            assertTrue("StageBox(" in body, "$name in ${file.name} must render through StageBox")
        }
    }

    @Test
    fun onlyStageBoxHidesTheSystemCursor() {
        val use = Regex("""(?<!Modifier)\.hiddenSystemCursor\(\)""")
        val hiders = sources.filter { use.containsMatchIn(it.readText()) }.map { it.name }
        assertEquals(listOf("Viewport.kt"), hiders)
    }
}
