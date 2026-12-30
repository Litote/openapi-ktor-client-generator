plugins {
    id("stable-api-convention")
}

dependencies {
    api(project(":generator:domain"))
}

mavenPublishing {
    pom {
        description = "openapi ktor generator - port interfaces"
    }
}
