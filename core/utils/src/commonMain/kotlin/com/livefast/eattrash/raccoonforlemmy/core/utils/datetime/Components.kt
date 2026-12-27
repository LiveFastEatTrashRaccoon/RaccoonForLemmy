package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

internal data class PrettyDateLabels(
    val year: String,
    val month: String,
    val day: String,
    val hour: String,
    val minute: String,
    val second: String,
)

internal data class ElapsedTimeComponents(
    val years: Long,
    val months: Long,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
)
