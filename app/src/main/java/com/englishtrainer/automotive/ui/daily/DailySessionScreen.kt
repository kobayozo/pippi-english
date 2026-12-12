package com.englishtrainer.automotive.ui.daily

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.ui.drill.DrillBody
import com.englishtrainer.automotive.ui.components.DictionaryWindow
import com.englishtrainer.automotive.ui.components.ImmersiveStage
import com.englishtrainer.automotive.ui.components.PippiScene
import com.englishtrainer.automotive.ui.components.TagRow
import com.englishtrainer.automotive.ui.components.TappableWords
import com.englishtrainer.automotive.ui.components.ListenButton
import com.englishtrainer.automotive.ui.components.WideButton
import com.englishtrainer.automotive.ui.components.WideOutlinedButton
import java.util.Locale

@Composable
fun DailySessionScreen(
    viewModel: DailySessionViewModel,
    onBack: () -> Unit,
    onOpenRoleplay: (String) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ImmersiveStage(
        title = "${state.phaseLabel}  ${state.step}/${state.steps}",
        onBack = onBack,
        dock = {
            LinearProgressIndicator(
                progress = { state.step / state.steps.toFloat() },
                modifier = Modifier.fillMaxWidth()
            )
            when (state.kind) {
                DailyKind.Shadow -> {
                    ListenButton("お手本を聞く") { viewModel.playCurrent() }
                    WideButton("次の文へ") { viewModel.nextShadow() }
                }
                DailyKind.Drill -> {
                    if (!state.drillRevealed) {
                        WideButton("発話したので答えを見る") { viewModel.revealDrill() }
                    } else {
                        WideButton("言えた") { viewModel.nextDrill(false) }
                        WideOutlinedButton("詰まった") { viewModel.nextDrill(true) }
                    }
                }
                DailyKind.Roleplay -> {
                    state.scenario?.let { scenario ->
                        WideButton("相手役と話す") { onOpenRoleplay(scenario.id) }
                    }
                    WideOutlinedButton("復習へ進む") { viewModel.skipRoleplay() }
                }
                DailyKind.Review -> {
                    if (!state.reviewRevealed) {
                        WideButton("英語を表示") { viewModel.revealReview() }
                    } else {
                        ListenButton("読み上げ") { viewModel.playCurrent() }
                        WideButton("言えた") { viewModel.gradeReview(true) }
                        WideOutlinedButton("言えなかった") { viewModel.gradeReview(false) }
                    }
                }
                DailyKind.Done -> WideButton("ホームへ") { onBack() }
                DailyKind.Loading -> Unit
            }
        }
    ) {
        AnimatedContent(targetState = state.kind to (state.shadowIndex + state.drillIndex + state.reviewIndex), label = "daily") {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (state.kind) {
                    DailyKind.Loading -> Text("今日のセットを組んでいます")
                    DailyKind.Shadow -> {
                        PippiScene()
                        Text(state.shadow?.japanese.orEmpty(), style = MaterialTheme.typography.headlineSmall)
                        TappableWords(state.shadow?.text.orEmpty(), Locale.US, viewModel::lookupWord)
                        state.shadow?.let { TagRow(it.domainTags) }
                        Text("${state.shadowIndex + 1} / ${state.shadowTotal}")
                    }
                    DailyKind.Drill -> {
                        state.drill?.let { drill ->
                            DrillBody(
                                item = drill,
                                revealed = state.drillRevealed,
                                lookedUpWord = state.lookedUpWord,
                                wordDetail = state.wordDetail,
                                wordLoading = state.wordLoading,
                                onWord = { viewModel.lookupIn(it, drill.modelAnswers.joinToString("\n") { answer -> answer.english }) },
                                onCloseWord = viewModel::closeDictionary,
                                onSpeak = viewModel::speak,
                                enableScroll = false
                            )
                        }
                    }
                    DailyKind.Roleplay -> {
                        Text("本番に近い負荷", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(state.scenario?.title.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                        Text(state.scenario?.situationJa.orEmpty())
                        Text(state.scenario?.userStanceJa.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    DailyKind.Review -> {
                        Text("日本語を見て、英語を口に出す", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(state.chunk?.japanese.orEmpty(), style = MaterialTheme.typography.headlineMedium)
                        if (state.reviewRevealed) {
                            Text(state.chunk?.english.orEmpty(), style = MaterialTheme.typography.displaySmall)
                        }
                        Text("${state.reviewIndex + 1} / ${state.reviewTotal}")
                    }
                    DailyKind.Done -> {
                        Text("今日のセッション完了", style = MaterialTheme.typography.headlineMedium)
                        Text("発話の目安 ${state.minutes} 分。同じ時間を明日も置けると、会議の口が残ります。")
                    }
                }
            }
        }
    }
    if (state.kind != DailyKind.Drill) {
        DictionaryWindow(
            word = state.lookedUpWord,
            detail = state.wordDetail,
            loading = state.wordLoading,
            onClose = viewModel::closeDictionary,
            onSpeak = viewModel::speak
        )
    }
}
