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
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

private const val SORT_TYPE_ACTIVE = 0
private const val SORT_TYPE_HOT = 1
private const val SORT_TYPE_MOST_COMMENTS = 2
private const val SORT_TYPE_NEW = 3
private const val SORT_TYPE_NEW_COMMENTS = 4
private const val SORT_TYPE_TOP_DAY = 5
private const val SORT_TYPE_TOP_GENERIC = 6
private const val SORT_TYPE_TOP_MONTH = 7
private const val SORT_TYPE_TOP_PAST_12_HOURS = 8
private const val SORT_TYPE_TOP_PAST_6_HOURS = 9
private const val SORT_TYPE_TOP_PAST_HOUR = 10
private const val SORT_TYPE_TOP_WEEK = 11
private const val SORT_TYPE_TOP_YEAR = 12
private const val SORT_TYPE_OLD = 13
private const val SORT_TYPE_CONTROVERSIAL = 14
private const val SORT_TYPE_SCALED = 15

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

private val sortTypeToInt: Map<SortType, Int> by lazy {
    mapOf(
        SortType.Hot to SORT_TYPE_HOT,
        SortType.MostComments to SORT_TYPE_MOST_COMMENTS,
        SortType.New to SORT_TYPE_NEW,
        SortType.NewComments to SORT_TYPE_NEW_COMMENTS,
        SortType.Top.Day to SORT_TYPE_TOP_DAY,
        SortType.Top.Generic to SORT_TYPE_TOP_GENERIC,
        SortType.Top.Month to SORT_TYPE_TOP_MONTH,
        SortType.Top.Past12Hours to SORT_TYPE_TOP_PAST_12_HOURS,
        SortType.Top.Past6Hours to SORT_TYPE_TOP_PAST_6_HOURS,
        SortType.Top.PastHour to SORT_TYPE_TOP_PAST_HOUR,
        SortType.Top.Week to SORT_TYPE_TOP_WEEK,
        SortType.Top.Year to SORT_TYPE_TOP_YEAR,
        SortType.Old to SORT_TYPE_OLD,
        SortType.Controversial to SORT_TYPE_CONTROVERSIAL,
        SortType.Scaled to SORT_TYPE_SCALED,
    )
}

private val intToSortType: Map<Int, SortType> by lazy {
    sortTypeToInt.entries.associate { it.value to it.key }
}

private val sortTypeNameResources: Map<SortType, StringResource> by lazy {
    mapOf(
        SortType.Active to CoreRes.string.home_sort_type_active,
        SortType.Hot to CoreRes.string.home_sort_type_hot,
        SortType.MostComments to CoreRes.string.home_sort_type_most_comments,
        SortType.New to CoreRes.string.home_sort_type_new,
        SortType.NewComments to CoreRes.string.home_sort_type_new_comments,
        SortType.Top.All to CoreRes.string.home_listing_type_all,
        SortType.Top.Day to CoreRes.string.home_sort_type_top_day,
        SortType.Top.Month to CoreRes.string.home_sort_type_top_month,
        SortType.Top.Past12Hours to CoreRes.string.home_sort_type_top_12_hours,
        SortType.Top.Past6Hours to CoreRes.string.home_sort_type_top_6_hours,
        SortType.Top.PastHour to CoreRes.string.home_sort_type_top_hour,
        SortType.Top.Week to CoreRes.string.home_sort_type_top_week,
        SortType.Top.Year to CoreRes.string.home_sort_type_top_year,
        SortType.Old to CoreRes.string.home_sort_type_old,
        SortType.Controversial to CoreRes.string.home_sort_type_controversial,
        SortType.Scaled to CoreRes.string.home_sort_type_scaled,
    )
}

fun SortType.toInt(): Int = sortTypeToInt[this] ?: SORT_TYPE_ACTIVE

fun Int.toSortType(): SortType = intToSortType[this] ?: SortType.Active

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
fun SortType.toReadableName(): String = stringResource(sortTypeNameResources[this] ?: CoreRes.string.home_sort_type_top)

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
