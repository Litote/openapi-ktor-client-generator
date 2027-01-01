// An Android module without Kotlin Multiplatform: unlike the modules of `client/`, it is not generated.
plugins {
    alias(e2e.plugins.android.library)
    alias(e2e.plugins.serialization)
    id("org.litote.openapi.ktor.client.generator.gradle")
}

android {
    namespace = "org.litote.sample.android"
    compileSdk = 37
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    implementation(e2e.serialization)
    implementation(e2e.coroutines)
    implementation(e2e.bundles.ktor)
}

apiClientGenerator {
    generators {
        create("sample") {
            openApiFile = file("../src/main/openapi/sample.json")
            basePackage = "org.litote.sample.android"
        }
    }
}
