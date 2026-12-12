package com.englishtrainer.automotive.ui.practice

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.englishtrainer.automotive.R
import com.englishtrainer.automotive.ui.components.SoftCard

@Composable
private fun PracticeChoice(
    image: Int,
    title: String,
    body: String,
    onClick: () -> Unit
) {
    SoftCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Image(
                painter = painterResource(image),
                contentDescription = null,
                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp))
            )
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun PracticeScreen(
    onShadowing: () -> Unit,
    onDrill: () -> Unit,
    onRoleplay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PaddingValues(20.dp)),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("練習", style = MaterialTheme.typography.headlineMedium)
        Text(
            "方法を選んで口に出します。場面は、入ったあとの絞り込みで選べます。",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        PracticeChoice(
            image = R.drawable.icon_shadow,
            title = "シャドーイング",
            body = "お手本のあと、同じリズムで口に出す。",
            onClick = onShadowing
        )
        PracticeChoice(
            image = R.drawable.icon_scenario,
            title = "シナリオ練習",
            body = "答えを隠して言い、そのあとで見る。",
            onClick = onDrill
        )
        PracticeChoice(
            image = R.drawable.icon_roleplay,
            title = "ロールプレイ",
            body = "相手のセリフに、自分の言葉で返す。",
            onClick = onRoleplay
        )
    }
}
