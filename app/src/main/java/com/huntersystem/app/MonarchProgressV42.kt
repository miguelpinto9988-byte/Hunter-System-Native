package com.huntersystem.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Fase 09: panel estadístico derivado exclusivamente de registros reales.
 * No crea estadísticas persistidas, XP extra ni logros artificiales.
 */
data class MonarchSeriesBucket(
    val title:String,val sets:Int,val sessions:Int,val trainingGroup:String?=null
)
data class MonarchAnalyticsSnapshot(
    val periodDays:Int, val completed:Int, val trainingDays:Int, val plannedCompleted:Int,
    val loggedSets:Int,val loggedExercises:Int,val quickCompletions:Int,
    val strength:Int,val cardio:Int,val mobility:Int,
    val planned:Int,val buckets:List<MonarchSeriesBucket>
)

object MonarchAnalytics {
    fun calculate(s:NativeStore, period:Int, end:LocalDate=LocalDate.parse(today())):MonarchAnalyticsSnapshot {
        val days=period.coerceIn(7,90)
        val start=end.minusDays(days.toLong()-1)
        val recorded=s.logs.entries().mapNotNull{(key,value)->
            val date=runCatching{LocalDate.parse(key)}.getOrNull()
            val log=value as? JSONObject
            if(date==null||log==null||date.isBefore(start)||date.isAfter(end))null
            else date to log
        }.sortedBy{it.first}
        val complete=recorded.filter{it.second.b("complete")}
        // Leer cada serie una sola vez. Las confirmaciones rápidas siguen sin sumar series.
        data class DayTotals(val sets:Int,val exercises:Int,val groupItems:List<JSONObject>)
        val totals=recorded.associate { (date,log)->
            var sets=0
            var exercises=0
            val groupItems=mutableListOf<JSONObject>()
            for(item in log.a("items").objects()){
                val confirmed=item.a("actual").objects().count { it.b("done") }
                if(confirmed==0)continue
                sets+=confirmed
                exercises++
                if(days==7&&!item.b("cardioExtra"))groupItems.add(item)
            }
            date to DayTotals(sets,exercises,groupItems)
        }
        val confirmed=complete.count { totals.getValue(it.first).sets==0 }
        val setTotal=totals.values.sumOf { it.sets }
        val exercises=totals.values.sumOf { it.exercises }
        val dates=(0 until days).map{start.plusDays(it.toLong())}
        val byDay=recorded.associateBy{it.first}
        val chart=if(days==7)dates.map{date->
            val log=byDay[date]?.second
            val dayName=date.dayOfWeek.getDisplayName(TextStyle.SHORT,Locale("es","PE"))
                .replaceFirstChar{it.uppercase()}
            val dayTotals=totals[date]
            val sets=dayTotals?.sets?:0
            val group=log?.takeIf{sets>0}?.let{ historical ->
                // Prefer the recorded focus; for old logs, use only exercises with confirmed sets.
                historical.s("trainingGroup").takeIf{it in GroupEvolution.families}
                    ?: GroupEvolution.dominant(dayTotals?.groupItems.orEmpty(),s.catalog)
                    ?: when(historical.s("kind")){
                        "cardio"->"cardio"
                        "recovery","mobility"->"mobility"
                        else->null
                    }
            }
            MonarchSeriesBucket(dayName,sets,if(log?.b("complete")==true)1 else 0,group)
        }else (0..6).map{bin->
            val slice=dates.filterIndexed{i,_->i*7/days==bin}
            MonarchSeriesBucket("B${bin+1}",
                slice.sumOf{date->totals[date]?.sets?:0},
                slice.count{byDay[it]?.second?.b("complete")==true})
        }
        // Un día del plan solo cuenta si existe un ciclo histórico guardado con ese día.
        val plannedDates=s.allDays().mapNotNull{d->
            val date=runCatching{LocalDate.parse(d.s("date"))}.getOrNull()
            if(date!=null&&!date.isBefore(start)&&!date.isAfter(end)&&d.s("kind")!="rest")
                date else null
        }.toSet()
        val planned=plannedDates.size
        val plannedCompleted=complete.count{it.first in plannedDates}
        fun kindCount(vararg types:String)=complete.count{it.second.s("kind") in types}
        return MonarchAnalyticsSnapshot(
            periodDays=days,
            completed=complete.size,plannedCompleted=plannedCompleted,
            trainingDays=totals.values.count { it.sets>0 },
            loggedSets=setTotal,loggedExercises=exercises,quickCompletions=confirmed,
            strength=kindCount("strength","mixed"),cardio=kindCount("cardio"),
            mobility=kindCount("recovery","mobility"),planned=planned,buckets=chart
        )
    }
}

@Composable
private fun MonarchSummaryTile(title:String,value:String,subtitle:String,modifier:Modifier=Modifier){
    val c=LocalHunter.current
    HPanel(modifier,padding=14,decor=false){
        FitnessIcon(when {
            "SESI" in title.uppercase()->"routines"
            "SERIE" in title.uppercase()->"book"
            "RACHA" in title.uppercase()->"activity"
            else->"book"
        },Modifier.size(25.dp))
        Eyebrow(title.uppercase())
        Heading(value,size=31)
        HText(subtitle,size=12,color=c.muted)
    }
}

@Composable
private fun MonarchProgressTrend(data:MonarchAnalyticsSnapshot,showSets:Boolean){
    val c=LocalHunter.current
    val motion=LocalMonarchMotion.current
    val values=data.buckets.map{if(showSets)it.sets else it.sessions}
    val maxValue=max(1,values.maxOrNull()?:1)
    val total=values.sum()
    HPanel(padding=16){
        FitnessIcon("progress",Modifier.size(26.dp))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
            verticalAlignment=Alignment.CenterVertically){
            Heading(if(showSets)"Series registradas" else "Sesiones completadas",size=22)
            HText(total.toString(),size=23,bold=true,color=c.accent)
        }
        if(data.loggedSets==0&&data.completed==0){
            HText("Todavía no hay datos en este período. El gráfico se llenará con tus registros.",
                size=14,color=c.muted)
        }
        Row(Modifier.fillMaxWidth().height(138.dp),
            verticalAlignment=Alignment.Bottom,
            horizontalArrangement=Arrangement.spacedBy(7.dp)){
            for((i,bucket)in data.buckets.withIndex()){
                val value=values[i]
                val target=(value.toFloat()/maxValue).coerceIn(0f,1f)
                val animated by animateFloatAsState(target,motion.spec(480),label="progress-trend-$i")
                Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,
                    verticalArrangement=Arrangement.Bottom){
                    HText(value.toString(),size=11,color=if(value>0)c.accent else c.muted)
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().height(94.dp),contentAlignment=Alignment.BottomCenter){
                        Box(Modifier.fillMaxWidth(.72f)
                            .height((4f+animated*86f).dp)
                            .clip(RoundedCornerShape(topStart=7.dp,topEnd=7.dp))
                            .background(if(value>0)c.accent else c.input)
                            .semantics { contentDescription="${bucket.title}: $value ${if(showSets)"series" else "sesiones"}" })
                    }
                    Spacer(Modifier.height(6.dp))
                    HText(bucket.title,size=11,color=c.muted,maxLines=1)
                }
            }
        }
        HText(if(data.periodDays==7)"Cada barra representa un día."
            else "Cada barra agrupa un tramo consecutivo del período (B1–B7).",
            size=12,color=c.muted)
    }
}

@Composable
private fun MonarchKindDistribution(data:MonarchAnalyticsSnapshot){
    val c=LocalHunter.current
    val motion=LocalMonarchMotion.current
    val groups=listOf(
        Triple("Fuerza y mixto",data.strength,c.accent),
        Triple("Cardio",data.cardio,c.secondary),
        Triple("Movilidad y recuperación",data.mobility,c.muted)
    )
    val total=groups.sumOf{it.second}
    HPanel(padding=18){
        FitnessIcon("activity",Modifier.size(26.dp))
        Heading("Sesiones por modalidad",size=22)
        if(total==0)HText("No hay sesiones completadas clasificadas en este período.",
            size=14,color=c.muted)
        for((label,n,color)in groups){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                HText(label,size=14,color=c.text)
                HText(n.toString(),size=14,bold=true,color=color)
            }
            Box(Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(c.input)){
                val fraction=if(total==0)0f else n.toFloat()/total
                val animated by animateFloatAsState(fraction,motion.spec(340),label="modality-$label")
                Box(Modifier.fillMaxWidth(animated.coerceIn(0f,1f)).fillMaxHeight()
                    .clip(CircleShape).background(color))
            }
        }
    }
}

data class MonarchMilestone(val name:String,val detail:String,val achieved:Boolean)

private fun monarchMilestones(stats:JSONObject, s:NativeStore):List<MonarchMilestone>{
    val completed=stats.i("days")
    val streak=stats.i("streak")
    val strength=s.logs.entries().count{(date,value)->
        date<=today()&&(value as? JSONObject)?.let{
            it.b("complete")&&it.s("kind") in setOf("strength","mixed")
        }==true
    }
    return listOf(
        MonarchMilestone("PRIMER DESPERTAR","Completa una sesión",completed>=1),
        MonarchMilestone("TRES DÍAS","Racha de 3 días",streak>=3),
        MonarchMilestone("DIEZ MISIONES","Completa 10 sesiones",completed>=10),
        MonarchMilestone("CIEN SERIES","Registra 100 series",stats.i("series")>=100),
        MonarchMilestone("FUERZA CONSTANTE","Completa 5 sesiones de fuerza",strength>=5),
        MonarchMilestone("CIEN EJERCICIOS","Registra 100 ejercicios",stats.i("exerciseCount")>=100)
    )
}

@Composable
private fun MonarchAchievementGrid(ui:NativeUi,stats:JSONObject){
    val c=LocalHunter.current
    val list=monarchMilestones(stats,ui.store)
    Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
            verticalAlignment=Alignment.CenterVertically){
            Heading("Hitos de evolución",size=25)
            HText("${list.count{it.achieved}} / ${list.size}",size=16,
                color=c.accent,bold=true)
        }
        for(row in list.chunked(2))Row(Modifier.fillMaxWidth(),
            horizontalArrangement=Arrangement.spacedBy(10.dp)){
            for(badge in row) HPanel(Modifier.weight(1f),padding=12,decor=false){
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp))
                    .background(if(badge.achieved)c.accent.copy(alpha=.18f) else c.input)
                    .monarchOutline(
                        RoundedCornerShape(12.dp),active=badge.achieved),contentAlignment=Alignment.Center){
                    HText(if(badge.achieved)"✦" else "◇",size=23,
                        color=if(badge.achieved)c.accent else c.muted)
                }
                HText(badge.name,size=13,bold=true)
                HText(badge.detail,size=12,color=c.muted)
                HText(if(badge.achieved)"CONSEGUIDO" else "POR ALCANZAR",size=10,
                    color=if(badge.achieved)c.accent else c.muted)
            }
        }
        HText("Los hitos son reconocimientos visuales calculados con tus registros. No conceden XP adicional.",
            size=13,color=c.muted)
    }
}


/** One dashboard card: historical bars and the existing weekly destinations. */
@Composable
fun MonarchHomeProgressStrip(ui:NativeUi){
    val s=ui.store
    val revision=s.revision.intValue
    val today=LocalDate.parse(today())
    val start=today.minusDays(6)
    val data=remember(revision,today){
        hunterPanelTrace("Hunter.Panel.WeeklyGraph"){MonarchAnalytics.calculate(s,7,today)}
    }
    val c=LocalHunter.current
    val locale=Locale("es","PE")
    val month=DateTimeFormatter.ofPattern("MMMM",locale)
    val range=if(start.month==today.month) "${start.dayOfMonth}–${today.dayOfMonth} de ${today.format(month)}"
        else "${start.dayOfMonth} de ${start.format(month)} – ${today.dayOfMonth} de ${today.format(month)}"
    val maxSets=max(1,data.buckets.maxOf{it.sets})
    HPanel(padding=15){
        Column(Modifier.fillMaxWidth().clickable(role=Role.Button){ui.go("stats")},
            verticalArrangement=Arrangement.spacedBy(2.dp)){
            Eyebrow("EVOLUCIÓN EN 7 DÍAS")
            Heading("Tus últimos avances",size=22)
        }
        HText("$range · Últimos 7 días",size=13,color=c.muted)
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp),
            verticalAlignment=Alignment.CenterVertically){
            for((i,b)in data.buckets.withIndex()){
                val groupColor=b.trainingGroup?.let{routineGroupColors[it]}
                val barColor=if(b.sets==0)c.input else groupColor?:c.muted
                val detail=if(b.sets==0)"Sin series registradas"
                    else "${b.sets} series"+(b.trainingGroup?.let{", ${GroupEvolution.label(it)}"}?:"")
                Column(Modifier.weight(1f),horizontalAlignment=Alignment.CenterHorizontally,
                    verticalArrangement=Arrangement.spacedBy(5.dp)){
                    Box(Modifier.fillMaxWidth().height(46.dp),contentAlignment=Alignment.BottomCenter){
                        Box(Modifier.fillMaxWidth(.7f)
                            .height((4f+b.sets.toFloat()/maxSets*36f).dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(barColor)
                            .semantics{contentDescription="${b.title}: $detail"})
                    }
                    HText(b.title,size=11,color=if(i==data.buckets.lastIndex)c.accent else c.muted,
                        bold=i==data.buckets.lastIndex,maxLines=1)
                }
            }
        }
        val extraGroups=listOf("cardio","mobility").filter{group->data.buckets.any{it.trainingGroup==group}}
        fun groupName(group:String)=when(group){
            "upper"->"Superior"
            "lower"->"Inferior"
            "core"->"Central"
            else->GroupEvolution.label(group)
        }
        for(groups in (listOf(listOf("upper","lower","core"))+listOf(extraGroups).filter{it.isNotEmpty()})){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
                groups.forEach{group->
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                        Box(Modifier.size(8.dp).clip(CircleShape).background(routineGroupColors.getValue(group)))
                        HText(groupName(group),size=12,color=c.muted)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.muted.copy(alpha=.22f)))
        HText("${data.completed} ${if(data.completed==1)"sesión completada" else "sesiones completadas"}",
            size=15,bold=true)
        HText("${data.loggedSets} ${if(data.loggedSets==1)"serie registrada" else "series registradas"}",
            size=13,color=c.muted)
        if(data.completed==0&&data.loggedSets==0)
            HText("Aún no hay sesiones registradas en los últimos siete días.",size=13,color=c.muted)
        HButton("Calendario y revisión semanal",Modifier.fillMaxWidth(),primary=true){ui.go("plan")}
        HButton("Revisar progreso de la semana",Modifier.fillMaxWidth()){ui.open("review")}
    }
}

@Composable
fun MonarchProgressScreen(ui:NativeUi){
    val s=ui.store
    s.revision.intValue
    var days by remember { mutableStateOf(7) }
    var graph by remember { mutableStateOf("sets") }
    val data=remember(days,s.revision.intValue){MonarchAnalytics.calculate(s,days)}
    val all=s.stats()
    val c=LocalHunter.current
    SceneColumn(ui){
        Eyebrow("CENTRO DE EVOLUCIÓN · MONARCA")
        FitnessIcon("progress",Modifier.size(30.dp))
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
            verticalAlignment=Alignment.CenterVertically){
            Column {
                Heading("Tu evolución",size=34)
                HText("Datos reales de tus sesiones",size=14,color=c.muted)
            }
            HText("RANGO ${RankXp.rank(all.i("xp"))}",size=15,color=c.accent,bold=true)
        }
        HPanel(padding=16){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically){
                Column(Modifier.weight(1f)){
                    Eyebrow("EXPERIENCIA ACUMULADA")
                    Heading("NIVEL ${all.i("level",1)}",size=31)
                    HText("${all.i("xp")} XP · Rango ${RankXp.rank(all.i("xp"))}",size=16,color=c.accent)
                }
                Box(Modifier.size(58.dp).clip(CircleShape)
                    .background(c.accent.copy(alpha=.13f))
                    .monarchOutline(CircleShape,active=true),
                    contentAlignment=Alignment.Center){
                    HText(RankXp.rank(all.i("xp")),size=28,color=c.accent,bold=true)
                }
            }
            val xp = all.i("xp")
            val current = RankXp.currentThreshold(xp)
            val next = RankXp.nextThreshold(xp)
            HProgress(if(next==0)1f else (xp-current).toFloat()/(next-current))
            HText(if(next==0)"Rango máximo" else "$xp / $next XP para rango ${RankXp.rank(next)}",
                size=13,color=c.muted)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            for((num,label)in listOf(7 to "7 DÍAS",30 to "30 DÍAS",90 to "90 DÍAS")){
                HChip(label,days==num,Modifier.weight(1f)){days=num}
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
            MonarchSummaryTile("Sesiones",data.completed.toString(),"Completadas",
                Modifier.weight(1f))
            MonarchSummaryTile("Series",data.loggedSets.toString(),"Registradas",
                Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
            MonarchSummaryTile("Ejercicios",data.loggedExercises.toString(),
                "Con series realizadas",Modifier.weight(1f))
            MonarchSummaryTile("Racha actual",all.i("streak").toString(),
                "Días consecutivos",Modifier.weight(1f))
        }
        HPanel(padding=15,decor=false){
            Eyebrow("PLANIFICACIÓN DEL PERÍODO")
            if(data.planned>0){
                val count=data.plannedCompleted
                val fraction=count.toFloat()/data.planned
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){
                    Heading("${(fraction*100).roundToInt()} %",size=27)
                    HText("$count / ${data.planned} días",size=16,color=c.accent,bold=true)
                }
                HProgress(fraction)
                HText("Días programados completados / días programados guardados en el ciclo. "+
                    "No incluye días futuros.",size=12,color=c.muted)
            }else HText("Sin días de entrenamiento planificados guardados para este período.",
                size=14,color=c.muted)
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(9.dp)){
            HChip("SERIES",graph=="sets",Modifier.weight(1f)){graph="sets"}
            HChip("SESIONES",graph=="sessions",Modifier.weight(1f)){graph="sessions"}
        }
        HunterWindowSections(minimumWidth=700,firstFraction=.55f,
            first={MonarchProgressTrend(data,graph=="sets")},
            second={MonarchKindDistribution(data)})
        if(data.quickCompletions>0){
            HNotice("${data.quickCompletions} sesiones se confirmaron sin registrar series "+
                "en este período. Cuentan como completadas, pero no inventamos repeticiones ni series.")
        }
        MonarchCategoryReview(ui)
        MonarchAchievementGrid(ui,all)
        HPanel(padding=16){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
                verticalAlignment=Alignment.CenterVertically){
                Heading("Diario de misiones",size=23)
                HText("${all.i("xp")} XP",size=16,color=c.accent,bold=true)
            }
            val records=s.logs.entries().mapNotNull{(key,value)->
                val date=runCatching{LocalDate.parse(key)}.getOrNull()
                val l=value as? JSONObject
                if(date==null||date.isAfter(LocalDate.parse(today()))||l==null)null
                else key to l
            }.sortedByDescending{it.first}
            if(records.isEmpty())HText("Tu historia comienza con tu primera misión registrada.",
                size=14,color=c.muted)
            for((date,log)in records.take(60)){
                Row(Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(role=Role.Button){ui.open("history",obj("date" to date))}
                    .padding(vertical=7.dp),
                    verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.SpaceBetween){
                    Column(Modifier.weight(1f)){
                        HText(date,size=13,color=c.muted)
                        HText(kindLabel(log.s("kind")),size=17,bold=true)
                    }
                    HText(if(log.b("complete"))"✓ COMPLETADA" else
                        if(log.b("pain"))"DETENIDA" else "EN CURSO",
                        size=12,color=if(log.b("complete"))c.accent else c.muted,bold=true)
                }
            }
        }
        HText("El tiempo registrado suma ejercicios medidos en segundos, no la duración de "+
            "una sesión. Los datos no enviados a los registros no se estiman.",
            size=13,color=c.muted)
    }
}
