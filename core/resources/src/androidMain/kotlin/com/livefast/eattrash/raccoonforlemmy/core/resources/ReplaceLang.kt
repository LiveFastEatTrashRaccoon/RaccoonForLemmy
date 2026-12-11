package com.livefast.eattrash.raccoonforlemmy.core.resources

import android.os.Build
import java.util.Locale

internal actual fun replaceLang(lang: String) {
    val tokens = lang.split("_")
    val country = tokens.getOrNull(1).orEmpty()
    val langCode = tokens.firstOrNull() ?: Locales.EN
    val locale =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA) {
            Locale.of(langCode, country)
        } else {
            @Suppress("DEPRECATION")
            Locale(langCode, country)
        }
    Locale.setDefault(locale)
}
