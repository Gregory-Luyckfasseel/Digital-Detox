package com.prog7313.digitaldetox.util

object Streaks {
    fun calculateStreak(daysSinceEpoch: List<Long>): Int {
        if (daysSinceEpoch.isEmpty()) return 0

        val today = System.currentTimeMillis() / 86400000
        var streak = 0
        var expectedDay = today

        // If no session today, check if there was one yesterday to keep streak alive
        if (daysSinceEpoch[0] < today - 1) return 0
        if (daysSinceEpoch[0] == today - 1) expectedDay = today - 1

        for (day in daysSinceEpoch) {
            if (day == expectedDay) {
                streak++
                expectedDay--
            } else if (day < expectedDay) {
                break
            }
        }
        return streak
    }

    fun calculateBestStreak(daysSinceEpoch: List<Long>): Int {
        if (daysSinceEpoch.isEmpty()) return 0

        var maxStreak = 0
        var currentStreak = 1
        
        // Days are expected to be sorted descending from DAO
        // We iterate and check for gaps
        for (i in 0 until daysSinceEpoch.size - 1) {
            if (daysSinceEpoch[i] == daysSinceEpoch[i + 1] + 1) {
                currentStreak++
            } else if (daysSinceEpoch[i] != daysSinceEpoch[i + 1]) {
                maxStreak = maxOf(maxStreak, currentStreak)
                currentStreak = 1
            }
        }
        return maxOf(maxStreak, currentStreak)
    }
}
