plugins {
	id("com.diffplug.spotless")
}

val catalog = versionCatalogs.named("libs")

spotless {
	java {
		palantirJavaFormat(catalog.findVersion("palantir-java-format").get().requiredVersion)
		removeUnusedImports()
		formatAnnotations()
	}
}
