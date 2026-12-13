package com.example.brainclean.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.brainclean.model.Thought
import com.example.brainclean.ui.component.ThoughtItem
import com.example.brainclean.ui.component.formatThoughtTimestamp

@Composable
fun LaterScreen(
    thoughts: List<Thought>,
    selectedThoughtIds: Set<Long>,
    onToggleSelection: (Long) -> Unit,
    onStartSelection: (Long) -> Unit,
    onMoveToInbox: (Long) -> Unit,
    onMoveToToday: (Long) -> Unit,
    onMarkDone: (Thought) -> Unit,
    onDeleteThought: (Thought) -> Unit,
    onEditThought: (Long, String) -> Unit,
    onSetReminder: (Long, Long) -> Unit,
    onClearReminder: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 16.dp)
                .testTag("later_list"),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (thoughts.isEmpty()) item {
                Text("나중에 볼 생각이 없어요.", modifier = Modifier.padding(vertical = 24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
            items(thoughts, key = { it.id }) { thought ->
                ThoughtItem(
                    thought = thought,
                    metadataText = formatThoughtTimestamp("기록", thought.createdAt),
                    isSelectionMode = selectedThoughtIds.isNotEmpty(),
                    isSelected = thought.id in selectedThoughtIds,
                    onToggleSelection = { onToggleSelection(thought.id) },
                    onStartSelection = { onStartSelection(thought.id) },
                    firstButtonText = "미분류",
                    secondButtonText = "오늘",
                    onFirstClick = { onMoveToInbox(thought.id) },
                    onSecondClick = { onMoveToToday(thought.id) },
                    onDoneClick = { onMarkDone(thought) },
                    onDeleteClick = { onDeleteThought(thought) },
                    onEditThought = { onEditThought(thought.id, it) },
                    onSetReminder = { onSetReminder(thought.id, it) },
                    onClearReminder = { onClearReminder(thought.id) }
                )
            }
        }
    }
}
