plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

group = "net.vplaygames"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // PDF Parsing
    implementation(libs.pdfbox)

    // JSON Serialization
    implementation(libs.jackson.databind)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.jackson.datatype.jsr310)

    // String Utilities
    implementation(libs.commons.text)

    // Testing
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

application {
    mainClass.set("net.vplaygames.gbpuat.MainKt")
}
