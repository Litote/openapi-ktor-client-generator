package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.litote.openapi.ktor.client.generator.AnyOfMode
import org.litote.openapi.ktor.client.generator.ApiGeneratorConfiguration
import org.litote.openapi.ktor.client.generator.ApiGeneratorModule
import org.litote.openapi.ktor.client.generator.ApiGeneratorModule.Companion.getModule
import org.litote.openapi.ktor.client.generator.GenerationResult
import org.litote.openapi.ktor.client.generator.SharedModelGranularity
import org.litote.openapi.ktor.client.generator.SplitGranularity
import org.litote.openapi.ktor.client.generator.generate
import org.litote.openapi.ktor.client.generator.parseSharedClientGroups

@CacheableTask
public abstract class GenerateTask : DefaultTask() {
    /**
     * OpenAPI3 specification file (json).
     */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    public abstract val openApiFile: RegularFileProperty

    /**
     * Where generated code will be written.
     */
    @get:OutputDirectory
    public abstract val outputDirectory: DirectoryProperty

    /**
     * Base package of generated classes.
     */
    @get:Input
    public abstract val basePackage: Property<String>

    /**
     * List of allowed paths to generate code for. If empty, all paths will be generated.
     */
    @get:Input
    public abstract val allowedPaths: SetProperty<String>

    /**
     * List of allowed additional modules used to generate code.
     */
    @get:Input
    public abstract val modulesIds: SetProperty<String>

    /**
     * Custom module instances defined directly in the build script. Gradle cannot compare them: [customModuleTypes] and
     * [customModuleKeys] are used.
     */
    @get:Internal
    public val customModules: MutableList<ApiGeneratorModule> = mutableListOf()

    /** The class of each of the [customModules]: Gradle also compares the code loaded with it (build script, `buildSrc` or library). */
    @get:Input
    public val customModuleTypes: List<Class<*>>
        get() = customModules.map { it.javaClass }

    /** The [ApiGeneratorModule.cacheKey] of each of the [customModules]. */
    @get:Input
    public val customModuleKeys: List<String>
        get() = customModules.map { it.cacheKey.toString() }

    @get:Input
    public abstract val skip: Property<Boolean>

    @get:Input
    public abstract val splitByClient: Property<Boolean>

    @get:Input
    @get:Optional
    public abstract val targetClientName: Property<String>

    @get:Input
    @get:Optional
    public abstract val sharedBasePackage: Property<String>

    /** Granularity used to group operations into client classes. */
    @get:Input
    public abstract val splitGranularity: Property<SplitGranularity>

    /** How shared models are distributed when [splitByClient] is true. */
    @get:Input
    public abstract val sharedModelGranularity: Property<SharedModelGranularity>

    /**
     * Comma-separated sorted client names identifying a specific shared group to generate.
     * E.g. `"OrderClient,UserClient"`.
     */
    @get:Input
    @get:Optional
    public abstract val targetSharedGroup: Property<String>

    /**
     * Map of shared group identifier → base package of that group's subproject.
     * Group identifier = comma-separated sorted client names, e.g. `"OrderClient,UserClient"`.
     */
    @get:Input
    public abstract val additionalSharedGroupPackages: MapProperty<String, String>

    /** Default `User-Agent` header of the generated `ClientConfiguration`. */
    @get:Input
    @get:Optional
    public abstract val userAgent: Property<String>

    /** Default Ktor engine of the generated `ClientConfiguration` (fully qualified name, or `"platform"`). */
    @get:Input
    @get:Optional
    public abstract val engine: Property<String>

    /** The type generated for an `anyOf` with several schemas other than null. */
    @get:Input
    @get:Optional
    public abstract val anyOfMode: Property<AnyOfMode>

    /** Whether the requests can contain an explicit null for the optional properties. */
    @get:Input
    @get:Optional
    public abstract val explicitNull: Property<Boolean>

    init {
        // Without cacheKey, a change of the module cannot be detected.
        outputs.upToDateWhen { (it as GenerateTask).hasCacheKeys() }
        outputs.doNotCacheIf("a custom module has no cacheKey") { !(it as GenerateTask).hasCacheKeys() }
    }

    private fun hasCacheKeys(): Boolean = customModules.all { it.cacheKey != null }

    @TaskAction
    public fun generate() {
        if (skip.get()) {
            logger.info("skip generation for ${openApiFile.get().asFile}")
            return
        }
        val allowedPaths = allowedPaths.get()
        val openApiFilePath = openApiFile.get().asFile.absolutePath
        val splitGranularityValue = splitGranularity.get()
        val anyOfModeValue = anyOfMode.getOrElse(AnyOfMode.JSON)
        val targetSharedGroupValue = targetSharedGroup.orNull?.split(",")?.toSet()

        // Resolve modelPackageOverrides from additionalSharedGroupPackages if needed.
        val additionalGroups: Map<String, String> = additionalSharedGroupPackages.get()
        val modelPackageOverrides: Map<String, String> =
            if (additionalGroups.isEmpty() && targetSharedGroup.orNull == null) {
                emptyMap()
            } else {
                val sharedGroups = parseSharedClientGroups(openApiFilePath, splitGranularityValue, anyOfModeValue)
                buildMap {
                    // Map each other-group's models to its own package.
                    additionalGroups.forEach { [groupKey, groupBasePackage] ->
                        val clientGroup = groupKey.split(",").toSet()
                        val matchingGroup = sharedGroups.firstOrNull { it.clientGroup == clientGroup }
                        matchingGroup?.modelNames?.forEach { name -> put(name, "$groupBasePackage.model") }
                    }
                    // Map the current group's own models to this subproject's own model package,
                    // so that intra-group references resolve to the correct package instead of
                    // falling back to the global shared package (fallbackModelPackage).
                    val currentGroupValue = targetSharedGroup.orNull?.split(",")?.toSet()
                    if (currentGroupValue != null) {
                        val currentGroup = sharedGroups.firstOrNull { it.clientGroup == currentGroupValue }
                        currentGroup?.modelNames?.forEach { name -> put(name, "${basePackage.get()}.model") }
                    }
                }
            }

        val config =
            ApiGeneratorConfiguration(
                openApiFile = openApiFilePath,
                outputDirectory = outputDirectory.get().asFile.absolutePath,
                basePackage = basePackage.get(),
                operationFilter = { operation ->
                    val path = operation.path
                    allowedPaths.isEmpty() || allowedPaths.contains(path)
                },
                modules = findModules(modulesIds.get()) + customModules,
                splitByClient = splitByClient.get(),
                targetClientName = targetClientName.orNull,
                sharedBasePackage = sharedBasePackage.orNull,
                splitGranularity = splitGranularityValue,
                sharedModelGranularity = sharedModelGranularity.get(),
                targetSharedGroup = targetSharedGroupValue,
                modelPackageOverrides = modelPackageOverrides,
                userAgent = userAgent.orNull,
                engine = engine.getOrElse(ApiGeneratorConfiguration.CIO_ENGINE),
                anyOfMode = anyOfModeValue,
                explicitNull = explicitNull.getOrElse(false),
            )

        when (val result = generate(config)) {
            is GenerationResult.Success -> {
                GeneratedFilesManifest(outputDirectory.get().asFile, name).update(result.generatedFiles)
                logger.info("Generated ${result.clientsGenerated} clients and ${result.modelsGenerated} models")
            }

            is GenerationResult.Failure -> {
                throw GradleException(result.message, result.error)
            }
        }
    }

    /** Fails for an unknown ID: the client would be generated without the behavior of the module. */
    private fun findModules(ids: Set<String>): List<ApiGeneratorModule> {
        val unknownIds = ids.filter { getModule(it) == null }
        if (unknownIds.isNotEmpty()) {
            throw GradleException(
                "Unknown module in modulesIds: ${unknownIds.joinToString()}. " +
                    "Available modules: ${ApiGeneratorModule.moduleIds.sorted().joinToString()}",
            )
        }
        return ids.mapNotNull(::getModule)
    }
}
