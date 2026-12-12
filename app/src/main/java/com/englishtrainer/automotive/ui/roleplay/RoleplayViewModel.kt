package com.englishtrainer.automotive.ui.roleplay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.ai.GeminiClient
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.data.speech.TtsSpeaker
import com.englishtrainer.automotive.domain.model.ChatMessage
import com.englishtrainer.automotive.domain.model.OpeningTranslations
import com.englishtrainer.automotive.domain.model.ScenarioModelAnswers
import com.englishtrainer.automotive.domain.model.Lane
import com.englishtrainer.automotive.domain.model.RoleplayScenario
import com.englishtrainer.automotive.domain.model.SessionFeedback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class RoleplayUiState(
    val scenarios: List<RoleplayScenario> = emptyList(),
    val selected: RoleplayScenario? = null,
    val messages: List<ChatMessage> = emptyList(),
    val draft: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val feedback: SessionFeedback? = null,
    val lane: Lane? = null,
    val domain: String? = null,
    val apiKeyMissing: Boolean = false,
    val cheatOpen: Boolean = false,
    val cheatLoading: Boolean = false,
    val cheatEnglish: String? = null,
    val cheatJapanese: String? = null,
    val cheatTurnKey: String? = null
)

class RoleplayViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository,
    private val geminiClient: GeminiClient,
    private val ttsSpeaker: TtsSpeaker
) : ViewModel() {
    private val _state = MutableStateFlow(RoleplayUiState())
    val state: StateFlow<RoleplayUiState> = _state.asStateFlow()
    private var startedAt = 0L

    init {
        viewModelScope.launch {
            val laneName = settingsRepository.preferredLane.first()
            val domain = settingsRepository.preferredDomain.first().ifBlank { null }
            val lane = laneName.takeIf { it.isNotBlank() }?.let { Lane.valueOf(it) }
            publish(lane, domain, resetSelection = false)
        }
    }

    fun openById(id: String) {
        viewModelScope.launch {
            val scenario = contentRepository.scenario(id) ?: return@launch
            if (_state.value.selected?.id != id) selectScenario(scenario)
        }
    }

    fun loadScenarios(lane: Lane?, domain: String?) {
        viewModelScope.launch { publish(lane, domain, resetSelection = true) }
    }

    private suspend fun publish(lane: Lane?, domain: String?, resetSelection: Boolean) {
        val scenarios = contentRepository.scenarios(lane, domain)
        _state.value = _state.value.copy(
            scenarios = scenarios,
            lane = lane,
            domain = domain,
            selected = if (resetSelection) null else _state.value.selected,
            messages = if (resetSelection) emptyList() else _state.value.messages,
            feedback = if (resetSelection) null else _state.value.feedback,
            error = if (resetSelection) null else _state.value.error
        )
    }

    fun setLane(lane: Lane?) = loadScenarios(lane, _state.value.domain)
    fun setDomain(domain: String?) = loadScenarios(_state.value.lane, domain)

    fun selectScenario(scenario: RoleplayScenario) {
        startedAt = System.currentTimeMillis()
        _state.value = _state.value.copy(
            selected = scenario,
            messages = listOf(
                ChatMessage(
                    role = "assistant",
                    text = scenario.openingLineEn,
                    translationJa = OpeningTranslations.of(scenario.id)
                )
            ),
            feedback = null,
            error = null,
            draft = "",
            cheatOpen = false,
            cheatLoading = false,
            cheatEnglish = null,
            cheatJapanese = null,
            cheatTurnKey = null
        )
        ttsSpeaker.speak(scenario.openingLineEn)
    }

    fun updateDraft(value: String) {
        _state.value = _state.value.copy(draft = value)
    }

    fun appendSpoken(spoken: String) {
        val addition = spoken.trim()
        if (addition.isEmpty()) return
        val current = _state.value.draft.trim()
        val next = if (current.isEmpty()) addition else "$current $addition"
        _state.value = _state.value.copy(draft = next)
    }

    fun speak(text: String) {
        ttsSpeaker.speak(text)
    }

    fun openCheat() {
        val scenario = _state.value.selected ?: return
        val lastOpponent = _state.value.messages.lastOrNull { it.role != "user" } ?: return
        if (_state.value.cheatLoading) return
        if (_state.value.cheatTurnKey == lastOpponent.text && _state.value.cheatEnglish != null) {
            _state.value = _state.value.copy(cheatOpen = true)
            return
        }
        val prepared = ScenarioModelAnswers.of(scenario.id).firstOrNull()?.second
        if (prepared != null && lastOpponent.text == scenario.openingLineEn) {
            _state.value = _state.value.copy(
                cheatOpen = true,
                cheatLoading = false,
                cheatEnglish = prepared,
                cheatJapanese = "この場面の模範です。声に出してみましょう。",
                cheatTurnKey = lastOpponent.text,
                error = null
            )
            ttsSpeaker.speak(prepared)
            return
        }
        _state.value = _state.value.copy(
            cheatOpen = true,
            cheatLoading = true,
            cheatEnglish = null,
            cheatJapanese = null,
            cheatTurnKey = lastOpponent.text,
            error = null
        )
        viewModelScope.launch {
            val suggestion = try {
                val apiKey = settingsRepository.apiKey.first()
                if (apiKey.isBlank()) fallbackCheat(scenario) else {
                    geminiClient.suggestUserLine(apiKey, scenario, _state.value.messages)
                }
            } catch (_: Exception) {
                fallbackCheat(scenario)
            }
            if (_state.value.cheatTurnKey != lastOpponent.text) return@launch
            _state.value = _state.value.copy(
                cheatLoading = false,
                cheatEnglish = suggestion.english,
                cheatJapanese = suggestion.japanese
            )
            ttsSpeaker.speak(suggestion.english)
        }
    }

    fun closeCheat() {
        _state.value = _state.value.copy(cheatOpen = false)
    }

    private fun fallbackCheat(scenario: RoleplayScenario): GeminiClient.BilingualReply {
        val line = ScenarioModelAnswers.of(scenario.id).firstOrNull()?.second
            ?: "Could you clarify the point and the next step?"
        return GeminiClient.BilingualReply(line, "要点と次の一歩を確認する言い方です。")
    }

    fun sendDraft() {
        val text = _state.value.draft.trim()
        if (text.isBlank()) return
        sendUserText(text)
    }

    fun sendUserText(text: String) {
        val scenario = _state.value.selected ?: return
        if (_state.value.loading) return
        viewModelScope.launch {
            val apiKey = settingsRepository.apiKey.first()
            if (apiKey.isBlank()) {
                _state.value = _state.value.copy(apiKeyMissing = true, error = "SettingsでGemini APIキーを設定してください")
                return@launch
            }
            val history = _state.value.messages + ChatMessage("user", text)
            _state.value = _state.value.copy(
                messages = history,
                draft = "",
                loading = true,
                error = null,
                apiKeyMissing = false
            )
            try {
                val reply = geminiClient.roleplayReply(apiKey, scenario, history)
                val updated = history + ChatMessage("assistant", reply.english, reply.japanese)
                _state.value = _state.value.copy(
                    messages = updated,
                    loading = false,
                    cheatOpen = false,
                    cheatEnglish = null,
                    cheatJapanese = null,
                    cheatTurnKey = null
                )
                ttsSpeaker.speak(reply.english)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "AI応答に失敗しました"
                )
            }
        }
    }

    fun finishAndFeedback() {
        val scenario = _state.value.selected ?: return
        if (_state.value.loading || _state.value.feedback != null) return
        viewModelScope.launch {
            val apiKey = settingsRepository.apiKey.first()
            if (apiKey.isBlank()) {
                _state.value = _state.value.copy(error = "SettingsでGemini APIキーを設定してください")
                return@launch
            }
            _state.value = _state.value.copy(loading = true, error = null)
            try {
                val fb = geminiClient.feedback(apiKey, scenario, _state.value.messages)
                contentRepository.logSession(
                    type = "roleplay",
                    contentId = scenario.id,
                    lane = scenario.lane.name,
                    durationSec = ((System.currentTimeMillis() - startedAt) / 1000).toInt().coerceAtLeast(30),
                    notes = fb.weakPointsJa.joinToString(",") { "weak:$it" }
                )
                _state.value = _state.value.copy(loading = false, feedback = fb)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "フィードバック取得に失敗しました"
                )
            }
        }
    }

    fun backToList() {
        _state.value = _state.value.copy(
            selected = null,
            messages = emptyList(),
            feedback = null,
            draft = "",
            error = null,
            cheatOpen = false,
            cheatLoading = false,
            cheatEnglish = null,
            cheatJapanese = null,
            cheatTurnKey = null
        )
    }
}
