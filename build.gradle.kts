plugins {
    java
    id("xyz.jpenilla.run-paper") version "2.3.1" // ./gradlew runServer for a test server
}

group = "com.example"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks {
    jar {
        // Tells Paper/Leaf this plugin is already Mojang-mapped, so it skips remapping
        manifest {
            attributes("paperweight-mappings-namespace" to "mojang")
        }
    }
    processResources {
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            expand("version" to project.version)
        }
    }
    runServer {
        minecraftVersion("1.21.11")
    }
}
