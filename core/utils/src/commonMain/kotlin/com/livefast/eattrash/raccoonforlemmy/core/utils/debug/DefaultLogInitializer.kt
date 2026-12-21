package com.livefast.eattrash.raccoonforlemmy.core.utils.debug

import co.touchlab.kermit.Logger
import co.touchlab.kermit.platformLogWriter
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultLogInitializer : LogInitializer {
    override fun initialize(isDebug: Boolean) {
        val writers =
            if (isDebug) {
                listOf(platformLogWriter())
            } else {
                emptyList()
            }
        Logger.setLogWriters(writers)
    }
}
