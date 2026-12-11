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
fun String.prettifyDate(): String =
    let {
        when {
            it.isEmpty() -> it
            !it.endsWith("Z") -> {
                getPrettyDate(
                    iso8601Timestamp = it + "Z",
                    yearLabel = stringResource(CoreRes.string.profile_year_short),
                    monthLabel = stringResource(CoreRes.string.profile_month_short),
                    dayLabel = stringResource(CoreRes.string.profile_day_short),
                    hourLabel = stringResource(CoreRes.string.post_hour_short),
                    minuteLabel = stringResource(CoreRes.string.post_minute_short),
                    secondLabel = stringResource(CoreRes.string.post_second_short),
                )
            }

            else -> {
                getPrettyDate(
                    iso8601Timestamp = it,
                    yearLabel = stringResource(CoreRes.string.profile_year_short),
                    monthLabel = stringResource(CoreRes.string.profile_month_short),
                    dayLabel = stringResource(CoreRes.string.profile_day_short),
                    hourLabel = stringResource(CoreRes.string.post_hour_short),
                    minuteLabel = stringResource(CoreRes.string.post_minute_short),
                    secondLabel = stringResource(CoreRes.string.post_second_short),
                )
            }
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
