import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
	java
	jacoco
	id("compiler-checks")
	id("format-checks")
	id("module-checks")
	id("static-analysis")
}

// The `libs.xxx` accessors are not available inside precompiled script plugins.
val catalog = versionCatalogs.named("libs")

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(catalog.findVersion("java").get().requiredVersion)
	}
}

dependencies {
	testImplementation(platform(SpringBootPlugin.BOM_COORDINATES))
	testImplementation(catalog.findLibrary("junit-jupiter").get())
	testImplementation(catalog.findLibrary("assertj-core").get())
	testImplementation(catalog.findLibrary("jqwik").get())
	testRuntimeOnly(catalog.findLibrary("junit-platform-launcher").get())
}

tasks.withType<Test>().configureEach {
	useJUnitPlatform()
	jqwikSettings.forEach(::systemProperty)
}

jacoco {
	toolVersion = catalog.findVersion("jacoco").get().requiredVersion
}

// The architecture tests also check test code, so each module exposes its compiled tests.
configurations.consumable("testClassesElements") {
	outgoing.artifact(tasks.compileTestJava.flatMap { it.destinationDirectory })
}
