package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.ClientConfigurationSpec
import org.litote.openapi.ktor.client.generator.domain.ClientSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.ResponseEntrySpec
import org.litote.openapi.ktor.client.generator.domain.analyzeModelUsage
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class BinaryResponseTest {
    private val config =
        ApiGeneratorConfiguration(
            openApiFile = "src/test/resources/binary-responses.json",
            outputDirectory = "build/binary-response-test",
            basePackage = "binary.test",
        )

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun operation(name: String): OperationSpec = spec.clients.flatMap { it.operations }.first { it.name == name }

    private fun successEntry(name: String): ResponseEntrySpec = operation(name).responses.first { it.isSuccess }

    @Test
    fun `GIVEN octet-stream response without schema WHEN parsing THEN body type is binary`() {
        (val bodyType, val contentTypes) = successEntry("DownloadFile")

        assertIs<DomainTypeSpec.BinaryTypeSpec>(bodyType)
        assertEquals(listOf("application/octet-stream"), contentTypes)
    }

    @Test
    fun `GIVEN octet-stream response with json error WHEN parsing THEN error body keeps model type`() {
        (val bodyType, val contentTypes) = operation("DownloadFile").responses.first { !it.isSuccess }

        assertEquals(DomainTypeSpec.ModelReferenceSpec("Error"), bodyType)
        assertTrue(contentTypes.isEmpty())
    }

    @Test
    fun `GIVEN image response WHEN parsing THEN body type is binary`() {
        (val bodyType, val contentTypes) = successEntry("GetImage")

        assertIs<DomainTypeSpec.BinaryTypeSpec>(bodyType)
        assertEquals(listOf("image/png"), contentTypes)
    }

    @Test
    fun `GIVEN text plain response WHEN parsing THEN body type is String`() {
        (val bodyType, val contentTypes) = successEntry("GetReport")

        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), bodyType)
        assertEquals(listOf("text/plain"), contentTypes)
    }

    @Test
    fun `GIVEN text csv response with charset WHEN parsing THEN body type is String and content type is normalized`() {
        (val bodyType, val contentTypes) = successEntry("ExportCsv")

        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), bodyType)
        assertEquals(listOf("text/csv"), contentTypes)
    }

    @Test
    fun `GIVEN wildcard response with binary schema WHEN parsing THEN body type is binary`() {
        (val bodyType, val contentTypes) = successEntry("Download")

        assertIs<DomainTypeSpec.BinaryTypeSpec>(bodyType)
        assertTrue(contentTypes.isEmpty())
    }

    @Test
    fun `GIVEN json and pdf responses WHEN parsing THEN json schema wins`() {
        (val bodyType, val contentTypes) = successEntry("GetDocument")

        assertEquals(DomainTypeSpec.ModelReferenceSpec("Document"), bodyType)
        assertTrue(contentTypes.isEmpty())
    }

    @Test
    fun `GIVEN binary response WHEN analyzeModelUsage THEN no model is referenced`() {
        val binarySpec =
            GenerationSpec(
                clientConfiguration =
                    ClientConfigurationSpec(
                        serverUrl = "https://example.com",
                        securitySchemes = emptyList(),
                        componentParameters = emptyList(),
                    ),
                clients =
                    listOf(
                        ClientSpec(
                            name = "FilesClient",
                            operations =
                                listOf(
                                    OperationSpec(
                                        name = "download",
                                        path = "/download",
                                        method = "GET",
                                        parameters = emptyList(),
                                        responses =
                                            listOf(
                                                ResponseEntrySpec(
                                                    statusCodes = listOf(200),
                                                    bodyType = DomainTypeSpec.BinaryTypeSpec(),
                                                    isSuccess = true,
                                                ),
                                            ),
                                    ),
                                ),
                        ),
                    ),
                models = listOf(ModelSpec.DataClassSpec(name = "Unused", properties = emptyList())),
            )

        val usage = analyzeModelUsage(binarySpec)

        assertEquals(emptySet(), usage["Unused"])
    }

    @Test
    fun `GIVEN binary type WHEN toggling nullability THEN nullable flag is updated`() {
        val binary = DomainTypeSpec.BinaryTypeSpec()

        assertTrue(binary.asNullable().nullable)
        assertTrue(!binary.asNullable().asNonNullable().nullable)
        assertTrue(!binary.isPrimitive)
    }

    @Test
    fun `GIVEN binary and text responses WHEN generating THEN client reads ByteArray and String bodies with accept header`() {
        File(config.outputDirectory).deleteRecursively()

        val result = generate(config)

        assertTrue(result.isSuccess, "Generation should succeed: $result")
        val clientSource =
            File(config.outputDirectory)
                .walkTopDown()
                .first { it.name == "FilesClient.kt" }
                .readText()
        assertTrue("body: ByteArray" in clientSource, clientSource)
        assertTrue("response.body<ByteArray>()" in clientSource, clientSource)
        assertTrue("response.body<String>()" in clientSource, clientSource)
        assertTrue("accept(ContentType.parse(\"application/octet-stream\"))" in clientSource, clientSource)
        assertTrue("accept(ContentType.parse(\"image/png\"))" in clientSource, clientSource)
        assertTrue("accept(ContentType.parse(\"text/csv\"))" in clientSource, clientSource)
    }

    @Test
    fun `GIVEN binary response WHEN generating THEN client declares a streaming variant reading a ByteReadChannel`() {
        val clientSource = generateFilesClient("build/binary-response-streaming-test")

        assertTrue(
            "public suspend fun <T> downloadFileStreaming(id: String, block: suspend (DownloadFileStreamingResponse) -> T): T" in
                clientSource,
            clientSource,
        )
        assertTrue("public suspend fun <T> getImageStreaming(" in clientSource, clientSource)
        assertTrue("public suspend fun <T> downloadStreaming(" in clientSource, clientSource)
        assertTrue("override val body: ByteReadChannel" in clientSource, clientSource)
        assertTrue("OperationResponse<ByteReadChannel>" in clientSource, clientSource)
        assertTrue("configuration.client.prepareGet(" in clientSource, clientSource)
        assertTrue(".execute { response ->" in clientSource, clientSource)
        assertTrue("DownloadFileStreamingResponseSuccess(response.bodyAsChannel(), response.headers)" in clientSource, clientSource)
        assertTrue("if (blockInvoked) throw e" in clientSource, clientSource)
        assertTrue("return block(FilesClient.DownloadFileStreamingResponseUnknownFailure(500))" in clientSource, clientSource)
    }

    @Test
    fun `GIVEN binary response with json error WHEN generating THEN streaming failure body keeps the model type`() {
        val clientSource = generateFilesClient("build/binary-response-streaming-failure-test")

        assertTrue(
            "FilesClient.DownloadFileStreamingResponseFailure(response.body<Error>(), response.headers)" in clientSource,
            clientSource,
        )
        assertTrue("OperationResponseFailure<Error>" in clientSource, clientSource)
    }

    @Test
    fun `GIVEN text or json response WHEN generating THEN no streaming variant is generated`() {
        val clientSource = generateFilesClient("build/binary-response-no-streaming-test")

        assertTrue("getReportStreaming" !in clientSource, clientSource)
        assertTrue("exportCsvStreaming" !in clientSource, clientSource)
        assertTrue("getDocumentStreaming" !in clientSource, clientSource)
    }

    @Test
    fun `GIVEN streaming variant WHEN generating THEN streaming response classes are not serializable data classes`() {
        val clientSource = generateFilesClient("build/binary-response-streaming-class-test")

        assertTrue("public sealed class DownloadFileStreamingResponse :" in clientSource, clientSource)
        assertTrue("public class DownloadFileStreamingResponseSuccess(" in clientSource, clientSource)
        assertTrue("public class DownloadFileStreamingResponseUnknownFailure(" in clientSource, clientSource)
        val streamingBlock =
            clientSource
                .substringAfter(
                    "public sealed class DownloadFileStreamingResponse",
                ).substringBefore("@Serializable")
        assertTrue("@Transient" !in streamingBlock, streamingBlock)
    }

    private fun generateFilesClient(outputDirectory: String): String {
        File(outputDirectory).deleteRecursively()
        val result = generate(config.copy(outputDirectory = outputDirectory))
        assertTrue(result.isSuccess, "Generation should succeed: $result")
        return File(outputDirectory)
            .walkTopDown()
            .first { it.name == "FilesClient.kt" }
            .readText()
    }
}
