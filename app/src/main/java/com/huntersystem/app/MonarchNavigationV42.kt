package com.huntersystem.app

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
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

/**
 * Iconografía exclusiva de las barras: preserva los símbolos aprobados de Hunter,
 * con mosaico y mancuerna sólidos y redondeados para darles presencia al tamaño de navegación.
 */
@Composable
private fun MonarchNavGlyph(destination:MonarchDestination,modifier:Modifier,tint:Color){
    when(destination.id){
        "home"->Canvas(modifier){
            val unit=minOf(size.width,size.height)/32f
            translate((size.width-32f*unit)/2f,(size.height-32f*unit)/2f){
                scale(unit,unit,pivot=Offset.Zero){
                    for(x in listOf(3f,17f)) for(y in listOf(3f,17f)){
                        drawRoundRect(tint,topLeft=Offset(x,y),size=Size(12f,12f),
                            cornerRadius=CornerRadius(2.5f))
                    }
                }
            }
        }
        "book"->Canvas(modifier){
            val unit=minOf(size.width,size.height)/32f
            translate((size.width-32f*unit)/2f,(size.height-32f*unit)/2f){
                scale(unit,unit,pivot=Offset.Zero){
                    drawRoundRect(tint,topLeft=Offset(2f,12f),size=Size(4f,8f),
                        cornerRadius=CornerRadius(1.4f))
                    drawRoundRect(tint,topLeft=Offset(26f,12f),size=Size(4f,8f),
                        cornerRadius=CornerRadius(1.4f))
                    drawRoundRect(tint,topLeft=Offset(10f,13.8f),size=Size(12f,4.4f),
                        cornerRadius=CornerRadius(1f))
                    for(x in listOf(5f,20f)){
                        drawRoundRect(tint,topLeft=Offset(x,6f),size=Size(7f,20f),
                            cornerRadius=CornerRadius(2.5f))
                    }
                }
            }
        }
        else->FitnessIcon(destination.id,modifier,tint)
    }
}

/** Sello auténtico del lanzador: conserva sus píxeles y elimina únicamente el fondo exterior. */
@Composable
private fun MonarchNavigationCrest(modifier:Modifier){
    val seal=ImageBitmap.imageResource(R.drawable.launcher_sello_ascenso)
    // Coordenadas de la imagen original de 512 x 512. Se recortan las dos siluetas
    // del sello (estrella y escudo) para evitar pintar el fondo azul cuadrado.
    val clip=remember{
        Path().apply {
            moveTo(256f,115f)
            lineTo(264f,141f)
            lineTo(288f,151f)
            lineTo(264f,160f)
            lineTo(256f,184f)
            lineTo(248f,160f)
            lineTo(224f,151f)
            lineTo(248f,141f)
            close()
            moveTo(145f,151f)
            lineTo(208f,185f)
            lineTo(212f,223f)
            lineTo(256f,187f)
            lineTo(300f,223f)
            lineTo(304f,185f)
            lineTo(367f,151f)
            lineTo(354f,312f)
            lineTo(256f,385f)
            lineTo(158f,312f)
            close()
        }
    }
    Canvas(modifier){
        val factor=minOf(size.width/224f,size.height/272f)
        translate((size.width-224f*factor)/2f-144f*factor,
            (size.height-272f*factor)/2f-114f*factor){
            scale(factor,factor,pivot=Offset.Zero){
                clipPath(clip){drawImage(seal)}
            }
        }
    }
}

@Composable
private fun MonarchNavIndicator(selected:Boolean,tint:Color,width:Int){
    // Se reserva el mismo espacio en todos los destinos: no saltan al cambiar de pestaña.
    Box(Modifier.width(width.dp).height(3.dp).clip(CircleShape)
        .background(if(selected)tint else Color.Transparent))
}

@Composable
private fun MonarchNavItem(
 destination:MonarchDestination,selected:Boolean,horizontalLabel:Boolean=false,onSelect:()->Unit
){
 val c=LocalHunter.current
 val tint by animateColorAsState(
     if(selected)c.accent else if(c.isLight)c.text else c.muted,
     animationSpec=if(LocalMonarchMotion.current.reduced)snap() else tween(180),
     label="nav-tint")
 val item=Modifier
     .hunterTutorialAnchor("nav-${destination.id}")
     .clip(RoundedCornerShape(10.dp))
     .semantics(mergeDescendants=true){
         contentDescription=destination.title+(if(selected)", seleccionada" else "")
         this.selected=selected
     }
     .clickable(role=Role.Tab,onClick=onSelect)
 if(horizontalLabel){
     Row(item.fillMaxSize().padding(horizontal=9.dp),
         verticalAlignment=Alignment.CenterVertically,
         horizontalArrangement=Arrangement.spacedBy(9.dp)){
         MonarchNavGlyph(destination,Modifier.size(28.dp),tint)
         Column(horizontalAlignment=Alignment.CenterHorizontally,
             verticalArrangement=Arrangement.spacedBy(2.dp)){
             HText(destination.title,size=13,bold=selected,color=tint,maxLines=1)
             MonarchNavIndicator(selected,tint,24)
         }
     }
 }else Column(item.fillMaxWidth().heightIn(min=57.dp).padding(vertical=3.dp),
     horizontalAlignment=Alignment.CenterHorizontally,
     verticalArrangement=Arrangement.spacedBy(2.dp,Alignment.CenterVertically)){
     MonarchNavGlyph(destination,Modifier.size(28.dp),tint)
     HText(destination.title,size=12,bold=selected,color=tint,maxLines=1)
     MonarchNavIndicator(selected,tint,26)
 }
}

/** Barra inferior compacta. Respeta gesto de navegación Android y borde de ventana. */
@Composable
fun MonarchBottomNavigation(ui:NativeUi){
    val c=LocalHunter.current
    Column(Modifier.fillMaxWidth().background(c.bg)){
        Box(Modifier.fillMaxWidth().height(.8.dp).background(c.line.copy(alpha=.68f)))
        Row(Modifier.fillMaxWidth().navigationBarsPadding().heightIn(min=66.dp)
            .padding(horizontal=8.dp,vertical=4.dp),
            verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(3.dp)){
            for(destination in MonarchNavigation.tabs){
                Box(Modifier.weight(1f)){
                    MonarchNavItem(destination,
                        selected=MonarchNavigation.activeTab(ui.tab)==destination.id,
                        onSelect={if(ui.tab!=destination.id)ui.go(destination.id)})
                }
            }
        }
    }
}

/**
 * Barra lateral de inicio para teléfonos horizontales y tabletas.
 * En altura normal distribuye el sello y las cuatro rutas a intervalos iguales;
 * conserva el desplazamiento independiente para las ventanas excepcionalmente bajas.
 */
@Composable
internal fun MonarchSideNavigation(ui:NativeUi,wide:Boolean){
    val c=LocalHunter.current
    BoxWithConstraints(Modifier.width(if(wide)128.dp else 74.dp).fillMaxHeight()
        .background(c.bg).testTag("hunter-side-navigation")){
        val viewportHeight=maxHeight
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .heightIn(min=viewportHeight).padding(horizontal=4.dp,vertical=10.dp),
            verticalArrangement=Arrangement.SpaceEvenly,
            horizontalAlignment=Alignment.CenterHorizontally){
            Box(Modifier.fillMaxWidth().height(if(wide)62.dp else 57.dp),
                contentAlignment=Alignment.Center){
                MonarchNavigationCrest(Modifier.size(if(wide)44.dp else 36.dp))
            }
            for(destination in MonarchNavigation.tabs){
                Box(Modifier.fillMaxWidth().heightIn(min=if(wide)62.dp else 57.dp)
                    .then(if(wide)Modifier.height(62.dp) else Modifier)
                    .testTag("hunter-side-${destination.id}"),
                    contentAlignment=Alignment.Center){
                    MonarchNavItem(destination,
                        selected=MonarchNavigation.activeTab(ui.tab)==destination.id,
                        horizontalLabel=wide,
                        onSelect={if(ui.tab!=destination.id)ui.go(destination.id)})
                }
            }
        }
        Box(Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(.8.dp)
            .background(c.line.copy(alpha=.68f)))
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
