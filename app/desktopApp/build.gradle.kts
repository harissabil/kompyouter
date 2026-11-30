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
            packageName = "id.harissabil.kompyouter"
            packageVersion = "1.0.0"
            windows.iconFile.set(rootDir.resolve("icons/desktop/icon.ico"))
            linux.iconFile.set(rootDir.resolve("icons/desktop/icon.png"))
        }
    }
}
