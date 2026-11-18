package corobs

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Corobs is pure: the build declares no main-scope dependency, and the library imports nothing
 * but the Kotlin standard library and the JDK, so no I/O, network or LLM client is reachable.
 */
class PurityTest {
    @Test
    fun theBuildDeclaresNoMainScopeDependency() {
        val path = System.getProperty("corobs.buildFile") ?: File("build.gradle.kts").path
        val text = File(path).readText(Charsets.UTF_8)
        assertFalse(Regex("""\b(api|implementation|runtimeOnly|compileOnly)\s*\(""").containsMatchIn(text))
    }

    @Test
    fun theLibraryImportsOnlyKotlinAndTheJdk() {
        val sources = File("src/main/kotlin")
        val files = sources.walkTopDown().filter { it.extension == "kt" }.toList()
        assertTrue(files.isNotEmpty())
        for (file in files) {
            for (line in file.readLines()) {
                val trimmed = line.trim()
                if (!trimmed.startsWith("import ")) continue
                val module = trimmed.removePrefix("import ").trim()
                val root = module.substringBefore('.')
                assertTrue(
                    root == "kotlin" || root == "java" || module.startsWith("corobs."),
                    "$file imports $module",
                )
            }
        }
    }
}
