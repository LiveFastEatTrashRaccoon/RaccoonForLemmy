package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalImageView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalUser
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalUserView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Person
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonAggregates
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SaveUserSettingsForm
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.AccountSettingsModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.MediaModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserScoreModel

internal fun Person.toModel() = UserModel(
    id = id,
    instanceId = instanceId,
    name = name,
    displayName = displayName.orEmpty(),
    avatar = avatar,
    banner = banner,
    host = safeValue(apId, actorId).toHost(),
    accountAge = published,
    banned = banned,
    bio = bio,
    matrixUserId = matrixUserId,
    updateDate = updated,
    bot = botAccount == true,
)

internal fun PersonView.toModel() = person.toModel().copy(
    score = counts.toModel(),
)

internal fun PersonAggregates.toModel() = UserScoreModel(
    postScore = postScore ?: postCount,
    commentScore = commentScore ?: commentCount,
)

internal fun LocalUser.toModel() = AccountSettingsModel(
    email = email,
    defaultListingType = defaultListingType?.toModel(),
    defaultSortType = defaultPostSortType?.toModel(),
    sendNotificationsToEmail = sendNotificationsToEmail,
    showBotAccounts = showBotAccounts,
    showNsfw = showNsfw,
    showScores = showScores,
    showReadPosts = showReadPosts,
)

internal fun AccountSettingsModel.toDto() = SaveUserSettingsForm(
    avatar = avatar,
    banner = banner,
    bio = bio,
    botAccount = bot,
    defaultListingType = defaultListingType?.toDto(),
    defaultSortType = defaultSortType?.toDto(),
    displayName = displayName,
    email = email,
    matrixUserId = matrixUserId,
    sendNotificationsToEmail = sendNotificationsToEmail,
    showBotAccounts = showBotAccounts,
    showNsfw = showNsfw,
    showScores = showScores,
    showUpvotes = showUpVotes,
    showDownvotes = showDownVotes,
    showUpvotePercentage = showUpVotePercentage,
    showReadPosts = showReadPosts,
)

internal fun LocalUserView.toModel() = localUser?.toModel()?.copy(
    avatar = person.avatar,
    banner = person.banner,
    bio = person.bio,
    bot = person.botAccount == true,
    displayName = person.displayName,
    matrixUserId = person.matrixUserId,
    showUpVotes = localUserVoteDisplayMode?.upvotes,
    showDownVotes = localUserVoteDisplayMode?.downvotes,
    showScores = localUserVoteDisplayMode?.score,
    showUpVotePercentage = localUserVoteDisplayMode?.upvotePercentage,
)

internal fun LocalImageView.toModel() = MediaModel(
    alias = localImage.pictrsAlias,
    deleteToken = localImage.pictrsDeleteToken,
    date = localImage.published,
)
