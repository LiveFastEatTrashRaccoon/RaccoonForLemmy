package com.livefast.eattrash.raccoonforlemmy.core.resources.di

import com.livefast.eattrash.raccoonforlemmy.core.resources.DefaultL10nManager
import com.livefast.eattrash.raccoonforlemmy.core.resources.L10nManager
import org.kodein.di.DI
import org.kodein.di.bind
import org.kodein.di.singleton

val resourcesModule =
    DI.Module("ResourcesModule") {
        bind<L10nManager> {
            singleton {
                DefaultL10nManager()
            }
        }
    }
