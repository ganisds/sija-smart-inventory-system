package com.smkn7smg.sijainventory.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


private val LightColorScheme = lightColorScheme(

    primary             = AccentBlue,
    onPrimary           = White,
    primaryContainer    = AccentBlueLight,
    onPrimaryContainer  = Color(0xFF001B3E),

    secondary           = Gray70,
    onSecondary         = White,
    secondaryContainer  = Gray30,
    onSecondaryContainer= Gray80,

    tertiary            = StatusBorrowed,
    onTertiary          = White,
    tertiaryContainer   = StatusBorrowedContainer,
    onTertiaryContainer = Color(0xFF3A1200),

    error               = ErrorRed,
    onError             = OnError,
    errorContainer      = ErrorContainer,
    onErrorContainer    = OnErrorContainer,

    background          = White90,
    onBackground        = Black80,

    surface             = White,
    onSurface           = Black80,
    surfaceVariant      = Gray20,
    onSurfaceVariant    = Gray70,

    surfaceContainerLowest  = White,
    surfaceContainerLow     = Gray10,
    surfaceContainer        = Gray20,
    surfaceContainerHigh    = Gray30,
    surfaceContainerHighest = Gray40,

    outline             = Gray50,
    outlineVariant      = Gray40,

    inverseSurface      = Black80,
    inverseOnSurface    = Gray10,
    inversePrimary      = AccentBlueDark,

    scrim               = Color(0x52000000),
)

private val DarkColorScheme = darkColorScheme(

    primary             = AccentBlueDark,
    onPrimary           = Color(0xFF003063),
    primaryContainer    = Color(0xFF004CA0),
    onPrimaryContainer  = AccentBlueLight,

    secondary           = Gray40,
    onSecondary         = Black80,
    secondaryContainer  = Black60,
    onSecondaryContainer= Gray20,

    tertiary            = Color(0xFFFFB77C),
    onTertiary          = Color(0xFF4A1800),
    tertiaryContainer   = Color(0xFF6B2900),
    onTertiaryContainer = Color(0xFFFFDBCA),

    error               = Color(0xFFFFB4AB),
    onError             = Color(0xFF690005),
    errorContainer      = Color(0xFF93000A),
    onErrorContainer    = Color(0xFFFFDAD6),

    background          = Black90,
    onBackground        = Gray30,

    surface             = Black90,
    onSurface           = Gray30,
    surfaceVariant      = Black70,
    onSurfaceVariant    = Gray50,

    surfaceContainerLowest  = Black100,
    surfaceContainerLow     = Black90,
    surfaceContainer        = Black80,
    surfaceContainerHigh    = Black70,
    surfaceContainerHighest = Black60,

    outline             = Gray60,
    outlineVariant      = Black60,

    inverseSurface      = Gray20,
    inverseOnSurface    = Black80,
    inversePrimary      = AccentBlue,

    scrim               = Color(0x52000000),
)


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