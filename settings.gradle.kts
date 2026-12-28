pluginManagement {
	includeBuild("build-logic")
}

dependencyResolutionManagement {
	repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
	repositories {
		mavenCentral()
	}
}

rootProject.name = "spring-vibe-boilerplate"

listOf(
	"boilerplate-domain",
	"boilerplate-application",
	"boilerplate-application-autoconfigure",
	"boilerplate-adapter-input-http",
	"boilerplate-adapter-output-data",
	"boilerplate-boot",
	"boilerplate-architecture-test",
).forEach {
	include(it)
	project(":$it").projectDir = file("boilerplate/$it")
}
