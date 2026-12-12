package com.englishtrainer.automotive.data.repo

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

class SettingsRepository(private val context: Context) {
    private val apiKeyKey = stringPreferencesKey("gemini_api_key")
    private val dailyGoalKey = intPreferencesKey("daily_goal_minutes")
    private val preferredLaneKey = stringPreferencesKey("preferred_lane")
    private val preferredDomainKey = stringPreferencesKey("preferred_domain")
    private val homeCoachHourKey = stringPreferencesKey("home_coach_hour")
    private val homeCoachTextKey = stringPreferencesKey("home_coach_text")

    val apiKey: Flow<String> = context.dataStore.data.map { it[apiKeyKey].orEmpty() }
    val dailyGoalMinutes: Flow<Int> = context.dataStore.data.map { it[dailyGoalKey] ?: 15 }
    val preferredLane: Flow<String> = context.dataStore.data.map { it[preferredLaneKey].orEmpty() }
    val preferredDomain: Flow<String> = context.dataStore.data.map {
        it[preferredDomainKey].orEmpty().takeUnless { value ->
            value.equals("Quality", ignoreCase = true) || value.equals("V2X", ignoreCase = true)
        }.orEmpty()
    }

    suspend fun setApiKey(value: String) {
        context.dataStore.edit { it[apiKeyKey] = value.trim() }
    }

    suspend fun setDailyGoalMinutes(value: Int) {
        context.dataStore.edit { it[dailyGoalKey] = value.coerceIn(5, 60) }
    }

    suspend fun setPreferredLane(value: String) {
        context.dataStore.edit { it[preferredLaneKey] = value }
    }

    suspend fun setPreferredDomain(value: String) {
        context.dataStore.edit { it[preferredDomainKey] = value }
    }

    suspend fun homeCoachFor(hourKey: String): String? {
        val prefs = context.dataStore.data.first()
        val text = prefs[homeCoachTextKey].orEmpty()
        return text.takeIf { prefs[homeCoachHourKey] == hourKey && it.length >= 8 }
    }

    suspend fun saveHomeCoach(hourKey: String, text: String) {
        context.dataStore.edit {
            it[homeCoachHourKey] = hourKey
            it[homeCoachTextKey] = text
        }
    }
}
