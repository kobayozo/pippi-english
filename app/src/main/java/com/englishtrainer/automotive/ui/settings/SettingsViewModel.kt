package com.englishtrainer.automotive.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.domain.model.DomainTags
import com.englishtrainer.automotive.domain.model.Lane
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val apiKey: String = "",
    val dailyGoal: Int = 15,
    val preferredLane: String = "",
    val preferredDomain: String = "",
    val savedMessage: String? = null
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {
    val state: StateFlow<SettingsUiState> = combine(
        settingsRepository.apiKey,
        settingsRepository.dailyGoalMinutes,
        settingsRepository.preferredLane,
        settingsRepository.preferredDomain
    ) { key, goal, lane, domain ->
        SettingsUiState(
            apiKey = key,
            dailyGoal = goal,
            preferredLane = lane,
            preferredDomain = domain
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun saveApiKey(value: String) {
        viewModelScope.launch { settingsRepository.setApiKey(value) }
    }

    fun saveDailyGoal(value: Int) {
        viewModelScope.launch { settingsRepository.setDailyGoalMinutes(value) }
    }

    fun saveLane(lane: Lane?) {
        viewModelScope.launch { settingsRepository.setPreferredLane(lane?.name.orEmpty()) }
    }

    fun saveDomain(domain: String?) {
        viewModelScope.launch { settingsRepository.setPreferredDomain(domain.orEmpty()) }
    }

    val lanes = Lane.entries
    val domains = DomainTags.all
}
