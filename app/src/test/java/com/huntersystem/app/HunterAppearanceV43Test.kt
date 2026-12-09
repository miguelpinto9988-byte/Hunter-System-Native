package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** La apariencia nunca depende del nivel, del registro ni del catálogo. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35])
class HunterAppearanceV43Test {
 @Test fun onlyTwoModesAndExactlyFiveBorderColors() {
  assertEquals("light",HunterAppearanceV43.mode("light"))
  assertEquals("dark",HunterAppearanceV43.mode("dark"))
  assertEquals("dark",HunterAppearanceV43.mode("aurora"))
  assertEquals(5,HunterAppearanceV43.outlines.size)
  assertEquals(5,HunterAppearanceV43.outlines.map{it.id}.distinct().size)
 }

 @Test fun sixNewProfileBordersHaveTheApprovedColors() {
  val expected=listOf("#258FE6","#9A68F2","#ED72B8","#34BC91","#E65260","#F2F5FF")
  val profile=HunterAppearanceV43.profileOutlines
  assertEquals(expected,profile.map { HunterAppearanceV43.tokens("light",it.id).s("--outlineAccent") })
  assertEquals(expected,profile.map { HunterAppearanceV43.tokens("dark",it.id).s("--outlineAccent") })
 }
 @Test fun borderChoiceDoesNotChangeSurfaceThemeOrText() {
  for(mode in listOf("light","dark")){
   val original=HunterAppearanceV43.tokens(mode,"eclipse")
   for(swatch in HunterAppearanceV43.outlines){
    val changed=HunterAppearanceV43.tokens(mode,swatch.id)
    for(key in listOf("--mode","--bg","--panel","--surface","--input",
      "--line","--text","--muted","--selected33")){
     assertEquals("Color $key in $mode",original.getString(key),changed.getString(key))
    }
    val expected=HunterAppearanceV43.borderHex(mode,swatch.id)
    assertEquals(expected,changed.getString("--outlineAccent"))
    assertEquals(HunterAppearanceV43.readableAccent(expected,mode=="light"),changed.getString("--accent"))
    assertEquals(HunterAppearanceV43.accentShade(changed.getString("--accent"),mode=="light"),
      changed.getString("--secondary33"))
   }
  }
 }

 @Test fun allFiveChoicesUpdateHighlightColorsWithoutChangingSurfaces() {
  for(mode in listOf("light","dark")){
   val expected=HunterAppearanceV43.outlines.map{
    HunterAppearanceV43.tokens(mode,it.id).getString("--accent")
   }
   assertEquals(5,expected.distinct().size)
   assertEquals(HunterAppearanceV43.outlines.map{HunterAppearanceV43.borderHex(mode,it.id)},
    HunterAppearanceV43.outlines.map{HunterAppearanceV43.tokens(mode,it.id).getString("--outlineAccent")})
  }
 }

 @Test fun fitnessPalettesKeepTextAndPrimaryControlsReadableForEverySwatch() {
  fun lumen(hex:String):Double {
   val n=hex.removePrefix("#").toInt(16)
   fun channel(shift:Int):Double {
    val c=((n shr shift) and 255)/255.0
    return if(c<=.04045)c/12.92 else Math.pow((c+.055)/1.055,2.4)
   }
   return .2126*channel(16)+.7152*channel(8)+.0722*channel(0)
  }
  fun ratio(a:String,b:String):Double {
   val x=lumen(a); val y=lumen(b)
   return (maxOf(x,y)+.05)/(minOf(x,y)+.05)
  }
  for(mode in listOf("light","dark"))for(swatch in HunterAppearanceV43.outlines+HunterAppearanceV43.profileOutlines){
   val tokens=HunterAppearanceV43.tokens(mode,swatch.id)
   for(surface in listOf("--bg","--panel","--input","--selected33"))
    for(ink in listOf("--text","--muted","--accent"))
     assertTrue("$mode ${swatch.id} $ink on $surface",
      ratio(tokens.getString(ink),tokens.getString(surface))>=4.5)
   assertTrue("$mode ${swatch.id} primary",
    ratio(tokens.getString("--onAccent"),tokens.getString("--accent"))>=4.5)
  }
 }
 @Test fun lightAccentChangesOnlyHighlightsAndIgnoresInvalidInput() {
  val base=HunterAppearanceV43.tokens("light","eclipse")
  val custom=HunterAppearanceV43.tokens("light","eclipse","#ab427f")
  assertEquals("#AB427F",HunterAppearanceV43.normalizeLightAccent(" #ab427f "))
  assertEquals("eclipse",HunterAppearanceV43.normalizeLightAccent("#nope"))
  assertNotEquals(base.s("--accent"),custom.s("--accent"))
  for(key in listOf("--bg","--panel","--surface","--input","--text","--muted","--line")){
   assertEquals(key,base.s(key),custom.s(key))
  }
  val pale=HunterAppearanceV43.tokens("light","eclipse","#FFFFFF")
  assertNotEquals("#FFFFFF",pale.s("--accent"))
  assertEquals(pale.s("--accent"),pale.s("--outlineAccent"))
  val darkBase=HunterAppearanceV43.tokens("dark","eclipse")
  val darkCustom=HunterAppearanceV43.tokens("dark","eclipse","#AB427F")
  assertNotEquals(darkBase.s("--accent"),darkCustom.s("--accent"))
  assertNotEquals(darkBase.s("--selected33"),darkCustom.s("--selected33"))
  for(key in listOf("--bg","--panel","--surface","--input","--text","--muted","--line")){
   assertEquals(key,darkBase.s(key),darkCustom.s(key))
  }
 }
 @Test fun differentThemeMeansDifferentSurfacesAndReadableText() {
  val light=HunterAppearanceV43.tokens("light","nebula")
  val dark=HunterAppearanceV43.tokens("dark","nebula")
  assertNotEquals(light.getString("--bg"),dark.getString("--bg"))
  assertNotEquals(light.getString("--text"),dark.getString("--text"))
  assertNotEquals(light.getString("--outlineAccent"),dark.getString("--outlineAccent"))
  assertEquals("nebula",HunterAppearanceV43.outline("aurora"))
  assertEquals("eclipse",HunterAppearanceV43.outline("?"))
 }
}
