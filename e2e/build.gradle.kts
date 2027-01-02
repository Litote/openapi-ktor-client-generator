import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    alias(e2e.plugins.kotlin.multiplatform)
    id("org.litote.openapi.ktor.client.generator.gradle") version "main-SNAPSHOT"
    alias(e2e.plugins.serialization)
}

kotlin {
    jvm()
    // Its API dump also contains the nullability and the default values, unlike the JVM one.
    linuxX64()
    // Add your targets: iosArm64(), js(IR) { browser() }, etc.

    // The API of the generated code follows semantic versioning (see STABILITY.md): `check` fails when it differs from the
    // files committed in `api/`, which `./gradlew updateKotlinAbi` updates.
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation {
        filters {
            exclude {
                byNames.add("**.\$serializer")
            }
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(e2e.serialization)
            implementation(e2e.coroutines)
            implementation(e2e.kotlinx.datetime)
            implementation(e2e.bundles.ktor)
        }
    }
}

group = providers.gradleProperty("GROUP").orNull ?: error("Missing gradle.properties 'group'")
version = providers.gradleProperty("VERSION_NAME").orNull ?: error("Missing gradle.properties 'version'")

// Specifications of the generator tests, whose generated code is compiled and compared with the API files of `api/`.
val apiSpecifications =
    listOf(
        "additional-properties",
        "binary-responses",
        "clashing-names",
        "component-parameter-names",
        "inheritance",
        "inline-enums",
        "inline-responses",
        "inline-variants",
        "invalid-names",
        "json-sequences",
        "model-fidelity",
        "one-of-values",
        "parameter-styles",
        "range-responses",
        "rare-constructs",
        "request-one-of",
        "response-headers",
        "sample",
        "security",
        "server-variables",
        "shared-one-of",
        "sse-events",
        "string-formats",
    )

apiClientGenerator {
    generators {
        apiSpecifications.forEach { specification ->
            create(specification) {
                openApiFile = file("../generator/src/test/resources/$specification.json")
                basePackage = "api.${specification.replace("-", "")}"
            }
        }
        create("explicit-null") {
            openApiFile = file("../generator/src/test/resources/explicit-null.json")
            basePackage = "api.explicitnull"
            explicitNull = true
        }
        create("openapi") {
            outputDirectory = file("build/generated")
            allowedPaths = setOf("/test-status")
            userAgent = "openapi-ktor-client-generator-e2e/1.0"
            engine = "platform"
            modulesIds =
                setOf(
                    "UnknownEnumValueModule",
                    "KotlinTimeInstantModule",
                    "KotlinxDateTimeLocalDateModule",
                    "KotlinUuidModule",
                )
        }
    }
}
