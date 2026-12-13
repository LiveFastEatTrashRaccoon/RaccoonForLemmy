package com.livefast.eattrash.raccoonforlemmy.core.resources

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

class DefaultL10nManagerTest {
    private val sut = DefaultL10nManager()

    @Test
    fun `when initial then result is as expected`() {
        val res = sut.lang.value

        assertEquals(Locales.EN, res)
    }

    @Test
    fun `when change language then result is as expected`() {
        sut.changeLanguage(Locales.IT)

        val res = sut.lang.value
        val defaultLocale = Locale.getDefault()

        assertEquals(Locales.IT, res)
        assertEquals(Locales.IT, defaultLocale.language)
    }
}
