package com.englishtrainer.automotive.ui.roleplay

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.res.painterResource
import com.englishtrainer.automotive.R
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.englishtrainer.automotive.EnglishTrainerApp
import com.englishtrainer.automotive.domain.model.ChatMessage
import com.englishtrainer.automotive.ui.components.FilterAction
import com.englishtrainer.automotive.ui.components.LevelMeter
import com.englishtrainer.automotive.ui.components.MeetingScene
import com.englishtrainer.automotive.ui.components.SoftCard
import com.englishtrainer.automotive.ui.components.meetingPicture
import com.englishtrainer.automotive.ui.components.TagRow
import com.englishtrainer.automotive.ui.components.WideButton
import com.englishtrainer.automotive.ui.components.rememberTap

@Composable
fun RoleplayScreen(
    viewModel: RoleplayViewModel,
    scenarioId: String?,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val app = context.applicationContext as EnglishTrainerApp
    val speech = remember { app.container.createSpeechListener() }
    val tap = rememberTap()

    DisposableEffect(Unit) { onDispose { speech.destroy() } }

    var speechBase by remember { mutableStateOf("") }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            speechBase = state.draft.trim()
            speech.start()
        }
    }
    val partial by speech.partial.collectAsStateWithLifecycle()
    val epoch by speech.epoch.collectAsStateWithLifecycle()
    val listening by speech.listening.collectAsStateWithLifecycle()
    val level by speech.level.collectAsStateWithLifecycle()

    LaunchedEffect(scenarioId) {
        if (!scenarioId.isNullOrBlank()) viewModel.openById(scenarioId)
    }
    LaunchedEffect(epoch) {
        if (epoch == 0) return@LaunchedEffect
        val text = speech.finalText.value?.trim().orEmpty()
        if (text.isNotEmpty()) viewModel.appendSpoken(text)
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                tap()
                if (state.selected != null && scenarioId == null) viewModel.backToList() else onBack()
            }) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "戻る")
            }
            Text(
                if (state.selected == null) "ロールプレイ" else state.selected!!.title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            if (state.selected == null) {
                FilterAction(state.lane, state.domain, viewModel::setLane, viewModel::setDomain)
            }
        }

        if (state.selected == null) {
            LazyColumn(
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("詰まった切り返しだけ、模範解答を見て声に出せます。")
                    if (speech.onDevice) {
                        Text("この端末の音声認識を使います", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(state.scenarios, key = { it.id }) { scenario ->
                    SoftCard(onClick = { viewModel.selectScenario(scenario) }) {
                        Text(scenario.title, style = MaterialTheme.typography.titleLarge)
                        Text(scenario.situationJa)
                        TagRow(scenario.domainTags)
                    }
                }
            }
        } else {
            val scenario = state.selected!!
            var premiseOpen by remember(scenario.id) { mutableStateOf(false) }
            val liveDraft = if (listening) {
                val extra = partial.trim()
                when {
                    extra.isEmpty() -> speechBase
                    speechBase.isBlank() -> extra
                    else -> "$speechBase $extra"
                }
            } else {
                state.draft
            }
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                item(key = "premise") {
                    if (!premiseOpen) {
                        SoftCard(onClick = { premiseOpen = true }) {
                            Text(meetingPicture(scenario.lane).title, color = MaterialTheme.colorScheme.primary)
                            Text(scenario.situationJa, style = MaterialTheme.typography.titleMedium)
                            Text("伝えたいこと　${scenario.userStanceJa}")
                            Text("前提を開く", color = MaterialTheme.colorScheme.primary)
                        }
                    } else {
                        MeetingScene(meetingPicture(scenario.lane), imageHeight = 140.dp)
                        SoftCard {
                            Text("この場面", color = MaterialTheme.colorScheme.primary)
                            Text(scenario.situationJa, style = MaterialTheme.typography.titleMedium)
                            Text("相手は ${scenario.persona}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("伝えたいこと", color = MaterialTheme.colorScheme.primary)
                            Text(scenario.userStanceJa, style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = { premiseOpen = false }) { Text("閉じる") }
                        }
                    }
                }
                items(state.messages, key = { "${it.role}:${it.text}" }) { message ->
                    Bubble(message, scenario.persona)
                }
                if (state.cheatOpen) {
                    item(key = "model") {
                        SoftCard {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("模範解答", style = MaterialTheme.typography.titleMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!state.cheatEnglish.isNullOrBlank()) {
                                        IconButton(onClick = { viewModel.speak(state.cheatEnglish.orEmpty()) }) {
                                            Icon(painterResource(R.drawable.ic_speaker), contentDescription = "聞く")
                                        }
                                    }
                                    TextButton(onClick = viewModel::closeCheat) { Text("閉じる") }
                                }
                            }
                            if (state.cheatLoading) {
                                CircularProgressIndicator()
                            } else {
                                Text(state.cheatEnglish.orEmpty(), style = MaterialTheme.typography.titleLarge)
                                state.cheatJapanese?.let {
                                    Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
                if (state.feedback != null) {
                    item {
                        val feedback = state.feedback!!
                        SoftCard {
                            Text("フィードバック", style = MaterialTheme.typography.titleLarge)
                            Text(feedback.summaryJa)
                            feedback.weakPointsJa.forEach { Text("・$it") }
                            if (feedback.rewrites.isNotEmpty()) {
                                Text("言い換え", style = MaterialTheme.typography.titleMedium)
                                feedback.rewrites.forEach { Text(it) }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (state.loading) CircularProgressIndicator()
                state.error?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                    if (state.apiKeyMissing) WideButton("設定を開く") { onOpenSettings() }
                }
                if (state.feedback != null) {
                    WideButton("シナリオ一覧") { viewModel.backToList() }
                } else {
                    if (listening) LevelMeter(level = level, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        value = liveDraft,
                        onValueChange = viewModel::updateDraft,
                        readOnly = listening,
                        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
                        label = { Text(if (listening) "聞き取り中。終わったらボタンを押す" else "英語で返す") },
                        supportingText = {
                            Text("聞き終えたら、間違った単語をこの欄で直せる。もう一度話すと後ろに足される。")
                        }
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                tap()
                                if (state.cheatOpen) viewModel.closeCheat() else viewModel.openCheat()
                            },
                            shape = MaterialTheme.shapes.large
                        ) { Text("模範解答") }
                        OutlinedButton(
                            onClick = {
                                tap()
                                val granted = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.RECORD_AUDIO
                                ) == PackageManager.PERMISSION_GRANTED
                                if (!granted) {
                                    permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                } else if (listening) {
                                    speech.stop()
                                } else {
                                    speechBase = state.draft.trim()
                                    speech.start()
                                }
                            },
                            shape = MaterialTheme.shapes.large
                        ) { Text(if (listening) "聞き終える" else "音声で足す") }
                        Button(
                            onClick = { tap(); viewModel.sendDraft() },
                            enabled = !state.loading && !listening,
                            modifier = Modifier.weight(1f),
                            shape = MaterialTheme.shapes.large
                        ) { Text("送る") }
                    }
                    TextButton(
                        onClick = viewModel::finishAndFeedback,
                        enabled = !state.loading && state.feedback == null
                    ) { Text("終了してフィードバック") }
                }
            }
        }
    }
}

@Composable
private fun Bubble(message: ChatMessage, persona: String) {
    val mine = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 22.dp,
                topEnd = 22.dp,
                bottomStart = if (mine) 22.dp else 6.dp,
                bottomEnd = if (mine) 6.dp else 22.dp
            ),
            color = if (mine) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(0.86f)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (mine) "You" else persona,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (mine) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    message.text,
                    color = if (mine) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
                if (!mine && !message.translationJa.isNullOrBlank()) {
                    Text(
                        message.translationJa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
