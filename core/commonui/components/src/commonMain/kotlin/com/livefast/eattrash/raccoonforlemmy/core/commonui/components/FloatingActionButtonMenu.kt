package com.livefast.eattrash.raccoonforlemmy.core.commonui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.CornerSize
import com.livefast.eattrash.raccoonforlemmy.core.appearance.theme.Spacing
import com.livefast.eattrash.raccoonforlemmy.core.utils.compose.onClick
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.action_open_action_menu
import com.livefast.eattrash.raccoonforlemmy.core.resources.add
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

data class FloatingActionButtonMenuItem(val icon: ImageVector, val text: String, val onSelected: (() -> Unit)? = null)

private const val ANIMATION_DURATION = 50

private val FAB_SIZE = 56.dp
private val FAB_SHADOW_ELEVATION = 6.dp
private const val FAB_EXPANDED_ROTATION = 45f

/**
 * Floating action button that expands into a menu of [items].
 *
 * If [primaryItem] is given, tapping the button runs it directly and the button shows its icon, while a long press
 * opens the menu. Otherwise, tapping the button opens the menu.
 */
@Composable
fun FloatingActionButtonMenu(
    modifier: Modifier = Modifier,
    items: List<FloatingActionButtonMenuItem> = emptyList(),
    primaryItem: FloatingActionButtonMenuItem? = null,
) {
    val uiDeps = LocalUiDeps.current
    val themeRepository = uiDeps.themeRepository
    val schemeProvider = uiDeps.colorSchemeProvider
    val seedColor by themeRepository.customSeedColor.collectAsStateWithLifecycle()
    val theme by themeRepository.uiTheme.collectAsStateWithLifecycle()
    val dynamicColors by themeRepository.dynamicColors.collectAsStateWithLifecycle()
    var fabExpanded by remember { mutableStateOf(false) }
    val fabRotation by animateFloatAsState(if (fabExpanded) FAB_EXPANDED_ROTATION else 0f)
    val enterTransition =
        remember {
            fadeIn(
                initialAlpha = 0.3f,
                animationSpec = tween(ANIMATION_DURATION, easing = FastOutSlowInEasing),
            )
        }
    val exitTransition =
        remember {
            fadeOut(
                animationSpec = tween(ANIMATION_DURATION, easing = FastOutSlowInEasing),
            )
        }
    val numberOfItems by animateIntAsState(
        targetValue = if (fabExpanded) items.size else 0,
        animationSpec =
        tween(
            durationMillis = ANIMATION_DURATION * items.size,
            easing = LinearEasing,
        ),
    )
    val indices: List<Int> =
        if (numberOfItems == 0) {
            emptyList()
        } else {
            buildList {
                for (i in 0 until numberOfItems) {
                    add(items.size - i - 1)
                }
            }
        }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            horizontalAlignment = Alignment.End,
        ) {
            Spacer(modifier = Modifier.height(Spacing.m))
            items.forEachIndexed { idx, item ->
                AnimatedVisibility(
                    visible = idx in indices,
                    enter = enterTransition,
                    exit = exitTransition,
                ) {
                    val onClickAction: () -> Unit = {
                        fabExpanded = false
                        item.onSelected?.invoke()
                    }
                    Row(
                        modifier =
                        Modifier.padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.xxs),
                    ) {
                        Text(
                            modifier =
                            Modifier
                                .padding(horizontal = Spacing.xs)
                                .clip(RoundedCornerShape(CornerSize.s))
                                .onClick(onClick = onClickAction)
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(CornerSize.s),
                                ).padding(
                                    vertical = Spacing.s,
                                    horizontal = Spacing.m,
                                ),
                            text = item.text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Icon(
                            modifier =
                            Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .onClick(onClick = onClickAction)
                                .background(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                ).padding(10.dp),
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.xxs))
        }

        val fabContainerColor =
            when (theme) {
                UiTheme.Black ->
                    schemeProvider
                        .getColorScheme(
                            theme = UiTheme.Dark,
                            dynamic = dynamicColors,
                            customSeed = seedColor,
                        ).primaryContainer

                else -> MaterialTheme.colorScheme.primaryContainer
            }
        if (primaryItem == null) {
            FloatingActionButton(
                containerColor = fabContainerColor,
                shape = CircleShape,
                onClick = {
                    fabExpanded = !fabExpanded
                },
                content = {
                    Icon(
                        modifier = Modifier.rotate(fabRotation),
                        imageVector = vectorResource(CoreRes.drawable.add),
                        contentDescription = stringResource(CoreRes.string.action_open_action_menu),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                },
            )
        } else {
            PrimaryActionButton(
                item = primaryItem,
                containerColor = fabContainerColor,
                menuExpanded = fabExpanded,
                rotation = fabRotation,
                onClick = {
                    if (fabExpanded) {
                        fabExpanded = false
                    } else {
                        primaryItem.onSelected?.invoke()
                    }
                },
                onLongClick = {
                    fabExpanded = !fabExpanded
                },
            )
        }
    }
}

/**
 * Button running [item] on tap and toggling the menu on long press. While the menu is expanded it shows the same
 * close icon as the regular menu button.
 */
@Composable
private fun PrimaryActionButton(
    item: FloatingActionButtonMenuItem,
    containerColor: Color,
    menuExpanded: Boolean,
    rotation: Float,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val icon = if (menuExpanded) vectorResource(CoreRes.drawable.add) else item.icon
    val iconRotation = if (menuExpanded) rotation else 0f
    val openMenuLabel = stringResource(CoreRes.string.action_open_action_menu)

    Surface(
        modifier = Modifier.size(FAB_SIZE),
        shape = CircleShape,
        color = containerColor,
        shadowElevation = FAB_SHADOW_ELEVATION,
    ) {
        Box(
            modifier =
            Modifier.combinedClickable(
                onClickLabel = item.text,
                onLongClickLabel = openMenuLabel,
                onClick = onClick,
                onLongClick = onLongClick,
            ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                modifier = Modifier.rotate(iconRotation),
                imageVector = icon,
                contentDescription = item.text,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
