package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FunSpec
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.LONG
import com.squareup.kotlinpoet.MemberName
import com.squareup.kotlinpoet.ParameterSpec
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.TypeName
import com.squareup.kotlinpoet.TypeSpec
import org.litote.openapi.ktor.client.generator.domain.DomainTypeSpec
import org.litote.openapi.ktor.client.generator.domain.OperationSpec
import org.litote.openapi.ktor.client.generator.domain.SseEventSpec
import org.litote.openapi.ktor.client.generator.domain.UNKNOWN_SSE_EVENT_CLASS
import org.litote.openapi.ktor.client.generator.domain.sseEventClassNames
import org.litote.openapi.ktor.client.generator.shared.uncapitalize

internal val channelFlowMember = MemberName("kotlinx.coroutines.flow", "channelFlow")

/** Name of the lambda parameter holding the Ktor `ServerSentEvent` in the generated decoding code. */
internal const val SERVER_SENT_EVENT = "serverSentEvent"

private const val EVENT_PROPERTY = "event"
private const val DATA_PROPERTY = "data"
private const val ID_PROPERTY = "id"
private const val RETRY_PROPERTY = "retry"

/** The name the server-sent events have when they declare no `event` field (HTML Living Standard). */
private const val DEFAULT_EVENT_NAME = "message"

private val nullableString = STRING.copy(nullable = true)
private val nullableLong = LONG.copy(nullable = true)

/**
 * The event types of an SSE operation whose stream declares an `itemSchema` ([OperationSpec.sseEvents]).
 *
 * @param eventClass the type of the events of the operation, nested in the client interface: a data class when the
 *   operation has a single kind of event without name, else a sealed interface
 */
internal class SseEventTypes(
    private val operation: OperationSpec,
    val eventClass: ClassName,
    private val dataTypeName: (DomainTypeSpec) -> TypeName,
) {
    private val events = operation.sseEvents
    private val classNames = sseEventClassNames(events.map { it.eventName })
    private val isSingleClass = events.size == 1 && events.first().eventName == null
    private val fallback: SseEventSpec? = events.firstOrNull { it.eventName == null }

    /** The class of an event kind: [eventClass] itself, or one of its subclasses. */
    private fun SseEventSpec.className(): ClassName =
        if (isSingleClass) eventClass else eventClass.nestedClass(classNames.getValue(eventName))

    /** The class of the events that no named kind matches when no kind without name is declared. */
    private val unknownClass: ClassName = eventClass.nestedClass(UNKNOWN_SSE_EVENT_CLASS)

    fun buildTypes(): TypeSpec {
        if (isSingleClass) return buildEventClass(eventClass, events.first().dataTypeOf(), eventNameConstant = null, isSubclass = false)
        val builder =
            TypeSpec
                .interfaceBuilder(eventClass)
                .addModifiers(KModifier.SEALED)
                .addKdoc("A server-sent event of [%L].\n", operation.name.uncapitalize())
                .addProperty(PropertySpec.builder(EVENT_PROPERTY, nullableString).build())
                .addProperty(PropertySpec.builder(ID_PROPERTY, nullableString).build())
                .addProperty(PropertySpec.builder(RETRY_PROPERTY, nullableLong).build())
        events.forEach { event ->
            builder.addType(buildEventClass(event.className(), event.dataTypeOf(), event.eventName, isSubclass = true))
        }
        if (fallback == null) {
            builder.addType(buildEventClass(unknownClass, nullableString, eventNameConstant = null, isSubclass = true))
        }
        return builder.build()
    }

    private fun SseEventSpec.dataTypeOf(): TypeName = dataTypeName(dataType)

    private fun buildEventClass(
        className: ClassName,
        dataType: TypeName,
        eventNameConstant: String?,
        isSubclass: Boolean,
    ): TypeSpec {
        val constructor = FunSpec.constructorBuilder().addParameter(DATA_PROPERTY, dataType)
        val builder =
            TypeSpec
                .classBuilder(className)
                .addModifiers(KModifier.DATA)
                .addProperty(PropertySpec.builder(DATA_PROPERTY, dataType).initializer(DATA_PROPERTY).build())
        if (isSubclass) builder.addSuperinterface(eventClass)
        val overrideModifiers = if (isSubclass) listOf(KModifier.OVERRIDE) else emptyList()
        if (eventNameConstant != null) {
            builder.addProperty(
                PropertySpec
                    .builder(EVENT_PROPERTY, nullableString, overrideModifiers)
                    .getter(FunSpec.getterBuilder().addStatement("return %S", eventNameConstant).build())
                    .build(),
            )
        }
        val properties =
            listOfNotNull(
                (EVENT_PROPERTY to nullableString).takeIf { eventNameConstant == null },
                ID_PROPERTY to nullableString,
                RETRY_PROPERTY to nullableLong,
            )
        properties.forEach { [name, type] ->
            constructor.addParameter(ParameterSpec.builder(name, type).defaultValue("null").build())
            builder.addProperty(PropertySpec.builder(name, type, overrideModifiers).initializer(name).build())
        }
        return builder.primaryConstructor(constructor.build()).build()
    }

    /** The expression that builds the event of the operation from the Ktor `ServerSentEvent` [SERVER_SENT_EVENT]. */
    fun decoding(): CodeBlock {
        if (isSingleClass) return construct(events.first(), withEventName = true)
        val builder = CodeBlock.builder().add("when (%N.%N) {\n", SERVER_SENT_EVENT, EVENT_PROPERTY).indent()
        events.filter { it.eventName != null }.forEach { event ->
            // An event without `event` field is a `message` event.
            val condition =
                if (event.eventName ==
                    DEFAULT_EVENT_NAME
                ) {
                    CodeBlock.of("%S, null", DEFAULT_EVENT_NAME)
                } else {
                    CodeBlock.of("%S", event.eventName)
                }
            builder.add("%L -> %L\n", condition, construct(event, withEventName = false))
        }
        val otherEvents =
            fallback?.let { construct(it, withEventName = true) }
                ?: CodeBlock.of(
                    "%T(%N.%N, %N.%N, %N.%N, %N.%N)",
                    unknownClass,
                    SERVER_SENT_EVENT,
                    DATA_PROPERTY,
                    SERVER_SENT_EVENT,
                    EVENT_PROPERTY,
                    SERVER_SENT_EVENT,
                    ID_PROPERTY,
                    SERVER_SENT_EVENT,
                    RETRY_PROPERTY,
                )
        return builder
            .add("else -> %L\n", otherEvents)
            .unindent()
            .add("}")
            .build()
    }

    private fun construct(
        event: SseEventSpec,
        withEventName: Boolean,
    ): CodeBlock {
        val data =
            if (event.isJsonData) {
                CodeBlock.of(
                    "configuration.json.decodeFromString<%T>(%N.%N.orEmpty())",
                    event.dataTypeOf(),
                    SERVER_SENT_EVENT,
                    DATA_PROPERTY,
                )
            } else {
                CodeBlock.of("%N.%N.orEmpty()", SERVER_SENT_EVENT, DATA_PROPERTY)
            }
        val eventName = if (withEventName) CodeBlock.of(", %N.%N", SERVER_SENT_EVENT, EVENT_PROPERTY) else CodeBlock.of("")
        return CodeBlock.of(
            "%T(%L%L, %N.%N, %N.%N)",
            event.className(),
            data,
            eventName,
            SERVER_SENT_EVENT,
            ID_PROPERTY,
            SERVER_SENT_EVENT,
            RETRY_PROPERTY,
        )
    }
}
