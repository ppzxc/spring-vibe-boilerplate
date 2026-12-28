plugins {
	id("mutation-conventions")
	id("spring-conventions")
}

dependencies {
	implementation(project(":boilerplate-application"))
	implementation(project(":boilerplate-domain"))
	implementation(libs.spring.boot.autoconfigure)
	testImplementation(libs.spring.boot.starter.test)
}
