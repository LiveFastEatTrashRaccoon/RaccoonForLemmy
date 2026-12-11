package com.livefast.eattrash.raccoonforlemmy.unit.medialist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberMainRouter
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_cancel
import com.livefast.eattrash.raccoonforlemmy.core.resources.button_confirm
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment_action_delete
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_are_you_sure
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_empty_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_media_list
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.MediaModel
import com.livefast.eattrash.raccoonforlemmy.unit.medialist.components.MediaItem
import com.livefast.eattrash.raccoonforlemmy.unit.medialist.components.MediaItemPlaceholder
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaListScreen(modifier: Modifier = Modifier) {
    val model: MediaListMviModel = getViewModel<MediaListViewModel>()
    val uiState by model.uiState.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val navigationCoordinator = rememberNavigationCoordinator()
    val mainRouter = rememberMainRouter()
    val snackbarHostState = remember { SnackbarHostState() }
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val failureMessage = stringResource(CoreRes.string.message_generic_error)
    var itemToDelete by remember { mutableStateOf<MediaModel?>(null) }

    LaunchedEffect(model) {
        model.effects
            .onEach { event ->
                when (event) {
                    MediaListMviModel.Effect.Success -> {
                        snackbarHostState.showSnackbar(successMessage)
                    }

                    is MediaListMviModel.Effect.Failure -> {
                        snackbarHostState.showSnackbar(event.message ?: failureMessage)
                    }
                }
            }.launchIn(this)
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.settings_media_list),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navigationCoordinator.pop()
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.arrow_back),
                            contentDescription = stringResource(CoreRes.string.action_go_back),
                        )
                    }
                },
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    snackbarData = data,
                )
            }
        },
    ) { padding ->
        PullToRefreshBox(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                ).nestedScroll(scrollBehavior.nestedScrollConnection)
                .fillMaxSize(),
            isRefreshing = uiState.refreshing,
            onRefresh = {
                model.reduce(MediaListMviModel.Intent.Refresh)
            },
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                if (uiState.initial) {
                    items(5) {
                        MediaItemPlaceholder()
                    }
                }

                items(uiState.media) { media ->
                    MediaItem(
                        modifier = Modifier.fillMaxWidth(),
                        media = media,
                        instance = uiState.currentInstance,
                        postLayout = uiState.postLayout,
                        autoloadImages = uiState.autoloadImages,
                        fullWidthImage = uiState.fullWidthImages,
                        fullHeightImage = uiState.fullHeightImages,
                        onOpenFullScreen = { url ->
                            mainRouter.openImage(
                                url = url,
                                isVideo = true,
                            )
                        },
                        options =
                        buildList {
                            this +=
                                Option(
                                    OptionId.Delete,
                                    stringResource(CoreRes.string.comment_action_delete),
                                )
                        },
                        onSelectOption = { optionId ->
                            when (optionId) {
                                OptionId.Delete -> {
                                    itemToDelete = media
                                }

                                else -> Unit
                            }
                        },
                    )
                }

                item {
                    if (!uiState.initial && !uiState.loading && !uiState.refreshing && uiState.canFetchMore) {
                        model.reduce(MediaListMviModel.Intent.LoadNextPage)
                    }
                    if (!uiState.initial && uiState.loading && !uiState.refreshing) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(Spacing.xs),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(25.dp),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                if (!uiState.initial && uiState.media.isEmpty()) {
                    item {
                        Text(
                            modifier = Modifier.fillMaxWidth().padding(top = Spacing.xs),
                            textAlign = TextAlign.Center,
                            text = stringResource(CoreRes.string.message_empty_list),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(Spacing.xxxl))
                }
            }
        }
    }

    itemToDelete?.also { media ->
        AlertDialog(
            onDismissRequest = {
                itemToDelete = null
            },
            dismissButton = {
                Button(
                    onClick = {
                        itemToDelete = null
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        model.reduce(MediaListMviModel.Intent.Delete(media))
                        itemToDelete = null
                    },
                ) {
                    Text(text = stringResource(CoreRes.string.button_confirm))
                }
            },
            text = {
                Text(text = stringResource(CoreRes.string.message_are_you_sure))
            },
        )
    }
}
