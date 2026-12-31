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

@Serializable(with = IssueAssignee.Companion::class)
public sealed interface IssueAssignee {
  @Serializable
  @JvmInline
  public value class StringValue(
    public val `value`: String,
  ) : IssueAssignee

  public companion object : JsonContentPolymorphicSerializer<IssueAssignee>(IssueAssignee::class) {
    override fun selectDeserializer(element: JsonElement): DeserializationStrategy<IssueAssignee> = when {
      element is JsonPrimitive && element.isString -> StringValue.serializer()
      else -> User.serializer()
    }
  }
}
