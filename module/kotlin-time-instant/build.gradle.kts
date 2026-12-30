plugins {
    id("stable-api-convention")
}

dependencies {
    implementation(project(":generator"))
}

mavenPublishing {
    pom {
        description = "kotlin.time.Instant (date-time format) module for openapi ktor generator"
    }
}
