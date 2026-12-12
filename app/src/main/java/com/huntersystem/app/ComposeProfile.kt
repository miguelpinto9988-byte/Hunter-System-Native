package com.huntersystem.app

import android.graphics.BitmapFactory
import android.graphics.Rect
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.delay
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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

private const val profileArt = "profile-monarca/"
private val backgrounds = listOf("identity", "training", "appearance", "activation")
private val titles = listOf("Identidad del cazador", "Entrenamiento", "Personalización",
    "Activación del sistema", "Sistema activado")
private val dayNames = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")
private val categories = listOf("Tren superior", "Tren central", "Tren inferior", "Movilidad", "Cardio", "Descanso")
internal val selectableWeekCategories = listOf(0, 1, 2, 5)
internal fun nextSelectableWeekCategory(current: Int): Int =
    selectableWeekCategories[(selectableWeekCategories.indexOf(current) + 1) % selectableWeekCategories.size]
private val categoryIcons = listOf("↑", "◆", "↓", "≈", "♥", "–")
private val categoryColors = listOf(0xFF258FE6, 0xFF9A68F2, 0xFF34BC91, 0xFF168887, 0xFFD8732D, 0xFF62738B).map(::Color)
private val gearChoices = listOf("body" to "Peso corporal / sin equipo") + materials +
    listOf("db" to "Mancuernas", "gym" to "Gimnasio")
private val companions = listOf("knight" to "${profileArt}igris.webp", "insect" to "${profileArt}beru.webp",
    "bear" to "${profileArt}tank.webp", "tusk" to "ui33/companion-tusk.webp",
    "warrior" to "${profileArt}iron.webp", "scientist" to "ui33/companion-dokja.webp")
private val scenes = listOf("templo-del-ocaso" to "Ruinas arcanas", "biblioteca-lunar" to "Niebla violeta",
    "trono-volcanico" to "Obsidiana", "reino-de-las-nubes" to "Aurora dorada", "jardin-sagrado" to "Bosque ancestral")
private val gender = listOf("male" to "Masculino", "female" to "Femenino", "unspecified" to "No especificado")
private val levels = listOf("basic" to "Básico", "intermediate" to "Intermedio", "advanced" to "Avanzado")
private val modes = listOf("challenges" to "Misiones diarias", "routines" to "Rutinas")
private val formats = listOf("rounds" to "Por rondas", "exercise" to "Por ejercicios")
private val themes = listOf("light" to "Blanco", "dark" to "Negro")
private val rests = listOf(30, 60, 90).map { "$it" to "$it segundos" }
private val times = listOf(10, 15, 20, 30, 45, 60).map { "$it" to "$it minutos" }
private val routineCounts = (1..7).map { "$it" to if (it == 1) "1 ejercicio" else "$it ejercicios" }
private val missions = (1..7).map { "$it" to if (it == 1) "1 misión" else "$it misiones" }

private class ProfilePalette(val dark:Boolean) {
    private val colors=HunterColors(HunterAppearanceV43.tokens(if(dark)"dark" else "light","eclipse"))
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
    overlayOpen: Boolean, onSupplement: (String) -> Unit) {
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
    fun navigate(target: Int) { step = target; confirmed = false; issue = "" }
    fun back() = when {
        step == 4 -> ui.profileSaved()
        step > 0 -> navigate(step - 1)
        editing -> ui.closeProfile()
        else -> Unit
    }
    BackHandler(enabled = !overlayOpen) { back() }

    val palette = ProfilePalette(fields.s("theme") == "dark")
    CompositionLocalProvider(LocalProfilePalette provides palette) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Color(0xFF081527))) {
            val landscape=LocalHunterLandscape.current
            val short=LocalHunterShortLandscape.current
            ProfileArt(profileArt + backgrounds[step.coerceAtMost(3)] + ".webp", Modifier.matchParentSize(),
                if(landscape) ContentScale.Crop else ContentScale.FillBounds,
                if(landscape) Alignment.CenterStart else Alignment.Center)
            val left = if(landscape) (maxWidth*.22f).coerceIn(104.dp,260.dp)
                else maxWidth * if (step == 0) .263f else .287f
            val right = if(landscape) 14.dp else maxWidth * .025f
            val top = if(short)56.dp else (maxHeight * if (step == 0) .115f else .096f).coerceAtLeast(66.dp)
            val bottom = if(landscape) 10.dp else maxHeight * .075f
            val wordmarkSize = (maxWidth.value * .052f).coerceIn(16f, 31f).sp
            val titleSize = (maxWidth.value * (if (step == 0) .0405f else .0435f)).toInt().coerceIn(15, 25)
            Column(Modifier.fillMaxWidth().padding(start = left, end = right, top = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                HunterWordmark(wordmarkSize, modifier = Modifier.padding(top = 10.dp), tint = Color.White)
                Text("MONARCA ECLIPSE", color = Color(0xFFDCE7FA), letterSpacing = 1.sp, fontSize = 10.sp)
            }
            val cut = RoundedCornerShape(19.dp)
            Column(Modifier.fillMaxSize().padding(start = left, end = right, top = top, bottom = bottom)
                .clip(cut).background(palette.bottom).border(1.dp,palette.line,cut)) {
                key(step) {
                    val fieldsScroll = rememberScrollState()
                    CompositionLocalProvider(LocalProfileFieldScroll provides fieldsScroll) {
                    // Only the scrollable fields avoid the keyboard; the art, panel and footer retain their layout.
                    Column(Modifier.weight(1f).fillMaxWidth().imePadding().verticalScroll(fieldsScroll).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProfileHeader(step, titleSize)
                        when (step) {
                            0 -> ProfileIdentity(fields, ui.pendingAvatar ?: ui.store.state.s("avatar"), ::field, ui.chooseAvatar)
                            1 -> ProfileTraining(fields, gear, List(7) { week.getInt(it) }, accessories, registration.capabilityOptions, ::field, ::equipment,
                                { day -> draftJson = JSONObject(draftJson).apply {
                                    val days = getJSONArray("week")
                                    days.put(day, nextSelectableWeekCategory(days.getInt(day)))
                                }.toString() }, { onSupplement("health") })
                            2 -> ProfileAppearance(fields,
                                if (editing) rankKey(ui.store.stats().i("level", 1)) else "E", ::field,
                                if (editing) ({ onSupplement("settings") }) else null)
                            3 -> ProfileReview(fields, gear, List(7) { week.getInt(it) }, accessories, confirmed) { confirmed = it }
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
                        FrameAction("‹ ATRÁS", Modifier.weight(.8f), false, onClick = ::back)
                    val label = when {
                        step < 3 -> "SIGUIENTE ›"
                        step == 4 -> "ENTRAR AL SISTEMA"
                        editing -> "GUARDAR CAMBIOS"
                        else -> "ACTIVAR PERFIL"
                    }
                    FrameAction(label, Modifier.weight(1.2f), true, step != 3 || confirmed) {
                        when (step) {
                            0 -> {
                                issue = profileIdentityIssue(fields).orEmpty()
                                if (issue.isBlank()) navigate(1)
                            }
                            1, 2 -> navigate(step + 1)
                            3 -> runCatching {
                                registration.submit(JSONObject(draftJson).put("confirmed", confirmed))
                            }.onSuccess { navigate(4) }
                                .onFailure { issue = it.message ?: "No se pudo guardar el perfil." }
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
    val p = LocalProfilePalette.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(if (step < 4) "◆" else "◇", color = p.highlight, fontSize = if (step < 4) 11.sp else 29.sp,
            lineHeight = if (step < 4) 11.sp else 29.sp)
        if (step < 4) Box(Modifier.border(1.dp, p.line, RoundedCornerShape(8.dp)).padding(horizontal = 18.dp, vertical = 3.dp)) {
            ProfileTitle("PASO ${step + 1} DE 4", 12)
        }
        ProfileTitle(titles[step].uppercase(), titleSize)
        HorizontalDivider(color = p.highlight.copy(alpha = .55f))
        if (step < 4) Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(4) { index ->
                if (index > 0) HorizontalDivider(Modifier.weight(1f), color = p.line)
                val selected = index == step
                Box(Modifier.size(28.dp).clip(CircleShape)
                    .background(if (selected) p.highlight.copy(alpha = .22f) else p.card)
                    .border(if (selected) 2.dp else 1.dp, if (selected) p.highlight else p.line, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text("${index + 1}", color = if (selected) p.highlight else p.muted, fontFamily = FitnessSans)
                }
            }
        }
    }
}

@Composable
private fun FrameAction(label: String, modifier: Modifier, primary: Boolean, enabled: Boolean = true,
    onClick: () -> Unit) {
    val p = LocalProfilePalette.current
    val shape = RoundedCornerShape(11.dp)
    val fill=if(!enabled)p.bottom else if(primary)p.highlight else p.card
    Box(modifier.heightIn(min=48.dp).clip(shape).background(fill).border(1.dp,p.line,shape)
        .clickable(enabled=enabled,role=Role.Button,onClick=onClick).padding(7.dp),
        contentAlignment=Alignment.Center) {
        Text(label,color=if(!enabled)p.muted else if(primary)p.onAccent else p.ink,
            fontFamily=FitnessSans,fontWeight=FontWeight.SemiBold,textAlign=TextAlign.Center,fontSize=12.sp)
    }
}

@Composable
private fun ProfileModule(title: String, icon: String, content: @Composable ColumnScope.() -> Unit) {
    val p = LocalProfilePalette.current
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(9.dp)).background(p.card)
        .border(1.dp, p.line.copy(alpha = .65f), RoundedCornerShape(9.dp)).padding(7.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (title.isNotEmpty()) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ProfileGlyph(icon)
            ProfileTitle(title.uppercase(), 13)
        }
        content()
    }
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
        if (icon != null) ProfileGlyph(icon)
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
    select: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val p = LocalProfilePalette.current
    Box(modifier) {
        val current = if (hideNames) "Elegir retrato" else options.toMap()[value] ?: "Opción guardada"
        if (compact) {
            val shape = RoundedCornerShape(7.dp)
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape).background(p.top)
                .border(1.dp, p.line, shape).clickable(role = Role.Button) { open = true }
                .padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(current, Modifier.weight(1f), color = p.ink, fontSize = 12.sp)
                Text("⌄", color = p.muted)
            }
        } else {
            ProfileChoice("$title\n$current  ⌄", Modifier.fillMaxWidth(), icon = icon) { open = true }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false },
            modifier = Modifier.widthIn(max = 270.dp).background(p.card)) {
            options.forEachIndexed { index, (id, label) ->
                DropdownMenuItem(
                    text = {
                        if (!hideNames) Text(label, color = p.ink)
                        else if (id == value) Text("✓", color = p.highlight)
                    },
                    leadingIcon = {
                        when {
                            artwork != null -> ProfileArt(artwork(id), Modifier.size(64.dp, 56.dp))
                            swatches.getOrNull(index) != null -> Box(Modifier.size(20.dp).background(swatches[index], CircleShape))
                            else -> ProfileGlyph(optionIcons.getOrNull(index) ?: icon)
                        }
                    },
                    trailingIcon = if (id == value && !hideNames) ({ Text("✓", color = p.highlight) }) else null,
                    modifier = if (hideNames) Modifier.semantics { contentDescription = "Silueta ${index + 1}" } else Modifier,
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
    ProfileModule("", icon) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            ProfileGlyph(icon, 30)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(label, color = p.ink, fontFamily = FitnessSans, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    if (required) Text("*", color = if (p.dark) Color(0xFFFF98A8) else Color(0xFFAC3045), fontSize = 13.sp)
                }
                val shape = RoundedCornerShape(6.dp)
                BasicTextField(value, change, Modifier.fillMaxWidth().then(profileFieldVisibility()).semantics { contentDescription = label },
                    singleLine = true, textStyle = TextStyle(color = p.ink, fontSize = 13.sp),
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
    ProfileIdentityField("Nombre del cazador", "Escribe tu nombre", "person", fields.s("name"), required = true) {
        set("name", it.take(40))
    }
    ProfileIdentityField("Edad en años", "Ingresa tu edad", "calendar", fields.s("age"), KeyboardType.Number, true) {
        set("age", it.filter(Char::isDigit))
    }
    ProfileIdentityField("Estatura (cm) · Opcional", "Ej. 175", "ruler", fields.s("height"), KeyboardType.Decimal) {
        set("height", it)
    }
    ProfileIdentityField("Peso (kg) · Opcional", "Ej. 70", "weight", fields.s("weight"), KeyboardType.Decimal) {
        set("weight", it)
    }
    }, second = {
    ProfileModule("Género", "person") {
        ProfileChoices(gender, fields.s("gender"), listOf("shield", "heart", "person")) { set("gender", it) }
    }
    ProfileModule("", "camera") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            val avatar = Modifier.size(56.dp).clip(CircleShape).border(1.dp, LocalProfilePalette.current.line, CircleShape)
            if (photo.isBlank()) ProfileArt(profileArt + "avatar.webp", avatar)
            else Avatar(photo, fields.s("name"), avatar)
            ProfileChoice("Elegir fotografía", Modifier.weight(1f), icon = "camera", onClick = pickPhoto)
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
private fun ProfileTraining(fields: JSONObject, gear: JSONObject, week: List<Int>,
    accessories: List<Pair<String, String>>, capabilityOptions: List<Pair<String, String>>,
    set: (String, String) -> Unit,
    equipment: (String, Boolean) -> Unit, cycleDay: (Int) -> Unit, health: () -> Unit) {
    HunterWindowSections(minimumWidth=610, spacing=8, first = {
    ProfileModule("Nivel", "bars") {
        ProfileChoices(levels, fields.s("difficulty"), listOf("shield", "bars", "crown")) { set("difficulty", it) }
    }
    ProfileModule("Objetivo principal", "heart") {
        ProfilePicker("Objetivo principal", objectives.toList(), fields.s("objective"), "heart",
            optionIcons = listOf("heart", "dumbbell", "pulse", "move", "calendar"), compact = true) { set("objective", it) }
    }
    ProfileModule("Objetivo personalizado", "pen") {
        ProfileInput("Objetivo personalizado", "Describe tu objetivo con tus propias palabras",
            fields.s("finalGoal"), multiline = true) { set("finalGoal", it) }
    }
    ProfileModule("Modalidad del sistema", "flag") {
        ProfileChoices(modes, fields.s("trainingMode"), listOf("flag", "calendar")) { set("trainingMode", it) }
        if (fields.s("trainingMode") == "routines") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                ProfilePicker("Descanso", rests, fields.s("restSeconds"), "clock", Modifier.weight(1f)) { set("restSeconds", it) }
                ProfilePicker("Organización", formats, fields.s("blockMode22"), "cycle", Modifier.weight(1f)) { set("blockMode22", it) }
            }
            ProfilePicker("Tiempo disponible", times, fields.s("minutes"), "clock") { set("minutes", it) }
            ProfilePicker("Cantidad de ejercicios", routineCounts, fields.s("routineExerciseCount"), "flag") { set("routineExerciseCount", it) }
            ProfileNote("No cuenta el cardio ni la movilidad automáticos. El tiempo y las restricciones pueden reducir la cantidad.")
        } else {
            ProfilePicker("Cantidad de misiones", missions, fields.s("dailyMissions"), "flag") { set("dailyMissions", it) }
            ProfileNote("Las misiones pueden incluir actividades ligeras, aprendizaje y descansos.")
        }
    }
    }, second = {
    ProfileModule("Planificación semanal", "calendar") {
        val p = LocalProfilePalette.current
        val dayIcons = listOf("dumbbell", "shield", "move", "cycle", "pulse", "moon")
        ProfileNote("Toca cada día para cambiar su categoría.")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            week.forEachIndexed { index, group ->
                val color = categoryColors[group]
                Column(Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(5.dp))
                    .background(color.copy(alpha = .22f)).border(1.dp, color, RoundedCornerShape(5.dp))
                    .clickable(role = Role.Button) { cycleDay(index) }
                    .semantics { contentDescription = "${dayNames[index]}: ${categories[group]}" },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("LMXJVSD"[index].toString(), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    ProfileGlyph(dayIcons[group], 15)
                }
            }
        }
        selectableWeekCategories.chunked(2).forEach { pair ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                pair.forEach { index ->
                    val title = categories[index]
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(15.dp).background(categoryColors[index], RoundedCornerShape(3.dp)),
                            contentAlignment = Alignment.Center) { Text(categoryIcons[index], color = Color.White, fontSize = 10.sp) }
                        ProfileNote(title)
                    }
                }
            }
        }
    }
    ProfileModule("Equipamiento disponible", "dumbbell") {
        gearChoices.forEachIndexed { index, (id, label) ->
            ProfileCheck(label, gear.b(id), listOf("move", "mat", "wall", "chair", "dumbbell", "gym")[index]) { equipment(id, it) }
        }
        if (gear.b("db")) ProfileInput("Pesos disponibles (kg), separados por comas", "2, 4, 6",
            fields.s("dumbbellWeights")) { set("dumbbellWeights", it) }
        if (gear.b("gym")) gymOptions.forEachIndexed { index, (id, label) ->
            val icon = listOf("cycle", "gym", "chair", "dumbbell", "bike", "move", "pulse", "gym", "bike", "cycle", "cycle")[index]
            ProfileCheck(label, gear.b("gym_$id"), icon) {
                equipment("gym_$id", it)
            }
        }
        var showAccessories by rememberSaveable { mutableStateOf(false) }
        ProfileChoice(if (showAccessories) "Ocultar complementos" else "Ver complementos",
            Modifier.fillMaxWidth(), icon = "gym") { showAccessories = !showAccessories }
        if (showAccessories) accessories.forEach { (id, label) ->
            ProfileCheck(label, gear.b(id), null) { equipment(id, it) }
        }
    }
    ProfileCheck("Permitir intensidad moderada en el plan", gear.b("moderatePlan"), null) { equipment("moderatePlan", it) }
    var showCapabilities by rememberSaveable { mutableStateOf(false) }
    ProfileChoice(if (showCapabilities) "Ocultar habilidades" else "Habilidades de entrenamiento",
        Modifier.fillMaxWidth(), icon = "shield") { showCapabilities = !showCapabilities }
    if (showCapabilities) capabilityOptions.forEach { (id, label) ->
        ProfileCheck(label, gear.b("cap_$id"), null) { equipment("cap_$id", it) }
    }
    ProfileChoice("Indicaciones y restricciones", Modifier.fillMaxWidth(), icon = "shield", onClick = health)
    })

}

@Composable
private fun ProfileCheck(label: String, checked: Boolean, icon: String?, change: (Boolean) -> Unit) {
    val p = LocalProfilePalette.current
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(checked, role = Role.Checkbox, onValueChange = change),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Checkbox(checked, onCheckedChange = null, colors = CheckboxDefaults.colors(checkedColor = p.highlight, uncheckedColor = p.line))
        if (icon != null) ProfileGlyph(icon)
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
        onDismissRequest = { open = false },
        containerColor = p.card,
        title = { Text(title, color = p.ink, fontSize = 17.sp) },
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
        upgradedHunterArtwork(id, fields.s("gender"), rank)
            ?: hunterEvolutionAssetPath(id, fields.s("gender"), rank)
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
                ProfileArt(image, Modifier.size(60.dp).clip(shape).background(p.bottom)
                    .border(if (selected) 2.dp else 1.dp, if (selected) p.highlight else p.line, shape)
                    .selectable(selected, role = Role.Button) { set("companionCharacter", id) }
                    .semantics { contentDescription = "Acompañante ${index + 1}" })
            }
        }
    }
    ProfileModule("Apariencia", "frame") {
        ProfilePicker("Tema del sistema", themes, fields.s("theme"), "moon", Modifier.fillMaxWidth()) { set("theme", it) }
        HunterLightAccentPicker(fields.s("theme"),fields.s("lightAccent")){
            set("lightAccent",it)
        }
        CardAppearancePicker("Personaje de la tarjeta", profileHunterFigures, fields.s("collection"), "person", figureArt) {
            set("collection", it)
        }
        CardAppearancePicker("Fondo de tarjeta", scenes, fields.s("scene"), "landscape", sceneArt) {
            set("scene", it)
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
    ProfileTitle("VERIFICACIÓN DEL REGISTRO", 14, Modifier.fillMaxWidth())
    ProfileSummary("Identidad del cazador", "person", listOf(
        fields.s("name"), detail("age", "años"), "Estatura · ${detail("height", "cm")}",
        "Peso · ${detail("weight", "kg")}", label("gender", gender)))
    ProfileSummary("Entrenamiento", "dumbbell", buildList {
        add("Nivel · ${label("difficulty", levels)}")
        add(label("objective", objectives.toList()))
        add(fields.s("finalGoal").ifBlank { "Objetivo personalizado sin indicar" })
        add(label("trainingMode", modes))
        if (routine) {
            add(label("blockMode22", formats))
            add(label("minutes", times))
            add("Cantidad de ejercicios · ${label("routineExerciseCount", routineCounts)}")
        } else add(label("dailyMissions", missions))
        add("Descanso configurado · ${label("restSeconds", rests)}")
        week.forEachIndexed { index, group -> add("${dayNames[index]} · ${categories[group]}") }
        add(equipment.joinToString().ifBlank { "Sin equipo declarado" })
    })
    ProfileSummary("Personalización", "frame", listOf(label("theme", themes),
        "Acompañante elegido", "Silueta elegida", label("scene", scenes)))
    ProfileModule("", "check") {
        ProfileCheck("He revisado mi información y deseo activar mi perfil de cazador.", confirmed, null, confirm)
    }
}

@Composable
private fun ProfileSummary(title: String, icon: String, lines: List<String>) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val p = LocalProfilePalette.current
    val shape = RoundedCornerShape(7.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(p.card).border(1.dp, p.line, shape)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
            .clickable(role = Role.Button) { expanded = !expanded }
            .semantics { stateDescription = if (expanded) "Expandido" else "Contraído" }
            .padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(if (expanded) "▾" else "▸", color = p.highlight)
            ProfileGlyph(icon)
            Text(title, color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        if (expanded) Column(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            lines.forEach { ProfileNote(it) }
        }
    }
}
