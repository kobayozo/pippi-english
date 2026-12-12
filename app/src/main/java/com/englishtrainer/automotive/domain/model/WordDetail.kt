package com.englishtrainer.automotive.domain.model

import java.text.BreakIterator
import java.util.Locale

data class WordDetail(
    val headword: String,
    val posJa: String,
    val pronunciation: String,
    val meaningJa: String,
    val noteJa: String,
    val exampleEn: String,
    val exampleJa: String
)

data class TextToken(val text: String, val tappable: Boolean)

fun textTokens(text: String, locale: Locale): List<TextToken> {
    if (text.isBlank()) return emptyList()
    val iterator = BreakIterator.getWordInstance(locale)
    iterator.setText(text)
    val tokens = mutableListOf<TextToken>()
    var start = iterator.first()
    var end = iterator.next()
    while (end != BreakIterator.DONE) {
        val piece = text.substring(start, end)
        val tappable = piece.any { it.isLetter() }
        val hiraganaEnding = tappable && piece.length >= 2 && piece.all { it in '\u3040'..'\u309F' }
        val previous = tokens.lastOrNull()
        if (previous != null && previous.tappable && hiraganaEnding) {
            tokens[tokens.lastIndex] = TextToken(previous.text + piece, true)
        } else if (piece.isNotEmpty()) {
            tokens += TextToken(piece, tappable)
        }
        start = end
        end = iterator.next()
    }
    return tokens
}
