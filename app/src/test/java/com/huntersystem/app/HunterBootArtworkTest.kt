package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Test

class HunterBootArtworkTest {
    @Test fun handlesPhoneAndCommonTabletProportions() {
        assertEquals(HUNTER_BOOT_PHONE, hunterBootArt(1080f, 2400f))
        assertEquals(HUNTER_BOOT_PHONE, hunterBootArt(1080f, 1920f))
        assertEquals(HUNTER_BOOT_WIDE, hunterBootArt(800f, 1280f))
        assertEquals(HUNTER_BOOT_WIDE, hunterBootArt(1200f, 1600f))
        assertEquals(HUNTER_BOOT_WIDE, hunterBootArt(1600f, 1200f))
        assertEquals(HUNTER_BOOT_WIDE, hunterBootArt(1920f, 1200f))
        assertEquals(HUNTER_BOOT_PHONE, hunterBootArt(0f, 0f))
    }
}
