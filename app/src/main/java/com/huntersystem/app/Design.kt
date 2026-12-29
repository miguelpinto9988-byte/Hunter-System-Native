package com.huntersystem.app

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.platform.testTag
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import org.json.JSONObject
import kotlin.math.*

val Barlow=FontFamily(Font(R.font.barlow),Font(R.font.barlow_semibold,FontWeight.SemiBold))
internal val FitnessSans=FontFamily.SansSerif
fun parseColor(value:String):Color{if(value.startsWith("#"))return Color(android.graphics.Color.parseColor(value));val n=Regex("[-+]?[0-9]*\\.?[0-9]+").findAll(value).map{it.value.toFloat()}.toList();if(n.size<3)return Color.White;val h=((n[0]%360)+360)%360/60;val s=n[1]/100;val l=n[2]/100;val c=(1-abs(2*l-1))*s;val x=c*(1-abs(h%2-1));val m=l-c/2;val rgb=when(h.toInt()){0->floatArrayOf(c,x,0f);1->floatArrayOf(x,c,0f);2->floatArrayOf(0f,c,x);3->floatArrayOf(0f,x,c);4->floatArrayOf(x,0f,c);else->floatArrayOf(c,0f,x)};return Color(rgb[0]+m,rgb[1]+m,rgb[2]+m,if(n.size>3)n[3] else 1f)}
data class HunterColors(val data:JSONObject){fun color(key:String)=parseColor(data.s("--$key","#ffffff"));val bg=color("bg");val panel=color("panel");val surface=color("surface");val input=color("input");val line=color("line");val text=color("text");val muted=color("muted");val accent=color("accent");val secondary=color("secondary33");val selected=color("selected33");val outlineAccent=parseColor(data.s("--outlineAccent",data.s("--accent","#6487FF")));val isLight=data.s("--mode")=="light";val onAccent=parseColor(data.s("--onAccent",if(isLight)"#FFFFFF" else "#11151B"));fun hex(key:String)="#%06x".format(color(key).toArgb()and 0xffffff)}
val LocalHunter=staticCompositionLocalOf{HunterColors(JSONObject())}
/** Paletas oficiales del rediseño V39, independientes de temas históricos.
 * Se preservan los demás tokens y las funciones del catálogo existente.
 * Los colores de actividades permanecen en V39WeekPicker (no dependen del tema).
 */
private fun v39VisualTokens(name:String,source:JSONObject,accent:String):JSONObject = HunterDesignSystem.tokens(name,source,accent)

/** Valores históricos se convierten a uno de los cuatro temas V39; no alteran datos del usuario. */
fun resolveV39Theme(value:String?,gender:String=""):String=when(value?.lowercase()){
 "eclipse","umbral","abismo","runa","hielo","lavanda","aurora","ceniza","amanecer","constellation","ice"->value.lowercase()
 "auto"->if(gender=="female")"aurora" else "eclipse"
 "pink","coral","red"->"aurora"
 "amber","gold"->"amanecer"
 "violet","emerald","teal"->"ceniza"
 else->"eclipse"
}
/** Bold baseline for ordinary text and all Material typography variants. */
private val HunterBoldTypography = Typography().let { base ->
 base.copy(
  displayLarge = base.displayLarge.copy(fontWeight=FontWeight.Bold),
  displayMedium = base.displayMedium.copy(fontWeight=FontWeight.Bold),
  displaySmall = base.displaySmall.copy(fontWeight=FontWeight.Bold),
  headlineLarge = base.headlineLarge.copy(fontWeight=FontWeight.Bold),
  headlineMedium = base.headlineMedium.copy(fontWeight=FontWeight.Bold),
  headlineSmall = base.headlineSmall.copy(fontWeight=FontWeight.Bold),
  titleLarge = base.titleLarge.copy(fontWeight=FontWeight.Bold),
  titleMedium = base.titleMedium.copy(fontWeight=FontWeight.Bold),
  titleSmall = base.titleSmall.copy(fontWeight=FontWeight.Bold),
  bodyLarge = base.bodyLarge.copy(fontWeight=FontWeight.Bold,fontFamily=FitnessSans,fontSize=18.sp),
  bodyMedium = base.bodyMedium.copy(fontWeight=FontWeight.Bold),
  bodySmall = base.bodySmall.copy(fontWeight=FontWeight.Bold),
  labelLarge = base.labelLarge.copy(fontWeight=FontWeight.Bold,fontFamily=FitnessSans,fontSize=17.sp),
  labelMedium = base.labelMedium.copy(fontWeight=FontWeight.Bold),
  labelSmall = base.labelSmall.copy(fontWeight=FontWeight.Bold),
 )
}
@Composable fun HunterTheme(store:NativeStore,content: @Composable () -> Unit){
 store.revision.intValue
 val p=store.profile
 val mode=HunterAppearanceV43.mode(p?.s("theme"))
 val border="eclipse" // El tema define el acento; no se elimina el dato histórico del perfil.
 val colors=HunterColors(HunterAppearanceV43.tokens(mode,border,p?.s("lightAccent")))
 val tier=visualTier(store)
 val motion=LocalMonarchMotion.current
 val enabled=motion.copy(reduced=motion.reduced||tier==VisualTier.SAVER)
 CompositionLocalProvider(LocalHunter provides colors,LocalVisualTier provides tier,LocalMonarchMotion provides enabled,LocalMotionEnabled provides !enabled.reduced,
  LocalVisualPreferences provides store.state.o("eclipseAppearance")){
  HunterWindowPaletteTheme(colors,content)
 }
}
@Composable internal fun HunterWindowPaletteTheme(colors:HunterColors,content:@Composable () -> Unit){
 MaterialTheme(
   colorScheme=(if(colors.isLight)lightColorScheme(
     primary=colors.accent,onPrimary=colors.onAccent,surface=colors.panel,
     surfaceVariant=colors.input,onSurfaceVariant=colors.muted,
     primaryContainer=colors.selected,onPrimaryContainer=colors.text,
     secondary=colors.accent,onSecondary=colors.onAccent,
     onSurface=colors.text,background=colors.bg,onBackground=colors.text,outline=colors.line)
    else darkColorScheme(primary=colors.accent,onPrimary=colors.onAccent,surface=colors.panel,
     surfaceVariant=colors.input,onSurfaceVariant=colors.muted,
     primaryContainer=colors.selected,onPrimaryContainer=colors.text,
     secondary=colors.accent,onSecondary=colors.onAccent,
     onSurface=colors.text,background=colors.bg,onBackground=colors.text,outline=colors.line)),
   typography=HunterBoldTypography
  ){content()}
}
@Composable fun HText(text:String,modifier:Modifier=Modifier,size:Int=18,color:Color=LocalHunter.current.text,bold:Boolean=false,maxLines:Int=Int.MAX_VALUE,textAlign:androidx.compose.ui.text.style.TextAlign?=null){Text(text,modifier,color=color,fontFamily=FitnessSans,fontSize=size.sp,lineHeight=(size*1.4).sp,fontWeight=if(bold)FontWeight.ExtraBold else FontWeight.Bold,maxLines=maxLines,textAlign=textAlign)}
@Composable fun Heading(text:String,modifier:Modifier=Modifier,size:Int=36){Text(text,modifier,fontFamily=FitnessSans,fontWeight=FontWeight.ExtraBold,fontSize=size.sp,lineHeight=(size*1.12).sp,color=LocalHunter.current.text)}
@Composable fun Eyebrow(text:String,modifier:Modifier=Modifier){Text(text,modifier,fontFamily=FitnessSans,fontSize=12.sp,lineHeight=16.sp,letterSpacing=.55.sp,fontWeight=FontWeight.Bold,color=LocalHunter.current.accent)}
/** Tarjetas y acciones con microinteracciones sobre graphicsLayer: no provocan nuevo layout. */
@Composable fun HPanel(
 modifier:Modifier=Modifier,onClick:(()->Unit)?=null,decor:Boolean=true,
 padding:Int=24,accentGlow:Boolean=false,content:@Composable ColumnScope.()->Unit
){
 val c=LocalHunter.current
 val motion=LocalMonarchMotion.current
 val interaction=remember{MutableInteractionSource()}
 val pressed by interaction.collectIsPressedAsState()
 val scale by animateFloatAsState(if(onClick!=null&&pressed&&!motion.reduced).985f else 1f,
    animationSpec=motion.spec(125),label="panel-press")
 val shape=RoundedCornerShape(HunterDesignSystem.Dimensions.cornerCard)
  Box(modifier.fillMaxWidth()
    .then(if(onClick!=null)Modifier.graphicsLayer{scaleX=scale;scaleY=scale} else Modifier)
    .clip(shape).background(c.panel)
    .then(if(accentGlow)Modifier.background(Brush.verticalGradient(
      0f to c.accent.copy(alpha=if(c.isLight).08f else .11f),
      .72f to Color.Transparent)) else Modifier)
    .monarchOutline(shape,pressed=pressed)
    .then(if(onClick!=null)Modifier.clickable(
        interactionSource=interaction,indication=LocalIndication.current,
        role=Role.Button,onClick=onClick) else Modifier)){
   Column(Modifier.fillMaxWidth().padding(padding.dp),
     verticalArrangement=Arrangement.spacedBy(if(decor)HunterDesignSystem.Dimensions.spacing else 8.dp),
     content=content)
 }
}
/** Shared press fill for the app's accented primary actions. */
@Composable
internal fun hunterPrimaryActionFill(rest: Color, ink: Color, primaryPressed: Boolean): Color {
 val target = remember(rest, ink, primaryPressed) {
    if (!primaryPressed) rest else {
        fun contrast(bg: Color): Float {
            val a = bg.luminance()
            val b = ink.luminance()
            return (maxOf(a,b) + .05f) / (minOf(a,b) + .05f)
        }
        val floor = minOf(4.5f, contrast(rest))
        var low = 0f
        var high = .20f
        repeat(9) {
            val mid = (low + high) / 2
            if (contrast(lerp(rest, Color.White, mid)) >= floor) low = mid else high = mid
        }
        lerp(rest, Color.White, low)
    }
 }
 val reduced = LocalMonarchMotion.current.reduced || !android.animation.ValueAnimator.areAnimatorsEnabled()
 return animateColorAsState(target,
     animationSpec = if (reduced) snap() else tween(if (primaryPressed) 65 else 135),
     label = "hunter-primary-press-fill").value
}

@Composable fun HButton(
 text:String,modifier:Modifier=Modifier,primary:Boolean=false,
 enabled:Boolean=true,onClick:()->Unit
){
 val c=LocalHunter.current
 val motion=LocalMonarchMotion.current
 val shape=RoundedCornerShape(HunterDesignSystem.Dimensions.cornerButton)
 val interaction=remember{MutableInteractionSource()}
 val pressed by interaction.collectIsPressedAsState()
 val scale by animateFloatAsState(if(enabled&&pressed&&!motion.reduced).964f else 1f,
    animationSpec=motion.spec(115),label="button-press")
 val fill = hunterPrimaryActionFill(
     if (primary) c.accent else c.surface, c.onAccent, primary && enabled && pressed
 )
 Box(modifier.defaultMinSize(minHeight=HunterDesignSystem.Dimensions.touchTarget)
    .graphicsLayer{scaleX=scale;scaleY=scale}.clip(shape)
    .background(if(enabled)fill else c.input)
    .monarchOutline(shape,active=primary,pressed=pressed,enabled=enabled)
    .clickable(enabled=enabled,interactionSource=interaction,
      indication=LocalIndication.current,role=Role.Button,onClick=onClick)
    .padding(horizontal=16.dp,vertical=11.dp),contentAlignment=Alignment.Center){
  val ink=if(!enabled)c.muted else if(primary)c.onAccent else c.text
  val glyph=when(text){
      "Ver","Ver demostración"->HunterApprovedGlyph.VIEW
      "Ver sesión paso a paso"->HunterApprovedGlyph.PLAY
      "Más filtros","Ocultar filtros","Ocultar más filtros"->HunterApprovedGlyph.FILTERS
      else->null
  }
  if(glyph==null) HText(text,color=ink,size=16,bold=true)
  else Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
      HunterApprovedIcon(glyph,Modifier.size(16.dp),ink)
      HText(text,color=ink,size=16,bold=true)
  }
 }
}
@Composable fun HChip(
 text:String,selected:Boolean=false,modifier:Modifier=Modifier,onClick:()->Unit
){
 val c=LocalHunter.current
 val motion=LocalMonarchMotion.current
 val shape=RoundedCornerShape(14.dp)
 val interaction=remember{MutableInteractionSource()}
 val pressed by interaction.collectIsPressedAsState()
 val scale by animateFloatAsState(if(pressed&&!motion.reduced).965f else 1f,
    animationSpec=motion.spec(115),label="chip-press")
 val fill by animateColorAsState(if(selected)c.selected else c.input,
    animationSpec=if(motion.reduced)snap() else tween(HunterDesignSystem.Dimensions.animationMs),
    label="hunter-chip")
 Box(modifier.defaultMinSize(minHeight=HunterDesignSystem.Dimensions.touchTarget)
   .graphicsLayer{scaleX=scale;scaleY=scale}
   .clip(shape).background(fill)
   .monarchOutline(shape,active=selected,pressed=pressed)
   .semantics { this.selected=selected }
   .clickable(interactionSource=interaction,indication=LocalIndication.current,
      role=Role.Button,onClick=onClick)
   .padding(horizontal=13.dp,vertical=11.dp),contentAlignment=Alignment.Center){
   HText(text,size=15,color=if(selected)c.accent else c.text,bold=selected)
 }
}
@Composable
fun HInput(
 value:String,onChange:(String)->Unit,label:String="",modifier:Modifier=Modifier,
 number:Boolean=false,multiline:Boolean=false
){
 val c=LocalHunter.current
 val shape=RoundedCornerShape(HunterDesignSystem.Dimensions.cornerField)
 val interaction=remember{MutableInteractionSource()}
 val focused by interaction.collectIsFocusedAsState()
 Column(modifier,verticalArrangement=Arrangement.spacedBy(5.dp)){
  if(label.isNotEmpty())HText(label,size=16,color=c.muted)
  BasicTextField(
   value=value,onValueChange=onChange,
   modifier=Modifier.fillMaxWidth()
    .defaultMinSize(minHeight=HunterDesignSystem.Dimensions.touchTarget)
    .clip(shape).background(c.input).monarchOutline(shape,focused=focused)
    .padding(12.dp),
   textStyle=TextStyle(fontFamily=FitnessSans,fontSize=18.sp,color=c.text,lineHeight=25.sp,fontWeight=FontWeight.Bold),
   singleLine=!multiline,
   keyboardOptions=KeyboardOptions(
    keyboardType=if(number)KeyboardType.Decimal else KeyboardType.Text),
   cursorBrush=SolidColor(c.accent),
   interactionSource=interaction
  )
 }
}
/** Small static bevel highlights shared by the inline selectors and profile pickers. */
internal fun Modifier.hunterInlineFieldCorners(accent:Color):Modifier=drawWithContent{
 drawContent()
 val bevel=7.dp.toPx().coerceAtMost(size.minDimension*.2f)
 val length=17.dp.toPx().coerceAtMost(size.width*.24f)
 val stroke=1.5.dp.toPx()
 drawLine(accent,Offset(1f,bevel),Offset(bevel,1f),stroke)
 drawLine(accent,Offset(bevel,1f),Offset(bevel+length,1f),stroke)
 drawLine(accent,Offset(size.width-1f,size.height-bevel),Offset(size.width-bevel,size.height-1f),stroke)
 drawLine(accent,Offset(size.width-bevel,size.height-1f),Offset(size.width-bevel-length,size.height-1f),stroke)
}

internal val HunterInlineIndicatorInset=12.dp
internal val HunterInlineIndicatorWidth=24.dp

@Composable
internal fun HunterDisclosureIndicator(expanded:Boolean,color:Color,modifier:Modifier=Modifier){
 Box(modifier.width(HunterInlineIndicatorWidth),contentAlignment=Alignment.Center){
  HText(if(expanded)"▴" else "▾",size=15,color=color,bold=true)
 }
}

/** Shared native selection fields expand in context without opening a new window. */
private val LocalHunterSelectGroup=compositionLocalOf<MutableState<String?>?>{null}

@Composable
internal fun HunterSelectGroup(content:@Composable ()->Unit){
 val selected=remember{mutableStateOf<String?>(null)}
 CompositionLocalProvider(LocalHunterSelectGroup provides selected,content=content)
}

@Composable
fun HSelect(label:String,value:String,options:List<Pair<String,String>>,modifier:Modifier=Modifier,
 disabled:Set<String> = emptySet(),onChange:(String)->Unit){
 val c=LocalHunter.current
 val local=remember{mutableStateOf<String?>(null)}
 val opened=LocalHunterSelectGroup.current?:local
 val fieldId=label.ifBlank{"Seleccionar opción"}
 val expanded=opened.value==fieldId
 val shape=CutCornerShape(7.dp)
 val display=options.firstOrNull{it.first==value}?.second?:value
 val marker=if(expanded)"▴" else "▾"
 val header=if(expanded)"Selecciona una opción" else display
 fun close(){if(expanded)opened.value=null}
 androidx.activity.compose.BackHandler(enabled=expanded){close()}
 Column(modifier,verticalArrangement=Arrangement.spacedBy(5.dp)){
  if(label.isNotEmpty())HText(label,size=16,color=c.muted)
  Column(Modifier.fillMaxWidth().clip(shape).background(c.input)
   .border(1.dp,if(expanded)c.accent else c.line,shape)
   .then(if(expanded)Modifier.hunterInlineFieldCorners(c.accent) else Modifier)){
   Row(Modifier.fillMaxWidth().defaultMinSize(minHeight=48.dp)
    .then(if(expanded)Modifier.background(Brush.horizontalGradient(listOf(
        c.accent.copy(alpha=.14f),c.accent.copy(alpha=.05f)))) else Modifier)
    .clickable(role=Role.Button){opened.value=if(expanded)null else fieldId}
    .semantics{
     stateDescription=if(expanded)"Expandido" else "Contraído"
     text=AnnotatedString("$header  $marker")
    }
    .padding(start=12.dp,end=HunterInlineIndicatorInset,top=8.dp,bottom=8.dp),verticalAlignment=Alignment.CenterVertically){
    HText(header,Modifier.weight(1f).clearAndSetSemantics{},size=15,color=c.text,bold=expanded)
    Box(Modifier.width(HunterInlineIndicatorWidth).testTag("hunter-inline-header-indicator"),contentAlignment=Alignment.Center){
     HText(marker,Modifier.clearAndSetSemantics{},size=15,color=c.muted,bold=true)
    }
   }
   if(expanded){
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.accent.copy(alpha=.40f)))
    HunterInlineOptions(value,options,disabled){id->close();onChange(id)}
   }
  }
 }
}

@Composable
internal fun HunterInlineOptions(
 value:String,options:List<Pair<String,String>>,disabled:Set<String> = emptySet(),
 modifier:Modifier=Modifier,leading:@Composable ((String)->Unit)?=null,
 optionTag:((String)->String)?=null,ink:Color=LocalHunter.current.text,
 muted:Color=LocalHunter.current.muted,accent:Color=LocalHunter.current.accent,
 onAccent:Color=LocalHunter.current.onAccent,selectedBackground:Color=LocalHunter.current.selected,
 line:Color=LocalHunter.current.line,maxHeight:Dp?=null,scrollOptions:Boolean=true,
 optionTextSize:Int=16,onSelect:(String)->Unit
){
 val limit=maxHeight?:((androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp*.40f)
  .coerceIn(100f,240f).dp)
 val scrolling=if(scrollOptions)Modifier.heightIn(max=limit).verticalScroll(rememberScrollState()) else Modifier
 Column(modifier.fillMaxWidth()){
 Column(Modifier.fillMaxWidth().then(scrolling) .testTag("hunter-inline-options"),
    verticalArrangement=Arrangement.spacedBy(0.dp)){
  options.forEachIndexed{index,(id,name)->
   if(index>0)Box(Modifier.fillMaxWidth().padding(horizontal=8.dp).height(1.dp).background(line.copy(alpha=.65f)))
   val active=id==value
   val enabled=id !in disabled
   Row(Modifier.fillMaxWidth().defaultMinSize(minHeight=48.dp)
    .background(if(active)selectedBackground else Color.Transparent)
    .selectable(selected=active,enabled=enabled,role=Role.RadioButton,onClick={onSelect(id)})
    .then(optionTag?.let{Modifier.testTag(it(id))}?:Modifier)
    .padding(start=8.dp,end=HunterInlineIndicatorInset,top=7.dp,bottom=7.dp),verticalAlignment=Alignment.CenterVertically,
    horizontalArrangement=Arrangement.spacedBy(8.dp)){
    Box(Modifier.width(3.dp).height(25.dp)
       .clip(CutCornerShape(1.dp)).background(if(active)accent else Color.Transparent))
    if(leading!=null)leading(id)
    HText(if(enabled)name else "$name · No disponible",Modifier.weight(1f),size=optionTextSize,
     color=if(enabled)ink else muted,bold=active)
    Box(Modifier.width(HunterInlineIndicatorWidth).testTag("hunter-inline-option-indicator"),contentAlignment=Alignment.Center){
     Box(Modifier.size(19.dp).clip(CircleShape)
      .background(if(active)accent else Color.Transparent)
      .border(1.dp,if(active)accent else line,CircleShape),contentAlignment=Alignment.Center){
      if(active)HText("✓",size=13,color=onAccent,bold=true)
     }
    }
   }
  }
 }
 }
}
@Composable fun HCheck(label:String,checked:Boolean,modifier:Modifier=Modifier,enabled:Boolean=true,onChange:()->Unit){val c=LocalHunter.current;Row(modifier.fillMaxWidth().heightIn(min=48.dp).toggleable(value=checked,enabled=enabled,role=Role.Checkbox,onValueChange={onChange()}).semantics { contentDescription=label; stateDescription=if(checked)"Activado" else "Desactivado" }.padding(vertical=4.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){Box(Modifier.size(23.dp).clip(RoundedCornerShape(4.dp)).background(if(checked)c.accent else c.input).monarchOutline(RoundedCornerShape(4.dp),active=checked,enabled=enabled),contentAlignment=Alignment.Center){if(checked)HText("✓",size=18,color=c.onAccent,bold=true)};HText(label,Modifier.weight(1f),size=17,color=if(enabled)c.text else c.muted)}}
@Composable fun HProgress(fraction:Float,modifier:Modifier=Modifier){
 val c=LocalHunter.current
 val motion=LocalMonarchMotion.current
 val target=fraction.coerceIn(0f,1f)
 val animated by animateFloatAsState(target,animationSpec=motion.spec(330),
     label="hunter-progress")
 Box(modifier.fillMaxWidth().height(9.dp)
    .semantics{progressBarRangeInfo=ProgressBarRangeInfo(target,0f..1f)}
    .clip(RoundedCornerShape(6.dp)).background(c.input)){
  Box(Modifier.fillMaxWidth(animated).fillMaxHeight()
     .background(c.accent))
 }
}
@Composable fun HNotice(text:String){HPanel(decor=false,padding=15){HText(text,size=16,color=LocalHunter.current.muted)}}
@Composable fun Chips(options:List<Pair<String,String>>,value:String,onChange:(String)->Unit){Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(7.dp)){for((key,label)in options)HChip(label,value==key){onChange(key)}}}
private val adaptiveBitmapCache=object:android.util.LruCache<String,ImageBitmap>(48*1024){
 override fun sizeOf(key:String,value:ImageBitmap)=value.asAndroidBitmap().allocationByteCount/1024
}
@Composable fun AssetImage(path:String,modifier:Modifier=Modifier,scale:ContentScale=ContentScale.Fit,description:String?=null,alignment:Alignment=Alignment.Center,filterQuality:FilterQuality=FilterQuality.Low){
 val ctx=LocalContext.current;val tier=LocalVisualTier.current;val key=path+"|"+tier.id
 val bitmap by produceState<ImageBitmap?>(adaptiveBitmapCache.get(key),key) {
  value=kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO){
   adaptiveBitmapCache.get(key)?:runCatching{
    val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true}
    ctx.assets.open(path).use{BitmapFactory.decodeStream(it,null,bounds)}
    var sample=1
    while(maxOf(bounds.outWidth,bounds.outHeight)/sample>tier.imageEdge)sample*=2
    ctx.assets.open(path).use{BitmapFactory.decodeStream(it,null,BitmapFactory.Options().apply{inSampleSize=sample})}
     ?.let{image->
        // The two original WebPs contain disconnected dark pixels in the first few rows.
        // Trim only the blank top margin; all art and its transparency stay in the same asset.
        val originalRows=when(path){
            "ui33/companion-beru.webp"->4
            "ui33/companion-dokja.webp"->6
            else->0
        }
        val rows=(originalRows+sample-1)/sample
        if(rows in 1 until image.height) android.graphics.Bitmap.createBitmap(image,0,rows,image.width,image.height-rows)
        else image
     }?.asImageBitmap()?.also{adaptiveBitmapCache.put(key,it)}
   }.getOrNull()
  }
 }
 if(bitmap!=null)Image(bitmap!!,description,modifier,contentScale=scale,alignment=alignment,filterQuality=filterQuality)
}
@Composable fun Avatar(data:String,name:String,modifier:Modifier=Modifier){val image=remember(data){if(data.isBlank())null else runCatching{val b=Base64.decode(data.substringAfter(','),Base64.DEFAULT);BitmapFactory.decodeByteArray(b,0,b.size)?.asImageBitmap()}.getOrNull()};Box(modifier.clip(CircleShape).background(LocalHunter.current.selected),contentAlignment=Alignment.Center){if(image!=null)Image(image,null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop) else HText(name.take(1).uppercase().ifBlank{"C"},size=23,bold=true)}}
fun companionKey(p:JSONObject?)=mapOf("knight" to "igris","warrior" to "iron","bear" to "tank","insect" to "beru","scientist" to "dokja","tusk" to "tusk")[p?.s("companionCharacter")]?:"igris"
fun companionName(p:JSONObject?)=mapOf("igris" to "IGRIS","iron" to "IRON","tank" to "TANK","beru" to "BERU","dokja" to "DOKJA KIM","tusk" to "TUSK")[companionKey(p)]?:"IGRIS"
