package com.huntersystem.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun FitnessIcon(key:String,modifier:Modifier,tint:Color=LocalHunter.current.accent) {
    val approved=when(key){
        "home"->HunterApprovedGlyph.PANEL
        "plan"->HunterApprovedGlyph.MISSIONS
        "routines"->HunterApprovedGlyph.ROUTINES
        "book"->HunterApprovedGlyph.EXERCISES
        "progress"->HunterApprovedGlyph.PROGRESS
        "back"->HunterApprovedGlyph.BACK
        else->null
    }
    if(approved!=null){HunterApprovedIcon(approved,modifier,tint);return}
    val path=remember(key) {
        val svg=when(key){
            "home"->"M3 3h7v7H3z M14 3h7v7h-7z M3 14h7v7H3z M14 14h7v7h-7z"
            "plan"->"M5 3h14a2 2 0 0 1 2 2v14a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V5a2 2 0 0 1 2 -2z M7 12l3 3 7-7"
            "routines"->"M4 5h16a1 1 0 0 1 1 1v14a1 1 0 0 1 -1 1H4a1 1 0 0 1 -1 -1V6a1 1 0 0 1 1-1z M7 3v5m10-5v5M3 10h18"
            "book"->"M2 9v6m3-9v12m3-9v6m0-3h8m0-3v6m3-9v12m3-9v6"
            "trophy"->"M7 3h10v6a5 5 0 0 1 -10 0zM7 5H3v2a4 4 0 0 0 4 4m10-6h4v2a4 4 0 0 1 -4 4M12 14v5m-4 2h8"
            "back"->"M15 5l-7 7 7 7"
            "close"->"M6 6l12 12M18 6L6 18"
            "progress"->"M3 3v18h18M7 16v-4m5 4V8m5 8V5"
            "activity"->"M2 12h5l3-7 4 14 3-7h5"
            "warning"->"M12 3l10 17H2z M12 9v4m0 3v.2"
            else->"M9 5l7 7-7 7"
        }
        PathParser().parsePathString(svg).toPath()
    }
    Canvas(modifier){
        scale(size.width/24f,size.height/24f,pivot=Offset.Zero){
            drawPath(path,tint,style=Stroke(1.7f,cap=StrokeCap.Round,join=StrokeJoin.Round))
        }
    }
}

internal fun fitnessWindowLabel(type:String):String=when(type){
    "exercise"->"Ejercicio"
    "mission"->"Misión del día"
    "mission-calendar"->"Tu progreso"
    "progress-stats"->"Estadísticas"
    "progress-survey"->"Encuesta de progresión"
    "record"->"Registro de sesión"
    "series"->"Registro de series"
    "routine"->"Detalle de rutina"
    "assign"->"Asignar rutina"
    "custom"->"Personalizar misión"
    "routine-editor"->"Editar rutina"
    "academy"->"Academia"
    "guide"->"Guía de entrenamiento"
    "body"->"Biblioteca corporal"
    "sources"->"Fuentes"
    "creator","creator-refresh"->"Recursos del creador"
    "coach"->"Acompañante"
    "reminders"->"Recordatorios"
    "goal-edit","delete-goal"->"Objetivos"
    "confirm-import"->"Copia de seguridad"
    "pain"->"Seguridad de la sesión"
    "history"->"Historial"
    "review"->"Revisión de progreso"
    else->"Hunter System"
}

@Composable
internal fun FitnessWindowToolbar(title:String,onBack:()->Unit,onClose:(()->Unit)?=null){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    Column {
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp),
            verticalAlignment=Alignment.CenterVertically) {
            FitnessWindowAction("back","Volver",onBack)
            HText(title,Modifier.weight(1f),size=16,bold=true,maxLines=2,
                textAlign=androidx.compose.ui.text.style.TextAlign.Center)
            if(onClose!=null) FitnessWindowAction("close","Cerrar",onClose)
            else Spacer(Modifier.width(48.dp))
        }
        Spacer(Modifier.height(8.dp))
        HunterWindowHeaderDivider()
    }
}

@Composable
private fun FitnessWindowAction(key:String,label:String,click:()->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    Box(Modifier.size(48.dp).clip(shape).background(c.panel).monarchOutline(shape)
        .clickable(role=Role.Button,onClick=click)
        .semantics{contentDescription=label},contentAlignment=Alignment.Center){
        FitnessIcon(key,Modifier.size(20.dp),c.muted)
    }
}

@Composable
internal fun HunterWindowHeaderDivider(){
    Box(Modifier.fillMaxWidth().height(1.dp).background(LocalHunter.current.line.copy(alpha=.64f)))
}

@Composable
internal fun HunterCenteredWindowBanner(title:String,size:Int=23){
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)){
        HText(title,Modifier.fillMaxWidth(),size=size,bold=true,maxLines=3,
            textAlign=androidx.compose.ui.text.style.TextAlign.Center)
        HunterWindowHeaderDivider()
    }
}
