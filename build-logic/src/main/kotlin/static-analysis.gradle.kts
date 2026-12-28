import com.github.spotbugs.snom.Confidence
import com.github.spotbugs.snom.Effort
import com.github.spotbugs.snom.SpotBugsTask

plugins {
	java
	pmd
	id("com.github.spotbugs")
}

val catalog = versionCatalogs.named("libs")

dependencies {
	pmd(catalog.findLibrary("pmd-ant").get())
	pmd(catalog.findLibrary("pmd-java").get())
	spotbugsPlugins(catalog.findLibrary("findsecbugs").get())
}

pmd {
	toolVersion = catalog.findVersion("pmd").get().requiredVersion
	ruleSets = emptyList()
	ruleSetFiles = files(rootProject.file("config/pmd/ruleset.xml"))
	rulesMinimumPriority = 5
	isConsoleOutput = true
}

tasks.pmdTest {
	ruleSetFiles = files(rootProject.file("config/pmd/ruleset-test.xml"))
}

// SpotBugs leaves these detectors off by default. The others that are off only debug or test SpotBugs itself.
val optionalDetectors = listOf(
	"EmptyZipFileEntry",
	"CallToUnsupportedMethod",
	"ResolveAllReferences",
	"FindFloatMath",
	"CovariantArrayAssignment",
	"InefficientInitializationInsideLoop",
	"InefficientIndexOf",
	"InefficientToArray",
	"BadAppletConstructor",
	"FindCircularDependencies",
	"PublicSemaphores",
	"FindNonSerializableStoreIntoSession",
	"FindNonSerializableValuePassedToWriteObject",
	"InefficientMemberAccess",
	"UselessSubclassMethod",
	"DontReusePublicIdentifiers",
)

spotbugs {
	toolVersion = catalog.findVersion("spotbugs").get().requiredVersion
	effort = Effort.MAX
	reportLevel = Confidence.LOW
	extraArgs = listOf("-chooseVisitors", optionalDetectors.joinToString(",") { "+$it" })
	excludeFilter = rootProject.file("config/spotbugs/exclude.xml")
}

tasks.withType<SpotBugsTask>().configureEach {
	reports.create("html") { required = true }
}
