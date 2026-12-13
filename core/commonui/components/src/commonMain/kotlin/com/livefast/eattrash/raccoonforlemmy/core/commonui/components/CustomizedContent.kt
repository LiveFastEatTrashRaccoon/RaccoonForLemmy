package com.livefast.eattrash.raccoonforlemmy.core.commonui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.livefast.eattrash.raccoonforlemmy.core.di.utils.LocalUiDeps
import com.livefast.eattrash.raccoonforlemmy.core.appearance.repository.ContentFontClass

@Composable
fun CustomizedContent(contentClass: ContentFontClass, content: @Composable () -> Unit) {
    val themeRepository = LocalUiDeps.current.themeRepository
    val fontScale by themeRepository.contentFontScale.collectAsStateWithLifecycle()
    val uiFontScale by themeRepository.uiFontScale.collectAsStateWithLifecycle()
    val scaleFactor =
        when (contentClass) {
            ContentFontClass.Title -> fontScale.title
            ContentFontClass.Body -> fontScale.body
            ContentFontClass.Comment -> fontScale.comment
            ContentFontClass.AncillaryText -> fontScale.ancillary
        } * uiFontScale

    CompositionLocalProvider(
        LocalDensity provides
            Density(
                density = LocalDensity.current.density,
                fontScale = scaleFactor,
            ),
    ) {
        content()
    }
}
