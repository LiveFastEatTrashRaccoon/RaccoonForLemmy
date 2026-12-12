package com.livefast.eattrash.raccoonforlemmy.android

import android.content.Context
import com.livefast.eattrash.raccoonforlemmy.di.RootGraph
import com.livefast.eattrash.raccoonforlemmy.domain.inbox.notification.InboxNotificationComponent
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metrox.android.MetroAppComponentProviders

@DependencyGraph(scope = AppScope::class)
interface AndroidRootGraph :
    RootGraph,
    MetroAppComponentProviders,
    InboxNotificationComponent {

    @Provides
    fun provideContext(): Context = MainApplication.instance
}
