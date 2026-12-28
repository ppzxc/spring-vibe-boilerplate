import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
	java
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
	testRuntimeOnly(catalog.findLibrary("junit-platform-launcher").get())
}

// Spring resolves unnamed @PathVariable and @RequestParam from parameter names.
tasks.withType<JavaCompile>().configureEach {
	options.compilerArgs.add("-parameters")
}

tasks.withType<Test>().configureEach {
	useJUnitPlatform()
}
