package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MonarcaDemoCameraTest {
    @Test fun onlyExactExerciseIdsGetWallProfileAngle() {
        val rows = listOf("wall", "wall_pause", "wall_slow", "wall-extra", "wallslide", "other")
            .joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, entry) in entries) {
            val expected = if (id == "wall" || id == "wall_pause" || id == "wall_slow") "1" else "0"
            assertEquals(id, expected, MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
        assertEquals(6, entries.size)
    }

    @Test fun controlsDoNotOverrideAnOrbitedCamera() {
        val regular = MonarcaDemoAssets.controls(playing = true, mirror = false, rewind = false)
        assertEquals(true, regular.getBoolean("playing"))
        assertEquals(false, regular.getBoolean("mirror"))
        assertFalse(regular.has("angle"))
        assertFalse(regular.has("progress"))

        val reset = MonarcaDemoAssets.controls(playing = false, mirror = true, rewind = true)
        assertEquals(false, reset.getBoolean("playing"))
        assertEquals(true, reset.getBoolean("mirror"))
        assertEquals(0, reset.getInt("progress"))
        assertFalse(reset.has("angle"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidNativeAngleCannotBePutInAnEntry() {
        MonarcaDemoEntry("a.json", "movement", 4)
    }
}
