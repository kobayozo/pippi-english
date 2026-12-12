package com.englishtrainer.automotive.ui.shadowing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.dict.WordDictionary
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.data.speech.TtsSpeaker
import com.englishtrainer.automotive.domain.model.Lane
import com.englishtrainer.automotive.domain.model.ShadowingItem
import com.englishtrainer.automotive.domain.model.WordDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ShadowingUiState(
    val items: List<ShadowingItem> = emptyList(),
    val index: Int = 0,
    val rate: Float = 1.0f,
    val lane: Lane? = null,
    val domain: String? = null,
    val completed: Boolean = false,
    val englishVisible: Boolean = false,
    val userShadowing: Boolean = false,
    val lookedUpWord: String? = null,
    val wordDetail: WordDetail? = null,
    val wordLoading: Boolean = false
) {
    val current: ShadowingItem? get() = items.getOrNull(index)
}

class ShadowingViewModel(
    private val contentRepository: ContentRepository,
    private val ttsSpeaker: TtsSpeaker,
    private val settingsRepository: SettingsRepository,
    private val wordDictionary: WordDictionary
) : ViewModel() {
    private val _state = MutableStateFlow(ShadowingUiState())
    val state: StateFlow<ShadowingUiState> = _state.asStateFlow()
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
            val items = contentRepository.shadowing(lane, domain).shuffled()
            startedAt = System.currentTimeMillis()
            _state.value = ShadowingUiState(items = items, lane = lane, domain = domain)
        }
    }

    fun setLane(lane: Lane?) {
        load(lane, _state.value.domain)
    }

    fun setDomain(domain: String?) {
        load(_state.value.lane, domain)
    }

    fun setRate(rate: Float) {
        _state.value = _state.value.copy(rate = rate)
    }

    fun play() {
        val item = _state.value.current ?: return
        ttsSpeaker.speak(item.text, _state.value.rate)
    }

    fun playChunk(text: String) {
        ttsSpeaker.speak(text, _state.value.rate)
    }

    fun revealEnglish() {
        _state.value = _state.value.copy(englishVisible = true)
    }

    fun markShadowing() {
        _state.value = _state.value.copy(userShadowing = true)
    }

    fun lookupWord(word: String) {
        val item = _state.value.current ?: return
        val sentence = "${item.japanese}\n${item.text}"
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

    fun next() {
        val s = _state.value
        val item = s.current ?: return
        viewModelScope.launch {
            contentRepository.logSession(
                type = "shadowing",
                contentId = item.id,
                lane = item.lane.name,
                durationSec = ((System.currentTimeMillis() - startedAt) / 1000).toInt().coerceAtLeast(5)
            )
            startedAt = System.currentTimeMillis()
            val cleared = s.copy(
                englishVisible = false,
                userShadowing = false,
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
    }
}
