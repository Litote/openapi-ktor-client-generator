package org.litote.openapi.ktor.client.generator.domain

/**
 * A media type in which a request body can be sent, with the Kotlin type of the body.
 *
 * @param mediaType The normalized media type (e.g. `application/json`, `application/x-ndjson`).
 * @param isJsonSequence True for a sequence of JSON items (NDJSON, JSON Lines, json-seq), sent as one record per item.
 */
public data class RequestBodyRepresentationSpec(
    val mediaType: String,
    val isJsonSequence: Boolean = false,
)
