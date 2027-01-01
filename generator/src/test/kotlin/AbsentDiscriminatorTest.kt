package org.litote.openapi.ktor.client.generator

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import subtype.selection.api.model.Episode
import subtype.selection.api.model.Note
import subtype.selection.api.model.PlainNote
import subtype.selection.api.model.Playable
import subtype.selection.api.model.Track
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** The JSON of a `oneOf` whose discriminator is absent or null, since a class does not require it. */
class AbsentDiscriminatorTest {
    private val json = Json { coerceInputValues = true }

    @Test
    fun `GIVEN several classes with an optional discriminator WHEN it is absent THEN the class is selected from the properties`() {
        assertEquals(Track(album = "a", name = "n"), json.decodeFromString<Playable>("""{ "name": "n", "album": "a" }"""))
        assertEquals(Episode(show = "s", name = "n"), json.decodeFromString<Playable>("""{ "name": "n", "show": "s" }"""))
    }

    @Test
    fun `GIVEN a null discriminator WHEN decoding THEN it is read as an absent one`() {
        assertEquals(Episode(show = "s"), json.decodeFromString<Playable>("""{ "type": null, "show": "s" }"""))
    }

    @Test
    fun `GIVEN a single class with an optional discriminator WHEN it is absent THEN this class is selected`() {
        assertEquals(PlainNote(text = "t"), json.decodeFromString<Note>("""{ "text": "t" }"""))
    }

    @Test
    fun `GIVEN an unknown value of the discriminator WHEN decoding THEN it is rejected`() {
        assertFailsWith<SerializationException> { json.decodeFromString<Note>("""{ "kind": "other", "text": "t" }""") }
    }
}
