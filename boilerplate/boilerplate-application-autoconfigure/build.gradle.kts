plugins {
	id("spring-conventions")
}

dependencies {
	implementation(project(":boilerplate-application"))
	implementation(libs.spring.boot.autoconfigure)
}
