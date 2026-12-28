// Checks the module graph by module name, so a module cannot avoid the rules by choosing another plugin.
plugins {
	java
}

val checkModule = tasks.register<CheckModuleTask>("checkModule") {
	group = "verification"
	description = "Checks the module name, its project dependencies, its mutation test and the external libraries of the core."
	moduleName = project.name
	usesMutationConventions = provider { pluginManager.hasPlugin("mutation-conventions") }
	projectDependencies = provider {
		listOf("api", "implementation", "compileOnly", "compileOnlyApi", "runtimeOnly")
			.mapNotNull { configurations.findByName(it) }
			.flatMap { it.dependencies.withType<ProjectDependency>() }
			.map { it.path.substringAfterLast(':') }
			.toSortedSet()
	}
	externalLibraries = configurations.compileClasspath.flatMap { classpath ->
		classpath.incoming
			.artifactView { componentFilter { it is ModuleComponentIdentifier } }
			.artifacts.resolvedArtifacts
			.map { artifacts -> artifacts.map { it.id.componentIdentifier.displayName }.toSet() }
	}
}

tasks.check {
	dependsOn(checkModule)
}
