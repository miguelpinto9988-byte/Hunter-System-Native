package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Hunter2000CatalogTest {
    private val catalog = Catalog(loader = { File("src/main/assets", it).readText() })

    @Test fun removedCatalogsAreNotPackagedAndRecordsStillResolve() {
        for (id in listOf("hx_core_0002", "sport-futbol-sole", "performance-outdoor-run")) {
            val e = checkNotNull(catalog.byId[id])
            assertNotEquals("", e.name)
            assertNull(catalog.classification(id))
            assertTrue(catalog.blockedNewSelection(e))
            assertTrue(catalog.exercises.none { it.id == id })
            assertTrue(catalog.automaticExercises.none { it.id == id })
        }
        listOf("catalog-hunter2000-extra.json", "catalog-sports.json", "performance-exercises.json")
            .forEach { assertFalse(File("src/main/assets", it).exists()) }
    }
}
