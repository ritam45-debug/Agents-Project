package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val CleanMinimalismColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),        // Blue-600
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE), // Blue-100
    onPrimaryContainer = Color(0xFF1E40AF), // Blue-800
    secondary = Color(0xFF10B981),      // Emerald-500
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5), // Emerald-100
    onSecondaryContainer = Color(0xFF065F46), // Emerald-800
    background = Color(0xFFFBFCFF),     // Crisp Light Ice Background
    onBackground = Color(0xFF1E293B),   // Slate-800 Text
    surface = Color(0xFFFFFFFF),        // White Container Card Surfaces
    onSurface = Color(0xFF0F172A),       // Slate-900 Text
    surfaceVariant = Color(0xFFF1F5F9),  // Slate-100 Borders/Subtle highlights
    onSurfaceVariant = Color(0xFF475569) // Slate-600
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false, // Set to false to enforce our exact clean minimalist palette
  content: @Composable () -> Unit,
) {
  val colorScheme = CleanMinimalismColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
