package com.englishtrainer.automotive.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.englishtrainer.automotive.AppContainer
import com.englishtrainer.automotive.ui.daily.DailySessionViewModel
import com.englishtrainer.automotive.ui.drill.DrillViewModel
import com.englishtrainer.automotive.ui.home.HomeViewModel
import com.englishtrainer.automotive.ui.progress.ProgressViewModel
import com.englishtrainer.automotive.ui.review.ReviewViewModel
import com.englishtrainer.automotive.ui.roleplay.RoleplayViewModel
import com.englishtrainer.automotive.ui.settings.SettingsViewModel
import com.englishtrainer.automotive.ui.shadowing.ShadowingViewModel

class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(
                    container.contentRepository,
                    container.settingsRepository,
                    container.geminiClient
                ) as T
            modelClass.isAssignableFrom(ShadowingViewModel::class.java) ->
                ShadowingViewModel(
                    container.contentRepository,
                    container.ttsSpeaker,
                    container.settingsRepository,
                    container.wordDictionary
                ) as T
            modelClass.isAssignableFrom(DrillViewModel::class.java) ->
                DrillViewModel(
                    container.contentRepository,
                    container.ttsSpeaker,
                    container.settingsRepository,
                    container.wordDictionary
                ) as T
            modelClass.isAssignableFrom(RoleplayViewModel::class.java) ->
                RoleplayViewModel(
                    container.contentRepository,
                    container.settingsRepository,
                    container.geminiClient,
                    container.ttsSpeaker
                ) as T
            modelClass.isAssignableFrom(ReviewViewModel::class.java) ->
                ReviewViewModel(container.contentRepository, container.ttsSpeaker) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(container.settingsRepository) as T
            modelClass.isAssignableFrom(ProgressViewModel::class.java) ->
                ProgressViewModel(container.contentRepository, container.settingsRepository) as T
            modelClass.isAssignableFrom(DailySessionViewModel::class.java) ->
                DailySessionViewModel(
                    container.contentRepository,
                    container.settingsRepository,
                    container.ttsSpeaker,
                    container.wordDictionary
                ) as T
            else -> throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
