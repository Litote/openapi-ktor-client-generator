package org.litote.openapi.ktor.client.generator

import inline.enums.api.client.ClientConfiguration
import inline.enums.api.client.OrderClient
import inline.enums.api.model.Base
import inline.enums.api.model.Channels
import inline.enums.api.model.Color
import inline.enums.api.model.Order
import inline.enums.api.model.Reaction
import inline.enums.api.model.Stock
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.request.forms.FormDataContent
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.http.ContentType
import io.ktor.http.parametersOf
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.close
import io.ktor.utils.io.readBuffer
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import kotlinx.io.readString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DefaultValueSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.ModelPropertySpec
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import org.litote.openapi.ktor.client.generator.domain.analyzeModelUsage
import org.litote.openapi.ktor.client.generator.domain.enumFieldName
import org.litote.openapi.ktor.client.generator.domain.enumFieldNames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The classes of `inline.enums.api` are the compiled `inline-enums-api` snapshot of `inline-enums.json`. */
class InlineEnumTest {
    private val config = ApiGeneratorConfiguration(openApiFile = "src/test/resources/inline-enums.json")

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun orderProperty(name: String): ModelPropertySpec =
        spec.models
            .filterIsInstance<ModelSpec.DataClassSpec>()
            .first { it.name == "Order" }
            .properties
            .first { it.originalName == name }

    @Test
    fun `GIVEN additionalProperties true WHEN parsing THEN property is a map of JSON elements`() {
        assertEquals(DomainTypeSpec.MapTypeSpec(DomainTypeSpec.JsonTypeSpec()).asNullable(), orderProperty("metadata").type)
        assertEquals(
            DomainTypeSpec.ListTypeSpec(DomainTypeSpec.MapTypeSpec(DomainTypeSpec.JsonTypeSpec())).asNullable(),
            orderProperty("lines").type,
        )
    }

    @Test
    fun `GIVEN additionalProperties false WHEN parsing THEN it does not change the type`() {
        assertEquals(DomainTypeSpec.JsonTypeSpec().asNullable(), orderProperty("sealed").type)
        assertEquals(DomainTypeSpec.InlineTypeSpec("Address").asNullable(), orderProperty("address").type)
    }

    @Test
    fun `GIVEN integer enum WHEN parsing THEN property is a number and not an enum`() {
        val priority = orderProperty("priority")

        assertEquals("1", priority.schemaDefaultValue)
        assertEquals(emptyList(), priority.nestedModels)
    }

    @Test
    fun `GIVEN inline enum of an interface WHEN parsing THEN the implementation uses the type of the interface`() {
        val kind = orderProperty("kind")

        assertEquals(DomainTypeSpec.InlineTypeSpec("Kind", owner = "Base"), kind.type)
        assertEquals(emptyList(), kind.nestedModels)
        assertEquals(DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING), orderProperty("label").type)
        assertEquals(setOf("OrderClient"), analyzeModelUsage(spec)["Base"])
    }

    @Test
    fun `GIVEN json WHEN decoding the generated model THEN inline enums and maps are read`() {
        val json =
            """{"id":"1","kind":"order","label":"fixed","precision":"month","statusByItem":{"a":"sent"},"metadata":{"k":2}}"""

        val order = Json.decodeFromString<Order>(json)

        val base: Base = order
        assertEquals(Base.Kind.ORDER, base.kind)
        assertEquals(Base.Precision.MONTH, base.precision)
        assertEquals("fixed", base.label)
        assertEquals(mapOf("a" to Order.StatusByItem.SENT), order.statusByItem)
        assertEquals(mapOf("k" to JsonPrimitive(2)), order.metadata)
    }

    @Test
    fun `GIVEN default value of an inline enum starting with a digit WHEN creating the model THEN it is used`() {
        assertEquals(Base.Precision.`1D`, Order(id = "1", kind = Base.Kind.ORDER, label = "l").precision)
    }

    @Test
    fun `GIVEN map component schemas WHEN parsing THEN references are replaced by the map type`() {
        val string = DomainTypeSpec.PrimitiveSpec(DomainTypeSpec.PrimitiveSpec.KindSpec.STRING)

        assertEquals(DomainTypeSpec.MapTypeSpec(string).asNullable(), orderProperty("labels").type)
        assertEquals(DomainTypeSpec.MapTypeSpec(DomainTypeSpec.JsonTypeSpec()).asNullable(), orderProperty("freeMap").type)
        val labelsResponse =
            spec.clients
                .flatMap { it.operations }
                .first { it.name == "GetLabels" }
                .responses
                .first()
        assertEquals(DomainTypeSpec.MapTypeSpec(string), labelsResponse.bodyType)
        assertTrue(spec.models.none { it.name in setOf("Labels", "FreeMap", "Tree", "Stocks") })
    }

    @Test
    fun `GIVEN recursive map component schema WHEN parsing THEN the recursion stops on a JSON element`() {
        assertEquals(DomainTypeSpec.MapTypeSpec(DomainTypeSpec.JsonTypeSpec()).asNullable(), orderProperty("tree").type)
    }

    @Test
    fun `GIVEN map component schemas WHEN decoding THEN their content is kept`() {
        val order =
            Json.decodeFromString<Order>(
                """{"id":"1","kind":"order","label":"l","labels":{"a":"b"},"channels":{"x":"e-mail"},"stocks":{"y":[{"count":3}]}}""",
            )

        assertEquals(mapOf("a" to "b"), order.labels)
        assertEquals(mapOf("x" to Channels.E_MAIL), order.channels)
        assertEquals(mapOf("y" to listOf(Stock(3))), order.stocks)
    }

    @Test
    fun `GIVEN enum values with the same constant name WHEN naming THEN every value has its own constant`() {
        assertEquals(listOf("PLUS_1", "MINUS_1", "HEART"), enumFieldNames(listOf("+1", "-1", "heart")).values.toList())
        assertEquals(listOf("NAME", "MINUS_NAME"), enumFieldNames(listOf("name", "-name")).values.toList())
        assertEquals(listOf("ASC", "ASC_2"), enumFieldNames(listOf("asc", "ASC")).values.toList())
        assertEquals(listOf("IN_PROGRESS", "EMPTY"), enumFieldNames(listOf("in-progress", "")).values.toList())
        assertEquals(listOf("+1", "-1", "heart"), Reaction.entries.map { it.serialName() })
    }

    @Test
    fun `GIVEN default value with an ambiguous constant name WHEN creating the model THEN it is the declared value`() {
        assertEquals("-name", Order(id = "1", kind = Base.Kind.ORDER, label = "l").sort?.serialName())
        assertEquals(
            DefaultValueSpec.EnumDefaultSpec("OrderBy", "MINUS_DATE"),
            spec.clients
                .flatMap { it.operations }
                .flatMap { it.parameters }
                .first { it.originalName == "order_by" }
                .defaultValue,
        )
    }

    @Test
    fun `GIVEN enum values without letter or digit WHEN naming their constants THEN the names are valid identifiers`() {
        assertEquals(listOf("EMPTY", "ASTERISK", "SOLIDUS", "LOW_LINE"), listOf("", "*", "/", "_").map { it.enumFieldName })
        assertEquals("IN_PROGRESS", "in-progress".enumFieldName)
    }

    /** The body given to the HTTP client by [call]; the request is not sent. */
    private suspend fun sentBody(call: suspend (OrderClient) -> Unit): Any {
        var body: Any? = null
        val capturingPlugin =
            createClientPlugin("CapturingPlugin") {
                onRequest { _, content ->
                    body = content
                    error("request captured")
                }
            }
        HttpClient(CIO) { install(capturingPlugin) }.use { httpClient ->
            call(OrderClient(ClientConfiguration(client = httpClient, exceptionLogger = {})))
        }
        return assertNotNull(body)
    }

    @Test
    fun `GIVEN url encoded form with enums WHEN sending THEN the values of the spec are sent`() =
        runTest {
            val body =
                sentBody { client ->
                    client.placeOrder(
                        OrderClient.PlaceOrderForm(
                            status = OrderClient.PlaceOrderFormStatus.IN_PROGRESS,
                            channels = listOf(OrderClient.PlaceOrderFormChannels.E_MAIL, OrderClient.PlaceOrderFormChannels.SMS),
                            tags = listOf("a", "b"),
                            ids = setOf(1L, 2L),
                            color = Color.DARK_RED,
                        ),
                    )
                }

            assertEquals(
                parametersOf(
                    "status" to listOf("in-progress"),
                    "channels" to listOf("e-mail", "sms"),
                    "color" to listOf("dark-red"),
                    "tags" to listOf("a", "b"),
                    "ids" to listOf("1", "2"),
                ),
                assertIs<FormDataContent>(body).formData,
            )
        }

    @Test
    fun `GIVEN multipart form with enums WHEN sending THEN the values of the spec are sent`() =
        runTest {
            val body =
                sentBody { client ->
                    client.importOrders(
                        OrderClient.ImportOrdersForm(
                            upload = OrderClient.ImportOrdersFormFile("x".encodeToByteArray(), ContentType.Text.Plain),
                            `file` = OrderClient.ImportOrdersFormFileEnum.JSON_LINES,
                            formats = listOf(OrderClient.ImportOrdersFormFormats.A_B, OrderClient.ImportOrdersFormFormats.C),
                            tags = listOf("tag-a", "tag-b"),
                            ids = listOf(101L, 102L),
                            color = Color.DARK_RED,
                        ),
                    )
                }

            val channel = ByteChannel()
            launch {
                assertIs<MultiPartFormDataContent>(body).writeTo(channel)
                channel.close()
            }
            val parts = channel.readBuffer().readString().split("\r\n")
            assertEquals(1, parts.count { it == "json-lines" }, parts.toString())
            assertEquals(listOf("a-b", "c"), parts.filter { it == "a-b" || it == "c" })
            assertEquals(listOf("tag-a", "tag-b"), parts.filter { it.startsWith("tag-") })
            assertEquals(listOf("101", "102"), parts.filter { it == "101" || it == "102" })
            assertEquals(1, parts.count { it == "dark-red" }, parts.toString())
        }
}
