package com.smkn7smg.sijainventory.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── Brand colors ─────────────────────────────────────────────────────────────

private val Blue10  = Color(0xFF001B3E)
private val Blue20  = Color(0xFF003063)
private val Blue40  = Color(0xFF185EA5)
private val Blue80  = Color(0xFFADC8FF)
private val Blue90  = Color(0xFFD6E3FF)
private val Blue95  = Color(0xFFECF0FF)

private val Teal40  = Color(0xFF006B5F)
private val Teal80  = Color(0xFF4FDBC8)
private val Teal90  = Color(0xFFAFF2E6)

private val Amber40 = Color(0xFF785900)
private val Amber80 = Color(0xFFEFBD48)
private val Amber90 = Color(0xFFFFDF99)

private val Red40   = Color(0xFFBA1A1A)
private val Red80   = Color(0xFFFFB4AB)
private val Red90   = Color(0xFFFFDAD6)

private val Neutral10  = Color(0xFF1A1B1F)
private val Neutral20  = Color(0xFF2F3033)
private val Neutral90  = Color(0xFFE3E2E6)
private val Neutral95  = Color(0xFFF1F0F4)
private val Neutral99  = Color(0xFFFCFCFF)

private val NeutralVar30 = Color(0xFF45474F)
private val NeutralVar50 = Color(0xFF767680)
private val NeutralVar80 = Color(0xFFC5C6D0)
private val NeutralVar90 = Color(0xFFE2E1EC)

// ─── Light color scheme ───────────────────────────────────────────────────────

private val LightColorScheme = lightColorScheme(
    primary              = Blue40,
    onPrimary            = Color.White,
    primaryContainer     = Blue90,
    onPrimaryContainer   = Blue10,

    secondary            = Teal40,
    onSecondary          = Color.White,
    secondaryContainer   = Teal90,
    onSecondaryContainer = Color(0xFF002019),

    tertiary             = Amber40,
    onTertiary           = Color.White,
    tertiaryContainer    = Amber90,
    onTertiaryContainer  = Color(0xFF261A00),

    error                = Red40,
    onError              = Color.White,
    errorContainer       = Red90,
    onErrorContainer     = Color(0xFF410002),

    background           = Neutral99,
    onBackground         = Neutral10,

    surface              = Neutral99,
    onSurface            = Neutral10,
    surfaceVariant       = NeutralVar90,
    onSurfaceVariant     = NeutralVar30,
    surfaceContainerLow  = Neutral95,
    surfaceContainerHigh = Neutral90,
    surfaceContainerHighest = NeutralVar90,

    outline              = NeutralVar50,
    outlineVariant       = NeutralVar80,
    inverseSurface       = Neutral20,
    inverseOnSurface     = Neutral95,
    inversePrimary       = Blue80,
)

// ─── Dark color scheme ────────────────────────────────────────────────────────

private val DarkColorScheme = darkColorScheme(
    primary              = Blue80,
    onPrimary            = Blue20,
    primaryContainer     = Color(0xFF004CA0),
    onPrimaryContainer   = Blue90,

    secondary            = Teal80,
    onSecondary          = Color(0xFF003731),
    secondaryContainer   = Color(0xFF005048),
    onSecondaryContainer = Teal90,

    tertiary             = Amber80,
    onTertiary           = Color(0xFF3F2E00),
    tertiaryContainer    = Color(0xFF5C4300),
    onTertiaryContainer  = Amber90,

    error                = Red80,
    onError              = Color(0xFF690005),
    errorContainer       = Color(0xFF93000A),
    onErrorContainer     = Red90,

    background           = Neutral10,
    onBackground         = Neutral90,

    surface              = Neutral10,
    onSurface            = Neutral90,
    surfaceVariant       = NeutralVar30,
    onSurfaceVariant     = NeutralVar80,
    surfaceContainerLow  = Neutral20,
    surfaceContainerHigh = Color(0xFF3A3B3F),
    surfaceContainerHighest = NeutralVar30,

    outline              = NeutralVar50,
    outlineVariant       = NeutralVar30,
    inverseSurface       = Neutral90,
    inverseOnSurface     = Neutral20,
    inversePrimary       = Blue40,
)

// ─── Theme entry point ────────────────────────────────────────────────────────

@Composable
fun SIJASmartInventoryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}