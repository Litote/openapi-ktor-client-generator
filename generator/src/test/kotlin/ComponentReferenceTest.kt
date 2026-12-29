package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Request bodies and responses declared in `components` and used through `$ref`, and `+json` responses (such as `application/problem+json`).
 */
class ComponentReferenceTest {
    private val testSpec = "src/test/resources/component-references.json"
    private val tempFiles = mutableListOf<File>()

    @AfterTest
    fun cleanUp() {
        tempFiles.forEach { it.deleteRecursively() }
    }

    /** Copies the test spec with another `openapi` version, to cover the 3.1 and 3.2 bindings. */
    private fun specFile(version: String): String {
        val file = Files.createTempFile("component-references-$version", ".json").toFile()
        tempFiles.add(file)
        file.writeText(File(testSpec).readText().replace("\"openapi\": \"3.0.3\"", "\"openapi\": \"$version\""))
        return file.absolutePath
    }

    private fun parse(openApiFile: String = testSpec): GenerationSpec {
        val configuration = ApiGeneratorConfiguration(openApiFile = openApiFile, outputDirectory = "")
        return OpenApiSpecificationParser(configuration).parse { true }
    }

    private fun GenerationSpec.operation(name: String): OperationSpec = clients.flatMap { it.operations }.first { it.name == name }

    private fun modelType(name: String): DomainTypeSpec = DomainTypeSpec.ModelReferenceSpec(name)

    @Test
    fun `GIVEN component schema that is a reference WHEN parsing THEN the target schema is used`() {
        listOf("3.0.3", "3.1.0", "3.2.0").forEach { version ->
            val spec = parse(specFile(version))
            val modelNames = spec.models.map { it.name }

            assertEquals(
                modelType("Pet"),
                spec
                    .operation("GetFavorite")
                    .responses
                    .first()
                    .bodyType,
                version,
            )
            assertTrue("Pet" in modelNames, "$version: $modelNames")
            assertTrue(modelNames.none { it in setOf("PetAlias", "PetAlias2", "CatAlias") }, "$version: $modelNames")
        }
    }

    @Test
    fun `GIVEN oneOf and mapping with a schema that is a reference WHEN parsing THEN the target is the subtype`() {
        val cat = parse().models.filterIsInstance<ModelSpec.DataClassSpec>().first { it.name == "Cat" }

        assertEquals(listOf("Animal"), cat.sealedParentNames)
        assertEquals("cat", cat.discriminatorValue)
        assertEquals(modelType("Pet").asNullable(), cat.properties.first { it.originalName == "friend" }.type)
    }

    @Test
    fun `GIVEN request body reference WHEN parsing THEN the operation has the body of the component`() {
        (val type, val parameterName, val contentTypes) = assertNotNull(parse().operation("CreatePet").requestBody)

        assertEquals(modelType("NewPet"), type)
        assertEquals("request", parameterName)
        assertEquals(setOf("application/json"), contentTypes)
    }

    @Test
    fun `GIVEN request body reference to another request body reference WHEN parsing THEN the chain is resolved`() {
        val requestBody = assertNotNull(parse().operation("UpdatePet").requestBody)

        assertEquals(modelType("NewPet"), requestBody.type)
    }

    @Test
    fun `GIVEN response references WHEN parsing THEN the entries have the body and headers of the components`() {
        val responses = parse().operation("CreatePet").responses

        (val isSuccess, val bodyType, val headers) = responses.single { it.statusCodes == listOf(201) }
        assertTrue(isSuccess)
        assertEquals(modelType("Pet"), bodyType)
        assertEquals(listOf("Location"), headers.map { it.originalName })

        val notFound = responses.single { it.statusCodes == listOf(404) }
        assertEquals(modelType("Error"), notFound.bodyType)
    }

    @Test
    fun `GIVEN problem json response WHEN parsing THEN the body is read as JSON`() {
        (val bodyType, val contentTypes) =
            parse()
                .operation("UpdatePet")
                .responses
                .single { it.statusCodes == listOf(400) }

        assertEquals(modelType("Problem"), bodyType)
        assertTrue(contentTypes.isEmpty())
    }

    @Test
    fun `GIVEN schemas used only through component references WHEN parsing THEN their models are generated`() {
        val modelNames = parse().models.map { it.name }.toSet()

        assertTrue(modelNames.containsAll(setOf("NewPet", "Pet", "Error", "Problem")), "Models: $modelNames")
    }

    @Test
    fun `GIVEN OpenAPI 3_1 and 3_2 specs WHEN parsing component references THEN they are resolved`() {
        listOf("3.1.0", "3.2.0").forEach { version ->
            val spec = parse(specFile(version))
            (val requestBody, val responses) = spec.operation("CreatePet")

            assertEquals(modelType("NewPet"), requestBody?.type, version)
            assertEquals(
                listOf(modelType("Pet"), modelType("Error")),
                responses.map { it.bodyType },
                version,
            )
            assertEquals(modelType("NewPet"), spec.operation("UpdatePet").requestBody?.type, version)
        }
    }

    @Test
    fun `GIVEN component references WHEN generating THEN the client sends the body and reads the typed responses`() {
        val outputDir = Files.createTempDirectory("component-references-test").toFile()
        tempFiles.add(outputDir)

        val result = generate(ApiGeneratorConfiguration(openApiFile = testSpec, outputDirectory = outputDir.absolutePath))

        assertTrue(result.isSuccess, "Generation should succeed: $result")
        val client =
            outputDir
                .walkTopDown()
                .single { it.name == "PetClient.kt" }
                .readText()
        assertTrue(client.contains("request: NewPet"), client)
        assertTrue(client.contains("setBody(request)"), client)
        assertTrue(client.contains("response.body<Error>()"), client)
        assertTrue(client.contains("response.body<Problem>()"), client)
    }
}
