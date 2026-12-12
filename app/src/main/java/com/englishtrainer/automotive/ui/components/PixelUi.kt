package com.englishtrainer.automotive.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.englishtrainer.automotive.R
import com.englishtrainer.automotive.domain.model.DomainTags
import com.englishtrainer.automotive.domain.model.Lane
import com.englishtrainer.automotive.domain.model.plainDomain

@Composable
fun rememberTap(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    return { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
}

@Composable
fun ImmersiveStage(
    title: String,
    onBack: () -> Unit,
    showBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
    dock: @Composable ColumnScope.() -> Unit,
    content: @Composable () -> Unit
) {
    val tap = rememberTap()
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 4.dp, end = 8.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBack) {
                IconButton(onClick = { tap(); onBack() }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "戻る")
                }
            }
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            actions()
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = dock
        )
    }
}

@Composable
fun WideButton(
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val tap = rememberTap()
    Button(
        onClick = { tap(); onClick() },
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Text(label)
    }
}

@Composable
fun WideOutlinedButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val tap = rememberTap()
    OutlinedButton(
        onClick = { tap(); onClick() },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Text(label)
    }
}

@Composable
fun ListenButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val tap = rememberTap()
    OutlinedButton(
        onClick = { tap(); onClick() },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_speaker),
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(label)
    }
}

@Composable
fun SoftCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val tap = rememberTap()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        onClick = {
            if (onClick != null) {
                tap()
                onClick()
            }
        },
        enabled = onClick != null
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TagRow(tags: List<String>) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        tags.filterNot { it.equals("Quality", ignoreCase = true) || it.equals("V2X", ignoreCase = true) }.forEach { tag ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    plainDomain(tag),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterAction(
    lane: Lane?,
    domain: String?,
    onLane: (Lane?) -> Unit,
    onDomain: (String?) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    IconButton(onClick = { open = true }) {
        Icon(Icons.Filled.Menu, contentDescription = "絞り込み")
    }
    if (open) {
        ModalBottomSheet(onDismissRequest = { open = false }, sheetState = sheetState) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("場面", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = lane == null, onClick = { onLane(null) }, label = { Text("すべて") })
                    Lane.entries.forEach { item ->
                        FilterChip(
                            selected = lane == item,
                            onClick = { onLane(item) },
                            label = { Text(item.ja) }
                        )
                    }
                }
                Text("技術領域", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = domain.isNullOrBlank(), onClick = { onDomain(null) }, label = { Text("すべて") })
                    DomainTags.all.forEach { tag ->
                        FilterChip(selected = domain == tag, onClick = { onDomain(tag) }, label = { Text(plainDomain(tag)) })
                    }
                }
                WideButton("閉じる", onClick = { open = false })
                Box(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun LevelMeter(level: Float, modifier: Modifier = Modifier) {
    val color = LocalContentColor.current
    Row(
        modifier = modifier.height(36.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(14) { index ->
            val threshold = index / 14f
            val active = level > threshold
            val target = if (active) 0.35f + (level - threshold).coerceIn(0f, 1f) else 0.18f
            val heightFraction by animateFloatAsState(target, spring(), label = "bar$index")
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(36.dp)
                    .graphicsLayer { }
                    .background(color.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .width(6.dp)
                        .height((36f * heightFraction).dp)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary else color.copy(alpha = 0.28f),
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
fun SpeakingOrb(active: Boolean, modifier: Modifier = Modifier) {
    val scale by animateFloatAsState(
        targetValue = if (active) 1.08f else 1f,
        animationSpec = spring(),
        label = "orb"
    )
    Box(
        modifier = modifier
            .size(88.dp)
            .scale(scale)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (active) 0.22f else 0.1f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape)
        )
    }
}
