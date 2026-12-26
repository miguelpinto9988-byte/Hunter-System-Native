package com.huntersystem.app

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Navegación Monarca V42.2. Capa de presentación, sin rutas de red ni nuevos estados persistidos. */
data class MonarchDestination(val id:String,val title:String)
object MonarchNavigation {
    val tabs=listOf(
        MonarchDestination("home","Panel"),
        MonarchDestination("plan","Misiones"),
        MonarchDestination("routines","Rutinas"),
        MonarchDestination("book","Ejercicios")
    )
    val routes=tabs.map{it.id}.toSet()+setOf("objectives","stats")
    fun activeTab(route:String):String=if(route in setOf("objectives","stats"))"home" else route
    fun index(route:String):Int=tabs.indexOfFirst{it.id==activeTab(route)}.coerceAtLeast(0)
}

/**
 * Pantalla de carga 100% nativa. Sustituye la composición de arranque Monarca V42
 * por la ilustración animada aprobada; conserva la vía de recuperación al fallar.
 * La barra es indeterminada y no representa un porcentaje.
 */
@Composable
fun MonarchBootScreen(error:String?,animate:Boolean=true,retry:()->Unit){
    Box(Modifier.fillMaxSize().background(Color(0xFF06091A))){
        HunterAnimatedBootArtwork(
            Modifier.fillMaxSize().semantics {
                contentDescription = "Hunter System, Sistema Monarca. " +
                    if(error == null) "Preparando datos locales" else "Error al iniciar"
                if(error == null) progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
            },
            animate=animate,
            showIndicator=error==null
        )
        if(error != null) {
            Column(
                Modifier.align(Alignment.BottomCenter)
                    .systemBarsPadding().padding(start=26.dp,end=26.dp,bottom=30.dp)
                    .fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(Color(0xF2111627))
                    .monarchOutline(RoundedCornerShape(18.dp))
                    .padding(20.dp),
                horizontalAlignment=Alignment.CenterHorizontally,
                verticalArrangement=Arrangement.spacedBy(12.dp)
            ){
                Text("NO SE PUDO INICIAR",color=Color(0xFFF3B0B8),
                    fontFamily=Barlow,fontWeight=FontWeight.Bold,fontSize=17.sp)
                Text(error,color=Color(0xFFE8F1FF),fontFamily=Barlow,fontSize=15.sp)
                Button(onClick=retry,colors=ButtonDefaults.buttonColors(
                    containerColor=Color(0xFF25C8FF),contentColor=Color(0xFF080D19))){
                    Text("Reintentar",fontFamily=Barlow,fontWeight=FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun MonarchNavItem(
 destination:MonarchDestination,selected:Boolean,horizontalLabel:Boolean=false,onSelect:()->Unit
){
 val c=LocalHunter.current
 val tint by animateColorAsState(
     if(selected)c.accent else c.muted,
     animationSpec=if(LocalMonarchMotion.current.reduced)snap() else tween(180),
     label="nav-tint")
 val shape=RoundedCornerShape(12.dp)
 val interaction=remember{MutableInteractionSource()}
 val pressed by interaction.collectIsPressedAsState()
 val item=Modifier
     .clip(shape)
     .background(if(selected)c.selected else Color.Transparent)
     .then(if(pressed)Modifier.border(1.dp,tint.copy(alpha=.55f),shape)else Modifier)
     .semantics(mergeDescendants=true){
         contentDescription=destination.title+(if(selected)", seleccionada" else "")
         this.selected=selected
     }
     .clickable(interactionSource=interaction,indication=LocalIndication.current,
       role=Role.Tab,onClick=onSelect)
 if(horizontalLabel){
     Row(item.fillMaxSize().padding(horizontal=10.dp),
         verticalAlignment=Alignment.CenterVertically,
         horizontalArrangement=Arrangement.spacedBy(8.dp)){
         FitnessIcon(destination.id,Modifier.size(22.dp),tint)
         HText(destination.title,size=13,bold=selected,color=tint,maxLines=1)
     }
 }else Column(item.fillMaxWidth().fillMaxHeight().padding(vertical=5.dp),
     horizontalAlignment=Alignment.CenterHorizontally,
     verticalArrangement=Arrangement.spacedBy(4.dp,Alignment.CenterVertically)){
     FitnessIcon(destination.id,Modifier.size(23.dp),tint)
     HText(destination.title,size=11,bold=selected,color=tint,maxLines=1)
 }
}

/** Barra inferior compacta. Respeta gesto de navegación Android y borde de ventana. */
@Composable
fun MonarchBottomNavigation(ui:NativeUi){
    val c=LocalHunter.current
    Row(Modifier.fillMaxWidth()
        .background(c.panel)
        .border(.8.dp,c.line.copy(alpha=.68f))
        .navigationBarsPadding().heightIn(min=67.dp).padding(horizontal=8.dp,vertical=5.dp),
        verticalAlignment=Alignment.CenterVertically,
        horizontalArrangement=Arrangement.spacedBy(3.dp)){
        for(destination in MonarchNavigation.tabs){
            Box(Modifier.weight(1f).height(57.dp)){
                MonarchNavItem(destination,
                    selected=MonarchNavigation.activeTab(ui.tab)==destination.id,
                    onSelect={if(ui.tab!=destination.id)ui.go(destination.id)})
            }
        }
    }
}

/**
 * Fixed start rail for both horizontal phones and tablets.
 * A short viewport can scroll the rail without scrolling the active destination.
 */
@Composable
internal fun MonarchSideNavigation(ui:NativeUi,wide:Boolean){
    val c=LocalHunter.current
    BoxWithConstraints(Modifier.width(if(wide)128.dp else 74.dp).fillMaxHeight()
        .background(c.panel).border(.8.dp,c.line.copy(alpha=.68f))
        .testTag("hunter-side-navigation")) {
      val logoHeight=if(wide)47.dp else 41.dp
      val itemHeight=if(wide)53.dp else 50.dp
      val requiredHeight=logoHeight + itemHeight * MonarchNavigation.tabs.size + 4.dp * (MonarchNavigation.tabs.size+2)
      val arrangement=if(maxHeight >= requiredHeight) Arrangement.SpaceEvenly else Arrangement.spacedBy(4.dp)
      Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState())
          .padding(horizontal=5.dp,vertical=6.dp),
        verticalArrangement=arrangement,
        horizontalAlignment=Alignment.CenterHorizontally){
        Image(
            painterResource(R.drawable.launcher_sello_ascenso),
            contentDescription=null,
            modifier=Modifier.padding(vertical=4.dp).size(if(wide)39.dp else 33.dp)
                .clip(RoundedCornerShape(9.dp))
        )
        for(destination in MonarchNavigation.tabs){
            Box(Modifier.fillMaxWidth().height(if(wide)53.dp else 50.dp)
                .testTag("hunter-side-${destination.id}")){
                MonarchNavItem(destination,
                    selected=MonarchNavigation.activeTab(ui.tab)==destination.id,
                    horizontalLabel=wide,
                    onSelect={if(ui.tab!=destination.id)ui.go(destination.id)})
            }
        }
      }
    }
}

/** Transiciones breves; AnimatedContent conserva la identidad de la ruta y evita parpadeos. */
@Composable
fun MonarchScreenTransition(
    destination:String,
    modifier:Modifier=Modifier,
    content:@Composable (String)->Unit
){
    val motion=LocalMonarchMotion.current
    AnimatedContent(
        targetState=destination,
        modifier=modifier,
        transitionSpec={
            if(motion.reduced) EnterTransition.None togetherWith ExitTransition.None
            else {
            val direction=if(MonarchNavigation.index(targetState)>=MonarchNavigation.index(initialState))1 else -1
            (fadeIn(tween(180))+slideInHorizontally(
                animationSpec=tween(210,easing=FastOutSlowInEasing),
                initialOffsetX={width->direction*(width/12)}
            )) togetherWith
            (fadeOut(tween(100))+slideOutHorizontally(
                animationSpec=tween(160),
                targetOffsetX={width->-direction*(width/12)}
            ))
            }
        },label="monarch-route"
    ){page->content(page)}
}

/** La recuperación mantiene el archivo defectuoso intacto hasta que se importa una copia válida. */
@Composable
fun MonarchRecoveryScreen(ui:NativeUi,reason:String){
    val c=LocalHunter.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
        .padding(horizontal=20.dp,vertical=28.dp),
        verticalArrangement=Arrangement.spacedBy(20.dp)){
        Eyebrow("PROTECCIÓN DE DATOS · LOCAL")
        Heading("Recuperar tu perfil",size=32)
        HPanel{
            HText("No se pudo leer el archivo de guardado.",size=20,bold=true)
            HText(reason,size=16,color=c.muted)
            HText("Tus datos no se borrarán. Selecciona una copia de seguridad para validarla antes de restaurar.",
                size=15,color=c.muted)
            HButton("Elegir copia de seguridad",Modifier.fillMaxWidth(),primary=true){
                ui.import()
            }
        }
    }
}
