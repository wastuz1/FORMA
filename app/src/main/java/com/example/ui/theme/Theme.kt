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

enum class ThemePreference(val key: String, val label: String) {
    SYSTEM("SYSTEM", "Ikuti Sistem"),
    LIGHT("LIGHT", "Kertas Krem"),
    DARK("DARK", "Espresso Gelap");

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

val KalaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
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
    val useDark = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val kalaColors = if (useDark) DarkKalaColors else LightKalaColors

    CompositionLocalProvider(LocalKalaColors provides kalaColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = KalaTypography,
            shapes = KalaShapes,
            content = content,
        )
    }
}
