package com.livefast.eattrash.raccoonforlemmy.core.appearance.data

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

class AppColorTest {
    @Test
    fun `given AppColor when toColor then returns expected color`() {
        assertEquals(Color(0xFF001F7D), AppColor.Blue.toColor())
        assertEquals(Color(0xFF36B3B3), AppColor.LightBlue.toColor())
        assertEquals(Color(0xFF884DFF), AppColor.Purple.toColor())
        assertEquals(Color(0xFF00B300), AppColor.Green.toColor())
        assertEquals(Color(0xFFFF0000), AppColor.Red.toColor())
        assertEquals(Color(0xFFFF66600), AppColor.Orange.toColor())
        assertEquals(Color(0x94786818), AppColor.Yellow.toColor())
        assertEquals(Color(0xFFFC0FC0), AppColor.Pink.toColor())
        assertEquals(Color(0xFF303B47), AppColor.Gray.toColor())
        assertEquals(Color(0xFFD7D7D7), AppColor.White.toColor())
    }
}
