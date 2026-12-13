package com.example.brainclean.ui.screen

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.brainclean.data.PeopleDatabase
import com.example.brainclean.data.PersonProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PeopleScreen() {
    val context = LocalContext.current
    val dao = remember(context) { PeopleDatabase.get(context).peopleDao() }
    val people by dao.observe().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var profile by remember { mutableStateOf<PersonProfile?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            scope.launch {
                try {
                    val imported = withContext(Dispatchers.IO) {
                        context.contentResolver.query(uri, arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER), null, null, null)?.use {
                            if (it.moveToFirst()) PersonProfile(name = it.getString(0).orEmpty(), phone = it.getString(1).orEmpty()) else null
                        }
                    }
                    if (imported != null) {
                        val digits = imported.phone.filter(Char::isDigit)
                        profile = people.firstOrNull { digits.isNotBlank() && it.phone.filter(Char::isDigit) == digits && it.name == imported.name } ?: imported
                        error = null
                    } else error = "연락처 정보를 읽지 못했습니다."
                } catch (e: Exception) {
                    error = "연락처 정보를 읽지 못했습니다."
                }
            }
        }
    }
    val current = profile
    BackHandler(enabled = current != null && !saving) { profile = null }
    if (current != null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { profile = null }, enabled = !saving) { Text("‹ 사람 서랍") }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(72.dp).align(Alignment.CenterHorizontally)) {
                Box(contentAlignment = Alignment.Center) { Text(current.name.take(1).ifBlank { "?" }, style = MaterialTheme.typography.headlineSmall) }
            }
            Text(if (current.id == 0L) "새 인물" else current.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
            ProfileField("이름", current.name) { profile = current.copy(name = it) }
            ProfileField("전화번호", current.phone) { profile = current.copy(phone = it) }
            ProfileField("관계", current.relationship) { profile = current.copy(relationship = it) }
            ProfileField("생일", current.birthday) { profile = current.copy(birthday = it) }
            ProfileField("직업 · 소속", current.occupation) { profile = current.copy(occupation = it) }
            ProfileField("취향 · 관심사", current.preferences, 2) { profile = current.copy(preferences = it) }
            ProfileField("기억해 둘 내용", current.memo, 5) { profile = current.copy(memo = it) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(enabled = current.name.isNotBlank() && !saving, modifier = Modifier.fillMaxWidth(), onClick = {
                saving = true
                scope.launch {
                    try {
                        dao.save(current.copy(name = current.name.trim()))
                        profile = null
                        error = null
                    } catch (e: Exception) { error = "저장하지 못했습니다. 다시 시도해 주세요." }
                    finally { saving = false }
                }
            }) { Text("프로필 저장") }
            if (current.id != 0L) TextButton(enabled = !saving, onClick = { confirmDelete = true }) { Text("프로필 삭제", color = MaterialTheme.colorScheme.error) }
        }
        if (confirmDelete) AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("프로필을 삭제할까요?") },
            text = { Text("생각서랍의 프로필만 삭제됩니다. 휴대전화 연락처는 변경하지 않습니다.") },
            confirmButton = { TextButton(onClick = {
                confirmDelete = false
                saving = true
                scope.launch {
                    try { dao.delete(current); profile = null; error = null }
                    catch (e: Exception) { error = "삭제하지 못했습니다." }
                    finally { saving = false }
                }
            }) { Text("삭제") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("취소") } }
        )
    } else {
        val filtered = people.filter { person ->
            listOf(person.name, person.phone, person.relationship, person.birthday, person.occupation, person.preferences, person.memo).any { it.contains(query.trim(), ignoreCase = true) }
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Text("소중한 사람을 기억하는 공간", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true, placeholder = { Text("이름 · 관계 · 기억 검색") }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
            }
            item {
                OutlinedCard(onClick = {
                    try { picker.launch(Intent(Intent.ACTION_PICK).setType(Phone.CONTENT_TYPE)) }
                    catch (e: Exception) { Toast.makeText(context, "연락처 앱을 열 수 없습니다.", Toast.LENGTH_SHORT).show() }
                }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("＋ 연락처에서 불러오기", style = MaterialTheme.typography.titleMedium)
                        Text("선택한 사람의 이름과 번호만 가져옵니다.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                TextButton(onClick = { profile = PersonProfile(); error = null }) { Text("직접 프로필 만들기") }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("나의 사람 · ${people.size}", style = MaterialTheme.typography.titleMedium)
            }
            if (filtered.isEmpty()) item { Text(if (people.isEmpty()) "아직 기록한 사람이 없습니다." else "검색 결과가 없습니다.", modifier = Modifier.padding(vertical = 20.dp)) }
            items(filtered, key = { it.id }) { person ->
                Card(modifier = Modifier.fillMaxWidth().clickable { profile = person; error = null }, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(48.dp)) {
                            Box(contentAlignment = Alignment.Center) { Text(person.name.take(1), style = MaterialTheme.typography.titleLarge) }
                        }
                        Column(Modifier.weight(1f)) {
                            Text(person.name, style = MaterialTheme.typography.titleMedium)
                            Text(listOf(person.relationship, person.occupation).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "기억을 추가해 보세요" }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("›", color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileField(label: String, value: String, lines: Int = 1, onChange: (String) -> Unit) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth(), minLines = lines, singleLine = lines == 1)
}
