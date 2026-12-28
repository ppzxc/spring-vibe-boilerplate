plugins {
	id("java-conventions")
}

dependencies {
	testImplementation(libs.archunit.junit5)
	testImplementation(libs.spring.boot.autoconfigure)
	rootProject.subprojects.filter { it != project }.forEach { module ->
		testRuntimeOnly(project(module.path))
		testRuntimeOnly(project(module.path, "testClassesElements"))
	}
}
