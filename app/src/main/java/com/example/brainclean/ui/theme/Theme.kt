package com.example.brainclean.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val Light = lightColorScheme(
    primary = Color(0xFF4D6534), onPrimary = Color.White,
    primaryContainer = Color(0xFFE4EBD5), onPrimaryContainer = Color(0xFF233C20),
    secondary = Color(0xFF62684F), secondaryContainer = Color(0xFFF0E7D7),
    onSecondaryContainer = Color(0xFF383B2A),
    background = Color(0xFFF8F2E9), onBackground = Color(0xFF242720),
    surface = Color(0xFFFFFCF6), onSurface = Color(0xFF242720),
    surfaceVariant = Color(0xFFE9E7DD), onSurfaceVariant = Color(0xFF56594E),
    outline = Color(0xFF77796E), outlineVariant = Color(0xFFE0D6C6),
    surfaceContainer = Color(0xFFF0EDE4), surfaceContainerLow = Color(0xFFF7F3EB),
    surfaceContainerHigh = Color(0xFFECE8DF)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFB6D3A9), onPrimary = Color(0xFF233C20),
    primaryContainer = Color(0xFF344D30), onPrimaryContainer = Color(0xFFDDE9D5),
    secondary = Color(0xFFCBCEAF), secondaryContainer = Color(0xFF424634),
    onSecondaryContainer = Color(0xFFE8EAD0),
    background = Color(0xFF191C17), onBackground = Color(0xFFE7E9DF),
    surface = Color(0xFF21251E), onSurface = Color(0xFFE7E9DF),
    surfaceVariant = Color(0xFF41463B), onSurfaceVariant = Color(0xFFC4C9BB),
    outline = Color(0xFF92998A), outlineVariant = Color(0xFF41463B),
    surfaceContainer = Color(0xFF292D26), surfaceContainerLow = Color(0xFF20241D),
    surfaceContainerHigh = Color(0xFF33382E)
)

@Composable
fun BrainCleanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    readingSize: Int = readReadingSize(LocalContext.current),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) Dark else Light,
        typography = drawerTypography(when (readingSize) { 1 -> 1.1f; 2 -> 1.2f; else -> 1f }),
        shapes = Shapes(
            small = RoundedCornerShape(10.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(22.dp)
        ),
        content = content
    )
}

fun readReadingSize(context: Context): Int =
    context.getSharedPreferences("drawer_display", Context.MODE_PRIVATE).getInt("reading_size", 0).coerceIn(0, 2)

fun saveReadingSize(context: Context, size: Int) {
    context.getSharedPreferences("drawer_display", Context.MODE_PRIVATE).edit().putInt("reading_size", size.coerceIn(0, 2)).apply()
}
