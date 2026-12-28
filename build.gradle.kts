pluginManagement {
    repositories {
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/release/")
        }
        maven {
            name = "Maven Central"
            url = uri("https://repo.maven.apache.org/maven2/")
        }
        gradlePluginPortal()
    }
}

plugins {
    id("net.fabricmc.fabric-loom") version "1.7"
}

val archivesBaseName = "mahiro-addon"
val mavenGroup = "com.mahiro.addon"

base {
    archivesName = archivesBaseName
    version = "1.0.0"
    group = mavenGroup
}

repositories {
    maven {
        name = "meteor-maven"
        url = uri("https://maven.meteordev.org/releases")
    }
    mavenCentral()
    maven(url = "https://maven.fabricmc.net/release/")
}

tasks {
    processResources {
        val propertyMap = mapOf(
            "version" to project.version,
            "minecraft_version" to "~1.21.11",
            "jdk_version" to "21",
        )
        inputs.properties(propertyMap)
        filesMatching("fabric.mod.json") {
            expand(propertyMap)
        }
    }

    jar {
        val licenseName = "LICENSE_$archivesBaseName"
        from("src/main/resources/LICENSE") {
            rename("LICENSE", licenseName)
        }
    }

    withType<JavaCompile>().configureEach {
        options.compilerArgs.addAll(
            listOf(
                "-Xlint:deprecation",
                "-Xlint:unchecked"
            )
        )
    }
}