package com.huntersystem.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private val missionCut = 12.dp
internal val HunterMissionWindowShape = CutCornerShape(missionCut)

internal fun Modifier.hunterMissionNotificationRim(accent: Color, light: Boolean): Modifier =
    drawWithContent {
        drawContent()
        val inset=1.dp.toPx()
        val w=size.width
        val h=size.height
        if(w<8*inset||h<8*inset)return@drawWithContent
        val cut=minOf(missionCut.toPx(),w/5f,h/5f)
        val base=Path().apply {
            moveTo(cut+inset,inset)
            lineTo(w-cut-inset,inset)
            lineTo(w-inset,cut+inset)
            lineTo(w-inset,h-cut-inset)
            lineTo(w-cut-inset,h-inset)
            lineTo(cut+inset,h-inset)
            lineTo(inset,h-cut-inset)
            lineTo(inset,cut+inset)
            close()
        }
        drawPath(base,accent.copy(alpha=if(light).78f else .85f),style=Stroke(1.dp.toPx()))
        val arm=minOf(33.dp.toPx(),w/3f,h/3f)
        fun corner(x:Float,y:Float,sx:Float,sy:Float){
            fun p(dx:Float,dy:Float)=Offset(x+sx*dx,y+sy*dy)
            val outer=Path().apply{
                val points=listOf(p(arm,inset),p(cut+inset,inset),p(inset,cut+inset),p(inset,arm))
                moveTo(points.first().x,points.first().y)
                points.drop(1).forEach{lineTo(it.x,it.y)}
            }
            val edge=3.8.dp.toPx()
            val inner=Path().apply{
                val points=listOf(p(arm*.74f,edge),p(cut+edge,edge),p(edge,cut+edge),p(edge,arm*.74f))
                moveTo(points.first().x,points.first().y)
                points.drop(1).forEach{lineTo(it.x,it.y)}
            }
            drawPath(outer,accent,style=Stroke(1.6.dp.toPx()))
            drawPath(inner,accent.copy(alpha=if(light).38f else .52f),style=Stroke(.85.dp.toPx()))
        }
        corner(0f,0f,1f,1f)
        corner(w,0f,-1f,1f)
        corner(0f,h,1f,-1f)
        corner(w,h,-1f,-1f)
    }

@Composable
internal fun HunterMissionStatus(label: String, warning: Boolean) {
    val c=LocalHunter.current
    val shape=RoundedCornerShape(7.dp)
    Box(Modifier.clip(shape).background(c.selected).padding(horizontal=9.dp,vertical=5.dp)) {
        HText(label,size=12,bold=true,color=if(warning)c.text else c.accent)
    }
}

@Composable
internal fun HunterMissionViewButton(exercise: String, onClick: () -> Unit) {
    val c=LocalHunter.current
    val shape=RoundedCornerShape(7.dp)
    Box(Modifier.defaultMinSize(minWidth=54.dp,minHeight=48.dp)
        .clip(shape).background(c.surface).border(1.dp,c.line,shape)
        .clickable(role=Role.Button,onClick=onClick)
        .semantics { contentDescription="Ver $exercise" }
        .padding(horizontal=8.dp),
        contentAlignment=Alignment.Center
    ) { HText("Ver",size=14,bold=true,color=c.accent) }
}

/** Format the programmed sets, never infer them from checkboxes or completed repetitions. */
internal fun hunterMissionDoseLabel(targets: List<Int>, timed: Boolean, perSide: Boolean): String? {
    if(targets.isEmpty() || targets.any{it<=0})return null
    val unit=if(timed)" s" else ""
    val side=if(perSide)" por lado" else ""
    val first=targets.first()
    if(targets.all{it==first})return "${targets.size} × $first$unit$side"
    val grouped=mutableListOf<Pair<Int,Int>>()
    for(target in targets){
        val last=grouped.lastOrNull()
        if(last!=null&&last.first==target)grouped[grouped.lastIndex]=target to (last.second+1)
        else grouped+=target to 1
    }
    return grouped.joinToString(" + "){(target,count)->"$count × $target"}+unit+side
}

/** Brighten the entire control together while pressed, without affecting other primary buttons. */
@Composable
internal fun HunterMissionStartButton(onClick: () -> Unit) {
    val c = LocalHunter.current
    val reduced = LocalMonarchMotion.current.reduced || !android.animation.ValueAnimator.areAnimatorsEnabled()
    val shape = RoundedCornerShape(HunterDesignSystem.Dimensions.cornerButton)
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    var activating by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val lit = pressed || activating
    val fill by animateColorAsState(
        if (lit) lerp(c.accent, Color.White, if (c.isLight) .16f else .25f) else c.accent,
        if (reduced) snap() else tween(if (lit) 60 else 135), label = "guided-start-fill"
    )
    val edge by animateColorAsState(
        if (lit) lerp(c.accent, Color.White, if (c.isLight) .94f else .78f) else lerp(c.accent, Color.Black, if (c.isLight) .24f else .39f),
        if (reduced) snap() else tween(if (lit) 60 else 135), label = "guided-start-edge"
    )
    val sheen by animateColorAsState(
        Color.White.copy(alpha = if (lit) { if (c.isLight) .24f else .15f } else 0f),
        if (reduced) snap() else tween(if (lit) 60 else 135), label = "guided-start-white-sheen"
    )
    Box(Modifier.fillMaxWidth().defaultMinSize(minHeight = HunterDesignSystem.Dimensions.touchTarget)
        .clip(shape).background(fill)
        .background(Brush.verticalGradient(0f to sheen, .7f to Color.Transparent))
        .border(2.dp, edge, shape)
        .clickable(interactionSource = interactions, indication = LocalIndication.current, role = Role.Button) {
            if (!activating) {
                activating = true
                if (reduced) onClick() else scope.launch {
                    delay(105)
                    onClick()
                }
            }
        }
        .padding(horizontal = 16.dp, vertical = 11.dp), contentAlignment = Alignment.Center
    ) {
        HText("▶  INICIAR SESIÓN GUIADA", size = 16, bold = true, color = c.onAccent)
    }
}
