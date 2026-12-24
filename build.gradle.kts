
plugins {
    id ("org.gradle.java")
    id ("org.gradle.jacoco")
    alias (libs.plugins.teamcity.server)
    alias (libs.plugins.teamcity.environments)
    alias (libs.plugins.sonarqube)
}

group = "com.github.rodm"
version = "1.3-SNAPSHOT"

base {
    archivesName = "jmx-support"
}

val mockito = configurations.create("mockito")

dependencies {
    testImplementation (platform(libs.junit.bom))
    testImplementation (libs.junit.jupiter)
    testImplementation (libs.mockito)

    testRuntimeOnly (libs.junit.launcher)

    mockito (libs.mockito) { isTransitive = false }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks {
    test {
        useJUnitPlatform()
        finalizedBy (jacocoTestReport)
        jvmArgs ("-javaagent:${mockito.asPath}")
    }

    jacocoTestReport {
        reports {
            xml.required = true
        }
    }
}

val teamcityVersion = project.findProperty("teamcity.api.version") as String? ?: "2025.03"

teamcity {
    version = teamcityVersion

    server {
        descriptor {
            name = "jmx-support"
            displayName = "JMX support"
            version = project.version as String
            description = "Exposes Server, Agent and Project attributes and related build statistics via JMX."
            vendorName = "Rod MacKenzie"
            vendorUrl = "https://github.com/rodm"
            email = "rod.n.mackenzie@gmail.com"
            useSeparateClassloader = true
            minimumBuild = "186049"
        }

        publish {
            token = findProperty("jetbrains.token") as String?
            notes = "Fixes incompatibility with TeamCity 2023.05"
        }
    }

    environments {
        val java21Home = project.findProperty("java21.home") as String? ?: "/opt/jdk-21.0.2"
        val serverDebugOptions = "-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=5005"

        register("teamcity2025.03") {
            version = "2025.03"
            serverOptions (serverDebugOptions)
        }

        register("teamcity2026.3") {
            version = "2026.3"
            javaHome = java21Home
            serverOptions (serverDebugOptions)
        }
    }
}
