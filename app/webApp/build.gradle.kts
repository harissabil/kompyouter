import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

val devOptions = gradle.startParameter.taskNames.any { it.contains("Development") }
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

kotlin {
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        webMain {
            kotlin.srcDir(writeDevOptions)
        }
        commonMain.dependencies {
            implementation(project(":app:shared"))

            implementation(libs.compose.ui)
        }
    }
}
