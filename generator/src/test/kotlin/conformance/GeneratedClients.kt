package org.litote.openapi.ktor.client.generator.conformance

import io.ktor.client.plugins.logging.LogLevel
import io.ktor.http.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.serializer
import java.io.File
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.reflect.KClass
import kotlin.reflect.KFunction
import kotlin.reflect.KParameter
import kotlin.reflect.KType
import kotlin.reflect.full.callSuspendBy
import kotlin.reflect.full.declaredFunctions
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor
import kotlin.reflect.full.withNullability
import kotlin.time.Duration.Companion.seconds

internal const val CREDENTIAL_PREFIX = "credential-"
internal const val FILE_CONTENT = "file content"
internal const val FILE_NAME = "été \"1\".txt"
private val CALL_TIMEOUT = 20.seconds

/** A function of a generated client, called on [client]. */
internal class GeneratedFunction(
    val client: Any,
    val function: KFunction<*>,
) {
    val parameters: List<KParameter> = function.parameters.filter { it.kind == KParameter.Kind.VALUE }
    val label: String = "${function.name}(${parameters.joinToString { it.name.orEmpty() }})"

    /** The value returned by the function, whose events are only collected when it is a `Flow`. */
    suspend fun call(arguments: Map<KParameter, Any?>): Any? {
        val allArguments = arguments + (function.parameters.first { it.kind == KParameter.Kind.INSTANCE } to client)
        return try {
            // The time of `runTest` is virtual: the timeout needs another dispatcher.
            withContext(Dispatchers.IO) {
                withTimeout(CALL_TIMEOUT) { function.callSuspendBy(allArguments).also { (it as? Flow<*>)?.collect() } }
            }
        } catch (exception: InvocationTargetException) {
            throw exception.targetException
        }
    }
}

/** The clients generated in [basePackage], loaded by reflection and sending their requests to [baseUrl]. */
internal class GeneratedClients(
    private val basePackage: String,
    baseUrl: String,
) {
    /** The exceptions caught by the generated functions. */
    val exceptions = CopyOnWriteArrayList<Throwable>()

    /** Unlike the one of the clients, it rejects the properties that the classes do not declare. */
    private val strictJson = Json { encodeDefaults = true }

    private val successClass = responseClass("Success")
    private val failureClass = responseClass("Failure")

    private val configurationClass: KClass<*> = Class.forName("$basePackage.client.ClientConfiguration").kotlin

    private val configuration: Any =
        requireNotNull(configurationClass.primaryConstructor).let { constructor ->
            val logger: Throwable.() -> Unit = { exceptions += this }
            constructor.callBy(
                constructor.parameters
                    .mapNotNull { parameter ->
                        when {
                            parameter.name == "baseUrl" -> parameter to baseUrl
                            parameter.name == "logLevel" -> parameter to LogLevel.NONE
                            parameter.name == "exceptionLogger" -> parameter to logger
                            parameter.name == "userAgent" -> null
                            parameter.type.classifier == String::class -> parameter to "$CREDENTIAL_PREFIX${parameter.name}"
                            else -> null
                        }
                    }.toMap(),
            )
        }

    private val functions: List<GeneratedFunction> =
        clientNames().flatMap { name ->
            val factory = Class.forName("$basePackage.client.Default$name").kotlin
            val client = requireNotNull(factory.primaryConstructor).call(configuration)
            Class
                .forName("$basePackage.client.$name")
                .kotlin.declaredFunctions
                .sortedBy { it.toString() }
                .map { GeneratedFunction(client, it) }
        }

    /** The functions generated for an operation: the regular one, its streaming variant and the overload with a `Flow` body. */
    fun functions(operation: SpecOperation): List<GeneratedFunction> {
        val names = setOf(operation.operationId.orEmpty().normalized(), "${operation.method}${operation.pathName}".normalized())
        return functions.filter { it.function.name.normalized() in names + names.map { name -> "${name}streaming" } }
    }

    private val SpecOperation.pathName: String get() = path.replace("{", "with")

    private fun clientNames(): List<String> {
        val classes =
            File(
                configurationClass.java.protectionDomain.codeSource.location
                    .toURI(),
            )
        val names =
            classes
                .resolve("$basePackage.client".replace('.', '/'))
                .list()
                .orEmpty()
                .filter { it.endsWith("Client.class") }
                .map { it.removeSuffix(".class") }
        return names.filter { "Default$it" in names }.sorted()
    }

    /** The value of the Kotlin [type] read from [value]. Fails when the type cannot hold all the data. */
    fun decode(
        type: KType,
        value: JsonElement,
    ): Any? =
        when (type.classifier) {
            Flow::class -> (value as JsonArray).map { decode(requireNotNull(type.arguments.single().type), it) }.asFlow()
            else -> strictJson.decodeFromJsonElement(strictJson.serializersModule.serializer(type), value)
        }

    /** The JSON of a [value] of the Kotlin [type]. */
    fun encode(
        type: KType,
        value: Any?,
    ): JsonElement =
        if (type.classifier == Flow::class) {
            JsonArray((value as List<*>).map { encode(requireNotNull(type.arguments.single().type), it) })
        } else {
            strictJson.encodeToJsonElement(strictJson.serializersModule.serializer(type), value)
        }

    fun isSuccess(response: Any): Boolean = successClass.isInstance(response)

    fun isFailure(response: Any): Boolean = failureClass.isInstance(response)

    private fun responseClass(kind: String): KClass<*> = Class.forName("$basePackage.client.OperationResponse$kind").kotlin

    /** The form class of [type], with the values of [fields] by normalized name. */
    fun decodeForm(
        type: KType,
        fields: Map<String, JsonElement>,
    ): Any {
        val constructor = requireNotNull((type.classifier as KClass<*>).primaryConstructor)
        val names = constructor.parameters.associateBy { it.name.orEmpty().normalized() }
        val unknown = fields.keys - names.keys
        require(unknown.isEmpty()) { "Form fields not generated: $unknown" }
        return constructor
            .callBy(fields.entries.associate { [name, value] -> names.getValue(name) to formValue(names.getValue(name).type, value) })
    }

    private fun formValue(
        type: KType,
        value: JsonElement,
    ): Any? {
        val fileClass = type.classifier as KClass<*>
        return when {
            fileClass.memberProperties.any { it.name == "bytes" } -> {
                requireNotNull(fileClass.primaryConstructor).call(FILE_CONTENT.encodeToByteArray(), ContentType.Text.Plain, FILE_NAME)
            }

            type.arguments.isNotEmpty() && value is JsonArray && value.all { it == JsonPrimitive(FILE_CONTENT) } -> {
                value.map { formValue(requireNotNull(type.arguments.single().type), it) }
            }

            else -> {
                decode(type.withNullability(false), value)
            }
        }
    }
}
