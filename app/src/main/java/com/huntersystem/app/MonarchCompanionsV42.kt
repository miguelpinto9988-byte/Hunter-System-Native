package com.huntersystem.app

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.json.JSONObject

/**
 * Fase 08: personalización local del acompañante.
 * Los personajes se eligen únicamente desde Perfil; la pantalla de inicio
 * muestra esa misma selección sin duplicar controles.
 */
data class MonarchCompanionSpec(
    val id: String, val asset: String, val title: String,
    val subtitle: String, val motto: String
)

object MonarchCompanions {
    val all = listOf(
        MonarchCompanionSpec("knight","igris","IGRIS","Caballero de la disciplina","Un paso firme. Una misión a la vez."),
        MonarchCompanionSpec("warrior","iron","IRON","Guardián de la fuerza","La constancia también es poder."),
        MonarchCompanionSpec("bear","tank","TANK","Protector del equilibrio","La fuerza crece con paciencia."),
        MonarchCompanionSpec("insect","beru","BERU","Centinela del progreso","Cada serie cuenta."),
        MonarchCompanionSpec("tusk","tusk","TUSK","Mago de sombras","Cada paso cuenta."),
        MonarchCompanionSpec("scientist","dokja","DOKJA KIM","Estratega de la evolución","Avanza con intención.")
    )
    val profileChoices = listOf("knight","insect","bear","tusk","warrior","scientist")
        .map { id -> all.first { it.id==id } }
    fun forId(id: String?): MonarchCompanionSpec =
        all.firstOrNull { it.id == id } ?: all.first()

    fun motion(id: String?): String =
        id?.takeIf { it in setOf("off","calm","normal","fast") } ?: "normal"
    fun size(id: String?): String =
        id?.takeIf { it in setOf("compact","regular","large") } ?: "regular"
    fun tone(id: String?): String =
        id?.takeIf { it in setOf("balanced","strategic","warm") } ?: "balanced"
}

@Composable
fun MonarchCompanionPicker(selected:String, onSelected:(String)->Unit) {
    val c = LocalHunter.current
    val chosen = MonarchCompanions.forId(selected)
    Column(verticalArrangement=Arrangement.spacedBy(13.dp)) {
        Eyebrow("PERSONALIZACIÓN DEL ACOMPAÑANTE")
        Heading("Elige quién te acompaña",size=26)
        HText("Tu selección se muestra en el inicio y durante tus misiones. Solo se cambia desde Perfil.",
            size=14,color=c.muted)
        val hero = RoundedCornerShape(21.dp)
        Row(
            Modifier.fillMaxWidth().clip(hero)
                .background(Brush.horizontalGradient(listOf(c.panel,c.surface)))
                .monarchOutline(hero)
                .padding(13.dp),
            verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(14.dp)
        ) {
            AssetImage("ui33/companion-${chosen.asset}.webp",
                Modifier.width(118.dp).height(151.dp)
                    .semantics { contentDescription = "Vista previa de ${chosen.title}" })
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(7.dp)){
                Eyebrow("ACOMPAÑANTE SELECCIONADO")
                Heading(chosen.title,size=25)
                HText(chosen.subtitle,size=14,color=c.muted)
                HorizontalDivider(color=c.line)
                HText(chosen.motto,size=14,color=c.accent)
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement=Arrangement.spacedBy(9.dp)){
            for(item in MonarchCompanions.all){
                val active=item.id==selected
                val shape=RoundedCornerShape(16.dp)
                Column(
                    Modifier.width(108.dp).clip(shape)
                        .background(if(active)c.selected else c.input)
                        .monarchOutline(shape,active=active)
                        .selectable(selected=active,role=Role.RadioButton,
                            onClick={onSelected(item.id)})
                        .padding(8.dp),
                    horizontalAlignment=Alignment.CenterHorizontally,
                    verticalArrangement=Arrangement.spacedBy(5.dp)){
                    AssetImage("ui33/companion-${item.asset}.webp",
                        Modifier.fillMaxWidth().height(104.dp))
                    HText(item.title,size=12,bold=active,maxLines=1,
                        color=if(active)c.accent else c.text)
                    HText(if(active)"✓ SELECCIONADO" else "ELEGIR",size=10,
                        color=if(active)c.accent else c.muted,maxLines=1)
                }
            }
        }
    }
}

/** Globo visual de estado. La respuesta a preguntas sigue siendo local y basada en reglas. */
@Composable
fun MonarchCompanionMood(p:JSONObject?,modifier:Modifier=Modifier) {
    val c=LocalHunter.current
    val spec=MonarchCompanions.forId(p?.s("companionCharacter"))
    val phrase=CompanionDialogue.message(p,LocalVisualTier.current,DialogueContext(DialogueMoment.WELCOME))
    Row(modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(12.dp)){
        AssetImage("ui33/companion-${spec.asset}.webp",
            Modifier.width(66.dp).height(82.dp))
        Column(Modifier.weight(1f)){
            Eyebrow("ACOMPAÑANTE ACTIVO")
            HText(spec.title,size=19,bold=true,color=c.accent)
            HText(phrase,size=13,color=c.muted)
        }
    }
}

/**
 * A floating character must not steal a real tap from a control painted
 * underneath it. Share hit testing with the lower route and wait until Final
 * (after all Main-pass buttons, checkboxes and scrolling handlers). An
 * otherwise unhandled, stationary, single-pointer tap opens the companion.
 * No global push-down strip, artificial hit slop, or reduced artwork.
 */
private data class CompanionUnclaimedTapElement(val action:()->Unit)
    :ModifierNodeElement<CompanionUnclaimedTapNode>(){
    override fun create()=CompanionUnclaimedTapNode(action)
    override fun update(node:CompanionUnclaimedTapNode){node.action=action}
    override fun InspectorInfo.inspectableProperties(){name="companionUnclaimedTap"}
}

private class CompanionUnclaimedTapNode(var action:()->Unit):Modifier.Node(),PointerInputModifierNode {
    private var active:PointerId?=null
    private var start=Offset.Zero
    private var viable=false

    // Compose UI has supported sibling hit-test sharing since 1.3.
    override fun sharePointerInputWithSiblings()=true

    override fun onPointerEvent(pointerEvent:PointerEvent,pass:PointerEventPass,bounds:IntSize){
        if(pass!=PointerEventPass.Final)return
        val changes=pointerEvent.changes
        if(changes.size!=1){
            // Never treat the last finger of a pinch or multi-touch scroll as a tap.
            onCancelPointerInput()
            return
        }
        val change=changes.single()
        if(change.pressed&&!change.previousPressed){
            active=change.id
            start=change.position
            viable=!change.isConsumed&&change.position.inside(bounds)
            return
        }
        if(active!=change.id)return
        // A small dimension-relative motion limit also rejects unclaimed
        // drags in non-scrollable areas; actual scrolling consumes movement.
        val slop=(minOf(bounds.width,bounds.height)*.10f).coerceAtLeast(1f)
        if(change.isConsumed||!change.position.inside(bounds)||
            (change.position-start).getDistance()>slop)viable=false
        if(!change.pressed&&change.previousPressed){
            val invoke=viable
            onCancelPointerInput()
            if(invoke){
                change.consume()
                action()
            }
        }
    }

    private fun Offset.inside(bounds:IntSize)=x>=0f&&y>=0f&&x<bounds.width&&y<bounds.height

    override fun onCancelPointerInput(){
        active=null
        viable=false
    }
}

/** Movimiento suave y opcional; sin temporizador, WebView ni red. */
internal fun floatingCompanionHeight(tier:VisualTier,short:Boolean)=
    if(short)86 else if(tier==VisualTier.MAX)130 else 106

@Composable
fun MonarchFloatingCompanion(ui:NativeUi, modifier:Modifier=Modifier){
    val p=ui.store.profile
    val tier=LocalVisualTier.current
    if(tier==VisualTier.SAVER)return
    val character=MonarchCompanions.forId(p?.s("companionCharacter"))
    val short=LocalHunterShortLandscape.current
    val width=if(short)65 else if(tier==VisualTier.MAX)98 else 80
    val height=floatingCompanionHeight(tier,short)
    val cycleMs=if(tier==VisualTier.MAX)1650 else 2850
    val amplitude=if(tier==VisualTier.MAX)7f else 3f
    val dy=if(LocalMonarchMotion.current.reduced || amplitude==0f) 0f else {
        val transition=rememberInfiniteTransition(label="monarch-companion")
        val floatOffset by transition.animateFloat(
            0f,-amplitude,infiniteRepeatable(
                tween(cycleMs,easing=FastOutSlowInEasing),RepeatMode.Reverse),
            label="float-${character.asset}"
        )
        floatOffset
    }
    AssetImage("ui33/companion-${character.asset}.webp",
        modifier.width(width.dp).height(height.dp)
            .graphicsLayer { translationY=dy }
            .clip(RoundedCornerShape(12.dp))
            .then(CompanionUnclaimedTapElement{ui.open("coach")})
            .semantics {
                contentDescription="Abrir guía de ${character.title}"
                role=Role.Button
                onClick {ui.open("coach");true}
            }
    )
}
