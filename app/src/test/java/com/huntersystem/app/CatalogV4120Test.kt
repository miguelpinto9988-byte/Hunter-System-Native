package com.huntersystem.app

import com.huntersystem.app.planning.EligibilityPolicy
import java.io.File
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class CatalogV4120Test {
    private val assets = { path: String -> File("src/main/assets", path).readText() }
    private val catalog = Catalog(loadCatalogUpdate = true, loader = assets)
    private val rules = Rules(catalog)

    @Test fun preservesOriginalIdsAndClosesArchivedRowsToNewPlans() {
        val old = Catalog(loader = assets)
        val active = catalog.libraryExercises
        val added = active.filter { it.raw.has("catalogAssignmentV4120") }
        assertEquals(14, added.size)
        assertEquals(36, catalog.archivedV4120.size)
        assertTrue(old.byId.keys.all { it in catalog.byId })
        assertEquals(old.sportExercises.map { it.id }, catalog.sportExercises.map { it.id })
        assertEquals(old.expansionExercises.map { it.id }, catalog.expansionExercises.map { it.id })
        for (id in catalog.archivedV4120) {
            val exercise = catalog.byId.getValue(id)
            assertEquals(old.byId.getValue(id).name, exercise.name)
            assertTrue(active.none { it.id == id })
            assertFalse(rules.compatible(exercise, obj()))
            assertTrue(catalog.trainingRoutines.none { r -> r.a("items").objects().any { it.s("id") == id } })
        }
        val technical = added.filter(catalog::technicalOnly)
        assertEquals(8, technical.size)
        assertTrue(technical.all { e -> catalog.classification(e.id) != null && catalog.automaticExercises.none { it.id == e.id } })
    }

    @Test fun onlyOptedInAdultsWithExactEquipmentAndSkillAreEligible() {
        val row = catalog.byId.getValue("elite4120-seal-row")
        val level = obj("age" to 31, "difficulty" to "intermediate", "equipment" to "db",
            "dumbbellsAvailable" to true, "load" to 8, "dumbbellWeightsKg" to arr(listOf(8.0)),
            "bench" to true, "intensityPreference" to "moderada",
            "capabilities46" to arr(listOf("elite4120-seal-row-control")))
        assertFalse(rules.compatible(row, level))
        level.put("materials46", arr(listOf("sealbench4120")))
        assertTrue(rules.reasons(row, level).joinToString(), rules.compatible(row, level))
        assertTrue(rules.pool(level, "strength").any { it.id == row.id })
        val item = requireNotNull(MonarchActivitySource(catalog, rules, level).byId(row.id))
        val profile = requireNotNull(MonarchProfileAdapter.from(level, LocalDate.of(2024, 1, 1)))
        assertTrue(EligibilityPolicy.reason(item, profile).orEmpty(), EligibilityPolicy.compatible(item, profile))
        assertFalse(rules.compatible(row, level.copyJson().put("capabilities46", arr(emptyList<String>()))))
        assertFalse(rules.compatible(row, level.copyJson().put("intensityPreference", "baja")))
        assertFalse(rules.compatible(row, level.copyJson().put("age", 17)))
        assertFalse(rules.compatible(row, level.copyJson().put("restrictions",obj("noLoad" to true))))
        val machine = catalog.byId.getValue("elite4120-reverse-hyper")
        val gym = level.copyJson().put("equipment","gym").put("gymEquipment23",arr(listOf("machine")))
            .put("capabilities46", arr(listOf("elite4120-reverse-hyper-control")))
        assertFalse(rules.compatible(machine,gym))
        gym.put("materials46",arr(listOf("reversehyper4120")))
        assertTrue(rules.reasons(machine,gym).joinToString(), rules.compatible(machine,gym))
        assertEquals(6,catalog.automaticExercises.count { it.raw.s("catalogAssignmentV4120")=="conditional" })
    }
}
