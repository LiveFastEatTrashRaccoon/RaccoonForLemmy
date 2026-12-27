package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

expect fun epochMillis(): Long

expect fun Long.toIso8601Timestamp(): String?

expect fun String.toTimestamp(): Long
