// Checks the coverage of every module on the runtime classpath, including modules without tests of their own.
plugins {
	id("java-conventions")
	`jacoco-report-aggregation`
}

val report = tasks.named<JacocoReport>("testCodeCoverageReport")

val verifyCoverage = tasks.register<JacocoCoverageVerification>("verifyCoverage") {
	group = "verification"
	description = "Fails when a class has too little line or branch coverage across all modules."
	dependsOn(report)
	classDirectories.from(report.map { it.classDirectories })
	executionData.from(report.map { it.executionData })
	violationRules {
		rule {
			element = "CLASS"
			listOf("LINE", "BRANCH").forEach { name ->
				limit {
					counter = name
					minimum = "0.90".toBigDecimal()
				}
			}
		}
	}
}

tasks.check {
	dependsOn(verifyCoverage)
}
