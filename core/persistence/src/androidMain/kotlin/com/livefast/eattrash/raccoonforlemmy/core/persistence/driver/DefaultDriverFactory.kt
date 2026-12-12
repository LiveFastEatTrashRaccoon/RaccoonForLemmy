package com.livefast.eattrash.raccoonforlemmy.core.persistence.driver

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.livefast.eattrash.raccoonforlemmy.core.persistence.entities.AppDatabase
import com.livefast.eattrash.raccoonforlemmy.core.persistence.key.DatabaseKeyProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultDriverFactory(private val context: Context, private val keyProvider: DatabaseKeyProvider) :
    DriverFactory {
    companion object {
        private const val DATABASE_NAME = "raccoonforlemmy.db"
    }

    override fun createDriver(): SqlDriver {
        System.loadLibrary("sqlcipher")
        val key = keyProvider.getKey()
        val supportFactory = SupportOpenHelperFactory(key)
        return AndroidSqliteDriver(
            factory = supportFactory,
            schema = AppDatabase.Schema,
            context = context,
            name = DATABASE_NAME,
        )
    }
}
