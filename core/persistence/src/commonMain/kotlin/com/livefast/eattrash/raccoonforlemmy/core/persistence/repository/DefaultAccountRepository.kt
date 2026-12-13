package com.livefast.eattrash.raccoonforlemmy.core.persistence.repository

import com.livefast.eattrash.raccoonforlemmy.core.persistence.AccountEntity
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.AccountDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.AccountModel
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultAccountRepository(private val dao: AccountDao) : AccountRepository {
    override suspend fun getAll(): List<AccountModel> = dao
        .getAll()
        .executeAsList()
        .map { it.toModel() }

    override fun observeAll(): Flow<List<AccountModel>> =
        dao.observeAll().map { result -> result.map { entity -> entity.toModel() } }

    override suspend fun getBy(username: String, instance: String): AccountModel? = dao
        .getBy(username.lowercase(), instance.lowercase())
        .executeAsOneOrNull()
        ?.toModel()

    override suspend fun createAccount(account: AccountModel): Long {
        dao.create(
            username = account.username,
            instance = account.instance,
            jwt = account.jwt,
            avatar = account.avatar,
        )
        val entity =
            dao
                .getAll()
                .executeAsList()
                .firstOrNull { it.jwt.orEmpty() == account.jwt }
        return entity?.id ?: 0
    }

    override suspend fun setActive(id: Long, active: Boolean) {
        if (active) {
            dao.setActive(id)
        } else {
            dao.setInactive(id)
        }
    }

    override suspend fun getActive(): AccountModel? = dao.getActive().executeAsOneOrNull()?.toModel()

    override fun observeActive(): Flow<AccountModel?> = dao.observeActive().map { it?.toModel() }

    override suspend fun update(id: Long, avatar: String?, jwt: String?) {
        dao.update(
            jwt = jwt,
            avatar = avatar,
            id = id,
        )
    }

    override suspend fun delete(id: Long) = dao.delete(id)
}

private fun AccountEntity.toModel() = AccountModel(
    id = id,
    username = username,
    instance = instance,
    jwt = jwt.orEmpty(),
    active = active != 0L,
    avatar = avatar,
)
