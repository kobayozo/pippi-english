package com.englishtrainer.automotive.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.speech.TtsSpeaker
import com.englishtrainer.automotive.domain.model.WorkbookItem
import com.englishtrainer.automotive.domain.model.WorkbookKind
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReviewUiState(
    val items: List<WorkbookItem> = emptyList(),
    val kind: WorkbookKind? = null,
    val registeredOnly: Boolean = false,
    val session: Boolean = false,
    val queue: List<WorkbookItem> = emptyList(),
    val index: Int = 0,
    val revealed: Boolean = false,
    val loading: Boolean = true
) {
    val current: WorkbookItem? get() = queue.getOrNull(index)

    fun visible(): List<WorkbookItem> = items.filter { item ->
        (kind == null || item.kind == kind) && (!registeredOnly || item.registered)
    }

    fun reviewPool(): List<WorkbookItem> {
        val pool = items.filter { item ->
            item.registered && (kind == null || item.kind == kind)
        }
        val due = pool.filter { it.due }
        return if (due.isNotEmpty()) due else pool
    }
}

class ReviewViewModel(
    private val contentRepository: ContentRepository,
    private val ttsSpeaker: TtsSpeaker
) : ViewModel() {
    private val _state = MutableStateFlow(ReviewUiState())
    val state: StateFlow<ReviewUiState> = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        viewModelScope.launch {
            val items = contentRepository.workbook()
            _state.update { it.copy(items = items, loading = false) }
        }
    }

    fun setKind(kind: WorkbookKind?) {
        _state.update { it.copy(kind = kind) }
    }

    fun setRegisteredOnly(value: Boolean) {
        _state.update { it.copy(registeredOnly = value) }
    }

    fun setEnrolled(item: WorkbookItem, enrolled: Boolean) {
        _state.update { state ->
            state.copy(
                items = state.items.map { current ->
                    if (current.id != item.id) current
                    else current.copy(registered = enrolled, due = enrolled)
                }
            )
        }
        viewModelScope.launch {
            contentRepository.setReviewEnrollment(item.id, item.kind, enrolled)
        }
    }

    fun startReview() {
        val queue = _state.value.reviewPool()
        if (queue.isEmpty()) return
        _state.update {
            it.copy(session = true, queue = queue, index = 0, revealed = false)
        }
    }

    fun exitSession() {
        _state.update { it.copy(session = false, queue = emptyList(), index = 0, revealed = false) }
        reload()
    }

    fun reveal() {
        _state.update { it.copy(revealed = true) }
    }

    fun speak() {
        val item = _state.value.current ?: return
        ttsSpeaker.speak(item.answerEn)
    }

    fun answer(remembered: Boolean) {
        val current = _state.value.current ?: return
        viewModelScope.launch {
            contentRepository.reviewSrs(current.id, remembered)
            contentRepository.logSession(
                type = "review",
                contentId = current.id,
                lane = current.lane.name,
                durationSec = 20,
                scoreHint = if (remembered) 1 else 0,
                notes = if (!remembered) "weak:${current.weakKey}" else null
            )
            val state = _state.value
            if (state.index >= state.queue.lastIndex) {
                _state.update {
                    it.copy(session = false, queue = emptyList(), index = 0, revealed = false)
                }
                reload()
            } else {
                _state.update { it.copy(index = state.index + 1, revealed = false) }
            }
        }
    }
}
