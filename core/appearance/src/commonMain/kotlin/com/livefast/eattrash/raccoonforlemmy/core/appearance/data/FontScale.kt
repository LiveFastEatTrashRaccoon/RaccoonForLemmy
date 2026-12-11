package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_large
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_larger
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_largest
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_normal
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_small
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_smaller
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_smallest
import org.jetbrains.compose.resources.stringResource

sealed interface FontScale {
    data object Largest : FontScale

    data object Larger : FontScale

    data object Large : FontScale

    data object Normal : FontScale

    data object Small : FontScale

    data object Smaller : FontScale

    data object Smallest : FontScale
}

val FontScale.scaleFactor: Float
    get() =
        when (this) {
            FontScale.Largest -> ReferenceValues.LARGEST
            FontScale.Larger -> ReferenceValues.LARGER
            FontScale.Large -> ReferenceValues.LARGE
            FontScale.Normal -> ReferenceValues.NORMAL
            FontScale.Small -> ReferenceValues.SMALL
            FontScale.Smaller -> ReferenceValues.SMALLER
            FontScale.Smallest -> ReferenceValues.SMALLEST
        }

@Composable
fun FontScale.toReadableName(): String =
    when (this) {
        FontScale.Largest -> stringResource(CoreRes.string.settings_content_font_largest)
        FontScale.Larger -> stringResource(CoreRes.string.settings_content_font_larger)
        FontScale.Large -> stringResource(CoreRes.string.settings_content_font_large)
        FontScale.Normal -> stringResource(CoreRes.string.settings_content_font_normal)
        FontScale.Small -> stringResource(CoreRes.string.settings_content_font_small)
        FontScale.Smaller -> stringResource(CoreRes.string.settings_content_font_smaller)
        FontScale.Smallest -> stringResource(CoreRes.string.settings_content_font_smallest)
    }

fun Float.toFontScale(): FontScale =
    when (this) {
        ReferenceValues.LARGEST -> FontScale.Largest
        ReferenceValues.LARGER -> FontScale.Larger
        ReferenceValues.LARGE -> FontScale.Large
        ReferenceValues.SMALL -> FontScale.Small
        ReferenceValues.SMALLER -> FontScale.Smaller
        ReferenceValues.SMALLEST -> FontScale.Smallest
        else -> FontScale.Normal
    }

private object ReferenceValues {
    const val LARGEST = 1.5f
    const val LARGER = 1.38f
    const val LARGE = 1.27f
    const val NORMAL = 1.15f
    const val SMALL = 1.03f
    const val SMALLER = 0.91f
    const val SMALLEST = 0.8f
}
