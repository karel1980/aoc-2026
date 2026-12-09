plugins {
    kotlin("jvm") version "2.4.0"
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.knowm.xchart:xchart:3.8.8")

    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testImplementation("org.assertj:assertj-core:3.27.3")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.register<JavaExec>("runDay9") {
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass = "info.vervaeke.aoc2026.day9.Day9Kt"
    standardInput = System.`in`
    jvmArgs("-Xss64m")
}
