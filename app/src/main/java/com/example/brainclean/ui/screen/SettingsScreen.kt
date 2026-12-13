package com.example.brainclean.ui.screen

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(onNotificationClick: () -> Unit, readingSize: Int = 0, onReadingSizeChange: (Int) -> Unit = {}) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("글자 크기", style = MaterialTheme.typography.titleLarge)
        Card {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("보통", "크게", "아주 크게").forEachIndexed { index, label ->
                    OutlinedButton(
                        onClick = { onReadingSizeChange(index) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        colors = if (readingSize == index) ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) else ButtonDefaults.outlinedButtonColors()
                    ) { Text(if (readingSize == index) "✓ $label" else label) }
                }
                Text("선택한 크기가 앱에 바로 적용됩니다.", style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("빠른 기록", style = MaterialTheme.typography.titleLarge)
        SettingsCard("알림창 빠른 입력", "알림에서 생각을 바로 기록할 수 있도록 알림 권한을 관리합니다.", onNotificationClick)
        SettingsCard("빠른 설정 타일 · 위젯", "알림창 편집에서 생각 추가 타일을 추가하거나 홈 화면에서 생각서랍 위젯을 선택하세요.")
        Text("환경 및 개인정보", style = MaterialTheme.typography.titleLarge)
        SettingsCard("앱 권한", "마이크와 알림 등 허용한 권한을 확인합니다.") {
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName)))
        }
        SettingsCard("화면 테마", "휴대전화의 라이트 · 다크 모드 설정을 따릅니다.") {
            context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS))
        }
        SettingsCard("사람 서랍", "직접 선택한 연락처 정보만 가져오며 원본 연락처를 수정하지 않습니다.")
        SettingsCard("앱 정보", "생각서랍 · 개인 기억 저장소")
    }
}

@Composable
private fun SettingsCard(title: String, detail: String, action: (() -> Unit)? = null) {
    val content: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 5.dp))
        }
    }
    if (action != null) OutlinedCard(onClick = action, modifier = Modifier.fillMaxWidth(), content = { content() })
    else Card(modifier = Modifier.fillMaxWidth(), content = { content() })
}
