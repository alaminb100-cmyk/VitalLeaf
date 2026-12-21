package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object LocalDayUtil {
    private const val MILLIS_PER_DAY = 86_400_000L

    fun currentEpochDay(nowMillis: Long = System.currentTimeMillis()): Long {
        val tzOffset = TimeZone.getDefault().getOffset(nowMillis)
        return (nowMillis + tzOffset) / MILLIS_PER_DAY
    }

    fun greetingForHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    fun formattedDate(): String {
        val formatter = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        return formatter.format(Date())
    }
}
