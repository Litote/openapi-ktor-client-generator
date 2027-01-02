package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createTempFile
import kotlin.io.path.writeText

/** Parses a specification that is too small, or too wrong, for a file of the test resources. */
internal fun parseSpecification(
    paths: String,
    schemas: String = "{}",
    version: String = "3.2.0",
    splitGranularity: SplitGranularity = SplitGranularity.BY_TAG,
    allowedPath: String? = null,
): GenerationSpec {
    val file: Path = createTempFile("specification", ".json")
    return try {
        val info = """{ "title": "test", "version": "1" }"""
        file.writeText("""{ "openapi": "$version", "info": $info, "paths": $paths, "components": { "schemas": $schemas } }""")
        val configuration =
            ApiGeneratorConfiguration(
                openApiFile = file.toString(),
                splitGranularity = splitGranularity,
                operationFilter = { allowedPath == null || it.path == allowedPath },
            )
        OpenApiSpecificationParser(configuration).parse(configuration.operationFilter)
    } finally {
        Files.delete(file)
    }
}
