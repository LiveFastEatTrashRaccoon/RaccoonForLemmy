package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Comment
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReplyView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentReportView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PersonMentionView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.Post
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostReportView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PostView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.PrivateMessageView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SiteMetadata
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.CommentReportModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.MetadataModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PersonMentionModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PostReportModel
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.PrivateMessageModel

internal fun PostView.toModel() = post.toModel().copy(
    score = counts.score,
    upvotes = counts.upvotes,
    downvotes = counts.downvotes,
    comments = counts.comments,
    unreadComments = unreadComments,
    community = community.toModel(),
    creator = creator.toModel(),
    saved = saved,
    myVote = myVote ?: 0,
    read = read,
)

internal fun Post.toModel() = PostModel(
    id = id,
    originalUrl = apId,
    title = name,
    text = body.orEmpty(),
    thumbnailUrl = thumbnailUrl.orEmpty(),
    url = url,
    publishDate = published,
    updateDate = updated,
    nsfw = nsfw,
    featuredCommunity = featuredCommunity,
    featuredLocal = featuredLocal,
    removed = removed,
    deleted = deleted,
    locked = locked,
    languageId = languageId,
)

internal fun CommentView.toModel() = comment.toModel().copy(
    postTitle = post.name,
    community = community.toModel(),
    creator = creator.toModel(),
    score = counts.score,
    upvotes = counts.upvotes,
    downvotes = counts.downvotes,
    saved = saved,
    myVote = myVote ?: 0,
    comments = counts.childCount,
)

internal fun Comment.toModel() = CommentModel(
    id = id,
    text = content,
    publishDate = published,
    updateDate = updated,
    postId = postId,
    path = path,
    distinguished = distinguished,
    removed = removed,
    deleted = deleted,
    languageId = languageId,
    originalUrl = apId,
)

internal fun PersonMentionView.toModel() = PersonMentionModel(
    id = personMention.id,
    read = personMention.read,
    post =
    post.toModel().copy(
        score = counts.score,
        upvotes = counts.upvotes,
        downvotes = counts.downvotes,
        community = community.toModel(),
        creator = creator.toModel(),
        saved = saved,
        myVote = myVote ?: 0,
    ),
    comment =
    comment.toModel().copy(
        community = community.toModel(),
    ),
    creator = creator.toModel(),
    community = community.toModel(),
    score = counts.score,
    myVote = myVote ?: 0,
    saved = saved,
    publishDate = personMention.published,
    upvotes = counts.upvotes,
    downvotes = counts.downvotes,
)

internal fun CommentReplyView.toModel() = PersonMentionModel(
    id = commentReply.id,
    read = commentReply.read,
    post =
    post.toModel().copy(
        score = counts.score,
        upvotes = counts.upvotes,
        downvotes = counts.downvotes,
        community = community.toModel(),
        saved = saved,
        myVote = myVote ?: 0,
    ),
    comment =
    comment.toModel().copy(
        score = counts.score,
        upvotes = counts.upvotes,
        downvotes = counts.downvotes,
        community = community.toModel(),
        saved = saved,
        myVote = myVote ?: 0,
    ),
    creator = creator.toModel(),
    community = community.toModel(),
    score = counts.score,
    myVote = myVote ?: 0,
    saved = saved,
    publishDate = commentReply.published,
    upvotes = counts.upvotes,
    downvotes = counts.downvotes,
)

internal fun PrivateMessageView.toModel() = PrivateMessageModel(
    id = privateMessage.id,
    content = privateMessage.content,
    creator = creator.toModel(),
    recipient = recipient.toModel(),
    publishDate = privateMessage.published,
    updateDate = privateMessage.updated,
    read = privateMessage.read,
)

internal fun PostReportView.toModel() = PostReportModel(
    id = postReport.id,
    postId = post.id,
    reason = postReport.reason,
    creator = creator.toModel(),
    publishDate = postReport.published,
    resolved = postReport.resolved,
    resolver = resolver?.toModel(),
    originalText = postReport.originalPostBody,
    originalTitle = postReport.originalPostName,
    originalUrl = postReport.originalPostUrl,
    thumbnailUrl = post.thumbnailUrl,
    updateDate = postReport.updated,
)

internal fun CommentReportView.toModel() = CommentReportModel(
    id = commentReport.id,
    postId = comment.postId,
    commentId = comment.id,
    reason = commentReport.reason,
    creator = creator.toModel(),
    publishDate = commentReport.published,
    resolved = commentReport.resolved,
    resolver = resolver?.toModel(),
    originalText = commentReport.originalCommentText,
    updateDate = commentReport.updated,
)

internal fun SiteMetadata.toModel() = MetadataModel(
    title = title.orEmpty(),
    description = description.orEmpty(),
)
