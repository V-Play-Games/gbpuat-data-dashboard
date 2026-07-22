import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
    application
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    sourceCompatibility = "21"
    targetCompatibility = "21"
}

dependencies {
    implementation(project(":shared"))

    // Ktor Server
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.caching.headers)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.serialization.kotlinx.json)

    // Logging
    implementation(libs.logback.classic)

    // Testing
    testImplementation(kotlin("test"))
    testImplementation(libs.ktor.server.tests)
}

application {
    mainClass.set("net.vplaygames.gbpuat.server.ApplicationKt")
}

val copyWebApp = tasks.register<Copy>("copyWebApp") {
    val isDev = project.hasProperty("dev")
    if (isDev) {
        dependsOn(":webApp:wasmJsBrowserDevelopmentWebpack")
        from(project(":webApp").layout.buildDirectory.dir("kotlin-webpack/wasmJs/developmentExecutable"))
    } else {
        dependsOn(":webApp:wasmJsBrowserProductionWebpack")
        from(project(":webApp").layout.buildDirectory.dir("kotlin-webpack/wasmJs/productionExecutable"))
    }
    from(project(":webApp").layout.buildDirectory.dir("processedResources/wasmJs/main"))
    into(layout.projectDirectory.dir("src/main/resources/static"))
}

tasks.named("processResources") {
    dependsOn(copyWebApp)
}

tasks.test {
    useJUnitPlatform()
}
