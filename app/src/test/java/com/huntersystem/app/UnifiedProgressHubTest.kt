package com.huntersystem.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import org.json.JSONArray
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class UnifiedProgressHubTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
    private lateinit var store:NativeStore
    private lateinit var ui:NativeUi

    @Before fun prepare(){
        val context=ApplicationProvider.getApplicationContext<Context>()
        context.filesDir.listFiles()?.filter{it.name.startsWith("hunter-system-native")}?.forEach{it.delete()}
        store=NativeStore(context)
        val fixture=checkNotNull(javaClass.classLoader?.getResource("groups-golden.json")).readText()
        val profile=JSONArray(fixture).objects()[7].o("p").copyJson()
            .put("name","Cazador").put("animate",false)
        store.saveProfile(profile)
        ui=NativeUi(store)
        compose.setContent{HunterTheme(store){HunterRoot(ui)}}
    }

    @Test(timeout=90000) fun missionsAndPanelOpenSameProgressHubAndKeepWeeklyGraph(){
        for(tab in listOf("home","plan")){
            compose.runOnIdle{ui.go(tab)}
            compose.onAllNodesWithText("Tu progreso").assertCountEquals(1)
            compose.onAllNodesWithContentDescription("Sin series registradas",substring=true).assertCountEquals(7)
            compose.onAllNodesWithText("Ver progreso").assertCountEquals(1)
            compose.onNodeWithText("Ver progreso").performScrollTo().performClick()
            compose.runOnIdle{assertEquals("stats",ui.tab)}
            compose.onNodeWithText("Esta semana").assertExists()
            compose.onNodeWithText("Completadas").assertExists()
            compose.onNodeWithText("Omitidas").assertExists()
            compose.onNodeWithText("Pendientes").assertExists()
            compose.onNodeWithText("Sin datos suficientes").assertExists()
            compose.onNodeWithText("Estadísticas").assertExists()
            compose.onNodeWithText("Ajustar próximas misiones").assertExists()
        }
    }

    @Test(timeout=90000) fun missionWeekDatesAndRealGraphShareOneCardAboveSelectedMission(){
        compose.runOnIdle{ui.go("plan")}
        val current=LocalDate.parse(today())
        val monday=current.minusDays((current.dayOfWeek.value-1).toLong())
        val card=hasTestTag("missions-week-progress")
        val withinCard=hasAnyAncestor(card)
        compose.onAllNodes(card,useUnmergedTree=true).assertCountEquals(1)
        compose.onNode(hasText("Tu progreso") and withinCard,useUnmergedTree=true).assertExists()
        compose.onAllNodes(hasContentDescription("Sin series registradas",substring=true) and withinCard,
            useUnmergedTree=true).assertCountEquals(7)
        compose.onAllNodes(hasText("Ver progreso") and withinCard,useUnmergedTree=true).assertCountEquals(1)
        compose.onNodeWithText("REVISAR OTRAS FECHAS",substring=true).assertDoesNotExist()
        repeat(7){offset->
            val date=monday.plusDays(offset.toLong()).toString()
            compose.onNode(hasTestTag("mission-week-date:$date") and withinCard,useUnmergedTree=true).assertExists()
        }
        val todayTag="mission-selected-summary:$current"
        val panelBounds=compose.onNodeWithTag("missions-week-progress",useUnmergedTree=true).getUnclippedBoundsInRoot()
        val missionBounds=compose.onNodeWithTag(todayTag,useUnmergedTree=true).getUnclippedBoundsInRoot()
        assertTrue("La tarjeta unificada debe quedar encima de la misión",panelBounds.bottom<=missionBounds.top)
        val beforeLogs=compose.runOnIdle{store.logs.toString()}
        val another=if(current==monday)monday.plusDays(1) else monday
        compose.onNodeWithTag("mission-week-date:$current").assertIsSelected()
        compose.onNodeWithTag("mission-week-date:$another").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag("mission-selected-summary:$another").assertExists()
        compose.onNodeWithTag(todayTag).assertDoesNotExist()
        compose.onNodeWithTag("mission-week-date:$current").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithTag(todayTag).assertExists()
        // Consultar el plan no registra ejercicios ni inventa series.
        compose.runOnIdle{assertEquals(beforeLogs,store.logs.toString())}
    }

    @Test(timeout=90000) fun welcomeShortcutOpensRemindersWithoutDuplicatingMissionHeader(){
        compose.runOnIdle{ui.go("home")}
        compose.onAllNodesWithText("Avisos").assertCountEquals(1)
        compose.onNodeWithText("Avisos").performScrollTo().performClick()
        compose.runOnIdle{assertEquals("reminders",ui.stack.last().type);ui.back();ui.go("plan")}
        compose.onNodeWithText("Avisos").assertDoesNotExist()
    }

    @Test(timeout=90000) fun panelRemovesRedundantShortcutsAndRetainsGoalsAndAcademy(){
        compose.runOnIdle{ui.go("home")}
        compose.onNodeWithText("Accesos rápidos",ignoreCase=true).assertDoesNotExist()
        compose.onNodeWithText("Mis metas").assertExists()
        compose.onNodeWithText("VER TODAS",substring=true).performScrollTo().performClick()
        compose.runOnIdle{assertEquals("objectives",ui.tab);ui.go("book")}
        compose.onNodeWithTag("catalog-academy-access").performClick()
        compose.runOnIdle{assertEquals("academy",ui.stack.last().type)}
    }

    @Test(timeout=90000) fun preparationRowsRetainOriginalDestinations(){
        compose.runOnIdle{ui.go("plan")}
        compose.onNodeWithText("Consultar acompañante").performScrollTo().performClick()
        compose.runOnIdle{assertEquals("coach",ui.stack.last().type);ui.back()}
        compose.onNodeWithText("Recordatorios").performScrollTo().performClick()
        compose.runOnIdle{assertEquals("reminders",ui.stack.last().type);ui.back()}
        compose.onNodeWithText("Ajustar plan en perfil").performScrollTo().performClick()
        compose.runOnIdle{assertTrue(ui.profileEditorOpen)}
    }

    @Test(timeout=90000) fun statisticsRetainFiltersAndHistoryWithoutCreatingRecords(){
        compose.runOnIdle{ui.go("stats")}
        val before=compose.runOnIdle{store.export()}
        compose.onNodeWithText("Estadísticas").performScrollTo().performClick()
        compose.runOnIdle{assertEquals("progress-stats",ui.stack.last().type)}
        compose.onNodeWithText("30 DÍAS").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("90 DÍAS").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("7 DÍAS").performScrollTo().performClick().assertIsSelected()
        compose.onNode(hasText("SESIONES") and hasClickAction()).performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("Sesiones por modalidad").performScrollTo().performClick()
        compose.onNodeWithText("Movilidad y recuperación").assertExists()
        compose.onNodeWithText("Sesiones por modalidad").performScrollTo().performClick()
        compose.onNodeWithText("Resultados por categoría").performScrollTo().performClick()
        compose.onNodeWithText("TODO").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithText("CICLO DE RPE GLOBAL").assertExists()
        compose.onNodeWithText("Resultados por categoría").performScrollTo().performClick()
        compose.onNodeWithText("Historial por fecha").performScrollTo().performClick()
        compose.onNodeWithText("Diario de misiones").assertExists()
        compose.onNodeWithText("Hitos de evolución").performScrollTo().performClick()
        compose.onNodeWithText("PRIMER DESPERTAR").assertExists()
        compose.runOnIdle{assertEquals(before,store.export())}
        compose.onNodeWithText("Volver a progreso").performScrollTo().performClick()
        compose.runOnIdle{assertTrue(ui.stack.isEmpty());assertEquals("stats",ui.tab)}
    }
}
