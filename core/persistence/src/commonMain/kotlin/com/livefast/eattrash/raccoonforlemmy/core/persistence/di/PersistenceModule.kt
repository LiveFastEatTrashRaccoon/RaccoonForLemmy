package com.livefast.eattrash.raccoonforlemmy.core.persistence.di

import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.AccountDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DefaultAccountDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DefaultDraftDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DefaultFavoriteCommunityDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DefaultMultiCommunityDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DefaultSettingsDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DefaultUserTagDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DefaultUserTagMemberDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.DraftDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.FavoriteCommunityDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.MultiCommunityDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.SettingsDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.UserTagDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.dao.UserTagMemberDao
import com.livefast.eattrash.raccoonforlemmy.core.persistence.provider.DatabaseProvider
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object PersistenceModule {
    @Provides
    fun provideAccountDao(dbProvider: DatabaseProvider): AccountDao =
        DefaultAccountDao(dbProvider.getDatabase().accountsQueries)

    @Provides
    fun provideDraftDao(dbProvider: DatabaseProvider): DraftDao =
        DefaultDraftDao(dbProvider.getDatabase().draftsQueries)

    @Provides
    fun provideFavoriteCommunityDao(dbProvider: DatabaseProvider): FavoriteCommunityDao =
        DefaultFavoriteCommunityDao(dbProvider.getDatabase().favoritecommunitiesQueries)

    @Provides
    fun provideMultiCommunityDao(dbProvider: DatabaseProvider): MultiCommunityDao =
        DefaultMultiCommunityDao(dbProvider.getDatabase().multicommunitiesQueries)

    @Provides
    fun provideSettingsDao(dbProvider: DatabaseProvider): SettingsDao =
        DefaultSettingsDao(dbProvider.getDatabase().settingsQueries)

    @Provides
    fun provideUserTagDao(dbProvider: DatabaseProvider): UserTagDao =
        DefaultUserTagDao(dbProvider.getDatabase().usertagsQueries)

    @Provides
    fun provideUserTagMemberDao(dbProvider: DatabaseProvider): UserTagMemberDao =
        DefaultUserTagMemberDao(dbProvider.getDatabase().usertagmembersQueries)
}
