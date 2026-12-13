package com.livefast.eattrash.raccoonforlemmy

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.di.RootGraph

@Composable
fun MainView(rootGraph: RootGraph, onLoadingFinished: () -> Unit = {}) = App(
    rootGraph = rootGraph,
    onLoadingFinished = onLoadingFinished,
)
