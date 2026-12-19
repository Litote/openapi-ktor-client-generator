package org.litote.openapi.ktor.client.generator.adapter.renderer

import com.squareup.kotlinpoet.MemberName

internal const val ALIAS_HEADER = "setHeader"
internal const val KTOR_CLIENT_REQUEST = "io.ktor.client.request"
internal val headerMember = MemberName(KTOR_CLIENT_REQUEST, "header")
internal val cookieMember = MemberName(KTOR_CLIENT_REQUEST, "cookie")
