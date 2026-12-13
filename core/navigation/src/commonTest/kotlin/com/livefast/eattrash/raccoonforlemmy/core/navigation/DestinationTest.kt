package com.livefast.eattrash.raccoonforlemmy.core.navigation

import androidx.compose.runtime.saveable.SaverScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DestinationTest {
    private val json =
        Json {
            serializersModule = Destination.SavedStateConfiguration.serializersModule
        }

    private val allDestinations =
        listOf(
            Destination.AccountSettings,
            Destination.Acknowledgements,
            Destination.AdvancedSettings,
            Destination.BanUser(
                userId = 1L,
                communityId = 2L,
                newValue = true,
                postId = 3L,
                commentId = 4L,
            ),
            Destination.Chat(otherUserId = 10L),
            Destination.ColorAndFont,
            Destination.CommunityDetail(id = 11L, otherInstance = "lemmy.world"),
            Destination.CommunityInfo(id = 12L, name = "kotlin", otherInstance = "lemmy.ml"),
            Destination.ConfigureContentView,
            Destination.ConfigureNavBar,
            Destination.ConfigureSwipeActions,
            Destination.CreateComment(
                draftId = 1L,
                originalPostId = 2L,
                originalCommentId = 3L,
                editedCommentId = 4L,
                initialText = "hello",
            ),
            Destination.CreatePost(
                draftId = 1L,
                editedPostId = 2L,
                crossPostId = 3L,
                communityId = 4L,
                initialText = "body",
                initialTitle = "title",
                initialUrl = "https://example.com",
                initialNsfw = true,
                forceCommunitySelection = true,
            ),
            Destination.Drafts,
            Destination.EditCommunity(id = 20L),
            Destination.Explore(otherInstance = "lemmy.world"),
            Destination.FilteredContents(type = 1),
            Destination.InstanceInfo(url = "lemmy.world"),
            Destination.Licences,
            Destination.Login,
            Destination.Main,
            Destination.ManageBans,
            Destination.ManageSubscriptions,
            Destination.MediaList,
            Destination.ModerateWithReason(actionId = 1, contentId = 2L),
            Destination.Modlog(communityId = 3L),
            Destination.MultiCommunity(id = 4L),
            Destination.MultiCommunityEditor(id = 5L),
            Destination.PostDetail(
                id = 6L,
                otherInstance = "lemmy.world",
                highlightCommentId = 7L,
                isMod = true,
            ),
            Destination.ReportList(communityId = 8L),
            Destination.Settings,
            Destination.UserDetail(id = 9L, otherInstance = "lemmy.world"),
            Destination.UserTagDetail(id = 10L),
            Destination.UserTags,
            Destination.WebInternal(url = "https://example.com"),
            Destination.ZoomableImage(
                url = "https://example.com/img.png",
                source = "lemmy.world",
                isVideo = true,
            ),
        )

    @Test
    fun `given all destinations when serialized as NavKey then round trip succeeds`() {
        val serializer = PolymorphicSerializer(NavKey::class)
        allDestinations.forEach { destination ->
            val encoded = json.encodeToString(serializer, destination)
            val decoded = json.decodeFromString(serializer, encoded)
            assertEquals(destination, decoded)
        }
    }

    @Test
    fun `given all destinations when saved and restored then round trip succeeds`() {
        val scope = SaverScope { true }
        allDestinations.forEach { destination ->
            val saved = with(Destination.Saver) { scope.save(destination) }
            assertNotNull(saved)
            val restored = Destination.Saver.restore(saved)
            assertEquals(destination, restored)
        }
    }
}
