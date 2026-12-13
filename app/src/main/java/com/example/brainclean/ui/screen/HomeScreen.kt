package com.example.brainclean.ui.screen

import androidx.compose.foundation.layout.*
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
            Text("잊기 전에 담아두세요.", style = MaterialTheme.typography.headlineSmall)
            Text(dateFormat.format(now.time), color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Button(onClick = onWrite, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("글로 기록하기", style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onSpeak, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("말로 기록하기", style = MaterialTheme.typography.titleMedium) }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onClick = onAddPerson, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("사람 추가하기", style = MaterialTheme.typography.titleMedium) }
        }
        item { Text("오늘까지의 알림 · ${pending.size}", style = MaterialTheme.typography.titleLarge) }
        if (pending.isEmpty()) item {
            Text("오늘 확인할 알림이 없어요.", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        if (recent.isEmpty()) item { Text("첫 생각을 남겨보세요.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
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
