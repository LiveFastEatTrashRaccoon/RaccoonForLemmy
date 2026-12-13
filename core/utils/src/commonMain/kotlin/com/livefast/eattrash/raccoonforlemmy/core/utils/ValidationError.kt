package com.livefast.eattrash.raccoonforlemmy.core.utils

import androidx.compose.runtime.Composable
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_invalid_field
import com.livefast.eattrash.raccoonforlemmy.core.resources.message_missing_field
import org.jetbrains.compose.resources.stringResource

sealed interface ValidationError {
    data object InvalidField : ValidationError

    data object MissingField : ValidationError
}

@Composable
fun ValidationError.toReadableMessage(): String =
    when (this) {
        ValidationError.InvalidField -> stringResource(CoreRes.string.message_invalid_field)
        ValidationError.MissingField -> stringResource(CoreRes.string.message_missing_field)
    }
