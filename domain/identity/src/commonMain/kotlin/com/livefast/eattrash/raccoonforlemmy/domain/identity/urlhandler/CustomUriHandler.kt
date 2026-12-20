package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import androidx.compose.ui.platform.UriHandler

interface CustomUriHandler : UriHandler {
    fun openUri(uri: String, allowOpenExternal: Boolean)
}

fun interface CustomUriHandlerFactory {
    fun create(fallbackHandler: UriHandler): CustomUriHandler
}
