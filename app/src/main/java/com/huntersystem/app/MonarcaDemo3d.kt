package com.huntersystem.app

import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.ConsoleMessage
import android.webkit.WebResourceError
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.util.WeakHashMap

internal val monarcaFiniteDemoIds = setOf("home-walking-lunge23", "home-walking-lunge23-pause23", "home-walking-lunge23-tempo23", "squatstep_short", "new46-toewalk", "new46-heelwalk")

internal data class MonarcaDemoEntry(val file: String, val clip: String, val initialAngle: Int = 0) {
    init { require(initialAngle in 0..3) }
}

internal object MonarcaDemoAssets {
    const val VIEW_TAG = "MonarcaDemo3d"
    const val READY_TITLE = "monarca-ready"
    const val HOST = "monarca3d.local"
    private val model = Regex("[A-Za-z0-9_-]{1,120}\\.json")
    private val chunk = Regex("[a-f0-9]{64}\\.bin")
    private val indexes = WeakHashMap<Context, Map<String, MonarcaDemoEntry>>()

    @Synchronized
    fun find(context: Context, id: String): MonarcaDemoEntry? {
        val app = context.applicationContext
        return indexes.getOrPut(app) {
            runCatching { app.assets.open("monarca3d/index.json").bufferedReader().use { parse(it.readText()) } }
                .getOrDefault(emptyMap())
        }[id]
    }

    fun parse(text: String): Map<String, MonarcaDemoEntry> {
        val json = JSONObject(text)
        return json.keys().asSequence().mapNotNull { id ->
            val row = json.optJSONObject(id) ?: return@mapNotNull null
            val file = row.optString("file")
            val clip = row.optString("clip")
            if (id.isBlank() || !model.matches(file) || clip.isBlank() || clip.length > 300) null
            else id to MonarcaDemoEntry(file, clip, preferredInitialAngle(id))
        }.toMap()
    }

    // Exact IDs only: the wall or apparatus obstructs these clips in the default view.
    // Add other IDs only after checking the alternate view for their exact packed clips.
    private fun preferredInitialAngle(id: String): Int = when (id) {
        // The front view distinguishes palm-up, palms-down and alternating
        // grips with both hands visible. Other views remain selectable.
        "altcurl", "altseatedcurl", "curl-control18", "curl-pause19",
        "reversecurl", "reversecurl_pause", "reversecurl_slow",
        "seatedcurl", "seatedcurl_pause", "seatedcurl_slow",
        "curlhold", "curlhold_short", "curlhold_easy",
        "hammer", "hammer_pause", "hammer_slow",
        "home-zottman23", "home-zottman23-pause23", "home-zottman23-tempo23" -> 0
        "new46-slidelateral" -> 1
        "new46-soleus" -> 1
        "home-body-saw23-pause23" -> 1
        "home-body-saw23-tempo23" -> 1
        "home-knee-tuck23" -> 1
        "home-knee-tuck23-pause23" -> 1
        "home-knee-tuck23-tempo23" -> 1
        "home-vup23" -> 1
        "home-vup23-pause23" -> 1
        "home-vup23-tempo23" -> 1
        "home-side-thread23" -> 1
        "home-side-thread23-pause23" -> 1
        "home-side-thread23-tempo23" -> 1
        "home-side-knee23" -> 1
        "home-side-knee23-pause23" -> 1
        "home-side-knee23-tempo23" -> 1
        "home-sideabduct30" -> 1
        "home-sideabduct30-hold30" -> 1
        "home-sideabduct30-ecc30" -> 1
        "home-sidehip30" -> 1
        "home-sidehip30-hold30" -> 1
        "home-sidehip30-ecc30" -> 1
        "home-plankjack30" -> 1
        "home-plankjack30-hold30" -> 1
        "home-plankjack30-ecc30" -> 1
        "new46-sliderfly" -> 1
        "home-reverse-plank-lift23" -> 1
        "home-reverse-plank-lift23-pause23" -> 1
        "home-reverse-plank-lift23-tempo23" -> 1
        "home-reverse-knee23" -> 1
        "home-reverse-knee23-pause23" -> 1
        "home-reverse-knee23-tempo23" -> 1

        "new46-ulnarnerve" -> 1
        "new46-mediannerve" -> 1
        "new46-sciaticnerve" -> 1
        "new46-peronealnerve" -> 1
        "new46-toeyoga" -> 1
        "new46-shortfoot" -> 1
        "new46-toetowel" -> 1
        "new46-bigtoestretch" -> 1
        "new46-hangclean" -> 1
        "new46-pushjerk" -> 1
        "new46-wallhspu" -> 1
        "new46-resistedsprint" -> 1
        "new46-jefferson" -> 1
        "elite4120-muscle-up" -> 1
        "new46-halfturkish" -> 1
        "new46-turkish" -> 1
        "new46-figureeight" -> 1

        "new46-slidereverse" -> 1
        "new46-pivotlunge" -> 1
        "home-ham-slide-one23" -> 1
        "home-ham-slide-one23-pause23" -> 1
        "home-ham-slide-one23-tempo23" -> 1
        "home-bridgesqueeze30" -> 1
        "home-bridgesqueeze30-hold30" -> 1
        "home-bridgesqueeze30-ecc30" -> 1
        "home-bridge-walk23" -> 1
        "home-bridge-walk23-pause23" -> 1
        "home-bridge-walk23-tempo23" -> 1
        "new46-ballham" -> 1
        "new46-reverseclam" -> 1
        "new46-bandkick" -> 1
        "new46-forearmlever" -> 1
        "new46-stickextension" -> 1
        "calfhold" -> 1
        "calf-control18" -> 1
        "squatjump" -> 1
        "elite4120-ring-pushup" -> 1
        "new46-halfkneellandmine" -> 1
        "new46-sledlateral" -> 1
        "new46-sledrope" -> 1
        "new46-landminetwist" -> 1
        "new46-mboverback" -> 1
        "elite4120-reverse-hyper" -> 1
        "elite4120-dragonflag-full" -> 1
        "new46-dragonflag" -> 1
        "new46-ringlat" -> 1

        "gym-calfdonkey30" -> 1
        "gym-calfdonkey30-hold30" -> 1
        "gym-calfdonkey30-ecc30" -> 1
        "elite4120-ghr" -> 1
        "new46-sledpush" -> 1
        "new46-ropealternating" -> 1
        "new46-ropedouble" -> 1
        "new46-ropeslam" -> 1
        "new46-ropecircles" -> 1
        "new46-mbchest" -> 1
        "new46-mbslam" -> 1
        "new46-mbscoop" -> 1
        "new46-mbcatch" -> 1
        "new46-mbrotation" -> 1
        "new46-stirpot" -> 1
        "gym-curl-bb23-pause23" -> 1
        "gym-curl-bb23" -> 1
        "gym-curl-bb23-tempo23" -> 1
        "new46-trxcurl" -> 1
        "gym-cable-curl23-pause23" -> 1
        "gym-cable-curl23-tempo23" -> 1
        "gym-cable-curl23" -> 1
        "new46-trxy" -> 1
        "new46-tke" -> 1
        "home-ham-slide23" -> 1
        "home-ham-slide23-pause23" -> 1
        "home-ham-slide23-tempo23" -> 1
        "gym-rdl-bb23" -> 1
        "gym-rdl-bb23-pause23" -> 1
        "gym-rdl-bb23-tempo23" -> 1
        "rdl-control18" -> 1
        "gym-smithrdl30" -> 1
        "gym-smithrdl30-hold30" -> 1
        "gym-smithrdl30-ecc30" -> 1
        "new46-ballpike" -> 1
        "new46-trxpike" -> 1
        "home-body-saw23" -> 1
        "new46-balltuck" -> 1
        "new46-trxtuck" -> 1
        "new46-trxsplit" -> 1
        "new46-spanishsquat" -> 1
        "new46-trxsquat" -> 1
        "squatstep" -> 1
        "squatstep_easy" -> 1

        "gym-smithsplit30-hold30" -> 1
        "gym-smithsplit30-ecc30" -> 1
        "gym-smith-squat23" -> 1
        "gym-smith-squat23-pause23" -> 1
        "gym-smith-squat23-tempo23" -> 1
        "gym-hack23" -> 1
        "gym-hack23-pause23" -> 1
        "gym-hack23-tempo23" -> 1
        "gym-vsquat30" -> 1
        "gym-vsquat30-hold30" -> 1
        "gym-vsquat30-ecc30" -> 1
        "gym-belt30" -> 1
        "gym-belt30-hold30" -> 1
        "gym-belt30-ecc30" -> 1
        "gym-pendulum30" -> 1
        "gym-pendulum30-hold30" -> 1
        "gym-pendulum30-ecc30" -> 1
        "gym-ham-seated23" -> 1
        "gym-ham-seated23-pause23" -> 1
        "gym-ham-seated23-tempo23" -> 1
        "gym-leg-press23" -> 1
        "gym-leg-press23-pause23" -> 1
        "gym-leg-press23-tempo23" -> 1
        "gym-press4530" -> 1
        "gym-press4530-hold30" -> 1
        "gym-press4530-ecc30" -> 1
        "gym-presssingle30" -> 1
        "gym-presssingle30-hold30" -> 1
        "gym-presssingle30-ecc30" -> 1
        "gym-hamstanding30" -> 1
        "gym-hamstanding30-hold30" -> 1
        "gym-hamstanding30-ecc30" -> 1
        "gym-smith-calf23" -> 1
        "gym-smith-calf23-pause23" -> 1
        "gym-smith-calf23-tempo23" -> 1
        "gym-calfseat30" -> 1
        "gym-calfseat30-hold30" -> 1
        "gym-calfseat30-ecc30" -> 1
        "gym-tibialis30" -> 1
        "gym-tibialis30-hold30" -> 1
        "gym-tibialis30-ecc30" -> 1
        "new46-nordic" -> 1
        "gym-leg-extension23" -> 1
        "gym-leg-extension23-pause23" -> 1
        "gym-leg-extension23-tempo23" -> 1
        "gym-ham-lying23" -> 1
        "gym-ham-lying23-pause23" -> 1
        "gym-ham-lying23-tempo23" -> 1

        "gym-decline-bb23" -> 1
        "gym-decline-bb23-pause23" -> 1
        "gym-decline-bb23-tempo23" -> 1
        "gym-preacher-bb23" -> 1
        "gym-preacher-bb23-pause23" -> 1
        "gym-preacher-bb23-tempo23" -> 1
        "gym-preacherm30" -> 1
        "gym-preacherm30-hold30" -> 1
        "gym-preacherm30-ecc30" -> 1
        "new46-romanknee" -> 1
        "gym-hip-machine23" -> 1
        "gym-hip-machine23-pause23" -> 1
        "gym-hip-machine23-tempo23" -> 1
        "gym-adduct30" -> 1
        "gym-adduct30-hold30" -> 1
        "gym-adduct30-ecc30" -> 1
        "gym-kickmachine30" -> 1
        "gym-kickmachine30-hold30" -> 1
        "gym-kickmachine30-ecc30" -> 1
        "new46-sledback" -> 1
        "gym-bike30" -> 1
        "gym-bike30-hold30" -> 1
        "gym-bike30-ecc30" -> 1
        "gym-recumbent30" -> 1
        "gym-recumbent30-hold30" -> 1
        "gym-recumbent30-ecc30" -> 1
        "gym-airbike30" -> 1
        "gym-airbike30-hold30" -> 1
        "gym-airbike30-ecc30" -> 1
        "gym-treadmill23" -> 1
        "gym-treadmill23-pause23" -> 1
        "gym-treadmill23-tempo23" -> 1
        "gym-elliptical30" -> 1
        "gym-elliptical30-hold30" -> 1
        "gym-elliptical30-ecc30" -> 1
        "gym-stepmill30" -> 1
        "gym-stepmill30-hold30" -> 1
        "gym-stepmill30-ecc30" -> 1
        "gym-skierg30" -> 1
        "gym-skierg30-hold30" -> 1
        "gym-skierg30-ecc30" -> 1
        "gym-landmine-press23" -> 1
        "gym-landmine-press23-pause23" -> 1
        "gym-landmine-press23-tempo23" -> 1
        "gym-pullassist30" -> 1
        "gym-pullassist30-hold30" -> 1
        "gym-pullassist30-ecc30" -> 1
        "gym-smithsplit30" -> 1

        "gym-abductc30-ecc30" -> 1
        "gym-adductc30" -> 1
        "gym-adductc30-hold30" -> 1
        "gym-adductc30-ecc30" -> 1
        "gym-kickc30" -> 1
        "gym-kickc30-hold30" -> 1
        "gym-kickc30-ecc30" -> 1
        "gym-hipflexc30" -> 1
        "gym-press-bb23" -> 1
        "gym-press-bb23-pause23" -> 1
        "gym-press-bb23-tempo23" -> 1
        "gym-press-seated-bb23" -> 1
        "gym-press-seated-bb23-pause23" -> 1
        "gym-press-seated-bb23-tempo23" -> 1
        "gym-close-bb23" -> 1
        "gym-close-bb23-pause23" -> 1
        "gym-close-bb23-tempo23" -> 1
        "new46-goodmorning" -> 1
        "gym-hipflexc30-hold30" -> 1
        "gym-hipflexc30-ecc30" -> 1
        "gym-wood-chop23" -> 1
        "gym-wood-chop23-pause23" -> 1
        "gym-wood-chop23-tempo23" -> 1
        "gym-pullthrough30" -> 1
        "gym-pullthrough30-hold30" -> 1
        "gym-pullthrough30-ecc30" -> 1
        "hs379-isobiceps" -> 1
        "boxinterval" -> 1
        "gym-thrust-bb23" -> 1
        "gym-thrust-bb23-pause23" -> 1
        "gym-thrust-bb23-tempo23" -> 1
        "gym-smiththrust30" -> 1
        "gym-smiththrust30-hold30" -> 1
        "gym-smiththrust30-ecc30" -> 1
        "gym-thrustmachine30" -> 1
        "gym-thrustmachine30-hold30" -> 1
        "gym-thrustmachine30-ecc30" -> 1
        "new46-ringturnout" -> 1
        "gym-abmachine30" -> 1
        "gym-abmachine30-hold30" -> 1
        "gym-abmachine30-ecc30" -> 1
        "gym-backmachine30" -> 1
        "gym-backmachine30-hold30" -> 1
        "gym-backmachine30-ecc30" -> 1
        "gym-rotary30" -> 1
        "gym-rotary30-hold30" -> 1
        "gym-rotary30-ecc30" -> 1
        "new46-thumbopposition" -> 1

        "home-crab23-tempo23" -> 1
        "mountain" -> 1
        "mountain_short" -> 1
        "mountain_easy" -> 1
        "new46-mountainfast" -> 1
        "bearcrawl" -> 1
        "home-push-one23" -> 1
        "home-push-one23-pause23" -> 1
        "home-push-one23-tempo23" -> 1
        "home-push-power23" -> 1
        "home-push-power23-pause23" -> 1
        "home-push-power23-tempo23" -> 1
        "home-hindu23" -> 1
        "home-hindu23-pause23" -> 1
        "home-hindu23-tempo23" -> 1
        "new46-burpee" -> 1
        "new46-bottompress" -> 1
        "new46-bottomclean" -> 1
        "new46-kbswing" -> 1
        "new46-halo" -> 1
        "new46-windmill" -> 1
        "new46-kneellift" -> 1
        "new46-kneelchop" -> 1
        "new46-supinebandmarch" -> 1
        "new46-tendonglides" -> 1
        "new46-sitthrough" -> 1
        "box" -> 1
        "box_short" -> 1
        "box_easy" -> 1
        "seatedpunch" -> 1
        "seatedpunch_short" -> 1
        "seatedpunch_easy" -> 1
        "shadowcombo" -> 1
        "shadowcombo_short" -> 1
        "shadowcombo_easy" -> 1
        "boxupper" -> 1
        "rope" -> 1
        "rope_short" -> 1
        "rope_easy" -> 1
        "new46-jumpropealt" -> 1
        "new46-jumpropeside" -> 1
        "new46-askip" -> 1
        "new46-backrun" -> 1
        "new46-sprintbrake" -> 1
        "new46-shuttle" -> 1
        "new46-tdrill" -> 1
        "gym-abductc30" -> 1
        "gym-abductc30-hold30" -> 1

        "home-clean-db23" -> 1
        "home-clean-db23-pause23" -> 1
        "home-clean-db23-tempo23" -> 1
        "home-thruster-db23" -> 1
        "home-thruster-db23-pause23" -> 1
        "home-thruster-db23-tempo23" -> 1
        "suitcase" -> 1
        "suitcase_short" -> 1
        "suitcase_easy" -> 1
        "new46-dbsnatch" -> 1
        "new46-foampec" -> 1
        "new46-pronequad" -> 1
        "home-thrustsingle30" -> 1
        "home-thrustsingle30-hold30" -> 1
        "home-thrustsingle30-ecc30" -> 1
        "home-lateralstepover30" -> 1
        "home-lateralstepover30-hold30" -> 1
        "home-lateralstepover30-ecc30" -> 1
        "abductcontrolled" -> 1
        "new46-airplanefree" -> 1
        "new46-lateralbandwalk" -> 1
        "new46-monsterwalk" -> 1
        "home-crab23" -> 1
        "home-crab23-pause23" -> 1

        "fastfeet" -> 1
        "jog" -> 1
        "jog_short" -> 1
        "jog_easy" -> 1
        "concentration" -> 1
        "concentration_pause" -> 1
        "concentration_slow" -> 1
        "dbbridge" -> 1
        "dbbridge_pause" -> 1
        "dbbridge_slow" -> 1
        "farmerhold" -> 1
        "farmerhold_short" -> 1
        "farmerhold_easy" -> 1
        "diagonalraise" -> 1
        "seatedpress" -> 1
        "seatedpress_pause" -> 1
        "seatedpress_slow" -> 1
        "altseatedpress" -> 1
        "singleoverhead" -> 1
        "new46-zpress" -> 1
        "new46-dbpushpress" -> 1
        "hipthrust" -> 1
        "single-rdl19" -> 1
        "new46-waitercarry" -> 1

        "jumpjack_short" -> 1
        "jumpjack_easy" -> 1
        "linehop" -> 1
        "new46-doublepogo" -> 1
        "new46-singlepogo" -> 1
        "skaterhop" -> 1
        "skater-stick19" -> 1
        "new46-forwardhop" -> 1
        "home-hopforward30" -> 1
        "home-hopforward30-hold30" -> 1
        "home-hopforward30-ecc30" -> 1
        "new46-boxjump" -> 1
        "new46-droplanding" -> 1
        "new46-turnjump" -> 1
        "new46-lateralhurdle" -> 1
        "new46-crosshop" -> 1
        "new46-hexagon" -> 1
        "new46-depthjump" -> 1
        "farmerwalk" -> 1
        "dbmarch" -> 1
        "new46-ladderinout" -> 1
        "new46-ickyshuffle" -> 1
        "new46-laddercarioca" -> 1
        "highknees" -> 1

        "latstretch" -> 1
        "childpose" -> 1
        "linewalk" -> 1
        "linewalk_short" -> 1
        "linewalk_easy" -> 1
        "skater" -> 1
        "skater_short" -> 1
        "skater_easy" -> 1
        "stepreach" -> 1
        "vstep" -> 1
        "doubletouch" -> 1
        "frontbackstep" -> 1
        "kneeliftcardio" -> 1
        "kneeliftcardio_short" -> 1
        "kneeliftcardio_easy" -> 1
        "walk" -> 1
        "walk_short" -> 1
        "walk_easy" -> 1
        "skaterreach" -> 1
        "shuffle" -> 1
        "shuffle-touch19" -> 1
        "stepcross" -> 1
        "lowhop" -> 1
        "jumpjack" -> 1

        "home-wallangel30" -> 1
        "home-wallangel30-hold30" -> 1
        "home-wallangel30-ecc30" -> 1
        "new46-adductorrock" -> 1
        "home-hip909030" -> 1
        "home-hip909030-hold30" -> 1
        "home-hip909030-ecc30" -> 1

        "singlehinge_pause" -> 1
        "singlehinge_slow" -> 1

        "new46-sidepallof" -> 1
        "new46-seatedpallof" -> 1
        "new46-thoracicroller" -> 1
        "hinge" -> 1
        "hinge_pause" -> 1
        "hinge_slow" -> 1
        "new46-sideadduct" -> 1
        "singlehinge-free19" -> 1
        "new46-doublerack" -> 1
        "new46-suitcasecarry" -> 1
        "new46-rackcarry" -> 1
        "singlehinge" -> 1

        "new46-abwheel" -> 1
        "home-plankdrag30" -> 1
        "home-plankdrag30-hold30" -> 1
        "sideplank-lift19" -> 1
        "full-sideplank19" -> 1
        "new46-abwheelstand" -> 1
        "new46-copenhagen" -> 1
        "new46-copenhagendyn" -> 1
        "plank_easy" -> 1
        "home-plankdrag30-ecc30" -> 1
        "plank_short" -> 1
        "plankreach19" -> 1
        "elite4120-trap-deadlift" -> 1
        "sumodead", "sumodead_pause", "sumodead_slow" -> 1
        "gym-dead-bb23-tempo23", "gym-dead-bb23-pause23", "gym-dead-bb23" -> 1
        "gym-sumo-bb23-tempo23", "gym-sumo-bb23-pause23", "gym-sumo-bb23" -> 1
        "home-rdlstagger30-ecc30", "home-rdlstagger30-hold30", "home-rdlstagger30" -> 1
        "home-rdlsuit30-ecc30", "home-rdlsuit30-hold30", "home-rdlsuit30" -> 1
        "suitdead", "suitdead_pause", "suitdead_slow" -> 1
        "home-shrimp23" -> 1
        "home-shrimp23-pause23", "home-shrimp23-tempo23" -> 1
        "new46-sissysquat" -> 1
        "home-step-lateral23" -> 1
        "home-step-lateral23-pause23", "home-step-lateral23-tempo23" -> 1
        "home-step-cross23" -> 1
        "home-step-cross23-pause23", "home-step-cross23-tempo23" -> 1
        "home-splithigh30" -> 1
        "home-splithigh30-ecc30", "home-splithigh30-hold30" -> 1
        "dbsplit_slow", "dbsplit_pause", "dbsplit" -> 1
        "bulgarian" -> 1
        "home-walking-lunge23", "home-walking-lunge23-pause23", "home-walking-lunge23-tempo23", "squatstep_short", "new46-toewalk", "new46-heelwalk" -> 1
        "dbsumo", "dbsumo_pause", "dbsumo_slow", "new46-overheadsquat" -> 1
        "single-squat19", "elite4120-pistol", "home-pistol-db23", "home-pistol-db23-pause23", "home-pistol-db23-tempo23", "home-pistol-box23", "home-pistol-box23-pause23", "home-pistol-box23-tempo23", "home-skater-squat23", "home-skater-squat23-pause23", "home-skater-squat23-tempo23" -> 1
        "home-cyclistdb30", "home-cyclistdb30-hold30", "home-cyclistdb30-ecc30", "gym-back-bb23", "gym-back-bb23-pause23", "gym-back-bb23-tempo23", "gym-box-bb23", "gym-box-bb23-pause23", "gym-box-bb23-tempo23", "gym-front-bb23", "gym-front-bb23-pause23", "gym-front-bb23-tempo23", "new46-zercher", "new46-deepshift" -> 1
        "home-squatnarrow30", "home-squatnarrow30-hold30", "home-squatnarrow30-ecc30", "sumo", "sumo_pause", "sumo_slow", "doublefront", "doublefront_pause", "doublefront_slow", "chair", "chair_pause", "chair_slow", "home-squatheels30", "home-squatheels30-hold30", "home-squatheels30-ecc30" -> 1
        "dbcalf", "dbcalf_pause", "dbcalf_slow", "legextend-control18", "split-control18", "splitpause", "split-15-19" -> 1
        "sideleg", "sideleg_pause", "sideleg_slow", "kickback", "kickback_pause", "kickback_slow", "bearhold" -> 1
        "clam", "clam_pause", "clam_slow", "home-plank-toe23", "home-plank-toe23-pause23", "home-plank-toe23-tempo23", "shouldertap", "shouldertap_pause", "shouldertap_slow" -> 2
        "new46-shouldercar", "home-flutter23", "home-flutter23-pause23", "home-flutter23-tempo23", "home-scissors23", "home-scissors23-pause23", "home-scissors23-tempo23" -> 1
        "new46-couchstretch", "new46-splitjump", "home-airplane23", "home-airplane23-pause23", "home-airplane23-tempo23" -> 1
        "new46-firehydrant" -> 2
        "tandem", "tandem_short", "tandem_easy",
        "wallcalf", "wallcalf_pause", "wallcalf_slow",
        "standingcurl", "standingcurl_pause", "standingcurl_slow",
        "tricep_pause", "tricep_slow" -> 1
        "singlecalf", "singlecalf_pause", "singlecalf_slow", "singlecalf-pause19",
        "ankledrive", "new46-bentcalfstretch",
        "wristmob", "wristmob_pause", "wristmob_slow" -> 1
        "toelift_pause", "toelift_slow",
        "legextend", "legextend_pause", "legextend_slow" -> 1
        "seatedreach", "seatedreach_pause", "seatedreach_slow",
        "calfstretch", "calfstretch_short", "calfstretch_easy",
        "new46-chinretract", "new46-walltibia" -> 1
        "new46-seatedhinge", "new46-wristrock",
        "elbowmob", "elbowmob_pause", "elbowmob_slow",
        "supinearms", "supinearms_pause", "supinearms_slow" -> 1
        "wallsit", "wallsit_short", "wallsit_easy" -> 1
        "kneelingplank", "kneelingplank_short", "kneelingplank_easy" -> 1
        "cat", "cat_pause", "cat_slow" -> 1
        "wallplank", "wallplank_short", "wallplank_easy" -> 1
        "hamstretch", "hamstretch_short", "hamstretch_easy" -> 1
        "hipflex", "hipflex_short", "hipflex_easy" -> 1
        "breathing", "breathing_short", "breathing_easy" -> 1
        "curlup", "curlup_pause", "curlup_slow" -> 1
        "thoracic", "thoracic_pause", "thoracic_slow" -> 1
        "new46-pelvicclock", "new46-pelvictilt" -> 1
        "new46-chairthoracic", "new46-reversenordic" -> 1
        "new46-wristcurl", "new46-wristexte" -> 2
        "heeldig", "heelcontrolled" -> 1
        "new46-wristdeviation" -> 2
        "new46-doorpec" -> 3
        "new46-bandplantar", "new46-ankleinvert", "new46-ankleevert" -> 2
        "home-lunge-front23", "home-lunge-front23-pause23", "home-lunge-front23-tempo23" -> 1
        "home-lungefront30", "home-lungefront30-hold30", "home-lungefront30-ecc30" -> 1
        "home-lungeoffset30", "home-lungeoffset30-hold30", "home-lungeoffset30-ecc30" -> 1
        "dblunge", "dblunge_pause", "dblunge_slow" -> 1
        "home-rack-lunge23", "home-rack-lunge23-pause23", "home-rack-lunge23-tempo23" -> 1
        "lungeknee" -> 1
        "home-squat-lunge23", "home-squat-lunge23-pause23", "home-squat-lunge23-tempo23" -> 1
        "singlebridge", "singlebridge_pause", "singlebridge_slow", "singlebridge-pause19" -> 1
        "home-bridge-long23", "home-bridge-long23-pause23", "home-bridge-long23-tempo23" -> 1
        "bridge-control18", "bridgehold" -> 1
        "home-bridgemarch30", "home-bridgemarch30-hold30", "home-bridgemarch30-ecc30" -> 1
        "new46-frogrock" -> 1
        "new46-ballhip", "new46-hipcapsule" -> 1
        "home-frog23", "home-frog23-pause23", "home-frog23-tempo23" -> 2
        "new46-pronehipir", "new46-pronehipcontrol", "new46-hipcarquad" -> 2
        "new46-hip9090lift" -> 3
        "wall", "wall_pause", "wall_slow" -> 1
        "standingextend", "standingextend_pause", "standingextend_slow",
        "standingcore", "standingcore_pause", "standingcore_slow" -> 1
        "gym-straight-pull23-pause23", "gym-straight-pull23-tempo23",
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
        "incline_pause", "incline_slow",
        "heel", "heel_pause", "heel_slow" -> 1
        "home-floor-fly23-pause23", "home-floor-fly23-tempo23" -> 2
        "gym-lat-wide23-pause23", "gym-lat-wide23-tempo23",
        "gym-reversedeck30-hold30", "gym-reversedeck30-ecc30",
        "gym-highrow30-hold30", "gym-highrow30-ecc30",
        "squeezepress_pause", "squeezepress_slow" -> 3
        else -> 0
    }

    fun controls(playing: Boolean, mirror: Boolean, rewind: Boolean): JSONObject =
        JSONObject().put("playing", playing).put("mirror", mirror).apply {
            // Rewinding the repetition must not change the orientation the user chose.
            if (rewind) put("progress", 0)
        }

    fun asset(uri: Uri): String? {
        if (uri.scheme != "https" || uri.encodedAuthority != HOST || uri.fragment != null) return null
        val path = uri.encodedPath ?: return null
        val allowed = when {
            path == "/viewer.html" -> true
            uri.encodedQuery != null -> false
            path == "/viewer.js" -> true
            path.startsWith("/models/") -> model.matches(path.removePrefix("/models/"))
            path.startsWith("/chunks/") -> chunk.matches(path.removePrefix("/chunks/"))
            else -> false
        }
        return if (allowed) "monarca3d$path" else null
    }

    fun entryUri(entry: MonarcaDemoEntry, playing: Boolean, mirror: Boolean): Uri =
        Uri.Builder().scheme("https").authority(HOST).path("/viewer.html")
            .appendQueryParameter("file", entry.file)
            .appendQueryParameter("clip", entry.clip)
            .appendQueryParameter("playing", playing.toString())
            .appendQueryParameter("speed", "1")
            .appendQueryParameter("angle", entry.initialAngle.toString())
            .appendQueryParameter("mirror", mirror.toString()).build()

    fun contentType(path: String): String = when {
        path.endsWith(".html") -> "text/html"
        path.endsWith(".js") -> "text/javascript"
        path.endsWith(".json") -> "application/json"
        else -> "application/octet-stream"
    }
}

private fun blockedDemoResponse(status: Int): WebResourceResponse = WebResourceResponse(
    "text/plain", "UTF-8", status, if (status == 404) "Not Found" else "Forbidden",
    mapOf("Cache-Control" to "no-store"), ByteArrayInputStream(ByteArray(0))
)

private class LocalDemoView(context: Context) : WebView(context) {
    var ready = false
    var visualStatePending = false
    var reset: Int? = null
    private var lastControls: String? = null

    fun pushControls(playing: Boolean, mirror: Boolean, revision: Int) {
        if (!ready) return
        val next = MonarcaDemoAssets.controls(playing, mirror, rewind = reset != null && reset != revision).toString()
        if (lastControls != next) evaluateJavascript("window.monarcaSetControls?.($next)", null)
        lastControls = next
        reset = revision
    }
}

@Composable
internal fun MonarcaDemo3d(
    entry: MonarcaDemoEntry, playing: Boolean, mirror: Boolean, reset: Int,
    modifier: Modifier = Modifier, onCompletion: ((Boolean) -> Unit)? = null, onUnavailable: () -> Unit
) = key(entry) {
    val state = remember { mutableStateOf(0) }
    val latestCompletion = androidx.compose.runtime.rememberUpdatedState(onCompletion)
    val latestUnavailable = androidx.compose.runtime.rememberUpdatedState(onUnavailable)
    LaunchedEffect(entry) {
        delay(15_000)
        if (state.value == 0) {
            Log.w(MonarcaDemoAssets.VIEW_TAG, "viewer timed out: ${entry.file}")
            state.value = -1
            latestUnavailable.value()
        }
    }
    Box(modifier) {
    AndroidView(
        modifier = Modifier.matchParentSize(),
        factory = { context ->
            LocalDemoView(context).apply {
                tag = MonarcaDemoAssets.VIEW_TAG
                Log.i(MonarcaDemoAssets.VIEW_TAG, "loading ${entry.file}; provider=${WebView.getCurrentWebViewPackage()?.versionName}")
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                isFocusable = false
                settings.apply {
                    javaScriptEnabled = true
                    allowFileAccess = false
                    allowContentAccess = false
                    domStorageEnabled = false
                    javaScriptCanOpenWindowsAutomatically = false
                    setSupportMultipleWindows(false)
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    mediaPlaybackRequiresUserGesture = true
                    // CDN requests are never used; the allowlisted origin is intercepted locally.
                    blockNetworkLoads = true
                }
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean = true

                    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                        val path = MonarcaDemoAssets.asset(request.url) ?: return blockedDemoResponse(403)
                        if (request.method != "GET" || request.isForMainFrame != path.endsWith("/viewer.html"))
                            return blockedDemoResponse(403)
                        return try {
                            val type = MonarcaDemoAssets.contentType(path)
                            WebResourceResponse(type, if (type == "application/octet-stream") null else "UTF-8",
                                200, "OK", mapOf(
                                    "Cache-Control" to "no-store",
                                    "X-Content-Type-Options" to "nosniff",
                                    "Content-Security-Policy" to "default-src 'none'; script-src 'self'; connect-src 'self' blob: data:; style-src 'self' 'unsafe-inline'; img-src 'self' blob: data:; worker-src 'none'; frame-src 'none'; form-action 'none'; base-uri 'none'"
                                ), context.assets.open(path))
                        } catch (_: Exception) {
                            Log.w(MonarcaDemoAssets.VIEW_TAG, "missing bundled asset: $path")
                            blockedDemoResponse(404)
                        }
                    }

                    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                        if (request.isForMainFrame && state.value == 0) {
                            Log.w(MonarcaDemoAssets.VIEW_TAG, "page load error: ${error.errorCode}")
                            state.value = -1
                            latestUnavailable.value()
                        }
                    }

                    override fun onRenderProcessGone(view: WebView, detail: android.webkit.RenderProcessGoneDetail): Boolean {
                        Log.w(MonarcaDemoAssets.VIEW_TAG, "renderer exited; crashed=${detail.didCrash()}")
                        state.value = -1
                        latestUnavailable.value()
                        return true
                    }
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                        // The bundled viewer emits diagnostic errors without application data.
                        if (message.messageLevel() == ConsoleMessage.MessageLevel.ERROR &&
                            message.sourceId().startsWith("https://${MonarcaDemoAssets.HOST}/")) {
                            Log.w(MonarcaDemoAssets.VIEW_TAG, "script line ${message.lineNumber()}: ${message.message().take(280)}")
                        }
                        return true
                    }

                    override fun onReceivedTitle(view: WebView, title: String?) {
                        if (state.value < 0) return
                        when (title) {
                            "monarca-ended" -> {
                                if (state.value == 1) latestCompletion.value?.invoke(true)
                            }
                            MonarcaDemoAssets.READY_TITLE -> {
                                if (state.value == 1) {
                                    latestCompletion.value?.invoke(false)
                                    return
                                }
                                if (visualStatePending) return
                                visualStatePending = true
                                // JavaScript's title arrives before the Android compositor's frame.
                                view.postVisualStateCallback(1L, object : WebView.VisualStateCallback() {
                                    override fun onComplete(requestId: Long) {
                                        if (state.value != 0 || !view.isAttachedToWindow) return
                                        Log.i(MonarcaDemoAssets.VIEW_TAG,
                                            "rendered ${entry.file}; ${view.width}x${view.height}; hardware=${view.isHardwareAccelerated}")
                                        ready = true
                                        view.contentDescription = "Demostración 3D lista"
                                        state.value = 1
                                        latestCompletion.value?.invoke(view.title == "monarca-ended")
                                    }
                                })
                            }
                            "monarca-error" -> {
                                Log.w(MonarcaDemoAssets.VIEW_TAG, "viewer reported an error: ${entry.file}")
                                state.value = -1
                                latestUnavailable.value()
                            }
                        }
                    }
                }
                loadUrl(MonarcaDemoAssets.entryUri(entry, playing, mirror).toString())
            }
        },
        onRelease = { view ->
            runCatching { view.stopLoading() }
            view.webChromeClient = null
            view.webViewClient = WebViewClient()
            view.destroy()
        },
        update = { view ->
            if (state.value == 1) view.pushControls(playing, mirror, reset)
        }
    )
        if (state.value == 0) {
            Surface(Modifier.align(Alignment.Center), color = LocalHunter.current.panel) {
                HText("Cargando demostración 3D…", Modifier.padding(horizontal = 14.dp, vertical = 9.dp), size = 13)
            }
        }
    }
}
