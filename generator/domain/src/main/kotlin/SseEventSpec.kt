package org.litote.openapi.ktor.client.generator.domain

import org.litote.openapi.ktor.client.generator.shared.replaceNonIdentifierChars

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

/** The class of the events that no kind matches, when none is declared without name. */
public const val UNKNOWN_SSE_EVENT_CLASS: String = "Unknown"

private const val SSE_EVENT_SUFFIX = "Event"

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
        else -> eventName.replaceNonIdentifierChars("_").split('_').joinToString("") { it.replaceFirstChar(Char::uppercaseChar) }
    }

/**
 * The name of the class of each of the [eventNames] of an operation, see [sseEventClassName]. An event with the name of another class
 * of the operation gets the `Event` suffix (`unknown` -> `UnknownEvent`), then a `_2`, `_3`… one.
 */
public fun sseEventClassNames(eventNames: List<String?>): Map<String?, String> {
    val usedNames = mutableSetOf(if (null in eventNames) sseEventClassName(null, eventNames.size) else UNKNOWN_SSE_EVENT_CLASS)
    return eventNames.distinct().associateWith { eventName ->
        val name = sseEventClassName(eventName, eventNames.size)
        when {
            eventName == null -> name
            name.isEmpty() || name == UNKNOWN_SSE_EVENT_CLASS || name == "Default" -> (name + SSE_EVENT_SUFFIX).uniqueIn(usedNames)
            else -> name.uniqueIn(usedNames)
        }
    }
}
