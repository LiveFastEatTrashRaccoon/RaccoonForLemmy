package com.livefast.eattrash.raccoonforlemmy.core.persistence.provider

import com.livefast.eattrash.raccoonforlemmy.core.persistence.driver.DriverFactory
import com.livefast.eattrash.raccoonforlemmy.core.persistence.entities.AppDatabase
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class DefaultDatabaseProvider(private val driverFactory: DriverFactory) : DatabaseProvider {
    private val db: AppDatabase by lazy {
        val driver = driverFactory.createDriver()
        AppDatabase(driver)
    }

    override fun getDatabase(): AppDatabase = db
}
