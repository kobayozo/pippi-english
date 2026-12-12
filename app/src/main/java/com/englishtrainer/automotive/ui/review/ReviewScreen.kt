package com.englishtrainer.automotive.ui.review

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.domain.model.WorkbookItem
import com.englishtrainer.automotive.domain.model.WorkbookKind
import com.englishtrainer.automotive.ui.components.ListenButton
import com.englishtrainer.automotive.ui.components.SoftCard
import com.englishtrainer.automotive.ui.components.WideButton
import com.englishtrainer.automotive.ui.components.WideOutlinedButton

@Composable
fun ReviewScreen(viewModel: ReviewViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    if (state.session) {
        ReviewSession(state, viewModel)
    } else {
        ProblemList(state, viewModel)
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ProblemList(state: ReviewUiState, viewModel: ReviewViewModel) {
    val shown = state.visible()
    val pool = state.reviewPool()
    val due = pool.count { it.due }
    val registered = state.items.count { it.registered }
    val buttonLabel = when {
        pool.isEmpty() -> "復習に入れる問題を選んでください"
        due > 0 -> "復習モード（今日 ${due}問）"
        else -> "復習モード（登録 ${pool.size}問）"
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("問題集", style = MaterialTheme.typography.headlineMedium)
            Text(
                "全${state.items.size}問 · 復習に登録 ${registered}問 · 今日 ${state.items.count { it.due }}問",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.kind == null && !state.registeredOnly,
                    onClick = {
                        viewModel.setKind(null)
                        viewModel.setRegisteredOnly(false)
                    },
                    label = { Text("すべて") }
                )
                listOf(WorkbookKind.SHADOW, WorkbookKind.DRILL).forEach { kind ->
                    FilterChip(
                        selected = state.kind == kind && !state.registeredOnly,
                        onClick = {
                            viewModel.setKind(kind)
                            viewModel.setRegisteredOnly(false)
                        },
                        label = { Text(kind.ja) }
                    )
                }
                FilterChip(
                    selected = state.registeredOnly,
                    onClick = {
                        viewModel.setKind(null)
                        viewModel.setRegisteredOnly(true)
                    },
                    label = { Text("登録中") }
                )
            }
            WideButton(buttonLabel, enabled = pool.isNotEmpty(), onClick = viewModel::startReview)
        }
        if (state.loading) {
            CircularProgressIndicator(Modifier.padding(24.dp))
        } else {
            val listState = rememberLazyListState()
            val seen = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index?.plus(1) ?: 0
            Text(
                if (shown.isEmpty()) "0問" else "$seen / ${shown.size}問",
                modifier = Modifier.padding(horizontal = 20.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Box(Modifier.weight(1f)) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 20.dp, end = 28.dp, top = 8.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shown, key = { it.id }) { item ->
                        ProblemRow(
                            item = item,
                            showKind = state.kind == null,
                            onToggle = { viewModel.setEnrolled(item, !item.registered) }
                        )
                    }
                }
                ListScrollBar(
                    state = listState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp, top = 8.dp, bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun ListScrollBar(state: LazyListState, modifier: Modifier = Modifier) {
    val info = state.layoutInfo
    val total = info.totalItemsCount
    val visible = info.visibleItemsInfo
    if (total <= 1 || visible.isEmpty() || visible.size >= total) return
    val span = (visible.last().index - visible.first().index + 1).coerceAtLeast(1)
    val thumb = (span / total.toFloat()).coerceIn(0.12f, 0.9f)
    val maxStart = (total - span).coerceAtLeast(1)
    val start = (visible.first().index / maxStart.toFloat()).coerceIn(0f, 1f) * (1f - thumb)
    val tail = (1f - thumb - start).coerceAtLeast(0.001f)
    Column(modifier.fillMaxHeight().width(6.dp)) {
        if (start > 0.001f) {
            Box(Modifier.weight(start.coerceAtLeast(0.001f)))
        }
        Box(
            Modifier
                .weight(thumb)
                .fillMaxWidth()
                .clip(RoundedCornerShape(99.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        if (tail > 0.001f) {
            Box(Modifier.weight(tail))
        }
    }
}

@Composable
private fun ProblemRow(item: WorkbookItem, showKind: Boolean, onToggle: () -> Unit) {
    SoftCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.lane.ja, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                if (showKind) {
                    Text(item.kind.ja, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (item.due) {
                    Text("今日の復習に入っています", color = MaterialTheme.colorScheme.primary)
                }
            }
            TextButton(onClick = onToggle) {
                Text(if (item.registered) "登録を解除" else "復習に入れる")
            }
        }
        Text(item.promptJa, style = MaterialTheme.typography.titleMedium)
        Text(item.answerEn, style = MaterialTheme.typography.bodyLarge)
        if (item.answerJa.isNotBlank()) {
            Text(item.answerJa, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReviewSession(state: ReviewUiState, viewModel: ReviewViewModel) {
    val item = state.current
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = viewModel::exitSession) { Text("一覧へ") }
            Text("復習", style = MaterialTheme.typography.titleMedium)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            if (item == null) {
                Text("復習する問題がありません", style = MaterialTheme.typography.headlineMedium)
            } else {
                AnimatedContent(targetState = item.id to state.revealed, label = "review") {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "${state.index + 1} / ${state.queue.size}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(item.lane.ja, style = MaterialTheme.typography.titleLarge)
                        Text(item.kind.ja, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("日本語を見て、英語を口に出す", color = MaterialTheme.colorScheme.primary)
                        Text(item.promptJa, style = MaterialTheme.typography.headlineSmall)
                        if (state.revealed) {
                            Text(item.answerEn, style = MaterialTheme.typography.headlineMedium)
                            if (item.answerJa.isNotBlank()) {
                                Text(item.answerJa, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Text("言ってから、英語を表示してください。")
                        }
                    }
                }
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (item != null && !state.revealed) {
                WideButton("英語を表示") { viewModel.reveal() }
            } else if (item != null) {
                ListenButton("読み上げ") { viewModel.speak() }
                WideButton("言えた") { viewModel.answer(true) }
                WideOutlinedButton("まだあやふや") { viewModel.answer(false) }
            }
        }
    }
}
