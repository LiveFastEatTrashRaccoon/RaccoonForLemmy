package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

expect fun getFormattedDate(
    iso8601Timestamp: String,
    format: String,
): String

internal expect fun getPrettyDate(
    iso8601Timestamp: String,
    labels: PrettyDateLabels,
    finePrecision: Boolean = true,
): String
