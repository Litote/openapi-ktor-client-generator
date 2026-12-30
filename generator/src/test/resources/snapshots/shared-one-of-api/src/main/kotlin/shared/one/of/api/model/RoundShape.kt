@file:OptIn(ExperimentalSerializationApi::class)

package shared.one.of.api.model

import kotlin.OptIn
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonClassDiscriminator

@Serializable
@JsonClassDiscriminator("kind")
public sealed interface RoundShape
