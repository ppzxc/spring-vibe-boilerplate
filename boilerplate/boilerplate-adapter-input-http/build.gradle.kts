plugins {
	id("mutation-conventions")
	id("spring-conventions")
}

dependencies {
	implementation(project(":boilerplate-application"))
	implementation(libs.spring.boot.starter.webmvc)
	testImplementation(libs.spring.boot.starter.webmvc.test)
}
