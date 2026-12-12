package com.englishtrainer.automotive.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.domain.model.plainDomain
import com.englishtrainer.automotive.ui.components.SoftCard
import com.englishtrainer.automotive.ui.components.WideButton

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var apiKeyDraft by remember(state.apiKey) { mutableStateOf(state.apiKey) }
    var goalDraft by remember(state.dailyGoal) { mutableStateOf(state.dailyGoal.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PaddingValues(horizontal = 12.dp, vertical = 8.dp)),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.Filled.ArrowBack, contentDescription = "戻る")
        }
        Text("設定", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 8.dp))

        SoftCard {
            Text("Gemini API キー", style = MaterialTheme.typography.titleLarge)
            Text("ロールプレイの相手役に使います。音声認識自体は端末内です。", color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedTextField(
                value = apiKeyDraft,
                onValueChange = { apiKeyDraft = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                label = { Text("API Key") }
            )
            WideButton("保存") { viewModel.saveApiKey(apiKeyDraft) }
        }
        SoftCard {
            Text("1日の目標", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = goalDraft,
                onValueChange = { goalDraft = it.filter(Char::isDigit).take(2) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                suffix = { Text("分") }
            )
            WideButton("目標を保存") { viewModel.saveDailyGoal(goalDraft.toIntOrNull() ?: 15) }
        }
        SoftCard {
            Text("よく練習する場面", style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.preferredLane.isBlank(), onClick = { viewModel.saveLane(null) }, label = { Text("指定なし") })
                viewModel.lanes.forEach { lane ->
                    FilterChip(
                        selected = state.preferredLane == lane.name,
                        onClick = { viewModel.saveLane(lane) },
                        label = { Text(lane.ja) }
                    )
                }
            }
        }
        SoftCard {
            Text("よく練習する技術領域", style = MaterialTheme.typography.titleLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = state.preferredDomain.isBlank(), onClick = { viewModel.saveDomain(null) }, label = { Text("指定なし") })
                viewModel.domains.forEach { domain ->
                    FilterChip(
                        selected = state.preferredDomain == domain,
                        onClick = { viewModel.saveDomain(domain) },
                        label = { Text(plainDomain(domain)) }
                    )
                }
            }
        }
    }
}
