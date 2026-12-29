package com.huntersystem.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import org.json.JSONObject
import com.huntersystem.app.planning.ProgressSummary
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
private fun MonarchProgressTrend(data:MonarchAnalyticsSnapshot,showSets:Boolean,onGraphChange:(Boolean)->Unit){
    val c=LocalHunter.current
    val motion=LocalMonarchMotion.current
    val values=data.buckets.map{if(showSets)it.sets else it.sessions}
    val maxValue=max(1,values.maxOrNull()?:1)
    HPanel(padding=9,decor=false){
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
            HChip("SERIES",showSets,Modifier.weight(1f)){onGraphChange(true)}
            HChip("SESIONES",!showSets,Modifier.weight(1f)){onGraphChange(false)}
        }
        Row(Modifier.fillMaxWidth().heightIn(min=76.dp),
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
                    Box(Modifier.fillMaxWidth().height(40.dp),contentAlignment=Alignment.BottomCenter){
                        Box(Modifier.fillMaxWidth(.72f)
                            .height((4f+animated*34f).dp)
                            .clip(RoundedCornerShape(topStart=7.dp,topEnd=7.dp))
                            .background(if(value>0)c.accent else c.input)
                            .semantics { contentDescription="${bucket.title}: $value ${if(showSets)"series" else "sesiones"}" })
                    }
                    Spacer(Modifier.height(6.dp))
                    HText(bucket.title,size=11,color=c.muted,maxLines=1)
                }
            }
        }
        if(values.all{it==0}) HText("Aún sin registros",Modifier.fillMaxWidth(),size=12,color=c.muted,textAlign=TextAlign.Center)
        if(data.periodDays!=7) HText("B1–B7: tramos consecutivos del período.",size=12,color=c.muted)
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
    Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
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
            HText("Conseguidos",size=15,bold=true)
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


/** The Panel and Missions use the same approved native progress card. */
@Composable
fun MonarchHomeProgressStrip(ui:NativeUi){
    MonarchWeeklyProgressCard(ui,Modifier.testTag("panel-week-progress"))
}

/** Only day interaction changes in Missions, never the card's visual layout. */
@Composable
internal fun MonarchWeeklyProgressCard(
    ui:NativeUi, modifier:Modifier=Modifier, selected:String?=null, onSelect:((String)->Unit)?=null
){
    HPanel(modifier,padding=15,decor=false){
        Heading("Tu progreso",size=23)
        MonarchWeeklyProgressContent(ui,selected,onSelect)
        HButton("Ver progreso",Modifier.fillMaxWidth().then(
            if(onSelect!=null) Modifier.semantics{contentDescription="Ver progreso y calendario"}
            else Modifier
        ),primary=true){ui.go("stats")}
    }
}

internal data class WeeklyStrengthBucket(val title:String,val byGroup:Map<String,Int>,val exercises:Int,val completed:Boolean) {
    val sets:Int get()=byGroup.values.sum()
}
internal data class WeeklyStrengthProgress(val buckets:List<WeeklyStrengthBucket>) {
    val loggedSets:Int get()=buckets.sumOf{it.sets}
    val loggedExercises:Int get()=buckets.sumOf{it.exercises}
    val completed:Int get()=buckets.count{it.completed && it.sets>0}
}
/** Presentation-only projection: other families stay intact in all stored logs and historical analytics. */
internal fun weeklyStrengthProgress(s:NativeStore,monday:LocalDate):WeeklyStrengthProgress {
    val strengthGroups=setOf("upper","lower","core")
    return WeeklyStrengthProgress(List(7){offset->
        val date=monday.plusDays(offset.toLong())
        val log=s.logs.optJSONObject(date.toString())
        val setsByGroup=mutableMapOf<String,Int>()
        var exercises=0
        log?.a("items")?.objects()?.forEach{item->
            val group=GroupEvolution.exerciseGroup(s.catalog.byId[item.s("id")])
            if(group==null||group !in strengthGroups) return@forEach
            val confirmed=item.a("actual").objects().count{it.b("done")}
            if(confirmed==0)return@forEach
            setsByGroup[group]=setsByGroup.getOrDefault(group,0)+confirmed
            exercises++
        }
        val label=date.dayOfWeek.getDisplayName(TextStyle.SHORT,Locale("es","PE"))
            .replaceFirstChar{it.uppercase()}
        WeeklyStrengthBucket(label,setsByGroup.toMap(),exercises,log?.b("complete")==true)
    })
}

/** One actual calendar week; the same bars are the selectable days in Missions. */
@Composable
internal fun MonarchWeeklyProgressContent(
    ui:NativeUi,selected:String?=null,onSelect:((String)->Unit)?=null
){
    val s=ui.store
    val revision=s.revision.intValue
    val today=LocalDate.parse(today())
    val start=today.minusDays((today.dayOfWeek.value-1).toLong())
    val end=start.plusDays(6)
    val data=remember(s,revision,start){
        hunterPanelTrace("Hunter.Panel.WeeklyGraph"){weeklyStrengthProgress(s,start)}
    }
    val selectable=onSelect!=null
    val planned=remember(s,revision,start,selectable){
        if(selectable)s.missionCalendarDays(start,7) else emptyList()
    }
    val c=LocalHunter.current
    val locale=Locale("es","PE")
    val month=DateTimeFormatter.ofPattern("MMMM",locale)
    val range=if(start.month==end.month) "${start.dayOfMonth}–${end.dayOfMonth} de ${end.format(month)}"
        else "${start.dayOfMonth} de ${start.format(month)} – ${end.dayOfMonth} de ${end.format(month)}"
    val maxSets=max(1,data.buckets.maxOf{it.sets})
    HText("Esta semana · $range",size=13,color=c.muted)
    HText("${data.loggedExercises} ejercicios · ${data.loggedSets} series · ${data.completed} sesiones",size=14,bold=true)
    HunterWindowHeaderDivider()
    val strengthGroups=listOf("upper","lower","core")
    Row(Modifier.fillMaxWidth().hunterTutorialAnchor(if(selectable)"plan-week" else "home-progress").testTag("weekly-series-chart"),horizontalArrangement=Arrangement.spacedBy(3.dp),
        verticalAlignment=Alignment.CenterVertically){
        for((i,b)in data.buckets.withIndex()){
            val date=start.plusDays(i.toLong())
            val key=date.toString()
            val isSelected=if(selectable)selected==key else date==today
            val detail=if(b.sets==0)"Sin series registradas"
                else "${b.sets} series · "+strengthGroups.filter{(b.byGroup[it]?:0)>0}
                    .joinToString(" · "){"${GroupEvolution.label(it)}: ${b.byGroup.getValue(it)}"}
            // Keep the Panel's day visuals exactly: one bar and two labels.
            // Missions adds a hit target and semantics, not a second selection tile.
            val dayModifier=if(onSelect!=null) Modifier
                .clickable(
                    interactionSource=remember{MutableInteractionSource()},
                    indication=null,
                    role=Role.Button
                ){onSelect(key)}
                .testTag("mission-week-date:$key")
                .semantics{
                    this.selected=isSelected
                    contentDescription=s.missionWeekDayDescription(planned[i])
                }
            else Modifier.testTag("panel-week-date:$key")
            Column(Modifier.weight(1f).then(dayModifier).padding(horizontal=1.dp,vertical=4.dp),
                horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
                Box(Modifier.fillMaxWidth().height(46.dp),contentAlignment=Alignment.BottomCenter){
                    Column(Modifier.fillMaxWidth(.7f)
                        .height((4f+b.sets.toFloat()/maxSets*36f).dp)
                        .clip(RoundedCornerShape(5.dp))
                        .semantics{contentDescription="${b.title}: $detail"}){
                        if(b.sets==0)Box(Modifier.fillMaxSize().background(c.input))
                        else strengthGroups.forEach{group->
                            val count=b.byGroup[group]?:0
                            if(count>0)Box(Modifier.fillMaxWidth().weight(count.toFloat())
                                .background(routineGroupColors.getValue(group)))
                        }
                    }
                }
                HText(b.title,size=11,color=if(isSelected)c.accent else c.muted,
                    bold=isSelected,maxLines=1)
                HText(date.dayOfMonth.toString(),size=12,color=if(isSelected)c.accent else c.text,
                    bold=isSelected,maxLines=1)
            }
        }
    }
    // Solo tres familias de fuerza; los demás registros se conservan en las estadísticas completas.
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
        listOf("upper" to "Superior","lower" to "Inferior","core" to "Central").forEach{(group,label)->
            Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(5.dp)){
                Box(Modifier.size(8.dp).clip(CircleShape).background(routineGroupColors.getValue(group)))
                HText(label,size=12,color=c.muted)
            }
        }
    }
}

/**
 * Shared read-only progress hub; the exact previous statistics calculations are
 * still used by the details window. Never changes training or completion data.
 */
@Composable
fun MonarchProgressScreen(ui:NativeUi){
    SceneColumn(ui,spacing=10){
        Column(verticalArrangement=Arrangement.spacedBy(3.dp)){
            Eyebrow("CENTRO DE EVOLUCIÓN · MONARCA")
            Heading("Tu progreso",size=30)
        }
        MonarchProgressHubContent(ui)
    }
}

/** Also used when restoring an older calendar navigation checkpoint. */
@Composable
internal fun MonarchProgressHubContent(ui:NativeUi){
    val s=ui.store
    val revision=s.revision.intValue
    val all=remember(s,revision){s.stats()}
    val c=LocalHunter.current
    val todayLocal=LocalDate.parse(today())
    val monday=todayLocal.minusDays((todayLocal.dayOfWeek.value-1).toLong())
    val weekly=remember(s,revision,monday,todayLocal){
        ProgressSummary.calculate(MonarchProgressRepository(s).plannedParticipation().filter{
            !it.date.isBefore(monday) && !it.date.isAfter(todayLocal)
        })
    }
    HunterWindowSections(minimumWidth=720,firstFraction=.42f,
        first={
            HPanel(padding=11,decor=false){
                val xp=all.i("xp").coerceAtLeast(0)
                val rank=RankXp.rank(xp)
                val current=RankXp.currentThreshold(xp)
                val next=RankXp.nextThreshold(xp)
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                    horizontalArrangement=Arrangement.spacedBy(12.dp)){
                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(4.dp)){
                        Heading("Nivel ${all.i("level",1)} · Rango $rank",size=22)
                        HText(if(next==0)"$xp XP · Rango máximo"
                            else "$xp / $next XP para rango ${RankXp.rank(next)}",size=13,color=c.muted)
                        HProgress(if(next==0)1f else (xp-current).toFloat()/(next-current))
                    }
                    Box(Modifier.size(48.dp).clip(CircleShape)
                        .background(c.accent.copy(alpha=.13f)).monarchOutline(CircleShape,active=true),
                        contentAlignment=Alignment.Center){
                        HText(rank,size=24,color=c.accent,bold=true)
                    }
                }
            }
            HPanel(padding=11,decor=false){
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    FitnessIcon("routines",Modifier.size(21.dp),tint=c.accent)
                    HText("Esta semana",size=14,color=c.accent,bold=true)
                    HText("·",size=13,color=c.muted)
                    HText(weekly.label,Modifier.weight(1f),size=13,color=c.accent,bold=true)
                }
                weekly.percent?.let{HProgress(it/100f)}
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    for((label,value) in listOf("Completadas" to weekly.completed,
                        "Omitidas" to weekly.skipped,"Pendientes" to weekly.pending)){
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(10.dp))
                            .background(c.input).monarchOutline(RoundedCornerShape(10.dp)).padding(horizontal=7.dp,vertical=5.dp),
                            verticalArrangement=Arrangement.spacedBy(3.dp)){
                            Heading(value.toString(),size=21)
                            HText(label,size=12,color=c.muted)
                        }
                    }
                }
            }
        },
        second={MonarchMissionsCalendar(ui)})
    BoxWithConstraints(Modifier.fillMaxWidth()){
        if(maxWidth>=350.dp){
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
                ProgressHubAction("Estadísticas",R.drawable.hunter_icon_chart,Modifier.weight(1f)){ui.open("progress-stats")}
                ProgressHubAction("Ajustar próximas misiones",R.drawable.hunter_icon_sliders,Modifier.weight(1f),primary=true){ui.open("review")}
            }
        }else{
            Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                ProgressHubAction("Estadísticas",R.drawable.hunter_icon_chart,Modifier.fillMaxWidth()){ui.open("progress-stats")}
                ProgressHubAction("Ajustar próximas misiones",R.drawable.hunter_icon_sliders,Modifier.fillMaxWidth(),primary=true){ui.open("review")}
            }
        }
    }
}

@Composable
private fun ProgressHubAction(title:String,icon:Int,modifier:Modifier=Modifier,primary:Boolean=false,onClick:()->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    val tint=if(primary)c.onAccent else c.accent
    Row(modifier.heightIn(min=56.dp).clip(shape).background(if(primary)c.accent else c.input)
        .monarchOutline(shape,active=primary).clickable(role=Role.Button,onClick=onClick)
        .padding(horizontal=8.dp,vertical=7.dp),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(6.dp)){
        Icon(painterResource(icon),contentDescription=null,modifier=Modifier.size(22.dp),tint=tint)
        HText(title,Modifier.weight(1f),size=14,bold=true,color=if(primary)c.onAccent else c.text,textAlign=TextAlign.Center)
    }
}

@Composable
private fun CompactAnalyticsMetric(title:String,value:String,glyph:String,modifier:Modifier=Modifier){
    val c=LocalHunter.current
    Column(modifier.padding(horizontal=7.dp,vertical=2.dp),verticalArrangement=Arrangement.spacedBy(2.dp)){
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
            FitnessIcon(glyph,Modifier.size(19.dp),tint=c.accent)
            HText(title.uppercase(),size=12,color=c.muted)
        }
        Heading(value,size=23)
    }
}

@Composable
private fun ProgressDetailSection(title:String,glyph:String,content:@Composable ()->Unit){
    val c=LocalHunter.current
    var expanded by rememberSaveable(title){mutableStateOf(false)}
    HPanel(padding=0,decor=false){
        Row(Modifier.fillMaxWidth().defaultMinSize(minHeight=48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(role=Role.Button){expanded=!expanded}
            .semantics{stateDescription=if(expanded)"Expandido" else "Contraído"}
            .padding(horizontal=10.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(10.dp)){
            FitnessIcon(glyph,Modifier.size(22.dp),tint=c.accent)
            HText(title,Modifier.weight(1f),size=15,bold=true)
            HunterDisclosureIndicator(expanded,c.accent)
        }
        if(expanded){
            Box(Modifier.fillMaxWidth().height(1.dp).background(c.muted.copy(alpha=.22f)))
            Column(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=7.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){content()}
        }
    }
}

@Composable
private fun MonarchHistoryDetails(ui:NativeUi,all:JSONObject,categoryWindow:Int,onWindowChange:(Int)->Unit){
    val s=ui.store
    val c=LocalHunter.current
    HText("Acumulado · ${all.i("days")} sesiones · ${all.i("series")} series · ${all.i("exerciseCount")} ejercicios",
        size=14,bold=true)
    MonarchCategoryHistory(ui,categoryWindow,onWindowChange)
    Heading("Diario de misiones",size=20)
    val records=s.logs.entries().mapNotNull{(key,value)->
        val date=runCatching{LocalDate.parse(key)}.getOrNull()
        val log=value as? JSONObject
        if(date==null||date.isAfter(LocalDate.parse(today()))||log==null)null else key to log
    }.sortedByDescending{it.first}
    if(records.isEmpty())HText("Tu historia comienza con tu primera misión registrada.",
        size=13,color=c.muted)
    for((date,log)in records.take(60)){
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
            .clickable(role=Role.Button){ui.open("history",obj("date" to date))}
            .padding(vertical=7.dp),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.SpaceBetween){
            Column(Modifier.weight(1f)){
                HText(date,size=13,color=c.muted)
                HText(kindLabel(log.s("kind")),size=16,bold=true)
            }
            HText(if(log.b("complete"))"✓ COMPLETADA" else
                if(log.b("pain"))"DETENIDA" else "EN CURSO",
                size=12,color=if(log.b("complete"))c.accent else c.muted,bold=true)
        }
    }
    ProgressDetailSection("Hitos de evolución","trophy"){MonarchAchievementGrid(ui,all)}
    HText("El tiempo registrado suma ejercicios medidos en segundos, no la duración de una sesión. "+
        "Los datos no enviados a los registros no se estiman.",size=12,color=c.muted)
}

/** Existing native statistics, condensed into one detail window and lazy disclosures. */
@Composable
internal fun MonarchProgressStatistics(ui:NativeUi){
    val s=ui.store
    val revision=s.revision.intValue
    var days by rememberSaveable {mutableStateOf(7)}
    var graph by rememberSaveable {mutableStateOf("sets")}
    var categoryWindow by rememberSaveable {mutableStateOf(7)}
    val end=LocalDate.parse(today())
    val data=remember(s,days,revision,end){MonarchAnalytics.calculate(s,days,end)}
    val all=remember(s,revision){s.stats()}
    val c=LocalHunter.current
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
        for(num in listOf(7,30,90)) HChip("$num DÍAS",days==num,Modifier.weight(1f)){days=num}
    }
    HunterWindowSections(minimumWidth=720,firstFraction=.48f,
        first={
            HPanel(padding=7,decor=false){
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    CompactAnalyticsMetric("Sesiones",data.completed.toString(),"routines",Modifier.weight(1f))
                    Box(Modifier.fillMaxHeight().width(1.dp).background(c.muted.copy(alpha=.22f)))
                    CompactAnalyticsMetric("Series",data.loggedSets.toString(),"book",Modifier.weight(1f))
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(c.muted.copy(alpha=.22f)))
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min),horizontalArrangement=Arrangement.spacedBy(3.dp)){
                    CompactAnalyticsMetric("Ejercicios",data.loggedExercises.toString(),"book",Modifier.weight(1f))
                    Box(Modifier.fillMaxHeight().width(1.dp).background(c.muted.copy(alpha=.22f)))
                    CompactAnalyticsMetric("Racha","${all.i("streak")} días","activity",Modifier.weight(1f))
                }
            }
            HPanel(padding=9,decor=false){
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(7.dp)){
                    FitnessIcon("progress",Modifier.size(22.dp),tint=c.accent)
                    Eyebrow("PLANIFICACIÓN")
                }
                if(data.planned>0){
                    val fraction=data.plannedCompleted.toFloat()/data.planned
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,
                        verticalAlignment=Alignment.CenterVertically){
                        Heading("${(fraction*100).roundToInt()} %",size=23)
                        HText("${data.plannedCompleted} / ${data.planned} días",size=15,color=c.accent,bold=true)
                    }
                    HProgress(fraction)
                    HText("Días programados completados. No incluye fechas futuras.",
                        size=12,color=c.muted)
                }else HText("Sin días programados guardados en este período.",size=13,color=c.muted)
            }
        },
        second={
            MonarchProgressTrend(data,graph=="sets"){graph=if(it)"sets" else "sessions"}
        })
    if(data.quickCompletions>0){
        HNotice("${data.quickCompletions} sesiones se confirmaron sin registrar series. "+
            "Cuentan como completadas sin inventar repeticiones ni series.")
    }
    ProgressDetailSection("Sesiones por modalidad","activity"){MonarchKindDistribution(data)}
    ProgressDetailSection("Resultados por categoría","progress"){
        MonarchCategoryReview(ui,categoryWindow){categoryWindow=it}
    }
    ProgressDetailSection("Historial por fecha","routines"){
        MonarchHistoryDetails(ui,all,categoryWindow){categoryWindow=it}
    }
    HButton("Volver a progreso",Modifier.fillMaxWidth(),primary=true){ui.back()}
}
