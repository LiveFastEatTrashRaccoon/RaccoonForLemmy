package com.livefast.eattrash.raccoonforlemmy.navigation

import com.livefast.eattrash.raccoonforlemmy.core.navigation.Destination
import com.livefast.eattrash.raccoonforlemmy.core.navigation.NavigationCoordinator
import com.livefast.eattrash.raccoonforlemmy.domain.identity.repository.IdentityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommunityModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.UserModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.CommunityRepository
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.LemmyItemCache
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.FilteredContentsType
import com.livefast.eattrash.raccoonforlemmy.unit.filteredcontents.toInt
import dev.mokkery.MockMode
import dev.mokkery.mock
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultMainRouterTest {
    private val navigationCoordinator = mock<NavigationCoordinator>(MockMode.autoUnit)
    private val itemCache = mock<LemmyItemCache>(MockMode.autoUnit)
    private val communityRepository = mock<CommunityRepository>()
    private val identityRepository = mock<IdentityRepository>()

    private val sut =
        DefaultMainRouter(
            navigationCoordinator = navigationCoordinator,
            itemCache = itemCache,
            communityRepository = communityRepository,
            identityRepository = identityRepository,
            dispatcher = UnconfinedTestDispatcher(),
        )

    @Test
    fun `when open account settings then navigates accordingly`() = runTest {
        sut.openAccountSettings()

        verify {
            navigationCoordinator.push(Destination.AccountSettings)
        }
    }

    @Test
    fun `when open acknowledgements then navigates accordingly`() = runTest {
        sut.openAcknowledgements()

        verify {
            navigationCoordinator.push(Destination.Acknowledgements)
        }
    }

    @Test
    fun `when open advanced settings then navigates accordingly`() = runTest {
        sut.openAdvancedSettings()

        verify {
            navigationCoordinator.push(Destination.AdvancedSettings)
        }
    }

    @Test
    fun `when open ban user then navigates accordingly`() = runTest {
        val userId = 1L
        val communityId = 2L
        val banned = true

        sut.openBanUser(
            userId = userId,
            communityId = communityId,
            newValue = banned,
        )

        verify {
            navigationCoordinator.push(
                Destination.BanUser(
                    userId = userId,
                    communityId = communityId,
                    newValue = banned,
                ),
            )
        }
    }

    @Test
    fun `when open bookmarks then navigates accordingly`() = runTest {
        sut.openBookmarks()

        verify {
            navigationCoordinator.push(Destination.FilteredContents(FilteredContentsType.Bookmarks.toInt()))
        }
    }

    @Test
    fun `when open chat then navigates accordingly`() = runTest {
        val userId = 1L
        sut.openChat(userId)

        verify {
            navigationCoordinator.push(Destination.Chat(userId))
        }
    }

    @Test
    fun `when open color and font then navigates accordingly`() = runTest {
        sut.openColorAndFont()

        verify {
            navigationCoordinator.push(Destination.ColorAndFont)
        }
    }

    @Test
    fun `when open community detail then navigates accordingly`() = runTest {
        val id = 1L
        val community = CommunityModel(id = id)

        sut.openCommunityDetail(community)

        verifySuspend {
            itemCache.putCommunity(community)
        }
        verify {
            navigationCoordinator.push(Destination.CommunityDetail(id))
        }
    }

    @Test
    fun `when open configure content view then navigates accordingly`() = runTest {
        sut.openConfigureContentView()

        verify {
            navigationCoordinator.push(Destination.ConfigureContentView)
        }
    }

    @Test
    fun `when open configure nav bar then navigates accordingly`() = runTest {
        sut.openConfigureNavBar()

        verify {
            navigationCoordinator.push(Destination.ConfigureNavBar)
        }
    }

    @Test
    fun `when open configure swipe actions then navigates accordingly`() = runTest {
        sut.openConfigureSwipeActions()

        verify {
            navigationCoordinator.push(Destination.ConfigureSwipeActions)
        }
    }

    @Test
    fun `when open create post then navigates accordingly`() = runTest {
        sut.openCreatePost()

        verify {
            navigationCoordinator.push(Destination.CreatePost())
        }
    }

    @Test
    fun `when open drafts then navigates accordingly`() = runTest {
        sut.openDrafts()

        verify {
            navigationCoordinator.push(Destination.Drafts)
        }
    }

    @Test
    fun `when open edit multi community then navigates accordingly`() = runTest {
        val id = 1L

        sut.openEditMultiCommunity(id)

        verify {
            navigationCoordinator.push(Destination.MultiCommunityEditor(id))
        }
    }

    @Test
    fun `when open edit community then navigates accordingly`() = runTest {
        sut.openEditCommunity()

        verify {
            navigationCoordinator.push(Destination.EditCommunity())
        }
    }

    @Test
    fun `when open explore then navigates accordingly`() = runTest {
        val otherInstance = "fake-instance"

        sut.openExplore(otherInstance)

        verify {
            navigationCoordinator.push(Destination.Explore(otherInstance))
        }
    }

    @Test
    fun `when open modlog then navigates accordingly`() = runTest {
        sut.openModlog()

        verify {
            navigationCoordinator.push(Destination.Modlog())
        }
    }

    @Test
    fun `when open reports then navigates accordingly`() = runTest {
        sut.openReports()

        verify {
            navigationCoordinator.push(Destination.ReportList())
        }
    }

    @Test
    fun `when open hidden then navigates accordingly`() = runTest {
        sut.openHidden()

        verify {
            navigationCoordinator.push(Destination.FilteredContents(FilteredContentsType.Hidden.toInt()))
        }
    }

    @Test
    fun `when open image then navigates accordingly`() = runTest {
        val url = "fake-url"

        sut.openImage(url)

        verify {
            navigationCoordinator.push(Destination.ZoomableImage(url))
        }
    }

    @Test
    fun `when open instance info then navigates accordingly`() = runTest {
        val url = "fake-url"

        sut.openInstanceInfo(url)

        verify {
            navigationCoordinator.push(Destination.InstanceInfo(url))
        }
    }

    @Test
    fun `when open licences then navigates accordingly`() = runTest {
        sut.openLicences()

        verify {
            navigationCoordinator.push(Destination.Licences)
        }
    }

    @Test
    fun `when open login then navigates accordingly`() = runTest {
        sut.openLogin()

        verify {
            navigationCoordinator.push(Destination.Login)
        }
    }

    @Test
    fun `when open manage bans then navigates accordingly`() = runTest {
        sut.openManageBans()

        verify {
            navigationCoordinator.push(Destination.ManageBans)
        }
    }

    @Test
    fun `when open manage subscriptions then navigates accordingly`() = runTest {
        sut.openManageSubscriptions()

        verify {
            navigationCoordinator.push(Destination.ManageSubscriptions)
        }
    }

    @Test
    fun `when open media list then navigates accordingly`() = runTest {
        sut.openMediaList()

        verify {
            navigationCoordinator.push(Destination.MediaList)
        }
    }

    @Test
    fun `when open moderate with reason then navigates accordingly`() = runTest {
        val actionId = 1
        val contentId = 2L

        sut.openModerateWithReason(actionId = actionId, contentId = contentId)

        verify {
            navigationCoordinator.push(Destination.ModerateWithReason(actionId = actionId, contentId = contentId))
        }
    }

    @Test
    fun `when open moderated contents then navigates accordingly`() = runTest {
        sut.openModeratedContents()

        verify {
            navigationCoordinator.push(Destination.FilteredContents(FilteredContentsType.Moderated.toInt()))
        }
    }

    @Test
    fun `when open multi community then navigates accordingly`() = runTest {
        val id = 1L

        sut.openMultiCommunity(id)

        verify {
            navigationCoordinator.push(Destination.MultiCommunity(id))
        }
    }

    @Test
    fun `when open post detail then navigates accordingly`() = runTest {
        val id = 1L
        val post = PostModel(id = id)

        sut.openPostDetail(post)

        verifySuspend {
            itemCache.putPost(post)
        }
        verify {
            navigationCoordinator.push(Destination.PostDetail(id))
        }
    }

    @Test
    fun `when open reply then navigates accordingly`() = runTest {
        val id = 1L
        val post = PostModel(id = id)

        sut.openReply(originalPost = post)

        verify {
            navigationCoordinator.push(Destination.CreateComment(originalPostId = id))
        }
    }

    @Test
    fun `when open settings then navigates accordingly`() = runTest {
        sut.openSettings()

        verify {
            navigationCoordinator.push(Destination.Settings)
        }
    }

    @Test
    fun `when open user detail then navigates accordingly`() = runTest {
        val id = 1L
        val user = UserModel(id = id)

        sut.openUserDetail(user)

        verifySuspend {
            itemCache.putUser(user)
        }
        verify {
            navigationCoordinator.push(Destination.UserDetail(id))
        }
    }

    @Test
    fun `when open user tag detail then navigates accordingly`() = runTest {
        val id = 1L

        sut.openUserTagDetail(id)

        verify {
            navigationCoordinator.push(Destination.UserTagDetail(id))
        }
    }

    @Test
    fun `when open user tags then navigates accordingly`() = runTest {
        sut.openUserTags()

        verify {
            navigationCoordinator.push(Destination.UserTags)
        }
    }

    @Test
    fun `when open votes then navigates accordingly`() = runTest {
        sut.openVotes()

        verify {
            navigationCoordinator.push(Destination.FilteredContents(FilteredContentsType.Votes.toInt()))
        }
    }

    @Test
    fun `when open web internal then navigates accordingly`() = runTest {
        val url = "fake-url"

        sut.openWebInternal(url)

        verify {
            navigationCoordinator.push(Destination.WebInternal(url))
        }
    }
}
