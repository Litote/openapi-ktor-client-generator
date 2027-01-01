package shared.properties.api.model

import kotlinx.serialization.Serializable

@Serializable
public data class ShapeBox(
  public val circle: Circle? = null,
  public val square: Square? = null,
)
