package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.ParameterLocationSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val MAX_TEXT_PROPERTIES = 244
private const val MAX_NUMBER_PROPERTIES = 124

/** The clients generated from `rare-constructs.json` are checked by the conformance tests. */
class RareConstructsTest {
    private val config = ApiGeneratorConfiguration(openApiFile = "src/test/resources/rare-constructs.json")

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    private fun pathWithSchema(schema: String): String {
        val content = """{ "application/json": { "schema": $schema } }"""
        return """{ "get": { "responses": { "200": { "description": "", "content": $content } } } }"""
    }

    private fun reference(target: String): String = """{ "${'$'}ref": "$target" }"""

    private fun GenerationSpec.bodyType(): DomainTypeSpec? =
        clients
            .single()
            .operations
            .single()
            .responses
            .single()
            .bodyType

    @Test
    fun `GIVEN referenced path items and additional methods WHEN parsing THEN their operations are generated`() {
        assertEquals("/referenced/{id}", operation("GetReferenced").path)
        assertEquals("delete", operation("DeleteReferenced").method)
        assertEquals("query", operation("Search").method)
        assertEquals("COPY", operation("CopyFile").method)
        assertEquals(listOf("name", "to"), operation("CopyFile").parameters.map { it.originalName })
        assertEquals("M-SEARCH", operation("MSearchFilesWithName").method)
    }

    @Test
    fun `GIVEN operations without response WHEN parsing THEN they have a default response without body`() {
        listOf("WithoutResponses", "WithEmptyResponses").forEach { name ->
            val response = operation(name).responses.single()

            assertTrue(response.isDefault && response.isSuccess)
            assertNull(response.bodyType)
        }
    }

    @Test
    fun `GIVEN nested references WHEN parsing THEN their targets are component schemas`() {
        val names = spec.models.map { it.name }

        assertTrue(names.containsAll(listOf("OwnerAddress", "OwnerKind", "Node")), names.toString())
        assertEquals(DomainTypeSpec.ModelReferenceSpec("OwnerAddress"), operation("DeepProperty").responses.single().bodyType)
        assertEquals("to", operation("DeepPath").parameters.single().originalName)
    }

    @Test
    fun `GIVEN a JSON schema with its own definitions WHEN parsing THEN its references are resolved from it`() {
        val node = """{ "type": "object", "properties": { "next": ${reference("#/${'$'}defs/node")} } }"""
        val tree = """{ "type": "object", "properties": { "root": ${reference("#/${'$'}defs/node")} }, "${'$'}defs": { "node": $node } }"""

        val models =
            parseSpecification("""{ "/x": ${pathWithSchema(reference("#/components/schemas/Tree"))} }""", """{ "Tree": $tree }""").models

        assertEquals(setOf("Tree", "Node"), models.map { it.name }.toSet())
    }

    @Test
    fun `GIVEN escaped names WHEN parsing THEN the references are resolved`() {
        val pet = """{ "type": "object", "properties": { "name": { "type": "string" } } }"""

        val parsed =
            parseSpecification(
                """{ "/x": ${pathWithSchema(reference("#/components/schemas/my~1pet%7Cbig"))} }""",
                """{ "my/pet|big": $pet }""",
            )

        assertEquals(DomainTypeSpec.ModelReferenceSpec("MyPetBig"), parsed.bodyType())
    }

    @Test
    fun `GIVEN references that are not in the document WHEN parsing THEN the error lists them`() {
        val owner = """{ "type": "object", "properties": { "pet": ${reference("other.json#/Pet")} } }"""
        val paths =
            """{ "/x": ${pathWithSchema(reference("#/components/schemas/Owner"))}, "/y": ${pathWithSchema(
                reference("#/components/schemas/No"),
            )},
            "/z": ${reference("paths.json")} }"""

        val error = assertFailsWith<IllegalArgumentException> { parseSpecification(paths, """{ "Owner": $owner }""") }

        val message = error.message.orEmpty()
        assertTrue("- other.json#/Pet, used by get /x" in message, message)
        assertTrue("- #/components/schemas/No, used by get /y" in message, message)
        assertTrue("- paths.json, used by /z" in message, message)
    }

    @Test
    fun `GIVEN unresolved references WHEN no generated operation uses them THEN they are ignored`() {
        val missing = pathWithSchema(reference("#/components/schemas/Missing"))
        val extension = """"x-policy": { "policies": [${reference("#/components/x-policies/none")}] }"""
        val unused = """{ "Unused": { "type": "object", "properties": { "pet": ${reference("other.json")} } } }"""
        val used = pathWithSchema("""{ "type": "string", $extension }""")
        val paths = """{ "/x": $used, "/y": $missing, "/z": ${reference("paths.json")} }"""

        assertEquals(1, parseSpecification(paths, unused, allowedPath = "/x").clients.size)
    }

    @Test
    fun `GIVEN allOf of values WHEN parsing THEN they have the type of the value`() {
        val string = DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING)
        val values =
            assertIs<ModelSpec.DataClassSpec>(spec.models.first { it.name == "Values" }).properties.associate { it.originalName to it.type }

        assertEquals(string, values["code"])
        assertEquals(DomainTypeSpec.ModelReferenceSpec("BaseLevel"), values["level"])
        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.DOUBLE), values["amount"])
        assertEquals(DomainTypeSpec.ListTypeSpec(string), values["tags"])
    }

    @Test
    fun `GIVEN a parameter that holds the query string WHEN parsing THEN only the form of an object is supported`() {
        val parameter = operation("Filters").parameters.single()
        assertEquals(ParameterLocationSpec.QUERY, parameter.location)
        assertTrue(parameter.isObject && parameter.explode)

        val json = """{ "name": "filter", "in": "querystring", "content": { "application/json": { "schema": {} } } }"""
        val paths = """{ "/x": { "get": { "parameters": [$json], "responses": {} } } }"""
        val operation =
            parseSpecification(paths)
                .clients
                .single()
                .operations
                .single()
        assertTrue(operation.parameters.isEmpty())
    }

    @Test
    fun `GIVEN more properties than a JVM constructor accepts WHEN parsing THEN the schema is a JsonElement`() {
        fun isModel(
            count: Int,
            type: String,
        ): Boolean {
            val names = (1..count).map { "p$it" }
            val properties = names.joinToString { """"$it": { "type": "$type" }""" }
            val required = names.joinToString { """"$it"""" }
            val schemas =
                """{ "Large": { "type": "object", "required": [$required], "properties": { $properties } },
                "Small": { "type": "object", "required": ["a"], "properties": { "a": { "type": "string" } } },
                "Union": { "oneOf": [${reference("#/components/schemas/Large")}, ${reference("#/components/schemas/Small")}] } }"""
            val parsed = parseSpecification("""{ "/x": ${pathWithSchema(reference("#/components/schemas/Union"))} }""", schemas)
            val isModel = parsed.bodyType() == DomainTypeSpec.ModelReferenceSpec("Union")
            assertEquals(if (isModel) null else DomainTypeSpec.JsonTypeSpec(), parsed.bodyType().takeUnless { isModel })
            return isModel
        }

        assertTrue(isModel(MAX_TEXT_PROPERTIES, "string"))
        assertFalse(isModel(MAX_TEXT_PROPERTIES + 1, "string"))
        assertTrue(isModel(MAX_NUMBER_PROPERTIES, "integer"))
        assertFalse(isModel(MAX_NUMBER_PROPERTIES + 1, "integer"))
    }
}
