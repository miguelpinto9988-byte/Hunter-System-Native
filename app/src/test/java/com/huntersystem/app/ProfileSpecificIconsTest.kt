package com.huntersystem.app

import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Verify the same dynamically rendered keys, not a second hand-maintained icon list. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProfileSpecificIconsTest {
    @Test fun everyRealPersonalizeEquipmentKeyHasItsOwnExistingPictureOrVector() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val registration=ProfileRegistration(NativeUi(NativeStore(context)))
        val seen=mutableSetOf<String>()
        for((mode,count) in listOf("body" to 32,"db" to 37,"gym" to 58)){
            val gear=obj("body" to true,"db" to (mode=="db"),"gym" to (mode=="gym"))
            val rows=profileGearDisplayedKeys(registration,gear,mode=="gym")
            assertEquals("No duplicate UI draft keys in $mode",rows.size,rows.distinct().size)
            val equipment=rows.filterNot{it.startsWith("cap_")}
            val capability=rows.filter{it.startsWith("cap_")}
            assertEquals("Expected current catalog equipment count in $mode",count,equipment.size)
            assertEquals("Every visible skill remains independently selectable",12,capability.size)
            assertEquals(registration.capabilityOptions.map{"cap_"+it.first}.toSet(),capability.toSet())
            val exactSources=equipment.map{key->
                seen+=key
                val canonical=checkNotNull(profileEquipmentIconKey(key)){"Missing specific icon for $key"}
                val expected=when(val raw=key.removePrefix("gym_")){
                    "trapbar"->"trapbar4120"
                    "weightbelt"->"weightbelt4120"
                    else->raw
                }
                assertEquals(expected,canonical)
                assertEquals("step2:equipment:$canonical",profileStepTwoIcon("equipment",key))
                verifyEquipmentArt(context,key)
            }
            assertEquals("Different equipment rows must not reuse generic/mismatched artwork in $mode",
                exactSources.size,exactSources.distinct().size)
            for(key in capability){
                val canonical=checkNotNull(profileCapabilityIconKey(key)){"Missing specific skill icon: $key"}
                assertEquals(key.removePrefix("cap_"),canonical)
                assertEquals("step2:capability:$canonical",profileStepTwoIcon("capability",key))
                val glyph=checkNotNull(profileCapabilityGlyphs[canonical])
                assertTrue(glyph.body.isNotBlank()&&glyph.detail.isNotBlank())
            }
        }
        assertEquals("All three equipment paths tested",59,seen.size)
        assertTrue("Specialized catalog equipment must remain visible",
            seen.containsAll(listOf("trapbar4120","weightbelt4120","sealbench4120","ghd4120","reversehyper4120")))
        assertEquals(profileEquipmentIconKey("trapbar4120"),profileEquipmentIconKey("trapbar"))
        assertEquals(profileEquipmentIconKey("weightbelt4120"),profileEquipmentIconKey("weightbelt"))
        for(key in listOf("body","db","gym")){
            assertEquals("profile-equipment/$key.webp",profileEquipmentIconAsset(key))
            verifyEquipmentArt(context,key)
        }
        assertNull("An unknown key must not silently become generic equipment",
            profileEquipmentIconKey("unknown-test-equipment"))
    }

    @Test fun everyCurrentAndRetainedCapabilityHasDifferentMeaningfulVector() {
        val context=ApplicationProvider.getApplicationContext<Context>()
        val catalog=NativeStore(context).catalog
        val keys=catalog.capabilities.keys().asSequence().toSet()
        assertEquals(19,keys.size)
        assertEquals(keys,profileCapabilityIconKeys)
        assertEquals(keys.size,profileCapabilityGlyphs.values.map{it.body to it.detail}.distinct().size)
        for(key in keys){
            assertEquals(key,profileCapabilityIconKey("cap_$key"))
            assertEquals(key,profileCapabilityIconKey("capabilities46|$key"))
            assertTrue(catalog.capabilities.s(key).isNotBlank())
        }
        assertNull(profileCapabilityIconKey("unknown-test-capability"))
    }

    private fun verifyEquipmentArt(context:Context,key:String):String {
        val asset=profileEquipmentIconAsset(key)
        val vector=profileEquipmentIconResource(key)
        assertTrue("Exactly one specific art resource is expected for $key",(asset!=null) xor (vector!=null))
        if(asset!=null){
            val bitmap=checkNotNull(context.assets.open(asset).use{BitmapFactory.decodeStream(it)}){
                "Cannot decode source bitmap $asset"
            }
            try {
                assertTrue("Missing/low-resolution source bitmap $asset",bitmap.width>=200&&bitmap.height>=200)
                val pixels=IntArray(bitmap.width*bitmap.height)
                bitmap.getPixels(pixels,0,bitmap.width,0,0,bitmap.width,bitmap.height)
                assertTrue("Expected nonempty artwork $asset",pixels.any{(it ushr 24)==255})
                assertTrue("Expected transparent background $asset",pixels.any{(it ushr 24)==0})
            } finally { bitmap.recycle() }
            return asset
        }
        val id=checkNotNull(vector)
        val name=context.resources.getResourceEntryName(id)
        assertEquals("profile_equipment_"+profileEquipmentIconKey(key),name)
        assertNotNull("Vector cannot be decoded: $key",context.resources.getDrawable(id,context.theme))
        return name
    }
}
