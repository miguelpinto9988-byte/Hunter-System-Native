package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp

// Some old assets also supplied equipment labels. Keep the labels with the
// replacement rather than storing the obsolete movement solely for presentation.
internal fun retiredExerciseEquipmentLabels(id: String): List<String> = when (id) {
    "new46-trxpike" -> listOf("Correa", "Colchoneta")
    "new46-doublerack" -> listOf("Kettlebell")
    "new46-trxcurl" -> listOf("Correa")
    "new46-trxtuck" -> listOf("Correa", "Colchoneta")
    "new46-landminetwist" -> listOf("Barra landmine")
    "new46-chairthoracic" -> listOf("Silla")
    "new46-ringlat" -> listOf("Anclaje", "Anillas")
    "altcurl" -> listOf("Mancuernas")
    "altseatedcurl", "altseatedpress" -> listOf("Mancuernas", "Banco")
    "new46-mbscoop" -> listOf("Balón medicinal")
    "new46-zercher" -> listOf("Barra con discos", "Rack")
    "gym-preacher-bb23-pause23", "gym-preacher-bb23-tempo23" -> listOf("Barra con discos", "Mesa de apoyo")
    "gym-preacherm30-ecc30", "gym-preacherm30-hold30" -> listOf("Curl predicador en máquina", "Silla", "Mesa de apoyo")
    else -> emptyList()
}

@Composable
fun MonarchExerciseStage(exercise:Exercise,catalog:Catalog,mirror:Boolean,height:Int=340,
                         play:Boolean=true, reset:Int=0, showExerciseName:Boolean=true,
                         onTogglePlayback:(()->Unit)?=null,thumbnail:Boolean=false,prefer3d:Boolean=true,
                         onPlaybackCompleted:((Boolean)->Unit)?=null,
                         onPlaybackAvailable:((Boolean)->Unit)?=null){
    val context=LocalContext.current
    val posters = remember(context, exercise.id) { MonarcaDemoPosters.find(context, exercise.id) }
    val reduced = LocalMonarchMotion.current.reduced
    val clips = remember(context, catalog, exercise.id) {
        ExerciseMotions.loadClips(context, exercise, catalog)
    }
    val candidate = remember(context, exercise.id, thumbnail, prefer3d, reduced, posters) {
        if (prefer3d && !thumbnail && !(reduced && posters != null)) MonarcaDemoAssets.find(context, exercise.id) else null
    }
    val failed = remember(exercise.id, candidate) { mutableStateOf(false) }
    val demo3d = candidate?.takeUnless { failed.value || clips != null }
    val parts = remember(clips) { clips?.map(ExerciseClip::motion) }
    val motion = remember(context, exercise.id, parts) {
        if (parts == null) ExerciseMotions.load(context, exercise) else null
    }
    val playlist = parts?.let {
        rememberExercisePhase(it, it.sumOf { part -> part.duration.toDouble() }.toFloat(), play, reset)
    }
    val boundary = parts?.let { it[0].duration / (it[0].duration + it[1].duration) }
    val current = remember(playlist, boundary) {
        derivedStateOf { if (playlist != null && boundary != null && playlist.floatValue >= boundary) 1 else 0 }
    }.value
    val sequenceFraming = remember(parts) { parts?.map(ExerciseFraming::from).orEmpty() }
    val c=LocalHunter.current
    val guided=onTogglePlayback!=null||thumbnail
    val frame=if(guided)GuidedSessionFrame else RoundedCornerShape(24.dp)
    val storyboard = posters?.takeIf { demo3d == null && clips == null }
    val canPlay=demo3d != null || (storyboard == null &&
        (parts?.any { !it.staticHold } ?: (motion?.staticHold==false)))
    SideEffect { onPlaybackAvailable?.invoke(canPlay && !reduced) }
    val hasPlaybackControl=onTogglePlayback!=null&&canPlay&&!LocalMonarchMotion.current.reduced
    val controlsWidth=if(hasPlaybackControl)56.dp else 0.dp
    Column(Modifier.fillMaxWidth().clip(frame)
        .background(Brush.verticalGradient(listOf(c.surface,c.panel)))
        .monarchOutline(frame)
        .padding(if(thumbnail)0.dp else if(guided)8.dp else 12.dp),
        verticalArrangement=Arrangement.spacedBy(if(guided)4.dp else 9.dp)){
        if(!guided)Eyebrow("DEMOSTRACIÓN")
        if(demo3d==null && storyboard==null && motion==null && parts==null){
            if(!thumbnail) {
                val message = if (CoreExerciseClips.hasInconsistentInstructions(exercise))
                    "Demostración en revisión. La ficha combina indicaciones de movimientos distintos."
                else "Este ejercicio aún no tiene demostración."
                HText(message,size=15,color=c.muted)
            }
        }else{
            Box(Modifier.fillMaxWidth().height(height.dp)
                .clip(if(guided)GuidedSessionFrame else RoundedCornerShape(17.dp)).background(c.input),
                contentAlignment=Alignment.Center){
                if (demo3d != null) {
                    MonarcaDemo3d(demo3d, play && !LocalMonarchMotion.current.reduced, mirror, reset,
                        Modifier.fillMaxSize(), onCompletion = onPlaybackCompleted) { failed.value = true }
                } else if (storyboard != null) {
                    MonarcaDemoStoryboard(storyboard, exercise.name, mirror, thumbnail, Modifier.fillMaxSize())
                } else if (parts != null && playlist != null && boundary != null) {
                    ExerciseActor(parts[current], Modifier.fillMaxSize(), false, mirror, reset, sequenceFraming,
                        themedStage=guided,controlsWidth=controlsWidth) {
                        val phase = playlist.floatValue
                        if (current == 0) (phase / boundary).coerceIn(0f, .9999f)
                        else ((phase - boundary) / (1f - boundary)).coerceIn(0f, .9999f)
                    }
                } else if(motion!=null) ExerciseActor(motion,Modifier.fillMaxSize(),play,mirror,reset,
                    themedStage=guided,controlsWidth=controlsWidth)
                if(hasPlaybackControl)
                    GuidedSessionButton(if(play)"Pausar demostración" else "Reanudar demostración",
                        if(play)GuidedSessionGlyph.PAUSE else GuidedSessionGlyph.PLAY,
                        Modifier.align(Alignment.TopEnd).padding(5.dp),
                        iconOnly=true,onClick=onTogglePlayback)
            }
            if (!thumbnail && parts != null && playlist != null && boundary != null) {
                val label = clips?.getOrNull(current)?.label.orEmpty()
                HText("${current + 1} de ${parts.size} · $label",
                    size=12,color=c.muted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    HButton("Gesto 1", Modifier.weight(1f)) { playlist.floatValue = 0f }
                    HButton("Gesto 2", Modifier.weight(1f)) { playlist.floatValue = boundary }
                }
            }
            if (storyboard != null && !thumbnail)
                HText("Dos posiciones de referencia. Consulta la guía para el recorrido completo.", size=12, color=c.muted)
            val reference = exercise.raw.s("motionReferenceLabel")
            if (!thumbnail && reference.isNotBlank()) HText(reference,size=12,color=c.muted)
            if(!thumbnail && (parts != null || motion?.source in listOf("historical","sport")))
                HText("Animación ilustrativa. Consulta la guía del ejercicio.",size=12,color=c.muted)
        }
        if(!guided)ExerciseTechniquePanel(exercise, parts?.getOrNull(current) ?: motion,
            clips?.getOrNull(current)?.sourceId ?: exercise.id)
        if(!guided) {
            val visible = parts?.getOrNull(current) ?: motion
            val labels = visible?.let(::equipmentLabels).orEmpty().ifEmpty {
                if (posters == null) emptyList() else retiredExerciseEquipmentLabels(exercise.id).ifEmpty {
                    exercise.equipmentKeys.filter { it != "gym" || exercise.equipmentKeys.size == 1 }
                        .map(catalog::equipmentLabel)
                }
            }
            if(labels.isNotEmpty()) HText("Equipo · ${labels.joinToString(" · ")}",size=13,color=c.muted)
        }
        if(showExerciseName)HText(exercise.name,size=14,color=c.text,maxLines=1)
    }
}
