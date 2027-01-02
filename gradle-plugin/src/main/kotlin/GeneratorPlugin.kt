package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.api.Action
import org.gradle.api.GradleException
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.Directory
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.jvm.tasks.Jar
import org.litote.openapi.ktor.client.generator.AnyOfMode
import org.litote.openapi.ktor.client.generator.SharedModelGranularity
import org.litote.openapi.ktor.client.generator.SplitGranularity
import org.litote.openapi.ktor.client.generator.shared.capitalize
import kotlin.enums.enumEntries

public class GeneratorPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create("apiClientGenerator", ApiClientGeneratorsExtension::class.java)

        if (project == project.rootProject) {
            project.tasks.register("initApiClientSubproject", InitSubprojectTask::class.java) { task ->
                task.group = "api client generation"
                task.description =
                    "Generate a new Gradle subproject pre-configured with the OpenAPI Ktor client generator. " +
                    "Usage: ./gradlew initApiClientSubproject -PopenApiFile=<path> [-PsubprojectName=<name>] [-PbasePackage=<pkg>]"
                task.openApiFilePath.set(project.findProperty("openApiFile") as String?)
                task.subprojectName.set(project.findProperty("subprojectName") as String?)
                task.basePackage.set(project.findProperty("basePackage") as String?)
                task.rootDirectory.set(project.rootDir)
                task.kotlinVersion.convention(
                    extension.initSubproject.kotlinVersion.orElse(DEFAULT_KOTLIN_VERSION),
                )
                task.ktorVersion.convention(
                    extension.initSubproject.ktorVersion.orElse(DEFAULT_KTOR_VERSION),
                )
                task.coroutinesVersion.convention(
                    extension.initSubproject.coroutinesVersion.orElse(DEFAULT_COROUTINES_VERSION),
                )
                task.serializationVersion.convention(
                    extension.initSubproject.serializationVersion.orElse(DEFAULT_SERIALIZATION_VERSION),
                )
                task.buildScriptTemplate.convention(extension.initSubproject.buildScriptTemplate)
                task.generatorConfigExtra.convention(extension.initSubproject.generatorConfigExtra)
                task.splitByClient.set(project.findProperty("splitByClient")?.toString()?.toBoolean() ?: false)
                task.splitGranularity.set(project.findEnumProperty<SplitGranularity>("splitGranularity"))
                task.sharedModelGranularity.set(project.findEnumProperty<SharedModelGranularity>("sharedModelGranularity"))
                task.anyOfMode.set(project.findEnumProperty<AnyOfMode>("anyOfMode"))
                task.subprojectRootDirectory.set(
                    (project.findProperty("subprojectRootDirectory") as String?)
                        ?: extension.initSubproject.subprojectRootDirectory.orNull,
                )
                task.multiplatform.set(
                    (project.findProperty("multiplatformTargets") as String?)?.toBoolean()
                        ?: extension.initSubproject.multiplatform.orNull,
                )
                task.additionalDependencies.set(extension.initSubproject.additionalDependencies)
                task.additionalTargets.set(extension.initSubproject.additionalTargets)
                task.additionalPlugins.set(extension.initSubproject.additionalPlugins)
            }
        }

        // Registered once the build script is evaluated: by the block below, or before it by the Android plugin.
        val generateTasks by lazy { extension.generators.names.map { project.registerGenerateTask(extension, it) } }

        ANDROID_PLUGINS.forEach { androidPlugin ->
            project.pluginManager.withPlugin(androidPlugin) { project.addAndroidSources { generateTasks } }
        }

        project.afterEvaluate {
            generateTasks.forEach { task ->
                // Mapped from the task, so that every task reading the sources depends on the generation, whatever its name.
                val generatedSources = task.flatMap { it.outputDirectory.dir(GENERATED_SOURCES) }
                project.pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
                    project.afterEvaluate { project.addKotlinSources("commonMain", generatedSources) }
                }
                project.pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
                    project.addKotlinSources("main", generatedSources)
                }
                // Wire ALL Kotlin compile tasks: covers JVM (compileKotlin), KMP-JS (compileKotlinJs),
                // KMP-Native (compileKotlinLinuxX64, …), common metadata (compileCommonMainKotlinMetadata),
                // and any other compile*Kotlin* variant. Using name-based matching instead of
                // withType(KotlinCompile) because Kotlin2JsCompile and KotlinCompileCommon do not
                // extend KotlinCompile — type-based matching misses those tasks.
                project.tasks
                    .named { it.startsWith("compile") && it.contains("Kotlin") }
                    .configureEach { it.dependsOn(task.get()) }
                // The Android plugin looks for baseline profiles next to the source directories, so in the output of the generation,
                // without the dependency that the source directories carry.
                project.tasks
                    .named { it.startsWith("prepare") && it.endsWith("ArtProfile") }
                    .configureEach { it.dependsOn(task) }
                project.tasks.withType(Jar::class.java).configureEach {
                    it.dependsOn(task.get())
                }
                project.tasks
                    .named {
                        it.startsWith("lintKotlin")
                    }.configureEach { t: Task ->
                        t.dependsOn(task.get())
                    }
            }
        }
    }

    private fun Project.registerGenerateTask(
        extension: ApiClientGeneratorsExtension,
        generatorName: String,
    ): TaskProvider<GenerateTask> {
        val skip = extension.skip.getOrNull()
        val generatorExtension = extension.generators.getByName(generatorName)
        generatorExtension.initConventions(this)
        return tasks.register("generate${generatorExtension.name.capitalize()}", GenerateTask::class.java) { task ->
            task.group = "api client generation"
            task.openApiFile.set(generatorExtension.openApiFile)
            task.outputDirectory.set(generatorExtension.outputDirectory)
            task.basePackage.set(generatorExtension.basePackage)
            task.allowedPaths.set(generatorExtension.allowedPaths)
            task.modulesIds.set(generatorExtension.modulesIds)
            task.customModules.addAll(generatorExtension.customModules)
            task.splitByClient.set(generatorExtension.splitByClient)
            task.targetClientName.set(generatorExtension.targetClientName)
            task.sharedBasePackage.set(generatorExtension.sharedBasePackage)
            task.splitGranularity.set(generatorExtension.splitGranularity)
            task.sharedModelGranularity.set(generatorExtension.sharedModelGranularity)
            task.targetSharedGroup.set(generatorExtension.targetSharedGroup)
            task.additionalSharedGroupPackages.set(generatorExtension.additionalSharedGroupPackages)
            task.userAgent.set(generatorExtension.userAgent)
            task.engine.set(generatorExtension.engine)
            task.anyOfMode.set(generatorExtension.anyOfMode)
            task.explicitNull.set(generatorExtension.explicitNull)
            val generatorSkip: Boolean? = generatorExtension.skip.getOrNull()
            if (skip == true && generatorSkip != false) {
                task.skip.set(true)
            } else {
                task.skip.set(generatorSkip == true)
            }
        }
    }

    /**
     * Adds the code generated by [generateTasks] to the sources of every variant of an Android module without Kotlin Multiplatform.
     *
     * The Android plugin rejects the other ways to add Kotlin sources, and creates its variants before the `afterEvaluate` of a plugin
     * applied after it. It is called by reflection for the same reasons as the Kotlin plugin (see [addKotlinSources]).
     */
    private fun Project.addAndroidSources(generateTasks: () -> List<TaskProvider<GenerateTask>>) {
        val objects = objects
        val generatedSources: (GenerateTask) -> DirectoryProperty = { task ->
            objects.directoryProperty().value(task.outputDirectory.dir(GENERATED_SOURCES))
        }
        val addSources =
            Action<Any> { variant ->
                // Without the built-in Kotlin of the Android plugin 9, Kotlin comes from this plugin, which compiles the Java sources of
                // the variants but can ignore their Kotlin sources.
                val language = if (pluginManager.hasPlugin("org.jetbrains.kotlin.android")) "getJava" else "getKotlin"
                val sources = checkNotNull(variant.callGetter("getSources")?.callGetter(language))
                val addDirectory = sources.javaClass.methods.first { it.name == "addGeneratedSourceDirectory" && it.parameterCount == 2 }
                generateTasks().forEach { addDirectory.invoke(sources, it, generatedSources) }
            }
        val androidComponents = extensions.getByName("androidComponents")
        androidComponents.javaClass.methods
            .first { it.name == "onVariants" && it.parameterTypes.last() == Action::class.java }
            .invoke(androidComponents, androidComponents.callGetter("selector")?.callGetter("all"), addSources)
    }

    /**
     * Adds [directory] to the Kotlin source set [sourceSetName].
     *
     * The Kotlin Gradle plugin is called by reflection, because its version is the one of the user, and because its classes are not
     * visible from here when it is only declared in a subproject and this plugin in the root project.
     */
    private fun Project.addKotlinSources(
        sourceSetName: String,
        directory: Provider<Directory>,
    ) {
        val sourceSets = extensions.getByName("kotlin").callGetter("getSourceSets") as NamedDomainObjectContainer<*>
        val sources = sourceSets.getByName(sourceSetName).callGetter("getKotlin") as SourceDirectorySet
        sources.srcDir(directory)
    }

    private fun Any.callGetter(name: String): Any? = javaClass.getMethod(name).invoke(this)

    /** Reads a constant of [T] given by its name with `-P<name>=...`. */
    private inline fun <reified T : Enum<T>> Project.findEnumProperty(name: String): T? =
        findProperty(name)?.toString()?.let { value ->
            enumEntries<T>().firstOrNull { it.name == value }
                ?: throw GradleException(
                    "Invalid value '$value' for -P$name, expected one of: ${enumEntries<T>().joinToString()}",
                )
        }

    private companion object {
        private const val GENERATED_SOURCES = "src/main/kotlin"
        private val ANDROID_PLUGINS = listOf("com.android.library", "com.android.application")
    }
}
