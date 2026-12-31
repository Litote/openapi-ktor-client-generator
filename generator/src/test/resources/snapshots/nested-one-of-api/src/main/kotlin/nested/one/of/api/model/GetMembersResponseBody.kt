@file:OptIn(ExperimentalSerializationApi::class)

package nested.one.of.api.model

import kotlin.OptIn
import kotlin.String
import kotlin.jvm.JvmInline
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

@Serializable(with = GetMembersResponseBody.Companion::class)
public sealed interface GetMembersResponseBody {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : GetMembersResponseBody

  public companion object : JsonContentPolymorphicSerializer<GetMembersResponseBody>(GetMembersResponseBody::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<GetMembersResponseBody> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      else -> User.serializer()
    }
  }
}
