plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.compose.compiler) apply false
}

evaluationDependsOn(":shared")

dependencies {
    implementation(project(":shared"))
    implementation(libs.kotlinx.serialization.json)
}

application {
    mainClass.set("net.vplaygames.gbpuat.MainKt")
}
