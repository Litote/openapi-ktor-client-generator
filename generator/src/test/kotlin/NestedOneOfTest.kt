package org.litote.openapi.ktor.client.generator

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import nested.one.of.api.model.EventActor
import nested.one.of.api.model.EventSubject
import nested.one.of.api.model.Issue
import nested.one.of.api.model.IssueAssignee
import nested.one.of.api.model.IssueEvent
import nested.one.of.api.model.IssueFields
import nested.one.of.api.model.IssueLabels
import nested.one.of.api.model.IssueLabelsName
import nested.one.of.api.model.IssueTitle
import nested.one.of.api.model.Owner
import nested.one.of.api.model.Team
import nested.one.of.api.model.User
import kotlin.test.Test
import kotlin.test.assertEquals

/** The `oneOf` of the properties, items and map values, with the compiled `nested-one-of-api` snapshot of `nested-one-of.json`. */
class NestedOneOfTest {
    private inline fun <reified T> assertJson(
        json: String,
        value: T,
    ) {
        assertEquals(value, Json.decodeFromString<T>(json))
        assertEquals(json, Json.encodeToString<T>(value))
    }

    @Test
    fun `GIVEN oneOf in properties, items and map values THEN each one has a type`() {
        assertJson(
            """{"assignee":"a","fields":{"b":true,"c":["d"]},"labels":["e",{"name":"f"}],"owner":{"slug":"g"},"title":1}""",
            Issue(
                assignee = IssueAssignee.StringValue("a"),
                fields = mapOf("b" to IssueFields.BooleanValue(true), "c" to IssueFields.ArrayValue(listOf("d"))),
                labels = listOf(IssueLabels.StringValue("e"), IssueLabelsName(name = "f")),
                owner = Team("g"),
                title = IssueTitle.NumberValue(1),
            ),
        )
    }

    @Test
    fun `GIVEN oneOf declared by a component schema THEN its type is used`() {
        val owner: Owner = Issue(owner = User("a"), title = IssueTitle.StringValue("b")).owner

        assertEquals(User("a"), owner)
    }

    @Test
    fun `GIVEN oneOf whose variants cannot be told apart THEN the value is a JsonElement`() {
        assertJson(
            """{"owner":{"login":"a"},"payload":"b","state":"open","title":"c"}""",
            Issue(
                owner = User("a"),
                payload = JsonPrimitive("b"),
                state = JsonPrimitive("open"),
                title = IssueTitle.StringValue("c"),
            ),
        )
    }

    @Test
    fun `GIVEN properties declared again with allOf THEN they have the type of the parent schema or a subtype`() {
        val event = IssueEvent(actor = User("a"), issue = "b", subject = EventSubject.StringValue("c"))

        assertJson("""{"actor":{"login":"a"},"issue":"b","subject":"c"}""", event)
        assertEquals<EventActor?>(User("a"), event.actor)
    }
}
