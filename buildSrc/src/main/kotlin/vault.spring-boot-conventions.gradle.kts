plugins {
    id("vault.java-conventions")
    id("org.springframework.boot")
    id("com.google.cloud.tools.jib")
    id("com.gorylenko.gradle-git-properties")
    id("de.undercouch.download")
}

val datadogAgentDir = layout.buildDirectory.dir("datadog")
val datadogAgentFile = datadogAgentDir.map { it.file("agent.jar") }

tasks.register<de.undercouch.gradle.tasks.download.Download>("downloadDatadogAgent") {
    src("https://dtdg.co/latest-java-tracer")
    dest(datadogAgentFile)
    onlyIfModified(true)
    doFirst {
        datadogAgentDir.get().asFile.mkdirs()
    }
}

jib {
    val imagePrefix = System.getProperty("image.prefix", "")
    val imageTag = System.getProperty("image.tag", "latest")
    to {
        image = "${imagePrefix}vault-${project.name}:$imageTag"
    }
    from {
        image = "eclipse-temurin:24"
    }
    extraDirectories {
        paths {
            path {
                setFrom(datadogAgentDir)
                into = "/"
            }
        }
    }
    container {
        jvmFlags = listOf(
            "-XX:+PrintCommandLineFlags",
            "-XX:+AlwaysActAsServerClassMachine",
            "-XX:+ExitOnOutOfMemoryError",
            "-XX:MaxRAMPercentage=40",
            "-javaagent:agent.jar"
        )
        user = "nobody"
    }
    pluginExtensions {
        pluginExtension {
            implementation = "com.google.cloud.tools.jib.gradle.extension.layerfilter.JibLayerFilterExtension"
            configuration(Action<com.google.cloud.tools.jib.gradle.extension.layerfilter.Configuration> {
                filters {
                    filter {
                        glob = "**/spring-boot-devtools-*.jar"
                    }
                    filter {
                        glob = "**/spring-boot-docker-compose-*.jar"
                    }
                }
            })
        }
    }
}

springBoot {
    buildInfo()
}

tasks.getByName("generateGitProperties") {
    enabled = project.hasProperty("build-info")
    outputs.upToDateWhen { false }
}
tasks.getByName("bootBuildInfo") {
    enabled = project.hasProperty("build-info")

}

tasks.withType<Test> {
    normalization {
        runtimeClasspath {
            ignore("META-INF/build-info.properties")
            ignore("git.properties")
        }
    }
}

afterEvaluate {
    val catalogs = extensions.getByType<VersionCatalogsExtension>()
    val libs = catalogs.named("libs")
    dependencies {
        implementation(project(":shared:commons"))
        implementation("org.springframework.boot:spring-boot-starter-actuator")
        implementation("io.micrometer:micrometer-registry-prometheus")
        implementation("io.micrometer:micrometer-registry-statsd")
        implementation("org.springframework.boot:spring-boot-devtools")
        implementation(platform(libs.findLibrary("spring-cloud-gcp-dependencies").get()))
        testImplementation(project(":shared:test"))
        testImplementation("org.springframework.boot:spring-boot-starter-test")
        testImplementation(libs.findLibrary("assertj").get())
    }
}

// Make sure the agent is downloaded before building the image
tasks.getByName("jib") {
    dependsOn("downloadDatadogAgent")
}
tasks.getByName("jibDockerBuild") {
    dependsOn("downloadDatadogAgent")
}
tasks.getByName("jibBuildTar") {
    dependsOn("downloadDatadogAgent")
}
