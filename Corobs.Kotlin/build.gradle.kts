plugins {
    kotlin("jvm") version "2.2.10"
    `java-library`
}

group = "com.mindattic"
version = "0.1.0"

repositories {
    mavenCentral()
}

// Purity (PurityTest): the main source set has no dependency, compile or runtime. Everything
// below is test scope only.
dependencies {
    testImplementation(kotlin("test-junit5"))
    testImplementation("org.json:json:20240303")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
    // Surefire-style system property, read by ConformanceTest/PurityTest.
    systemProperty("corobs.vectors", file("../conformance/vectors.json").absolutePath)
    systemProperty("corobs.buildFile", file("build.gradle.kts").absolutePath)
}
