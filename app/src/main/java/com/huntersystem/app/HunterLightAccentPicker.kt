package com.huntersystem.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import kotlin.math.*

private val accentLabels=listOf("Azul","Rosa","Violeta","Verde","Ámbar")
private val exactHex=Regex("#[0-9A-Fa-f]{6}")

@Composable
internal fun HunterLightAccentPicker(mode:String,selected:String,onSelect:(String)->Unit) = HunterLightAccentPicker(mode,selected,false,onSelect)

@Composable
internal fun HunterLightAccentPicker(mode:String,selected:String,compact:Boolean,onSelect:(String)->Unit){
 val choice=HunterAppearanceV43.normalizeLightAccent(selected)
 val palette=HunterColors(HunterAppearanceV43.tokens(mode,"eclipse",choice))
 var wheelOpen by rememberSaveable{mutableStateOf(false)}
 val foreground=LocalHunter.current
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
  HText("Color de acento",size=16,bold=true)
  if(!compact)HText("Cambia los botones, contornos e indicadores en el tema claro y el oscuro.",size=13,color=foreground.muted)
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceEvenly){
   HunterAppearanceV43.outlines.forEachIndexed{index,swatch->
    val active=choice==swatch.id
    val ring=RoundedAccentRing(active,palette.line,palette.accent)
    Box(Modifier.size(46.dp).clip(CircleShape).border(ring.first,ring.second,CircleShape)
     .selectable(active,role=Role.RadioButton){onSelect(swatch.id)}
     .semantics { contentDescription=accentLabels[index] },contentAlignment=Alignment.Center){
     Box(Modifier.size(29.dp).clip(CircleShape).background(parseColor(swatch.light)))
    }
   }
  }
  HButton(if(choice.startsWith("#"))"Color personalizado · $choice" else if(compact)"Color personalizado" else "Elegir en la rueda de color",Modifier.fillMaxWidth()){
   wheelOpen=true
  }
  if(!compact)CompositionLocalProvider(LocalHunter provides palette){
   Row(Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
    .background(palette.panel).border(1.dp,palette.outlineAccent,androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
    .padding(10.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
    Box(Modifier.size(14.dp).clip(CircleShape).background(palette.accent))
    HText("Vista previa del acento",size=13,color=palette.accent,bold=true)
   }
  }
 }
 if(wheelOpen) HunterAccentWheelDialog(mode,HunterAppearanceV43.lightAccentHex(choice),
  onDismiss={wheelOpen=false},onApply={onSelect(it);wheelOpen=false})
}

private fun RoundedAccentRing(active:Boolean,line:Color,accent:Color)=
 if(active)2.dp to accent else 1.dp to line

private fun hsvHex(h:Float,s:Float,v:Float):String{
 val argb=android.graphics.Color.HSVToColor(floatArrayOf(h,s,v))
 return "#%06X".format(java.util.Locale.ROOT,argb and 0xFFFFFF)
}
private fun fromHex(hex:String):FloatArray=FloatArray(3).also{
 android.graphics.Color.colorToHSV(android.graphics.Color.parseColor(hex),it)
}

@Composable
private fun HunterAccentWheelDialog(mode:String,initial:String,onDismiss:()->Unit,onApply:(String)->Unit){
 val initialHsv=remember(initial){fromHex(initial)}
 var hue by rememberSaveable(initial){mutableFloatStateOf(initialHsv[0])}
 var saturation by rememberSaveable(initial){mutableFloatStateOf(initialHsv[1])}
 var brightness by rememberSaveable(initial){mutableFloatStateOf(initialHsv[2])}
 var entered by rememberSaveable(initial){mutableStateOf(initial)}
 val hex=entered.takeIf{it.matches(exactHex)}
 val colors=HunterColors(HunterAppearanceV43.tokens(mode,"eclipse",hex?:hsvHex(hue,saturation,brightness)))
 fun selectAt(point:Offset,w:Float,h:Float){
  val radius=min(w,h)/2f
  if(radius<=0f)return
  val x=point.x-w/2f
  val y=point.y-h/2f
  hue=((atan2(y,x)*180f/PI.toFloat()+360f)%360f)
  saturation=(sqrt(x*x+y*y)/radius).coerceIn(0f,1f)
  entered=hsvHex(hue,saturation,brightness)
 }
 val onPoint by rememberUpdatedState<(Offset,Float,Float)->Unit>({point,w,h->selectAt(point,w,h)})
 val spectrum=remember{
  listOf(Color.Red,Color.Yellow,Color.Green,Color.Cyan,Color.Blue,Color.Magenta,Color.Red)
 }
 val landscape=LocalHunterLandscape.current
 AlertDialog(onDismissRequest=onDismiss,
  modifier=(if(landscape)Modifier.padding(12.dp).widthIn(max=680.dp).fillMaxWidth() else Modifier)
   .hunterSystemWindowDecoration(colors.accent,colors.isLight).clip(HunterMissionWindowShape).background(colors.panel).hunterShardBackground(window=true),
  shape=HunterMissionWindowShape,containerColor=Color.Transparent,
  properties=DialogProperties(usePlatformDefaultWidth=!landscape),
  title={HunterCenteredWindowBanner("Rueda de color",size=24)},
  text={
   Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
    HunterWindowSections(minimumWidth=520, first = {
    Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){
     Canvas(Modifier.widthIn(max=196.dp).fillMaxWidth().aspectRatio(1f)
      .semantics { contentDescription="Rueda cromática. También puedes escribir el código hexadecimal." }
      .pointerInput(Unit){detectTapGestures{onPoint(it,size.width.toFloat(),size.height.toFloat())}}
      .pointerInput(Unit){
       detectDragGestures(onDragStart={onPoint(it,size.width.toFloat(),size.height.toFloat())}){change,_->
        onPoint(change.position,size.width.toFloat(),size.height.toFloat())
        change.consume()
       }
      }){
      val r=size.minDimension/2f
      drawCircle(Brush.sweepGradient(spectrum,center),r)
      drawCircle(Brush.radialGradient(listOf(Color.White,Color.Transparent),center,r),r)
      val angle=hue*PI.toFloat()/180f
      val reach=(r-7.dp.toPx()).coerceAtLeast(0f)*saturation
      val marker=center+Offset(cos(angle)*reach,sin(angle)*reach)
      drawCircle(Color.Black,7.dp.toPx(),marker)
      drawCircle(Color.White,5.dp.toPx(),marker)
      drawCircle(parseColor(hsvHex(hue,saturation,brightness)),3.dp.toPx(),marker)
     }
    }
    }, second = {
    HText("Brillo",size=14,bold=true)
    Slider(value=brightness,onValueChange={brightness=it;entered=hsvHex(hue,saturation,it)},
     modifier=Modifier.semantics { contentDescription="Brillo del color" })
    HInput(entered,{value->
     entered=value.trim().let{if(it.startsWith("#")||it.isEmpty())it else "#"+it}.take(7)
     if(entered.matches(exactHex)){
      val hsv=fromHex(entered);hue=hsv[0];saturation=hsv[1];brightness=hsv[2]
     }
    },"Código hexadecimal")
    Box(Modifier.fillMaxWidth().height(30.dp).clip(CircleShape).background(colors.accent))
    HText("El acento se ajusta si hace falta para que se lea en ambos temas.",size=12)
    })
   }
  },
  confirmButton={HButton("Aplicar color",primary=true,enabled=hex!=null){
   hex?.let{onApply(HunterAppearanceV43.normalizeLightAccent(it))}
  }},
  dismissButton={HButton("Cancelar",onClick=onDismiss)})
}

