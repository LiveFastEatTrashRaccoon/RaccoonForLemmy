package com.livefast.eattrash.raccoonforlemmy.di

import com.livefast.eattrash.raccoonforlemmy.core.di.utils.UiDeps
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.CrashReportConfiguration
import com.livefast.eattrash.raccoonforlemmy.core.utils.debug.CrashReportWriter
import dev.zacsweers.metrox.viewmodel.ViewModelGraph

interface RootGraph : ViewModelGraph {
    val uiDeps: UiDeps
    val crashReportConfiguration: CrashReportConfiguration
    val crashReportWriter: CrashReportWriter
}
