rootProject.name = "spring-mastery"

pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        mavenCentral()
    }
}
include(":02-concurrency")
// Suppression de buildSrc car c'est un répertoire spécial reconnu automatiquement
