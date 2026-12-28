plugins {
	id("mutation-conventions")
	id("spring-conventions")
}

dependencies {
	implementation(project(":boilerplate-application"))
	implementation(libs.spring.boot.autoconfigure)
	testImplementation(project(":boilerplate-domain"))
	testImplementation(libs.spring.boot.starter.test)
}
