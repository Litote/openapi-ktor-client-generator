package org.litote.openapi.ktor.client.generator

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.encodeToJsonElement
import nullable.variants.api.client.ClientConfiguration
import nullable.variants.api.client.TaskClient
import nullable.variants.api.model.Base
import nullable.variants.api.model.Extended
import nullable.variants.api.model.MaybeParent
import nullable.variants.api.model.Owner
import nullable.variants.api.model.Status
import nullable.variants.api.model.Task
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import java.net.InetSocketAddress
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * `anyOf` and `oneOf` with a single variant other than null, the usual way to declare a nullable type since OpenAPI 3.1, with the
 * compiled `nullable-variants-api` snapshot of `nullable-variants.json`.
 */
class NullableVariantsTest {
    private val nullTask =
        """
        {"base":null,"counts":null,"due":null,"extended":{"code":"c"},"legacy":null,"level":null,"maybeOwner":null,"maybeText":null,
        "owner":null,"parent":null,"priority":1,"reviewers":[null],"single":{"name":"s"},"tags":null,"title":null}
        """.trimIndent()

    private val emptyTask = Task(extended = Extended("c"), reviewers = listOf(null), single = Owner("s"))

    /** The types of the properties of the schema `A`, in an OpenAPI 3.0 document with these [schemas]. */
    private fun propertyTypes(schemas: String): Map<String, DomainTypeSpec> {
        val file = Files.createTempFile("nullable-variants", ".json")
        try {
            Files.writeString(
                file,
                """
                {
                  "openapi": "3.0.3", "info": { "title": "t", "version": "1" },
                  "paths": { "/a": { "get": { "tags": ["a"], "operationId": "getA", "responses": { "200": { "description": "ok",
                    "content": { "application/json": { "schema": { "${'$'}ref": "#/components/schemas/A" } } } } } } } },
                  "components": { "schemas": { $schemas } }
                }
                """.trimIndent(),
            )
            val configuration = ApiGeneratorConfiguration(file.toString(), "build/nullable-variants-test", "nullable.test")
            return OpenApiSpecificationParser(configuration)
                .parse(configuration.operationFilter)
                .models
                .filterIsInstance<ModelSpec.DataClassSpec>()
                .first { it.name == "A" }
                .properties
                .associate { it.originalName to it.type }
        } finally {
            Files.delete(file)
        }
    }

    /** Calls the generated client on a server that answers [response], and returns the request line and body with the result. */
    private suspend fun <T> call(
        response: String,
        block: suspend TaskClient.() -> T,
    ): Triple<String, String, T> {
        var requestUri = ""
        var requestBody = ""
        val server = HttpServer.create(InetSocketAddress("localhost", 0), 0)
        server.createContext("/") { exchange ->
            requestUri = exchange.requestURI.toString()
            requestBody = exchange.requestBody.readAllBytes().decodeToString()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(200, response.length.toLong())
            exchange.responseBody.use { it.write(response.encodeToByteArray()) }
        }
        server.start()
        try {
            val result = TaskClient(ClientConfiguration(baseUrl = "http://localhost:${server.address.port}/")).block()
            return Triple(requestUri, requestBody, result)
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun `GIVEN null values WHEN decoding THEN the required properties are null`() {
        assertEquals(emptyTask, Json.decodeFromString<Task>(nullTask))
    }

    @Test
    fun `GIVEN values WHEN encoding and decoding THEN they have the type of the variant`() {
        val task =
            emptyTask.copy(
                base = Base("b"),
                counts = mapOf("a" to 1),
                legacy = 2,
                level = Task.Level.HIGH,
                maybeOwner = Owner("m"),
                maybeText = "text",
                owner = Owner("o"),
                parent = MaybeParent("p"),
                reviewers = listOf(Owner("r"), null),
                status = Status.IN_PROGRESS,
                tags = listOf("t"),
                title = "title",
            )

        assertEquals(task, Json.decodeFromString<Task>(Json.encodeToString(task)))
    }

    @Test
    fun `GIVEN required properties with their default value WHEN encoding THEN they are sent except the readOnly one`() {
        assertEquals(Json.parseToJsonElement(nullTask), Json.encodeToJsonElement(emptyTask))
    }

    @Test
    fun `GIVEN inline variant with a default value THEN it has the type of the variant`() {
        assertEquals(3, emptyTask.retries)
        assertEquals(Task.Mode.SLOW, emptyTask.mode)
    }

    @Test
    fun `GIVEN nullable parameters WHEN calling THEN they are serialized like the variant`() =
        runTest {
            val [uri, _, _] =
                call("[]") {
                    listTasks(Status.IN_PROGRESS, Owner("o"), order = TaskClient.Order.ASC, labels = listOf("a", "b"))
                }

            assertEquals("/tasks?status=in-progress&name=o&limit=10&order=asc&labels=a&labels=b", uri)
        }

    @Test
    fun `GIVEN nullable bodies WHEN calling with null THEN null is sent and received`() =
        runTest {
            val [_, body, response] = call("null") { setCurrentTask(null) }

            assertEquals("null", body)
            assertEquals(null, assertIs<TaskClient.SetCurrentTaskResponseSuccess>(response).body)
        }

    @Test
    fun `GIVEN OpenAPI 3-0 nullable unions WHEN parsing THEN the types are nullable`() {
        val types =
            propertyTypes(
                """
                "B": { "type": "object", "properties": { "id": { "type": "string" } } },
                "N": { "type": "object", "nullable": true, "properties": { "id": { "type": "string" } } },
                "A": { "type": "object", "required": ["reference", "text", "component", "references", "plain"], "properties": {
                  "reference": { "nullable": true, "anyOf": [{ "${'$'}ref": "#/components/schemas/B" }] },
                  "text": { "nullable": true, "anyOf": [{ "type": "string" }] },
                  "component": { "${'$'}ref": "#/components/schemas/N" },
                  "references": { "type": "array", "items": { "nullable": true, "anyOf": [{ "${'$'}ref": "#/components/schemas/B" }] } },
                  "plain": { "anyOf": [{ "${'$'}ref": "#/components/schemas/B" }] }
                } }
                """.trimIndent(),
            )

        val nullableB = DomainTypeSpec.ModelReferenceSpec("B", nullable = true)
        assertEquals(nullableB, types["reference"])
        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING, nullable = true), types["text"])
        assertEquals(DomainTypeSpec.ModelReferenceSpec("N", nullable = true), types["component"])
        assertEquals(DomainTypeSpec.ListTypeSpec(nullableB), types["references"])
        assertEquals(DomainTypeSpec.ModelReferenceSpec("B"), types["plain"])
    }

    @Test
    fun `GIVEN unions that are not only nullable WHEN parsing THEN they accept any JSON`() {
        val types =
            propertyTypes(
                """
                "B": { "type": "object", "properties": { "id": { "type": "string" } } },
                "A": { "type": "object", "required": ["several", "untyped"], "properties": {
                  "several": { "anyOf": [{ "type": "string" }, { "${'$'}ref": "#/components/schemas/B" }] },
                  "untyped": { "anyOf": [{ "description": "anything" }] }
                } }
                """.trimIndent(),
            )

        assertEquals(DomainTypeSpec.JsonTypeSpec(), types["several"])
        assertEquals(DomainTypeSpec.JsonTypeSpec(), types["untyped"])
    }
}
