package explicit.`null`.api.client

import kotlin.Nothing
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/**
 * An optional property that accepts null: it is [Absent] from the JSON, or has a [Value], which can be null.
 */
@Serializable(with = OptionalSerializer::class)
public sealed interface Optional<out T> {
  /**
   * The value, or null when the property is absent or null.
   */
  public val valueOrNull: T?

  /**
   * The property is not in the JSON.
   */
  public data object Absent : Optional<Nothing> {
    override val valueOrNull: Nothing?
      get() = null
  }

  /**
   * The property is in the JSON, even when [value] is null.
   */
  public data class Value<out T>(
    public val `value`: T,
  ) : Optional<T> {
    override val valueOrNull: T?
      get() = value
  }
}

/**
 * Reads and writes an [Optional] as its value.
 */
public class OptionalSerializer<T>(
  private val valueSerializer: KSerializer<T>,
) : KSerializer<Optional<T>> {
  override val descriptor: SerialDescriptor = valueSerializer.descriptor

  override fun serialize(encoder: Encoder, `value`: Optional<T>) {
    when (value) {
      is Optional.Absent -> throw SerializationException("An absent value cannot be serialized")
      is Optional.Value -> encoder.encodeSerializableValue(valueSerializer, value.value)
    }
  }

  override fun deserialize(decoder: Decoder): Optional<T> = Optional.Value(decoder.decodeSerializableValue(valueSerializer))
}
