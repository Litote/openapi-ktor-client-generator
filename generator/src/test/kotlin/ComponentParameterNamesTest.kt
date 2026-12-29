package org.litote.openapi.ktor.client.generator

import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.domain.DefaultValueSpec
import org.litote.openapi.ktor.client.generator.domain.GenerationSpec
import org.litote.openapi.ktor.client.generator.domain.OperationParameterSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Several `components/parameters` with the same `name`: the `component-parameter-names-api` snapshot checks that the code compiles. */
class ComponentParameterNamesTest {
    private val config = ApiGeneratorConfiguration(openApiFile = "src/test/resources/component-parameter-names.json")

    private val spec: GenerationSpec by lazy { OpenApiSpecificationParser(config).parse(config.operationFilter) }

    private fun parameter(
        operation: String,
        name: String,
    ): OperationParameterSpec =
        spec.clients
            .flatMap { it.operations }
            .first { it.name == operation }
            .parameters
            .first { it.originalName == name }

    @Test
    fun `GIVEN component parameters with the same name WHEN parsing THEN each default value has its own constant`() {
        val defaults =
            spec.clientConfiguration.componentParameters
                .filter { it.defaultValue != null }
                .associate { it.constName to it.defaultValue }

        assertEquals(
            mapOf(
                "PARAMETER_PUBLIC_EVENTS_PER_PAGE" to DefaultValueSpec.LongDefaultSpec(15),
                "PARAMETER_PER_PAGE" to DefaultValueSpec.LongDefaultSpec(30),
                "PARAMETER_VARIABLES_PER_PAGE" to DefaultValueSpec.LongDefaultSpec(10),
                "PARAMETER_PER_PAGE_HYPHEN" to DefaultValueSpec.LongDefaultSpec(5),
                "PARAMETER_PAGE" to DefaultValueSpec.LongDefaultSpec(1),
            ),
            defaults,
        )
    }

    @Test
    fun `GIVEN operations using component parameters WHEN parsing THEN they use the constant of their own parameter`() {
        assertEquals("PARAMETER_PER_PAGE_DEFAULT_VALUE", parameter("ListItems", "per_page").constDefaultName)
        assertEquals("PARAMETER_PER_PAGE_DEFAULT_VALUE", parameter("ListAliases", "per_page").constDefaultName)
        assertEquals("PARAMETER_PUBLIC_EVENTS_PER_PAGE_DEFAULT_VALUE", parameter("ListEvents", "per_page").constDefaultName)
        assertEquals("PARAMETER_VARIABLES_PER_PAGE_DEFAULT_VALUE", parameter("ListVariables", "per_page").constDefaultName)
        assertEquals("PARAMETER_PAGE_DEFAULT_VALUE", parameter("ListItems", "page").constDefaultName)
    }

    @Test
    fun `GIVEN inline parameter with the name of a component parameter WHEN parsing THEN it keeps its own default value`() {
        val perPage = parameter("ListNotifications", "per_page")
        val status = parameter("ListNotifications", "status")

        assertNull(perPage.constDefaultName)
        assertEquals(DefaultValueSpec.LongDefaultSpec(50), perPage.defaultValue)
        assertNull(status.constDefaultName)
        assertEquals(DefaultValueSpec.StringDefaultSpec("all"), status.defaultValue)
    }
}
