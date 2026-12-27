package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

import androidx.compose.runtime.Composable
import kotlin.math.round
import kotlin.time.Duration
import com.livefast.eattrash.raccoonforlemmy.core.resources.CoreRes
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_hour_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_minute_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.post_second_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_day_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_month_short
import com.livefast.eattrash.raccoonforlemmy.core.resources.profile_year_short
import org.jetbrains.compose.resources.stringResource

@Composable
fun String.prettifyDate(): String {
    if (isEmpty()) {
        return ""
    }
    val normalizedTimestamp = if (endsWith("Z")) this else "${this}Z"
    val labels =
        PrettyDateLabels(
            year = stringResource(CoreRes.string.profile_year_short),
            month = stringResource(CoreRes.string.profile_month_short),
            day = stringResource(CoreRes.string.profile_day_short),
            hour = stringResource(CoreRes.string.post_hour_short),
            minute = stringResource(CoreRes.string.post_minute_short),
            second = stringResource(CoreRes.string.post_second_short),
        )
    return getPrettyDate(
        iso8601Timestamp = normalizedTimestamp,
        labels = labels,
    )
}

internal fun formatPrettyDate(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String =
    when {
        elapsed.years >= 1 -> formatElapsedYears(elapsed, labels, finePrecision)
        elapsed.months >= 1 -> formatElapsedMonths(elapsed, labels, finePrecision)
        elapsed.days >= 1 -> formatElapsedDays(elapsed, labels, finePrecision)
        elapsed.hours >= 1 -> " ${elapsed.hours}${labels.hour}"
        elapsed.minutes >= 1 -> " ${elapsed.minutes}${labels.minute}"
        else -> " ${elapsed.seconds}${labels.second}"
    }

private fun formatElapsedYears(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String =
    buildString {
        append("${elapsed.years}${labels.year}")
        if (finePrecision) {
            if (elapsed.months > 0) {
                append(" ${elapsed.months}${labels.month}")
            }
            if (elapsed.days > 0) {
                append(" ${elapsed.days}${labels.day}")
            }
        }
    }

private fun formatElapsedMonths(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String =
    buildString {
        append("${elapsed.months}${labels.month}")
        if (finePrecision && elapsed.days > 0) {
            append(" ${elapsed.days}${labels.day}")
        }
    }

private fun formatElapsedDays(
    elapsed: ElapsedTimeComponents,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String =
    buildString {
        append("${elapsed.days}${labels.day}")
        if (finePrecision && (elapsed.hours > 0 || elapsed.minutes > 0)) {
            append(" ${elapsed.hours}${labels.hour}")
        }
    }

fun Duration.getPrettyDuration(
    secondsLabel: String,
    minutesLabel: String,
    hoursLabel: String,
    daysLabel: String,
    finePrecision: Boolean = true,
): String =
    when {
        inWholeDays > 0 ->
            buildString {
                append(inWholeDays)
                append(daysLabel)
                val remainderHours = inWholeHours % 24
                val remainderMinutes = inWholeMinutes % 60
                val remainderSeconds = inWholeSeconds % 60
                if (remainderHours > 0) {
                    append(" ")
                    append(remainderHours)
                    append(hoursLabel)
                }
                if (finePrecision) {
                    if (remainderMinutes > 0) {
                        append(" ")
                        append(remainderMinutes)
                        append(minutesLabel)
                    }
                    if (remainderSeconds > 0) {
                        append(" ")
                        append(remainderSeconds)
                        append(secondsLabel)
                    }
                }
            }

        inWholeHours > 0 ->
            buildString {
                append(inWholeHours)
                append(hoursLabel)
                val remainderMinutes = inWholeMinutes % 60
                val remainderSeconds = inWholeSeconds % 60
                if (remainderMinutes > 0) {
                    append(" ")
                    append(remainderMinutes)
                    append(minutesLabel)
                }
                if (finePrecision) {
                    if (remainderSeconds > 0) {
                        append(" ")
                        append(remainderSeconds)
                        append(secondsLabel)
                    }
                }
            }

        inWholeMinutes > 0 ->
            buildString {
                append(inWholeMinutes)
                append(minutesLabel)
                val remainderSeconds = inWholeSeconds % 60
                if (remainderSeconds > 0) {
                    append(" ")
                    append(remainderSeconds)
                    append(secondsLabel)
                }
            }

        else ->
            buildString {
                val rounded = round((inWholeMilliseconds / 1000.0) * 10.0) / 10.0
                if (rounded % 1 <= 0) {
                    append(rounded.toInt())
                } else {
                    append(rounded)
                }
                append(secondsLabel)
            }
    }
