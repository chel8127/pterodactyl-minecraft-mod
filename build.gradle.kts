plugins {
	id("fabric-loom") version "1.6.+"
	id("maven-publish")
	kotlin("jvm") version "1.9.23"
}

version = project.property("mod_version") as String
group = project.property("maven_group") as String

repositories {
	mavenCentral()
	maven("https://api.modrinth.com/maven")
	maven("https://maven.terraformersmc.com/releases")
	maven("https://maven.shedaniel.me/")
}

dependencies {
	minecraft("com.mojang:minecraft:1.21.1")
	mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:0.16.5")
	modImplementation("net.fabricmc.fabric-api:fabric-api:0.102.0+1.21.1")
	modImplementation("com.terraformersmc:modmenu:13.0.0-beta.2+1.21.1")
	implementation("com.squareup.okhttp3:okhttp:4.12.0")
	implementation("com.google.code.gson:gson:2.10.1")
}

loom {
	accessWidenerPath = file("src/main/resources/pterodactyl.accesswidener")
}

tasks {
	processResources {
		inputs.property("version", project.version)
		inputs.property("group", project.group)
		filteringCharset = "UTF-8"

		filesMatching("fabric.mod.json") {
			expand(
				"version" to project.version,
				"group" to project.group
			)
		}
	}
}
