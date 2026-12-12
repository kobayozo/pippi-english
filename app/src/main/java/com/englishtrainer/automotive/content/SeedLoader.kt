package com.englishtrainer.automotive.content

import android.content.Context
import com.englishtrainer.automotive.data.db.ContentDao
import com.englishtrainer.automotive.data.db.DrillItemEntity
import com.englishtrainer.automotive.data.db.MetaDao
import com.englishtrainer.automotive.data.db.MetaEntity
import com.englishtrainer.automotive.data.db.PhraseChunkEntity
import com.englishtrainer.automotive.data.db.RoleplayScenarioEntity
import com.englishtrainer.automotive.data.db.ShadowingItemEntity
import com.englishtrainer.automotive.data.db.SrsDao
import com.englishtrainer.automotive.data.db.SrsCardEntity
import org.json.JSONArray
import org.json.JSONObject

class SeedLoader(
    private val context: Context,
    private val contentDao: ContentDao,
    private val metaDao: MetaDao,
    private val srsDao: SrsDao
) {
    suspend fun ensureSeeded() {
        val version = metaDao.get(SEED_VERSION_KEY)
        if (version == CURRENT_SEED_VERSION && contentDao.chunkCount() > 0) return

        val json = context.assets.open("content/seed.json").bufferedReader().use { it.readText() }
        val root = JSONObject(json)

        contentDao.insertChunks(parseChunks(root.getJSONArray("chunks")))
        contentDao.insertShadowing(parseShadowing(root.getJSONArray("shadowing")))
        contentDao.insertDrills(parseDrills(root.getJSONArray("drills")))
        contentDao.insertScenarios(parseScenarios(root.getJSONArray("scenarios")))

        if (contentDao.chunkCount() == 0 || version == null) {
            val now = System.currentTimeMillis()
            contentDao.allChunks().forEachIndexed { index, chunk ->
                srsDao.upsert(
                    SrsCardEntity(
                        id = "srs_chunk_${chunk.id}",
                        contentType = "chunk",
                        contentId = chunk.id,
                        stability = 0,
                        nextDueAt = now + index * 60_000L,
                        lastResult = 0
                    )
                )
            }
        }

        metaDao.put(MetaEntity(SEED_VERSION_KEY, CURRENT_SEED_VERSION))
    }

    private fun parseChunks(arr: JSONArray): List<PhraseChunkEntity> {
        val list = mutableListOf<PhraseChunkEntity>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list += PhraseChunkEntity(
                id = o.getString("id"),
                english = o.getString("english"),
                japanese = o.getString("japanese"),
                lane = o.getString("lane"),
                domainTagsCsv = o.getJSONArray("domainTags").toCsv(),
                move = o.optString("move").ifBlank { null }
            )
        }
        return list
    }

    private fun parseShadowing(arr: JSONArray): List<ShadowingItemEntity> {
        val list = mutableListOf<ShadowingItemEntity>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list += ShadowingItemEntity(
                id = o.getString("id"),
                text = o.getString("text"),
                japanese = o.getString("japanese"),
                lane = o.getString("lane"),
                domainTagsCsv = o.getJSONArray("domainTags").toCsv()
            )
        }
        return list
    }

    private fun parseDrills(arr: JSONArray): List<DrillItemEntity> {
        val list = mutableListOf<DrillItemEntity>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list += DrillItemEntity(
                id = o.getString("id"),
                situationJa = o.getString("situationJa"),
                promptEn = o.getString("promptEn"),
                lane = o.getString("lane"),
                domainTagsCsv = o.getJSONArray("domainTags").toCsv(),
                expectedMove = o.getString("expectedMove"),
                modelAnswersJson = o.getJSONArray("modelAnswers").toString()
            )
        }
        return list
    }

    private fun parseScenarios(arr: JSONArray): List<RoleplayScenarioEntity> {
        val list = mutableListOf<RoleplayScenarioEntity>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list += RoleplayScenarioEntity(
                id = o.getString("id"),
                title = o.getString("title"),
                situationJa = o.getString("situationJa"),
                userStanceJa = o.getString("userStanceJa"),
                persona = o.getString("persona"),
                lane = o.getString("lane"),
                domainTagsCsv = o.getJSONArray("domainTags").toCsv(),
                openingLineEn = o.getString("openingLineEn")
            )
        }
        return list
    }

    private fun JSONArray.toCsv(): String {
        val parts = mutableListOf<String>()
        for (i in 0 until length()) parts += getString(i)
        return parts.joinToString(",")
    }

    companion object {
        private const val SEED_VERSION_KEY = "seed_version"
        private const val CURRENT_SEED_VERSION = "3"
    }
}
