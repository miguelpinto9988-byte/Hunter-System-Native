package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.json.JSONObject

/** Modo de superficie y color de contorno: dos preferencias independientes. */
internal object HunterAppearanceV43 {
 data class Outline(val id:String,val name:String,val light:String,val dark:String)
 val outlines=listOf(
  Outline("eclipse","Eclipse","#164DAA","#8AABFF"),
  Outline("nebula","Rosa Nébula","#BF287C","#FF77C4"),
  Outline("astral","Violeta Astral","#7645C7","#B289FF"),
  Outline("emerald","Esmeralda","#087E68","#58D9AC"),
  Outline("amber","Ámbar Solar","#A46A0B","#FFD074")
 )
 val profileOutlines=listOf(
  Outline("ocean","Azul","#258FE6","#258FE6"),
  Outline("purple","Morado","#9A68F2","#9A68F2"),
  Outline("pink","Rosa","#ED72B8","#ED72B8"),
  Outline("green","Verde","#34BC91","#34BC91"),
  Outline("red","Rojo","#E65260","#E65260"),
  Outline("white","Blanco","#F2F5FF","#F2F5FF")
 )
 fun mode(raw:String?):String=if(raw=="light")"light" else "dark"
 fun outline(raw:String?):String=when(raw?.lowercase()){
  "eclipse","cyan","blue","ice","hielo","constellation"->"eclipse"
  "ocean","purple","pink","green","red","white"->raw.orEmpty().lowercase()
  "nebula","aurora","coral","lavanda"->"nebula"
  "astral","umbral","violet"->"astral"
  "emerald","runa","teal","mint","abismo"->"emerald"
  "amber","amanecer","gold"->"amber"
  else->"eclipse"
 }
 fun originalOutline(theme:String?):String=outline(theme)
 fun borderHex(mode:String,outline:String):String{
  val swatch=(outlines+profileOutlines).firstOrNull{it.id==outline}?:outlines.first()
  return if(mode=="light")swatch.light else swatch.dark
 }
 // Segunda tonalidad derivada del mismo color, sin acentos ajenos al perfil.
 fun accentShade(hex:String,light:Boolean):String{
  val value=hex.removePrefix("#").toInt(16)
  val target=if(light)0x243454 else 0xDCE7FF
  val fraction=if(light).15 else .12
  fun channel(shift:Int):Int{
   val from=(value shr shift) and 255
   val to=(target shr shift) and 255
   return (from+(to-from)*fraction).toInt().coerceIn(0,255)
  }
  return "#%02X%02X%02X".format(channel(16),channel(8),channel(0))
 }
 // A swatch is kept for visual personalization; its foreground is adapted for legibility.
 internal fun readableAccent(hex:String,light:Boolean):String{
  val rgb=hex.removePrefix("#").toInt(16)
  val source=listOf(16,8,0).map{(rgb shr it) and 255}
  val target=if(light)0 else 255
  // Leave enough contrast for accent text on the selected light blue surface.
  val limit=if(light).125 else .390
  fun lum(channels:List<Int>):Double=channels.zip(listOf(.2126,.7152,.0722)).sumOf{(channel,weight)->
   val value=channel/255.0
   weight*(if(value<=.04045)value/12.92 else Math.pow((value+.055)/1.055,2.4))
  }
  for(step in 0..20){
   val v=source.map{(it+(target-it)*step/20).coerceIn(0,255)}
   if(if(light)lum(v)<=limit else lum(v)>=limit)
    return "#%02X%02X%02X".format(v[0],v[1],v[2])
  }
  return if(light)"#000000" else "#FFFFFF"
 }
 private fun accentTint(base:String,accent:String,amount:Double):String {
  val b=base.removePrefix("#").toInt(16);val a=accent.removePrefix("#").toInt(16)
  fun part(shift:Int):Int {
   val x=(b shr shift) and 255;val y=(a shr shift) and 255
   return (x+(y-x)*amount).toInt()
  }
  return "#%02X%02X%02X".format(part(16),part(8),part(0))
 }
 private val hexPattern=Regex("#[0-9A-Fa-f]{6}")
 fun normalizeLightAccent(value:String?):String{
  val v=value.orEmpty().trim()
  return when {
   v.matches(hexPattern) -> v.uppercase(java.util.Locale.ROOT)
   outlines.any{it.id==v} -> v
   else -> "eclipse"
  }
 }
 fun lightAccentHex(value:String?):String{
  val normalized=normalizeLightAccent(value)
  return if(normalized.startsWith("#"))normalized else borderHex("light",normalized)
 }
 fun tokens(modeValue:String?,outlineValue:String?,lightAccentValue:String?=null):JSONObject{
  val bright=mode(modeValue)=="light"
  val currentMode=if(bright)"light" else "dark"
  val picked=outline(outlineValue)
  val custom=!lightAccentValue.isNullOrBlank()
  val normalized=normalizeLightAccent(lightAccentValue)
  val rawAccent=when {
   !custom -> borderHex(currentMode,picked)
   normalized.startsWith("#") -> normalized
   else -> borderHex(currentMode,normalized)
  }
  val selectedAccent=readableAccent(rawAccent,bright)
  val outlineAccent=if(custom&&normalized.startsWith("#"))selectedAccent else rawAccent
  return obj(
   "--mode" to currentMode,
   "--bg" to if(bright)"#FFFFFF" else "#121416",
   "--panel" to if(bright)"#F2F5F9" else "#1B1E23",
   "--surface" to if(bright)"#FFFFFF" else "#20242B",
   "--input" to if(bright)"#EAF1FB" else "#2A2F38",
   "--line" to if(bright)"#A9BCD4" else "#4A515E",
   "--text" to if(bright)"#142439" else "#F1F4FA",
   "--muted" to if(bright)"#435772" else "#B6BFCD",
   "--accent" to selectedAccent,
   "--secondary33" to accentShade(selectedAccent,bright),
   "--selected33" to when {
    !custom||normalized=="eclipse" -> if(bright)"#D9E8FF" else "#26334C"
    else -> accentTint(if(bright)"#FFFFFF" else "#1B1E23",selectedAccent,if(bright).11 else .14)
   },
   "--outlineAccent" to outlineAccent,
   "--onAccent" to if(bright)"#FFFFFF" else "#11151B"
  )
 }
}

@Composable
internal fun HunterModePicker(selected:String,onSelect:(String)->Unit){
 val c=LocalHunter.current
 HText("TEMA",size=15,bold=true,color=c.text)
 HText("Elige la apariencia general de la aplicación.",size=13,color=c.muted)
 Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
  for((key,label,description,symbol) in listOf(
   listOf("light","Claro","Fondo luminoso","☀"),
   listOf("dark","Oscuro","Fondo nocturno","☾")
  )){
   val active=HunterAppearanceV43.mode(selected)==key
   val shape=RoundedCornerShape(16.dp)
   Column(Modifier.weight(1f).clip(shape).background(c.input)
    .monarchPressable(shape,active=active,role=Role.RadioButton){onSelect(key)}
    .semantics{this.selected=active;contentDescription="Tema "+label}
    .padding(11.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
    HText("$symbol  $label",size=17,bold=true,
     color=if(active)c.outlineAccent else c.text)
    HText(description,size=12,color=c.muted,maxLines=2)
   }
  }
 }
}

@Composable
internal fun HunterOutlinePicker(selected:String,mode:String,onSelect:(String)->Unit){
 val c=LocalHunter.current
 HText("COLOR DE CONTORNOS",size=15,bold=true)
 HText("El color elegido se aplica a marcos, títulos destacados, iconos, botones y barras.",
  size=13,color=c.muted)
 for(group in HunterAppearanceV43.outlines.chunked(3)){
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)){
   for(swatch in group){
    val active=HunterAppearanceV43.outline(selected)==swatch.id
    val shape=RoundedCornerShape(13.dp)
    Column(Modifier.weight(1f).clip(shape).background(c.input)
     .monarchPressable(shape,active=active,role=Role.RadioButton){onSelect(swatch.id)}
     .semantics{this.selected=active;contentDescription="Contorno "+swatch.name}
     .padding(horizontal=4.dp,vertical=11.dp),
     horizontalAlignment=Alignment.CenterHorizontally,
     verticalArrangement=Arrangement.spacedBy(7.dp)){
      Box(Modifier.size(25.dp).clip(CircleShape)
       .background(parseColor(HunterAppearanceV43.borderHex(mode,swatch.id))),
       contentAlignment=Alignment.Center){
        if(active)HText("✓",size=15,bold=true,color=if(mode=="light")Color.White else Color.Black)
       }
      HText(swatch.name,size=11,bold=active,maxLines=2)
    }
   }
   repeat(3-group.size){Spacer(Modifier.weight(1f))}
  }
 }
}

@Composable
internal fun HunterAppearancePreview(mode:String,outline:String){
 val palette=HunterColors(HunterAppearanceV43.tokens(mode,outline))
 CompositionLocalProvider(LocalHunter provides palette){
  val c=LocalHunter.current
  HText("VISTA PREVIA",size=15,bold=true)
  HText("Vista previa de marcos y textos destacados. Se aplicará al guardar.",size=13,color=c.muted)
  HPanel(padding=14,decor=false){
   Row(verticalAlignment=Alignment.CenterVertically){
    Column(Modifier.weight(1f)){
     HText("◆ SISTEMA MONARCA",size=15,bold=true,color=c.accent)
     HText(if(c.isLight)"Modo claro" else "Modo oscuro",size=13,color=c.muted)
    }
    HText("RANGO E",size=13,color=c.accent,bold=true)
   }
   HProgress(.56f)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
    HPanel(Modifier.weight(1f),padding=10,decor=false){
     HText("Misiones",size=15,bold=true)
     HText("3 activas",size=12,color=c.muted)
    }
    HPanel(Modifier.weight(1f),padding=10,decor=false){
     HText("Objetivos",size=15,bold=true)
     HText("2 completados",size=12,color=c.muted)
    }
   }
   val selectedShape=RoundedCornerShape(13.dp)
   Box(Modifier.clip(selectedShape).background(c.selected)
    .monarchOutline(selectedShape,active=true).padding(10.dp)){
    HText("Ventana seleccionada",size=13,bold=true,color=c.outlineAccent)
   }
  }
 }
}
