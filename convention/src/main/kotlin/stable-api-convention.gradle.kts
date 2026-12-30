import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

plugins {
    id("kotlin-convention")
}

// The public API of these modules follows semantic versioning (see STABILITY.md): `check` fails when it differs from the
// committed `api/<module>.api` file, which `./gradlew updateKotlinAbi` updates.
kotlin {
    @OptIn(ExperimentalAbiValidation::class)
    abiValidation()
}
