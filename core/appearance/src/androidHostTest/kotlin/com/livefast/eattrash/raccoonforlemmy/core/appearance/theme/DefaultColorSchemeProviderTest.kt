package com.livefast.eattrash.raccoonforlemmy.core.appearance.theme

import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.Color
import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.UiTheme
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DefaultColorSchemeProviderTest {
    private fun createSut(): DefaultColorSchemeProvider =
        DefaultColorSchemeProvider(RuntimeEnvironment.getApplication())

    @Test
    fun `given Android API 36 when supportsDynamicColors then returns true`() {
        val sut = createSut()

        assertTrue(sut.supportsDynamicColors)
    }

    @Test
    fun `given dynamic false when getColorScheme then delegates to static or custom scheme`() {
        val sut = createSut()
        val seed = Color(0xFF540D6E)

        assertEquals(
            LightColors,
            sut.getColorScheme(
                theme = UiTheme.Light,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = true,
            ),
        )
        assertEquals(
            DarkColors,
            sut.getColorScheme(
                theme = UiTheme.Dark,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertEquals(
            BlackColors,
            sut.getColorScheme(
                theme = UiTheme.Black,
                dynamic = false,
                customSeed = null,
                isSystemInDarkTheme = false,
            ),
        )
        assertColorSchemeEquals(
            getStaticOrCustomColorScheme(
                theme = UiTheme.Dark,
                customSeed = seed,
                isSystemInDarkTheme = false,
            ),
            sut.getColorScheme(
                theme = UiTheme.Dark,
                dynamic = false,
                customSeed = seed,
                isSystemInDarkTheme = false,
            ),
        )
    }

    @Test
    fun `given dynamic true when getColorScheme then returns Android dynamic color scheme`() {
        val context = RuntimeEnvironment.getApplication()
        val sut = DefaultColorSchemeProvider(context)

        assertColorSchemeEquals(
            dynamicLightColorScheme(context),
            sut.getColorScheme(
                theme = UiTheme.Light,
                dynamic = true,
                isSystemInDarkTheme = true,
            ),
        )
        assertColorSchemeEquals(
            dynamicLightColorScheme(context),
            sut.getColorScheme(
                theme = UiTheme.Default,
                dynamic = true,
                isSystemInDarkTheme = false,
            ),
        )
        assertColorSchemeEquals(
            dynamicDarkColorScheme(context),
            sut.getColorScheme(
                theme = UiTheme.Dark,
                dynamic = true,
                isSystemInDarkTheme = false,
            ),
        )
        assertColorSchemeEquals(
            dynamicDarkColorScheme(context),
            sut.getColorScheme(
                theme = UiTheme.Default,
                dynamic = true,
                isSystemInDarkTheme = true,
            ),
        )
        assertColorSchemeEquals(
            dynamicDarkColorScheme(context).blackify(),
            sut.getColorScheme(
                theme = UiTheme.Black,
                dynamic = true,
                isSystemInDarkTheme = false,
            ),
        )
    }
}
