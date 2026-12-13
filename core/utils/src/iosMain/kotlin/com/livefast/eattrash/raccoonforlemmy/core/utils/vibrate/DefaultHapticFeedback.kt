package com.livefast.eattrash.raccoonforlemmy.core.utils.vibrate

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import platform.UIKit.UIImpactFeedbackGenerator
import platform.UIKit.UIImpactFeedbackStyle

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultHapticFeedback : HapticFeedback {
    override fun vibrate(effect: HapticEffect) {
        val nativeEffect =
            when (effect) {
                HapticEffect.Tick -> UIImpactFeedbackStyle.UIImpactFeedbackStyleLight
                HapticEffect.Click -> UIImpactFeedbackStyle.UIImpactFeedbackStyleMedium
            }
        UIImpactFeedbackGenerator(style = nativeEffect).apply {
            prepare()
            impactOccurred()
        }
    }
}
