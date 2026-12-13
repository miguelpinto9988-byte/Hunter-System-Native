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
                    "minutes" to 30, "difficulty" to "basic", "blockMode22" to "rounds", "restSeconds" to 60))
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
            val showEquipment = compose.onNodeWithText("Ver equipo")
            val hideEquipment = compose.onNodeWithText("Cerrar equipo")
            val bodyWeight = compose.onNodeWithText("Peso corporal / sin equipo")
            compose.onNodeWithText("Equipamiento disponible").assertDoesNotExist()
            bodyWeight.assertDoesNotExist()
            showEquipment.performScrollTo().performClick()
            bodyWeight.performScrollTo().assertIsDisplayed()
            hideEquipment.performScrollTo().performClick()
            bodyWeight.assertDoesNotExist()
            showEquipment.assertExists()
        } finally { workspace.get()?.deleteRecursively() }
    }
}
