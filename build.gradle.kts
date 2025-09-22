import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    base
    id("org.springframework.boot") apply false
    java
}

repositories {
    mavenCentral()
}

// Configuration Java globale
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

subprojects {
    // Application du plugin Java à tous les sous-projets si nécessaire
    pluginManager.withPlugin("java") {
        // Chaque sous-projet Java utilisera la même version de Java
        extensions.configure<JavaPluginExtension> {
            toolchain {
                languageVersion.set(JavaLanguageVersion.of(21))
            }
        }
    }
}
