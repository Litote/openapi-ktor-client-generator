@file:OptIn(ExperimentalSerializationApi::class)

package subtype.selection.api.model

import kotlin.OptIn
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

@Serializable(with = Note.Companion::class)
public sealed interface Note {
  public companion object : JsonContentPolymorphicSerializer<Note>(Note::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Note> {
      val discriminator = ((element as? JsonObject)?.get("kind") as? JsonPrimitive)?.contentOrNull
      if (discriminator == null) return PlainNote.serializer()
      return when (discriminator) {
        "note" -> PlainNote.serializer()
        "alert" -> AlertNote.serializer()
        else -> throw SerializationException("Unknown value of kind: " + discriminator)
      }
    }
  }
}
