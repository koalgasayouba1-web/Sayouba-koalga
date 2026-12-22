package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DateOption(
    val offsetDays: Int,
    val apiParam: String,
    val shortLabel: String,
    val dayNumber: String,
    val isToday: Boolean
)

object DateFormatFr {
    fun buildDateStrip(): List<DateOption> {
        val apiFormat = SimpleDateFormat("yyyyMMdd", Locale.US)
        val weekdayFormat = SimpleDateFormat("EEE", Locale.FRANCE)
        val dayNumFormat = SimpleDateFormat("d", Locale.FRANCE)

        return (-2..4).map { offset ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, offset)
            val date = cal.time
            val shortLabel = when (offset) {
                -1 -> "Hier"
                0 -> "Auj."
                1 -> "Dem."
                else -> weekdayFormat.format(date).replace(".", "").replaceFirstChar { it.uppercase() }
            }
            DateOption(
                offsetDays = offset,
                apiParam = apiFormat.format(date),
                shortLabel = shortLabel,
                dayNumber = dayNumFormat.format(date),
                isToday = offset == 0
            )
        }
    }

    fun formatRelativeTimeFr(millis: Long): String {
        val now = System.currentTimeMillis()
        val diffMinutes = ((now - millis) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMinutes < 1 -> "À l'instant"
            diffMinutes < 60 -> "Il y a $diffMinutes min"
            diffMinutes < 1440 -> {
                val hours = diffMinutes / 60
                "Il y a ${hours} h"
            }
            else -> {
                val sdf = SimpleDateFormat("d MMM", Locale.FRANCE)
                sdf.format(Date(millis))
            }
        }
    }

    fun formatArticleDateFr(millis: Long): String {
        val sdf = SimpleDateFormat("EEEE d MMMM yyyy · HH:mm", Locale.FRANCE)
        return sdf.format(Date(millis)).replaceFirstChar { it.uppercase() }
    }

    fun formatHourMinute(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.FRANCE)
        return sdf.format(Date(millis))
    }
}
