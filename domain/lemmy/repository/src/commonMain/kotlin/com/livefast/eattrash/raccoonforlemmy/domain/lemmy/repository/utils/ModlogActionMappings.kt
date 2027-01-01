package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModAddCommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModAddView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModBanFromCommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModBanView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModHideCommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModRemoveCommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModTransferCommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModlogActionType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ModlogItem
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ModlogItemType

private val modlogItemTypeToDto: Map<ModlogItemType, ModlogActionType> =
    mapOf(
        ModlogItemType.All to ModlogActionType.All,
        ModlogItemType.ModRemovePost to ModlogActionType.ModRemovePost,
        ModlogItemType.ModLockPost to ModlogActionType.ModLockPost,
        ModlogItemType.ModAddCommunity to ModlogActionType.ModAddCommunity,
        ModlogItemType.ModBanFromCommunity to ModlogActionType.ModBanFromCommunity,
        ModlogItemType.ModFeaturePost to ModlogActionType.ModFeaturePost,
        ModlogItemType.ModRemoveComment to ModlogActionType.ModRemoveComment,
        ModlogItemType.ModTransferCommunity to ModlogActionType.ModTransferCommunity,
        ModlogItemType.ModRemoveCommunity to ModlogActionType.ModRemoveCommunity,
        ModlogItemType.ModAdd to ModlogActionType.ModAdd,
        ModlogItemType.ModBan to ModlogActionType.ModBan,
        ModlogItemType.ModHideCommunity to ModlogActionType.ModHideCommunity,
        ModlogItemType.AdminPurgePerson to ModlogActionType.AdminPurgePerson,
        ModlogItemType.AdminPurgeCommunity to ModlogActionType.AdminPurgeCommunity,
        ModlogItemType.AdminPurgePost to ModlogActionType.AdminPurgePost,
        ModlogItemType.AdminPurgeComment to ModlogActionType.AdminPurgeComment,
    )

internal fun ModlogItemType.toDto(): ModlogActionType = modlogItemTypeToDto[this] ?: ModlogActionType.All

internal fun ModAddView.toDto() = ModlogItem.ModAdd(
    id = modAdd.id,
    date = modAdd.date,
    removed = modAdd.removed,
    user = moddedPerson.toModel(),
    moderator = moderator?.toModel(),
)

internal fun ModAddCommunityView.toDto() = ModlogItem.ModAddCommunity(
    id = modAddCommunity.id,
    date = modAddCommunity.date,
    removed = modAddCommunity.removed,
    user = moddedPerson.toModel(),
    moderator = moderator?.toModel(),
)

internal fun ModBanView.toDto() = ModlogItem.ModBan(
    id = modBan.id,
    date = modBan.date,
    banned = modBan.banned,
    user = bannedPerson.toModel(),
    moderator = moderator?.toModel(),
)

internal fun ModHideCommunityView.toDto() = ModlogItem.HideCommunity(
    id = modHideCommunity.id,
    date = modHideCommunity.date,
    hidden = modHideCommunity.hidden,
    admin = admin?.toModel(),
    community = community.toModel(),
)

internal fun ModRemoveCommunityView.toDto() = ModlogItem.RemoveCommunity(
    id = modRemoveCommunity.id,
    date = modRemoveCommunity.date,
    moderator = moderator?.toModel(),
    community = community.toModel(),
)

internal fun ModBanFromCommunityView.toDto() = ModlogItem.ModBanFromCommunity(
    id = modBanFromCommunity.id,
    date = modBanFromCommunity.date,
    banned = modBanFromCommunity.banned,
    user = bannedPerson.toModel(),
    moderator = moderator?.toModel(),
)

internal fun ModTransferCommunityView.toDto() = ModlogItem.ModTransferCommunity(
    id = modTransferCommunity.id,
    date = modTransferCommunity.date,
    moderator = moderator?.toModel(),
    user = moddedPerson.toModel(),
)
