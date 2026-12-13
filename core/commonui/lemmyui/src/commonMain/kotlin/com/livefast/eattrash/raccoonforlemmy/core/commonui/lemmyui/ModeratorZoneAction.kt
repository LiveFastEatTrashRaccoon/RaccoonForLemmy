package com.livefast.eattrash.raccoonforlemmy.core.commonui.lemmyui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.list_alt
import com.livefast.eattrash.raccoonforlemmy.core.resources.moderator_zone_action_contents
import com.livefast.eattrash.raccoonforlemmy.core.resources.modlog_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.report
import com.livefast.eattrash.raccoonforlemmy.core.resources.report_list_title
import com.livefast.eattrash.raccoonforlemmy.core.resources.shield
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface ModeratorZoneAction {
    data object GlobalModLog : ModeratorZoneAction

    data object GlobalReports : ModeratorZoneAction

    data object ModeratedContents : ModeratorZoneAction
}

@Composable
fun ModeratorZoneAction.toReadableName(): String = when (this) {
    ModeratorZoneAction.GlobalModLog -> stringResource(CoreRes.string.modlog_title)
    ModeratorZoneAction.GlobalReports -> stringResource(CoreRes.string.report_list_title)
    ModeratorZoneAction.ModeratedContents -> stringResource(CoreRes.string.moderator_zone_action_contents)
}

@Composable
fun ModeratorZoneAction.toIcon(): ImageVector = when (this) {
    ModeratorZoneAction.GlobalModLog -> vectorResource(CoreRes.drawable.list_alt)
    ModeratorZoneAction.GlobalReports -> vectorResource(CoreRes.drawable.report)
    ModeratorZoneAction.ModeratedContents -> vectorResource(CoreRes.drawable.shield)
}
