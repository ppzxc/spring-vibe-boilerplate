plugins {
	id("boot-conventions")
	id("coverage-conventions")
}

dependencies {
	implementation(libs.spring.boot.starter)
	runtimeOnly(project(":boilerplate-application-autoconfigure"))
	runtimeOnly(project(":boilerplate-adapter-input-http"))
	runtimeOnly(project(":boilerplate-adapter-output-data"))
	testImplementation(libs.spring.boot.starter.webmvc.test)
	testImplementation(libs.archunit.junit5)
}
