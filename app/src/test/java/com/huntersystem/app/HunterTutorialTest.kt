package com.huntersystem.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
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

    @Test fun spotlightNeverSlicesAControlOrExpandsBeyondItsPadding(){
        // Phone portrait, short landscape and tablet: identical geometry policy.
        for((w,h) in listOf(393f to 851f,851f to 393f,1000f to 720f)){
            val view=Rect(0f,0f,w,h)
            val complete=Rect(25f,80f,w-25f,140f)
            assertEquals(complete,tutorialCompleteBounds(complete,complete))
            assertNull(tutorialCompleteBounds(complete,Rect(25f,93f,w-25f,140f)))
            assertNull(tutorialCompleteBounds(complete,Rect(25f,80f,w-25f,132f)))
            assertEquals(Rect(20f,75f,w-20f,145f),tutorialFocusBounds(complete,view,5f))
            // An edge can trim padding, never part of the actual target.
            val edge=Rect(1f,0f,w-1f,50f)
            assertEquals(Rect(0f,0f,w,55f),tutorialFocusBounds(edge,view,5f))
            assertNull(tutorialFocusBounds(Rect(25f,-2f,w-25f,60f),view,5f))
        }
    }

    @Test fun profileGuideSkipsHiddenModeControlsAndAdaptsToRealDraft(){
        val tour=HunterTutorialController(context,true)
        fun draft(mode:String)=tour.profileStage(1,false,"knight","dark","",mode,"Miky")
        draft("challenges")
        while(tour.step?.id!="profile-modality")assertTrue(tour.next())
        assertTrue(tour.next())
        assertEquals("profile-mission-count",tour.step?.id)
        assertTrue(tour.next())
        assertEquals("profile-equipment",tour.step?.id)
        assertTrue(tour.previous())
        assertEquals("profile-mission-count",tour.step?.id)
        draft("routines")
        assertEquals("profile-time",tour.step?.id)
        for(id in listOf("profile-custom-time","profile-rest","profile-organization","profile-equipment")){
            assertTrue(tour.next())
            assertEquals(id,tour.step?.id)
        }
        assertTrue(tour.previous())
        assertEquals("profile-organization",tour.step?.id)
        draft("challenges")
        assertEquals("profile-mission-count",tour.step?.id)
        assertTrue(tour.next())
        assertEquals("profile-equipment",tour.step?.id)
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
        val introBubble=compose.onNodeWithTag("hunter-tutorial-bubble").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val introAvatar=compose.onNodeWithTag("hunter-tutorial-companion").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        val introSpeech=compose.onNodeWithTag("hunter-tutorial-speech").fetchSemanticsNode().boundsInRoot
        assertTrue("V4 portrait must be beside, not inside, the outlined bubble",introAvatar.left>=introBubble.right-1f)
        assertTrue("V4 portrait must occupy a substantial external slot",introAvatar.width>=introSpeech.width*.22f)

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
                assertEquals(step.window,ui.stack.lastOrNull()?.type)
                if(step.window!=null)assertTrue(ui.tutorialWindowExpected(step.window))
            }
            // Every anchor belongs to real route layout and must be visible.
            compose.waitUntil(8_000L){
                val r=ui.tutorial.bounds[step.anchor]
                r!=null&&r.width>1f&&r.height>1f
            }
            compose.onNodeWithTag("hunter-tutorial-focus").assertIsDisplayed()
            val focus=compose.onNodeWithTag("hunter-tutorial-focus").fetchSemanticsNode().boundsInRoot
            val speech=compose.onNodeWithTag("hunter-tutorial-speech").fetchSemanticsNode().boundsInRoot
            assertFalse("Speech overlaps ${step.id}",focus.overlaps(speech))
            compose.onNodeWithTag("hunter-tutorial-next").assertIsDisplayed()
            compose.onNodeWithTag("hunter-tutorial-skip").assertIsDisplayed()
            if(step.id=="gym-equipment"){
                val selector=compose.onNodeWithTag("hunter-tutorial-inspect")
                selector.assertIsDisplayed().assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,"Cerrado"))
                selector.performTouchInput{click(center)}
                selector.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,"Abierto"))
                selector.performTouchInput{click(center)}
                selector.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription,"Cerrado"))
                compose.runOnIdle{assertTrue(ui.generated.isEmpty())}
            }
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
        compose.onAllNodes(hasSetTextAction())[0].performTextReplacement("Miky Álvarez")
        compose.onAllNodes(hasSetTextAction())[1].performTextReplacement("26")
        compose.onNodeWithText("SIGUIENTE").performClick()
        compose.waitForIdle()
        compose.runOnIdle{
            assertEquals(HunterTutorialFlow.PROFILE_TRAINING,ui.tutorial.flow)
            assertEquals("profile-intro",ui.tutorial.step?.id)
            assertEquals("Miky Álvarez",ui.tutorial.draftName)
            assertNull(store.profile)
        }
        awaitSpeaker("IGRIS")
        compose.onNodeWithTag("hunter-tutorial-dialogue").assertTextContains("Miky Álvarez, soy Igris.",substring=true)
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        compose.runOnIdle{assertEquals("profile-level",ui.tutorial.step?.id)}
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
        for(id in listOf("profile-time","profile-custom-time","profile-rest","profile-organization")){
            compose.runOnIdle{assertEquals(id,ui.tutorial.step?.id)}
            val anchor=ui.tutorial.step!!.anchor
            compose.waitUntil(8_000L){ui.tutorial.bounds[anchor]?.width?.let{it>0f}==true}
            compose.onNodeWithTag("hunter-tutorial-next").performClick()
            compose.waitForIdle()
        }
        compose.runOnIdle{assertEquals("profile-equipment",ui.tutorial.step?.id)}
        compose.waitUntil(8_000L){ui.tutorial.bounds["profile-equipment"]?.width?.let{it>0f}==true}
        // The first spotlight contains all three actual equipment choices.
        val equipmentFocus=compose.onNodeWithTag("hunter-tutorial-focus").fetchSemanticsNode().boundsInRoot
        for(id in listOf("body","db","gym")){
            val bounds=compose.onNodeWithTag("profile-gear:$id").fetchSemanticsNode().boundsInRoot
            assertTrue(bounds.left>=equipmentFocus.left && bounds.right<=equipmentFocus.right &&
                bounds.top>=equipmentFocus.top && bounds.bottom<=equipmentFocus.bottom)
        }
        compose.onNodeWithTag("profile-gear:gym").performTouchInput{click(center)}
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        compose.runOnIdle{assertEquals("profile-extra-equipment",ui.tutorial.step?.id)}
        compose.waitUntil(8_000L){ui.tutorial.bounds["profile-personalize-equipment"]?.width?.let{it>0f}==true}
        compose.onNodeWithTag("profile-personalize-equipment").assertIsDisplayed().performTouchInput{click(center)}
        compose.onNodeWithTag("profile-entry-gym").assertIsDisplayed().performClick()
        compose.onNodeWithTag("profile-group-open:gym-basic").performScrollTo().performClick()
        compose.onNodeWithTag("profile-item:gym_cable").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithTag("profile-equipment-additional").performScrollTo().performClick()
        compose.onNodeWithTag("profile-detail-done").assertIsDisplayed().performClick()
        compose.waitForIdle()
        compose.runOnIdle{assertEquals("profile-extra-equipment",ui.tutorial.step?.id);assertNull(store.profile)}
        compose.onNodeWithTag("hunter-tutorial-next").assertIsDisplayed().performClick()
        compose.runOnIdle{assertEquals("profile-week",ui.tutorial.step?.id)}
        compose.waitUntil(8_000L){ui.tutorial.bounds["profile-week"]?.width?.let{it>0f}==true}
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        compose.runOnIdle{assertEquals("profile-health",ui.tutorial.step?.id)}
        compose.onNodeWithTag("hunter-tutorial-dialogue").assertTextContains("En pausa:",substring=true)
        compose.onNodeWithTag("hunter-tutorial-dialogue").assertTextContains("se respetan siempre",substring=true)
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        for(id in listOf("profile-impact","profile-load","profile-seated")){
            compose.runOnIdle{assertEquals(id,ui.tutorial.step?.id)}
            val anchor=ui.tutorial.step!!.anchor
            compose.waitUntil(8_000L){ui.tutorial.bounds[anchor]?.width?.let{it>0f}==true}
            compose.onNodeWithTag("hunter-tutorial-next").performClick()
            compose.waitForIdle()
        }
        compose.runOnIdle{assertEquals("profile-body-map",ui.tutorial.step?.id)}
        compose.waitUntil(8_000L){ui.tutorial.bounds["profile-body-map"]?.width?.let{it>0f}==true}
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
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
            val introduction=if(id=="insect")"¡Oh, mi rey, Miky Álvarez! Soy Beru."
                else "Miky Álvarez, soy Tank."
            compose.onNodeWithTag("hunter-tutorial-dialogue").assertTextContains(introduction,substring=true)
            compose.runOnIdle{
                assertEquals(id,ui.tutorial.draftCompanion)
                assertEquals("profile-companion",ui.tutorial.step?.id)
                assertEquals(id,ui.tutorial.companionIntroduction)
                assertNull(store.profile) // no persistent profile until actual activation
            }
        }
        // Return to a speaker already presented: changes immediately, but the
        // presentation does not repeat and the step is never reset.
        compose.onNodeWithContentDescription("Acompañante 2")
            .performScrollTo().assertIsDisplayed().performTouchInput{click(center)}
        compose.waitForIdle()
        awaitSpeaker("BERU")
        compose.runOnIdle{
            assertEquals("profile-companion",ui.tutorial.step?.id)
            assertNull(ui.tutorial.companionIntroduction)
        }
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        awaitSpeaker("BERU")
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
            CompanionDialogue.tutorialInstruction(it.asset,"missions-entry",instruction,"Miky Álvarez")
        }
        assertEquals(MonarchCompanions.all.size,lines.distinct().size)
        assertTrue(lines.all{it.endsWith(instruction)})
        assertNotEquals(lines[0],lines[3])
        assertTrue(lines.all{it.contains("Miky Álvarez")&&!it.contains("cazador",ignoreCase=true)})
        assertTrue(lines[3].contains("mi rey, Miky Álvarez"))
        val presentations=MonarchCompanions.all.map{
            CompanionDialogue.tutorialIntroduction(it,"  Miky  Álvarez  ")
        }
        assertEquals(MonarchCompanions.all.size,presentations.distinct().size)
        assertTrue(presentations.all{it.contains("Miky Álvarez")})
        assertTrue(presentations[3].startsWith("¡Oh, mi rey, Miky Álvarez! Soy Beru."))
        assertTrue(CompanionDialogue.tutorialIntroduction(MonarchCompanions.all[0],null).startsWith("Soy Igris."))
        assertEquals("Miky Álvarez",CompanionDialogue.tutorialDisplayName("  Miky\n Álvarez\u202E  "))
        val transition=CompanionDialogue.tutorialInstruction("beru","profile-entry",instruction,"Miky Álvarez")
        assertTrue(transition.startsWith("¡Oh, mi rey, Miky Álvarez! Continuemos."))
    }
    @Test fun tutorialDoesNotAttachRepetitiveCatchphrasesToEveryStep(){
        val steps=HunterTutorialFlow.entries.flatMap{it.steps}.filter{it.message.isNotBlank()}
        val name="Miguel"
        for(companion in MonarchCompanions.all){
            val openings=steps.mapNotNull{step->
                val line=CompanionDialogue.tutorialInstruction(companion.asset,step.id,step.message,name)
                assertTrue(line.endsWith(step.message))
                if(line==step.message)null else line.removeSuffix(step.message).trim()
            }
            assertTrue(openings.isNotEmpty())
            assertTrue(openings.size<steps.size/2)
            assertEquals(openings.size,openings.distinct().size)
            assertTrue(openings.none{it.contains("Orden y constancia")||it.contains("Con precisión")})
        }
    }

    @Test fun everyCompanionHasDistinctNaturalBodyMapExplanation(){
        val step=HunterTutorialFlow.PROFILE_TRAINING.steps.first{it.id=="profile-body-map"}
        val pages=MonarchCompanions.all.map{CompanionDialogue.tutorialPages(it.asset,step.id,step.message,"Miguel")}
        assertEquals(pages.size,pages.distinct().size)
        for(line in pages){
            val joined=line.joinToString(" ")
            assertTrue(joined.contains("zona",ignoreCase=true))
            assertTrue(joined.contains("condición",ignoreCase=true))
            assertTrue(joined.contains("confirma",ignoreCase=true))
            assertTrue(joined.contains("pausa",ignoreCase=true))
            assertTrue(joined.contains("precauciones",ignoreCase=true))
            assertTrue(joined.contains("diagnóstic",ignoreCase=true)||joined.contains("diagnostica",ignoreCase=true))
            assertTrue(joined.contains("evaluación profesional"))
        }
        assertEquals(3,CompanionDialogue.tutorialPages("tusk",step.id,step.message).size)
        assertEquals(1,CompanionDialogue.tutorialPages("igris",step.id,step.message).size)
        assertTrue(CompanionDialogue.tutorialPages("igris",step.id,step.message).first().contains("3."))
    }

    @Test(timeout=120000) fun tuskSpeechPagesKeepTheRealGeneratorFocusUntilLastPage(){
        val store=NativeStore(context)
        val ui=NativeUi(store,automaticTutorial=true)
        store.saveProfile(profile("tusk"))
        ui.replayTutorial()
        while(ui.tutorial.active&&ui.tutorial.step?.id!="generator")ui.nextTutorialStep()
        assertEquals("generator",ui.tutorial.step?.id)
        compose.setContent { HunterTheme(store){HunterRoot(ui,today())} }
        compose.waitForIdle()
        awaitSpeaker("TUSK")
        compose.onNodeWithTag("hunter-tutorial-page").assertTextEquals("1 de 2")
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        compose.onNodeWithTag("hunter-tutorial-page").assertTextEquals("2 de 2")
        compose.runOnIdle{
            assertEquals("generator",ui.tutorial.step?.id)
            assertTrue(ui.generated.isEmpty())
        }
        compose.onNodeWithTag("hunter-tutorial-dialogue").assertTextContains("Generar rutinas",substring=true)
        compose.onNodeWithTag("hunter-tutorial-back").performClick()
        compose.onNodeWithTag("hunter-tutorial-page").assertTextEquals("1 de 2")
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        compose.onNodeWithTag("hunter-tutorial-next").performClick()
        compose.runOnIdle{
            assertEquals("search-entry",ui.tutorial.step?.id)
            assertTrue(ui.generated.isEmpty())
        }
        compose.onNodeWithTag("hunter-tutorial-page").assertDoesNotExist()
    }

}
