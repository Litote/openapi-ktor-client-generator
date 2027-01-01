package org.litote.openapi.ktor.client.generator.plugin

import org.gradle.api.Action
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.Directory
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider

/**
 * Stands for the `com.android.library` and `com.android.application` plugins, which need an Android SDK: it has the part of their
 * variant API that the generator calls by reflection. The `android-library` module of `e2e-split` checks the real one.
 */
internal abstract class FakeAndroidPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val components = project.extensions.create("androidComponents", FakeAndroidComponents::class.java)
        project.afterEvaluate { components.createVariants() }
    }
}

internal class FakeAndroidLibraryPlugin : FakeAndroidPlugin()

internal class FakeAndroidApplicationPlugin : FakeAndroidPlugin()

/** Replaces the real `org.jetbrains.kotlin.android`, which needs the real Android plugin. */
internal class FakeKotlinAndroidPlugin : Plugin<Project> {
    override fun apply(project: Project) = Unit
}

internal open class FakeAndroidComponents {
    private val callbacks = mutableListOf<Action<FakeVariant>>()
    private var created = false

    val variants = listOf(FakeVariant(), FakeVariant())

    fun selector() = FakeVariantSelector()

    @Suppress("UNUSED_PARAMETER")
    fun onVariants(
        selector: FakeVariantSelector,
        callback: (FakeVariant) -> Unit,
    ): Unit = error("Not called: the Gradle type is the same in every class loader")

    @Suppress("UNUSED_PARAMETER")
    fun onVariants(
        selector: FakeVariantSelector,
        callback: Action<FakeVariant>,
    ) {
        check(!created) { "It is too late to add actions as the callbacks already executed" }
        callbacks += callback
    }

    fun createVariants() {
        created = true
        variants.forEach { variant -> callbacks.forEach { it.execute(variant) } }
    }
}

internal class FakeVariantSelector {
    fun all() = this
}

internal class FakeVariant {
    val sources = FakeSources()
}

internal class FakeSources {
    val java = FakeSourceDirectories()
    val kotlin = FakeSourceDirectories()
}

internal class FakeSourceDirectories {
    val directories = mutableListOf<Provider<Directory>>()

    fun <T : Task> addGeneratedSourceDirectory(
        task: TaskProvider<T>,
        wiredWith: (T) -> DirectoryProperty,
    ) {
        directories += task.flatMap { wiredWith(it) }
    }
}
