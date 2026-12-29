package com.huntersystem.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class ProfileCapabilityIconsTest {
    @Test fun allCurrentAndHistoricCapabilityKeysHaveDistinctSpecificVectors(){
        val context=ApplicationProvider.getApplicationContext<Context>()
        val catalog=context.assets.open("capabilities.json").bufferedReader().use{JSONObject(it.readText())}
        val keys=catalog.keys().asSequence().toSet()
        assertEquals(19,keys.size)
        assertEquals(keys,profileCapabilityIconKeys)
        assertEquals(profileAllowedCapabilities("gym"),profileCapabilityIconKeys)
        val registration=(listOf("landing","hanging","strictpull","supporthold","overhead","nordic")+
            catalogV4120SkillKeys).toSet()
        assertEquals(12,registration.size)
        assertTrue(profileCapabilityIconKeys.containsAll(registration))
        assertEquals(19,profileCapabilityGlyphs.values.map{it.body to it.detail}.distinct().size)
        for(key in keys){
            assertEquals(key,profileCapabilityIconKey(key))
            assertEquals(key,profileCapabilityIconKey("cap_$key"))
            assertEquals(key,profileCapabilityIconKey("capabilities46|$key"))
            assertEquals(key,profileCapabilityIconKey("step2:capability:$key"))
            val glyph=profileCapabilityGlyphs.getValue(key)
            assertTrue(glyph.body.isNotBlank())
            assertTrue(glyph.detail.isNotBlank())
        }
        assertNull(profileCapabilityIconKey("filters"))
        assertNull(profileCapabilityIconKey("cap_unknown"))
    }
}
