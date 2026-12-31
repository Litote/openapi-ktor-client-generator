package org.litote.openapi.ktor.client.generator

import `inline`.variants.api.client.LabelClient
import `inline`.variants.api.model.DeleteLabelsRequest
import `inline`.variants.api.model.DeleteLabelsRequestIds
import `inline`.variants.api.model.DeleteLabelsRequestNames
import `inline`.variants.api.model.Event
import `inline`.variants.api.model.EventLabelCreated
import `inline`.variants.api.model.EventLabelDeleted
import `inline`.variants.api.model.`IssuesAdd-labelsRequest`
import `inline`.variants.api.model.IssuesAddLabelsRequestLabels
import `inline`.variants.api.model.Label
import `inline`.variants.api.model.Modalities
import `inline`.variants.api.model.MoveBodyRequestPosition
import `inline`.variants.api.model.MoveLabelRequest
import `inline`.variants.api.model.MoveLabelResponse
import `inline`.variants.api.model.MoveResultResponsePosition
import `inline`.variants.api.model.SendClosedRequest
import `inline`.variants.api.model.SendClosedRequestNamedLabel
import `inline`.variants.api.model.SendClosedRequestObject
import `inline`.variants.api.model.SetLabelsRequest
import `inline`.variants.api.model.SetLabelsRequestLabelId
import `inline`.variants.api.model.SetLabelsResponse
import `inline`.variants.api.model.Settings
import `inline`.variants.api.model.SettingsContent
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * `oneOf` with variants declared inline, and schemas that do not describe their content, with the compiled
 * `inline-variants-api` snapshot of `inline-variants.json`.
 */
class InlineVariantsTest {
    private inline fun <reified T> assertJson(
        json: String,
        value: T,
    ) {
        assertEquals(value, Json.decodeFromString<T>(json))
        assertEquals(json, Json.encodeToString<T>(value))
    }

    @Test
    fun `GIVEN request with inline variants THEN each of them is sent as declared`() {
        assertJson<`IssuesAdd-labelsRequest`>("""{"labels":["a"]}""", IssuesAddLabelsRequestLabels(listOf("a")))
        assertJson<`IssuesAdd-labelsRequest`>("""["a"]""", `IssuesAdd-labelsRequest`.ArrayValue(listOf("a")))
        assertJson<`IssuesAdd-labelsRequest`>("\"a\"", `IssuesAdd-labelsRequest`.StringValue("a"))
    }

    @Test
    fun `GIVEN reference and inline variant THEN both are subtypes`() {
        assertJson<SetLabelsRequest>("""{"name":"n"}""", Label("n"))
        assertJson<SetLabelsRequest>("""{"id":1}""", SetLabelsRequestLabelId(1))
        assertJson<SetLabelsResponse>("""[{"name":"n"}]""", SetLabelsResponse.ArrayValue(listOf(Label("n"))))
    }

    @Test
    fun `GIVEN component with inline variants THEN they are named after their constant and selected from it`() {
        assertJson<Event>(
            """{"data":{"name":"n"},"event":"label.created"}""",
            EventLabelCreated(Label("n"), EventLabelCreated.Event.LABEL_CREATED),
        )
        assertJson<Event>("""{"data":"n","event":"label.deleted"}""", EventLabelDeleted("n", EventLabelDeleted.Event.LABEL_DELETED))
    }

    @Test
    fun `GIVEN schemas that do not describe their content THEN no data is lost`() {
        assertJson(
            """{"content":"text","free":{"a":1},"union":"u"}""",
            Settings(content = SettingsContent.StringValue("text"), free = buildJsonObject { put("a", 1) }, union = JsonPrimitive("u")),
        )
    }

    @Test
    fun `GIVEN oneOf of an object schema THEN its variants are sent`() {
        assertJson<DeleteLabelsRequest>("""{"ids":[1]}""", DeleteLabelsRequestIds(listOf(1)))
        assertJson<DeleteLabelsRequest>("""{"names":["a"]}""", DeleteLabelsRequestNames(listOf("a")))
    }

    @Test
    fun `GIVEN component request body and response with inline variants THEN they are read and written`() {
        assertJson<MoveLabelRequest>("""{"position":1}""", MoveBodyRequestPosition(1))
        assertJson<MoveLabelRequest>("true", MoveLabelRequest.MoveBodyRequestBooleanValue(true))
        assertJson<MoveLabelResponse>("""{"position":1}""", MoveResultResponsePosition(1))
        assertJson<MoveLabelResponse>("1.5", MoveLabelResponse.MoveResultResponseNumberValue(1.5))
        assertJson<MoveLabelResponse>("\"a\"", MoveLabelResponse.MoveResultResponseStringValue("a"))
    }

    @Test
    fun `GIVEN closed object and allOf variants THEN both are sent`() {
        assertEquals("{}", Json.encodeToString<SendClosedRequest>(SendClosedRequestObject))
        assertJson<SendClosedRequest>("""{"name":"n"}""", SendClosedRequestNamedLabel("n"))
    }

    @Test
    fun `GIVEN component array of inline enum THEN it is a list of this enum`() {
        assertJson(
            """{"content":"a","modalities":["text","audio"]}""",
            Settings(content = SettingsContent.StringValue("a"), modalities = listOf(Modalities.TEXT, Modalities.AUDIO)),
        )
    }

    @Test
    fun `GIVEN oneOf that only restricts the declared properties THEN the request is a class with these properties`() {
        assertJson("""{"alerts":1,"name":"n"}""", LabelClient.CreateCampaignRequest(name = "n", alerts = 1))
    }

    @Test
    fun `GIVEN nullable variant THEN the response accepts any JSON`() {
        val body: JsonElement = LabelClient.GetNullableResponseSuccess(JsonNull).body

        assertEquals(JsonNull, body)
    }
}
