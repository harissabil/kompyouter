import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":app:shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)
}

val devOptions = gradle.startParameter.taskNames.any { it == "run" || it.endsWith(":run") }
val writeDevOptions =
    tasks.register("writeDevOptions") {
        val output = layout.buildDirectory.dir("generated/devOptions")
        val enabled = devOptions
        inputs.property("devOptions", enabled)
        outputs.dir(output)
        doLast {
            output
                .get()
                .file("DevOptions.kt")
                .asFile
                .writeText(
                    buildString {
                        appendLine("package id.harissabil.kompyouter")
                        appendLine()
                        appendLine("const val DEV_OPTIONS = $enabled")
                    },
                )
        }
    }

sourceSets.main {
    resources.srcDir(rootDir.resolve("icons/desktop"))
    kotlin.srcDir(writeDevOptions)
}

tasks.withType<JavaExec>().matching { it.name == "run" }.configureEach {
    providers.gradleProperty("start").orNull?.let { systemProperty("kompyouter.start", it) }
}

compose.desktop {
    application {
        mainClass = "id.harissabil.kompyouter.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Kompyouter"
            modules("java.instrument", "java.management", "jdk.unsupported", "jdk.crypto.ec")
            packageVersion = providers.gradleProperty("appVersion").get()
            description = "Microgames about how computers really work"
            vendor = "Muhammad Haris Sabil Al Karim"
            windows {
                iconFile.set(rootDir.resolve("icons/desktop/icon.ico"))
                upgradeUuid = "2f6a8ee0-f73b-4ff0-a3a4-b019bd714833"
                menu = true
                shortcut = true
                perUserInstall = true
            }
            macOS {
                iconFile.set(rootDir.resolve("icons/desktop/icon.icns"))
                bundleID = "id.harissabil.kompyouter"
            }
            linux {
                iconFile.set(rootDir.resolve("icons/desktop/icon.png"))
                packageName = "kompyouter"
                shortcut = true
            }
        }
    }
}
