pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
        mavenLocal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        mavenLocal()
    }

    versionCatalogs {
        create("e2e") {
            from(files("../gradle/libs.versions.toml"))
        }
    }
}

rootProject.name = "e2e-split"


// <openapi-ktor-generated-includes>
// </openapi-ktor-generated-includes>
