package com.huntersystem.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class MonarcaDemoCameraTest {
    @Test fun curlGripVariantsOpenWithBothHandsInViewWithoutChangingApparatus() {
        val front = listOf("curl", "curl_pause", "curl_slow", "altcurl", "altseatedcurl",
            "curl-control18", "curl-pause19", "reversecurl", "reversecurl_pause", "reversecurl_slow",
            "hammer", "hammer_pause", "hammer_slow", "home-zottman23", "home-zottman23-pause23",
            "home-zottman23-tempo23", "pau-lateralcurl", "pau-curlcombo",
            "seatedcurl", "seatedcurl_pause", "seatedcurl_slow", "curlhold", "curlhold_short", "curlhold_easy")
        val side = listOf("gym-curl-bb23", "gym-curl-bb23-pause23", "gym-curl-bb23-tempo23",
            "gym-cable-curl23", "gym-cable-curl23-pause23", "gym-cable-curl23-tempo23", "new46-trxcurl")
        val rows = (front + side).joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        front.forEach { assertEquals(it, 0, entries.getValue(it).initialAngle) }
        side.forEach { assertEquals(it, 1, entries.getValue(it).initialAngle) }
    }

    @Test fun onlyExactExerciseIdsGetWallProfileAngle() {
        val rows = listOf("wall", "wall_pause", "wall_slow", "wall-extra", "wallslide", "other")
            .joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, entry) in entries) {
            val expected = if (id == "wall" || id == "wall_pause" || id == "wall_slow") "1" else "0"
            assertEquals(id, expected, MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
        assertEquals(6, entries.size)
    }

    @Test fun blockersGetViewPresetsOnlyForExactVariants() {
        val side = listOf("gym-straight-pull23-pause23", "gym-straight-pull23-tempo23",
            "gym-cable-high-row23-pause23", "gym-cable-high-row23-tempo23",
            "gym-rope-tricep23-pause23", "gym-rope-tricep23-tempo23",
            "gym-supportrow30", "gym-supportrow30-hold30", "gym-supportrow30-ecc30",
            "home-pikepause30-hold30", "home-pikepause30-ecc30",
            "rdl_pause", "rdl_slow", "home-pike-bench23-pause23", "home-pike-bench23-tempo23",
            "lyingtricep_pause", "lyingtricep_slow",
            "home-hollow-rock23", "home-hollow-rock23-pause23", "home-hollow-rock23-tempo23",
            "home-hollow-tuck23", "home-hollow-tuck23-pause23", "home-hollow-tuck23-tempo23",
            "home-legraise23", "home-legraise23-pause23", "home-legraise23-tempo23",
            "reversecrunch", "reversecrunch_pause", "reversecrunch_slow",
            "benchpress_pause", "benchpress_slow", "press_pause", "press_slow",
            "kneepush_pause", "kneepush_slow",
            "gym-crunchc30", "gym-crunchc30-hold30", "gym-crunchc30-ecc30",
            "neutral_pause", "neutral_slow", "pullover_pause", "pullover_slow",
            "incline_pause", "incline_slow", "heel", "heel_pause", "heel_slow",
            "standingextend", "standingextend_pause", "standingextend_slow",
            "standingcore", "standingcore_pause", "standingcore_slow")
        val above = listOf("home-floor-fly23-pause23", "home-floor-fly23-tempo23")
        val rear = listOf("gym-lat-wide23-pause23", "gym-lat-wide23-tempo23",
            "gym-reversedeck30-hold30", "gym-reversedeck30-ecc30",
            "gym-highrow30-hold30", "gym-highrow30-ecc30",
            "squeezepress_pause", "squeezepress_slow")
        val unchanged = listOf("gym-lat-wide23", "gym-rope-tricep23", "gym-cable-high-row23", "gym-reversedeck30",
            "gym-row-under-bb23-pause23", "gym-row-under-bb23-tempo23",
            "gym-row-bb23-pause23", "gym-row-bb23-tempo23",
            "home-pikepause30", "home-floor-fly23", "gym-highrow30",
            "rdl", "home-pike-bench23", "curl_pause", "curl_slow",
            "overheadpress_pause", "overheadpress_slow", "lyingtricep", "squeezepress",
            "seatedlateral_pause", "seatedlateral_slow", "bentrow_pause", "bentrow_slow", "home-hollow-rock23-extra", "benchpress", "press", "kneepush",
            "closepush_pause", "closepush_slow", "home-pushwide30-hold30", "home-pushwide30-ecc30", "lateral_pause", "lateral_slow",
            "neutral", "pullover", "incline", "home-reversebird30-ecc30", "seatedcalf", "seatedheel", "standingextend_extra", "standingcore_extra", "unrelated")
        val rows = (side + above + rear + unchanged).joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((ids, angle) in listOf(side to 1, above to 2, rear to 3, unchanged to 0)) {
            for (id in ids) assertEquals(id, angle, entries.getValue(id).initialAngle)
        }
    }

    @Test fun exactBalanceAndTricepsViewPresetsLeaveOtherIdsUnchanged() {
        val expected = mapOf(
            "tandem" to 1,
            "tandem_short" to 1,
            "tandem_easy" to 1,
            "wallcalf" to 1,
            "wallcalf_pause" to 1,
            "wallcalf_slow" to 1,
            "standingcurl" to 1,
            "standingcurl_pause" to 1,
            "standingcurl_slow" to 1,
            "tricep_pause" to 1,
            "tricep_slow" to 1,
            "ankle" to 0,
            "ankle_short" to 0,
            "ankle_easy" to 0,
            "tricep" to 0,
            "seatedfly" to 0,
            "seatedfly_pause" to 0,
            "seatedfly_slow" to 0,
            "tandem_extra" to 0,
            "wallcalf_extra" to 0,
            "standingcurl_extra" to 0,
            "tricep_extra" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun exactCalfAnkleAndWristPresetsPreserveOtherExerciseViews() {
        val expected = mapOf(
            "singlecalf" to 1,
            "singlecalf_pause" to 1,
            "singlecalf_slow" to 1,
            "singlecalf-pause19" to 1,
            "ankledrive" to 1,
            "new46-bentcalfstretch" to 1,
            "wristmob" to 1,
            "wristmob_pause" to 1,
            "wristmob_slow" to 1,
            "neck" to 0,
            "neck_short" to 0,
            "neck_easy" to 0,
            "neck_extra" to 0,
            "singlecalf_extra" to 0,
            "ankledrive_extra" to 0,
            "wristmob_extra" to 0,
            "new46-bentcalfstretch_extra" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun seatedToeLiftAndKneeExtensionPresetsPreserveOtherViews() {
        val expected = mapOf(
            "toelift_pause" to 1,
            "toelift_slow" to 1,
            "legextend" to 1,
            "legextend_pause" to 1,
            "legextend_slow" to 1,
            "toelift" to 0,
            "toelift_extra" to 0,
            "legextend_extra" to 0,
            "wrist" to 0,
            "wrist_short" to 0,
            "wrist_easy" to 0,
            "seatedturn" to 0,
            "seatedturn_pause" to 0,
            "seatedturn_slow" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun exactCalfShinChinAndReachViewsAreNotAppliedToOtherIds() {
        val expected = mapOf(
            "seatedreach" to 1,
            "seatedreach_pause" to 1,
            "seatedreach_slow" to 1,
            "new46-chinretract" to 1,
            "calfstretch" to 1,
            "calfstretch_short" to 1,
            "calfstretch_easy" to 1,
            "new46-walltibia" to 1,
            "seatedstep" to 0,
            "seatedstep_short" to 0,
            "seatedstep_easy" to 0,
            "seatedhip" to 0,
            "seatedhip_pause" to 0,
            "seatedhip_slow" to 0,
            "new46-seatedhipir" to 0,
            "hs379-palms" to 0,
            "seatedreach_extra" to 0,
            "calfstretch_extra" to 0,
            "new46-walltibia_extra" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun exactHingeWristElbowAndSupineViewsStayScoped() {
        val expected = mapOf(
            "new46-seatedhinge" to 1,
            "new46-wristrock" to 1,
            "elbowmob" to 1,
            "elbowmob_pause" to 1,
            "elbowmob_slow" to 1,
            "supinearms" to 1,
            "supinearms_pause" to 1,
            "supinearms_slow" to 1,
            "new46-ballsqueeze" to 0,
            "elbowmob_extra" to 0,
            "supinearms_extra" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun exactWallSitKneelingPlankAndCatViewsStayScoped() {
        val expected = mapOf(
            "wallsit" to 1,
            "wallsit_short" to 1,
            "wallsit_easy" to 1,
            "kneelingplank" to 1,
            "kneelingplank_short" to 1,
            "kneelingplank_easy" to 1,
            "cat" to 1,
            "cat_pause" to 1,
            "cat_slow" to 1,
            "march" to 0,
            "march_short" to 0,
            "march_easy" to 0,
            "slowmarch" to 0,
            "wallsit_extra" to 0,
            "kneelingplank_extra" to 0,
            "cat_extra" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun exactWallPlankStretchAndBreathingViewsStayScoped() {
        val expected = mapOf(
            "wallplank" to 1,
            "wallplank_short" to 1,
            "wallplank_easy" to 1,
            "hamstretch" to 1,
            "hamstretch_short" to 1,
            "hamstretch_easy" to 1,
            "hipflex" to 1,
            "hipflex_short" to 1,
            "hipflex_easy" to 1,
            "breathing" to 1,
            "breathing_short" to 1,
            "breathing_easy" to 1,
            "wallplank_extra" to 0,
            "hamstretch_extra" to 0,
            "hipflex_extra" to 0,
            "breathing_extra" to 0,
            "hipcircle" to 0,
            "hipcircle_short" to 0,
            "hipcircle_easy" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun exactCurlUpSideViewDoesNotAffectOtherExercises() {
        val expected = mapOf(
            "curlup" to 1, "curlup_pause" to 1, "curlup_slow" to 1,
            "curlup_extra" to 0, "chestopen" to 0, "sideplank" to 0, "fingers" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun pelvicAndThoracicViewsOnlyChangeExactIndexedExercises() {
        val expected = mapOf(
            "new46-pelvictilt" to 1, "new46-pelvicclock" to 1,
            "thoracic" to 1, "thoracic_pause" to 1, "thoracic_slow" to 1,
            "new46-quadthoracic" to 0, "sidebendstand" to 0,
            "thoracic_extra" to 0, "new46-pelvicclock_extra" to 0, "fingers" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun exactWristDetailAndSupportedProfileViewsStayScoped() {
        val expected = mapOf(
            "new46-chairthoracic" to 1, "new46-reversenordic" to 1,
            "new46-wristcurl" to 2, "new46-wristexte" to 2,
            "new46-wristcurl_extra" to 0, "new46-chairthoracic_extra" to 0,
            "wrist" to 0, "fingers" to 0, "new46-pelvicclock" to 1,
            "new46-doorpec" to 3
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun heelProfilesAndWristLeverDetailOnlyRouteExactIds() {
        val expected = mapOf(
            "heeldig" to 1, "heelcontrolled" to 1, "new46-wristdeviation" to 2,
            "heeldig_extra" to 0, "heelcontrolled_extra" to 0,
            "new46-wristdeviation_extra" to 0, "new46-wristcurl" to 2,
            "new46-bandplantar" to 2, "new46-ankleinvert" to 2, "new46-doorpec" to 3,
            "new46-ankleevert" to 2, "new46-doorpec_extra" to 0
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) assertEquals(id, angle, entries.getValue(id).initialAngle)
    }

    @Test fun lungePresetsOnlyApplyToTheExactReviewedVariants() {
        val expected = mapOf(
            "lateralunge" to 0,
            "lateralunge_pause" to 0,
            "lateralunge_slow" to 0,
            "home-lunge-front23" to 1,
            "home-lunge-front23-pause23" to 1,
            "home-lunge-front23-tempo23" to 1,
            "home-lungefront30" to 1,
            "home-lungefront30-hold30" to 1,
            "home-lungefront30-ecc30" to 1,
            "home-lungeoffset30" to 1,
            "home-lungeoffset30-hold30" to 1,
            "home-lungeoffset30-ecc30" to 1,
            "home-lungefront30_extra" to 0,
            "new46-slidelateral" to 1,
            "new46-slidelateral-extra" to 0,
            "new46-slidereverse" to 1,
            "new46-slidereverse-extra" to 0,
            "home-lunge-front23-extra" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun loadedAndAlternatingLungePresetsOnlyAffectExactReviewedVariants() {
        val expected = mapOf(
            "dblunge" to 1,
            "dblunge_pause" to 1,
            "dblunge_slow" to 1,
            "home-curtsy23" to 0,
            "home-curtsy23-pause23" to 0,
            "home-curtsy23-tempo23" to 0,
            "dbsidelunge" to 0,
            "home-rack-lunge23" to 1,
            "home-rack-lunge23-pause23" to 1,
            "home-rack-lunge23-tempo23" to 1,
            "lungeknee" to 1,
            "home-squat-lunge23" to 1,
            "home-squat-lunge23-pause23" to 1,
            "home-squat-lunge23-tempo23" to 1,
            "dblunge_extra" to 0,
            "lungeknee_extra" to 0,
            "home-rack-lunge23-extra" to 0,
            "new46-slidereverse" to 1,
            "new46-slidereverse-extra" to 0,
            "new46-doorpec" to 3,
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun bridgeAndFrogPresetsOnlyAffectExactReviewedVariants() {
        val expected = mapOf(
            "singlebridge" to 1,
            "singlebridge_pause" to 1,
            "singlebridge_slow" to 1,
            "singlebridge-pause19" to 1,
            "home-bridge-long23" to 1,
            "home-bridge-long23-pause23" to 1,
            "home-bridge-long23-tempo23" to 1,
            "bridge-control18" to 1,
            "bridgehold" to 1,
            "home-bridgemarch30" to 1,
            "home-bridgemarch30-hold30" to 1,
            "home-bridgemarch30-ecc30" to 1,
            "new46-frogrock" to 1,
            "singlebridge_extra" to 0,
            "home-bridge-long23-extra" to 0,
            "bridge" to 0,
            "bridge_pause" to 0,
            "home-bridge-walk23" to 1,
            "home-bridge-walk23-extra" to 0,
            "home-bridgesqueeze30" to 1,
            "home-bridgesqueeze30-extra" to 0,
            "new46-frogrock_extra" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun hipAndFixedSupportPresetsOnlyAffectExactReviewedVariants() {
        val expected = mapOf(
            "home-frog23" to 2,
            "home-frog23-pause23" to 2,
            "home-frog23-tempo23" to 2,
            "home-cossack23" to 0,
            "home-cossack23-pause23" to 0,
            "home-cossack23-tempo23" to 0,
            "new46-ballhip" to 1,
            "new46-pronehipir" to 2,
            "new46-pronehipcontrol" to 2,
            "new46-hipcarquad" to 2,
            "new46-hipcapsule" to 1,
            "new46-hip9090lift" to 3,
            "home-frog23_extra" to 0,
            "new46-ballhip_extra" to 0,
            "new46-hip9090lift_extra" to 0,
            "new46-frogrock" to 1,
            "new46-splitjump" to 1,
            "home-ham-slide23" to 1,
            "home-ham-slide23_extra" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """"$id":{"file":"same.json","clip":"movement"}""" }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun hipMobilityAndSplitJumpCameraProfilesStayExactAndScoped() {
        val expected = mapOf(
            "new46-firehydrant" to 2,
            "new46-butterfly" to 0,
            "new46-couchstretch" to 1,
            "new46-lungerotation" to 0,
            "new46-cubanrotation" to 0,
            "new46-splitjump" to 1,
            "home-airplane23" to 1,
            "home-airplane23-pause23" to 1,
            "home-airplane23-tempo23" to 1,
            "home-airplane23-recovery" to 0,
            "new46-splitjump-unknown" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun shoulderAndStepCamerasStayExactAndScoped() {
        val expected = mapOf(
            "new46-cubanpress" to 0,
            "new46-shouldercar" to 1,
            "new46-stepdown" to 0,
            "new46-hiphike" to 0,
            "home-flutter23" to 1,
            "home-flutter23-pause23" to 1,
            "home-flutter23-tempo23" to 1,
            "home-scissors23" to 1,
            "home-scissors23-pause23" to 1,
            "home-scissors23-tempo23" to 1,
            "new46-stepdown-extra" to 0,
            "new46-shouldercar-random" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun supportAndPlankCamerasStayExactAndScoped() {
        val expected = mapOf(
            "sideleg" to 1,
            "sideleg_pause" to 1,
            "sideleg_slow" to 1,
            "clam" to 2,
            "clam_pause" to 2,
            "clam_slow" to 2,
            "kickback" to 1,
            "kickback_pause" to 1,
            "kickback_slow" to 1,
            "bearhold" to 1,
            "home-plank-toe23" to 2,
            "home-plank-toe23-pause23" to 2,
            "home-plank-toe23-tempo23" to 2,
            "shouldertap" to 2,
            "shouldertap_pause" to 2,
            "shouldertap_slow" to 2,
            "sideleg_extra" to 0,
            "bearhold-random" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun loadedAndTempoCamerasStayExactAndScoped() {
        val expected = mapOf(
            "dbcalf" to 1,
            "dbcalf_pause" to 1,
            "dbcalf_slow" to 1,
            "legextend-control18" to 1,
            "split-control18" to 1,
            "splitpause" to 1,
            "split-15-19" to 1,
            "goblet-15-19" to 0,
            "goblet-control18" to 0,
            "goblethold" to 0,
            "overhead-15-19" to 0,
            "dbcalf_extra" to 0,
            "overhead-15-19-random" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun squatAndEquipmentCamerasStayExactAndScoped() {
        val expected = mapOf(
            "home-squatnarrow30" to 1,
            "home-squatnarrow30-hold30" to 1,
            "home-squatnarrow30-ecc30" to 1,
            "sumo" to 1,
            "sumo_pause" to 1,
            "sumo_slow" to 1,
            "doublefront" to 1,
            "doublefront_pause" to 1,
            "doublefront_slow" to 1,
            "chair" to 1,
            "chair_pause" to 1,
            "chair_slow" to 1,
            "home-squatheels30" to 1,
            "home-squatheels30-hold30" to 1,
            "home-squatheels30-ecc30" to 1,
            "home-squatnarrow30-extra" to 0,
            "chairside-random" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun barbellAndCyclistCamerasStayExactAndScoped() {
        val expected = mapOf(
            "home-cyclistdb30" to 1,
            "home-cyclistdb30-hold30" to 1,
            "home-cyclistdb30-ecc30" to 1,
            "gym-back-bb23" to 1,
            "gym-back-bb23-pause23" to 1,
            "gym-back-bb23-tempo23" to 1,
            "gym-box-bb23" to 1,
            "gym-box-bb23-pause23" to 1,
            "gym-box-bb23-tempo23" to 1,
            "gym-front-bb23" to 1,
            "gym-front-bb23-pause23" to 1,
            "gym-front-bb23-tempo23" to 1,
            "new46-zercher" to 1,
            "new46-deepshift" to 1,
            "gym-front-bb23-extra" to 0,
            "new46-zercher-random" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun garmentSquatVariantsUseTheExistingUnrestrictedCamera() {
        val ids = listOf("squat", "squat-control18", "squathold", "squat-15-19",
            "home-squatpulse30", "home-squatpulse30-hold30", "home-squatpulse30-ecc30")
        val rows = ids.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for (id in ids) {
            val entry = entries.getValue(id)
            assertEquals(id, 0, entry.initialAngle)
            assertEquals(id, "0", MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun authoredSingleLegCamerasStayScopedToExactReviewedClips() {
        val expected = mapOf(
            "single-squat19" to 1,
            "elite4120-pistol" to 1,
            "home-pistol-db23" to 1,
            "home-pistol-db23-pause23" to 1,
            "home-pistol-db23-tempo23" to 1,
            "home-pistol-box23" to 1,
            "home-pistol-box23-pause23" to 1,
            "home-pistol-box23-tempo23" to 1,
            "home-skater-squat23" to 1,
            "home-skater-squat23-pause23" to 1,
            "home-skater-squat23-tempo23" to 1,
            "home-skater-squat23-unknown" to 0,
            "home-pistol-box23-unknown" to 0,
            "single-squat19-unknown" to 0,
            "elite4120-pistol-unknown" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun independentBarAndDumbbellCamerasAreExactAndScoped() {
        val ids = listOf("dbsumo", "dbsumo_pause", "dbsumo_slow", "new46-overheadsquat", "new46-spanishsquat")
        val other = listOf("dbsumo-extra", "new46-overheadsquat-extra", "new46-spanishsquat-extra")
        val rows = (ids+other).joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, entry) in entries) {
            val angle = if (id in ids) 1 else 0
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun finiteTravelDoesNotOverrideSiblingOrHistoricCameraRoutes() {
        val reviewed = listOf("home-walking-lunge23", "home-walking-lunge23-pause23", "home-walking-lunge23-tempo23", "squatstep", "squatstep_short", "squatstep_easy", "new46-toewalk", "new46-heelwalk")
        val others = listOf("squatstep-other", "home-walking-lunge23-variant", "new46-toewalk-other")
        val input = (reviewed + others).joinToString(",") { id -> """ "$id":{"file":"travel.json","clip":"test"} """ }
        val entries = MonarcaDemoAssets.parse("{$input}")
        for ((id, entry) in entries) assertEquals(id, if (id in reviewed) 1 else 0, entry.initialAngle)
    }

    @Test fun reviewedStepAndSplitPresetsApplyOnlyToExactVariants() {
        val expected = mapOf(
            "home-shrimp23" to 1,
            "home-shrimp23-pause23" to 1,
            "home-shrimp23-tempo23" to 1,
            "new46-sissysquat" to 1,
            "home-step-lateral23" to 1,
            "home-step-lateral23-pause23" to 1,
            "home-step-lateral23-tempo23" to 1,
            "home-step-cross23" to 1,
            "home-step-cross23-pause23" to 1,
            "home-step-cross23-tempo23" to 1,
            "home-splithigh30" to 1,
            "home-splithigh30-ecc30" to 1,
            "home-splithigh30-hold30" to 1,
            "dbsplit_slow" to 1,
            "dbsplit_pause" to 1,
            "dbsplit" to 1,
            "bulgarian" to 1,
            "home-shrimp23-other" to 0,
            "home-step-lateral23-other" to 0,
            "home-step-cross23-other" to 0,
            "home-splithigh30-other" to 0,
            "dbsplit_other" to 0,
            "bulgarian-other" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun reviewedDumbbellHingePresetsApplyOnlyToExactVariants() {
        val expected = mapOf(
            "home-rdlstagger30-ecc30" to 1,
            "home-rdlstagger30-hold30" to 1,
            "home-rdlstagger30" to 1,
            "home-rdlsuit30-ecc30" to 1,
            "home-rdlsuit30-hold30" to 1,
            "home-rdlsuit30" to 1,
            "suitdead" to 1,
            "suitdead_pause" to 1,
            "suitdead_slow" to 1,
"home-rdlstagger30-other" to 0,
            "home-rdlsuit30-other" to 0,
            "suitdead_other" to 0,
        )
        val rows = expected.keys.joinToString(",") { id -> """ "$id":{"file":"same.json","clip":"movement"} """ }
        val entries = MonarcaDemoAssets.parse("{$rows}")
        for ((id, angle) in expected) {
            val entry = entries.getValue(id)
            assertEquals(id, angle, entry.initialAngle)
            assertEquals(id, angle.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun conventionalAndSumoDeadliftCamerasStayExact() {
        val supported = setOf("gym-dead-bb23-tempo23", "gym-dead-bb23-pause23", "gym-dead-bb23", "gym-sumo-bb23-tempo23", "gym-sumo-bb23-pause23", "gym-sumo-bb23")
        val unsupported = setOf("gym-dead-bb23-extra", "gym-sumo-bb23-extra", "new46-deficitdeadlift")
        val rows = (supported + unsupported).joinToString(",") { id ->
            """ "$id":{"file":"same.json","clip":"movement"} """
        }
        for ((id, entry) in MonarcaDemoAssets.parse("{$rows}")) {
            val expected = if (id in supported) 1 else 0
            assertEquals(id, expected, entry.initialAngle)
            assertEquals(id, expected.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun hexAndCenteredDumbbellCamerasStayExact() {
        val supported = setOf("elite4120-trap-deadlift", "sumodead", "sumodead_pause", "sumodead_slow")
        val unsupported = setOf("elite4120-trap-deadlift-extra", "sumodead_other", "new46-deficitdeadlift")
        val rows = (supported + unsupported).joinToString(",") { id ->
            """ "$id":{"file":"same.json","clip":"movement"} """
        }
        for ((id, entry) in MonarcaDemoAssets.parse("{$rows}")) {
            val expected = if (id in supported) 1 else 0
            assertEquals(id, expected, entry.initialAngle)
            assertEquals(id, expected.toString(),
                MonarcaDemoAssets.entryUri(entry, false, false).getQueryParameter("angle"))
        }
    }

    @Test fun controlsDoNotOverrideAnOrbitedCamera() {
        val regular = MonarcaDemoAssets.controls(playing = true, mirror = false, rewind = false)
        assertEquals(true, regular.getBoolean("playing"))
        assertEquals(false, regular.getBoolean("mirror"))
        assertFalse(regular.has("angle"))
        assertFalse(regular.has("progress"))

        val reset = MonarcaDemoAssets.controls(playing = false, mirror = true, rewind = true)
        assertEquals(false, reset.getBoolean("playing"))
        assertEquals(true, reset.getBoolean("mirror"))
        assertEquals(0, reset.getInt("progress"))
        assertFalse(reset.has("angle"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidNativeAngleCannotBePutInAnEntry() {
        MonarcaDemoEntry("a.json", "movement", 4)
    }
}
