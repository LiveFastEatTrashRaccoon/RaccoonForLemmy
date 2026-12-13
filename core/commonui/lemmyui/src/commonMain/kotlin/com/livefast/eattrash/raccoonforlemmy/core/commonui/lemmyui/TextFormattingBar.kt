package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.Dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_add_image
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_add_link
import com.livefast.eattrash.raccoonforlemmy.core.resources.code
import com.livefast.eattrash.raccoonforlemmy.core.resources.format_bold
import com.livefast.eattrash.raccoonforlemmy.core.resources.format_italic
import com.livefast.eattrash.raccoonforlemmy.core.resources.format_list_bulleted
import com.livefast.eattrash.raccoonforlemmy.core.resources.format_list_numbered
import com.livefast.eattrash.raccoonforlemmy.core.resources.format_monospace
import com.livefast.eattrash.raccoonforlemmy.core.resources.format_quote
import com.livefast.eattrash.raccoonforlemmy.core.resources.format_strikethrough
import com.livefast.eattrash.raccoonforlemmy.core.resources.image
import com.livefast.eattrash.raccoonforlemmy.core.resources.insert_bulleted_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.insert_numbered_list
import com.livefast.eattrash.raccoonforlemmy.core.resources.link
import com.livefast.eattrash.raccoonforlemmy.core.resources.strikethrough_s
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.LanguageModel
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun TextFormattingBar(
    textFieldValue: TextFieldValue,
    onChangeTextFieldValue: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    onSelectImage: (() -> Unit)? = null,
    currentLanguageId: Long? = null,
    availableLanguages: List<LanguageModel> = emptyList(),
    onSelectLanguage: (() -> Unit)? = null,
    lastActionIcon: ImageVector? = null,
    lastActionDescription: String? = null,
    onLastAction: (() -> Unit)? = null,
) {
    val textPlaceholder = "text here"
    val urlPlaceholder = "URL"
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        // bold
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val selection = textFieldValue.selection
                        val newValue =
                            textFieldValue.let {
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("**")
                                        if (selection.collapsed) {
                                            append(textPlaceholder)
                                        } else {
                                            append(
                                                it.text.substring(
                                                    selection.start,
                                                    selection.end,
                                                ),
                                            )
                                        }
                                        append("**")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection =
                                    if (selection.collapsed) {
                                        TextRange(index = selection.start + textPlaceholder.length + 2)
                                    } else {
                                        TextRange(
                                            start = it.selection.start + 2,
                                            end = it.selection.end + 2,
                                        )
                                    }
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.format_bold),
                contentDescription = stringResource(CoreRes.string.format_bold),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        // italic
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val selection = textFieldValue.selection
                        val newValue =
                            textFieldValue.let {
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("*")
                                        if (selection.collapsed) {
                                            append(textPlaceholder)
                                        } else {
                                            append(
                                                it.text.substring(
                                                    selection.start,
                                                    selection.end,
                                                ),
                                            )
                                        }
                                        append("*")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection =
                                    if (selection.collapsed) {
                                        TextRange(index = selection.start + textPlaceholder.length + 1)
                                    } else {
                                        TextRange(
                                            start = it.selection.start + 1,
                                            end = it.selection.end + 1,
                                        )
                                    }
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.format_italic),
                contentDescription = stringResource(CoreRes.string.format_italic),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        // strikethrough
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val selection = textFieldValue.selection
                        val newValue =
                            textFieldValue.let {
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("~~")
                                        if (selection.collapsed) {
                                            append(textPlaceholder)
                                        } else {
                                            append(
                                                it.text.substring(
                                                    selection.start,
                                                    selection.end,
                                                ),
                                            )
                                        }
                                        append("~~")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection =
                                    if (selection.collapsed) {
                                        TextRange(index = selection.start + textPlaceholder.length + 2)
                                    } else {
                                        TextRange(
                                            start = it.selection.start + 2,
                                            end = it.selection.end + 2,
                                        )
                                    }
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.strikethrough_s),
                tint = MaterialTheme.colorScheme.onBackground,
                contentDescription = stringResource(CoreRes.string.format_strikethrough),
            )
        }

        // image
        if (onSelectImage != null) {
            item {
                Icon(
                    modifier =
                    Modifier.onClick(
                        onClick = {
                            onSelectImage.invoke()
                        },
                    ),
                    imageVector = vectorResource(CoreRes.drawable.image),
                    contentDescription = stringResource(CoreRes.string.action_add_image),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }

        // hyperlink
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val newValue =
                            textFieldValue.let {
                                val selection = it.selection
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("[")
                                        if (selection.collapsed) {
                                            append(textPlaceholder)
                                        } else {
                                            append(
                                                it.text.substring(
                                                    selection.start,
                                                    selection.end,
                                                ),
                                            )
                                        }
                                        append("](")
                                        append(urlPlaceholder)
                                        append(")")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection =
                                    if (selection.collapsed) {
                                        TextRange(index = selection.start + textPlaceholder.length + 1)
                                    } else {
                                        TextRange(
                                            start = it.selection.start + 1,
                                            end = it.selection.end + 1,
                                        )
                                    }
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.link),
                contentDescription = stringResource(CoreRes.string.action_add_link),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        // inline code
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val newValue =
                            textFieldValue.let {
                                val selection = it.selection
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("`")
                                        if (selection.collapsed) {
                                            append(textPlaceholder)
                                        } else {
                                            append(
                                                it.text.substring(
                                                    selection.start,
                                                    selection.end,
                                                ),
                                            )
                                        }
                                        append("`")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection =
                                    if (selection.collapsed) {
                                        TextRange(index = selection.start + textPlaceholder.length + 1)
                                    } else {
                                        TextRange(
                                            start = it.selection.start + 1,
                                            end = it.selection.end + 1,
                                        )
                                    }
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.code),
                contentDescription = stringResource(CoreRes.string.format_monospace),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        // block quote
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val newValue =
                            textFieldValue.let {
                                val selection = it.selection
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("\n> ")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection = TextRange(index = selection.start + 3)
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.format_quote),
                contentDescription = stringResource(CoreRes.string.format_quote),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        // bulleted list
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val newValue =
                            textFieldValue.let {
                                val selection = it.selection
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("\n- ")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection = TextRange(index = selection.start + 3)
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.format_list_bulleted),
                contentDescription = stringResource(CoreRes.string.insert_bulleted_list),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        // numbered list
        item {
            Icon(
                modifier =
                Modifier.onClick(
                    onClick = {
                        val newValue =
                            textFieldValue.let {
                                val selection = it.selection
                                val newText =
                                    buildString {
                                        append(it.text.substring(0, selection.start))
                                        append("\n1. ")
                                        append(
                                            it.text.substring(
                                                selection.end,
                                                it.text.length,
                                            ),
                                        )
                                    }
                                val newSelection = TextRange(index = selection.start + 4)
                                it.copy(text = newText, selection = newSelection)
                            }
                        onChangeTextFieldValue(newValue)
                    },
                ),
                imageVector = vectorResource(CoreRes.drawable.format_list_numbered),
                contentDescription = stringResource(CoreRes.string.insert_numbered_list),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }

        // language selection
        if (onSelectLanguage != null) {
            item {
                Box(
                    modifier =
                    Modifier
                        .size(IconSize.m)
                        .border(
                            color = MaterialTheme.colorScheme.onBackground,
                            width = Dp.Hairline,
                            shape = RoundedCornerShape(CornerSize.m),
                        ).clickable(onClick = onSelectLanguage)
                        .padding(Spacing.xxxs),
                    contentAlignment = Alignment.Center,
                ) {
                    val languageCode =
                        availableLanguages
                            .firstOrNull { l ->
                                l.id == currentLanguageId
                            }?.takeIf { l ->
                                l.id > 0 // undetermined language
                            }?.code ?: "λ"
                    Text(
                        text = languageCode,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        if (lastActionIcon != null && onLastAction != null) {
            item {
                Icon(
                    modifier =
                    Modifier.onClick(
                        onClick = {
                            onLastAction()
                        },
                    ),
                    imageVector = lastActionIcon,
                    contentDescription = lastActionDescription,
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}
