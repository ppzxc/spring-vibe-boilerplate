plugins {
	`kotlin-dsl`
}

dependencies {
	implementation(libs.cpd.gradle.plugin)
	implementation(libs.errorprone.gradle.plugin)
	implementation(libs.pitest.gradle.plugin)
	implementation(libs.qodana.gradle.plugin)
	implementation(libs.spotbugs.gradle.plugin)
	implementation(libs.spotless.gradle.plugin)
	implementation(libs.spring.boot.gradle.plugin)
}

testing.suites {
	named<JvmTestSuite>("test") {
		useKotlinTest(embeddedKotlinVersion)
	}
}
