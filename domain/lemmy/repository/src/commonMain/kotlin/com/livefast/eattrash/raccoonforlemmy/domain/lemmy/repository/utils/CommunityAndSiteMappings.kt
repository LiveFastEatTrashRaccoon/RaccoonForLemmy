package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Community
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommunityVisibility
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Instance
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Language
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SubscribedType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityVisibilityType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.InstanceModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.LanguageModel

internal fun CommunityVisibility?.toModel(): CommunityVisibilityType = when (this) {
    CommunityVisibility.LocalOnly -> CommunityVisibilityType.LocalOnly
    else -> CommunityVisibilityType.Public
}

internal fun Community.toModel() = CommunityModel(
    id = id,
    instanceId = instanceId,
    name = name,
    title = title,
    description = description.orEmpty(),
    icon = icon,
    banner = banner,
    instanceUrl = safeValue(apId, actorId).communityToInstanceUrl(),
    host = safeValue(apId, actorId).toHost(),
    nsfw = nsfw,
    creationDate = published,
    postingRestrictedToMods = postingRestrictedToMods,
    hidden = hidden,
    visibilityType = visibility.toModel(),
)

internal fun CommunityView.toModel() = community.toModel().copy(
    monthlyActiveUsers = counts.usersActiveMonth,
    weeklyActiveUsers = counts.usersActiveWeek,
    dailyActiveUsers = counts.usersActiveDay,
    subscribed =
    when (subscribed) {
        SubscribedType.Subscribed -> true
        SubscribedType.NotSubscribed -> false
        SubscribedType.Pending -> null
    },
    subscribers = counts.subscribers,
    posts = counts.posts,
    comments = counts.comments,
    currentlyBanned = bannedFromCommunity == true,
)

internal fun Language.toModel() = LanguageModel(
    id = id,
    code = code,
    name = name,
)

internal fun Instance.toModel() = InstanceModel(
    id = id,
    domain = domain,
)

internal fun String?.toAuthHeader() = this?.let { "Bearer $it" }

internal fun String.toHost(): String = this.replace("https://", "").let {
    val index = it.indexOf("/")
    if (index < 0) {
        return this
    }
    it.substring(0, index)
}

internal fun safeValue(vararg values: String?): String = values.firstOrNull { !it.isNullOrEmpty() }.orEmpty()

private fun String.communityToInstanceUrl(): String {
    val index = this.indexOf("/c/")
    if (index < 0) {
        return this
    }
    return this.substring(0, index)
}
