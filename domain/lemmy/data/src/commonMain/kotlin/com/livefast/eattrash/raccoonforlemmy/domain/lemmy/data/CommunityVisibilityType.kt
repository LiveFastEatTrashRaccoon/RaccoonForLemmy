package com.livefast.eattrash.raccoonforlemmy.domain.lemmy.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_visibility_local_only
import com.livefast.eattrash.raccoonforlemmy.core.resources.community_visibility_public
import com.livefast.eattrash.raccoonforlemmy.core.resources.cottage
import com.livefast.eattrash.raccoonforlemmy.core.resources.public
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

sealed interface CommunityVisibilityType {
    data object Public : CommunityVisibilityType

    data object LocalOnly : CommunityVisibilityType
}

@Composable
fun CommunityVisibilityType.toIcon(): ImageVector = when (this) {
    CommunityVisibilityType.LocalOnly -> vectorResource(CoreRes.drawable.cottage)
    else -> vectorResource(CoreRes.drawable.public)
}

@Composable
fun CommunityVisibilityType.toReadableName(): String = when (this) {
    CommunityVisibilityType.LocalOnly -> stringResource(CoreRes.string.community_visibility_local_only)
    else -> stringResource(CoreRes.string.community_visibility_public)
}
