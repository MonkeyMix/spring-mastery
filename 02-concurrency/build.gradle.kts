plugins {
    application
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.jmh)
}

application {
    mainClass.set("dev.mastery.concurrency.App")
}

dependencies {
    // Pas besoin de version — gérée par le BOM importé par le plugin Boot
    implementation("org.springframework.boot:spring-boot-starter")
    // implementation("org.springframework.boot:spring-boot-starter-web")
    implementation(libs.slf4j.simple)

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}