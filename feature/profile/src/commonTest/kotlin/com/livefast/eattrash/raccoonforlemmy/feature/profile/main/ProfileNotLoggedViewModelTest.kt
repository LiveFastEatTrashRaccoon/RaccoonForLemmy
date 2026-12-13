package com.livefast.eattrash.raccoonforlemmy.feature.profile.main

import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.feature.profile.notlogged.ProfileNotLoggedMviModel
import com.livefast.eattrash.raccoonforlemmy.feature.profile.notlogged.ProfileNotLoggedViewModel
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileNotLoggedViewModelTest {
    private val identityRepository = mock<IdentityRepository>(MockMode.autoUnit)

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    private fun createSut(isLogged: Boolean, authToken: String): ProfileNotLoggedViewModel {
        every { identityRepository.isLogged } returns MutableStateFlow(isLogged)
        every { identityRepository.authToken } returns MutableStateFlow(authToken)
        return ProfileNotLoggedViewModel(
            identityRepository = identityRepository,
        )
    }

    @Test
    fun `given not logged when initialized then state is as expected`() = runTest {
        val sut = createSut(isLogged = false, authToken = "")

        assertFalse(sut.uiState.value.authError)
    }

    @Test
    fun `given token expired when initialized then state is as expected`() = runTest {
        val sut = createSut(isLogged = false, authToken = "fake-auth-token")

        assertTrue(sut.uiState.value.authError)
    }

    @Test
    fun `when retry then interactions are as expected`() = runTest {
        val sut = createSut(isLogged = true, authToken = "fake-auth-token")

        assertFalse(sut.uiState.value.authError)

        sut.reduce(ProfileNotLoggedMviModel.Intent.Retry)

        verifySuspend {
            identityRepository.refreshLoggedState()
        }
    }
}
