package com.huntersystem.app

import android.graphics.BitmapFactory
import android.graphics.Rect
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import org.json.JSONObject
import com.huntersystem.app.planning.RoutineDurationPolicy

private const val profileArt = "profile-monarca/"
private val profileHeaderGlyphs = listOf(HunterApprovedGlyph.PROFILE, HunterApprovedGlyph.EXERCISES, HunterApprovedGlyph.VIEW, HunterApprovedGlyph.MISSIONS)
private val profileHeaderSubtitles = listOf("Registra tus datos básicos.", "Define cómo quieres entrenar.", "Elige la apariencia de tu perfil.", "Confirma los datos antes de entrar.")
private val titles = listOf("Identidad del cazador", "Entrenamiento", "Personalización",
    "Activación del sistema", "Sistema activado")
private val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
private val categories = listOf("Tren superior", "Tren central", "Tren inferior", "Movilidad", "Cardio", "Descanso")
internal val selectableWeekCategories = listOf(0, 1, 2, 5)
internal fun nextSelectableWeekCategory(current: Int): Int =
    selectableWeekCategories[(selectableWeekCategories.indexOf(current) + 1) % selectableWeekCategories.size]
private val categoryColors = listOf(0xFF258FE6, 0xFF9A68F2, 0xFF34BC91, 0xFF168887, 0xFFD8732D, 0xFF62738B).map(::Color)
private val gearChoices = listOf("body" to "Peso corporal / sin equipo") + materials +
    listOf("db" to "Mancuernas", "gym" to "Gimnasio")
private val companions = listOf("knight" to "${profileArt}igris.webp", "insect" to "${profileArt}beru.webp",
    "bear" to "${profileArt}tank.webp", "tusk" to "ui33/companion-tusk.webp",
    "warrior" to "${profileArt}iron.webp", "scientist" to "ui33/companion-dokja.webp")
private val companionDisplayNames = mapOf("knight" to "Igris", "insect" to "Beru", "bear" to "Tank",
    "warrior" to "Iron", "tusk" to "Tusk", "scientist" to "Dokja")
private val scenes = listOf("templo-del-ocaso" to "Ruinas arcanas", "biblioteca-lunar" to "Niebla violeta",
    "trono-volcanico" to "Obsidiana", "reino-de-las-nubes" to "Aurora dorada", "jardin-sagrado" to "Bosque ancestral")
private val gender = listOf("male" to "Masculino", "female" to "Femenino", "unspecified" to "No especificado")
private val levels = listOf("basic" to "Básico", "intermediate" to "Intermedio", "advanced" to "Avanzado")
private val modes = listOf("challenges" to "Misiones diarias", "routines" to "Rutinas")
private val formats = listOf("rounds" to "Por rondas", "exercise" to "Por ejercicios")
private val themes = listOf("light" to "Blanco", "dark" to "Negro")
private val rests = listOf(30, 60, 90).map { "$it" to "$it segundos" }
private val times = RoutineDurationPolicy.supported.map { "$it" to "$it minutos" }
private val missions = (1..7).map { "$it" to if (it == 1) "1 misión" else "$it misiones" }

private class ProfilePalette(val dark:Boolean, accent:String?=null) {
    private val colors=HunterColors(HunterAppearanceV43.tokens(if(dark)"dark" else "light","eclipse",accent))
    val top=colors.panel
    val bottom=colors.bg
    val card=colors.surface
    val ink=colors.text
    val muted=colors.muted
    val line=colors.line
    val highlight=colors.accent
    val onAccent=colors.onAccent
}
private val LocalProfilePalette=staticCompositionLocalOf{ProfilePalette(false)}
private val LocalProfileFieldScroll = staticCompositionLocalOf<ScrollState?> { null }
private val LocalProfileExpandedPicker = staticCompositionLocalOf<MutableState<String?>> { error("Selector fuera del perfil") }

@Composable
private fun profileFieldVisibility(): Modifier {
    val scroll = LocalProfileFieldScroll.current ?: return Modifier
    val view = LocalView.current
    val margin = with(LocalDensity.current) { 12.dp.toPx() }
    var focused by remember { mutableStateOf(false) }
    val placement = remember { arrayOfNulls<LayoutCoordinates>(1) }
    LaunchedEffect(focused, scroll, view) {
        if (!focused) return@LaunchedEffect
        val density = view.resources.displayMetrics.density
        val location = IntArray(2)
        repeat(16) {
            delay(110)
            val coordinates = placement[0]?.takeIf { it.isAttached } ?: return@repeat
            val visible = Rect().also(view::getWindowVisibleDisplayFrame)
            if (view.height - visible.height() < (80 * density)) return@repeat
            view.getLocationOnScreen(location)
            val fieldBottom = location[1] + coordinates.positionInRoot().y + coordinates.size.height
            val overlap = fieldBottom + margin - visible.bottom
            if (overlap > 1f) scroll.scrollBy(overlap)
        }
    }
    return Modifier
        .onGloballyPositioned { placement[0] = it }
        .onFocusChanged { focused = it.hasFocus }
}

@Composable
internal fun ComposeHunterProfile(ui: NativeUi, registration: ProfileRegistration,
    overlayOpen: Boolean, onSupplement: (String,String,String) -> Unit) {
    val initial = remember(registration) { registration.initialData() }
    var draftJson by rememberSaveable {
        mutableStateOf(obj("fields" to initial.o("fields"), "gear" to initial.o("gear"), "week" to initial.a("week")).toString())
    }
    val draft = remember(draftJson) { JSONObject(draftJson) }
    val fields = draft.o("fields")
    val gear = draft.o("gear")
    val week = draft.a("week")
    val accessories = registration.accessoryOptions(when {
        gear.b("gym") -> "gym"
        gear.b("db") -> "db"
        else -> "body"
    })
    val expandedPicker=remember { mutableStateOf<String?>(null) }
    fun field(id: String, value: String) {
        if(id=="trainingMode")expandedPicker.value=null
        draftJson = JSONObject(draftJson).apply { getJSONObject("fields").put(id, value) }.toString()
    }
    fun equipment(id: String, enabled: Boolean) {
        draftJson = JSONObject(draftJson).apply { getJSONObject("gear").put(id, enabled) }.toString()
    }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val editing = rememberSaveable { registration.editing }
    LaunchedEffect(step,editing,fields.s("companionCharacter"),fields.s("theme"),fields.s("lightAccent"),fields.s("trainingMode"),fields.s("name")){
        ui.tutorial.profileStage(step,editing,fields.s("companionCharacter"),
            fields.s("theme","dark"),fields.s("lightAccent"),fields.s("trainingMode","challenges"),fields.s("name"))
    }
    var confirmed by rememberSaveable { mutableStateOf(false) }
    var issue by rememberSaveable { mutableStateOf("") }
    val saveScope=rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    fun navigate(target: Int) { expandedPicker.value=null; step = target; confirmed = false; issue = "" }
    fun back() = when {
        saving -> Unit
        expandedPicker.value!=null -> { expandedPicker.value=null }
        step == 4 -> ui.profileSaved()
        step > 0 -> navigate(step - 1)
        editing -> ui.closeProfile()
        else -> Unit
    }
    BackHandler(enabled = !overlayOpen) { back() }

    val palette = ProfilePalette(fields.s("theme") == "dark",fields.s("lightAccent"))
    CompositionLocalProvider(LocalProfilePalette provides palette,LocalProfileExpandedPicker provides expandedPicker) {
        Box(Modifier.fillMaxSize().background(palette.bottom).hunterShardBackground(light=!palette.dark,accent=HunterColors(HunterAppearanceV43.tokens(fields.s("theme"),"eclipse",fields.s("lightAccent"))).outlineAccent),contentAlignment=Alignment.TopCenter) {
            val landscape=LocalHunterLandscape.current
            val titleSize=if(landscape)24 else 22
            Column(Modifier.widthIn(max=if(landscape)1120.dp else 680.dp).fillMaxSize()
                .padding(horizontal=if(landscape)18.dp else 14.dp)) {
                Row(Modifier.fillMaxWidth().padding(vertical=8.dp),
                    horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=Alignment.CenterVertically) {
                    Image(painterResource(R.drawable.startup_emblem),null,Modifier.size(30.dp))
                    HunterWordmark(if(landscape)24.sp else 21.sp,tint=palette.ink)
                    Spacer(Modifier.weight(1f))
                    Text("MONARCA ECLIPSE",color=palette.muted,fontSize=9.sp,fontWeight=FontWeight.Bold)
                }
                key(step) {
                    val fieldsScroll = rememberScrollState()
                    CompositionLocalProvider(LocalProfileFieldScroll provides fieldsScroll) {
                    // Only the scrollable fields avoid the keyboard; the art, panel and footer retain their layout.
                    Column(Modifier.weight(1f).fillMaxWidth().imePadding().verticalScroll(fieldsScroll).padding(top=12.dp,bottom=10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileHeader(step, titleSize)
                        when (step) {
                            0 -> ProfileIdentity(fields, ui.pendingAvatar ?: ui.store.state.s("avatar"), ::field, ui.chooseAvatar)
                            1 -> ProfileTraining(fields, gear, List(7) { week.getInt(it) }, registration, ::field, ::equipment,
                                { day -> draftJson = JSONObject(draftJson).apply {
                                    val days = getJSONArray("week")
                                    days.put(day, nextSelectableWeekCategory(days.getInt(day)))
                                }.toString() }, { onSupplement("health",fields.s("theme"),fields.s("lightAccent")) })
                            2 -> ProfileAppearance(fields,
                                if (editing) rankKey(ui.store.stats().i("level", 1)) else "E", ::field,
                                if (editing) ({ onSupplement("settings",fields.s("theme"),fields.s("lightAccent")) }) else null)
                            3 -> {
                                ProfileNote("Mapa corporal: ${registration.bodyMapCount()} puntos marcados.")
                                ProfileReview(fields, gear, List(7) { week.getInt(it) }, accessories, confirmed) {
                                    if(!saving)confirmed = it
                                }
                            }
                            4 -> Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                                ProfileTitle(if (editing) "Cambios guardados" else "Registro completado", 18)
                            }
                        }
                        if (issue.isNotBlank()) Text(issue, color = if (palette.dark) Color(0xFFFFB7C0) else Color(0xFF972143))
                    }
                    }
                }
                HorizontalDivider(color = palette.line)
                Row(Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (step in 1..3 || step == 0 && editing)
                        FrameAction("ATRÁS", Modifier.weight(.29f), false, !saving, onClick = ::back)
                    val label = when {
                        saving -> "GUARDANDO PERFIL…"
                        step < 3 -> "SIGUIENTE"
                        step == 4 -> "ENTRAR AL SISTEMA"
                        editing -> "GUARDAR CAMBIOS"
                        else -> "ACTIVAR PERFIL"
                    }
                    FrameAction(label, Modifier.weight(.71f), true, !saving && (step != 3 || confirmed)) {
                        when (step) {
                            0 -> {
                                issue = profileIdentityIssue(fields).orEmpty()
                                if (issue.isBlank()) navigate(1)
                            }
                            1 -> navigate(2)
                            2 -> navigate(3)
                            3 -> {
                                if (!saving) {
                                    saving=true
                                    issue=""
                                    val submission=JSONObject(draftJson).put("confirmed", confirmed)
                                    saveScope.launch {
                                        try {
                                            registration.submitWithoutBlocking(submission)
                                            navigate(4)
                                        } catch(e:CancellationException) {
                                            throw e
                                        } catch(e:Exception) {
                                            issue=e.message ?: "No se pudo guardar el perfil."
                                        } finally {
                                            saving=false
                                        }
                                    }
                                }
                            }
                            4 -> ui.profileSaved()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileArt(path: String, modifier: Modifier, scale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center) {
    val context = LocalContext.current
    val image = remember(path, context) {
        runCatching { context.assets.open(path).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
    }
    if (image != null) Image(image, null, modifier, alignment = alignment, contentScale = scale, filterQuality = FilterQuality.High)
}

@Composable
private fun ProfileTitle(text: String, size: Int = 15, modifier: Modifier = Modifier) {
    Text(text, modifier, color = LocalProfilePalette.current.ink, fontSize = size.sp,
        fontFamily = FitnessSans, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
}

@Composable
private fun ProfileHeader(step: Int, titleSize: Int) {
    val p=LocalProfilePalette.current
    if(step !in 0..3) {
        ProfileTitle("SISTEMA ACTIVADO",titleSize,Modifier.fillMaxWidth())
        return
    }
    val short=LocalHunterShortLandscape.current
    val cut=RoundedCornerShape(15.dp)
    val headerHeight = if(short) 94.dp else 114.dp
    val portraitRise = if(short) 9.dp else 12.dp
    // The approved bitmap has a translucent footer in its last 15%.
    // Frame the opaque detail a little larger; keep the crown free above the card.
    val portraitHeight = headerHeight + (if(short) 29.dp else 40.dp)
    BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min=headerHeight).hunterTutorialAnchor("profile-config")) {
        val side=(maxWidth*.43f).coerceIn(110.dp,if(short)171.dp else 210.dp)
        if(maxWidth>=220.dp) {
            Box(Modifier.matchParentSize().clip(cut).background(p.card).border(1.dp,p.line,cut)) {
                ProfileArt("profile-headers/background-${step+1}.webp",Modifier.matchParentSize(),
                    ContentScale.Crop,Alignment.Center)
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(colorStops=arrayOf(
                    0f to p.card, .30f to p.card.copy(alpha=.96f), .59f to p.card.copy(alpha=.66f),
                    1f to p.card.copy(alpha=if(p.dark).22f else .36f)))))
            }
            Box(Modifier.matchParentSize().drawWithContent {
                clipRect(top = -portraitRise.toPx()) { this@drawWithContent.drawContent() }
            }) {
                ProfileArt("profile-headers/character-${step+1}.webp",
                    Modifier.align(Alignment.TopEnd).offset(y = -portraitRise).width(side)
                        .wrapContentHeight(Alignment.Top, unbounded = true).height(portraitHeight),
                    ContentScale.Fit, Alignment.TopEnd)
            }
        } else {
            Box(Modifier.matchParentSize().clip(cut).background(p.card).border(1.dp,p.line,cut))
        }
        Column(Modifier.fillMaxWidth().padding(start=13.dp,top=14.dp,bottom=13.dp,
            end=if(maxWidth>=220.dp)side*.88f else 13.dp),verticalArrangement=Arrangement.spacedBy(4.dp)) {
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically) {
                HunterApprovedIcon(profileHeaderGlyphs[step],Modifier.size(15.dp),p.highlight)
                Text("PASO ${step+1} DE 4",color=p.highlight,fontSize=11.sp,fontWeight=FontWeight.Bold)
            }
            Text(titles[step],color=p.ink,fontFamily=FitnessSans,fontWeight=FontWeight.Bold,fontSize=titleSize.sp,
                lineHeight=(titleSize+4).sp)
            ProfileNote(profileHeaderSubtitles[step])
        }
    }
    Row(Modifier.fillMaxWidth().padding(vertical=2.dp),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
        repeat(4) { n ->
            Box(Modifier.weight(1f).height(3.dp).clip(CircleShape)
                .background(if(n==step)p.highlight else if(n<step)p.highlight.copy(alpha=.30f) else p.line.copy(alpha=.45f)))
        }
    }
}

@Composable
private fun FrameAction(label: String, modifier: Modifier, primary: Boolean, enabled: Boolean = true,
    onClick: () -> Unit) {
    val p = LocalProfilePalette.current
    val shape = RoundedCornerShape(11.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val fill = hunterPrimaryActionFill(if(!enabled)p.bottom else if(primary)p.highlight else p.card,
        p.onAccent, primary && enabled && pressed)
    Box(modifier.heightIn(min=48.dp).clip(shape).background(fill).border(1.dp,p.line,shape)
        .clickable(enabled=enabled,interactionSource=interaction,indication=LocalIndication.current,
            role=Role.Button,onClick=onClick).padding(7.dp),
        contentAlignment=Alignment.Center) {
        val tint=if(!enabled)p.muted else if(primary)p.onAccent else p.ink
        if (primary) {
            Text(label, Modifier.fillMaxWidth().padding(horizontal=22.dp), color=tint, fontFamily=FitnessSans,
                fontWeight=FontWeight.Bold, textAlign=TextAlign.Center,fontSize=13.sp)
            HunterApprovedIcon(if(label == "SIGUIENTE") HunterApprovedGlyph.PLAY else HunterApprovedGlyph.RECORD,
                Modifier.align(Alignment.CenterEnd).padding(end=7.dp).size(15.dp),tint)
        } else {
            Row(horizontalArrangement=Arrangement.spacedBy(5.dp),verticalAlignment=Alignment.CenterVertically) {
                HunterApprovedIcon(HunterApprovedGlyph.BACK,Modifier.size(15.dp),tint)
                Text(label,color=tint,fontFamily=FitnessSans,fontWeight=FontWeight.Bold,fontSize=12.sp)
            }
        }
    }
}

@Composable
private fun ProfileModule(title: String, icon: String, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalProfilePalette.current
    Column(Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(13.dp)).background(p.card)
        .border(1.dp, p.line.copy(alpha = .82f), RoundedCornerShape(13.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (title.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ProfilePanelIcon(icon)
            Text(title,color=p.ink,fontFamily=FitnessSans,fontWeight=FontWeight.Bold,fontSize=15.sp)
        }
        content()
    }
}

@Composable
private fun ProfileColumns(minCell: Int = 120, cells: List<@Composable () -> Unit>) {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(1f)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth >= (minCell * cells.size * fontScale + 6 * (cells.size - 1)).dp) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                cells.forEach { cell -> Box(Modifier.weight(1f)) { cell() } }
            }
        } else {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                cells.forEach { cell -> cell() }
            }
        }
    }
}

@Composable
private fun ProfileCompactPicker(title: String, options: List<Pair<String, String>>, value: String,
    icon: String, optionFamily: String? = null, disabled:Set<String> = emptySet(), select: (String) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        val inlineTitle = optionFamily in setOf("minutes", "rest", "organization", "missions")
        if (!inlineTitle) ProfileNote(title)
        val optionIcons = optionFamily?.let { family ->
            options.map { (id,_) -> profileStepTwoIcon(family,id) }
        }.orEmpty()
        ProfilePicker(title,options,value,icon,Modifier.fillMaxWidth(),optionIcons=optionIcons,inlineTitle=inlineTitle,disabled=disabled,select=select)
    }
}

@Composable
private fun ProfilePanelIcon(icon:String) {
    val glyph=when(icon) {
        "person","camera"->HunterApprovedGlyph.PROFILE
        "dumbbell","weight","gym"->HunterApprovedGlyph.EXERCISES
        "calendar"->HunterApprovedGlyph.ROUTINES
        "flag","check"->HunterApprovedGlyph.MISSIONS
        "bars"->HunterApprovedGlyph.PROGRESS
        "heart","pen"->HunterApprovedGlyph.GOALS
        "frame","shield"->HunterApprovedGlyph.FILTERS
        "clock"->HunterApprovedGlyph.CLOCK
        else->null
    }
    if(glyph==null)ProfileGlyph(icon)
    else HunterApprovedIcon(glyph,Modifier.size(18.dp),LocalProfilePalette.current.highlight)
}

@Composable
private fun ProfileChoice(label: String, modifier: Modifier = Modifier, selected: Boolean = false,
    icon: String? = null, onClick: () -> Unit) {
    val p = LocalProfilePalette.current
    val shape = RoundedCornerShape(7.dp)
    Column(modifier.heightIn(min = 48.dp).clip(shape).background(if (selected) p.highlight.copy(alpha = .13f) else p.top)
        .border(if (selected) 2.dp else 1.dp, if (selected) p.highlight else p.line, shape)
        .selectable(selected, role = Role.Button, onClick = onClick).padding(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        if (icon != null) ProfileStepTwoOrLegacyIcon(icon,p.highlight,20,dark=p.dark)
        Text(label, color = p.ink, fontSize = 11.sp, lineHeight = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ProfileChoices(options: List<Pair<String, String>>, value: String, icons: List<String>,
    select: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEachIndexed { index, (id, label) ->
            ProfileChoice(label, Modifier.weight(1f), value == id, icons.getOrNull(index)) { select(id) }
        }
    }
}

/** The options are measured inside the same field and the profile's existing
 * vertical scroll. Opening a field changes layout, never creates a popup or dialog. */
@Composable
private fun ProfilePicker(title: String, options: List<Pair<String, String>>, value: String, icon: String,
    modifier: Modifier = Modifier, optionIcons: List<String> = emptyList(),
    inlineTitle:Boolean = false, disabled:Set<String> = emptySet(), select: (String) -> Unit) {
    val expandedPicker=LocalProfileExpandedPicker.current
    val open=expandedPicker.value==title
    val p=LocalProfilePalette.current
    val shape=if(open)CutCornerShape(7.dp) else RoundedCornerShape(7.dp)
    val current=options.toMap()[value]?:"Opción guardada"
    BoxWithConstraints(modifier) {
        val fontScale=LocalDensity.current.fontScale.coerceAtLeast(1f)
        val stackedTitle=inlineTitle&&maxWidth<(320*fontScale).dp
        Column(Modifier.fillMaxWidth().clip(shape).background(p.top)
            .border(1.dp,if(open)p.highlight else p.line,shape)
            .then(if(open)Modifier.hunterInlineFieldCorners(p.highlight) else Modifier)
            .testTag("profile-field:$title")){
            val anchorId=when(title){
                "Objetivo principal"->"profile-objective"
                "Tiempo disponible"->"profile-routines-time"
                "Cantidad de misiones"->"profile-mission-count"
                "Descanso"->"profile-rest"
                "Organización"->"profile-organization"
                else->null
            }
            Row(Modifier.fillMaxWidth().heightIn(min=48.dp)
                .then(anchorId?.let{Modifier.hunterTutorialAnchor(it)}?:Modifier)
                .then(if(open)Modifier.background(Brush.horizontalGradient(listOf(p.highlight.copy(alpha=.14f),p.highlight.copy(alpha=.05f)))) else Modifier)
                .testTag("profile-picker:$title")
                .semantics{stateDescription=if(open)"Desplegado" else "Cerrado"}
                .clickable(role=Role.Button){expandedPicker.value=if(open)null else title}
                .padding(start=8.dp,end=HunterInlineIndicatorInset,top=5.dp,bottom=5.dp),verticalAlignment=Alignment.CenterVertically){
                // Open header is an instruction, not a second copy of the selected
                // row. The current value appears exactly once in the checked option.
                if(open){
                    Text(if(inlineTitle)title else "Selecciona una opción",Modifier.weight(1f),
                        color=p.ink,fontSize=13.sp,fontWeight=FontWeight.SemiBold)
                }else{
                    val choiceIndex=options.indexOfFirst{it.first==value}
                    optionIcons.getOrNull(choiceIndex)?.takeIf{it.startsWith("step2:")}?.let{currentIcon->
                        ProfileStepTwoOrLegacyIcon(currentIcon,p.highlight,19,dark=p.dark)
                        Spacer(Modifier.width(6.dp))
                    }
                    if(stackedTitle){
                        Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(2.dp)){
                            Text(title,color=p.ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
                            Text(current,color=p.ink,fontSize=12.sp)
                        }
                        Spacer(Modifier.width(6.dp))
                    }else if(inlineTitle){
                        Text(title,Modifier.weight(1f),color=p.ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
                        Text(current,color=p.ink,fontSize=12.sp,textAlign=TextAlign.End,modifier=Modifier.weight(1f))
                        Spacer(Modifier.width(6.dp))
                    }else Text(current,Modifier.weight(1f),color=p.ink,fontSize=12.sp)
                }
                Box(Modifier.width(HunterInlineIndicatorWidth)
                    .testTag("profile-picker-indicator:$title"),contentAlignment=Alignment.Center){
                    Text(if(open)"▴" else "▾",color=p.muted,fontSize=15.sp)
                }
            }
            if(open){
                HorizontalDivider(color=p.highlight.copy(alpha=.7f),modifier=Modifier.padding(horizontal=7.dp))
                HunterInlineOptions(value,options,disabled,
                    modifier=Modifier.testTag("profile-menu:$title"),
                    leading={id->
                        val index=options.indexOfFirst{it.first==id}
                        ProfileStepTwoOrLegacyIcon(optionIcons.getOrNull(index)?:icon,p.highlight,22,dark=p.dark)
                    },
                    optionTag={id->"profile-option:$title:$id"},
                    ink=p.ink,muted=p.muted,accent=p.highlight,onAccent=p.onAccent,
                    selectedBackground=p.highlight.copy(alpha=.16f),line=p.line,
                    scrollOptions=false,optionTextSize=14,
                    onSelect={id->
                        // Closing does not modify or reset the current selection.
                        if(id !in disabled){expandedPicker.value=null;select(id)}
                    })
            }
        }
    }
}

@Composable
private fun ProfileInput(label: String, placeholder: String, value: String, keyboard: KeyboardType = KeyboardType.Text,
    multiline: Boolean = false, change: (String) -> Unit) {
    val p = LocalProfilePalette.current
    OutlinedTextField(value, change, Modifier.fillMaxWidth().then(profileFieldVisibility()), label = { Text(label, fontSize = 12.sp) },
        placeholder = { Text(placeholder, fontSize = 12.sp) },
        textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
        singleLine = !multiline, minLines = if (multiline) 2 else 1,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = p.highlight, unfocusedBorderColor = p.line,
            focusedTextColor = p.ink, unfocusedTextColor = p.ink, focusedLabelColor = p.highlight,
            unfocusedLabelColor = p.muted, focusedPlaceholderColor = p.muted, unfocusedPlaceholderColor = p.muted),
        shape = RoundedCornerShape(7.dp))
}

@Composable
private fun ProfileIdentityField(label: String, placeholder: String, icon: String, value: String,
    keyboard: KeyboardType = KeyboardType.Text, required: Boolean = false, change: (String) -> Unit) {
    val p = LocalProfilePalette.current
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)) {
        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)) {
            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(3.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(label, color = p.ink, fontFamily = FitnessSans, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (required) Text("*", color = if (p.dark) Color(0xFFFF98A8) else Color(0xFFAC3045), fontSize = 13.sp)
                }
                val shape = RoundedCornerShape(6.dp)
                BasicTextField(value, change, Modifier.fillMaxWidth().then(profileFieldVisibility()).semantics { contentDescription = label },
                    singleLine = true, textStyle = TextStyle(color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboard), cursorBrush = SolidColor(p.highlight),
                    decorationBox = { editor ->
                        Box(Modifier.fillMaxWidth().heightIn(min = 36.dp).clip(shape).background(p.top)
                            .border(1.dp, p.line, shape).padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) Text(placeholder, color = p.muted, fontSize = 12.sp)
                            editor()
                        }
                    })
            }
        }
    }
}

@Composable
private fun ProfileIdentity(fields: JSONObject, photo: String, set: (String, String) -> Unit, pickPhoto: () -> Unit) {
    HunterWindowSections(minimumWidth=525, spacing=8, first = {
    ProfileModule("Datos personales","person") {
    ProfileIdentityField("Nombre del cazador", "Escribe tu nombre", "person", fields.s("name"), required = true) {
        set("name", it.take(40))
    }
    ProfileIdentityField("Edad en años", "Ingresa tu edad", "calendar", fields.s("age"), KeyboardType.Number, true) {
        set("age", it.filter(Char::isDigit))
    }
    ProfileColumns(cells = listOf({
        ProfileIdentityField("Estatura (cm) · Opcional", "Ej. 175", "ruler", fields.s("height"), KeyboardType.Decimal) { set("height", it) }
    }, {
        ProfileIdentityField("Peso (kg) · Opcional", "Ej. 70", "weight", fields.s("weight"), KeyboardType.Decimal) { set("weight", it) }
    }))
    ProfileCompactPicker("Género", gender, fields.s("gender"), "person", optionFamily="gender") { set("gender", it) }
    }
    }, second = {
    ProfileModule("Fotografía del perfil", "camera") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            val avatar = Modifier.size(56.dp).clip(CircleShape).border(1.dp, LocalProfilePalette.current.line, CircleShape)
            if (photo.isBlank()) ProfileArt(profileArt + "avatar.webp", avatar)
            else Avatar(photo, fields.s("name"), avatar)
            Column(Modifier.weight(1f)) {
                Text("Foto de perfil",color=LocalProfilePalette.current.ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
                ProfileNote(if(photo.isBlank())"Foto predeterminada" else "Opcional")
            }
            ProfileChoice("Elegir foto", onClick = pickPhoto)
        }
    }
    })
    ProfileNote("El nombre y la edad son obligatorios. La edad no limita el acceso a los ejercicios.")
}

@Composable
private fun ProfileNote(text: String) {
    Text(text, color = LocalProfilePalette.current.muted, fontSize = 11.sp, lineHeight = 15.sp)
}

@Composable
private fun ProfileGoalField(value: String, change: (String) -> Unit) {
    val p = LocalProfilePalette.current
    val shape = RoundedCornerShape(7.dp)
    val label = "Objetivo personalizado"
    BasicTextField(value, change, Modifier.fillMaxWidth().then(profileFieldVisibility())
        .semantics { contentDescription = label },
        textStyle = TextStyle(color = p.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold),
        cursorBrush = SolidColor(p.highlight), maxLines = 3,
        decorationBox = { editor ->
            Box(Modifier.fillMaxWidth().heightIn(min = 40.dp).clip(shape).background(p.top)
                .border(1.dp, p.line, shape).padding(horizontal = 8.dp, vertical = 6.dp),
                contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(label, color = p.muted, fontSize = 12.sp)
                editor()
            }
        })
}

@Composable
private fun ProfileTraining(fields: JSONObject, gear: JSONObject, week: List<Int>,
    registration: ProfileRegistration, set: (String, String) -> Unit,
    equipment: (String, Boolean) -> Unit, cycleDay: (Int) -> Unit, health: () -> Unit) {
    HunterWindowSections(minimumWidth=610, spacing=8, first = {
    ProfileModule("Nivel y objetivo", "heart") {
        Box(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-difficulty")){
            ProfileChoices(levels, fields.s("difficulty"), emptyList()) { set("difficulty", it) }
        }
        if (fields.s("difficulty") == "advanced") {
            HText("Tu progreso depende de tus registros y encuestas. Puedes superar las marcas de referencia militar.", size = 15)
        }
        Box(Modifier.fillMaxWidth()){
            ProfileCompactPicker("Objetivo principal", objectives.toList(), fields.s("objective"), "heart", optionFamily="objective") { set("objective", it) }
        }
        Box(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-custom-goal")){
            ProfileGoalField(fields.s("finalGoal")) { set("finalGoal", it) }
        }
    }
    ProfileModule("Modalidad y equipo", "dumbbell") {
        Box(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-training-mode")){
            ProfileChoices(modes, fields.s("trainingMode"),
                listOf("step2:checklist","step2:habit")) { set("trainingMode", it) }
        }
        if (fields.s("trainingMode") == "routines") {
            val currentMinutes=fields.s("minutes")
            val quickTimes=(RoutineDurationPolicy.presets+listOfNotNull(currentMinutes.toIntOrNull()))
                .distinct().sorted().map { "$it" to "$it minutos" }
            var customOpen by rememberSaveable { mutableStateOf(false) }
            var customMinutes by rememberSaveable { mutableStateOf(currentMinutes) }
            Box(Modifier.fillMaxWidth()){
                ProfileCompactPicker("Tiempo disponible", quickTimes, currentMinutes, "clock",
                    optionFamily="minutes") { set("minutes",it); customOpen=false }
            }
            Text(if(customOpen)"Ocultar tiempo personalizado" else "+ Tiempo personalizado",
                Modifier.fillMaxWidth().heightIn(min=38.dp).hunterTutorialAnchor("profile-custom-time").clickable(role=Role.Button){
                    customMinutes=currentMinutes
                    customOpen=!customOpen
                }.padding(vertical=8.dp),color=LocalProfilePalette.current.highlight,fontSize=11.sp,fontWeight=FontWeight.Bold)
            if(customOpen){
                ProfileInput("Minutos (10 a 60)","Ej. 37",customMinutes,KeyboardType.Number) {
                    customMinutes=it.filter(Char::isDigit).take(2)
                }
                val valid=customMinutes.toIntOrNull()?.let{it in RoutineDurationPolicy.supported}==true
                if(valid)ProfileChoice("Aplicar tiempo",Modifier.fillMaxWidth()){
                    set("minutes",customMinutes.toInt().toString())
                    customOpen=false
                } else ProfileNote("Elige un número entero entre 10 y 60.")
            }
            // Two compact cards at normal widths; narrow or enlarged-text layouts
            // keep the full-width fields rather than splitting words into fragments.
            ProfileColumns(minCell=255,cells = listOf({
                ProfileCompactPicker("Descanso", rests, fields.s("restSeconds"), "clock", optionFamily="rest") { set("restSeconds", it) }
            }, {
                ProfileCompactPicker("Organización", formats, fields.s("blockMode22"), "cycle", optionFamily="organization") { set("blockMode22", it) }
            }))
            ProfileNote("La cantidad de ejercicios se ajusta al tiempo. El cardio y la movilidad cuentan solo para la duración.")
        } else {
            Box(Modifier.fillMaxWidth()){
                ProfileCompactPicker("Cantidad de misiones", missions, fields.s("dailyMissions"), "flag", optionFamily="missions") { set("dailyMissions", it) }
            }
            ProfileNote("Las misiones pueden incluir actividades ligeras, aprendizaje y descansos.")
        }
    }
    ProfileQuickEquipment(fields,gear,registration,set,equipment)
    }, second = {
    ProfileModule("Planificación semanal", "calendar") {
        val p=LocalProfilePalette.current
        Row(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-week"),horizontalArrangement=Arrangement.spacedBy(2.dp)) {
            week.forEachIndexed { index,group ->
                val color=categoryColors[group]
                Box(Modifier.weight(1f).heightIn(min=48.dp).clickable(role=Role.Button){cycleDay(index)}
                    .semantics { contentDescription="${dayNames[index]}: ${categories[group]}" },
                    contentAlignment=Alignment.Center) {
                    BoxWithConstraints(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
                        Box(Modifier.size(maxWidth.coerceAtMost(40.dp)).clip(CircleShape)
                            .background(color.copy(alpha=.17f)).border(1.dp,color,CircleShape),contentAlignment=Alignment.Center) {
                            Text("LMXJVSD"[index].toString(),color=p.ink,fontWeight=FontWeight.Bold,fontSize=12.sp)
                        }
                    }
                }
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
            val names = mapOf(0 to "Superior", 1 to "Central", 2 to "Inferior", 5 to "Descanso")
            val columns = if (maxWidth >= (250 * scale).dp) 4 else 2
            Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
                selectableWeekCategories.chunked(columns).forEach { group ->
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                        group.forEach { n ->
                            Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(3.dp),
                                verticalAlignment=Alignment.CenterVertically) {
                                Box(Modifier.size(6.dp).background(categoryColors[n],CircleShape))
                                ProfileNote(names.getValue(n))
                            }
                        }
                    }
                }
            }
        }
    }
    ProfileModule("Indicaciones y restricciones","shield") {
        val p=LocalProfilePalette.current
        val active=fields.s("optionalFiltersEnabled","true")=="true"
        Row(Modifier.fillMaxWidth().heightIn(min=48.dp).hunterTutorialAnchor("profile-restrictions")
            .toggleable(value=active,role=Role.Switch,onValueChange={set("optionalFiltersEnabled",it.toString())})
            .semantics { contentDescription="Filtros opcionales" },
            horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
            ProfileStepTwoOrLegacyIcon("step2:filters",p.highlight,17,dark=p.dark)
            Text("Filtros opcionales",Modifier.weight(1f),color=p.ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
            Text(if(active)"ACTIVOS" else "PAUSADOS",color=if(active)p.highlight else p.muted,fontSize=10.sp,fontWeight=FontWeight.Bold)
            Switch(checked=active,onCheckedChange=null)
        }
        ProfileColumns(minCell=220,cells=listOf({
            Box(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-no-impact")){
                ProfileCheck("Evitar saltos e impactos",fields.s("optionalNoImpact")=="true","step2:no-impact",enabled=active){set("optionalNoImpact",it.toString())}
            }
        }, {
            Box(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-no-load")){
                ProfileCheck("Evitar carga externa",fields.s("optionalNoLoad")=="true","step2:no-load",enabled=active){set("optionalNoLoad",it.toString())}
            }
        }))
        ProfileNote("Pausar los filtros opcionales no elimina las restricciones de salud ni las zonas marcadas.")
        HorizontalDivider(color=p.line)
        Box(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-seated")){
            ProfileCheck("Solo ejercicios sentado",registration.healthValues["r_seatedOnly"]=="true","step2:health"){
                registration.healthValues["r_seatedOnly"]=it.toString()
            }
        }
        ProfileRetainedHealth(registration)
        ProfileChoice("Mapa corporal 3D",Modifier.fillMaxWidth().hunterTutorialAnchor("profile-body-map").semantics { contentDescription="Mapa corporal 3D" },icon="step2:health",onClick=health)
    }
    })

}

// Presentation-only grouping: the existing draft keys remain independently selectable.
// A group toggle explicitly selects every listed item; partial selection never invents equipment.
private data class ProfileGearItem(val key:String,val label:String)
private data class ProfileGearGroup(val id:String,val label:String,val description:String,val art:String,val items:List<ProfileGearItem>,val wholeGroup:Boolean=true)

private val profileGymBasic = ProfileGearGroup("gym-basic","Gimnasio básico","Máquinas, poleas, barras y bancos","gym",listOf(
    ProfileGearItem("gym_machine","Máquinas guiadas"),ProfileGearItem("gym_cable","Poleas"),
    ProfileGearItem("gym_barbell","Barras"),ProfileGearItem("gym_bench","Banco")))
private val profileGymCardio = ProfileGearGroup("gym-cardio","Cardio","Bicicleta, remo, elíptica, AirBike y SkiErg","cardio",listOf(
    ProfileGearItem("gym_bike","Bicicleta estática"),ProfileGearItem("gym_rower","Máquina de remo"),
    ProfileGearItem("gym_elliptical","Elíptica"),ProfileGearItem("gym_airbike","Bicicleta de aire"),
    ProfileGearItem("gym_skierg","SkiErg")))
private val profileGymSpecial = ProfileGearGroup("gym-special","Equipo especializado","Smith, rack y barra hexagonal","smith",listOf(
    ProfileGearItem("gym_smith","Máquina Smith"),ProfileGearItem("rack","Rack con seguros"),
    ProfileGearItem("trapbar","Barra hexagonal")))

private fun profileGearGroups(registration:ProfileRegistration, gear:JSONObject, gym:Boolean):List<ProfileGearGroup> {
    val type=if(gym)"gym" else if(gear.b("db"))"db" else "body"
    val available=(materials+registration.accessoryOptions(type)).distinctBy{it.first}.toMap()
    fun items(vararg pairs:Pair<String,String>)=pairs.mapNotNull{(key,label)->
        if(key in available)ProfileGearItem(key,label) else null
    }
    // The active catalog uses trapbar4120 for the same hex bar label.
    // Keep its actual material key and place it where the approved design names it.
    val specialized=profileGymSpecial.items.mapNotNull{item->
        when{
            item.key=="gym_smith"||item.key in available->item
            item.key=="trapbar"&&"trapbar4120" in available->item.copy(key="trapbar4120")
            else->null
        }
    }
    val specializedDescription=if(specialized.size==profileGymSpecial.items.size)profileGymSpecial.description
        else specialized.joinToString(", "){it.label}
    val groups=if(gym)listOf(
        profileGymBasic,profileGymCardio,profileGymSpecial.copy(items=specialized,description=specializedDescription)
    ) else listOf(
        ProfileGearGroup("home","Equipo de casa","Colchoneta, silla, pared y escalón","mat",items(
            "mat" to "Colchoneta","chair" to "Silla estable",
            "wall" to "Pared firme","step" to "Escalón estable")),
        ProfileGearGroup("calisthenics","Calistenia","Barra de dominadas, paralelas y anillas","bar",items(
            "pullbar" to "Barra de dominadas","parallels" to "Paralelas",
            "rings" to "Anillas")),
        ProfileGearGroup("bands","Bandas","Banda elástica y anclaje seguro","band",items(
            "band" to "Banda elástica","anchor" to "Anclaje seguro"))
    )
    val shown=groups.flatMap{it.items}.map{it.key}.toSet()
    val more=available.filterKeys{it !in shown}.map{(key,label)->ProfileGearItem(key,label)}
    // All previous additional materials and skills are still accessible, in one optional group.
    val skills=registration.capabilityOptions.map{(id,label)->ProfileGearItem("cap_$id",label)}
    return groups.filter{it.items.isNotEmpty()}+listOfNotNull(
        more.takeIf{it.isNotEmpty()}?.let{ProfileGearGroup("other-$type","Otros equipos","Equipo adicional que tengas disponible","bench",it,wholeGroup=false)},
        skills.takeIf{it.isNotEmpty()}?.let{ProfileGearGroup("skills","Habilidades de entrenamiento","Marca solo las que ya realizas con control","body",it,wholeGroup=false)}
    )
}

/** Exact rendered item keys, using the same grouping/alias path as the real dialog. */
internal fun profileGearDisplayedKeys(registration:ProfileRegistration,gear:JSONObject,gym:Boolean):List<String> =
    profileGearGroups(registration,gear,gym).flatMap{group->group.items.map{it.key}}

private fun profileGearSelected(gear:JSONObject,key:String):Boolean =
    gear.b(key)||(key in profileGymCardio.items.map{it.key} && gear.b("gym_cardio"))

private fun profileGroupCount(gear:JSONObject, group:ProfileGearGroup)=group.items.count{profileGearSelected(gear,it.key)}

private fun profileChangeGroup(gear:JSONObject,group:ProfileGearGroup,change:(String,Boolean)->Unit) {
    if(!group.wholeGroup)return
    val checked=profileGroupCount(gear,group)==group.items.size
    if(group.id=="gym-cardio")change("gym_cardio",!checked)
    group.items.forEach{change(it.key,!checked)}
    if(!checked&&group.id.startsWith("gym-"))change("gym",true)
}

private fun profileChangeItem(gear:JSONObject,item:ProfileGearItem,change:(String,Boolean)->Unit) {
    val checked=profileGearSelected(gear,item.key)
    // Older profiles with "all cardio" active are displayed as all individual
    // choices. When refining one machine, retain the others and clear the all flag.
    if(item.key in profileGymCardio.items.map{it.key} && gear.b("gym_cardio")){
        profileGymCardio.items.forEach{change(it.key,true)}
        change("gym_cardio",false)
    }
    change(item.key,!checked)
    if(!checked&&item.key.startsWith("gym_"))change("gym",true)
}

@Composable
private fun ProfileGearPicture(art:String,modifier:Modifier=Modifier) {
    ProfileArt("profile-equipment/$art.webp",modifier,ContentScale.Fit)
}

@Composable
private fun ProfileGearMark(checked:Boolean,partial:Boolean=false) {
    val p=LocalProfilePalette.current
    Box(Modifier.size(19.dp).clip(CircleShape)
        .background(if(checked||partial)p.highlight else Color.Transparent)
        .border(1.2.dp,if(checked||partial)p.highlight else p.line,CircleShape),
        contentAlignment=Alignment.Center){
        if(checked||partial)Text(if(partial)"−" else "✓",color=p.onAccent,fontSize=12.sp,fontWeight=FontWeight.Bold)
    }
}

@Composable
private fun ProfileGearTile(key:String,title:String,gear:JSONObject,modifier:Modifier=Modifier,change:(String,Boolean)->Unit) {
    val p=LocalProfilePalette.current
    val active=gear.b(key)
    val shape=RoundedCornerShape(9.dp)
    Column(modifier.heightIn(min=110.dp).clip(shape).background(if(active)p.highlight.copy(alpha=.13f) else p.top)
        .border(if(active)2.dp else 1.dp,if(active)p.highlight else p.line,shape)
        .toggleable(active,role=Role.Checkbox,onValueChange={change(key,it)})
        .semantics { contentDescription=title }.testTag("profile-gear:$key").padding(6.dp),
        horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(3.dp)){
        Box(Modifier.fillMaxWidth().height(58.dp)){
            ProfileEquipmentIcon(key,Modifier.fillMaxSize().padding(5.dp))
            Box(Modifier.align(Alignment.TopEnd)){ProfileGearMark(active)}
        }
        Text(title,color=p.ink,fontSize=11.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center,lineHeight=14.sp)
    }
}

@Composable
private fun ProfileQuickEquipment(fields:JSONObject,gear:JSONObject,registration:ProfileRegistration,
    set:(String,String)->Unit,equipment:(String,Boolean)->Unit){
    val p=LocalProfilePalette.current
    var addWeight by rememberSaveable{mutableStateOf(false)}
    var weightText by rememberSaveable{mutableStateOf("")}
    var detail by rememberSaveable{mutableStateOf<String?>(null)}
    var detailJson by rememberSaveable{mutableStateOf("{}")}
    ProfileModule("Equipo disponible","dumbbell"){
        // Independent flags: a person may train with body weight, dumbbells and gym equipment.
        Row(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-equipment"),horizontalArrangement=Arrangement.spacedBy(5.dp)){
            listOf("body" to "Sin equipo","db" to "Mancuernas","gym" to "Gimnasio").forEach{(id,label)->
                ProfileGearTile(id,label,gear,Modifier.weight(1f),equipment)
            }
        }
        if(gear.b("db")){
            val selected=runCatching { parseDumbbellWeights(fields.s("dumbbellWeights")) }.getOrElse { emptyList() }
            val common=(listOf(2.0,4.0,6.0)+selected).distinct().sorted()
            fun weights(next:List<Double>){set("dumbbellWeights",next.distinct().sorted().joinToString(", "){if(it%1.0==0.0)it.toLong().toString() else it.toString()})}
            ProfileNote("¿Qué pesos tienes? (kg por mancuerna)")
            BoxWithConstraints(Modifier.fillMaxWidth()){
                val scale=LocalDensity.current.fontScale.coerceAtLeast(1f)
                val columns=if(maxWidth>= (320*scale).dp)4 else 3
                val options=common.map{it as Double?}+listOf<Double?>(null)
                Column(verticalArrangement=Arrangement.spacedBy(4.dp)){
                    options.chunked(columns).forEach{row->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(4.dp)){
                            row.forEach{kg->
                                if(kg==null){
                                    ProfileChoice(if(addWeight)"Cancelar" else "+ Otro peso",Modifier.weight(1f),addWeight){
                                        addWeight=!addWeight;weightText=""
                                    }
                                }else{
                                    val active=kg in selected
                                    val label=if(kg%1.0==0.0)"${kg.toLong()} kg" else "$kg kg"
                                    val chip=RoundedCornerShape(7.dp)
                                    Row(Modifier.weight(1f).heightIn(min=44.dp).clip(chip)
                                        .background(if(active)p.highlight.copy(alpha=.13f) else p.top)
                                        .border(if(active)2.dp else 1.dp,if(active)p.highlight else p.line,chip)
                                        .selectable(active,role=Role.Checkbox){weights(if(active)selected-kg else selected+kg)}
                                        .padding(4.dp),verticalAlignment=Alignment.CenterVertically,
                                        horizontalArrangement=Arrangement.Center){
                                        Text(label,color=p.ink,fontWeight=FontWeight.Bold,fontSize=11.sp,textAlign=TextAlign.Center)
                                        if(active){Spacer(Modifier.width(4.dp));Text("✓",color=p.highlight,fontWeight=FontWeight.Bold,fontSize=12.sp)}
                                    }
                                }
                            }
                            repeat(columns-row.size){Spacer(Modifier.weight(1f))}
                        }
                    }
                }
            }
            if(addWeight){
                ProfileInput("Peso por mancuerna (kg)","Ej. 7.5",weightText,KeyboardType.Decimal){weightText=it.take(24)}
                val kg=weightText.replace(',','.').toDoubleOrNull()
                if(kg!=null&&kg.isFinite()&&kg>0)ProfileChoice("Añadir peso",Modifier.fillMaxWidth()){
                    weights(selected+kg);addWeight=false;weightText=""
                }
            }
        }
        if(gear.b("gym")){
            val groups=profileGearGroups(registration,gear,true).take(3)
            groups.forEach{group->
                val count=profileGroupCount(gear,group)
                Row(Modifier.fillMaxWidth().heightIn(min=47.dp).clip(RoundedCornerShape(6.dp))
                    .clickable(role=Role.Checkbox){profileChangeGroup(gear,group,equipment)}
                    .semantics { stateDescription="$count de ${group.items.size}" }
                    .testTag("profile-group:${group.id}").padding(4.dp),
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    ProfileGearMark(count==group.items.size,count in 1 until group.items.size)
                    Column(Modifier.weight(1f)){
                        Text(group.label,color=p.ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
                        ProfileNote(group.description)
                    }
                }
            }
        }
        Text("Personalizar equipo",Modifier.fillMaxWidth().heightIn(min=42.dp).hunterTutorialAnchor("profile-personalize-equipment").clickable(role=Role.Button){
            detailJson=gear.toString();detail="choose"
        }.testTag("profile-personalize-equipment").padding(vertical=9.dp),textAlign=TextAlign.Center,
            color=p.highlight,fontWeight=FontWeight.Bold,fontSize=12.sp)
    }
    detail?.let{screen->
        val staged=JSONObject(detailJson)
        fun change(key:String,value:Boolean){
            detailJson=JSONObject(detailJson).apply{
                put(key,value)
                if(screen=="gym"&&value&&!key.startsWith("cap_")&&key!="moderatePlan")put("gym",true)
            }.toString()
        }
        ProfileGearDialog(screen,staged,registration,::change,{detail=it},{
            val saved=JSONObject(detailJson)
            saved.keys().forEach{key->if(saved.b(key)!=gear.b(key))equipment(key,saved.b(key))}
            detail=null
        },{detail=null})
    }
}

@Composable
private fun ProfileGearDialog(screen:String,gear:JSONObject,registration:ProfileRegistration,
    change:(String,Boolean)->Unit,navigate:(String)->Unit,done:()->Unit,cancel:()->Unit) {
    val p=LocalProfilePalette.current
    val title=when(screen){"home"->"Equipo de casa";"gym"->"Gimnasio";else->"Personalizar equipo"}
    val landscape=LocalHunterLandscape.current
    HunterAtmosphereDialog(onDismissRequest=cancel,properties=DialogProperties(usePlatformDefaultWidth=false)){
        BoxWithConstraints(Modifier.fillMaxWidth().padding(14.dp),contentAlignment=Alignment.Center){
            val height=(maxHeight-116.dp).coerceIn(70.dp,if(landscape)700.dp else 680.dp)
            Column(Modifier.widthIn(max=if(landscape)680.dp else 460.dp).fillMaxWidth()
                .hunterSystemWindowFrame().padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Text("‹",Modifier.size(44.dp).clickable(role=Role.Button){if(screen=="choose")cancel() else navigate("choose")},
                        color=p.highlight,fontSize=28.sp,textAlign=TextAlign.Center)
                    Text(title,Modifier.weight(1f),fontSize=20.sp,fontWeight=FontWeight.Bold,color=p.ink,textAlign=TextAlign.Center)
                    Spacer(Modifier.width(44.dp))
                }
                Column(Modifier.fillMaxWidth().heightIn(max=height).verticalScroll(rememberScrollState()),
                    verticalArrangement=Arrangement.spacedBy(8.dp)){
                    if(screen=="choose"){
                        Text("Elige qué quieres ajustar",Modifier.fillMaxWidth(),textAlign=TextAlign.Center,
                            color=p.ink,fontSize=14.sp)
                        ProfileGearEntry("Sin equipo / Casa","entry-home"){navigate("home")}
                        ProfileGearEntry("Gimnasio","entry-gym"){navigate("gym")}
                    }else{
                        val groups=profileGearGroups(registration,gear,screen=="gym")
                        key(screen){
                            var expanded by rememberSaveable{mutableStateOf<String?>(null)}
                            var additional by rememberSaveable{mutableStateOf(false)}
                            val primary=groups.filter{it.wholeGroup}
                            val secondary=groups.filterNot{it.wholeGroup}
                            primary.forEach{group->ProfileGearGroupCard(group,gear,expanded==group.id,
                                {expanded=if(expanded==group.id)null else group.id},change)}
                            // Las tres fichas aprobadas son las únicas opciones principales.
                            // El material específico, las habilidades y la intensidad siguen
                            // disponibles, sin llenar la pantalla inicial de más tarjetas.
                            val configured=secondary.sumOf{profileGroupCount(gear,it)}
                                +(if(gear.b("moderatePlan"))1 else 0)
                            Row(Modifier.fillMaxWidth().heightIn(min=44.dp).clickable(role=Role.Button){
                                additional=!additional
                            }.semantics{stateDescription=if(additional)"Desplegado" else "Cerrado"}
                                .testTag("profile-equipment-additional").padding(horizontal=8.dp,vertical=5.dp),
                                verticalAlignment=Alignment.CenterVertically){
                                Text("Más opciones",Modifier.weight(1f),color=p.highlight,fontWeight=FontWeight.Bold,fontSize=12.sp)
                                if(configured>0)Text("$configured seleccionadas",color=p.muted,fontSize=11.sp)
                            }
                            if(additional){
                                secondary.forEach{group->ProfileGearGroupCard(group,gear,expanded==group.id,
                                    {expanded=if(expanded==group.id)null else group.id},change)}
                                ProfileCheck("Permitir intensidad moderada en el plan",gear.b("moderatePlan"),"step2:cardio"){change("moderatePlan",it)}
                            }
                        }
                    }
                }
                FrameAction("LISTO",Modifier.fillMaxWidth().testTag("profile-detail-done"),true,onClick=done)
            }
        }
    }
}

@Composable
private fun ProfileGearEntry(title:String,art:String,open:()->Unit){
    val p=LocalProfilePalette.current
    val shape=RoundedCornerShape(12.dp)
    Box(Modifier.fillMaxWidth().heightIn(min=145.dp).aspectRatio(1.85f).clip(shape)
        .background(p.card).border(1.5.dp,p.highlight,shape).clickable(role=Role.Button,onClick=open)
        .testTag(if(art=="entry-home")"profile-entry-home" else "profile-entry-gym")){
        ProfileArt("profile-equipment/$art.webp",Modifier.matchParentSize(),ContentScale.Crop)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(0f to Color.Transparent,.52f to Color.Transparent,1f to Color.Black.copy(alpha=.86f))))
        Text(title,Modifier.align(Alignment.BottomStart).padding(12.dp),color=Color.White,fontSize=18.sp,fontWeight=FontWeight.Bold)
    }
}

@Composable
private fun ProfileGearGroupCard(group:ProfileGearGroup,gear:JSONObject,expanded:Boolean,toggleExpand:()->Unit,
    change:(String,Boolean)->Unit){
    val p=LocalProfilePalette.current
    val count=profileGroupCount(gear,group)
    val all=count==group.items.size
    val shape=RoundedCornerShape(9.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(p.top)
        .border(if(count>0)2.dp else 1.dp,if(count>0)p.highlight else p.line,shape).padding(7.dp),
        verticalArrangement=Arrangement.spacedBy(5.dp)){
        Row(Modifier.fillMaxWidth().heightIn(min=72.dp).clickable(role=Role.Button,onClick=toggleExpand)
            .semantics { stateDescription=if(expanded)"Desplegado" else "Cerrado" }
            .testTag("profile-group-open:${group.id}"),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)){
            ProfileGearPicture(group.art,Modifier.size(65.dp,60.dp))
            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
                Text(group.label,color=p.ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
                ProfileNote(group.description)
                if(!group.wholeGroup || count in 1 until group.items.size)
                    Text("$count/${group.items.size}",color=p.highlight,fontWeight=FontWeight.Bold,fontSize=11.sp)
            }
            // The centered circle selects the entire group. The card itself expands
            // its contents, with accessible expanded state and no redundant arrow.
            if(group.wholeGroup)Box(Modifier.size(44.dp).clickable(role=Role.Checkbox){profileChangeGroup(gear,group,change)}
                .semantics { contentDescription="Seleccionar grupo ${group.label}";stateDescription="$count de ${group.items.size}" }
                .testTag("profile-detail-group:${group.id}"),contentAlignment=Alignment.Center){
                ProfileGearMark(all,count in 1 until group.items.size)
            }
        }
        if(expanded){
            // Compact controls inside one group rather than a separate card per piece.
            group.items.chunked(2).forEach{row->
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                    row.forEach{item->
                        val checked=profileGearSelected(gear,item.key)
                        Row(Modifier.weight(1f).heightIn(min=50.dp).clip(RoundedCornerShape(7.dp))
                            .border(1.dp,if(checked)p.highlight else p.line,RoundedCornerShape(7.dp))
                            .toggleable(checked,role=Role.Checkbox,onValueChange={profileChangeItem(gear,item,change)})
                            .testTag("profile-item:${item.key}").padding(5.dp),
                            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(4.dp)){
                            if(item.key.startsWith("cap_")) {
                                ProfileCapabilityIcon(item.key.removePrefix("cap_"),Modifier.size(26.dp),dark=p.dark)
                            } else {
                                ProfileEquipmentIcon(item.key,Modifier.size(26.dp))
                            }
                            Text(item.label,Modifier.weight(1f),color=p.ink,fontSize=11.sp,lineHeight=14.sp)
                            ProfileGearMark(checked)
                        }
                    }
                    if(row.size==1)Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Do not re-label legacy clinical flags as optional preferences. They remain active when the
 * optional switch is paused. Only profiles already carrying these flags need this review UI.
 */
@Composable
private fun ProfileRetainedHealth(registration: ProfileRegistration) {
    val values=registration.healthValues
    val retained=listOf(
        "r_noImpact" to "Sin saltos ni impactos",
        "r_noLoad" to "Sin mancuernas ni carga externa",
        "r_noFloor" to "Sin ejercicios en el suelo",
        "r_noOverhead" to "Sin movimientos por encima de la cabeza",
        "r_noKnee" to "Restricción de rodilla",
        "r_noWrist" to "Restricción de muñeca",
        "r_noSpine" to "Restricción de columna"
    ).filter { (key,_) -> values[key]=="true" }
    val unlocated=buildList {
        if(values["pain"] in listOf("mild","moderate","strong"))add("Dolor anterior sin punto")
        if(values["acute"]=="true")add("Lesión reciente anterior")
        if(values["special"]=="true")add("Condición especial anterior")
    }
    if(retained.isEmpty() && unlocated.isEmpty() && registration.injuries.isEmpty())return
    var expanded by rememberSaveable { mutableStateOf(false) }
    var confirmation by rememberSaveable { mutableStateOf<String?>(null) }
    ProfileNote("Tu perfil conserva indicaciones de salud anteriores, incluso si pausas los filtros opcionales.")
    ProfileChoice(if(expanded)"Cerrar indicaciones anteriores" else "Revisar indicaciones anteriores",
        Modifier.fillMaxWidth(),icon="step2:health"){
        expanded=!expanded
        confirmation=null
    }
    if(expanded){
        ProfileNote("Si una indicación sigue activa, consérvala o regístrala en el mapa. Revisa las indicaciones de tu profesional.")
        retained.forEach { (key,label) ->
            ProfileNote(label)
            ProfileChoice(if(confirmation==key)"Confirmo que ya no se aplica o está registrada" else "Revisar: "+label,
                Modifier.fillMaxWidth()){
                if(confirmation==key){values[key]="false";confirmation=null}
                else confirmation=key
            }
        }
        if(unlocated.isNotEmpty()){
            ProfileNote(unlocated.joinToString(", "))
            ProfileChoice(if(confirmation=="legacyHealth")"Confirmo que ya no se aplican o están registradas" else "Revisar datos sin punto",
                Modifier.fillMaxWidth()){
                if(confirmation=="legacyHealth"){
                    if(registration.bodyMapPendingCount()==0 && !registration.bodyMapInvalid){
                        values["pain"]="none";values["acute"]="false";values["special"]="false";confirmation=null
                    }
                } else confirmation="legacyHealth"
            }
            if(confirmation=="legacyHealth" && (registration.bodyMapPendingCount()>0 || registration.bodyMapInvalid))
                ProfileNote("Completa o revisa los puntos del mapa antes de confirmar.")
        }
        registration.injuries.toList().forEachIndexed { index,injury ->
            val key="injury-$index"
            val label=profileLegacyInjuryZone(injury)
            ProfileNote("Registro anterior: "+label)
            ProfileChoice(if(confirmation==key)"Confirmo que ya no se aplica o está registrado" else "Revisar registro: "+label,
                Modifier.fillMaxWidth()){
                if(confirmation==key){registration.injuries.remove(injury);confirmation=null}
                else confirmation=key
            }
        }
    }
}

@Composable
private fun ProfileCheck(label: String, checked: Boolean, icon: String?, enabled:Boolean=true, change: (Boolean) -> Unit) {
    val p = LocalProfilePalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(checked, enabled=enabled, role = Role.Checkbox, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Checkbox(checked, onCheckedChange = null, enabled=enabled, colors = CheckboxDefaults.colors(checkedColor = p.highlight, uncheckedColor = p.line))
        if (icon != null) ProfileStepTwoOrLegacyIcon(icon,p.highlight,20,dark=p.dark)
        Text(label, color = if(enabled)p.ink else p.muted, fontSize = 12.sp)
    }
}

@Composable
private fun CardAppearancePicker(
    title: String, options: List<Pair<String, String>>, selected: String, icon: String,
    artwork: (String) -> String, portrait:Boolean, rank:String, onSelect: (String) -> Unit
) {
    var open by rememberSaveable { mutableStateOf(false) }
    var pending by rememberSaveable { mutableStateOf(selected) }
    val p = LocalProfilePalette.current
    val current = options.firstOrNull { it.first == selected }?.second ?: "Opción guardada"
    ProfileModule(title,icon){
        Row(Modifier.fillMaxWidth().heightIn(min=70.dp).clip(RoundedCornerShape(8.dp)).background(p.top)
            .border(1.dp,p.line,RoundedCornerShape(8.dp)).clickable(role=Role.Button){pending=selected;open=true}
            .testTag(if(portrait)"profile-gallery-character" else "profile-gallery-scene").padding(5.dp),
            verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){
            ProfileArt(artwork(selected),Modifier.width(98.dp).height(67.dp).clip(RoundedCornerShape(5.dp)),
                if(portrait)ContentScale.Fit else ContentScale.Crop)
            Column(Modifier.weight(1f)){
                Text(current,color=p.ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
                if(portrait)ProfileNote("Rango $rank")
            }
            Text("›",color=p.highlight,fontSize=22.sp)
        }
    }
    if(open)HunterAtmosphereDialog(onDismissRequest={open=false},properties=DialogProperties(usePlatformDefaultWidth=false)){
        val landscape=LocalHunterLandscape.current
        BoxWithConstraints(Modifier.fillMaxWidth().padding(12.dp),contentAlignment=Alignment.Center){
            val maxContent=(maxHeight-118.dp).coerceIn(80.dp,if(landscape)670.dp else 600.dp)
            Column(Modifier.widthIn(max=if(landscape)680.dp else 460.dp).fillMaxWidth()
                .hunterSystemWindowFrame().padding(11.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                    Column(Modifier.weight(1f)){
                        Text(title,color=p.ink,fontSize=17.sp,fontWeight=FontWeight.Bold)
                        if(portrait)ProfileNote("Rango $rank")
                    }
                    Text("×",Modifier.size(44.dp).clickable(role=Role.Button){open=false},
                        color=p.highlight,fontSize=26.sp,textAlign=TextAlign.Center)
                }
                Column(Modifier.fillMaxWidth().heightIn(max=maxContent).verticalScroll(rememberScrollState()),
                    verticalArrangement=Arrangement.spacedBy(6.dp)){
                    if(portrait)options.chunked(2).forEach{row->
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(6.dp)){
                            row.forEach{(id,label)->
                                val active=id==pending
                                val shape=RoundedCornerShape(9.dp)
                                Column(Modifier.weight(1f).clip(shape).background(p.top)
                                    .border(if(active)2.dp else 1.dp,if(active)p.highlight else p.line,shape)
                                    .selectable(active,role=Role.RadioButton){pending=id}.testTag("profile-character:$id").padding(5.dp),
                                    horizontalAlignment=Alignment.CenterHorizontally){
                                    Box(Modifier.fillMaxWidth().height(84.dp)){
                                        ProfileArt(artwork(id),Modifier.fillMaxSize(),ContentScale.Fit)
                                        Box(Modifier.align(Alignment.TopEnd)){ProfileGearMark(active)}
                                    }
                                    Text(label,color=p.ink,fontSize=12.sp,fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
                                }
                            }
                            if(row.size==1)Spacer(Modifier.weight(1f))
                        }
                    }else options.forEach{(id,label)->
                        val active=id==pending
                        val shape=RoundedCornerShape(9.dp)
                        Box(Modifier.fillMaxWidth().height(82.dp).clip(shape)
                            .border(if(active)2.dp else 1.dp,if(active)p.highlight else p.line,shape)
                            .selectable(active,role=Role.RadioButton){pending=id}.testTag("profile-scene:$id")){
                            ProfileArt(artwork(id),Modifier.matchParentSize(),ContentScale.Crop)
                            Box(Modifier.matchParentSize().background(Brush.horizontalGradient(0f to Color.Black.copy(alpha=.8f),.55f to Color.Transparent)))
                            Text(label,Modifier.align(Alignment.BottomStart).padding(9.dp),
                                color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold)
                            Box(Modifier.align(Alignment.TopEnd).padding(8.dp)){ProfileGearMark(active)}
                        }
                    }
                }
                FrameAction("APLICAR",Modifier.fillMaxWidth(),true,onClick={onSelect(pending);open=false})
            }
        }
    }
}

@Composable
private fun ProfileAppearance(fields: JSONObject, rank: String,
    set: (String, String) -> Unit, settings: (() -> Unit)?) {
    val p = LocalProfilePalette.current
    val figureArt: (String) -> String = { id ->
        hunterEvolutionAssetPath(id, fields.s("gender"), rank)
    }
    val sceneArt: (String) -> String = ::chosenSceneArtwork
    HunterWindowSections(minimumWidth=570, spacing=8, first = {
    ProfileModule("Acompañante del sistema", "person") {
        ProfileNote("Desliza para ver todos los acompañantes.")
        Row(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-companion-picker").horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            companions.forEachIndexed { index, (id, image) ->
                val selected = fields.s("companionCharacter") == id
                val shape = RoundedCornerShape(7.dp)
                Column(Modifier.width(70.dp).clip(shape).background(if(selected)p.highlight.copy(alpha=.13f) else p.bottom)
                    .border(if (selected) 2.dp else 1.dp, if (selected) p.highlight else p.line, shape)
                    .selectable(selected, role = Role.Button) { set("companionCharacter", id) }
                    .semantics { contentDescription = "Acompañante ${index + 1}" }.padding(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    ProfileArt(image, Modifier.size(52.dp))
                    Text(companionDisplayNames.getValue(id),color=p.ink,fontSize=11.sp,fontWeight=FontWeight.Bold)
                }
            }
        }
    }
    ProfileModule("Apariencia", "frame") {
        Box(Modifier.fillMaxWidth().hunterTutorialAnchor("profile-appearance")){
            ProfileChoices(listOf("light" to "Claro", "dark" to "Oscuro"), fields.s("theme"), emptyList()) { set("theme", it) }
        }
        HunterLightAccentPicker(fields.s("theme"),fields.s("lightAccent"),compact=true){
            set("lightAccent",it)
        }
    }
    }, second = {
    ProfileModule("Vista previa del cazador", "frame") {
        val color = p.line
        val frame = RoundedCornerShape(11.dp)
        Box(Modifier.fillMaxWidth().height(138.dp).clip(frame).border(2.dp, color, frame)) {
            HunterCardArtwork(fields.s("collection"), fields.s("gender"), rank, fields.s("scene"), p.top)
            Column(Modifier.align(Alignment.CenterStart).fillMaxWidth(.58f).padding(start = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                ProfileTitle("◆ SISTEMA MONARCA", 11)
                Text(fields.s("name").ifBlank { "Cazador" }, color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                ProfileNote("Rango $rank")
                ProfileNote(scenes.toMap()[fields.s("scene")] ?: "Fondo guardado")
            }

        }
    }
    CardAppearancePicker("Personaje de la tarjeta",profileHunterFigures,fields.s("collection"),"person",figureArt,true,rank){
        set("collection",it)
    }
    Spacer(Modifier.height(4.dp))
    CardAppearancePicker("Fondo de tarjeta",scenes,fields.s("scene"),"landscape",sceneArt,false,rank){
        set("scene",it)
    }
    if (settings != null) ProfileChoice("Ajustes de la aplicación", Modifier.fillMaxWidth(), icon = "frame", onClick = settings)
    })

}

@Composable
private fun ProfileReview(fields: JSONObject, gear: JSONObject, week: List<Int>,
    accessories: List<Pair<String, String>>, confirmed: Boolean, confirm: (Boolean) -> Unit) {
    fun label(id: String, values: List<Pair<String, String>>) = values.toMap()[fields.s(id)] ?: "Opción guardada"
    fun detail(id: String, unit: String) = fields.s(id).takeIf(String::isNotBlank)?.let { "$it $unit" } ?: "Sin indicar"
    val routine = fields.s("trainingMode") == "routines"
    val equipment = buildList {
        gearChoices.filter { gear.b(it.first) }.forEach { add(it.second) }
        accessories.filter { gear.b(it.first) }.forEach { add(it.second) }
        if (gear.b("db") && fields.s("dumbbellWeights").isNotBlank()) add(fields.s("dumbbellWeights") + " kg")
        if (gear.b("gym")) gymOptions.filter { gear.b("gym_" + it.first) }.forEach { add(it.second) }
    }
    ProfileSummary("Identidad del cazador", "person", listOf(
        fields.s("name"), detail("age", "años"), "Estatura · ${detail("height", "cm")}",
        "Peso · ${detail("weight", "kg")}", label("gender", gender)),
        summary = listOf(fields.s("name").ifBlank { "Cazador" },
            listOf("age" to "años", "height" to "cm", "weight" to "kg").filter { fields.s(it.first).isNotBlank() }
                .joinToString(" · ") { detail(it.first, it.second) }))
    ProfileSummary("Entrenamiento", "dumbbell", buildList {
        add("Nivel · ${label("difficulty", levels)}")
        add(label("objective", objectives.toList()))
        add(fields.s("finalGoal").ifBlank { "Objetivo personalizado sin indicar" })
        add(label("trainingMode", modes))
        if (routine) {
            add(label("blockMode22", formats))
            add(label("minutes", times))
        } else add(label("dailyMissions", missions))
        add("Descanso configurado · ${label("restSeconds", rests)}")
        week.forEachIndexed { index, group -> add("${dayNames[index]} · ${categories[group]}") }
        add(equipment.joinToString().ifBlank { "Sin equipo declarado" })
    }, summary = listOf(
        "${label("objective", objectives.toList())} · ${label("difficulty", levels)}",
        if (routine) "${label("trainingMode", modes)} · ${label("minutes", times)}"
        else "${label("trainingMode", modes)} · ${label("dailyMissions", missions)}",
        "Plan semanal · ${week.count { it != 5 }} días de entrenamiento"))
    ProfileSummary("Personalización", "frame", listOf(label("theme", themes),
        label("collection", profileHunterFigures), label("scene", scenes)), summary = listOf(
        companionDisplayNames[fields.s("companionCharacter")] ?: "Acompañante sin indicar",
        "${label("collection", profileHunterFigures)} · ${label("scene", scenes)}"))
    ProfileModule("", "check") {
        ProfileCheck("He revisado mi información y deseo activar mi perfil de cazador.", confirmed, null, change=confirm)
    }
}

@Composable
private fun ProfileSummary(title: String, icon: String, lines: List<String>, summary: List<String>) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val p = LocalProfilePalette.current
    val shape = RoundedCornerShape(7.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(p.card).border(1.dp, p.line, shape)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button) { expanded = !expanded }
            .semantics { stateDescription = if (expanded) "Expandido" else "Contraído" }
            .padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ProfilePanelIcon(icon)
            Text(title, Modifier.weight(1f), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            HunterDisclosureIndicator(expanded,p.highlight)
        }
        Column(Modifier.padding(start=32.dp,end=10.dp,bottom=10.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
            summary.filter { it.isNotBlank() }.forEachIndexed { index, line ->
                if (index == 0) Text(line,color=p.ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
                else ProfileNote(line)
            }
        }
        if (expanded) Column(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            lines.forEach { ProfileNote(it) }
        }
    }
}

