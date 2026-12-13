package com.livefast.eattrash.raccoonforlemmy.feature.profile.main

import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase.LogoutUseCase
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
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
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileMainViewModelTest {
    private val identityRepository = mock<IdentityRepository>(MockMode.autoUnit)
    private val logoutUseCase = mock<LogoutUseCase>(MockMode.autoUnit)
    private val user = UserModel(id = 1L)

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    private fun createSut(isLogged: Boolean): ProfileMainViewModel {
        every { identityRepository.isLogged } returns MutableStateFlow(isLogged)
        if (isLogged) {
            every { identityRepository.cachedUser } returns user
        }
        return ProfileMainViewModel(
            identityRepository = identityRepository,
            logout = logoutUseCase,
        )
    }

    @Test
    fun `given not logged when initialized then state is as expected`() = runTest {
        val sut = createSut(isLogged = false)

        assertEquals(false, sut.uiState.value.logged)
    }

    @Test
    fun `given logged when initialized then state is as expected`() = runTest {
        val sut = createSut(isLogged = true)

        assertEquals(true, sut.uiState.value.logged)
        assertEquals(user, sut.uiState.value.user)
    }

    @Test
    fun `when logout intent received then interactions are as expected`() = runTest {
        val sut = createSut(isLogged = true)

        sut.reduce(ProfileMainMviModel.Intent.Logout)

        verifySuspend {
            logoutUseCase()
        }
    }
}
