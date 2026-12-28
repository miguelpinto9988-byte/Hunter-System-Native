package com.huntersystem.app

import android.content.ContextWrapper
import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class ProfileRoutinePickerOnDeviceTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun durationPickerAndEquipmentWorkWithoutFixedExerciseCount() {
        val workspace = java.util.concurrent.atomic.AtomicReference<File>()
        val testedStore = java.util.concurrent.atomic.AtomicReference<NativeStore>()
        try {
            compose.activityRule.scenario.onActivity { activity ->
                val files = File(activity.cacheDir, "profile-picker-" + UUID.randomUUID()).apply { mkdirs() }
                workspace.set(files)
                val store = NativeStore(object : ContextWrapper(activity) {
                    override fun getFilesDir(): File = files
                })
                // Seed only valid identity and defaults. The real registration
                // renders and changes its own draft in the running Android app.
                store.saveProfile(obj("name" to "Prueba Android", "age" to 28, "trainingMode" to "routines",
                    "minutes" to 30, "difficulty" to "basic", "blockMode22" to "rounds", "restSeconds" to 60,
                    "equipment" to "body", "bodyAvailable" to true, "dumbbellsAvailable" to false, "load" to 0,
                    "materials46" to org.json.JSONArray(), "gymEquipment23" to org.json.JSONArray(), "dumbbellWeightsKg" to org.json.JSONArray()))
                testedStore.set(store)
                val ui = NativeUi(store)
                val registration = ProfileRegistration(ui)
                activity.setContent { HunterTheme(store) {
                    ComposeHunterProfile(ui, registration, overlayOpen = false) { _, _, _ -> }
                } }
            }
            compose.onNodeWithText("SIGUIENTE").performClick()
            val time = compose.onNodeWithTag("profile-picker:Tiempo disponible")
            val rest = compose.onNodeWithTag("profile-picker:Descanso")
            val organization = compose.onNodeWithTag("profile-picker:Organización")
            time.performScrollTo().assert(hasText("30 minutos"))
            compose.onNodeWithText("Cantidad de ejercicios").assertDoesNotExist()

            rest.performScrollTo()
            val t = time.getUnclippedBoundsInRoot()
            val r = rest.getUnclippedBoundsInRoot()
            val o = organization.getUnclippedBoundsInRoot()
            val tw = t.right.value - t.left.value
            val rw = r.right.value - r.left.value
            val sameRow = abs(r.top.value - o.top.value) < 4f
            assertTrue("Time must occupy the full card width",
                abs(t.left.value - r.left.value) < 4f && abs(t.right.value - o.right.value) < 4f &&
                    (if (sameRow) tw > rw else abs(tw - rw) < 4f))

            fun select(id: Int) {
                time.performScrollTo().performClick()
                val menu = compose.onNodeWithTag("profile-menu:Tiempo disponible")
                menu.assertIsDisplayed()
                compose.onNodeWithTag("profile-option:Tiempo disponible:$id").performScrollTo().performClick()
                menu.assertDoesNotExist()
                time.assert(hasText("$id minutos"))
            }
            select(15)
            select(10)
            // The quick selector is directly visible with no mandatory expansion.
            val body=compose.onNodeWithTag("profile-gear:body")
            body.performScrollTo().assertIsDisplayed().assertIsOn()
            compose.onNodeWithTag("profile-gear:db").performScrollTo().performClick()
            compose.onNodeWithText("2 kg").performScrollTo().performClick()
            compose.onNodeWithText("4 kg").performScrollTo().performClick()
            compose.onNodeWithTag("profile-gear:gym").performScrollTo().performClick()
            compose.onNodeWithTag("profile-group:gym-basic").performScrollTo().performClick()
            compose.onNodeWithTag("profile-group:gym-cardio").performScrollTo().performClick()

            compose.onNodeWithTag("profile-personalize-equipment").performScrollTo().performClick()
            compose.onNodeWithTag("profile-entry-home").performScrollTo().performClick()
            compose.onNodeWithTag("profile-detail-group:home").performScrollTo().performClick()
            compose.onNodeWithTag("profile-group-open:home").performScrollTo().performClick()
            compose.onNodeWithTag("profile-item:mat").performScrollTo().assertIsOn()
            compose.onNodeWithTag("profile-item:chair").performScrollTo().assertIsOn()
            compose.onNodeWithTag("profile-item:wall").performScrollTo().performClick().assertIsOff()
            compose.onNodeWithTag("profile-detail-done").assertIsDisplayed().performClick()
            compose.onNodeWithTag("profile-personalize-equipment").performScrollTo().performClick()
            compose.onNodeWithTag("profile-entry-gym").performScrollTo().performClick()
            compose.onNodeWithTag("profile-group-open:gym-cardio").performScrollTo().performClick()
            compose.onNodeWithTag("profile-item:gym_bike").performScrollTo().assertIsOn()
            compose.onNodeWithTag("profile-item:gym_rower").performScrollTo().performClick().assertIsOff()
            compose.onNodeWithTag("profile-detail-done").assertIsDisplayed().performClick()

            // Navigate and save through the same four-step editor, preserving
            // the existing registration/storage code and independent flags.
            compose.onNodeWithText("SIGUIENTE").performClick()
            compose.onNodeWithTag("profile-gallery-character").performScrollTo().performClick()
            compose.onNodeWithTag("profile-character:hunter-female").performScrollTo().performClick()
            compose.onNodeWithText("APLICAR").performClick()
            compose.onNodeWithTag("profile-gallery-scene").performScrollTo().performClick()
            compose.onNodeWithTag("profile-scene:biblioteca-lunar").performScrollTo().performClick()
            compose.onNodeWithText("APLICAR").performClick()
            compose.onNodeWithText("SIGUIENTE").performClick()
            compose.onNodeWithText("He revisado mi información y deseo activar mi perfil de cazador.")
                .performScrollTo().performClick()
            compose.onNodeWithText("GUARDAR CAMBIOS").performClick()
            compose.waitUntil(timeoutMillis=90000){testedStore.get()?.profile?.s("equipment")=="gym"}
            val saved=checkNotNull(testedStore.get().profile)
            assertTrue(saved.b("bodyAvailable")&&saved.b("dumbbellsAvailable"))
            assertTrue(saved.a("dumbbellWeightsKg").length()==2)
            val materials=saved.a("materials46").strings()
            assertTrue("mat" in materials&&"chair" in materials&&"wall" !in materials)
            val machines=saved.a("gymEquipment23").strings()
            assertTrue("bike" in machines&&"rower" !in machines&&"cardio" !in machines)
            assertTrue("machine" in machines&&"cable" in machines&&"barbell" in machines&&"bench" in machines)

        } finally { workspace.get()?.deleteRecursively() }
    }
}

