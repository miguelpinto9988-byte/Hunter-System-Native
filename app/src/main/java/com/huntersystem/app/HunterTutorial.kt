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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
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
import androidx.compose.ui.semantics.stateDescription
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
    val allowUnderlying:Boolean=false,
    val mode:String?=null,
    val window:String?=null,
    val libraryTab:String="generate",
    val inspectLabel:String?=null
)

internal val hunterTutorialSteps=listOf(
    HunterTutorialStep("profile-entry","home","profile-entry","Tu perfil",
        "Si necesitas una configuración adicional o cambiar algo de tu perfil, toca tu foto de perfil para acceder a la edición y modificar las opciones que necesites.",
        tapLabel="Abrir el perfil señalado"),
    HunterTutorialStep("profile","profile","profile-config","Configura tu cazador",
        "Aquí ajustas tus datos, nivel, equipo, restricciones y apariencia. Durante el recorrido no guardaremos cambios."),
    HunterTutorialStep("reminders-entry","home","home-reminders","Avisos",
        "Toca Avisos para organizar recordatorios de tus misiones, descansos y logros.",
        tapLabel="Abrir Avisos"),
    HunterTutorialStep("reminders","home","reminders-alarms","Recordatorios",
        "Aquí puedes añadir alarmas, elegir hora y días, activarlas o editarlas. El recorrido no configura ninguna.",
        window="reminders"),
    HunterTutorialStep("boss","home","home-boss","Desafío Monarca",
        "Este desafío es opcional. Toca la tarjeta para consultar el reto.",
        tapLabel="Abrir Desafío Monarca"),
    HunterTutorialStep("boss-window","home","boss-window-banner","Desafío Monarca",
        "Si aún no tienes un desafío activo, elige un jefe y revisa los objetivos: cinco ejercicios según tu perfil, acumulados durante cinco días desde que aceptas. No necesitas aceptar ningún reto durante el tutorial.",
        window="monarch-boss"),
    HunterTutorialStep("evolution","home","home-evolution","Tu evolución",
        "Aquí ves tu rango y la experiencia acumulada. Completa misiones o rutinas para ganar XP; al alcanzar el umbral de experiencia avanzas al siguiente rango."),
    HunterTutorialStep("today","home","home-mission","Entrenamiento de hoy",
        "Aquí está la sesión de tu calendario. Abre la misión para consultar ejercicios y registrar lo que realices."),
    HunterTutorialStep("missions-entry","home","nav-plan","Tus misiones",
        "Toca Misiones para consultar el calendario y gestionar el entrenamiento de cada día.",
        tapLabel="Abrir Misiones"),
    HunterTutorialStep("missions","plan","plan-week","Tu progreso",
        "Esta gráfica muestra tu semana por grupo. El Sistema revisa continuamente los registros de los últimos 7, 14 y 21 días al generar o actualizar tu entrenamiento. Toca un día para consultar su misión."),
    HunterTutorialStep("mission-record","plan","mission-selected","Planifica y registra",
        "Consulta la misión del día elegido y registra las series que realices. Ver progreso permite revisar el historial y estadísticas."),
    HunterTutorialStep("routines-entry","plan","nav-routines","Centro de rutinas",
        "Toca Rutinas para buscar o generar una sesión adicional, sin cambiar tu misión diaria.",
        tapLabel="Abrir Rutinas"),
    HunterTutorialStep("library-entry","routines","routine-offline","Biblioteca Hunter",
        "Toca Biblioteca Hunter para generar o buscar sesiones con o sin equipo.",
        tapLabel="Abrir Biblioteca Hunter"),
    HunterTutorialStep("generator","routines","routine-generator","Generar rutinas",
        "Elige grupo, nivel, tiempo, equipo y Ajustes extra. Después pulsa Generar rutinas para obtener las combinaciones compatibles.",
        library="offline"),
    HunterTutorialStep("search-entry","routines","routine-search-tab","Buscar",
        "Toca Buscar para consultar rutinas que ya existen en la biblioteca.",
        library="offline",tapLabel="Abrir Buscar"),
    HunterTutorialStep("search","routines","routine-search-field","Buscar rutinas",
        "La biblioteca muestra las rutinas guardadas que coinciden con los filtros de nombre, nivel, categoría, tiempo y equipo.",
        library="offline",libraryTab="search"),
    HunterTutorialStep("routine-center","routines","routine-center-back","Volver al centro",
        "Toca Atrás para regresar al Centro de rutinas y conocer Modo Gimnasio.",
        library="offline",libraryTab="search",tapLabel="Volver al centro"),
    HunterTutorialStep("gym-entry","routines","routine-gym","Modo Gimnasio",
        "Toca Modo Gimnasio para configurar rutinas con máquinas y pesas.",
        tapLabel="Abrir Modo Gimnasio"),
    HunterTutorialStep("gym-generator","routines","routine-generator","Generar en Gimnasio",
        "Igual que Biblioteca: elige grupo, nivel, tiempo y ajustes; después pulsa Generar rutinas.",
        library="gym"),
    HunterTutorialStep("gym-equipment","routines","routine-gym-equipment","Equipo disponible",
        "Abre este desplegable cuando lo necesites; marca las máquinas y pesas que tengas hoy, cierra el desplegable y pulsa Generar rutinas. Durante el tutorial solo lo exploramos.",
        library="gym",inspectLabel="Abrir o cerrar equipo disponible"),
    HunterTutorialStep("exercises-entry","routines","nav-book","Catálogo de ejercicios",
        "Toca Ejercicios para explorar el catálogo y aprender a realizar los movimientos.",
        library="gym",tapLabel="Abrir Ejercicios"),
    HunterTutorialStep("exercises","book","exercise-search","Encuentra un ejercicio",
        "Busca por nombre o filtra por equipo, categoría y nivel. Abre una ficha para ver su demostración.")
)

/** A separate, contextual introduction inside the actual first profile form. */
private val profileTrainingTutorial=listOf(
    HunterTutorialStep("profile-intro","profile","profile-config","Tu acompañante",""),
    HunterTutorialStep("profile-level","profile","profile-difficulty","Nivel técnico",
        "Básico es para aprender movimientos iniciales; intermedio, si ya tienes experiencia; avanzado propone técnicas más complejas. No es tu rango de XP."),
    HunterTutorialStep("profile-objective","profile","profile-objective","Objetivo principal",
        "Bienestar: actividad general; fuerza: fuerza funcional; resistencia: aguante; movilidad: amplitud y control; hábito: constancia. Tu objetivo orienta las sesiones."),
    HunterTutorialStep("profile-custom-goal","profile","profile-custom-goal","Objetivo personalizado",
        "Escribe la meta que quieres alcanzar. El texto reconocido ayuda a orientar afinidades del plan, sin configurar filtros ni sustituir tus restricciones."),
    HunterTutorialStep("profile-modality","profile","profile-training-mode","Modalidad",
        "Misiones diarias reúne actividades en objetivos del día; Rutinas crea sesiones según el tiempo disponible. Puedes elegir cualquiera y cambiarlo después.",
        allowUnderlying=true),
    HunterTutorialStep("profile-mission-count","profile","profile-mission-count","Cantidad de misiones",
        "Elige de una a siete misiones para cada día. Pueden incluir entrenamiento, actividades ligeras, aprendizaje y descansos.",
        mode="challenges"),
    HunterTutorialStep("profile-time","profile","profile-routines-time","Tiempo disponible",
        "Elige los minutos totales de tu rutina, incluidos descansos. El Sistema adapta la cantidad de ejercicios a ese tiempo.",
        mode="routines"),
    HunterTutorialStep("profile-custom-time","profile","profile-custom-time","Tiempo personalizado",
        "Si necesitas otra duración, toca Tiempo personalizado y escribe entre 10 y 60 minutos.",
        mode="routines"),
    HunterTutorialStep("profile-rest","profile","profile-rest","Descanso",
        "Selecciona 30, 60 o 90 segundos de recuperación. Por ejercicios descansas entre series y al cambiar de ejercicio; por rondas, entre rondas completas. El plan puede ajustar esa pausa.",
        mode="routines"),
    HunterTutorialStep("profile-organization","profile","profile-organization","Organización",
        "Por rondas haces una serie de cada ejercicio y repites el ciclo. Por ejercicios completas todas sus series antes del siguiente.",
        mode="routines"),
    HunterTutorialStep("profile-equipment","profile","profile-equipment","Equipo disponible",
        "Marca el equipo que tengas: Sin equipo, Mancuernas o Gimnasio. Cuando estés listo, toca Siguiente.",
        allowUnderlying=true),
    HunterTutorialStep("profile-extra-equipment","profile","profile-personalize-equipment","Personalizar equipo",
        "Si tocas Personalizar equipo, se abren más opciones desplegables para seleccionar material específico. Cuando estés listo, toca Siguiente.",
        allowUnderlying=true),
    HunterTutorialStep("profile-week","profile","profile-week","Planificación semanal",
        "Cada color identifica Superior, Central, Inferior o Descanso. Toca un día para recorrer esas opciones en ese orden; el grupo elegido determina la misión o rutina diaria de ese día."),
    HunterTutorialStep("profile-health","profile","profile-restrictions","Filtros activos o en pausa",
        "Activos: se aplican los filtros opcionales marcados. En pausa: dejan de aplicarse y pueden aparecer alternativas antes excluidas. Las restricciones de salud y zonas del mapa corporal se respetan siempre."),
    HunterTutorialStep("profile-impact","profile","profile-no-impact","Evitar saltos e impactos",
        "Si activas esta indicación y los filtros están activos, el Sistema excluye ejercicios con saltos e impactos."),
    HunterTutorialStep("profile-load","profile","profile-no-load","Evitar carga externa",
        "Con los filtros activos, esta indicación evita ejercicios con carga externa; no elimina las restricciones de salud."),
    HunterTutorialStep("profile-seated","profile","profile-seated","Solo ejercicios sentado",
        "Si necesitas limitar el entrenamiento a ejercicios sentado, marca esta opción. Es una condición de salud independiente de los filtros opcionales."),
    HunterTutorialStep("profile-body-map","profile","profile-body-map","Mapa corporal 3D",
        "Toca la zona afectada, indica su condición y confirma las zonas. Sus precauciones siguen aplicándose aunque pauses los filtros opcionales; el mapa no diagnostica ni sustituye una evaluación profesional.")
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
    var draftName by mutableStateOf("")
        private set
    var companionIntroduction by mutableStateOf<String?>(null)
        private set
    private fun claimIntroduction(id:String):Boolean{
        val seen=prefs.getStringSet(INTRODUCED,emptySet()).orEmpty().toSet()
        if(id in seen)return false
        // This is a guide presentation marker only, not a training/profile record.
        prefs.edit().putStringSet(INTRODUCED,seen+id).apply()
        return true
    }
    var draftTheme by mutableStateOf("dark")
        private set
    var draftAccent by mutableStateOf("")
        private set
    var draftMode by mutableStateOf("challenges")
        private set
    // Keep a stable master index for Activity restoration; conditional options
    // are skipped if the real draft hides their controls. Never change the mode.
    private fun eligible(item:HunterTutorialStep)=item.mode==null||item.mode==draftMode
    val step:HunterTutorialStep? get()=flow.steps.getOrNull(index)
    val visiblePosition:Int get()=flow.steps.take(index.coerceAtLeast(0)+1).count(::eligible)
    val visibleTotal:Int get()=flow.steps.count(::eligible)
    private fun normalizeModeStep(){
        if(flow!=HunterTutorialFlow.PROFILE_TRAINING||index<0)return
        val current=flow.steps.getOrNull(index)?:return
        if(eligible(current))return
        val modeStart=flow.steps.indexOfFirst{it.mode!=null}
        val replacement=flow.steps.indices.firstOrNull{it>=modeStart&&flow.steps[it].mode==draftMode}
        if(replacement!=null)index=replacement
    }
    val active:Boolean get()=step!=null
    val profileActive:Boolean get()=active&&flow.isProfile
    val bounds=mutableStateMapOf<String,Rect>()
    // Read-only disclosure actions: the main tour never forwards a write.
    val inspectActions=mutableMapOf<String,()->Unit>()
    val inspectStates=mutableStateMapOf<String,String>()

    fun profileCompleted(){
        if(permitFirstUse && !prefs.getBoolean(HunterTutorialFlow.MAIN.preferencesKey,false) && !active)pending=true
    }

    fun profileStage(stage:Int,editing:Boolean,companionId:String,theme:String,accent:String,mode:String,userName:String){
        if(editing)return
        // The current registration draft is the source, not the saved profile.
        // Selection is reflected immediately without writing profile state.
        val previousCompanion=draftCompanion
        draftName=CompanionDialogue.tutorialDisplayName(userName)
        draftCompanion=MonarchCompanions.forId(companionId).id
        draftTheme=theme
        draftAccent=accent
        draftMode=mode
        normalizeModeStep()
        val candidate=when(stage){
            1->HunterTutorialFlow.PROFILE_TRAINING
            2->HunterTutorialFlow.PROFILE_APPEARANCE
            else->null
        }
        // The real wizard remains usable. If the user moves to another page,
        // close the previous tip; never advance or choose their profile values.
        if(profileActive && flow!=candidate)exit()
        // Selecting another portrait updates the same tip in place. A speaker
        // presents itself only on the first selection, never resets the tour.
        if(profileActive&&flow==HunterTutorialFlow.PROFILE_APPEARANCE&&previousCompanion!=draftCompanion){
            companionIntroduction=if(claimIntroduction(draftCompanion))draftCompanion else null
        }
        if(!permitFirstUse||active||candidate==null)return
        if(prefs.getBoolean(candidate.preferencesKey,false))return
        if(!prefs.edit().putBoolean(candidate.preferencesKey,true).commit())return
        bounds.clear()
        companionIntroduction=null
        flow=candidate
        if(candidate==HunterTutorialFlow.PROFILE_TRAINING)claimIntroduction("knight")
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
        companionIntroduction=null
        index=0
        return true
    }

    fun replay(){
        pending=false
        prefs.edit().putBoolean(HunterTutorialFlow.MAIN.preferencesKey,true).apply()
        bounds.clear()
        companionIntroduction=null
        flow=HunterTutorialFlow.MAIN
        index=0
    }

    /** Continuation of the same saved Activity, not a new automatic offer. */
    fun restore(savedFlow:String,sessionIndex:Int):Boolean {
        val candidate=HunterTutorialFlow.entries.firstOrNull{it.key==savedFlow}?:return false
        if(sessionIndex !in candidate.steps.indices || !prefs.getBoolean(candidate.preferencesKey,false))return false
        pending=false
        companionIntroduction=null
        flow=candidate
        index=sessionIndex
        return true
    }

    fun next():Boolean {
        if(!active)return false
        val next=flow.steps.indices.firstOrNull{it>index&&eligible(flow.steps[it])}
        if(next==null){exit();return false}
        companionIntroduction=null
        index=next
        return true
    }

    fun previous():Boolean {
        val previous=flow.steps.indices.lastOrNull{it<index&&eligible(flow.steps[it])}?:return false
        companionIntroduction=null
        index=previous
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
        companionIntroduction=null
        index=-1
        bounds.clear()
    }

    companion object {
        internal const val PREFS="hunter_interactive_intro"
        private const val INTRODUCED="profile_companions_introduced"
    }
}

// Real anchor geometry is only collected while the tutorial is visible. Ordinary
// screens retain their original layout, semantic tree and touch interaction.
internal val LocalHunterTutorial=staticCompositionLocalOf<HunterTutorialController?>{null}

@OptIn(ExperimentalFoundationApi::class)
internal fun Modifier.hunterTutorialAnchor(id:String,inspectState:String?=null,onInspect:(()->Unit)?=null):Modifier=composed {
    val tour=LocalHunterTutorial.current
    if(tour==null)this else {
        val requester=remember{BringIntoViewRequester()}
        val latestInspect by rememberUpdatedState(onInspect)
        DisposableEffect(tour,id,onInspect!=null){
            if(onInspect!=null)tour.inspectActions[id]={latestInspect?.invoke()}
            onDispose{
                tour.bounds.remove(id)
                tour.inspectActions.remove(id)
                tour.inspectStates.remove(id)
            }
        }
        SideEffect{
            if(inspectState!=null)tour.inspectStates[id]=inspectState
        }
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
                val clipped=coordinates.boundsInRoot()
                val origin=coordinates.localToRoot(Offset.Zero)
                val extent=coordinates.localToRoot(Offset(coordinates.size.width.toFloat(),coordinates.size.height.toFloat()))
                val full=Rect(origin,extent)
                // Never reuse a partially visible row as a spotlight: that is
                // exactly what cuts through words while scrolling.
                val area=tutorialCompleteBounds(full,clipped)
                if(area!=null)tour.bounds[id]=area else tour.bounds.remove(id)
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

/** Native Monarca bevel cut: preserve the visible control, not a round neon card. */
private fun tutorialBevel(rect:Rect,corner:Float):Path{
    val cut=corner.coerceIn(0f,minOf(rect.width,rect.height)*.24f)
    return Path().apply{
        moveTo(rect.left+cut,rect.top)
        lineTo(rect.right-cut,rect.top);lineTo(rect.right,rect.top+cut)
        lineTo(rect.right,rect.bottom-cut);lineTo(rect.right-cut,rect.bottom)
        lineTo(rect.left+cut,rect.bottom);lineTo(rect.left,rect.bottom-cut)
        lineTo(rect.left,rect.top+cut);close()
    }
}
private fun tutorialExpand(rect:Rect,amount:Float)=
    Rect(rect.left-amount,rect.top-amount,rect.right+amount,rect.bottom+amount)

/** Clipping must not turn half of a label into a tutorial target. */
internal fun tutorialCompleteBounds(full:Rect,visible:Rect):Rect? {
    if(full.width<=0f || full.height<=0f)return null
    val tolerance=.75f // subpixel layout rounding, never a whole glyph
    if(kotlin.math.abs(full.left-visible.left)>tolerance ||
        kotlin.math.abs(full.top-visible.top)>tolerance ||
        kotlin.math.abs(full.right-visible.right)>tolerance ||
        kotlin.math.abs(full.bottom-visible.bottom)>tolerance)return null
    return full
}

/** Keep the whole semantic control; trim only optional padding at viewport edges. */
internal fun tutorialFocusBounds(raw:Rect,viewport:Rect,pad:Float):Rect? {
    if(raw.width<=0f||raw.height<=0f||raw.left<viewport.left||raw.top<viewport.top||
        raw.right>viewport.right||raw.bottom>viewport.bottom)return null
    return Rect(maxOf(viewport.left,raw.left-pad),maxOf(viewport.top,raw.top-pad),
        minOf(viewport.right,raw.right+pad),minOf(viewport.bottom,raw.bottom+pad))
}

@Composable
private fun HunterTutorialLayer(ui:NativeUi,step:HunterTutorialStep,
    companion:MonarchCompanionSpec,modifier:Modifier){
    val tour=ui.tutorial
    val c=LocalHunter.current
    val density=LocalDensity.current
    val userName=if(tour.profileActive)tour.draftName else ui.store.profile?.s("name")
    val pages=when{
        step.id=="profile-intro"->listOf(CompanionDialogue.tutorialIntroduction(companion,userName))
        tour.profileActive&&tour.companionIntroduction==companion.id->
            listOf(CompanionDialogue.tutorialIntroduction(companion,userName)+" "+step.message)
        else->CompanionDialogue.tutorialPages(companion.asset,step.id,step.message,userName)
    }
    var page by rememberSaveable(tour.flow.key,step.id,companion.asset){mutableIntStateOf(0)}
    val currentPage=page.coerceIn(0,pages.lastIndex)
    val advance:()->Unit={if(currentPage<pages.lastIndex)page=currentPage+1 else ui.nextTutorialStep()}
    val goBack:()->Unit={if(currentPage>0)page=currentPage-1 else ui.previousTutorialStep()}
    // Let normal Android Back and the keyboard behave as usual while the
    // profile is being configured. The optional speech card resumes after typing.
    if(tour.profileActive&&WindowInsets.ime.getBottom(density)>0)return
    BackHandler(enabled=!tour.profileActive) {
        if(currentPage>0||tour.index>0)goBack() else ui.stopTutorial()
    }
    BoxWithConstraints(modifier.testTag("hunter-tutorial-overlay").semantics{
        paneTitle="Recorrido de Hunter System"
    }){
        val viewportWidth=with(density){maxWidth.toPx()}
        val viewportHeight=with(density){maxHeight.toPx()}
        val pad=with(density){5.dp.toPx()}
        // Semantic anchors are entire controls/rows, not arbitrary slices
        // through a larger card. During scrolling or clipping, wait until the
        // full control is visible; avoid adding a misleading partial contour.
        val viewport=Rect(0f,0f,viewportWidth,viewportHeight)
        val target=tour.bounds[step.anchor]?.let{tutorialFocusBounds(it,viewport,pad)}
        Canvas(Modifier.matchParentSize()){
            if(target==null&&!tour.profileActive)drawRect(Color.Black.copy(alpha=.54f))
            else if(target!=null){
                val cut=minOf(8.dp.toPx(),minOf(target.width,target.height)*.24f)
                val feather=15.dp.toPx()
                val dim=if(tour.profileActive).48f else .55f
                // Feathered dimming: seven narrow opacity bands, no bitmap,
                // offscreen RenderEffect or blur over the real target.
                val bands=7
                val rims=(0..bands).map{index->
                    val expansion=feather*index/bands
                    tutorialBevel(tutorialExpand(target,expansion),cut+expansion*.7f)
                }
                clipPath(rims.last(),clipOp=ClipOp.Difference){
                    drawRect(Color.Black.copy(alpha=dim))
                }
                for(i in 0 until bands){
                    clipPath(rims[i+1]){
                        clipPath(rims[i],clipOp=ClipOp.Difference){
                            val x=(i+.5f)/bands
                            drawRect(Color.Black.copy(alpha=dim*x*x*(3f-2f*x)))
                        }
                    }
                }
                // Fine double chamfered contour, aligned with the V3 native
                // frame, plus two small diagonal corner lights. No thick glow.
                drawPath(tutorialBevel(tutorialExpand(target,2.6.dp.toPx()),cut+2.dp.toPx()),
                    c.outlineAccent.copy(alpha=.42f),style=Stroke(.8.dp.toPx()))
                drawPath(rims.first(),c.outlineAccent.copy(alpha=.86f),
                    style=Stroke(1.2.dp.toPx()))
                val gleam=minOf(11.dp.toPx(),target.width*.16f,target.height*.24f)
                if(gleam>0f){
                    val a=Offset(target.left+cut,target.top)
                    val b=Offset(target.right-cut,target.bottom)
                    drawLine(c.accent.copy(alpha=.95f),a,Offset(a.x+gleam,a.y),1.5.dp.toPx())
                    drawLine(c.accent.copy(alpha=.95f),b,Offset(b.x-gleam,b.y),1.5.dp.toPx())
                }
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
        if(target!=null){
            Box(Modifier.offset{IntOffset(target.left.roundToInt(),target.top.roundToInt())}
                .size(with(density){target.width.toDp()},with(density){target.height.toDp()})
                .testTag("hunter-tutorial-focus"))
        }
        val interactionLabel=step.tapLabel?:step.inspectLabel
        if(target!=null&&interactionLabel!=null){
            val width=with(density){target.width.toDp()}
            val height=with(density){target.height.toDp()}
            Box(Modifier.offset{IntOffset(target.left.roundToInt(),target.top.roundToInt())}
                .size(width,height).testTag(if(step.inspectLabel!=null)"hunter-tutorial-inspect" else "hunter-tutorial-target")
                .clip(RoundedCornerShape(10.dp))
                .clickable(interactionSource=remember{MutableInteractionSource()},indication=null,
                    role=Role.Button,onClick={
                        if(step.inspectLabel!=null)tour.inspectActions[step.anchor]?.invoke()
                        else ui.nextTutorialStep()
                    })
                .semantics{
                    contentDescription=interactionLabel
                    tour.inspectStates[step.anchor]?.let{stateDescription=it}
                })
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
            companion=companion,step=step,spoken=pages[currentPage],page=currentPage,pageTotal=pages.size,index=(tour.visiblePosition-1).coerceAtLeast(0),total=tour.visibleTotal,
            compact=maxHeight<480.dp||panelWidth<340.dp,profileGuide=tour.profileActive,
            modifier=Modifier.align(speechAlign).padding(
                start=5.dp,end=5.dp,top=5.dp,bottom=5.dp+
                    if(tour.profileActive&&(side||speechAlign==Alignment.BottomCenter))wizardFooter else 0.dp
            ).width(panelWidth).heightIn(max=panelHeight),
            onBack=goBack,onSkip=ui::stopTutorial,onNext=advance
        )
    }
}

/**
 * V4-approved dialogue: a separate, theme-adaptive chamfered speech frame pointing
 * at the full-size floating companion. The avatar never lives inside the
 * text background; controls and the progress bar stay inside the frame.
 */
@Composable
private fun HunterTutorialSpeech(
    companion:MonarchCompanionSpec,step:HunterTutorialStep,spoken:String,page:Int,pageTotal:Int,index:Int,total:Int,compact:Boolean,profileGuide:Boolean,
    modifier:Modifier,onBack:()->Unit,onSkip:()->Unit,onNext:()->Unit
){
    val c=LocalHunter.current
    val light=c.panel.luminance()>.5f
    val paper=if(light)c.panel else Color(0xFF131A2A)
    val ink=if(light)c.text else Color(0xFFF1F5FF)
    val muted=if(light)c.muted else Color(0xFFABBBD5)
    val accent=if(light)c.accent else if(c.accent.luminance()<.32f)lerp(c.accent,Color.White,.50f)else c.accent
    val buttonInk=if(accent.luminance()>.33f)Color(0xFF111A2A)else Color.White
    BoxWithConstraints(modifier.testTag("hunter-tutorial-speech")){
        val portraitSize=minOf(maxWidth*.29f,maxHeight*.80f,if(compact)110.dp else 148.dp)
        val short=compact || maxHeight<190.dp
        val inset=if(short)8.dp else 11.dp
        val tailWidth=if(short)12.dp else 16.dp
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
            Box(Modifier.weight(1f).testTag("hunter-tutorial-bubble")){
                Canvas(Modifier.matchParentSize()){
                    val edge=1.dp.toPx()
                    val tip=tailWidth.toPx()
                    val right=size.width-tip-edge
                    val bot=size.height-edge
                    val cut=minOf(8.dp.toPx(),minOf(right,bot)*.14f)
                    val tailCenter=size.height*.48f
                    val half=minOf(13.dp.toPx(),size.height*.10f)
                    val outline=Path().apply{
                        moveTo(edge+cut,edge)
                        lineTo(right-cut,edge);lineTo(right,edge+cut)
                        lineTo(right,tailCenter-half);lineTo(size.width-edge,tailCenter)
                        lineTo(right,tailCenter+half);lineTo(right,bot-cut)
                        lineTo(right-cut,bot);lineTo(edge+cut,bot)
                        lineTo(edge,bot-cut);lineTo(edge,edge+cut);close()
                    }
                    drawPath(outline,paper)
                    drawPath(outline,accent.copy(alpha=.92f),style=Stroke(1.3.dp.toPx()))
                    val inside=2.5.dp.toPx()
                    drawLine(accent.copy(alpha=.55f),Offset(edge+cut+inside,edge+inside),
                        Offset(right-cut-inside,edge+inside),.7.dp.toPx())
                    drawLine(accent.copy(alpha=.95f),Offset(edge+cut,edge),Offset(edge+cut+22.dp.toPx(),edge),2.dp.toPx())
                    drawLine(accent.copy(alpha=.95f),Offset(right-cut-23.dp.toPx(),bot),Offset(right-cut,bot),2.dp.toPx())
                }
                Column(Modifier.fillMaxWidth().padding(start=inset,top=inset,end=inset+tailWidth,bottom=inset),
                    verticalArrangement=Arrangement.spacedBy(if(short)3.dp else 5.dp)){
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                        HText("${companion.title} · ${if(profileGuide)"PERFIL" else "GUÍA"}",
                            Modifier.weight(1f),size=if(short)10 else 11,color=accent,bold=true)
                        HText("${(index+1).toString().padStart(2,'0')}/${total.toString().padStart(2,'0')}",
                            size=if(short)10 else 11,color=muted,bold=true)
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(accent.copy(alpha=.35f)))
                    Column(Modifier.weight(1f,fill=false).fillMaxWidth().verticalScroll(remember(spoken){androidx.compose.foundation.ScrollState(0)})
                        .semantics{liveRegion=LiveRegionMode.Polite},verticalArrangement=Arrangement.spacedBy(4.dp)){
                        HText(step.title,size=if(short)16 else 18,bold=true,color=ink)
                        if(pageTotal>1)HText("${page+1} de $pageTotal",Modifier.testTag("hunter-tutorial-page"),size=11,color=muted)
                        HText(spoken,Modifier.testTag("hunter-tutorial-dialogue"),size=if(short)12 else 14,color=ink)
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(accent.copy(alpha=.35f)))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp),
                        verticalAlignment=Alignment.CenterVertically){
                        Box(Modifier.heightIn(min=32.dp).clickable(onClick=onSkip).testTag("hunter-tutorial-skip"),
                            contentAlignment=Alignment.Center){HText("Omitir",size=if(short)11 else 12,color=muted,bold=true)}
                        if(index>0||page>0)Box(Modifier.heightIn(min=32.dp).clickable(onClick=onBack).testTag("hunter-tutorial-back"),
                            contentAlignment=Alignment.Center){HText("Atrás",size=if(short)11 else 12,color=muted)}
                        Spacer(Modifier.weight(1f))
                        Box(Modifier.heightIn(min=32.dp).clip(RoundedCornerShape(6.dp)).background(accent)
                            .clickable(role=Role.Button,onClick=onNext).testTag("hunter-tutorial-next")
                            .padding(horizontal=if(short)7.dp else 10.dp),contentAlignment=Alignment.Center){
                            HText(if(index==total-1&&page==pageTotal-1)"Terminar" else "Siguiente",size=if(short)11 else 13,
                                color=buttonInk,bold=true)
                        }
                    }
                    Canvas(Modifier.fillMaxWidth().height(2.dp)){
                        val count=total.coerceAtLeast(1)
                        val gap=2.dp.toPx()
                        val w=((size.width-gap*(count-1))/count).coerceAtLeast(1f)
                        for(i in 0 until count){
                            val x=i*(w+gap)
                            drawLine(if(i<=index)accent else accent.copy(alpha=.28f),
                                Offset(x,size.height*.5f),Offset(x+w,size.height*.5f),size.height)
                        }
                    }
                }
            }
            Box(Modifier.width(portraitSize).height(portraitSize*1.10f),
                contentAlignment=Alignment.Center){
                key(companion.asset){
                    AssetImage("ui33/companion-${companion.asset}.webp",Modifier.matchParentSize()
                        .testTag("hunter-tutorial-companion"),
                        description="Acompañante ${companion.title}")
                }
            }
        }
    }
}
