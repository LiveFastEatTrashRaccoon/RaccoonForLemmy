package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.di

import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.DefaultLocalItemCache
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LocalItemCache
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Named
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object LemmyRepositoryModule {
    @SingleIn(AppScope::class)
    @Named("postCache")
    @Provides
    fun providePostCache(): LocalItemCache<PostModel> = DefaultLocalItemCache()

    @SingleIn(AppScope::class)
    @Named("commentCache")
    @Provides
    fun provideCommentCache(): LocalItemCache<CommentModel> = DefaultLocalItemCache()

    @SingleIn(AppScope::class)
    @Named("communityCache")
    @Provides
    fun provideCommunityCache(): LocalItemCache<CommunityModel> = DefaultLocalItemCache()

    @SingleIn(AppScope::class)
    @Named("userCache")
    @Provides
    fun provideUserCache(): LocalItemCache<UserModel> = DefaultLocalItemCache()
}
