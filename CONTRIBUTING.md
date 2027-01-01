# Contributing

## Prerequisites

- JDK 17+
- Gradle 9+
- For `e2e-split` only: an Android SDK, given by `ANDROID_HOME` or by `sdk.dir` in `e2e-split/local.properties`

## Quick Reference

```bash
# MANDATORY after every code change:
./gradlew formatKotlin && ./gradlew check

# Run specific tests:
./gradlew :generator:test
./gradlew :generator:test --tests "*.ParsingTests"

# E2E testing (separate projects):
./gradlew publishToMavenLocal
cd e2e && ./gradlew build
# Split-by-client E2E:
cd e2e-split && ./gradlew initApiClientSubproject -PopenApiFile=src/main/openapi/sample.json -PsplitByClient=true -PbasePackage=org.litote.sample -PsplitGranularity=BY_TAG_AND_OPERATION -PsharedModelGranularity=SHARED_PER_GROUP -PsubprojectRootDirectory=client
cd e2e-split && ./gradlew build

# Debug:
./gradlew build --info
```

## Coding conventions

Follow [official kotlin conventions](https://kotlinlang.org/docs/coding-conventions.html)

## Commit signing

All commits merged into `main` **must be signed**. The repository enforces this via branch protection rules.

See [Signing commits](https://docs.github.com/en/authentication/managing-commit-signature-verification/signing-commits)


## Conventional Commits

All PR titles **must** follow the [Conventional Commits](https://www.conventionalcommits.org/) specification.
This is enforced automatically via `amannn/action-semantic-pull-request` in `ci.yml`.

### Branch naming

PR branches should mirror the PR title using the same Conventional Commits type as prefix:

```
<type>/<short-kebab-description>

# Examples:
feat/yaml-content-type-support
fix/enum-null-value-parsing
chore/update-ktor-version
docs/contributing-branch-naming
refactor/split-renderer-module
```

Use the same types as for PR titles (`feat`, `fix`, `perf`, `chore`, `docs`, `test`, `refactor`, `ci`).
The description should be short, lowercase, and hyphen-separated.

| Type | Version bump | When to use |
|------|-------------|-------------|
| `feat:` | Minor (`0.3.0` → `0.4.0`) | New user-facing feature |
| `fix:` | Patch (`0.3.0` → `0.3.1`) | Bug fix |
| `perf:` | Patch | Performance improvement |
| `feat!:` / `BREAKING CHANGE:` | Major (`0.3.0` → `1.0.0`) | Breaking API change |
| `chore:`, `docs:`, `test:`, `refactor:`, `ci:` | No release | Internal changes |

> **Note:** While the major version is `0`, `feat:` commits bump the minor version (not major). This is controlled by `bump-minor-pre-major: true` in `release-please-config.json`.


## Public API checks

[STABILITY.md](STABILITY.md) defines the APIs that follow semantic versioning. Their public declarations are committed in `.api` files,
and a build fails when they differ:

| API | Files | Checked by | Updated by |
|---|---|---|---|
| Gradle plugin and modules | `<module>/api/*.api` of the modules using `stable-api-convention` | `./gradlew check` | `./gradlew updateKotlinAbi` |
| Generated code | `e2e/api/*.api` (code generated from the specifications listed in `e2e/build.gradle.kts`) | `./gradlew build` in `e2e/` | `./gradlew updateKotlinAbi` in `e2e/`, after `./gradlew publishToMavenLocal` |

Review the difference before committing it. A removed or changed line usually is a breaking change, which needs a `!` in the PR title.
An added line can be one too: an abstract function of an interface, for example.

These files contain neither the parameter names nor the values of the defaults, nor the requests sent: check them in the snapshots of
the generator tests. When a feature adds a kind of declaration to the generated code, add its specification to `e2e/build.gradle.kts`.

### Directory structure mirrors package structure

Each **Gradle module** defines its own root package. Following the [Kotlin recommendation](https://kotlinlang.org/docs/coding-conventions.html#directory-structure), the module's root package is the *common root package* and is omitted from the directory path — all source files live directly under `src/main/kotlin/`.

| Module | Root package | Source files location |
|---|---|---|
| `generator:domain` | `org.litote.openapi.ktor.client.generator.domain` | `src/main/kotlin/` |
| `generator:port` | `org.litote.openapi.ktor.client.generator.port` | `src/main/kotlin/` |
| `generator:adapter-renderer` | `org.litote.openapi.ktor.client.generator.adapter.renderer` | `src/main/kotlin/` |
| `gradle-plugin` | `org.litote.openapi.ktor.client.generator.plugin` | `src/main/kotlin/` |
| `shared` | `org.litote.openapi.ktor.client.generator.shared` | `src/main/kotlin/` |

Sub-packages within a module are reflected as subdirectories only if the module itself contains files from multiple packages.

### [Choose good names](https://kotlinlang.org/docs/coding-conventions.html#choose-good-names) for classes

- do not suffix names with `Impl` or `ImplBase`, or `Util`
- use `Api` prefix for interfaces
- use `Client` prefix for client classes
- use `Configuration` prefix for configuration classes
- use `Spec` prefix for domain types
- use `Builder` suffix for builders
- use `Converter` suffix for converters
- use `Generator` suffix for generators
- use `Parser` suffix for parsers
- use `Renderer` suffix for renderers
- for Util classes prefer `Files.kt` to `FileUtils.kt`

### Prefer top-level function to stateless object declaration

### Be consistent

If you use Spec suffix for domain types, use it for all domain types

---

## Module Architecture

```
shared/                         → Shared abstractions (utilities)
generator/                      → Composition root — wires all sub-modules together
  generator:domain              → Pure domain model (zero external dependencies)
  generator:port                → Port interfaces (inward & outward contracts)
  generator:config              → Public API types (ApiGeneratorConfiguration, ApiGeneratorModule, GenerationResult)
  generator:application         → Orchestration services (no adapter imports)
  generator:adapter-writer      → File system writer adapter
  generator:adapter-parser      → OpenAPI specification parser adapter
  generator:adapter-renderer    → Kotlin/KotlinPoet code renderer adapter
gradle-plugin/                  → Gradle integration (GeneratorPlugin, tasks)
module/unknown-enum-value/      → Handles unmapped enum values
module/logging-sl4j/            → SLF4J logging in generated clients
module/logging-kotlin/          → kotlin-logging (oshai) logging in generated clients
convention/                     → Build convention plugins
e2e/                            → End-to-end tests (separate Gradle project)
e2e-split/                      → End-to-end KMP and project generation tests (separate Gradle project)
```
---


## Generator Architecture

The `generator` module follows a **hexagonal architecture** (ports & adapters) enforced by
Gradle sub-module boundaries.

### Gradle Dependency Graph (enforced at compile time)

```mermaid
graph TD
    shared[":shared"]
    domain["generator:domain"]
    port["generator:port"]
    config["generator:config"]
    app["generator:application"]
    writer["generator:adapter-writer"]
    parser["generator:adapter-parser"]
    renderer["generator:adapter-renderer"]
    root["generator (root)"]

    domain --> shared
    port --> domain
    config --> domain
    config --> port
    app --> domain
    app --> port
    writer --> domain
    writer --> port
    parser --> domain
    parser --> port
    parser --> config
    renderer --> domain
    renderer --> port
    renderer --> config
    renderer --> writer
    root --> config
    root --> app
    root --> parser
    root --> renderer
    root --> writer
```

**Boundary Rules:**
- Do NOT move classes between modules
- Do NOT introduce cross-module circular dependencies
- Respect the Gradle dependency graph above — violations cause **compile errors**

### Sub-module Contents

| Sub-module | Root package | Key classes |
|---|---|---|
| `generator:domain` | `*.domain` | `GenerationSpec`, `ClientSpec`, `ModelSpec`, all domain `*Spec` types |
| `generator:port` | `*.port` | `ApiSpecificationParser`, `ApiClientRenderer`, `ApiModelRenderer`, `ApiConfigurationRenderer`, `ApiFileSystemWriter`, `Api*GeneratorConfig` interfaces |
| `generator:config` | `*.generator` | `ApiGeneratorConfiguration`, `ApiGeneratorModule`, `GenerationResult`, `SplitGranularity`, `SharedModelGranularity` |
| `generator:application` | `*.application` | `GenerateCodeService`, `GenerationSpecPartitioner` |
| `generator:adapter-writer` | `*.adapter.writer` | `KotlinPoetFileWriter` |
| `generator:adapter-parser` | `*.adapter.parser` | `OpenApiSpecificationParser`, `ApiModel`, `TypeNameConverter`, helpers |
| `generator:adapter-renderer` | `*.adapter.renderer` | `ApiClientGenerator`, `ApiModelGenerator`, `ApiClientConfigurationGenerator`, builders, helpers |
| `generator` (root) | `*.generator` | `ApiGenerator.kt` — the only file that imports all layers |

### Key Architectural Invariants (Gradle-enforced)

- **`generator:domain`** compiles with **zero** KotlinPoet / OpenAPI bindings / Ktor / I/O dependencies
- **`generator:port`** depends only on `generator:domain` — no `ApiGeneratorConfiguration` in port interfaces
- **`generator:application`** cannot see adapter classes (not in its dependency graph)
- **`generator:adapter-parser`** cannot see renderer code (no `generator:adapter-renderer` dep)
- **`generator:adapter-renderer`** cannot see parser code (no `generator:adapter-parser` dep)
- The composition root `generator` is the **only** module that can wire all layers together


### `ApiSpecificationParser` Port Design

`ApiSpecificationParser.parse(operationFilter)` receives **only** a domain-typed filter.
The full `ApiGeneratorConfiguration` is injected into `OpenApiSpecificationParser` at
**construction time** in the composition root, keeping the port free of config types.

```
ApiGenerator.kt (root)
  └─► OpenApiSpecificationParser(configuration)  ← adapter-parser
        .parse(configuration.operationFilter)     ← port method (no ApiGeneratorConfiguration here)
```


## Core Components Reference

| Component | Responsibility |
|-----------|----------------|
| `ApiClientConfigurationGenerator` | Generates `ClientConfiguration.kt` and (if YAML) `YamlContentConverter.kt` |
| `YamlContentConverterGenerator`   | Generates `YamlContentConverter.kt` — bridges YAML ↔ JSON via SnakeYAML |
| `OperationBuilder`                | Builds per-operation methods with correct `contentType()` headers and multipart form encoding |

## allOf with $ref — Property Flattening

When a schema uses `allOf` containing `$ref` entries, the parser resolves the referenced schemas
and merges their properties into the current schema (property flattening):

```json
"TextStatus": {
  "allOf": [
    { "$ref": "#/components/schemas/BaseStatus" },
    { "type": "object", "required": ["status"], "properties": { "status": { "type": "string" } } }
  ]
}
```

Generates a `TextStatus` data class that includes both its own properties **and** all properties
from `BaseStatus`. If `TextStatus` is also in a `oneOf` (e.g. of a request body), it implements the sealed
interface of this `oneOf` too.

### allOf-only schemas → Kotlin `interface`

A schema referenced **exclusively via `allOf`** in other schemas (never as a standalone type, property, `oneOf` member,
items of an array, values of a map, or request/response body, at any depth) is generated as a Kotlin `interface` instead of a `data class`.
This preserves the composition relationship. The implementing classes can also implement the sealed interfaces of `oneOf`.

- Detection: `ApiModel.allOfOnlySchemas` (set difference of the `allOf` refs minus the refs used as a type, collected recursively by `schemaAllReferences`)
- Domain: `ModelSpec.InterfaceSpec`
- Renderer: `ApiModelGenerator.buildInterfaceClass`
- Implementing classes gain `interfaceParentNames`, and inherited properties get `isOverride = true`
- The parts of an `allOf` can also have an `allOf` (`ApiModel.allOfParts`): the class has the properties of every level, and an interface
  extends the ones of its own `allOf` (`interface Middle : Base`), with only the properties that it adds or declares again

Example result for `BaseStatus` (allOf-only) and `TextStatus`:
```kotlin
public interface BaseStatus { val language: String?; val sensitive: Boolean? }
@Serializable
public data class TextStatus(
    override val language: String? = null,
    override val sensitive: Boolean? = false,
    val status: String,
) : CreateStatusRequest, BaseStatus
```

---

## Response `oneOf` — Polymorphic Sealed Interfaces

When an operation response body contains an inline `oneOf` with 2+ entries, the generator synthesises
a virtual sealed interface `{OperationId}Response`:

- The sealed interface is created, and each `$ref` subtype implements it. A schema used in several `oneOf` implements the
  interface of each one (`sealedParentNames`)
- A `JsonContentPolymorphicSerializer` companion object is generated to select the correct subtype at runtime by inspecting which required JSON properties are present

### Detection

`ApiModel.responseSealedParents` scans all operations and collects response bodies with inline `oneOf` with 2+ refs.
The map key is the synthesised sealed interface name (e.g. `createStatus` → `CreateStatusResponse`).
The variants declared inline are turned into component schemas before (`InlineVariants.kt`), so they are refs too.

### Subtype selection logic

The companion `selectDeserializer` checks subtypes in descending order of required property count.
The first subtype whose entire `required` list is present in the JSON keys is selected; the last subtype is the fallback:

```kotlin
@Serializable(with = CreateStatusResponse.Companion::class)
sealed interface CreateStatusResponse {
    companion object : JsonContentPolymorphicSerializer<CreateStatusResponse>(CreateStatusResponse::class) {
        override fun selectDeserializer(element: JsonElement): DeserializationStrategy<CreateStatusResponse> {
            val keys = (element as? JsonObject)?.keys ?: emptySet()
            return when {
                listOf("account", "content", ...).all { it in keys } -> Status.serializer()
                else -> ScheduledStatus.serializer()
            }
        }
    }
}
```

When the JSON of a subtype can also have all the required properties of a previous one (`hasAmbiguousSubtypes`), this rule would
lose data. The serializer then selects, among the subtypes whose required properties are present, the one that declares the most
properties of the JSON (`SubtypeHint.serialNames`):

```kotlin
val candidates = listOfNotNull<Pair<DeserializationStrategy<CreateStatusRequest>, Set<String>>>(
    (TextStatus.serializer() to setOf("status", "language")).takeIf { listOf("status").all { it in keys } },
    (MediaStatus.serializer() to setOf("status", "language", "media_ids")).takeIf { listOf("media_ids").all { it in keys } },
)
return candidates.maxByOrNull { candidate -> candidate.second.count { it in keys } }?.first ?: MediaStatus.serializer()
```

The same serializer is used for the `oneOf` of request bodies and component schemas. When all the subtypes declare the
discriminator as a property, its value selects the subtype. A `oneOf` in this `oneOf` is replaced by its own subtypes, and the subtypes with
the same value are told apart from their properties.

A referenced variant that is not an object, such as an array, is wrapped in a `value class` nested in the sealed interface:

```kotlin
public value class ContentDirectory(public val value: List<ContentFile>) : GetContentResponse
```

It is selected from the kind of JSON value. Several arrays are told apart by the kind of their first item.

### Domain

- `SubtypeHint` — carries, for each subtype, its required property names, the value of the ones that only accept one, the
  names of all its properties and the values of the discriminator
- `ModelSpec.SealedClassSpec.subtypeHints: List<SubtypeHint>?` — when non-null, triggers companion generation

---

## YAML Support

When an OpenAPI spec contains `application/yaml` or `application/x-yaml` content types (in request bodies or responses),
the generator automatically:

1. Sets `ClientConfigurationSpec.hasYamlContentType = true` (detected in `OpenApiSpecificationParser`)
2. Generates `YamlContentConverter.kt` in the client package (`YamlContentConverterGenerator`)
3. Registers the converter in `ContentNegotiation` for both YAML content types (`ApiClientConfigurationGenerator`)
4. Sets `contentType(ContentType("application", "yaml"))` on operations with YAML request bodies (`OperationBuilder`)

The `YamlContentConverter` bridges YAML ↔ `kotlinx.serialization` via SnakeYAML:
- **Deserialize**: YAML bytes → SnakeYAML `Map/List` → `JsonElement` → `kotlinx.serialization`
- **Serialize**: `kotlinx.serialization` JSON string → SnakeYAML → YAML bytes

Users must add `org.yaml:snakeyaml` to their project dependencies when YAML endpoints are used.

---

## Update dependencies

ALWAYS use version catalog for dependencies version management.

```bash
# 1. Update version catalog to latest available versions
./gradlew versionCatalogUpdate

# 2. Regenerate dependency verification metadata (MANDATORY after any dependency change)
./gradlew updateVerificationMetadata
```

> ⚠️ **Always run `updateVerificationMetadata` after any dependency upgrade.**
> Skipping this step causes `Dependency verification failed` errors in IntelliJ and for other contributors.

The `updateVerificationMetadata` task rewrites `gradle/verification-metadata.xml` with fresh SHA-256
checksums for all resolved artifacts. It preserves the `trusted-artifacts` rules (sources JARs,
javadoc JARs, `.pom`, `.module` files) which are IDE-only and exempt from checksum verification.

---

## CI / CD

The main GitHub Actions workflows are defined under `.github/workflows/`:

| Workflow | Trigger | What it does |
|---|---|---|
| `ci.yml` | Pull request → `main` | PR title (Conventional Commits), runs tests + Jacoco + SonarCloud PR analysis + quality gate |
| `ci.yml` | Push → `main` | Same as above (branch analysis) + deploys SNAPSHOT to Maven Central, except on a Dependabot commit |
| `release-please.yml` | Push → `main` | Runs release-please: creates/updates the Release PR (CHANGELOG + manifest bump), then creates the GitHub Release + tag when the Release PR is merged. On release created, chains to the `publish` job |
| `release-please.yml` (`publish` job) | After release-please creates a release (or `workflow_dispatch`) | Checks out tag, sets `VERSION_NAME` locally, runs full QA, publishes to Maven Central + Gradle Plugin Portal (no commit) |
| `dependabot-auto-merge.yml` | Dependabot PR opened or reopened → `main` | For minor and patch Gradle updates, except the Gradle plugins and the build tools listed in the workflow, approves the PR and enables squash auto-merge with the GitHub App token. GitHub merges once the required checks pass. Major and `github-actions` updates stay manual |
| `dependabot-gradle-verification.yml` | Dependabot PR on the version catalog or the wrapper → `main` | Regenerates `gradle/verification-metadata.xml` and commits it to the PR branch |
| `dependabot-yarn-lock.yml` | Dependabot PR on the version catalog → `main` | Regenerates the `e2e-split` yarn locks and commits them to the PR branch. Like the previous workflow, it runs the build in a job with no secret and no write access, because a version bump changes the code that the build runs. A second job, which runs no build, commits the result with the GitHub App token |

### Release flow (automated)

```
feat/fix commit merged → main
        ↓
release-please.yml analyses commits
        ↓
Creates / updates the "Release PR"
(CHANGELOG.md update + manifest bump)
        ↓
Release PR merged
        ↓
release-please creates tag vX.Y.Z + GitHub Release
        ↓
publish job triggers (release_created=true)
→ Checks out tag, sets VERSION_NAME=X.Y.Z locally
→ Full QA → Maven Central → Gradle Plugin Portal
(no commit — version lives only in the tag)
```

### Triggering a release

Releases are **fully automated**. Merge PRs with Conventional Commits titles to `main`.
release-please accumulates commits and creates a Release PR. Merge the Release PR to trigger the release.

