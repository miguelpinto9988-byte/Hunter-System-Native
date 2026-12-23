package com.huntersystem.app

import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.webkit.WebView
import android.util.Log
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

@RunWith(AndroidJUnit4::class)
class MonarcaDemoOnDeviceTest {
    // Run on Android in airplane mode; inspect the in-process WebView rather than
    // waiting for an accessibility tree to become idle while a GL renderer runs.
    @Test
    fun unilateralTricepsUsesReviewedAvatarOffline() {
        assertDemoRenders("singletricep", requireCatalogFinish = true, expectedCatalogAvatar = "pilot")
    }

    @Test
    fun curlClearanceCandidateRendersOffline() {
        assertDemoRenders("curl", expectedAngle = 0, narrowStage = true,
            requireCatalogFinish = true, requireGripFinish = true, requireCurlClearance = true,
            expectedCatalogAvatar = "torso")
    }

    @Test
    fun curlClearanceCandidateVariant1RendersOffline() {
        assertDemoRenders("curl_pause", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true, requireCurlClearance = true)
    }

    @Test
    fun curlClearanceCandidateVariant2RendersOffline() {
        assertDemoRenders("curl_slow", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true, requireCurlClearance = true)
    }

    @Test
    fun curlClearanceCandidateVariant3RendersOffline() {
        assertDemoRenders("reversecurl", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun curlClearanceCandidateVariant4RendersOffline() {
        assertDemoRenders("reversecurl_pause", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun curlClearanceCandidateVariant5RendersOffline() {
        assertDemoRenders("reversecurl_slow", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun curlClearanceCandidateVariant6RendersOffline() {
        assertDemoRenders("home-zottman23", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun curlClearanceCandidateVariant7RendersOffline() {
        assertDemoRenders("home-zottman23-pause23", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun curlClearanceCandidateVariant8RendersOffline() {
        assertDemoRenders("home-zottman23-tempo23", expectedAngle = 0, narrowStage = true, requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun curlClearanceCandidateLeg1RendersOffline() {
        assertDemoRenders("rdl", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg2RendersOffline() {
        assertDemoRenders("rdl_pause", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg3RendersOffline() {
        assertDemoRenders("rdl_slow", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg4RendersOffline() {
        assertDemoRenders("bentrow", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg5RendersOffline() {
        assertDemoRenders("bentrow_pause", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg6RendersOffline() {
        assertDemoRenders("bentrow_slow", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg7RendersOffline() {
        assertDemoRenders("lateral", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg8RendersOffline() {
        assertDemoRenders("lateral_pause", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg9RendersOffline() {
        assertDemoRenders("lateral_slow", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg10RendersOffline() {
        assertDemoRenders("lateral-pause19", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg11RendersOffline() {
        assertDemoRenders("singlelateral", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg12RendersOffline() {
        assertDemoRenders("seatedlateral", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg13RendersOffline() {
        assertDemoRenders("seatedlateral_pause", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateLeg14RendersOffline() {
        assertDemoRenders("seatedlateral_slow", narrowStage = true, requireCatalogFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateComboRendersOffline() {
        assertDemoRenders("pau-curlcombo", narrowStage = true, requireCatalogFinish = true, requireGripFinish = true, requireLegClearance = true)
    }

    @Test
    fun curlClearanceCandidateGymCurlRendersOffline() {
        assertDemoRenders("curl", narrowStage = true, requireGym = true)
    }

    @Test
    fun curlClearanceCandidateGymFloorRendersOffline() {
        assertDemoRenders("altfloorpress", narrowStage = true, requireGym = true)
    }

    @Test
    fun curlClearanceCandidateGymMachineRendersOffline() {
        assertDemoRenders("gym-stepmill30", narrowStage = true, requireGym = true)
    }

    @Test
    fun curlClearanceCandidateGymWalkRendersOffline() {
        assertDemoRenders("farmerwalk", narrowStage = true, requireGym = true)
    }

    @Test
    fun curlClearanceCandidateGymBodyweightRendersOffline() {
        assertDemoRenders("squat", narrowStage = true, requireGym = true)
    }

    @Test
    fun curlClearanceCandidateAudit01RendersOffline() {
        assertDemoRenders("gym-pullthrough30", narrowStage = true, requireGym = true, requirePullGrip = true)
    }

    @Test
    fun curlClearanceCandidateAudit02RendersOffline() {
        assertDemoRenders("gym-pullthrough30-hold30", narrowStage = true, requireGym = true, requirePullGrip = true)
    }

    @Test
    fun curlClearanceCandidateAudit03RendersOffline() {
        assertDemoRenders("gym-pullthrough30-ecc30", narrowStage = true, requireGym = true, requirePullGrip = true)
    }

    @Test
    fun curlClearanceCandidateAudit04RendersOffline() {
        assertDemoRenders("elite4120-muscle-up", narrowStage = true, requireGym = true, requireFullFrame = true)
    }

    @Test
    fun curlClearanceCandidateAudit05RendersOffline() {
        assertDemoRenders("elite4120-dragonflag-full", narrowStage = true, requireGym = true, requireFullFrame = true)
    }

    @Test
    fun curlClearanceCandidateAudit06RendersOffline() {
        assertDemoRenders("new46-dragonflag", narrowStage = true, requireGym = true, requireFullFrame = true)
    }

    @Test
    fun curlClearanceCandidateAudit07RendersOffline() {
        assertDemoRenders("new46-kbswing", narrowStage = true, requireGym = true, requireFullFrame = true)
    }

    @Test
    fun curlClearanceCandidateStage01RendersOffline() {
        assertDemoRenders("gym-stepmill30", narrowStage = true, requireGym = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateStage02RendersOffline() {
        assertDemoRenders("gym-stepmill30-hold30", narrowStage = true, requireGym = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateStage03RendersOffline() {
        assertDemoRenders("gym-stepmill30-ecc30", narrowStage = true, requireGym = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateStage04RendersOffline() {
        assertDemoRenders("gym-smiththrust30", narrowStage = true, requireGym = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateStage05RendersOffline() {
        assertDemoRenders("gym-smiththrust30-hold30", narrowStage = true, requireGym = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateStage06RendersOffline() {
        assertDemoRenders("gym-smiththrust30-ecc30", narrowStage = true, requireGym = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateStage07RendersOffline() {
        assertDemoRenders("new46-shuttle", narrowStage = true, requireGym = true, requireWideFrame = true)
    }

    @Test
    fun curlClearanceCandidateStage08RendersOffline() {
        assertDemoRenders("new46-tdrill", narrowStage = true, requireGym = true, requireWideFrame = true)
    }

    @Test
    fun curlClearanceCandidateStage09RendersOffline() {
        assertDemoRenders("new46-sprintbrake", narrowStage = true, requireGym = true, requireWideFrame = true)
    }

    @Test
    fun curlClearanceCandidateCamera01RendersOffline() {
        assertDemoRenders("new46-mbchest", narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera02RendersOffline() {
        assertDemoRenders("new46-mbrotation", narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera03RendersOffline() {
        assertDemoRenders("gym-rope-tricep23", narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera04RendersOffline() {
        assertDemoRenders("gym-rope-tricep23-pause23", expectedAngle = 1, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera05RendersOffline() {
        assertDemoRenders("gym-rope-tricep23-tempo23", expectedAngle = 1, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera06RendersOffline() {
        assertDemoRenders("gym-cable-one-tricep23", narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera07RendersOffline() {
        assertDemoRenders("gym-cable-one-tricep23-pause23", narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera08RendersOffline() {
        assertDemoRenders("gym-cable-one-tricep23-tempo23", narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateCamera09RendersOffline() {
        assertDemoRenders("altfloorpress", narrowStage = true, requireGym = true, requirePortraitFit = true)
    }

    @Test
    fun curlClearanceCandidateCamera10RendersOffline() {
        assertDemoRenders("deadbug", narrowStage = true, requireGym = true, requirePortraitFit = true)
    }

    @Test
    fun curlClearanceCandidateCamera11RendersOffline() {
        assertDemoRenders("deadbug-control18", narrowStage = true, requireGym = true, requirePortraitFit = true)
    }

    @Test
    fun curlClearanceCandidateCamera12RendersOffline() {
        assertDemoRenders("deadbug_pause", narrowStage = true, requireGym = true, requirePortraitFit = true)
    }

    @Test
    fun curlClearanceCandidateCamera13RendersOffline() {
        assertDemoRenders("deadbug_slow", narrowStage = true, requireGym = true, requirePortraitFit = true)
    }

    @Test
    fun curlClearanceCandidateStation01RendersOffline() {
        assertDemoRenders("gym-reversedeck30", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation02RendersOffline() {
        assertDemoRenders("gym-face-pull23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation03RendersOffline() {
        assertDemoRenders("gym-face-pull23-pause23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation04RendersOffline() {
        assertDemoRenders("gym-face-pull23-tempo23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation05RendersOffline() {
        assertDemoRenders("gym-lat-wide23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation06RendersOffline() {
        assertDemoRenders("gym-lat-neutral23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation07RendersOffline() {
        assertDemoRenders("gym-lat-neutral23-pause23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation08RendersOffline() {
        assertDemoRenders("gym-lat-neutral23-tempo23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation09RendersOffline() {
        assertDemoRenders("gym-lat-under23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation10RendersOffline() {
        assertDemoRenders("gym-lat-under23-pause23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation11RendersOffline() {
        assertDemoRenders("gym-lat-under23-tempo23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation12RendersOffline() {
        assertDemoRenders("gym-straight-pull23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation13RendersOffline() {
        assertDemoRenders("gym-cable-high-row23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation14RendersOffline() {
        assertDemoRenders("gym-cable-row23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation15RendersOffline() {
        assertDemoRenders("gym-cable-row23-pause23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation16RendersOffline() {
        assertDemoRenders("gym-cable-row23-tempo23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation17RendersOffline() {
        assertDemoRenders("gym-cable-one-row23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation18RendersOffline() {
        assertDemoRenders("gym-cable-one-row23-pause23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateStation19RendersOffline() {
        assertDemoRenders("gym-cable-one-row23-tempo23", expectedAngle = 0, narrowStage = true, requireGym = true, requireFrontOblique = true)
    }

    @Test
    fun curlClearanceCandidateFigureEightGripRendersOffline() {
        assertDemoRenders("new46-figureeight", expectedAngle = 1, narrowStage = true, requireCatalogFinish = true, requireGym = true, requireFigureEightGrip = true)
    }

    @Test
    fun curlClearanceCandidateHipContact01RendersOffline() {
        assertDemoRenders("gym-thrust-bb23", narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true)
    }

    @Test
    fun curlClearanceCandidateHipContact02RendersOffline() {
        assertDemoRenders("gym-thrust-bb23-pause23", narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true)
    }

    @Test
    fun curlClearanceCandidateHipContact03RendersOffline() {
        assertDemoRenders("gym-thrust-bb23-tempo23", narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true)
    }

    @Test
    fun curlClearanceCandidateHipContact04RendersOffline() {
        assertDemoRenders("gym-smiththrust30", narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateHipContact05RendersOffline() {
        assertDemoRenders("gym-smiththrust30-hold30", narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateHipContact06RendersOffline() {
        assertDemoRenders("gym-smiththrust30-ecc30", narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true, requireLoopWindow = true)
    }

    @Test
    fun curlClearanceCandidateHipContact07RendersOffline() {
        assertDemoRenders("gym-thrustmachine30", expectedAngle = 1, narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true)
    }

    @Test
    fun curlClearanceCandidateHipContact08RendersOffline() {
        assertDemoRenders("gym-thrustmachine30-hold30", expectedAngle = 1, narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true)
    }

    @Test
    fun curlClearanceCandidateHipContact09RendersOffline() {
        assertDemoRenders("gym-thrustmachine30-ecc30", expectedAngle = 1, narrowStage = true, requireCatalogFinish = true, requireGym = true, requireHipBarContact = true)
    }

    @Test
    fun catalogFinishSquatRendersOffline() {
        assertDemoRenders("squat", requireCatalogFinish = true)
    }

    @Test
    fun catalogFinishFloorPressRendersOffline() {
        assertDemoRenders("altfloorpress", requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun catalogFinishStageCardioRendersOffline() {
        assertDemoRenders("vstep", requireCatalogFinish = true)
    }

    @Test
    fun catalogFinishHandsMobilityRendersOffline() {
        assertDemoRenders("fingers", requireCatalogFinish = true)
    }

    @Test
    fun catalogFinishCableRendersOffline() {
        assertDemoRenders("gym-cable-high-row23", requireCatalogFinish = true)
    }

    @Test
    fun catalogFinishHammerGripRendersOffline() {
        assertDemoRenders("hammer", requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun catalogFinishUnilateralGripRendersOffline() {
        assertDemoRenders("singlepress", requireCatalogFinish = true, requireGripFinish = true)
    }

    @Test
    fun catalogFinishCoreRendersOffline() {
        assertDemoRenders("plank", requireCatalogFinish = true)
    }

    @Test
    fun exactDemoRendersInsideTheRealExerciseDetail() {
        val requestedId = InstrumentationRegistry.getArguments().getString("monarca_demo_id")
        assertDemoRenders(requestedId)
    }

    @Test
    fun wallBaseStartsInProfileInsideTheRealExerciseDetail() {
        assertDemoRenders("wall", expectedAngle = 1)
    }

    @Test
    fun cableStraightPullStartsWithoutTrappingTheArmBehindTheFrame() {
        assertDemoRenders("gym-straight-pull23-tempo23", expectedAngle = 1)
    }

    @Test
    fun cableRopeStartsWithBothElbowsVisible() {
        assertDemoRenders("gym-rope-tricep23-pause23", expectedAngle = 1)
    }

    @Test
    fun machineSupportedRowStartsWithItsLinkageAndHandsVisible() {
        assertDemoRenders("gym-supportrow30-hold30", expectedAngle = 1)
    }

    @Test
    fun reverseDeckStartsWithBothGripsVisibleBehindTheTower() {
        assertDemoRenders("gym-reversedeck30-hold30", expectedAngle = 3)
    }

    @Test
    fun underhandBarbellRowKeepsBothHandsInTheFrontView() {
        assertDemoRenders("gym-row-under-bb23-pause23", expectedAngle = 0)
    }

    @Test
    fun barbellRowKeepsTheBarAndBothHandsInTheFrontView() {
        assertDemoRenders("gym-row-bb23-pause23", expectedAngle = 0)
    }

    @Test
    fun floorFlyStartsAboveBothDumbbells() {
        assertDemoRenders("home-floor-fly23-pause23", expectedAngle = 2)
    }

    @Test
    fun pikeStartsInProfileWithBothSupportsClear() {
        assertDemoRenders("home-pikepause30-hold30", expectedAngle = 1)
    }

    @Test
    fun machineHighRowStartsFromTheRear() {
        assertDemoRenders("gym-highrow30-hold30", expectedAngle = 3)
    }

    @Test
    fun bearReachLoadsTheExactNewDemoInOfflineExerciseDetail() {
        assertDemoRenders("home-bearreach30", expectedAngle = 0)
    }

    @Test
    fun dumbbellRomanianDeadliftShowsTheHipHingeInProfile() {
        assertDemoRenders("rdl_pause", expectedAngle = 1)
    }

    @Test
    fun elevatedPikeStartsWithBenchAndSupportVisible() {
        assertDemoRenders("home-pike-bench23-pause23", expectedAngle = 1)
    }

    @Test
    fun dumbbellCurlKeepsBothGripsInFront() {
        assertDemoRenders("curl_pause", expectedAngle = 0)
    }

    @Test
    fun dumbbellOverheadPressKeepsBothWeightsInFrame() {
        assertDemoRenders("overheadpress_pause", expectedAngle = 0)
    }

    @Test
    fun bearWalkLoadsTheExactNewDemoInOfflineExerciseDetail() {
        assertDemoRenders("home-bear-return23", expectedAngle = 0)
    }

    @Test
    fun hollowRockShowsBackContactInProfile() {
        assertDemoRenders("home-hollow-rock23", expectedAngle = 1)
    }

    @Test
    fun groupedAbdominalExtensionLoadsTheExactClipInProfile() {
        assertDemoRenders("home-hollow-tuck23-tempo23", expectedAngle = 1)
    }

    @Test
    fun lyingLegRaiseLoadsTheExactClipInProfile() {
        assertDemoRenders("home-legraise23-pause23", expectedAngle = 1)
    }

    @Test
    fun seatedLateralRaiseKeepsBothArmsVisibleInFront() {
        assertDemoRenders("seatedlateral_pause", expectedAngle = 0)
    }

    @Test
    fun bentRowKeepsBothGripsVisibleInFront() {
        assertDemoRenders("bentrow_pause", expectedAngle = 0)
    }

    @Test
    fun lyingTricepsStartsInProfile() {
        assertDemoRenders("lyingtricep_pause", expectedAngle = 1)
    }

    @Test
    fun squeezePressStartsFromTheHeadSide() {
        assertDemoRenders("squeezepress_pause", expectedAngle = 3)
    }

    @Test
    fun groupedDeadBugUsesTheExactClip() {
        assertDemoRenders("home-deadbugpress30-ecc30", expectedAngle = 0)
    }

    @Test
    fun reverseCrunchShowsThePelvisInProfile() {
        assertDemoRenders("reversecrunch_pause", expectedAngle = 1)
    }

    @Test
    fun dumbbellBenchPressStartsInProfile() {
        assertDemoRenders("benchpress_pause", expectedAngle = 1)
    }

    @Test
    fun dumbbellFloorPressStartsInProfile() {
        assertDemoRenders("press_pause", expectedAngle = 1)
    }

    @Test
    fun kneePushUpShowsItsKneeSupport() {
        assertDemoRenders("kneepush_pause", expectedAngle = 1)
    }

    @Test
    fun closePushUpShowsTheNarrowGrip() {
        assertDemoRenders("closepush_pause", expectedAngle = 0)
    }

    @Test
    fun widePushUpShowsTheWideGrip() {
        assertDemoRenders("home-pushwide30-hold30", expectedAngle = 0)
    }

    @Test
    fun alternatingDeadBugLoadsTheExactControlCadence() {
        assertDemoRenders("deadbug-control18", expectedAngle = 0)
    }

    @Test
    fun anchoredBandDeadBugLoadsTheExactClip() {
        assertDemoRenders("new46-banddeadbug", expectedAngle = 0)
    }

    @Test
    fun heelSlideLoadsTheExactSlowReturnClip() {
        assertDemoRenders("home-reversebird30-ecc30", expectedAngle = 0)
    }

    @Test
    fun cableCrunchShowsTheKneesAndPulleyInProfile() {
        assertDemoRenders("gym-crunchc30-hold30", expectedAngle = 1)
    }

    @Test
    fun lateralRaiseKeepsBothDumbbellsInView() {
        assertDemoRenders("lateral_pause", expectedAngle = 0)
    }

    @Test
    fun neutralFloorPressShowsItsElbowSupport() {
        assertDemoRenders("neutral_pause", expectedAngle = 1)
    }

    @Test
    fun pulloverShowsItsSingleDumbbellAndShoulderArc() {
        assertDemoRenders("pullover_pause", expectedAngle = 1)
    }

    @Test
    fun inclinePushUpShowsItsFixedSurface() {
        assertDemoRenders("incline_pause", expectedAngle = 1)
    }

    @Test
    fun quadrupedOppositeReachLoadsTheExactControlledCadence() {
        assertDemoRenders("bird-control18", expectedAngle = 0)
    }

    @Test
    fun heelSlidePauseShowsTheHeelSupportInProfile() {
        assertDemoRenders("heel_pause", expectedAngle = 1)
    }

    @Test
    fun contralateralBandBirdDogLoadsTheExactDemonstration() {
        assertDemoRenders("new46-bandbird", expectedAngle = 0)
    }

    @Test
    fun standingWallAbductionLoadsTheExactControlledCadence() {
        assertDemoRenders("standingabduct-control18", expectedAngle = 0)
    }

    @Test
    fun seatedMarchIntervalLoadsItsExactClip() {
        assertDemoRenders("seatedmarchinterval", expectedAngle = 0)
    }

    @Test
    fun sideStepJackIntervalLoadsItsExactClip() {
        assertDemoRenders("stepjackinterval", expectedAngle = 0)
    }

    @Test
    fun sideStepIntervalsLoadTheExactDemonstration() {
        assertDemoRenders("sidestepinterval", expectedAngle = 0)
    }

    @Test
    fun briskMarchLoadsTheExactDemonstration() {
        assertDemoRenders("fastmarch", expectedAngle = 0)
    }

    @Test
    fun standingHeelBackShortLoadsTheExactDemonstration() {
        assertDemoRenders("heelback_short", expectedAngle = 0)
    }

    @Test
    fun seatedToeLiftLoadsTheExactDemonstration() {
        assertDemoRenders("toelift", expectedAngle = 0)
    }

    @Test
    fun seatedCalfRaisesLoadTheExactDemonstration() {
        assertDemoRenders("seatedcalf", expectedAngle = 0)
    }

    @Test
    fun alternatingSeatedHeelRaisesLoadTheExactDemonstration() {
        assertDemoRenders("seatedheel", expectedAngle = 0)
    }

    @Test
    fun supportedHipExtensionLoadsTheExactDemonstration() {
        assertDemoRenders("standingextend", expectedAngle = 1)
    }

    @Test
    fun supportedKneeRaiseLoadsTheExactDemonstration() {
        assertDemoRenders("standingcore", expectedAngle = 1)
    }

    @Test
    fun seatedAnkleMobilityLoadsExactAnimation() {
        assertDemoRenders("ankle", expectedAngle = 0)
    }

    @Test
    fun supportedTandemBalanceLoadsExactAnimation() {
        assertDemoRenders("tandem", expectedAngle = 1)
    }

    @Test
    fun supportedWallCalfRaiseLoadsExactAnimation() {
        assertDemoRenders("wallcalf", expectedAngle = 1)
    }

    @Test
    fun supportedStandingKneeFlexionLoadsExactAnimation() {
        assertDemoRenders("standingcurl", expectedAngle = 1)
    }

    @Test
    fun seatedFlyPauseLoadsExactAnimation() {
        assertDemoRenders("seatedfly_pause", expectedAngle = 0)
    }

    @Test
    fun seatedFlySlowLoadsExactAnimation() {
        assertDemoRenders("seatedfly_slow", expectedAngle = 0)
    }

    @Test
    fun tricepsPauseLoadsExactAnimation() {
        assertDemoRenders("tricep_pause", expectedAngle = 1)
    }

    @Test
    fun tricepsSlowLoadsExactAnimation() {
        assertDemoRenders("tricep_slow", expectedAngle = 1)
    }

    @Test
    fun unilateralWallCalfRaiseLoadsExactAnimation() {
        assertDemoRenders("singlecalf", expectedAngle = 1)
    }

    @Test
    fun ankleKneeToWallDriveLoadsExactAnimation() {
        assertDemoRenders("ankledrive", expectedAngle = 1)
    }

    @Test
    fun bentKneeCalfStretchLoadsExactAnimation() {
        assertDemoRenders("new46-bentcalfstretch", expectedAngle = 1)
    }

    @Test
    fun seatedWristMobilityLoadsExactAnimation() {
        assertDemoRenders("wristmob", expectedAngle = 1)
    }

    @Test
    fun seatedCervicalRotationLoadsExactAnimation() {
        assertDemoRenders("neck", expectedAngle = 0)
    }

    @Test
    fun seatedForearmRotationLoadsTheExactDemonstration() {
        assertDemoRenders("forearmmob", expectedAngle = 0)
    }

    @Test
    fun seatedSideBendLoadsTheExactDemonstration() {
        assertDemoRenders("seatedside", expectedAngle = 0)
    }

    @Test
    fun seatedWristCirclesLoadExactAnimation() {
        assertDemoRenders("wrist", expectedAngle = 0)
    }

    @Test
    fun seatedToeLiftPauseLoadsExactAnimation() {
        assertDemoRenders("toelift_pause", expectedAngle = 1)
    }

    @Test
    fun seatedThoracicRotationLoadsExactAnimation() {
        assertDemoRenders("seatedturn", expectedAngle = 0)
    }

    @Test
    fun seatedKneeExtensionLoadsExactAnimation() {
        assertDemoRenders("legextend", expectedAngle = 1)
    }

    @Test
    fun seatedForwardReachLoadsExactAnimation() {
        assertDemoRenders("seatedreach", expectedAngle = 1)
    }

    @Test
    fun seatedSideStepLoadsExactAnimation() {
        assertDemoRenders("seatedstep", expectedAngle = 0)
    }

    @Test
    fun seatedHipOpeningLoadsExactAnimation() {
        assertDemoRenders("seatedhip", expectedAngle = 0)
    }

    @Test
    fun seatedChinRetractionLoadsExactAnimation() {
        assertDemoRenders("new46-chinretract", expectedAngle = 1)
    }

    @Test
    fun standingCalfStretchLoadsExactAnimation() {
        assertDemoRenders("calfstretch", expectedAngle = 1)
    }

    @Test
    fun wallTibialisRaiseLoadsExactAnimation() {
        assertDemoRenders("new46-walltibia", expectedAngle = 1)
    }

    @Test
    fun seatedHipInternalRotationLoadsExactAnimation() {
        assertDemoRenders("new46-seatedhipir", expectedAngle = 0)
    }

    @Test
    fun seatedPalmPressLoadsExactAnimation() {
        assertDemoRenders("hs379-palms", expectedAngle = 0)
    }

    @Test
    fun seatedBallSqueezeLoadsExactAnimation() {
        assertDemoRenders("new46-ballsqueeze", expectedAngle = 0)
    }

    @Test
    fun seatedStickHingeLoadsExactAnimation() {
        assertDemoRenders("new46-seatedhinge", expectedAngle = 1)
    }

    @Test
    fun quadrupedWristRockLoadsExactAnimation() {
        assertDemoRenders("new46-wristrock", expectedAngle = 1)
    }

    @Test
    fun seatedElbowFlexionLoadsExactAnimation() {
        assertDemoRenders("elbowmob", expectedAngle = 1)
    }

    @Test
    fun supineArmElevationLoadsExactAnimation() {
        assertDemoRenders("supinearms", expectedAngle = 1)
    }

    @Test
    fun slowMarchLoadsExactAnimation() {
        assertDemoRenders("slowmarch", expectedAngle = 0)
    }

    @Test
    fun wallSitLoadsExactAnimation() {
        assertDemoRenders("wallsit", expectedAngle = 1)
    }

    @Test
    fun kneelingPlankLoadsExactAnimation() {
        assertDemoRenders("kneelingplank", expectedAngle = 1)
    }

    @Test
    fun catMobilityLoadsExactAnimation() {
        assertDemoRenders("cat", expectedAngle = 1)
    }

    @Test
    fun standingWallPlankShowsForearmContact() {
        assertDemoRenders("wallplank", expectedAngle = 1)
    }

    @Test
    fun supportedHipCircleLoadsExactAnimation() {
        assertDemoRenders("hipcircle", expectedAngle = 0)
    }

    @Test
    fun seatedHamstringStretchShowsHeelAndChair() {
        assertDemoRenders("hamstretch", expectedAngle = 1)
    }

    @Test
    fun halfKneelingHipStretchMirrorsInProfile() {
        assertDemoRenders("hipflex", expectedAngle = 1, expectedMorphPeak = 0.25, mirrorProbe = true)
    }

    @Test
    fun breathingRendersActualTorsoMorph() {
        assertDemoRenders("breathing", expectedAngle = 1, expectedMorphPeak = 0.214024492793)
    }

    @Test
    fun breathingShortRendersActualTorsoMorph() {
        assertDemoRenders("breathing_short", expectedAngle = 1, expectedMorphPeak = 0.114345833627)
    }

    @Test
    fun breathingEasyRendersActualTorsoMorph() {
        assertDemoRenders("breathing_easy", expectedAngle = 1, expectedMorphPeak = 0.215260619829)
    }

    @Test
    fun sidePlankShowsForearmAndKnees() {
        assertDemoRenders("sideplank", expectedAngle = 0)
    }

    @Test
    fun standingChestOpeningLoadsExactAnimation() {
        assertDemoRenders("chestopen", expectedAngle = 0)
    }

    @Test
    fun shortCurlUpShowsSpinalMotionFromTheSide() {
        assertDemoRenders("curlup", expectedAngle = 1)
    }

    @Test
    fun fingerOpenCloseRendersDetail() {
        assertDemoRenders("fingers", expectedAngle = 0, expectedMorphPeak = 0.38)
    }

    @Test
    fun fingerPauseRendersDetail() {
        assertDemoRenders("fingers_pause", expectedAngle = 0, expectedMorphPeak = 0.39)
    }

    @Test
    fun fingerSlowRendersDetail() {
        assertDemoRenders("fingers_slow", expectedAngle = 0, expectedMorphPeak = 0.3)
    }

    @Test
    fun standingPelvicTiltLoadsExactProfile() {
        assertDemoRenders("new46-pelvictilt", expectedAngle = 1)
    }

    @Test
    fun standingSideBendStaysFrontal() {
        assertDemoRenders("sidebendstand", expectedAngle = 0)
    }

    @Test
    fun sideLyingThoracicRotationMirrorsInProfile() {
        assertDemoRenders("thoracic", expectedAngle = 1, expectedMorphPeak = 0.43, mirrorProbe = true)
    }

    @Test
    fun pelvicClockRendersActualDetailMovement() {
        assertDemoRenders("new46-pelvicclock", expectedAngle = 1, expectedMorphPeak = 0.372)
    }

    @Test
    fun quadrupedThoracicRotationMirrorsFromTheFront() {
        assertDemoRenders("new46-quadthoracic", expectedAngle = 0, expectedMorphPeak = 0.43, mirrorProbe = true)
    }

    @Test
    fun chairThoracicExtensionShowsSupportInProfile() {
        assertDemoRenders("new46-chairthoracic", expectedAngle = 1, expectedMorphPeak = 0.372)
    }

    @Test
    fun supportedWristCurlLoadsDetailAndMotion() {
        assertDemoRenders("new46-wristcurl", expectedAngle = 2, expectedMorphPeak = 0.372)
    }

    @Test
    fun supportedWristExtensionLoadsDetailAndMotion() {
        assertDemoRenders("new46-wristexte", expectedAngle = 2, expectedMorphPeak = 0.372)
    }

    @Test
    fun reverseNordicShowsKneePivotInProfile() {
        assertDemoRenders("new46-reversenordic", expectedAngle = 1, expectedMorphPeak = 0.325)
    }

    @Test
    fun wristDeviationTowardThumbLoadsSupportedDetail() {
        assertDemoRenders("new46-wristdeviation", expectedAngle = 2, expectedMorphPeak = 0.249)
    }

    @Test
    fun wristDeviationTowardLittleFingerLoadsSupportedDetail() {
        assertDemoRenders("new46-wristdeviation", expectedAngle = 2, expectedMorphPeak = 0.697)
    }

    @Test
    fun standingHeelTouchShowsFootFloorAndMotion() {
        assertDemoRenders("heeldig", expectedAngle = 1, expectedMorphPeak = 0.203)
    }

    @Test
    fun controlledHeelSlideShowsFloorAndMotion() {
        assertDemoRenders("heelcontrolled", expectedAngle = 1, expectedMorphPeak = 0.17)
    }

    @Test
    fun doorwayPectoralShowsOppositeArmSupportWhenMirrored() {
        assertDemoRenders("new46-doorpec", expectedAngle = 3, expectedMorphPeak = 0.362, mirrorProbe = true)
    }

    @Test
    fun plantarBandShowsMotionWithExactScaleTracks() {
        assertDemoRenders("new46-bandplantar", expectedAngle = 2, expectedMorphPeak = 0.362,
            mirrorProbe = false, scaleTargets = listOf("Cinta interior", "Cinta exterior"))
    }

    @Test
    fun plantarBandMirrorsWithExactScaleTracks() {
        assertDemoRenders("new46-bandplantar", expectedAngle = 2, expectedMorphPeak = 0.362,
            mirrorProbe = true, scaleTargets = listOf("Cinta interior", "Cinta exterior"))
    }

    @Test
    fun inversionBandShowsMotionWithExactScaleTracks() {
        assertDemoRenders("new46-ankleinvert", expectedAngle = 2, expectedMorphPeak = 0.349,
            mirrorProbe = false, scaleTargets = listOf("Tracción elástica"))
    }

    @Test
    fun inversionBandMirrorsWithExactScaleTracks() {
        assertDemoRenders("new46-ankleinvert", expectedAngle = 2, expectedMorphPeak = 0.349,
            mirrorProbe = true, scaleTargets = listOf("Tracción elástica"))
    }

    @Test
    fun eversionBandShowsMotionWithExactScaleTracks() {
        assertDemoRenders("new46-ankleevert", expectedAngle = 2, expectedMorphPeak = 0.349,
            mirrorProbe = false, scaleTargets = listOf("Tracción elástica"))
    }

    @Test
    fun eversionBandMirrorsWithExactScaleTracks() {
        assertDemoRenders("new46-ankleevert", expectedAngle = 2, expectedMorphPeak = 0.349,
            mirrorProbe = true, scaleTargets = listOf("Tracción elástica"))
    }

    @Test
    fun lateralungeLungeVariant0MirrorsExactMotion() {
        assertDemoRenders("lateralunge", expectedAngle = 0,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun lateralungeLungeVariant1MirrorsExactMotion() {
        assertDemoRenders("lateralunge_pause", expectedAngle = 0,
            expectedMorphPeak = 0.488151659, mirrorProbe = true)
    }

    @Test
    fun lateralungeLungeVariant2MirrorsExactMotion() {
        assertDemoRenders("lateralunge_slow", expectedAngle = 0,
            expectedMorphPeak = 0.396396396, mirrorProbe = true)
    }

    @Test
    fun frontLungeVariant0MirrorsExactMotion() {
        assertDemoRenders("home-lunge-front23", expectedAngle = 1,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun frontLungeVariant1MirrorsExactMotion() {
        assertDemoRenders("home-lunge-front23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.489626556, mirrorProbe = true)
    }

    @Test
    fun frontLungeVariant2MirrorsExactMotion() {
        assertDemoRenders("home-lunge-front23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.396396396, mirrorProbe = true)
    }

    @Test
    fun dumbbellLungeVariant0MirrorsExactMotion() {
        assertDemoRenders("home-lungefront30", expectedAngle = 1,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun dumbbellLungeVariant1MirrorsExactMotion() {
        assertDemoRenders("home-lungefront30-hold30", expectedAngle = 1,
            expectedMorphPeak = 0.489626556, mirrorProbe = true)
    }

    @Test
    fun dumbbellLungeVariant2MirrorsExactMotion() {
        assertDemoRenders("home-lungefront30-ecc30", expectedAngle = 1,
            expectedMorphPeak = 0.396396396, mirrorProbe = true)
    }

    @Test
    fun offsetLungeVariant0MirrorsExactMotion() {
        assertDemoRenders("home-lungeoffset30", expectedAngle = 1,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun offsetLungeVariant1MirrorsExactMotion() {
        assertDemoRenders("home-lungeoffset30-hold30", expectedAngle = 1,
            expectedMorphPeak = 0.489626556, mirrorProbe = true)
    }

    @Test
    fun offsetLungeVariant2MirrorsExactMotion() {
        assertDemoRenders("home-lungeoffset30-ecc30", expectedAngle = 1,
            expectedMorphPeak = 0.396396396, mirrorProbe = true)
    }

    @Test
    fun rearDumbbellVariant0MirrorUsesExactAnimation() {
        assertDemoRenders("dblunge", expectedAngle = 1,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun rearDumbbellVariant1MirrorUsesExactAnimation() {
        assertDemoRenders("dblunge_pause", expectedAngle = 1,
            expectedMorphPeak = 0.488151659, mirrorProbe = true)
    }

    @Test
    fun rearDumbbellVariant2MirrorUsesExactAnimation() {
        assertDemoRenders("dblunge_slow", expectedAngle = 1,
            expectedMorphPeak = 0.396396396, mirrorProbe = true)
    }

    @Test
    fun curtsyVariant0MirrorUsesExactAnimation() {
        assertDemoRenders("home-curtsy23", expectedAngle = 0,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun curtsyVariant1MirrorUsesExactAnimation() {
        assertDemoRenders("home-curtsy23-pause23", expectedAngle = 0,
            expectedMorphPeak = 0.489626556, mirrorProbe = true)
    }

    @Test
    fun curtsyVariant2MirrorUsesExactAnimation() {
        assertDemoRenders("home-curtsy23-tempo23", expectedAngle = 0,
            expectedMorphPeak = 0.396396396, mirrorProbe = true)
    }

    @Test
    fun lateralDumbbellVariant0MirrorUsesExactAnimation() {
        assertDemoRenders("dbsidelunge", expectedAngle = 0,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun rackVariant0MirrorUsesExactAnimation() {
        assertDemoRenders("home-rack-lunge23", expectedAngle = 1,
            expectedMorphPeak = 0.486187845, mirrorProbe = true)
    }

    @Test
    fun rackVariant1MirrorUsesExactAnimation() {
        assertDemoRenders("home-rack-lunge23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.489626556, mirrorProbe = true)
    }

    @Test
    fun rackVariant2MirrorUsesExactAnimation() {
        assertDemoRenders("home-rack-lunge23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.396396396, mirrorProbe = true)
    }

    @Test
    fun balanceVariant0FirstSideUsesExactAnimation() {
        assertDemoRenders("lungeknee", expectedAngle = 1,
            expectedMorphPeak = 0.404255319, mirrorProbe = false)
    }

    @Test
    fun balanceVariant0OtherSideUsesExactAnimation() {
        assertDemoRenders("lungeknee", expectedAngle = 1,
            expectedMorphPeak = 0.891682785, mirrorProbe = false)
    }

    @Test
    fun squatCombinedVariant0FirstSideUsesExactAnimation() {
        assertDemoRenders("home-squat-lunge23", expectedAngle = 1,
            expectedMorphPeak = 0.343151694, mirrorProbe = false)
    }

    @Test
    fun squatCombinedVariant0OtherSideUsesExactAnimation() {
        assertDemoRenders("home-squat-lunge23", expectedAngle = 1,
            expectedMorphPeak = 0.833578792, mirrorProbe = false)
    }

    @Test
    fun squatCombinedVariant1FirstSideUsesExactAnimation() {
        assertDemoRenders("home-squat-lunge23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.351468988, mirrorProbe = false)
    }

    @Test
    fun squatCombinedVariant1OtherSideUsesExactAnimation() {
        assertDemoRenders("home-squat-lunge23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.844396083, mirrorProbe = false)
    }

    @Test
    fun squatCombinedVariant2FirstSideUsesExactAnimation() {
        assertDemoRenders("home-squat-lunge23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.325029656, mirrorProbe = false)
    }

    @Test
    fun squatCombinedVariant2OtherSideUsesExactAnimation() {
        assertDemoRenders("home-squat-lunge23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.817319098, mirrorProbe = false)
    }

    @Test
    fun singleBridgeVariant0MotionShowsExactOfflinePose() {
        assertDemoRenders("singlebridge", expectedAngle = 1,
            expectedMorphPeak = 0.472868217, mirrorProbe = true)
    }

    @Test
    fun singleBridgeVariant1MotionShowsExactOfflinePose() {
        assertDemoRenders("singlebridge_pause", expectedAngle = 1,
            expectedMorphPeak = 0.477987421, mirrorProbe = true)
    }

    @Test
    fun singleBridgeVariant2MotionShowsExactOfflinePose() {
        assertDemoRenders("singlebridge_slow", expectedAngle = 1,
            expectedMorphPeak = 0.365269461, mirrorProbe = true)
    }

    @Test
    fun singleBridgeVariant3MotionShowsExactOfflinePose() {
        assertDemoRenders("singlebridge-pause19", expectedAngle = 1,
            expectedMorphPeak = 0.461928934, mirrorProbe = true)
    }

    @Test
    fun longLeverBridgeVariant0MotionShowsExactOfflinePose() {
        assertDemoRenders("home-bridge-long23", expectedAngle = 1,
            expectedMorphPeak = 0.472868217, mirrorProbe = false)
    }

    @Test
    fun longLeverBridgeVariant1MotionShowsExactOfflinePose() {
        assertDemoRenders("home-bridge-long23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.481481481, mirrorProbe = false)
    }

    @Test
    fun longLeverBridgeVariant2MotionShowsExactOfflinePose() {
        assertDemoRenders("home-bridge-long23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.365269461, mirrorProbe = false)
    }

    @Test
    fun exactBridgeHoldVariant0MotionShowsExactOfflinePose() {
        assertDemoRenders("bridge-control18", expectedAngle = 1,
            expectedMorphPeak = 0.477832512, mirrorProbe = false)
    }

    @Test
    fun exactBridgeHoldVariant1MotionShowsExactOfflinePose() {
        assertDemoRenders("bridgehold", expectedAngle = 1,
            expectedMorphPeak = 0.472049689, mirrorProbe = false)
    }

    @Test
    fun marchingBridgeVariant0FirstShowsExactOfflinePose() {
        assertDemoRenders("home-bridgemarch30", expectedAngle = 1,
            expectedMorphPeak = 0.287833828, mirrorProbe = false)
    }

    @Test
    fun marchingBridgeVariant0OtherShowsExactOfflinePose() {
        assertDemoRenders("home-bridgemarch30", expectedAngle = 1,
            expectedMorphPeak = 0.593471810, mirrorProbe = false)
    }

    @Test
    fun marchingBridgeVariant1FirstShowsExactOfflinePose() {
        assertDemoRenders("home-bridgemarch30-hold30", expectedAngle = 1,
            expectedMorphPeak = 0.277899344, mirrorProbe = false)
    }

    @Test
    fun marchingBridgeVariant1OtherShowsExactOfflinePose() {
        assertDemoRenders("home-bridgemarch30-hold30", expectedAngle = 1,
            expectedMorphPeak = 0.634573304, mirrorProbe = false)
    }

    @Test
    fun marchingBridgeVariant2FirstShowsExactOfflinePose() {
        assertDemoRenders("home-bridgemarch30-ecc30", expectedAngle = 1,
            expectedMorphPeak = 0.216035635, mirrorProbe = false)
    }

    @Test
    fun marchingBridgeVariant2OtherShowsExactOfflinePose() {
        assertDemoRenders("home-bridgemarch30-ecc30", expectedAngle = 1,
            expectedMorphPeak = 0.530066815, mirrorProbe = false)
    }

    @Test
    fun frogRockVariant0MotionShowsExactOfflinePose() {
        assertDemoRenders("new46-frogrock", expectedAngle = 1,
            expectedMorphPeak = 0.472049689, mirrorProbe = false)
    }

    @Test
    fun homeFrog23MotionUsesExactSupportView() {
        assertDemoRenders("home-frog23", expectedAngle = 2,
            expectedMorphPeak = 0.465648855, mirrorProbe = false)
    }

    @Test
    fun homeFrog23Pause23MotionUsesExactSupportView() {
        assertDemoRenders("home-frog23-pause23", expectedAngle = 2,
            expectedMorphPeak = 0.476439791, mirrorProbe = false)
    }

    @Test
    fun homeFrog23Tempo23MotionUsesExactSupportView() {
        assertDemoRenders("home-frog23-tempo23", expectedAngle = 2,
            expectedMorphPeak = 0.365269461, mirrorProbe = false)
    }

    @Test
    fun homeCossack23FirstSideUsesExactSupportView() {
        assertDemoRenders("home-cossack23", expectedAngle = 0,
            expectedMorphPeak = 0.225092251, mirrorProbe = false)
    }

    @Test
    fun homeCossack23OtherSideUsesExactSupportView() {
        assertDemoRenders("home-cossack23", expectedAngle = 0,
            expectedMorphPeak = 0.682656827, mirrorProbe = false)
    }

    @Test
    fun homeCossack23Pause23FirstSideUsesExactSupportView() {
        assertDemoRenders("home-cossack23-pause23", expectedAngle = 0,
            expectedMorphPeak = 0.232736573, mirrorProbe = false)
    }

    @Test
    fun homeCossack23Pause23OtherSideUsesExactSupportView() {
        assertDemoRenders("home-cossack23-pause23", expectedAngle = 0,
            expectedMorphPeak = 0.703324808, mirrorProbe = false)
    }

    @Test
    fun homeCossack23Tempo23FirstSideUsesExactSupportView() {
        assertDemoRenders("home-cossack23-tempo23", expectedAngle = 0,
            expectedMorphPeak = 0.177842566, mirrorProbe = false)
    }

    @Test
    fun homeCossack23Tempo23OtherSideUsesExactSupportView() {
        assertDemoRenders("home-cossack23-tempo23", expectedAngle = 0,
            expectedMorphPeak = 0.644314869, mirrorProbe = false)
    }

    @Test
    fun new46BallhipMotionUsesExactSupportView() {
        assertDemoRenders("new46-ballhip", expectedAngle = 1,
            expectedMorphPeak = 0.470198675, mirrorProbe = false)
    }

    @Test
    fun new46PronehipirMotionUsesExactSupportView() {
        assertDemoRenders("new46-pronehipir", expectedAngle = 2,
            expectedMorphPeak = 0.468965517, mirrorProbe = false)
    }

    @Test
    fun new46PronehipcontrolFirstSideUsesExactSupportView() {
        assertDemoRenders("new46-pronehipcontrol", expectedAngle = 2,
            expectedMorphPeak = 0.230769231, mirrorProbe = false)
    }

    @Test
    fun new46PronehipcontrolOtherSideUsesExactSupportView() {
        assertDemoRenders("new46-pronehipcontrol", expectedAngle = 2,
            expectedMorphPeak = 0.692307692, mirrorProbe = false)
    }

    @Test
    fun new46HipcarquadFirstSideUsesExactSupportView() {
        assertDemoRenders("new46-hipcarquad", expectedAngle = 2,
            expectedMorphPeak = 0.173953488, mirrorProbe = false)
    }

    @Test
    fun new46HipcarquadOtherSideUsesExactSupportView() {
        assertDemoRenders("new46-hipcarquad", expectedAngle = 2,
            expectedMorphPeak = 0.743720930, mirrorProbe = false)
    }

    @Test
    fun new46HipcapsuleMotionUsesExactSupportView() {
        assertDemoRenders("new46-hipcapsule", expectedAngle = 1,
            expectedMorphPeak = 0.470588235, mirrorProbe = true)
    }

    @Test
    fun new46Hip9090liftMotionUsesExactSupportView() {
        assertDemoRenders("new46-hip9090lift", expectedAngle = 3,
            expectedMorphPeak = 0.468531469, mirrorProbe = true)
    }

    @Test
    fun swissBallHipBridgeHasAnAnchoredBallInItsBundledAsset() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val entry = checkNotNull(MonarcaDemoAssets.find(context, "new46-ballhip"))
        val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
            .use { org.json.JSONObject(it.readText()) }
        val model = org.json.JSONObject(descriptor.getString("json"))
        val nodes = model.getJSONArray("nodes")
        val ball = (0 until nodes.length()).single {
            nodes.getJSONObject(it).optString("name") == "Pelota suiza · apoyo inestable"
        }
        assertTrue(nodes.getJSONObject(ball).has("mesh"))
        val chain = mutableSetOf(ball)
        while (true) {
            val parent = (0 until nodes.length()).singleOrNull { id ->
                val children = nodes.getJSONObject(id).optJSONArray("children")
                children != null && (0 until children.length()).any { children.getInt(it) in chain } && id !in chain
            } ?: break
            assertTrue(chain.add(parent))
        }
        val animations = model.getJSONArray("animations")
        val animation = (0 until animations.length()).map { animations.getJSONObject(it) }
            .single { it.getString("name") == entry.clip }
        val channels = animation.getJSONArray("channels")
        assertTrue("The ball and its parents must remain unanimated",
            (0 until channels.length()).none {
                channels.getJSONObject(it).getJSONObject("target").optInt("node", -1) in chain
            })
    }

    @Test
    fun exactNew46FirehydrantOfflinePhase0() {
        assertDemoRenders("new46-firehydrant", expectedAngle = 2,
            expectedMorphPeak = 0.230188679, mirrorProbe = false)
    }

    @Test
    fun exactNew46FirehydrantOfflinePhase1() {
        assertDemoRenders("new46-firehydrant", expectedAngle = 2,
            expectedMorphPeak = 0.690566038, mirrorProbe = false)
    }

    @Test
    fun exactNew46ButterflyOfflinePhase0() {
        assertDemoRenders("new46-butterfly", expectedAngle = 0,
            expectedMorphPeak = 0.468531469, mirrorProbe = false)
    }

    @Test
    fun exactNew46CouchstretchOfflinePhase0() {
        assertDemoRenders("new46-couchstretch", expectedAngle = 1,
            expectedMorphPeak = 0.468965517, mirrorProbe = true)
    }

    @Test
    fun exactNew46LungerotationOfflinePhase0() {
        assertDemoRenders("new46-lungerotation", expectedAngle = 0,
            expectedMorphPeak = 0.468085106, mirrorProbe = true)
    }

    @Test
    fun exactNew46CubanrotationOfflinePhase0() {
        assertDemoRenders("new46-cubanrotation", expectedAngle = 0,
            expectedMorphPeak = 0.470588235, mirrorProbe = false)
    }

    @Test
    fun exactNew46SplitjumpOfflinePhase0() {
        assertDemoRenders("new46-splitjump", expectedAngle = 1,
            expectedMorphPeak = 0.228971963, mirrorProbe = false)
    }

    @Test
    fun exactNew46SplitjumpOfflinePhase1() {
        assertDemoRenders("new46-splitjump", expectedAngle = 1,
            expectedMorphPeak = 0.247663551, mirrorProbe = false)
    }

    @Test
    fun exactNew46SplitjumpOfflinePhase2() {
        assertDemoRenders("new46-splitjump", expectedAngle = 1,
            expectedMorphPeak = 0.308411215, mirrorProbe = false)
    }

    @Test
    fun exactNew46SplitjumpOfflinePhase3() {
        assertDemoRenders("new46-splitjump", expectedAngle = 1,
            expectedMorphPeak = 0.696261682, mirrorProbe = false)
    }

    @Test
    fun exactNew46SplitjumpOfflinePhase4() {
        assertDemoRenders("new46-splitjump", expectedAngle = 1,
            expectedMorphPeak = 0.775700935, mirrorProbe = false)
    }

    @Test
    fun exactHomeAirplane23OfflinePhase0() {
        assertDemoRenders("home-airplane23", expectedAngle = 1,
            expectedMorphPeak = 0.478813559, mirrorProbe = true)
    }

    @Test
    fun exactHomeAirplane23Pause23OfflinePhase0() {
        assertDemoRenders("home-airplane23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.483108108, mirrorProbe = true)
    }

    @Test
    fun exactHomeAirplane23Tempo23OfflinePhase0() {
        assertDemoRenders("home-airplane23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.415441176, mirrorProbe = true)
    }

    @Test
    fun exactNew46CubanpressOfflinePhase0() {
        assertDemoRenders("new46-cubanpress", expectedAngle = 0,
            expectedMorphPeak = 0.479820628, mirrorProbe = false)
    }

    @Test
    fun exactNew46CubanpressOfflinePhase1() {
        assertDemoRenders("new46-cubanpress", expectedAngle = 0,
            expectedMorphPeak = 0.295964126, mirrorProbe = false)
    }

    @Test
    fun exactNew46CubanpressOfflinePhase2() {
        assertDemoRenders("new46-cubanpress", expectedAngle = 0,
            expectedMorphPeak = 0.215246637, mirrorProbe = false)
    }

    @Test
    fun exactNew46ShouldercarOfflinePhase0() {
        assertDemoRenders("new46-shouldercar", expectedAngle = 1,
            expectedMorphPeak = 0.430303030, mirrorProbe = true)
    }

    @Test
    fun exactNew46ShouldercarOfflinePhase1() {
        assertDemoRenders("new46-shouldercar", expectedAngle = 1,
            expectedMorphPeak = 0.309090909, mirrorProbe = true)
    }

    @Test
    fun exactNew46ShouldercarOfflinePhase2() {
        assertDemoRenders("new46-shouldercar", expectedAngle = 1,
            expectedMorphPeak = 0.630303030, mirrorProbe = true)
    }

    @Test
    fun exactNew46StepdownOfflinePhase0() {
        assertDemoRenders("new46-stepdown", expectedAngle = 0,
            expectedMorphPeak = 0.363184080, mirrorProbe = true)
    }

    @Test
    fun exactNew46HiphikeOfflinePhase0() {
        assertDemoRenders("new46-hiphike", expectedAngle = 0,
            expectedMorphPeak = 0.281105991, mirrorProbe = true)
    }

    @Test
    fun exactNew46HiphikeOfflinePhase1() {
        assertDemoRenders("new46-hiphike", expectedAngle = 0,
            expectedMorphPeak = 0.677419355, mirrorProbe = true)
    }

    @Test
    fun exactHomeFlutter23OfflinePhase0() {
        assertDemoRenders("home-flutter23", expectedAngle = 1,
            expectedMorphPeak = 0.248648649, mirrorProbe = false)
    }

    @Test
    fun exactHomeFlutter23OfflinePhase1() {
        assertDemoRenders("home-flutter23", expectedAngle = 1,
            expectedMorphPeak = 0.686486486, mirrorProbe = false)
    }

    @Test
    fun exactHomeFlutter23Pause23OfflinePhase0() {
        assertDemoRenders("home-flutter23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.150819672, mirrorProbe = false)
    }

    @Test
    fun exactHomeFlutter23Pause23OfflinePhase1() {
        assertDemoRenders("home-flutter23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.613114754, mirrorProbe = false)
    }

    @Test
    fun exactHomeFlutter23Tempo23OfflinePhase0() {
        assertDemoRenders("home-flutter23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.163701068, mirrorProbe = false)
    }

    @Test
    fun exactHomeFlutter23Tempo23OfflinePhase1() {
        assertDemoRenders("home-flutter23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.622775801, mirrorProbe = false)
    }

    @Test
    fun exactHomeScissors23OfflinePhase0() {
        assertDemoRenders("home-scissors23", expectedAngle = 1,
            expectedMorphPeak = 0.248648649, mirrorProbe = false)
    }

    @Test
    fun exactHomeScissors23OfflinePhase1() {
        assertDemoRenders("home-scissors23", expectedAngle = 1,
            expectedMorphPeak = 0.686486486, mirrorProbe = false)
    }

    @Test
    fun exactHomeScissors23Pause23OfflinePhase0() {
        assertDemoRenders("home-scissors23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.150819672, mirrorProbe = false)
    }

    @Test
    fun exactHomeScissors23Pause23OfflinePhase1() {
        assertDemoRenders("home-scissors23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.613114754, mirrorProbe = false)
    }

    @Test
    fun exactHomeScissors23Tempo23OfflinePhase0() {
        assertDemoRenders("home-scissors23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.163701068, mirrorProbe = false)
    }

    @Test
    fun exactHomeScissors23Tempo23OfflinePhase1() {
        assertDemoRenders("home-scissors23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.622775801, mirrorProbe = false)
    }

    @Test
    fun reviewedStepClipsHaveStaticSupportPlatforms() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        for (id in listOf("new46-stepdown", "new46-hiphike")) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val model = org.json.JSONObject(descriptor.getString("json"))
            val nodes = model.getJSONArray("nodes")
            val platform = (0 until nodes.length()).filter {
                nodes.getJSONObject(it).optString("name").startsWith("Escalón")
            }.toMutableSet()
            assertEquals("platform and tread for $id", 2, platform.size)
            assertTrue(platform.all { nodes.getJSONObject(it).has("mesh") })
            while (true) {
                val parents = (0 until nodes.length()).filter { id ->
                    val children = nodes.getJSONObject(id).optJSONArray("children")
                    children != null && (0 until children.length()).any { children.getInt(it) in platform }
                }
                if (!platform.addAll(parents)) break
            }
            val animations = model.getJSONArray("animations")
            val animation = (0 until animations.length()).map { animations.getJSONObject(it) }
                .single { it.getString("name") == entry.clip }
            val channels = animation.getJSONArray("channels")
            assertTrue("The platform and its parents must remain unanimated: $id",
                (0 until channels.length()).none {
                    channels.getJSONObject(it).getJSONObject("target").optInt("node", -1) in platform
                })
        }
    }

    @Test
    fun exactSidelegOfflinePhase0() {
        assertDemoRenders("sideleg", expectedAngle = 1,
            expectedMorphPeak = 0.433070866, mirrorProbe = true)
    }

    @Test
    fun exactSideleg_pauseOfflinePhase0() {
        assertDemoRenders("sideleg_pause", expectedAngle = 1,
            expectedMorphPeak = 0.541401274, mirrorProbe = true)
    }

    @Test
    fun exactSideleg_slowOfflinePhase0() {
        assertDemoRenders("sideleg_slow", expectedAngle = 1,
            expectedMorphPeak = 0.341614907, mirrorProbe = true)
    }

    @Test
    fun exactClamOfflinePhase0() {
        assertDemoRenders("clam", expectedAngle = 2,
            expectedMorphPeak = 0.433070866, mirrorProbe = true)
    }

    @Test
    fun exactClam_pauseOfflinePhase0() {
        assertDemoRenders("clam_pause", expectedAngle = 2,
            expectedMorphPeak = 0.541401274, mirrorProbe = true)
    }

    @Test
    fun exactClam_slowOfflinePhase0() {
        assertDemoRenders("clam_slow", expectedAngle = 2,
            expectedMorphPeak = 0.341614907, mirrorProbe = true)
    }

    @Test
    fun exactKickbackOfflinePhase0() {
        assertDemoRenders("kickback", expectedAngle = 1,
            expectedMorphPeak = 0.246963563, mirrorProbe = false)
    }

    @Test
    fun exactKickbackOfflinePhase1() {
        assertDemoRenders("kickback", expectedAngle = 1,
            expectedMorphPeak = 0.744939271, mirrorProbe = false)
    }

    @Test
    fun exactKickback_pauseOfflinePhase0() {
        assertDemoRenders("kickback_pause", expectedAngle = 1,
            expectedMorphPeak = 0.296416938, mirrorProbe = false)
    }

    @Test
    fun exactKickback_pauseOfflinePhase1() {
        assertDemoRenders("kickback_pause", expectedAngle = 1,
            expectedMorphPeak = 0.794788274, mirrorProbe = false)
    }

    @Test
    fun exactKickback_slowOfflinePhase0() {
        assertDemoRenders("kickback_slow", expectedAngle = 1,
            expectedMorphPeak = 0.192429022, mirrorProbe = false)
    }

    @Test
    fun exactKickback_slowOfflinePhase1() {
        assertDemoRenders("kickback_slow", expectedAngle = 1,
            expectedMorphPeak = 0.690851735, mirrorProbe = false)
    }

    @Test
    fun exactBearholdOfflinePhase0() {
        assertDemoRenders("bearhold", expectedAngle = 1,
            expectedMorphPeak = 0.204651163, mirrorProbe = false)
    }

    @Test
    fun exactHomePlankToe23OfflinePhase0() {
        assertDemoRenders("home-plank-toe23", expectedAngle = 2,
            expectedMorphPeak = 0.239024390, mirrorProbe = false)
    }

    @Test
    fun exactHomePlankToe23OfflinePhase1() {
        assertDemoRenders("home-plank-toe23", expectedAngle = 2,
            expectedMorphPeak = 0.736585366, mirrorProbe = false)
    }

    @Test
    fun exactHomePlankToe23Pause23OfflinePhase0() {
        assertDemoRenders("home-plank-toe23-pause23", expectedAngle = 2,
            expectedMorphPeak = 0.150769231, mirrorProbe = false)
    }

    @Test
    fun exactHomePlankToe23Pause23OfflinePhase1() {
        assertDemoRenders("home-plank-toe23-pause23", expectedAngle = 2,
            expectedMorphPeak = 0.649230769, mirrorProbe = false)
    }

    @Test
    fun exactHomePlankToe23Tempo23OfflinePhase0() {
        assertDemoRenders("home-plank-toe23-tempo23", expectedAngle = 2,
            expectedMorphPeak = 0.167235495, mirrorProbe = false)
    }

    @Test
    fun exactHomePlankToe23Tempo23OfflinePhase1() {
        assertDemoRenders("home-plank-toe23-tempo23", expectedAngle = 2,
            expectedMorphPeak = 0.665529010, mirrorProbe = false)
    }

    @Test
    fun exactShouldertapOfflinePhase0() {
        assertDemoRenders("shouldertap", expectedAngle = 2,
            expectedMorphPeak = 0.239024390, mirrorProbe = false)
    }

    @Test
    fun exactShouldertapOfflinePhase1() {
        assertDemoRenders("shouldertap", expectedAngle = 2,
            expectedMorphPeak = 0.736585366, mirrorProbe = false)
    }

    @Test
    fun exactShouldertap_pauseOfflinePhase0() {
        assertDemoRenders("shouldertap_pause", expectedAngle = 2,
            expectedMorphPeak = 0.298113208, mirrorProbe = false)
    }

    @Test
    fun exactShouldertap_pauseOfflinePhase1() {
        assertDemoRenders("shouldertap_pause", expectedAngle = 2,
            expectedMorphPeak = 0.796226415, mirrorProbe = false)
    }

    @Test
    fun exactShouldertap_slowOfflinePhase0() {
        assertDemoRenders("shouldertap_slow", expectedAngle = 2,
            expectedMorphPeak = 0.167235495, mirrorProbe = false)
    }

    @Test
    fun exactShouldertap_slowOfflinePhase1() {
        assertDemoRenders("shouldertap_slow", expectedAngle = 2,
            expectedMorphPeak = 0.665529010, mirrorProbe = false)
    }

    @Test
    fun lateralHipClipsKeepHeadrestAndMatFixedInThePackedModel() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val exactIds = listOf("sideleg", "sideleg_pause", "sideleg_slow", "clam", "clam_pause", "clam_slow")
        for (id in exactIds) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val gltf = org.json.JSONObject(descriptor.getString("json"))
            val nodes = gltf.getJSONArray("nodes")
            fun nodeIndex(name: String) = (0 until nodes.length()).single {
                nodes.getJSONObject(it).optString("name") == name
            }
            val mat = nodeIndex("Colchoneta de apoyo")
            val headrest = nodeIndex("Soporte blando para la cabeza")
            val supports = setOf(mat, headrest)
            val nodesWithParents = (0 until nodes.length()).flatMap { i ->
                val children = nodes.getJSONObject(i).optJSONArray("children")
                if (children == null) emptyList() else (0 until children.length()).map { children.getInt(it) }
            }
            assertTrue("supports are stationary top-level nodes: $id", supports.none { it in nodesWithParents })
            fun meshY(index: Int, bound: String): List<Double> {
                val node = nodes.getJSONObject(index)
                val ty = node.getJSONArray("translation").getDouble(1)
                val sy = node.optJSONArray("scale")?.getDouble(1) ?: 1.0
                val prims = gltf.getJSONArray("meshes").getJSONObject(node.getInt("mesh")).getJSONArray("primitives")
                return (0 until prims.length()).map { i ->
                    val position = prims.getJSONObject(i).getJSONObject("attributes").getInt("POSITION")
                    ty + sy * gltf.getJSONArray("accessors").getJSONObject(position).getJSONArray(bound).getDouble(1)
                }
            }
            assertEquals("headrest meets the mat surface: $id",
                checkNotNull(meshY(mat, "max").maxOrNull()), checkNotNull(meshY(headrest, "min").minOrNull()), 0.001)
            val animations = gltf.getJSONArray("animations")
            val clip = (0 until animations.length()).map { animations.getJSONObject(it) }
                .single { it.getString("name") == entry.clip }
            val channels = clip.getJSONArray("channels")
            assertTrue("no bound animation targets support nodes: $id", (0 until channels.length()).none {
                channels.getJSONObject(it).getJSONObject("target").optInt("node", -1) in supports
            })
        }
    }

    @Test
    fun exactDbcalfOfflinePhase0() {
        assertDemoRenders("dbcalf", expectedAngle = 1,
            expectedMorphPeak = 0.462184874, mirrorProbe = false)
    }

    @Test
    fun exactDbcalf_pauseOfflinePhase0() {
        assertDemoRenders("dbcalf_pause", expectedAngle = 1,
            expectedMorphPeak = 0.570469799, mirrorProbe = false)
    }

    @Test
    fun exactDbcalf_slowOfflinePhase0() {
        assertDemoRenders("dbcalf_slow", expectedAngle = 1,
            expectedMorphPeak = 0.359477124, mirrorProbe = false)
    }

    @Test
    fun exactLegextendControl18OfflinePhase0() {
        assertDemoRenders("legextend-control18", expectedAngle = 1,
            expectedMorphPeak = 0.326478149, mirrorProbe = false)
    }

    @Test
    fun exactLegextendControl18OfflinePhase1() {
        assertDemoRenders("legextend-control18", expectedAngle = 1,
            expectedMorphPeak = 0.825192802, mirrorProbe = false)
    }

    @Test
    fun exactSplitControl18OfflinePhase0() {
        assertDemoRenders("split-control18", expectedAngle = 1,
            expectedMorphPeak = 0.285000000, mirrorProbe = false)
    }

    @Test
    fun exactSplitControl18OfflinePhase1() {
        assertDemoRenders("split-control18", expectedAngle = 1,
            expectedMorphPeak = 0.785000000, mirrorProbe = false)
    }

    @Test
    fun exactSplitpauseOfflinePhase0() {
        assertDemoRenders("splitpause", expectedAngle = 1,
            expectedMorphPeak = 0.257462687, mirrorProbe = false)
    }

    @Test
    fun exactSplitpauseOfflinePhase1() {
        assertDemoRenders("splitpause", expectedAngle = 1,
            expectedMorphPeak = 0.757462687, mirrorProbe = false)
    }

    @Test
    fun exactSplit1519OfflinePhase0() {
        assertDemoRenders("split-15-19", expectedAngle = 1,
            expectedMorphPeak = 0.158261803, mirrorProbe = false)
    }

    @Test
    fun exactSplit1519OfflinePhase1() {
        assertDemoRenders("split-15-19", expectedAngle = 1,
            expectedMorphPeak = 0.855150215, mirrorProbe = false)
    }

    @Test
    fun exactSplit1519OfflinePhase2() {
        assertDemoRenders("split-15-19", expectedAngle = 1,
            expectedMorphPeak = 0.265826180, mirrorProbe = false)
    }

    @Test
    fun exactSplit1519OfflinePhase3() {
        assertDemoRenders("split-15-19", expectedAngle = 1,
            expectedMorphPeak = 0.355150215, mirrorProbe = false)
    }

    @Test
    fun exactSplit1519OfflinePhase4() {
        assertDemoRenders("split-15-19", expectedAngle = 1,
            expectedMorphPeak = 0.765826180, mirrorProbe = false)
    }

    @Test
    fun exactSplit1519OfflinePhase5() {
        assertDemoRenders("split-15-19", expectedAngle = 1,
            expectedMorphPeak = 0.658261803, mirrorProbe = false)
    }

    @Test
    fun exactGoblet1519OfflinePhase0() {
        assertDemoRenders("goblet-15-19", expectedAngle = 0,
            expectedMorphPeak = 0.303188709, mirrorProbe = false)
    }

    @Test
    fun exactGoblet1519OfflinePhase1() {
        assertDemoRenders("goblet-15-19", expectedAngle = 0,
            expectedMorphPeak = 0.527443806, mirrorProbe = false)
    }

    @Test
    fun exactGoblet1519OfflinePhase2() {
        assertDemoRenders("goblet-15-19", expectedAngle = 0,
            expectedMorphPeak = 0.712493466, mirrorProbe = false)
    }

    @Test
    fun exactGobletControl18OfflinePhase0() {
        assertDemoRenders("goblet-control18", expectedAngle = 0,
            expectedMorphPeak = 0.586309534, mirrorProbe = false)
    }

    @Test
    fun exactGobletholdOfflinePhase0() {
        assertDemoRenders("goblethold", expectedAngle = 0,
            expectedMorphPeak = 0.510489521, mirrorProbe = false)
    }

    @Test
    fun exactOverhead1519OfflinePhase0() {
        assertDemoRenders("overhead-15-19", expectedAngle = 0,
            expectedMorphPeak = 0.313643492, mirrorProbe = false)
    }

    @Test
    fun exactOverhead1519OfflinePhase1() {
        assertDemoRenders("overhead-15-19", expectedAngle = 0,
            expectedMorphPeak = 0.522216414, mirrorProbe = false)
    }

    @Test
    fun exactOverhead1519OfflinePhase2() {
        assertDemoRenders("overhead-15-19", expectedAngle = 0,
            expectedMorphPeak = 0.707266074, mirrorProbe = false)
    }

    @Test
    fun controlledKneeExtensionAndLoadedDemosKeepExactEquipment() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val instruments = mapOf(
            "legextend-control18" to ("Silla ·" to 8),
            "dbcalf" to ("Mancuerna" to 2),
            "dbcalf_pause" to ("Mancuerna" to 2),
            "dbcalf_slow" to ("Mancuerna" to 2),
            "goblet-15-19" to ("Goblet ·" to 5),
            "goblet-control18" to ("Goblet ·" to 5),
            "goblethold" to ("Goblet ·" to 5),
            "overhead-15-19" to ("Mancuerna" to 2),
        )
        for ((id, instrument) in instruments) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val gltf = org.json.JSONObject(descriptor.getString("json"))
            val nodes = gltf.getJSONArray("nodes")
            val equipment = (0 until nodes.length()).filter {
                nodes.getJSONObject(it).optString("name").startsWith(instrument.first)
            }.toSet()
            assertEquals("exact equipment meshes for $id", instrument.second, equipment.size)
            val chair = id == "legextend-control18"
            for (part in equipment) {
                val node = nodes.getJSONObject(part)
                val prims = gltf.getJSONArray("meshes").getJSONObject(node.getInt("mesh")).getJSONArray("primitives")
                assertTrue("packaged weight mesh must follow body skin: $id", chair || node.optInt("skin", -1) == 0)
                for (i in 0 until prims.length()) {
                    val flags = prims.getJSONObject(i).getJSONObject("attributes")
                    assertEquals("equipment JOINTS_0: $id", !chair, flags.has("JOINTS_0"))
                    assertEquals("equipment WEIGHTS_0: $id", !chair, flags.has("WEIGHTS_0"))
                }
            }
            val permanentlyStill = equipment.toMutableSet()
            if (chair) {
                while (true) {
                    val parents = (0 until nodes.length()).filter { i ->
                        val children = nodes.getJSONObject(i).optJSONArray("children")
                        children != null && (0 until children.length()).any { children.getInt(it) in permanentlyStill }
                    }
                    if (!permanentlyStill.addAll(parents)) break
                }
            }
            val clips = gltf.getJSONArray("animations")
            val clip = (0 until clips.length()).map { clips.getJSONObject(it) }.single { it.getString("name") == entry.clip }
            val channels = clip.getJSONArray("channels")
            assertTrue("equipment has no independent animation: $id", (0 until channels.length()).none {
                channels.getJSONObject(it).getJSONObject("target").optInt("node", -1) in permanentlyStill
            })
        }
    }

    @Test
    fun exactHomeSquatnarrow30OfflinePhase0() {
        assertDemoRenders("home-squatnarrow30", expectedAngle = 1,
            expectedMorphPeak = 0.512295094, mirrorProbe = false)
    }

    @Test
    fun exactHomeSquatnarrow30Hold30OfflinePhase0() {
        assertDemoRenders("home-squatnarrow30-hold30", expectedAngle = 1,
            expectedMorphPeak = 0.508670529, mirrorProbe = false)
    }

    @Test
    fun exactHomeSquatnarrow30Ecc30OfflinePhase0() {
        assertDemoRenders("home-squatnarrow30-ecc30", expectedAngle = 1,
            expectedMorphPeak = 0.385802476, mirrorProbe = false)
    }

    @Test
    fun exactSumoOfflinePhase0() {
        assertDemoRenders("sumo", expectedAngle = 1,
            expectedMorphPeak = 0.508196721, mirrorProbe = false)
    }

    @Test
    fun exactSumo_pauseOfflinePhase0() {
        assertDemoRenders("sumo_pause", expectedAngle = 1,
            expectedMorphPeak = 0.605263158, mirrorProbe = false)
    }

    @Test
    fun exactSumo_slowOfflinePhase0() {
        assertDemoRenders("sumo_slow", expectedAngle = 1,
            expectedMorphPeak = 0.385093168, mirrorProbe = false)
    }

    @Test
    fun exactDoublefrontOfflinePhase0() {
        assertDemoRenders("doublefront", expectedAngle = 1,
            expectedMorphPeak = 0.508196721, mirrorProbe = false)
    }

    @Test
    fun exactDoublefront_pauseOfflinePhase0() {
        assertDemoRenders("doublefront_pause", expectedAngle = 1,
            expectedMorphPeak = 0.605263158, mirrorProbe = false)
    }

    @Test
    fun exactDoublefront_slowOfflinePhase0() {
        assertDemoRenders("doublefront_slow", expectedAngle = 1,
            expectedMorphPeak = 0.385093168, mirrorProbe = false)
    }

    @Test
    fun exactChairOfflinePhase0() {
        assertDemoRenders("chair", expectedAngle = 1,
            expectedMorphPeak = 0.500000000, mirrorProbe = false)
    }

    @Test
    fun exactChair_pauseOfflinePhase0() {
        assertDemoRenders("chair_pause", expectedAngle = 1,
            expectedMorphPeak = 0.598684211, mirrorProbe = false)
    }

    @Test
    fun exactChair_slowOfflinePhase0() {
        assertDemoRenders("chair_slow", expectedAngle = 1,
            expectedMorphPeak = 0.376543210, mirrorProbe = false)
    }

    @Test
    fun exactHomeSquatheels30OfflinePhase0() {
        assertDemoRenders("home-squatheels30", expectedAngle = 1,
            expectedMorphPeak = 0.512295094, mirrorProbe = false)
    }

    @Test
    fun exactHomeSquatheels30Hold30OfflinePhase0() {
        assertDemoRenders("home-squatheels30-hold30", expectedAngle = 1,
            expectedMorphPeak = 0.508670529, mirrorProbe = false)
    }

    @Test
    fun exactHomeSquatheels30Ecc30OfflinePhase0() {
        assertDemoRenders("home-squatheels30-ecc30", expectedAngle = 1,
            expectedMorphPeak = 0.385802476, mirrorProbe = false)
    }

    @Test
    fun squatClipsKeepExactRackChairAndWedgeEquipment() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val ids = listOf(
            "doublefront", "doublefront_pause", "doublefront_slow",
            "chair", "chair_pause", "chair_slow",
            "home-squatheels30", "home-squatheels30-hold30", "home-squatheels30-ecc30",
        )
        for (id in ids) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val model = org.json.JSONObject(descriptor.getString("json"))
            val nodes = model.getJSONArray("nodes")
            fun indices(prefix: String) = (0 until nodes.length()).filter {
                nodes.getJSONObject(it).optString("name").startsWith(prefix)
            }
            fun axisBounds(index: Int, axis: Int, key: String): List<Double> {
                val node = nodes.getJSONObject(index)
                val translate = node.optJSONArray("translation")?.getDouble(axis) ?: 0.0
                val scale = node.optJSONArray("scale")?.getDouble(axis) ?: 1.0
                val prims = model.getJSONArray("meshes").getJSONObject(node.getInt("mesh")).getJSONArray("primitives")
                return (0 until prims.length()).map { i ->
                    val accessor = prims.getJSONObject(i).getJSONObject("attributes").getInt("POSITION")
                    translate + scale * model.getJSONArray("accessors").getJSONObject(accessor).getJSONArray(key).getDouble(axis)
                }
            }
            val selected = when {
                id.startsWith("doublefront") -> indices("Mancuerna").also { weights ->
                    assertEquals(id, 2, weights.size)
                    assertTrue(weights.all { nodes.getJSONObject(it).optInt("skin", -1) == 0 })
                }
                id.startsWith("chair") -> indices("Silla ").also { chair ->
                    assertEquals(id, 8, chair.size)
                    val chairLegs = indices("Silla pata")
                    assertEquals(id, 4, chairLegs.size)
                    for (leg in chairLegs) assertEquals(id, 0.0, checkNotNull(axisBounds(leg, 1, "min").minOrNull()), 0.0005)
                    val back = indices("Silla respaldo").single()
                    val wall = indices("Pared referencia").single()
                    assertEquals("chair back meets fixed wall: $id",
                        checkNotNull(axisBounds(wall, 2, "max").maxOrNull()),
                        checkNotNull(axisBounds(back, 2, "min").minOrNull()), 0.0005)
                } + indices("Pared referencia")
                else -> indices("Cuña firme").also { wedge ->
                    val block = wedge.single()
                    assertEquals(id, 0.0, checkNotNull(axisBounds(block, 1, "min").minOrNull()), 0.0005)
                    assertEquals(id, 0.111138, checkNotNull(axisBounds(block, 1, "max").maxOrNull()), 0.0005)
                }
            }
            val tracked = selected.toMutableSet()
            if (!id.startsWith("doublefront")) {
                while (true) {
                    val parents = (0 until nodes.length()).filter { i ->
                        val children = nodes.getJSONObject(i).optJSONArray("children")
                        children != null && (0 until children.length()).any { children.getInt(it) in tracked }
                    }
                    if (!tracked.addAll(parents)) break
                }
            }
            val animations = model.getJSONArray("animations")
            val exact = (0 until animations.length()).map { animations.getJSONObject(it) }.single { it.getString("name") == entry.clip }
            val chans = exact.getJSONArray("channels")
            assertTrue("no independent instrument motion: $id", (0 until chans.length()).none {
                chans.getJSONObject(it).getJSONObject("target").optInt("node", -1) in tracked
            })
        }
    }

    @Test
    fun exactHomeCyclistdb30OfflinePhase0() {
        assertDemoRenders("home-cyclistdb30", expectedAngle = 1,
            expectedMorphPeak = 0.512295094, mirrorProbe = false)
    }

    @Test
    fun exactHomeCyclistdb30Hold30OfflinePhase0() {
        assertDemoRenders("home-cyclistdb30-hold30", expectedAngle = 1,
            expectedMorphPeak = 0.508670529, mirrorProbe = false)
    }

    @Test
    fun exactHomeCyclistdb30Ecc30OfflinePhase0() {
        assertDemoRenders("home-cyclistdb30-ecc30", expectedAngle = 1,
            expectedMorphPeak = 0.385802476, mirrorProbe = false)
    }

    @Test
    fun exactGymBackBb23OfflinePhase0() {
        assertDemoRenders("gym-back-bb23", expectedAngle = 1,
            expectedMorphPeak = 0.508196721, mirrorProbe = false)
    }

    @Test
    fun exactGymBackBb23Pause23OfflinePhase0() {
        assertDemoRenders("gym-back-bb23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.505747126, mirrorProbe = false)
    }

    @Test
    fun exactGymBackBb23Tempo23OfflinePhase0() {
        assertDemoRenders("gym-back-bb23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.385093168, mirrorProbe = false)
    }

    @Test
    fun exactGymBoxBb23OfflinePhase0() {
        assertDemoRenders("gym-box-bb23", expectedAngle = 1,
            expectedMorphPeak = 0.508196721, mirrorProbe = false)
    }

    @Test
    fun exactGymBoxBb23Pause23OfflinePhase0() {
        assertDemoRenders("gym-box-bb23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.505747126, mirrorProbe = false)
    }

    @Test
    fun exactGymBoxBb23Tempo23OfflinePhase0() {
        assertDemoRenders("gym-box-bb23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.385093168, mirrorProbe = false)
    }

    @Test
    fun exactGymFrontBb23OfflinePhase0() {
        assertDemoRenders("gym-front-bb23", expectedAngle = 1,
            expectedMorphPeak = 0.508196721, mirrorProbe = false)
    }

    @Test
    fun exactGymFrontBb23Pause23OfflinePhase0() {
        assertDemoRenders("gym-front-bb23-pause23", expectedAngle = 1,
            expectedMorphPeak = 0.505747126, mirrorProbe = false)
    }

    @Test
    fun exactGymFrontBb23Tempo23OfflinePhase0() {
        assertDemoRenders("gym-front-bb23-tempo23", expectedAngle = 1,
            expectedMorphPeak = 0.385093168, mirrorProbe = false)
    }

    @Test
    fun exactNew46ZercherOfflinePhase0() {
        assertDemoRenders("new46-zercher", expectedAngle = 1,
            expectedMorphPeak = 0.508196721, mirrorProbe = false)
    }

    @Test
    fun exactNew46DeepshiftOfflinePhase0() {
        assertDemoRenders("new46-deepshift", expectedAngle = 1,
            expectedMorphPeak = 0.245901639, mirrorProbe = false)
    }

    @Test
    fun exactNew46DeepshiftOfflinePhase1() {
        assertDemoRenders("new46-deepshift", expectedAngle = 1,
            expectedMorphPeak = 0.754098361, mirrorProbe = false)
    }

    @Test
    fun reviewedLoadedSquatsKeepExactFixedAndRiggedEquipment() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val ids = listOf(
            "home-cyclistdb30", "home-cyclistdb30-hold30", "home-cyclistdb30-ecc30",
            "gym-back-bb23", "gym-back-bb23-pause23", "gym-back-bb23-tempo23",
            "gym-box-bb23", "gym-box-bb23-pause23", "gym-box-bb23-tempo23",
            "gym-front-bb23", "gym-front-bb23-pause23", "gym-front-bb23-tempo23",
            "new46-zercher", "new46-deepshift",
        )
        for (id in ids) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val model = org.json.JSONObject(descriptor.getString("json"))
            val nodes = model.getJSONArray("nodes")
            fun indices(prefix: String) = (0 until nodes.length()).filter {
                nodes.getJSONObject(it).optString("name").startsWith(prefix)
            }
            val handRig = when {
                id.startsWith("home-cyclistdb30") -> indices("Goblet ·").also { assertEquals(id, 5, it.size) }
                id == "new46-deepshift" -> emptyList()
                else -> indices("Barra ").also { bar ->
                    assertEquals(id, 9, bar.size)
                    val exactShaft = when {
                        id.startsWith("gym-front-bb23") -> "Barra frontal eje"
                        id == "new46-zercher" -> "Barra Zercher eje"
                        else -> "Barra trasera eje"
                    }
                    assertEquals(id, 1, indices(exactShaft).size)
                }
            }
            assertTrue("weight parts bind to the body skin: $id",
                handRig.all { nodes.getJSONObject(it).optInt("skin", -1) == 0 })
            val static = when {
                id.startsWith("home-cyclistdb30") -> indices("Cuña firme").also { assertEquals(id, 1, it.size) }
                id.startsWith("gym-box-bb23") -> indices("Banco ").also {
                    assertEquals(id, 5, it.size)
                    assertEquals(id, 2, indices("Banco pie estable").size)
                }
                id == "new46-zercher" -> indices("Rack ").also {
                    assertEquals(id, 9, it.size)
                    assertEquals(id, 2, indices("Rack seguro").size)
                }
                id == "new46-deepshift" -> indices("Apoyo fijo ").also {
                    assertEquals(id, 5, it.size)
                    assertEquals(id, 1, indices("Apoyo fijo contacto").size)
                    assertEquals(id, 2, indices("Apoyo fijo base").size)
                }
                else -> emptyList()
            }
            val nodesWithParents = (0 until nodes.length()).flatMap { i ->
                val children = nodes.getJSONObject(i).optJSONArray("children")
                if (children == null) emptyList() else (0 until children.length()).map { children.getInt(it) }
            }
            assertTrue("support parts are stationary top-level meshes: $id", static.all {
                it !in nodesWithParents && !nodes.getJSONObject(it).has("skin")
            })
            val animations = model.getJSONArray("animations")
            val exact = (0 until animations.length()).map { animations.getJSONObject(it) }.single { it.getString("name") == entry.clip }
            val chans = exact.getJSONArray("channels")
            val equipment = (static + handRig).toSet()
            assertTrue("no independent equipment motion: $id", (0 until chans.length()).none {
                chans.getJSONObject(it).getJSONObject("target").optInt("node", -1) in equipment
            })
        }
    }

    @Test
    fun exactGarmentSquatControl18ShowsDescentAndReturn() {
        assertDemoRenders("squat-control18", expectedAngle = 0, expectedMorphPeak = 0.586309530)
    }

    @Test
    fun exactGarmentSquatholdShowsDescentAndReturn() {
        assertDemoRenders("squathold", expectedAngle = 0, expectedMorphPeak = 0.510489517)
    }

    @Test
    fun exactGarmentSquat1519ShowsDescentAndReturn() {
        assertDemoRenders("squat-15-19", expectedAngle = 0, expectedMorphPeak = 0.303188709)
    }

    @Test
    fun exactGarmentHomeSquatpulse30ShowsDescentAndReturn() {
        assertDemoRenders("home-squatpulse30", expectedAngle = 0, expectedMorphPeak = 0.346432265)
    }

    @Test
    fun exactGarmentHomeSquatpulse30Hold30ShowsDescentAndReturn() {
        assertDemoRenders("home-squatpulse30-hold30", expectedAngle = 0, expectedMorphPeak = 0.264404104)
    }

    @Test
    fun exactGarmentHomeSquatpulse30Ecc30ShowsDescentAndReturn() {
        assertDemoRenders("home-squatpulse30-ecc30", expectedAngle = 0, expectedMorphPeak = 0.293345009)
    }

    @Test
    fun squatHemAndBothGarmentChannelsPreserveTheApprovedPackedGeometry() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val entries = listOf("squat", "squat-control18", "squathold", "squat-15-19",
            "home-squatpulse30", "home-squatpulse30-hold30", "home-squatpulse30-ecc30")
        val garmentNames = setOf("Polo deportivo", "Buzo deportivo")
        var reference: Map<String, List<String>>? = null
        for (id in entries) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val rig = org.json.JSONObject(descriptor.getString("json"))
            val buffer = java.nio.ByteBuffer.allocate(descriptor.getInt("bytes"))
                .order(java.nio.ByteOrder.LITTLE_ENDIAN)
            val pack = descriptor.getJSONArray("pack")
            val chunks = List(pack.length()) {
                context.assets.open("monarca3d/chunks/${pack.getString(it)}.bin").use { it.readBytes() }
            }
            val pieces = descriptor.getJSONArray("parts")
            for (i in 0 until pieces.length()) {
                val piece = pieces.getJSONArray(i)
                buffer.position(piece.getInt(0))
                buffer.put(chunks[piece.getInt(1)], piece.getInt(2), piece.getInt(3))
            }
            fun floats(index: Int, width: Int): List<Float> {
                val a = rig.getJSONArray("accessors").getJSONObject(index)
                assertEquals(5126, a.getInt("componentType"))
                assertEquals(if (width == 1) "SCALAR" else "VEC3", a.getString("type"))
                val bv = rig.getJSONArray("bufferViews").getJSONObject(a.getInt("bufferView"))
                val start = a.optInt("byteOffset") + bv.optInt("byteOffset")
                val stride = bv.optInt("byteStride", width * 4)
                return List(a.getInt("count") * width) {
                    buffer.getFloat(start + (it / width) * stride + (it % width) * 4)
                }
            }
            fun fingerprint(index: Int): String {
                val digest = java.security.MessageDigest.getInstance("SHA-256")
                for (f in floats(index, width = 3)) {
                    val bits = f.toRawBits()
                    for (shift in 0..24 step 8) digest.update((bits ushr shift).toByte())
                }
                return digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            }
            val animations = rig.getJSONArray("animations")
            val clip = (0 until animations.length()).map { animations.getJSONObject(it) }
                .single { it.getString("name") == entry.clip }
            val channels = clip.getJSONArray("channels")
            val geometry = mutableMapOf<String, List<String>>()
            for (i in 0 until channels.length()) {
                val channel = channels.getJSONObject(i)
                val target = channel.getJSONObject("target")
                if (target.getString("path") != "weights") continue
                val node = rig.getJSONArray("nodes").getJSONObject(target.getInt("node"))
                val garment = node.getString("name")
                assertTrue("unique supported garment in $id: $garment", garment in garmentNames && garment !in geometry)
                assertEquals("garment stays skinned in $id", 0, node.getInt("skin"))
                val sampler = clip.getJSONArray("samplers").getJSONObject(channel.getInt("sampler"))
                assertEquals("LINEAR", sampler.optString("interpolation", "LINEAR"))
                val time = floats(sampler.getInt("input"), width = 1)
                val weights = floats(sampler.getInt("output"), width = 1)
                assertEquals(time.size, weights.size)
                assertTrue("strict keyframe order for $id / $garment", time.zipWithNext().all { (a, b) -> a < b })
                assertTrue("first frame/lowered hem/return for $id / $garment",
                    weights.first() < .06f && weights.max() >= .95f && weights.last() < .06f)
                val mesh = rig.getJSONArray("meshes").getJSONObject(node.getInt("mesh"))
                val targets = mesh.getJSONObject("extras").getJSONArray("targetNames")
                assertEquals(1, targets.length())
                assertEquals("Caída al descender", targets.getString(0))
                val primitives = mesh.getJSONArray("primitives")
                geometry[garment] = (0 until primitives.length()).flatMap { n ->
                    val primitive = primitives.getJSONObject(n)
                    val base = primitive.getJSONObject("attributes")
                    val delta = primitive.getJSONArray("targets").getJSONObject(0)
                    listOf(base, delta).flatMap { attrs ->
                        listOf("POSITION", "NORMAL").filter { attrs.has(it) }
                            .map { axis -> "$axis:${fingerprint(attrs.getInt(axis))}" }
                    }
                }
            }
            assertEquals("exact two animated garments for $id", garmentNames, geometry.keys)
            if (reference == null) reference = geometry
            else assertEquals("base silhouette and hem morph of the approved squat for $id", reference, geometry)
            Log.i("MonarcaDemoOnDeviceTest", "Packed garment silhouette and animated hem verified for $id")
        }
    }

    @Test
    fun exactSingleSquat19FirstAuthoredSideOffline() {
        assertDemoRenders("single-squat19", expectedAngle = 1, expectedMorphPeak = 0.2181818182)
    }

    @Test
    fun exactSingleSquat19SecondAuthoredSideOffline() {
        assertDemoRenders("single-squat19", expectedAngle = 1, expectedMorphPeak = 0.7181818182)
    }

    @Test
    fun exactElite4120PistolFirstAuthoredSideOffline() {
        assertDemoRenders("elite4120-pistol", expectedAngle = 1, expectedMorphPeak = 0.2181818182)
    }

    @Test
    fun exactElite4120PistolSecondAuthoredSideOffline() {
        assertDemoRenders("elite4120-pistol", expectedAngle = 1, expectedMorphPeak = 0.7181818182)
    }

    @Test
    fun exactHomePistolDb23FirstAuthoredSideOffline() {
        assertDemoRenders("home-pistol-db23", expectedAngle = 1, expectedMorphPeak = 0.2181818182)
    }

    @Test
    fun exactHomePistolDb23SecondAuthoredSideOffline() {
        assertDemoRenders("home-pistol-db23", expectedAngle = 1, expectedMorphPeak = 0.7181818182)
    }

    @Test
    fun exactHomePistolDb23Pause23FirstAuthoredSideOffline() {
        assertDemoRenders("home-pistol-db23-pause23", expectedAngle = 1, expectedMorphPeak = 0.1538461538)
    }

    @Test
    fun exactHomePistolDb23Pause23SecondAuthoredSideOffline() {
        assertDemoRenders("home-pistol-db23-pause23", expectedAngle = 1, expectedMorphPeak = 0.6538461538)
    }

    @Test
    fun exactHomePistolDb23Tempo23FirstAuthoredSideOffline() {
        assertDemoRenders("home-pistol-db23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.1477794793)
    }

    @Test
    fun exactHomePistolDb23Tempo23SecondAuthoredSideOffline() {
        assertDemoRenders("home-pistol-db23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.6477794793)
    }

    @Test
    fun exactHomePistolBox23FirstAuthoredSideOffline() {
        assertDemoRenders("home-pistol-box23", expectedAngle = 1, expectedMorphPeak = 0.2181818182)
    }

    @Test
    fun exactHomePistolBox23SecondAuthoredSideOffline() {
        assertDemoRenders("home-pistol-box23", expectedAngle = 1, expectedMorphPeak = 0.7181818182)
    }

    @Test
    fun exactHomePistolBox23Pause23FirstAuthoredSideOffline() {
        assertDemoRenders("home-pistol-box23-pause23", expectedAngle = 1, expectedMorphPeak = 0.1538461538)
    }

    @Test
    fun exactHomePistolBox23Pause23SecondAuthoredSideOffline() {
        assertDemoRenders("home-pistol-box23-pause23", expectedAngle = 1, expectedMorphPeak = 0.6538461538)
    }

    @Test
    fun exactHomePistolBox23Tempo23FirstAuthoredSideOffline() {
        assertDemoRenders("home-pistol-box23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.1477794793)
    }

    @Test
    fun exactHomePistolBox23Tempo23SecondAuthoredSideOffline() {
        assertDemoRenders("home-pistol-box23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.6477794793)
    }

    @Test
    fun exactHomeSkaterSquat23FirstAuthoredSideOffline() {
        assertDemoRenders("home-skater-squat23", expectedAngle = 1, expectedMorphPeak = 0.2181818182)
    }

    @Test
    fun exactHomeSkaterSquat23SecondAuthoredSideOffline() {
        assertDemoRenders("home-skater-squat23", expectedAngle = 1, expectedMorphPeak = 0.7181818182)
    }

    @Test
    fun exactHomeSkaterSquat23Pause23FirstAuthoredSideOffline() {
        assertDemoRenders("home-skater-squat23-pause23", expectedAngle = 1, expectedMorphPeak = 0.1538461538)
    }

    @Test
    fun exactHomeSkaterSquat23Pause23SecondAuthoredSideOffline() {
        assertDemoRenders("home-skater-squat23-pause23", expectedAngle = 1, expectedMorphPeak = 0.6538461538)
    }

    @Test
    fun exactHomeSkaterSquat23Tempo23FirstAuthoredSideOffline() {
        assertDemoRenders("home-skater-squat23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.1477794793)
    }

    @Test
    fun exactHomeSkaterSquat23Tempo23SecondAuthoredSideOffline() {
        assertDemoRenders("home-skater-squat23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.6477794793)
    }

    @Test
    fun singleLegBenchIsStaticAndCounterweightIsOnlyRigDriven() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cases = mapOf(
            "home-pistol-box23" to "Banco",
            "home-pistol-box23-pause23" to "Banco",
            "home-pistol-box23-tempo23" to "Banco",
            "home-pistol-db23" to "Contrapeso",
            "home-pistol-db23-pause23" to "Contrapeso",
            "home-pistol-db23-tempo23" to "Contrapeso",
        )
        for ((id, prefix) in cases) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val model = org.json.JSONObject(descriptor.getString("json"))
            val nodes = model.getJSONArray("nodes")
            val gear = (0 until nodes.length()).filter {
                nodes.getJSONObject(it).optString("name").startsWith(prefix)
            }.toMutableSet()
            assertEquals("five exact equipment meshes for $id", 5, gear.size)
            val meshes = model.getJSONArray("meshes")
            for (node in gear.map { nodes.getJSONObject(it) }) {
                assertEquals("only the counterweight is skinned for $id", prefix == "Contrapeso", node.has("skin"))
                val primitives = meshes.getJSONObject(node.getInt("mesh")).getJSONArray("primitives")
                for (i in 0 until primitives.length()) {
                    val attrs = primitives.getJSONObject(i).getJSONObject("attributes")
                    assertEquals(prefix == "Contrapeso", attrs.has("JOINTS_0"))
                    assertEquals(prefix == "Contrapeso", attrs.has("WEIGHTS_0"))
                }
            }
            if (prefix == "Banco") {
                while (true) {
                    val parents = (0 until nodes.length()).filter {
                        val children = nodes.getJSONObject(it).optJSONArray("children")
                        children != null && (0 until children.length()).any { i -> children.getInt(i) in gear }
                    }
                    if (!gear.addAll(parents)) break
                }
            }
            val animations = model.getJSONArray("animations")
            val clip = (0 until animations.length()).map { animations.getJSONObject(it) }
                .single { it.getString("name") == entry.clip }
            val channels = clip.getJSONArray("channels")
            assertTrue("no independent accessory motion for $id", (0 until channels.length()).none {
                channels.getJSONObject(it).getJSONObject("target").optInt("node", -1) in gear
            })
        }
    }

    @Test
    fun exactDbsumoKeepsLoadContactOnNarrowNativeStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertContacts(context, "dbsumo",
            "d2a2ca29aa2c87d2b257b96c4580e3c648f0abbc27032743225fa68ddbef65f3",
            "fc548a7f2ffabdfb63e3883ccc0972a794db4a4a49176f9a41a85517eebccb92", bottom = 2.0666666667, expectedDuration = 4.0666666667)
        assertDemoRenders("dbsumo", expectedAngle = 1, expectedMorphPeak = 0.5081967213,
            narrowStage = true)
    }

    @Test
    fun exactDbsumoPauseKeepsLoadContactOnNarrowNativeStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertContacts(context, "dbsumo_pause",
            "d2a2ca29aa2c87d2b257b96c4580e3c648f0abbc27032743225fa68ddbef65f3",
            "7b0b8838f7527b3f9d36b33465d7353b1db01a5fe9f9aca19944a346a78aa8b3", bottom = 3.0666666667, expectedDuration = 5.0666666667)
        assertDemoRenders("dbsumo_pause", expectedAngle = 1, expectedMorphPeak = 0.6052631579,
            narrowStage = true)
    }

    @Test
    fun exactDbsumoSlowKeepsLoadContactOnNarrowNativeStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertContacts(context, "dbsumo_slow",
            "d2a2ca29aa2c87d2b257b96c4580e3c648f0abbc27032743225fa68ddbef65f3",
            "fc548a7f2ffabdfb63e3883ccc0972a794db4a4a49176f9a41a85517eebccb92", bottom = 2.0666666667, expectedDuration = 5.3666666667)
        assertDemoRenders("dbsumo_slow", expectedAngle = 1, expectedMorphPeak = 0.3850931677,
            narrowStage = true)
    }

    @Test
    fun exactNew46OverheadsquatKeepsLoadContactOnNarrowNativeStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertContacts(context, "new46-overheadsquat",
            "8937ab553a68aa2d31693e4e35e5e715c14f159be22dd1e9484729eb98e0cb98",
            "3a33808b7971607543a4ee094c9b175566c7194c55f9d1f1432fccde7b22d69c", bottom = 2.0666666667, expectedDuration = 4.0666666667)
        assertDemoRenders("new46-overheadsquat", expectedAngle = 1, expectedMorphPeak = 0.5081967213,
            narrowStage = true)
    }

    @Test
    fun exactHomeShrimp23InitialSideOffline() {
        assertDemoRenders("home-shrimp23", expectedAngle = 1, expectedMorphPeak = 0.2181818182)
    }

    @Test
    fun exactHomeShrimp23OtherAuthoredSideOffline() {
        assertDemoRenders("home-shrimp23", expectedAngle = 1, expectedMorphPeak = 0.7181818182)
    }

    @Test
    fun exactHomeShrimp23Pause23InitialSideOffline() {
        assertDemoRenders("home-shrimp23-pause23", expectedAngle = 1, expectedMorphPeak = 0.1939102564)
    }

    @Test
    fun exactHomeShrimp23Pause23OtherAuthoredSideOffline() {
        assertDemoRenders("home-shrimp23-pause23", expectedAngle = 1, expectedMorphPeak = 0.6939102564)
    }

    @Test
    fun exactHomeShrimp23Tempo23InitialSideOffline() {
        assertDemoRenders("home-shrimp23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.1477794793)
    }

    @Test
    fun exactHomeShrimp23Tempo23OtherAuthoredSideOffline() {
        assertDemoRenders("home-shrimp23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.6477794793)
    }

    @Test
    fun exactNew46SissysquatInitialSideOffline() {
        assertDemoRenders("new46-sissysquat", expectedAngle = 1, expectedMorphPeak = 0.4282442748)
    }

    @Test
    fun exactNew46SissysquatReturnOffline() {
        assertDemoRenders("new46-sissysquat", expectedAngle = 1, expectedMorphPeak = 0.6366412214)
    }

    @Test
    fun exactHomeStepLateral23InitialSideOffline() {
        assertDemoRenders("home-step-lateral23", expectedAngle = 1, expectedMorphPeak = 0.5011764706)
    }

    @Test
    fun exactHomeStepLateral23MirroredSideOffline() {
        assertDemoRenders("home-step-lateral23", expectedAngle = 1, expectedMorphPeak = 0.5011764706, mirrorProbe = true)
    }

    @Test
    fun exactHomeStepLateral23Pause23InitialSideOffline() {
        assertDemoRenders("home-step-lateral23-pause23", expectedAngle = 1, expectedMorphPeak = 0.4415823365)
    }

    @Test
    fun exactHomeStepLateral23Pause23MirroredSideOffline() {
        assertDemoRenders("home-step-lateral23-pause23", expectedAngle = 1, expectedMorphPeak = 0.4415823365, mirrorProbe = true)
    }

    @Test
    fun exactHomeStepLateral23Tempo23InitialSideOffline() {
        assertDemoRenders("home-step-lateral23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.3704347824)
    }

    @Test
    fun exactHomeStepLateral23Tempo23MirroredSideOffline() {
        assertDemoRenders("home-step-lateral23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.3704347824, mirrorProbe = true)
    }

    @Test
    fun exactHomeStepCross23InitialSideOffline() {
        assertDemoRenders("home-step-cross23", expectedAngle = 1, expectedMorphPeak = 0.5011764706)
    }

    @Test
    fun exactHomeStepCross23MirroredSideOffline() {
        assertDemoRenders("home-step-cross23", expectedAngle = 1, expectedMorphPeak = 0.5011764706, mirrorProbe = true)
    }

    @Test
    fun exactHomeStepCross23Pause23InitialSideOffline() {
        assertDemoRenders("home-step-cross23-pause23", expectedAngle = 1, expectedMorphPeak = 0.4415823365)
    }

    @Test
    fun exactHomeStepCross23Pause23MirroredSideOffline() {
        assertDemoRenders("home-step-cross23-pause23", expectedAngle = 1, expectedMorphPeak = 0.4415823365, mirrorProbe = true)
    }

    @Test
    fun exactHomeStepCross23Tempo23InitialSideOffline() {
        assertDemoRenders("home-step-cross23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.3704347824)
    }

    @Test
    fun exactHomeStepCross23Tempo23MirroredSideOffline() {
        assertDemoRenders("home-step-cross23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.3704347824, mirrorProbe = true)
    }

    @Test
    fun exactHomeSplithigh30InitialSideOffline() {
        assertDemoRenders("home-splithigh30", expectedAngle = 1, expectedMorphPeak = 0.3652941176)
    }

    @Test
    fun exactHomeSplithigh30MirroredSideOffline() {
        assertDemoRenders("home-splithigh30", expectedAngle = 1, expectedMorphPeak = 0.3652941176, mirrorProbe = true)
    }

    @Test
    fun exactHomeSplithigh30Ecc30InitialSideOffline() {
        assertDemoRenders("home-splithigh30-ecc30", expectedAngle = 1, expectedMorphPeak = 0.2802346569)
    }

    @Test
    fun exactHomeSplithigh30Ecc30MirroredSideOffline() {
        assertDemoRenders("home-splithigh30-ecc30", expectedAngle = 1, expectedMorphPeak = 0.2802346569, mirrorProbe = true)
    }

    @Test
    fun exactHomeSplithigh30Hold30InitialSideOffline() {
        assertDemoRenders("home-splithigh30-hold30", expectedAngle = 1, expectedMorphPeak = 0.3478066247)
    }

    @Test
    fun exactHomeSplithigh30Hold30MirroredSideOffline() {
        assertDemoRenders("home-splithigh30-hold30", expectedAngle = 1, expectedMorphPeak = 0.3478066247, mirrorProbe = true)
    }

    @Test
    fun exactDbsplitSlowInitialSideOffline() {
        assertDemoRenders("dbsplit_slow", expectedAngle = 1, expectedMorphPeak = 0.2802346569)
    }

    @Test
    fun exactDbsplitSlowMirroredSideOffline() {
        assertDemoRenders("dbsplit_slow", expectedAngle = 1, expectedMorphPeak = 0.2802346569, mirrorProbe = true)
    }

    @Test
    fun exactDbsplitPauseInitialSideOffline() {
        assertDemoRenders("dbsplit_pause", expectedAngle = 1, expectedMorphPeak = 0.2894999999)
    }

    @Test
    fun exactDbsplitPauseMirroredSideOffline() {
        assertDemoRenders("dbsplit_pause", expectedAngle = 1, expectedMorphPeak = 0.2894999999, mirrorProbe = true)
    }

    @Test
    fun exactDbsplitInitialSideOffline() {
        assertDemoRenders("dbsplit", expectedAngle = 1, expectedMorphPeak = 0.3652941174)
    }

    @Test
    fun exactDbsplitMirroredSideOffline() {
        assertDemoRenders("dbsplit", expectedAngle = 1, expectedMorphPeak = 0.3652941174, mirrorProbe = true)
    }

    @Test
    fun exactBulgarianInitialSideOffline() {
        assertDemoRenders("bulgarian", expectedAngle = 1, expectedMorphPeak = 0.3652941176)
    }

    @Test
    fun exactBulgarianMirroredSideOffline() {
        assertDemoRenders("bulgarian", expectedAngle = 1, expectedMorphPeak = 0.3652941176, mirrorProbe = true)
    }

    @Test
    fun exactStepAndSplitSupportsStayStaticAndWeightsFollowRig() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cases = mapOf(
            "home-shrimp23" to listOf(Triple("Apoyo fijo", 5, false)),
            "home-shrimp23-pause23" to listOf(Triple("Apoyo fijo", 5, false)),
            "home-shrimp23-tempo23" to listOf(Triple("Apoyo fijo", 5, false)),
            "new46-sissysquat" to listOf(Triple("Apoyo fijo", 3, false)),
            "home-step-lateral23" to listOf(Triple("Plataforma", 7, false)),
            "home-step-lateral23-pause23" to listOf(Triple("Plataforma", 7, false)),
            "home-step-lateral23-tempo23" to listOf(Triple("Plataforma", 7, false)),
            "home-step-cross23" to listOf(Triple("Plataforma", 7, false)),
            "home-step-cross23-pause23" to listOf(Triple("Plataforma", 7, false)),
            "home-step-cross23-tempo23" to listOf(Triple("Plataforma", 7, false)),
            "home-splithigh30" to listOf(Triple("Plataforma", 7, false), Triple("Mancuerna", 2, true)),
            "home-splithigh30-ecc30" to listOf(Triple("Plataforma", 7, false), Triple("Mancuerna", 2, true)),
            "home-splithigh30-hold30" to listOf(Triple("Plataforma", 7, false), Triple("Mancuerna", 2, true)),
            "dbsplit_slow" to listOf(Triple("Mancuerna", 2, true)),
            "dbsplit_pause" to listOf(Triple("Mancuerna", 2, true)),
            "dbsplit" to listOf(Triple("Mancuerna", 2, true)),
            "bulgarian" to listOf(Triple("Banco", 5, false), Triple("Contrapeso", 5, true)),
        )
        for ((id, props) in cases) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val scene = org.json.JSONObject(descriptor.getString("json"))
            val nodes = scene.getJSONArray("nodes")
            val meshes = scene.getJSONArray("meshes")
            val animations = scene.getJSONArray("animations")
            val clip = (0 until animations.length()).map(animations::getJSONObject)
                .single { it.getString("name") == entry.clip }
            val channels = clip.getJSONArray("channels")
            val targets = (0 until channels.length()).map {
                channels.getJSONObject(it).getJSONObject("target")
            }
            val root = (0 until nodes.length()).single { nodes.getJSONObject(it).optString("name") == "root" }
            assertTrue("Root translation for $id", targets.any {
                it.optInt("node", -1) == root && it.optString("path") == "translation"
            })
            for ((prefix, count, skinned) in props) {
                val gear = (0 until nodes.length()).filter {
                    val node = nodes.getJSONObject(it)
                    node.has("mesh") && node.optString("name").startsWith(prefix)
                }.toMutableSet()
                assertEquals("$id $prefix mesh count", count, gear.size)
                for (i in gear) {
                    val node = nodes.getJSONObject(i)
                    assertEquals("$id $prefix rig attachment", skinned, node.has("skin"))
                    val primitives = meshes.getJSONObject(node.getInt("mesh")).getJSONArray("primitives")
                    for (j in 0 until primitives.length()) {
                        val attrib = primitives.getJSONObject(j).getJSONObject("attributes")
                        assertEquals("$id $prefix joints", skinned, attrib.has("JOINTS_0"))
                        assertEquals("$id $prefix weights", skinned, attrib.has("WEIGHTS_0"))
                    }
                }
                if (!skinned) {
                    while (true) {
                        val parents = (0 until nodes.length()).filter {
                            val children = nodes.getJSONObject(it).optJSONArray("children")
                            children != null && (0 until children.length()).any { j -> children.getInt(j) in gear }
                        }
                        if (!gear.addAll(parents)) break
                    }
                }
                assertTrue("$id $prefix has no independent motion", targets.none { it.optInt("node", -1) in gear })
            }
        }
    }

    @Test
    fun exactHomeRdlstagger30Ecc30InitialSideOffline() {
        assertDemoRenders("home-rdlstagger30-ecc30", expectedAngle = 1, expectedMorphPeak = 0.2802346569)
    }

    @Test
    fun exactHomeRdlstagger30Ecc30MirroredSideOffline() {
        assertDemoRenders("home-rdlstagger30-ecc30", expectedAngle = 1, expectedMorphPeak = 0.2802346569, mirrorProbe = true)
    }

    @Test
    fun exactHomeRdlstagger30Hold30InitialSideOffline() {
        assertDemoRenders("home-rdlstagger30-hold30", expectedAngle = 1, expectedMorphPeak = 0.3478066247)
    }

    @Test
    fun exactHomeRdlstagger30Hold30MirroredSideOffline() {
        assertDemoRenders("home-rdlstagger30-hold30", expectedAngle = 1, expectedMorphPeak = 0.3478066247, mirrorProbe = true)
    }

    @Test
    fun exactHomeRdlstagger30InitialSideOffline() {
        assertDemoRenders("home-rdlstagger30", expectedAngle = 1, expectedMorphPeak = 0.3652941174)
    }

    @Test
    fun exactHomeRdlstagger30MirroredSideOffline() {
        assertDemoRenders("home-rdlstagger30", expectedAngle = 1, expectedMorphPeak = 0.3652941174, mirrorProbe = true)
    }

    @Test
    fun exactHomeRdlsuit30Ecc30InitialSideOffline() {
        assertDemoRenders("home-rdlsuit30-ecc30", expectedAngle = 1, expectedMorphPeak = 0.2802346569)
    }

    @Test
    fun exactHomeRdlsuit30Ecc30MirroredSideOffline() {
        assertDemoRenders("home-rdlsuit30-ecc30", expectedAngle = 1, expectedMorphPeak = 0.2802346569, mirrorProbe = true)
    }

    @Test
    fun exactHomeRdlsuit30Hold30InitialSideOffline() {
        assertDemoRenders("home-rdlsuit30-hold30", expectedAngle = 1, expectedMorphPeak = 0.3478066247)
    }

    @Test
    fun exactHomeRdlsuit30Hold30MirroredSideOffline() {
        assertDemoRenders("home-rdlsuit30-hold30", expectedAngle = 1, expectedMorphPeak = 0.3478066247, mirrorProbe = true)
    }

    @Test
    fun exactHomeRdlsuit30InitialSideOffline() {
        assertDemoRenders("home-rdlsuit30", expectedAngle = 1, expectedMorphPeak = 0.3652941174)
    }

    @Test
    fun exactHomeRdlsuit30MirroredSideOffline() {
        assertDemoRenders("home-rdlsuit30", expectedAngle = 1, expectedMorphPeak = 0.3652941174, mirrorProbe = true)
    }

    @Test
    fun exactSuitdeadInitialSideOffline() {
        assertDemoRenders("suitdead", expectedAngle = 1, expectedMorphPeak = 0.3652941174)
    }

    @Test
    fun exactSuitdeadReturnOffline() {
        assertDemoRenders("suitdead", expectedAngle = 1, expectedMorphPeak = 0.5594117644)
    }

    @Test
    fun exactSuitdeadPauseInitialSideOffline() {
        assertDemoRenders("suitdead_pause", expectedAngle = 1, expectedMorphPeak = 0.2909999999)
    }

    @Test
    fun exactSuitdeadPauseReturnOffline() {
        assertDemoRenders("suitdead_pause", expectedAngle = 1, expectedMorphPeak = 0.6149999997)
    }

    @Test
    fun exactSuitdeadSlowInitialSideOffline() {
        assertDemoRenders("suitdead_slow", expectedAngle = 1, expectedMorphPeak = 0.2802346569)
    }

    @Test
    fun exactSuitdeadSlowReturnOffline() {
        assertDemoRenders("suitdead_slow", expectedAngle = 1, expectedMorphPeak = 0.5144404330)
    }

    @Test
    fun exactDumbbellHingesKeepRootTranslationAndRigOnlyLoads() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val cases = mapOf(
            "home-rdlstagger30-ecc30" to listOf(Triple("Mancuerna", 2, true)),
            "home-rdlstagger30-hold30" to listOf(Triple("Mancuerna", 2, true)),
            "home-rdlstagger30" to listOf(Triple("Mancuerna", 2, true)),
            "home-rdlsuit30-ecc30" to listOf(Triple("Mancuerna", 1, true)),
            "home-rdlsuit30-hold30" to listOf(Triple("Mancuerna", 1, true)),
            "home-rdlsuit30" to listOf(Triple("Mancuerna", 1, true)),
            "suitdead" to listOf(Triple("Mancuerna", 2, true)),
            "suitdead_pause" to listOf(Triple("Mancuerna", 2, true)),
            "suitdead_slow" to listOf(Triple("Mancuerna", 2, true)),
        )
        for ((id, props) in cases) {
            val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
            val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
                .use { org.json.JSONObject(it.readText()) }
            val scene = org.json.JSONObject(descriptor.getString("json"))
            val nodes = scene.getJSONArray("nodes")
            val meshes = scene.getJSONArray("meshes")
            val animations = scene.getJSONArray("animations")
            val clip = (0 until animations.length()).map(animations::getJSONObject)
                .single { it.getString("name") == entry.clip }
            val channels = clip.getJSONArray("channels")
            val targets = (0 until channels.length()).map {
                channels.getJSONObject(it).getJSONObject("target")
            }
            val root = (0 until nodes.length()).single { nodes.getJSONObject(it).optString("name") == "root" }
            assertTrue("Root translation for $id", targets.any {
                it.optInt("node", -1) == root && it.optString("path") == "translation"
            })
            for ((prefix, count, skinned) in props) {
                val gear = (0 until nodes.length()).filter {
                    val node = nodes.getJSONObject(it)
                    node.has("mesh") && node.optString("name").startsWith(prefix)
                }.toMutableSet()
                assertEquals("$id $prefix mesh count", count, gear.size)
                for (i in gear) {
                    val node = nodes.getJSONObject(i)
                    assertEquals("$id $prefix rig attachment", skinned, node.has("skin"))
                    val primitives = meshes.getJSONObject(node.getInt("mesh")).getJSONArray("primitives")
                    for (j in 0 until primitives.length()) {
                        val attrib = primitives.getJSONObject(j).getJSONObject("attributes")
                        assertEquals("$id $prefix joints", skinned, attrib.has("JOINTS_0"))
                        assertEquals("$id $prefix weights", skinned, attrib.has("WEIGHTS_0"))
                    }
                }
                if (!skinned) {
                    while (true) {
                        val parents = (0 until nodes.length()).filter {
                            val children = nodes.getJSONObject(it).optJSONArray("children")
                            children != null && (0 until children.length()).any { j -> children.getInt(j) in gear }
                        }
                        if (!gear.addAll(parents)) break
                    }
                }
                assertTrue("$id $prefix has no independent motion", targets.none { it.optInt("node", -1) in gear })
            }
        }
    }

    @Test
    fun exactGymDeadBb23Tempo23KeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertBarbellDeadlift(
            context, "gym-dead-bb23-tempo23",
            "1b32ea5acb1b340152b90847bfa70261f43d2b996ad086b60bfe34ca747edf32",
            "20c289d4f28e0d0e9177442212a9a49228f25c155a3ce0d2e3ff8241a3670a50",
            "68428d03ce395473a575945bca95eb8d7bc539d919f28ab22ded346571abb271",
            top = 2.0700000000, expectedDuration = 7.3866666700,
            holdStart = null,
            returnStart = 2.2100000000, returnEnd = 5.2100000000,
        )
        assertDemoRenders("gym-dead-bb23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.2802346569,
            narrowStage = true)
    }

    @Test
    fun exactGymDeadBb23Pause23KeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertBarbellDeadlift(
            context, "gym-dead-bb23-pause23",
            "1b32ea5acb1b340152b90847bfa70261f43d2b996ad086b60bfe34ca747edf32",
            "cf9e40d1f2d02843b74693053e5b1abaf48db10722f6c207266087683966d6b8",
            "91ac1e826d3172eb2305b0c528b270ad9b926338c35a55caf47593eca1f72f2a",
            top = 2.5900000000, expectedDuration = 7.4466666700,
            holdStart = 1.9900000000,
            returnStart = 3.9900000000, returnEnd = 5.2700000000,
        )
        assertDemoRenders("gym-dead-bb23-pause23", expectedAngle = 1, expectedMorphPeak = 0.3478066247,
            narrowStage = true)
    }

    @Test
    fun exactGymDeadBb23KeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertBarbellDeadlift(
            context, "gym-dead-bb23",
            "1b32ea5acb1b340152b90847bfa70261f43d2b996ad086b60bfe34ca747edf32",
            "ee664ac2d3649ab8d51a9bd2aee0c5a4d815bd70ed8f6164f93fdb0019bfd20d",
            "c69e058d1336af395a252ad0f55d004a99c0538afa246340a812bb22f5531255",
            top = 2.0700000000, expectedDuration = 5.6666666700,
            holdStart = null,
            returnStart = 2.2100000000, returnEnd = 3.4900000000,
        )
        assertDemoRenders("gym-dead-bb23", expectedAngle = 1, expectedMorphPeak = 0.3652941174,
            narrowStage = true)
    }

    @Test
    fun exactGymSumoBb23Tempo23KeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertBarbellDeadlift(
            context, "gym-sumo-bb23-tempo23",
            "34d0750ef5d6b1bf6adeb703fd8f8442cb87f27fcd2ae32e5d1cb30b227454f9",
            "a0e2d6c859c0827d113baa0bcb1b5834d100e9e8f4f136b6d54dd5b619750a79",
            "6cae27411bed054049d71881c53a3973838c4e8d26729346aac8032bfb876984",
            top = 2.0700000000, expectedDuration = 7.3866666700,
            holdStart = null,
            returnStart = 2.2100000000, returnEnd = 5.2100000000,
        )
        assertDemoRenders("gym-sumo-bb23-tempo23", expectedAngle = 1, expectedMorphPeak = 0.2802346569,
            narrowStage = true)
    }

    @Test
    fun exactGymSumoBb23Pause23KeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertBarbellDeadlift(
            context, "gym-sumo-bb23-pause23",
            "34d0750ef5d6b1bf6adeb703fd8f8442cb87f27fcd2ae32e5d1cb30b227454f9",
            "3084f875edfba6a7653a89bd09fcf7a2da889dfc24331e5ba14850e6c9bb772e",
            "1817a3004541d943dcb8d4e5028fa5f9a4c0b87a650b70799b3e39c58f1ba991",
            top = 2.5900000000, expectedDuration = 7.4466666700,
            holdStart = 1.9900000000,
            returnStart = 3.9900000000, returnEnd = 5.2700000000,
        )
        assertDemoRenders("gym-sumo-bb23-pause23", expectedAngle = 1, expectedMorphPeak = 0.3478066247,
            narrowStage = true)
    }

    @Test
    fun exactGymSumoBb23KeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertBarbellDeadlift(
            context, "gym-sumo-bb23",
            "34d0750ef5d6b1bf6adeb703fd8f8442cb87f27fcd2ae32e5d1cb30b227454f9",
            "a0f34d91286eb7ee6c2740f20df16d481c0b29d3caf68551c1b0e4bba92b2d32",
            "29d9eaf20ec6d1447f5c66b768a7561bd4b39a680b36e598b2139eb99a569037",
            top = 2.0700000000, expectedDuration = 5.6666666700,
            holdStart = null,
            returnStart = 2.2100000000, returnEnd = 3.4900000000,
        )
        assertDemoRenders("gym-sumo-bb23", expectedAngle = 1, expectedMorphPeak = 0.3652941174,
            narrowStage = true)
    }

    @Test
    fun exactElite4120TrapDeadliftKeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertHexOrCentralDeadlift(
            context, "elite4120-trap-deadlift",
            "583a01a39b7b5699ccdbe365398122e4cbfe7a483658f7edebfa1eb6155d0fe7",
            "ebea937f1f25397ca25052365fe978d6df29d02cd263f0f57b2edd3f1c6576a2",
            "73d92232989c7ea07c090cff4aa791efd420e9a1ffe2b01043117515b3f030bd",
            top = 2.0700000000, expectedDuration = 5.6666666700,
            holdStart = null,
            returnStart = 2.2100000000, returnEnd = 3.4900000000,
        )
        assertDemoRenders("elite4120-trap-deadlift", expectedAngle = 1, expectedMorphPeak = 0.3652941174,
            narrowStage = true)
    }

    @Test
    fun exactSumodeadKeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertHexOrCentralDeadlift(
            context, "sumodead",
            "f095c700b947df135186eff6b35973a8ed68a117ff5eca69bc96f6172a336fb8",
            "10ccaef8dc1c5fda86d373320b437160fed921bff9b36171264a6f691f5cbc51",
            "eeb7a99453f10bac756e9912841eb715fefe534eccff6ae176185716b29aaa8c",
            top = 2.0700000000, expectedDuration = 5.6666666700,
            holdStart = null,
            returnStart = 2.2100000000, returnEnd = 3.4900000000,
        )
        assertDemoRenders("sumodead", expectedAngle = 1, expectedMorphPeak = 0.3652941174,
            narrowStage = true)
    }

    @Test
    fun exactSumodead_pauseKeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertHexOrCentralDeadlift(
            context, "sumodead_pause",
            "f095c700b947df135186eff6b35973a8ed68a117ff5eca69bc96f6172a336fb8",
            "a073d2004d6217fd501cb0acf4079d97e5b4a95953f778dcbe98be7c87baf6ec",
            "ffd7e87b5e8c9ec07809ca37063072deb955afb21c2df63a40639bd15089e52e",
            top = 1.9400000000, expectedDuration = 6.6666666700,
            holdStart = 1.3400000000,
            returnStart = 3.2100000000, returnEnd = 4.4900000000,
        )
        assertDemoRenders("sumodead_pause", expectedAngle = 1, expectedMorphPeak = 0.2909999999,
            narrowStage = true)
    }

    @Test
    fun exactSumodead_slowKeepsIndependentBarContactOnNarrowStage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        MonarcaMovingPropAssetAssertions.assertHexOrCentralDeadlift(
            context, "sumodead_slow",
            "f095c700b947df135186eff6b35973a8ed68a117ff5eca69bc96f6172a336fb8",
            "ef674b24bfc199db72ae0db1703dfe205170415679dcb3c43594b2c677e2545d",
            "4dc6b0f6ce8a3cfb6a94c61bd61621fe1e24b3f3f5ffc70ffa409ae7aa36107d",
            top = 2.0700000000, expectedDuration = 7.3866666700,
            holdStart = null,
            returnStart = 2.2100000000, returnEnd = 5.2100000000,
        )
        assertDemoRenders("sumodead_slow", expectedAngle = 1, expectedMorphPeak = 0.2802346569,
            narrowStage = true)
    }

    @Test
    fun exactCoreAddendum066_01() = assertDemoRenders("new46-abwheel", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_02() = assertDemoRenders("home-plankdrag30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_03() = assertDemoRenders("home-plankdrag30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_04() = assertDemoRenders("sideplank-lift19", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_05() = assertDemoRenders("full-sideplank19", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_06() = assertDemoRenders("new46-abwheelstand", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_07() = assertDemoRenders("new46-copenhagen", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_08() = assertDemoRenders("new46-copenhagendyn", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_09() = assertDemoRenders("plank_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_10() = assertDemoRenders("home-plankdrag30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_11() = assertDemoRenders("plank_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum066_12() = assertDemoRenders("plankreach19", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_01() = assertDemoRenders("new46-sidepallof", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_02() = assertDemoRenders("new46-seatedpallof", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_03() = assertDemoRenders("new46-thoracicroller", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_04() = assertDemoRenders("hinge", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_05() = assertDemoRenders("hinge_pause", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_06() = assertDemoRenders("hinge_slow", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_07() = assertDemoRenders("new46-sideadduct", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_08() = assertDemoRenders("singlehinge-free19", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_09() = assertDemoRenders("new46-doublerack", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_10() = assertDemoRenders("new46-suitcasecarry", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_11() = assertDemoRenders("new46-rackcarry", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum067_12() = assertDemoRenders("singlehinge", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum068_01() = assertDemoRenders("singlehinge_pause", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum068_02() = assertDemoRenders("singlehinge_slow", expectedAngle = 1, narrowStage = true)

    // The revised dumbbell curls intentionally open front-on to show both grips.
    @Test
    fun exactCoreAddendum068_03() = assertDemoRenders("home-zottman23", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_04() = assertDemoRenders("home-zottman23-pause23", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_05() = assertDemoRenders("home-zottman23-tempo23", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_06() = assertDemoRenders("reversecurl", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_07() = assertDemoRenders("hammer", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_08() = assertDemoRenders("hammer_pause", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_09() = assertDemoRenders("hammer_slow", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_10() = assertDemoRenders("reversecurl_pause", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_11() = assertDemoRenders("reversecurl_slow", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum068_12() = assertDemoRenders("seatedcurl", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum069_01() = assertDemoRenders("seatedcurl_pause", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum069_02() = assertDemoRenders("seatedcurl_slow", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum069_03() = assertDemoRenders("curlhold", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum069_04() = assertDemoRenders("curlhold_short", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum069_05() = assertDemoRenders("curlhold_easy", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum069_06() = assertDemoRenders("home-wallangel30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum069_07() = assertDemoRenders("home-wallangel30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum069_08() = assertDemoRenders("home-wallangel30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum069_09() = assertDemoRenders("new46-adductorrock", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum069_10() = assertDemoRenders("home-hip909030", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum069_11() = assertDemoRenders("home-hip909030-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum069_12() = assertDemoRenders("home-hip909030-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_01() = assertDemoRenders("latstretch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_02() = assertDemoRenders("childpose", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_03() = assertDemoRenders("linewalk", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_04() = assertDemoRenders("linewalk_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_05() = assertDemoRenders("linewalk_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_06() = assertDemoRenders("skater", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_07() = assertDemoRenders("skater_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_08() = assertDemoRenders("skater_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_09() = assertDemoRenders("stepreach", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_10() = assertDemoRenders("vstep", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_11() = assertDemoRenders("doubletouch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_12() = assertDemoRenders("frontbackstep", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_13() = assertDemoRenders("kneeliftcardio", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_14() = assertDemoRenders("kneeliftcardio_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_15() = assertDemoRenders("kneeliftcardio_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_16() = assertDemoRenders("walk", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_17() = assertDemoRenders("walk_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_18() = assertDemoRenders("walk_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_19() = assertDemoRenders("skaterreach", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_20() = assertDemoRenders("shuffle", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_21() = assertDemoRenders("shuffle-touch19", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_22() = assertDemoRenders("stepcross", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_23() = assertDemoRenders("lowhop", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum070_24() = assertDemoRenders("jumpjack", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_01() = assertDemoRenders("jumpjack_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_02() = assertDemoRenders("jumpjack_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_03() = assertDemoRenders("linehop", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_04() = assertDemoRenders("new46-doublepogo", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_05() = assertDemoRenders("new46-singlepogo", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_06() = assertDemoRenders("skaterhop", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_07() = assertDemoRenders("skater-stick19", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_08() = assertDemoRenders("new46-forwardhop", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_09() = assertDemoRenders("home-hopforward30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_10() = assertDemoRenders("home-hopforward30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_11() = assertDemoRenders("home-hopforward30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_12() = assertDemoRenders("new46-boxjump", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_13() = assertDemoRenders("new46-droplanding", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_14() = assertDemoRenders("new46-turnjump", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_15() = assertDemoRenders("new46-lateralhurdle", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_16() = assertDemoRenders("new46-crosshop", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_17() = assertDemoRenders("new46-hexagon", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_18() = assertDemoRenders("new46-depthjump", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_19() = assertDemoRenders("farmerwalk", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_20() = assertDemoRenders("dbmarch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_21() = assertDemoRenders("new46-ladderinout", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_22() = assertDemoRenders("new46-ickyshuffle", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_23() = assertDemoRenders("new46-laddercarioca", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum071_24() = assertDemoRenders("highknees", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_01() = assertDemoRenders("fastfeet", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_02() = assertDemoRenders("jog", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_03() = assertDemoRenders("jog_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_04() = assertDemoRenders("jog_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_05() = assertDemoRenders("concentration", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_06() = assertDemoRenders("concentration_pause", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_07() = assertDemoRenders("concentration_slow", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_08() = assertDemoRenders("dbbridge", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_09() = assertDemoRenders("dbbridge_pause", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_10() = assertDemoRenders("dbbridge_slow", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_11() = assertDemoRenders("farmerhold", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_12() = assertDemoRenders("farmerhold_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_13() = assertDemoRenders("farmerhold_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_14() = assertDemoRenders("diagonalraise", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_15() = assertDemoRenders("seatedpress", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_16() = assertDemoRenders("seatedpress_pause", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_17() = assertDemoRenders("seatedpress_slow", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_18() = assertDemoRenders("altseatedpress", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_19() = assertDemoRenders("singleoverhead", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_20() = assertDemoRenders("new46-zpress", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_21() = assertDemoRenders("new46-dbpushpress", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_22() = assertDemoRenders("hipthrust", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_23() = assertDemoRenders("single-rdl19", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum072_24() = assertDemoRenders("new46-waitercarry", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_01() = assertDemoRenders("home-clean-db23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_02() = assertDemoRenders("home-clean-db23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_03() = assertDemoRenders("home-clean-db23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_04() = assertDemoRenders("home-thruster-db23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_05() = assertDemoRenders("home-thruster-db23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_06() = assertDemoRenders("home-thruster-db23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_07() = assertDemoRenders("suitcase", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_08() = assertDemoRenders("suitcase_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_09() = assertDemoRenders("suitcase_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_10() = assertDemoRenders("new46-dbsnatch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_11() = assertDemoRenders("new46-foampec", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_12() = assertDemoRenders("new46-pronequad", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_13() = assertDemoRenders("home-thrustsingle30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_14() = assertDemoRenders("home-thrustsingle30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_15() = assertDemoRenders("home-thrustsingle30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_16() = assertDemoRenders("home-lateralstepover30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_17() = assertDemoRenders("home-lateralstepover30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_18() = assertDemoRenders("home-lateralstepover30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_19() = assertDemoRenders("abductcontrolled", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_20() = assertDemoRenders("new46-airplanefree", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_21() = assertDemoRenders("new46-lateralbandwalk", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_22() = assertDemoRenders("new46-monsterwalk", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_23() = assertDemoRenders("home-crab23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum073_24() = assertDemoRenders("home-crab23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_01() = assertDemoRenders("home-crab23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_02() = assertDemoRenders("mountain", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_03() = assertDemoRenders("mountain_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_04() = assertDemoRenders("mountain_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_05() = assertDemoRenders("new46-mountainfast", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_06() = assertDemoRenders("bearcrawl", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_07() = assertDemoRenders("home-push-one23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_08() = assertDemoRenders("home-push-one23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_09() = assertDemoRenders("home-push-one23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_10() = assertDemoRenders("home-push-power23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_11() = assertDemoRenders("home-push-power23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_12() = assertDemoRenders("home-push-power23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_13() = assertDemoRenders("home-hindu23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_14() = assertDemoRenders("home-hindu23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_15() = assertDemoRenders("home-hindu23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_16() = assertDemoRenders("new46-burpee", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_17() = assertDemoRenders("new46-bottompress", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_18() = assertDemoRenders("new46-bottomclean", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_19() = assertDemoRenders("new46-kbswing", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_20() = assertDemoRenders("new46-halo", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_21() = assertDemoRenders("new46-windmill", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_22() = assertDemoRenders("new46-kneellift", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_23() = assertDemoRenders("new46-kneelchop", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_24() = assertDemoRenders("new46-supinebandmarch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_25() = assertDemoRenders("new46-tendonglides", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_26() = assertDemoRenders("new46-sitthrough", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_27() = assertDemoRenders("box", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_28() = assertDemoRenders("box_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_29() = assertDemoRenders("box_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_30() = assertDemoRenders("seatedpunch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_31() = assertDemoRenders("seatedpunch_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_32() = assertDemoRenders("seatedpunch_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_33() = assertDemoRenders("shadowcombo", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_34() = assertDemoRenders("shadowcombo_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_35() = assertDemoRenders("shadowcombo_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_36() = assertDemoRenders("boxupper", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_37() = assertDemoRenders("rope", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_38() = assertDemoRenders("rope_short", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_39() = assertDemoRenders("rope_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_40() = assertDemoRenders("new46-jumpropealt", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_41() = assertDemoRenders("new46-jumpropeside", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_42() = assertDemoRenders("new46-askip", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_43() = assertDemoRenders("new46-backrun", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_44() = assertDemoRenders("new46-sprintbrake", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_45() = assertDemoRenders("new46-shuttle", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_46() = assertDemoRenders("new46-tdrill", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_47() = assertDemoRenders("gym-abductc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum074_48() = assertDemoRenders("gym-abductc30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_01() = assertDemoRenders("gym-abductc30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_02() = assertDemoRenders("gym-adductc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_03() = assertDemoRenders("gym-adductc30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_04() = assertDemoRenders("gym-adductc30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_05() = assertDemoRenders("gym-kickc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_06() = assertDemoRenders("gym-kickc30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_07() = assertDemoRenders("gym-kickc30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_08() = assertDemoRenders("gym-hipflexc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_09() = assertDemoRenders("gym-press-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_10() = assertDemoRenders("gym-press-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_11() = assertDemoRenders("gym-press-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_12() = assertDemoRenders("gym-press-seated-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_13() = assertDemoRenders("gym-press-seated-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_14() = assertDemoRenders("gym-press-seated-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_15() = assertDemoRenders("gym-close-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_16() = assertDemoRenders("gym-close-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_17() = assertDemoRenders("gym-close-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_18() = assertDemoRenders("new46-goodmorning", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_19() = assertDemoRenders("gym-hipflexc30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_20() = assertDemoRenders("gym-hipflexc30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_21() = assertDemoRenders("gym-wood-chop23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_22() = assertDemoRenders("gym-wood-chop23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_23() = assertDemoRenders("gym-wood-chop23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_24() = assertDemoRenders("gym-pullthrough30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_25() = assertDemoRenders("gym-pullthrough30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_26() = assertDemoRenders("gym-pullthrough30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_27() = assertDemoRenders("hs379-isobiceps", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_28() = assertDemoRenders("boxinterval", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_29() = assertDemoRenders("gym-thrust-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_30() = assertDemoRenders("gym-thrust-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_31() = assertDemoRenders("gym-thrust-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_32() = assertDemoRenders("gym-smiththrust30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_33() = assertDemoRenders("gym-smiththrust30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_34() = assertDemoRenders("gym-smiththrust30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_35() = assertDemoRenders("gym-thrustmachine30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_36() = assertDemoRenders("gym-thrustmachine30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_37() = assertDemoRenders("gym-thrustmachine30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_38() = assertDemoRenders("new46-ringturnout", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_39() = assertDemoRenders("gym-abmachine30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_40() = assertDemoRenders("gym-abmachine30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_41() = assertDemoRenders("gym-abmachine30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_42() = assertDemoRenders("gym-backmachine30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_43() = assertDemoRenders("gym-backmachine30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_44() = assertDemoRenders("gym-backmachine30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_45() = assertDemoRenders("gym-rotary30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_46() = assertDemoRenders("gym-rotary30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_47() = assertDemoRenders("gym-rotary30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum075_48() = assertDemoRenders("new46-thumbopposition", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_01() = assertDemoRenders("gym-decline-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_02() = assertDemoRenders("gym-decline-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_03() = assertDemoRenders("gym-decline-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_04() = assertDemoRenders("gym-preacher-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_05() = assertDemoRenders("gym-preacher-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_06() = assertDemoRenders("gym-preacher-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_07() = assertDemoRenders("gym-preacherm30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_08() = assertDemoRenders("gym-preacherm30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_09() = assertDemoRenders("gym-preacherm30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_10() = assertDemoRenders("new46-romanknee", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_11() = assertDemoRenders("gym-hip-machine23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_12() = assertDemoRenders("gym-hip-machine23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_13() = assertDemoRenders("gym-hip-machine23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_14() = assertDemoRenders("gym-adduct30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_15() = assertDemoRenders("gym-adduct30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_16() = assertDemoRenders("gym-adduct30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_17() = assertDemoRenders("gym-kickmachine30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_18() = assertDemoRenders("gym-kickmachine30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_19() = assertDemoRenders("gym-kickmachine30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_20() = assertDemoRenders("new46-sledback", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_21() = assertDemoRenders("gym-bike30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_22() = assertDemoRenders("gym-bike30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_23() = assertDemoRenders("gym-bike30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_24() = assertDemoRenders("gym-recumbent30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_25() = assertDemoRenders("gym-recumbent30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_26() = assertDemoRenders("gym-recumbent30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_27() = assertDemoRenders("gym-airbike30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_28() = assertDemoRenders("gym-airbike30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_29() = assertDemoRenders("gym-airbike30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_30() = assertDemoRenders("gym-treadmill23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_31() = assertDemoRenders("gym-treadmill23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_32() = assertDemoRenders("gym-treadmill23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_33() = assertDemoRenders("gym-elliptical30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_34() = assertDemoRenders("gym-elliptical30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_35() = assertDemoRenders("gym-elliptical30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_36() = assertDemoRenders("gym-stepmill30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_37() = assertDemoRenders("gym-stepmill30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_38() = assertDemoRenders("gym-stepmill30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_39() = assertDemoRenders("gym-skierg30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_40() = assertDemoRenders("gym-skierg30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_41() = assertDemoRenders("gym-skierg30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_42() = assertDemoRenders("gym-landmine-press23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_43() = assertDemoRenders("gym-landmine-press23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_44() = assertDemoRenders("gym-landmine-press23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_45() = assertDemoRenders("gym-pullassist30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_46() = assertDemoRenders("gym-pullassist30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_47() = assertDemoRenders("gym-pullassist30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum076_48() = assertDemoRenders("gym-smithsplit30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_01() = assertDemoRenders("gym-smithsplit30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_02() = assertDemoRenders("gym-smithsplit30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_03() = assertDemoRenders("gym-smith-squat23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_04() = assertDemoRenders("gym-smith-squat23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_05() = assertDemoRenders("gym-smith-squat23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_06() = assertDemoRenders("gym-hack23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_07() = assertDemoRenders("gym-hack23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_08() = assertDemoRenders("gym-hack23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_09() = assertDemoRenders("gym-vsquat30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_10() = assertDemoRenders("gym-vsquat30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_11() = assertDemoRenders("gym-vsquat30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_12() = assertDemoRenders("gym-belt30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_13() = assertDemoRenders("gym-belt30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_14() = assertDemoRenders("gym-belt30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_15() = assertDemoRenders("gym-pendulum30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_16() = assertDemoRenders("gym-pendulum30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_17() = assertDemoRenders("gym-pendulum30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_18() = assertDemoRenders("gym-ham-seated23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_19() = assertDemoRenders("gym-ham-seated23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_20() = assertDemoRenders("gym-ham-seated23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_21() = assertDemoRenders("gym-leg-press23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_22() = assertDemoRenders("gym-leg-press23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_23() = assertDemoRenders("gym-leg-press23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_24() = assertDemoRenders("gym-press4530", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_25() = assertDemoRenders("gym-press4530-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_26() = assertDemoRenders("gym-press4530-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_27() = assertDemoRenders("gym-presssingle30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_28() = assertDemoRenders("gym-presssingle30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_29() = assertDemoRenders("gym-presssingle30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_30() = assertDemoRenders("gym-hamstanding30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_31() = assertDemoRenders("gym-hamstanding30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_32() = assertDemoRenders("gym-hamstanding30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_33() = assertDemoRenders("gym-smith-calf23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_34() = assertDemoRenders("gym-smith-calf23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_35() = assertDemoRenders("gym-smith-calf23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_36() = assertDemoRenders("gym-calfseat30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_37() = assertDemoRenders("gym-calfseat30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_38() = assertDemoRenders("gym-calfseat30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_39() = assertDemoRenders("gym-tibialis30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_40() = assertDemoRenders("gym-tibialis30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_41() = assertDemoRenders("gym-tibialis30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_42() = assertDemoRenders("new46-nordic", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_43() = assertDemoRenders("gym-leg-extension23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_44() = assertDemoRenders("gym-leg-extension23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_45() = assertDemoRenders("gym-leg-extension23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_46() = assertDemoRenders("gym-ham-lying23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_47() = assertDemoRenders("gym-ham-lying23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum077_48() = assertDemoRenders("gym-ham-lying23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_01() = assertDemoRenders("gym-calfdonkey30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_02() = assertDemoRenders("gym-calfdonkey30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_03() = assertDemoRenders("gym-calfdonkey30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_04() = assertDemoRenders("elite4120-ghr", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_05() = assertDemoRenders("new46-sledpush", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_06() = assertDemoRenders("new46-ropealternating", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_07() = assertDemoRenders("new46-ropedouble", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_08() = assertDemoRenders("new46-ropeslam", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_09() = assertDemoRenders("new46-ropecircles", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_10() = assertDemoRenders("new46-mbchest", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_11() = assertDemoRenders("new46-mbslam", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_12() = assertDemoRenders("new46-mbscoop", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_13() = assertDemoRenders("new46-mbcatch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_14() = assertDemoRenders("new46-mbrotation", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_15() = assertDemoRenders("new46-stirpot", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_16() = assertDemoRenders("altcurl", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum078_17() = assertDemoRenders("altseatedcurl", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum078_18() = assertDemoRenders("gym-curl-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_19() = assertDemoRenders("gym-curl-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_20() = assertDemoRenders("gym-curl-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_21() = assertDemoRenders("curl-control18", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum078_22() = assertDemoRenders("curl-pause19", expectedAngle = 0, narrowStage = true)

    @Test
    fun exactCoreAddendum078_23() = assertDemoRenders("new46-trxcurl", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_24() = assertDemoRenders("gym-cable-curl23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_25() = assertDemoRenders("gym-cable-curl23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_26() = assertDemoRenders("gym-cable-curl23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_27() = assertDemoRenders("new46-trxy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_28() = assertDemoRenders("new46-tke", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_29() = assertDemoRenders("home-ham-slide23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_30() = assertDemoRenders("home-ham-slide23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_31() = assertDemoRenders("home-ham-slide23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_32() = assertDemoRenders("gym-rdl-bb23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_33() = assertDemoRenders("gym-rdl-bb23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_34() = assertDemoRenders("gym-rdl-bb23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_35() = assertDemoRenders("rdl-control18", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_36() = assertDemoRenders("gym-smithrdl30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_37() = assertDemoRenders("gym-smithrdl30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_38() = assertDemoRenders("gym-smithrdl30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_39() = assertDemoRenders("new46-ballpike", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_40() = assertDemoRenders("new46-trxpike", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_41() = assertDemoRenders("home-body-saw23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_42() = assertDemoRenders("new46-balltuck", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_43() = assertDemoRenders("new46-trxtuck", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_44() = assertDemoRenders("new46-trxsplit", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_45() = assertDemoRenders("new46-spanishsquat", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_46() = assertDemoRenders("new46-trxsquat", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_47() = assertDemoRenders("squatstep", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum078_48() = assertDemoRenders("squatstep_easy", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_01() = assertDemoRenders("new46-slidereverse", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_02() = assertDemoRenders("new46-pivotlunge", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_03() = assertDemoRenders("home-ham-slide-one23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_04() = assertDemoRenders("home-ham-slide-one23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_05() = assertDemoRenders("home-ham-slide-one23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_06() = assertDemoRenders("home-bridgesqueeze30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_07() = assertDemoRenders("home-bridgesqueeze30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_08() = assertDemoRenders("home-bridgesqueeze30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_09() = assertDemoRenders("home-bridge-walk23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_10() = assertDemoRenders("home-bridge-walk23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_11() = assertDemoRenders("home-bridge-walk23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_12() = assertDemoRenders("new46-ballham", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_13() = assertDemoRenders("new46-reverseclam", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_14() = assertDemoRenders("new46-bandkick", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_15() = assertDemoRenders("new46-forearmlever", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_16() = assertDemoRenders("new46-stickextension", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_17() = assertDemoRenders("calfhold", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_18() = assertDemoRenders("calf-control18", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_19() = assertDemoRenders("squatjump", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_20() = assertDemoRenders("elite4120-ring-pushup", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_21() = assertDemoRenders("new46-halfkneellandmine", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_22() = assertDemoRenders("new46-sledlateral", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_23() = assertDemoRenders("new46-sledrope", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_24() = assertDemoRenders("new46-landminetwist", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_25() = assertDemoRenders("new46-mboverback", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_26() = assertDemoRenders("elite4120-reverse-hyper", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_27() = assertDemoRenders("elite4120-dragonflag-full", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_28() = assertDemoRenders("new46-dragonflag", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum079_29() = assertDemoRenders("new46-ringlat", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_01() = assertDemoRenders("new46-ulnarnerve", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_02() = assertDemoRenders("new46-mediannerve", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_03() = assertDemoRenders("new46-sciaticnerve", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_04() = assertDemoRenders("new46-peronealnerve", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_05() = assertDemoRenders("new46-toeyoga", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_06() = assertDemoRenders("new46-shortfoot", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_07() = assertDemoRenders("new46-toetowel", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_08() = assertDemoRenders("new46-bigtoestretch", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_09() = assertDemoRenders("new46-hangclean", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_10() = assertDemoRenders("new46-pushjerk", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_11() = assertDemoRenders("new46-wallhspu", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_12() = assertDemoRenders("new46-resistedsprint", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_13() = assertDemoRenders("new46-jefferson", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_14() = assertDemoRenders("elite4120-muscle-up", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_15() = assertDemoRenders("new46-halfturkish", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_16() = assertDemoRenders("new46-turkish", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum080_17() = assertDemoRenders("new46-figureeight", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_01() = assertDemoRenders("new46-slidelateral", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_02() = assertDemoRenders("new46-soleus", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_03() = assertDemoRenders("home-body-saw23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_04() = assertDemoRenders("home-body-saw23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_05() = assertDemoRenders("home-knee-tuck23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_06() = assertDemoRenders("home-knee-tuck23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_07() = assertDemoRenders("home-knee-tuck23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_08() = assertDemoRenders("home-vup23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_09() = assertDemoRenders("home-vup23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_10() = assertDemoRenders("home-vup23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_11() = assertDemoRenders("home-side-thread23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_12() = assertDemoRenders("home-side-thread23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_13() = assertDemoRenders("home-side-thread23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_14() = assertDemoRenders("home-side-knee23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_15() = assertDemoRenders("home-side-knee23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_16() = assertDemoRenders("home-side-knee23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_17() = assertDemoRenders("home-sideabduct30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_18() = assertDemoRenders("home-sideabduct30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_19() = assertDemoRenders("home-sideabduct30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_20() = assertDemoRenders("home-sidehip30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_21() = assertDemoRenders("home-sidehip30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_22() = assertDemoRenders("home-sidehip30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_23() = assertDemoRenders("home-plankjack30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_24() = assertDemoRenders("home-plankjack30-hold30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_25() = assertDemoRenders("home-plankjack30-ecc30", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_26() = assertDemoRenders("new46-sliderfly", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_27() = assertDemoRenders("home-reverse-plank-lift23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_28() = assertDemoRenders("home-reverse-plank-lift23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_29() = assertDemoRenders("home-reverse-plank-lift23-tempo23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_30() = assertDemoRenders("home-reverse-knee23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_31() = assertDemoRenders("home-reverse-knee23-pause23", expectedAngle = 1, narrowStage = true)

    @Test
    fun exactCoreAddendum081_32() = assertDemoRenders("home-reverse-knee23-tempo23", expectedAngle = 1, narrowStage = true)

    private fun assertDemoRenders(
        requestedId: String?, expectedAngle: Int? = null, expectedMorphPeak: Double? = null, mirrorProbe: Boolean = false,
        scaleTargets: List<String> = emptyList(), narrowStage: Boolean = false,
        requireCatalogFinish: Boolean = false, requireGripFinish: Boolean = false,
        requireCurlClearance: Boolean = false, requireLegClearance: Boolean = false, requireGym: Boolean = false,
        requirePullGrip: Boolean = false, requireFullFrame: Boolean = false,
        requireLoopWindow: Boolean = false, requireWideFrame: Boolean = false,
        requireFrontOblique: Boolean = false, requirePortraitFit: Boolean = false,
        requireHipBarContact: Boolean = false,
        requireFigureEightGrip: Boolean = false,
        expectedCatalogAvatar: String? = null,
    ) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val packaged = context.assets.open("monarca3d/index.json").bufferedReader()
            .use { MonarcaDemoAssets.parse(it.readText()) }
        val store = NativeStore(context)
        val candidates = if (requestedId == null) store.catalog.exercises
            else listOfNotNull(store.catalog.byId[requestedId])
        val exercise = checkNotNull(candidates.firstOrNull {
            (requestedId == null || it.id == requestedId) &&
                it.id in packaged &&
                // The original test still requires a GLB-only fixture. The camera regression
                // must test its exact ID even while the legacy safety fallback is retained.
                (expectedAngle != null || requireCatalogFinish || (MonarcaDemoPosters.find(context, it.id) == null &&
                    ExerciseMotions.loadClips(context, it, store.catalog) == null))
        }) { "No matching covered exercise in the catalog or history: $requestedId" }
        val entry = packaged.getValue(exercise.id)
        val angle = expectedAngle ?: entry.initialAngle
        assertEquals("Catalog entry must use the expected initial camera", angle, entry.initialAngle)
        // A retired fixture intentionally uses a native storyboard with reduced motion.
        // Test its camera in normal motion, and its storyboard separately.
        val reducedForProbe = (!requireCatalogFinish && expectedAngle == null) || MonarcaDemoPosters.find(context, exercise.id) == null
        val morphProbe = expectedMorphPeak?.let {
            InstrumentationRegistry.getInstrumentation().context.assets.open("native-morph-probe.js")
                .bufferedReader().use { reader -> reader.readText().trim() }
        }
        val main = Handler(Looper.getMainLooper())
        val done = CountDownLatch(1)
        val status = AtomicReference("exercise detail was not composed")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val ui = NativeUi(store)
                activity.setContent {
                    // Render a genuine first frame, while avoiding constant animation
                    // and accessibility churn on software-rendered emulators.
                    HunterTheme(store) {
                        CompositionLocalProvider(LocalMonarchMotion provides
                            MonarchMotionSettings(reducedForProbe, reducedForProbe, false, {})) {
                            val width = if (narrowStage) Modifier.widthIn(max = 344.dp) else Modifier
                            Column(width.fillMaxSize().verticalScroll(rememberScrollState())) {
                                ExerciseDetail(ui, exercise.id)
                            }
                        }
                    }
                }
                val start = SystemClock.elapsedRealtime()
                val poll = object : Runnable {
                    override fun run() {
                        if (done.count == 0L) return
                        val web = activity.window.decorView.findViewWithTag<WebView>(MonarcaDemoAssets.VIEW_TAG)
                        status.set("exercise=${exercise.id}, model=${entry.file}, title=${web?.title}, size=${web?.width}x${web?.height}")
                        if (web?.title == MonarcaDemoAssets.READY_TITLE) {
                            web.evaluateJavascript(
                                """
                                (() => {
                                  const canvas = document.querySelector('canvas');
                                  const query = new URLSearchParams(location.search);
                                  return document.title === 'monarca-ready' &&
                                    query.get('file') === ${org.json.JSONObject.quote(entry.file)} &&
                                    query.get('clip') === ${org.json.JSONObject.quote(entry.clip)} &&
                                    query.get('angle') === '${angle}' &&
                                    (!${requireCatalogFinish} || document.documentElement.dataset.bodyFinish === "on") &&
                                    (!${requireGripFinish} || document.documentElement.dataset.gripFinish === "on") &&
                                    (${expectedCatalogAvatar == null} || document.documentElement.dataset.catalogAvatar === ${org.json.JSONObject.quote(expectedCatalogAvatar.orEmpty())}) &&
                                    (!${requireCurlClearance} || document.documentElement.dataset.curlClearance === "on") &&
                                    (!${requireLegClearance} || document.documentElement.dataset.legClearance === "on") &&
                                    (!${requirePullGrip} || document.documentElement.dataset.pullGripContinuity === "on") &&
                                    (!${requireFullFrame} || document.documentElement.dataset.fullFrame === "on") &&
                                    (!${requireLoopWindow} || document.documentElement.dataset.loopWindow === "on") &&
                                    (!${requireWideFrame} || document.documentElement.dataset.gymWideFraming === "true") &&
                                    (!${requireFrontOblique} || document.documentElement.dataset.frontOblique === "on") &&
                                    (!${requirePortraitFit} || document.documentElement.dataset.portraitFit === "on") &&
                                    (!${requireFigureEightGrip} || document.documentElement.dataset.figureEightGrip === "on") &&
                                    (!${requireHipBarContact} || document.documentElement.dataset.hipBarContact === "on") &&
                                    (!${requireGym} || (document.documentElement.dataset.gymBackdrop === "on" &&
                                      Number(document.documentElement.dataset.gymClearance) > 1 &&
                                      Number(document.documentElement.dataset.gymDrawMeshes) < 25)) &&
                                    canvas != null && canvas.width > 0 && canvas.height > 0 &&
                                    (!${narrowStage} || (canvas.width >= 302 && canvas.width <= 344));
                                })()
                                """.trimIndent()
                            ) { value ->
                                if (value == "true" && morphProbe != null && expectedMorphPeak != null) {
                                    val scaleJson = org.json.JSONArray(scaleTargets).toString()
                                    web.evaluateJavascript("$morphProbe($expectedMorphPeak, $mirrorProbe, $scaleJson)", null)
                                    val probeStart = SystemClock.elapsedRealtime()
                                    fun awaitMorphPixels() {
                                        if (done.count == 0L) return
                                        web.evaluateJavascript("window.__monarcaMorphProbe") { pixels ->
                                            if ((pixels == "null" || pixels.isNullOrBlank()) &&
                                                SystemClock.elapsedRealtime() - probeStart < (if (scaleTargets.isEmpty()) 2_500 else 8_000)) {
                                                main.postDelayed({ awaitMorphPixels() }, 100)
                                            } else {
                                                val passed = runCatching { org.json.JSONObject(pixels).optBoolean("passed") }
                                                    .getOrDefault(false)
                                                status.set(if (passed) "rendered" else "morph pixel probe: $pixels")
                                                Log.i("MonarcaDemoOnDeviceTest", "${if (mirrorProbe) "Mirror" else "Morph"} ${exercise.id}, model=${entry.file}, angle=$angle: $pixels")
                                                done.countDown()
                                            }
                                        }
                                    }
                                    main.postDelayed({ awaitMorphPixels() }, 120)
                                    return@evaluateJavascript
                                }
                                if (value == "true") {
                                    Log.i("MonarcaDemoOnDeviceTest", "Rendered ${exercise.id}, model=${entry.file}, angle=$angle")
                                }
                                status.set(if (value == "true") "rendered" else "viewer probe returned $value (expected angle $angle)")
                                done.countDown()
                            }
                        } else if (SystemClock.elapsedRealtime() - start < 25_000) {
                            main.postDelayed(this, 150)
                        } else done.countDown()
                    }
                }
                main.post(poll)
            }
            val finished = done.await(if (expectedMorphPeak == null) 28L else if (scaleTargets.isEmpty()) 31L else 37L, TimeUnit.SECONDS)
            assertTrue("Bundled exercise demo did not render (${status.get()})",
                finished && status.get() == "rendered")
        }
    }
}
