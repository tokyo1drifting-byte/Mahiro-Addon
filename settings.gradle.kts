pluginManagement {
    repositories {
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/")
        }
        maven {
            name = "Maven Central"
            url = uri("https://repo.maven.apache.org/maven2/")
        }
        gradlePluginPortal()
    }
}

rootProject.name = "mahiro-addon"