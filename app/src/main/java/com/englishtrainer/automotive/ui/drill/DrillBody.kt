package com.englishtrainer.automotive.ui.drill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.englishtrainer.automotive.data.dict.PhraseGuide
import com.englishtrainer.automotive.data.dict.PhraseNote
import com.englishtrainer.automotive.data.dict.WordGlossary
import com.englishtrainer.automotive.domain.model.DrillItem
import com.englishtrainer.automotive.domain.model.WordDetail
import com.englishtrainer.automotive.domain.model.textTokens
import com.englishtrainer.automotive.ui.components.DictionaryWindow
import com.englishtrainer.automotive.ui.components.ListenButton
import com.englishtrainer.automotive.ui.components.MeetingScene
import com.englishtrainer.automotive.ui.components.SoftCard
import com.englishtrainer.automotive.ui.components.TagRow
import com.englishtrainer.automotive.ui.components.meetingPicture
import java.util.Locale

@Composable
fun DrillBody(
    item: DrillItem,
    revealed: Boolean,
    lookedUpWord: String?,
    wordDetail: WordDetail?,
    wordLoading: Boolean,
    onWord: (String) -> Unit,
    onCloseWord: () -> Unit,
    onSpeak: (String) -> Unit,
    enableScroll: Boolean = true,
    modifier: Modifier = Modifier
) {
    var phrase by remember(item.id, revealed) { mutableStateOf<PhraseNote?>(null) }
    val scrollState = rememberScrollState()
    Column(
        modifier = if (enableScroll) modifier.verticalScroll(scrollState) else modifier,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MeetingScene(meetingPicture(item.lane, item.id))
        Text(item.expectedMove.ja, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        Text(item.situationJa, style = MaterialTheme.typography.headlineSmall)
        Text(item.promptEn, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
        TagRow(item.domainTags)
        if (!revealed) {
            Text("先に英語を口に出してください。模範は、そのあと表示します。")
        } else {
            Text("模範解答", style = MaterialTheme.typography.titleLarge)
            Text("色の付いたところをタップすると、意味と、なぜそう言えるかが開きます。", color = MaterialTheme.colorScheme.onSurfaceVariant)
            item.modelAnswers.forEach { answer ->
                SoftCard {
                    val tone = if (answer.politeness.equals("High", true)) "丁寧" else "簡潔"
                    Text(tone, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    ExplainedSentence(
                        text = answer.english,
                        style = MaterialTheme.typography.headlineSmall,
                        onPhrase = {
                            phrase = it
                            onCloseWord()
                        },
                        onWord = {
                            phrase = null
                            onWord(it)
                        }
                    )
                    if (answer.translationJa.isNotBlank()) {
                        Text("日本語", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(answer.translationJa, style = MaterialTheme.typography.titleLarge)
                    }
                    if (answer.whyJa.isNotBlank()) {
                        Text(answer.whyJa, style = MaterialTheme.typography.bodyLarge)
                    }
                    ListenButton("この文を聞く") { onSpeak(answer.english) }
                }
            }
        }
    }
    phrase?.let { note ->
        DictionaryWindow(
            word = note.phrase,
            detail = WordDetail(
                headword = note.phrase,
                posJa = note.stockJa,
                pronunciation = "",
                meaningJa = note.translationJa,
                noteJa = note.whyJa,
                exampleEn = note.exampleEn,
                exampleJa = note.exampleJa
            ),
            loading = false,
            onClose = { phrase = null },
            onSpeak = onSpeak
        )
    }
    if (phrase == null) {
        DictionaryWindow(
            word = lookedUpWord,
            detail = wordDetail,
            loading = wordLoading,
            onClose = onCloseWord,
            onSpeak = onSpeak
        )
    }
}

@Composable
private fun ExplainedSentence(
    text: String,
    style: TextStyle,
    onPhrase: (PhraseNote) -> Unit,
    onWord: (String) -> Unit
) {
    val linkStyle = TextLinkStyles(
        style = SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline
        )
    )
    val phrases = PhraseGuide.spans(text)
    val annotated = buildAnnotatedString {
        var cursor = 0
        phrases.forEach { (range, note) ->
            appendPlain(text.substring(cursor, range.first), linkStyle, onWord)
            pushLink(LinkAnnotation.Clickable(tag = note.phrase, styles = linkStyle) { onPhrase(note) })
            append(text.substring(range.first, range.last + 1))
            pop()
            cursor = range.last + 1
        }
        appendPlain(text.substring(cursor), linkStyle, onWord)
    }
    Text(annotated, style = style)
}

private fun AnnotatedString.Builder.appendPlain(
    text: String,
    linkStyle: TextLinkStyles,
    onWord: (String) -> Unit
) {
    textTokens(text, Locale.US).forEach { token ->
        if (token.tappable && WordGlossary.isDifficult(token.text)) {
            pushLink(LinkAnnotation.Clickable(tag = token.text, styles = linkStyle) { onWord(token.text) })
            append(token.text)
            pop()
        } else {
            append(token.text)
        }
    }
}
