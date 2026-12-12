package com.livefast.eattrash.raccoonforlemmy.core.utils.appicon

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAppIconManager : AppIconManager {
    override val supportsMultipleIcons = false

    override fun changeIcon(variant: AppIconVariant) {
        // no-op
    }
}
