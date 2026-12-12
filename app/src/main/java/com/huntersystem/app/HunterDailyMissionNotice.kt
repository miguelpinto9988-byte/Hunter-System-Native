package com.huntersystem.app

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

internal data class HunterDailyMissionRow(val title: String, val dose: String? = null)
internal data class HunterDailyMissionNotice(
    val title: String,
    val minutes: Int,
    val exercises: List<HunterDailyMissionRow>,
    val tasks: List<HunterDailyMissionRow>,
    val restDay: Boolean
)

private const val SEEN_DAILY_MISSION = "last-local-date"

@Synchronized
internal fun NativeStore.claimDailyMissionNotice(date: String): Boolean {
    if (profile == null || readError != null || activeLog(logs.optJSONObject(date)) ||
        state.o("guidedSessions").has(date) || MonarchCardioTimer.hasOngoingBlock()) return false
    val prefs = context.getSharedPreferences("hunter-daily-mission-notice", Context.MODE_PRIVATE)
    if (prefs.getString(SEEN_DAILY_MISSION, "").orEmpty() >= date) return false
    return prefs.edit().putString(SEEN_DAILY_MISSION, date).commit()
}

/** Never uses log(), toggles a task, or makes a new routine. */
internal fun NativeStore.dailyMissionNotice(date: String): HunterDailyMissionNotice {
    val plan = day(date)
    val existing = logs.optJSONObject(date)
    val rows = (existing?.a("items") ?: plan.a("items")).objects()
        .filterNot { it.b("archived") }
        .mapNotNull { item ->
            val exercise = catalog.byId[item.s("id")] ?: return@mapNotNull null
            val dose = item.i("sets").takeIf { it in 1..60 }?.let { count ->
                hunterMissionDoseLabel(
                    List(count) { planner.seriesTarget(item, it) },
                    timed = item.s("unit", exercise.unit) == "sec", perSide = exercise.sides
                )
            }
            HunterDailyMissionRow(exercise.name, dose)
        }
    val tasks = (existing?.a("missionTasks") ?: plan.a("tasks")).objects()
        .map { HunterDailyMissionRow(it.s("text", "Actividad programada")) }
    val seconds = maxOf(plan.i("coordinatedSeconds"), plan.i("learnedEstimatedSeconds"))
    return HunterDailyMissionNotice(
        plan.s("title", "Tu rutina de hoy"), (seconds.coerceAtLeast(0) + 59) / 60,
        rows, tasks, plan.s("kind") == "rest"
    )
}

@Composable
internal fun HunterDailyMissionDialog(
    notice: HunterDailyMissionNotice,
    onDismiss: () -> Unit,
    onViewRoutine: () -> Unit
) {
    val c = LocalHunter.current
    val shape = HunterMissionWindowShape
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        BoxWithConstraints(
            Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            val wide = maxWidth >= 570.dp && maxWidth > maxHeight
            val short = maxHeight < 440.dp
            val inset = if (short) 12.dp else 18.dp
            Column(
                Modifier.widthIn(max = if (wide) 700.dp else 472.dp).fillMaxWidth().heightIn(max = maxHeight)
                    .clip(shape).background(c.bg).hunterMissionNotificationRim(c.accent, c.isLight)
                    .hunterWindowComets(shape, c.accent, c.isLight).testTag("hunter-daily-missions")
                    .padding(inset),
                verticalArrangement = Arrangement.spacedBy(if (short) 6.dp else 10.dp)
            ) {
                HunterCenteredWindowBanner("Notificación del sistema", size = 16)
                Column(
                    Modifier.weight(1f, fill = false).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(if (short) 6.dp else 8.dp)
                ) {
                    Heading("Misiones de hoy", size = if (short) 22 else 27)
                    if (notice.title.isNotBlank() && notice.title != "Misiones de hoy") {
                        val duration = if (notice.minutes > 0) " · ≈ ${notice.minutes} min con descansos" else ""
                        HText(notice.title + duration, size = 14, color = c.muted)
                    }
                    if (notice.exercises.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            HText("Ejercicio", size = 12, color = c.muted, bold = true)
                            HText("Series × repeticiones o tiempo", size = 12, color = c.muted, bold = true)
                        }
                        notice.exercises.forEach { HunterDailyMissionReadOnlyRow(it) }
                    }
                    if (notice.tasks.isNotEmpty()) {
                        HText("Tareas personales", size = 12, color = c.muted, bold = true)
                        notice.tasks.forEach { HunterDailyMissionReadOnlyRow(it) }
                    }
                    if (notice.exercises.isEmpty() && notice.tasks.isEmpty())
                        HText(if (notice.restDay) "Hoy toca descanso." else "No hay actividades programadas para hoy.",
                            size = 15, color = c.muted)
                }
                HunterWindowHeaderDivider()
                if (wide || short) Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HButton("Ahora no", Modifier.weight(1f), onClick = onDismiss)
                    HButton("Ver rutina del día", Modifier.weight(2f), primary = true, onClick = onViewRoutine)
                } else {
                    HButton("Ver rutina del día", Modifier.fillMaxWidth(), primary = true, onClick = onViewRoutine)
                    HButton("Ahora no", Modifier.fillMaxWidth(), onClick = onDismiss)
                }
            }
        }
    }
}

@Composable
private fun HunterDailyMissionReadOnlyRow(row: HunterDailyMissionRow) {
    val colors = LocalHunter.current
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(colors.panel)
        .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HText(row.title, Modifier.weight(1f), size = 15, bold = true)
        row.dose?.let { HText(it, size = 14, color = colors.accent, bold = true) }
    }
}
