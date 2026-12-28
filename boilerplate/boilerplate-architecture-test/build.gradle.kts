plugins {
	id("java-conventions")
}

dependencies {
	testImplementation(libs.archunit.junit5)
	testImplementation(libs.spring.boot.autoconfigure)
	// Every module is checked. A module without java-conventions has no testClassesElements and fails here.
	rootProject.subprojects.filter { it != project }.forEach { module ->
		testRuntimeOnly(project(module.path))
		testRuntimeOnly(project(module.path, "testClassesElements"))
	}
}
