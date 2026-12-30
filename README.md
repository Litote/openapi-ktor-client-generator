# OpenAPI Ktor Client Generator

![Plugin Version](https://img.shields.io/gradle-plugin-portal/v/org.litote.openapi.ktor.client.generator.gradle)
[![Quality Gate Status](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=alert_status)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=coverage)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=bugs)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=vulnerabilities)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=code_smells)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=sqale_rating)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=reliability_rating)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Litote_openapi-ktor-client-generator&metric=security_rating)](https://sonarcloud.io/summary/new_code?id=Litote_openapi-ktor-client-generator)
[![Apache2 license](https://img.shields.io/badge/license-Apache%20License%202.0-blue.svg?style=flat)](https://www.apache.org/licenses/LICENSE-2.0)

A Gradle plugin that transforms OpenAPI v3.x specifications into production-ready Kotlin Ktor client code.

The generated client code is **fully KMP-compatible**.

You can customize the generated clients and models to match your project's specific needs.

## Prerequisites

| Tool or library       | Minimum version                                         |
|-----------------------|---------------------------------------------------------|
| JDK                   | 17                                                      |
| Gradle                | 9.0                                                     |
| Kotlin                | 2.2 (2.4 for some [modules](ADVANCED_USAGE.md#modules)) |
| Ktor                  | 3.4                                                     |
| kotlinx.serialization | 1.9                                                     |
| kotlinx.coroutines    | 1.10                                                    |

Recent versions of the libraries can require a more recent version of Kotlin: for example, kotlinx.serialization 1.13 does not
compile with Kotlin 2.2.

## Installation

Add the plugin to your `build.gradle.kts`:

```kotlin
plugins {
    kotlin("jvm") version "<kotlin version>" // or kotlin("multiplatform")
    kotlin("plugin.serialization") version "<kotlin version>"
    id("org.litote.openapi.ktor.client.generator.gradle") version "<last version>"
}
```

The plugin does not bring the Kotlin Gradle plugin: declare it with the version of your choice.

Replace `<last version>` with the latest release: ![Plugin Version](https://img.shields.io/gradle-plugin-portal/v/org.litote.openapi.ktor.client.generator.gradle)

## Configuration

Configure the plugin in your `build.gradle.kts`:

```kotlin
apiClientGenerator {
    generators {
        create("openapi") { // registers a task named generateOpenapi
            outputDirectory = file("build/generated")
            openApiFile = file("src/main/openapi/openapi.json") //both json and yaml formats are supported
            basePackage = "com.example.api"
        }
        // you can declare multiple generators
    }
}
```

A full working example is available in [e2e/build.gradle.kts](e2e/build.gradle.kts).

## Usage

Run the generation task directly:

```bash
./gradlew generateOpenapi
```

Or let it run automatically as part of the build:

```bash
./gradlew build
```

The generated code is placed in the configured `outputDirectory`. You also need to add Ktor, kotlinx-serialization, and kotlinx-coroutines to your dependencies for the project to compile.

## Using the generated client

After generation, each API tag produces a client (e.g. `UserClient`, `PetClient`) made of:

- an interface `UserClient` declaring the operations (with their default parameter values) and the nested response types (`UserClient.GetUsersResponse`, …);
- a factory function `UserClient()` returning the default implementation;
- the Ktor implementation `DefaultUserClient() : UserClient`.

### Minimal example

```kotlin
val client: UserClient = UserClient() // factory function returning a DefaultUserClient

val users = client.getUsers() // returns a sealed class to manage errors
```

## Advanced usage and troubleshooting

See [ADVANCED_USAGE.md](ADVANCED_USAGE.md), for testing, headers, configuration, etc.

## Generating subprojects

The plugin provides an `initApiClientSubproject` task to generate ready-to-use Gradle subprojects.
See [PROJECT_GENERATION.md](PROJECT_GENERATION.md) for the full documentation: single/multi-module.

## Contributing & internal architecture

See [CONTRIBUTING.md](CONTRIBUTING.md)
