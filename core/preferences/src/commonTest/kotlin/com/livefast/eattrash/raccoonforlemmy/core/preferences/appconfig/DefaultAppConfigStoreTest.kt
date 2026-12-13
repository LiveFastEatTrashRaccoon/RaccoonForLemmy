package com.livefast.eattrash.raccoonforlemmy.core.preferences.appconfig

import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAppConfigStoreTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val localDataSource = mock<AppConfigDataSource>(MockMode.autoUnit)
    private val remoteDataSource = mock<AppConfigDataSource>(MockMode.autoUnit)
    private val sut =
        DefaultAppConfigStore(
            localDataSource = localDataSource,
            remoteDataSource = remoteDataSource,
            dispatcher = dispatcher,
        )

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when initialize then result and interactions are as expected`() = runTest {
        val initialConfig = AppConfig()
        val remoteConfig = AppConfig(alternateMarkdownRenderingSettingsItemEnabled = true)
        everySuspend {
            localDataSource.get()
        } returns initialConfig
        everySuspend {
            remoteDataSource.get()
        } returns remoteConfig

        sut.initialize()

        val res = sut.appConfig.value
        assertEquals(remoteConfig, res)

        verifySuspend(VerifyMode.exhaustiveOrder) {
            localDataSource.get()
            remoteDataSource.get()
            localDataSource.update(remoteConfig)
        }
    }
}
