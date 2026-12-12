package com.englishtrainer.automotive.ui.daily

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.englishtrainer.automotive.data.dict.WordDictionary
import com.englishtrainer.automotive.data.repo.ContentRepository
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.data.speech.TtsSpeaker
import com.englishtrainer.automotive.domain.model.WordDetail
import com.englishtrainer.automotive.domain.model.DrillItem
import com.englishtrainer.automotive.domain.model.Lane
import com.englishtrainer.automotive.domain.model.PhraseChunk
import com.englishtrainer.automotive.domain.model.RoleplayScenario
import com.englishtrainer.automotive.domain.model.ShadowingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class DailyKind { Loading, Shadow, Drill, Roleplay, Review, Done }

data class DailyUiState(
    val kind: DailyKind = DailyKind.Loading,
    val phaseLabel: String = "",
    val step: Int = 1,
    val steps: Int = 4,
    val shadow: ShadowingItem? = null,
    val shadowIndex: Int = 0,
    val shadowTotal: Int = 0,
    val drill: DrillItem? = null,
    val drillRevealed: Boolean = false,
    val drillIndex: Int = 0,
    val drillTotal: Int = 0,
    val scenario: RoleplayScenario? = null,
    val chunk: PhraseChunk? = null,
    val reviewRevealed: Boolean = false,
    val reviewIndex: Int = 0,
    val reviewTotal: Int = 0,
    val rate: Float = 1f,
    val minutes: Int = 0,
    val englishVisible: Boolean = false,
    val userShadowing: Boolean = false,
    val lookedUpWord: String? = null,
    val wordDetail: WordDetail? = null,
    val wordLoading: Boolean = false
)

class DailySessionViewModel(
    private val contentRepository: ContentRepository,
    private val settingsRepository: SettingsRepository,
    private val ttsSpeaker: TtsSpeaker,
    private val wordDictionary: WordDictionary
) : ViewModel() {
    private val _state = MutableStateFlow(DailyUiState())
    val state: StateFlow<DailyUiState> = _state.asStateFlow()

    private var shadows = emptyList<ShadowingItem>()
    private var drills = emptyList<DrillItem>()
    private var scenario: RoleplayScenario? = null
    private var reviews = emptyList<PhraseChunk>()
    private var shadowIndex = 0
    private var drillIndex = 0
    private var reviewIndex = 0
    private var startedAt = System.currentTimeMillis()
    private var spokenSec = 0

    init {
        viewModelScope.launch { prepare() }
    }

    private suspend fun prepare() {
        val laneName = settingsRepository.preferredLane.first()
        val domain = settingsRepository.preferredDomain.first().ifBlank { null }
        val lane = laneName.takeIf { it.isNotBlank() }?.let { runCatching { Lane.valueOf(it) }.getOrNull() }
        shadows = contentRepository.shadowing(lane, domain).shuffled().take(3)
        drills = contentRepository.drills(lane, domain).shuffled().take(2)
        scenario = contentRepository.scenarios(lane, domain).randomOrNull()
        val due = contentRepository.dueSrs().map { it.second }
        val rest = contentRepository.chunks(lane, domain).filter { chunk -> due.none { it.id == chunk.id } }
        reviews = (due + rest).distinctBy { it.id }.take(5)
        startedAt = System.currentTimeMillis()
        showCurrent()
    }

    fun setRate(rate: Float) {
        _state.value = _state.value.copy(rate = rate)
    }

    fun speak(text: String) {
        if (text.isBlank()) return
        ttsSpeaker.speak(text, _state.value.rate)
    }

    fun playCurrent() {
        val text = when (_state.value.kind) {
            DailyKind.Shadow -> _state.value.shadow?.text
            DailyKind.Drill -> _state.value.drill?.modelAnswers?.firstOrNull()?.english
            DailyKind.Review -> _state.value.chunk?.english
            DailyKind.Roleplay -> _state.value.scenario?.openingLineEn
            else -> null
        } ?: return
        ttsSpeaker.speak(text, _state.value.rate)
    }

    fun revealShadowEnglish() {
        _state.value = _state.value.copy(englishVisible = true)
    }

    fun markShadowing() {
        _state.value = _state.value.copy(userShadowing = true)
    }

    fun lookupWord(word: String) {
        val item = _state.value.shadow ?: return
        lookupIn(word, "${item.japanese}\n${item.text}")
    }

    fun lookupIn(word: String, sentence: String) {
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

    fun revealDrill() {
        _state.value = _state.value.copy(drillRevealed = true)
    }

    fun revealReview() {
        _state.value = _state.value.copy(reviewRevealed = true)
    }

    fun nextShadow() {
        val item = shadows.getOrNull(shadowIndex) ?: return
        viewModelScope.launch {
            tick()
            contentRepository.logSession("shadowing", item.id, item.lane.name, 20)
            shadowIndex++
            showCurrent()
        }
    }

    fun nextDrill(difficult: Boolean) {
        val item = drills.getOrNull(drillIndex) ?: return
        viewModelScope.launch {
            tick()
            contentRepository.logSession(
                type = "drill",
                contentId = item.id,
                lane = item.lane.name,
                durationSec = 30,
                scoreHint = if (difficult) 0 else 1,
                notes = if (difficult) "weak:${item.expectedMove.label}" else null
            )
            drillIndex++
            showCurrent()
        }
    }

    fun skipRoleplay() {
        showReviewOrDone()
    }

    fun gradeReview(remembered: Boolean) {
        val chunk = reviews.getOrNull(reviewIndex) ?: return
        viewModelScope.launch {
            tick()
            contentRepository.ensureSrsForChunk(chunk.id)
            contentRepository.reviewSrs(chunk.id, remembered)
            contentRepository.logSession(
                type = "review",
                contentId = chunk.id,
                lane = chunk.lane.name,
                durationSec = 15,
                scoreHint = if (remembered) 1 else 0,
                notes = if (!remembered) "weak:${chunk.move?.label ?: "chunk"}" else null
            )
            reviewIndex++
            showCurrent()
        }
    }

    private fun showCurrent() {
        when {
            shadowIndex < shadows.size -> {
                _state.value = base(DailyKind.Shadow, "シャドーイング", 1).copy(
                    shadow = shadows[shadowIndex],
                    shadowIndex = shadowIndex,
                    shadowTotal = shadows.size,
                    englishVisible = false,
                    userShadowing = false,
                    lookedUpWord = null,
                    wordDetail = null,
                    wordLoading = false
                )
            }
            drillIndex < drills.size -> {
                _state.value = base(DailyKind.Drill, "シナリオドリル", 2).copy(
                    drill = drills[drillIndex],
                    drillIndex = drillIndex,
                    drillTotal = drills.size,
                    drillRevealed = false,
                    lookedUpWord = null,
                    wordDetail = null,
                    wordLoading = false
                )
            }
            scenario != null && _state.value.kind != DailyKind.Roleplay && reviewIndex == 0 && _state.value.kind != DailyKind.Review -> {
                _state.value = base(DailyKind.Roleplay, "ロールプレイ", 3).copy(scenario = scenario)
            }
            reviewIndex < reviews.size -> showReviewOrDone()
            else -> finish()
        }
    }

    private fun showReviewOrDone() {
        if (reviewIndex < reviews.size) {
            _state.value = base(DailyKind.Review, "復習", 4).copy(
                chunk = reviews[reviewIndex],
                reviewIndex = reviewIndex,
                reviewTotal = reviews.size,
                reviewRevealed = false
            )
        } else {
            finish()
        }
    }

    private fun finish() {
        tick()
        _state.value = base(DailyKind.Done, "完了", 4).copy(minutes = (spokenSec / 60).coerceAtLeast(1))
    }

    private fun base(kind: DailyKind, label: String, step: Int) =
        _state.value.copy(kind = kind, phaseLabel = label, step = step, steps = 4)

    private fun tick() {
        val now = System.currentTimeMillis()
        spokenSec += ((now - startedAt) / 1000).toInt().coerceAtLeast(0)
        startedAt = now
    }
}
