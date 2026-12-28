package com.healthmonitor.ui.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {

    private val FULL_DATE_TIME_FORMAT = "MMMM dd, yyyy HH:mm"
    private val SHORT_DATE_FORMAT = "MMM dd, yyyy"
    private val SHORT_DATE_TIME_FORMAT = "MMM dd, yyyy HH:mm"
    private val TIME_FORMAT = "HH:mm"
    private val DATE_HEADER_FORMAT = "EEEE, MMMM dd, yyyy"
    private val DATE_HEADER_SHORT = "EEEE, dd MMMM"

    /**
     * Formats a timestamp (millis) as "MMMM dd, yyyy HH:mm" (e.g., "January 15, 2024 14:30").
     * Each call creates a new SimpleDateFormat instance to remain thread-safe.
     */
    fun formatFullDateTime(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat(FULL_DATE_TIME_FORMAT, locale).format(Date(timestamp))
    }

    fun formatShortDate(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat(SHORT_DATE_FORMAT, locale).format(Date(timestamp))
    }

    fun formatShortDateTime(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat(SHORT_DATE_TIME_FORMAT, locale).format(Date(timestamp))
    }

    fun formatTime(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat(TIME_FORMAT, locale).format(Date(timestamp))
    }

    fun formatDateHeader(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat(DATE_HEADER_FORMAT, locale).format(Date(timestamp))
    }

    fun formatDateHeaderShort(timestamp: Long, locale: Locale = Locale.getDefault()): String {
        return SimpleDateFormat(DATE_HEADER_SHORT, locale).format(Date(timestamp))
    }

    /**
     * Returns the start of day timestamp (00:00:00) for the given millis.
     */
    fun startOfDay(timestamp: Long): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * Returns the end of day timestamp (23:59:59.999) for the given millis.
     */
    fun endOfDay(timestamp: Long): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = timestamp
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
        calendar.set(java.util.Calendar.MINUTE, 59)
        calendar.set(java.util.Calendar.SECOND, 59)
        calendar.set(java.util.Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }

    /**
     * Returns the number of full days between two timestamps.
     */
    fun daysBetween(startMillis: Long, endMillis: Long): Long {
        val diff = endMillis - startMillis
        return TimeUnit.MILLISECONDS.toDays(diff)
    }
}