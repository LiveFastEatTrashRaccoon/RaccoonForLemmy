package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

import java.time.LocalDateTime
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.TimeZone

actual fun epochMillis(): Long = System.currentTimeMillis()

private fun getDateTimeFormatter(pattern: String) =
    DateTimeFormatter
        .ofPattern(pattern)
        .withLocale(Locale.US)
        .withZone(TimeZone.getTimeZone("UTC").toZoneId())

private val safeFormatter = getDateTimeFormatter("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'")

actual fun Long.toIso8601Timestamp(): String? {
    val date = LocalDateTime.ofEpochSecond(this, 0, ZoneOffset.UTC)
    return safeFormatter.format(date)
}

actual fun String.toTimestamp(): Long {
    val date = getDateFromIso8601Timestamp(this)
    return date.toInstant().toEpochMilli()
}

internal fun getDateFromIso8601Timestamp(string: String): ZonedDateTime = ZonedDateTime.parse(string)
