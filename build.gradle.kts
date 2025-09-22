import java.nio.file.Files
import java.nio.file.Path
import org.gradle.api.Project
import org.gradle.jvm.toolchain.JavaLanguageVersion

plugins {
    base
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
    apply(plugin = "java")

    extensions.configure<JavaPluginExtension> {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    }
}

fun Project.gitDir(defaultValue: String): String {
    val candidate = Path.of(rootDir.absolutePath, defaultValue)
    return if (Files.isDirectory(candidate)) {
        defaultValue
    } else {
        Files.readString(candidate).split("\\s".toRegex())[1]
    }
}

tasks.register<Copy>("installGitHooks") {
    description = "Installe les hooks Git pour le projet."
    group = "setup"

    val hooksDirectory = layout.projectDirectory.dir(".githooks")
    onlyIf { hooksDirectory.asFile.exists() }

    from(hooksDirectory)
    include("*")
    into(Path.of(gitDir(".git"), "hooks").toString())
}

tasks.named("classes") {
    dependsOn(tasks.named("installGitHooks"))
}
