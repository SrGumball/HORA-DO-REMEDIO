package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = MedicalTealDark,
    secondary = MedicalTealSecondaryDark,
    tertiary = AccentCoralDark,
    background = BackgroundDeepDark,
    surface = SurfaceCardDark,
    onPrimary = BackgroundDeepDark,
    onSecondary = BackgroundDeepDark,
    onTertiary = BackgroundDeepDark,
    onBackground = TextLight,
    onSurface = TextLight,
    surfaceVariant = SoftTealDark,
    onSurfaceVariant = TextMutedLight
)

private val LightColorScheme = lightColorScheme(
    primary = MedicalTealLight,
    secondary = MedicalTealSecondaryLight,
    tertiary = AccentCoralLight,
    background = BackgroundSoftLight,
    surface = SurfacePureLight,
    onPrimary = SurfacePureLight,
    onSecondary = SurfacePureLight,
    onTertiary = SurfacePureLight,
    onBackground = TextDark,
    onSurface = TextDark,
    surfaceVariant = SoftTealLight,
    onSurfaceVariant = TextMutedDark
)

@Composable
fun HoraDoRemedioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disable by default for elderly high-contrast brand recognition
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Wrapper for template compliance
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    HoraDoRemedioTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
