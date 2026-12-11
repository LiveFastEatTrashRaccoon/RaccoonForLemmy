package com.livefast.eattrash.raccoonforlemmy.feature.settings.colors

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.CommentBarTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.FontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.scaleFactor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toDownVoteColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toFontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toIcon
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toInt
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toReadableName
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toReplyColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toSaveColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toUpVoteColor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberAppColorRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberColorSchemeProvider
import com.livefast.eattrash.raccoonforlemmy.core.appearance.di.rememberThemeRepository
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toTypography
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toWindowInsets
import com.livefast.eattrash.raccoonforlemmy.core.architecture.di.getViewModel
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.MultiColorPreview
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsColorRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsMultiColorRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.SettingsSwitchRow
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomColorPickerDialog
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheet
import com.livefast.eattrash.raccoonforlemmy.core.commonui.modals.CustomModalBottomSheetItem
import com.livefast.eattrash.raccoonforlemmy.core.navigation.di.rememberNavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.core.persistence.di.rememberSettingsRepository
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_go_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.arrow_back
import com.livefast.eattrash.raccoonforlemmy.core.resources.chevron_forward
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_custom
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_colors_and_fonts
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_comment_bar_theme
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_custom_seed_color
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_downvote_color
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_dynamic_colors
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_item_random_theme_color
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_reply_color
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_save_color
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_subtitle_random_theme_color
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_ui_font_family
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_ui_font_scale
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_ui_theme
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_upvote_color
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.time.Duration.Companion.milliseconds

enum class CustomColorType {
    UpvoteColor,
    DownvoteColor,
    ReplyColor,
    SaveColor,
    None,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsColorAndFontScreen(modifier: Modifier = Modifier) {
    val model: SettingsColorAndFontMviModel = getViewModel<SettingsColorAndFontViewModel>()
    val uiState by model.uiState.collectAsState()
    val navigationCoordinator = rememberNavigationCoordinator()
    val canPopState by navigationCoordinator.canPop.collectAsState()
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)
    val settingsRepository = rememberSettingsRepository()
    val themeRepository = rememberThemeRepository()
    val appColorRepository = rememberAppColorRepository()
    val scrollState = rememberScrollState()
    val colorSchemeProvider = rememberColorSchemeProvider()
    val defaultTheme =
        if (isSystemInDarkTheme()) {
            UiTheme.Dark
        } else {
            UiTheme.Light
        }
    var uiFontSizeWorkaround by remember { mutableStateOf(true) }
    var uiThemeBottomSheetOpened by remember { mutableStateOf(false) }
    var customColorBottomSheetOpened by remember { mutableStateOf(false) }
    var voteThemeBottomSheetOpened by remember { mutableStateOf(false) }
    var commentBarColorsBottomSheetOpened by remember { mutableStateOf(false) }
    var fontFamilyBottomSheetOpened by remember { mutableStateOf(false) }
    var fontScaleBottomSheetOpened by remember { mutableStateOf(false) }
    var customColorPickerDialogOpened by remember { mutableStateOf(false) }
    var customColorTypeSelection by remember { mutableStateOf(CustomColorType.None) }

    LaunchedEffect(themeRepository) {
        themeRepository.uiFontScale
            .drop(1)
            .onEach {
                uiFontSizeWorkaround = false
                delay(50.milliseconds)
                uiFontSizeWorkaround = true
            }.launchIn(this)
    }

    if (!uiFontSizeWorkaround) {
        return
    }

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
                        text = stringResource(CoreRes.string.settings_colors_and_fonts),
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
                // theme
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_ui_theme),
                    value = uiState.uiTheme.toReadableName(),
                    onTap = {
                        uiThemeBottomSheetOpened = true
                    },
                )

                // dynamic colors
                if (uiState.supportsDynamicColors) {
                    SettingsSwitchRow(
                        title = stringResource(CoreRes.string.settings_dynamic_colors),
                        value = uiState.dynamicColors,
                        onChangeValue = { value ->
                            model.reduce(
                                SettingsColorAndFontMviModel.Intent.ChangeDynamicColors(value),
                            )
                        },
                    )
                }
                // random color
                SettingsSwitchRow(
                    title = stringResource(CoreRes.string.settings_item_random_theme_color),
                    subtitle = stringResource(CoreRes.string.settings_subtitle_random_theme_color),
                    value = uiState.randomColor,
                    onChangeValue = { value ->
                        model.reduce(
                            SettingsColorAndFontMviModel.Intent.ChangeRandomColor(value),
                        )
                    },
                )

                // custom scheme seed color
                SettingsColorRow(
                    title = stringResource(CoreRes.string.settings_custom_seed_color),
                    value =
                    uiState.customSeedColor ?: colorSchemeProvider
                        .getColorScheme(
                            theme = uiState.uiTheme ?: defaultTheme,
                            dynamic = uiState.dynamicColors,
                        ).primary,
                    onTap = {
                        customColorBottomSheetOpened = true
                    },
                )

                if (uiState.isLogged) {
                    // action colors
                    SettingsColorRow(
                        title = stringResource(CoreRes.string.settings_upvote_color),
                        value = uiState.upVoteColor ?: MaterialTheme.colorScheme.primary,
                        onTap = {
                            customColorTypeSelection = CustomColorType.UpvoteColor
                            voteThemeBottomSheetOpened = true
                        },
                    )
                    SettingsColorRow(
                        title = stringResource(CoreRes.string.settings_downvote_color),
                        value = uiState.downVoteColor ?: MaterialTheme.colorScheme.tertiary,
                        onTap = {
                            customColorTypeSelection = CustomColorType.DownvoteColor
                            voteThemeBottomSheetOpened = true
                        },
                    )
                    SettingsColorRow(
                        title = stringResource(CoreRes.string.settings_reply_color),
                        value = uiState.replyColor ?: MaterialTheme.colorScheme.secondary,
                        onTap = {
                            customColorTypeSelection = CustomColorType.ReplyColor
                            voteThemeBottomSheetOpened = true
                        },
                    )
                    SettingsColorRow(
                        title = stringResource(CoreRes.string.settings_save_color),
                        value =
                        uiState.saveColor
                            ?: MaterialTheme.colorScheme.secondaryContainer,
                        onTap = {
                            customColorTypeSelection = CustomColorType.SaveColor
                            voteThemeBottomSheetOpened = true
                        },
                    )
                }

                // comment bar theme
                val commentBarColors =
                    themeRepository.getCommentBarColors(uiState.commentBarTheme)
                SettingsMultiColorRow(
                    title = stringResource(CoreRes.string.settings_comment_bar_theme),
                    values = commentBarColors,
                    onTap = {
                        commentBarColorsBottomSheetOpened = true
                    },
                )

                // font family
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_ui_font_family),
                    value = uiState.uiFontFamily.toReadableName(),
                    onTap = {
                        fontFamilyBottomSheetOpened = true
                    },
                )

                // font scale
                SettingsRow(
                    title = stringResource(CoreRes.string.settings_ui_font_scale),
                    value = uiState.uiFontScale.toFontScale().toReadableName(),
                    onTap = {
                        fontScaleBottomSheetOpened = true
                    },
                )
            }
        }
    }

    if (uiThemeBottomSheetOpened) {
        val items =
            listOf(
                UiTheme.Light,
                UiTheme.Dark,
                UiTheme.Black,
                UiTheme.Default,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_ui_theme),
            items =
            items.map { theme ->
                CustomModalBottomSheetItem(
                    label = theme.toReadableName(),
                    trailingContent = {
                        Icon(
                            modifier = Modifier.size(IconSize.m),
                            imageVector = theme.toIcon(),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    },
                )
            },
            onSelect = { index ->
                uiThemeBottomSheetOpened = false
                if (index != null) {
                    model.reduce(SettingsColorAndFontMviModel.Intent.ChangeTheme(items[index]))
                }
            },
        )
    }

    if (customColorBottomSheetOpened) {
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_custom_seed_color),
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            items =
            buildList {
                this +=
                    appColorRepository.getColors().map { theme ->
                        CustomModalBottomSheetItem(
                            label = theme.toReadableName(),
                            trailingContent = {
                                Box(
                                    modifier =
                                    Modifier
                                        .padding(start = Spacing.xs)
                                        .size(size = IconSize.m)
                                        .background(
                                            color = theme.toColor(),
                                            shape = CircleShape,
                                        ),
                                )
                            },
                        )
                    }
                this +=
                    CustomModalBottomSheetItem(
                        label = stringResource(CoreRes.string.settings_color_custom),
                        trailingContent = {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.chevron_forward),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        },
                    )
            },
            onSelect = { index ->
                customColorBottomSheetOpened = false
                if (index != null) {
                    if (index in appColorRepository.getColors().indices) {
                        model.reduce(
                            SettingsColorAndFontMviModel.Intent.ChangeThemeColor(
                                appColorRepository.getColors()[index].toColor(),
                            ),
                        )
                    } else {
                        customColorPickerDialogOpened = true
                        customColorBottomSheetOpened = true
                    }
                }
            },
        )
        if (customColorPickerDialogOpened) {
            val current =
                settingsRepository.currentSettings.value.customSeedColor
                    ?.let { Color(it) }
            CustomColorPickerDialog(
                initialValue = current ?: MaterialTheme.colorScheme.primary,
                onClose = { newColor ->
                    customColorPickerDialogOpened = false
                    customColorBottomSheetOpened = false
                    if (newColor != null) {
                        model.reduce(SettingsColorAndFontMviModel.Intent.ChangeThemeColor(newColor))
                    }
                },
            )
        }
    }

    if (voteThemeBottomSheetOpened) {
        val items =
            listOf(
                CommentBarTheme.Blue,
                CommentBarTheme.Green,
                CommentBarTheme.Red,
                CommentBarTheme.Rainbow,
            )
        CustomModalBottomSheet(
            title =
            when (customColorTypeSelection) {
                CustomColorType.UpvoteColor -> {
                    stringResource(CoreRes.string.settings_upvote_color)
                }

                CustomColorType.DownvoteColor -> {
                    stringResource(CoreRes.string.settings_downvote_color)
                }

                CustomColorType.ReplyColor -> {
                    stringResource(CoreRes.string.settings_reply_color)
                }

                CustomColorType.SaveColor -> {
                    stringResource(CoreRes.string.settings_save_color)
                }

                else -> {
                    ""
                }
            },
            items =
            buildList {
                this +=
                    items.map { barTheme ->
                        CustomModalBottomSheetItem(
                            label = barTheme.toReadableName(),
                            trailingContent = {
                                Box(
                                    modifier =
                                    Modifier
                                        .size(IconSize.m)
                                        .background(
                                            color =
                                            when (customColorTypeSelection) {
                                                CustomColorType.UpvoteColor -> {
                                                    barTheme.toUpVoteColor()
                                                }

                                                CustomColorType.DownvoteColor -> {
                                                    barTheme.toDownVoteColor()
                                                }

                                                CustomColorType.ReplyColor -> {
                                                    barTheme.toReplyColor()
                                                }

                                                CustomColorType.SaveColor -> {
                                                    barTheme.toSaveColor()
                                                }

                                                else -> {
                                                    Color.Unspecified
                                                }
                                            },
                                            shape = CircleShape,
                                        ),
                                )
                            },
                        )
                    }
                this +=
                    CustomModalBottomSheetItem(
                        label = stringResource(CoreRes.string.settings_color_custom),
                        trailingContent = {
                            Icon(
                                imageVector = vectorResource(CoreRes.drawable.chevron_forward),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onBackground,
                            )
                        },
                    )
            },
            onSelect = { index ->
                voteThemeBottomSheetOpened = false
                if (index != null) {
                    if (index in items.indices) {
                        val intent = SettingsColorAndFontMviModel.Intent.ChangeActionColor(
                            value =
                            when (customColorTypeSelection) {
                                CustomColorType.UpvoteColor -> {
                                    items[index].toUpVoteColor()
                                }

                                CustomColorType.DownvoteColor -> {
                                    items[index].toDownVoteColor()
                                }

                                CustomColorType.ReplyColor -> {
                                    items[index].toReplyColor()
                                }

                                CustomColorType.SaveColor -> {
                                    items[index].toSaveColor()
                                }

                                else -> {
                                    Color.Unspecified
                                }
                            },
                            type = customColorTypeSelection,
                        )
                        model.reduce(intent)
                        customColorTypeSelection = CustomColorType.None
                    } else {
                        customColorPickerDialogOpened = true
                        voteThemeBottomSheetOpened = true
                    }
                }
            },
        )
        if (customColorPickerDialogOpened) {
            val current =
                settingsRepository.currentSettings.value.customSeedColor
                    ?.let { Color(it) }
            CustomColorPickerDialog(
                initialValue = current ?: MaterialTheme.colorScheme.primary,
                onClose = { newColor ->
                    customColorPickerDialogOpened = false
                    voteThemeBottomSheetOpened = false
                    if (newColor != null) {
                        model.reduce(
                            SettingsColorAndFontMviModel.Intent.ChangeActionColor(
                                value = newColor,
                                type = customColorTypeSelection,
                            ),
                        )
                    }
                    customColorTypeSelection = CustomColorType.None
                },
            )
        }
    }

    if (commentBarColorsBottomSheetOpened) {
        val items =
            listOf(
                CommentBarTheme.Blue,
                CommentBarTheme.Green,
                CommentBarTheme.Red,
                CommentBarTheme.Rainbow,
            )
        CustomModalBottomSheet(
            title = stringResource(CoreRes.string.settings_comment_bar_theme),
            items =
            items.map { barTheme ->
                CustomModalBottomSheetItem(
                    label = barTheme.toReadableName(),
                    trailingContent = {
                        val colors = themeRepository.getCommentBarColors(barTheme)
                        MultiColorPreview(
                            modifier = Modifier.size(36.dp),
                            colors = colors,
                        )
                    },
                )
            },
            onSelect = { index ->
                commentBarColorsBottomSheetOpened = false
                if (index != null && index in items.indices) {
                    model.reduce(SettingsColorAndFontMviModel.Intent.ChangeCommentBarTheme(value = items[index]))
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
                    model.reduce(SettingsColorAndFontMviModel.Intent.ChangeFontFamily(items[index].toUiFontFamily()))
                }
            },
        )
    }

    if (fontScaleBottomSheetOpened) {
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
                fontScaleBottomSheetOpened = false
                if (index != null) {
                    model.reduce(SettingsColorAndFontMviModel.Intent.ChangeFontSize(items[index]))
                }
            },
        )
    }
}
