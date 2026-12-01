package com.example

import com.example.ui.theme.ThemePreference
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun themePreference_resolvesLiquidGlassModes() {
    assertEquals(
      ThemePreference.LIQUID_GLASS_LIGHT,
      ThemePreference.fromKey("LIQUID_GLASS_LIGHT"),
    )
    assertEquals(
      ThemePreference.LIQUID_GLASS_DARK,
      ThemePreference.fromKey("LIQUID_GLASS_DARK"),
    )
    assertTrue(ThemePreference.LIQUID_GLASS_LIGHT.isGlass)
    assertTrue(ThemePreference.LIQUID_GLASS_DARK.isGlass)
    assertFalse(ThemePreference.LIGHT.isGlass)
    assertEquals(ThemePreference.SYSTEM, ThemePreference.fromKey("UNKNOWN_KEY"))
  }
}
