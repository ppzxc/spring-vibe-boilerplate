// Mutation test for every module except boot, whose only code starts the application, and the architecture tests.
plugins {
	id("java-conventions")
	id("info.solidsoft.pitest")
}

val catalog = versionCatalogs.named("libs")

pitest {
	pitestVersion = catalog.findVersion("pitest").get().requiredVersion
	junit5PluginVersion = catalog.findVersion("pitest-junit5-plugin").get().requiredVersion
	targetClasses = setOf("$group.boilerplate.*")
	// The last four make up for the null-return mutants that PIT skips in @NullMarked code.
	mutators = setOf("STRONGER", "CONSTRUCTOR_CALLS", "NON_VOID_METHOD_CALLS", "INLINE_CONSTS", "EXPERIMENTAL_MEMBER_VARIABLE")
	mutationThreshold = 100
	coverageThreshold = 100
	testStrengthThreshold = 100
	// By default PIT skips code with an annotation named DoNotMutate, CoverageIgnore or Generated.
	features = listOf("-FANN")
	threads = 4
	timestampedReports = false
	outputFormats = setOf("HTML", "XML")
	jvmArgs = jqwikSettings.map { (name, value) -> "-D$name=$value" }
}
