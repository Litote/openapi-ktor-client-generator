package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.ResponseEntrySpec
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Responses declared with a status code range (`4XX`) or as `default`.
 */
class RangeResponseTest {
    private val testSpec = "src/test/resources/range-responses.json"

    private val spec: GenerationSpec by lazy {
        val configuration = ApiGeneratorConfiguration(openApiFile = testSpec, outputDirectory = "")
        OpenApiSpecificationParser(configuration).parse { true }
    }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    private fun modelType(name: String): DomainTypeSpec = DomainTypeSpec.ModelReferenceSpec(name)

    private val generatedClient: String by lazy {
        val outputDir = Files.createTempDirectory("range-responses-test").toFile()
        try {
            val result = generate(ApiGeneratorConfiguration(openApiFile = testSpec, outputDirectory = outputDir.absolutePath))
            assertTrue(result.isSuccess, "Generation should succeed: $result")
            outputDir
                .walkTopDown()
                .single { it.name == "PetClient.kt" }
                .readText()
        } finally {
            outputDir.deleteRecursively()
        }
    }

    /** The `when` branches of the operation [name] in the implementation class. */
    private fun whenBranches(name: String): List<String> =
        generatedClient
            .substringAfter("override suspend fun $name(")
            .substringAfter("when (response.status.value) {")
            .lines()
            .map { it.trim() }
            .takeWhile { it != "}" }
            .filter { it.isNotEmpty() }

    @Test
    fun `GIVEN codes ranges and default WHEN parsing THEN entries are ordered by precedence and grouped by body`() {
        val responses = operation("GetPet").responses

        assertEquals(
            listOf(
                ResponseEntrySpec(statusCodes = listOf(200), bodyType = modelType("Pet"), isSuccess = true),
                ResponseEntrySpec(statusCodes = listOf(404), bodyType = modelType("NotFound"), isSuccess = false),
                ResponseEntrySpec(
                    statusCodes = emptyList(),
                    statusRanges = listOf(4),
                    isDefault = true,
                    bodyType = modelType("Error"),
                    isSuccess = false,
                ),
                ResponseEntrySpec(
                    statusCodes = emptyList(),
                    statusRanges = listOf(5),
                    bodyType = modelType("ServerError"),
                    isSuccess = false,
                ),
            ),
            responses.map { it.copy(headers = emptyList()) },
        )
        assertEquals(listOf("Retry-After"), responses.last().headers.map { it.originalName })
    }

    @Test
    fun `GIVEN a 2XX range WHEN parsing THEN the entry is a success and default stays a failure`() {
        val responses = operation("DeletePet").responses

        (val statusRanges, val successBodyType = bodyType) = responses.single { it.isSuccess }
        assertEquals(listOf(2), statusRanges)
        assertEquals(null, successBodyType)

        (val isDefault, val failureBodyType = bodyType) = responses.single { !it.isSuccess }
        assertTrue(isDefault)
        assertEquals(modelType("Error"), failureBodyType)
    }

    @Test
    fun `GIVEN only a default response WHEN parsing THEN it is the success response`() {
        (val isSuccess, val isDefault, val bodyType) = operation("ListPets").responses.single()

        assertTrue(isSuccess)
        assertTrue(isDefault)
        assertEquals(DomainTypeSpec.ListTypeSpec(modelType("Pet")), bodyType)
    }

    @Test
    fun `GIVEN several inline bodies with a range WHEN parsing THEN the range names the inline model`() {
        val names = operation("UpdatePet").inlineModels.map { it.name }

        assertEquals(listOf("UpdatePetResponse200Body", "UpdatePetResponse4XXBody"), names)
    }

    @Test
    fun `GIVEN codes ranges and default WHEN generating THEN codes come before ranges and default skips the undeclared 2xx and 3xx`() {
        assertEquals(
            listOf(
                "200 -> PetClient.GetPetResponseSuccess(response.body<Pet>(), response.headers)",
                "404 -> PetClient.GetPetResponseFailure404(response.body<NotFound>(), response.headers)",
                "in 400..499 -> PetClient.GetPetResponseFailureDefault(response.body<Error>(), response.headers)",
                "in 500..599 -> PetClient.GetPetResponseFailure(response.body<ServerError>(), response.headers)",
                "in 200..299 -> PetClient.GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))",
                "in 300..399 -> PetClient.GetPetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))",
                "else -> PetClient.GetPetResponseFailureDefault(response.body<Error>(), response.headers)",
            ),
            whenBranches("getPet"),
        )
    }

    @Test
    fun `GIVEN a success default WHEN generating THEN it matches the 2xx codes and other codes are unknown failures`() {
        assertEquals(
            listOf(
                "in 200..299 -> PetClient.ListPetsResponseSuccess(response.body<List<Pet>>(), response.headers)",
                "else -> PetClient.ListPetsResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))",
            ),
            whenBranches("listPets"),
        )
    }

    @Test
    fun `GIVEN a 2XX range without body and a default WHEN generating THEN both have a branch`() {
        assertEquals(
            listOf(
                "in 200..299 -> PetClient.DeletePetResponseSuccess(response.headers)",
                "in 300..399 -> PetClient.DeletePetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))",
                "else -> PetClient.DeletePetResponseFailure(response.body<Error>(), response.headers)",
            ),
            whenBranches("deletePet"),
        )
    }

    @Test
    fun `GIVEN a 2XX range after a failure code WHEN generating THEN every success class has a distinct name`() {
        assertEquals(
            listOf(
                "200 -> PetClient.GetPetStatusResponseSuccess200(response.body<Pet>(), response.headers)",
                "404 -> PetClient.GetPetStatusResponseFailure404(response.body<NotFound>(), response.headers)",
                "in 200..299 -> PetClient.GetPetStatusResponseSuccess(response.headers)",
                "in 300..399 -> PetClient.GetPetStatusResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))",
                "else -> PetClient.GetPetStatusResponseFailure(response.body<Error>(), response.headers)",
            ),
            whenBranches("getPetStatus"),
        )
    }

    @Test
    fun `GIVEN a status code outside 100 to 599 WHEN parsing THEN the response is ignored`() {
        val responses = operation("GetPetStatus").responses

        assertEquals(listOf(200, 404), responses.flatMap { it.statusCodes })
    }

    @Test
    fun `GIVEN statuses without body that declare a content WHEN generating THEN no body is read`() {
        assertEquals(
            listOf(
                "200 -> PetClient.ArchivePetResponseSuccess200(response.body<Pet>(), response.headers)",
                "204 -> PetClient.ArchivePetResponseSuccess(response.headers)",
                "304 -> PetClient.ArchivePetResponseFailure304(response.headers)",
                "404 -> PetClient.ArchivePetResponseFailure(response.body<NotFound>(), response.headers)",
                "else -> PetClient.ArchivePetResponseUnknownFailure(response.status.value, response.headers, rawBodyText(response))",
            ),
            whenBranches("archivePet"),
        )
    }

    @Test
    fun `GIVEN a reference to a 204 response that declares a content WHEN parsing THEN it has headers and no body`() {
        val operation = operation("DeletePhoto")

        (val statusCodes, val bodyType, val headers) = operation.responses.single()
        assertEquals(listOf(204, 205), statusCodes)
        assertEquals(null, bodyType)
        assertEquals(listOf("X-Trace"), headers.map { it.originalName })
        assertEquals(emptyList(), operation.inlineModels)
    }
}
