package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiFontFamily
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.atkinsonhyperlegible_bold
import com.livefast.eattrash.raccoonforlemmy.core.resources.atkinsonhyperlegible_italic
import com.livefast.eattrash.raccoonforlemmy.core.resources.atkinsonhyperlegible_regular
import com.livefast.eattrash.raccoonforlemmy.core.resources.notosans_bold
import com.livefast.eattrash.raccoonforlemmy.core.resources.notosans_italic
import com.livefast.eattrash.raccoonforlemmy.core.resources.notosans_medium
import com.livefast.eattrash.raccoonforlemmy.core.resources.notosans_regular
import com.livefast.eattrash.raccoonforlemmy.core.resources.poppins_bold
import com.livefast.eattrash.raccoonforlemmy.core.resources.poppins_italic
import com.livefast.eattrash.raccoonforlemmy.core.resources.poppins_medium
import com.livefast.eattrash.raccoonforlemmy.core.resources.poppins_regular
import org.jetbrains.compose.resources.Font

/*
 * Reference:
 * https://m3.material.io/styles/typography/type-scale-tokens#40fc37f8-3269-4aa3-9f28-c6113079ac5d
 */
@Composable
fun UiFontFamily.toTypography(): Typography {
    val fontFamily =
        when (this) {
            UiFontFamily.NotoSans ->
                FontFamily(
                    Font(CoreRes.font.notosans_regular, FontWeight.Normal, FontStyle.Normal),
                    Font(CoreRes.font.notosans_bold, FontWeight.Bold, FontStyle.Normal),
                    Font(CoreRes.font.notosans_medium, FontWeight.Medium, FontStyle.Normal),
                    Font(CoreRes.font.notosans_italic, FontWeight.Normal, FontStyle.Italic),
                )

            UiFontFamily.AtkinsonHyperlegible ->
                FontFamily(
                    Font(CoreRes.font.atkinsonhyperlegible_regular, FontWeight.Normal, FontStyle.Normal),
                    Font(CoreRes.font.atkinsonhyperlegible_bold, FontWeight.Bold, FontStyle.Normal),
                    Font(CoreRes.font.atkinsonhyperlegible_italic, FontWeight.Normal, FontStyle.Italic),
                )

            UiFontFamily.Poppins ->
                FontFamily(
                    Font(CoreRes.font.poppins_regular, FontWeight.Normal, FontStyle.Normal),
                    Font(CoreRes.font.poppins_bold, FontWeight.Bold, FontStyle.Normal),
                    Font(CoreRes.font.poppins_medium, FontWeight.Medium, FontStyle.Normal),
                    Font(CoreRes.font.poppins_italic, FontWeight.Normal, FontStyle.Italic),
                )

            else -> FontFamily.Default
        }
    return Typography(
        // h1
        displayLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 57.sp,
                letterSpacing = (-.25).sp,
                lineHeight = 64.sp,
            ),
        // h2
        displayMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 45.sp,
                letterSpacing = 0.sp,
                lineHeight = 52.sp,
            ),
        // h3
        displaySmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 36.sp,
                letterSpacing = 0.sp,
                lineHeight = 44.sp,
            ),
        headlineLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 32.sp,
                letterSpacing = 0.sp,
                lineHeight = 40.sp,
            ),
        // h4
        headlineMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 28.sp,
                letterSpacing = 0.sp,
                lineHeight = 36.sp,
            ),
        // h5
        headlineSmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                letterSpacing = 0.sp,
                lineHeight = 23.sp,
            ),
        // h6
        titleLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 22.sp,
                letterSpacing = 0.sp,
                lineHeight = 28.sp,
            ),
        // subtitle1
        titleMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                letterSpacing = (0.15).sp,
                lineHeight = 24.sp,
            ),
        // subtitle2
        titleSmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = (0.1).sp,
                lineHeight = 20.sp,
            ),
        // body1
        bodyLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                letterSpacing = (0.5).sp,
                lineHeight = 24.sp,
            ),
        // body2
        bodyMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                letterSpacing = (0.25).sp,
                lineHeight = 20.sp,
            ),
        // caption
        bodySmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                letterSpacing = (0.4).sp,
                lineHeight = 16.sp,
            ),
        // button
        labelLarge =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = (0.1).sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = (0.5).sp,
                lineHeight = 16.sp,
            ),
        // overline
        labelSmall =
            TextStyle(
                fontFamily = fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = (0.5).sp,
                lineHeight = 16.sp,
            ),
    )
}
