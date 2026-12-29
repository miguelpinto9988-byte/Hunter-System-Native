package com.huntersystem.app

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * A local, read-only introduction. Each stage names a real route and anchor.
 * Only safe navigation is interactive in the spotlight; no exercise, form,
 * session, generation or training record is ever submitted by the walkthrough.
 */
internal data class HunterTutorialStep(
    val id:String,
    val route:String,
    val anchor:String,
    val title:String,
    val message:String,
    val library:String="",
    val tapLabel:String?=null,
    val allowUnderlying:Boolean=false
)

internal val hunterTutorialSteps=listOf(
    HunterTutorialStep("profile-entry","home","profile-entry","Tu perfil",
        "Si necesitas una configuración adicional o cambiar algo de tu perfil, toca tu foto de perfil para acceder a la edición y modificar las opciones que necesites.",
        tapLabel="Abrir el perfil señalado"),
    HunterTutorialStep("profile","profile","profile-config","Configura tu cazador",
        "Aquí ajustas tus datos, nivel, equipo, restricciones y apariencia. Durante el recorrido no guardaremos cambios."),
    HunterTutorialStep("boss","home","home-boss","Desafío Monarca",
        "Este reto es opcional: puedes elegir un jefe y revisar su desafío. Desde Avisos, arriba en el Panel, puedes configurar recordatorios si los necesitas."),
    HunterTutorialStep("today","home","home-mission","Entrenamiento de hoy",
        "Aquí está la sesión de tu calendario. Abre la misión para consultar ejercicios y registrar lo que realices."),
    HunterTutorialStep("progress","home","home-progress","Tu evolución y progreso",
        "Tu evolución muestra rango y XP por tus misiones. Tu progreso resume las series, ejercicios y sesiones de la semana."),
    HunterTutorialStep("missions-entry","home","nav-plan","Tus misiones",
        "Toca Misiones para consultar el calendario y gestionar el entrenamiento de cada día.",
        tapLabel="Abrir Misiones"),
    HunterTutorialStep("missions","plan","plan-week","Planifica y registra",
        "Elige un día, consulta la misión y registra tus series. El Sistema revisa los últimos 7, 14 y 21 días de cada grupo para adaptar el entrenamiento."),
    HunterTutorialStep("routines-entry","plan","nav-routines","Centro de rutinas",
        "Toca Rutinas para buscar o generar una sesión adicional, sin cambiar tu misión diaria.",
        tapLabel="Abrir Rutinas"),
    HunterTutorialStep("library-entry","routines","routine-offline","Biblioteca y gimnasio",
        "Biblioteca Hunter permite entrenar con o sin equipo. Modo Gimnasio utiliza las máquinas y pesas disponibles. Toca Biblioteca.",
        tapLabel="Abrir Biblioteca Hunter"),
    HunterTutorialStep("generator","routines","routine-generator","Configura tu rutina",
        "Elige categoría, nivel, tiempo, equipo y Ajustes extra. Configúralo a tu manera; el Sistema encuentra opciones compatibles.",
        library="offline"),
    HunterTutorialStep("exercises-entry","routines","nav-book","Catálogo de ejercicios",
        "Toca Ejercicios para explorar el catálogo y aprender a realizar los movimientos.",
        library="offline",tapLabel="Abrir Ejercicios"),
    HunterTutorialStep("exercises","book","exercise-search","Encuentra un ejercicio",
        "Busca por nombre o filtra por equipo, categoría y nivel. Abre una ficha para ver su demostración.")
)

/** A separate, contextual introduction inside the actual first profile form. */
private val profileTrainingTutorial=listOf(
    HunterTutorialStep("profile-level","profile","profile-difficulty","Nivel técnico",
        "Básico es para aprender movimientos iniciales; intermedio, si ya tienes experiencia; avanzado propone técnicas más complejas. No es tu rango de XP."),
    HunterTutorialStep("profile-objective","profile","profile-objective","Objetivo principal",
        "Bienestar: actividad general; fuerza: fuerza funcional; resistencia: aguante; movilidad: amplitud y control; hábito: constancia. Tu objetivo orienta las sesiones."),
    HunterTutorialStep("profile-custom-goal","profile","profile-custom-goal","Objetivo personalizado",
        "Escribe la meta que quieres alcanzar. El texto reconocido ayuda a orientar afinidades del plan, sin configurar filtros ni sustituir tus restricciones."),
    HunterTutorialStep("profile-modality","profile","profile-training-mode","Modalidad",
        "Misiones diarias reúne actividades en objetivos del día; Rutinas crea sesiones según el tiempo disponible. Puedes elegir cualquiera y cambiarlo después.",
        allowUnderlying=true),
    HunterTutorialStep("profile-mode-settings","profile","profile-mission-count","Configura la modalidad",
        "Elige cuántas misiones quieres. En Rutinas, el tiempo es lo disponible, descanso es la pausa entre series: por rondas alternas ejercicios y repites el ciclo; por ejercicios completas todas las series de uno antes del siguiente."),
    HunterTutorialStep("profile-equipment","profile","profile-equipment","Equipo disponible",
        "Marca solo el equipo que tienes. En Personalizar equipo eliges grupos de casa, gimnasio o cardio, sus elementos y los pesos que realmente tienes."),
    HunterTutorialStep("profile-health","profile","profile-restrictions","Indicaciones y restricciones",
        "Pausar filtros opcionales (impacto o carga externa) no elimina las restricciones de salud. En Mapa corporal 3D toca la zona afectada, indica su condición y confirma; el mapa orienta precauciones, no diagnostica.")
)
private val profileAppearanceTutorial=listOf(
    HunterTutorialStep("profile-companion","profile","profile-companion-picker","Elige tu acompañante",
        "Desliza y toca al acompañante que prefieras. Su imagen y nombre cambiarán aquí al instante.",
        allowUnderlying=true),
    HunterTutorialStep("profile-theme","profile","profile-appearance","Tu apariencia",
        "Elige tema, acento y la presentación de tu cazador. Son preferencias visuales; tu rutina no cambia.")
)
internal enum class HunterTutorialFlow(val key:String,val preferencesKey:String){
    MAIN("main","automatically_offered"),
    PROFILE_TRAINING("profile-training","profile_training_offered"),
    PROFILE_APPEARANCE("profile-appearance","profile_appearance_offered");
    val isProfile:Boolean get()=this!=MAIN
    val steps:List<HunterTutorialStep> get()=when(this){
        MAIN->hunterTutorialSteps
        PROFILE_TRAINING->profileTrainingTutorial
        PROFILE_APPEARANCE->profileAppearanceTutorial
    }
}

/**
 * Separate per-install preference: exported training data is unchanged, and a
 * different companion, theme, edited profile or app update cannot re-offer it.
 * NativeUi explicitly enables automatic onboarding in the production Activity.
 */
internal class HunterTutorialController(context:Context,internal val permitFirstUse:Boolean){
    private val prefs=context.applicationContext.getSharedPreferences(PREFS,Context.MODE_PRIVATE)
    var pending by mutableStateOf(false)
        private set
    var index by mutableIntStateOf(-1)
        private set
    var flow by mutableStateOf(HunterTutorialFlow.MAIN)
        private set
    var draftCompanion by mutableStateOf("knight")
        private set
    var draftTheme by mutableStateOf("dark")
        private set
    var draftAccent by mutableStateOf("")
        private set
    var draftMode by mutableStateOf("challenges")
        private set
    val step:HunterTutorialStep? get()=flow.steps.getOrNull(index)?.let{item->
        if(item.id=="profile-mode-settings"&&draftMode=="routines")
            item.copy(anchor="profile-routines-time",title="Tiempo, descanso y organización",
                message="Tiempo disponible es la duración máxima elegida y descanso es la pausa entre series. Por rondas alternas ejercicios y repites el ciclo; por ejercicios completas todas las series de uno antes del siguiente.")
        else item
    }
    val active:Boolean get()=step!=null
    val profileActive:Boolean get()=active&&flow.isProfile
    val bounds=mutableStateMapOf<String,Rect>()

    fun profileCompleted(){
        if(permitFirstUse && !prefs.getBoolean(HunterTutorialFlow.MAIN.preferencesKey,false) && !active)pending=true
    }

    fun profileStage(stage:Int,editing:Boolean,companionId:String,theme:String,accent:String,mode:String){
        if(editing)return
        // The current registration draft is the source, not the saved profile.
        // Selection is reflected immediately without writing profile state.
        draftCompanion=MonarchCompanions.forId(companionId).id
        draftTheme=theme
        draftAccent=accent
        draftMode=mode
        val candidate=when(stage){
            1->HunterTutorialFlow.PROFILE_TRAINING
            2->HunterTutorialFlow.PROFILE_APPEARANCE
            else->null
        }
        // The real wizard remains usable. If the user moves to another page,
        // close the previous tip; never advance or choose their profile values.
        if(profileActive && flow!=candidate)exit()
        if(!permitFirstUse||active||candidate==null)return
        if(prefs.getBoolean(candidate.preferencesKey,false))return
        if(!prefs.edit().putBoolean(candidate.preferencesKey,true).commit())return
        bounds.clear()
        flow=candidate
        index=0
    }

    fun startPending():Boolean {
        if(!pending)return false
        pending=false
        if(!permitFirstUse || prefs.getBoolean(HunterTutorialFlow.MAIN.preferencesKey,false))return false
        // Claim before displaying it. Even process death or rotation must not
        // surprise the user with a second automatic introduction.
        if(!prefs.edit().putBoolean(HunterTutorialFlow.MAIN.preferencesKey,true).commit())return false
        flow=HunterTutorialFlow.MAIN
        index=0
        return true
    }

    fun replay(){
        pending=false
        prefs.edit().putBoolean(HunterTutorialFlow.MAIN.preferencesKey,true).apply()
        bounds.clear()
        flow=HunterTutorialFlow.MAIN
        index=0
    }

    /** Continuation of the same saved Activity, not a new automatic offer. */
    fun restore(savedFlow:String,sessionIndex:Int):Boolean {
        val candidate=HunterTutorialFlow.entries.firstOrNull{it.key==savedFlow}?:return false
        if(sessionIndex !in candidate.steps.indices || !prefs.getBoolean(candidate.preferencesKey,false))return false
        pending=false
        flow=candidate
        index=sessionIndex
        return true
    }

    fun next():Boolean {
        if(!active)return false
        if(index==flow.steps.lastIndex){exit();return false}
        index++
        return true
    }

    fun previous():Boolean {
        if(index<=0)return false
        index--
        return true
    }

    fun skip(){
        // Omitir is optional. If a first profile guide was skipped, don't
        // interrupt again in the next wizard stage; the main guide is separate.
        if(profileActive)prefs.edit()
            .putBoolean(HunterTutorialFlow.PROFILE_TRAINING.preferencesKey,true)
            .putBoolean(HunterTutorialFlow.PROFILE_APPEARANCE.preferencesKey,true).apply()
        exit()
    }

    fun exit(){
        pending=false
        index=-1
        bounds.clear()
    }

    companion object {
        internal const val PREFS="hunter_interactive_intro"
    }
}

// Real anchor geometry is only collected while the tutorial is visible. Ordinary
// screens retain their original layout, semantic tree and touch interaction.
internal val LocalHunterTutorial=staticCompositionLocalOf<HunterTutorialController?>{null}

@OptIn(ExperimentalFoundationApi::class)
internal fun Modifier.hunterTutorialAnchor(id:String):Modifier=composed {
    val tour=LocalHunterTutorial.current
    if(tour==null)this else {
        val requester=remember{BringIntoViewRequester()}
        DisposableEffect(tour,id){onDispose{tour.bounds.remove(id)}}
        LaunchedEffect(tour.index,tour.step?.anchor,id){
            if(tour.step?.anchor==id){
                // The target belongs to the current real screen; scroll its own
                // viewport, never a substitute card or an off-screen coordinate.
                withFrameNanos{}
                requester.bringIntoView()
            }
        }
        this.bringIntoViewRequester(requester).onGloballyPositioned{coordinates->
            if(coordinates.isAttached){
                val area=coordinates.boundsInRoot()
                if(area.width>0f&&area.height>0f)tour.bounds[id]=area
                else tour.bounds.remove(id)
            }
        }
    }
}

@Composable
internal fun HunterTutorialOverlay(ui:NativeUi,modifier:Modifier=Modifier){
    val tour=ui.tutorial
    val step=tour.step?:return
    val companion=MonarchCompanions.forId(if(tour.profileActive)tour.draftCompanion else ui.store.profile?.s("companionCharacter"))
    if(tour.profileActive){
        val colors=HunterColors(HunterAppearanceV43.tokens(
            HunterAppearanceV43.mode(tour.draftTheme),"eclipse",tour.draftAccent))
        CompositionLocalProvider(LocalHunter provides colors){
            HunterWindowPaletteTheme(colors){HunterTutorialLayer(ui,step,companion,modifier)}
        }
    }else HunterTutorialLayer(ui,step,companion,modifier)
}

@Composable
private fun HunterTutorialLayer(ui:NativeUi,step:HunterTutorialStep,
    companion:MonarchCompanionSpec,modifier:Modifier){
    val tour=ui.tutorial
    val c=LocalHunter.current
    val density=LocalDensity.current
    // Let normal Android Back and the keyboard behave as usual while the
    // profile is being configured. The optional speech card resumes after typing.
    if(tour.profileActive&&WindowInsets.ime.getBottom(density)>0)return
    BackHandler(enabled=!tour.profileActive) {
        if(tour.index>0)ui.previousTutorialStep() else ui.stopTutorial()
    }
    BoxWithConstraints(modifier.testTag("hunter-tutorial-overlay").semantics{
        paneTitle="Recorrido de Hunter System"
    }){
        val viewportWidth=with(density){maxWidth.toPx()}
        val viewportHeight=with(density){maxHeight.toPx()}
        val pad=with(density){5.dp.toPx()}
        // A very tall card gets a clear spotlight on its header/first controls,
        // rather than a huge hole that makes the speech bubble cover its target.
        val maxTargetHeight=with(density){(if(maxHeight<450.dp)68.dp else 178.dp).toPx()}
        val target=tour.bounds[step.anchor]?.let{raw->
            val left=(raw.left-pad).coerceIn(0f,viewportWidth)
            val top=(raw.top-pad).coerceIn(0f,viewportHeight)
            val right=(raw.right+pad).coerceIn(0f,viewportWidth)
            val bottom=(if(step.allowUnderlying)raw.bottom+pad else minOf(raw.bottom+pad,top+maxTargetHeight))
                .coerceIn(0f,viewportHeight)
            if(right-left>3f && bottom-top>3f)Rect(left,top,right,bottom) else null
        }
        Canvas(Modifier.matchParentSize()){
            if(target==null&&!tour.profileActive)drawRect(Color.Black.copy(alpha=.54f))
            else if(target!=null){
                val radius=10.dp.toPx()
                val hole=Path().apply{
                    addRoundRect(RoundRect(target,CornerRadius(radius)))
                }
                // Dimming rather than blurring the spotlight preserves the
                // actual label, art and color for visual learning and TalkBack.
                clipPath(hole,clipOp=ClipOp.Difference){
                    drawRect(Color.Black.copy(alpha=if(tour.profileActive).20f else .56f))
                }
                drawRoundRect(c.outlineAccent.copy(alpha=.35f),
                    topLeft=Offset(target.left,target.top),
                    size=Size(target.width,target.height),cornerRadius=CornerRadius(radius),
                    style=Stroke(width=7.dp.toPx()))
                drawRoundRect(c.accent,topLeft=Offset(target.left,target.top),
                    size=Size(target.width,target.height),cornerRadius=CornerRadius(radius),
                    style=Stroke(width=2.dp.toPx()))
            }
        }
        // Main-tour foreground is modal to accidental touches. Only a marked safe
        // navigation target forwards its real navigation action; training
        // buttons, forms, checkboxes and choices beneath are never activated.
        // The initial profile guidance is *contextual*, not modal. All real
        // profile fields, selectors, dialogs and wizard navigation remain usable
        // even outside the spotlight. The later main tour only allows safe
        // navigation targets, never exercise/recording actions beneath it.
        if(!tour.profileActive)Box(Modifier.matchParentSize().pointerInput(Unit){detectTapGestures{}})
        if(target!=null&&step.tapLabel!=null){
            val width=with(density){target.width.toDp()}
            val height=with(density){target.height.toDp()}
            Box(Modifier.offset{IntOffset(target.left.roundToInt(),target.top.roundToInt())}
                .size(width,height).testTag("hunter-tutorial-target")
                .clip(RoundedCornerShape(10.dp))
                .clickable(interactionSource=remember{MutableInteractionSource()},indication=null,
                    role=Role.Button,onClick=ui::nextTutorialStep)
                .semantics{contentDescription=step.tapLabel})
        }

        val wizardFooter=if(tour.profileActive)66.dp else 0.dp
        val above=target?.let{with(density){it.top.toDp()}}?:maxHeight
        val below=((target?.let{with(density){(viewportHeight-it.bottom).toDp()}}?:maxHeight)
            -wizardFooter).coerceAtLeast(0.dp)
        val leftRoom=target?.let{with(density){it.left.toDp()}}?:0.dp
        val rightRoom=target?.let{with(density){(viewportWidth-it.right).toDp()}}?:0.dp
        val side= maxWidth>=650.dp && maxOf(leftRoom,rightRoom)>=338.dp
        val speechAlign=when{
            side&&rightRoom>=leftRoom->Alignment.CenterEnd
            side->Alignment.CenterStart
            above>=below->Alignment.TopCenter
            else->Alignment.BottomCenter
        }
        val panelWidth=if(side)(maxOf(leftRoom,rightRoom)-16.dp).coerceIn(310.dp,590.dp)
            else (maxWidth-20.dp).coerceIn(1.dp,590.dp)
        val space=if(side)maxHeight-wizardFooter else maxOf(above,below)
        // Never obscure the spotlight even on a low-height split-screen.
        // Only the text area scrolls when its available speech region is short.
        val panelHeight=(space-14.dp).coerceAtLeast(1.dp).coerceAtMost((maxHeight-wizardFooter-10.dp).coerceAtLeast(1.dp))
        HunterTutorialSpeech(
            companion=companion,step=step,index=tour.index,total=tour.flow.steps.size,
            compact=maxHeight<480.dp||panelWidth<340.dp,
            modifier=Modifier.align(speechAlign).padding(
                start=5.dp,end=5.dp,top=5.dp,bottom=5.dp+
                    if(tour.profileActive&&(side||speechAlign==Alignment.BottomCenter))wizardFooter else 0.dp
            ).width(panelWidth).heightIn(max=panelHeight),
            onBack=ui::previousTutorialStep,onSkip=ui::stopTutorial,onNext=ui::nextTutorialStep
        )
    }
}

@Composable
private fun HunterTutorialSpeech(
    companion:MonarchCompanionSpec,step:HunterTutorialStep,index:Int,total:Int,compact:Boolean,
    modifier:Modifier,onBack:()->Unit,onSkip:()->Unit,onNext:()->Unit
){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(15.dp)
    // One native speech panel and the chosen original art in front of the
    // dimmed application. The tail points toward the speaker.
    Column(modifier.clip(shape).background(c.panel).monarchOutline(shape,active=true)
        .hunterInlineFieldCorners(c.outlineAccent).padding(10.dp)
        .testTag("hunter-tutorial-speech"),verticalArrangement=Arrangement.spacedBy(5.dp)){
        Row(Modifier.weight(1f,fill=false).fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(6.dp)){
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())
                .semantics{liveRegion=LiveRegionMode.Polite},verticalArrangement=Arrangement.spacedBy(3.dp)){
                Eyebrow("${companion.title} · ${index+1}/$total")
                Heading(step.title,size=if(compact)19 else 22)
                HText(CompanionDialogue.tutorialInstruction(companion.asset,step.id,step.message),size=if(compact)13 else 15)
            }
            Canvas(Modifier.width(9.dp).height(17.dp)){
                val tail=Path().apply{
                    moveTo(0f,0f);lineTo(size.width,size.height/2f);lineTo(0f,size.height);close()
                }
                drawPath(tail,c.outlineAccent.copy(alpha=.8f))
            }
            // Re-key the loader to discard the previous companion bitmap
            // immediately; a fixed slot avoids layout jumps while decoding.
            Box(Modifier.width(if(compact)62.dp else 86.dp).height(if(compact)82.dp else 112.dp),
                contentAlignment=Alignment.Center){
                key(companion.asset){
                    AssetImage("ui33/companion-${companion.asset}.webp",Modifier.matchParentSize()
                        .testTag("hunter-tutorial-companion"),
                        description="Acompañante ${companion.title}")
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp),
            verticalAlignment=Alignment.CenterVertically){
            // These controls remain reachable even in short landscape windows.
            androidx.compose.material3.TextButton(onClick=onSkip,
                modifier=Modifier.testTag("hunter-tutorial-skip")){
                HText("Omitir",size=13,color=c.muted)
            }
            if(index>0)androidx.compose.material3.TextButton(onClick=onBack,
                modifier=Modifier.testTag("hunter-tutorial-back")){
                HText("Atrás",size=13,color=c.text)
            }
            Spacer(Modifier.weight(1f))
            HButton(if(index==total-1)"Terminar" else "Siguiente",
                Modifier.widthIn(min=92.dp).testTag("hunter-tutorial-next"),
                primary=true,onClick=onNext)
        }
    }
}
