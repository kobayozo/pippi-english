package com.englishtrainer.automotive.ui.drill

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.dict.WordDictionary
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.data.speech.TtsSpeaker
import com.englishtrainer.automotive.domain.model.DrillItem
import com.englishtrainer.automotive.domain.model.Lane
import com.englishtrainer.automotive.domain.model.WordDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class DrillUiState(
    val items: List<DrillItem> = emptyList(),
    val index: Int = 0,
    val showAnswers: Boolean = false,
    val lane: Lane? = null,
    val domain: String? = null,
    val completed: Boolean = false,
    val lookedUpWord: String? = null,
    val wordDetail: WordDetail? = null,
    val wordLoading: Boolean = false
) {
    val current: DrillItem? get() = items.getOrNull(index)
}

class DrillViewModel(
    private val contentRepository: ContentRepository,
    private val ttsSpeaker: TtsSpeaker,
    private val settingsRepository: SettingsRepository,
    private val wordDictionary: WordDictionary
) : ViewModel() {
    private val _state = MutableStateFlow(DrillUiState())
    val state: StateFlow<DrillUiState> = _state.asStateFlow()
    private var startedAt = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            val laneName = settingsRepository.preferredLane.first()
            val domain = settingsRepository.preferredDomain.first().ifBlank { null }
            val lane = laneName.takeIf { it.isNotBlank() }?.let { Lane.valueOf(it) }
            load(lane, domain)
        }
    }

    fun load(lane: Lane?, domain: String?) {
        viewModelScope.launch {
            val items = contentRepository.drills(lane, domain).shuffled()
            startedAt = System.currentTimeMillis()
            _state.value = DrillUiState(items = items, lane = lane, domain = domain)
        }
    }

    fun setLane(lane: Lane?) = load(lane, _state.value.domain)
    fun setDomain(domain: String?) = load(_state.value.lane, domain)

    fun reveal() {
        _state.value = _state.value.copy(showAnswers = true)
    }

    fun speakAnswer(text: String) {
        ttsSpeaker.speak(text)
    }

    fun lookupWord(word: String) {
        val item = _state.value.current ?: return
        val sentence = item.modelAnswers.joinToString("\n") { it.english }
        val known = wordDictionary.instant(word)
        _state.value = _state.value.copy(lookedUpWord = word, wordLoading = known == null, wordDetail = known)
        if (known != null) return
        viewModelScope.launch {
            val detail = wordDictionary.explain(word, sentence)
            if (_state.value.lookedUpWord != word) return@launch
            _state.value = _state.value.copy(wordLoading = false, wordDetail = detail)
        }
    }

    fun closeDictionary() {
        _state.value = _state.value.copy(lookedUpWord = null, wordDetail = null, wordLoading = false)
    }

    fun markDifficult() {
        val item = _state.value.current ?: return
        viewModelScope.launch {
            // Prefer first model answer english as SRS-like note via session weak tag
            contentRepository.logSession(
                type = "drill",
                contentId = item.id,
                lane = item.lane.name,
                durationSec = elapsed(),
                notes = "weak:${item.expectedMove.label}"
            )
            // Also ensure related phrase review pressure by creating/updating SRS if matching chunk exists
            advance()
        }
    }

    fun next() {
        val item = _state.value.current ?: return
        viewModelScope.launch {
            contentRepository.logSession(
                type = "drill",
                contentId = item.id,
                lane = item.lane.name,
                durationSec = elapsed(),
                scoreHint = 1
            )
            advance()
        }
    }

    private fun advance() {
        val s = _state.value
        startedAt = System.currentTimeMillis()
        val cleared = s.copy(
            showAnswers = false,
            lookedUpWord = null,
            wordDetail = null,
            wordLoading = false
        )
        if (s.index >= s.items.lastIndex) {
            _state.value = cleared.copy(completed = true)
        } else {
            _state.value = cleared.copy(index = s.index + 1)
        }
    }

    private fun elapsed(): Int =
        ((System.currentTimeMillis() - startedAt) / 1000).toInt().coerceAtLeast(8)
}
