// Stage 3 — Fabric Client for Minecraft 1.21.4
// Enable `include("nexora-client")` in root settings.gradle.kts when starting Stage 3.
plugins {
    id("fabric-loom") version "1.9-SNAPSHOT"
}

version = property("version").toString()
group = property("group").toString()

dependencies {
    minecraft("com.mojang:minecraft:${property("minecraft_version")}")
    mappings("net.fabricmc:yarn:${property("yarn_mappings")}:v2")
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_api_version")}")

    implementation(project(":nexora-shared"))
}

tasks.processResources {
    inputs.property("version", project.version)
    filesMatching("fabric.mod.json") {
        expand("version" to project.version)
    }
}
