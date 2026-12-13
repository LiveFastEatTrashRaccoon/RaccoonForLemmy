package com.livefast.eattrash.raccoonforlemmy.domain.identity.urlhandler

import androidx.compose.ui.platform.UriHandler
import com.livefast.eattrash.raccoonforlemmy.core.navigation.MainRouter
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.SettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCall
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.CustomTabsHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.UrlOpeningMode
import com.livefast.eattrash.raccoonforlemmy.core.utils.url.toUrlOpeningMode
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@ContributesBinding(AppScope::class)
@AssistedFactory
fun interface DefaultCustomUriHandlerFactory : CustomUriHandlerFactory {
    override fun create(@Assisted fallbackHandler: UriHandler): DefaultCustomUriHandler
}

@AssistedInject
class DefaultCustomUriHandler(
    @Assisted private val fallbackHandler: UriHandler,
    private val settingsRepository: SettingsRepository,
    private val communityProcessor: CommunityProcessor,
    private val userProcessor: UserProcessor,
    private val postProcessor: PostProcessor,
    private val commentProcessor: CommentProcessor,
    private val mainRouter: MainRouter,
    private val customTabsHelper: CustomTabsHelper,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : CustomUriHandler {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)

    override fun openUri(uri: String, allowOpenExternal: Boolean) {
        scope.launch {
            val processors =
                listOf(
                    communityProcessor,
                    userProcessor,
                    postProcessor,
                    commentProcessor,
                )
            val openedInternally =
                processors.fold(false) { acc, processor ->
                    acc || processor.process(uri)
                }

            if (!openedInternally && allowOpenExternal) {
                val settings = settingsRepository.currentSettings.value
                val openingMode = settings.urlOpeningMode.toUrlOpeningMode()
                when {
                    openingMode == UrlOpeningMode.Internal && allowOpenExternal ->
                        mainRouter.openWebInternal(uri)

                    openingMode == UrlOpeningMode.CustomTabs && allowOpenExternal ->
                        safeCall {
                            customTabsHelper.handle(uri)
                        }

                    allowOpenExternal -> fallbackHandler.openUri(uri)

                    else -> Unit
                }
            }
        }
    }

    override fun openUri(uri: String) {
        openUri(uri = uri, allowOpenExternal = true)
    }
}
