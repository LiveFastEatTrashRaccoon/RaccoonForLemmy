package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.all_inclusive
import com.livefast.eattrash.raccoonforlemmy.core.resources.alternate_email
import com.livefast.eattrash.raccoonforlemmy.core.resources.article
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment
import com.livefast.eattrash.raccoonforlemmy.core.resources.create_post_url
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_communities
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_posts
import com.livefast.eattrash.raccoonforlemmy.core.resources.explore_result_type_users
import com.livefast.eattrash.raccoonforlemmy.core.resources.groups
import com.livefast.eattrash.raccoonforlemmy.core.resources.person
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val RESULT_TYPE_ALL = 0
private const val RESULT_TYPE_POSTS = 1
private const val RESULT_TYPE_COMMUNITIES = 2
private const val RESULT_TYPE_USERS = 3
private const val RESULT_TYPE_COMMENTS = 4
private const val RESULT_TYPE_URLS = 5

sealed interface SearchResultType {
    data object All : SearchResultType

    data object Posts : SearchResultType

    data object Comments : SearchResultType

    data object Users : SearchResultType

    data object Communities : SearchResultType

    data object Urls : SearchResultType
}

@Composable
fun SearchResultType.toIcon(): ImageVector = when (this) {
    SearchResultType.All -> vectorResource(CoreRes.drawable.all_inclusive)
    SearchResultType.Comments -> vectorResource(CoreRes.drawable.comment)
    SearchResultType.Communities -> vectorResource(CoreRes.drawable.groups)
    SearchResultType.Posts -> vectorResource(CoreRes.drawable.article)
    SearchResultType.Users -> vectorResource(CoreRes.drawable.person)
    SearchResultType.Urls -> vectorResource(CoreRes.drawable.alternate_email)
}

@Composable
fun SearchResultType.toReadableName(): String = when (this) {
    SearchResultType.All -> stringResource(CoreRes.string.explore_result_type_all)
    SearchResultType.Comments -> stringResource(CoreRes.string.explore_result_type_comments)
    SearchResultType.Communities -> stringResource(CoreRes.string.explore_result_type_communities)
    SearchResultType.Posts -> stringResource(CoreRes.string.explore_result_type_posts)
    SearchResultType.Users -> stringResource(CoreRes.string.explore_result_type_users)
    SearchResultType.Urls -> stringResource(CoreRes.string.create_post_url)
}

fun SearchResultType.toInt(): Int = when (this) {
    SearchResultType.Posts -> RESULT_TYPE_POSTS
    SearchResultType.Communities -> RESULT_TYPE_COMMUNITIES
    SearchResultType.Users -> RESULT_TYPE_USERS
    SearchResultType.Comments -> RESULT_TYPE_COMMENTS
    SearchResultType.Urls -> RESULT_TYPE_URLS
    else -> RESULT_TYPE_ALL
}

fun Int.toSearchResultType(): SearchResultType = when (this) {
    RESULT_TYPE_POSTS -> SearchResultType.Posts
    RESULT_TYPE_COMMUNITIES -> SearchResultType.Communities
    RESULT_TYPE_USERS -> SearchResultType.Users
    RESULT_TYPE_COMMENTS -> SearchResultType.Comments
    RESULT_TYPE_URLS -> SearchResultType.Urls
    else -> SearchResultType.All
}
