package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.repository.utils

import com.livefast.eattrash.raccoonforlemmy.core.api.dto.CommentSortType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListingType.All
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListingType.Local
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListingType.ModeratorView
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListingType.Subscribed
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SearchType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.Active
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.Controversial
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.Hot
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.MostComments
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.New
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.NewComments
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.Old
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.Scaled
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.Top
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopAll
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopDay
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopHour
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopMonth
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopSixHour
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopTwelveHour
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopWeek
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType.TopYear
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.ListingType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SearchResultType
import com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data.SortType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.ListingType as DtoListingType
import com.livefast.eattrash.raccoonforlemmy.core.api.dto.SortType as DtoSortType

private val dtoToSortType: Map<DtoSortType, SortType> =
    mapOf(
        Active to SortType.Active,
        Hot to SortType.Hot,
        New to SortType.New,
        Old to SortType.Old,
        TopDay to SortType.Top.Day,
        TopWeek to SortType.Top.Week,
        TopMonth to SortType.Top.Month,
        TopYear to SortType.Top.Year,
        TopAll to SortType.Top.Generic,
        Top to SortType.Top.Generic,
        MostComments to SortType.MostComments,
        NewComments to SortType.NewComments,
        TopHour to SortType.Top.PastHour,
        TopSixHour to SortType.Top.Past6Hours,
        TopTwelveHour to SortType.Top.Past12Hours,
        Controversial to SortType.Controversial,
        Scaled to SortType.Scaled,
    )

private val sortTypeToDto: Map<SortType, DtoSortType> =
    mapOf(
        SortType.Hot to Hot,
        SortType.MostComments to MostComments,
        SortType.New to New,
        SortType.NewComments to NewComments,
        SortType.Top.All to TopAll,
        SortType.Top.Day to TopDay,
        SortType.Top.Month to TopMonth,
        SortType.Top.Past12Hours to TopTwelveHour,
        SortType.Top.Past6Hours to TopSixHour,
        SortType.Top.PastHour to TopHour,
        SortType.Top.Week to TopWeek,
        SortType.Top.Year to TopYear,
        SortType.Top.Generic to Top,
        SortType.Old to Old,
        SortType.Scaled to Scaled,
        SortType.Controversial to Controversial,
    )

internal fun ListingType.toDto(): DtoListingType = when (this) {
    ListingType.All -> All
    ListingType.Subscribed -> Subscribed
    ListingType.Local -> Local
    ListingType.ModeratorView -> ModeratorView
}

internal fun DtoListingType.toModel(): ListingType = when (this) {
    All -> ListingType.All
    Local -> ListingType.Local
    Subscribed -> ListingType.Subscribed
    ModeratorView -> ListingType.ModeratorView
}

internal fun DtoSortType.toModel(): SortType? = dtoToSortType[this]

internal fun SortType.toDto(): DtoSortType = sortTypeToDto[this] ?: Active

internal fun SortType.toCommentDto(): CommentSortType = when (this) {
    SortType.Hot -> CommentSortType.Hot
    SortType.New -> CommentSortType.New
    SortType.Top.Generic -> CommentSortType.Top
    SortType.Old -> CommentSortType.Old
    SortType.Controversial -> CommentSortType.Controversial
    else -> CommentSortType.New
}

internal fun SearchResultType.toDto(): SearchType = when (this) {
    SearchResultType.All -> SearchType.All
    SearchResultType.Comments -> SearchType.Comments
    SearchResultType.Communities -> SearchType.Communities
    SearchResultType.Posts -> SearchType.Posts
    SearchResultType.Users -> SearchType.Users
    SearchResultType.Urls -> SearchType.Url
}
