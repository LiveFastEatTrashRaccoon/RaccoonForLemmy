package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import androidx.compose.runtime.Stable
import androidx.compose.ui.platform.UriHandler

@Stable
interface CustomUriHandler : UriHandler {
    fun openUri(uri: String, allowOpenExternal: Boolean)
}

fun interface CustomUriHandlerFactory {
    fun create(fallbackHandler: UriHandler): CustomUriHandler
}
