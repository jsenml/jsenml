import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent

plugins {
    id("org.jetbrains.kotlin.jvm")
    alias(libs.plugins.kotlin.spring)
    alias(libs.plugins.spring.boot)
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    implementation(project(":jsenml-spring-boot:jsenml-spring-boot-starter"))
    implementation(project(":jsenml-jackson:jsenml-cbor-jackson"))

    implementation(libs.spring.boot.starter.rabbitmq)
    implementation(libs.jackson.module.kotlin)
    implementation(kotlin("stdlib"))
    implementation(kotlin("reflect"))

    testImplementation(libs.spring.boot.starter.test)
    testImplementation(libs.spring.boot.starter.rabbitmq.test)
    testImplementation(libs.spring.boot.testcontainers)
    testImplementation(libs.testcontainers.junit.jupiter)
    testImplementation(libs.testcontainers.rabbitmq)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()

    testLogging {
        events(TestLogEvent.FAILED, TestLogEvent.PASSED, TestLogEvent.SKIPPED)
        exceptionFormat = TestExceptionFormat.SHORT
    }
}
