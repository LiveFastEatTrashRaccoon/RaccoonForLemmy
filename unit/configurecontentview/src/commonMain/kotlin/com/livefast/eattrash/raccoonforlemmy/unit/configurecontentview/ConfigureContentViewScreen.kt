package com.livefast.eattrash.raccoonforlemmy.unit.configurecontentview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.FontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.PostLayout
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.VoteFormat
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.scaleFactor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toFontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toTypography
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsHeader
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsIntValueRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsSwitchRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.SelectNumberBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.abc
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.create_post_tab_preview
import com.livefast.eattrash.raccoonforlemmy.core.resources.preview
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_ancillary_font_scale
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_bar_thickness
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_font_scale
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_indent_amount
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_configure_content
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_configure_customizations
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_configure_text
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_family
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_scale
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_full_height_images
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_full_width_images
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_body_max_lines
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_body_max_lines_unlimited
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_post_layout
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_prefer_user_nicknames
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_title_font_scale
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_ui_font_family
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_ui_font_scale
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_vote_format
import com.livefast.eattrash.raccoonforlemmy.core.resources.style_fill
import dev.zacsweers.metrox.viewmodel.metroViewModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigureContentViewScreen(
    modifier: Modifier = Modifier,
    model: ConfigureContentViewMviModel = metroViewModel<ConfigureContentViewViewModel>(),
) {
    val uiState by model.uiState.collectAsStateWithLifecycle()
    val navigationCoordinator = LocalUiDeps.current.navigationCoordinator
    val canPopState by navigationCoordinator.canPop.collectAsStateWithLifecycle()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val scrollState = rememberScrollState()
    var voteFormatBottomSheetOpened by remember { mutableStateOf(false) }
    var postLayoutBottomSheetOpened by remember { mutableStateOf(false) }
    var fontFamilyBottomSheetOpened by remember { mutableStateOf(false) }
    var fontScaleClassBottomSheet by remember { mutableStateOf<ContentFontClass?>(null) }
    var selectPostBodyMaxLinesBottomSheetOpened by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = topAppBarState.toWindowInsets(),
                scrollBehavior = scrollBehavior,
                title = {
                    Text(
                        modifier = Modifier.padding(horizontal = Spacing.s),
                        text = stringResource(CoreRes.string.settings_configure_content),
                        style = MaterialTheme.typography.titleMedium,
                    )
                },
                navigationIcon = {
                    if (canPopState) {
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
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier =
            Modifier
                .padding(
                    top = padding.calculateTopPadding(),
                ).nestedScroll(scrollBehavior.nestedScrollConnection),
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
            ) {
                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.abc),
                    title = stringResource(CoreRes.string.settings_configure_text),
                )

                // content font family
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_content_font_family),
                    value = uiState.contentFontFamily.toReadableName(),
                    onTap = {
                        fontFamilyBottomSheetOpened = true
                    },
                )

                // content font scale
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_title_font_scale),
                    value =
                    uiState.contentFontScale.title
                        .toFontScale()
                        .toReadableName(),
                    onTap = {
                        fontScaleClassBottomSheet = ContentFontClass.Title
                    },
                )
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_content_font_scale),
                    value =
                    uiState.contentFontScale.body
                        .toFontScale()
                        .toReadableName(),
                    onTap = {
                        fontScaleClassBottomSheet = ContentFontClass.Body
                    },
                )
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_comment_font_scale),
                    value =
                    uiState.contentFontScale.comment
                        .toFontScale()
                        .toReadableName(),
                    onTap = {
                        fontScaleClassBottomSheet = ContentFontClass.Comment
                    },
                )
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_ancillary_font_scale),
                    value =
                    uiState.contentFontScale.ancillary
                        .toFontScale()
                        .toReadableName(),
                    onTap = {
                        fontScaleClassBottomSheet = ContentFontClass.AncillaryText
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.style_fill),
                    title = stringResource(CoreRes.string.settings_configure_customizations),
                )

                // post layout
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_post_layout),
                    value = uiState.postLayout.toReadableName(),
                    onTap = {
                        postLayoutBottomSheetOpened = true
                    },
                )

                // body max lines in full layout
                if (uiState.postLayout == PostLayout.Full) {
                    SettingsRow(
                        title = stringResource(CoreRes.string.settings_post_body_max_lines),
                        value =
                        if (uiState.postBodyMaxLines == null) {
                            stringResource(CoreRes.string.settings_post_body_max_lines_unlimited)
                        } else {
                            uiState.postBodyMaxLines.toString()
                        },
                        onTap = {
                            selectPostBodyMaxLinesBottomSheetOpened = true
                        },
                    )
                }

                // prefer user nicknames
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_prefer_user_nicknames),
                    value = uiState.preferUserNicknames,
                    onChangeValue = { value ->
                        model.reduce(
                            ConfigureContentViewMviModel.Intent.ChangePreferUserNicknames(value),
                        )
                    },
                )

                // full height images
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_full_height_images),
                    value = uiState.fullHeightImages,
                    onChangeValue = { value ->
                        model.reduce(
                            ConfigureContentViewMviModel.Intent.ChangeFullHeightImages(value),
                        )
                    },
                )

                // full width images
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_full_width_images),
                    value = uiState.fullWidthImages,
                    onChangeValue = { value ->
                        model.reduce(
                            ConfigureContentViewMviModel.Intent.ChangeFullWidthImages(value),
                        )
                    },
                )

                // vote format
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_vote_format),
                    value = uiState.voteFormat.toReadableName(),
                    onTap = {
                        voteFormatBottomSheetOpened = true
                    },
                )

                // comment bar thickness
                SettingsIntValueRow(
                    title = stringResource(CoreRes.string.settings_comment_bar_thickness),
                    value = uiState.commentBarThickness,
                    onIncrement = {
                        model.reduce(ConfigureContentViewMviModel.Intent.IncrementCommentBarThickness)
                    },
                    onDecrement = {
                        model.reduce(ConfigureContentViewMviModel.Intent.DecrementCommentBarThickness)
                    },
                )

                // comment indent amount
                SettingsIntValueRow(
                    title = stringResource(CoreRes.string.settings_comment_indent_amount),
                    value = uiState.commentIndentAmount,
                    onIncrement = {
                        model.reduce(ConfigureContentViewMviModel.Intent.IncrementCommentIndentAmount)
                    },
                    onDecrement = {
                        model.reduce(ConfigureContentViewMviModel.Intent.DecrementCommentIndentAmount)
                    },
                )

                SettingsHeader(
                    icon = vectorResource(CoreRes.drawable.preview),
                    title = stringResource(CoreRes.string.create_post_tab_preview),
                )
                // preview
                ContentPreview(
                    modifier = Modifier.padding(top = Spacing.xxs),
                    postLayout = uiState.postLayout,
                    preferNicknames = uiState.preferUserNicknames,
                    showScores = uiState.voteFormat != VoteFormat.Hidden,
                    voteFormat = uiState.voteFormat,
                    fullHeightImage = uiState.fullHeightImages,
                    fullWidthImage = uiState.fullWidthImages,
                    commentBarThickness = uiState.commentBarThickness,
                    commentIndentAmount = uiState.commentIndentAmount,
                    downVoteEnabled = uiState.downVoteEnabled,
                )

                Spacer(modifier = Modifier.height(Spacing.xxxl))
            }
        }
    }

    if (voteFormatBottomSheetOpened) {
        val values =
            listOf(
                VoteFormat.Aggregated,
                VoteFormat.Separated,
                VoteFormat.Percentage,
                VoteFormat.Hidden,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_vote_format),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value.toReadableName())
            },
            onSelect = { index ->
                voteFormatBottomSheetOpened = false
                if (index != null) {
                    model.reduce(ConfigureContentViewMviModel.Intent.ChangeVoteFormat(value = values[index]))
                }
            },
        )
    }

    if (postLayoutBottomSheetOpened) {
        val values =
            listOf(
                PostLayout.Card,
                PostLayout.Compact,
                PostLayout.Full,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_post_layout),
            items =
            values.map { value ->
                CustomModalBottomSheetItem(label = value.toReadableName())
            },
            onSelect = { index ->
                postLayoutBottomSheetOpened = false
                if (index != null) {
                    model.reduce(ConfigureContentViewMviModel.Intent.ChangePostLayout(value = values[index]))
                }
            },
        )
    }

    if (fontFamilyBottomSheetOpened) {
        val items =
            listOf(
                UiFontFamily.Poppins,
                UiFontFamily.NotoSans,
                UiFontFamily.AtkinsonHyperlegible,
                UiFontFamily.Default,
            ).map { it.toInt() }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_ui_font_family),
            items =
            items.map { fontFamily ->
                CustomModalBottomSheetItem(
                    label = fontFamily.toUiFontFamily().toReadableName(),
                    customLabelStyle =
                    fontFamily
                        .toUiFontFamily()
                        .toTypography()
                        .titleMedium,
                )
            },
            onSelect = { index ->
                fontFamilyBottomSheetOpened = false
                if (index != null) {
                    model.reduce(
                        ConfigureContentViewMviModel.Intent.ChangeContentFontFamily(
                            value = items[index].toUiFontFamily(),
                        ),
                    )
                }
            },
        )
    }

    fontScaleClassBottomSheet?.also { contentClass ->
        val items =
            listOf(
                FontScale.Largest,
                FontScale.Larger,
                FontScale.Large,
                FontScale.Normal,
                FontScale.Small,
                FontScale.Smaller,
                FontScale.Smallest,
            ).map { it.scaleFactor }
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_ui_font_scale),
            items =
            items.map { font ->
                CustomModalBottomSheetItem(
                    label = font.toFontScale().toReadableName(),
                    customLabelStyle =
                    MaterialTheme.typography.titleMedium.let {
                        it.copy(fontSize = it.fontSize * font)
                    },
                )
            },
            onSelect = { index ->
                fontScaleClassBottomSheet = null
                if (index != null) {
                    model.reduce(
                        ConfigureContentViewMviModel.Intent.ChangeContentFontSize(
                            value = items[index],
                            contentClass = contentClass,
                        ),
                    )
                }
            },
        )
    }

    if (selectPostBodyMaxLinesBottomSheetOpened) {
        SelectNumberBottomSheet(
            title = stringResource(CoreRes.string.settings_post_body_max_lines),
            initialValue = uiState.postBodyMaxLines,
            onSelect = { value ->
                selectPostBodyMaxLinesBottomSheetOpened = false
                if (value != null) {
                    model.reduce(
                        ConfigureContentViewMviModel.Intent.SelectPostBodyMaxLines(
                            value = value.coerceAtMost(0),
                        ),
                    )
                }
            },
        )
    }
}
