package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.book
import com.livefast.eattrash.raccoonforlemmy.core.resources.cottage
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_listing_type_all
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_listing_type_local
import com.livefast.eattrash.raccoonforlemmy.core.resources.home_listing_type_subscribed
import com.livefast.eattrash.raccoonforlemmy.core.resources.public
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface ListingType {
    data object All : ListingType

    data object Subscribed : ListingType

    data object Local : ListingType

    data object ModeratorView : ListingType
}

fun ListingType.toInt() = when (this) {
    ListingType.All -> 2
    ListingType.Subscribed -> 1
    else -> 0
}

fun Int.toListingType() = when (this) {
    1 -> ListingType.Subscribed
    2 -> ListingType.All
    else -> ListingType.Local
}

@Composable
fun ListingType.toIcon() = when (this) {
    ListingType.Local -> vectorResource(CoreRes.drawable.cottage)
    ListingType.Subscribed -> vectorResource(CoreRes.drawable.book)
    else -> vectorResource(CoreRes.drawable.public)
}

@Composable
fun ListingType.toReadableName(): String = when (this) {
    ListingType.All -> stringResource(CoreRes.string.home_listing_type_all)
    ListingType.Local -> stringResource(CoreRes.string.home_listing_type_local)
    ListingType.Subscribed -> stringResource(CoreRes.string.home_listing_type_subscribed)
    else -> ""
}
