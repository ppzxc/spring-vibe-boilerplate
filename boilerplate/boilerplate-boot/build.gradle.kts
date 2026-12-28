plugins {
	id("boot-conventions")
}

dependencies {
	implementation(libs.spring.boot.starter)
	runtimeOnly(project(":boilerplate-application-autoconfigure"))
	runtimeOnly(project(":boilerplate-adapter-input-http"))
	runtimeOnly(project(":boilerplate-adapter-output-persistence"))
	testImplementation(libs.spring.boot.starter.test)
	testImplementation(libs.archunit.junit5)
}
