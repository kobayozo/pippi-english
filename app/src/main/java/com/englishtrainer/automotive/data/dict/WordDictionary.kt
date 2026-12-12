package com.englishtrainer.automotive.data.dict

import com.englishtrainer.automotive.data.ai.GeminiClient
import com.englishtrainer.automotive.data.repo.SettingsRepository
import com.englishtrainer.automotive.domain.model.WordDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.ConcurrentHashMap

class WordDictionary(
    filesDir: File,
    private val geminiClient: GeminiClient,
    private val settingsRepository: SettingsRepository
) {
    private val store = File(filesDir, "word-cache.json")
    private val loadMutex = Mutex()
    private val diskMutex = Mutex()
    private val keyLocks = ConcurrentHashMap<String, Mutex>()

    fun instant(word: String): WordDetail? {
        val key = cacheKey(word)
        if (key.isBlank()) return null
        cache[key]?.let { return it }
        return WordGlossary.lookup(word)?.also { cache[key] = it }
    }

    suspend fun explain(word: String, sentence: String): WordDetail {
        val key = cacheKey(word)
        if (key.isBlank()) return fallback(word, sentence)
        instant(word)?.let { return it }
        ensureLoaded()
        instant(word)?.let { return it }
        val lock = keyLocks.getOrPut(key) { Mutex() }
        return lock.withLock {
            instant(word)?.let { return it }
            val apiKey = settingsRepository.apiKey.first()
            if (apiKey.isBlank()) {
                val missing = fallback(word, sentence)
                cache[key] = missing
                return missing
            }
            val detail = try {
                val learned = geminiClient.defineWord(apiKey, word.trim(), sentence)
                diskMutex.withLock {
                    cache[key] = learned
                    learnedKeys += key
                    while (learnedKeys.size > MAX_LEARNED) {
                        val oldest = learnedKeys.first()
                        learnedKeys.remove(oldest)
                        cache.remove(oldest)
                    }
                    persist()
                }
                learned
            } catch (_: Exception) {
                fallback(word, sentence).also { cache[key] = it }
            }
            detail
        }
    }

    private suspend fun ensureLoaded() {
        if (loaded) return
        loadMutex.withLock {
            if (loaded) return
            withContext(Dispatchers.IO) {
                if (!store.exists()) return@withContext
                val text = runCatching { store.readText() }.getOrNull().orEmpty()
                if (text.isBlank()) return@withContext
                val arr = runCatching { JSONArray(text) }.getOrNull() ?: return@withContext
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val key = item.optString("key")
                    if (key.isBlank() || learnedKeys.size >= MAX_LEARNED) break
                    val detail = WordDetail(
                        headword = item.optString("headword"),
                        posJa = item.optString("posJa"),
                        pronunciation = item.optString("pronunciation"),
                        meaningJa = item.optString("meaningJa"),
                        noteJa = item.optString("noteJa"),
                        exampleEn = item.optString("exampleEn"),
                        exampleJa = item.optString("exampleJa")
                    )
                    if (detail.meaningJa.isBlank()) continue
                    learnedKeys += key
                    cache[key] = detail
                }
            }
            loaded = true
        }
    }

    private suspend fun persist() {
        val snapshot = learnedKeys.toList().takeLast(MAX_LEARNED)
        withContext(Dispatchers.IO) {
            val arr = JSONArray()
            snapshot.forEach { key ->
                val detail = cache[key] ?: return@forEach
                arr.put(
                    JSONObject()
                        .put("key", key)
                        .put("headword", detail.headword)
                        .put("posJa", detail.posJa)
                        .put("pronunciation", detail.pronunciation)
                        .put("meaningJa", detail.meaningJa)
                        .put("noteJa", detail.noteJa)
                        .put("exampleEn", detail.exampleEn)
                        .put("exampleJa", detail.exampleJa)
                )
            }
            val tmp = File(store.parentFile, "word-cache.json.tmp")
            tmp.writeText(arr.toString())
            if (!tmp.renameTo(store)) {
                store.writeText(arr.toString())
                tmp.delete()
            }
        }
    }

    private fun fallback(word: String, sentence: String) = WordDetail(
        headword = word.trim(),
        posJa = "語",
        pronunciation = "",
        meaningJa = "手元の辞書には、この語の詳しい語釈がまだありません。",
        noteJa = "今の文での位置を見て、必要ならお手本をもう一度聞いてください。",
        exampleEn = sentence.trim().take(180),
        exampleJa = ""
    )

    private fun cacheKey(word: String) = word.lowercase().filter { it.isLetter() }

    companion object {
        private const val MAX_LEARNED = 400
        private val cache = ConcurrentHashMap<String, WordDetail>()
        private val learnedKeys = LinkedHashSet<String>()
        @Volatile
        private var loaded = false
    }
}
