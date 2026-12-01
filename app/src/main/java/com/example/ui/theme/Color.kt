package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Warm Editorial Paper & Ink Palette (Light)
val CreamPaper = Color(0xFFFAF6F0)
val WarmCardSurface = Color(0xFFFFFDF9)
val RecessedPaper = Color(0xFFF2EAE0)
val RecessedPaperDeep = Color(0xFFE7DDD0)
val HairlineSand = Color(0xFFE4D9CA)

val InkEspresso = Color(0xFF1F1B18)
val InkSecondary = Color(0xFF6A6158)
val InkMuted = Color(0xFF9C9186)

val TerracottaPrimary = Color(0xFFC2593F)
val TerracottaContainer = Color(0xFFF9E3DC)
val TerracottaOnContainer = Color(0xFF6E2918)

val SageSecondary = Color(0xFF4B7355)
val SageContainer = Color(0xFFE2EDE4)
val SageOnContainer = Color(0xFF203C28)

val OchreTertiary = Color(0xFFC88A2B)
val OchreContainer = Color(0xFFFBF0DA)
val OchreOnContainer = Color(0xFF5D3C08)

val EditorialCrimson = Color(0xFFB83B3B)
val EditorialCrimsonContainer = Color(0xFFFCE4E4)

// Warm Espresso Dark Studio Palette
val EspressoDarkBg = Color(0xFF171412)
val EspressoDarkSurface = Color(0xFF211D1A)
val EspressoDarkRecessed = Color(0xFF2B2521)
val EspressoDarkBorder = Color(0xFF38312B)

val InkCream = Color(0xFFF5EFE6)
val InkCreamSecondary = Color(0xFFB8ADA0)
val InkCreamMuted = Color(0xFF83786C)

val TerracottaDark = Color(0xFFE07A5F)
val TerracottaDarkContainer = Color(0xFF4B241B)
val TerracottaDarkOnContainer = Color(0xFFFFDAD1)

val SageDark = Color(0xFF7FA889)
val SageDarkContainer = Color(0xFF213627)
val SageDarkOnContainer = Color(0xFFCFE6D4)

val OchreDark = Color(0xFFE5AB4F)
val OchreDarkContainer = Color(0xFF453110)
val OchreDarkOnContainer = Color(0xFFFEE4B8)

val CrimsonDark = Color(0xFFE66D6D)
val CrimsonDarkContainer = Color(0xFF4C1F1F)

// iOS-style Liquid Glass Light Palette
val GlassLightBg = Color(0xFFEBF0F7)
val GlassLightSurface = Color(0x96FFFFFF)
val GlassLightRecessed = Color(0x66FFFFFF)
val GlassLightRecessedStrong = Color(0x8CDCE3EE)
val GlassLightBorder = Color(0xCCFFFFFF)
val GlassLightInk = Color(0xFF14171F)
val GlassLightInkSecondary = Color(0xFF4C5364)
val GlassLightInkMuted = Color(0xFF767F92)

// iOS-style Liquid Glass Dark Palette
val GlassDarkBg = Color(0xFF0C1018)
val GlassDarkSurface = Color(0x7A1B2230)
val GlassDarkRecessed = Color(0x24FFFFFF)
val GlassDarkRecessedStrong = Color(0x3BFFFFFF)
val GlassDarkBorder = Color(0x52FFFFFF)
val GlassDarkInk = Color(0xFFF6F8FC)
val GlassDarkInkSecondary = Color(0xFFBCC4D4)
val GlassDarkInkMuted = Color(0xFF8A94A8)

@Immutable
data class KalaColors(
    val hairlineBorder: Color,
    val recessedSurface: Color,
    val recessedSurfaceStrong: Color,
    val inkMuted: Color,
    val sageAccent: Color,
    val sageContainer: Color,
    val sageOnContainer: Color,
    val ochreAccent: Color,
    val ochreContainer: Color,
    val ochreOnContainer: Color,
    val heatmapLevel0: Color,
    val heatmapLevel1: Color,
    val heatmapLevel2: Color,
    val heatmapLevel3: Color,
    val heatmapLevel4: Color,
    val isDark: Boolean,
    val isLiquidGlass: Boolean = false,
    val glassSpecularTop: Color = Color.Transparent,
    val glassSpecularBottom: Color = Color.Transparent,
    val glassRimTop: Color = Color.Transparent,
    val glassRimBottom: Color = Color.Transparent,
    val glassPillActive: Color = Color.Transparent,
)

val LightKalaColors = KalaColors(
    hairlineBorder = HairlineSand,
    recessedSurface = RecessedPaper,
    recessedSurfaceStrong = RecessedPaperDeep,
    inkMuted = InkMuted,
    sageAccent = SageSecondary,
    sageContainer = SageContainer,
    sageOnContainer = SageOnContainer,
    ochreAccent = OchreTertiary,
    ochreContainer = OchreContainer,
    ochreOnContainer = OchreOnContainer,
    heatmapLevel0 = Color(0xFFEEE6DA),
    heatmapLevel1 = Color(0xFFF3CFC4),
    heatmapLevel2 = Color(0xFFE39E8B),
    heatmapLevel3 = Color(0xFFC2593F),
    heatmapLevel4 = Color(0xFF8A3420),
    isDark = false,
)

val DarkKalaColors = KalaColors(
    hairlineBorder = EspressoDarkBorder,
    recessedSurface = EspressoDarkRecessed,
    recessedSurfaceStrong = Color(0xFF3A322C),
    inkMuted = InkCreamMuted,
    sageAccent = SageDark,
    sageContainer = SageDarkContainer,
    sageOnContainer = SageDarkOnContainer,
    ochreAccent = OchreDark,
    ochreContainer = OchreDarkContainer,
    ochreOnContainer = OchreDarkOnContainer,
    heatmapLevel0 = Color(0xFF2B2521),
    heatmapLevel1 = Color(0xFF5D2F24),
    heatmapLevel2 = Color(0xFF934633),
    heatmapLevel3 = Color(0xFFC9664C),
    heatmapLevel4 = Color(0xFFE78E75),
    isDark = true,
)

val LiquidGlassLightKalaColors = KalaColors(
    hairlineBorder = GlassLightBorder,
    recessedSurface = GlassLightRecessed,
    recessedSurfaceStrong = GlassLightRecessedStrong,
    inkMuted = GlassLightInkMuted,
    sageAccent = Color(0xFF3B7A54),
    sageContainer = Color(0x9ED8EFE0),
    sageOnContainer = Color(0xFF183825),
    ochreAccent = Color(0xFFC4821E),
    ochreContainer = Color(0xA6FDEBCB),
    ochreOnContainer = Color(0xFF523406),
    heatmapLevel0 = Color(0x52FFFFFF),
    heatmapLevel1 = Color(0x7AEF8A6E),
    heatmapLevel2 = Color(0xB3DF6A4B),
    heatmapLevel3 = Color(0xCC3B7A54),
    heatmapLevel4 = Color(0xFF2B6141),
    isDark = false,
    isLiquidGlass = true,
    glassSpecularTop = Color(0x99FFFFFF),
    glassSpecularBottom = Color(0x1CFFFFFF),
    glassRimTop = Color(0xF2FFFFFF),
    glassRimBottom = Color(0x52FFFFFF),
    glassPillActive = Color(0xD9FFFFFF),
)

val LiquidGlassDarkKalaColors = KalaColors(
    hairlineBorder = GlassDarkBorder,
    recessedSurface = GlassDarkRecessed,
    recessedSurfaceStrong = GlassDarkRecessedStrong,
    inkMuted = GlassDarkInkMuted,
    sageAccent = Color(0xFF72C48D),
    sageContainer = Color(0x4D3D8A5A),
    sageOnContainer = Color(0xFFD6F5E0),
    ochreAccent = Color(0xFFF2BA59),
    ochreContainer = Color(0x4DC88A2B),
    ochreOnContainer = Color(0xFFFFEAC2),
    heatmapLevel0 = Color(0x26FFFFFF),
    heatmapLevel1 = Color(0x66EB7D5F),
    heatmapLevel2 = Color(0x9EEB7D5F),
    heatmapLevel3 = Color(0xCC72C48D),
    heatmapLevel4 = Color(0xFF72C48D),
    isDark = true,
    isLiquidGlass = true,
    glassSpecularTop = Color(0x3BFFFFFF),
    glassSpecularBottom = Color(0x0AFFFFFF),
    glassRimTop = Color(0x8CFFFFFF),
    glassRimBottom = Color(0x24FFFFFF),
    glassPillActive = Color(0x36FFFFFF),
)

enum class HabitAccent(val key: String, val label: String, val lightColor: Color, val darkColor: Color) {
    TERRACOTTA("terracotta", "Terakota", Color(0xFFC2593F), Color(0xFFE07A5F)),
    SAGE("sage", "Sage", Color(0xFF4B7355), Color(0xFF7FA889)),
    OCHRE("ochre", "Okre", Color(0xFFC88A2B), Color(0xFFE5AB4F)),
    INDIGO("indigo", "Nila", Color(0xFF3F5B78), Color(0xFF7798BA)),
    PLUM("plum", "Ara", Color(0xFF7D4858), Color(0xFFB57B8C)),
    ESPRESSO("espresso", "Arang", Color(0xFF4A4038), Color(0xFFA6998C));

    fun resolve(isDark: Boolean): Color = if (isDark) darkColor else lightColor

    companion object {
        fun fromKey(key: String): HabitAccent =
            entries.firstOrNull { it.key == key } ?: TERRACOTTA
    }
}
