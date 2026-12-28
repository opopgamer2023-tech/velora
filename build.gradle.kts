// Build instructions for VELORA. GitHub Actions reads this file for you.
plugins {
    java
}

group = "io.github.velora"
version = "0.1.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/") {
        name = "papermc"
    }
}

dependencies {
    // Pinned to one Paper build so the result does not change unexpectedly.
    // compileOnly = the server already has these classes, so they are not put in our JAR.
    compileOnly("io.papermc.paper:paper-api:26.3.build.277-stable")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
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
