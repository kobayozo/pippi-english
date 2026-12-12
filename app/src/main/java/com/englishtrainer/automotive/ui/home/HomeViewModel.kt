package com.englishtrainer.automotive.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.ai.GeminiClient
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.domain.model.DailyProgress
import com.englishtrainer.automotive.domain.model.plainLane
import com.englishtrainer.automotive.domain.model.plainSession
import com.englishtrainer.automotive.ui.progress.usefulWeak
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.Calendar

data class HomeUiState(
    val loading: Boolean = true,
    val progress: DailyProgress = DailyProgress(0, 0, 0, emptyList()),
    val dailyGoal: Int = 15,
    val coach: String = ""
)

class HomeViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository,
    private val geminiClient: GeminiClient
) : ViewModel() {
    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()
    private val coachGate = Mutex()
    private var fetchingHour: String? = null
    private var failedHour: String? = null
    private var hourJob: Job? = null

    fun refresh() {
        viewModelScope.launch {
            val goal = settingsRepository.dailyGoalMinutes.first()
            val progress = contentRepository.dailyProgress()
            val now = System.currentTimeMillis()
            val hourKey = hourKey(now)
            val hour = hourOf(now)
            val fetch = coachGate.withLock {
                val cached = settingsRepository.homeCoachFor(hourKey)
                val coach = when {
                    cached != null -> cached
                    fetchingHour == hourKey && _state.value.coach.isNotBlank() -> _state.value.coach
                    else -> localCoach(hour, progress.spokenMinutesToday, goal, progress.streakDays)
                }
                _state.value = HomeUiState(
                    loading = false,
                    progress = progress,
                    dailyGoal = goal,
                    coach = coach
                )
                when {
                    cached != null || failedHour == hourKey || fetchingHour == hourKey -> false
                    else -> {
                        fetchingHour = hourKey
                        true
                    }
                }
            }
            armHourRollover()
            if (!fetch) return@launch
            val apiKey = settingsRepository.apiKey.first()
            if (apiKey.isBlank()) {
                coachGate.withLock { if (fetchingHour == hourKey) fetchingHour = null }
                return@launch
            }
            val message = runCatching {
                val span = contentRepository.sessionsSinceDays(7)
                val todayKey = dayKey(now)
                val today = span.filter { dayKey(it.createdAt) == todayKey }
                val counts = today.groupingBy { it.type }.eachCount()
                val stuck = usefulWeak(span.mapNotNull { it.notes }.flatMap { it.split(",") })
                geminiClient.homeMessage(
                    apiKey,
                    facts(hour, progress.streakDays, progress.spokenMinutesToday, goal, counts, stuck, span.take(5))
                )
            }.getOrNull()?.takeIf { it.length >= 8 }
            coachGate.withLock {
                if (fetchingHour == hourKey) fetchingHour = null
                if (message == null) {
                    failedHour = hourKey
                    return@withLock
                }
                settingsRepository.saveHomeCoach(hourKey, message)
                if (hourKey(System.currentTimeMillis()) == hourKey) {
                    _state.value = _state.value.copy(coach = message)
                }
            }
        }
    }

    private fun armHourRollover() {
        if (hourJob?.isActive == true) return
        hourJob = viewModelScope.launch {
            delay(millisUntilNextHour())
            hourJob = null
            refresh()
        }
    }

    private fun facts(
        hour: Int,
        streak: Int,
        minutes: Int,
        goal: Int,
        counts: Map<String, Int>,
        stuck: List<String>,
        recent: List<com.englishtrainer.automotive.domain.model.PracticeSession>
    ): String {
        val part = when (hour) {
            in 5..10 -> "朝"
            in 11..17 -> "昼"
            else -> "夜"
        }
        val mix = listOf("shadowing", "drill", "roleplay", "review")
            .joinToString("、") { type -> "${plainSession(type)} ${counts[type] ?: 0}回" }
        val recentLine = recent.joinToString(" / ") { session ->
            val place = plainLane(session.lane)
            val name = if (place.isBlank()) plainSession(session.type) else "${plainSession(session.type)}・$place"
            "$name ${session.durationSec}秒"
        }.ifBlank { "まだ記録なし" }
        val stuckLine = stuck.joinToString("、").ifBlank { "特になし" }
        return "起動は${part}${hour}時。連続${streak}日。今日${minutes}分、目標${goal}分。今日の内訳は$mix。詰まった言い方は$stuckLine。直近は$recentLine。"
    }

    private fun localCoach(hour: Int, minutes: Int, goal: Int, streak: Int): String {
        val left = (goal - minutes).coerceAtLeast(0)
        return when {
            hour in 5..10 && minutes == 0 -> "朝の15分で、今日の口が軽くなります。"
            hour >= 21 && left == 0 -> "今夜の目標は届いています。この調子で、明日も15分です。"
            hour >= 21 && minutes == 0 -> "夜でも15分で十分です。短い文から口に出しましょう。"
            left == 0 && streak > 1 -> "${streak}日続いています。今日の分はもう残っています。"
            left == 0 -> "今日の目標に届きました。この15分が、明日の口になります。"
            minutes == 0 -> "5分からで足ります。いま始めると、連続が残ります。"
            else -> "あと${left}分です。今日の15分を、ここで閉じられます。"
        }
    }

    private fun hourKey(millis: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}-${cal.get(Calendar.HOUR_OF_DAY)}"
    }

    private fun hourOf(millis: Long): Int {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    private fun dayKey(millis: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    private fun millisUntilNextHour(): Long {
        val next = Calendar.getInstance()
        next.add(Calendar.HOUR_OF_DAY, 1)
        next.set(Calendar.MINUTE, 0)
        next.set(Calendar.SECOND, 5)
        next.set(Calendar.MILLISECOND, 0)
        return (next.timeInMillis - System.currentTimeMillis()).coerceAtLeast(60_000L)
    }
}
