package com.englishtrainer.automotive.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChunks(items: List<PhraseChunkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShadowing(items: List<ShadowingItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrills(items: List<DrillItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScenarios(items: List<RoleplayScenarioEntity>)

    @Query("SELECT * FROM phrase_chunks")
    suspend fun allChunks(): List<PhraseChunkEntity>

    @Query("SELECT * FROM phrase_chunks WHERE lane = :lane")
    suspend fun chunksByLane(lane: String): List<PhraseChunkEntity>

    @Query("SELECT * FROM shadowing_items")
    suspend fun allShadowing(): List<ShadowingItemEntity>

    @Query("SELECT * FROM shadowing_items WHERE lane = :lane")
    suspend fun shadowingByLane(lane: String): List<ShadowingItemEntity>

    @Query("SELECT * FROM drill_items")
    suspend fun allDrills(): List<DrillItemEntity>

    @Query("SELECT * FROM drill_items WHERE lane = :lane")
    suspend fun drillsByLane(lane: String): List<DrillItemEntity>

    @Query("SELECT * FROM roleplay_scenarios")
    suspend fun allScenarios(): List<RoleplayScenarioEntity>

    @Query("SELECT * FROM roleplay_scenarios WHERE id = :id")
    suspend fun scenarioById(id: String): RoleplayScenarioEntity?

    @Query("SELECT COUNT(*) FROM phrase_chunks")
    suspend fun chunkCount(): Int

    @Query("SELECT * FROM phrase_chunks WHERE id = :id LIMIT 1")
    suspend fun chunkById(id: String): PhraseChunkEntity?

    @Query("SELECT COUNT(*) FROM shadowing_items")
    suspend fun shadowingCount(): Int

    @Query("SELECT COUNT(*) FROM drill_items")
    suspend fun drillCount(): Int

    @Query("SELECT COUNT(*) FROM roleplay_scenarios")
    suspend fun scenarioCount(): Int
}

@Dao
interface SessionDao {
    @Insert
    suspend fun insert(session: PracticeSessionEntity): Long

    @Query("SELECT * FROM practice_sessions ORDER BY createdAt DESC LIMIT :limit")
    fun recentSessions(limit: Int): Flow<List<PracticeSessionEntity>>

    @Query(
        """
        SELECT * FROM practice_sessions
        WHERE createdAt >= :since
        ORDER BY createdAt DESC
        """
    )
    suspend fun sessionsSince(since: Long): List<PracticeSessionEntity>

    @Query("SELECT COALESCE(SUM(durationSec), 0) FROM practice_sessions WHERE createdAt >= :since")
    suspend fun spokenSecondsSince(since: Long): Int
}

@Dao
interface SrsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: SrsCardEntity)

    @Update
    suspend fun update(card: SrsCardEntity)

    @Query("SELECT * FROM srs_cards WHERE nextDueAt <= :now ORDER BY nextDueAt ASC")
    suspend fun dueCards(now: Long): List<SrsCardEntity>

    @Query("SELECT * FROM srs_cards WHERE contentId = :contentId LIMIT 1")
    suspend fun byContentId(contentId: String): SrsCardEntity?

    @Query("SELECT * FROM srs_cards")
    suspend fun allCards(): List<SrsCardEntity>

    @Query("DELETE FROM srs_cards WHERE contentId = :contentId")
    suspend fun deleteByContentId(contentId: String)

    @Query("SELECT COUNT(*) FROM srs_cards WHERE nextDueAt <= :now")
    suspend fun dueCount(now: Long): Int

    @Query("SELECT COUNT(*) FROM srs_cards")
    suspend fun cardCount(): Int
}

@Dao
interface MetaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(meta: MetaEntity)

    @Query("SELECT value FROM meta WHERE key = :key LIMIT 1")
    suspend fun get(key: String): String?
}
