package com.livefast.eattrash.raccoonforlemmy.core.resources.di

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.livefast.eattrash.raccoonforlemmy.core.di.RootDI
import com.livefast.eattrash.raccoonforlemmy.core.resources.L10nManager
import org.kodein.di.instance

fun getL10nManager(): L10nManager {
    val res by RootDI.di.instance<L10nManager>()
    return res
}

@Composable
fun rememberL10nManager(): L10nManager = remember { getL10nManager() }
