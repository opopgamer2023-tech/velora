// Build instructions for VELORA. GitHub Actions reads this file for you.
plugins {
    java
}

group = "io.github.velora"
version = "0.2.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
}

// Pinned to one Paper build so the result does not change unexpectedly.
val paperApi = "io.papermc.paper:paper-api:26.3.build.277-stable"

dependencies {
    // compileOnly = the server already has these classes, so they are not put in our JAR.
    compileOnly(paperApi)

    // Used only by the automated tests. None of this goes into the JAR.
    testImplementation(paperApi)
    testImplementation("org.mockbukkit.mockbukkit:mockbukkit-v26.3:4.134.1")
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

// Copies the version number above into plugin.yml.
tasks.processResources {
    val props = mapOf("version" to project.version)
    inputs.properties(props)
    filesMatching("plugin.yml") {
        expand(props)
    }
}

tasks.jar {
    archiveBaseName.set("VELORA")
}
