package com.huntersystem.app

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.huntersystem.app.planning.LoadReason
import com.huntersystem.app.planning.LoadReview

internal fun formatExerciseLoad(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else value.toString().replace('.', ',')

@Composable
internal fun LoadRecommendationCard(
    review: LoadReview,
    unit: LoadContextUnit,
    canFill: Boolean,
    onUse: (Double) -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val reference = review.reference
    val label = if (unit == LoadContextUnit.DUMBBELL) "kg por mancuerna" else "kg"
    val candidate = reference.candidateKg
    val remembered = reference.rememberedKg
    val title = when {
        candidate != null -> "Prueba ${formatExerciseLoad(candidate)} $label"
        remembered != null && review.reason in setOf(LoadReason.SUPPRESSED, LoadReason.RECENT_RISK,
            LoadReason.NO_REP_TARGET, LoadReason.CURRENT_SESSION) ->
            "Referencia registrada: ${formatExerciseLoad(remembered)} $label"
        remembered != null -> "Mantén ${formatExerciseLoad(remembered)} $label"
        review.reason == LoadReason.NO_EQUIPMENT -> "Identifica el equipo"
        else -> "Aún no hay una carga sugerida"
    }
    val reason = when (review.reason) {
        LoadReason.NO_EQUIPMENT -> "Indica la máquina o el equipo para consultar los registros del mismo equipo."
        LoadReason.NO_HISTORY -> "Todavía no hay una sesión completa con carga confirmada para este ejercicio y equipo."
        LoadReason.SUPPRESSED -> "La progresión no sugiere una subida en las condiciones de esta sesión."
        LoadReason.NO_REP_TARGET -> "No hay un objetivo de repeticiones aplicable para proponer una subida."
        LoadReason.RECENT_RISK -> "La progresión no propone una subida porque detectó esfuerzo alto o una sesión incompleta reciente."
        LoadReason.NEED_SESSIONS -> "Hacen falta dos sesiones recientes completas para proponer una subida."
        LoadReason.NEED_COMPARABLE_LOAD -> "Las dos últimas sesiones no tienen una carga confirmada y comparable en todas sus series."
        LoadReason.NEED_EFFORT -> "No consta un esfuerzo de 1 a 3 para esta categoría en ambas sesiones, como exige la progresión para sugerir una subida."
        LoadReason.NEED_REPS -> "No todas las series de las últimas dos sesiones alcanzaron el objetivo de ${review.upperReps?.let(::formatExerciseLoad) ?: "repeticiones"}."
        LoadReason.NO_NEXT_WEIGHT -> "Cumpliste las condiciones de progresión, pero no hay un peso mayor disponible registrado."
        LoadReason.READY -> "Dos sesiones recientes alcanzaron el objetivo de ${review.upperReps?.let(::formatExerciseLoad) ?: "repeticiones"} con la misma carga y esfuerzo de 1 a 3. Es el siguiente peso disponible registrado."
        LoadReason.CURRENT_SESSION -> "La sesión ya tiene series registradas. La tarjeta las usa como referencia y no modifica ninguna."
    }
    HPanel(padding = 15) {
        Eyebrow("CARGA PARA ESTA SESIÓN")
        HText(title, size = 20, bold = true)
        HText(reason, size = 15, color = LocalHunter.current.muted)
        if (review.evidence.isNotEmpty()) {
            HButton(if (expanded) "Ocultar registros" else "Ver registros", Modifier.fillMaxWidth()) {
                expanded = !expanded
            }
            if (expanded) {
                review.evidence.forEach { row ->
                    val series = row.loads.mapIndexed { index, kg ->
                        val reps = row.repetitions.getOrNull(index)
                        if (kg == null || !kg.isFinite() || reps == null || !reps.isFinite())
                            "${index + 1}.ª: sin confirmación comparable"
                        else "${index + 1}.ª: ${formatExerciseLoad(reps)} reps · ${formatExerciseLoad(kg)} $label"
                    }
                    val effort = row.categoryEffort?.let { " · RPE $it" }.orEmpty()
                    HText("${row.date}$effort", size = 15, bold = true)
                    HText(series.joinToString("\n"), size = 14, color = LocalHunter.current.muted)
                }
            }
        }
        val useKg = candidate ?: remembered?.takeUnless { review.reason in setOf(
            LoadReason.SUPPRESSED, LoadReason.RECENT_RISK, LoadReason.NO_REP_TARGET
        ) }
        if (canFill && useKg != null) {
            HButton("Usar ${formatExerciseLoad(useKg)} $label", Modifier.fillMaxWidth()) { onUse(useKg) }
            HText("Solo rellena la carga. La serie no se guarda hasta que la confirmes.",
                size = 14, color = LocalHunter.current.muted)
        }
    }
}
