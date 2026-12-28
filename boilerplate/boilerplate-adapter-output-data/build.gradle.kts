plugins {
	id("spring-conventions")
}

dependencies {
	implementation(project(":boilerplate-application"))
	implementation(project(":boilerplate-domain"))
	implementation(libs.spring.boot.autoconfigure)
}
