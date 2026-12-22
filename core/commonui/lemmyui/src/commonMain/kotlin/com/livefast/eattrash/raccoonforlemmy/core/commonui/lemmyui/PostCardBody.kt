package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.READ_CONTENT_ALPHA
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.toTypography
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.markdown.CustomMarkdownWrapperController
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.preventScrollOnSelection
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import kotlinx.coroutines.flow.map

@Composable
fun PostCardBody(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int? = null,
    autoLoadImages: Boolean = true,
    blurImages: Boolean = false,
    markRead: Boolean = false,
    highlightText: String? = null,
    onClick: (() -> Unit)? = null,
    onOpenImage: ((String) -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val uriHandler = LocalUriHandler.current
    val uiDeps = LocalUiDeps.current
    val settingsRepository = uiDeps.settingsRepository
    val themeRepository = uiDeps.themeRepository
    val fontFamily by themeRepository.contentFontFamily.collectAsStateWithLifecycle()
    val typography = fontFamily.toTypography()
    val additionalAlphaFactor = if (markRead) READ_CONTENT_ALPHA else 1f
    val enableAlternateMarkdownRendering by settingsRepository.currentSettings
        .map { it.enableAlternateMarkdownRendering }
        .collectAsStateWithLifecycle(false)

    if (text.isNotEmpty()) {
        SelectionContainer(modifier = modifier.preventScrollOnSelection()) {
            CustomMarkdownWrapperController(
                modifier = Modifier.padding(horizontal = Spacing.xxs),
                content = text,
                maxLines = maxLines,
                autoLoadImages = autoLoadImages,
                typography =
                markdownTypography(
                    h1 = typography.titleLarge,
                    h2 = typography.titleLarge,
                    h3 = typography.titleMedium,
                    h4 = typography.titleMedium,
                    h5 = typography.titleSmall,
                    h6 = typography.titleSmall,
                    text = typography.bodyMedium,
                    paragraph = typography.bodyMedium,
                    quote = typography.bodyMedium,
                    bullet = typography.bodyMedium,
                    list = typography.bodyMedium,
                    ordered = typography.bodyMedium,
                    code = typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    inlineCode = typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                    textLink = TextLinkStyles(
                        style = typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                        ).toSpanStyle(),
                    ),
                    table = typography.bodyMedium,
                    alertTitle = typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                ),
                colors =
                markdownColor(
                    text = MaterialTheme.colorScheme.onBackground.copy(alpha = additionalAlphaFactor),
                    codeBackground = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f),
                    dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    inlineCodeBackground = MaterialTheme.colorScheme.onBackground.copy(alpha = additionalAlphaFactor),
                ),
                highlightText = highlightText,
                enableAlternateRendering = enableAlternateMarkdownRendering,
                blurImages = blurImages,
                onOpenUrl = { url ->
                    uriHandler.openUri(url)
                },
                onOpenImage = { url ->
                    onOpenImage?.invoke(url)
                },
                onClick = onClick,
                onDoubleClick = onDoubleClick,
                onLongClick = onLongClick,
            )
        }
    }
}
