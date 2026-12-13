package com.livefast.eattrash.raccoonforlemmy.core.resources

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.LayoutDirection
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private val LANGUAGE_NAMES: Map<String, StringResource> =
    mapOf(
        Locales.DE to CoreRes.string.language_de,
        Locales.EN to CoreRes.string.language_en,
        Locales.ES to CoreRes.string.language_es,
        Locales.FI to CoreRes.string.language_fi,
        Locales.FR to CoreRes.string.language_fr,
        Locales.GA to CoreRes.string.language_ga,
        Locales.IT to CoreRes.string.language_it,
        Locales.LV to CoreRes.string.language_lv,
        Locales.PL to CoreRes.string.language_pl,
        Locales.PT to CoreRes.string.language_pt,
        Locales.PT_BR to CoreRes.string.language_pt_br,
        Locales.TA to CoreRes.string.language_ta,
        Locales.UK to CoreRes.string.language_uk,
        Locales.ZH_CN to CoreRes.string.language_zh_cn,
        Locales.ZH_HK to CoreRes.string.language_zh_hk,
        Locales.ZH_TW to CoreRes.string.language_zh_tw,
    )

private val LANGUAGE_FLAGS: Map<String, String> =
    mapOf(
        Locales.DE to "🇩🇪",
        Locales.EN to "🇬🇧",
        Locales.ES to "🇪🇸",
        Locales.FI to "🇫🇮",
        Locales.FR to "🇫🇷",
        Locales.GA to "🇮🇪",
        Locales.IT to "🇮🇹",
        Locales.LV to "🇱🇻",
        Locales.PL to "🇵🇱",
        Locales.PT to "🇵🇹",
        Locales.PT_BR to "🇧🇷",
        Locales.TA to "🇮🇳",
        Locales.UK to "🇺🇦",
        Locales.ZH_CN to "🇨🇳",
        Locales.ZH_HK to "🇭🇰",
        Locales.ZH_TW to "🇹🇼",
    )

@Composable
fun String.toLanguageName(): String {
    val resource = LANGUAGE_NAMES[this]
    return if (resource != null) {
        stringResource(resource)
    } else {
        ""
    }
}

fun String.toLanguageFlag(): String = LANGUAGE_FLAGS[this].orEmpty()

fun String.toLanguageDirection(): LayoutDirection = when (this) {
    "ar" -> LayoutDirection.Rtl
    else -> LayoutDirection.Ltr
}
