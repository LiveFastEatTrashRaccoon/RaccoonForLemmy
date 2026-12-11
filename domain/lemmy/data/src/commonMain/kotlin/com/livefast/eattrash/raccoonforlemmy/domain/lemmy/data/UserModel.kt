package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagModel
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.UserTagType
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.default_tag_admin
import com.livefast.eattrash.raccoonforlemmy.core.resources.default_tag_bot
import com.livefast.eattrash.raccoonforlemmy.core.resources.default_tag_current_user
import com.livefast.eattrash.raccoonforlemmy.core.resources.default_tag_moderator
import com.livefast.eattrash.raccoonforlemmy.core.resources.default_tag_original_poster
import org.jetbrains.compose.resources.stringResource
import kotlin.jvm.Transient

data class UserModel(
    val id: Long = 0,
    val instanceId: Long = 0,
    val name: String = "",
    val displayName: String = "",
    val avatar: String? = null,
    val bio: String? = null,
    val matrixUserId: String? = null,
    val banner: String? = null,
    val host: String = "",
    val score: UserScoreModel? = null,
    val accountAge: String = "",
    val banned: Boolean = false,
    val updateDate: String? = null,
    val bot: Boolean = false,
    @Transient val tags: List<UserTagModel> = emptyList(),
)

fun List<UserModel>.containsId(value: Long?): Boolean = any { it.id == value }

fun UserModel.readableName(preferNickname: Boolean): String = if (preferNickname) {
    displayName.takeIf { it.isNotEmpty() } ?: readableHandle
} else {
    readableHandle
}

val UserModel.readableHandle: String
    get() =
        buildString {
            append(name)
            if (host.isNotEmpty()) {
                append("@$host")
            }
        }

@Composable
fun UserModel.populateSpecialTags(
    isAdmin: Boolean,
    isBot: Boolean,
    isMe: Boolean,
    isMod: Boolean,
    isOp: Boolean,
    adminColor: Int? = null,
    botColor: Int? = null,
    meColor: Int? = null,
    opColor: Int? = null,
    modColor: Int? = null,
): UserModel = this.let { user ->
    user.copy(
        tags =
        buildList {
            // first add all special tags
            if (isAdmin) {
                add(
                    UserTagModel(
                        type = UserTagType.Admin,
                        name = stringResource(CoreRes.string.default_tag_admin),
                        color = adminColor,
                    ),
                )
            }
            if (isBot) {
                add(
                    UserTagModel(
                        type = UserTagType.Bot,
                        name = stringResource(CoreRes.string.default_tag_bot),
                        color = botColor,
                    ),
                )
            }
            if (isMe) {
                add(
                    UserTagModel(
                        type = UserTagType.Me,
                        name = stringResource(CoreRes.string.default_tag_current_user),
                        color = meColor,
                    ),
                )
            }
            if (isMod) {
                add(
                    UserTagModel(
                        type = UserTagType.Moderator,
                        name = stringResource(CoreRes.string.default_tag_moderator),
                        color = modColor,
                    ),
                )
            }
            if (isOp) {
                add(
                    UserTagModel(
                        type = UserTagType.OriginalPoster,
                        name = stringResource(CoreRes.string.default_tag_original_poster),
                        color = opColor,
                    ),
                )
            }

            // then add all the regular tags
            addAll(tags)
        },
    )
}
