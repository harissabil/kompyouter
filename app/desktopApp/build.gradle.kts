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

sourceSets.main {
    resources.srcDir(rootDir.resolve("icons/desktop"))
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
