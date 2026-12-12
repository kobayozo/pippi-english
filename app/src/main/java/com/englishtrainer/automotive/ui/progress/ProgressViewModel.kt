package com.englishtrainer.automotive.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.domain.model.PracticeSession
import com.englishtrainer.automotive.domain.model.plainMove
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

data class WeekBar(
    val label: String,
    val minutes: Int,
    val today: Boolean
)

data class ProgressUiState(
    val streakDays: Int = 0,
    val minutesToday: Int = 0,
    val goalMinutes: Int = 15,
    val week: List<WeekBar> = emptyList(),
    val todayCounts: Map<String, Int> = emptyMap(),
    val catalogTotals: Map<String, Int> = emptyMap(),
    val recent: List<PracticeSession> = emptyList()
)

fun usefulWeak(raw: List<String>): List<String> = raw
    .map { it.trim() }
    .filter { it.startsWith("weak:") }
    .map { plainMove(it.removePrefix("weak:")) }
    .filter { it.length in 1..22 && !it.contains("「") }
    .groupingBy { it }
    .eachCount()
    .entries
    .sortedByDescending { it.value }
    .take(3)
    .map { it.key }

class ProgressViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(ProgressUiState())
    val state: StateFlow<ProgressUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            contentRepository.recentSessions(20).collect { refresh() }
        }
    }

    private suspend fun refresh() {
        val goal = settingsRepository.dailyGoalMinutes.first()
        val daily = contentRepository.dailyProgress()
        val span = contentRepository.sessionsSinceDays(7)
        val today = span.filter { dayKey(it.createdAt) == dayKey(System.currentTimeMillis()) }
        val counts = today.groupingBy { it.type }.eachCount()
        _state.value = ProgressUiState(
            streakDays = daily.streakDays,
            minutesToday = daily.spokenMinutesToday,
            goalMinutes = goal,
            week = weekBars(span),
            todayCounts = counts,
            catalogTotals = contentRepository.catalogTotals(),
            recent = span.take(5)
        )
    }

    private fun weekBars(sessions: List<PracticeSession>): List<WeekBar> {
        val labels = listOf("日", "月", "火", "水", "木", "金", "土")
        val todayKey = dayKey(System.currentTimeMillis())
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, -6)
        return List(7) {
            val key = dayKey(cal.timeInMillis)
            val minutes = sessions.filter { dayKey(it.createdAt) == key }.sumOf { it.durationSec } / 60
            val bar = WeekBar(
                label = labels[cal.get(Calendar.DAY_OF_WEEK) - 1],
                minutes = minutes,
                today = key == todayKey
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            bar
        }
    }

    private fun dayKey(millis: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }
}
