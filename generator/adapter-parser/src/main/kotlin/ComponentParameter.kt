package org.litote.openapi.ktor.client.generator.adapter.parser

import community.flock.kotlinx.openapi.bindings.Parameter

/**
 * A parameter of `components/parameters`.
 *
 * [constName] is the prefix of the constant of its default value. It comes from the name of the parameter (`per_page` ->
 * `PARAMETER_PER_PAGE`), or from its key in the components when several parameters with a default value have the same name.
 */
internal class ComponentParameter(
    val parameter: Parameter,
    val constName: String,
)
