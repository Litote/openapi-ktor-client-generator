package org.litote.openapi.ktor.client.generator.adapter.writer

import io.github.oshai.kotlinlogging.KotlinLogging
import org.litote.openapi.ktor.client.generator.domain.GeneratedFileSpec
import org.litote.openapi.ktor.client.generator.port.ApiFileSystemWriter
import java.io.File

public class KotlinPoetFileWriter : ApiFileSystemWriter {
    private companion object {
        private val logger = KotlinLogging.logger {}
    }

    private val files = mutableSetOf<String>()

    /** Paths of the files written by this instance, relative to the output directory and separated by `/`. */
    public val writtenFiles: Set<String> get() = files.toSet()

    public override fun write(
        file: GeneratedFileSpec,
        outputDirectory: String,
    ) {
        val packagePath = file.packageName.replace('.', '/')
        val path = listOf("src/main/kotlin", packagePath, "${file.fileName}.kt").filter { it.isNotEmpty() }.joinToString("/")
        val target = File(outputDirectory).resolve(path)
        target.parentFile.mkdirs()
        logger.debug { "Writing ${file.fileName} to ${target.parent}" }
        target.writeText(file.content)
        files.add(path)
    }
}
