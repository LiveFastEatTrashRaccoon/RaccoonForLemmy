package com.livefast.eattrash.raccoonforlemmy.domain.identity.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultDeleteAccountUseCase(private val accountRepository: AccountRepository) : DeleteAccountUseCase {
    override suspend fun invoke(account: AccountModel) {
        if (account.isAnonymous) {
            return
        }
        account.id?.also { id ->
            accountRepository.delete(id)
        }
    }
}
