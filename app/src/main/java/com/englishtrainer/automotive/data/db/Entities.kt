package com.englishtrainer.automotive.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "phrase_chunks")
data class PhraseChunkEntity(
    @PrimaryKey val id: String,
    val english: String,
    val japanese: String,
    val lane: String,
    val domainTagsCsv: String,
    val move: String?
)

@Entity(tableName = "shadowing_items")
data class ShadowingItemEntity(
    @PrimaryKey val id: String,
    val text: String,
    val japanese: String,
    val lane: String,
    val domainTagsCsv: String
)

@Entity(tableName = "drill_items")
data class DrillItemEntity(
    @PrimaryKey val id: String,
    val situationJa: String,
    val promptEn: String,
    val lane: String,
    val domainTagsCsv: String,
    val expectedMove: String,
    val modelAnswersJson: String
)

@Entity(tableName = "roleplay_scenarios")
data class RoleplayScenarioEntity(
    @PrimaryKey val id: String,
    val title: String,
    val situationJa: String,
    val userStanceJa: String,
    val persona: String,
    val lane: String,
    val domainTagsCsv: String,
    val openingLineEn: String
)

@Entity(tableName = "practice_sessions")
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val contentId: String,
    val lane: String,
    val durationSec: Int,
    val scoreHint: Int?,
    val notes: String?,
    val createdAt: Long
)

@Entity(tableName = "srs_cards")
data class SrsCardEntity(
    @PrimaryKey val id: String,
    val contentType: String,
    val contentId: String,
    val stability: Int,
    val nextDueAt: Long,
    val lastResult: Int
)

@Entity(tableName = "meta")
data class MetaEntity(
    @PrimaryKey val key: String,
    val value: String
)
