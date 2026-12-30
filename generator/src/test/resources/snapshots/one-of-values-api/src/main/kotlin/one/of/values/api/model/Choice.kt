@file:OptIn(ExperimentalSerializationApi::class)

package one.of.values.api.model

import kotlin.OptIn
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = Choice.Companion::class)
public sealed interface Choice : AnyContent {
  @Serializable
  @JvmInline
  public value class ChoiceMode(
    public val `value`: one.of.values.api.model.ChoiceMode,
  ) : Choice

  public companion object : JsonContentPolymorphicSerializer<Choice>(Choice::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<Choice> = when {
      element is JsonPrimitive && element.isString -> ChoiceMode.serializer()
      else -> ChoiceFunction.serializer()
    }
  }
}
