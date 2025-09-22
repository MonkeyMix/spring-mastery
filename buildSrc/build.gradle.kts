import java.nio.file.Files
import java.nio.file.Path

repositories {
    gradlePluginPortal()
}
plugins {
    `kotlin-dsl`
}

fun Project.gitDir(defaultValue: String): String {
    return if (Files.isDirectory(Path.of(project.rootDir.absolutePath, defaultValue))) {
        defaultValue
    } else {
        Files.readString(Path.of(project.rootDir.absolutePath, defaultValue)).split("\\s".toRegex())[1]
    }
}

tasks.register<Copy>("installGitHooks") {
    description = "Install Git hooks."
    group = "setup"
    from("../.githooks")
    include("*")
    into(gitDir("../.git") + "/hooks")
}

tasks.classes {
    dependsOn("installGitHooks")
}

val catalogs = extensions.getByType<VersionCatalogsExtension>()
val libs = catalogs.named("libs")
dependencies {
    implementation(libs.findLibrary("spotless-plugin").get())
    implementation(libs.findLibrary("spring-boot-plugin").get())
    implementation(libs.findLibrary("jib-plugin").get())
    // Update to the latest version of ASM, supporting java 24 and 25 class files
    // Jib uses ASM
    implementation("org.ow2.asm:asm:9.8")
    implementation(libs.findLibrary("jib-layer-filter-extension").get())
    implementation(libs.findLibrary("sonarqube-plugin").get())
    implementation(libs.findLibrary("git-properties-plugin").get())
    implementation(libs.findLibrary("download-plugin").get())
}
