package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class CatalogV4120Test {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() })

    @Test fun allCsvRowsRemainReadableEvenWhenLightCardioLeavesTheActiveLibrary() {
        val current = catalog.originalExercises.filter { it.raw.s("catalogSource")=="V41.20" }
        assertFalse(catalog.activeExercises.any { it.id=="walk" || it.id=="jog_easy" })
        assertNotNull(catalog.originalExercise("walk"))
        assertEquals(1214, current.size)
        assertEquals(1214, current.map { it.id }.toSet().size)
        assertTrue(current.all { it.raw.s("catalogSource") == "V41.20" })
        assertTrue(current.none { catalog.archivedInUpdate(it.id) })
        val restored = current.filter { it.raw.b("reactivatedV4120") }
        assertEquals(36, restored.size)
        assertTrue(restored.any { it.id == "seatedcalf_slow" })
        assertTrue(restored.all { catalog.originalExercise(it.id) === it })
    }

    @Test fun retiredToeExercisesRemainReadableButAreNotSelectable() {
        val retired = setOf("new46-bigtoestretch", "new46-shortfoot", "new46-toeyoga", "new46-toetowel")
        assertEquals(retired, CardioProgression.retiredToeIds)
        assertTrue(catalog.activeExercises.none { it.id in retired })
        assertTrue(catalog.automaticExercises.none { it.id in retired })
        assertEquals(1160, catalog.activeExercises.size)
        retired.forEach { id ->
            val old = catalog.byId.getValue(id)
            assertNotNull(catalog.originalExercise(id))
            assertTrue(catalog.isWithdrawn(id))
            assertTrue(catalog.blockedNewSelection(old))
        }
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
