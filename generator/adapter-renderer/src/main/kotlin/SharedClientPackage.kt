package org.litote.openapi.ktor.client.generator.adapter.renderer

import org.litote.openapi.ktor.client.generator.ApiGeneratorConfiguration

/** The package of the types generated next to `ClientConfiguration`: the one of the shared module when the client has its own package. */
public val ApiGeneratorConfiguration.sharedClientPackage: String
    get() = if (sharedBasePackage == null) clientPackage else configPackage
