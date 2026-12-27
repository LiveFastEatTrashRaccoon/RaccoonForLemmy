package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitSecond
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.NSTimeZone
import platform.Foundation.autoupdatingCurrentLocale
import platform.Foundation.localTimeZone

actual fun getFormattedDate(
    iso8601Timestamp: String,
    format: String,
): String {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp) ?: return ""

    val dateFormatter = NSDateFormatter()
    dateFormatter.timeZone = NSTimeZone.localTimeZone
    dateFormatter.locale = NSLocale.autoupdatingCurrentLocale
    dateFormatter.dateFormat = format
    return dateFormatter.stringFromDate(date)
}

internal actual fun getPrettyDate(
    iso8601Timestamp: String,
    labels: PrettyDateLabels,
    finePrecision: Boolean,
): String {
    val date = getDateFromIso8601Timestamp(iso8601Timestamp) ?: return ""
    val now = NSDate()
    val calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    val delta =
        calendar.components(
            unitFlags =
                NSCalendarUnitSecond
                    .or(NSCalendarUnitMinute)
                    .or(NSCalendarUnitHour)
                    .or(NSCalendarUnitDay)
                    .or(NSCalendarUnitMonth)
                    .or(NSCalendarUnitYear),
            fromDate = date,
            toDate = now,
            options = 0u,
        )
    val elapsed =
        ElapsedTimeComponents(
            years = delta.year,
            months = delta.month,
            days = delta.day,
            hours = delta.hour,
            minutes = delta.minute,
            seconds = delta.second,
        )
    return formatPrettyDate(
        elapsed = elapsed,
        labels = labels,
        finePrecision = finePrecision,
    )
}
