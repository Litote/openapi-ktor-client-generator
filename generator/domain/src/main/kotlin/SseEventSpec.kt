package org.litote.openapi.ktor.client.generator.domain

/**
 * A kind of server-sent event of an operation, described by the `itemSchema` of its `text/event-stream` response.
 *
 * @param eventName The value of the `event` field of this kind of event (its `const`), null for the events that no
 *   other kind matches.
 * @param dataType The type of the `data` field: [DomainTypeSpec.PrimitiveSpec] `STRING` for raw text.
 * @param isJsonData True when the `data` field is a JSON text decoded as [dataType].
 */
public data class SseEventSpec(
    val eventName: String?,
    val dataType: DomainTypeSpec,
    val isJsonData: Boolean,
)

private val nonIdentifierChars = Regex("[^A-Za-z0-9]+")

/**
 * Name of the class of a kind of event, nested in the event type of its operation: `UserCreated` for `user.created`,
 * `Default` for the events that no other kind matches, and `Event` when the operation has a single kind of event without
 * name (the event type of the operation is then this class itself).
 */
public fun sseEventClassName(
    eventName: String?,
    eventKindCount: Int,
): String =
    when {
        eventName == null && eventKindCount == 1 -> "Event"
        eventName == null -> "Default"
        else -> eventName.split(nonIdentifierChars).filter { it.isNotEmpty() }.joinToString("") { it.replaceFirstChar(Char::uppercaseChar) }
    }
