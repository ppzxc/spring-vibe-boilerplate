import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
	id("java-conventions")
}

dependencies {
	implementation(platform(SpringBootPlugin.BOM_COORDINATES))
}
