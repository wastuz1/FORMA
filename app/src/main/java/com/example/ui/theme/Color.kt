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
