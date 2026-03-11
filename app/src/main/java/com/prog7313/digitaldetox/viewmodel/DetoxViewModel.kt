package com.prog7313.digitaldetox.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.prog7313.digitaldetox.data.DetoxCategory
import com.prog7313.digitaldetox.data.DetoxDb
import com.prog7313.digitaldetox.data.DetoxRepository
import com.prog7313.digitaldetox.data.DetoxSessionEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetoxUiState(
    val sessions: List<DetoxSessionEntity> = emptyList(),
    val totalMinutes: Int = 0,
    val dailyMinutes: Int = 0,
    val weeklyMinutes: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val availableCategories: List<DetoxCategory> = DetoxCategory.values().toList(),
    val activeSessionTitle: String? = null,
    val activeSessionStartTime: Long? = null
)

class DetoxViewModel(
    private val repo: DetoxRepository
) : ViewModel() {

    private val _activeSession = MutableStateFlow<Pair<String, Long>?>(null)

    val uiState: StateFlow<DetoxUiState> =
        combine(
            repo.sessions,
            repo.totalMinutes,
            repo.dailyMinutes,
            repo.weeklyMinutes,
            repo.currentStreak,
            repo.bestStreak,
            _activeSession
        ) { args ->
            @Suppress("UNCHECKED_CAST")
            val sessions = args[0] as List<DetoxSessionEntity>
            val total = args[1] as Int
            val daily = args[2] as Int
            val weekly = args[3] as Int
            val streak = args[4] as Int
            val best = args[5] as Int
            @Suppress("UNCHECKED_CAST")
            val active = args[6] as Pair<String, Long>?

            DetoxUiState(
                sessions = sessions,
                totalMinutes = total,
                dailyMinutes = daily,
                weeklyMinutes = weekly,
                currentStreak = streak,
                bestStreak = best,
                activeSessionTitle = active?.first,
                activeSessionStartTime = active?.second
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetoxUiState()
        )

    fun startSession(title: String) {
        _activeSession.value = title to System.currentTimeMillis()
    }

    fun endSession() {
        val current = _activeSession.value ?: return
        val title = current.first
        val startTime = current.second
        val minutes = ((System.currentTimeMillis() - startTime) / 60000).toInt().coerceAtLeast(1)

        val category = try {
            DetoxCategory.valueOf(title.replace(" ", "_"))
        } catch (e: Exception) {
            DetoxCategory.Focus
        }

        viewModelScope.launch {
            repo.addSession(title, minutes, listOf(category))
            _activeSession.value = null
        }
    }

    fun updateSession(session: DetoxSessionEntity) {
        viewModelScope.launch {
            repo.updateSession(session)
        }
    }

    fun deleteSession(session: DetoxSessionEntity) {
        viewModelScope.launch {
            repo.deleteSession(session)
        }
    }

    class Factory(private val appContext: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = DetoxDb.get(appContext)
            val repo = DetoxRepository(db.detoxSessionDao())
            return DetoxViewModel(repo) as T
        }
    }
}
