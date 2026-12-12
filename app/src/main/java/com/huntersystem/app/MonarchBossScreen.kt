package com.huntersystem.app

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.huntersystem.app.planning.Category
import com.huntersystem.app.planning.CategoryMapper
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.time.Duration
import java.time.LocalDate

private val bossGold=Color(0xFFFFD99B)
private val bossBlue=Color(0xFFA4DCFF)

@Composable
private fun monarchClock():Long {
    val now by produceState(System.currentTimeMillis()) {
        while(true){
            delay(30_000)
            value=System.currentTimeMillis()
        }
    }
    return now
}

@Composable
fun MonarchSpecialMissionsPanel(ui:NativeUi) {
    val store=ui.store
    val revision=store.revision.intValue
    val run=remember(revision) { MonarchBossChallenges(store).current() }
    val now=monarchClock()
    val activeBoss=run?.takeIf{it.status(now)==BossStatus.ACTIVE}?.offer?.boss
    val openMission:()->Unit={ui.open("monarch-boss")}
    val c=LocalHunter.current
    if(activeBoss!=null){
        MonarchBossBanner(activeBoss,"Desafío activo",compact=true,openMission=openMission)
    } else {
        HPanel(onClick=openMission,padding=15,decor=false) {
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(12.dp)){
                FitnessIcon("trophy",Modifier.size(26.dp))
                Column(Modifier.weight(1f)){
                    HText("Desafío Monarca",bold=true,size=18)
                    HText("Opcional",size=14,color=c.muted)
                }
                FitnessIcon("next",Modifier.size(19.dp),c.muted)
            }
        }
    }
    LegacyMonarchMissionPanel(ui)
}

@Composable
internal fun MonarchBossScreen(ui:NativeUi,windowState:JSONObject) {
    val store=ui.store
    val revision=store.revision.intValue
    val repository=remember(store,revision) { MonarchBossChallenges(store) }
    val run=repository.current()
    val now=monarchClock()
    val status=run?.status(now)
    var next by remember(run?.startedAt) { mutableStateOf(windowState.b("previewNext")) }
    var confirmAbandon by remember(run?.startedAt) { mutableStateOf(false) }
    val showRun=run!=null&&!next
    val date=LocalDate.now()
    var selectedBoss by remember(run?.startedAt) {
        mutableStateOf(MonarchBoss.entries.firstOrNull { it.name==windowState.s("selectedBoss") } ?: MonarchBoss.IGRIS)
    }
    val preview=remember(repository,date,showRun,selectedBoss) { if(showRun)null else repository.offer(date,selectedBoss) }
    val offer=if(showRun) run?.offer else preview
    val boss=offer?.boss ?: selectedBoss

    MonarchBossBanner(boss,if(showRun) when(status){
        BossStatus.ACTIVE->"Desafío activo"
        BossStatus.COMPLETED->"Desafío completado"
        BossStatus.ABANDONED->"Desafío abandonado"
        else->"Tiempo finalizado"
    } else if(preview==null) "Sin propuesta compatible" else "Desafío disponible",compact=showRun)

    if(showRun){
        val byUnit=run.offer.goals.groupBy { it.unit to it.accumulatedCardio }
        HPanel(decor=false,padding=12){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                Eyebrow("PROGRESO ACUMULADO")
                if(status==BossStatus.ACTIVE) HText("Día ${run.day(now)} de 5",size=14,bold=true)
            }
            for(goals in byUnit.values) {
                val done=goals.sumOf { it.count }
                val total=goals.sumOf { it.target }
                val first=goals.first()
                HText(if(first.accumulatedCardio)
                    "${first.format(done)} / ${first.format(total)} de cardio"
                    else "$done / $total ${first.unitLabel}",size=24,bold=true)
                HProgress(done.toFloat()/total)
            }
            if(status==BossStatus.ACTIVE) HText(remainingTime(run.deadline-now),size=14)
        }
    }else{
        HSelect("Elige un jefe",selectedBoss.name,MonarchBoss.entries.map {
            it.name to "${it.title} · ${it.difficulty} · ${it.rangeLabel} por objetivo"
        }) {
            windowState.put("selectedBoss",it)
            selectedBoss=MonarchBoss.valueOf(it)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            listOf("5 días" to "Desde que aceptas","5" to "Ejercicios según tu perfil",boss.rangeLabel to "Reps o segundos").forEach { (title,description) ->
                HPanel(Modifier.weight(1f),decor=false,padding=7){
                    HText(title,size=17,bold=true)
                    HText(description,size=12,color=LocalHunter.current.muted)
                }
            }
        }
    }

    if(offer==null){
        HNotice("No hay cinco ejercicios individuales distintos con demostración compatibles con tu perfil.")
    }else{
        Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
            Heading("Objetivos del desafío",size=26)
            HText(if(showRun&&status==BossStatus.ACTIVE) "Toca un ejercicio para ver su demostración y registrar tu avance."
                else "Las metas son acumuladas durante los cinco días.",size=14,color=LocalHunter.current.muted)
            HunterWindowCards(offer.goals.size,minimumWidth=680){index->
                val goal=offer.goals[index]
                val exercise=store.catalog.byId[goal.id]
                val legacyCompound=exercise?.isSingleMonarchMovement()==false
                HPanel(onClick={ui.open("monarch-boss-exercise",obj("id" to goal.id,"target" to goal.target,"unit" to goal.unit.name,
                    "accumulatedCardio" to goal.accumulatedCardio,"start" to (run?.startedAt?.takeIf { showRun }?:0L)))},decor=false,padding=9){
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                        horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        MonarchExerciseBadge(remember(exercise) { monarchExerciseIcon(exercise) })
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
                            HText(exercise?.name?:goal.id,bold=true,size=16)
                            if(legacyCompound) HText("Ficha combinada del desafío anterior",
                                size=12,color=LocalHunter.current.muted)
                            else exercise?.let { e ->
                                val category=store.catalog.classification(e.id)?.category ?: CategoryMapper.normalize(e.type)
                                HText(trainingCategoryLabels[category]?:e.group,
                                    size=12,color=LocalHunter.current.muted)
                            }
                            if(showRun)HProgress(goal.count.toFloat()/goal.target)
                        }
                        HText(if(showRun) "${goal.format(goal.count)} / ${goal.format(goal.target)}" else goal.format(goal.target),
                            size=14,bold=true)
                        HText(if(showRun&&status==BossStatus.ACTIVE&&!legacyCompound) "+" else "›",
                            size=19,color=LocalHunter.current.accent)
                    }
                }
            }
        }
    }

    if(showRun){
        if(status==BossStatus.ACTIVE){
            if(confirmAbandon){
                HNotice("Tu avance quedará guardado.")
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    HButton("Confirmar abandono",Modifier.weight(1f)){
                        ui.attempt {
                            repository.abandon(run.startedAt)
                            MonarchCardioTimer.cancelChallenge(store,run.startedAt)
                            confirmAbandon=false
                        }
                    }
                    HButton("Seguir en el desafío",Modifier.weight(1f)){confirmAbandon=false}
                }
            }else HButton("Abandonar desafío",Modifier.fillMaxWidth()){confirmAbandon=true}
        }else if(status==BossStatus.COMPLETED&&!ProgressSurvey.saved(store,ProgressSurvey.bossKey(run.startedAt))){
            HButton("FINALIZAR DESAFÍO · ENCUESTA",Modifier.fillMaxWidth(),primary=true){
                ui.open("progress-survey",obj("scope" to "boss","start" to run.startedAt))
            }
        }else HButton("Ver nuevo desafío",Modifier.fillMaxWidth(),primary=true){
            windowState.put("previewNext",true)
            next=true
        }
    }else{
        HText("Metas acumuladas durante cinco días. El desafío es opcional e independiente de tus misiones y rutinas.",size=14,
            color=LocalHunter.current.muted)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
            HButton("Aceptar desafío",Modifier.weight(1.5f),primary=true,enabled=preview!=null){
                preview?.let {
                    ui.attempt {
                        repository.start(it,date)
                        windowState.remove("previewNext")
                        windowState.remove("selectedBoss")
                        next=false
                    }
                }
            }
            HButton("Ahora no",Modifier.weight(1f)){ui.back()}
        }
    }
}

@Composable
private fun MonarchBossBanner(
    boss:MonarchBoss,status:String,compact:Boolean,openMission:(()->Unit)?=null
) {
    val frame=RoundedCornerShape(15.dp)
    val dashboard=openMission!=null
    val sizing=if(dashboard) Modifier.heightIn(min=145.dp) else Modifier.height(if(compact)145.dp else 205.dp)
    val touch=if(openMission==null) Modifier else Modifier.clickable(role=Role.Button,onClick=openMission)
    Box(Modifier.fillMaxWidth().then(sizing).clip(frame).monarchOutline(frame).then(touch)){
        key(boss) {
            AssetImage(boss.artwork,Modifier.matchParentSize(),ContentScale.Crop,
                description="Ilustración de ${boss.title}",alignment=Alignment.TopCenter)
        }
        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
            0f to Color(0xDC081324),.35f to Color(0xA8081324),.68f to Color.Transparent)))
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            .56f to Color.Transparent,1f to if(dashboard)Color(0xC2081324) else Color(0x69091221))))
        Column(Modifier.align(Alignment.BottomStart).padding(15.dp)){
            HText(if(dashboard)"DESAFÍO ACTIVO" else "JEFE MONARCA",size=13,bold=true,color=bossBlue)
            val titleSize=if(boss==MonarchBoss.TUSK) 30 else if(compact) 36 else 48
            HText(boss.title,size=titleSize,bold=true,color=bossGold)
            HText(boss.encounter,size=17,color=Color(0xFFF3F6FD))
            if(dashboard){
                HText("Toca cualquier parte de la tarjeta para abrir la misión",
                    Modifier.padding(top=4.dp),size=13,color=Color(0xFFDFEBFF))
            } else HText(status,size=14,bold=true,color=bossBlue)
        }
    }
}

@Composable
internal fun MonarchBossExercise(ui:NativeUi,data:JSONObject) {
    val store=ui.store
    val exercise=store.catalog.byId[data.s("id")]
    if(exercise==null){HNotice("La ficha de este ejercicio no está disponible.");return}
    val revision=store.revision.intValue
    val repository=remember(store,revision) { MonarchBossChallenges(store) }
    val start=data.optLong("start")
    val now=monarchClock()
    val run=repository.current()?.takeIf { start>0&&it.startedAt==start }
    val goal=run?.offer?.goals?.firstOrNull { it.id==exercise.id }
    val remaining=(goal?.target?:0)-(goal?.count?:0)
    val compatible=remember(repository,exercise.id,start) { start==0L||repository.compatible(exercise.id) }
    val canRecord=run?.status(now)==BossStatus.ACTIVE&&remaining>0&&compatible
    var amount by remember(start,exercise.id,goal?.count) { mutableStateOf("") }
    var play by remember(exercise.id) { mutableStateOf(true) }
    var mirror by remember(exercise.id) { mutableStateOf(false) }
    var extraSeconds by remember(start,exercise.id,goal?.count) { mutableStateOf("") }
    val target=goal ?: BossExerciseGoal(exercise.id,data.i("target"),unit=
        if(data.s("unit")=="SECONDS") com.huntersystem.app.planning.VolumeUnit.SECONDS
        else com.huntersystem.app.planning.VolumeUnit.REPETITIONS,accumulatedCardio=data.b("accumulatedCardio"))
    val timedCardio=target.accumulatedCardio
    val timerCompatible=(store.catalog.classification(exercise.id)?.category==Category.CARDIO ||
        exercise.type=="cardio") && target.shortUnit=="s"
    val activeTimer=MonarchCardioTimer.active
    val ownTimer=activeTimer?.takeIf{it.run==start&&it.exercise==exercise.id}
    val remainingClock by produceState(remaining,ownTimer,remaining) {
        if(ownTimer!=null){
            do {
                value=ownTimer.remaining(SystemClock.elapsedRealtime())
                if(value<=0||ownTimer.paused)break
                delay(200)
            }while(true)
        }
    }
    val secondsPart=extraSeconds.toIntOrNull()?:0
    val validSeconds=!timedCardio||secondsPart in 0..59
    val units=if(timedCardio)(amount.toIntOrNull()?:0)*60+secondsPart else amount.toIntOrNull()?:0
    val unitLabel=target.unitLabel
    val todayInRun=run?.day(now)?:1
    val maxAmount=target.maxRecord(todayInRun)

    Eyebrow("MISIÓN MONARCA · ${run?.offer?.boss?.title ?: "VISTA PREVIA"}")
    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        MonarchExerciseBadge(remember(exercise) { monarchExerciseIcon(exercise) })
        Heading(exercise.name,Modifier.weight(1f),size=34)
    }
    if(!exercise.isSingleMonarchMovement()){
        HNotice(if(run?.status(now)==BossStatus.ACTIVE)
            "El avance de esta ficha se conserva. Puedes abandonar este desafío y elegir otro con ejercicios individuales."
            else "Esta ficha combinada pertenece a un desafío anterior. El avance registrado se conserva.")
        if(goal!=null)HText("${goal.count} / ${goal.target} ${goal.unitLabel}",size=17,bold=true)
        return
    }
    var demoPlayable by remember(exercise.id) { mutableStateOf(false) }
    HunterWindowSections(minimumWidth=610, firstFraction=.54f, first = {
    if(LocalHunterLandscape.current) BoxWithConstraints(Modifier.fillMaxWidth()){
        MonarchExerciseStage(exercise,store.catalog,mirror,height=(maxWidth.value*.70f).toInt().coerceIn(175,435),
            play=play,onPlaybackAvailable={demoPlayable=it})
    }else MonarchExerciseStage(exercise,store.catalog,mirror,height=265,play=play,onPlaybackAvailable={demoPlayable=it})
    Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){
        if(demoPlayable) HButton(if(play) "Pausar demostración" else "Reanudar demostración"){play=!play}
        HButton(if(mirror) "Espejo ✓" else "Espejo"){mirror=!mirror}
    }
    }, second = {
    if(timerCompatible&&(canRecord||ownTimer!=null)){
        HPanel(decor=false,padding=14){
            Heading("Temporizador de cardio",size=24)
            HText(cardioClockText(if(ownTimer==null)remaining else remainingClock),size=36,bold=true)
            HText(if(ownTimer?.paused==true)"En pausa · tiempo restante" else "Tiempo restante",
                size=14,color=LocalHunter.current.muted)
            if(ownTimer!=null) {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    HButton(if(ownTimer.paused)"Reanudar" else "Pausar",Modifier.weight(1f)){
                        ui.attempt{
                            if(ownTimer.paused)MonarchCardioTimer.resume(store,ownTimer.token)
                            else MonarchCardioTimer.pause(store,ownTimer.token)
                        }
                    }
                    HButton("Guardar progreso",Modifier.weight(1.35f),primary=true){
                        MonarchCardioTimer.finish(store,ownTimer.token)
                    }
                }
            } else {
                HButton(if((goal?.count?:0)>0)"Reanudar" else "Iniciar",
                    Modifier.fillMaxWidth(),primary=true,enabled=activeTimer==null){
                    ui.attempt{MonarchCardioTimer.start(store,start,exercise.id,exercise.name)}
                }
                if(activeTimer!=null)HNotice("Ya hay otro bloque de cardio en marcha.")
            }
        }
    }
    HPanel(decor=false,padding=13){
        Heading(if(timedCardio)"Registrar cardio de hoy" else "Registrar $unitLabel",size=25)
        HText(if(timedCardio) {
            if(goal==null) "Meta en cinco días: ${target.format(target.target)}"
            else "${goal.format(goal.count)} / ${goal.format(goal.target)} acumulados"
        } else if(goal==null) "Meta del desafío: ${target.target} $unitLabel"
            else "${goal.count} / ${goal.target} $unitLabel acumulad${if(target.shortUnit=="s") "os" else "as"}",size=17,bold=true)
        if(timedCardio&&goal!=null){
            HText("Hoy registraste: ${goal.format(goal.cardioByDay[todayInRun]?:0)}",size=14)
        }
        if(exercise.sides)HText("Registra el total realizado entre ambos lados.",size=13)
        when {
            ownTimer!=null -> HText("Guarda el bloque del temporizador antes de registrar tiempo manualmente.",size=14)
            canRecord && goal!=null -> {
                if(timedCardio){
                    HText("Suma el tiempo de hoy. No hay una cuota diaria.",size=14)
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                        HInput(amount,{amount=it.filter(Char::isDigit).take(3)},"Minutos",Modifier.weight(1f),number=true)
                        HInput(extraSeconds,{extraSeconds=it.filter(Char::isDigit).take(2)},"Segundos",Modifier.weight(1f),number=true)
                    }
                } else {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    HButton("−",enabled=units>0){amount=(units-1).toString()}
                    HInput(amount,{amount=it.filter(Char::isDigit).take(3)},"Cantidad en $unitLabel",
                        Modifier.weight(1f),number=true)
                    HButton("+",enabled=units<remaining){amount=(units+1).toString()}
                }
                }
                when {
                    !validSeconds -> HNotice("Escribe de 0 a 59 en segundos.")
                    timedCardio&&units>maxAmount -> HNotice("Revisa el tiempo total registrado hoy.")
                    timedCardio&&units>remaining -> HNotice("Guardaremos ${goal.format(units)}. Solo ${goal.format(remaining)} cuentan para completar la meta.")
                    units<=remaining -> HText("Total al guardar: ${goal.format(goal.count+units)} / ${goal.format(goal.target)}",size=14)
                    else -> HNotice("Quedan ${goal.format(remaining)} para esta meta.")
                }
                HButton(if(timedCardio)"Guardar tiempo" else "Guardar $unitLabel",Modifier.fillMaxWidth(),
                    primary=true,enabled=validSeconds&&units in 1..maxAmount){
                    ui.attempt {
                        repository.record(start,exercise.id,units,goal.count)
                        val updated=repository.current()
                        if(updated!=null&&updated.startedAt==start&&updated.status(System.currentTimeMillis())==BossStatus.COMPLETED&&
                            !ProgressSurvey.saved(store,ProgressSurvey.bossKey(start))){
                            ui.back()
                            ui.open("progress-survey",obj("scope" to "boss","start" to start))
                        }
                    }
                }
            }
            start==0L -> HText("El registro se habilita al aceptar el desafío.",size=14)
            goal!=null&&remaining==0 -> HText("Objetivo completado.",size=14)
            run?.status(now)!=BossStatus.ACTIVE -> HText("El desafío ya no está activo.",size=14)
            else -> HNotice("Revisa el equipo y las restricciones de tu perfil para registrar este ejercicio.")
        }
    }
    })

}

private fun remainingTime(millis:Long):String {
    val time=Duration.ofMillis(millis.coerceAtLeast(0))
    val days=time.toDays()
    val hours=time.toHours()%24
    return when {
        days>0->"Tiempo restante: $days d y $hours h"
        hours>0->"Tiempo restante: $hours h y ${time.toMinutes()%60} min"
        else->"Tiempo restante: ${time.toMinutes()} min"
    }
}
