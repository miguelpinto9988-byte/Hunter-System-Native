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
    fun field(id: String, value: String) { draftJson = JSONObject(draftJson).apply { getJSONObject("fields").put(id, value) }.toString() }
    fun equipment(id: String, enabled: Boolean) {
        draftJson = JSONObject(draftJson).apply { getJSONObject("gear").put(id, enabled) }.toString()
    }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val editing = rememberSaveable { registration.editing }
    var confirmed by rememberSaveable { mutableStateOf(false) }
    var issue by rememberSaveable { mutableStateOf("") }
    val saveScope=rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    fun navigate(target: Int) { step = target; confirmed = false; issue = "" }
    fun back() = when {
        saving -> Unit
        step == 4 -> ui.profileSaved()
        step > 0 -> navigate(step - 1)
        editing -> ui.closeProfile()
        else -> Unit
    }
    BackHandler(enabled = !overlayOpen) { back() }

    val palette = ProfilePalette(fields.s("theme") == "dark",fields.s("lightAccent"))
    CompositionLocalProvider(LocalProfilePalette provides palette) {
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
                            1 -> ProfileTraining(fields, gear, List(7) { week.getInt(it) }, accessories, registration.capabilityOptions, registration, ::field, ::equipment,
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
    if (image != null) Image(image, null, modifier, alignment = alignment, contentScale = scale)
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
    BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min=headerHeight)) {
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
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(p.card)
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
        ProfileNote(title)
        val optionIcons = optionFamily?.let { family ->
            options.map { (id,_) -> profileStepTwoIcon(family,id) }
        }.orEmpty()
        ProfilePicker(title,options,value,icon,Modifier.fillMaxWidth(),optionIcons=optionIcons,compact=true,disabled=disabled,select=select)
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

@Composable
private fun ProfilePicker(title: String, options: List<Pair<String, String>>, value: String, icon: String,
    modifier: Modifier = Modifier, artwork: ((String) -> String)? = null, hideNames: Boolean = false,
    optionIcons: List<String> = emptyList(), swatches: List<Color> = emptyList(), compact: Boolean = false,
    disabled:Set<String> = emptySet(), select: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val p = LocalProfilePalette.current
    val differentiated = compact && optionIcons.any { it.startsWith("step2:") }
    BoxWithConstraints(modifier) {
        val current = if (hideNames) "Elegir retrato" else options.toMap()[value] ?: "Opción guardada"
        if (compact) {
            val shape = RoundedCornerShape(7.dp)
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape).background(p.top)
                .border(1.dp, p.line, shape)
                .then(if(differentiated) Modifier.testTag("profile-picker:$title")
                    .semantics { stateDescription = if(open) "Desplegado" else "Cerrado" } else Modifier)
                .clickable(role = Role.Button) { open = true }
                .padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                val choiceIndex = options.indexOfFirst { it.first == value }
                optionIcons.getOrNull(choiceIndex)?.takeIf { it.startsWith("step2:") }?.let { currentIcon ->
                    ProfileStepTwoOrLegacyIcon(currentIcon,p.highlight,17,dark=p.dark)
                    Spacer(Modifier.width(6.dp))
                }
                Text(current, Modifier.weight(1f), color = p.ink, fontSize = 12.sp)
                Text("⌄", color = p.muted)
            }
        } else {
            ProfileChoice("$title\n$current  ⌄", Modifier.fillMaxWidth(), icon = icon) { open = true }
        }
        val menuLayout = if(differentiated)
            Modifier.widthIn(min=220.dp,max=maxWidth.coerceIn(270.dp,380.dp)).heightIn(max=360.dp)
                .testTag("profile-menu:$title")
            else Modifier.widthIn(max=270.dp)
        DropdownMenu(expanded = open, onDismissRequest = { open = false },
            modifier = menuLayout.background(p.card)) {
            options.forEachIndexed { index, (id, label) ->
                DropdownMenuItem(
                    text = {
                        if (!hideNames) Text(if(id in disabled) "$label · No disponible" else label,
                            color = if(id in disabled) p.muted else p.ink)
                        else if (id == value) Text("✓", color = p.highlight)
                    },
                    leadingIcon = {
                        when {
                            artwork != null -> ProfileArt(artwork(id), Modifier.size(64.dp, 56.dp))
                            swatches.getOrNull(index) != null -> Box(Modifier.size(20.dp).background(swatches[index], CircleShape))
                            else -> ProfileStepTwoOrLegacyIcon(optionIcons.getOrNull(index) ?: icon,p.highlight,dark=p.dark)
                        }
                    },
                    trailingIcon = if (id == value && !hideNames) ({ Text("✓", color = p.highlight) }) else null,
                    modifier = when {
                        hideNames -> Modifier.semantics { contentDescription = "Silueta ${index + 1}" }
                        differentiated -> Modifier.testTag("profile-option:$title:$id")
                        else -> Modifier
                    },
                    enabled = id !in disabled,
                    onClick = { select(id); open = false }
                )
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
    ProfileNote("Género")
    ProfileChoices(gender, fields.s("gender"), emptyList()) { set("gender", it) }
    }
    }, second = {
    ProfileModule("Fotografía del perfil", "camera") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            val avatar = Modifier.size(56.dp).clip(CircleShape).border(1.dp, LocalProfilePalette.current.line, CircleShape)
            if (photo.isBlank()) ProfileArt(profileArt + "avatar.webp", avatar)
            else Avatar(photo, fields.s("name"), avatar)
            Column(Modifier.weight(1f)) {
                Text("Foto de perfil",color=LocalProfilePalette.current.ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
                ProfileNote("Opcional")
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
    accessories: List<Pair<String, String>>, capabilityOptions: List<Pair<String, String>>,
    registration: ProfileRegistration, set: (String, String) -> Unit,
    equipment: (String, Boolean) -> Unit, cycleDay: (Int) -> Unit, health: () -> Unit) {
    HunterWindowSections(minimumWidth=610, spacing=8, first = {
    var showEquipment by rememberSaveable { mutableStateOf(false) }
    ProfileModule("Nivel y objetivo", "heart") {
        ProfileChoices(levels, fields.s("difficulty"), emptyList()) { set("difficulty", it) }
        if (fields.s("difficulty") == "advanced") {
            HText("Tu progreso depende de tus registros y encuestas. Puedes superar las marcas de referencia militar.", size = 15)
        }
        ProfileCompactPicker("Objetivo principal", objectives.toList(), fields.s("objective"), "heart", optionFamily="objective") { set("objective", it) }
        ProfileGoalField(fields.s("finalGoal")) { set("finalGoal", it) }
    }
    ProfileModule("Modalidad y equipo", "dumbbell") {
        ProfileChoices(modes, fields.s("trainingMode"),
            listOf("step2:checklist","step2:habit")) { set("trainingMode", it) }
        if (fields.s("trainingMode") == "routines") {
            val currentMinutes=fields.s("minutes")
            val quickTimes=(RoutineDurationPolicy.presets+listOfNotNull(currentMinutes.toIntOrNull()))
                .distinct().sorted().map { "$it" to "$it minutos" }
            var customOpen by rememberSaveable { mutableStateOf(false) }
            var customMinutes by rememberSaveable { mutableStateOf(currentMinutes) }
            ProfileCompactPicker("Tiempo disponible", quickTimes, currentMinutes, "clock",
                optionFamily="minutes") { set("minutes",it); customOpen=false }
            ProfileChoice(if(customOpen)"Ocultar tiempo personalizado" else "Tiempo personalizado",Modifier.fillMaxWidth()){
                customMinutes=currentMinutes
                customOpen=!customOpen
            }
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
            ProfileColumns(cells = listOf({
                ProfileCompactPicker("Descanso", rests, fields.s("restSeconds"), "clock", optionFamily="rest") { set("restSeconds", it) }
            }, {
                ProfileCompactPicker("Organización", formats, fields.s("blockMode22"), "cycle", optionFamily="organization") { set("blockMode22", it) }
            }))
            ProfileNote("La cantidad de ejercicios se ajusta al tiempo. El cardio y la movilidad cuentan solo para la duración.")
        } else {
            ProfileCompactPicker("Cantidad de misiones", missions, fields.s("dailyMissions"), "flag", optionFamily="missions") { set("dailyMissions", it) }
            ProfileNote("Las misiones pueden incluir actividades ligeras, aprendizaje y descansos.")
        }
        val p = LocalProfilePalette.current
        val equipmentShape = RoundedCornerShape(7.dp)
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(equipmentShape)
            .background(p.highlight.copy(alpha = .13f)).border(1.dp, p.highlight, equipmentShape)
            .semantics { stateDescription = if (showEquipment) "Desplegado" else "Cerrado" }
            .clickable(role = Role.Button) { showEquipment = !showEquipment }
            .padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            ProfileStepTwoOrLegacyIcon("step2:accessories",p.highlight,18,dark=p.dark)
            Spacer(Modifier.width(7.dp))
            Text(if (showEquipment) "Cerrar equipo" else "Ver equipo", Modifier.weight(1f),
                color = p.highlight, fontSize = 12.sp)
            Text(if (showEquipment) "⌃" else "⌄", color = p.highlight)
        }
        if (showEquipment) {
            ProfileNote("Equipamiento disponible")
            gearChoices.forEach { (id, label) ->
                ProfileCheck(label, gear.b(id), profileStepTwoIcon("equipment",id)) { equipment(id, it) }
            }
            if (gear.b("db")) ProfileInput("Pesos disponibles (kg), separados por comas", "2, 4, 6",
                fields.s("dumbbellWeights")) { set("dumbbellWeights", it) }
            if (gear.b("gym")) gymOptions.forEach { (id, label) ->
                ProfileCheck(label, gear.b("gym_$id"), profileStepTwoIcon("equipment",id)) {
                    equipment("gym_$id", it)
                }
            }
            var showAccessories by rememberSaveable { mutableStateOf(false) }
            ProfileChoice(if (showAccessories) "Ocultar complementos" else "Ver complementos",
                Modifier.fillMaxWidth(), icon = "step2:accessories") { showAccessories = !showAccessories }
            if (showAccessories) accessories.forEach { (id, label) ->
                ProfileCheck(label, gear.b(id), "step2:accessories") { equipment(id, it) }
            }
            ProfileCheck("Permitir intensidad moderada en el plan", gear.b("moderatePlan"), "step2:cardio") { equipment("moderatePlan", it) }
            var showCapabilities by rememberSaveable { mutableStateOf(false) }
            ProfileChoice(if (showCapabilities) "Ocultar habilidades" else "Habilidades de entrenamiento",
                Modifier.fillMaxWidth(), icon = "step2:skill") { showCapabilities = !showCapabilities }
            if (showCapabilities) capabilityOptions.forEach { (id, label) ->
                ProfileCheck(label, gear.b("cap_$id"), "step2:skill") { equipment("cap_$id", it) }
            }
        }
    }
    }, second = {
    ProfileModule("Planificación semanal", "calendar") {
        val p=LocalProfilePalette.current
        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(2.dp)) {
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
        Row(Modifier.fillMaxWidth().heightIn(min=48.dp)
            .toggleable(value=active,role=Role.Switch,onValueChange={set("optionalFiltersEnabled",it.toString())})
            .semantics { contentDescription="Filtros opcionales" },
            horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically) {
            ProfileStepTwoOrLegacyIcon("step2:filters",p.highlight,17,dark=p.dark)
            Text("Filtros opcionales",Modifier.weight(1f),color=p.ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
            Text(if(active)"ACTIVOS" else "PAUSADOS",color=if(active)p.highlight else p.muted,fontSize=10.sp,fontWeight=FontWeight.Bold)
            Switch(checked=active,onCheckedChange=null)
        }
        ProfileColumns(minCell=170,cells=listOf({
            ProfileCheck("Evitar saltos e impactos",fields.s("optionalNoImpact")=="true","step2:no-impact"){set("optionalNoImpact",it.toString())}
        }, {
            ProfileCheck("Evitar carga externa",fields.s("optionalNoLoad")=="true","step2:no-load"){set("optionalNoLoad",it.toString())}
        }))
        ProfileNote("Pausar los filtros opcionales no elimina las restricciones de salud ni las zonas marcadas.")
        HorizontalDivider(color=p.line)
        ProfileCheck("Solo ejercicios sentado",registration.healthValues["r_seatedOnly"]=="true","step2:health"){
            registration.healthValues["r_seatedOnly"]=it.toString()
        }
        ProfileRetainedHealth(registration)
        ProfileChoice("Mapa corporal 3D",Modifier.fillMaxWidth().semantics { contentDescription="Mapa corporal 3D" },icon="step2:health",onClick=health)
    }
    })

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
private fun ProfileCheck(label: String, checked: Boolean, icon: String?, change: (Boolean) -> Unit) {
    val p = LocalProfilePalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(checked, role = Role.Checkbox, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Checkbox(checked, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = p.highlight, uncheckedColor = p.line))
        if (icon != null) ProfileStepTwoOrLegacyIcon(icon,p.highlight,20,dark=p.dark)
        Text(label, color = p.ink, fontSize = 12.sp)
    }
}

@Composable
private fun CardAppearancePicker(
    title: String, options: List<Pair<String, String>>, selected: String, icon: String,
    artwork: (String) -> String, onSelect: (String) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val p = LocalProfilePalette.current
    val current = options.firstOrNull { it.first == selected }?.second ?: "Opción guardada"
    ProfileChoice("$title\n$current  ⌄", Modifier.fillMaxWidth(), icon = icon) { open = true }
    if (open) AlertDialog(
        modifier = Modifier.hunterSystemWindowDecoration(accent=p.highlight,light=!p.dark).clip(HunterMissionWindowShape).background(p.card).hunterShardBackground(window=true,light=!p.dark,accent=p.highlight),
        shape = HunterMissionWindowShape,
        onDismissRequest = { open = false },
        containerColor = Color.Transparent,
        title = {
            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                Text(title,Modifier.fillMaxWidth(),color=p.ink,fontSize=17.sp,
                    fontWeight=FontWeight.Bold,textAlign=TextAlign.Center)
                Box(Modifier.fillMaxWidth().height(1.dp).background(p.line))
            }
        },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 330.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                options.forEach { (id, label) ->
                    val shape = RoundedCornerShape(9.dp)
                    val active = id == selected
                    Row(Modifier.fillMaxWidth().clip(shape).background(p.top)
                        .border(if (active) 2.dp else 1.dp, if (active) p.highlight else p.line, shape)
                        .selectable(active, role = Role.RadioButton) { onSelect(id); open = false }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        ProfileArt(artwork(id), Modifier.size(50.dp, 48.dp), ContentScale.Fit)
                        Text(label, Modifier.weight(1f), color = p.ink, fontSize = 14.sp)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("Cerrar", color = p.highlight) } }
    )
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
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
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
        ProfileChoices(listOf("light" to "Claro", "dark" to "Oscuro"), fields.s("theme"), emptyList()) { set("theme", it) }
        HunterLightAccentPicker(fields.s("theme"),fields.s("lightAccent")){
            set("lightAccent",it)
        }
        ProfileColumns(cells = listOf({
            CardAppearancePicker("Personaje de la tarjeta", profileHunterFigures, fields.s("collection"), "person", figureArt) {
                set("collection", it)
            }
        }, {
            CardAppearancePicker("Fondo de tarjeta", scenes, fields.s("scene"), "landscape", sceneArt) {
                set("scene", it)
            }
        }))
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
        ProfileCheck("He revisado mi información y deseo activar mi perfil de cazador.", confirmed, null, confirm)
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
            Text(if (expanded) "▾" else "▸", color = p.highlight)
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
