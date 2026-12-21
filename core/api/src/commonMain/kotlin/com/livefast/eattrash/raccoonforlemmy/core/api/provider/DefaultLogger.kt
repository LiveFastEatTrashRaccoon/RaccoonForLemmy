package com.livefast.eattrash.raccoonforlemmy.core.api.provider

import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.LogFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import io.ktor.client.plugins.logging.Logger

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultLogger(logFactory: LogFactory) : Logger {
    private val log = logFactory.create("core.api")

    override fun log(message: String) {
        log.d { message }
    }
}
