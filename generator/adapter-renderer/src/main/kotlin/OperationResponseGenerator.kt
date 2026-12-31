package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.INT
import com.squareup.kotlinpoet.KModifier
import com.squareup.kotlinpoet.ParameterizedTypeName.Companion.parameterizedBy
import com.squareup.kotlinpoet.PropertySpec
import com.squareup.kotlinpoet.STRING
import com.squareup.kotlinpoet.THROWABLE
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.TypeVariableName
import org.litote.openapi.ktor.client.generator.port.ApiFileSystemWriter

/**
 * Names of the interfaces implemented by the response types of every operation, generated next to `ClientConfiguration`.
 */
internal class OperationResponseTypes(
    packageName: String,
) {
    val response: ClassName = ClassName(packageName, "OperationResponse")
    val success: ClassName = ClassName(packageName, "OperationResponseSuccess")
    val failure: ClassName = ClassName(packageName, "OperationResponseFailure")
    val unknownFailure: ClassName = ClassName(packageName, "OperationResponseUnknownFailure")
}

/**
 * Generates the interfaces common to the response types of all the operations, so that they can be handled generically
 * (e.g. one function returning the body of any successful response, or throwing on failures).
 *
 * They are [sealed] when the response types are generated in the same module and package: a `when` on them is then
 * exhaustive without `else` branch.
 */
internal class OperationResponseGenerator(
    private val clientPackage: String,
    private val outputDirectory: String,
    private val sealed: Boolean,
    private val fileSystemWriter: ApiFileSystemWriter,
) {
    private companion object {
        const val FILE_NAME = "OperationResponse"
        const val BODY_PROPERTY = "body"
        val headersClass: ClassName = ClassName("io.ktor.http", "Headers")
        val outT: TypeVariableName = TypeVariableName("T", variance = KModifier.OUT)
        val outE: TypeVariableName = TypeVariableName("E", variance = KModifier.OUT)
    }

    private fun interfaceBuilder(className: ClassName): TypeSpec.Builder =
        TypeSpec.interfaceBuilder(className).apply { if (sealed) addModifiers(KModifier.SEALED) }

    fun render() {
        val types = OperationResponseTypes(clientPackage)
        val fileSpec =
            FileSpec
                .builder(clientPackage, FILE_NAME)
                .addType(
                    interfaceBuilder(types.response)
                        .addKdoc("Response of an operation: [T] is the body type of its successful responses.\n")
                        .addTypeVariable(outT)
                        .addProperty(PropertySpec.builder("headers", headersClass).build())
                        .build(),
                ).addType(
                    interfaceBuilder(types.success)
                        .addKdoc("Successful response declared by the specification ([body] is `Unit` when it has none).\n")
                        .addTypeVariable(outT)
                        .addSuperinterface(types.response.parameterizedBy(TypeVariableName("T")))
                        .addProperty(PropertySpec.builder(BODY_PROPERTY, TypeVariableName("T")).build())
                        .build(),
                ).addType(
                    interfaceBuilder(types.failure)
                        .addKdoc("Failure response declared by the specification, of body [E] (`Unit` when it has none).\n")
                        .addTypeVariable(outE)
                        .addProperty(PropertySpec.builder(BODY_PROPERTY, TypeVariableName("E")).build())
                        .build(),
                ).addType(
                    interfaceBuilder(types.unknownFailure)
                        .addKdoc(
                            "Response with a status not declared by the specification, or failure of the call.\n",
                        ).addProperty(
                            PropertySpec
                                .builder("statusCode", INT.copy(nullable = true))
                                .addKdoc("The status of the response, null when none was received (e.g. network error).\n")
                                .build(),
                        ).addProperty(
                            PropertySpec
                                .builder("rawBody", STRING.copy(nullable = true))
                                .addKdoc("The body of the response as text, null when it is empty or could not be read.\n")
                                .build(),
                        ).addProperty(
                            PropertySpec
                                .builder("cause", THROWABLE.copy(nullable = true))
                                .addKdoc(
                                    "The exception that stopped the call (network error, unreadable body), " +
                                        "null for a status not declared by the specification.\n",
                                ).build(),
                        ).build(),
                ).build()
        fileSystemWriter.write(fileSpec.toGeneratedFile(), outputDirectory)
    }
}
