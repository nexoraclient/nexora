plugins {
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

javafx {
    version = property("javafx_version").toString()
    modules("javafx.controls", "javafx.graphics")
}

dependencies {
    implementation(project(":nexora-shared"))
}

application {
    mainClass.set("com.nexora.launcher.NexoraLauncherApp")
    applicationDefaultJvmArgs = listOf(
        "-Dfile.encoding=UTF-8",
        "-Dprism.lcdtext=false"
    )
}
