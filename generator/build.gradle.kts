plugins {
    id("stable-api-convention")
    alias(libs.plugins.serialization)
}

dependencies {
    api(project(":generator:config"))
    api(project(":generator:domain"))
    api(project(":generator:port"))
    implementation(project(":generator:application"))
    implementation(project(":generator:adapter-parser"))
    implementation(project(":generator:adapter-renderer"))
    implementation(project(":generator:adapter-writer"))
    implementation(project(":shared"))
    runtimeOnly(libs.logback)

    testImplementation(libs.coroutines)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.bundles.ktor)
    testImplementation(libs.kotlin.reflect)
    testImplementation(libs.sjf4j.schema)
    testImplementation(libs.snakeyaml)
}

kotlin {
    sourceSets["test"].kotlin.srcDirs(
        "src/test/kotlin",
        // Snapshot .kt files are committed in src/test/resources/snapshots/ and used
        // as test source roots so that tests like PayloadTest can import generated classes.
        // SnapshotTest also regenerates them into build/snapshot-test-output/ at runtime
        // for comparison, but compilation always resolves against the committed snapshots.
        "src/test/resources/snapshots/sample-api/src/main/kotlin",
        "src/test/resources/snapshots/simple-api/src/main/kotlin",
        "src/test/resources/snapshots/mastodon-api/src/main/kotlin",
        "src/test/resources/snapshots/inheritance-api/src/main/kotlin",
        "src/test/resources/snapshots/yaml-api/src/main/kotlin",
        "src/test/resources/snapshots/karto-api/src/main/kotlin",
        "src/test/resources/snapshots/binary-api/src/main/kotlin",
        "src/test/resources/snapshots/inline-response-api/src/main/kotlin",
        "src/test/resources/snapshots/inline-enums-api/src/main/kotlin",
        "src/test/resources/snapshots/component-parameter-names-api/src/main/kotlin",
        "src/test/resources/snapshots/one-of-values-api/src/main/kotlin",
        "src/test/resources/snapshots/inline-variants-api/src/main/kotlin",
        "src/test/resources/snapshots/null-enums-api/src/main/kotlin",
        "src/test/resources/snapshots/nullable-variants-api/src/main/kotlin",
        "src/test/resources/snapshots/model-fidelity-api/src/main/kotlin",
        "src/test/resources/snapshots/parameter-styles-api/src/main/kotlin",
        "src/test/resources/snapshots/form-objects-api/src/main/kotlin",
        "src/test/resources/snapshots/union-parameters-api/src/main/kotlin",
        "src/test/resources/snapshots/raw-bodies-api/src/main/kotlin",
        "src/test/resources/snapshots/subtype-selection-api/src/main/kotlin",
        "src/test/resources/snapshots/several-types-api/src/main/kotlin",
        "src/test/resources/snapshots/json-strings-api/src/main/kotlin",
        "src/test/resources/snapshots/null-items-api/src/main/kotlin",
        "src/test/resources/snapshots/inline-items-api/src/main/kotlin",
        "src/test/resources/snapshots/variant-kinds-api/src/main/kotlin",
        "src/test/resources/snapshots/any-of-api/src/main/kotlin",
        "src/test/resources/snapshots/explicit-null-api/src/main/kotlin",
        "src/test/resources/snapshots/nested-one-of-api/src/main/kotlin",
        "src/test/resources/snapshots/nested-all-of-api/src/main/kotlin",
        "src/test/resources/snapshots/additional-properties-api/src/main/kotlin",
        "src/test/resources/snapshots/shared-properties-api/src/main/kotlin",
        "src/test/resources/snapshots/union-properties-api/src/main/kotlin",
        "src/test/resources/snapshots/path-parameters-api/src/main/kotlin",
        "src/test/resources/snapshots/schema-identifiers-api/src/main/kotlin",
        "src/test/resources/snapshots/ignored-elements-api/src/main/kotlin",
        "src/test/resources/snapshots/request-one-of-api/src/main/kotlin",
        "src/test/resources/snapshots/shared-one-of-api/src/main/kotlin",
        "src/test/resources/snapshots/invalid-names-api/src/main/kotlin",
        "src/test/resources/snapshots/string-format-api/src/main/kotlin",
        "src/test/resources/snapshots/range-response-api/src/main/kotlin",
        "src/test/resources/snapshots/response-headers-api/src/main/kotlin",
        "src/test/resources/snapshots/json-sequence-api/src/main/kotlin",
        "src/test/resources/snapshots/sse-api/src/main/kotlin",
        "src/test/resources/snapshots/security-api/src/main/kotlin",
        "src/test/resources/snapshots/clashing-names-api/src/main/kotlin",
        "src/test/resources/snapshots/rare-constructs-api/src/main/kotlin",
        "src/test/resources/snapshots/compositions-api/src/main/kotlin",
    )
}

mavenPublishing {
    pom {
        description = "core openapi ktor generator"
    }
}
