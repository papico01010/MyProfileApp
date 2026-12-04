package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// 프루티거 에어로 스타일을 유지하기 위한 밝은 라이트 테마 전용 ColorScheme
private val AeroLightColorScheme = lightColorScheme(
    primary = AeroAzurePrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F4FF),
    onPrimaryContainer = AeroTextDark,
    secondary = AeroTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD2FBF3),
    onSecondaryContainer = AeroTextDark,
    tertiary = AeroLimeEnd,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE7FCD4),
    onTertiaryContainer = AeroTextDark,
    background = AeroIceWhite,
    onBackground = AeroTextDark,
    surface = Color(0xCCFFFFFF),
    onSurface = AeroTextDark,
    surfaceVariant = Color(0xB3E3F7FF),
    onSurfaceVariant = AeroTextMuted,
    outline = AeroGlassBorder
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AeroLightColorScheme,
        typography = Typography,
        content = content
    )
}
