package com.livefast.eattrash.raccoonforlemmy.core.resources

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultL10nManager : L10nManager {
    override val lang = MutableStateFlow(Locales.EN)

    override fun changeLanguage(lang: String) {
        replaceLang(lang)
        this.lang.update { lang }
    }
}
