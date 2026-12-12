package com.englishtrainer.automotive.data.repo

import com.englishtrainer.automotive.data.db.ContentDao
import com.englishtrainer.automotive.data.db.PracticeSessionEntity
import com.englishtrainer.automotive.data.db.SessionDao
import com.englishtrainer.automotive.data.db.SrsCardEntity
import com.englishtrainer.automotive.data.db.SrsDao
import com.englishtrainer.automotive.domain.model.DailyProgress
import com.englishtrainer.automotive.domain.model.DrillItem
import com.englishtrainer.automotive.domain.model.Lane
import com.englishtrainer.automotive.domain.model.PhraseChunk
import com.englishtrainer.automotive.domain.model.PracticeSession
import com.englishtrainer.automotive.domain.model.RoleplayScenario
import com.englishtrainer.automotive.domain.model.ShadowingItem
import com.englishtrainer.automotive.domain.model.SrsCard
import com.englishtrainer.automotive.domain.model.WorkbookItem
import com.englishtrainer.automotive.domain.model.WorkbookKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.concurrent.TimeUnit

class ContentRepository(
    private val contentDao: ContentDao,
    private val sessionDao: SessionDao,
    private val srsDao: SrsDao
) {
    suspend fun chunks(lane: Lane? = null, domain: String? = null): List<PhraseChunk> {
        val raw = if (lane == null) contentDao.allChunks() else contentDao.chunksByLane(lane.name)
        return raw.map { it.toDomain() }.filterByDomain(domain)
    }

    suspend fun shadowing(lane: Lane? = null, domain: String? = null): List<ShadowingItem> {
        val raw = if (lane == null) contentDao.allShadowing() else contentDao.shadowingByLane(lane.name)
        return raw.map { it.toDomain() }.filterByDomain(domain)
    }

    suspend fun drills(lane: Lane? = null, domain: String? = null): List<DrillItem> {
        val raw = if (lane == null) contentDao.allDrills() else contentDao.drillsByLane(lane.name)
        return raw.map { it.toDomain() }.filterByDomain(domain)
    }

    suspend fun scenarios(lane: Lane? = null, domain: String? = null): List<RoleplayScenario> {
        val raw = contentDao.allScenarios().map { it.toDomain() }
        return raw
            .filter { lane == null || it.lane == lane }
            .filterByDomain(domain)
    }

    suspend fun scenario(id: String): RoleplayScenario? =
        contentDao.scenarioById(id)?.toDomain()

    suspend fun chunkById(id: String): PhraseChunk? =
        contentDao.chunkById(id)?.toDomain()

    suspend fun logSession(
        type: String,
        contentId: String,
        lane: String,
        durationSec: Int,
        scoreHint: Int? = null,
        notes: String? = null
    ) {
        sessionDao.insert(
            PracticeSessionEntity(
                type = type,
                contentId = contentId,
                lane = lane,
                durationSec = durationSec,
                scoreHint = scoreHint,
                notes = notes,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    fun recentSessions(limit: Int = 20): Flow<List<PracticeSession>> =
        sessionDao.recentSessions(limit).map { list -> list.map { it.toDomain() } }

    suspend fun sessionsSinceDays(days: Int): List<PracticeSession> {
        val since = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())
        return sessionDao.sessionsSince(since).map { it.toDomain() }
    }

    suspend fun dueSrs(now: Long = System.currentTimeMillis()): List<Pair<SrsCard, PhraseChunk>> {
        val cards = srsDao.dueCards(now)
        val chunks = contentDao.allChunks().associateBy { it.id }
        return cards.mapNotNull { card ->
            val chunk = chunks[card.contentId]?.toDomain() ?: return@mapNotNull null
            card.toDomain() to chunk
        }
    }

    suspend fun reviewSrs(contentId: String, remembered: Boolean) {
        val existing = srsDao.byContentId(contentId) ?: return
        val now = System.currentTimeMillis()
        val nextStability = if (remembered) (existing.stability + 1).coerceAtMost(5) else 0
        val delayDays = when (nextStability) {
            0 -> 0
            1 -> 1
            2 -> 3
            3 -> 7
            4 -> 14
            else -> 30
        }
        srsDao.update(
            existing.copy(
                stability = nextStability,
                nextDueAt = now + TimeUnit.DAYS.toMillis(delayDays.toLong()),
                lastResult = if (remembered) 1 else 0
            )
        )
    }

    suspend fun workbook(): List<WorkbookItem> {
        val now = System.currentTimeMillis()
        val cards = srsDao.allCards().associateBy { it.contentId }
        val shadows = shadowing().map { item ->
            val card = cards[item.id]
            WorkbookItem(
                id = item.id,
                kind = WorkbookKind.SHADOW,
                promptJa = item.japanese,
                answerEn = item.text,
                answerJa = "",
                lane = item.lane,
                domainTags = item.domainTags,
                moveJa = null,
                weakKey = "シャドーイング",
                registered = card != null,
                due = card != null && card.nextDueAt <= now
            )
        }
        val drills = drills().map { item ->
            val card = cards[item.id]
            val answer = item.modelAnswers.firstOrNull { it.politeness.equals("High", true) }
                ?: item.modelAnswers.firstOrNull()
            WorkbookItem(
                id = item.id,
                kind = WorkbookKind.DRILL,
                promptJa = item.situationJa,
                answerEn = answer?.english.orEmpty(),
                answerJa = answer?.translationJa.orEmpty(),
                lane = item.lane,
                domainTags = item.domainTags,
                moveJa = item.expectedMove.ja,
                weakKey = item.expectedMove.label,
                registered = card != null,
                due = card != null && card.nextDueAt <= now
            )
        }
        return (shadows + drills).sortedWith(
            compareBy({ it.kind.ordinal }, { it.lane.ordinal }, { it.promptJa })
        )
    }

    suspend fun setReviewEnrollment(itemId: String, kind: WorkbookKind, enrolled: Boolean) {
        if (!enrolled) {
            srsDao.deleteByContentId(itemId)
            return
        }
        if (srsDao.byContentId(itemId) != null) return
        srsDao.upsert(
            SrsCardEntity(
                id = "srs_${kind.name}_$itemId",
                contentType = kind.name,
                contentId = itemId,
                stability = 0,
                nextDueAt = System.currentTimeMillis(),
                lastResult = 0
            )
        )
    }

    suspend fun ensureSrsForChunk(chunkId: String) {
        if (srsDao.byContentId(chunkId) != null) return
        srsDao.upsert(
            SrsCardEntity(
                id = "srs_chunk_$chunkId",
                contentType = "chunk",
                contentId = chunkId,
                stability = 0,
                nextDueAt = System.currentTimeMillis(),
                lastResult = 0
            )
        )
    }

    suspend fun dailyProgress(): DailyProgress {
        val startOfToday = startOfDayMillis()
        val todaySessions = sessionDao.sessionsSince(startOfToday)
        val spokenMinutes = sessionDao.spokenSecondsSince(startOfToday) / 60
        val weakMoves = todaySessions
            .mapNotNull { it.notes }
            .flatMap { it.split(",") }
            .map { it.trim() }
            .filter { it.startsWith("weak:") }
            .map { it.removePrefix("weak:") }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }

        return DailyProgress(
            streakDays = computeStreak(),
            spokenMinutesToday = spokenMinutes,
            sessionsToday = todaySessions.size,
            weakMoves = weakMoves
        )
    }

    suspend fun dueCount(): Int = srsDao.dueCount(System.currentTimeMillis())

    suspend fun catalogTotals(): Map<String, Int> = mapOf(
        "shadowing" to contentDao.shadowingCount(),
        "drill" to contentDao.drillCount(),
        "roleplay" to contentDao.scenarioCount(),
        "review" to srsDao.cardCount()
    )

    private suspend fun computeStreak(): Int {
        val sessions = sessionDao.sessionsSince(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(60))
        if (sessions.isEmpty()) return 0
        val daysWithPractice = sessions
            .map { dayKey(it.createdAt) }
            .toSet()
        var streak = 0
        var cursor = Calendar.getInstance()
        // If nothing today, start from yesterday.
        if (dayKey(cursor.timeInMillis) !in daysWithPractice) {
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (dayKey(cursor.timeInMillis) in daysWithPractice) {
            streak++
            cursor.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    private fun startOfDayMillis(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    private fun dayKey(millis: Long): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = millis
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.DAY_OF_YEAR)}"
    }

    private fun <T> List<T>.filterByDomain(domain: String?): List<T> {
        if (domain.isNullOrBlank()) return this
        return filter { item ->
            val tags = when (item) {
                is PhraseChunk -> item.domainTags
                is ShadowingItem -> item.domainTags
                is DrillItem -> item.domainTags
                is RoleplayScenario -> item.domainTags
                else -> emptyList()
            }
            tags.any { it.equals(domain, ignoreCase = true) }
        }
    }
}
