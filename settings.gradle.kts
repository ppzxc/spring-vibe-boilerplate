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
	"boilerplate-adapter-output-persistence",
	"boilerplate-boot",
).forEach {
	include(it)
	project(":$it").projectDir = file("boilerplate/$it")
}
