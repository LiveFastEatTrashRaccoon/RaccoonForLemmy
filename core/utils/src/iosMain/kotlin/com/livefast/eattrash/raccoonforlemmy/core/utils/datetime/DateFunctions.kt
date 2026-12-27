package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarIdentifierGregorian
import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSISO8601DateFormatter
import platform.Foundation.NSLocale
import platform.Foundation.autoupdatingCurrentLocale
import platform.Foundation.timeIntervalSince1970
import kotlin.math.roundToLong

actual fun epochMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun Long.toIso8601Timestamp(): String? {
    val dateFormatter = NSDateFormatter()
    dateFormatter.locale = NSLocale.autoupdatingCurrentLocale
    dateFormatter.dateFormat = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'"
    dateFormatter.calendar = NSCalendar(calendarIdentifier = NSCalendarIdentifierGregorian)
    val date = NSDate(timeIntervalSinceReferenceDate = (this.toDouble() / 1000))
    return dateFormatter.stringFromDate(date)
}

actual fun String.toTimestamp(): Long {
    val date = getDateFromIso8601Timestamp(this)
    return date?.timeIntervalSince1970?.let { (it * 1000).roundToLong() } ?: 0
}

internal fun getDateFromIso8601Timestamp(string: String): NSDate? = NSISO8601DateFormatter().dateFromString(string)
