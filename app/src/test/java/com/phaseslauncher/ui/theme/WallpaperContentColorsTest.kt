package com.phaseslauncher.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperContentColorsTest {

    @Test
    fun lightCustomColorGetsDarkShadow() {
        val amber = WallpaperContentColors.custom(0xFFFFD54F.toInt())
        assertEquals(Color(0xFFFFD54F), amber.content)
        assertFalse(amber.isDark)
        assertEquals(WallpaperContentColors.Light.shadow, amber.shadow)
        assertEquals(WallpaperContentColors.Light.shade, amber.shade)
    }

    @Test
    fun darkCustomColorGetsLightShadow() {
        val navy = WallpaperContentColors.custom(0xFF1A237E.toInt())
        assertTrue(navy.isDark)
        assertEquals(WallpaperContentColors.Dark.shadow, navy.shadow)
        assertEquals(WallpaperContentColors.Dark.shade, navy.shade)
    }

    @Test
    fun whiteAndBlackMatchThePresets() {
        assertFalse(WallpaperContentColors.custom(0xFFFFFFFF.toInt()).isDark)
        assertTrue(WallpaperContentColors.custom(0xFF000000.toInt()).isDark)
    }
}
