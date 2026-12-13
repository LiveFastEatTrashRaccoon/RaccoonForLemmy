package com.livefast.eattrash.raccoonforlemmy.android

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.livefast.eattrash.raccoonforlemmy.MainView
import com.livefast.eattrash.raccoonforlemmy.core.navigation.ComposeEvent
import com.livefast.eattrash.raccoonforlemmy.core.navigation.TabNavigationSection
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MainActivity : ComponentActivity() {
    private val rootGraph: AndroidRootGraph
        get() = (application as MainApplication).rootGraph

    override fun onCreate(savedInstanceState: Bundle?) {
        var loadingFinished = false
        installSplashScreen().setKeepOnScreenCondition {
            !loadingFinished
        }
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // manage exit confirmation
        val navigationCoordinator = rootGraph.uiDeps.navigationCoordinator
        val backPressedCallback =
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (navigationCoordinator.sideMenuOpened.value) {
                        navigationCoordinator.closeSideMenu()
                        return
                    }
                    if (navigationCoordinator.canPop.value) {
                        navigationCoordinator.pop()
                        return
                    }
                    // if in home, ask for confirmation
                    if (navigationCoordinator.currentSection.value == TabNavigationSection.Home) {
                        // asks for confirmation
                        if (!navigationCoordinator.exitMessageVisible.value) {
                            navigationCoordinator.setExitMessageVisible(true)
                        }
                        return
                    }

                    // goes back to home
                    with(navigationCoordinator) {
                        setBottomNavigationSection(TabNavigationSection.Home)
                    }
                }
            }
        // when back is detected and the confirmation callback is not active, terminate the activity
        val finishBackPressedCallback =
            object : OnBackPressedCallback(false) {
                override fun handleOnBackPressed() {
                    navigationCoordinator.setExitMessageVisible(false)
                    finish()
                }
            }
        navigationCoordinator.exitMessageVisible
            .onEach { exitMessageVisible ->
                backPressedCallback.isEnabled = !exitMessageVisible
                finishBackPressedCallback.isEnabled = exitMessageVisible
            }.launchIn(lifecycleScope)
        onBackPressedDispatcher.addCallback(backPressedCallback)
        onBackPressedDispatcher.addCallback(finishBackPressedCallback)

        setContent {
            MainView(
                rootGraph = rootGraph,
                onLoadingFinished = {
                    loadingFinished = true
                },
            )
        }

        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) = intent?.apply {
        when (action) {
            Intent.ACTION_SEND ->
                intent.getStringExtra(Intent.EXTRA_TEXT)?.let { content ->
                    handleCreatePost(content)
                }

            else ->
                data?.also {
                    val url = it.toString()
                    handleDeeplink(url)
                }
        }
    }

    private fun handleDeeplink(url: String) {
        val navigationCoordinator = rootGraph.uiDeps.navigationCoordinator
        navigationCoordinator.submitDeeplink(url)
    }

    private fun handleCreatePost(content: String) {
        val looksLikeAnUrl = Patterns.WEB_URL.matcher(content).matches()
        val event =
            if (looksLikeAnUrl) {
                ComposeEvent.WithUrl(content)
            } else {
                ComposeEvent.WithText(content)
            }
        val navigationCoordinator = rootGraph.uiDeps.navigationCoordinator
        navigationCoordinator.submitComposeEvent(event)
    }
}
