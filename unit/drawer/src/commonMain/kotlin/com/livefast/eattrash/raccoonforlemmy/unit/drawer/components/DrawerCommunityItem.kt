package com.livefast.eattrash.raccoonforlemmy.unit.drawer.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.IconSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ancillaryTextAlpha
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomDropDown
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.CustomImage
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.PlaceholderImage
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.Option
import com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui.OptionId
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.star
import com.livefast.eattrash.raccoonforlemmy.core.resources.star_fill
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import org.jetbrains.compose.resources.vectorResource

@Composable
internal fun DrawerCommunityItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    url: String? = null,
    favorite: Boolean = false,
    autoLoadImages: Boolean = true,
    options: List<Option> = emptyList(),
    onSelect: (() -> Unit)? = null,
    onToggleFavorite: (() -> Unit)? = null,
    onOpenOptions: (() -> Unit)? = null,
    onSelectOption: ((OptionId) -> Unit)? = null,
) {
    var optionsMenuOpen by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(CircleShape)
                .combinedClickable(
                    onClick = {
                        onSelect?.invoke()
                    },
                    onLongClick =
                    if (options.isNotEmpty()) {
                        {
                            onOpenOptions?.invoke()
                            optionsMenuOpen = true
                        }
                    } else {
                        null
                    },
                ).padding(
                    start = 16.dp,
                    end = 24.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val iconSize = IconSize.m
            if (!url.isNullOrEmpty() && autoLoadImages) {
                CustomImage(
                    modifier =
                    Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(iconSize / 2)),
                    url = url,
                    autoload = autoLoadImages,
                    contentScale = ContentScale.FillBounds,
                )
            } else {
                PlaceholderImage(
                    size = iconSize,
                    title = title,
                )
            }
            Spacer(Modifier.width(12.dp))

            val fullColor = MaterialTheme.colorScheme.onBackground
            val ancillaryColor =
                MaterialTheme.colorScheme.onBackground.copy(alpha = ancillaryTextAlpha)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = fullColor,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                )
                subtitle.takeIf { it != title }?.also { subtitle ->
                    Text(
                        text = subtitle,
                        color = ancillaryColor,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            }

            if (onToggleFavorite != null || favorite) {
                Spacer(Modifier.width(12.dp))
                Icon(
                    modifier =
                    Modifier
                        .size(IconSize.s)
                        .padding(start = 1.dp)
                        .onClick(onClick = { onToggleFavorite?.invoke() }),
                    imageVector = if (favorite) {
                        vectorResource(
                            CoreRes.drawable.star_fill,
                        )
                    } else {
                        vectorResource(CoreRes.drawable.star)
                    },
                    contentDescription = "",
                    tint =
                    MaterialTheme.colorScheme.onBackground.let {
                        if (favorite) {
                            it
                        } else {
                            it.copy(alpha = 0.25f)
                        }
                    },
                )
            }
        }

        CustomDropDown(
            expanded = optionsMenuOpen,
            onDismiss = {
                optionsMenuOpen = false
            },
            offset = DpOffset(x = 52.dp, y = 0.dp),
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(option.text)
                    },
                    onClick = {
                        optionsMenuOpen = false
                        onSelectOption?.invoke(option.id)
                    },
                )
            }
        }
    }
}
