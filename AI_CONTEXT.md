# AI Context — OpenAPI Ktor Client Generator

> Codebase analysis for AI agents. Keep this file up-to-date after significant changes.

---

## Module Structure

```
openapi-ktor-client-generator/
├── shared/                       → Common string/collection utilities (capitalize, snakeToCamelCase, …)
├── version-catalog/              → Published Gradle version catalog (catalog-convention)
├── generator/                    → Core code generation engine (hexagonal architecture)
├── gradle-plugin/                → Gradle plugin integration layer
├── module/
│   ├── unknown-enum-value/       → Optional module: unknown enum value handling
│   ├── logging-sl4j/             → Optional module: SLF4J logging
│   ├── logging-kotlin/           → Optional module: kotlin-logging (oshai) logging
│   ├── kotlin-time-instant/      → Optional module: date-time → kotlin.time.Instant
│   ├── kotlinx-datetime-local-date/ → Optional module: date → kotlinx.datetime.LocalDate
│   └── kotlin-uuid/              → Optional module: uuid → kotlin.uuid.Uuid
├── convention/                   → Build convention plugins
├── e2e/                          → End-to-end test project (single-module, inline generation)
├── e2e-split/                    → E2E test for initApiClientSubproject (split-by-client mode)
├── settings.gradle.kts
└── build.gradle.kts
```

---

## `e2e-split/` — Split-by-client E2E Smoke Test

A standalone Gradle project that verifies the full `initApiClientSubproject` + compile flow for
split-by-client mode with `SHARED_PER_GROUP` granularity.

**Key files:**
- `src/main/openapi/sample.json` — minimal two-tag spec (`user`, `order`) with 4 operations and
  shared response models (`UserResponse`, `OrderResponse`) to exercise per-group shared subprojects.
- `settings.gradle.kts` — includes `mavenLocal()` in `pluginManagement` so generated submodules
  resolve the plugin version published locally. The `// <openapi-ktor-generated-includes>` marker
  block is committed **empty** (no `include(...)` inside). Gradle 9.4+ requires included project
  directories to exist at configuration time; since `initApiClientSubproject` creates those
  directories at task-execution time, committing pre-filled includes would fail on a fresh checkout.
  The task writes the `include(...)` statement into the marker block after creating the directories.
- `build.gradle.kts` — applies the generator plugin (`version "main-SNAPSHOT"`) to register
  the `initApiClientSubproject` task. Also declares `alias(e2e.plugins.kotlin.jvm) apply false`
  and `alias(e2e.plugins.kotlin.multiplatform) apply false` to register Kotlin plugin versions
  for subprojects (avoids classpath conflict in multi-project builds). Versions come from the
  version catalog defined in `settings.gradle.kts`. It also forces `ws` through a Yarn resolution
  (JS and Wasm), because `ktor-client-core` pins a vulnerable version. Its Android target needs an Android SDK (`ANDROID_HOME`, or
  `sdk.dir` in the untracked `local.properties`) and the `google()` repository.
- `android-library/` — committed module with the `com.android.library` plugin and without KMP. Its source file uses the generated
  client, so its compilation fails when the generated code is missing.
- `kotlin-js-store/yarn.lock` and `kotlin-js-store/wasm/yarn.lock` — `kotlinUpgradeYarnLock` restores the stored
  lock first and keeps its resolved versions, so delete both files before running it to pick up transitive
  fixes (the `dependabot-yarn-lock.yml` workflow does this).

**How to run locally:**
```bash
# 1. Publish plugin to Maven Local
./gradlew publishToMavenLocal

# 2. Generate split subproject (creates client/ directory with all submodules)
cd e2e-split
./gradlew initApiClientSubproject \
  -PopenApiFile=src/main/openapi/sample.json \
  -PsplitByClient=true \
  -PbasePackage=org.litote.sample \
  -PsplitGranularity=BY_TAG_AND_OPERATION \
  -PsharedModelGranularity=SHARED_PER_GROUP \
  -PsubprojectRootDirectory=client

# 3. Build generated subproject (compiles all generated modules)
./gradlew build
```

**What the init task generates (inside `client/`):**
- `client/shared/` — `ClientConfiguration`
- `client/shared-<group>/` — models shared between a specific pair of operation clients
  (e.g. `UserResponse` shared between `UserGetUsersClient` and `UserPostUsersClient`)
- `client/<operation>-client/` — one module per operation (BY_TAG_AND_OPERATION)

---

## Test Locations

| What to test | Where to add the test |
|---|---|
| Generator logic (parser + renderer, end-to-end) | `generator/src/test/kotlin/` — root generator module |
| Gradle plugin tasks | `gradle-plugin/src/test/kotlin/` |
| Optional modules | `module/<module-name>/src/test/kotlin/` |

> The sub-modules (`generator:domain`, `generator:adapter-parser`, etc.) have **no direct test sources**.
> They are covered by the integration tests in the root `generator` module, which exercises the full pipeline.

### Conformance (`generator/src/test/kotlin/conformance/`)

Two tests call by reflection every operation of the compiled snapshots, and compare it with the specification:
- `RequestConformanceTest`: the request received by a local server, with every argument (one call per variant of the unions and enums)
  then with the required ones only;
- `ResponseConformanceTest`: the result of the function (class, body, headers) with what the server sent, for each declared status,
  range and `default`: one response per variant, one with only the required properties (and `null` for the nullable ones), and a
  `null` body when the schema allows it. The server chooses a media type of the `Accept` header. The redirections are sent without
  `Location`, since the HTTP client follows them, and the server-sent events are not covered (`SseEventsTest`).

Rules:
- To cover a new construct, add its snapshot to `generator/build.gradle.kts` and to `ConformanceTests.kt`.
- `SpecDocument` reads the specification without the parser of the generator, on purpose: do not reuse the parser there.
- `SampleValues` creates the JSON values from the schemas. They are decoded to the Kotlin types with a strict `Json`, so a property
  missing from a class fails the test. `SchemaValidator` checks them with the schemas (sjf4j, only used by this class).
- An operation with a bug that is not fixed yet goes to `knownProblems`; the test fails when the problem disappears.

## Generated Files — Do Not Edit

The following files are generated automatically and must never be edited manually:

| File | Generated by |
|---|---|
| `gradle-plugin/build/generated/kotlin/PluginVersion.kt` | Task in `gradle-plugin/build.gradle.kts`, from `gradle/libs.versions.toml` |
| `e2e/build/generated/**` | `GenerateTask` during `./gradlew build` in `e2e/` |
| `e2e-split/client/**` | `initApiClientSubproject` task |

---

## Generator Module (`generator/`) — Hexagonal Architecture (Gradle-enforced)

The `generator` module is split into **7 Gradle sub-modules**. Dependency violations cause
compile errors, not just warnings.

### Gradle Dependency Graph

See [CONTRIBUTING.md — Gradle Dependency Graph](CONTRIBUTING.md#gradle-dependency-graph-enforced-at-compile-time).

### Sub-module Contents

| Sub-module | Root package | Key classes |
|---|---|---|
| `generator:domain` | `*.domain` | `GenerationSpec`, `ClientSpec`, `OperationSpec`, `ModelSpec` (sealed), `SubtypeHint`, `AdditionalPropertiesSpec`, `DomainTypeSpec` (sealed), `ModelPropertySpec`, `OperationParameterSpec`, `RequestBodySpec`, `RequestBodyRepresentationSpec`, `SseEventSpec` (+ `sseEventClassName`), `ResponseEntrySpec`, `ResponseHeaderSpec`, `FormFieldSpec`, `ClientConfigurationSpec`, `SecuritySchemeSpec` (sealed), `SecuritySchemeLocationSpec` (HEADER, QUERY, COOKIE), `ComponentParameterSpec`, `DefaultValueSpec`, `OperationMetaSpec`, `ParameterLocationSpec` (HEADER, PATH, QUERY, COOKIE), `ParameterStyleSpec`, `ModelUsageAnalyzer` (top-level fns), `PartitionedGenerationSpec`, `PerClientGenerationSpec`, `SharedGroupSpec`, `GeneratedFileSpec` |
| `generator:port` | `*.port` | `ApiSpecificationParser` (parse takes only `operationFilter`), `ApiTypeMappingConfig`, `StringFormatType`, `ApiConfigurationRenderer`, `ApiClientRenderer`, `ApiModelRenderer`, `ApiFileSystemWriter`, `ApiConfigurationGeneratorConfig`, `ApiClientGeneratorConfig`, `ApiModelGeneratorConfig` |
| `generator:config` | `*.generator` | `ApiGeneratorConfiguration`, `ApiGeneratorModule`, `GenerationResult`, `SplitGranularity`, `SharedModelGranularity`, `AnyOfMode` |
| `generator:application` | `*.application` | `GenerateCodeService`, `GenerationSpecPartitioner` |
| `generator:adapter-writer` | `*.adapter.writer` | `KotlinPoetFileWriter` |
| `generator:adapter-parser` | `*.adapter.parser` | `OpenApiSpecificationParser(configuration)`, `ApiModel`, `SchemaAdapter` (version-agnostic extensions), `TypeNameConverter`, `ParserNames`, `ParserTypes`, `ApiOperation`, `ApiClassProperty` |
| `generator:adapter-renderer` | `*.adapter.renderer` | `ApiClientGenerator`, `SecuritySchemeRendering` (`SecuritySchemeMembers`, `authenticateStatement`), `ApiModelGenerator`, `ApiClientConfigurationGenerator`, `OperationResponseGenerator`, `YamlContentConverterGenerator`, `OperationBuilder`, `ResponseBuilder`, `ParameterSerializationHelpers`, `OptionalGenerator`, `KotlinPoets`, `KtorPoets` |
| `generator` (root) | `*.generator` | `ApiGenerator.kt` — composition root, the ONLY file importing all layers |

### Architectural Invariants and Port Design

See [CONTRIBUTING.md — Key Architectural Invariants](CONTRIBUTING.md#key-architectural-invariants-gradle-enforced) and [ApiSpecificationParser Port Design](CONTRIBUTING.md#apispecificationparser-port-design).

### OpenAPI Version Support

The parser supports **OpenAPI 3.0, 3.1, and 3.2** via `kotlin-openapi-bindings-core` (version in `gradle/libs.versions.toml`;
the artifact was named `kotlin-openapi-bindings` up to 0.3.x).

- `ApiModel.parseOpenApiFile()` uses `OpenAPIV3(Json { ignoreUnknownKeys = true }).decodeFromString(content)` which dispatches to `OpenAPIV30Model`, `OpenAPIV31Model`, or `OpenAPIV32Model` based on the `openapi` field.
- `SchemaAdapter.kt` provides version-agnostic extension properties on `Schema`, `Reference`, `OpenAPIV3Model`, etc. to abstract the V30/V31/V32 type differences. All parser code works exclusively through these extensions and the library's common interfaces (`Schema`, `Operation`, `Parameter`, `RequestBody`, `Response`, `Reference`).
- **Key V3.1/V3.2 semantic difference handled**: nullable fields can be expressed via `type: ["string", "null"]` (as opposed to V3.0's `nullable: true`). The `typeIncludesNull` extension handles both idioms so properties are correctly marked nullable.
- Several types other than null (`type: ["string", "array"]`) give `JsonElement`: `firstApiType` is null, except for `integer` + `number` (`NUMBER`).

---

## Public API (`ApiGenerator.kt`)

```kotlin
// Main entry point — generates everything (or a split portion when splitByClient=true)
fun generate(configuration: ApiGeneratorConfiguration): GenerationResult

// Returns the list of client class names parsed from an OpenAPI spec (used by InitSubprojectTask)
fun parseClientNames(openApiFilePath: String, splitGranularity: SplitGranularity = BY_TAG): List<String>

// Returns all shared client groups (models shared between a specific set of clients)
fun parseSharedClientGroups(openApiFilePath: String, splitGranularity: SplitGranularity = BY_TAG, anyOfMode: AnyOfMode = JSON): List<SharedClientGroup>

// Computes the direct Gradle compile-time dependency graph between per-group shared subprojects
fun computeSharedGroupDependencies(openApiFilePath: String, splitGranularity: SplitGranularity = BY_TAG, anyOfMode: AnyOfMode = JSON): Map<SharedClientGroup, Set<SharedClientGroup>>

data class SharedClientGroup(
    val clientGroup: Set<String>,          // exact set of clients sharing these models
    val modelNames: Set<String>,           // names of all model classes in this group
) {
    val directoryName: String              // computed: e.g. "shared-order-user"
    val packageSuffix: String             // computed: e.g. "sharedOrderUser"
}

data class ApiGeneratorConfiguration(
    val openApiFile: String,
    val outputDirectory: String,
    val basePackage: String = "org.example",
    val operationFilter: (OperationMetaSpec) -> Boolean = { true },
    val modelPackage: String = "$basePackage.model",
    val clientPackage: String = "$basePackage.client",
    val modules: List<ApiGeneratorModule> = emptyList(),
    // Split-by-client mode:
    val splitByClient: Boolean = false,
    val targetClientName: String? = null,      // null = generate shared; "Foo" = generate FooClient + private models
    val sharedBasePackage: String? = null,      // base package of the shared subproject
    // Granularity features:
    val splitGranularity: SplitGranularity = BY_TAG,
    val sharedModelGranularity: SharedModelGranularity = SHARED_ALL,
    val targetSharedGroup: Set<String>? = null, // generate only models for this client group
    val modelPackageOverrides: Map<String, String> = emptyMap(), // model name → package
    val userAgent: String? = null,             // default of ClientConfiguration.userAgent (Ktor UserAgent plugin)
    val engine: String = CIO_ENGINE,           // default engine: qualified HttpClientEngineFactory name, or PLATFORM_ENGINE ("platform")
    val anyOfMode: AnyOfMode = JSON,           // anyOf with several schemas: JSON (JsonElement) or SEALED (sealed interface)
    val explicitNull: Boolean = false,         // optional nullable properties of the requests: generated type Optional<T?>
)
```

### `SplitGranularity` — Client split granularity

Controls the key used to group OpenAPI operations into clients:

| Value | Key | Example client name |
|-------|-----|---------------------|
| `BY_TAG` (default) | tag | `UserClient` |
| `BY_TAG_AND_PATH` | tag + sanitized path | `UserGetV1UsersIdClient` |
| `BY_TAG_AND_OPERATION` | tag + path + method | `UserGetV1UsersIdGetClient` |

### `SharedModelGranularity` — Shared model granularity

Controls how models shared by multiple clients are grouped:

| Value | Behavior |
|-------|----------|
| `SHARED_ALL` (default) | All shared models go to one `shared/` subproject |
| `SHARED_PER_GROUP` | Models are grouped by the exact set of clients using them; each unique group gets its own subproject (e.g. `shared-order-user/`) |

### Split-by-client generation logic

When `splitByClient = true`:
1. Parse the full spec
2. `GenerationSpecPartitioner.partition(spec)` → `PartitionedGenerationSpec` (always computes per-group sharedGroups)
3. Then **exactly one** of the following branches runs based on the configuration:
   - `targetClientName == null` **and** `targetSharedGroup == null` → generate global shared (ClientConfiguration + orphan/global models)
   - `targetSharedGroup == Set("OrderClient","UserClient")` → generate shared models for that exact client group only
   - `targetClientName == "FooClient"` → generate FooClient + models used ONLY by FooClient, no config

Model placement rules:
- Used by 2+ clients → shared (SHARED_ALL) or per-group subproject (SHARED_PER_GROUP)
- Used by exactly 1 client → that client's subproject
- Used by 0 clients (orphan) → global shared
- A sealed parent (`oneOf`) and its subtypes must be in the same module: `ModelUsageAnalyzer.propagateUsage` gives the same
  clients to all the models linked by parent relationships, even indirectly (a subtype can have several parents)

### `modelPackageOverrides`

Map of model name → package to use when generating type references. Applied in both `ApiModelGenerator` (model property types) and `OperationBuilder`/`ResponseBuilder` (client method types). Used when models live in different subprojects with different packages.

---

## Gradle Plugin (`gradle-plugin/`)

### Key files

| File | Role |
|------|------|
| `GeneratorPlugin.kt` | `Plugin<Project>` — registers tasks, wires source sets |
| `ApiClientGeneratorsExtension.kt` | Root DSL: `apiClientGenerator { generators { }; skip; initSubproject { } }` |
| `ApiClientGenerator.kt` | Per-generator DSL: `openApiFile`, `outputDirectory`, `basePackage`, `allowedPaths`, `modulesIds`, `customModules`, `skip`, `splitByClient`, `targetClientName`, `sharedBasePackage`, `splitGranularity`, `sharedModelGranularity`, `targetSharedGroup`, `additionalSharedGroupPackages`, `userAgent`, `engine`, `anyOfMode`, `explicitNull` |
| `GenerateTask.kt` | `@CacheableTask` — calls `generate(ApiGeneratorConfiguration)`. `customModules` is `@Internal`: its inputs are `customModuleTypes` (an input of type `Class` makes Gradle hash the code of its class loader) and `customModuleKeys` (`ApiGeneratorModule.cacheKey`, the options); without `cacheKey`, the task is never up to date nor cached |
| `GeneratedFilesManifest.kt` | Deletes the files that are no longer generated: compares `GenerationResult.Success.generatedFiles` (from `KotlinPoetFileWriter.writtenFiles`) with `.generated-files-<task>.txt` in `outputDirectory`. Never deletes a file that is not listed, listed by another task, or outside `src/main/kotlin` |
| `InitSubprojectTask.kt` | Generates a new Gradle subproject from an OpenAPI spec |
| `InitSubprojectExtension.kt` | DSL for `initSubproject { }`: version overrides (`kotlinVersion`, `ktorVersion`, …), `buildScriptTemplate`, `generatorConfigExtra`, `multiplatform` (KMP mode), `subprojectRootDirectory`, `additionalDependencies`, `additionalTargets`, `additionalPlugins` |

`splitGranularity`, `sharedModelGranularity` and `anyOfMode` are enum properties (`SplitGranularity`, `SharedModelGranularity`, `AnyOfMode`) in the DSL and
the tasks. `GeneratorPlugin.findEnumProperty` parses the `-P` values, and `initApiClientSubproject` writes the qualified
constants in the generated build scripts (no import, because of `buildScriptTemplate`). `engine` and `modulesIds` stay strings,
since their values are open.

The plugin must not depend on the Kotlin Gradle plugin (`testImplementation` only): Gradle would replace the version of Kotlin
chosen by the user. `GeneratorPlugin.addKotlinSources` calls it by reflection, since its classes are not visible when it is
declared only in a subproject and the generator in the root project. `KotlinPluginTest` checks both.

The source directory is mapped from the `GenerateTask`, so every task that reads the sources depends on it, whatever its name
(`compileAndroidMain`). The tasks that do not read the source set itself need an explicit dependency, such as
`prepareAndroidMainArtProfile`.

An Android module without KMP (`com.android.library`, `com.android.application`) gets the sources from the variant API
(`GeneratorPlugin.addAndroidSources`, `addGeneratedSourceDirectory`), also called by reflection: the Android plugin rejects the other ways.
Its variants can be created before the `afterEvaluate` of the generator, so the `GenerateTask`s are registered by the first of both
that needs them (`generateTasks`). With `org.jetbrains.kotlin.android` (Android plugin 8, or 9 without its built-in Kotlin), the
directories go to the `java` sources, since this plugin can ignore the `kotlin` ones. `AndroidPluginTest` uses fake Android plugins
(`FakeAndroidPlugins.kt`), and `e2e-split/android-library` the real one.

### Plugin flow

```mermaid
flowchart TD
    A["GeneratorPlugin.apply(project)"]
    B["create ApiClientGeneratorsExtension"]
    C["register initApiClientSubproject task"]
    D["afterEvaluate: for each generator"]
    E["register GenerateTask"]
    F["wire outputDirectory as Kotlin source set\n(jvm, commonMain or Android variants)"]
    G["make compile / lint tasks depend on GenerateTask"]
    H["GenerateTask.execute()"]
    I["ApiGenerator.generate(configuration)"]

    A --> B
    A --> C
    A --> D
    D --> E
    D --> F
    D --> G
    E --> H
    H --> I
```

### Generated output layout

**Default (`splitByClient = false`)**:
```
outputDirectory/
└── src/main/kotlin/
    ├── {basePackage}/client/
    │   ├── ClientConfiguration.kt
    │   ├── UserClient.kt      ← interface UserClient + fun UserClient(...) + class DefaultUserClient
    │   └── ProductClient.kt
    └── {basePackage}/model/
        ├── User.kt
        └── Status.kt
```

**Split mode (`splitByClient = true`, `targetClientName = null` → shared subproject)**:
```
outputDirectory/
└── src/main/kotlin/
    ├── {basePackage}/client/ClientConfiguration.kt
    └── {basePackage}/model/SharedModel.kt
```

**Split mode (`splitByClient = true`, `targetClientName = "UserClient"` → client subproject)**:
```
outputDirectory/
└── src/main/kotlin/
    ├── {basePackage}/client/UserClient.kt
    └── {basePackage}/model/UserPrivateModel.kt
```

### initApiClientSubproject

```bash
# Single subproject
./gradlew initApiClientSubproject -PopenApiFile=./specs/petstore.json [-PsubprojectName=petstore]

# Multi-module (one subproject per client) — default BY_TAG granularity
./gradlew initApiClientSubproject -PopenApiFile=./specs/petstore.json -PsplitByClient=true

# Multi-module with split granularity
./gradlew initApiClientSubproject -PopenApiFile=./specs/petstore.json -PsplitByClient=true -PsplitGranularity=BY_TAG_AND_PATH

# Multi-module with per-group shared models
./gradlew initApiClientSubproject -PopenApiFile=./specs/petstore.json -PsplitByClient=true -PsharedModelGranularity=SHARED_PER_GROUP
```

**Single subproject** generates:
```
{name}/
├── build.gradle.kts   ← kotlin-jvm + serialization + plugin + ktor deps + apiClientGenerator block
└── src/main/openapi/
    └── {spec}.json
```

**Multi-module SHARED_ALL** (`-PsplitByClient=true`) generates, in the root project directory
(or under `-PsubprojectRootDirectory=<dir>`):
```
├── src/main/openapi/{spec}.json
├── shared/build.gradle.kts          ← splitByClient=true, no targetClientName, basePackage set
├── {client-name}/build.gradle.kts   ← splitByClient=true, targetClientName=OriginalName, api(project(":shared"))
└── settings.gradle.kts              ← include("shared", "user-client", …) written between the generated-includes markers
```

**Multi-module SHARED_PER_GROUP** (`-PsplitByClient=true -PsharedModelGranularity=SHARED_PER_GROUP`) generates:
```
├── shared/build.gradle.kts              ← global shared (ClientConfiguration + orphan models)
├── shared-order-user/build.gradle.kts   ← models used by both OrderClient and UserClient
├── order-client/build.gradle.kts        ← api(project(":shared")) + api(project(":shared-order-user"))
├── user-client/build.gradle.kts         ← api(project(":shared")) + api(project(":shared-order-user"))
└── settings.gradle.kts                  ← include("shared", "shared-order-user", "order-client", "user-client", …)
```

Key points:
- Client directory names are the kebab-case client name (`UserClient` → `user-client`)
- Packages: `shared` uses `basePackage` (default `org.example.<specname>`), each client module `basePackage.<client name without "Client", uncapitalized>` (e.g. `org.example.petstore.user`), each per-group shared module `basePackage.<package suffix>` (e.g. `org.example.petstore.sharedOrderUser`)
- Per-group shared subproject directory: sorted client names (strip "Client" suffix, lowercase, join with `-`), e.g. `shared-order-user`; long groups get a hash suffix
- Per-group shared package suffix: camelCase of directory name, e.g. `sharedOrderUser`
- The task writes the `include(...)` statement between the `// <openapi-ktor-generated-includes>` markers of the root
  `settings.gradle.kts` (single-subproject mode too); with `-PsubprojectRootDirectory=client` the entries are `:client:shared`, …

---

## `shared/` Module

Provides pure Kotlin utility functions (no framework deps):
- `Strings.kt`: `capitalize()`, `uncapitalize()`, `snakeToCamelCase()`, `tagToCamelCase()`, `toUpperSnakeCase()`, `sanitizeToIdentifier()`, `ensureEndsWith()`
- `Collections.kt`: `toOrNull()`

Used by both `generator/` and `gradle-plugin/`.

---

## Module System (SPI)

See [ADVANCED_USAGE.md — Modules](ADVANCED_USAGE.md#modules) for the full module documentation and hook reference.

Built-in module IDs: `"UnknownEnumValueModule"`, `"LoggingSl4jModule"`, `"LoggingKotlinModule"`, `"KotlinTimeInstantModule"`, `"KotlinxDateTimeLocalDateModule"`, `"KotlinUuidModule"`.
`GenerateTask` fails for an ID that no module of the classpath has (`ApiGeneratorModule.moduleIds`).
Hooks are declared on `ApiConfigurationGeneratorConfig`, `ApiClientGeneratorConfig`, `ApiModelGeneratorConfig`.

> ⚠️ **Every new module must be added as an `implementation` dependency in `gradle-plugin/build.gradle.kts`** — otherwise the SPI `ServiceLoader` cannot find it at runtime when the plugin is applied. Currently declared: `module:unknown-enum-value`, `module:logging-kotlin`, `module:logging-sl4j`, `module:kotlin-time-instant`, `module:kotlinx-datetime-local-date`, `module:kotlin-uuid`.

`ApiConfigurationGeneratorConfig` exposes:
- `jsonDefaultValueProperties: MutableMap<String, String>` — add/modify Json builder properties
- `exceptionLoggingDefaultValue: String` — replace the exception logger lambda
- `httpClientAuthorizationDefaultValue: String` — lambda body for the `httpClientAuthorization` constructor parameter (default `"{}"`); a single value, replaced by the last module that sets it
- `httpClientAuthorizationStatements: MutableList<String>` — statements appended, in order, to the default `httpClientAuthorization` lambda (after `httpClientAuthorizationDefaultValue`, rendered as a local `defaultAuthorization` lambda when it is not `{}`). Composable across modules: prefer it
- `additionalStringParameters: MutableList<String>` — param names (type `String?`, default `null`) injected before `httpClientAuthorization` in the constructor; referenced by name inside `httpClientAuthorizationDefaultValue` lambdas
- `logLevelDefaultValue: String` — default value for the `logLevel: LogLevel` constructor parameter (default `"LogLevel.HEADERS"`, matching Ktor's own default)
- `additionalImports: MutableList<Pair<String, String>>` — `packageName to simpleName` imports added to `ClientConfiguration.kt`, for symbols referenced only inside raw code strings (KotlinPoet cannot infer them; e.g. `"io.ktor.client.request" to "header"`)

### String format → rich type mapping

- The parser always keeps the OpenAPI `format` of `string` schemas in `DomainTypeSpec.PrimitiveSpec.format`
  (`binary` excepted). Inside the parser it travels on the KotlinPoet `STRING` TypeName as a `StringFormatTag`
  (`TypeNameConverter.kt`, `stringTypeName()`); tags do not affect `TypeName` equality, so `== STRING` checks still hold.
- `ApiGeneratorModule.processTypeMapping(ApiTypeMappingConfig)` (port) fills `stringFormatTypes: format → StringFormatType(qualifiedName, parseFunction, formatSuffix)`.
  `List<ApiGeneratorModule>.stringFormatTypes()` (config) resolves the map; each renderer (`ApiModelGenerator`,
  `ApiClientGenerator` → `OperationBuilder`/`ResponseBuilder`, `ApiClientConfigurationGenerator`) computes it from its modules.
- **Every `DomainTypeSpec.toTypeName(...)` call must pass `stringFormatTypes`**, otherwise the type silently falls back to `String`.
- Mapped types: path/query/header/cookie/form params use `StringFormatType.formatSuffix` (default
  `StringFormatType.DEFAULT_FORMAT_SUFFIX` = `.toString()`), string defaults render `Type.parse("…")`, and component-parameter
  defaults become a non-`const` `val` in `ClientConfiguration.Companion`.
- A `formatSuffix` other than `.toString()` (`StringFormatType.needsSerializer`) makes `ApiClientConfigurationGenerator`
  generate `StringFormatSerializers.kt` (`StringFormatSerializersGenerator`: one `<Format>FormatSerializer` object per format,
  in the client package, i.e. in the global shared subproject in split mode). `ApiModelGenerator` (constructed with
  `clientPackage`) annotates the property types with `@Serializable(with = …)` through
  `toTypeName(..., formatSerializerPackage = clientPackage)`; function parameters are never annotated.
- Modules: `KotlinTimeInstantModule(precision: InstantPrecision = MILLISECONDS)` (`date-time` → `kotlin.time.Instant`,
  sent truncated to `SECONDS` / `MILLISECONDS` / `MICROSECONDS`, or untruncated with `NANOSECONDS`; public so it can be
  configured through `customModules`), `KotlinxDateTimeLocalDateModule`
  (`date` → `kotlinx.datetime.LocalDate`, needs kotlinx-datetime), `KotlinUuidModule` (`uuid` → `kotlin.uuid.Uuid`).

### Security schemes and per-operation `security`

- Domain: `SecuritySchemeSpec` is a sealed interface: `ApiKey(name, keyName, location: HEADER|QUERY|COOKIE, paramName)`,
  `HttpBasic` (`credentialParamNames` = `<paramName>Username`, `<paramName>Password`), and the `Token` subtypes
  `HttpBearer(bearerFormat)`, `OAuth2`, `OpenIdConnect`. `ClientConfigurationSpec.securitySchemes` lists them.
  `OperationSpec.security: List<Set<SecuritySchemeSpec>>?` holds the resolved requirements (alternatives of schemes used
  together): `null` when neither the operation nor the root declares `security`, empty for `security: []` or when the
  spec has no supported scheme; empty by default.
- Parser: `SchemaAdapter.apiSecurityScheme` (version-agnostic `ApiSecurityScheme`) + `ApiSecurityScheme.toSpec`. Other
  `http` schemes, `$ref` schemes and invalid `apiKey`s are ignored with a warning (`ApiModel.securitySchemes`). The param
  name (`securitySchemeParamName`: words split on non-alphanumeric characters, all-caps words lowercased, leading capitals
  of the first word lowercased) gets a `Credential` suffix (`ApiModel.toUniqueSpec`) when one of the scheme's credential
  parameters or its `paramName` (which gives the enum constant) clashes, case-insensitively, with a name of
  `RESERVED_CONFIGURATION_PARAMETERS` (the `ClientConfiguration` parameters, the parameters of `authenticate` /
  `hasCredentials` / `addCredentials`, and the names called in the generated bodies and default values: `url`, `level`,
  `setHeader`, …) or a name of a previous scheme. An unknown scheme type is removed with a warning
  before the document is decoded (`removeUnsupportedSecuritySchemes`), since the library would fail; `mutualTLS` is also removed from the
  requirements, whose other schemes are still sent. Modules are ignored there, so that the enum constants are the
  same in every split-by-client subproject: the renderer (`credentialPropertyNames`) adds a `Credential` suffix to the
  property only when it clashes with a module's `additionalStringParameters`. `ApiModel.securityRequirements(operation)` uses `operation.security ?: model.security`
  and drops (warning) every requirement naming an unknown or unsupported scheme. Scopes are ignored.
- Renderer: `SecuritySchemeRendering.kt`. `ApiClientConfigurationGenerator` adds one `String? = null` per credential
  parameter and, when there is a scheme, the nested `enum class SecurityScheme` (constants: `paramName.toUpperSnakeCase()`)
  and `authenticate(request, requirements: List<Set<SecurityScheme>>? = null)` (+ private `hasCredentials` / `addCredentials`):
  first non-empty requirement whose credentials are all set, nothing if none; `null` → every set credential.
  `addCredentials` skips Basic / Bearer when the request already has an `Authorization` header, and a header / query
  API key when its header / query parameter is already set; cookie API keys go through the generated private
  `addCookie` (Ktor `cookie` URL-encodes the value, `addCookie` renders it with `CookieEncoding.RAW`); operations call
  `authenticate` after their header, cookie and query parameters, so an `Authorization` header parameter wins.
  The constructor does not pass the credentials to `defaultHttpClientConfig`.
  `OperationBuilder` emits `configuration.authenticate(this[, X_OR_Y_AND_Z_SECURITY])` in the request block (regular,
  streaming and SSE operations), and nothing when no non-empty requirement remains. Each distinct list of requirements is
  a private constant of the `Default*` client's private companion object (`SecurityRequirementConstants`, held by
  `ClientGenerationContext`): `_AND_` within a requirement, `_OR_` between alternatives, a `_2` suffix on a clash.
- Tests: `SecuritySchemeTest` (parsing, names: `security-names.json`), `SecurityAuthenticationTest` (runs `authenticate`
  from the compiled `security-api` snapshot of `security.json`).

`ClientConfigurationSpec.serverUrl` is the URL of the first server (`ApiModel.serverUrl`), a template when the server has
variables, and `ClientConfigurationSpec.serverVariables` holds their `default` values (a variable without `default` is ignored
with a warning). A relative server URL is replaced by `http://localhost:8080/` with a warning, since Ktor would send the
requests to `http://localhost`. With server variables, `ApiClientConfigurationGenerator` adds a first constructor parameter
`serverVariables: Map<String, String> = DEFAULT_SERVER_VARIABLES`, makes the `baseUrl` default `serverUrl(serverVariables)`,
and adds `SERVER_URL_TEMPLATE`, `DEFAULT_SERVER_VARIABLES` and `serverUrl(...)` (which rejects unknown names) to the companion.
Without variables, the generated code is unchanged.

Elements ignored with a warning: the `servers` of the paths and operations that are not the one of the document
(`OpenApiSpecificationParser.warnAboutIgnoredElements`, `ApiModel.ignoredServers`), and the `additionalProperties` of the forms
that have fields (`warnAboutIgnoredFields`).

Ktor has no `trace` function: `OperationBuilder` calls `request` / `prepareRequest` and sets the method for a `TRACE` operation, and for the
`QUERY` and additional ones of OpenAPI 3.2 (`customMethod`).

`ClientConfiguration` always has a `userAgent: String?` parameter (after the module parameters, before `engine`), whose default is
`ApiGeneratorConfiguration.userAgent` (Gradle DSL `userAgent`). `defaultHttpClientConfig(..., userAgent: String? = null, httpClientAuthorization)`
installs the Ktor `UserAgent` plugin when it is not null, before calling `httpClientAuthorization()`.

`defaultHttpClientConfig` masks in the logs the headers that carry credentials (`sanitizeHeader`): `Authorization`, `Cookie`,
`Set-Cookie` and the `header` API keys of the spec. An API key `in: query` stays visible in the logged URL.

`ClientConfiguration.engine` defaults to `ApiGeneratorConfiguration.engine` (Gradle DSL `engine`, default `CIO_ENGINE`), rendered as an imported
`MemberName`. With `PLATFORM_ENGINE` (`"platform"`), `engine` is `HttpClientEngineFactory<*>? = null` and `client` defaults to
`engine?.let { HttpClient(it) { … } } ?: HttpClient { … }` so Ktor selects the platform engine (e.g. `ktor-client-engine-defaults`).
`initApiClientSubproject` with `multiplatform = true` puts `ktor-client-engine-defaults` (not `ktor-client-cio`) in `commonMain`
and adds `engine = "platform"` to every generator block (`InitSubprojectTask.buildGeneratorContent`); JVM projects keep CIO.
An engine name without package makes the generation fail (`require` in `ApiClientConfigurationGenerator`). CIO supports HTTPS only on the JVM.

---

## Public API Checks

The Gradle DSL, the module API and the generated code follow semantic versioning ([STABILITY.md](STABILITY.md)). The Kotlin Gradle plugin
(`abiValidation`) compares them with committed `.api` files:
- `stable-api-convention` (in `convention/`) enables it for `generator`, `generator:config`, `generator:port`, `generator:domain`,
  `gradle-plugin` and `module:kotlin-time-instant`. A module whose public declarations are meant for users must apply it.
- `e2e/build.gradle.kts` enables it for the code generated from several specifications of `generator/src/test/resources/`
  (`apiSpecifications`). Its `linuxX64` target is there for its dump, which contains nullability and default value markers.
- `e2e/settings.gradle.kts` reads only the plugin from `mavenLocal()`: the Kotlin libraries of a local repository can lack
  their Gradle metadata, which breaks the native target.

---

## Quality Gate (SonarCloud)

The project uses SonarCloud for static analysis. The `Litote` quality gate allows **0 issues** and requires 100% of
the security hotspots to be reviewed.

### Running the full quality loop

```bash
./gradlew check jacocoAggregatedReport sonar -Dsonar.branch.name=$(git branch --show-current)
```

Run it from a feature branch. Without `-Dsonar.branch.name`, a local analysis is recorded on `main` in SonarCloud, even for an unmerged commit.

- `check` — compiles + runs all tests + generates per-module JaCoCo `.exec` files
- `jacocoAggregatedReport` — merges all `.exec` into `build/reports/jacoco/jacocoAggregatedReport/jacocoAggregatedReport.xml`
- `sonar` — sends analysis + aggregated coverage to SonarCloud, waits for the result and **fails the build** if the quality gate is not `OK`

`sonar.qualitygate.wait` is set in the root `build.gradle.kts`, so the same check applies to pull requests, `main`,
releases and local runs. In a pull request, the gate is the one of that pull request, and only its conditions on new
code apply: issues on existing code do not fail it. On `main` and for releases, its conditions on overall code apply
too: any open issue or unreviewed hotspot fails the build.

> ⚠️ **MANDATORY before finalizing any task**: `sonar` must exit with `BUILD SUCCESSFUL`.
> If it fails, fix all reported issues before marking the task done.

### Token setup

Add to `~/.gradle/gradle.properties` (never commit):
```
systemProp.sonar.token=<your-token>
```

### Project

- **Project key**: `Litote_openapi-ktor-client-generator`
- **Organization**: `litote`
- **URL**: https://sonarcloud.io/project/overview?id=Litote_openapi-ktor-client-generator

### Coverage notes

- JaCoCo is applied to all modules via `kotlin-convention.gradle.kts`
- The aggregated report covers all sub-modules (including `adapter-parser`, `adapter-renderer`, etc.) which have no direct tests but are exercised by `generator` tests
- `sonar.coverage.jacoco.xmlReportPaths` is set per-subproject to point to the root aggregated report
- Files at the root of `src/main/kotlin/` (e.g. `ApiGenerator.kt`) produce "File not found in project sources" warnings — this is a known Sonar/JaCoCo limitation with the Kotlin "common root omitted" convention; the code analysis is not affected

---

## Client Files — Interface, Factory Function and `Default*` Implementation

Each `XClient.kt` contains, in this order (`ApiClientGenerator.buildClient` / `writeFile`):

1. `public interface XClient` — abstract `suspend` operations **with** KDoc and default parameter values, and all
   nested types (response sealed classes and subclasses, `*Form`, `*FormFile`, inline models of parameters and bodies).
2. `public fun XClient(configuration: ClientConfiguration = defaultClientConfiguration): XClient = DefaultXClient(configuration)`.
3. `public class DefaultXClient(private val configuration: ClientConfiguration = …) : XClient` — `override` operations
   **without** default values (Kotlin forbids redeclaring them), Ktor calls and private parameter serialization helpers.

Rules (`OperationBuilder`):
- `declareOperation` adds the abstract declaration to the interface and returns the builder of the override.
- Nested types are **not** resolvable by simple name from `DefaultXClient` (and KotlinPoet would import a
  `ClassName("", …)` as a default-package class). References from the implementation must be qualified:
  `toTypeName(..., inlineTypeOwner = interfaceClass)` for inline types, `RenderedResponseEntry.className` /
  `ResponseBuildContext.unknownFailureClass` for response classes.
- `ClientFileContext` exposes `clientInterface`, `clientFactory` and `clientClass` (the implementation).
- The snapshot sources (`generator/src/test/resources/snapshots/**`) are compiled with the generator tests, so an
  unresolved reference in generated code fails `compileTestKotlin`.

## Multipart Binary Fields — `Content-Disposition` with `filename`

When a multipart form field has type `string/binary` (i.e. a file upload), the generator:

1. Creates a `*FormFile` data class with three fields: `bytes: ByteArray`, `contentType: ContentType`, `filename: String = "upload"`
2. Uses `Headers.build { }` (not `headersOf`) to set both `ContentType` and `ContentDisposition` headers:

```kotlin
append("file", form.file.bytes, Headers.build {
  append(HttpHeaders.ContentType, form.file.contentType.toString())
  append(HttpHeaders.ContentDisposition, "form-data; name=\"file\"; filename=\"" + form.file.filename.replace("\\", "\\\\").replace("\"", "\\\"") + "\"")
})
```

Key implementation points (`OperationBuilder.kt`):
- `headersClass = ClassName(KTOR_HTTP, "Headers")` — uses `Headers.build { }` closure
- `httpHeadersClass = ClassName(KTOR_HTTP, "HttpHeaders")` — for `ContentType` and `ContentDisposition` constants
- `buildFormFileType()` — generates the `*FormFile` data class with the `filename` field
- `appendFormPart()` — generates the `append(...)` call with `Headers.build { }` block using `indent()/unindent()`

---

## Domain Model — `GenerationSpec` Structure

```mermaid
graph TD
    GS["GenerationSpec"]
    CC["ClientConfigurationSpec"]
    CS["ClientSpec"]
    OS["OperationSpec"]
    OP["OperationParameterSpec"]
    RB["RequestBodySpec"]
    RE["ResponseEntrySpec"]
    RH["ResponseHeaderSpec"]
    IL["ModelSpec (inline)"]
    MS["ModelSpec\n(DataClassSpec | SealedClassSpec\n| EnumSpec | AliasSpec | ObjectSpec | InterfaceSpec)"]
    MP["ModelPropertySpec"]
    DT["DomainTypeSpec\n(PrimitiveSpec | ListTypeSpec | SetTypeSpec\n| MapTypeSpec | ModelReferenceSpec\n| InlineTypeSpec | JsonTypeSpec\n| BinaryTypeSpec)"]

    GS -->|clientConfiguration| CC
    GS -->|clients| CS
    GS -->|models| MS
    CS -->|operations| OS
    OS -->|parameters| OP
    OS -->|requestBody| RB
    OS -->|responses| RE
    OS -->|inlineModels| IL
    MS -->|properties| MP
    IL -->|properties| MP
    MP -->|type| DT
    OP -->|type| DT
    RB -->|type| DT
    RE -->|bodyType| DT
    RE -->|headers| RH
    RH -->|type: PrimitiveSpec| DT
```

**`DomainTypeSpec.ModelReferenceSpec(name)`** is the link between operations/models and named model classes generated in the model package.

**`DomainTypeSpec.BinaryTypeSpec`** renders as `ByteArray` (raw binary response bodies). It references no model.

**Non-object component schemas** (`type: array`, `number`, `integer`, `boolean`, or `string` without `enum`) are
not generated as model classes: `ApiModel.getClassName` replaces every `$ref` to them by their Kotlin type
(`ApiModel.isInlinedSchema`, e.g. `List<List<Double>>`, `Double`). The inline enum of the items of an
array is generated as a model named after the schema. Recursive definitions stop on `JsonElement`.

**Model property defaults**: `propertyDefaultLiteral` (`ParserNames.kt`) converts numeric defaults to the property
type (`default: 25` on a `number` → `25.0`, on a `float` → `25.0F`), like `parameterDefaultValue` does for parameters.
A default of an enum becomes the name of its constant (`enumFieldNames`). A default of an untyped property (`JsonElement`,
e.g. `anyOf` or no `type`) is kept as JSON text and rendered as `JsonPrimitive("auto")`. A default that is not a value of the
type (string on a number, a boolean, a list or a model, unknown enum value, `null` on a non-nullable type) is ignored.

**Schemas that accept any value** (`declareAnySchemas`, `AnySchemas.kt`): the JSON document is rewritten first. An array without `items`
gets an empty item schema, and a boolean schema (`items: true`, OpenAPI 3.1) becomes an empty schema, so both give `JsonElement`.

**Nested references** (`replaceNestedReferences`, `NestedReferences.kt`): the JSON document is rewritten first, so that every other stage only
meets references to components.
- A path item that is only a `$ref` is replaced by its target.
- A reference to a schema nested in the document (`#/components/schemas/Pet/properties/owner`, `#/$defs/Owner` resolved from the
  schemas that contain it) leads to a copy of it, a new component named after its path (`PetOwner`).
- A reference to another nested element (parameter, response…) is replaced by its target.

`checkReferences` (`ReferenceCheck.kt`) runs on the final document: the generation fails when an operation kept by the filter uses a reference
that is not in the document (other file, missing component), with the list of them. The unused ones are ignored.

**Operations of a path item**: read them with `PathItem.operations` (model) or `mapOperations` (JSON, `Operations.kt`), which include `query` and
the `additionalOperations` of OpenAPI 3.2. `OperationBuilder.customMethod` sends the methods that have no Ktor function.

**`in: querystring`** (`replaceQueryStrings`, `QueryStrings.kt`): rewritten as an exploded query parameter, since the OpenAPI library fails on it.

**`allOf` that do not merge objects** (`simplifyCompositions`, `Compositions.kt`): the JSON document is rewritten.
- A schema whose `allOf` only has strings, numbers, arrays… is merged in a single schema. A component schema can also become a reference
  to the only enum of its parts.
- An `allOf` with a single reference, used to add a description or `nullable` to it, becomes an `anyOf` with this reference, read like the
  other nullable unions (`Schema.singleReference`). The component schemas and the variants of a union keep their `allOf`: they have
  their own class.
- The other `allOf` of the properties and the bodies (several references, a reference and `properties`) are still `JsonElement`.

**Large schemas** (`replaceLargeSchemas`, `LargeSchemas.kt`, last stage): a schema whose class would have more than 255 constructor parameters, with
the ones that Kotlin adds, becomes an empty schema (`JsonElement`), and so do the unions that contain it.

**Clients**: `OpenApiSpecificationParser.buildClientSpecs` groups the operations by client name, since several tags can give the same one. The
name of a client is never the one of the implementation of another one (`clientNames`). `operationNames` gives the names of the
operations of a client.

**Schema references** (`normalizeSchemaReferences`, `SchemaReferences.kt`): the JSON document is rewritten before it is decoded.
- The references to a component schema that is only a `$ref` (`"PetAlias": { "$ref": ".../Pet" }`) lead to its final target. No
  model is generated for the alias.
- The references to the `$id` or the `$anchor` of a schema (`resolveSchemaIdentifiers`, `SchemaIdentifiers.kt`) lead to the component. A
  referenced schema that is nested in a component is copied to a new one, named after its anchor (`pet_details_id` → `PetDetailsId`).
- A schema whose name is not a valid class name is renamed: `billing.alert` → `BillingAlert` (`_2` suffix on a clash). So is `Companion` (`CompanionModel`).

**Names** (`String.toKotlinName`): the ASCII characters refused between backticks by the JVM (`.`, `/`, `:`, …) or by Android (`#`, `(`,
space, …) are removed. The other ones are kept (`simple-user` keeps its backticks: render the names with `%N`). It applies to the schemas and to
the `operationId`s (`orgs/update` → `orgsUpdate`). `propertyFieldNames` tells apart the properties of a model with the same
name or JVM getter (`+1` / `-1` → `plus1` / `minus1`). A parameter with a name used by the generated function
(`reservedParameterNames`: `configuration`, `response`, `parameters` in a query…) gets a `Parameter` suffix: add there every new local variable of
the generated functions. The letters of every alphabet are kept: use `replaceNonIdentifierChars` or `sanitizeToIdentifier`, never `[A-Za-z]`.

**Component parameters** (`ApiModel.componentParameters`): the default value of each one is a constant of `ClientConfiguration`,
`PARAMETER_<NAME>_DEFAULT_VALUE`. When several ones with a default have the same `name`, their constants are named after their
key in the components (`variables-per-page` → `PARAMETER_VARIABLES_PER_PAGE_DEFAULT_VALUE`). An operation uses the constant only
for a parameter that it references (compared by identity): an inline parameter keeps its own default value.

**Forms without field** (`buildBodyWithoutForm`): the other media types of the request are used (e.g. JSON), else the operation
has no request body, with a warning when the form accepts undeclared fields (`additionalProperties`, `anyOf`, …).

**String enums of a `oneOf`** (`mergeStringEnums`, `StringEnums.kt`): the JSON document is rewritten before `simplifyNullableVariants`, so that
the inline string enums (or `const`) of a `oneOf` are a single variant. A `oneOf` with only such enums becomes an enum. The referenced
enums are not merged.

**Nullable unions** (`simplifyNullableVariants`, `NullableVariants.kt`; `enum: [null]` and the references to it are first replaced by
`type: "null"`): the JSON document is rewritten before it is decoded (between
`normalizeSchemaReferences` and `declareInlineVariants`), for each `anyOf` / `oneOf` with a single variant other than null.
- An inline variant replaces the union (`type: ["string", "null"]`, or `nullable: true` with OpenAPI 3.0).
- A reference stays in the union: read it with `Schema.singleReference` / `Schema.unionIncludesNull`. `ApiModel.resolveSchema`
  follows it, so a parameter or a form field is serialized like the referenced schema.
- An `anyOf` with several variants other than null is `JsonElement`, unless `anyOfMode` is `SEALED`.

**Unions in an object** (`liftUnionProperties`, `UnionProperties.kt`): the JSON document is rewritten after `simplifyNullableVariants`. The
properties of the variants of a `oneOf` / `anyOf` next to `properties`, or in the `allOf` of a component schema, are declared in the schema,
since its class has no subtypes. A `oneOf` of several references is not changed: it is a sealed interface. A variant that inherits
from the union (`allOf`) does not get the properties of the other variants.

**Properties next to a `oneOf` of several references** (`declareSharedProperties`, `UnionSharedProperties.kt`): the JSON document is
rewritten before `liftUnionProperties`. These properties, and the ones of the `allOf`, are added to the variants that do not declare
them, except the discriminator. A variant only referenced by the union is changed in place, else a new schema `<Owner><Variant>` is
declared, and the mapping of the discriminator leads to it. A union in a property or in items loses its `properties`, so that
`declareSealedUnions` applies.

**Sealed unions** (`declareSealedUnions`, `SealedUnions.kt`): the JSON document is rewritten between `simplifyNullableVariants` and
`declareInlineVariants`, so that the code of the component `oneOf` is reused. The `oneOf` of a property, of items or of map values
becomes a reference to a component schema: the one with the same references (`declaredUnion`), else a new one (`<Owner><Property>`,
`<Op>Request<Property>`, `<Op>ResponseBody<Property>`). With `AnyOfMode.SEALED`, an `anyOf` is processed like a `oneOf`, and also in
the component schemas (it becomes a `oneOf`, or a reference to `<Schema>Value` when it is nullable) and in the bodies
(`<Op>RequestBody`, `<Op>ResponseBody`). A union declared again by a subtype (`allOf`) is replaced by the one of its parent.
`SealedUnions.isSealedUnion` keeps the unions whose variants cannot be told apart: its criteria must stay the same as the ones of
`ApiModel.withSubtypeHints`. Parameters, forms and `text/event-stream` are not changed.

A property that references a nullable component schema (`nullable: true`, `type: ["object", "null"]`) is nullable
(`ApiModel.getClassProperty`).
The items of an array and the values of a map are nullable when null is allowed (`ApiModel.acceptsNull`: `type`, a component schema, or
null in a `oneOf` / `anyOf`), like a required property with such a union. `JsonElement` stays as is, since it holds `JsonNull`,
and so do the arrays of the parameters and of the form fields, where null has no representation (`withoutNullItems`). The body
of a response that references a nullable component schema is not nullable.

**Boolean `additionalProperties`** (`ApiModel.resolveObjectType`): `true` gives `Map<String, JsonElement>`, like an empty
schema; `false` is ignored.

**`properties` with `additionalProperties`** (`buildAdditionalProperties`): `DataClassSpec.additionalProperties` holds a map property,
rendered as the last one of the class, and `knownNames`, the JSON names that are never in the map (declared, `deprecated` or
discriminator of a sealed parent). It is not in `DataClassSpec.properties`. The class has `@KeepGeneratedSerializer` and a nested
`AdditionalPropertiesSerializer`, a `JsonTransformingSerializer` that moves the undeclared properties to the map and back. A
component schema without `properties` that cannot be inlined as a map (subtype of a `oneOf`, …) only has the map; an inline one is
always a `Map`. `discriminatorNames` are removed from the JSON, since kotlinx.serialization < 1.12 rejects them with a strict `Json`.
`liftAdditionalProperties` (`OpenVariants.kt`) rewrites the JSON document first: the `additionalProperties` of the inline variants of a
`oneOf` / `anyOf` next to `properties` are copied to the schema. Only an explicit `additionalProperties` (`true` or a schema) counts, including in the parts of an `allOf`.

**Map component schemas** (`ApiModel.isMapSchema`: an object with `additionalProperties` and no properties nor composition)
are inlined like the non-object schemas: a `$ref` becomes `Map<String, T>`. An inline enum of the values is generated as a
model named after the schema, like the one of the items of an array. The subtypes of a sealed interface and the schemas only
used in `allOf` stay classes.

**Free-form component schemas** (`ApiModel.isFreeFormSchema`: no properties, enum nor `allOf`, e.g. a plain `type: object` or an
`anyOf`) are inlined as `JsonElement`, since an empty class would lose the data. An object with `additionalProperties: false`
is an empty `object`, and so are the free-form subtypes of a sealed interface.

**Inline enums** (`OpenApiSpecificationParser.inlineEnum`): only `string` enums, found through array items and map values.
Every `getClassName(name, schema)` call that can meet one must generate the `EnumSpec` of `inlineEnum(name)`, else the
class does not exist. Placement:
- model property: nested in the model (`Order.Status`);
- interface (`allOf`) property: nested in the interface. The overriding property references it with
  `InlineTypeSpec.owner` (`Base.Status`), even when it redeclares a narrower enum (`ModelPropertySpec.overriding`);
- form field: `<Op>Form<Field>` in the client interface (`<Op>FormFileEnum` for a field named `file`).
  `FormFieldSpec.isEnum` makes `OperationBuilder` send `serialName()`. Every array field, enum or not, sends one value per item;
- request / response body: `<Op>Request`, `<Op>ResponseBody` (or `<Op>Response<status>Body`), like inline objects.

Constant names come from `enumFieldNames(values)`: `String.enumFieldName` (`EMPTY` for `""`, the Unicode name for symbols,
`*` → `ASTERISK`), and distinct names for ambiguous values (`+1` → `PLUS_1`, `-1` → `MINUS_1`, `asc` / `ASC` → `ASC` / `ASC_2`).
Always render them with `%N` (`1d` → `` `1D` ``).

**Required properties with a default value**: `ModelPropertySpec.isRequired` (`required`, neither `readOnly` nor `writeOnly`) makes
`ApiModelGenerator` add `@EncodeDefault` to the properties that are nullable or have a `default`, since `encodeDefaults = false`
would omit them. So does `ModelPropertySpec.isDefaultSent`, for the optional properties with a `default` that identify their class: a constant,
or the discriminator of a sealed parent. The class has an `@OptIn`: the annotation is experimental in kotlinx.serialization 1.9. The default value set by
`defaultEnumValue` (`UnknownEnumValueModule`) is not a value of the spec, so it is never sent.

**Optional nullable properties** (`explicitNull`, off by default): an explicit `null` is sent with the generated type `Optional<T?>`
(`OptionalGenerator`, in the client package of the shared module). `buildModelProperty` sets `ModelPropertySpec.isExplicitNull` for every optional
property that accepts null, then `withExplicitNullInRequests` (`ExplicitNulls.kt`) only keeps it in the models that a request body can contain,
and when all the classes linked by an interface (`allOf`) agree, since an override needs the same type. `Optional.Absent` is never encoded:
`@EncodeDefault(NEVER)`. `OptionalSerializer` has the descriptor of the value, so that `coerceInputValues` still works.

**Inline objects in arrays and maps** (`InlineItems.kt`): `ApiModel.getItemClassName` gives `ClassName("", inlineTypeName(name))`
for them, so every `getClassName(name, schema)` call that can meet one must generate the class of `inlineItemObject()` with the
same name, or replace it with `withoutInlineItems()` (forms, and parameters, whose class comes from `buildAdditionalModel`).
- model property: nested in the model, named after the property;
- request / response body: `<Op>RequestItem`, `<Op>ResponseItem` (or `<Op>Response<status>Item`), see `buildNestedType`;
- component schema (array or map, inlined): a model named after the schema. It is the class of the items, not a subtype of the
  `oneOf` of the schema: `withSubtypeHints` ignores the models of the inlined schemas.

Build the model of any inline object with `buildInlineModel`: a component schema with the same name is not related to it.

**`readOnly` / `writeOnly` properties**: `ApiModel.getClassProperty` makes them nullable even when `required`
(`Schema.isReadOnlyOrWriteOnly` in `SchemaAdapter.kt`), so the renderer gives them a `null` default, not encoded
(`encodeDefaults = false`). `resolveRequiredProperties` drops `writeOnly` names from the `SubtypeHint.requiredSerialNames`
of response `oneOf` subtypes.

**Deprecated elements**: not generated, on purpose (a typed API should not offer what is bound to disappear). Do not generate them
with `@Deprecated`. `ApiModel.pathsByTags` drops the operations, `ApiModel.generatedParameters` the parameters (except the required
ones: always read the parameters of an operation through it), `buildModelProperties` the properties, required or not.

**Optional request bodies**: `RequestBodySpec.isRequired` is false only for an explicit `required: false` (an undeclared
`required` keeps the body mandatory). `OperationBuilder` then declares `request: X? = null` (or `form: XForm? = null`)
and wraps the `setBody` code in `if (<param> != null)`.

**Raw request bodies** (`rawRequestBody`): when no media type is structured (`isRawMediaType`, shared with the responses), the type is
`String` for `text/*` only, else `BinaryTypeSpec`, whatever the schema (it can be absent, as OpenAPI 3.1 recommends).
`contentTypes` only holds the types that can be sent (no range); with several ones, `representations` lets the caller choose.
The schema of a request comes from the media type that is sent: the form, else JSON / YAML, else the first one.

**Spec values in generated code**: never render a value of the spec with `%L` or inside a raw string: use `%S`, `%N` or a
sanitized name. `GeneratedCodeSafetyTest` covers the paths, the defaults and the multipart filename.

### Response media type resolution (`OpenApiSpecificationParser.resolveResponseBody`)

| Declared media type | `ResponseEntrySpec.bodyType` | `ResponseEntrySpec.contentTypes` |
|---|---|---|
| `application/json`, `application/yaml`, `application/x-yaml`, `*/*` with a schema (checked in this order) | schema type, or `BinaryTypeSpec` for a `string/binary` schema | empty |
| same, with an inline `object` schema with `properties` and no `oneOf` | `InlineTypeSpec("<Op>ResponseBody")` (or `<Op>Response<code>Body` when several responses of the operation are inline objects); the model is added to `OperationSpec.inlineModels` and nested in the client interface | empty |
| only `text/*` types | `PrimitiveSpec(STRING)` | normalized types (parameters stripped, lowercase) |
| any other type (`application/octet-stream`, `image/*`, `application/pdf`, …) | `BinaryTypeSpec` (+ a `<op>Streaming` variant reading a `ByteReadChannel`, see below) | normalized types |
| `text/event-stream` | `null` (SSE operation, see `OperationSpec.isSse`) | empty |
| JSON sequence (`application/x-ndjson`, `application/jsonl`, `application/json-seq`, …) with an item schema, without a plain JSON/YAML entry | `ListTypeSpec(item)` + `isJsonSequence` (see JSON sequences below) | the sequence media type |
| `application/*+json` with a schema (e.g. `application/problem+json`), without a plain JSON/YAML entry | schema type (read by the Ktor JSON converter, whose `JsonContentTypeMatcher` accepts `+json`) | empty |
| `*+yaml` without a plain JSON/YAML entry | `null` + "Unknown media type" warning | empty |

`OperationBuilder` emits `accept(ContentType.parse(...))` for the `contentTypes` of success entries, because `ContentNegotiation` only adds `Accept: application/json`.
Bodies are read with `response.body<ByteArray>()` or `response.body<String>()`, which `ContentNegotiation` ignores by default.
A JSON (or YAML) string body is encoded and decoded by the generated code, for the same reason (`JsonStringHelpers.kt`): `json.encodeToString(request)`,
and the private helper `decodeJsonString`, which returns a text without quotes as is (servers often send it with `application/json`).

**Responses without body** (`normalizeResponses`, `Responses.kt`): the JSON document is rewritten before it is decoded, so
that the `204`, `205` and `304` responses of the operations have no `content`, even when they reference a component response. An operation without response gets a `default` one without
`content`.

### Streaming variant of binary operations (`OperationBuilder.buildStreamingOperation`)

- Renderer only: every non-SSE operation with a success entry whose `bodyType` is `BinaryTypeSpec` also gets
  `suspend fun <T> <op>Streaming(..., block: suspend (<Op>StreamingResponse) -> T): T`. No `x-*` extension, no option:
  detection by media type only. JSON sequences also get this variant (see below).
- Types: `ResponseBuilder.buildResponseTypes(..., streaming = true)` with base name `<Op>Streaming`. Binary success bodies
  become `io.ktor.utils.io.ByteReadChannel` (`RenderedResponseEntry.isStreamedBody`); the classes have no `@Serializable`,
  no `@Transient`, no `data` modifier. Other bodies keep their type and are read with `body<T>()`.
- Body: `configuration.client.prepare<Method>(path) { …same request configuration… }.execute { response -> … block(result) }`
  (`bodyAsChannel()` for streamed entries). A `var blockInvoked` guard: exceptions before `block` → `exceptionLogger` +
  `block(UnknownFailure(…, cause = e))`; after → rethrown, so `block` is never invoked twice.

### JSON sequences — NDJSON, JSON Lines, json-seq (`OpenApiSpecificationParser.jsonSequenceItem`)

- Media types: `JSON_SEQUENCE_MEDIA_TYPES` (`application/x-ndjson`, `ndjson`, `jsonl`, `jsonlines`, `x-jsonlines`,
  `json-seq`) and `*+json-seq`. Item schema: `itemSchema` (3.2, `MediaTypeObject.itemSchema` in `SchemaAdapter.kt`), else
  the `items` of an array `schema`, else the `schema` itself. Without schema, the body stays `BinaryTypeSpec`.
- Response: checked after the JSON/YAML schemas, before the raw media types. `ResponseEntrySpec.isJsonSequence = true`,
  `bodyType = ListTypeSpec(item)`, `contentTypes = [media type]` (sent as `Accept`). An inline object item becomes
  `<Op>ResponseItem` (or `<Op>Response<status>Item`) in `OperationSpec.inlineModels`.
- Request: when the **first** media type of the body is a JSON sequence and no plain JSON/YAML media type with a schema is
  declared (in any order, as for responses; otherwise that representation is used), `RequestBodySpec.isJsonSequence = true`,
  `type = ListTypeSpec(item)` (inline item: `<Op>RequestItem`); `OperationBuilder.addJsonSequenceBody` sends a
  `TextContent` with one `json.encodeToString(item) + "\n"` per item (prefixed by RS for `json-seq`).
- Several request representations: `OpenApiSpecificationParser.requestBodyRepresentations` fills
  `RequestBodySpec.representations` (default first) when at least two JSON / YAML / JSON sequence media types without
  inline object schema give the same `type`. `OperationBuilder` then generates the nested enum
  `<Op>RequestContentType(mediaType)` in the interface, a `requestContentType` parameter (not `contentType`, which would
  shadow Ktor's `contentType()`) defaulting to the first constant, and a `when` sending each representation
  (`addRepresentationsBody`).
- `Flow` request overload: when `RequestBodySpec.isJsonSequence`, or one of its `representations` is a JSON sequence,
  `OperationBuilder.buildOperation` adds an overload with the same name whose body parameter is `Flow<Item>` (non-null,
  no `requestContentType`): `declareOperation(..., flowRequestBody = true)`, `RequestBodyContext.flowMediaType`,
  `addJsonSequenceFlowBody` (`ChannelWriterContent`, `writeStringUtf8` + `flush()` per item). Same response types as the
  regular method; the `Streaming` variant has no such overload.
- Rendering: `DefaultXClient` gets a private `inline fun <reified T> decodeJsonSequence(channel): Flow<T>`
  (`JsonSequenceHelpers.kt`, flag `ClientGenerationContext.hasJsonSequenceResponses`), which decodes each non-blank line
  read with Ktor `readLine()`, and/or, for `json-seq` (renderer extension `ResponseEntrySpec.isJsonTextSequence`, from
  `contentTypes`; flag `hasJsonTextSequenceResponses`), `decodeJsonTextSequence`, which splits the lines on RS so a
  record can span several lines. The regular method uses `.toList()`; the streaming variant types the success body `Flow<Item>`
  (`RenderedResponseEntry.jsonSequenceItemTypeName`, `ResponseEntrySpec.isStreamable`).
- `content` maps hold `MediaTypeObjectOrReference` since kotlin-openapi-bindings 0.4: always read them through
  `ApiModel.resolveContent` / `resolveMediaType`, which follow `#/components/mediaTypes/...` references (3.2).
  `ApiModel.allReferences` also collects the `itemSchema` references.

### Server-sent events (`OpenApiSpecificationParser.buildSseEvents`, `SseEventsBuilder.kt`)

- `ClientConfigurationSpec.hasSseOperations` → `install(SSE)` in `defaultHttpClientConfig` (Ktor `sse()` calls
  `plugin(SSE)`, which throws when it is missing).
- `OperationSpec.sseEvents`: one `SseEventSpec(eventName, dataType, isJsonData)` per `oneOf`/`anyOf` variant of the
  `itemSchema` of the `text/event-stream` success response (else one for the whole schema); empty without `itemSchema`.
  `eventName` comes from the `const` (`Schema.constValue`) or single-value `enum` of the `event` property, null for the
  fallback kind. `data` is JSON with a JSON `contentMediaType` + `contentSchema` (`Schema.encodedContentMediaType` /
  `encodedContentSchema` in `SchemaAdapter.kt`), or a non-string schema; else `STRING`. Inline data objects become
  `<Op><EventClass>Data` in `OperationSpec.inlineModels`; `collectDirectRefs` collects the `dataType` refs, and
  `ApiModel.schemaAllReferences` follows `contentSchema` and inline `oneOf`/`anyOf`/`allOf` schemas.
- `sseEventClassNames` (domain, shared by parser and renderer) tells apart the clashing names (`unknown` → `UnknownEvent`), from `sseEventClassName`: `Event` for a single unnamed kind, `Default` for the
  fallback, else the event name in PascalCase.
- Renderer: the `block` method is unchanged; `OperationBuilder.buildTypedSseOperation` adds a non-suspend overload
  returning `Flow<<Op>Event>` (`channelFlow` + `sse(...)` + `incoming.collect` + `send(SseEventTypes.decoding())`), with
  `beginSseCall` shared with the `block` method. `beginSseCall` sets `method = HttpMethod.parse(...)` for a method other
  than `GET` (Ktor `sse()` always sends a `GET`) and sends the request body (`addRequestBodyCode`); the
  `<Op>RequestContentType` enum is built before the SSE branch of `buildOperation`. `SseEventTypes` builds a data class (single unnamed kind) or a sealed
  interface with one data class per kind, plus `Unknown(data: String?)` without fallback kind. Errors are thrown by
  the collection.

### Common response interfaces (`OperationResponseGenerator`, `ResponseBuilder`)

- `ApiClientConfigurationGenerator.render()` also writes `OperationResponse.kt` in `clientPackage` (next to `ClientConfiguration`, so in the global shared subproject in split mode): `OperationResponse<out T>` (`headers`), `OperationResponseSuccess<out T> : OperationResponse<T>` (`body: T`), `OperationResponseFailure<out E>` (`body: E`) and `OperationResponseUnknownFailure` (`statusCode: Int?`, `rawBody: String?`, `cause: Throwable?`). They are `sealed` unless `splitByClient` or `configPackage != clientPackage` (a sealed type requires its implementations in the same module and package), so that a `when` on them is exhaustive; `e2e/src/commonMain/.../OperationResponses.kt` compiles such a `when` without `else`.
- `ResponseBuilder` references them through `OperationResponseTypes(configuration.configPackage)` and builds the sealed class itself (in `buildResponseTypes`), as an `OperationResponse<T>`: `T` is the distinct success body type (`Unit` for a success without body), `Any?` when the success types differ, `Nothing` without success entry.
- Success classes implement `OperationResponseSuccess<T>` with the `T` of the sealed class (a class cannot implement `OperationResponse` with two type arguments), overriding `body` with their own (sub)type. Failure classes implement `OperationResponseFailure<body type or Unit>`, which does not extend `OperationResponse` for the same reason. A response without body gets `override val body: Unit get() = Unit` (not serialized).

### Response headers (`OpenApiSpecificationParser.buildResponseHeaders`)

- Every response class is a `data class` (never an `object`) with `@Transient override val headers: Headers = Headers.Empty`. The sealed base declares `abstract override val headers: Headers` (from `OperationResponse`), and `OperationBuilder` passes `response.headers` in every `when` branch. The exception branch uses the ones of the `receivedResponse` variable, or `Headers.Empty`.
- `*ResponseUnknownFailure(statusCode, headers, rawBody, cause)`: `cause` is null for an undeclared status, `statusCode` is null when no response was received. `OperationBuilder.addFailedCall` renders the exception branch; the private `rawBodyText` helper (`UnknownFailureHelpers.kt`) reads the body as text, up to `STREAMING_RAW_BODY_LIMIT` bytes in the streaming variants.
- `ResponseEntrySpec` groups the responses by body type and success; besides `statusCodes`, it carries `statusRanges`
  (`4` for `4XX`) and `isDefault`. `OpenApiSpecificationParser.parseResponseStatus` parses the keys (other keys are
  ignored with a warning, as are codes outside `100..599`); entries are sorted by precedence (codes, ranges, `default`),
  so successes and failures are **not contiguous** (a `2XX` comes after a `404`). `default` is a success only when
  no code or range is a success. `OperationBuilder.addResponseCases` renders the `when` by precedence: all code branches,
  then `in N00..N99` branches, then `in 200..299` for a success `default`, then `else` (failure `default`, or
  `UnknownFailure`). With a failure `default`, an `in 200..299` / `in 300..399 -> UnknownFailure` branch precedes `else`
  for each of these ranges not declared, so an undeclared 2xx or 3xx is never decoded with the `default` schema.
  `ResponseBuilder.determineClassNameSuffix`: the last success (resp. failure) class keeps the short name, the other ones
  get the status label of their group (`Default` when it holds `default`, else its first code or range: `404`, `4XX`).
  Inline body names use the status of the response (`404`, `4XX`, `Default`).
- `ResponseEntrySpec.headers` holds the declared `responses.<code>.headers` (inline or `$ref` resolved via `ApiModel.resolveHeader` / `componentHeaders`). It is the union over the grouped status codes, deduplicated and sorted case-insensitively by name. `Content-Type` is skipped.
- `ResponseHeaderSpec.type` is **always** a `PrimitiveSpec`: `integer`+`int64` → LONG, `integer` → INT, `number` → DOUBLE, `boolean` → BOOLEAN, anything else → STRING. Headers never reference models, so `ModelUsageAnalyzer` ignores them.
- `ResponseBuilder` renders each header as a nullable computed property (`headers["X"]?.toIntOrNull()`, …). A property name clashing with `body` / `headers` / `statusCode` gets a `Header` suffix.
- Responses declared as `$ref: #/components/responses/...` and request bodies declared as `$ref: #/components/requestBodies/...`
  are resolved, chained references included, by `ApiModel.resolveResponse` / `ApiModel.resolveRequestBody`. Every
  parser access to an operation's responses or request body must go through them (including `allReferences`, so the
  schemas used only by a component response or request body are generated).

### Parameter serialization (`style` / `explode`)

- **Parameters of a path item** (`inlinePathParameters`, `PathParameters.kt`): the JSON document is rewritten before it is decoded,
  so that each operation holds the parameters of its path, before its own ones. A parameter that the operation declares too
  (same name and `in`) is not copied. A path variable without parameter is reported with a warning.
- A parameter is identified by its name **and** its location. `OpenApiSpecificationParser.uniqueParameterNames` adds the location to
  the Kotlin name of a parameter when a previous one has it (`idQuery`); its inline type has the same name (`KindQuery`).
- `OperationParameterSpec` carries `location` (incl. `COOKIE`), `style: ParameterStyleSpec`, `explode` and `isObject`.
  The parser always stores **resolved** values: OpenAPI defaults when undeclared (`FORM` + `explode=true` for query/cookie,
  `SIMPLE` + `explode=false` for path/header). The domain constructor has the same defaults.
- `OpenApiSpecificationParser.resolveParameterStyle` falls back to the location default with a `logger.warn` for
  `matrix`/`label` (parsed as `ApiParameterStyle` in `SchemaAdapter.kt`), `deepObject`/`spaceDelimited`/`pipeDelimited`
  outside query or on a scalar. Cookie arrays/objects are always `explode=false`.
- `isObject` is true only for a map or a resolved schema with declared `properties` (inline or `$ref`), never for free-form
  objects, whose Kotlin type is `JsonElement` and whose value can be any JSON.
- Read the schema of a parameter with `ApiModel.parameterSchema`: it can be in its JSON `content`. The parameter is then sent with
  `json.encodeToString` (`OperationParameterSpec.isJson`, tested before the other kinds), and `style` / `explode` are ignored.
- A parameter (or the items of an array) that is neither an object, an enum nor a primitive (`OperationParameterSpec.isJsonValue`:
  `JsonElement`, sealed interface, list of models) is sent from its JSON form with `toParameterValues`, never with `toString()`,
  which would quote the strings.
- `OperationBuilder` renders query arrays with `parameters.appendAll` (exploded form) or `joinToString(",", " ", "|")`.
  Objects are flattened **at runtime** from `configuration.json.encodeToJsonElement(value)` through private helpers
  (`appendExplodedObject`, `appendDeepObject`, `toDelimitedString`, `toParameterValues`) generated as members of each client
  class that needs them (`ClientGenerationContext.parameterHelpers` → `buildParameterSerializationHelpers`). Members, not
  `ClientConfiguration` functions, so split-by-client subprojects need no shared helper.
- A `deepObject` array is sent as `name[]`, and its nested objects as `name[0][key]` (`appendDeepObject`): not defined by OpenAPI.
- **Form fields** use the same helpers: `FormFieldSpec.style` / `explode` come from the `encoding` of a URL-encoded form
  (`EncodingProperty.formStyle`, null when undeclared; ignored for multipart, as OpenAPI requires). A field that can hold objects
  (`FormFieldSpec.isStructured`: model, map, `JsonElement`, or a list of them) is always sent from its JSON form
  (`PARAMETER_VALUES`, or `MULTIPART_JSON` for JSON parts), never with `toString()`.
- Cookies use Ktor `cookie(name, value)`. Path parameters use the `simple` style only.
- Inline parameter models (`OperationParameterSpec.additionalModel`) are kept **only** when they are an `EnumSpec` or a
  `DataClassSpec` (object with properties); the parameter is then typed with the nested `InlineTypeSpec` (e.g. `Filter`).
  Primitive arrays, `$ref` items and free-form objects get no inline model.
- `isEnumReference` marks a `$ref` to a named enum (scalar or array items): `isEnum` / `isEnumArray` include it, so
  the value is sent with `serialName()` like inline enums (every generated enum has `serialName()`).
- `ApiModel.Operation.allReferences()` collects `$ref`s from parameter `schema`s, so models referenced only by a
  parameter are generated.

---

## allOf with `$ref` — Interface Generation

See [CONTRIBUTING.md — allOf-only schemas → Kotlin interface](CONTRIBUTING.md#allof-only-schemas--kotlin-interface).
Always read the merged properties of a schema through `ApiModel.allOfParts`, which follows the `allOf` of its parts.

> ⚠️ **`ModelUsageAnalyzer.kt` — `collectModelRefs(DataClassSpec)` maintenance rule**
>
> Every relationship stored in `DataClassSpec` that points to another named model **must** be listed in `collectModelRefs(DataClassSpec)` (in `ModelUsageAnalyzer.kt`). If a new field referencing another model is added to `DataClassSpec`, add it here too — otherwise the referenced model will have an empty client set, be treated as an orphan, and never generated in split-by-client mode, causing "Unresolved reference" compile errors.
>
> Current relationships collected:
> - `sealedParentNames` — the sealed interfaces this data class implements (one per `oneOf`)
> - `interfaceParentNames` — the interfaces this data class implements (via `allOf $ref`); `InterfaceSpec` has the same field
>   for the interfaces that it extends
> - property types (via `collectModelRefs(DomainTypeSpec)`), including the one of `additionalProperties`
> - nested model types inside properties
>
> `collectDirectRefs(ClientSpec)` also collects the refs of inline parameter models (`OperationParameterSpec.additionalModel`)
> and of operation inline models (`OperationSpec.inlineModels`: inline request and response bodies).

---

## `oneOf` — Sealed Interfaces

See [CONTRIBUTING.md — Response oneOf — Polymorphic Sealed Interfaces](CONTRIBUTING.md#response-oneof--polymorphic-sealed-interfaces).

`ModelSpec.SealedClassSpec` is rendered as a `sealed interface`, so that a schema can be in several `oneOf`
(`sealedParentNames` of `DataClassSpec` / `ObjectSpec`, from `ApiModel.sealedSubTypes`).
`ApiModel.resolveMultiRefUnionType` chooses the type of an inline `oneOf` among the generated parents with the same subtypes: a
component schema with a discriminator when the `oneOf` also has one, else the parent generated for the operation, else a component
schema, preferably without discriminator. A component schema that no operation uses is not generated: without other parent, the type
is `JsonElement`.

`ApiModel.withSubtypeHints` (`SealedModels.kt`) chooses the serializer of each sealed interface:
- no discriminator (requests, responses and component schemas): `JsonContentPolymorphicSerializer`, which selects the subtype from
  its required properties, and from their value when only one is allowed (`SubtypeHint.constantValues`). A `required` name that is
  deprecated or not declared in `properties` is ignored when such a constant, refused by the other subtypes, is enough to select the
  subtype. When several
  subtypes can match (`ApiModelGenerator.hasAmbiguousSubtypes`), the one that declares the most properties of the JSON is selected
  (`SubtypeHint.serialNames`). The kind of the properties, or of the items of the arrays, that several subtypes declare with different
  kinds is also checked (`SubtypeHint.propertyKinds` / `itemKinds`, from `withDistinctiveKinds`; rendered with the private `hasKind` /
  `hasItemKind` functions of the companion). A `oneOf` in a `oneOf` is replaced by its own subtypes;
- discriminator declared as a property by all the subtypes: same serializer, which reads the value of the property
  (`SubtypeHint.discriminatorValues`). The polymorphic serializer of kotlinx.serialization would fail when encoding, because
  of the property with the name of the discriminator. A `oneOf` in the `oneOf` is also replaced by its subtypes
  (`leafDiscriminatorValues`), and the subtypes with the same value are told apart as without discriminator.
  So are the subtypes that do not require the discriminator, when it is absent or null;
- else `subtypeHints` is null: `@JsonClassDiscriminator`, with the name of the schema when the mapping does not give the value.

The discriminator of an inline response `oneOf` is ignored: the subtype is selected from its required properties.

A referenced variant that is not an object (array, string, enum, number, boolean) cannot implement the interface:
`SealedClassSpec.valueSubtypes` (`ValueSubtypeSpec`) wraps it in a `value class` nested in the interface, transparent in the JSON
and selected from the kind of JSON value (`JsonValueKind`), of the first item for several arrays (`itemKind`), and from the values of the
enum for several strings (`values`). An integer and a number are told apart by the value (`longOrNull` or `intOrNull`); in a property,
such a union stays `JsonElement`. It is ignored when the `oneOf` has a discriminator. Its name does not repeat the name of the interface (`Choice.Mode` for `ChoiceMode`), see `valueClassName`.

**Inline variants** (`declareInlineVariants`, `InlineVariants.kt`): the JSON document is rewritten before it is decoded (after
`normalizeSchemaReferences`), so that the `oneOf` of the component schemas and of the bodies only contain references. Each
inline variant becomes a component schema (`<Owner><Title | constant | required property | Object | ArrayValue…>`).
- A `oneOf` next to `properties`, whose variants only restrict them (e.g. `required`), is removed.
- It does not change when a variant is not supported (null, free-form, nested `oneOf` / `anyOf`), nor in parameters and
  forms: `resolveNullableOrUnionType` gives `JsonElement` for every remaining `oneOf` with an inline variant other than null.

Key classes: `SubtypeHint` (domain), `ApiModel.responseSealedParents`, `ApiModelGenerator.buildPolymorphicSerializerCompanion`.

`ApiModel.requestBodySealedParents` / `responseSealedParents` only consider the operations kept by `operationFilter`
(`ApiModel.filteredOperations`): the `<Op>Request` / `<Op>Response` sealed interfaces of a filtered-out operation are not
generated, since their subtypes would not be either.

---

## Version Constants for initApiClientSubproject gradle task

Generated at build time from `gradle/libs.versions.toml` into `gradle-plugin/build/generated/kotlin/PluginVersion.kt`.
**Do not edit `PluginVersion.kt` manually** — it is overwritten on every build.

Constants generated:
- `DEFAULT_KOTLIN_VERSION`
- `DEFAULT_KTOR_VERSION`
- `DEFAULT_COROUTINES_VERSION`
- `DEFAULT_SERIALIZATION_VERSION`
- `PLUGIN_VERSION`

### Extra dependencies, KMP targets and plugins in generated build scripts

`InitSubprojectExtension` (and `InitSubprojectTask`) expose three generic list properties:
- `additionalDependencies: ListProperty<String>` — each entry is a `group:artifact:version` coordinate
  added as an `implementation(...)` entry in all generated `build.gradle.kts` files.
- `additionalTargets: ListProperty<String>` — each entry is a raw Kotlin DSL expression (e.g.
  `"js(IR) { browser() }"`) added inside the `kotlin { }` block when `multiplatform = true`.
- `additionalPlugins: ListProperty<String>` — each entry is a raw Kotlin DSL expression added inside the `plugins { }` block
  (e.g. the Android plugin, which the `android { }` target needs).

Example — adding `kotlin-logging` for use with `LoggingKotlinModule`:
```kotlin
apiClientGenerator {
    initSubproject {
        multiplatform.set(true)
        generatorConfigExtra.set("""modulesIds = setOf("LoggingKotlinModule")""")
        additionalDependencies.add("io.github.oshai:kotlin-logging:<version>")
    }
}
```

---

## CI / CD

See [CONTRIBUTING.md — CI / CD](CONTRIBUTING.md#ci--cd) for the full workflow documentation, release flow, secrets, and Conventional Commits rules.
