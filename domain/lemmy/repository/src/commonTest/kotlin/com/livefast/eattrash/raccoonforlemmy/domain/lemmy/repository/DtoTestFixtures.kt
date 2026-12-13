package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Comment
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentAggregates
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReply
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReplyResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReplyView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReport
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReportResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReportView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Community
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommunityAggregates
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommunityBlockView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommunityModeratorView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommunityResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommunityView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Instance
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.InstanceBlockView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListingType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalImage
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalImageView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalSite
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalUser
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.LocalUserView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModRemoveComment
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModRemoveCommentView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModRemovePost
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ModRemovePostView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Person
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonAggregates
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonBlockView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonMention
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonMentionResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonMentionView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Post
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostAggregates
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostReport
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostReportResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostReportView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PrivateMessage
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PrivateMessageResponse
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PrivateMessageView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.RegistrationMode
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Site
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SiteAggregates
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SiteView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SubscribedType

internal fun fakePerson(id: Long = 1L, name: String = "user", bio: String? = null) = Person(
    id = id,
    name = name,
    bio = bio,
    banned = false,
    deleted = false,
    instanceId = 1L,
    local = true,
    published = "",
)

internal fun fakePersonAggregates(personId: Long = 1L) = PersonAggregates(
    personId = personId,
    postCount = 0,
    commentCount = 0,
)

internal fun fakePersonView(person: Person = fakePerson()) = PersonView(
    person = person,
    counts = fakePersonAggregates(person.id),
)

internal fun fakeLocalUser(id: Long = 1L, personId: Long = 1L) = LocalUser(
    id = id,
    personId = personId,
)

internal fun fakeLocalUserView(
    person: Person = fakePerson(),
    localUser: LocalUser? = fakeLocalUser(personId = person.id),
) = LocalUserView(
    localUser = localUser,
    person = person,
    counts = fakePersonAggregates(person.id),
)

internal fun fakeCommunity(id: Long = 1L, name: String = "community", title: String = "Community") = Community(
    id = id,
    name = name,
    title = title,
    removed = false,
    published = "",
    deleted = false,
    nsfw = false,
    local = true,
    hidden = false,
    postingRestrictedToMods = false,
    instanceId = 1L,
)

internal fun fakeCommunityAggregates(communityId: Long = 1L) = CommunityAggregates(
    communityId = communityId,
    subscribers = 0,
    posts = 0,
    comments = 0,
    published = "",
    usersActiveDay = 0,
    usersActiveWeek = 0,
    usersActiveMonth = 0,
    usersActiveHalfYear = 0,
)

internal fun fakeCommunityView(community: Community = fakeCommunity()) = CommunityView(
    community = community,
    subscribed = SubscribedType.NotSubscribed,
    blocked = false,
    counts = fakeCommunityAggregates(community.id),
)

internal fun fakeCommunityResponse(communityView: CommunityView = fakeCommunityView()) = CommunityResponse(
    communityView = communityView,
    discussionLanguages = emptyList(),
)

internal fun fakeCommunityModeratorView(community: Community = fakeCommunity(), moderator: Person = fakePerson()) =
    CommunityModeratorView(
        community = community,
        moderator = moderator,
    )

internal fun fakeInstance(id: Long = 1L, domain: String = "feddit.it") = Instance(
    id = id,
    domain = domain,
    published = "",
)

internal fun fakePersonBlockView(targetId: Long = 1L) = PersonBlockView(
    person = fakePerson(),
    target = fakePerson(id = targetId),
)

internal fun fakeCommunityBlockView(communityId: Long = 1L) = CommunityBlockView(
    person = fakePerson(),
    community = fakeCommunity(id = communityId),
)

internal fun fakeInstanceBlockView(instanceId: Long = 1L) = InstanceBlockView(
    person = fakePerson(),
    instance = fakeInstance(id = instanceId),
)

internal fun fakePost(id: Long = 1L, name: String = "post") = Post(
    id = id,
    name = name,
    creatorId = 1L,
    communityId = 1L,
    removed = false,
    locked = false,
    published = "",
    deleted = false,
    nsfw = false,
    apId = "",
    local = true,
    languageId = 0L,
    featuredCommunity = false,
    featuredLocal = false,
)

internal fun fakePostAggregates(postId: Long = 1L) = PostAggregates(
    postId = postId,
    comments = 0,
    score = 0,
    upvotes = 0,
    downvotes = 0,
    published = "",
)

internal fun fakePostView(
    post: Post = fakePost(),
    creator: Person = fakePerson(),
    community: Community = fakeCommunity(),
) = PostView(
    post = post,
    creator = creator,
    community = community,
    creatorBannedFromCommunity = false,
    counts = fakePostAggregates(post.id),
    subscribed = SubscribedType.NotSubscribed,
    saved = false,
    read = false,
    creatorBlocked = false,
)

internal fun fakePostResponse(postView: PostView = fakePostView()) = PostResponse(postView = postView)

internal fun fakePostReportView(id: Long = 1L) = PostReportView(
    postReport =
    PostReport(
        id = id,
        creatorId = 1L,
        postId = 1L,
        originalPostName = "post",
        reason = "reason",
        resolved = false,
        published = "",
    ),
    post = fakePost(),
    community = fakeCommunity(),
    creator = fakePerson(),
    postCreator = fakePerson(),
    creatorBannedFromCommunity = false,
    counts = fakePostAggregates(),
)

internal fun fakePostReportResponse(id: Long = 1L) = PostReportResponse(
    postReportView = fakePostReportView(id = id),
)

internal fun fakeComment(id: Long = 1L, content: String = "comment") = Comment(
    id = id,
    creatorId = 1L,
    postId = 1L,
    content = content,
    removed = false,
    published = "",
    deleted = false,
    apId = "",
    local = true,
    path = "0.$id",
    distinguished = false,
    languageId = 0L,
)

internal fun fakeCommentAggregates(commentId: Long = 1L) = CommentAggregates(
    commentId = commentId,
    score = 0,
    upvotes = 0,
    downvotes = 0,
    published = "",
    childCount = 0,
)

internal fun fakeCommentView(
    comment: Comment = fakeComment(),
    creator: Person = fakePerson(),
    post: Post = fakePost(),
    community: Community = fakeCommunity(),
) = CommentView(
    comment = comment,
    creator = creator,
    post = post,
    community = community,
    counts = fakeCommentAggregates(comment.id),
    creatorBannedFromCommunity = false,
    subscribed = SubscribedType.NotSubscribed,
    saved = false,
    creatorBlocked = false,
)

internal fun fakeCommentResponse(commentView: CommentView = fakeCommentView()) = CommentResponse(
    commentView = commentView,
    recipientIds = emptyList(),
)

internal fun fakeCommentReportView(id: Long = 1L) = CommentReportView(
    commentReport =
    CommentReport(
        id = id,
        creatorId = 1L,
        commentId = 1L,
        originalCommentText = "comment",
        reason = "reason",
        resolved = false,
        published = "",
    ),
    comment = fakeComment(),
    post = fakePost(),
    community = fakeCommunity(),
    creator = fakePerson(),
    commentCreator = fakePerson(),
    counts = fakeCommentAggregates(),
    creatorBannedFromCommunity = false,
)

internal fun fakeCommentReportResponse(id: Long = 1L) = CommentReportResponse(
    commentReportView = fakeCommentReportView(id = id),
)

internal fun fakeCommentReplyView(id: Long = 1L) = CommentReplyView(
    commentReply =
    CommentReply(
        id = id,
        recipientId = 1L,
        commentId = 1L,
        read = false,
        published = "",
    ),
    comment = fakeComment(),
    creator = fakePerson(),
    post = fakePost(),
    community = fakeCommunity(),
    recipient = fakePerson(),
    counts = fakeCommentAggregates(),
    creatorBannedFromCommunity = false,
    subscribed = SubscribedType.NotSubscribed,
    saved = false,
    creatorBlocked = false,
)

internal fun fakeCommentReplyResponse(id: Long = 1L) = CommentReplyResponse(
    commentReplyView = fakeCommentReplyView(id = id),
)

internal fun fakePersonMentionView(id: Long = 1L) = PersonMentionView(
    personMention =
    PersonMention(
        id = id,
        recipientId = 1L,
        commentId = 1L,
        read = false,
        published = "",
    ),
    comment = fakeComment(),
    creator = fakePerson(),
    post = fakePost(),
    community = fakeCommunity(),
    recipient = fakePerson(),
    counts = fakeCommentAggregates(),
    creatorBannedFromCommunity = false,
    subscribed = SubscribedType.NotSubscribed,
    saved = false,
    creatorBlocked = false,
)

internal fun fakePersonMentionResponse(id: Long = 1L) = PersonMentionResponse(
    personMentionView = fakePersonMentionView(id = id),
)

internal fun fakePrivateMessage(id: Long = 1L, creatorId: Long = 1L, content: String = "message") = PrivateMessage(
    id = id,
    creatorId = creatorId,
    recipientId = 2L,
    content = content,
    deleted = false,
    read = false,
    published = "",
    apId = "",
    local = true,
)

internal fun fakePrivateMessageView(id: Long = 1L, creatorId: Long = 1L, content: String = "message") =
    PrivateMessageView(
        privateMessage = fakePrivateMessage(id = id, creatorId = creatorId, content = content),
        creator = fakePerson(id = creatorId),
        recipient = fakePerson(id = 2L),
    )

internal fun fakePrivateMessageResponse(id: Long = 1L, content: String = "message") = PrivateMessageResponse(
    privateMessageView = fakePrivateMessageView(id = id, content = content),
)

internal fun fakeSiteView(communityCreationAdminOnly: Boolean = false, enableDownvotes: Boolean = true) = SiteView(
    site =
    Site(
        id = 1L,
        name = "site",
        published = "",
        lastRefreshedAt = "",
        inboxUrl = "",
        publicKey = "",
        instanceId = 1L,
    ),
    localSite =
    LocalSite(
        id = 1L,
        siteId = 1L,
        siteSetup = true,
        enableDownvotes = enableDownvotes,
        communityCreationAdminOnly = communityCreationAdminOnly,
        requireEmailVerification = false,
        privateInstance = false,
        defaultTheme = "",
        defaultPostListingType = ListingType.All,
        hideModlogModNames = false,
        applicationEmailAdmins = false,
        actorNameMaxLength = 20,
        federationEnabled = true,
        captchaEnabled = false,
        captchaDifficulty = "",
        published = "",
        registrationMode = RegistrationMode.Open,
        reportsEmailAdmins = false,
    ),
    localSiteRateLimit = null,
    counts =
    SiteAggregates(
        siteOd = 1L,
        users = 0,
        posts = 0,
        comments = 0,
        communities = 0,
        usersActiveDay = 0,
        usersActiveWeek = 0,
        usersActiveMonth = 0,
        usersActiveHalfYear = 0,
    ),
)

internal fun fakeLocalImageView(alias: String = "fake-alias") = LocalImageView(
    localImage =
    LocalImage(
        pictrsAlias = alias,
        pictrsDeleteToken = "delete-token",
        published = "",
    ),
    person = fakePerson(),
)

internal fun fakeModRemoveCommentView() = ModRemoveCommentView(
    comment = fakeComment(),
    commenter = fakePerson(),
    post = fakePost(),
    community = fakeCommunity(),
    modRemoveComment = ModRemoveComment(id = 1L, removed = true),
)

internal fun fakeModRemovePostView() = ModRemovePostView(
    community = fakeCommunity(),
    post = fakePost(),
    modRemovePost = ModRemovePost(id = 1L, removed = true),
)
