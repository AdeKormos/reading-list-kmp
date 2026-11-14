import org.springframework.boot.gradle.plugin.SpringBootPlugin

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.kotlinSpring)
    // Generates the empty constructor Hibernate needs on @Entity classes.
    alias(libs.plugins.kotlinJpa)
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
    implementation(libs.spring.boot.starter.data.jpa)
    // Only needed at runtime: my code talks to JPA, never to H2 classes directly.
    runtimeOnly(libs.h2)

    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.data.jpa.test)
}

// Hibernate may subclass entities (lazy-loading proxies), so they must not be final.
// kotlin-spring only opens Spring-annotated classes, not JPA ones.
allOpen {
    annotation("jakarta.persistence.Entity")
    annotation("jakarta.persistence.MappedSuperclass")
    annotation("jakarta.persistence.Embeddable")
}

tasks.test {
    useJUnitPlatform()
}
