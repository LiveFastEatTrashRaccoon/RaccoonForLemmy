package com.livefast.eattrash.raccoonforlemmy.core.utils.datetime

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class DateFormattingTest {
    private val labels =
        PrettyDateLabels(
            year = "y",
            month = "mo",
            day = "d",
            hour = "h",
            minute = "m",
            second = "s",
        )

    @Test
    fun `given years with finePrecision when formatPrettyDate then includes months and days`() {
        val elapsed = ElapsedTimeComponents(years = 2, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals("2y 3mo 4d", res)
    }

    @Test
    fun `given years without finePrecision when formatPrettyDate then includes only years`() {
        val elapsed = ElapsedTimeComponents(years = 2, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = false)

        assertEquals("2y", res)
    }

    @Test
    fun `given months with finePrecision when formatPrettyDate then includes days`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals("3mo 4d", res)
    }

    @Test
    fun `given months without finePrecision when formatPrettyDate then includes only months`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 3, days = 4, hours = 5, minutes = 6, seconds = 7)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = false)

        assertEquals("3mo", res)
    }

    @Test
    fun `given days with finePrecision and hours when formatPrettyDate then includes hours`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 4, hours = 5, minutes = 0, seconds = 0)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals("4d 5h", res)
    }

    @Test
    fun `given days without finePrecision when formatPrettyDate then includes only days`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 4, hours = 5, minutes = 6, seconds = 0)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = false)

        assertEquals("4d", res)
    }

    @Test
    fun `given hours when formatPrettyDate then returns hours`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 0, hours = 5, minutes = 30, seconds = 0)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals(" 5h", res)
    }

    @Test
    fun `given minutes when formatPrettyDate then returns minutes`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 0, hours = 0, minutes = 12, seconds = 45)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals(" 12m", res)
    }

    @Test
    fun `given seconds when formatPrettyDate then returns seconds`() {
        val elapsed = ElapsedTimeComponents(years = 0, months = 0, days = 0, hours = 0, minutes = 0, seconds = 42)

        val res = formatPrettyDate(elapsed = elapsed, labels = labels, finePrecision = true)

        assertEquals(" 42s", res)
    }

    @Test
    fun `given days duration with finePrecision when getPrettyDuration then includes all components`() {
        val duration = 2.days + 3.hours + 4.minutes + 5.seconds

        val res =
            duration.getPrettyDuration(
                secondsLabel = "s",
                minutesLabel = "m",
                hoursLabel = "h",
                daysLabel = "d",
                finePrecision = true,
            )

        assertEquals("2d 3h 4m 5s", res)
    }

    @Test
    fun `given days duration without finePrecision when getPrettyDuration then omits minutes and seconds`() {
        val duration = 2.days + 3.hours + 4.minutes + 5.seconds

        val res =
            duration.getPrettyDuration(
                secondsLabel = "s",
                minutesLabel = "m",
                hoursLabel = "h",
                daysLabel = "d",
                finePrecision = false,
            )

        assertEquals("2d 3h", res)
    }

    @Test
    fun `given hours duration when getPrettyDuration then formats hours minutes seconds`() {
        val duration = 3.hours + 15.minutes + 30.seconds

        val res =
            duration.getPrettyDuration(
                secondsLabel = "s",
                minutesLabel = "m",
                hoursLabel = "h",
                daysLabel = "d",
                finePrecision = true,
            )

        assertEquals("3h 15m 30s", res)
    }

    @Test
    fun `given minutes duration when getPrettyDuration then formats minutes and seconds`() {
        val duration = 4.minutes + 20.seconds

        val res =
            duration.getPrettyDuration(
                secondsLabel = "s",
                minutesLabel = "m",
                hoursLabel = "h",
                daysLabel = "d",
            )

        assertEquals("4m 20s", res)
    }

    @Test
    fun `given sub-minute duration when getPrettyDuration then formats whole and fractional seconds`() {
        val wholeRes =
            2_000.milliseconds.getPrettyDuration(
                secondsLabel = "s",
                minutesLabel = "m",
                hoursLabel = "h",
                daysLabel = "d",
            )
        val fractionalRes =
            1_500.milliseconds.getPrettyDuration(
                secondsLabel = "s",
                minutesLabel = "m",
                hoursLabel = "h",
                daysLabel = "d",
            )

        assertEquals("2s", wholeRes)
        assertEquals("1.5s", fractionalRes)
    }
}
