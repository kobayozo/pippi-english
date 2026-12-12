package com.englishtrainer.automotive.ui.progress

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.domain.model.plainLane
import com.englishtrainer.automotive.domain.model.plainSession
import com.englishtrainer.automotive.ui.components.SoftCard
import java.util.Calendar

@Composable
fun ProgressScreen(viewModel: ProgressViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val progress = (state.minutesToday / state.goalMinutes.toFloat()).coerceIn(0f, 1f)
    val maxWeek = (state.week.maxOfOrNull { it.minutes } ?: 1).coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PaddingValues(20.dp)),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("記録", style = MaterialTheme.typography.headlineMedium)
        SoftCard {
            Text(
                if (state.streakDays == 0) "今日から始められます" else "${state.streakDays}日続いている",
                style = MaterialTheme.typography.displaySmall
            )
            Text("今日 ${state.minutesToday}分 / 目標 ${state.goalMinutes}分")
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
            )
        }
        SoftCard {
            Text("この7日", style = MaterialTheme.typography.titleLarge)
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                state.week.forEach { day ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        if (day.minutes > 0) {
                            Text("${day.minutes}", style = MaterialTheme.typography.labelLarge)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((72f * day.minutes / maxWeek).dp.coerceAtLeast(if (day.today) 8.dp else 4.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (day.today) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.secondary.copy(alpha = if (day.minutes > 0) 0.7f else 0.25f)
                                )
                        )
                        Text(
                            day.label,
                            color = if (day.today) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        SoftCard {
            Text("今日の中身", style = MaterialTheme.typography.titleLarge)
            Text(
                "今日の回数と、問題集の全問です。",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            listOf(
                "shadowing" to "シャドーイング",
                "drill" to "シナリオ練習",
                "roleplay" to "ロールプレイ",
                "review" to "復習"
            ).forEach { (type, label) ->
                val done = state.todayCounts[type] ?: 0
                val total = state.catalogTotals[type] ?: 0
                val share = if (total == 0) 0f else (done / total.toFloat()).coerceIn(0f, 1f)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label)
                        Text("$done / $total", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LinearProgressIndicator(
                        progress = { share },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }
            }
        }
        SoftCard {
            Text("最近の練習", style = MaterialTheme.typography.titleLarge)
            if (state.recent.isEmpty()) {
                Text("まだ記録がありません。1本終えると、ここに残ります。")
            }
            state.recent.forEach { session ->
                val place = plainLane(session.lane)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (place.isBlank()) plainSession(session.type)
                        else "${plainSession(session.type)} · $place"
                    )
                    Text(
                        "${clock(session.createdAt)} · ${spoken(session.durationSec)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun spoken(seconds: Int): String =
    if (seconds >= 60) "${seconds / 60}分${if (seconds % 60 == 0) "" else "${seconds % 60}秒"}" else "${seconds}秒"

private fun clock(millis: Long): String {
    val cal = Calendar.getInstance()
    cal.timeInMillis = millis
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
    return "$hour:$minute"
}
