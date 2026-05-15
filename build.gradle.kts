plugins {
    kotlin("jvm") version "1.9.22"
}

group = "com.saucedemo.tests"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    // Playwright for JVM
    testImplementation("com.microsoft.playwright:playwright:1.59.0")

    // JUnit 5 (Jupiter)
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-engine:5.10.1")
    testImplementation("org.junit.jupiter:junit-jupiter-params:5.10.1")

    // Kotlin standard library
    implementation(kotlin("stdlib"))
}

tasks.test {
    useJUnitPlatform()

    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = true
    }

    jvmArgs = listOf("-Xmx2048m")

    environment("HEADLESS", System.getenv("HEADLESS") ?: "true")

    outputs.upToDateWhen { false }
}

// Ensure Kotlin targets JVM 17
kotlin {
    jvmToolchain(17)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
