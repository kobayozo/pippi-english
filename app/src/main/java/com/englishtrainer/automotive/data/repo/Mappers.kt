package com.englishtrainer.automotive.data.repo

import com.englishtrainer.automotive.data.db.DrillItemEntity
import com.englishtrainer.automotive.data.db.PhraseChunkEntity
import com.englishtrainer.automotive.data.db.PracticeSessionEntity
import com.englishtrainer.automotive.data.db.RoleplayScenarioEntity
import com.englishtrainer.automotive.data.db.ShadowingItemEntity
import com.englishtrainer.automotive.data.db.SrsCardEntity
import com.englishtrainer.automotive.domain.model.DiscourseMove
import com.englishtrainer.automotive.domain.model.DrillItem
import com.englishtrainer.automotive.domain.model.Lane
import com.englishtrainer.automotive.domain.model.ModelAnswer
import com.englishtrainer.automotive.domain.model.PhraseChunk
import com.englishtrainer.automotive.domain.model.PracticeSession
import com.englishtrainer.automotive.domain.model.RoleplayScenario
import com.englishtrainer.automotive.domain.model.ShadowingItem
import com.englishtrainer.automotive.domain.model.SrsCard
import org.json.JSONArray

fun String.toLane(): Lane = Lane.entries.first { it.name == this }

fun String.toMove(): DiscourseMove = DiscourseMove.entries.first { it.name == this }

fun String.csvTags(): List<String> =
    if (isBlank()) emptyList() else split(",").map { it.trim() }.filter { it.isNotEmpty() }

fun List<String>.toCsv(): String = joinToString(",")

fun PhraseChunkEntity.toDomain() = PhraseChunk(
    id = id,
    english = english,
    japanese = japanese,
    lane = lane.toLane(),
    domainTags = domainTagsCsv.csvTags(),
    move = move?.toMove()
)

fun ShadowingItemEntity.toDomain() = ShadowingItem(
    id = id,
    text = text,
    japanese = japanese,
    lane = lane.toLane(),
    domainTags = domainTagsCsv.csvTags()
)

fun DrillItemEntity.toDomain(): DrillItem {
    val answers = mutableListOf<ModelAnswer>()
    val arr = JSONArray(modelAnswersJson)
    for (i in 0 until arr.length()) {
        val obj = arr.getJSONObject(i)
        answers += ModelAnswer(
            politeness = obj.getString("politeness"),
            english = obj.getString("english"),
            noteJa = obj.optString("noteJa"),
            translationJa = obj.optString("translationJa"),
            whyJa = obj.optString("whyJa")
        )
    }
    return DrillItem(
        id = id,
        situationJa = situationJa,
        promptEn = promptEn,
        lane = lane.toLane(),
        domainTags = domainTagsCsv.csvTags(),
        expectedMove = expectedMove.toMove(),
        modelAnswers = answers
    )
}

fun RoleplayScenarioEntity.toDomain() = RoleplayScenario(
    id = id,
    title = title,
    situationJa = situationJa,
    userStanceJa = userStanceJa,
    persona = persona,
    lane = lane.toLane(),
    domainTags = domainTagsCsv.csvTags(),
    openingLineEn = openingLineEn
)

fun PracticeSessionEntity.toDomain() = PracticeSession(
    id = id,
    type = type,
    contentId = contentId,
    lane = lane,
    durationSec = durationSec,
    scoreHint = scoreHint,
    notes = notes,
    createdAt = createdAt
)

fun SrsCardEntity.toDomain() = SrsCard(
    id = id,
    contentType = contentType,
    contentId = contentId,
    stability = stability,
    nextDueAt = nextDueAt,
    lastResult = lastResult
)
