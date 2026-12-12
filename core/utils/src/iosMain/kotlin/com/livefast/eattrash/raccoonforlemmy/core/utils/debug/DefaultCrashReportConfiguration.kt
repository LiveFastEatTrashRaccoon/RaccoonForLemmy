package com.livefast.eattrash.raccoonforlemmy.core.utils.debug

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import platform.Foundation.NSUserDefaults

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultCrashReportConfiguration : CrashReportConfiguration {
    companion object {
        const val KEY = "crashReportEnabled"
    }

    override fun isEnabled(): Boolean = NSUserDefaults.standardUserDefaults.boolForKey(KEY)

    override fun setEnabled(value: Boolean) {
        NSUserDefaults.standardUserDefaults.setBool(value, KEY)
    }
}
