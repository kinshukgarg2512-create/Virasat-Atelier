package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VirasatLightColorScheme = lightColorScheme(
    primary = RoyalBurgundy,
    onPrimary = IvoryParchment,
    primaryContainer = BurgundyTint,
    onPrimaryContainer = DeepBurgundy,
    secondary = AntiqueGold,
    onSecondary = CharcoalInk,
    secondaryContainer = GoldLight,
    onSecondaryContainer = DeepBurgundy,
    tertiary = EmeraldAccent,
    onTertiary = IvoryParchment,
    tertiaryContainer = EmeraldTint,
    onTertiaryContainer = EmeraldAccent,
    background = IvoryParchment,
    onBackground = CharcoalInk,
    surface = AlabasterPaper,
    onSurface = CharcoalInk,
    surfaceVariant = WarmLinen,
    onSurfaceVariant = SepiaSlate,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = AlabasterPaper,
    surfaceContainer = WarmLinen,
    surfaceContainerHigh = ParchmentMuted,
    outline = AntiqueGold,
    outlineVariant = GoldHairline,
    error = TerracottaError,
    onError = Color.White,
    errorContainer = TerracottaTint,
    onErrorContainer = TerracottaError
)

private val VirasatDarkColorScheme = darkColorScheme(
    primary = AntiqueGold,
    onPrimary = DeepBurgundy,
    primaryContainer = RoyalBurgundy,
    onPrimaryContainer = GoldLight,
    secondary = BurgundySoft,
    onSecondary = SalonText,
    secondaryContainer = SalonSurfaceElevated,
    onSecondaryContainer = GoldLight,
    tertiary = Color(0xFF4F9D8F),
    onTertiary = Color(0xFF06251F),
    tertiaryContainer = EmeraldAccent,
    onTertiaryContainer = EmeraldTint,
    background = SalonObsidian,
    onBackground = SalonText,
    surface = SalonSurface,
    onSurface = SalonText,
    surfaceVariant = SalonSurfaceElevated,
    onSurfaceVariant = SalonMuted,
    outline = AntiqueGold,
    outlineVariant = GoldHairline,
    error = Color(0xFFE07A86),
    onError = Color(0xFF3E0812)
)

val VirasatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VirasatAtelierTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Keep the signature warm ivory royal parchment aesthetic intentional rather than dynamic system colors
    val colorScheme = if (darkTheme) VirasatDarkColorScheme else VirasatLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VirasatTypography,
        shapes = VirasatShapes,
        content = content
    )
}
