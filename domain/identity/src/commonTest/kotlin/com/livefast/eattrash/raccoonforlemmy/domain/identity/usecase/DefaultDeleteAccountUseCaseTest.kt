package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import dev.mokkery.MockMode
import dev.mokkery.mock
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DefaultDeleteAccountUseCaseTest {
    private val accountRepository = mock<AccountRepository>(MockMode.autoUnit)
    private val sut =
        DefaultDeleteAccountUseCase(
            accountRepository = accountRepository,
        )

    @Test
    fun `when execute then interactions are as expected`() = runTest {
        val account = AccountModel(id = 1, username = "test", jwt = "fake-token", instance = "test")
        sut(account)

        verifySuspend { accountRepository.delete(1) }
    }
}
