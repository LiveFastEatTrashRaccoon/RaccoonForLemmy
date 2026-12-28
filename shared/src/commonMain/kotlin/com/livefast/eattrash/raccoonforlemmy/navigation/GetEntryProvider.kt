package com.livefast.eattrash.raccoonforlemmy.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import com.livefast.eattrash.raccoonforlemmy.core.navigation.Destination
import com.livefast.eattrash.raccoonforlemmy.feature.settings.advanced.AdvancedSettingsScreen
import com.livefast.eattrash.raccoonforlemmy.feature.settings.colors.SettingsColorAndFontScreen
import com.livefast.eattrash.raccoonforlemmy.feature.settings.main.SettingsScreen
import com.livefast.eattrash.raccoonforlemmy.main.MainScreen
import com.livefast.eattrash.raccoonforlemmy.unit.accountsettings.AccountSettingsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.acknowledgements.main.AcknowledgementsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.ban.BanUserScreen
import com.livefast.eattrash.raccoonforlemmy.unit.chat.InboxChatScreen
import com.livefast.eattrash.raccoonforlemmy.unit.communitydetail.CommunityDetailScreen
import com.livefast.eattrash.raccoonforlemmy.unit.communityinfo.CommunityInfoScreen
import com.livefast.eattrash.raccoonforlemmy.unit.configurecontentview.ConfigureContentViewScreen
import com.livefast.eattrash.raccoonforlemmy.unit.configurenavbar.ConfigureNavBarScreen
import com.livefast.eattrash.raccoonforlemmy.unit.configureswipeactions.ConfigureSwipeActionsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.createcomment.CreateCommentScreen
import com.livefast.eattrash.raccoonforlemmy.unit.createpost.CreatePostScreen
import com.livefast.eattrash.raccoonforlemmy.unit.drafts.DraftsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.editcommunity.EditCommunityScreen
import com.livefast.eattrash.raccoonforlemmy.unit.explore.ExploreScreen
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.instanceinfo.InstanceInfoScreen
import com.livefast.eattrash.raccoonforlemmy.unit.licences.LicencesScreen
import com.livefast.eattrash.raccoonforlemmy.unit.login.LoginScreen
import com.livefast.eattrash.raccoonforlemmy.unit.manageban.ManageBanScreen
import com.livefast.eattrash.raccoonforlemmy.unit.managesubscriptions.ManageSubscriptionsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.medialist.MediaListScreen
import com.livefast.eattrash.raccoonforlemmy.unit.moderatewithreason.ModerateWithReasonScreen
import com.livefast.eattrash.raccoonforlemmy.unit.modlog.ModlogScreen
import com.livefast.eattrash.raccoonforlemmy.unit.multicommunity.detail.MultiCommunityScreen
import com.livefast.eattrash.raccoonforlemmy.unit.multicommunity.editor.MultiCommunityEditorScreen
import com.livefast.eattrash.raccoonforlemmy.unit.postdetail.PostDetailScreen
import com.livefast.eattrash.raccoonforlemmy.unit.reportlist.ReportListScreen
import com.livefast.eattrash.raccoonforlemmy.unit.userdetail.UserDetailScreen
import com.livefast.eattrash.raccoonforlemmy.unit.usertags.detail.UserTagDetailScreen
import com.livefast.eattrash.raccoonforlemmy.unit.usertags.list.UserTagsScreen
import com.livefast.eattrash.raccoonforlemmy.unit.web.WebViewScreen
import com.livefast.eattrash.raccoonforlemmy.unit.zoomableimage.ZoomableImageScreen

internal fun getEntryProvider(): (NavKey) -> NavEntry<NavKey> = entryProvider {
    mainEntries()
    contentEntries()
    moderationEntries()
    settingsEntries()
}

private fun EntryProviderScope<NavKey>.mainEntries() {
    entry<Destination.Chat> { route ->
        InboxChatScreen(otherUserId = route.otherUserId)
    }
    entry<Destination.Drafts> {
        DraftsScreen()
    }
    entry<Destination.Explore> { route ->
        ExploreScreen(otherInstance = route.otherInstance)
    }
    entry<Destination.FilteredContents> { route ->
        FilteredContentsScreen(type = route.type)
    }
    entry<Destination.Login> {
        LoginScreen()
    }
    entry<Destination.Main> {
        MainScreen()
    }
    entry<Destination.MediaList> {
        MediaListScreen()
    }
    entry<Destination.WebInternal> { route ->
        WebViewScreen(url = route.url)
    }
    entry<Destination.ZoomableImage> { route ->
        ZoomableImageScreen(
            url = route.url,
            source = route.source,
            isVideo = route.isVideo,
        )
    }
}

private fun EntryProviderScope<NavKey>.contentEntries() {
    entry<Destination.CommunityDetail> { route ->
        CommunityDetailScreen(
            communityId = route.id,
            otherInstance = route.otherInstance,
        )
    }
    entry<Destination.CommunityInfo> { route ->
        CommunityInfoScreen(
            communityId = route.id,
            communityName = route.name,
            otherInstance = route.otherInstance,
        )
    }
    entry<Destination.CreateComment> { route ->
        CreateCommentScreen(
            draftId = route.draftId,
            originalPostId = route.originalPostId,
            originalCommentId = route.originalCommentId,
            editedCommentId = route.editedCommentId,
            initialText = route.initialText,
        )
    }
    entry<Destination.CreatePost> { route ->
        CreatePostScreen(
            draftId = route.draftId,
            communityId = route.communityId,
            editedPostId = route.editedPostId,
            crossPostId = route.crossPostId,
            initialText = route.initialText,
            initialTitle = route.initialTitle,
            initialUrl = route.initialUrl,
            initialNsfw = route.initialNsfw,
            forceCommunitySelection = route.forceCommunitySelection,
        )
    }
    entry<Destination.EditCommunity> { route ->
        EditCommunityScreen(communityId = route.id)
    }
    entry<Destination.InstanceInfo> { route ->
        InstanceInfoScreen(url = route.url)
    }
    entry<Destination.MultiCommunity> { route ->
        MultiCommunityScreen(communityId = route.id)
    }
    entry<Destination.MultiCommunityEditor> { route ->
        MultiCommunityEditorScreen(communityId = route.id)
    }
    entry<Destination.PostDetail> { route ->
        PostDetailScreen(
            postId = route.id,
            otherInstance = route.otherInstance,
            highlightCommentId = route.highlightCommentId,
            isMod = route.isMod,
        )
    }
    entry<Destination.UserDetail> { route ->
        UserDetailScreen(
            userId = route.id,
            otherInstance = route.otherInstance,
        )
    }
}

private fun EntryProviderScope<NavKey>.moderationEntries() {
    entry<Destination.BanUser> { route ->
        BanUserScreen(
            userId = route.userId,
            communityId = route.communityId,
            newValue = route.newValue,
            postId = route.postId,
            commentId = route.commentId,
        )
    }
    entry<Destination.ManageBans> {
        ManageBanScreen()
    }
    entry<Destination.ManageSubscriptions> {
        ManageSubscriptionsScreen()
    }
    entry<Destination.ModerateWithReason> { route ->
        ModerateWithReasonScreen(
            actionId = route.actionId,
            contentId = route.contentId,
        )
    }
    entry<Destination.Modlog> { route ->
        ModlogScreen(communityId = route.communityId)
    }
    entry<Destination.ReportList> { route ->
        ReportListScreen(communityId = route.communityId)
    }
    entry<Destination.UserTagDetail> { route ->
        UserTagDetailScreen(id = route.id)
    }
    entry<Destination.UserTags> {
        UserTagsScreen()
    }
}

private fun EntryProviderScope<NavKey>.settingsEntries() {
    entry<Destination.AccountSettings> {
        AccountSettingsScreen()
    }
    entry<Destination.Acknowledgements> {
        AcknowledgementsScreen()
    }
    entry<Destination.AdvancedSettings> {
        AdvancedSettingsScreen()
    }
    entry<Destination.ColorAndFont> {
        SettingsColorAndFontScreen()
    }
    entry<Destination.ConfigureContentView> {
        ConfigureContentViewScreen()
    }
    entry<Destination.ConfigureNavBar> {
        ConfigureNavBarScreen()
    }
    entry<Destination.ConfigureSwipeActions> {
        ConfigureSwipeActionsScreen()
    }
    entry<Destination.Licences> {
        LicencesScreen()
    }
    entry<Destination.Settings> {
        SettingsScreen()
    }
}
