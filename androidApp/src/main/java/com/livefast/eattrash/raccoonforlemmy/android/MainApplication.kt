package com.livefast.eattrash.raccoonforlemmy.android

import android.app.Application
import dev.zacsweers.metro.createGraph
import dev.zacsweers.metrox.android.MetroAppComponentProviders
import dev.zacsweers.metrox.android.MetroApplication

class MainApplication :
    Application(),
    MetroApplication {
    lateinit var rootGraph: AndroidRootGraph
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        rootGraph = createGraph<AndroidRootGraph>()

        configureCrashReport()
    }

    override val appComponentProviders: MetroAppComponentProviders get() = rootGraph

    private fun configureCrashReport() {
        val crashReportWriter = rootGraph.crashReportWriter
        val crashReportConfig = rootGraph.crashReportConfiguration

        Thread.currentThread().apply {
            val original = uncaughtExceptionHandler
            setUncaughtExceptionHandler { t, exception ->
                if (crashReportConfig.isEnabled()) {
                    val stackTrace = exception.stackTraceToString()
                    crashReportWriter.write(stackTrace)
                }
                original?.uncaughtException(t, exception)
            }
        }
    }

    companion object {
        lateinit var instance: MainApplication
            private set
    }
}
