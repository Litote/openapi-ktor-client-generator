pluginManagement {
    repositories {
        // Only the plugin: the other artifacts of a local repository can lack their Gradle metadata.
        mavenLocal { content { includeGroupAndSubgroups("org.litote.openapi.ktor.client.generator") } }
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        // Only the plugin: the other artifacts of a local repository can lack their Gradle metadata.
        mavenLocal { content { includeGroupAndSubgroups("org.litote.openapi.ktor.client.generator") } }
        mavenCentral()
        gradlePluginPortal()
    }

    versionCatalogs {
        create("e2e") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "openapi-ktor-client-generator-e2e"
