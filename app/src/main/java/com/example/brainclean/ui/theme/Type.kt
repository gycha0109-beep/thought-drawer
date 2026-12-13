package com.example.brainclean.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

fun drawerTypography(scale: Float = 1f): Typography {
    fun style(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
        TextStyle(fontWeight = weight, fontSize = (size * scale).sp, lineHeight = (line * scale).sp)
    return Typography(
        headlineSmall = style(26, 35, FontWeight.Bold),
        titleLarge = style(23, 31, FontWeight.Bold),
        titleMedium = style(18, 26, FontWeight.SemiBold),
        bodyLarge = style(18, 27),
        bodyMedium = style(16, 24),
        bodySmall = style(14, 21),
        labelLarge = style(16, 23, FontWeight.Medium),
        labelMedium = style(14, 21, FontWeight.Medium),
        labelSmall = style(12, 18, FontWeight.Medium)
    )
}
val Typography = drawerTypography()
