package `inline`.items.api.model

import kotlin.Int
import kotlin.String
import kotlin.collections.Map
import kotlin.collections.Set
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

@Serializable
public data class Report(
  public val lines: kotlin.collections.List<Lines>,
  public val list: kotlin.collections.List<List>? = null,
  public val matrix: kotlin.collections.List<kotlin.collections.List<Matrix>>? = null,
  public val mode: kotlin.collections.List<Mode>? = null,
  @SerialName("optional_items")
  public val optionalItems: kotlin.collections.List<OptionalItems?>? = null,
  public val sections: Map<String, Sections>? = null,
  public val unique: Set<Unique>? = null,
) {
  @Serializable
  public data class Lines(
    public val author: Author? = null,
    public val details: kotlin.collections.List<Details>? = null,
    public val label: String,
    public val status: Status? = null,
  ) {
    @Serializable
    public data class Details(
      public val code: Int,
    )

    @Serializable
    public enum class Status {
      @SerialName("open")
      OPEN,
      @SerialName("closed")
      CLOSED,
      ;

      public fun serialName(): String = Status.serializer().descriptor.getElementName(this.ordinal)
    }
  }

  @Serializable
  public data class List(
    public val size: Int,
  )

  @Serializable
  public data class Matrix(
    public val x: Int,
  )

  @Serializable
  public data class Mode(
    public val speed: Int,
  )

  @Serializable
  public data class OptionalItems(
    public val id: String,
  )

  @Serializable
  public data class Sections(
    public val title: String,
  )

  @Serializable
  public data class Unique(
    public val id: String,
  )
}
