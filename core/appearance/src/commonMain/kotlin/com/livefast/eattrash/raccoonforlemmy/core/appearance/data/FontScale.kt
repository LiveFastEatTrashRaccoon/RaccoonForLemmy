package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_larger
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_largest
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_normal
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_smaller
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_content_font_smallest
import org.jetbrains.compose.resources.stringResource

sealed interface FontScale {
    data object Largest : FontScale

    data object Larger : FontScale

    data object Normal : FontScale

    data object Smaller : FontScale

    data object Smallest : FontScale
}

val FontScale.scaleFactor: Float
    get() =
        when (this) {
            FontScale.Largest -> ReferenceValues.LARGEST
            FontScale.Larger -> ReferenceValues.LARGER
            FontScale.Normal -> ReferenceValues.NORMAL
            FontScale.Smaller -> ReferenceValues.SMALLER
            FontScale.Smallest -> ReferenceValues.SMALLEST
        }

@Composable
fun FontScale.toReadableName(): String =
    when (this) {
        FontScale.Largest -> stringResource(CoreRes.string.settings_content_font_largest)
        FontScale.Larger -> stringResource(CoreRes.string.settings_content_font_larger)
        FontScale.Normal -> stringResource(CoreRes.string.settings_content_font_normal)
        FontScale.Smaller -> stringResource(CoreRes.string.settings_content_font_smaller)
        FontScale.Smallest -> stringResource(CoreRes.string.settings_content_font_smallest)
    }

fun Float.toFontScale(): FontScale =
    when {
        isNaN() || this <= 0f -> FontScale.Normal
        this >= Thresholds.LARGEST -> FontScale.Largest
        this >= Thresholds.LARGER -> FontScale.Larger
        this >= Thresholds.NORMAL -> FontScale.Normal
        this >= Thresholds.SMALLER -> FontScale.Smaller
        else -> FontScale.Smallest
    }

private object ReferenceValues {
    const val LARGEST = 1.25f
    const val LARGER = 1.2f
    const val NORMAL = 1.15f
    const val SMALLER = 1.1f
    const val SMALLEST = 1f
}

private object Thresholds {
    const val LARGEST = 1.225f
    const val LARGER = 1.175f
    const val NORMAL = 1.125f
    const val SMALLER = 1.025f
}
