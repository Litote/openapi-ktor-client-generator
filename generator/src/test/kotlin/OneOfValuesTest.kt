package org.litote.openapi.ktor.client.generator

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import one.of.values.api.model.AnyContent
import one.of.values.api.model.Choice
import one.of.values.api.model.ChoiceFunction
import one.of.values.api.model.ChoiceMode
import one.of.values.api.model.`Get-contentResponse`
import one.of.values.api.model.Scalar
import one.of.values.api.model.`content-file`
import one.of.values.api.model.`content-link`
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** `oneOf` with variants that are not objects, with the compiled `one-of-values-api` snapshot of `one-of-values.json`. */
class OneOfValuesTest {
    private inline fun <reified T> assertJson(
        json: String,
        value: T,
    ) {
        assertEquals(value, Json.decodeFromString<T>(json))
        assertEquals(json, Json.encodeToString<T>(value))
    }

    @Test
    fun `GIVEN array variant THEN it is read and written as an array`() {
        val file = `content-file`(name = "f", size = 1)

        assertJson<`Get-contentResponse`>("""[{"name":"f","size":1}]""", `Get-contentResponse`.ContentDirectory(listOf(file)))
        assertJson<`Get-contentResponse`>("[]", `Get-contentResponse`.ContentDirectory(emptyList()))
        assertJson<`Get-contentResponse`>("""{"name":"f","size":1}""", file)
        assertJson<`Get-contentResponse`>("""{"name":"l","target":"t"}""", `content-link`(name = "l", target = "t"))
    }

    @Test
    fun `GIVEN enum variant THEN it is read and written as a string`() {
        assertJson<Choice>("\"auto\"", Choice.ChoiceMode(ChoiceMode.AUTO))
        assertJson<Choice>("""{"function":"f"}""", ChoiceFunction(function = "f"))
    }

    @Test
    fun `GIVEN only scalar variants THEN the kind of JSON value selects the subtype`() {
        assertJson<Scalar>("\"1\"", Scalar.Text("1"))
        assertJson<Scalar>("1", Scalar.Count(1))
        assertJson<Scalar>("true", Scalar.Flag(true))
        assertFailsWith<SerializationException> { Json.decodeFromString<Scalar>("{}") }
    }

    @Test
    fun `GIVEN oneOf in a oneOf THEN the values of both are read and written`() {
        assertJson<AnyContent>("\"none\"", Choice.ChoiceMode(ChoiceMode.NONE))
        assertJson<AnyContent>("[]", AnyContent.ContentDirectory(emptyList()))
        assertJson<AnyContent>("""{"function":"f"}""", ChoiceFunction(function = "f"))
    }
}
