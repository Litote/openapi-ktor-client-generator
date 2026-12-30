# API stability

From version 1.0.0, this project follows [semantic versioning](https://semver.org/) for three APIs. A breaking change of any of
them requires a new major version.

| API | What it contains |
|---|---|
| Gradle plugin | The `apiClientGenerator { }` DSL, the `generate<Name>` and `initApiClientSubproject` tasks and their `-P` options |
| Modules | `ApiGeneratorModule` and the types it uses, `ApiGeneratorConfiguration`, the functions of `ApiGenerator.kt`, the IDs and options of the built-in modules |
| Generated code | The public declarations generated for a given specification and configuration, and the requests they send |

Before 1.0.0, a minor version can contain breaking changes. The [changelog](CHANGELOG.md) lists them.

## What is a breaking change

A change is breaking when code that compiles and works with a version no longer does with the next one. For the generated code, the
comparison is made with the same specification and the same configuration. Examples:

- removing or renaming a DSL property, a generated class, function, property or parameter;
- changing the type or the nullability of a generated property, or the default value of an option;
- adding an abstract function to a generated client interface, since applications can implement it in their tests.

A better support of an OpenAPI construct that changes existing declarations is therefore breaking. In a minor version, it must be
enabled by an option that is off by default.

A change of the specification is not a change of the generator. In particular, an element that becomes `deprecated` in the
specification is removed from the generated code (see [Deprecated elements](ADVANCED_USAGE.md#deprecated-elements)).

## What can change in a minor or patch version

- **New declarations**: classes, extension functions, and parameters with a default value placed so that existing calls still compile.
- **Generated code that could not work**: a fix can change declarations that did not compile, or operations that always failed.
- **Specification types used by the modules** (`org.litote.openapi.ktor.client.generator.domain`): new properties with a default value,
  new enum constants and new subtypes. Use named arguments and an `else` branch, and compile a published module again when you update the
  generator.
- **Generated function bodies, `private` declarations, KDoc and formatting**.
- **[Minimum versions](README.md#prerequisites)** of Kotlin, Ktor, Gradle and the other dependencies. The changelog lists these changes.

## What is not covered

- The `shared`, `generator:application` and `generator:adapter-*` artifacts, which are internal even though they are published.
- The `internal` declarations, and the content of the `.generated-files-*.txt` files.
- `main-SNAPSHOT` versions.
