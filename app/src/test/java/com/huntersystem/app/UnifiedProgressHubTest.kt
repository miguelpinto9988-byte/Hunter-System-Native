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
            val chart=hasTestTag("weekly-series-chart")
            compose.onAllNodes(chart,useUnmergedTree=true).assertCountEquals(1)
            compose.onAllNodes(hasContentDescription("Sin series registradas",substring=true) and hasAnyAncestor(chart),
                useUnmergedTree=true).assertCountEquals(7)
            compose.onNodeWithText("Últimos 7 días",substring=true).assertDoesNotExist()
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
        val chart=hasTestTag("weekly-series-chart")
        val withinChart=hasAnyAncestor(chart)
        compose.onAllNodes(card,useUnmergedTree=true).assertCountEquals(1)
        compose.onNode(hasText("Tu progreso") and withinCard,useUnmergedTree=true).assertExists()
        compose.onNode(chart and withinCard,useUnmergedTree=true).assertExists()
        compose.onAllNodes(hasContentDescription("Sin series registradas",substring=true) and withinChart,
            useUnmergedTree=true).assertCountEquals(7)
        compose.onAllNodes(hasText("Ver progreso") and withinCard,useUnmergedTree=true).assertCountEquals(1)
        compose.onNodeWithText("REVISAR OTRAS FECHAS",substring=true).assertDoesNotExist()
        repeat(7){offset->
            val date=monday.plusDays(offset.toLong()).toString()
            val day=hasTestTag("mission-week-date:$date")
            compose.onNode(day and withinChart,useUnmergedTree=true).assertExists()
            compose.onNode(hasContentDescription("Sin series registradas",substring=true) and hasAnyAncestor(day),
                useUnmergedTree=true).assertExists()
        }
        for(label in listOf("Superior","Inferior","Central"))
            compose.onAllNodes(hasText(label) and withinCard,useUnmergedTree=true).assertCountEquals(1)
        for(label in listOf("Cardio","Movilidad","Últimos 7 días"))
            compose.onNode(hasText(label,substring=true) and withinCard,useUnmergedTree=true).assertDoesNotExist()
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

    @Test(timeout=90000) fun panelAndMissionsUseIdenticalWeeklyCardGeometryAndKeepDayTouch(){
        assertWeeklyCardVisualParity()
    }

    @Test(timeout=90000)
    @Config(sdk=[35],qualifiers="w1280dp-h800dp-land-mdpi")
    fun tabletKeepsSameWeeklyCardGeometryAndDayTouch(){
        assertWeeklyCardVisualParity()
    }

    private fun assertWeeklyCardVisualParity(){
        val current=LocalDate.parse(today())
        val monday=current.minusDays((current.dayOfWeek.value-1).toLong())
        val pastOrFuture=if(current==monday)monday.plusDays(1) else monday
        compose.runOnIdle{
            // Include one completed day with a real bar: no extra tick or space
            // may change the card geometry in Missions when a day is completed.
            val exercise=store.catalog.activeExercises.first{GroupEvolution.exerciseGroup(it)=="upper"}
            store.logs.put(current.toString(),obj("complete" to true,"kind" to "strength",
                "items" to arr(listOf(obj("id" to exercise.id,
                    "actual" to arr(listOf(obj("done" to true,"value" to 10))))))))
            store.revision.intValue++
            ui.go("home")
        }
        fun geometry(prefix:String):List<androidx.compose.ui.unit.Dp>{
            val cardTag=if(prefix=="panel")"panel-week-progress" else "missions-week-progress"
            val card=hasTestTag(cardTag)
            val descendants=hasAnyAncestor(card)
            compose.onNodeWithTag("weekly-series-chart",useUnmergedTree=true).performScrollTo()
            compose.waitForIdle()
            val frame=compose.onNode(card,useUnmergedTree=true).getUnclippedBoundsInRoot()
            val matchers=listOf(
                hasText("Tu progreso"),
                hasText("Esta semana ·",substring=true),
                hasText("1 ejercicios · 1 series · 1 sesiones"),
                hasTestTag("weekly-series-chart"),
                hasText("Superior"),hasText("Inferior"),hasText("Central"),
                hasText("Ver progreso")
            )+(0..6).map{hasTestTag("$prefix-week-date:${monday.plusDays(it.toLong())}")}
            return listOf(frame.right-frame.left,frame.bottom-frame.top)+matchers.flatMap{matcher->
                val bounds=compose.onNode(matcher and descendants,useUnmergedTree=true).getUnclippedBoundsInRoot()
                listOf(bounds.left-frame.left,bounds.top-frame.top,bounds.right-frame.left,bounds.bottom-frame.top)
            }
        }
        val panel=geometry("panel")
        compose.runOnIdle{ui.go("plan")}
        assertEquals("Panel y Misiones deben compartir cada medida y posición relativa",panel,geometry("mission"))
        compose.onNodeWithTag("mission-week-date:$current").assertIsSelected()
        compose.onNodeWithTag("mission-week-date:$current").assert(hasContentDescription("completado",substring=true))
        val before=compose.runOnIdle{store.logs.toString()}
        compose.onNodeWithTag("mission-week-date:$pastOrFuture").performScrollTo().performTouchInput{click(center)}
        compose.onNodeWithTag("mission-week-date:$pastOrFuture").assertIsSelected()
        compose.onNodeWithTag("mission-selected-summary:$pastOrFuture").assertExists()
        compose.runOnIdle{assertEquals(before,store.logs.toString())}
        // Restore the same selected day and verify the card still has Panel geometry.
        compose.onNodeWithTag("mission-week-date:$current").performScrollTo().performClick()
        assertEquals(panel,geometry("mission"))
    }

    @Test(timeout=90000) fun weeklyChartProjectsOnlyThreeStrengthGroupsWithoutLosingOtherHistory(){
        compose.runOnIdle{
            val current=LocalDate.parse(today())
            val monday=current.minusDays((current.dayOfWeek.value-1).toLong())
            val groups=listOf("upper","lower","core","cardio","mobility")
            val exercises=groups.map{g->store.catalog.activeExercises.first{GroupEvolution.exerciseGroup(it)==g}}
            val items=exercises.map{e->obj("id" to e.id,"actual" to arr(listOf(obj("done" to true,"value" to 10))))}
            store.logs.put(current.toString(),obj("complete" to true,"kind" to "mixed","items" to arr(items)))
            val before=store.logs.toString()
            val weekly=weeklyStrengthProgress(store,monday)
            val bucket=weekly.buckets[current.dayOfWeek.value-1]
            assertEquals(mapOf("upper" to 1,"lower" to 1,"core" to 1),bucket.byGroup)
            assertEquals(3,weekly.loggedSets)
            assertEquals(3,weekly.loggedExercises)
            assertEquals(1,weekly.completed)
            assertEquals(5,MonarchAnalytics.calculate(store,7,current).loggedSets)
            assertEquals(before,store.logs.toString())
        }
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
