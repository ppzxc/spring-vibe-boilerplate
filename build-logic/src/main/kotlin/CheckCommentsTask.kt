import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

// Text blocks, strings and characters come first, so that a URL inside a string is not taken for a comment.
private val TOKEN = Regex(
	listOf(
		"\"\"\"[\\s\\S]*?(?<!\\\\)\"\"\"",
		"\"[^\"\\\\\\n]*+(?:\\\\.[^\"\\\\\\n]*+)*+\"",
		"'[^'\\\\\\n]*+(?:\\\\.[^'\\\\\\n]*+)*+'",
		"(///[^\\n]*)",
		"(//[^\\n]*|/\\*[\\s\\S]*?\\*/|@[\\w.]*Suppress\\w*Warnings)",
	).joinToString("|"),
)

/** Returns the line and the text of every comment and of every annotation that silences a tool. */
fun findComments(source: String): List<Pair<Int, String>> = TOKEN.findAll(source)
	.filter { it.groupValues[2].isNotEmpty() }
	.map { source.take(it.range.first).count { char -> char == '\n' } + 1 to it.value.lineSequence().first() }
	.toList()

/** Fails on comments, because they excuse a workaround instead of removing it. */
abstract class CheckCommentsTask : DefaultTask() {
	@get:InputFiles
	@get:PathSensitive(PathSensitivity.RELATIVE)
	abstract val sources: ConfigurableFileCollection

	@TaskAction
	fun check() {
		val violations = sources.files.sorted().flatMap { file ->
			findComments(file.readText()).map { (line, text) -> "  - ${file.path}:$line: $text" }
		}
		if (violations.isNotEmpty()) {
			throw GradleException(
				"Comments and @SuppressWarnings are forbidden. Say it with a name, a type or a test, and fix the finding:\n" +
					violations.joinToString("\n"),
			)
		}
	}
}
