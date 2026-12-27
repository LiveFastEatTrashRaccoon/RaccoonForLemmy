package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

import java.time.Period
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.time.toKotlinDuration
import java.time.Duration as JavaDuration

private const val HOURS_PER_DAY = 24
private const val MINUTES_PER_HOUR = 60
private const val SECONDS_PER_MINUTE = 60

actual fun getFormattedDate(
    iso8601Timestamp: String,
    format: String,
): String {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp)
    val formatter = DateTimeFormatter.ofPattern(format)
    return date.format(formatter)
}

internal actual fun getPrettyDate(
    iso8601Timestamp: String,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String {
    val now = ZonedDateTime.now()
    val date = getDateFromIso8601Timestamp(iso8601Timestamp)
    val period = Period.between(date.toLocalDate(), now.toLocalDate())
    val duration = JavaDuration.between(date.toInstant(), now.toInstant()).toKotlinDuration()
    val elapsed =
        ElapsedTimeComponents(
            years = period.years.toLong(),
            months = period.months.toLong(),
            days = period.days.toLong(),
            hours = duration.inWholeHours % HOURS_PER_DAY,
            minutes = duration.inWholeMinutes % MINUTES_PER_HOUR,
            seconds = duration.inWholeSeconds % SECONDS_PER_MINUTE,
        )
    return formatPrettyDate(
        elapsed = elapsed,
        labels = labels,
        finePrecision = finePrecision,
    )
}
