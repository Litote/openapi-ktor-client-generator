package several.types.api.model

import kotlin.Double
import kotlin.OptIn
import kotlin.String
import kotlin.collections.List
import kotlin.collections.Map
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
@OptIn(ExperimentalSerializationApi::class)
public data class Issue(
  public val amount: Double? = null,
  public val content: JsonElement? = null,
  public val metadata: Map<String, JsonElement>? = null,
  @EncodeDefault
  public val milestone: IssueMilestone? = null,
  public val reference: JsonElement? = null,
  @EncodeDefault
  public val title: String? = null,
  public val `value`: JsonElement? = null,
  public val values: List<JsonElement>? = null,
)
