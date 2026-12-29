package com.huntersystem.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import org.json.JSONArray
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[35],qualifiers="w393dp-h851dp-mdpi")
@LooperMode(LooperMode.Mode.PAUSED)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HunterTutorialTest {
    @get:Rule val compose=createAndroidComposeRule<ComponentActivity>()
    private lateinit var context:Context

    @Before fun setup(){
        context=ApplicationProvider.getApplicationContext()
        context.filesDir.listFiles()?.filter{it.name.startsWith("hunter-system-native")}?.forEach{it.delete()}
        context.getSharedPreferences(HunterTutorialController.PREFS,Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun profile(companion:String="insect")=JSONArray(
        javaClass.classLoader!!.getResource("groups-golden.json")!!.readText()
    ).objects()[7].o("p").copyJson().put("name","Cazador de prueba")
        .put("companionCharacter",companion).put("animate",false)
        .put("goalGroup","build").put("finalGoal","Mejorar mi fuerza")

    private fun awaitSpeaker(name:String){
        compose.waitUntil(8_000L){
            compose.onAllNodesWithContentDescription("Acompañante $name")
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("Acompañante $name").assertIsDisplayed()
    }

    @Test fun existingProfileNeverAutomaticallyStartsAndManualReplayIsOptional(){
        val store=NativeStore(context)
        store.saveProfile(profile())
        val ui=NativeUi(store,automaticTutorial=true)
        ui.profileSaved()
        ui.startPendingTutorial()
        assertFalse(ui.tutorial.active)
        ui.replayTutorial()
        assertTrue(ui.tutorial.active)
        assertEquals("profile-entry",ui.tutorial.step?.id)
        ui.stopTutorial()
        assertFalse(ui.tutorial.active)
        val reopened=NativeUi(NativeStore(context),automaticTutorial=true)
        reopened.profileSaved()
        reopened.startPendingTutorial()
        assertFalse(reopened.tutorial.active)
    }

    @Test fun firstOfferOnlyAfterValidProfileAndSameActivityCanResumeItsStep(){
        val store=NativeStore(context)
        val ui=NativeUi(store,automaticTutorial=true)
        ui.startPendingTutorial()
        assertFalse(ui.tutorial.active)
        assertFalse(ui.tutorial.pending)
        store.saveProfile(profile())
        assertFalse(ui.tutorial.active)
        ui.profileSaved()
        assertTrue(ui.tutorial.pending)
        ui.startPendingTutorial()
        assertTrue(ui.tutorial.active)
        ui.nextTutorialStep()
        assertTrue(ui.profileEditorOpen)
        val index=ui.tutorial.index
        val rotated=NativeUi(NativeStore(context),automaticTutorial=true)
        rotated.restoreTutorial("main",index)
        assertEquals(index,rotated.tutorial.index)
        assertTrue(rotated.profileEditorOpen)
        rotated.previousTutorialStep()
        assertFalse(rotated.profileEditorOpen)
        assertEquals("home",rotated.tab)
        rotated.stopTutorial()
        assertFalse(rotated.tutorial.active)
        val reopened=NativeUi(NativeStore(context),automaticTutorial=true)
        reopened.profileSaved()
        reopened.startPendingTutorial()
        assertFalse(reopened.tutorial.active)
    }

    @Test(timeout=120000) fun realSpotlightsNavigateAllDestinationsWithoutRecordingOrGenerating(){
        val store=NativeStore(context)
        val ui=NativeUi(store,automaticTutorial=true)
        store.saveProfile(profile("insect"))
        ui.profileSaved()
        val stateBefore=store.state.toString()
        compose.mainClock.autoAdvance=true
        compose.setContent { HunterTheme(store){HunterRoot(ui,today())} }
        compose.waitForIdle()
        compose.onNodeWithTag("hunter-tutorial-overlay").assertIsDisplayed()
        awaitSpeaker("BERU")

        val seen=mutableListOf<String>()
        for(step in hunterTutorialSteps){
            compose.runOnIdle{
                assertTrue(ui.tutorial.active)
                assertEquals(step.id,ui.tutorial.step?.id)
                seen+=step.route
                if(step.route=="profile")assertTrue(ui.profileEditorOpen)
                else {
                    assertFalse(ui.profileEditorOpen)
                    assertEquals(step.route,ui.tab)
                    assertEquals(step.library,ui.library)
                }
            }
            // Every anchor belongs to real route layout and must be visible.
            compose.waitUntil(8_000L){
                val r=ui.tutorial.bounds[step.anchor]
                r!=null&&r.width>1f&&r.height>1f
            }
            compose.onNodeWithTag("hunter-tutorial-next").assertIsDisplayed()
            compose.onNodeWithTag("hunter-tutorial-skip").assertIsDisplayed()
            if(step.tapLabel!=null)compose.onNodeWithTag("hunter-tutorial-target")
                .assertIsDisplayed().assertHasClickAction().performTouchInput{click(center)}
            else compose.onNodeWithTag("hunter-tutorial-next").performClick()
            compose.waitForIdle()
        }
        compose.runOnIdle{
            assertFalse(ui.tutorial.active)
            assertEquals("home",ui.tab)
            assertTrue(ui.stack.isEmpty())
            assertTrue(ui.generated.isEmpty()) // visiting the generator is explanatory
            assertEquals(stateBefore,store.state.toString())
            assertTrue(seen.containsAll(listOf("home","profile","plan","routines","book")))
        }
        compose.onNodeWithTag("hunter-tutorial-overlay").assertDoesNotExist()
    }

    @Test(timeout=120000) @Config(qualifiers="w851dp-h393dp-mdpi")
    fun landscapeTourStillSupportsSkipBackAndActualProfileTarget(){
        val store=NativeStore(context)
        store.saveProfile(profile("warrior"))
        val ui=NativeUi(store)
        ui.replayTutorial()
        compose.mainClock.autoAdvance=true
        compose.setContent{HunterTheme(store){HunterRoot(ui)}}
        compose.waitForIdle()
        awaitSpeaker("IRON")
        compose.waitUntil(8_000L){ui.tutorial.bounds["profile-entry"]?.width?.let{it>1f}==true}
        compose.onNodeWithTag("hunter-tutorial-target").assertIsDisplayed().performTouchInput{click(center)}
        compose.runOnIdle{assertTrue(ui.profileEditorOpen)}
        compose.onNodeWithTag("hunter-tutorial-back").assertIsDisplayed().performClick()
        compose.runOnIdle{assertFalse(ui.profileEditorOpen);assertEquals(0,ui.tutorial.index)}
        compose.onNodeWithTag("hunter-tutorial-skip").assertIsDisplayed().performClick()
        compose.runOnIdle{assertFalse(ui.tutorial.active)}
        compose.onNodeWithTag("hunter-tutorial-overlay").assertDoesNotExist()
    }

    @Test(timeout=120000) fun initialProfileGuideAllowsActualConfigurationAndChangesSpeakerImmediately(){
        val store=NativeStore(context)
        val ui=NativeUi(store,automaticTutorial=true)
        compose.mainClock.autoAdvance=true
        compose.setContent{HunterTheme(store){HunterRoot(ui,today())}}
        compose.waitForIdle()
        compose.onNodeWithTag("hunter-tutorial-overlay").assertDoesNotExist()
        compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Cazador de prueba")
        compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("26")
        compose.onNodeWithText("SIGUIENTE").performClick()
        compose.waitForIdle()
        compose.runOnIdle{
            assertEquals(HunterTutorialFlow.PROFILE_TRAINING,ui.tutorial.flow)
            assertEquals("profile-level",ui.tutorial.step?.id)
            assertNull(store.profile)
        }
        awaitSpeaker("IGRIS")
        repeat(3){compose.onNodeWithTag("hunter-tutorial-next").performClick();compose.waitForIdle()}
        compose.runOnIdle{assertEquals("profile-modality",ui.tutorial.step?.id)}
        // This is a real wizard choice, not a simulated tutorial selection.
        compose.waitUntil(8_000L){ui.tutorial.bounds["profile-training-mode"]?.width?.let{it>0f}==true}
        compose.onNodeWithText("Rutinas",substring=false).performScrollTo()
            .assertIsDisplayed().performTouchInput{click(center)}
        compose.waitForIdle()
        compose.onNodeWithText("Rutinas",substring=false).assertIsSelected()
        compose.runOnIdle{assertEquals("routines",ui.tutorial.draftMode)}
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        compose.runOnIdle{assertEquals("profile-routines-time",ui.tutorial.step?.anchor)}
        repeat(3){compose.onNodeWithTag("hunter-tutorial-next").performClick();compose.waitForIdle()}
        compose.runOnIdle{assertFalse(ui.tutorial.active);assertNull(store.profile)}
        compose.onNodeWithText("SIGUIENTE").performClick()
        compose.waitForIdle()
        compose.runOnIdle{
            assertEquals(HunterTutorialFlow.PROFILE_APPEARANCE,ui.tutorial.flow)
            assertEquals("profile-companion",ui.tutorial.step?.id)
        }
        awaitSpeaker("IGRIS")
        compose.waitUntil(8_000L){ui.tutorial.bounds["profile-companion-picker"]?.width?.let{it>0f}==true}
        // Tap two actual companion cards while the guide is still visible.
        for((position,id,name) in listOf(Triple(2,"insect","BERU"),Triple(3,"bear","TANK"))){
            compose.onNodeWithContentDescription("Acompañante $position")
                .performScrollTo().assertIsDisplayed().performTouchInput{click(center)}
            compose.waitForIdle()
            awaitSpeaker("$name")
            compose.runOnIdle{
                assertEquals(id,ui.tutorial.draftCompanion)
                assertEquals("profile-companion",ui.tutorial.step?.id)
                assertNull(store.profile) // no persistent profile until actual activation
            }
        }
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        awaitSpeaker("TANK")
        compose.onNodeWithTag("hunter-tutorial-skip").performClick()
        compose.runOnIdle{assertFalse(ui.tutorial.active);assertNull(store.profile)}
        // Return to the previous wizard stage; its tour has already been offered.
        compose.onNodeWithText("ATRÁS").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("hunter-tutorial-overlay").assertDoesNotExist()
    }

    @Test fun actualCompanionRosterUsesDistinctTextWithoutChangingTheInstruction(){
        val instruction="Toca Misiones para consultar tu calendario."
        val lines=MonarchCompanions.all.map{
            CompanionDialogue.tutorialInstruction(it.asset,"missions-entry",instruction)
        }
        assertEquals(MonarchCompanions.all.size,lines.distinct().size)
        assertTrue(lines.all{it.endsWith(instruction)})
        assertNotEquals(lines[0],lines[3])
    }
}
