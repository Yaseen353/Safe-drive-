package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = FairGoMint,
    onPrimary = Color.White,
    primaryContainer = FairGoMintContainer,
    onPrimaryContainer = OnFairGoMintContainer,
    secondary = FairGoSlate,
    onSecondary = Color.White,
    secondaryContainer = FairGoSlateContainer,
    onSecondaryContainer = OnFairGoSlateContainer,
    tertiary = FairGoAmber,
    onTertiary = FairGoSlateDeep,
    tertiaryContainer = FairGoAmberContainer,
    onTertiaryContainer = Color(0xFF78350F),
    background = FairGoCanvas,
    onBackground = FairGoInk,
    surface = FairGoWhite,
    onSurface = FairGoInk,
    surfaceVariant = FairGoSoftGrey,
    onSurfaceVariant = FairGoInkMuted,
    surfaceContainerLowest = FairGoWhite,
    surfaceContainerLow = Color(0xFFF1F5F9),
    surfaceContainer = FairGoSoftGrey,
    outline = FairGoBorder,
    outlineVariant = Color(0xFFD7E0EA),
    error = FairGoCoralSos,
    onError = Color.White,
    errorContainer = FairGoCoralContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkColorScheme = darkColorScheme(
    primary = FairGoMintLight,
    onPrimary = FairGoSlateDeep,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = FairGoMintContainer,
    secondary = Color(0xFFCBD5E1),
    onSecondary = FairGoSlateDeep,
    secondaryContainer = FairGoSlate,
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = CanvasDark,
    onBackground = InkLight,
    surface = SurfaceDark,
    onSurface = InkLight,
    surfaceVariant = SurfaceDarkVariant,
    onSurfaceVariant = InkLightMuted,
    surfaceContainerLowest = Color(0xFF0A101D),
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDarkVariant,
    outline = OutlineDark,
    outlineVariant = Color(0xFF283548),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val SafeRideShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SafeRideTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SafeRideShapes,
        content = content
    )
}
