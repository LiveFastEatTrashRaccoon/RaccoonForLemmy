package com.livefast.eattrash.raccoonforlemmy.core.persistence.usecase

import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagType
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.AccountRepository
import com.livefast.eattrash.raccoonforlemmy.core.persistence.repository.UserTagRepository
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.matcher.matches
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifyNoMoreCalls
import dev.mokkery.verifySuspend
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class DefaultCreateSpecialTagsUseCaseTest {
    private val accountRepository = mock<AccountRepository>()
    private val userTagRepository = mock<UserTagRepository>(MockMode.autoUnit)
    private val sut =
        DefaultCreateSpecialTagsUseCase(
            accountRepository = accountRepository,
            userTagRepository = userTagRepository,
        )

    @Test
    fun `given not logged when invoke then interactions are as expected`() = runTest {
        everySuspend {
            accountRepository.getActive()
        } returns null

        sut()

        verifySuspend {
            accountRepository.getActive()
        }
        verifyNoMoreCalls(userTagRepository)
    }

    @Test
    fun `given tags already existing when invoke then interactions are as expected`() = runTest {
        val accountId = 1L
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                username = "user-name",
                jwt = "",
                instance = "",
                active = true,
            )
        everySuspend {
            userTagRepository.getAll(any())
        } returns
            listOf(
                UserTagModel(id = 2L, name = "admin", type = UserTagType.Admin),
                UserTagModel(id = 3L, name = "bot", type = UserTagType.Bot),
                UserTagModel(id = 4L, name = "me", type = UserTagType.Me),
                UserTagModel(id = 5L, name = "mod", type = UserTagType.Moderator),
                UserTagModel(id = 6L, name = "op", type = UserTagType.OriginalPoster),
            )

        sut()

        verifySuspend {
            accountRepository.getActive()
            userTagRepository.getAll(accountId)
        }
        verifySuspend(VerifyMode.not) {
            userTagRepository.create(any(), any())
        }
    }

    @Test
    fun `given admin tag missing when invoke then interactions are as expected`() = runTest {
        val accountId = 1L
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                username = "user-name",
                jwt = "",
                instance = "",
                active = true,
            )
        everySuspend {
            userTagRepository.getAll(any())
        } returns
            listOf(
                UserTagModel(id = 2L, name = "bot", type = UserTagType.Bot),
                UserTagModel(id = 3L, name = "me", type = UserTagType.Me),
                UserTagModel(id = 4L, name = "mod", type = UserTagType.Moderator),
                UserTagModel(id = 5L, name = "op", type = UserTagType.OriginalPoster),
            )

        sut()

        verifySuspend {
            accountRepository.getActive()
            userTagRepository.getAll(accountId)
            userTagRepository.create(
                matches { it.type == UserTagType.Admin },
                accountId,
            )
        }
    }

    @Test
    fun `given bot tag missing when invoke then interactions are as expected`() = runTest {
        val accountId = 1L
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                username = "user-name",
                jwt = "",
                instance = "",
                active = true,
            )
        everySuspend {
            userTagRepository.getAll(any())
        } returns
            listOf(
                UserTagModel(id = 2L, name = "admin", type = UserTagType.Admin),
                UserTagModel(id = 3L, name = "me", type = UserTagType.Me),
                UserTagModel(id = 4L, name = "mod", type = UserTagType.Moderator),
                UserTagModel(id = 5L, name = "op", type = UserTagType.OriginalPoster),
            )

        sut()

        verifySuspend {
            accountRepository.getActive()
            userTagRepository.getAll(accountId)
            userTagRepository.create(
                matches { it.type == UserTagType.Bot },
                accountId,
            )
        }
    }

    @Test
    fun `given me tag missing when invoke then interactions are as expected`() = runTest {
        val accountId = 1L
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                username = "user-name",
                jwt = "",
                instance = "",
                active = true,
            )
        everySuspend {
            userTagRepository.getAll(any())
        } returns
            listOf(
                UserTagModel(id = 2L, name = "admin", type = UserTagType.Admin),
                UserTagModel(id = 3L, name = "bot", type = UserTagType.Bot),
                UserTagModel(id = 5L, name = "mod", type = UserTagType.Moderator),
                UserTagModel(id = 6L, name = "op", type = UserTagType.OriginalPoster),
            )

        sut()

        verifySuspend {
            accountRepository.getActive()
            userTagRepository.getAll(accountId)
            userTagRepository.create(
                matches { it.type == UserTagType.Me },
                accountId,
            )
        }
    }

    @Test
    fun `given mod tag missing when invoke then interactions are as expected`() = runTest {
        val accountId = 1L
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                username = "user-name",
                jwt = "",
                instance = "",
                active = true,
            )
        everySuspend {
            userTagRepository.getAll(any())
        } returns
            listOf(
                UserTagModel(id = 2L, name = "admin", type = UserTagType.Admin),
                UserTagModel(id = 3L, name = "bot", type = UserTagType.Bot),
                UserTagModel(id = 5L, name = "me", type = UserTagType.Me),
                UserTagModel(id = 6L, name = "op", type = UserTagType.OriginalPoster),
            )

        sut()

        verifySuspend {
            accountRepository.getActive()
            userTagRepository.getAll(accountId)
            userTagRepository.create(
                matches { it.type == UserTagType.Moderator },
                accountId,
            )
        }
    }

    @Test
    fun `given OP tag missing when invoke then interactions are as expected`() = runTest {
        val accountId = 1L
        everySuspend {
            accountRepository.getActive()
        } returns
            AccountModel(
                id = accountId,
                username = "user-name",
                jwt = "",
                instance = "",
                active = true,
            )
        everySuspend {
            userTagRepository.getAll(any())
        } returns
            listOf(
                UserTagModel(id = 2L, name = "admin", type = UserTagType.Admin),
                UserTagModel(id = 3L, name = "bot", type = UserTagType.Bot),
                UserTagModel(id = 5L, name = "me", type = UserTagType.Me),
                UserTagModel(id = 6L, name = "mod", type = UserTagType.Moderator),
            )

        sut()

        verifySuspend {
            accountRepository.getActive()
            userTagRepository.getAll(accountId)
            userTagRepository.create(
                matches { it.type == UserTagType.OriginalPoster },
                accountId,
            )
        }
    }
}
