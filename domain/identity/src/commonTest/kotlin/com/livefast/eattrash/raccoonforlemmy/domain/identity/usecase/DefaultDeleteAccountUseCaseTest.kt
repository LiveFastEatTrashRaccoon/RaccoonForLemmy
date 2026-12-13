package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import dev.mokkery.MockMode
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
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
    fun `given logged account when execute then interactions are as expected`() = runTest {
        val account = AccountModel(id = 1, username = "test", jwt = "fake-token", instance = "test")
        sut(account)

        verifySuspend { accountRepository.delete(1) }
    }

    @Test
    fun `given anonymous account when execute then account is not deleted`() = runTest {
        val account = AccountModel(id = 1, username = "", jwt = "", instance = "")
        sut(account)

        verifySuspend(VerifyMode.not) { accountRepository.delete(any()) }
    }
}
