package com.huntersystem.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.huntersystem.app.planning.Category
import com.huntersystem.app.planning.CategoryMapper
import org.json.JSONObject

private val missionPickerCategories = listOf(
    Category.UPPER, Category.LOWER, Category.CENTRAL, Category.CARDIO, Category.MOBILITY
)

/** Same category classification and fallback as the full catalog, even for consult-only entries. */
internal fun missionPickerCategory(catalog: Catalog, exercise: Exercise): Category? =
    catalog.classification(exercise.id)?.category
        ?: CategoryMapper.normalize(exercise.type)
        ?: CategoryMapper.normalize(exercise.category)

internal fun missionPickerEntries(catalog: Catalog, category: Category, query: String): List<Exercise> {
    val term = normalize(query)
    return catalog.activeExercises.filter {
        missionPickerCategory(catalog, it) == category && catalog.matchesExercise(it, term)
    }.sortedWith(compareBy<Exercise> { normalize(it.name) }.thenBy { it.id })
}

internal fun missionPickerBlockedReason(
    store: NativeStore, exercise: Exercise, profile: JSONObject, selected: Set<String>
): String? {
    if (exercise.id in selected) return "Ya añadido"
    if (store.catalog.classification(exercise.id) == null) return "Solo para consulta"
    return store.rules.reasons(exercise, profile).firstOrNull()
}

/** Keep the original manual-edit rules; do not introduce a fixed upper bound for sets. */
internal fun missionCustomDose(store: NativeStore, exercise: Exercise, item: JSONObject): JSONObject {
    val profile = store.adjusted()
    val kind = when (exercise.type) { "cardio" -> "cardio"; "mobility" -> "recovery"; else -> "strength" }
    return store.planner.cap(exercise, profile,
        store.rules.groupDose(exercise, profile, kind, item), store.logs)
}

@Composable
private fun MissionEditorIconButton(symbol: String, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = LocalHunter.current
    val shape = RoundedCornerShape(10.dp)
    Box(modifier.size(48.dp).clip(shape).background(colors.surface)
        .monarchOutline(shape).clickable(role = Role.Button, onClick = onClick)
        .semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        HText(symbol, size = 20, color = colors.accent, bold = true)
    }
}

@Composable
internal fun MissionCustomEditor(ui: NativeUi, data: JSONObject) {
    val store = ui.store
    val date = data.s("date", today())
    if (!store.canCustomizeMission(date)) {
        HNotice("Este día ya tiene actividad o pertenece al pasado. Sus registros se conservan.")
        return
    }

    val source = remember(date) { store.day(date) }
    val items = remember(date) { mutableStateListOf<JSONObject>().apply {
        addAll(source.a("items").objects().map { it.copyJson() })
    } }
    val tasks = remember(date) { mutableStateListOf<String>().apply {
        addAll(source.a("tasks").objects().map { it.s("text") })
    } }
    var title by remember(date) { mutableStateOf(source.s("title", "Mi misión")) }
    var picker by remember { mutableStateOf(false) }
    var newTask by remember { mutableStateOf("") }
    var addingTask by remember { mutableStateOf(false) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var movingIndex by remember { mutableStateOf<Int?>(null) }
    var draftSets by remember { mutableIntStateOf(1) }
    var draftTarget by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }
    val colors = LocalHunter.current

    fun targetValid(item: JSONObject, exercise: Exercise, number: Int?) =
        number != null && (number == item.i("target") && number > 0 ||
            number in 1..(if (item.s("unit", exercise.unit) == "sec") 300 else 50))

    fun finishEdit(): Boolean {
        val index = editingIndex ?: return true
        val current = items.getOrNull(index) ?: run { editingIndex = null; return true }
        val exercise = store.catalog.byId[current.s("id")] ?: return false
        val number = draftTarget.toIntOrNull()
        if (!targetValid(current, exercise, number)) {
            inputError = if (current.s("unit", exercise.unit) == "sec")
                "Introduce entre 1 y 300 segundos." else "Introduce entre 1 y 50 repeticiones."
            return false
        }
        if (draftSets != current.i("sets") || number != current.i("target")) {
            items[index] = missionCustomDose(store, exercise, current.copyJson()
                .put("sets", draftSets).put("target", number))
        }
        editingIndex = null
        inputError = ""
        return true
    }
    fun edit(index: Int) {
        if (editingIndex == index) { finishEdit(); return }
        if (!finishEdit()) return
        val item = items[index]
        draftSets = item.i("sets", 1).coerceAtLeast(1)
        draftTarget = item.i("target", 1).toString()
        editingIndex = index
        movingIndex = null
        inputError = ""
    }
    fun move(index: Int, destination: Int) {
        if (destination !in items.indices) return
        val item = items.removeAt(index)
        items.add(destination, item)
        movingIndex = destination
    }
    HInput(title, { title = it }, "Nombre", Modifier.testTag("missionCustomName"))
    HunterWindowSections(minimumWidth = 700, firstFraction = .65f, first = {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(28.dp).clip(RoundedCornerShape(2.dp)).background(colors.accent))
            Heading("Ejercicios · ${items.size}", Modifier.weight(1f), size = 22)
            HButton("+ Añadir ejercicio", Modifier.testTag("missionCustomAdd")) {
                if (finishEdit()) { movingIndex = null; picker = true }
            }
        }
        HunterWindowHeaderDivider()
        if (items.isEmpty()) HNotice("Añade los ejercicios que quieras realizar.")
        else HPanel(decor = false, padding = 8) {
            for ((index, item) in items.withIndex()) {
                val exercise = store.catalog.byId[item.s("id")]
                val name = exercise?.name ?: item.s("id")
                val unit = item.s("unit", exercise?.unit ?: "")
                val subtitle = name.substringAfter(" · ", "")
                key(index, item.s("id")) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        MissionEditorIconButton("≡", "Reordenar $name") {
                            if (finishEdit()) movingIndex = if (movingIndex == index) null else index
                        }
                        Column(Modifier.weight(1f)) {
                            HText(name.substringBefore(" · "), size = 15, bold = true)
                            if (subtitle.isNotBlank()) HText(subtitle, size = 13, color = colors.accent)
                        }
                        val displayedSets=if(editingIndex==index)draftSets else item.i("sets")
                        val displayedTarget=if(editingIndex==index)draftTarget.toIntOrNull()?:item.i("target") else item.i("target")
                        HText("$displayedSets × $displayedTarget${if (unit == "sec") " s" else ""}",
                            size = 14, bold = true)
                        if (exercise != null) MissionEditorIconButton("✎", "Editar $name",
                            Modifier.testTag("missionCustomEdit-$index")) { edit(index) }
                        else MissionEditorIconButton("×", "Quitar ejercicio no disponible") {
                            if (finishEdit()) { items.removeAt(index); movingIndex = null }
                        }
                    }

                    if (movingIndex == index) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HButton("↑", Modifier.weight(1f).semantics { contentDescription = "Subir $name" },
                                enabled = index > 0) { move(index, index - 1) }
                            HButton("↓", Modifier.weight(1f).semantics { contentDescription = "Bajar $name" },
                                enabled = index < items.lastIndex) { move(index, index + 1) }
                            HButton("Listo", Modifier.weight(2f)) { movingIndex = null }
                        }
                    }
                    if (editingIndex == index && exercise != null) {
                        val requestedTarget = draftTarget.toIntOrNull()
                        val validTarget = targetValid(item, exercise, requestedTarget)
                        val candidate = item.copyJson().put("sets", draftSets)
                            .put("target", if (validTarget) requestedTarget else item.i("target", 1))
                        val safe = missionCustomDose(store, exercise, candidate)
                        val nextSets = if (draftSets == Int.MAX_VALUE) draftSets else draftSets + 1
                        val next = missionCustomDose(store, exercise, candidate.copyJson().put("sets", nextSets))
                        val canIncrease = nextSets > draftSets && next.i("sets") >= nextSets
                        Column(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            BoxWithConstraints(Modifier.fillMaxWidth()) {
                                val seriesField:@Composable (Modifier)->Unit={ modifier->
                                    Column(modifier,verticalArrangement=Arrangement.spacedBy(5.dp)){
                                        HText("Series",size=16,color=colors.muted)
                                        MissionSetStepper(draftSets,canIncrease,
                                            onDecrease={draftSets=(draftSets-1).coerceAtLeast(1)},
                                            onIncrease={if(canIncrease)draftSets=nextSets})
                                    }
                                }
                                val targetField:@Composable (Modifier)->Unit={ modifier->
                                    HInput(draftTarget,{value->
                                        if(value.length<=3&&value.all{it in '0'..'9'}){
                                            draftTarget=value;inputError=""
                                        }
                                    },if(unit=="sec")"Segundos" else "Repeticiones",
                                        modifier.testTag("missionCustomTarget"),number=true)
                                }
                                // Preserve 48dp +/- touch targets, even on a very narrow
                                // viewport or a tablet column split. Never squeeze three cells.
                                if(maxWidth>=300.dp)Row(Modifier.fillMaxWidth(),
                                    horizontalArrangement=Arrangement.spacedBy(8.dp),
                                    verticalAlignment=Alignment.Top){
                                    seriesField(Modifier.weight(1.15f))
                                    targetField(Modifier.weight(1f))
                                }else Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
                                    seriesField(Modifier.fillMaxWidth())
                                    targetField(Modifier.fillMaxWidth())
                                }
                            }
                            if (!canIncrease) HText("El límite de series de este ejercicio respeta las reglas de seguridad.",
                                size = 12, color = colors.muted)
                            if (validTarget && (safe.i("sets") != draftSets || safe.i("target") != requestedTarget)) {
                                HText("Ajuste permitido por las reglas: ${safe.i("sets")} series × ${safe.i("target")}${if (unit == "sec") " s" else " rep."}.",
                                    size = 13, color = colors.accent)
                            }
                            if (inputError.isNotBlank()) HText(inputError, size = 13, color = colors.accent)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                HButton("Quitar ejercicio", Modifier.weight(1f)) {
                                    items.removeAt(index); editingIndex = null; inputError = ""
                                }
                                HButton("Listo", Modifier.weight(1f).testTag("missionCustomDone"), primary = true) { finishEdit() }
                            }
                        }
                    }
                    if (index != items.lastIndex) HunterWindowHeaderDivider()
                }
            }
        }
    }, second = {
        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
            horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Box(Modifier.width(3.dp).height(28.dp).clip(RoundedCornerShape(2.dp)).background(colors.accent))
            Heading("Objetivos personales", size = 22)
        }
        if (tasks.isNotEmpty()) HPanel(decor = false, padding = 8) {
            tasks.forEachIndexed { index, task ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    HText(task, Modifier.weight(1f), size = 15)
                    MissionEditorIconButton("×", "Quitar objetivo $task") { tasks.removeAt(index) }
                }
                if (index != tasks.lastIndex) HunterWindowHeaderDivider()
            }
        }
        if (addingTask) {
            HInput(newTask, { newTask = it }, "Nuevo objetivo")
            HButton("Añadir objetivo", enabled = newTask.isNotBlank()) {
                tasks.add(newTask); newTask = ""; addingTask = false
            }
        } else HButton("+ Añadir objetivo") { addingTask = true }
    })

    HButton("Guardar cambios", Modifier.fillMaxWidth().testTag("missionCustomSave"), primary = true) {
        if (finishEdit()) ui.attempt {
            require(title.isNotBlank()) { "Escribe un nombre para la misión" }
            val savedTasks = tasks.toList() + newTask.takeIf { it.isNotBlank() }.let { if (it == null) emptyList() else listOf(it) }
            store.customize(date, items.toList(), savedTasks, title)
            ui.back(); ui.message("Misión guardada")
        }
    }

    if (picker) {
        val selected = items.map { store.catalog.byId[it.s("id")]?.id ?: it.s("id") }.toSet()
        val initial = items.firstNotNullOfOrNull { row ->
            store.catalog.byId[row.s("id")]?.let { missionPickerCategory(store.catalog, it) }
        } ?: Category.UPPER
        MissionExercisePicker(store, initial, selected, onDismiss = { picker = false }) { exercise ->
            // Check again at click time, including aliases and the current profile.
            val ids = items.map { store.catalog.byId[it.s("id")]?.id ?: it.s("id") }.toSet()
            if (missionPickerBlockedReason(store, exercise, store.adjusted(), ids) == null) {
                val kind = when (exercise.type) { "cardio" -> "cardio"; "mobility" -> "recovery"; else -> "strength" }
                val dose = store.planner.libraryDose(exercise, store.adjusted(), kind)
                items.add(missionCustomDose(store, exercise, dose))
            }
        }
    }
}

@Composable
private fun MissionSetStepper(value: Int, canIncrease: Boolean, onDecrease: () -> Unit, onIncrease: () -> Unit) {
    val colors = LocalHunter.current
    val shape = RoundedCornerShape(10.dp)
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(shape)
        .background(colors.input).monarchOutline(shape),
        verticalAlignment = Alignment.CenterVertically) {
        val cell = Modifier.weight(1f).heightIn(min = 48.dp)
        Box(cell.clickable(enabled = value > 1, role = Role.Button,onClick = onDecrease)
            .semantics { contentDescription = "Reducir series" }, contentAlignment = Alignment.Center) {
            HText("−", size = 19, color = if (value > 1) colors.text else colors.muted)
        }
        Box(Modifier.width(1.dp).height(28.dp).background(colors.line))
        Box(cell, contentAlignment = Alignment.Center) { HText(value.toString(), size = 17, bold = true) }
        Box(Modifier.width(1.dp).height(28.dp).background(colors.line))
        Box(cell.clickable(enabled = canIncrease, role = Role.Button,onClick = onIncrease)
            .semantics { contentDescription = "Aumentar series" }, contentAlignment = Alignment.Center) {
            HText("+", size = 19, color = if (canIncrease) colors.text else colors.muted)
        }
    }
}

@Composable
private fun MissionExercisePicker(
    store: NativeStore, initial: Category, selected: Set<String>,
    onDismiss: () -> Unit, onAdd: (Exercise) -> Unit
) {
    var category by remember { mutableStateOf(initial) }
    var query by remember { mutableStateOf("") }
    val colors = LocalHunter.current
    val revision = store.revision.intValue
    val profile = remember(revision) { store.adjusted() }
    val entries = remember(store.catalog, category, query) { missionPickerEntries(store.catalog, category, query) }
    val availability=remember(entries,profile) {
        entries.associate { it.id to missionPickerBlockedReason(store,it,profile,emptySet()) }
    }
    val ordered=remember(entries,availability){entries.sortedBy{availability[it.id]!=null}}

    HunterAtmosphereDialog(onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = true)) {
        BoxWithConstraints(contentAlignment = Alignment.Center) {
            val landscape = LocalHunterLandscape.current
            val short = landscape && maxHeight < 480.dp
            Box(Modifier.padding(horizontal = 10.dp, vertical = if (short) 4.dp else 8.dp)
                .widthIn(max = 920.dp).fillMaxWidth().fillMaxHeight(.96f).hunterSystemWindowFrame()) {
                Column(Modifier.fillMaxSize().padding(if (short) 10.dp else 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FitnessWindowToolbar("Añadir ejercicio", onBack = onDismiss, onClose = onDismiss)
                    LazyColumn(Modifier.weight(1f).fillMaxWidth().testTag("missionCustomCatalog"),
                        verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        item { MissionPickerSearch(query,{query=it}) }
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                missionPickerCategories.chunked(3).forEach { row ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        row.forEach { choice ->
                                            HChip(trainingCategoryLabels.getValue(choice), selected = category == choice,
                                                modifier = Modifier.weight(1f)) { category = choice }
                                        }
                                        if (row.size < 3) Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        item {
                            HText("${entries.size} ejercicios · Añade los compatibles con tu perfil",
                                size = 14, color = colors.accent)
                            HunterWindowHeaderDivider()
                            if (entries.isEmpty()) HNotice("No hay ejercicios que coincidan con esta búsqueda.")
                        }
                        items(ordered, key = { it.id }) { exercise ->
                            val blocked = if(exercise.id in selected)"Ya añadido" else availability[exercise.id]
                            val equipment = exercise.equipmentKeys
                                .filter { it != "gym" || exercise.equipmentKeys.size == 1 }
                                .map(store.catalog::equipmentLabel).joinToString(" · ").ifBlank { "Peso corporal" }
                            val level = listOf("Básico", "Intermedio", "Avanzado")[
                                (CardioProgression.placementLevel(exercise) ?: exercise.raw.i("level")).coerceIn(0, 2)]
                            Column(Modifier.fillMaxWidth().background(colors.panel).padding(horizontal=9.dp,vertical=5.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Column(Modifier.weight(1f)) {
                                        HText(exercise.name, size = 15, bold = true)
                                        HText("$equipment · $level", size = 13, color = colors.muted)
                                        if (blocked != null) HText(blocked, size = 12, color = colors.muted)
                                    }
                                    val shape=RoundedCornerShape(50)
                                    Box(Modifier.size(48.dp).clip(shape).background(colors.input)
                                        .monarchOutline(shape,enabled=blocked==null)
                                        .clickable(enabled=blocked==null,role=Role.Button){onAdd(exercise)}
                                        .semantics{contentDescription="Añadir ${exercise.name}"}
                                        .testTag("missionCatalogAdd-${exercise.id}"),
                                        contentAlignment=Alignment.Center){
                                        HText(if(exercise.id in selected)"✓" else "+",size=20,bold=true,
                                            color=if(blocked==null)colors.accent else colors.muted)
                                    }
                                }
                                Box(Modifier.fillMaxWidth().height(1.dp).background(colors.line))
                            }
                        }
                    }
                    HButton("Volver a misión", Modifier.fillMaxWidth(), primary = true, onClick = onDismiss)
                }
            }
        }
    }
}


@Composable
private fun MissionPickerSearch(query:String,onChange:(String)->Unit){
    val c=LocalHunter.current
    val shape=RoundedCornerShape(12.dp)
    val interactions=remember{MutableInteractionSource()}
    val focused by interactions.collectIsFocusedAsState()
    BasicTextField(query,onChange,Modifier.fillMaxWidth().heightIn(min=48.dp).clip(shape)
        .background(c.input).monarchOutline(shape,focused=focused)
        .semantics{contentDescription="Buscar ejercicio"}.testTag("missionCustomSearch"),
        singleLine=true,textStyle=TextStyle(fontFamily=FitnessSans,fontWeight=FontWeight.Bold,
            fontSize=16.sp,color=c.text),cursorBrush=SolidColor(c.accent),interactionSource=interactions,
        decorationBox={inner->
            Row(Modifier.fillMaxWidth().heightIn(min=48.dp).padding(horizontal=12.dp),
                verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                Canvas(Modifier.size(20.dp)){
                    val radius=size.minDimension*.30f
                    val center=Offset(size.width*.41f,size.height*.41f)
                    drawCircle(c.muted,radius,center,style=Stroke(2.dp.toPx()))
                    drawLine(c.muted,Offset(center.x+radius*.72f,center.y+radius*.72f),
                        Offset(size.width*.88f,size.height*.88f),strokeWidth=2.dp.toPx())
                }
                Box(Modifier.weight(1f)){
                    if(query.isBlank())HText("Buscar ejercicio",size=16,color=c.muted)
                    inner()
                }
            }
        })
}
