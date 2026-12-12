package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PmsLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = PureWhite,
    primaryContainer = AquaSurfaceTint,
    onPrimaryContainer = TealDeep,
    secondary = TealMedium,
    onSecondary = PureWhite,
    secondaryContainer = SoftMintCard,
    onSecondaryContainer = TealDeep,
    tertiary = TealVivid,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = TealDeep,
    background = IceBackground,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = AquaSurfaceTint,
    onSurfaceVariant = SlateMuted,
    outline = OutlineTeal,
    outlineVariant = Color(0xFFDCEEEE),
    error = CoralError,
    onError = PureWhite,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

private val PmsDarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = TealDeep,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = AquaLight,
    secondary = AquaAccent,
    onSecondary = TealDeep,
    secondaryContainer = DarkCard,
    onSecondaryContainer = DarkOnSurface,
    tertiary = AmberGold,
    onTertiary = SlateInk,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceVariant,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkCard,
    onSurfaceVariant = Color(0xFFA2C4C7),
    outline = Color(0xFF285055),
    error = Color(0xFFEF9A9A),
    onError = Color(0xFF5D0000)
)

val PmsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PmsCarWashTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PmsDarkColorScheme else PmsLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PmsTypography,
        shapes = PmsShapes,
        content = content
    )
}
