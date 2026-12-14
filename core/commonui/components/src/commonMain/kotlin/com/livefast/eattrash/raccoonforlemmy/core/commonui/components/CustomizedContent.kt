package com.livefast.eattrash.raccoonforlemmy.core.commonui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.FontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.scaleFactor
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.toFontScale
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps

@Composable
fun CustomizedContent(contentClass: ContentFontClass, content: @Composable () -> Unit) {
    val themeRepository = LocalUiDeps.current.themeRepository
    val fontScale by themeRepository.contentFontScale.collectAsStateWithLifecycle()
    val rawScale =
        when (contentClass) {
            ContentFontClass.Title -> fontScale.title
            ContentFontClass.Body -> fontScale.body
            ContentFontClass.Comment -> fontScale.comment
            ContentFontClass.AncillaryText -> fontScale.ancillary
        }
    val relativeScale = rawScale.toFontScale().scaleFactor / FontScale.Normal.scaleFactor
    val currentDensity = LocalDensity.current
    val targetDensity =
        remember(currentDensity, relativeScale) {
            if (relativeScale == 1f) {
                currentDensity
            } else {
                Density(
                    density = currentDensity.density,
                    fontScale = currentDensity.fontScale * relativeScale,
                )
            }
        }

    CompositionLocalProvider(
        LocalDensity provides targetDensity,
        content = content,
    )
}
