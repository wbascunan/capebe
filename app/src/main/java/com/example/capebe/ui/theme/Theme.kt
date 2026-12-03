package com.example.capebe.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Navy200,
    onPrimary = Navy900,
    primaryContainer = Navy500,
    onPrimaryContainer = Navy50,
    secondary = Slate200,
    onSecondary = InkDark,
    secondaryContainer = NightSurfaceVariant,
    onSecondaryContainer = NightOnSurface,
    tertiary = Sky100,
    onTertiary = Navy900,
    background = NightBackground,
    onBackground = NightOnSurface,
    surface = NightSurface,
    onSurface = NightOnSurface,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = Slate200,
    outline = Color(0xFF5A6878),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF5F1111)
)

private val LightColorScheme = lightColorScheme(
    primary = Navy700,
    onPrimary = Color.White,
    primaryContainer = Navy100,
    onPrimaryContainer = Navy900,
    secondary = Slate600,
    onSecondary = Color.White,
    secondaryContainer = Navy50,
    onSecondaryContainer = Navy900,
    tertiary = Sky500,
    onTertiary = Color.White,
    tertiaryContainer = Sky100,
    onTertiaryContainer = Navy900,
    background = Surface0,
    onBackground = InkDark,
    surface = SurfaceWhite,
    onSurface = InkDark,
    surfaceVariant = Navy50,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Color(0xFFE2E7EE),
    error = ErrorRed,
    onError = Color.White
)

private val CapebeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun CAPEBETheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Desactivado para mantener la identidad de color de CAPEBE en todos los equipos
    dynamicColor: Boolean = false,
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
        shapes = CapebeShapes,
        content = content
    )
}
