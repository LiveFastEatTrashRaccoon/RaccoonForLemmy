package com.livefast.eattrash.raccoonforlemmy.feature.settings.advanced

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.persistence.data.FabAction
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_fab_action_community
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_fab_action_home
import com.livefast.eattrash.raccoonforlemmy.core.resources.settings_fab_action_post_detail
import org.jetbrains.compose.resources.stringResource

/**
 * Screen whose floating action button can be configured.
 */
sealed interface FabActionTarget {
    data object Home : FabActionTarget

    data object Community : FabActionTarget

    data object PostDetail : FabActionTarget

    companion object {
        val ALL =
            listOf(
                Home,
                Community,
                PostDetail,
            )
    }
}

/** Actions that can be chosen for this screen. */
internal fun FabActionTarget.options(): List<FabAction> = when (this) {
    FabActionTarget.Home -> FabAction.POST_LIST_OPTIONS
    FabActionTarget.Community -> FabAction.POST_LIST_OPTIONS
    FabActionTarget.PostDetail -> FabAction.POST_DETAIL_OPTIONS
}

@Composable
internal fun FabActionTarget.toReadableName(): String = when (this) {
    FabActionTarget.Home -> stringResource(CoreRes.string.settings_fab_action_home)
    FabActionTarget.Community -> stringResource(CoreRes.string.settings_fab_action_community)
    FabActionTarget.PostDetail -> stringResource(CoreRes.string.settings_fab_action_post_detail)
}

/** Action currently chosen for [target]. */
internal fun AdvancedSettingsMviModel.UiState.fabAction(target: FabActionTarget): FabAction = when (target) {
    FabActionTarget.Home -> fabActionHome
    FabActionTarget.Community -> fabActionCommunity
    FabActionTarget.PostDetail -> fabActionPostDetail
}
