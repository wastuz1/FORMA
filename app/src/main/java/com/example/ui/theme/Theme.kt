package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemePreference(
    val key: String,
    val label: String,
    val isGlass: Boolean = false,
) {
    SYSTEM("SYSTEM", "Ikuti Sistem"),
    LIGHT("LIGHT", "Kertas Krem"),
    DARK("DARK", "Espresso Gelap"),
    LIQUID_GLASS_LIGHT("LIQUID_GLASS_LIGHT", "Liquid Glass", isGlass = true),
    LIQUID_GLASS_DARK("LIQUID_GLASS_DARK", "Glass Malam", isGlass = true);

    companion object {
        fun fromKey(key: String?): ThemePreference =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = SageSecondary,
    onSecondary = Color.White,
    secondaryContainer = SageContainer,
    onSecondaryContainer = SageOnContainer,
    tertiary = OchreTertiary,
    onTertiary = Color.White,
    tertiaryContainer = OchreContainer,
    onTertiaryContainer = OchreOnContainer,
    background = CreamPaper,
    onBackground = InkEspresso,
    surface = WarmCardSurface,
    onSurface = InkEspresso,
    surfaceVariant = RecessedPaper,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = WarmCardSurface,
    surfaceContainerLow = CreamPaper,
    surfaceContainer = RecessedPaper,
    surfaceContainerHigh = RecessedPaperDeep,
    outline = HairlineSand,
    outlineVariant = HairlineSand,
    error = EditorialCrimson,
    onError = Color.White,
    errorContainer = EditorialCrimsonContainer,
    onErrorContainer = EditorialCrimson,
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = EspressoDarkBg,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = TerracottaDarkOnContainer,
    secondary = SageDark,
    onSecondary = EspressoDarkBg,
    secondaryContainer = SageDarkContainer,
    onSecondaryContainer = SageDarkOnContainer,
    tertiary = OchreDark,
    onTertiary = EspressoDarkBg,
    tertiaryContainer = OchreDarkContainer,
    onTertiaryContainer = OchreDarkOnContainer,
    background = EspressoDarkBg,
    onBackground = InkCream,
    surface = EspressoDarkSurface,
    onSurface = InkCream,
    surfaceVariant = EspressoDarkRecessed,
    onSurfaceVariant = InkCreamSecondary,
    surfaceContainerLowest = EspressoDarkBg,
    surfaceContainerLow = EspressoDarkSurface,
    surfaceContainer = EspressoDarkRecessed,
    surfaceContainerHigh = Color(0xFF332D28),
    outline = EspressoDarkBorder,
    outlineVariant = EspressoDarkBorder,
    error = CrimsonDark,
    onError = EspressoDarkBg,
    errorContainer = CrimsonDarkContainer,
    onErrorContainer = CrimsonDark,
)

private val LiquidGlassLightColorScheme = lightColorScheme(
    primary = Color(0xFFD14E34),
    onPrimary = Color.White,
    primaryContainer = Color(0xB8FCE3DC),
    onPrimaryContainer = Color(0xFF6B2314),
    secondary = Color(0xFF3B7A54),
    onSecondary = Color.White,
    secondaryContainer = Color(0xB0D8EFE0),
    onSecondaryContainer = Color(0xFF183825),
    tertiary = Color(0xFFC4821E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xB8FDEBCB),
    onTertiaryContainer = Color(0xFF523406),
    background = GlassLightBg,
    onBackground = GlassLightInk,
    surface = GlassLightSurface,
    onSurface = GlassLightInk,
    surfaceVariant = GlassLightRecessed,
    onSurfaceVariant = GlassLightInkSecondary,
    surfaceContainerLowest = Color(0xB5FFFFFF),
    surfaceContainerLow = Color(0x99FFFFFF),
    surfaceContainer = Color(0x88FFFFFF),
    surfaceContainerHigh = Color(0xECF3F6FB),
    outline = GlassLightBorder,
    outlineVariant = GlassLightBorder,
    error = EditorialCrimson,
    onError = Color.White,
    errorContainer = Color(0xCCFCE4E4),
    onErrorContainer = EditorialCrimson,
)

private val LiquidGlassDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF7D61),
    onPrimary = Color(0xFF1C0C08),
    primaryContainer = Color(0x66D14E34),
    onPrimaryContainer = Color(0xFFFFE0D8),
    secondary = Color(0xFF72C48D),
    onSecondary = Color(0xFF0B2114),
    secondaryContainer = Color(0x4D3D8A5A),
    onSecondaryContainer = Color(0xFFD6F5E0),
    tertiary = Color(0xFFF2BA59),
    onTertiary = Color(0xFF231604),
    tertiaryContainer = Color(0x4DC88A2B),
    onTertiaryContainer = Color(0xFFFFEAC2),
    background = GlassDarkBg,
    onBackground = GlassDarkInk,
    surface = GlassDarkSurface,
    onSurface = GlassDarkInk,
    surfaceVariant = GlassDarkRecessed,
    onSurfaceVariant = GlassDarkInkSecondary,
    surfaceContainerLowest = Color(0x99121722),
    surfaceContainerLow = Color(0x85181F2D),
    surfaceContainer = Color(0x9E202838),
    surfaceContainerHigh = Color(0xEB1B2332),
    outline = GlassDarkBorder,
    outlineVariant = GlassDarkBorder,
    error = CrimsonDark,
    onError = Color(0xFF2B0D0D),
    errorContainer = Color(0x66B83B3B),
    onErrorContainer = Color(0xFFFFDADA),
)

val KalaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val LiquidGlassShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

val LocalKalaColors = staticCompositionLocalOf { LightKalaColors }

object KalaThemeTokens {
    val colors: KalaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalKalaColors.current
}

@Composable
fun KalaTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val (colorScheme, kalaColors, shapes) = when (themePreference) {
        ThemePreference.SYSTEM -> if (systemDark) {
            Triple(DarkColorScheme, DarkKalaColors, KalaShapes)
        } else {
            Triple(LightColorScheme, LightKalaColors, KalaShapes)
        }
        ThemePreference.LIGHT -> Triple(LightColorScheme, LightKalaColors, KalaShapes)
        ThemePreference.DARK -> Triple(DarkColorScheme, DarkKalaColors, KalaShapes)
        ThemePreference.LIQUID_GLASS_LIGHT -> Triple(
            LiquidGlassLightColorScheme,
            LiquidGlassLightKalaColors,
            LiquidGlassShapes,
        )
        ThemePreference.LIQUID_GLASS_DARK -> Triple(
            LiquidGlassDarkColorScheme,
            LiquidGlassDarkKalaColors,
            LiquidGlassShapes,
        )
    }

    CompositionLocalProvider(LocalKalaColors provides kalaColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KalaTypography,
            shapes = shapes,
            content = content,
        )
    }
}
