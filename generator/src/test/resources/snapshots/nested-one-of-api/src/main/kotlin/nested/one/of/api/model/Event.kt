package nested.one.of.api.model

public interface Event {
  public val actor: EventActor?

  public val subject: EventSubject
}
