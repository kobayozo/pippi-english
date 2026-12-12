package com.englishtrainer.automotive.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.R
import com.englishtrainer.automotive.ui.components.SoftCard
import com.englishtrainer.automotive.ui.components.WideButton
import java.util.Calendar

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStartDaily: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..10 -> "おはようございます"
        in 11..17 -> "こんにちは"
        else -> "お疲れさまです"
    }
    val spoken = state.progress.spokenMinutesToday
    val goal = state.dailyGoal
    val progress = (spoken / goal.toFloat()).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Image(
                    painter = painterResource(R.drawable.pippi),
                    contentDescription = "ピッピ",
                    modifier = Modifier.size(56.dp).clip(CircleShape)
                )
                Column(Modifier.weight(1f)) {
                    Text(greeting, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("ピッピ英語", style = MaterialTheme.typography.headlineMedium)
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "設定")
                }
            }

            SoftCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.size(72.dp),
                        strokeWidth = 8.dp,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f),
                        strokeCap = StrokeCap.Round
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("今日", color = MaterialTheme.colorScheme.primary)
                        Text("$spoken / $goal 分", style = MaterialTheme.typography.titleLarge)
                        Text(
                            if (state.progress.streakDays == 0) "今日から続きます" else "${state.progress.streakDays}日続いています",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(
                    state.coach.ifBlank { " " },
                    minLines = 3,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            WideButton("今日の15分を始める", onClick = onStartDaily)
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(PaddingValues(horizontal = 20.dp, vertical = 4.dp)),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
        SoftCard {
            Text("今日の15分の順", style = MaterialTheme.typography.titleMedium)
            listOf(
                "シャドーイング" to "3本",
                "シナリオ" to "2本",
                "ロールプレイ" to "1本",
                "復習" to "最大5問"
            ).forEachIndexed { index, step ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${index + 1}", color = MaterialTheme.colorScheme.onPrimary)
                        }
                        if (index < 3) {
                            Box(
                                Modifier
                                    .padding(top = 4.dp)
                                    .size(2.dp, 14.dp)
                                    .background(MaterialTheme.colorScheme.primary)
                            )
                        }
                    }
                    Column {
                        Text(step.first, style = MaterialTheme.typography.titleLarge)
                        Text(step.second, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Text("話せる場面", style = MaterialTheme.typography.titleMedium)
        SoftCard {
            Text("会議", style = MaterialTheme.typography.titleLarge)
            Text("技術、標準化、学会、ベンダ、客先。", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SoftCard {
            Text("職場の仲間", style = MaterialTheme.typography.titleLarge)
            Text("昼、依頼、ビルドで詰まった相談。", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SoftCard {
            Text("海外の一日", style = MaterialTheme.typography.titleLarge)
            Text("カフェ、道、住まい、薬。", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SoftCard {
            Text("趣味とプライベート", style = MaterialTheme.typography.titleLarge)
            Text("週末、写真、断りと誘い。", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        }
    }
}
