package com.livefast.eattrash.raccoonforlemmy.unit.zoomableimage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.DpOffset
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.ProgressHud
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.VideoPlayer
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.ZoomableImage
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberDrawerCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_change_image_scale_mode
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_download
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.aspect_ratio
import com.livefast.eattrash.raccoonforlemmy.core.resources.content_scale_fill_height
import com.livefast.eattrash.raccoonforlemmy.core.resources.content_scale_fill_width
import com.livefast.eattrash.raccoonforlemmy.core.resources.content_scale_fit
import com.livefast.eattrash.raccoonforlemmy.core.resources.download
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_generic_error
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_operation_successful
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_action_share
import com.livefast.eattrash.raccoonforlemmy.core.resources.share
import com.livefast.eattrash.raccoonforlemmy.core.resources.share_mode_file
import com.livefast.eattrash.raccoonforlemmy.core.resources.share_mode_url
import com.livefast.eattrash.raccoonforlemmy.core.utils.di.rememberShareHelper
import com.livefast.eattrash.raccoonforlemmy.core.utils.toLocalDp
import com.livefast.eattrash.raccoonforlemmy.unit.zoomableimage.di.ZoomableImageMviModelParams
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZoomableImageScreen(url: String, modifier: Modifier = Modifier, source: String = "", isVideo: Boolean = false) {
    val model: ZoomableImageMviModel = getViewModel<ZoomableImageViewModel>(ZoomableImageMviModelParams(url))
    val uiState by model.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val successMessage = stringResource(CoreRes.string.message_operation_successful)
    val errorMessage = stringResource(CoreRes.string.message_generic_error)
    val navigationCoordinator = rememberNavigationCoordinator()
    val drawerCoordinator = rememberDrawerCoordinator()
    val shareHelper = rememberShareHelper()
    var imageShareBottomSheetOpened by remember { mutableStateOf(false) }

    LaunchedEffect(model) {
        model.effects
            .onEach {
                when (it) {
                    ZoomableImageMviModel.Effect.ShareSuccess -> snackbarHostState.showSnackbar(successMessage)
                    ZoomableImageMviModel.Effect.ShareFailure -> snackbarHostState.showSnackbar(errorMessage)
                }
            }.launchIn(this)
    }
    DisposableEffect(Unit) {
        drawerCoordinator.setGesturesEnabled(false)

        onDispose {
            drawerCoordinator.setGesturesEnabled(true)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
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
                actions = {
                    IconButton(
                        onClick = {
                            model.reduce(ZoomableImageMviModel.Intent.SaveToGallery(source))
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.download),
                            contentDescription = stringResource(CoreRes.string.action_download),
                        )
                    }
                    IconButton(
                        onClick = {
                            if (shareHelper.supportsShareImage) {
                                imageShareBottomSheetOpened = true
                            } else {
                                model.reduce(
                                    ZoomableImageMviModel.Intent.ShareImageModeSelected.ModeUrl(
                                        url,
                                    ),
                                )
                            }
                        },
                    ) {
                        Icon(
                            imageVector = vectorResource(CoreRes.drawable.share),
                            contentDescription = stringResource(CoreRes.string.post_action_share),
                        )
                    }

                    // content scale option menu
                    Box {
                        val options =
                            buildList {
                                this += ContentScale.Fit
                                this += ContentScale.FillWidth
                                this += ContentScale.FillHeight
                            }
                        var optionsExpanded by remember { mutableStateOf(false) }
                        var optionsOffset by remember { mutableStateOf(Offset.Zero) }
                        if (!isVideo) {
                            IconButton(
                                modifier =
                                Modifier
                                    .onGloballyPositioned {
                                        optionsOffset = it.positionInParent()
                                    },
                                onClick = {
                                    optionsExpanded = true
                                },
                            ) {
                                Icon(
                                    imageVector = vectorResource(CoreRes.drawable.aspect_ratio),
                                    contentDescription = stringResource(CoreRes.string.action_change_image_scale_mode),
                                )
                            }

                            CustomDropDown(
                                expanded = optionsExpanded,
                                onDismiss = {
                                    optionsExpanded = false
                                },
                                offset =
                                DpOffset(
                                    x = optionsOffset.x.toLocalDp(),
                                    y = optionsOffset.y.toLocalDp(),
                                ),
                            ) {
                                options.forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            val text =
                                                when (option) {
                                                    ContentScale.FillHeight ->
                                                        stringResource(CoreRes.string.content_scale_fill_height)

                                                    ContentScale.FillWidth ->
                                                        stringResource(CoreRes.string.content_scale_fill_width)

                                                    else -> stringResource(CoreRes.string.content_scale_fit)
                                                }
                                            Text(text)
                                        },
                                        onClick = {
                                            optionsExpanded = false
                                            model.reduce(
                                                ZoomableImageMviModel.Intent.ChangeContentScale(
                                                    option,
                                                ),
                                            )
                                        },
                                    )
                                }
                            }
                        }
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
        content =
        { padding ->
            Box(
                modifier =
                Modifier
                    .padding(top = padding.calculateTopPadding())
                    .fillMaxSize()
                    .background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                if (isVideo) {
                    VideoPlayer(
                        url = url,
                        muted = false,
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    ZoomableImage(
                        url = url,
                        autoLoadImages = uiState.autoLoadImages,
                        contentScale = uiState.contentScale,
                    )
                }
            }
        },
    )

    if (uiState.loading) {
        ProgressHud()
    }

    if (imageShareBottomSheetOpened) {
        val items =
            listOf(
                stringResource(CoreRes.string.share_mode_url),
                stringResource(CoreRes.string.share_mode_file),
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.post_action_share),
            items = items.map { CustomModalBottomSheetItem(label = it) },
            onSelect = { index ->
                imageShareBottomSheetOpened = false
                if (index != null) {
                    if (index == 0) {
                        model.reduce(
                            ZoomableImageMviModel.Intent.ShareImageModeSelected.ModeUrl(
                                url,
                            ),
                        )
                    } else {
                        model.reduce(
                            ZoomableImageMviModel.Intent.ShareImageModeSelected.ModeFile(
                                url = url,
                                source = source,
                            ),
                        )
                    }
                }
            },
        )
    }
}
