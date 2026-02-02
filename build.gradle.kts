plugins {
    kotlin("jvm") version "1.9.22"
}

kotlin {
    jvmToolchain(21)
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    testImplementation("org.testng:testng:7.1.0")
}

tasks.test {
    useTestNG()
}