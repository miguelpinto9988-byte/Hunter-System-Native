package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.huntersystem.app.planning.ConfirmedLoadPolicy
import org.json.JSONObject

/**
 * Explicit manual recording, independent of mission checkboxes. Number buttons
 * confirm only the chosen planned series, never another one. A weighted
 * exercise asks for actual load rather than silently applying a recommendation.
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
    var requestedSet by rememberSaveable(date){mutableStateOf<Int?>(null)}
    Eyebrow("REGISTRO DETALLADO · $date")
    HPanel(padding=12,decor=false) {
        Heading("$recorded de $total series registradas",size=22)
        HText("Marca solo lo que realizaste.",size=15,color=c.muted)
    }
    Heading("Ejercicios de la misión",size=22)
    HText("Toca el número de la serie para marcarla. Ajusta si hiciste una cantidad distinta.",size=14,color=c.muted)
    HPanel(padding=8,decor=false) {
        visible.forEachIndexed { row,(i,item) ->
            if(row>0)Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
            val e=s.catalog.byId.getValue(item.s("id"))
            val canEdit=!closed&&!item.b("archived")
            val expanded=editing==i&&canEdit
            Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
                CompactRecordRow(ui,e,item,canEdit,expanded,i,
                    onEdit={
                        requestedSet=null
                        editing=if(expanded)null else i
                    },
                    onSeries={si->
                        // A completed series opens the editor (deliberate correction/undo).
                        // Weighted exercise confirmation must use an explicit actual load.
                        val done=item.a("actual").optJSONObject(si)?.b("done")==true
                        if(done||guidedExerciseNeedsLoad(e)||expanded) {
                            editing=i
                            requestedSet=si
                        } else {
                            ui.attempt {
                                s.confirmSet(date,i,si,s.planner.seriesTarget(item,si).toDouble(),0.0)
                            }
                        }
                    }
                )
                if(item.b("archived"))HText(item.s("archiveReason","Ejercicio archivado"),size=13,color=c.muted)
                if(expanded)key(i) {
                    InlineExerciseRecordEditor(ui,date,i,item,e,requestedSet,
                        onRequestConsumed={requestedSet=null},
                        onDone={editing=null;requestedSet=null})
                }
            }
        }
    }
    if(!closed){
        val ready=s.canFinish(date)
        if(!ready)HNotice("Antes de finalizar, confirma los ejercicios y tareas realizados o marca como omitido lo que no hiciste.")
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
        // The horizontal layout retains readable labels and 48dp targets; narrow screens
        // use the same controls on a second line instead of squeezing exercise names.
        val horizontal=maxWidth>=310.dp&&sets<=3
        val nameArea:@Composable (Modifier)->Unit={m->
            Column(m) {
                MissionCompactExerciseName(e,Modifier.fillMaxWidth()) { ui.open("exercise",obj("id" to e.id)) }
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(3.dp)) {
                    HText(compactMissionDose(item,e),Modifier.weight(1f),size=14,bold=true)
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
        val series:@Composable ()->Unit={
            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                for(si in 0 until sets) {
                    val done=item.a("actual").optJSONObject(si)?.b("done")==true
                    val shape=RoundedCornerShape(9.dp)
                    Box(Modifier.size(48.dp).clip(shape)
                        .background(if(done)c.accent else c.input)
                        .monarchOutline(shape,active=done,enabled=editable)
                        .clickable(enabled=editable,role=Role.Button,onClick={onSeries(si)})
                        .semantics {
                            contentDescription="Serie ${si+1} de ${e.name}"
                            stateDescription=if(done)"Registrada; tocar para ajustar" else "Pendiente"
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
        if(horizontal)Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp),verticalAlignment=Alignment.CenterVertically) {
            nameArea(Modifier.weight(1f))
            series()
        }else Column {
            nameArea(Modifier.fillMaxWidth())
            Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.CenterEnd){series()}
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
        if(saved&&e.recordsExternalLoad)formatExerciseLoad(a.n("kg")) else "",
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
    if(guidedExerciseNeedsLoad(e) && (!draft.saved||draft.loadEdited||original.n("kg")>0))
        require(load>0){"Indica la carga realmente utilizada en la serie ${index+1}"}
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
    onlySet:Int?=null,showReferenceByDefault:Boolean=false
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
                        HInput(d.amount,{v->change(index){it.copy(amount=v,modified=true)}},
                            if(timed)"Segundos" else "Reps",Modifier.weight(1.15f).testTag("recordAmount-$itemIndex-$index"),number=true)
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(7.dp))
                            .clickable(role=Role.Button) { change(index){it.copy(selected=false,modified=true)} }
                            .semantics{contentDescription=if(d.saved)"Desmarcar serie ${index+1}" else "Dejar pendiente serie ${index+1}"},
                            contentAlignment=Alignment.Center) {
                            HText("×",size=18,bold=true,color=c.muted)
                        }
                    } else HButton(if(d.saved)"Sin marcar" else "Pendiente",Modifier.weight(1.15f)){select(index)}
                }
                if(d.selected) {
                    if(e.recordsExternalLoad) {
                        HInput(d.kg,{v->change(index){it.copy(kg=v,modified=true,loadEdited=true)}},
                            when(loadUnit) {
                                LoadContextUnit.DUMBBELL->"Carga real · kg por mancuerna"
                                LoadContextUnit.GYM->"Carga real · kg del equipo"
                                null->"Carga real · kg"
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
        HButton("Listo",Modifier.fillMaxWidth(),primary=true) {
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
