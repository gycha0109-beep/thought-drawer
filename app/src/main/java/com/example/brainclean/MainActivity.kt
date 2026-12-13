package com.example.brainclean

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import com.example.brainclean.ui.component.DrawerSearch
import com.example.brainclean.ui.component.DrawerPill
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.foundation.layout.heightIn
import com.example.brainclean.ui.screen.HomeScreen
import com.example.brainclean.ui.theme.readReadingSize
import com.example.brainclean.ui.theme.saveReadingSize
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import com.example.brainclean.capture.CaptureNotificationManager
import com.example.brainclean.model.Thought
import com.example.brainclean.model.ThoughtStatus
import com.example.brainclean.reminder.ThoughtReminderReceiver
import com.example.brainclean.ui.screen.DoneScreen
import com.example.brainclean.ui.screen.InboxScreen
import com.example.brainclean.ui.screen.LaterScreen
import com.example.brainclean.ui.screen.TodayScreen
import com.example.brainclean.ui.screen.PeopleScreen
import com.example.brainclean.ui.screen.SettingsScreen
import com.example.brainclean.model.CaptureSource
import com.example.brainclean.ui.theme.BrainCleanTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var thoughtViewModel: ThoughtViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        thoughtViewModel = ViewModelProvider(this)[ThoughtViewModel::class.java]
        ThoughtReminderReceiver.createNotificationChannel(this)

        setContent {
            var readingSize by remember { mutableStateOf(readReadingSize(this)) }
            BrainCleanTheme(readingSize = readingSize) {
                BrainCleanApp(thoughtViewModel, readingSize) { size ->
                    saveReadingSize(this, size)
                    readingSize = size
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::thoughtViewModel.isInitialized) {
            thoughtViewModel.syncScheduledReminders()
            CaptureNotificationManager.ensureVisible(this)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrainCleanApp(thoughtViewModel: ThoughtViewModel, readingSize: Int = 0, onReadingSizeChange: (Int) -> Unit = {}) {
    val context = LocalContext.current
    var section by rememberSaveable { mutableStateOf("home") }
    var addPersonRequested by rememberSaveable { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var confirmBulkDelete by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Thought?>(null) }
    BackHandler(enabled = section != "home") { section = "home" }
    var hasNotificationRuntimePermission by remember {
        mutableStateOf(CaptureNotificationManager.hasRuntimePermission(context))
    }
    val uiState by thoughtViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val currentTab = uiState.selectedTab
    var selectedThoughtIds by remember(currentTab) { mutableStateOf(emptySet<Long>()) }
    val searchQuery = uiState.searchQueries[currentTab].orEmpty()
    val sortOption = uiState.sortOption
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationRuntimePermission = granted ||
            CaptureNotificationManager.hasRuntimePermission(context)
        if (hasNotificationRuntimePermission) {
            CaptureNotificationManager.ensureVisible(context)
        }
    }

    LaunchedEffect(thoughtViewModel) {
        thoughtViewModel.events.collect { event ->
            when (event) {
                ThoughtUiEvent.RequestExactAlarmPermission -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                    }
                }

                ThoughtUiEvent.RequestNotificationPermission -> {
                    if (
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !CaptureNotificationManager.hasRuntimePermission(context)
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        CaptureNotificationManager.ensureVisible(context)
                    }
                }
            }
        }
    }

    fun applySearchAndSort(thoughts: List<Thought>): List<Thought> {
        val filteredThoughts = if (searchQuery.isBlank()) {
            thoughts
        } else {
            thoughts.filter { thought ->
                thought.content.contains(searchQuery.trim(), ignoreCase = true)
            }
        }

        return when (sortOption) {
            ThoughtSortOption.RECENT -> filteredThoughts.sortedByDescending { it.createdAt }
            ThoughtSortOption.OLDEST -> filteredThoughts.sortedBy { it.createdAt }
            ThoughtSortOption.REMINDER -> filteredThoughts.sortedWith(
                compareBy<Thought>(
                    { it.remindAt == null },
                    { it.remindAt ?: Long.MAX_VALUE },
                    { -it.createdAt }
                )
            )
        }
    }

    val inboxThoughts = applySearchAndSort(
        uiState.thoughts.filter { it.status == ThoughtStatus.INBOX }
    )
    val todayThoughts = applySearchAndSort(
        uiState.thoughts.filter { it.status == ThoughtStatus.TODAY }
    )
    val laterThoughts = applySearchAndSort(
        uiState.thoughts.filter { it.status == ThoughtStatus.LATER }
    )
    val doneThoughts = applySearchAndSort(
        uiState.thoughts.filter { it.status == ThoughtStatus.DONE }
    )

    fun showUndoSnackbar(message: String, originalThought: Thought) {
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = "실행 취소",
                withDismissAction = true,
                duration = SnackbarDuration.Long
            )

            if (result == SnackbarResult.ActionPerformed) {
                thoughtViewModel.restoreThought(originalThought)
            }
        }
    }

    fun handleDone(thought: Thought) {
        thoughtViewModel.markThoughtDone(thought.id)
        showUndoSnackbar("완료로 이동했습니다", thought)
    }

    fun handleDelete(thought: Thought) { pendingDelete = thought }

    fun toggleSelection(thoughtId: Long) {
        selectedThoughtIds = if (thoughtId in selectedThoughtIds) {
            selectedThoughtIds - thoughtId
        } else {
            selectedThoughtIds + thoughtId
        }
    }

    fun startSelection(thoughtId: Long) {
        selectedThoughtIds = selectedThoughtIds + thoughtId
    }

    fun clearSelection() {
        selectedThoughtIds = emptySet()
    }

    fun deleteSelectedThoughts() {
        thoughtViewModel.deleteThoughts(selectedThoughtIds)
        clearSelection()
    }

    fun openCapture(voice: Boolean = false) {
        context.startActivity(Intent(context, QuickAddActivity::class.java)
            .putExtra(QuickAddActivity.EXTRA_CAPTURE_SOURCE, CaptureSource.APP.name)
            .putExtra(QuickAddActivity.EXTRA_START_VOICE, voice))
    }
    fun openThoughtTab(tab: ThoughtTab) {
        thoughtViewModel.updateSelectedTab(tab)
        thoughtViewModel.updateSearchQuery(tab, "")
        section = "thoughts"
        clearSelection()
    }
    pendingDelete?.let { thought ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("이 기록을 삭제할까요?") },
            text = { Text(thought.content, maxLines = 4) },
            confirmButton = { TextButton(onClick = {
                pendingDelete = null
                thoughtViewModel.deleteThought(thought.id)
                showUndoSnackbar("생각을 삭제했습니다", thought)
            }) { Text("삭제") } },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("취소") } }
        )
    }
    if (confirmBulkDelete) AlertDialog(
        onDismissRequest = { confirmBulkDelete = false },
        title = { Text("선택한 기록을 삭제할까요?") },
        text = { Text("선택한 ${selectedThoughtIds.size}개의 생각을 삭제합니다.") },
        confirmButton = { TextButton(onClick = { confirmBulkDelete = false; deleteSelectedThoughts() }) { Text("삭제") } },
        dismissButton = { TextButton(onClick = { confirmBulkDelete = false }) { Text("취소") } }
    )
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding().padding(horizontal = 20.dp)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 62.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (section == "home") Icon(painterResource(R.drawable.ic_nav_thought), contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Text(if (section == "thoughts" && selectedThoughtIds.isNotEmpty()) "${selectedThoughtIds.size}개 선택" else when (section) {
                        "home" -> "생각서랍"
                        "thoughts" -> "생각"
                        "people" -> "사람"
                        else -> "설정"
                    }, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                    if (section == "thoughts" && selectedThoughtIds.isNotEmpty()) {
                        TextButton(onClick = { confirmBulkDelete = true }) { Text("삭제") }
                        TextButton(onClick = ::clearSelection) { Text("취소") }
                    } else if (section == "home") {
                        TextButton(onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !CaptureNotificationManager.hasRuntimePermission(context)) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            else context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                        }) { Text("알림", color = MaterialTheme.colorScheme.primary) }
                    }
                }
                if (section == "thoughts") {
                    DrawerSearch(searchQuery, { thoughtViewModel.updateSearchQuery(currentTab, it) }, "생각 검색하기", Modifier.fillMaxWidth().testTag("search_input"))
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(ThoughtTab.INBOX to "모아둔 생각", ThoughtTab.TODAY to "오늘", ThoughtTab.LATER to "나중에", ThoughtTab.DONE to "완료").forEach { (tab, label) ->
                            DrawerPill(label, currentTab == tab, { thoughtViewModel.updateSelectedTab(tab) }, Modifier.testTag("tab_" + tab.name.lowercase()))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        val count = when (currentTab) { ThoughtTab.INBOX -> inboxThoughts.size; ThoughtTab.TODAY -> todayThoughts.size; ThoughtTab.LATER -> laterThoughts.size; ThoughtTab.DONE -> doneThoughts.size }
                        Text("${when (currentTab) { ThoughtTab.INBOX -> "모아둔 생각"; ThoughtTab.TODAY -> "오늘 할 일"; ThoughtTab.LATER -> "나중에"; ThoughtTab.DONE -> "완료" }} · ${count}건", style = MaterialTheme.typography.titleMedium)
                        Box {
                            TextButton(onClick = { sortMenu = true }) {
                                Text(when (sortOption) { ThoughtSortOption.RECENT -> "최신순"; ThoughtSortOption.OLDEST -> "오래된순"; ThoughtSortOption.REMINDER -> "알림순" } + " ▾")
                            }
                            DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                                listOf(ThoughtSortOption.RECENT to "최신순", ThoughtSortOption.OLDEST to "오래된순", ThoughtSortOption.REMINDER to "알림순").forEach { (option, label) ->
                                    DropdownMenuItem(text = { Text(label) }, onClick = { thoughtViewModel.setSortOption(option); sortMenu = false })
                                }
                            }
                        }
                    }
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        floatingActionButton = {
            if (section == "thoughts" && selectedThoughtIds.isEmpty()) {
                ExtendedFloatingActionButton(onClick = { openCapture() }, modifier = Modifier.testTag("add_thought_button"), shape = CircleShape, containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary, text = { Text("기록하기") }, icon = { Text("＋", style = MaterialTheme.typography.titleLarge) })
            }
        },
        bottomBar = {
            Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 5.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf(Triple("home", R.drawable.ic_nav_home, "홈"), Triple("thoughts", R.drawable.ic_nav_thought, "생각"), Triple("people", R.drawable.ic_nav_person, "사람"), Triple("settings", R.drawable.ic_nav_settings, "설정")).forEach { (key, symbol, title) ->
                        val active = section == key
                        val ink = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).semantics { selected = active }.clickable(role = Role.Tab) { section = key; clearSelection(); addPersonRequested = false }.testTag("section_" + key).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(Modifier.size(48.dp, 30.dp).background(if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface, CircleShape), contentAlignment = Alignment.Center) {
                                Icon(painterResource(symbol), contentDescription = null, tint = ink, modifier = Modifier.size(23.dp))
                            }
                            Text(title, color = ink, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (section) {
                "home" -> HomeScreen(uiState.thoughts, onWrite = { openCapture() }, onSpeak = { openCapture(true) }, onAddPerson = { addPersonRequested = true; section = "people" }, onOpenThought = { thought ->
                    openThoughtTab(ThoughtTab.valueOf(thought.status.name))
                    thoughtViewModel.updateSearchQuery(ThoughtTab.valueOf(thought.status.name), thought.content)
                }, onSeeToday = { openThoughtTab(ThoughtTab.TODAY) })
                "people" -> PeopleScreen(addPersonRequested, onAddRequestConsumed = { addPersonRequested = false })
                "settings" -> SettingsScreen(readingSize = readingSize, onReadingSizeChange = onReadingSizeChange, onNotificationClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !CaptureNotificationManager.hasRuntimePermission(context)) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                    }
                })
                else -> when (currentTab) {
                ThoughtTab.INBOX -> InboxScreen(
                    thoughts = inboxThoughts,
                    selectedThoughtIds = selectedThoughtIds,
                    onAddThought = { openCapture() },
                    onToggleSelection = ::toggleSelection,
                    onStartSelection = ::startSelection,
                    onMoveToToday = { thoughtViewModel.updateThoughtStatus(it, ThoughtStatus.TODAY) },
                    onMoveToLater = { thoughtViewModel.updateThoughtStatus(it, ThoughtStatus.LATER) },
                    onMarkDone = ::handleDone,
                    onDeleteThought = ::handleDelete,
                    onEditThought = thoughtViewModel::updateThoughtContent,
                    onSetReminder = thoughtViewModel::updateThoughtReminder,
                    onClearReminder = { thoughtViewModel.updateThoughtReminder(it, null) }
                )

                ThoughtTab.TODAY -> TodayScreen(
                    thoughts = todayThoughts,
                    selectedThoughtIds = selectedThoughtIds,
                    onToggleSelection = ::toggleSelection,
                    onStartSelection = ::startSelection,
                    onMoveToInbox = { thoughtViewModel.updateThoughtStatus(it, ThoughtStatus.INBOX) },
                    onMoveToLater = { thoughtViewModel.updateThoughtStatus(it, ThoughtStatus.LATER) },
                    onMarkDone = ::handleDone,
                    onDeleteThought = ::handleDelete,
                    onEditThought = thoughtViewModel::updateThoughtContent,
                    onSetReminder = thoughtViewModel::updateThoughtReminder,
                    onClearReminder = { thoughtViewModel.updateThoughtReminder(it, null) }
                )

                ThoughtTab.LATER -> LaterScreen(
                    thoughts = laterThoughts,
                    selectedThoughtIds = selectedThoughtIds,
                    onToggleSelection = ::toggleSelection,
                    onStartSelection = ::startSelection,
                    onMoveToInbox = { thoughtViewModel.updateThoughtStatus(it, ThoughtStatus.INBOX) },
                    onMoveToToday = { thoughtViewModel.updateThoughtStatus(it, ThoughtStatus.TODAY) },
                    onMarkDone = ::handleDone,
                    onDeleteThought = ::handleDelete,
                    onEditThought = thoughtViewModel::updateThoughtContent,
                    onSetReminder = thoughtViewModel::updateThoughtReminder,
                    onClearReminder = { thoughtViewModel.updateThoughtReminder(it, null) }
                )

                ThoughtTab.DONE -> DoneScreen(
                    thoughts = doneThoughts,
                    selectedThoughtIds = selectedThoughtIds,
                    onToggleSelection = ::toggleSelection,
                    onStartSelection = ::startSelection,
                    onMoveToInbox = { thoughtViewModel.updateThoughtStatus(it, ThoughtStatus.INBOX) },
                    onDeleteThought = ::handleDelete,
                    onEditThought = thoughtViewModel::updateThoughtContent
                )
                }
            }
        }
    }
}
