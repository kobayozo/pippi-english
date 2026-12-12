package com.englishtrainer.automotive.ui.drill

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.ui.components.FilterAction
import com.englishtrainer.automotive.ui.components.ImmersiveStage
import com.englishtrainer.automotive.ui.components.WideButton
import com.englishtrainer.automotive.ui.components.WideOutlinedButton

@Composable
fun DrillScreen(
    viewModel: DrillViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val item = state.current

    ImmersiveStage(
        title = "シナリオ練習",
        onBack = onBack,
        actions = {
            FilterAction(state.lane, state.domain, viewModel::setLane, viewModel::setDomain)
        },
        dock = {
            if (item == null || state.completed) {
                WideButton("戻る") { onBack() }
            } else if (!state.showAnswers) {
                WideButton("発話したので答えを見る") { viewModel.reveal() }
            } else {
                WideButton("言えた") { viewModel.next() }
                WideOutlinedButton("詰まった") { viewModel.markDifficult() }
            }
        }
    ) {
        if (item == null || state.completed) {
            Text("ドリルはここまでです", style = MaterialTheme.typography.headlineMedium)
        } else {
            Column(Modifier.fillMaxSize()) {
                Text(
                    "${state.index + 1} / ${state.items.size}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                DrillBody(
                    item = item,
                    revealed = state.showAnswers,
                    lookedUpWord = state.lookedUpWord,
                    wordDetail = state.wordDetail,
                    wordLoading = state.wordLoading,
                    onWord = viewModel::lookupWord,
                    onCloseWord = viewModel::closeDictionary,
                    onSpeak = viewModel::speakAnswer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
