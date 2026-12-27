package com.huntersystem.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class HunterAtmospherePaletteTest {
    @Test fun profileColorChangesHaloInBothModesIncludingCustomNeutral() {
        for(light in listOf(true,false)) {
            val mode=if(light)"light" else "dark"
            val default=HunterColors(HunterAppearanceV43.tokens(mode,"eclipse")).outlineAccent
            val blue=hunterAtmospherePalette(light,default,default)
            val distinct=HunterAppearanceV43.outlines.map { swatch ->
                val picked=HunterColors(HunterAppearanceV43.tokens(mode,"eclipse",swatch.id)).outlineAccent
                val palette=hunterAtmospherePalette(light,picked,default)
                assertEquals(3,palette.fragments.size)
                palette.halo.first().toArgb()
            }
            assertEquals(5,distinct.toSet().size)
            assertEquals(blue.halo.first().toArgb(),distinct.first())
            val grey=hunterAtmospherePalette(light,Color(0xffb0b0b0),default).halo.first()
            assertEquals(grey.red,grey.green,.001f);assertEquals(grey.green,grey.blue,.001f)
        }
    }
}
