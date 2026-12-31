package org.litote.openapi.ktor.client.generator

import kotlinx.serialization.json.Json
import variant.kinds.api.model.DescribedLabels
import variant.kinds.api.model.DetailedError
import variant.kinds.api.model.Error
import variant.kinds.api.model.FlagSetting
import variant.kinds.api.model.GroupSetting
import variant.kinds.api.model.Label
import variant.kinds.api.model.Labels
import variant.kinds.api.model.LargePage
import variant.kinds.api.model.ListSetting
import variant.kinds.api.model.NamedLabels
import variant.kinds.api.model.NumberSetting
import variant.kinds.api.model.Page
import variant.kinds.api.model.Setting
import variant.kinds.api.model.SimpleError
import variant.kinds.api.model.SmallPage
import variant.kinds.api.model.TextSetting
import kotlin.test.Test
import kotlin.test.assertEquals

/** `oneOf` whose variants have the same properties, with the compiled `variant-kinds-api` snapshot of `variant-kinds.json`. */
class VariantKindsTest {
    private inline fun <reified T> assertJson(
        json: String,
        value: T,
    ) {
        assertEquals(value, Json.decodeFromString<T>(json))
        assertEquals(json, Json.encodeToString<T>(value))
    }

    @Test
    fun `GIVEN arrays of strings or objects THEN the first item selects the variant`() {
        assertJson<Error>("""{"errors":["b"],"message":"a"}""", SimpleError(listOf("b"), "a"))
        assertJson<Error>("""{"errors":[{"code":"b"}],"message":"a"}""", DetailedError(listOf(DetailedError.Errors("b")), "a"))
        assertJson<Labels>("""{"labels":["a"]}""", NamedLabels(listOf("a")))
        assertJson<Labels>("""{"labels":[{"name":"a"}]}""", DescribedLabels(listOf(Label("a"))))
    }

    @Test
    fun `GIVEN values of several types THEN the kind of value selects the variant`() {
        assertJson<Setting>("""{"value":"1"}""", TextSetting("1"))
        assertJson<Setting>("""{"value":1}""", NumberSetting(1))
        assertJson<Setting>("""{"value":true}""", FlagSetting(true))
        assertJson<Setting>("""{"value":{"name":"a"}}""", GroupSetting(Label("a")))
        assertJson<Setting>("""{"value":[1]}""", ListSetting(listOf(1)))
    }

    @Test
    fun `GIVEN variants with different properties THEN the type is used before the number of properties`() {
        assertJson<Page>("""{"id":"a","next":1}""", SmallPage("a", 1))
        assertJson<Page>("""{"id":"a","next":"b"}""", LargePage(id = "a", next = "b"))
    }

    @Test
    fun `GIVEN a missing null or empty property THEN a variant is still selected`() {
        listOf("""{"message":"a"}""", """{"message":"a","errors":null}""", """{"message":"a","errors":[]}""").forEach { json ->
            Json.decodeFromString<Error>(json)
        }
        Json.decodeFromString<Labels>("{}")
        Json.decodeFromString<Labels>("""{"labels":[]}""")
    }
}
