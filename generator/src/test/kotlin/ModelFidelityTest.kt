package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelPropertySpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.RequestBodySpec
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ModelFidelityTest {
    private val config =
        ApiGeneratorConfiguration(
            openApiFile = "src/test/resources/model-fidelity.json",
            outputDirectory = "build/model-fidelity-test",
            basePackage = "fidelity.test",
        )

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    private fun requestBody(name: String): RequestBodySpec = requireNotNull(operation(name).requestBody)

    private fun accountProperty(name: String): ModelPropertySpec =
        spec.models
            .filterIsInstance<ModelSpec.DataClassSpec>()
            .first { it.name == "Account" }
            .properties
            .first { it.originalName == name }

    private fun generatedFile(fileName: String): String {
        val outputDir = Files.createTempDirectory("model-fidelity-test").toFile()
        try {
            generate(config.copy(outputDirectory = outputDir.absolutePath))
            return outputDir
                .walkTopDown()
                .first { it.isFile && it.name == fileName }
                .readText()
        } finally {
            outputDir.deleteRecursively()
        }
    }

    @Test
    fun `GIVEN required readOnly property WHEN parsing THEN property is nullable`() {
        assertTrue(accountProperty("id").type.nullable)
    }

    @Test
    fun `GIVEN required writeOnly property WHEN parsing THEN property is nullable`() {
        assertTrue(accountProperty("password").type.nullable)
    }

    @Test
    fun `GIVEN required property without readOnly or writeOnly WHEN parsing THEN property is not nullable`() {
        assertFalse(accountProperty("name").type.nullable)
    }

    @Test
    fun `GIVEN readOnly and writeOnly properties WHEN generating THEN they default to null`() {
        val content = generatedFile("Account.kt")

        assertTrue(content.contains("val id: Long? = null"), content)
        assertTrue(content.contains("val password: String? = null"), content)
        assertTrue(content.contains("val name: String,"), content)
    }

    @Test
    fun `GIVEN response oneOf subtype with required writeOnly property WHEN parsing THEN it is not a required serial name`() {
        val hints =
            spec.models
                .filterIsInstance<ModelSpec.SealedClassSpec>()
                .flatMap { it.subtypeHints.orEmpty() }
                .first { it.subtypeName == "Account" }

        assertEquals(listOf("id", "name"), hints.requiredSerialNames.sorted())
    }

    @Test
    fun `GIVEN request body with required true WHEN parsing THEN body is required`() {
        assertTrue(requestBody("CreateAccount").isRequired)
    }

    @Test
    fun `GIVEN request body with required false WHEN parsing THEN body is optional`() {
        assertFalse(requestBody("SearchAccounts").isRequired)
        assertFalse(requestBody("UploadAvatar").isRequired)
        assertFalse(requestBody("Login").isRequired)
    }

    @Test
    fun `GIVEN request body without required WHEN parsing THEN body stays required`() {
        assertTrue(requestBody("ImportAccounts").isRequired)
    }

    @Test
    fun `GIVEN optional request body WHEN generating THEN parameter is nullable and body is set only when not null`() {
        val content = generatedFile("AccountClient.kt")

        assertTrue(content.contains("request: AccountFilter? = null"), content)
        assertTrue(content.contains("form: UploadAvatarForm? = null"), content)
        assertTrue(content.contains("form: LoginForm? = null"), content)
        assertTrue(content.contains("public suspend fun createAccount(request: Account)"), content)
        assertTrue(content.contains("if (request != null) {"), content)
        assertTrue(content.contains("if (form != null) {"), content)
    }
}
