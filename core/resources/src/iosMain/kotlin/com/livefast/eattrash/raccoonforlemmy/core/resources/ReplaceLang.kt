package com.livefast.eattrash.raccoonforlemmy.core.resources

import platform.Foundation.NSUserDefaults

internal actual fun replaceLang(lang: String) {
    NSUserDefaults.standardUserDefaults.setObject(arrayListOf(lang), "AppleLanguages")
}
