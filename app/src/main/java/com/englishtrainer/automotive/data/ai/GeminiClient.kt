package com.englishtrainer.automotive.data.ai

import com.englishtrainer.automotive.domain.model.ChatMessage
import com.englishtrainer.automotive.domain.model.RoleplayScenario
import com.englishtrainer.automotive.domain.model.SessionFeedback
import com.englishtrainer.automotive.domain.model.WordDetail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GeminiClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .retryOnConnectionFailure(false)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .callTimeout(30, TimeUnit.SECONDS)
        .build()
) {
    @Volatile
    private var preferredModel: String = MODELS.first()
    suspend fun roleplayReply(
        apiKey: String,
        scenario: RoleplayScenario,
        history: List<ChatMessage>
    ): BilingualReply = withContext(Dispatchers.IO) {
        val system = buildString {
            appendLine("You are role-playing in an automotive engineering English speaking practice app.")
            appendLine("Persona: ${scenario.persona}")
            appendLine("Scenario: ${scenario.situationJa}")
            appendLine("User stance: ${scenario.userStanceJa}")
            appendLine("Domains: ${scenario.domainTags.joinToString()}")
            appendLine("Stay in character. Keep the English reply concise (2-4 sentences).")
            appendLine("Ask clarifying questions when the user is vague.")
            appendLine("Reply in exactly this format and nothing else:")
            appendLine("EN: <English reply>")
            appendLine("JA: <natural Japanese translation of the EN line>")
            if (scenario.lane.name in setOf("WORKPLACE_DAILY", "OVERSEAS_LIFE", "PRIVATE")) {
                appendLine("This is everyday conversation. Stay warm and brief. Do not bring up automotive jargon.")
            } else {
                appendLine("Use MCU/SoC/PHY/AUTOSAR terms correctly. If the user misuses a term, politely challenge it.")
            }
            if (scenario.lane.name == "VENDOR_SPEC") {
                appendLine("Push for requirement clarity: spec IDs, conditions, pass/fail criteria.")
            }
            if (scenario.lane.name == "OEM_CUSTOMER") {
                appendLine("Challenge value, cost, schedule, risk, and ask for a clear next action.")
            }
        }

        val contents = JSONArray()
        contents.put(
            JSONObject()
                .put("role", "user")
                .put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", "SYSTEM INSTRUCTIONS:\n$system\nStart in character with this opening if history is empty: ${scenario.openingLineEn}"))
                )
        )
        history.forEach { msg ->
            val role = if (msg.role == "user") "user" else "model"
            contents.put(
                JSONObject()
                    .put("role", role)
                    .put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
            )
        }

        parseBilingual(callGenerate(apiKey, contents, 640))
    }

    suspend fun suggestUserLine(
        apiKey: String,
        scenario: RoleplayScenario,
        history: List<ChatMessage>
    ): BilingualReply = withContext(Dispatchers.IO) {
        val opponent = history.lastOrNull { it.role != "user" }?.text.orEmpty()
        val prompt = """
            Write the user's next spoken line.
            Setting: ${scenario.lane.ja}
            User goal: ${scenario.userStanceJa}
            Opponent just said: $opponent
            One or two short, natural, speakable sentences. No labels inside the sentences.
            Reply in exactly this format and nothing else:
            EN: <English line>
            JA: <Japanese translation>
        """.trimIndent()
        val contents = JSONArray().put(
            JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        )
        parseBilingual(callGenerate(apiKey, contents, 320))
    }

    suspend fun defineWord(apiKey: String, word: String, sentence: String): WordDetail =
        withContext(Dispatchers.IO) {
            val prompt = """
                You are a bilingual dictionary for a Japanese engineer practicing spoken automotive English.
                Word: $word
                Sentence: $sentence
                Reply in exactly this format and nothing else:
                POS: <part of speech in Japanese>
                PRON: <IPA if English, kana reading if Japanese>
                MEANING: <the Japanese translation of this word only. Do not describe when to use it.>
                NOTE: <whether this is a stock phrase, and why a meeting speaker can say it this way>
                EX: <one short English example>
                EXJA: <Japanese translation of EX>
            """.trimIndent()
            val contents = JSONArray().put(
                JSONObject()
                    .put("role", "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
            )
            parseDefinition(word, callGenerate(apiKey, contents, 420))
        }

    private fun parseDefinition(word: String, raw: String): WordDetail {
        fun field(name: String): String {
            return Regex("(?im)^$name:\\s*(.+)$").find(raw)?.groupValues?.get(1)?.trim().orEmpty()
        }
        val meaning = field("MEANING").ifBlank { raw.trim().take(240) }
        return WordDetail(
            headword = word,
            posJa = field("POS").ifBlank { "語" },
            pronunciation = field("PRON"),
            meaningJa = meaning,
            noteJa = field("NOTE"),
            exampleEn = field("EX"),
            exampleJa = field("EXJA")
        )
    }

    private fun parseBilingual(raw: String): BilingualReply {
        val trimmed = raw.trim()
        val english = Regex("(?is)EN:\\s*(.+?)(?=\\n\\s*JA:|$)").find(trimmed)?.groupValues?.get(1)?.trim()
        val japanese = Regex("(?is)JA:\\s*(.+)$").find(trimmed)?.groupValues?.get(1)?.trim()
        if (!english.isNullOrBlank()) {
            return BilingualReply(english, japanese?.takeIf { it.isNotBlank() })
        }
        return BilingualReply(trimmed, null)
    }

    suspend fun feedback(
        apiKey: String,
        scenario: RoleplayScenario,
        history: List<ChatMessage>
    ): SessionFeedback = withContext(Dispatchers.IO) {
        val transcript = history.joinToString("\n") { "${it.role}: ${it.text}" }
        val prompt = """
            Evaluate this automotive English roleplay.
            Scenario lane: ${scenario.lane.name}
            Domains: ${scenario.domainTags.joinToString()}
            Transcript:
            $transcript
            
            Respond in JSON only with keys:
            summaryJa (string),
            weakPointsJa (array of short Japanese strings),
            rewrites (array of 3 improved English utterances the user could have said).
        """.trimIndent()

        val contents = JSONArray().put(
            JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        )
        val raw = callGenerate(apiKey, contents, 640)
        parseFeedback(raw)
    }

    suspend fun homeMessage(apiKey: String, facts: String): String = withContext(Dispatchers.IO) {
        val prompt = """
            あなたは英語スピーキング練習アプリ「ピッピ英語」の短い応援係です。
            利用者は、会議や日常の英語を口に出す練習をしています。いま勤務中とは限りません。開いた時刻は、アプリを起動した時刻です。
            次の事実だけを材料に、やる気が出る日本語を書いてください。
            $facts
            条件:
            - 2文だけ。合計60字前後。70字を超えない。
            - 今日の15分を始める気になる、具体的な一言にする。
            - 言い方の名前や一覧は出さない。
            - 見出し、記号、改行は付けない。
            - 数字は算用数字にする。
        """.trimIndent()
        val contents = JSONArray().put(
            JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        )
        fitHomeMessage(callGenerate(apiKey, contents, 256))
    }

    private fun fitHomeMessage(raw: String): String {
        val text = raw.replace(Regex("\\s+"), "").trim()
        val sentences = text.split("。").map { it.trim() }.filter { it.isNotEmpty() }.take(2)
        if (sentences.isEmpty()) return ""
        val joined = sentences.joinToString("。") + "。"
        if (joined.length <= 70) return joined
        val first = sentences.first().take(68)
        return if (first.endsWith("。")) first else "$first。"
    }

    private fun callGenerate(apiKey: String, contents: JSONArray, maxOutputTokens: Int): String {
        val ordered = (listOf(preferredModel) + MODELS.filter { it != preferredModel }).distinct().take(2)
        var lastBusy: String? = null
        for (model in ordered) {
            val result = requestModel(apiKey, model, contents, maxOutputTokens)
            if (result.isSuccess) {
                preferredModel = model
                return result.getOrThrow()
            }
            val error = result.exceptionOrNull() ?: continue
            if (error !is ModelBusyException) throw error
            lastBusy = error.message
        }
        throw IllegalStateException(lastBusy ?: "対話モデルが混雑しています。少し待ってからもう一度送ってください。")
    }

    private fun requestModel(
        apiKey: String,
        model: String,
        contents: JSONArray,
        maxOutputTokens: Int
    ): Result<String> {
        val bodyJson = JSONObject()
            .put("contents", contents)
            .put(
                "generationConfig",
                JSONObject().put("maxOutputTokens", maxOutputTokens)
            )
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
            .post(bodyJson.toString().toRequestBody(JSON_MEDIA))
            .build()

        client.newCall(request).execute().use { response ->
            val payload = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                if (isBusy(response.code, payload)) {
                    return Result.failure(ModelBusyException())
                }
                return Result.failure(IllegalStateException(readableError(response.code, payload)))
            }
            val text = try {
                extractText(JSONObject(payload))
            } catch (_: Exception) {
                return Result.failure(ModelBusyException())
            }
            if (text.isBlank()) {
                return Result.failure(ModelBusyException())
            }
            return Result.success(text)
        }
    }

    private fun isBusy(code: Int, body: String): Boolean {
        if (code == 429 || code == 500 || code == 503) return true
        val lower = body.lowercase()
        return lower.contains("high demand") ||
            lower.contains("unavailable") ||
            lower.contains("overloaded") ||
            lower.contains("resource_exhausted") ||
            (code == 404 && lower.contains("not found"))
    }

    private fun readableError(code: Int, body: String): String {
        if (code == 400 && body.contains("API key", ignoreCase = true)) {
            return "APIキーが無効です。Settingsを確認してください。"
        }
        if (code == 401 || code == 403) {
            return "APIキーが拒否されました。Settingsを確認してください。"
        }
        return "対話に失敗しました ($code)。少し待って再送してください。"
    }

    private fun extractText(root: JSONObject): String {
        val parts = root
            .getJSONArray("candidates")
            .getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")
        val texts = mutableListOf<String>()
        for (i in 0 until parts.length()) {
            val part = parts.getJSONObject(i)
            if (part.optBoolean("thought")) continue
            val text = part.optString("text")
            if (text.isNotBlank()) texts += text
        }
        return texts.joinToString("\n").trim()
    }

    private fun parseFeedback(raw: String): SessionFeedback {
        val cleaned = raw
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        return try {
            val obj = JSONObject(cleaned)
            val weak = mutableListOf<String>()
            val weakArr = obj.optJSONArray("weakPointsJa") ?: JSONArray()
            for (i in 0 until weakArr.length()) weak += weakArr.getString(i)
            val rewrites = mutableListOf<String>()
            val rewriteArr = obj.optJSONArray("rewrites") ?: JSONArray()
            for (i in 0 until rewriteArr.length()) rewrites += rewriteArr.getString(i)
            SessionFeedback(
                summaryJa = obj.optString("summaryJa", "フィードバックを取得しました。"),
                weakPointsJa = weak.ifEmpty { listOf("発話をもう少し具体的に") },
                rewrites = rewrites.ifEmpty { listOf("Could you clarify the requirement and the acceptance criteria?") }
            )
        } catch (_: Exception) {
            SessionFeedback(
                summaryJa = cleaned.take(400),
                weakPointsJa = listOf("JSON解析に失敗したため原文を表示"),
                rewrites = emptyList()
            )
        }
    }

    data class BilingualReply(val english: String, val japanese: String?)

    private class ModelBusyException : IllegalStateException(
        "対話モデルが混雑しています。少し待ってからもう一度送ってください。"
    )

    companion object {
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
        private val MODELS = listOf(
            "gemini-3.5-flash-lite",
            "gemini-3.1-flash-lite",
            "gemini-3.6-flash",
            "gemini-3.8-flash"
        )
    }
}
