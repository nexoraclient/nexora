pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
        maven("https://maven.fabricmc.net/") {
            name = "Fabric"
        }
    }
}

rootProject.name = "NEXORA"

include("nexora-shared")
include("nexora-launcher")
include("nexora-client")
