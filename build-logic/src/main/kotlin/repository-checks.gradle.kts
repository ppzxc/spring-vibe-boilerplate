// Checks that look at the sources of all modules together. Applied to the root project only.
import java.time.Duration
import org.jetbrains.qodana.tasks.QodanaScanTask

plugins {
	base
	id("de.aaschmid.cpd")
	id("org.jetbrains.qodana")
}

val catalog = versionCatalogs.named("libs")
val javaSources = fileTree("boilerplate") { include("*/src/**/*.java") }

cpd {
	toolVersion = catalog.findVersion("pmd").get().requiredVersion
	minimumTokenCount = 50
}

tasks.cpdCheck {
	source = javaSources
}

val checkComments = tasks.register<CheckCommentsTask>("checkComments") {
	group = "verification"
	description = "Forbids comments, Javadoc and @SuppressWarnings in the code and the build files of the modules."
	sources.from(javaSources, fileTree("boilerplate") { include("*/build.gradle.kts") })
}

tasks.check {
	dependsOn(tasks.cpdCheck, checkComments, gradle.includedBuild("build-logic").task(":test"))
}

// Qodana imports the Gradle build inside a container. A copy keeps it away from the lock files of this build.
val qodanaProject = layout.buildDirectory.dir("qodana/project")
val copyForQodana = tasks.register<Sync>("copyForQodana") {
	description = "Copies the project for the Qodana container."
	from(projectDir) {
		exclude(".git", "**/build", "**/.gradle", "**/.kotlin", ".idea")
	}
	into(qodanaProject)
}

tasks.named<QodanaScanTask>("qodanaScan") {
	dependsOn(copyForQodana)
	// A scan that hangs must fail and not wait forever.
	timeout = Duration.ofMinutes(20)
	projectDir = qodanaProject.get().asFile
	resultsDir = layout.buildDirectory.dir("qodana/results").get().asFile
	cacheDir = layout.buildDirectory.dir("qodana/cache").get().asFile
	arguments = listOf("--config", "config/qodana/qodana.yaml", "--fail-threshold", "0")
}
