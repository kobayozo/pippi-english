package com.englishtrainer.automotive.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import com.englishtrainer.automotive.R
import com.englishtrainer.automotive.data.dict.WordGlossary
import com.englishtrainer.automotive.domain.model.WordDetail
import com.englishtrainer.automotive.domain.model.textTokens
import java.util.Locale

@Composable
fun PippiScene(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.scene_wait),
        contentDescription = "ピッピ",
        modifier = modifier
            .fillMaxWidth()
            .height(188.dp)
            .clip(RoundedCornerShape(28.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
fun TappableWords(
    text: String,
    locale: Locale,
    onWord: (String) -> Unit
) {
    val linkStyle = TextLinkStyles(
        style = SpanStyle(
            color = MaterialTheme.colorScheme.primary,
            textDecoration = TextDecoration.Underline
        )
    )
    val annotated = buildAnnotatedString {
        textTokens(text, locale).forEach { token ->
            if (token.tappable && WordGlossary.isDifficult(token.text)) {
                pushLink(
                    LinkAnnotation.Clickable(
                        tag = token.text,
                        styles = linkStyle
                    ) { onWord(token.text) }
                )
                append(token.text)
                pop()
            } else {
                append(token.text)
            }
        }
    }
    Text(annotated, style = MaterialTheme.typography.titleLarge)
}

@Composable
fun DictionaryWindow(
    word: String?,
    detail: WordDetail?,
    loading: Boolean,
    onClose: () -> Unit,
    onSpeak: (String) -> Unit
) {
    if (word == null) return
    Dialog(onDismissRequest = onClose) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Column(
                modifier = Modifier
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(detail?.headword ?: word, style = MaterialTheme.typography.headlineSmall)
                if (detail == null) {
                    CircularProgressIndicator()
                    Text(if (loading) "意味を調べています" else "この語の詳しい語釈はまだありません")
                } else {
                    val speakable = detail.pronunciation.ifBlank { detail.headword }
                    if (detail.posJa.isNotBlank() || speakable.isNotBlank()) {
                        Text("${detail.posJa}  ·  $speakable", color = MaterialTheme.colorScheme.primary)
                    }
                    Text("意味", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(detail.meaningJa, style = MaterialTheme.typography.titleMedium)
                    if (detail.noteJa.isNotBlank()) {
                        Text("なぜこう言うか", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(detail.noteJa, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (detail.exampleEn.isNotBlank()) {
                        Text("例", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text(detail.exampleEn, style = MaterialTheme.typography.titleMedium)
                    }
                    if (detail.exampleJa.isNotBlank()) {
                        Text(detail.exampleJa, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ListenButton("発音を聞く") {
                        onSpeak(detail.exampleEn.ifBlank { detail.headword })
                    }
                }
                WideOutlinedButton("閉じる", onClick = onClose)
            }
        }
    }
}
