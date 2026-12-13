package com.example.brainclean.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.brainclean.model.Thought
import com.example.brainclean.ui.component.DrawerEmpty
import com.example.brainclean.ui.component.ThoughtItem
import com.example.brainclean.ui.component.formatThoughtTimestamp

@Composable
fun InboxScreen(
    thoughts: List<Thought>,
    selectedThoughtIds: Set<Long>,
    onAddThought: (String) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onStartSelection: (Long) -> Unit,
    onMoveToToday: (Long) -> Unit,
    onMoveToLater: (Long) -> Unit,
    onMarkDone: (Thought) -> Unit,
    onDeleteThought: (Thought) -> Unit,
    onEditThought: (Long, String) -> Unit,
    onSetReminder: (Long, Long) -> Unit,
    onClearReminder: (Long) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("inbox_list"),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (thoughts.isEmpty()) item {
                DrawerEmpty("생각을 담아두는 공간", "할 일이나 문득 떠오른 생각을\n잊기 전에 기록해 보세요.", actionLabel = "첫 생각 기록하기", onAction = { onAddThought("") })
            }
            items(thoughts, key = { it.id }) { thought ->
                ThoughtItem(
                    thought = thought,
                    metadataText = formatThoughtTimestamp("기록", thought.createdAt),
                    isSelectionMode = selectedThoughtIds.isNotEmpty(),
                    isSelected = thought.id in selectedThoughtIds,
                    onToggleSelection = { onToggleSelection(thought.id) },
                    onStartSelection = { onStartSelection(thought.id) },
                    firstButtonText = "오늘",
                    secondButtonText = "나중에",
                    onFirstClick = { onMoveToToday(thought.id) },
                    onSecondClick = { onMoveToLater(thought.id) },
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
