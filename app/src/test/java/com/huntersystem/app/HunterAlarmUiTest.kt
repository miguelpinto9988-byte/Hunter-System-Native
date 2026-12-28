package com.huntersystem.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import org.json.JSONArray
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode
import java.time.LocalTime

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HunterAlarmUiTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()

    @Test fun digitalClockUsesRealTwelveHourValuesAcrossTheFullDay(){
        assertEquals("--:--",alarmClockDigits(null))
        assertEquals("",alarmClockPeriod(null))
        for(hour in 0..23){
            val time=LocalTime.of(hour,5)
            val expected=if(hour%12==0)12 else hour%12
            assertEquals(expected.toString().padStart(2,'0')+":05",alarmClockDigits(time))
            assertEquals(if(hour<12)"a. m." else "p. m.",alarmClockPeriod(time))
        }
    }

    @Test(timeout=120000) fun reminderEntryCanCreateEditToggleAndDeleteWithoutChangingRoutineData(){
        val context=ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter{it.name.startsWith("hunter-system-native")}
            ?.forEach{it.delete()}
        val store=NativeStore(context)
        val profile=JSONArray(javaClass.classLoader!!.getResource("groups-golden.json")!!.readText())
            .objects()[7].o("p").copyJson().put("name","Recordatorios QA").put("animate",false)
        store.saveProfile(profile)
        // Sólo datos sintéticos del test, sin dependencia de la autorización real de Android.
        HunterAlarms.persist(store,emptyList())
        val ui=NativeUi(store)
        val logsBefore=store.logs.toString()
        compose.setContent{HunterTheme(store){HunterRoot(ui)}}
        compose.runOnIdle{ui.open("reminders")}
        compose.onNodeWithTag("alarm-permissions").performScrollTo().performClick()
        compose.onNodeWithText("Autorizar notificaciones").assertExists()
        compose.onNodeWithTag("alarm-permissions").performClick()

        compose.onNodeWithTag("alarm-new").performScrollTo().performClick()
        compose.onNodeWithTag("alarm-editor").assertExists()
        compose.onNode(hasSetTextAction() and hasAnyAncestor(hasTestTag("alarm-name")))
            .performTextReplacement("Entrenamiento QA")
        compose.onNodeWithTag("alarm-change-time").performScrollTo().performClick()
        compose.onNodeWithTag("alarm-hour-picker").assertExists()
        // Aplicar sin editar confirma que el reloj circular conserva exactamente la hora inicial.
        compose.onNodeWithText("Aplicar hora").performScrollTo().performClick()
        compose.onNodeWithTag("alarm-hour-picker").assertDoesNotExist()
        compose.onNodeWithTag("alarm-day:7").performScrollTo().performClick()
        compose.onNodeWithTag("alarm-tone:soft").performScrollTo().performClick()
        compose.onNode(hasSetTextAction() and hasAnyAncestor(hasTestTag("alarm-note")))
            .performScrollTo().performTextReplacement("Nota QA")
        compose.onNodeWithText("Guardar").performClick()
        compose.onNodeWithTag("alarm-editor").assertDoesNotExist()
        lateinit var alarm:HunterAlarm
        compose.runOnIdle{
            alarm=HunterAlarms.list(store).single()
            assertEquals("Entrenamiento QA",alarm.title)
            assertEquals(LocalTime.of(18,0),alarm.time)
            assertEquals((1..6).toSet(),alarm.days)
            assertEquals("soft",alarm.tone)
            assertEquals("Nota QA",alarm.detail)
            assertTrue(alarm.enabled)
        }
        compose.onNodeWithTag("alarm-toggle:${alarm.id}").performScrollTo().performClick()
        compose.runOnIdle{assertFalse(HunterAlarms.list(store).single().enabled)}
        compose.onNodeWithTag("alarm-edit:${alarm.id}").performScrollTo().performClick()
        compose.onNodeWithText("Cancelar").performClick()
        compose.runOnIdle{assertEquals(alarm.copy(enabled=false),HunterAlarms.list(store).single())}
        compose.onNodeWithTag("alarm-edit:${alarm.id}").performScrollTo().performClick()
        compose.onNodeWithTag("alarm-delete").performScrollTo().performClick()
        compose.onNodeWithText("Eliminar").performClick()
        compose.runOnIdle{
            assertTrue(HunterAlarms.list(store).isEmpty())
            assertEquals(logsBefore,store.logs.toString())
        }
    }
}
