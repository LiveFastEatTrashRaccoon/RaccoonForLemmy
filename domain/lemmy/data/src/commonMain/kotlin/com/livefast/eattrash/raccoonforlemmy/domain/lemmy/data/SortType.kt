package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.comment
import com.livefast.eattrash.raccoonforlemmy.core.resources.elderly_woman
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_listing_type_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_active
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_controversial
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_hot
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_most_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_new
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_new_comments
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_old
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_scaled
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_12_hours
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_12_hours_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_6_hours
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_6_hours_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_day
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_day_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_hour
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_hour_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_month
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_month_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_week
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_week_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_year
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_sort_type_top_year_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.local_fire_department
import com.livefast.eattrash.raccoonforlemmy.core.resources.mark_chat_unread
import com.livefast.eattrash.raccoonforlemmy.core.resources.rocket_launch
import com.livefast.eattrash.raccoonforlemmy.core.resources.scale
import com.livefast.eattrash.raccoonforlemmy.core.resources.thunderstorm
import com.livefast.eattrash.raccoonforlemmy.core.resources.trending_up
import com.livefast.eattrash.raccoonforlemmy.core.resources.workspace_premium
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface SortType {
    data object Active : SortType

    data object Hot : SortType

    data object New : SortType

    data object MostComments : SortType

    data object NewComments : SortType

    data object Old : SortType

    sealed interface Top : SortType {
        data object Generic : Top

        data object PastHour : Top

        data object Past6Hours : Top

        data object Past12Hours : Top

        data object Day : Top

        data object Week : Top

        data object Month : Top

        data object Year : Top

        data object All : Top
    }

    data object Controversial : SortType

    data object Scaled : SortType
}

fun SortType.toInt() = when (this) {
    SortType.Hot -> 1
    SortType.MostComments -> 2
    SortType.New -> 3
    SortType.NewComments -> 4
    SortType.Top.Day -> 5
    SortType.Top.Generic -> 6
    SortType.Top.Month -> 7
    SortType.Top.Past12Hours -> 8
    SortType.Top.Past6Hours -> 9
    SortType.Top.PastHour -> 10
    SortType.Top.Week -> 11
    SortType.Top.Year -> 12
    SortType.Old -> 13
    SortType.Controversial -> 14
    SortType.Scaled -> 15
    else -> 0
}

fun Int.toSortType() = when (this) {
    1 -> SortType.Hot
    2 -> SortType.MostComments
    3 -> SortType.New
    4 -> SortType.NewComments
    5 -> SortType.Top.Day
    6 -> SortType.Top.Generic
    7 -> SortType.Top.Month
    8 -> SortType.Top.Past12Hours
    9 -> SortType.Top.Past6Hours
    10 -> SortType.Top.PastHour
    11 -> SortType.Top.Week
    12 -> SortType.Top.Year
    13 -> SortType.Old
    14 -> SortType.Controversial
    15 -> SortType.Scaled
    else -> SortType.Active
}

@Composable
fun SortType.toIcon(): ImageVector = when (this) {
    SortType.Active -> vectorResource(CoreRes.drawable.rocket_launch)
    SortType.Hot -> vectorResource(CoreRes.drawable.local_fire_department)
    SortType.MostComments -> vectorResource(CoreRes.drawable.comment)
    SortType.New -> vectorResource(CoreRes.drawable.trending_up)
    SortType.NewComments -> vectorResource(CoreRes.drawable.mark_chat_unread)
    SortType.Old -> vectorResource(CoreRes.drawable.elderly_woman)
    SortType.Controversial -> vectorResource(CoreRes.drawable.thunderstorm)
    SortType.Scaled -> vectorResource(CoreRes.drawable.scale)
    else -> vectorResource(CoreRes.drawable.workspace_premium)
}

@Composable
fun SortType.toReadableName(): String = when (this) {
    SortType.Active -> stringResource(CoreRes.string.home_sort_type_active)
    SortType.Hot -> stringResource(CoreRes.string.home_sort_type_hot)
    SortType.MostComments -> stringResource(CoreRes.string.home_sort_type_most_comments)
    SortType.New -> stringResource(CoreRes.string.home_sort_type_new)
    SortType.NewComments -> stringResource(CoreRes.string.home_sort_type_new_comments)
    SortType.Top.All -> stringResource(CoreRes.string.home_listing_type_all)
    SortType.Top.Day -> stringResource(CoreRes.string.home_sort_type_top_day)
    SortType.Top.Month -> stringResource(CoreRes.string.home_sort_type_top_month)
    SortType.Top.Past12Hours -> stringResource(CoreRes.string.home_sort_type_top_12_hours)
    SortType.Top.Past6Hours -> stringResource(CoreRes.string.home_sort_type_top_6_hours)
    SortType.Top.PastHour -> stringResource(CoreRes.string.home_sort_type_top_hour)
    SortType.Top.Week -> stringResource(CoreRes.string.home_sort_type_top_week)
    SortType.Top.Year -> stringResource(CoreRes.string.home_sort_type_top_year)
    SortType.Old -> stringResource(CoreRes.string.home_sort_type_old)
    SortType.Controversial -> stringResource(CoreRes.string.home_sort_type_controversial)
    SortType.Scaled -> stringResource(CoreRes.string.home_sort_type_scaled)
    else -> stringResource(CoreRes.string.home_sort_type_top)
}

@Composable
fun SortType?.getAdditionalLabel(): String = when (this) {
    SortType.Top.Day -> stringResource(CoreRes.string.home_sort_type_top_day_short)
    SortType.Top.Month -> stringResource(CoreRes.string.home_sort_type_top_month_short)
    SortType.Top.Past12Hours -> stringResource(CoreRes.string.home_sort_type_top_12_hours_short)
    SortType.Top.Past6Hours -> stringResource(CoreRes.string.home_sort_type_top_6_hours_short)
    SortType.Top.PastHour -> stringResource(CoreRes.string.home_sort_type_top_hour_short)
    SortType.Top.Week -> stringResource(CoreRes.string.home_sort_type_top_week_short)
    SortType.Top.Year -> stringResource(CoreRes.string.home_sort_type_top_year_short)
    else -> ""
}
