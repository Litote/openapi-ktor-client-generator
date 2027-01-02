package compositions.api.model

import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
public data class Owner(
  public val allOf: Level? = null,
  public val animal: Animal? = null,
  public val code: String,
  public val describedPet: Pet? = null,
  public val level: Level,
  public val mixed: JsonElement? = null,
  public val named: Named? = null,
  public val nullablePet: Pet? = null,
  public val pet: Pet,
  public val pets: List<Pet>? = null,
  public val petsByName: Map<String, Pet>? = null,
  public val text: String? = null,
)
