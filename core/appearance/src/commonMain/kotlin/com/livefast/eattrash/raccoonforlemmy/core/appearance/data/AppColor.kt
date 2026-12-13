package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_aquamarine
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_banana
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_blue
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_gray
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_green
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_orange
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_pink
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_purple
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_red
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_color_white
import org.jetbrains.compose.resources.stringResource

sealed interface AppColor {
    data object Blue : AppColor

    data object LightBlue : AppColor

    data object Purple : AppColor

    data object Green : AppColor

    data object Red : AppColor

    data object Orange : AppColor

    data object Yellow : AppColor

    data object Pink : AppColor

    data object Gray : AppColor

    data object White : AppColor
}

fun AppColor.toColor(): Color =
    when (this) {
        AppColor.Blue -> Color(0xFF001F7D)
        AppColor.LightBlue -> Color(0xFF36B3B3)
        AppColor.Purple -> Color(0xFF884DFF)
        AppColor.Green -> Color(0xFF00B300)
        AppColor.Red -> Color(0xFFFF0000)
        AppColor.Orange -> Color(0xFFFF66600)
        AppColor.Yellow -> Color(0x94786818)
        AppColor.Pink -> Color(0xFFFC0FC0)
        AppColor.Gray -> Color(0xFF303B47)
        AppColor.White -> Color(0xFFD7D7D7)
    }

@Composable
fun AppColor.toReadableName(): String =
    when (this) {
        AppColor.Blue -> stringResource(CoreRes.string.settings_color_blue)
        AppColor.LightBlue -> stringResource(CoreRes.string.settings_color_aquamarine)
        AppColor.Purple -> stringResource(CoreRes.string.settings_color_purple)
        AppColor.Green -> stringResource(CoreRes.string.settings_color_green)
        AppColor.Red -> stringResource(CoreRes.string.settings_color_red)
        AppColor.Orange -> stringResource(CoreRes.string.settings_color_orange)
        AppColor.Yellow -> stringResource(CoreRes.string.settings_color_banana)
        AppColor.Gray -> stringResource(CoreRes.string.settings_color_gray)
        AppColor.Pink -> stringResource(CoreRes.string.settings_color_pink)
        AppColor.White -> stringResource(CoreRes.string.settings_color_white)
    }
