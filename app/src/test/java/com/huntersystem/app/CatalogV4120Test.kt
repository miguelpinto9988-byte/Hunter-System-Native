package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class CatalogV4120Test {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() })

    @Test fun onlyActiveRowsAreInTheMainCatalog() {
        val current = catalog.originalExercises.filter { it.raw.s("catalogSource")=="V41.20" }
        assertFalse(catalog.activeExercises.any { it.id=="walk" || it.id=="jog_easy" })
        assertNull(catalog.originalExercise("walk"))
        assertEquals(1160, catalog.activeExercises.size)
        assertEquals(catalog.exercises, catalog.activeExercises)
        assertEquals(1152, current.size)
        assertEquals(1152, current.map { it.id }.toSet().size)
        assertTrue(current.all { it.raw.s("catalogSource") == "V41.20" })
        assertTrue(current.none { catalog.archivedInUpdate(it.id) })
        val restored = current.filter { it.raw.b("reactivatedV4120") }
        assertEquals(36, restored.size)
        assertTrue(restored.any { it.id == "seatedcalf_slow" })
        assertTrue(restored.all { catalog.originalExercise(it.id) === it })
    }

    @Test fun removedCardioIsReadableOnlyThroughHistory() {
        val historical = catalog.byId.values.distinctBy { it.id }.filter { it.raw.b("retiredCardio") }
        assertEquals(58, historical.size)
        val index = org.json.JSONObject(catalog.text("monarca3d/index.json"))
        val retiredIds = historical.map { it.id }.toSet()
        for (e in historical) {
            assertNull(catalog.originalExercise(e.id))
            assertNull(catalog.classification(e.id))
            assertTrue(e.raw.b("historicalRecordOnly") && catalog.blockedNewSelection(e))
            assertTrue(e.name.isNotBlank() && e.unit in listOf("sec","reps") && !index.has(e.id))
        }
        val templates = org.json.JSONArray(catalog.text("routines.json")).objects()
        assertEquals(388, templates.size)
        assertTrue(templates.none { routine ->
            routine.a("items").objects().any { it.s("id") in retiredIds } ||
                routine.o("sourceSequence").a("steps").objects().any { it.s("exerciseId") in retiredIds }
        })
        // Assigned days retain a snapshot, independent of the removed template.
        val oldDay = obj("routineId" to "own18-cardio-0-brief-body",
            "items" to arr(listOf(obj("id" to "walk", "unit" to "sec", "sets" to 1, "target" to 30))))
        val steps = Planner(catalog, Rules(catalog)).steps(oldDay, obj("difficulty" to "basic"))
        assertTrue(steps.any { it.s("id")=="walk" && it.s("unit")=="sec" })
    }

    @Test fun withdrawnToeExercisesKeepHistoricalRecordsButNoNewDemoOrSelection() {
        val ids = setOf("new46-bigtoestretch", "new46-shortfoot", "new46-toeyoga", "new46-toetowel")
        val index = org.json.JSONObject(catalog.text("monarca3d/index.json"))
        for (id in ids) {
            val e = checkNotNull(catalog.byId[id])
            assertTrue(e.raw.b("retiredV4") && e.raw.b("historicalRecordOnly"))
            assertNull(catalog.originalExercise(id))
            assertNull(catalog.classification(id))
            assertTrue(catalog.blockedNewSelection(e))
            assertTrue(catalog.automaticExercises.none { it.id == id })
            assertFalse(index.has(id))
        }
        val oldDay = obj("items" to arr(listOf(obj("id" to "new46-toeyoga", "unit" to "sec", "sets" to 1, "target" to 30))))
        val steps = Planner(catalog, Rules(catalog)).steps(oldDay, obj("difficulty" to "basic"))
        assertTrue(steps.any { it.s("id") == "new46-toeyoga" && it.s("unit") == "sec" })
        assertEquals(catalog.activeExercises.map { it.id }.toSet(), index.keys().asSequence().toSet())
    }

    @Test fun consultationOnlyAndLegacyExercisesAreNotAutoSelected() {
        assertEquals(28, catalog.exercises.count(catalog::technicalOnly))
        assertEquals(6, catalog.exercises.count { it.raw.s("catalogAssignmentV4120") == "conditional" })
        assertTrue(catalog.automaticExercises.none(catalog::technicalOnly))
        assertTrue(catalog.automaticExercises.all { catalog.originalExercise(it.id) != null })
        assertNotNull(catalog.byId["sport-futbol-sole"])
        assertNull(catalog.originalExercise("sport-futbol-sole"))
    }
}
