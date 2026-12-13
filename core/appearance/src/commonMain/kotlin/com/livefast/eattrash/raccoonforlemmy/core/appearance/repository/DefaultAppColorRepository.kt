package com.livefast.eattrash.raccoonforlemmy.core.appearance.repository

import com.livefast.eattrash.raccoonforlemmy.core.appearance.data.AppColor
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlin.random.Random

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAppColorRepository : AppColorRepository {
    override fun getColors(): List<AppColor> =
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

    override fun getRandomColor(): AppColor {
        val index = Random.nextInt(10)
        return getColors()[index]
    }
}
