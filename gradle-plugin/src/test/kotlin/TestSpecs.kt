package org.litote.openapi.ktor.client.generator.plugin

import java.io.File

/** Writes to [file] a specification with one client per tag. */
internal fun writeSpec(
    file: File,
    vararg tags: String,
): File {
    val paths =
        tags.joinToString(",") { tag ->
            """"/$tag": { "get": { "tags": ["$tag"], "operationId": "get$tag", "responses": { "200": { "description": "ok" } } } }"""
        }
    file.writeText("""{ "openapi": "3.0.0", "info": { "title": "Test", "version": "1.0" }, "paths": { $paths } }""")
    return file
}
