package nested.all.of.api.model

import kotlin.String

public interface Narrow : Base {
  override val comment: String

  public val extra: String?
}
