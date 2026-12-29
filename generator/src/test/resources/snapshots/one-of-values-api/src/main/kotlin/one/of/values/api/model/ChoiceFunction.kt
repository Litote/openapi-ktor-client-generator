package one.of.values.api.model

import kotlin.String
import kotlinx.serialization.Serializable

@Serializable
public data class ChoiceFunction(
  public val function: String,
) : Choice
