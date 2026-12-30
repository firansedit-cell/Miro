package com.example.util

import com.example.data.local.DailyStreakEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Computes true consecutive daily streaks using `yyyy-MM-dd` local date keys.
 * A streak remains active if the learner completed at least one activity today or yesterday,
 * and breaks back to 0 when a full calendar day is missed.
 */
object StreakCalculator {

    private const val DATE_PATTERN = "yyyy-MM-dd"

    fun formatDateKey(date: Date): String =
        SimpleDateFormat(DATE_PATTERN, Locale.US).format(date)

    fun todayKey(): String = formatDateKey(Date())

    fun previousDayKey(dateKey: String): String? {
        val sdf = SimpleDateFormat(DATE_PATTERN, Locale.US)
        val parsed = runCatching { sdf.parse(dateKey) }.getOrNull() ?: return null
        val cal = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return sdf.format(cal.time)
    }

    /**
     * Returns the current consecutive day streak as of [todayKey].
     */
    fun computeConsecutiveStreak(
        streaks: List<DailyStreakEntity>,
        todayKey: String = todayKey()
    ): Int {
        val activeDays = streaks
            .filter { it.activitiesCompleted > 0 }
            .map { it.dateKey }
            .toSet()

        if (activeDays.isEmpty()) return 0

        var cursor: String? = when {
            activeDays.contains(todayKey) -> todayKey
            else -> previousDayKey(todayKey)?.takeIf { activeDays.contains(it) }
        } ?: return 0

        var count = 0
        while (cursor != null && activeDays.contains(cursor)) {
            count++
            cursor = previousDayKey(cursor)
        }
        return count
    }

    /**
     * Returns the longest consecutive streak present in [streaks].
     */
    fun computeLongestStreak(streaks: List<DailyStreakEntity>): Int {
        val sortedActive = streaks
            .filter { it.activitiesCompleted > 0 }
            .map { it.dateKey }
            .distinct()
            .sorted()

        if (sortedActive.isEmpty()) return 0

        var longest = 1
        var current = 1
        for (i in 1 until sortedActive.size) {
            val expectedPrev = previousDayKey(sortedActive[i])
            if (expectedPrev == sortedActive[i - 1]) {
                current++
                if (current > longest) longest = current
            } else {
                current = 1
            }
        }
        return longest
    }
}
