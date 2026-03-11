package com.prog7313.digitaldetox.data

import com.prog7313.digitaldetox.util.Streaks
import com.prog7313.digitaldetox.util.TimeRanges
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DetoxRepository(
    private val dao: DetoxSessionDao
) {
    val sessions: Flow<List<DetoxSessionEntity>> = dao.observeAll()
    val totalMinutes: Flow<Int> = dao.observeTotalMinutes()

    // Daily Minutes
    val dailyMinutes: Flow<Int> = dao.observeMinutesSince(TimeRanges.getStartOfDay())

    // Weekly Minutes
    val weeklyMinutes: Flow<Int> = dao.observeMinutesSince(TimeRanges.getStartOfWeek())

    // Streak Calculation
    val currentStreak: Flow<Int> = dao.observeActiveDays().map { daysSinceEpoch ->
        Streaks.calculateStreak(daysSinceEpoch)
    }

    val bestStreak: Flow<Int> = dao.observeActiveDays().map { daysSinceEpoch ->
        Streaks.calculateBestStreak(daysSinceEpoch)
    }

    suspend fun addSession(title: String, minutes: Int, categories: List<DetoxCategory>) {
        dao.insert(
            DetoxSessionEntity(
                title = title.trim(),
                minutes = minutes,
                category = categories
            )
        )
    }

    suspend fun updateSession(session: DetoxSessionEntity) {
        dao.update(session)
    }

    suspend fun deleteSession(session: DetoxSessionEntity) {
        dao.delete(session)
    }
}
