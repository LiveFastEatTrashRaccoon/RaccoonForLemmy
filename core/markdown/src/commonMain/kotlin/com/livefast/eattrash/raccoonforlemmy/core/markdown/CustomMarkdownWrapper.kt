package com.livefast.eattrash.raccoonforlemmy.core.markdown

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.mikepenz.markdown.annotator.annotatorSettings
import com.mikepenz.markdown.annotator.buildMarkdownAnnotatedString
import com.mikepenz.markdown.compose.LocalMarkdownAnnotator
import com.mikepenz.markdown.compose.LocalMarkdownTypography
import com.mikepenz.markdown.compose.Markdown
import com.mikepenz.markdown.compose.components.MarkdownComponents
import com.mikepenz.markdown.compose.components.markdownComponents
import com.mikepenz.markdown.compose.elements.MarkdownText
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.MarkdownAnnotator
import com.mikepenz.markdown.model.MarkdownColors
import com.mikepenz.markdown.model.MarkdownPadding
import com.mikepenz.markdown.model.MarkdownTypography
import com.mikepenz.markdown.model.markdownPadding
import com.mikepenz.markdown.utils.codeSpanStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.intellij.markdown.ast.ASTNode
import kotlin.math.floor
import kotlin.time.Duration.Companion.milliseconds

private val String.isImage: Boolean
    get() = ImageRegex.image.matches(this)

private const val MAX_LINES_SCALE_FACTOR = 0.97f
private const val GLOBAL_SCALE_FACTOR = 0.99f
private val LINK_DELAY = 250.milliseconds
private val SPOILER_BODY_PADDING = 9.dp
private val SPOILER_INDICATOR_FONT_SIZE = 20.sp
private val CODE_BLOCK_REGEX = Regex("`{3,}(.|\\n)+?(`{3,})")

private data class MarkdownRenderConfig(
    val colors: MarkdownColors,
    val typography: MarkdownTypography,
    val padding: MarkdownPadding,
    val autoLoadImages: Boolean,
    val maxLines: Int?,
    val highlightText: String?,
    val blurImages: Boolean,
    val onOpenUrl: ((String) -> Unit)?,
    val onOpenImage: ((String) -> Unit)?,
    val onClick: (() -> Unit)?,
    val onDoubleClick: (() -> Unit)?,
    val onLongClick: (() -> Unit)?,
)

@Composable
fun CustomMarkdownWrapperController(
    content: String,
    modifier: Modifier = Modifier,
    autoLoadImages: Boolean = true,
    colors: MarkdownColors = markdownColor(),
    typography: MarkdownTypography = markdownTypography(),
    padding: MarkdownPadding = markdownPadding(),
    maxLines: Int? = null,
    highlightText: String? = null,
    blurImages: Boolean = false,
    onOpenUrl: ((String) -> Unit)? = null,
    onOpenImage: ((String) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val config =
        MarkdownRenderConfig(
            colors = colors,
            typography = typography,
            padding = padding,
            autoLoadImages = autoLoadImages,
            maxLines = maxLines,
            highlightText = highlightText,
            blurImages = blurImages,
            onOpenUrl = onOpenUrl,
            onOpenImage = onOpenImage,
            onClick = onClick,
            onDoubleClick = onDoubleClick,
            onLongClick = onLongClick,
        )
    if (SpoilerRegex.spoilerOpening.containsMatchIn(content)) {
        val codeBlockMatches = CODE_BLOCK_REGEX.findAll(content)
        var previousIndex = 0
        Column(modifier = modifier) {
            SpoilerRegex.spoilerFull
                .findAll(content)
                .filter { spoiler ->
                    codeBlockMatches.none { codeBlock ->
                        codeBlock.range.first < spoiler.range.first && codeBlock.range.last > spoiler.range.last
                    }
                }.forEach { matchRes ->
                    if (previousIndex < matchRes.range.first) {
                        CustomMarkdownWrapper(
                            content = content.substring(previousIndex, matchRes.range.first),
                            config = config,
                        )
                    }
                    MarkdownSpoilerBlock(
                        content = content.substring(matchRes.range.first, matchRes.range.last),
                        config = config,
                    )
                    previousIndex = matchRes.range.last
                }
            if (previousIndex < content.length - 1) {
                CustomMarkdownWrapper(
                    content = content.substring(previousIndex, content.length),
                    config = config,
                )
            }
        }
    } else {
        CustomMarkdownWrapper(
            content = content,
            config = config,
            modifier = modifier,
        )
    }
}

@Composable
private fun CustomMarkdownWrapper(content: String, config: MarkdownRenderConfig, modifier: Modifier = Modifier) {
    CustomMarkdownWrapper(
        content = content,
        modifier = modifier,
        colors = config.colors,
        typography = config.typography,
        padding = config.padding,
        autoLoadImages = config.autoLoadImages,
        maxLines = config.maxLines,
        highlightText = config.highlightText,
        blurImages = config.blurImages,
        onOpenUrl = config.onOpenUrl,
        onOpenImage = config.onOpenImage,
        onClick = config.onClick,
        onDoubleClick = config.onDoubleClick,
        onLongClick = config.onLongClick,
    )
}

@Composable
fun CustomMarkdownWrapper(
    content: String,
    modifier: Modifier = Modifier,
    colors: MarkdownColors = markdownColor(),
    typography: MarkdownTypography = markdownTypography(),
    padding: MarkdownPadding = markdownPadding(),
    autoLoadImages: Boolean = true,
    maxLines: Int? = null,
    highlightText: String? = null,
    blurImages: Boolean = false,
    onOpenUrl: ((String) -> Unit)? = null,
    onOpenImage: ((String) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onDoubleClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val density = LocalDensity.current
    val maxHeightDp = computeMaxHeightDp(maxLines = maxLines, typography = typography, density = density)
    var isOpeningUrl by remember { mutableStateOf(false) }
    var isReleasingLongPress by remember { mutableStateOf(false) }
    val markdownViewConfiguration = rememberMarkdownViewConfiguration()
    val customUriHandler =
        rememberMarkdownUriHandler(
            isReleasingLongPress = { isReleasingLongPress },
            onOpeningUrlChange = { isOpeningUrl = it },
            onOpenUrl = onOpenUrl,
        )
    val components =
        createMarkdownComponents(
            autoLoadImages = autoLoadImages,
            blurImages = blurImages,
            highlightText = highlightText,
            onOpenImage = onOpenImage,
        )

    CompositionLocalProvider(
        LocalUriHandler provides customUriHandler,
        LocalViewConfiguration provides markdownViewConfiguration,
        LocalDensity provides
            Density(
                density = density.density,
                fontScale = density.fontScale * GLOBAL_SCALE_FACTOR,
            ),
    ) {
        Markdown(
            modifier =
            modifier
                .heightIn(min = 0.dp, max = maxHeightDp)
                .detectLongPressRelease { isReleasingLongPress = it }
                .onClick(
                    indication = null,
                    onClick = {
                        if (!isOpeningUrl) {
                            onClick?.invoke()
                        }
                    },
                    onLongClick = {
                        onLongClick?.invoke()
                    },
                    onDoubleClick = {
                        onDoubleClick?.invoke()
                    },
                ),
            content = content.sanitize(),
            colors = colors,
            typography = typography,
            padding = padding,
            components = components,
            imageTransformer = provideImageTransformer(),
        )
    }
}

private fun computeMaxHeightDp(maxLines: Int?, typography: MarkdownTypography, density: Density): Dp = with(density) {
    if (maxLines == null) {
        Dp.Unspecified
    } else {
        val lineHeight = typography.paragraph.lineHeight
        val base =
            if (lineHeight.isUnspecified) {
                floor(typography.paragraph.fontSize.toPx() * MAX_LINES_SCALE_FACTOR)
            } else {
                lineHeight.toPx() * MAX_LINES_SCALE_FACTOR
            }
        (base * maxLines).toDp()
    }
}

@Composable
private fun rememberMarkdownViewConfiguration(): ViewConfiguration {
    val baseViewConfiguration = LocalViewConfiguration.current
    return remember(baseViewConfiguration) {
        // Compose expands any pointer target smaller than 48dp, ignoring the clip applied to
        // links: this would make links clickable well beyond their glyphs
        object : ViewConfiguration by baseViewConfiguration {
            override val minimumTouchTargetSize: DpSize = DpSize.Zero
        }
    }
}

@Composable
private fun rememberMarkdownUriHandler(
    isReleasingLongPress: () -> Boolean,
    onOpeningUrlChange: (Boolean) -> Unit,
    onOpenUrl: ((String) -> Unit)?,
): UriHandler {
    val scope = rememberCoroutineScope()
    val currentOnOpenUrl by rememberUpdatedState(onOpenUrl)
    return remember(scope) {
        object : UriHandler {
            override fun openUri(uri: String) {
                if (isReleasingLongPress()) {
                    return
                }
                onOpeningUrlChange(true)
                currentOnOpenUrl?.invoke(uri)
                scope.launch {
                    delay(LINK_DELAY)
                    onOpeningUrlChange(false)
                }
            }
        }
    }
}

private fun createMarkdownComponents(
    autoLoadImages: Boolean,
    blurImages: Boolean,
    highlightText: String?,
    onOpenImage: ((String) -> Unit)?,
): MarkdownComponents = markdownComponents(
    paragraph = { model ->
        val substring =
            model.content.substring(
                startIndex = model.node.startOffset,
                endIndex = model.node.endOffset,
            )
        when {
            substring.isImage -> {
                val res = ImageRegex.image.find(substring)
                val link =
                    res
                        ?.groups
                        ?.get("url")
                        ?.value
                        .orEmpty()
                CustomMarkdownImage(
                    url = link,
                    autoLoadImages = autoLoadImages,
                    blurred = blurImages,
                    onOpenImage = onOpenImage,
                )
            }

            else -> {
                MarkdownParagraphWithHighlights(
                    content = model.content,
                    node = model.node,
                    highlightText = highlightText,
                )
            }
        }
    },
    image = { model ->
        CustomMarkdownImage(
            node = model.node,
            content = model.content,
            autoLoadImages = autoLoadImages,
            blurred = blurImages,
            onOpenImage = onOpenImage,
        )
    },
)

private fun Modifier.detectLongPressRelease(onChange: (Boolean) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        // the Initial pass sees the events before the links do
        val down = awaitFirstDown(
            requireUnconsumed = false,
            pass = PointerEventPass.Initial,
        )
        val up = waitForUpOrCancellation(pass = PointerEventPass.Initial) ?: return@awaitEachGesture
        val pressDuration = up.uptimeMillis - down.uptimeMillis
        if (pressDuration >= viewConfiguration.longPressTimeoutMillis) {
            onChange(true)
            // the Final pass of the same event comes after the links have handled it
            awaitPointerEvent(PointerEventPass.Final)
            onChange(false)
        }
    }
}

@Composable
internal fun MarkdownParagraphWithHighlights(
    content: String,
    node: ASTNode,
    modifier: Modifier = Modifier,
    typography: MarkdownTypography = LocalMarkdownTypography.current,
    annotator: MarkdownAnnotator = LocalMarkdownAnnotator.current,
    highlightText: String? = null,
) {
    val highlightColor = Color(255, 194, 10, 150)
    var styledText =
        buildAnnotatedString {
            pushStyle(typography.paragraph.toSpanStyle())
            buildMarkdownAnnotatedString(
                content = content,
                node = node,
                annotatorSettings =
                annotatorSettings(
                    linkTextSpanStyle = typography.textLink,
                    codeSpanStyle = typography.codeSpanStyle,
                    annotator = annotator,
                ),
            )
            pop()
        }

    if (highlightText != null) {
        val startIndex = styledText.indexOf(highlightText, 0, true)
        val builder = AnnotatedString.Builder(styledText)
        if (startIndex > -1) {
            builder.addStyle(
                style = SpanStyle(background = highlightColor),
                startIndex,
                startIndex + highlightText.length,
            )

            styledText = builder.toAnnotatedString()
        }
    }

    MarkdownText(
        content = styledText,
        node = node,
        modifier = modifier,
        style = typography.paragraph,
        sourceContent = content,
    )
}

@Composable
private fun MarkdownSpoilerBlock(content: String, config: MarkdownRenderConfig, modifier: Modifier = Modifier) {
    val matches = SpoilerRegex.spoilerOpening.findAll(content)
    val spoilerTitle =
        matches
            .first()
            .groups["title"]
            ?.value
            .orEmpty()
    val spoilerBody = content.replaceFirst(SpoilerRegex.spoilerOpening, "")
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier =
        modifier.clickable {
            isExpanded = !isExpanded
        },
    ) {
        MarkdownSpoilerHeader(
            title = spoilerTitle,
            isExpanded = isExpanded,
            modifier = Modifier.fillMaxWidth(),
        )
        if (isExpanded) {
            MarkdownSpoilerBody(
                spoilerBody = spoilerBody,
                hasNestedSpoilers = matches.count() > 1,
                config = config,
                modifier =
                Modifier.padding(
                    start = SPOILER_BODY_PADDING,
                    bottom = SPOILER_BODY_PADDING,
                ),
            )
        }
    }
}

@Composable
private fun MarkdownSpoilerHeader(title: String, isExpanded: Boolean, modifier: Modifier = Modifier) {
    Text(
        modifier = modifier,
        text =
        buildAnnotatedString {
            withStyle(SpanStyle(fontSize = SPOILER_INDICATOR_FONT_SIZE)) {
                append(
                    if (isExpanded) {
                        "▼︎ "
                    } else {
                        "▶︎ "
                    },
                )
            }
            append(title)
        },
    )
}

@Composable
private fun MarkdownSpoilerBody(
    spoilerBody: String,
    hasNestedSpoilers: Boolean,
    config: MarkdownRenderConfig,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        if (hasNestedSpoilers) {
            var previousIndex = 0
            SpoilerRegex.spoilerFull.findAll(spoilerBody).forEach { matchRes ->
                if (previousIndex < matchRes.range.first) {
                    CustomMarkdownWrapper(
                        content = spoilerBody.substring(previousIndex, matchRes.range.first),
                        config = config,
                    )
                }
                MarkdownSpoilerBlock(
                    content = spoilerBody.substring(matchRes.range.first, matchRes.range.last),
                    config = config,
                )
                previousIndex = matchRes.range.last
            }
        } else {
            CustomMarkdownWrapper(
                content = spoilerBody.trimEnd(':'),
                config = config,
            )
        }
    }
}
