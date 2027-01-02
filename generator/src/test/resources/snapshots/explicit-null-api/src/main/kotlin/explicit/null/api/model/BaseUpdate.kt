package explicit.`null`.api.model

import explicit.`null`.api.client.Optional
import kotlin.String

public interface BaseUpdate {
  public val comment: Optional<String?>

  public val reason: String?
}
