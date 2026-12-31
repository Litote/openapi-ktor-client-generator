package org.litote.openapi.ktor.client.generator

import `inline`.items.api.client.ClientConfiguration
import `inline`.items.api.client.DefaultReportClient
import `inline`.items.api.client.ReportClient
import `inline`.items.api.model.Choice
import `inline`.items.api.model.Mode
import `inline`.items.api.model.Report
import `inline`.items.api.model.RowList
import `inline`.items.api.model.Values
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.litote.openapi.ktor.client.generator.conformance.RecordingServer
import org.litote.openapi.ktor.client.generator.conformance.SentResponse
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs

class InlineItemsTest {
    private val server = RecordingServer()
    private val client = DefaultReportClient(ClientConfiguration(baseUrl = server.baseUrl))

    @AfterTest
    fun close() = server.close()

    private fun respond(body: String) {
        server.response = { SentResponse(200, mapOf("Content-Type" to "application/json"), body) }
    }

    @Test
    fun `GIVEN inline objects in the arrays and maps of a model WHEN reading it THEN they are typed`() {
        val report =
            Json.decodeFromString<Report>(
                """{"lines":[{"label":"a","status":"open","details":[{"code":1}]}],"sections":{"intro":{"title":"b"}},
                    "matrix":[[{"x":2}]],"optional_items":[null,{"id":"c"}]}""",
            )

        assertEquals(
            Report(
                lines =
                    listOf(
                        Report.Lines(
                            label = "a",
                            status = Report.Lines.Status.OPEN,
                            details = listOf(Report.Lines.Details(1)),
                        ),
                    ),
                sections = mapOf("intro" to Report.Sections("b")),
                matrix = listOf(listOf(Report.Matrix(2))),
                optionalItems = listOf(null, Report.OptionalItems("c")),
            ),
            report,
        )
    }

    @Test
    fun `GIVEN an array component of inline objects WHEN reading it THEN the class of its items has its name`() =
        runTest {
            respond("""[{"cells":["a"],"children":[{"cells":[]}]}]""")

            val rows = assertIs<ReportClient.ListRowsResponseSuccess>(client.listRows()).body

            assertEquals(listOf(RowList(listOf("a"), listOf(RowList(emptyList())))), rows)
        }

    @Test
    fun `GIVEN an array component in a oneOf WHEN reading it THEN it is a value and the class of its items is not a variant`() {
        val choice: Choice = Choice.Values(listOf(Values(1)))

        assertEquals(choice, Json.decodeFromString<Choice>("""[{"value":1}]"""))
        assertEquals(Mode("fast"), Json.decodeFromString<Choice>("""{"kind":"fast"}"""))
        assertFalse(Choice::class.java.isAssignableFrom(Values::class.java))
    }

    @Test
    fun `GIVEN an inline object named like the variant of a oneOf WHEN generating THEN it is not a variant`() {
        assertFalse(Choice::class.java.isAssignableFrom(Report.Mode::class.java))
    }

    @Test
    fun `GIVEN inline objects in an array body WHEN sending it THEN they are written as JSON`() =
        runTest {
            client.createReports(listOf(ReportClient.CreateReportsRequestItem(title = "a")))

            assertEquals("""[{"title":"a"}]""", server.requests.single().body)
        }
}
