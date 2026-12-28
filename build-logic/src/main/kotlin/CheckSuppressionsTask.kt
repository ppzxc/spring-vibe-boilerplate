import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/** Fails on comments that switch a tool off without a reason. */
abstract class CheckSuppressionsTask : DefaultTask() {
	@get:InputFiles
	@get:PathSensitive(PathSensitivity.RELATIVE)
	abstract val sources: ConfigurableFileCollection

	@TaskAction
	fun check() {
		val violations = sources.files.sorted().flatMap { file ->
			file.readLines().mapIndexedNotNull { index, line ->
				FORBIDDEN.find(line)?.let { "  - ${file.path}:${index + 1}: ${it.value}" }
			}
		}
		if (violations.isNotEmpty()) {
			throw GradleException(
				"Use @SuppressWarnings with a comment that gives the reason instead of:\n" + violations.joinToString("\n"),
			)
		}
	}

	private companion object {
		val FORBIDDEN = Regex("NOPMD|CPD-OFF|noinspection|spotless:off|@SuppressFBWarnings")
	}
}
