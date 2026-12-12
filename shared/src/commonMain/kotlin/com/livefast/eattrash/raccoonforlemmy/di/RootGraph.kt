package com.livefast.eattrash.raccoonforlemmy.di

import com.livefast.eattrash.raccoonforlemmy.core.di.utils.UiDeps
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.CrashReportConfiguration
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.CrashReportWriter
import com.livefast.eattrash.raccoonforlemmy.unit.drawer.cache.SubscriptionsCache
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

interface RootGraph : ViewModelGraph {
    val uiDeps: UiDeps
    val subscriptionsCache: SubscriptionsCache
    val crashReportConfiguration: CrashReportConfiguration
    val crashReportWriter: CrashReportWriter
}
