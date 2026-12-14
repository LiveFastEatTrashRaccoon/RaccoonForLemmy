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
private val BaseTypography =
    Typography(
        // h1
        displayLarge =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 57.sp,
                letterSpacing = (-0.25).sp,
                lineHeight = 64.sp,
            ),
        // h2
        displayMedium =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 45.sp,
                letterSpacing = 0.sp,
                lineHeight = 52.sp,
            ),
        // h3
        displaySmall =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 36.sp,
                letterSpacing = 0.sp,
                lineHeight = 44.sp,
            ),
        headlineLarge =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 32.sp,
                letterSpacing = 0.sp,
                lineHeight = 40.sp,
            ),
        // h4
        headlineMedium =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 28.sp,
                letterSpacing = 0.sp,
                lineHeight = 36.sp,
            ),
        // h5
        headlineSmall =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 24.sp,
                letterSpacing = 0.sp,
                lineHeight = 23.sp,
            ),
        // h6
        titleLarge =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 22.sp,
                letterSpacing = 0.sp,
                lineHeight = 28.sp,
            ),
        // subtitle1
        titleMedium =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                letterSpacing = (0.15).sp,
                lineHeight = 24.sp,
            ),
        // subtitle2
        titleSmall =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = (0.1).sp,
                lineHeight = 20.sp,
            ),
        // body1
        bodyLarge =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                letterSpacing = (0.5).sp,
                lineHeight = 24.sp,
            ),
        // body2
        bodyMedium =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                letterSpacing = (0.25).sp,
                lineHeight = 20.sp,
            ),
        // caption
        bodySmall =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                letterSpacing = (0.4).sp,
                lineHeight = 16.sp,
            ),
        // button
        labelLarge =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = (0.1).sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = (0.5).sp,
                lineHeight = 16.sp,
            ),
        // overline
        labelSmall =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                letterSpacing = (0.5).sp,
                lineHeight = 16.sp,
            ),
    )

@Composable
fun UiFontFamily.toTypography(): Typography = BaseTypography.withFontFamily(toComposeFontFamily())

@Composable
internal fun UiFontFamily.toComposeFontFamily(): FontFamily =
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

        UiFontFamily.Default -> FontFamily.Default
    }

private fun Typography.withFontFamily(fontFamily: FontFamily): Typography =
    Typography(
        displayLarge = displayLarge.copy(fontFamily = fontFamily),
        displayMedium = displayMedium.copy(fontFamily = fontFamily),
        displaySmall = displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = titleLarge.copy(fontFamily = fontFamily),
        titleMedium = titleMedium.copy(fontFamily = fontFamily),
        titleSmall = titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = bodySmall.copy(fontFamily = fontFamily),
        labelLarge = labelLarge.copy(fontFamily = fontFamily),
        labelMedium = labelMedium.copy(fontFamily = fontFamily),
        labelSmall = labelSmall.copy(fontFamily = fontFamily),
    )
