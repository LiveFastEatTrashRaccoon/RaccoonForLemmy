package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.saveable.Saver
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Serializable
sealed interface Destination : NavKey {
    @Serializable
    data object AccountSettings : Destination

    @Serializable
    data object Acknowledgements : Destination

    @Serializable
    data object AdvancedSettings : Destination

    @Serializable
    data class BanUser(
        val userId: Long,
        val communityId: Long,
        val newValue: Boolean,
        val postId: Long? = null,
        val commentId: Long? = null,
    ) : Destination

    @Serializable
    data class Chat(val otherUserId: Long) : Destination

    @Serializable
    data object ColorAndFont : Destination

    @Serializable
    data class CommunityDetail(val id: Long, val otherInstance: String = "") : Destination

    @Serializable
    data class CommunityInfo(val id: Long, val name: String = "", val otherInstance: String = "") : Destination

    @Serializable
    data object ConfigureContentView : Destination

    @Serializable
    data object ConfigureNavBar : Destination

    @Serializable
    data object ConfigureSwipeActions : Destination

    @Serializable
    data class CreateComment(
        val draftId: Long? = null,
        val originalPostId: Long? = null,
        val originalCommentId: Long? = null,
        val editedCommentId: Long? = null,
        val initialText: String? = null,
    ) : Destination

    @Serializable
    data class CreatePost(
        val draftId: Long? = null,
        val editedPostId: Long? = null,
        val crossPostId: Long? = null,
        val communityId: Long? = null,
        val initialText: String? = null,
        val initialTitle: String? = null,
        val initialUrl: String? = null,
        val initialNsfw: Boolean? = null,
        val forceCommunitySelection: Boolean = false,
    ) : Destination

    @Serializable
    data object Drafts : Destination

    @Serializable
    data class EditCommunity(val id: Long? = null) : Destination

    @Serializable
    data class Explore(val otherInstance: String) : Destination

    @Serializable
    data class FilteredContents(@SerialName("contentsType") val type: Int) : Destination

    @Serializable
    data class InstanceInfo(val url: String) : Destination

    @Serializable
    data object Licences : Destination

    @Serializable
    data object Login : Destination

    @Serializable
    data object Main : Destination

    @Serializable
    data object ManageBans : Destination

    @Serializable
    data object ManageSubscriptions : Destination

    @Serializable
    data object MediaList : Destination

    @Serializable
    data class ModerateWithReason(val actionId: Int, val contentId: Long) : Destination

    @Serializable
    data class Modlog(val communityId: Long? = null) : Destination

    @Serializable
    data class MultiCommunity(val id: Long) : Destination

    @Serializable
    data class MultiCommunityEditor(val id: Long? = null) : Destination

    @Serializable
    data class PostDetail(
        val id: Long,
        val otherInstance: String = "",
        val highlightCommentId: Long? = null,
        val isMod: Boolean = false,
    ) : Destination

    @Serializable
    data class ReportList(val communityId: Long? = null) : Destination

    @Serializable
    data object Settings : Destination

    @Serializable
    data class UserDetail(val id: Long, val otherInstance: String = "") : Destination

    @Serializable
    data class UserTagDetail(val id: Long) : Destination

    @Serializable
    data object UserTags : Destination

    @Serializable
    data class WebInternal(val url: String) : Destination

    @Serializable
    data class ZoomableImage(val url: String, val source: String = "", val isVideo: Boolean = false) : Destination

    companion object {
        val SavedStateConfiguration =
            SavedStateConfiguration {
                serializersModule =
                    SerializersModule {
                        polymorphic(NavKey::class) {
                            subclass(AccountSettings::class, AccountSettings.serializer())
                            subclass(Acknowledgements::class, Acknowledgements.serializer())
                            subclass(AdvancedSettings::class, AdvancedSettings.serializer())
                            subclass(BanUser::class, BanUser.serializer())
                            subclass(Chat::class, Chat.serializer())
                            subclass(ColorAndFont::class, ColorAndFont.serializer())
                            subclass(CommunityDetail::class, CommunityDetail.serializer())
                            subclass(CommunityInfo::class, CommunityInfo.serializer())
                            subclass(ConfigureContentView::class, ConfigureContentView.serializer())
                            subclass(ConfigureNavBar::class, ConfigureNavBar.serializer())
                            subclass(ConfigureSwipeActions::class, ConfigureSwipeActions.serializer())
                            subclass(CreateComment::class, CreateComment.serializer())
                            subclass(CreatePost::class, CreatePost.serializer())
                            subclass(Drafts::class, Drafts.serializer())
                            subclass(EditCommunity::class, EditCommunity.serializer())
                            subclass(Explore::class, Explore.serializer())
                            subclass(FilteredContents::class, FilteredContents.serializer())
                            subclass(InstanceInfo::class, InstanceInfo.serializer())
                            subclass(Licences::class, Licences.serializer())
                            subclass(Login::class, Login.serializer())
                            subclass(Main::class, Main.serializer())
                            subclass(ManageBans::class, ManageBans.serializer())
                            subclass(ManageSubscriptions::class, ManageSubscriptions.serializer())
                            subclass(MediaList::class, MediaList.serializer())
                            subclass(ModerateWithReason::class, ModerateWithReason.serializer())
                            subclass(Modlog::class, Modlog.serializer())
                            subclass(MultiCommunity::class, MultiCommunity.serializer())
                            subclass(MultiCommunityEditor::class, MultiCommunityEditor.serializer())
                            subclass(PostDetail::class, PostDetail.serializer())
                            subclass(ReportList::class, ReportList.serializer())
                            subclass(Settings::class, Settings.serializer())
                            subclass(UserDetail::class, UserDetail.serializer())
                            subclass(UserTagDetail::class, UserTagDetail.serializer())
                            subclass(UserTags::class, UserTags.serializer())
                            subclass(WebInternal::class, WebInternal.serializer())
                            subclass(ZoomableImage::class, ZoomableImage.serializer())
                        }
                    }
            }

        val Saver =
            Saver<Destination, String>(
                save = { Json.encodeToString(it) },
                restore = { Json.decodeFromString<Destination>(it) },
            )
    }
}
