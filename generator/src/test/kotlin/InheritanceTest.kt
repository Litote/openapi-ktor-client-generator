package org.litote.openapi.ktor.client.generator

import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.KModifier
import kotlinx.serialization.SerialName
import org.litote.openapi.ktor.client.generator.adapter.parser.OpenApiSpecificationParser
import org.litote.openapi.ktor.client.generator.adapter.renderer.ApiModelGenerator
import org.litote.openapi.ktor.client.generator.domain.ModelSpec
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class InheritanceTest {
    @Test
    fun `GIVEN openapi with oneOf WHEN building model THEN generates sealed interface`() {
        val [config, generationSpec] = loadSpec("inheritance.json")
        val modelSpec = generationSpec.models.first { it.name == "Status" }
        val generator = ApiModelGenerator(config.modelPackage, "build/openapi-test")

        val typeSpec = generator.buildModel(modelSpec)

        assertNotNull(typeSpec)
        assertTrue(typeSpec.modifiers.contains(KModifier.SEALED), "Should be a sealed interface")
        assertEquals("Status", typeSpec.name)
    }

    @Test
    fun `GIVEN discriminator not declared by the subtypes WHEN building model THEN it has a JsonClassDiscriminator annotation`() {
        val [config, generationSpec] = loadSpec("request-one-of.json")
        val modelSpec = generationSpec.models.first { it.name == "Shape" }
        val generator = ApiModelGenerator(config.modelPackage, "build/openapi-test")

        val typeSpec = generator.buildModel(modelSpec)

        assertNotNull(typeSpec)
        val discriminatorAnnotation =
            typeSpec.annotations.firstOrNull { annotation ->
                (annotation.typeName as? ClassName)?.simpleName == "JsonClassDiscriminator"
            }
        assertNotNull(discriminatorAnnotation, "Should have @JsonClassDiscriminator annotation")
    }

    @Test
    fun `GIVEN openapi with oneOf WHEN building sub-type THEN generates data class implementing sealed interface`() {
        val [config, generationSpec] = loadSpec("inheritance.json")
        val modelSpec = generationSpec.models.first { it.name == "TextStatus" }
        val generator = ApiModelGenerator(config.modelPackage, "build/openapi-test")

        val typeSpec = generator.buildModel(modelSpec)

        assertNotNull(typeSpec)
        assertTrue(typeSpec.modifiers.contains(KModifier.DATA), "Should be a data class")
        assertEquals(
            setOf(ClassName(config.modelPackage, "Status")),
            typeSpec.superinterfaces.keys,
            "Should extend Status",
        )
    }

    @Test
    fun `GIVEN openapi with oneOf WHEN building sub-type THEN generates SerialName annotation from discriminator`() {
        val [config, generationSpec] = loadSpec("inheritance.json")
        val modelSpec = generationSpec.models.first { it.name == "MediaStatus" }
        val generator = ApiModelGenerator(config.modelPackage, "build/openapi-test")

        val typeSpec = generator.buildModel(modelSpec)

        assertNotNull(typeSpec)
        val serialNameAnnotation =
            typeSpec.annotations.firstOrNull { annotation ->
                (annotation.typeName as? ClassName)?.simpleName == SerialName::class.simpleName
            }
        assertNotNull(serialNameAnnotation, "Should have @SerialName annotation")
        val serialNameValue = serialNameAnnotation.members.firstOrNull()?.toString()
        assertEquals("\"media\"", serialNameValue, "SerialName should be the discriminator enum value")
    }

    @Test
    fun `GIVEN openapi with oneOf of 3 subtypes WHEN building model THEN all subtypes are recognized`() {
        val [_, generationSpec] = loadSpec("inheritance.json")

        val statusModel = generationSpec.models.first { it.name == "Status" }
        assertIs<ModelSpec.SealedClassSpec>(statusModel)

        val subtypeNames =
            generationSpec.models
                .filterIsInstance<ModelSpec.DataClassSpec>()
                .filter { "Status" in it.sealedParentNames }
                .map { it.name }
        assertTrue(subtypeNames.containsAll(listOf("TextStatus", "MediaStatus", "PollStatus")))
    }

    @Test
    fun `GIVEN allOf schema with ref WHEN building model THEN merges properties from referenced schema`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val textStatusModel = generationSpec.models.first { it.name == "TextStatus" }
        assertIs<ModelSpec.DataClassSpec>(textStatusModel)

        val propertyNames = textStatusModel.properties.map { it.originalName }
        assertTrue(propertyNames.contains("status"), "Should have own property 'status'")
        assertTrue(propertyNames.contains("language"), "Should have BaseStatus property 'language'")
        assertTrue(propertyNames.contains("sensitive"), "Should have BaseStatus property 'sensitive'")
    }

    @Test
    fun `GIVEN allOf schema with ref and sealed parent WHEN building model THEN extends sealed parent`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val textStatusModel = generationSpec.models.first { it.name == "TextStatus" }
        assertIs<ModelSpec.DataClassSpec>(textStatusModel)

        assertEquals(
            listOf("CreateStatusRequest"),
            textStatusModel.sealedParentNames,
            "TextStatus should extend CreateStatusRequest (from oneOf in request body)",
        )
    }

    @Test
    fun `GIVEN schema referenced only via allOf WHEN building model THEN generates interface`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val baseStatusModel = generationSpec.models.first { it.name == "BaseStatus" }
        assertIs<ModelSpec.InterfaceSpec>(baseStatusModel)
    }

    @Test
    fun `GIVEN DataClass implementing interface via allOf WHEN building model THEN interface is listed as parent`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val textStatusModel = generationSpec.models.first { it.name == "TextStatus" }
        assertIs<ModelSpec.DataClassSpec>(textStatusModel)
        assertTrue(
            textStatusModel.interfaceParentNames.contains("BaseStatus"),
            "TextStatus should implement BaseStatus interface",
        )
    }

    @Test
    fun `GIVEN DataClass implementing interface via allOf WHEN building model THEN interface properties are marked override`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val textStatusModel = generationSpec.models.first { it.name == "TextStatus" }
        assertIs<ModelSpec.DataClassSpec>(textStatusModel)

        val overrideProps = textStatusModel.properties.filter { it.isOverride }.map { it.originalName }
        assertTrue(overrideProps.contains("language"), "'language' should be override (from BaseStatus)")
        assertTrue(overrideProps.contains("sensitive"), "'sensitive' should be override (from BaseStatus)")

        val ownProps = textStatusModel.properties.filter { !it.isOverride }.map { it.originalName }
        assertTrue(ownProps.contains("status"), "'status' should NOT be override (own property)")
    }

    @Test
    fun `GIVEN response with inline oneOf WHEN building model THEN generates sealed interface with subtypeHints`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val responseParent = generationSpec.models.firstOrNull { it.name == "CreateStatusResponse" }
        assertNotNull(responseParent, "CreateStatusResponse sealed class should be generated")
        assertIs<ModelSpec.SealedClassSpec>(responseParent)
        assertNotNull(responseParent.subtypeHints, "Should have subtypeHints for polymorphic deserialization")
        val hintNames = responseParent.subtypeHints!!.map { it.subtypeName }
        assertTrue(hintNames.contains("ConfirmedStatus"), "Should have ConfirmedStatus hint")
        assertTrue(hintNames.contains("PendingStatus"), "Should have PendingStatus hint")
    }

    @Test
    fun `GIVEN response with inline oneOf WHEN building model THEN subtypeHints contain required properties`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val responseParent = generationSpec.models.first { it.name == "CreateStatusResponse" }
        assertIs<ModelSpec.SealedClassSpec>(responseParent)
        val confirmedHint = responseParent.subtypeHints!!.first { it.subtypeName == "ConfirmedStatus" }
        assertTrue(
            confirmedHint.requiredSerialNames.containsAll(listOf("id", "published_at")),
            "ConfirmedStatus hint should include its required properties",
        )
    }

    @Test
    fun `GIVEN response sealed interface with subtypeHints WHEN rendering THEN generates JsonContentPolymorphicSerializer companion`() {
        val [config, generationSpec] = loadSpec("allof-inheritance.json")
        val responseParent = generationSpec.models.first { it.name == "CreateStatusResponse" }
        val generator = ApiModelGenerator(config.modelPackage, "build/openapi-test")

        val typeSpec = generator.buildModel(responseParent)

        assertNotNull(typeSpec)
        assertTrue(typeSpec.modifiers.contains(KModifier.SEALED))
        val companion = typeSpec.typeSpecs.firstOrNull { it.isCompanion }
        assertNotNull(companion, "Should generate a companion object")
        val superclassName =
            (companion.superclass as? com.squareup.kotlinpoet.ParameterizedTypeName)
                ?.rawType
                ?.simpleName
        assertEquals(
            "JsonContentPolymorphicSerializer",
            superclassName,
            "Companion should extend JsonContentPolymorphicSerializer",
        )
    }

    @Test
    fun `GIVEN response subtypes WHEN building models THEN they implement the response sealed interface`() {
        val [_, generationSpec] = loadSpec("allof-inheritance.json")

        val confirmedStatus = generationSpec.models.first { it.name == "ConfirmedStatus" }
        assertIs<ModelSpec.DataClassSpec>(confirmedStatus)
        assertEquals(
            listOf("CreateStatusResponse"),
            confirmedStatus.sealedParentNames,
            "ConfirmedStatus should extend CreateStatusResponse",
        )

        val pendingStatus = generationSpec.models.first { it.name == "PendingStatus" }
        assertIs<ModelSpec.DataClassSpec>(pendingStatus)
        assertEquals(
            listOf("CreateStatusResponse"),
            pendingStatus.sealedParentNames,
            "PendingStatus should extend CreateStatusResponse",
        )
    }

    private fun loadSpec(
        fileName: String,
    ): Pair<ApiGeneratorConfiguration, org.litote.openapi.ktor.client.generator.domain.GenerationSpec> {
        val configuration =
            ApiGeneratorConfiguration(
                openApiFile = "src/test/resources/$fileName",
                outputDirectory = "build/openapi-test",
            )
        val parser = OpenApiSpecificationParser(configuration)
        return configuration to parser.parse(configuration.operationFilter)
    }
}
