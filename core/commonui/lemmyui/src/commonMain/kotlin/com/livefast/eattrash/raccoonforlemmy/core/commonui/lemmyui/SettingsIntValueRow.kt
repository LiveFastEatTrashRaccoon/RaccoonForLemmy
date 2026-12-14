package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.ANCILLARY_TEXT_ALPHA
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.commonui.components.FeedbackButton
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_decrement
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_increment
import com.livefast.eattrash.raccoonforlemmy.core.resources.add_circle
import com.livefast.eattrash.raccoonforlemmy.core.resources.do_not_disturb_on
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@Composable
fun SettingsIntValueRow(
    title: String,
    value: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    val fullColor = MaterialTheme.colorScheme.onBackground
    val ancillaryColor = MaterialTheme.colorScheme.onBackground.copy(alpha = ANCILLARY_TEXT_ALPHA)
    Row(
        modifier = modifier.padding(horizontal = Spacing.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier =
            Modifier
                .weight(1f)
                .padding(vertical = Spacing.s),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = fullColor,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = ancillaryColor,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeedbackButton(
                imageVector = vectorResource(CoreRes.drawable.do_not_disturb_on),
                tintColor = MaterialTheme.colorScheme.secondary,
                contentDescription = stringResource(CoreRes.string.action_decrement),
                onClick = onDecrement,
            )
            Text(
                modifier =
                Modifier
                    .sizeIn(minWidth = 40.dp)
                    .padding(horizontal = Spacing.s),
                textAlign = TextAlign.Center,
                text = value.toString(),
                style = MaterialTheme.typography.bodyMedium,
                color = fullColor,
            )
            FeedbackButton(
                imageVector = vectorResource(CoreRes.drawable.add_circle),
                tintColor = MaterialTheme.colorScheme.secondary,
                contentDescription = stringResource(CoreRes.string.action_increment),
                onClick = onIncrement,
            )
        }
    }
}
