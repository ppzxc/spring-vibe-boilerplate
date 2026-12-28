import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction

abstract class CheckModuleTask : DefaultTask() {
	@get:Input
	abstract val moduleName: Property<String>

	@get:Input
	abstract val usesMutationConventions: Property<Boolean>

	@get:Input
	abstract val projectDependencies: SetProperty<String>

	@get:Input
	abstract val externalLibraries: SetProperty<String>

	@TaskAction
	fun check() {
		val violations = moduleViolations(
			moduleName.get(),
			usesMutationConventions.get(),
			projectDependencies.get(),
			externalLibraries.get(),
		)
		if (violations.isNotEmpty()) {
			throw GradleException("Module ${moduleName.get()} breaks the architecture:\n" + violations.joinToString("\n") { "  - $it" })
		}
	}
}

private enum class ModuleKind(pattern: String, allowedDependencies: String, val pure: Boolean = false, val mutationTested: Boolean = true) {
	DOMAIN(".+-domain", "", pure = true),
	APPLICATION(".+-application", ".+-domain", pure = true),
	APPLICATION_AUTOCONFIGURE(".+-application-autoconfigure", ".+-application"),
	INPUT_ADAPTER(".+-adapter-input-[a-z0-9]+", ".+-application"),
	OUTPUT_ADAPTER(".+-adapter-output-[a-z0-9]+", ".+-(application|domain)"),
	BOOT(".+-boot", ".+-(application-autoconfigure|adapter-(input|output)-[a-z0-9]+)", mutationTested = false),
	ARCHITECTURE_TEST(".+-architecture-test", "", mutationTested = false),
	;

	val moduleName = Regex(pattern)
	val dependencies = Regex(allowedDependencies)
}

fun moduleViolations(
	module: String,
	usesMutationConventions: Boolean,
	projectDependencies: Set<String>,
	externalLibraries: Set<String>,
): List<String> {
	val kind = ModuleKind.entries.find { it.moduleName.matches(module) }
		?: return listOf("The name matches no known kind of module. Known kinds: ${ModuleKind.entries.joinToString { it.moduleName.pattern }}")
	val violations = projectDependencies.filterNot(kind.dependencies::matches).map { "It must not depend on $it." }.toMutableList()
	if (kind.pure) {
		violations += externalLibraries
			.filterNot { it.startsWith("org.jspecify:jspecify:") }
			.map { "It is pure Java and must not use $it. Declare an output port and put the library in an adapter." }
	}
	if (kind.mutationTested && !usesMutationConventions) violations += "It must apply the mutation-conventions plugin."
	return violations
}
