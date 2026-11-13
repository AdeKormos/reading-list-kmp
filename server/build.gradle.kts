import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSpring)
    alias(libs.plugins.springBoot)
}

group = "com.adelina.readinglist"
version = "1.0.0"

dependencies {
    // The Spring Boot BOM: one place that pins compatible versions of every Spring library.
    implementation(platform(SpringBootPlugin.BOM_COORDINATES))

    implementation(project(":core"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.jackson.module.kotlin)
    implementation(libs.kotlin.reflect)

    testImplementation(libs.spring.boot.starter.webmvc.test)
}

tasks.test {
    useJUnitPlatform()
}
