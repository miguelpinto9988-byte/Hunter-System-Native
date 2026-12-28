package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huntersystem.app.planning.ConfirmedLoadPolicy
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Explicit manual recording, independent of mission checkboxes. Number buttons
 * confirm only the chosen planned series, never another one. A weighted
 * exercise can be marked with unknown load (0, no load evidence); the pencil
 * records real kg separately and never substitutes a recommendation.
 */
@Composable
fun SessionRecord(ui:NativeUi,date:String) {
    val s=ui.store
    val c=LocalHunter.current
    s.revision.intValue
    val l=runCatching{s.log(date)}.getOrNull()
    if(l==null){HNotice("El registro está disponible en la fecha de hoy.");return}
    val closed=l.b("complete")||l.b("pain")
    val visible=l.a("items").objects().withIndex().filter{s.catalog.byId[it.value.s("id")]!=null}
    val active=visible.filterNot{it.value.b("archived")}
    val total=active.sumOf{it.value.i("sets").coerceAtLeast(0).toLong()}
    val recorded=active.sumOf{(_,item)->item.a("actual").objects().count{it.b("done")}.coerceAtMost(item.i("sets").coerceAtLeast(0)).toLong()}
    var editing by rememberSaveable(date){mutableStateOf<Int?>(null)}
    var refreshSet by remember(date){mutableStateOf<Int?>(null)}
    val dateLabel=runCatching { LocalDate.parse(date).format(DateTimeFormatter.ofPattern("d MMM uuuu",Locale("es","PE"))) }.getOrDefault(date)
    Eyebrow("REGISTRO DETALLADO · $dateLabel")
    HPanel(padding=12,decor=false) {
        Heading("$recorded de $total series registradas",size=22)
        HText("Marca solo lo que realizaste.",size=15,color=c.muted)
    }
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(9.dp)){
        Box(Modifier.width(3.dp).height(36.dp).clip(RoundedCornerShape(2.dp)).background(c.accent))
        Column(Modifier.weight(1f)){
            Heading("Ejercicios de la misión",size=21)
            HText("Toca el número de la serie para marcarla. Ajusta si hiciste una cantidad distinta.",size=13,color=c.muted)
        }
    }
    HunterWindowHeaderDivider()
    HPanel(padding=8,decor=false) {
        visible.forEachIndexed { row,(i,item) ->
            if(row>0)Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
            val e=s.catalog.byId.getValue(item.s("id"))
            val compatible=s.rules.compatibleWithMission(e,s.adjusted(),item)
            val canEdit=!closed&&!item.b("archived")&&compatible
            val expanded=editing==i&&canEdit
            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                CompactRecordRow(ui,e,item,canEdit,expanded,i,
                    onEdit={
                        editing=if(expanded)null else i
                    },
                    onSeries={si->
                        // Every number is a direct toggle. A number confirms the
                        // planned dose, not an unconfirmed actual external load.
                        // No load context is created by confirmSet with unknown kg=0.
                        ui.attempt {
                            s.toggleRecordedSet(date,i,si)
                            // Keep any other pending pencil edits intact.
                            if(expanded)refreshSet=si
                        }
                    }
                )
                if(item.b("archived"))HText(item.s("archiveReason","Ejercicio archivado"),size=13,color=c.muted)
                else if(!compatible&&!closed)HText("Revisa las restricciones del perfil antes de registrar.",size=13,color=c.muted)
                if(expanded)key(i) {
                    InlineExerciseRecordEditor(ui,date,i,item,e,requestedSet=null,
                        onRequestConsumed={},
                        onDone={editing=null;refreshSet=null},
                        refreshSet=refreshSet,onRefreshConsumed={refreshSet=null})
                }
            }
        }
    }
    if(!closed){
        val ready=s.canFinish(date)
        if(!ready)HText("Antes de finalizar, confirma los ejercicios y tareas realizados. Si necesitas detenerte por molestias, utiliza el botón de abajo.",
            size=13,color=c.muted)
        HButton("Completar sesión · encuesta final",Modifier.fillMaxWidth(),primary=true,
            enabled=ready&&editing==null){
            ui.open("progress-survey",obj("scope" to "daily","date" to date))
        }
        HButton("Detener por molestias",Modifier.fillMaxWidth()){ui.open("pain",obj("date" to date))}
    }else HNotice(if(l.b("complete"))"✓ Sesión completada. Los registros se conservan." else "Sesión detenida por molestias.")
}

@Composable
private fun CompactRecordRow(
    ui:NativeUi,e:Exercise,item:JSONObject,editable:Boolean,expanded:Boolean,index:Int,
    onEdit:()->Unit,onSeries:(Int)->Unit
) {
    val c=LocalHunter.current
    ui.store.revision.intValue
    val sets=item.i("sets").coerceAtLeast(0)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val controlWidth=(sets*52-4+(if(editable)52 else 0)).coerceAtLeast(48).dp
        val horizontal=maxWidth>=controlWidth+150.dp
        val exerciseName:@Composable (Modifier)->Unit={m->
            Column(m) {
                MissionCompactExerciseName(e,Modifier.fillMaxWidth()) { ui.open("exercise",obj("id" to e.id)) }
                HText(compactMissionDose(item,e),size=14,bold=true)
            }
        }
        val controls:@Composable (Modifier)->Unit={m->
            BoxWithConstraints(m) {
                // A dedicated row of 48dp hit areas, never a horizontally
                // scrolling gesture container. Keep the pencil beside row one.
                val available=maxWidth-(if(editable)52.dp else 0.dp)
                val columns=((available.value+4f)/52f).toInt().coerceAtLeast(1)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.Top,
                    horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)) {
                        (0 until sets).chunked(columns).forEach { group->
                            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp,Alignment.End),
                                verticalAlignment=Alignment.CenterVertically) {
                                for(si in group) {
                                    val done=item.a("actual").optJSONObject(si)?.b("done")==true
                                    val shape=RoundedCornerShape(9.dp)
                                    Box(Modifier.size(48.dp).clip(shape)
                                        .background(if(done)c.accent else c.input)
                                        .monarchOutline(shape,active=done,enabled=editable)
                                        .toggleable(value=done,enabled=editable,role=Role.Checkbox,
                                            onValueChange={onSeries(si)})
                                        .semantics {
                                            contentDescription="Serie ${si+1} de ${e.name}"
                                            stateDescription=if(done)"Registrada; tocar para desmarcar" else "Pendiente"
                                        }
                                        .testTag("recordSet-$index-$si"),contentAlignment=Alignment.Center) {
                                        Column(horizontalAlignment=Alignment.CenterHorizontally) {
                                            HText((si+1).toString(),size=16,bold=true,color=if(done)c.onAccent else if(editable)c.text else c.muted)
                                            if(done)HText("✓",size=12,bold=true,color=c.onAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if(editable) {
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(9.dp))
                            .monarchOutline(RoundedCornerShape(9.dp),active=expanded)
                            .clickable(role=Role.Button,onClick=onEdit)
                            .semantics { contentDescription=if(expanded)"Cerrar ajustes de ${e.name}" else "Ajustar series de ${e.name}" }
                            .testTag("recordEdit-$index"),contentAlignment=Alignment.Center) {
                            HText(if(expanded)"×" else "✎",size=20,color=c.accent,bold=true)
                        }
                    }
                }
            }
        }
        if(horizontal)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp),
            verticalAlignment=Alignment.CenterVertically) {
            exerciseName(Modifier.weight(1f))
            controls(Modifier.width(controlWidth))
        } else Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
            exerciseName(Modifier.fillMaxWidth())
            controls(Modifier.fillMaxWidth())
        }
    }

}

private data class ManualSeriesDraft(
    val index:Int,
    val amount:String,
    val kg:String,
    val machine:String,
    val nextKg:String,
    val saved:Boolean,
    val selected:Boolean,
    val modified:Boolean=false,
    val loadEdited:Boolean=false
)

private fun readDraft(s:NativeStore,item:JSONObject,e:Exercise,index:Int):ManualSeriesDraft {
    val a=item.a("actual").optJSONObject(index)?:JSONObject()
    val saved=a.b("done")
    return ManualSeriesDraft(
        index,
        formatExerciseLoad(a.n("value",s.planner.seriesTarget(item,index).toDouble())),
        // A planned or recommended weight is not an actual weight.
        if(saved&&e.recordsExternalLoad&&a.n("kg")>0)formatExerciseLoad(a.n("kg")) else "",
        if(saved)NativeLoadReferences.recordedEquipment(a).orEmpty() else NativeLoadReferences.rememberedEquipment(item),
        if(saved)NativeLoadReferences.recordedStep(a)?.let(::formatExerciseLoad).orEmpty() else "",
        saved,saved
    )
}

private data class SeriesWrite(
    val index:Int,val amount:Double,val load:Double,val done:Boolean,
    val equipment:String?,val next:Double?
)

private fun decimal(text:String)=text.trim().replace(',','.').toDoubleOrNull()?.takeIf{it.isFinite()}

/** Validate all edited rows before writing any; untouched pending rows stay pending. */
private fun validateDraft(item:JSONObject,e:Exercise,draft:ManualSeriesDraft):SeriesWrite? {
    if(!draft.modified)return null
    val index=draft.index
    val original=item.a("actual").optJSONObject(index)?:JSONObject()
    val unit=NativeLoadReferences.unit(e)
    if(!draft.selected) {
        if(!draft.saved)return null
        return SeriesWrite(index,original.n("value"),original.n("kg"),false,null,null)
    }
    val amount=decimal(draft.amount)
    require(amount!=null && amount>0 && amount<=if(item.s("unit",e.unit)=="sec")3600.0 else 300.0) {
        "Revisa la cantidad realizada de la serie ${index+1}"
    }
    val load=if(!e.recordsExternalLoad||draft.kg.isBlank())0.0 else decimal(draft.kg)
    require(load!=null&&load in 0.0..200.0) {"Revisa la carga utilizada de la serie ${index+1}"}
    if(e.recordsExternalLoad && draft.kg.isNotBlank())
        require(load>0){"Indica una carga real positiva o deja el peso sin registrar en la serie ${index+1}"}
    val equipment=draft.machine.takeIf{unit!=null&&(draft.loadEdited||NativeLoadReferences.recordedContext(original,e,draft.machine))}
    val next=draft.nextKg.takeIf{unit==LoadContextUnit.GYM&&it.isNotBlank()}?.let {
        decimal(it)?:error("Revisa el otro peso disponible de la serie ${index+1}")
    }
    if(next!=null){
        val currentKilos=ConfirmedLoadPolicy.kilos(load)
        val nextKilos=ConfirmedLoadPolicy.kilos(next)
        require(equipment!=null&&NativeLoadReferences.context(e,equipment)!=null&&currentKilos!=null&&
            nextKilos!=null&&nextKilos>currentKilos){"El otro peso disponible debe superar la carga registrada y corresponder al equipo indicado."}
    }
    return SeriesWrite(index,amount,load,true,equipment,next)
}

/**
 * The pencil is the only editor: it expands within the list. Changes are
 * held locally, and Listo confirms only explicitly edited or selected rows.
 * [onlySet] supports callers of the former series entry point with this same
 * editor, avoiding a second independent recording implementation.
 */
@Composable
private fun InlineExerciseRecordEditor(
    ui:NativeUi,date:String,itemIndex:Int,item:JSONObject,e:Exercise,
    requestedSet:Int?,onRequestConsumed:()->Unit,onDone:()->Unit,
    onlySet:Int?=null,showReferenceByDefault:Boolean=false,
    refreshSet:Int?=null,onRefreshConsumed:()->Unit={}
) {
    val s=ui.store
    val c=LocalHunter.current
    val log=s.logs.optJSONObject(date)?:return
    val indices=remember(itemIndex,item.s("id"),onlySet) {
        if(onlySet==null)(0 until item.i("sets").coerceAtLeast(0)).toList()
        else listOf(onlySet).filter{it in 0 until item.i("sets")}
    }
    val drafts=remember(date,itemIndex,item.s("id"),onlySet) {
        mutableStateMapOf<Int,ManualSeriesDraft>().apply{indices.forEach{put(it,readDraft(s,item,e,it))}}
    }
    var referenceIndex by rememberSaveable(date,itemIndex,onlySet) {
        mutableStateOf(if(showReferenceByDefault)onlySet else null)
    }
    fun change(index:Int,op:(ManualSeriesDraft)->ManualSeriesDraft) {
        drafts[index]?.let { drafts[index]=op(it) }
    }
    fun select(index:Int) {
        change(index){d->if(d.selected)d else d.copy(selected=true,modified=true)}
    }
    LaunchedEffect(refreshSet) {
        refreshSet?.let { index->
            if(index in indices)drafts[index]=readDraft(s,item,e,index)
            onRefreshConsumed()
        }
    }
    LaunchedEffect(requestedSet) {
        requestedSet?.let { select(it); onRequestConsumed() }
    }
    val timed=item.s("unit",e.unit)=="sec"
    val loadUnit=NativeLoadReferences.unit(e)
    HPanel(padding=8,decor=false,accentGlow=true) {
        HText(if(timed)"Ajustar segundos" else "Ajustar repeticiones",size=16,bold=true,color=c.accent)
        if(e.sides)HText("Cantidad por lado.",size=12,color=c.muted)
        val assigned=item.n("coordinatedLoadKg").takeIf{it>0&&loadUnit==LoadContextUnit.DUMBBELL}
        if(assigned!=null)HText("Carga asignada: ${formatExerciseLoad(assigned)} kg por mancuerna. Indica la que realmente usaste.",
            size=12,color=c.muted)
        indices.forEachIndexed{row,index->
            if(row>0)Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
            val d=drafts[index]?:return@forEachIndexed
            Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    HText("Serie ${index+1}",Modifier.weight(1f),size=15,bold=true)
                    if(d.selected) {
                        CompactRecordAmount(
                            value=d.amount,onChange={v->change(index){it.copy(amount=v,modified=true)}},
                            unit=if(timed)"s" else "reps",
                            description=if(timed)"Segundos de serie ${index+1}" else "Repeticiones de serie ${index+1}",
                            modifier=Modifier.weight(1.15f).testTag("recordAmount-$itemIndex-$index"))
                        // Legacy single-series checkpoint has no numbered toggle above it.
                        // The normal pencil panel uses the visible number for undo.
                        if(onlySet!=null)Box(Modifier.size(48.dp).clip(RoundedCornerShape(7.dp))
                            .clickable(role=Role.Button) { change(index){it.copy(selected=false,modified=true)} }
                            .semantics{contentDescription=if(d.saved)"Desmarcar serie ${index+1}" else "Dejar pendiente serie ${index+1}"},
                            contentAlignment=Alignment.Center) {
                            HText("×",size=18,bold=true,color=c.muted)
                        }
                    } else {
                        val shape=RoundedCornerShape(9.dp)
                        Box(Modifier.weight(1.15f).heightIn(min=48.dp).clip(shape).background(c.input)
                            .monarchOutline(shape)
                            .clickable(role=Role.Button){select(index)}
                            .semantics { contentDescription="Serie ${index+1} pendiente; tocar para registrar" }
                            .testTag("recordPending-$itemIndex-$index"),
                            contentAlignment=Alignment.Center) {
                            HText("Pendiente",size=15,color=c.muted,bold=true)
                        }
                    }
                }
                if(d.selected) {
                    if(e.recordsExternalLoad) {
                        HInput(d.kg,{v->change(index){it.copy(kg=v,modified=true,loadEdited=true)}},
                            when(loadUnit) {
                                LoadContextUnit.DUMBBELL->"Carga real (opcional) · kg por mancuerna"
                                LoadContextUnit.GYM->"Carga real (opcional) · kg del equipo"
                                null->"Carga real (opcional) · kg"
                            },Modifier.fillMaxWidth().testTag("recordKg-$itemIndex-$index"),number=true)
                        if(loadUnit==LoadContextUnit.GYM){
                            HInput(d.machine,{v->change(index){old->
                                val value=v.take(48)
                                if(NativeLoadReferences.context(e,old.machine)!=NativeLoadReferences.context(e,value))
                                    old.copy(machine=value,kg="",nextKg="",modified=true,loadEdited=false)
                                else old.copy(machine=value,modified=true)
                            }},"Máquina o equipo (opcional)")
                            if(d.machine.isNotBlank())
                                HInput(d.nextKg,{v->change(index){it.copy(nextKg=v,modified=true)}},
                                    "Otro peso disponible · kg (opcional)",number=true)
                        }
                        if(loadUnit!=null) {
                            HButton(if(referenceIndex==index)"Ocultar referencia de carga" else "Ver referencia de carga",
                                Modifier.fillMaxWidth()){referenceIndex=if(referenceIndex==index)null else index}
                            if(referenceIndex==index) {
                                val revision=s.revision.intValue
                                val reference=remember(date,itemIndex,index,d.machine,revision) {
                                    val p=s.adjusted()
                                    NativeLoadReferences.reviewDetailed(s.logs,date,item,e,d.machine,
                                        MonarchProgressRepository(s).efforts(),s.catalog.classification(e.id)?.category,
                                        s.rules.active(p)||s.rules.gate(p).reduced||p.i("age")<18||log.b("fatigue")||
                                            log.b("pain")||log.b("interrupted")||!s.rules.compatibleWithMission(e,p,item),
                                        NativeLoadReferences.declaredDumbbellWeights(p))
                                }
                                LoadRecommendationCard(reference,loadUnit,canFill=!d.saved&&!item.b("archived")&&
                                    !log.b("complete")&&!log.b("pain")&&!log.b("interrupted")){kg->
                                    change(index){old->old.copy(kg=formatExerciseLoad(kg),modified=true,loadEdited=true,
                                        nextKg=old.nextKg.takeUnless{decimal(it)?.let{next->next<=kg}==true}.orEmpty())}
                                }
                            }
                        }
                    }
                }
            }
        }
        HButton("Listo",Modifier.align(Alignment.CenterHorizontally).widthIn(min=112.dp),primary=true) {
            ui.attempt {
                val writes=indices.mapNotNull{index->drafts[index]?.let{validateDraft(item,e,it)}}
                // Confirm only through the authoritative NativeStore API; never bypass profile or health checks.
                for(write in writes) {
                    s.confirmSet(date,itemIndex,write.index,write.amount,write.load,write.done,
                        loadEquipment=write.equipment,nextAvailableKg=write.next)
                }
                onDone()
            }
        }
    }
}

/** Numeric value with its unit in one editable pill; no repeated field label. */
@Composable
private fun CompactRecordAmount(value:String,onChange:(String)->Unit,unit:String,
                                description:String,modifier:Modifier=Modifier) {
    val c=LocalHunter.current
    val shape=RoundedCornerShape(9.dp)
    val interaction=remember{MutableInteractionSource()}
    val focused by interaction.collectIsFocusedAsState()
    BasicTextField(value=value,onValueChange=onChange,
        modifier=modifier.heightIn(min=48.dp).clip(shape).background(c.input)
            .monarchOutline(shape,focused=focused)
            .semantics { contentDescription=description },
        textStyle=TextStyle(fontFamily=FitnessSans,fontWeight=FontWeight.Bold,
            fontSize=16.sp,lineHeight=22.sp,color=c.text,textAlign=TextAlign.End),
        singleLine=true,
        keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),
        cursorBrush=SolidColor(c.accent),interactionSource=interaction,
        decorationBox={inner->
            Row(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(horizontal=8.dp,vertical=5.dp),
                verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                Box(Modifier.weight(1f)){inner()}
                HText(unit,size=15,bold=true)
            }
        })
}

/** Compatibility for any old direct series entry; normal recording never opens this overlay. */
@Composable
fun SeriesEditor(ui:NativeUi,data:JSONObject) {
    val s=ui.store
    val date=data.s("date",today())
    val log=s.logs.optJSONObject(date)?:return
    val index=data.i("itemIndex")
    val si=data.i("setIndex")
    val item=log.a("items").optJSONObject(index)?:return
    val e=s.catalog.byId[item.s("id")]?:return
    if(log.b("complete")||log.b("pain")||item.b("archived")) {
        HNotice("La serie es de solo lectura.")
        return
    }
    Heading(e.name,size=22)
    InlineExerciseRecordEditor(ui,date,index,item,e,si,onRequestConsumed={},onDone={ui.back()},
        onlySet=si,showReferenceByDefault=true)
}
