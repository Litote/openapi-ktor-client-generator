package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class DeprecatedTest {
    private val openApiVersions = listOf("3.0.3", "3.1.0", "3.2.0")

    private fun parse(openApiVersion: String): GenerationSpec {
        val file = File.createTempFile("deprecated", ".json").apply { deleteOnExit() }
        file.writeText(File("src/test/resources/deprecated.json").readText().replace("3.0.3", openApiVersion))
        val config = ApiGeneratorConfiguration(openApiFile = file.path)
        return OpenApiSpecificationParser(config).parse(config.operationFilter)
    }

    private fun GenerationSpec.operation(name: String): OperationSpec = clients.flatMap { it.operations }.first { it.name == name }

    @Test
    fun `GIVEN deprecated operations WHEN parsing THEN neither they nor their client are generated`() {
        openApiVersions.forEach { version ->
            val clients = parse(version).clients

            assertEquals(listOf("ListPets", "GetPet"), clients.single().operations.map { it.name }, version)
        }
    }

    @Test
    fun `GIVEN deprecated parameters WHEN parsing THEN only the required ones are generated`() {
        openApiVersions.forEach { version ->
            val spec = parse(version)

            assertEquals(listOf("limit", "tenant", "sort"), spec.operation("ListPets").parameters.map { it.originalName }, version)
            assertEquals(listOf("id"), spec.operation("GetPet").parameters.map { it.originalName }, version)
            assertEquals(listOf("sort"), spec.clientConfiguration.componentParameters.map { it.originalName }, version)
        }
    }

    @Test
    fun `GIVEN schemas used only by deprecated elements WHEN parsing THEN their models are not generated`() {
        openApiVersions.forEach { version -> assertEquals(listOf("Pet"), parse(version).models.map { it.name }, version) }
    }

    @Test
    fun `GIVEN deprecated properties WHEN parsing THEN they are not generated even when they are required`() {
        openApiVersions.forEach { version ->
            val pet = assertIs<ModelSpec.DataClassSpec>(parse(version).models.single { it.name == "Pet" })

            assertEquals(listOf("name"), pet.properties.map { it.originalName }, version)
        }
    }
}
