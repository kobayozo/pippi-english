package com.englishtrainer.automotive.domain.model

enum class Lane(val label: String, val ja: String) {
    TECHNICAL_MEETING("Technical Meeting", "技術の打ち合わせ"),
    STANDARDIZATION("Standardization", "標準化の会議"),
    CONFERENCE("Conference", "学会・カンファレンス"),
    VENDOR_SPEC("Vendor / Spec", "ベンダーへの確認"),
    OEM_CUSTOMER("OEM / Customer", "OEM・客先への説明"),
    WORKPLACE_DAILY("Workplace", "職場の仲間との会話"),
    OVERSEAS_LIFE("Overseas life", "海外の日常生活"),
    PRIVATE("Private", "趣味・プライベート")
}

enum class DiscourseMove(val label: String, val ja: String) {
    CLARIFY("Clarify", "確認して聞き返す"),
    CHALLENGE("Challenge", "根拠を聞いて押し戻す"),
    PROPOSE("Propose", "提案する"),
    AGREE_WITH_CAVEAT("Agree with caveat", "条件を付けて賛成する"),
    TIME_BOX("Time-box", "時間を区切って進める"),
    QA_DEFLECT("Q&A deflect", "その場では答えず持ち帰る"),
    VENDOR_REQUEST("Vendor request", "ベンダに依頼する"),
    SPEC_PROBE("Spec probe", "仕様の条件を突っこむ"),
    VALUE_PITCH("Value pitch", "相手にとっての価値を言う"),
    OBJECTION_HANDLE("Objection handle", "反対意見に答える"),
    NEXT_STEP_CLOSE("Next-step close", "次の一歩で締める")
}

fun plainMove(raw: String): String = DiscourseMove.entries.firstOrNull {
    it.label.equals(raw, true) || it.name.equals(raw, true)
}?.ja ?: if (raw == "chunk") "この言い回し" else raw

fun plainLane(raw: String): String = Lane.entries.firstOrNull {
    it.name.equals(raw, true) || it.label.equals(raw, true)
}?.ja ?: raw

fun plainSession(type: String): String = when (type) {
    "shadowing" -> "シャドーイング"
    "drill" -> "シナリオ練習"
    "roleplay" -> "ロールプレイ"
    "review" -> "復習"
    else -> type
}

fun plainDomain(tag: String): String = when (tag.lowercase()) {
    "mcu" -> "MCU"
    "soc" -> "SoC"
    "phy" -> "PHY"
    "autosar" -> "AUTOSAR"
    else -> tag
}

fun plainDomains(tags: List<String>): String = tags
    .filterNot { it.equals("Quality", ignoreCase = true) || it.equals("V2X", ignoreCase = true) }
    .map { plainDomain(it) }
    .distinct()
    .joinToString("、")

object DomainTags {
    const val MCU = "MCU"
    const val SOC = "SoC"
    const val PHY = "PHY"
    const val AUTOSAR = "AUTOSAR"

    val all = listOf(MCU, SOC, PHY, AUTOSAR)
}

enum class WorkbookKind(val ja: String) {
    CHUNK("言い回し"),
    SHADOW("シャドーイング"),
    DRILL("シナリオ練習")
}

data class WorkbookItem(
    val id: String,
    val kind: WorkbookKind,
    val promptJa: String,
    val answerEn: String,
    val answerJa: String,
    val lane: Lane,
    val domainTags: List<String>,
    val moveJa: String?,
    val weakKey: String,
    val registered: Boolean,
    val due: Boolean
)

data class PhraseChunk(
    val id: String,
    val english: String,
    val japanese: String,
    val lane: Lane,
    val domainTags: List<String>,
    val move: DiscourseMove?
)

data class ShadowingItem(
    val id: String,
    val text: String,
    val japanese: String,
    val lane: Lane,
    val domainTags: List<String>
)

data class ModelAnswer(
    val politeness: String,
    val english: String,
    val noteJa: String,
    val translationJa: String = "",
    val whyJa: String = ""
)

data class DrillItem(
    val id: String,
    val situationJa: String,
    val promptEn: String,
    val lane: Lane,
    val domainTags: List<String>,
    val expectedMove: DiscourseMove,
    val modelAnswers: List<ModelAnswer>
)

data class RoleplayScenario(
    val id: String,
    val title: String,
    val situationJa: String,
    val userStanceJa: String,
    val persona: String,
    val lane: Lane,
    val domainTags: List<String>,
    val openingLineEn: String
)

data class PracticeSession(
    val id: Long = 0,
    val type: String,
    val contentId: String,
    val lane: String,
    val durationSec: Int,
    val scoreHint: Int?,
    val notes: String?,
    val createdAt: Long
)

data class SrsCard(
    val id: String,
    val contentType: String,
    val contentId: String,
    val stability: Int,
    val nextDueAt: Long,
    val lastResult: Int
)

data class SessionFeedback(
    val summaryJa: String,
    val weakPointsJa: List<String>,
    val rewrites: List<String>
)

data class DailyProgress(
    val streakDays: Int,
    val spokenMinutesToday: Int,
    val sessionsToday: Int,
    val weakMoves: List<String>
)

data class ChatMessage(
    val role: String,
    val text: String,
    val translationJa: String? = null
)
