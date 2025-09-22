import org.gradle.api.tasks.testing.logging.TestExceptionFormat

plugins {
    java
    `java-library`
    jacoco
    id("com.diffplug.spotless")
    id("org.sonarqube")
}

java {
    sourceCompatibility = JavaVersion.VERSION_24
    toolchain {
        languageVersion = JavaLanguageVersion.of(24)
    }
}

spotless {
    java {
        toggleOffOn("@formatter:off", "@formatter:on")
        palantirJavaFormat()
        targetExclude(project.layout.buildDirectory.asFileTree)
    }
}

jacoco {
    toolVersion = "0.8.13"
}

sonar {
    properties {
        property("sonar.projectKey", "UpStreamPay_vault")
        property("sonar.projectName", "Vault")
        property("sonar.organization", "upstreampay")
        property("sonar.host.url", "https://sonarcloud.io")
        property("sonar.gradle.skipCompile", "true")
        property(
            "sonar.coverage.jacoco.xmlReportPaths",
            project.rootProject.layout.buildDirectory.file(
                "reports/jacoco/testCodeCoverageReport/testCodeCoverageReport.xml"
            ).get()
        )
    }
}

afterEvaluate {
    val catalogs = extensions.getByType<VersionCatalogsExtension>()
    val libs = catalogs.named("libs")
    dependencies {
        // boms
        implementation(platform(libs.findLibrary("spring-boot-dependencies").get()))
        annotationProcessor(platform(libs.findLibrary("spring-boot-dependencies").get()))
        testImplementation(platform(libs.findLibrary("spring-boot-dependencies").get()))
        testAnnotationProcessor(platform(libs.findLibrary("spring-boot-dependencies").get()))
        implementation(platform(libs.findLibrary("mongock-bom").get()))
        implementation(platform(libs.findLibrary("google-cloud-libraries").get()))
        // lombok
        compileOnly("org.projectlombok:lombok")
        testCompileOnly("org.projectlombok:lombok")
        annotationProcessor("org.projectlombok:lombok")
        testAnnotationProcessor("org.projectlombok:lombok")
        // spring metadata
        annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    }
}

tasks.jacocoTestReport {
    reports {
        xml.required = true
    }
    classDirectories.setFrom(files(classDirectories.files))
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

tasks.withType(JavaExec::class.java).configureEach {
    javaLauncher.set(javaToolchains.launcherFor(java.toolchain))
}

tasks.withType<Test> {
    useJUnitPlatform()
    testLogging {
        events("failed")
        exceptionFormat = TestExceptionFormat.FULL
    }
    systemProperty("java.net.preferIPv4Stack", "true")
}

tasks.register<Javadoc>("generateTestDocs") {
    dependsOn(project(":shared:test-catalog-report").tasks["shadowJar"])
    source = sourceSets.test.get().allJava
    classpath = sourceSets.test.get().compileClasspath
    options.docletpath(
        project(":shared:test-catalog-report").tasks.getByName<Jar>("shadowJar").archiveFile.get().asFile
    )
    options.doclet("eu.purse.vault.test.catalog.TestCatalogDoclet")
    with(options as StandardJavadocDocletOptions) {
        addStringOption("project", project.name)
    }
}
