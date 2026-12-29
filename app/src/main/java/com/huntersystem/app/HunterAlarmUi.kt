package com.huntersystem.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val alarm12HourFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
private val alarmDayLabels=listOf("L","M","X","J","V","S","D")
private val alarmDayNames=listOf("Lunes","Martes","Miércoles","Jueves","Viernes","Sábado","Domingo")

internal fun alarmDisplayHour(time: LocalTime): String = time.format(alarm12HourFormatter)

/** El reloj dibuja la hora real del aviso, no una ilustración con cifras fijas. */
internal fun alarmClockDigits(time:LocalTime?):String =
    time?.let { String.format(Locale.ROOT,"%02d:%02d",if(it.hour%12==0)12 else it.hour%12,it.minute) } ?: "--:--"

internal fun alarmClockPeriod(time:LocalTime?):String =
    if(time==null)"" else if(time.hour<12)"a. m." else "p. m."

private fun alarmLocalHour(time:LocalTime):String =
    alarmClockDigits(time).trimStart('0')+" "+alarmClockPeriod(time)

/*
 * Cada cifra está compuesta por siete caras octogonales; en claro y oscuro
 * se utiliza el acento actual (no colores fijos/violeta forzado).
 * Coordenadas normalizadas 32×48. Orden: a, b, c, d, e, f, g.
 */
private val alarmSegmentPolygons=listOf(
    listOf(5f to 1f,27f to 1f,31f to 5f,26f to 9f,6f to 9f,1f to 5f),
    listOf(28f to 7f,31f to 10f,31f to 21f,27f to 24f,23f to 20f,23f to 12f),
    listOf(27f to 25f,31f to 28f,31f to 39f,28f to 42f,23f to 37f,23f to 29f),
    listOf(1f to 43f,6f to 39f,26f to 39f,31f to 43f,27f to 47f,5f to 47f),
    listOf(5f to 25f,9f to 29f,9f to 37f,4f to 42f,1f to 39f,1f to 28f),
    listOf(4f to 7f,9f to 12f,9f to 20f,5f to 24f,1f to 21f,1f to 10f),
    listOf(6f to 24.5f,10f to 20.5f,22f to 20.5f,26f to 24.5f,22f to 28.5f,10f to 28.5f)
)
private val alarmDigitSegments=mapOf(
    '0' to intArrayOf(0,1,2,3,4,5), '1' to intArrayOf(1,2),
    '2' to intArrayOf(0,1,6,4,3), '3' to intArrayOf(0,1,6,2,3),
    '4' to intArrayOf(5,6,1,2), '5' to intArrayOf(0,5,6,2,3),
    '6' to intArrayOf(0,5,6,4,2,3), '7' to intArrayOf(0,1,2),
    '8' to intArrayOf(0,1,2,3,4,5,6), '9' to intArrayOf(0,1,2,3,5,6),
    '-' to intArrayOf(6)
)

@Composable
private fun HunterClockDigits(time:LocalTime?,modifier:Modifier=Modifier){
    val c=LocalHunter.current
    val digits=alarmClockDigits(time)
    val readable=if(time==null)"Sin próximo aviso" else alarmLocalHour(time)
    val bodyInk=if(c.isLight)lerp(c.accent,Color.Black,.30f) else lerp(c.accent,Color.White,.28f)
    val bevelInk=if(c.isLight)c.accent else lerp(c.accent,Color.White,.77f)
    Canvas(modifier.semantics{contentDescription=readable}){
        val scale=minOf(size.width/151f,size.height/48f)
        if(scale<=0f)return@Canvas
        val ox=(size.width-151f*scale)/2f
        val oy=(size.height-48f*scale)/2f
        val origins=floatArrayOf(0f,36f,83f,119f)
        var digit=0
        digits.forEach{char->
            if(char==':'){
                val ink=if(time==null)c.muted else bevelInk
                for(y in listOf(16f,28f))drawRoundRect(ink,
                    topLeft=Offset(ox+73f*scale,oy+y*scale),
                    size=Size(5f*scale,6f*scale),cornerRadius=CornerRadius(1.2f*scale))
            }else{
                val x0=origins[digit++]
                val ink=if(time==null)c.muted else bodyInk
                alarmDigitSegments[char]?.forEach{segment->
                    val points=alarmSegmentPolygons[segment]
                    val path=Path().apply{
                        val first=points.first();moveTo(ox+(x0+first.first)*scale,oy+first.second*scale)
                        points.drop(1).forEach{(x,y)->lineTo(ox+(x0+x)*scale,oy+y*scale)}
                        close()
                    }
                    if(time!=null&&!c.isLight)
                        drawPath(path,c.accent.copy(alpha=.15f),style=Stroke(width=3.5f*scale))
                    drawPath(path,Brush.linearGradient(listOf(bevelInk.copy(alpha=if(time==null).30f else 1f),ink),
                        Offset(ox+x0*scale,oy),Offset(ox+(x0+32f)*scale,oy+48f*scale)))
                    if(time!=null)drawPath(path,bevelInk.copy(alpha=if(c.isLight).55f else .8f),
                        style=Stroke(width=.48f*scale))
                }
            }
        }
    }
}

@Composable
private fun HunterDigitalAlarmFace(
    time:LocalTime?,modifier:Modifier=Modifier,heading:String?=null,
    caption:String?=null,subcaption:String?=null,onClick:(()->Unit)?=null
){
    val c=LocalHunter.current
    val shape=CutCornerShape(12.dp)
    val interaction=if(onClick==null)Modifier else Modifier.clickable(role=Role.Button,onClick=onClick)
    Box(modifier.fillMaxWidth().clip(shape)
        .background(Brush.verticalGradient(listOf(lerp(c.panel,c.accent,if(c.isLight).06f else .10f),c.bg,c.panel)))
        .then(interaction)){
        // Bisel nativo, con luces en los vértices, sin añadir partículas móviles al reloj interior.
        Canvas(Modifier.matchParentSize()){
            val cut=12.dp.toPx()
            val outer=hunterWindowRimGeometry(size.width,size.height,1.8.dp.toPx(),cut)
            if(outer!=null){
                drawPath(outer.path(),c.outlineAccent.copy(alpha=.17f),style=Stroke(width=6.dp.toPx()))
                drawPath(outer.path(),c.outlineAccent,style=Stroke(width=1.5.dp.toPx()))
            }
            val inner=hunterWindowRimGeometry(size.width,size.height,4.2.dp.toPx(),cut)
            if(inner!=null)drawPath(inner.path(),Brush.linearGradient(
                listOf(lerp(c.accent,Color.White,if(c.isLight).12f else .62f),c.line,c.accent),
                Offset.Zero,Offset(size.width,size.height)),style=Stroke(width=1.1.dp.toPx()))
            val inset=3.dp.toPx()
            drawLine(Brush.horizontalGradient(listOf(Color.Transparent,c.accent.copy(alpha=.64f),Color.Transparent)),
                Offset(22.dp.toPx(),inset),Offset(size.width-22.dp.toPx(),inset),strokeWidth=1.6.dp.toPx())
        }
        Column(Modifier.fillMaxWidth().padding(horizontal=13.dp,vertical=12.dp),
            verticalArrangement=Arrangement.spacedBy(8.dp),horizontalAlignment=Alignment.CenterHorizontally){
            if(heading!=null)HText(heading,size=17,color=c.accent,bold=true,textAlign=TextAlign.Center)
            Row(Modifier.widthIn(max=if(heading!=null)340.dp else 270.dp).fillMaxWidth(),
                horizontalArrangement=Arrangement.spacedBy(9.dp),verticalAlignment=Alignment.CenterVertically){
                if(heading!=null){
                    HunterApprovedIcon(HunterApprovedGlyph.CLOCK,Modifier.size(30.dp),c.accent)
                    Box(Modifier.height(31.dp).width(1.dp).background(c.line))
                }
                HunterClockDigits(time,Modifier.weight(1f).height(if(heading!=null)56.dp else 72.dp))
                if(time!=null)HText(alarmClockPeriod(time),size=18,color=c.text,bold=true)
            }
            if(onClick!=null){
                HunterWindowHeaderDivider()
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    HunterApprovedIcon(HunterApprovedGlyph.CLOCK,Modifier.size(20.dp),c.accent)
                    HText("Cambiar hora",size=16,bold=true)
                }
            }else{
                caption?.let{HText(it,size=15,bold=true,textAlign=TextAlign.Center)}
                subcaption?.let{HText(it,size=12,color=c.muted,textAlign=TextAlign.Center)}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HunterAlarmHourDialog(time: LocalTime, onDismiss: () -> Unit, onApply: (LocalTime) -> Unit) {
    val colors=LocalHunter.current
    val wide=LocalHunterLandscape.current
    val state=rememberTimePickerState(initialHour=time.hour,initialMinute=time.minute,is24Hour=false)
    HunterAtmosphereDialog(onDismissRequest=onDismiss,properties=DialogProperties(usePlatformDefaultWidth=false)){
        Surface(
            modifier=Modifier.padding(horizontal=8.dp,vertical=12.dp).widthIn(max=if(wide)650.dp else 418.dp).fillMaxWidth()
                .hunterSystemWindowDecoration(colors.accent,colors.isLight).clip(HunterMissionWindowShape)
                .background(colors.panel).hunterShardBackground(window=true).testTag("alarm-hour-picker"),
            shape=HunterMissionWindowShape,color=Color.Transparent,contentColor=colors.text
        ){
            Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical=14.dp),
                horizontalAlignment=Alignment.CenterHorizontally){
                Box(Modifier.fillMaxWidth().padding(horizontal=13.dp)){
                    FitnessWindowToolbar("Cambiar hora",onBack=onDismiss,onClose=onDismiss)
                }
                Spacer(Modifier.height(10.dp))
                val horizontalClock=wide && androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=540
                // Se preservan las selecciones nativas de hora/minutos y AM/PM,
                // y toda su accesibilidad; solo se aplican los colores y biseles Hunter.
                MaterialTheme(shapes=MaterialTheme.shapes.copy(
                    extraSmall=CutCornerShape(8.dp),small=CutCornerShape(10.dp),medium=CutCornerShape(12.dp)
                )){
                    TimePicker(state=state,layoutType=if(horizontalClock)TimePickerLayoutType.Horizontal else TimePickerLayoutType.Vertical,
                        colors=TimePickerDefaults.colors(selectorColor=colors.accent,clockDialColor=colors.input,
                            clockDialSelectedContentColor=colors.onAccent,clockDialUnselectedContentColor=colors.text,
                            timeSelectorSelectedContainerColor=colors.selected,
                            timeSelectorUnselectedContainerColor=colors.input,
                            timeSelectorSelectedContentColor=colors.text,timeSelectorUnselectedContentColor=colors.muted,
                            periodSelectorSelectedContainerColor=colors.accent,
                            periodSelectorUnselectedContainerColor=colors.input,
                            periodSelectorSelectedContentColor=colors.onAccent,periodSelectorUnselectedContentColor=colors.text,
                            periodSelectorBorderColor=colors.outlineAccent))
                }
                Row(Modifier.fillMaxWidth().padding(horizontal=14.dp),
                    horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    HButton("Cancelar",Modifier.weight(1f)){onDismiss()}
                    HButton("Aplicar hora",Modifier.weight(1f),primary=true){
                        onApply(LocalTime.of(state.hour,state.minute))
                    }
                }
            }
        }
    }
}

@Composable
private fun HunterAlarmPermissions(ui:NativeUi,exactAllowed:Boolean,notificationsAllowed:Boolean){
    val c=LocalHunter.current
    val context=LocalContext.current
    var expanded by remember{mutableStateOf(false)}
    HPanel(decor=false,padding=10){
        Row(Modifier.fillMaxWidth().heightIn(min=46.dp).clip(RoundedCornerShape(9.dp))
            .clickable(role=Role.Button){expanded=!expanded}.testTag("alarm-permissions").padding(horizontal=3.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
            HunterApprovedIcon(HunterApprovedGlyph.REMINDERS,Modifier.size(23.dp),c.accent)
            HText("Permisos de avisos",Modifier.weight(1f),size=16,bold=true)
            HunterDisclosureIndicator(expanded,c.accent)
        }
        // El estado importante queda visible incluso cuando el panel está cerrado.
        if(!notificationsAllowed)HText("Sin permiso de notificaciones no se mostrarán avisos.",
            size=13,color=c.muted,bold=true)
        if(!exactAllowed)HText("Modo aproximado · Android puede retrasar el aviso.",size=13,color=c.muted)
        if(expanded){
            HunterWindowHeaderDivider()
            if(Build.VERSION.SDK_INT>=31&&!exactAllowed){
                HText("Android requiere autorizar «Alarmas y recordatorios» para avisar a la hora exacta. Es opcional.",
                    size=13,color=c.muted)
                HButton("Permitir alarmas exactas",Modifier.fillMaxWidth()){
                    ui.attempt{context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:"+context.packageName)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))}
                }
            }else HText("Precisión exacta disponible",size=13,color=c.muted)
            HText(if(notificationsAllowed)"Notificaciones autorizadas" else "Notificaciones pendientes",
                size=14,bold=true)
            HText("El sonido de los avisos enérgicos o suaves se ajusta en los canales de notificación de Android.",
                size=13,color=c.muted)
            HButton("Autorizar notificaciones",Modifier.fillMaxWidth()){ui.requestNotifications()}
        }
    }
}

@Composable
private fun AlarmPencil(modifier:Modifier=Modifier,tint:Color=LocalHunter.current.accent){
    Canvas(modifier){
        val x=size.width/24f;val y=size.height/24f
        val path=Path().apply{
            moveTo(3*x,21*y);lineTo(4.5f*x,15.5f*y);lineTo(17*x,3*y)
            lineTo(21*x,7*y);lineTo(8.5f*x,19.5f*y);close()
        }
        drawPath(path,tint,style=Stroke(1.8.dp.toPx()))
        drawLine(tint,Offset(14.8f*x,5.2f*y),Offset(18.8f*x,9.2f*y),strokeWidth=1.5.dp.toPx(),cap=StrokeCap.Round)
    }
}

@Composable
private fun HunterAlarmRow(item:HunterAlarm,now:ZonedDateTime,edit:()->Unit,toggle:()->Unit){
    val c=LocalHunter.current
    val next=HunterAlarms.next(item,now)
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(8.dp)){
        Row(Modifier.weight(1f).heightIn(min=60.dp).clip(RoundedCornerShape(8.dp))
            .clickable(role=Role.Button,onClick=edit).testTag("alarm-edit:${item.id}")
            .padding(horizontal=3.dp,vertical=6.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                HText(alarmLocalHour(item.time),size=25,bold=true,color=if(item.enabled)c.text else c.muted)
                HText(item.title,size=16,bold=true)
                val dayText=if(item.days.size==7)"Todos los días"
                    else item.days.sorted().joinToString(" "){alarmDayLabels[it-1]}
                HText("$dayText · "+if(item.tone=="soft")"Suave" else "Enérgico",size=12,color=c.muted)
                HText(if(item.enabled&&next!=null)"Próxima: "+next.toLocalDate()+" · "+alarmLocalHour(next.toLocalTime())
                    else "Pausada",size=12,color=c.muted)
            }
            AlarmPencil(Modifier.size(20.dp),c.accent)
        }
        Box(Modifier.width(1.dp).height(33.dp).background(c.line))
        Switch(checked=item.enabled,onCheckedChange={toggle()},
            modifier=Modifier.testTag("alarm-toggle:${item.id}").semantics{
                contentDescription="Alarma activa: ${item.title}"
                stateDescription=if(item.enabled)"Activada" else "Pausada"
            },
            colors=SwitchDefaults.colors(checkedThumbColor=c.onAccent,checkedTrackColor=c.accent,
                uncheckedThumbColor=c.muted,uncheckedTrackColor=c.input,uncheckedBorderColor=c.line))
    }
}

@Composable
private fun HunterAlarmDayPicker(days:List<Int>,onToggle:(Int)->Unit){
    val c=LocalHunter.current
    HText("Días de repetición",size=16,color=c.accent,bold=true)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(3.dp)){
        alarmDayLabels.forEachIndexed{index,label->
            val day=index+1;val active=day in days
            Box(Modifier.weight(1f).height(48.dp).toggleable(value=active,role=Role.Checkbox,
                onValueChange={onToggle(day)}).testTag("alarm-day:$day").semantics{
                contentDescription=alarmDayNames[index];stateDescription=if(active)"Seleccionado" else "No seleccionado"
            },contentAlignment=Alignment.Center){
                BoxWithConstraints(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center){
                    Box(Modifier.size(minOf(maxWidth,40.dp)).clip(CircleShape)
                        .background(if(active)c.accent else c.input)
                        .monarchOutline(CircleShape,active=active),contentAlignment=Alignment.Center){
                        HText(label,size=15,bold=true,color=if(active)c.onAccent else c.muted)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmToneGlyph(energetic:Boolean,modifier:Modifier=Modifier,tint:Color=LocalHunter.current.accent){
    Canvas(modifier){
        val heights=if(energetic)listOf(.31f,.65f,.94f,.65f,.31f) else listOf(.22f,.48f,.72f,.48f,.22f)
        heights.forEachIndexed{index,height->
            val x=size.width*(.12f+.19f*index)
            val half=size.height*height/2f
            drawLine(tint,Offset(x,size.height/2f-half),Offset(x,size.height/2f+half),
                strokeWidth=2.dp.toPx(),cap=StrokeCap.Round)
        }
    }
}

@Composable
private fun HunterAlarmTone(tone:String,onSelect:(String)->Unit){
    val c=LocalHunter.current
    HText("Sonido",size=16,color=c.accent,bold=true)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
        listOf("energetic" to "Enérgico","soft" to "Suave").forEach{(id,label)->
            val active=tone==id
            val shape=RoundedCornerShape(12.dp)
            Row(Modifier.weight(1f).heightIn(min=52.dp).clip(shape)
                .background(if(active)c.selected else c.input).monarchOutline(shape,active=active)
                .selectable(active,role=Role.RadioButton){onSelect(id)}.testTag("alarm-tone:$id")
                .padding(horizontal=8.dp,vertical=6.dp),
                horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
                AlarmToneGlyph(id=="energetic",Modifier.size(21.dp),if(active)c.accent else c.muted)
                HText(label,Modifier.weight(1f),size=14,bold=true)
                if(active)HText("✓",size=16,color=c.accent,bold=true)
            }
        }
    }
}

@Composable
private fun HunterAlarmNoteField(detail:String,changeDetail:(String)->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(HunterDesignSystem.Dimensions.cornerField)
    val interaction=remember{MutableInteractionSource()}
    val focused by interaction.collectIsFocusedAsState()
    Column(Modifier.fillMaxWidth().testTag("alarm-note"),
        verticalArrangement=Arrangement.spacedBy(5.dp)){
        HText("Nota (opcional)",size=16,color=c.muted)
        BasicTextField(value=detail,onValueChange=changeDetail,
            modifier=Modifier.fillMaxWidth().heightIn(min=60.dp).clip(shape)
                .background(c.input).monarchOutline(shape,focused=focused).padding(12.dp),
            textStyle=TextStyle(fontFamily=FitnessSans,fontSize=16.sp,color=c.text,
                lineHeight=22.sp,fontWeight=FontWeight.Bold),
            singleLine=false,maxLines=4,cursorBrush=SolidColor(c.accent),
            interactionSource=interaction,decorationBox={input->
                Box(Modifier.fillMaxWidth()){
                    if(detail.isEmpty())HText("Agregar una nota…",size=14,color=c.muted)
                    input()
                }
            })
    }
}

@Composable
private fun HunterAlarmDeleteAction(delete:()->Unit){
    val c=LocalHunter.current
    Row(Modifier.fillMaxWidth().heightIn(min=48.dp).clickable(role=Role.Button,onClick=delete)
        .testTag("alarm-delete"),horizontalArrangement=Arrangement.Center,
        verticalAlignment=Alignment.CenterVertically){
        Canvas(Modifier.size(20.dp)){
            val x=size.width/24f;val y=size.height/24f
            val stroke=1.7.dp.toPx()
            val path=Path().apply{
                moveTo(5*x,7*y);lineTo(19*x,7*y)
                moveTo(8*x,7*y);lineTo(9*x,3*y);lineTo(15*x,3*y);lineTo(16*x,7*y)
                moveTo(7*x,7*y);lineTo(8*x,21*y);lineTo(16*x,21*y);lineTo(17*x,7*y)
                moveTo(10*x,10*y);lineTo(10*x,17*y)
                moveTo(14*x,10*y);lineTo(14*x,17*y)
            }
            drawPath(path,c.accent,style=Stroke(width=stroke,cap=StrokeCap.Round))
        }
        Spacer(Modifier.width(8.dp))
        HText("Eliminar alarma",size=15,color=c.accent,bold=true)
    }
}

@Composable
private fun HunterAlarmEditor(
    editId:String?,title:String,time:LocalTime,days:List<Int>,tone:String,detail:String,
    changeTitle:(String)->Unit,chooseTime:()->Unit,toggleDay:(Int)->Unit,changeTone:(String)->Unit,
    changeDetail:(String)->Unit,delete:()->Unit,cancel:()->Unit,save:()->Unit
){
    val c=LocalHunter.current
    val wide=LocalHunterLandscape.current
    HunterAtmosphereDialog(onDismissRequest=cancel,properties=DialogProperties(usePlatformDefaultWidth=false)){
        BoxWithConstraints(Modifier.fillMaxWidth().padding(horizontal=8.dp,vertical=12.dp),
            contentAlignment=Alignment.Center){
            val maxBody=(maxHeight-160.dp).coerceIn(64.dp,690.dp)
            Column(Modifier.widthIn(max=if(wide)790.dp else 430.dp).fillMaxWidth()
                .hunterSystemWindowFrame(c.bg).testTag("alarm-editor").padding(13.dp),
                verticalArrangement=Arrangement.spacedBy(10.dp)){
                FitnessWindowToolbar(if(editId==null)"Nuevo recordatorio" else "Editar recordatorio",
                    onBack=cancel,onClose=cancel)
                Column(Modifier.fillMaxWidth().heightIn(max=maxBody).verticalScroll(rememberScrollState()),
                    verticalArrangement=Arrangement.spacedBy(10.dp)){
                    HunterWindowSections(minimumWidth=570,first = {
                        HInput(title,changeTitle,"Nombre",Modifier.testTag("alarm-name"))
                        HunterDigitalAlarmFace(time,Modifier.testTag("alarm-change-time"),onClick=chooseTime)
                        HunterAlarmDayPicker(days,toggleDay)
                    },second = {
                        if(!wide)HunterWindowHeaderDivider()
                        HunterAlarmTone(tone,changeTone)
                        HunterAlarmNoteField(detail,changeDetail)
                    })
                    if(editId!=null)HunterAlarmDeleteAction(delete)
                }
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    HButton("Cancelar",Modifier.weight(1f)){cancel()}
                    HButton("Guardar",Modifier.weight(1f),primary=true){save()}
                }
            }
        }
    }
}

/** Galería de alarmas, configuración y visualización del próximo aviso. */
@Composable
fun HunterAlarmScreen(ui:NativeUi){
    val store=ui.store
    val context=LocalContext.current
    val colors=LocalHunter.current
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val exactAllowed=remember(context,lifecycleState){HunterAlarms.exactAllowed(context)}
    val notificationsAllowed=remember(context,lifecycleState){NotificationManagerCompat.from(context).areNotificationsEnabled()}
    val alarms=remember{mutableStateListOf<HunterAlarm>().apply{addAll(HunterAlarms.list(store))}}
    var editId by remember{mutableStateOf<String?>(null)}
    var editing by remember{mutableStateOf(false)}
    var choosingTime by remember{mutableStateOf(false)}
    var title by remember{mutableStateOf("Revisar mis misiones")}
    var time by remember{mutableStateOf(LocalTime.of(18,0))}
    var tone by remember{mutableStateOf("energetic")}
    var detail by remember{mutableStateOf("")}
    val days=remember{mutableStateListOf<Int>()}
    var deleteId by remember{mutableStateOf<String?>(null)}
    val now=ZonedDateTime.now()
    fun edit(item:HunterAlarm?=null){
        editId=item?.id
        title=item?.title?:"Revisar mis misiones"
        time=item?.time?:LocalTime.of(18,0)
        tone=item?.tone?:"energetic"
        detail=item?.detail?:""
        days.clear();days.addAll(item?.days?.sorted()?:listOf(1,2,3,4,5,6,7))
        choosingTime=false
        editing=true
    }
    fun saveAlarms(next:List<HunterAlarm>){
        ui.attempt{
            HunterAlarms.persist(store,next)
            alarms.clear();alarms.addAll(next)
        }
    }
    fun cancelEditor(){
        choosingTime=false
        editing=false
    }
    val upcoming=alarms.mapNotNull{a->HunterAlarms.next(a,now)?.let{a to it}}.minByOrNull{it.second.toInstant()}
    HunterDigitalAlarmFace(upcoming?.second?.toLocalTime(),heading="Próximo aviso",
        caption=upcoming?.first?.title ?: "No hay alarmas activas",
        subcaption=upcoming?.second?.let{at->
            at.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL,Locale("es"))
                .replaceFirstChar{it.titlecase(Locale("es"))}+" · "+at.toLocalDate()
        } ?: "Añade una alarma o activa una existente.")
    HunterAlarmPermissions(ui,exactAllowed,notificationsAllowed)
    Row(Modifier.fillMaxWidth().hunterTutorialAnchor("reminders-alarms"),horizontalArrangement=Arrangement.spacedBy(8.dp),
        verticalAlignment=Alignment.CenterVertically){
        Heading("Mis alarmas · "+alarms.size+"/12",Modifier.weight(1f),size=21)
        HButton("+ Nueva",Modifier.testTag("alarm-new"),primary=true,enabled=alarms.size<12){edit()}
    }
    if(alarms.isEmpty()){
        HPanel(padding=14,decor=false){
            HText("Todavía no tienes alarmas.",bold=true)
            HText("Configura avisos para misiones, descansos o para revisar tus logros.",size=14,color=colors.muted)
            HButton("Crear mi primera alarma",Modifier.fillMaxWidth(),primary=true){edit()}
        }
    }else{
        HPanel(padding=10,decor=false){
            alarms.forEachIndexed{index,item->
                key(item.id){
                    if(index>0)HunterWindowHeaderDivider()
                    HunterAlarmRow(item,now,edit={edit(item)},toggle={
                        saveAlarms(alarms.map{if(it.id==item.id)it.copy(enabled=!it.enabled) else it})
                    })
                }
            }
        }
        HText("Toca una alarma para editarla",Modifier.fillMaxWidth(),size=13,color=colors.muted,textAlign=TextAlign.Center)
    }
    if(editing){
        HunterAlarmEditor(editId,title,time,days,tone,detail,
            changeTitle={title=it.take(70)},chooseTime={choosingTime=true},
            toggleDay={day->if(day in days)days.remove(day) else days.add(day)},
            changeTone={tone=it},changeDetail={detail=it.take(140)},
            delete={deleteId=editId},cancel=::cancelEditor,save={
                ui.attempt{
                    require(title.trim().isNotBlank()){"Escribe un nombre para la alarma"}
                    require(days.isNotEmpty()){"Elige al menos un día"}
                    val selected=days.toSet()
                    val result=if(editId==null)HunterAlarms.newAlarm(title,time,selected,tone,detail)
                        else HunterAlarm(editId!!,title.trim().take(70),time,selected,
                            alarms.firstOrNull{it.id==editId}?.enabled?:true,tone,detail)
                    val updated=if(editId==null)alarms.toList()+result
                        else alarms.map{if(it.id==editId)result else it}
                    HunterAlarms.persist(store,updated)
                    alarms.clear();alarms.addAll(updated)
                    editing=false
                    if(Build.VERSION.SDK_INT>=33)ui.requestNotifications()
                    ui.message("Alarma guardada")
                }
            })
    }
    if(editing && choosingTime){
        HunterAlarmHourDialog(time,onDismiss={choosingTime=false}){chosen->
            time=chosen
            choosingTime=false
        }
    }
    if(deleteId!=null){
        AlertDialog(onDismissRequest={deleteId=null},
            modifier=Modifier.hunterSystemWindowDecoration(colors.accent,colors.isLight).clip(HunterMissionWindowShape)
                .background(colors.panel).hunterShardBackground(window=true),
            shape=HunterMissionWindowShape,containerColor=Color.Transparent,
            title={HunterCenteredWindowBanner("Eliminar alarma")},
            text={HText("Dejará de sonar sin alterar tus misiones ni tus registros.",size=15)},
            confirmButton={TextButton(onClick={
                val id=deleteId!!
                saveAlarms(alarms.filterNot{it.id==id})
                if(editId==id)cancelEditor()
                deleteId=null
            }){HText("Eliminar",size=16,color=colors.accent)}},
            dismissButton={TextButton(onClick={deleteId=null}){HText("Cancelar",size=16)}})
    }
}
