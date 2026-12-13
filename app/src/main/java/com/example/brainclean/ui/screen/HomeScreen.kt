package com.example.brainclean.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import com.example.brainclean.ui.component.DrawerActionTile
import com.example.brainclean.R
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.brainclean.model.Thought
import com.example.brainclean.model.ThoughtStatus
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    thoughts: List<Thought>,
    onWrite: () -> Unit,
    onSpeak: () -> Unit,
    onAddPerson: () -> Unit,
    onOpenThought: (Thought) -> Unit,
    onSeeToday: () -> Unit
) {
    val now = Calendar.getInstance()
    val todayEnd = (now.clone() as Calendar).apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val pending = thoughts.filter { it.status != ThoughtStatus.DONE && it.remindAt != null && it.remindAt < todayEnd }
        .sortedBy { it.remindAt }
    val recent = thoughts.sortedByDescending { it.createdAt }.take(5)
    val dateFormat = remember { SimpleDateFormat("M월 d일 EEEE", Locale.KOREAN) }
    val reminderFormat = remember { SimpleDateFormat("M월 d일 a h:mm", Locale.KOREAN) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.primaryContainer)), RoundedCornerShape(24.dp)).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(dateFormat.format(now.time), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                Text("오늘도 좋은 하루 보내세요.", style = MaterialTheme.typography.headlineSmall)
                Text("잊고 싶지 않은 생각과 사람을 담아두세요.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DrawerActionTile("글로 기록하기", "생각 · 할 일", R.drawable.ic_nav_thought, onWrite, Modifier.weight(1f), true)
                DrawerActionTile("사람 추가하기", "연락처 불러오기", R.drawable.ic_nav_person, onAddPerson, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Button(onClick = onSpeak, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)) { Text("말로 기록하기", style = MaterialTheme.typography.titleMedium) }
        }
        item { Text("오늘까지의 알림 · ${pending.size}", style = MaterialTheme.typography.titleLarge) }
        if (pending.isEmpty()) item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) { Text("오늘 확인할 알림이 없어요.", modifier = Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(pending, key = { "alarm_${it.id}" }) { thought ->
            OutlinedCard(onClick = { onOpenThought(thought) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(thought.remindAt?.let { reminderFormat.format(Date(it)) }.orEmpty(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    Text(thought.content, style = MaterialTheme.typography.bodyLarge, maxLines = 3)
                }
            }
        }
        item {
            Text("오늘 할 일 · ${thoughts.count { it.status == ThoughtStatus.TODAY }}", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onSeeToday) { Text("오늘 할 일 보기") }
        }
        item { Text("최근 기록", style = MaterialTheme.typography.titleLarge) }
        if (recent.isEmpty()) item { Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) { Text("첫 생각을 남겨보세요.", modifier = Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) } }
        items(recent, key = { "recent_${it.id}" }) { thought ->
            Card(onClick = { onOpenThought(thought) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(thought.content, style = MaterialTheme.typography.bodyLarge, maxLines = 3)
                    Text(reminderFormat.format(Date(thought.createdAt)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
