package com.englishtrainer.automotive.ui.shadowing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.ui.components.DictionaryWindow
import com.englishtrainer.automotive.ui.components.FilterAction
import com.englishtrainer.automotive.ui.components.ImmersiveStage
import com.englishtrainer.automotive.ui.components.PippiScene
import com.englishtrainer.automotive.ui.components.TappableWords
import com.englishtrainer.automotive.ui.components.ListenButton
import com.englishtrainer.automotive.ui.components.WideButton
import java.util.Locale

@Composable
fun ShadowingScreen(
    viewModel: ShadowingViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val item = state.current

    ImmersiveStage(
        title = "シャドーイング",
        onBack = onBack,
        actions = {
            FilterAction(state.lane, state.domain, viewModel::setLane, viewModel::setDomain)
        },
        dock = {
            if (item != null && !state.completed) {
                ListenButton("お手本を聞く") { viewModel.play() }
                WideButton("次の文へ") { viewModel.next() }
            } else {
                WideButton("戻る") { onBack() }
            }
        }
    ) {
        if (state.completed || item == null) {
            Text("このセットはここまでです", style = MaterialTheme.typography.headlineMedium)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PippiScene()
                Text(
                    "${state.index + 1} / ${state.items.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(item.japanese, style = MaterialTheme.typography.headlineSmall)
                TappableWords(item.text, Locale.US, viewModel::lookupWord)
            }
        }
    }
    DictionaryWindow(
        word = state.lookedUpWord,
        detail = state.wordDetail,
        loading = state.wordLoading,
        onClose = viewModel::closeDictionary,
        onSpeak = viewModel::playChunk
    )
}
