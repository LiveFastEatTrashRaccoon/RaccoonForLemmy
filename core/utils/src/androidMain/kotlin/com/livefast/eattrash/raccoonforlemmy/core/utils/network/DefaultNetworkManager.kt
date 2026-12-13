package com.livefast.eattrash.raccoonforlemmy.core.utils.network

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultNetworkManager(
    private val context: Context,
) : NetworkManager {
    @SuppressLint("MissingPermission")
    override suspend fun isNetworkAvailable(): Boolean =
        with(context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager) {
            // min SDK for project is 26 and methods used are 23+
            val netCapabilities = getNetworkCapabilities(activeNetwork)
            return netCapabilities != null &&
                netCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                netCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
}
