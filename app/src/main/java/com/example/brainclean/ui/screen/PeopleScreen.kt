package com.example.brainclean.ui.screen

import android.app.Activity
import android.content.Intent
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.brainclean.ui.component.DrawerSearch
import com.example.brainclean.ui.component.DrawerPill
import com.example.brainclean.ui.component.DrawerEmpty
import com.example.brainclean.ui.component.DrawerActionTile
import com.example.brainclean.R
import com.example.brainclean.data.PeopleDatabase
import com.example.brainclean.data.PersonProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PeopleScreen(addRequested: Boolean = false, onAddRequestConsumed: () -> Unit = {}) {
    val context = LocalContext.current
    val dao = remember(context) { PeopleDatabase.get(context).peopleDao() }
    val people by dao.observe().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("") }
    var relationshipFilter by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf(false) }
    var photoLoading by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf<PersonProfile?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && profile != null) {
            photoLoading = true
            scope.launch {
                try {
                    val photo = withContext(Dispatchers.IO) { readProfilePhoto(context.contentResolver, uri) }
                    if (photo != null) { profile = profile?.copy(photo = photo); error = null }
                    else error = "사진을 읽지 못했습니다."
                } catch (e: Exception) { error = "사진을 읽지 못했습니다." }
                finally { photoLoading = false }
            }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val uri = result.data?.data
        if (result.resultCode == Activity.RESULT_OK && uri != null) {
            scope.launch {
                try {
                    val imported = withContext(Dispatchers.IO) {
                        val basic = context.contentResolver.query(uri, arrayOf(Phone.DISPLAY_NAME, Phone.NUMBER), null, null, null)?.use {
                            if (it.moveToFirst()) PersonProfile(name = it.getString(0).orEmpty(), phone = it.getString(1).orEmpty()) else null
                        }
                        val thumbnail = runCatching {
                            context.contentResolver.query(uri, arrayOf(Phone.PHOTO_THUMBNAIL_URI), null, null, null)?.use {
                                if (it.moveToFirst()) it.getString(0)?.let { value ->
                                    readProfilePhoto(context.contentResolver, Uri.parse(value))
                                } else null
                            }
                        }.getOrNull()
                        basic?.copy(photo = thumbnail)
                    }
                    if (imported != null) {
                        val digits = imported.phone.filter(Char::isDigit)
                        profile = people.firstOrNull { digits.isNotBlank() && it.phone.filter(Char::isDigit) == digits && it.name == imported.name } ?: imported
                        editing = true
                        error = null
                    } else error = "연락처 정보를 읽지 못했습니다."
                } catch (e: Exception) {
                    error = "연락처 정보를 읽지 못했습니다."
                }
            }
        }
    }
    fun openContacts() {
        try { picker.launch(Intent(Intent.ACTION_PICK).setType(Phone.CONTENT_TYPE)) }
        catch (e: Exception) { Toast.makeText(context, "연락처 앱을 열 수 없습니다.", Toast.LENGTH_SHORT).show() }
    }
    LaunchedEffect(addRequested) {
        if (addRequested) {
            onAddRequestConsumed()
            openContacts()
        }
    }
    val current = profile
    BackHandler(enabled = current != null) { if (!saving && !photoLoading) profile = null }
    if (current != null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { profile = null }, enabled = !saving && !photoLoading) { Text("‹ 사람 서랍") }
                if (!editing) TextButton(onClick = { editing = true }) { Text("수정") }
            }
            ProfileAvatar(current.name, current.photo, Modifier.size(96.dp).align(Alignment.CenterHorizontally))
            if (editing) {
                Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(enabled = !photoLoading && !saving, onClick = {
                        try { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                    catch (e: Exception) { error = "사진 선택을 열 수 없습니다." }
                    }) { Text(if (photoLoading) "사진 불러오는 중…" else "사진 선택") }
                    if (current.photo != null) TextButton(enabled = !photoLoading && !saving, onClick = { profile = current.copy(photo = null) }) { Text("사진 제거") }
                }
            }
            Text(if (current.id == 0L) "새 인물" else current.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.align(Alignment.CenterHorizontally))
            if (!editing) {
                if (current.relationship.isNotBlank()) Text(current.relationship, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.CenterHorizontally))
                if (current.phone.isNotBlank()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(modifier = Modifier.weight(1f).heightIn(min = 52.dp), onClick = {
                            try { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", current.phone, null))) }
                            catch (e: Exception) { Toast.makeText(context, "전화 앱을 열 수 없습니다.", Toast.LENGTH_SHORT).show() }
                        }) { Text("전화") }
                        OutlinedButton(modifier = Modifier.weight(1f).heightIn(min = 52.dp), onClick = {
                            try { context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.fromParts("smsto", current.phone, null))) }
                            catch (e: Exception) { Toast.makeText(context, "문자 앱을 열 수 없습니다.", Toast.LENGTH_SHORT).show() }
                        }) { Text("문자") }
                    }
                }
                ProfileSection("기본 정보", listOf("전화번호" to current.phone, "생일" to current.birthday, "직업 · 소속" to current.occupation))
                ProfileSection("취향 · 관심사", listOf("" to current.preferences))
                ProfileSection("기억해 둘 내용", listOf("" to current.memo))
                Button(onClick = { editing = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("기억 추가 · 수정하기") }
            } else {
            ProfileField("이름", current.name) { profile = current.copy(name = it) }
            ProfileField("전화번호", current.phone) { profile = current.copy(phone = it) }
            ProfileField("관계", current.relationship) { profile = current.copy(relationship = it) }
            ProfileField("생일", current.birthday) { profile = current.copy(birthday = it) }
            ProfileField("직업 · 소속", current.occupation) { profile = current.copy(occupation = it) }
            ProfileField("취향 · 관심사", current.preferences, 2) { profile = current.copy(preferences = it) }
            ProfileField("기억해 둘 내용", current.memo, 5) { profile = current.copy(memo = it) }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(enabled = current.name.isNotBlank() && !saving && !photoLoading, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), onClick = {
                saving = true
                scope.launch {
                    try {
                        dao.save(current.copy(name = current.name.trim()))
                        editing = false
                        profile = null
                        error = null
                    } catch (e: Exception) { error = "저장하지 못했습니다. 다시 시도해 주세요." }
                    finally { saving = false }
                }
            }) { Text("프로필 저장") }
            if (current.id != 0L) TextButton(enabled = !saving && !photoLoading, onClick = { confirmDelete = true }) { Text("프로필 삭제", color = MaterialTheme.colorScheme.error) }
            }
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
            (relationshipFilter.isEmpty() || person.relationship.trim() == relationshipFilter) && (listOf(person.name, person.phone, person.relationship, person.birthday, person.occupation, person.preferences, person.memo).any { it.contains(query.trim(), ignoreCase = true) } || koreanInitials(person.name).contains(query.trim()))
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                DrawerSearch(query, { query = it }, "이름으로 검색하기", Modifier.fillMaxWidth())
            }
            item {
                val relationships = (listOf("가족", "친구", "거래처", "지인") + people.map { it.relationship.trim() }.filter { it.isNotBlank() }).distinct()
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerPill("전체", relationshipFilter.isEmpty(), { relationshipFilter = "" })
                    relationships.forEach { relation ->
                        DrawerPill(relation, relationshipFilter == relation, { relationshipFilter = relation })
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DrawerActionTile("연락처 불러오기", "휴대전화 연락처", R.drawable.ic_nav_person, ::openContacts, Modifier.weight(1f), true)
                    DrawerActionTile("직접 추가", "새 인물 기록", R.drawable.ic_nav_thought, { profile = PersonProfile(); editing = true; error = null }, Modifier.weight(1f))
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                Text("나의 사람 · ${people.size}명", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
            }
            if (filtered.isEmpty()) item { DrawerEmpty(if (people.isEmpty()) "소중한 사람을 기억해요" else "해당하는 사람이 없어요", if (people.isEmpty()) "생일, 취향, 나누었던 이야기까지\n한 사람씩 기억을 남겨보세요." else "다른 이름이나 관계로 검색해 보세요.", people = true) }
            items(filtered, key = { it.id }) { person ->
                Card(modifier = Modifier.fillMaxWidth().clickable { profile = person; editing = false; error = null }, shape = androidx.compose.foundation.shape.RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ProfileAvatar(person.name, person.photo, Modifier.size(48.dp))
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

@Composable
private fun ProfileSection(title: String, entries: List<Pair<String, String>>) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            val filled = entries.filter { it.second.isNotBlank() }
            if (filled.isEmpty()) Text("기억을 추가해 보세요.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            filled.forEach { (label, value) ->
                if (label.isNotBlank()) Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

internal fun koreanInitials(value: String): String = value.map { char ->
    if (char in '가'..'힣') "ㄱㄲㄴㄷㄸㄹㅁㅂㅃㅅㅆㅇㅈㅉㅊㅋㅌㅍㅎ"[(char.code - '가'.code) / 588] else char
}.joinToString("")
