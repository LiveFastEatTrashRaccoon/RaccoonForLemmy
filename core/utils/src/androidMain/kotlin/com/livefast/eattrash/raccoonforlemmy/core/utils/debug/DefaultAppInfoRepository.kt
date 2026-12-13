package com.livefast.eattrash.raccoonforlemmy.core.utils.debug

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Build
import com.livefast.eattrash.raccoonforlemmy.core.utils.safeCall
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAppInfoRepository(
    private val context: Context,
) : AppInfoRepository {
    override fun geInfo(): AppInfo =
        safeCall {
            with(context) {
                val packageInfo = packageManager.getPackageInfo(packageName, 0)
                AppInfo(
                    versionCode =
                        buildString {
                            append(packageInfo.versionName)
                            append(" (")
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                append(packageInfo.longVersionCode)
                            } else {
                                append(packageInfo.versionCode)
                            }
                            append(")")
                        },
                    isDebug = applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0,
                )
            }
        } ?: AppInfo("", false)
}
