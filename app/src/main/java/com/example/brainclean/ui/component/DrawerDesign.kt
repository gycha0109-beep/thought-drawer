package com.example.brainclean.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun DrawerSearch(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    BasicTextField(value = value, onValueChange = onChange, singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = c.onSurface),
        cursorBrush = SolidColor(c.primary), modifier = modifier,
        decorationBox = { inner ->
            Row(Modifier.fillMaxWidth().heightIn(min = 54.dp).background(c.surface, RoundedCornerShape(16.dp))
                .border(1.dp, c.outlineVariant, RoundedCornerShape(16.dp)).padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Canvas(Modifier.size(21.dp)) {
                    val r = size.width * .31f
                    drawCircle(c.onSurfaceVariant, r, Offset(size.width * .4f, size.height * .4f), style = Stroke(1.7.dp.toPx()))
                    drawLine(c.onSurfaceVariant, Offset(size.width * .63f, size.height * .63f), Offset(size.width * .94f, size.height * .94f), 1.7.dp.toPx(), StrokeCap.Round)
                }
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant)
                    inner()
                }
                if (value.isNotEmpty()) TextButton(onClick = { onChange("") }, contentPadding = PaddingValues(0.dp)) { Text("지우기") }
            }
        })
}

@Composable
fun DrawerPill(label: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Box(modifier.clip(CircleShape).background(if (active) c.primary else c.secondaryContainer)
        .semantics { selected = active }.clickable(role = Role.Button, onClick = onClick)
        .heightIn(min = 44.dp).padding(horizontal = 15.dp, vertical = 9.dp), contentAlignment = Alignment.Center) {
        Text(label, color = if (active) c.onPrimary else c.onSecondaryContainer,
            style = MaterialTheme.typography.labelLarge, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
fun DrawerEmpty(title: String, detail: String, people: Boolean = false, actionLabel: String? = null, onAction: () -> Unit = {}) {
    val c = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Canvas(Modifier.size(112.dp)) {
            val w = size.width
            drawCircle(c.secondaryContainer, w * .47f)
            val line = c.primary
            val sw = 2.3.dp.toPx()
            if (people) {
                drawCircle(line, w * .11f, Offset(w*.5f,w*.32f), style = Stroke(sw))
                drawArc(line, 180f, 180f, false, Offset(w*.27f,w*.47f), Size(w*.46f,w*.40f), style = Stroke(sw, cap = StrokeCap.Round))
                drawCircle(line, w*.065f, Offset(w*.76f,w*.43f), style = Stroke(sw))
            } else {
                drawRoundRect(c.surface, Offset(w*.24f,w*.22f), Size(w*.52f,w*.60f), androidx.compose.ui.geometry.CornerRadius(w*.055f))
                drawRoundRect(line, Offset(w*.24f,w*.22f), Size(w*.52f,w*.60f), androidx.compose.ui.geometry.CornerRadius(w*.055f), style = Stroke(sw))
                for (y in listOf(.40f,.52f,.64f)) drawLine(line, Offset(w*.35f,w*y), Offset(w*.63f,w*y), sw, StrokeCap.Round)
            }
            drawCircle(line, w*.025f, Offset(w*.86f,w*.20f))
            drawCircle(line, w*.018f, Offset(w*.13f,w*.69f))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Text(detail, color = c.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        if (actionLabel != null) Button(onClick = onAction, modifier = Modifier.heightIn(min = 52.dp), shape = CircleShape) { Text(actionLabel) }
    }
}

@Composable
fun DrawerActionTile(title: String, subtitle: String, icon: Int, onClick: () -> Unit, modifier: Modifier = Modifier, prominent: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(if (prominent) c.primary else c.secondaryContainer)
        .clickable(role = Role.Button, onClick = onClick).heightIn(min = 112.dp).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val ink = if (prominent) c.onPrimary else c.primary
        Icon(androidx.compose.ui.res.painterResource(icon), contentDescription = null, tint = ink, modifier = Modifier.size(28.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = if (prominent) c.onPrimary else c.onSurface)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = if (prominent) c.onPrimary else c.onSurfaceVariant)
    }
}
