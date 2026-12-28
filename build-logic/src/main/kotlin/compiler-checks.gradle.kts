import net.ltgt.gradle.errorprone.errorprone

plugins {
	java
	id("net.ltgt.errorprone")
}

val catalog = versionCatalogs.named("libs")

dependencies {
	compileOnly(catalog.findLibrary("jspecify").get())
	testCompileOnly(catalog.findLibrary("jspecify").get())
	errorprone(catalog.findLibrary("errorprone-core").get())
	errorprone(catalog.findLibrary("nullaway").get())
}

val disabledChecks = providers
	.fileContents(rootProject.layout.projectDirectory.file("config/errorprone/disabled-checks.properties"))
	.asText.map(::parseReasons)

tasks.withType<JavaCompile>().configureEach {
	options.encoding = "UTF-8"
	// -parameters: Spring resolves unnamed @PathVariable and @RequestParam from parameter names.
	options.compilerArgs.addAll(listOf("-parameters", "-Xlint:all", "-Xdoclint:all,-missing", "-Werror", "-Xmaxwarns", "10000"))
	options.errorprone {
		// Every check is at least a warning, and -Werror makes every warning fail the build.
		allDisabledChecksAsWarnings = true
		allSuggestionsAsWarnings = true
		disabledChecks.get().keys.forEach { disable(it) }
		error("NullAway", "RequireExplicitNullMarking")
		option("NullAway:OnlyNullMarked", true)
		option("NullAway:JSpecifyMode", true)
		option("NullAway:CheckOptionalEmptiness", true)
		option("NullAway:CheckContracts", true)
		option("NullAway:AcknowledgeRestrictiveAnnotations", true)
		option("NullAway:ExhaustiveOverride", true)
		option("NullAway:HandleTestAssertionLibraries", true)
	}
}
