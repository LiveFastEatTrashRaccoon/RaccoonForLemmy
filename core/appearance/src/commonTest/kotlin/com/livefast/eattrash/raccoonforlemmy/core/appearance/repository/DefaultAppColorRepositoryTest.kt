package com.livefast.eattrash.raccoonforlemmy.core.appearance.repository

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.AppColor
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DefaultAppColorRepositoryTest {
    private val sut = DefaultAppColorRepository()

    @Test
    fun `when get colors then result is as expected`() {
        val res = sut.getColors()

        assertEquals(
            listOf(
                AppColor.Blue,
                AppColor.LightBlue,
                AppColor.Purple,
                AppColor.Green,
                AppColor.Red,
                AppColor.Orange,
                AppColor.Yellow,
                AppColor.Pink,
                AppColor.Gray,
                AppColor.White,
            ),
            res,
        )
    }

    @Test
    fun `when get random color then result is as expected`() {
        val res = sut.getRandomColor()

        assertTrue {
            res in
                listOf(
                    AppColor.Blue,
                    AppColor.LightBlue,
                    AppColor.Purple,
                    AppColor.Green,
                    AppColor.Red,
                    AppColor.Orange,
                    AppColor.Yellow,
                    AppColor.Pink,
                    AppColor.Gray,
                    AppColor.White,
                )
        }
    }
}
