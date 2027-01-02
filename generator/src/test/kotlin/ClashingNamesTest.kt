package org.litote.openapi.ktor.client.generator

import clashing.names.api.client.ClientConfiguration
import clashing.names.api.model.Pet
import kotlinx.serialization.json.Json
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.enumFieldNames
import org.litote.openapi.ktor.client.generator.domain.propertyFieldNames
import org.litote.openapi.ktor.client.generator.domain.sseEventClassNames
import kotlin.test.Test
import kotlin.test.assertEquals

/** The classes of `clashing.names.api` are the compiled `clashing-names-api` snapshot of `clashing-names.json`. */
class ClashingNamesTest {
    private val config = ApiGeneratorConfiguration(openApiFile = "src/test/resources/clashing-names.json")

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    private fun get(
        operationId: String? = null,
        tag: String? = null,
        content: String = "",
    ): String {
        val fields =
            listOfNotNull(
                operationId?.let { """"operationId": "$it"""" },
                tag?.let { """"tags": ["$it"]""" },
                content.ifEmpty { """"responses": { "204": { "description": "" } }""" },
            )
        return """{ "get": { ${fields.joinToString()} } }"""
    }

    @Test
    fun `GIVEN tags with the same client name WHEN parsing THEN a single client has all their operations`() {
        val clients = spec.clients.associate { client -> client.name to client.operations.map { it.name } }

        assertEquals(listOf("Both", "Users0", "Users1", "Users2", "Users3"), clients["UserClient"]?.sorted())
    }

    @Test
    fun `GIVEN a tag default and operations without tag WHEN parsing THEN their clients and implementations have distinct names`() {
        val names = spec.clients.map { it.name }

        assertEquals(setOf("UserClient", "Client", "Default2Client", "日本Client", "NamesClient"), names.toSet())
        assertEquals(names.size * 2, (names + names.map { "Default$it" }).toSet().size)
    }

    @Test
    fun `GIVEN tags and paths with the same name WHEN splitting by operation THEN no operation is lost`() {
        val paths = """{ "/a/b": ${get(tag = "User")}, "/a-b": ${get(tag = "user")}, "/c": ${get(tag = "user")} }"""

        SplitGranularity.entries.forEach { granularity ->
            val clients = parseSpecification(paths, splitGranularity = granularity).clients

            assertEquals(clients.size, clients.map { it.name }.toSet().size, granularity.name)
            assertEquals(3, clients.sumOf { it.operations.size }, granularity.name)
        }
    }

    @Test
    fun `GIVEN operations with the same Kotlin name WHEN parsing THEN every operation has its own name`() {
        val paths =
            """{ "/x": ${get("get-x")}, "/y": ${get("GetX")}, "/a/b": ${get()}, "/a_b": ${get()}, "/z": ${get("toString")}, "/v": ${get("v")} }"""

        val names =
            parseSpecification(paths)
                .clients
                .single()
                .operations
                .map { it.name }

        assertEquals(listOf("GetX", "GetY", "GetAB", "GetAB_2", "GetZ", "V"), names)
    }

    @Test
    fun `GIVEN parameters with the names of the generated code WHEN parsing THEN they are renamed`() {
        assertEquals(
            listOf("parametersParameter", "itParameter", "receivedResponseParameter", "responseParameter"),
            operation("Locals").parameters.take(4).map { it.camelCaseName },
        )
        assertEquals(listOf("requestParameter"), operation("WithBody").parameters.map { it.camelCaseName })
        assertEquals(listOf("formParameter", "parametersParameter"), operation("WithForm").parameters.map { it.camelCaseName })
    }

    @Test
    fun `GIVEN a renamed parameter WHEN another one already has its new name THEN both are generated`() {
        val parameters = listOf("configuration", "configurationParameter").map { """{ "name": "$it", "in": "query" }""" }

        val operation =
            parseSpecification("""{ "/x": ${get(content = """"parameters": $parameters""")} }""")
                .clients
                .single()
                .operations
                .single()

        assertEquals(listOf("configurationParameter2", "configurationParameter"), operation.parameters.map { it.camelCaseName })
    }

    @Test
    fun `GIVEN response headers with the same Kotlin name WHEN parsing THEN every header has its own property`() {
        val header = """{ "schema": { "type": "string" } }"""
        val responses = """"responses": { "200": { "description": "", "headers": { "X-A": $header, "x_a": $header } } }"""

        val response =
            parseSpecification("""{ "/x": ${get(content = responses)} }""")
                .clients
                .single()
                .operations
                .single()
                .responses
                .single()

        assertEquals(listOf("X-A" to "xA", "x_a" to "xA_2"), response.headers.map { it.originalName to it.propertyName })
    }

    @Test
    fun `GIVEN names with accents or without latin letter WHEN naming THEN the letters are kept`() {
        assertEquals(
            listOf("prénom", "dateDeDébut", "日本", "asterisk", "été"),
            propertyFieldNames(listOf("prénom", "date-de-début", "日本", "*", "e\u0301te\u0301")).values.toList(),
        )
        assertEquals(listOf("ÉTÉ", "日本"), enumFieldNames(listOf("été", "日本")).values.toList())
    }

    @Test
    fun `GIVEN a parameter without letter WHEN parsing THEN it is named after its symbol`() {
        val content = """"parameters": [{ "name": "*", "in": "query", "schema": { "type": "string" } }]"""

        val operation =
            parseSpecification("""{ "/x": ${get(content = content)} }""")
                .clients
                .single()
                .operations
                .single()

        assertEquals("asterisk", operation.parameters.single().camelCaseName)
    }

    @Test
    fun `GIVEN events with the names of other classes WHEN naming THEN every event has its own class`() {
        assertEquals(
            listOf("UnknownEvent", "DefaultEvent", "Default", "UserCreated", "UserCreated_2", "Event"),
            sseEventClassNames(listOf("unknown", "default", null, "user.created", "user_created", "*")).values.toList(),
        )
        assertEquals(listOf("Event"), sseEventClassNames(listOf(null)).values.toList())
    }

    @Test
    fun `GIVEN defaults without simple literal WHEN using the generated code THEN they have the value of the specification`() {
        assertEquals("x\ny", ClientConfiguration.PARAMETER_LINE_DEFAULT_VALUE)
        assertEquals(Long.MIN_VALUE, Json.decodeFromString<Pet>("""{ "name": "rex" }""").minimum)
    }
}
