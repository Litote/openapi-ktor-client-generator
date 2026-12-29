@file:OptIn(ExperimentalSerializationApi::class)

package one.of.values.api.model

import kotlin.OptIn
import kotlin.collections.List
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = AnyContent.Companion::class)
public sealed interface AnyContent {
  @Serializable
  @JvmInline
  public value class ContentDirectory(
    public val `value`: List<`content-file`>,
  ) : AnyContent

  public companion object : JsonContentPolymorphicSerializer<AnyContent>(AnyContent::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<AnyContent> {
      val keys = (element as? JsonObject)?.keys ?: emptySet()
      return when {
        element is JsonArray -> ContentDirectory.serializer()
        element is JsonPrimitive && element.isString -> Choice.ChoiceMode.serializer()
        listOf("function").all { it in keys } -> ChoiceFunction.serializer()
        else -> `content-link`.serializer()
      }
    }
  }
}
