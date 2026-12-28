plugins {
	`kotlin-dsl`
}

dependencies {
	implementation(libs.errorprone.gradle.plugin)
	implementation(libs.pitest.gradle.plugin)
	implementation(libs.spotless.gradle.plugin)
	implementation(libs.spring.boot.gradle.plugin)
}
