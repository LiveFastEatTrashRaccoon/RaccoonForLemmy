package com.livefast.eattrash.raccoonforlemmy.unit.licences.models

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.api
import com.livefast.eattrash.raccoonforlemmy.core.resources.palette
import org.jetbrains.compose.resources.vectorResource

sealed interface LicenceItemType {
    data object Library : LicenceItemType

    data object Resource : LicenceItemType
}

@Composable
internal fun LicenceItemType.toIcon(): ImageVector = when (this) {
    LicenceItemType.Library -> vectorResource(CoreRes.drawable.api)
    LicenceItemType.Resource -> vectorResource(CoreRes.drawable.palette)
}
