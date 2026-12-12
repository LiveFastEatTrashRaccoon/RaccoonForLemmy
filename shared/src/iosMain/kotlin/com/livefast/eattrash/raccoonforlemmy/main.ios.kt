package com.livefast.eattrash.raccoonforlemmy

import androidx.compose.ui.window.ComposeUIViewController
import dev.zacsweers.metro.createGraph

private val rootGraph by lazy { createGraph<IosRootGraph>() }

fun MainViewController() = ComposeUIViewController {
    App(rootGraph = rootGraph)
}
