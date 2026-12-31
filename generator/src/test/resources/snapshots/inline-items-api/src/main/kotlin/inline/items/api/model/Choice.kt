@file:OptIn(ExperimentalSerializationApi::class)

package `inline`.items.api.model

import kotlin.OptIn
import kotlin.collections.List
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement

@Serializable(with = Choice.Companion::class)
public sealed interface Choice {
  @Serializable
  @JvmInline
  public value class Values(
    public val `value`: List<`inline`.items.api.model.Values>,
  ) : Choice

  public companion object : JsonContentPolymorphicSerializer<Choice>(Choice::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Choice> = when {
      element is JsonArray -> Values.serializer()
      else -> Mode.serializer()
    }
  }
}
