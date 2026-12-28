plugins {
    kotlin("jvm") version "2.4.0"
    `maven-publish`
    signing
}

group = "org.shelest"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(21)
}
