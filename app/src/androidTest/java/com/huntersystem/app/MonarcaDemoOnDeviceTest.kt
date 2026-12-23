package com.huntersystem.app

import android.os.SystemClock
import android.webkit.WebView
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
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/** Every current exercise gets its exact approved V4 model, not a legacy rig or avatar patch.
 * The asset audit independently reconstructs and verifies each GLB against the V4 receipt.
 * These tests exercise the actual offline native exercise detail and rendered WebGL surface.
 */
@RunWith(AndroidJUnit4::class)
class MonarcaDemoOnDeviceTest {
    @Test
    fun v4Exercise0000() = assertDemoRenders("abductcontrolled")

    @Test
    fun v4Exercise0001() = assertDemoRenders("altcurl")

    @Test
    fun curlClearanceCandidateGymFloorRendersOffline() = assertDemoRenders("altfloorpress")

    @Test
    fun v4Exercise0003() = assertDemoRenders("althammer")

    @Test
    fun v4Exercise0004() = assertDemoRenders("altseatedcurl")

    @Test
    fun v4Exercise0005() = assertDemoRenders("altseatedpress")

    @Test
    fun v4Exercise0006() = assertDemoRenders("ankle")

    @Test
    fun v4Exercise0007() = assertDemoRenders("ankle_easy")

    @Test
    fun v4Exercise0008() = assertDemoRenders("ankle_short")

    @Test
    fun v4Exercise0009() = assertDemoRenders("ankledrive")

    @Test
    fun v4Exercise0010() = assertDemoRenders("archer19")

    @Test
    fun v4Exercise0011() = assertDemoRenders("balance")

    @Test
    fun v4Exercise0012() = assertDemoRenders("balance_easy")

    @Test
    fun v4Exercise0013() = assertDemoRenders("balance_short")

    @Test
    fun v4Exercise0014() = assertDemoRenders("bearcrawl")

    @Test
    fun v4Exercise0015() = assertDemoRenders("bearhold")

    @Test
    fun v4Exercise0016() = assertDemoRenders("benchpress")

    @Test
    fun v4Exercise0017() = assertDemoRenders("benchpress-control18")

    @Test
    fun v4Exercise0018() = assertDemoRenders("benchpress_pause")

    @Test
    fun v4Exercise0019() = assertDemoRenders("benchpress_slow")

    @Test
    fun curlClearanceCandidateLeg4RendersOffline() = assertDemoRenders("bentrow")

    @Test
    fun v4Exercise0021() = assertDemoRenders("bentrow-control18")

    @Test
    fun curlClearanceCandidateLeg5RendersOffline() = assertDemoRenders("bentrow_pause")

    @Test
    fun curlClearanceCandidateLeg6RendersOffline() = assertDemoRenders("bentrow_slow")

    @Test
    fun v4Exercise0024() = assertDemoRenders("bird")

    @Test
    fun v4Exercise0025() = assertDemoRenders("bird-control18")

    @Test
    fun v4Exercise0026() = assertDemoRenders("bird_pause")

    @Test
    fun v4Exercise0027() = assertDemoRenders("bird_slow")

    @Test
    fun v4Exercise0028() = assertDemoRenders("birdcontrolled")

    @Test
    fun v4Exercise0029() = assertDemoRenders("boxinterval")

    @Test
    fun v4Exercise0030() = assertDemoRenders("boxupper")

    @Test
    fun v4Exercise0031() = assertDemoRenders("breathing")

    @Test
    fun v4Exercise0032() = assertDemoRenders("breathing_easy")

    @Test
    fun v4Exercise0033() = assertDemoRenders("breathing_short")

    @Test
    fun v4Exercise0034() = assertDemoRenders("bridge")

    @Test
    fun v4Exercise0035() = assertDemoRenders("bridge-control18")

    @Test
    fun v4Exercise0036() = assertDemoRenders("bridge_pause")

    @Test
    fun v4Exercise0037() = assertDemoRenders("bridge_slow")

    @Test
    fun v4Exercise0038() = assertDemoRenders("bridgehold")

    @Test
    fun v4Exercise0039() = assertDemoRenders("bulgarian")

    @Test
    fun v4Exercise0040() = assertDemoRenders("calf")

    @Test
    fun v4Exercise0041() = assertDemoRenders("calf-control18")

    @Test
    fun v4Exercise0042() = assertDemoRenders("calf_pause")

    @Test
    fun v4Exercise0043() = assertDemoRenders("calf_slow")

    @Test
    fun v4Exercise0044() = assertDemoRenders("calfhold")

    @Test
    fun v4Exercise0045() = assertDemoRenders("calfstretch")

    @Test
    fun v4Exercise0046() = assertDemoRenders("calfstretch_easy")

    @Test
    fun v4Exercise0047() = assertDemoRenders("calfstretch_short")

    @Test
    fun v4Exercise0048() = assertDemoRenders("cardio-box-jab-upper")

    @Test
    fun v4Exercise0049() = assertDemoRenders("cardio-cross-body-climber")

    @Test
    fun v4Exercise0050() = assertDemoRenders("cardio-cross-jack")

    @Test
    fun v4Exercise0051() = assertDemoRenders("cardio-heel-flick-run")

    @Test
    fun v4Exercise0052() = assertDemoRenders("cardio-knee-hop")

    @Test
    fun v4Exercise0053() = assertDemoRenders("cardio-squat-front-punch")

    @Test
    fun v4Exercise0054() = assertDemoRenders("cardio-star-jump")

    @Test
    fun v4Exercise0055() = assertDemoRenders("cardio-stepback-thrust")

    @Test
    fun v4Exercise0056() = assertDemoRenders("cat")

    @Test
    fun v4Exercise0057() = assertDemoRenders("cat_pause")

    @Test
    fun v4Exercise0058() = assertDemoRenders("cat_slow")

    @Test
    fun v4Exercise0059() = assertDemoRenders("chair")

    @Test
    fun v4Exercise0060() = assertDemoRenders("chair_pause")

    @Test
    fun v4Exercise0061() = assertDemoRenders("chair_slow")

    @Test
    fun v4Exercise0062() = assertDemoRenders("chestopen")

    @Test
    fun v4Exercise0063() = assertDemoRenders("chestopen_easy")

    @Test
    fun v4Exercise0064() = assertDemoRenders("chestopen_short")

    @Test
    fun v4Exercise0065() = assertDemoRenders("childpose")

    @Test
    fun v4Exercise0066() = assertDemoRenders("clam")

    @Test
    fun v4Exercise0067() = assertDemoRenders("clam_pause")

    @Test
    fun v4Exercise0068() = assertDemoRenders("clam_slow")

    @Test
    fun v4Exercise0069() = assertDemoRenders("closepush")

    @Test
    fun v4Exercise0070() = assertDemoRenders("closepush_pause")

    @Test
    fun v4Exercise0071() = assertDemoRenders("closepush_slow")

    @Test
    fun v4Exercise0072() = assertDemoRenders("concentration")

    @Test
    fun v4Exercise0073() = assertDemoRenders("concentration_pause")

    @Test
    fun v4Exercise0074() = assertDemoRenders("concentration_slow")

    @Test
    fun v4Exercise0075() = assertDemoRenders("contralateral")

    @Test
    fun curlClearanceCandidateRendersOffline() = assertDemoRenders("curl")

    @Test
    fun v4Exercise0077() = assertDemoRenders("curl-control18")

    @Test
    fun v4Exercise0078() = assertDemoRenders("curl-pause19")

    @Test
    fun curlClearanceCandidateVariant1RendersOffline() = assertDemoRenders("curl_pause")

    @Test
    fun curlClearanceCandidateVariant2RendersOffline() = assertDemoRenders("curl_slow")

    @Test
    fun v4Exercise0081() = assertDemoRenders("curlhold")

    @Test
    fun v4Exercise0082() = assertDemoRenders("curlhold_easy")

    @Test
    fun v4Exercise0083() = assertDemoRenders("curlhold_short")

    @Test
    fun v4Exercise0084() = assertDemoRenders("curlup")

    @Test
    fun v4Exercise0085() = assertDemoRenders("curlup_pause")

    @Test
    fun v4Exercise0086() = assertDemoRenders("curlup_slow")

    @Test
    fun v4Exercise0087() = assertDemoRenders("dbbridge")

    @Test
    fun v4Exercise0088() = assertDemoRenders("dbbridge_pause")

    @Test
    fun v4Exercise0089() = assertDemoRenders("dbbridge_slow")

    @Test
    fun v4Exercise0090() = assertDemoRenders("dbcalf")

    @Test
    fun v4Exercise0091() = assertDemoRenders("dbcalf_pause")

    @Test
    fun v4Exercise0092() = assertDemoRenders("dbcalf_slow")

    @Test
    fun v4Exercise0093() = assertDemoRenders("dblunge")

    @Test
    fun v4Exercise0094() = assertDemoRenders("dblunge_pause")

    @Test
    fun v4Exercise0095() = assertDemoRenders("dblunge_slow")

    @Test
    fun v4Exercise0096() = assertDemoRenders("dbmarch")

    @Test
    fun v4Exercise0097() = assertDemoRenders("dbsidelunge")

    @Test
    fun v4Exercise0098() = assertDemoRenders("dbsplit")

    @Test
    fun v4Exercise0099() = assertDemoRenders("dbsplit_pause")

    @Test
    fun v4Exercise0100() = assertDemoRenders("dbsplit_slow")

    @Test
    fun v4Exercise0101() = assertDemoRenders("dbsumo")

    @Test
    fun v4Exercise0102() = assertDemoRenders("dbsumo_pause")

    @Test
    fun v4Exercise0103() = assertDemoRenders("dbsumo_slow")

    @Test
    fun curlClearanceCandidateCamera10RendersOffline() = assertDemoRenders("deadbug")

    @Test
    fun curlClearanceCandidateCamera11RendersOffline() = assertDemoRenders("deadbug-control18")

    @Test
    fun curlClearanceCandidateCamera12RendersOffline() = assertDemoRenders("deadbug_pause")

    @Test
    fun curlClearanceCandidateCamera13RendersOffline() = assertDemoRenders("deadbug_slow")

    @Test
    fun v4Exercise0108() = assertDemoRenders("decline19")

    @Test
    fun v4Exercise0109() = assertDemoRenders("diagonalraise")

    @Test
    fun v4Exercise0110() = assertDemoRenders("doublefront")

    @Test
    fun v4Exercise0111() = assertDemoRenders("doublefront_pause")

    @Test
    fun v4Exercise0112() = assertDemoRenders("doublefront_slow")

    @Test
    fun v4Exercise0113() = assertDemoRenders("elbowmob")

    @Test
    fun v4Exercise0114() = assertDemoRenders("elbowmob_pause")

    @Test
    fun v4Exercise0115() = assertDemoRenders("elbowmob_slow")

    @Test
    fun v4Exercise0116() = assertDemoRenders("elite4120-archer-pullup")

    @Test
    fun curlClearanceCandidateAudit05RendersOffline() = assertDemoRenders("elite4120-dragonflag-full")

    @Test
    fun v4Exercise0118() = assertDemoRenders("elite4120-frontlever-advanced")

    @Test
    fun v4Exercise0119() = assertDemoRenders("elite4120-ghr")

    @Test
    fun curlClearanceCandidateAudit04RendersOffline() = assertDemoRenders("elite4120-muscle-up")

    @Test
    fun v4Exercise0121() = assertDemoRenders("elite4120-pistol")

    @Test
    fun v4Exercise0122() = assertDemoRenders("elite4120-reverse-hyper")

    @Test
    fun v4Exercise0123() = assertDemoRenders("elite4120-ring-pushup")

    @Test
    fun v4Exercise0124() = assertDemoRenders("elite4120-seal-row")

    @Test
    fun v4Exercise0125() = assertDemoRenders("elite4120-trap-deadlift")

    @Test
    fun v4Exercise0126() = assertDemoRenders("elite4120-tuck-planche")

    @Test
    fun v4Exercise0127() = assertDemoRenders("elite4120-vsit")

    @Test
    fun v4Exercise0128() = assertDemoRenders("elite4120-weighted-dip")

    @Test
    fun v4Exercise0129() = assertDemoRenders("elite4120-weighted-pullup")

    @Test
    fun v4Exercise0130() = assertDemoRenders("farmerhold")

    @Test
    fun v4Exercise0131() = assertDemoRenders("farmerhold_easy")

    @Test
    fun v4Exercise0132() = assertDemoRenders("farmerhold_short")

    @Test
    fun curlClearanceCandidateGymWalkRendersOffline() = assertDemoRenders("farmerwalk")

    @Test
    fun v4Exercise0134() = assertDemoRenders("fastfeet")

    @Test
    fun catalogFinishHandsMobilityRendersOffline() = assertDemoRenders("fingers")

    @Test
    fun v4Exercise0136() = assertDemoRenders("fingers_pause")

    @Test
    fun v4Exercise0137() = assertDemoRenders("fingers_slow")

    @Test
    fun v4Exercise0138() = assertDemoRenders("forearmmob")

    @Test
    fun v4Exercise0139() = assertDemoRenders("forearmmob_pause")

    @Test
    fun v4Exercise0140() = assertDemoRenders("forearmmob_slow")

    @Test
    fun v4Exercise0141() = assertDemoRenders("front-seated-reference")

    @Test
    fun v4Exercise0142() = assertDemoRenders("frontlift")

    @Test
    fun v4Exercise0143() = assertDemoRenders("frontlift_pause")

    @Test
    fun v4Exercise0144() = assertDemoRenders("frontlift_slow")

    @Test
    fun v4Exercise0145() = assertDemoRenders("full-sideplank19")

    @Test
    fun v4Exercise0146() = assertDemoRenders("goblet")

    @Test
    fun v4Exercise0147() = assertDemoRenders("goblet-15-19")

    @Test
    fun v4Exercise0148() = assertDemoRenders("goblet-control18")

    @Test
    fun v4Exercise0149() = assertDemoRenders("goblet_pause")

    @Test
    fun v4Exercise0150() = assertDemoRenders("goblet_slow")

    @Test
    fun v4Exercise0151() = assertDemoRenders("goblethold")

    @Test
    fun v4Exercise0152() = assertDemoRenders("gym-abductc30")

    @Test
    fun v4Exercise0153() = assertDemoRenders("gym-abductc30-ecc30")

    @Test
    fun v4Exercise0154() = assertDemoRenders("gym-abductc30-hold30")

    @Test
    fun v4Exercise0155() = assertDemoRenders("gym-abmachine30")

    @Test
    fun v4Exercise0156() = assertDemoRenders("gym-abmachine30-ecc30")

    @Test
    fun v4Exercise0157() = assertDemoRenders("gym-abmachine30-hold30")

    @Test
    fun v4Exercise0158() = assertDemoRenders("gym-adduct30")

    @Test
    fun v4Exercise0159() = assertDemoRenders("gym-adduct30-ecc30")

    @Test
    fun v4Exercise0160() = assertDemoRenders("gym-adduct30-hold30")

    @Test
    fun v4Exercise0161() = assertDemoRenders("gym-adductc30")

    @Test
    fun v4Exercise0162() = assertDemoRenders("gym-adductc30-ecc30")

    @Test
    fun v4Exercise0163() = assertDemoRenders("gym-adductc30-hold30")

    @Test
    fun v4Exercise0164() = assertDemoRenders("gym-airbike30")

    @Test
    fun v4Exercise0165() = assertDemoRenders("gym-airbike30-ecc30")

    @Test
    fun v4Exercise0166() = assertDemoRenders("gym-airbike30-hold30")

    @Test
    fun v4Exercise0167() = assertDemoRenders("gym-back-bb23")

    @Test
    fun v4Exercise0168() = assertDemoRenders("gym-back-bb23-pause23")

    @Test
    fun v4Exercise0169() = assertDemoRenders("gym-back-bb23-tempo23")

    @Test
    fun v4Exercise0170() = assertDemoRenders("gym-backmachine30")

    @Test
    fun v4Exercise0171() = assertDemoRenders("gym-backmachine30-ecc30")

    @Test
    fun v4Exercise0172() = assertDemoRenders("gym-backmachine30-hold30")

    @Test
    fun v4Exercise0173() = assertDemoRenders("gym-belt30")

    @Test
    fun v4Exercise0174() = assertDemoRenders("gym-belt30-ecc30")

    @Test
    fun v4Exercise0175() = assertDemoRenders("gym-belt30-hold30")

    @Test
    fun v4Exercise0176() = assertDemoRenders("gym-bench-bb23")

    @Test
    fun v4Exercise0177() = assertDemoRenders("gym-bench-bb23-pause23")

    @Test
    fun v4Exercise0178() = assertDemoRenders("gym-bench-bb23-tempo23")

    @Test
    fun v4Exercise0179() = assertDemoRenders("gym-bike30")

    @Test
    fun v4Exercise0180() = assertDemoRenders("gym-bike30-ecc30")

    @Test
    fun v4Exercise0181() = assertDemoRenders("gym-bike30-hold30")

    @Test
    fun v4Exercise0182() = assertDemoRenders("gym-box-bb23")

    @Test
    fun v4Exercise0183() = assertDemoRenders("gym-box-bb23-pause23")

    @Test
    fun v4Exercise0184() = assertDemoRenders("gym-box-bb23-tempo23")

    @Test
    fun v4Exercise0185() = assertDemoRenders("gym-cable-curl23")

    @Test
    fun v4Exercise0186() = assertDemoRenders("gym-cable-curl23-pause23")

    @Test
    fun v4Exercise0187() = assertDemoRenders("gym-cable-curl23-tempo23")

    @Test
    fun v4Exercise0188() = assertDemoRenders("gym-cable-fly23")

    @Test
    fun v4Exercise0189() = assertDemoRenders("gym-cable-fly23-pause23")

    @Test
    fun v4Exercise0190() = assertDemoRenders("gym-cable-fly23-tempo23")

    @Test
    fun v4Exercise0191() = assertDemoRenders("gym-cable-high-fly23")

    @Test
    fun v4Exercise0192() = assertDemoRenders("gym-cable-high-fly23-pause23")

    @Test
    fun v4Exercise0193() = assertDemoRenders("gym-cable-high-fly23-tempo23")

    @Test
    fun curlClearanceCandidateStation13RendersOffline() = assertDemoRenders("gym-cable-high-row23")

    @Test
    fun v4Exercise0195() = assertDemoRenders("gym-cable-high-row23-pause23")

    @Test
    fun v4Exercise0196() = assertDemoRenders("gym-cable-high-row23-tempo23")

    @Test
    fun v4Exercise0197() = assertDemoRenders("gym-cable-lateral23")

    @Test
    fun v4Exercise0198() = assertDemoRenders("gym-cable-lateral23-pause23")

    @Test
    fun v4Exercise0199() = assertDemoRenders("gym-cable-lateral23-tempo23")

    @Test
    fun v4Exercise0200() = assertDemoRenders("gym-cable-low-fly23")

    @Test
    fun v4Exercise0201() = assertDemoRenders("gym-cable-low-fly23-pause23")

    @Test
    fun v4Exercise0202() = assertDemoRenders("gym-cable-low-fly23-tempo23")

    @Test
    fun curlClearanceCandidateStation17RendersOffline() = assertDemoRenders("gym-cable-one-row23")

    @Test
    fun curlClearanceCandidateStation18RendersOffline() = assertDemoRenders("gym-cable-one-row23-pause23")

    @Test
    fun curlClearanceCandidateStation19RendersOffline() = assertDemoRenders("gym-cable-one-row23-tempo23")

    @Test
    fun curlClearanceCandidateCamera06RendersOffline() = assertDemoRenders("gym-cable-one-tricep23")

    @Test
    fun curlClearanceCandidateCamera07RendersOffline() = assertDemoRenders("gym-cable-one-tricep23-pause23")

    @Test
    fun curlClearanceCandidateCamera08RendersOffline() = assertDemoRenders("gym-cable-one-tricep23-tempo23")

    @Test
    fun v4Exercise0209() = assertDemoRenders("gym-cable-overhead23")

    @Test
    fun v4Exercise0210() = assertDemoRenders("gym-cable-overhead23-pause23")

    @Test
    fun v4Exercise0211() = assertDemoRenders("gym-cable-overhead23-tempo23")

    @Test
    fun curlClearanceCandidateStation14RendersOffline() = assertDemoRenders("gym-cable-row23")

    @Test
    fun curlClearanceCandidateStation15RendersOffline() = assertDemoRenders("gym-cable-row23-pause23")

    @Test
    fun curlClearanceCandidateStation16RendersOffline() = assertDemoRenders("gym-cable-row23-tempo23")

    @Test
    fun v4Exercise0215() = assertDemoRenders("gym-calfdonkey30")

    @Test
    fun v4Exercise0216() = assertDemoRenders("gym-calfdonkey30-ecc30")

    @Test
    fun v4Exercise0217() = assertDemoRenders("gym-calfdonkey30-hold30")

    @Test
    fun v4Exercise0218() = assertDemoRenders("gym-calfseat30")

    @Test
    fun v4Exercise0219() = assertDemoRenders("gym-calfseat30-ecc30")

    @Test
    fun v4Exercise0220() = assertDemoRenders("gym-calfseat30-hold30")

    @Test
    fun v4Exercise0221() = assertDemoRenders("gym-chest-machine23")

    @Test
    fun v4Exercise0222() = assertDemoRenders("gym-chest-machine23-pause23")

    @Test
    fun v4Exercise0223() = assertDemoRenders("gym-chest-machine23-tempo23")

    @Test
    fun v4Exercise0224() = assertDemoRenders("gym-close-bb23")

    @Test
    fun v4Exercise0225() = assertDemoRenders("gym-close-bb23-pause23")

    @Test
    fun v4Exercise0226() = assertDemoRenders("gym-close-bb23-tempo23")

    @Test
    fun v4Exercise0227() = assertDemoRenders("gym-crunchc30")

    @Test
    fun v4Exercise0228() = assertDemoRenders("gym-crunchc30-ecc30")

    @Test
    fun v4Exercise0229() = assertDemoRenders("gym-crunchc30-hold30")

    @Test
    fun v4Exercise0230() = assertDemoRenders("gym-curl-bb23")

    @Test
    fun v4Exercise0231() = assertDemoRenders("gym-curl-bb23-pause23")

    @Test
    fun v4Exercise0232() = assertDemoRenders("gym-curl-bb23-tempo23")

    @Test
    fun v4Exercise0233() = assertDemoRenders("gym-dead-bb23")

    @Test
    fun v4Exercise0234() = assertDemoRenders("gym-dead-bb23-pause23")

    @Test
    fun v4Exercise0235() = assertDemoRenders("gym-dead-bb23-tempo23")

    @Test
    fun v4Exercise0236() = assertDemoRenders("gym-decline-bb23")

    @Test
    fun v4Exercise0237() = assertDemoRenders("gym-decline-bb23-pause23")

    @Test
    fun v4Exercise0238() = assertDemoRenders("gym-decline-bb23-tempo23")

    @Test
    fun v4Exercise0239() = assertDemoRenders("gym-dipassist30")

    @Test
    fun v4Exercise0240() = assertDemoRenders("gym-dipassist30-ecc30")

    @Test
    fun v4Exercise0241() = assertDemoRenders("gym-dipassist30-hold30")

    @Test
    fun v4Exercise0242() = assertDemoRenders("gym-elliptical30")

    @Test
    fun v4Exercise0243() = assertDemoRenders("gym-elliptical30-ecc30")

    @Test
    fun v4Exercise0244() = assertDemoRenders("gym-elliptical30-hold30")

    @Test
    fun curlClearanceCandidateStation02RendersOffline() = assertDemoRenders("gym-face-pull23")

    @Test
    fun curlClearanceCandidateStation03RendersOffline() = assertDemoRenders("gym-face-pull23-pause23")

    @Test
    fun curlClearanceCandidateStation04RendersOffline() = assertDemoRenders("gym-face-pull23-tempo23")

    @Test
    fun v4Exercise0248() = assertDemoRenders("gym-front-bb23")

    @Test
    fun v4Exercise0249() = assertDemoRenders("gym-front-bb23-pause23")

    @Test
    fun v4Exercise0250() = assertDemoRenders("gym-front-bb23-tempo23")

    @Test
    fun v4Exercise0251() = assertDemoRenders("gym-hack23")

    @Test
    fun v4Exercise0252() = assertDemoRenders("gym-hack23-pause23")

    @Test
    fun v4Exercise0253() = assertDemoRenders("gym-hack23-tempo23")

    @Test
    fun v4Exercise0254() = assertDemoRenders("gym-ham-lying23")

    @Test
    fun v4Exercise0255() = assertDemoRenders("gym-ham-lying23-pause23")

    @Test
    fun v4Exercise0256() = assertDemoRenders("gym-ham-lying23-tempo23")

    @Test
    fun v4Exercise0257() = assertDemoRenders("gym-ham-seated23")

    @Test
    fun v4Exercise0258() = assertDemoRenders("gym-ham-seated23-pause23")

    @Test
    fun v4Exercise0259() = assertDemoRenders("gym-ham-seated23-tempo23")

    @Test
    fun v4Exercise0260() = assertDemoRenders("gym-hamstanding30")

    @Test
    fun v4Exercise0261() = assertDemoRenders("gym-hamstanding30-ecc30")

    @Test
    fun v4Exercise0262() = assertDemoRenders("gym-hamstanding30-hold30")

    @Test
    fun v4Exercise0263() = assertDemoRenders("gym-highrow30")

    @Test
    fun v4Exercise0264() = assertDemoRenders("gym-highrow30-ecc30")

    @Test
    fun v4Exercise0265() = assertDemoRenders("gym-highrow30-hold30")

    @Test
    fun v4Exercise0266() = assertDemoRenders("gym-hip-machine23")

    @Test
    fun v4Exercise0267() = assertDemoRenders("gym-hip-machine23-pause23")

    @Test
    fun v4Exercise0268() = assertDemoRenders("gym-hip-machine23-tempo23")

    @Test
    fun v4Exercise0269() = assertDemoRenders("gym-hipflexc30")

    @Test
    fun v4Exercise0270() = assertDemoRenders("gym-hipflexc30-ecc30")

    @Test
    fun v4Exercise0271() = assertDemoRenders("gym-hipflexc30-hold30")

    @Test
    fun v4Exercise0272() = assertDemoRenders("gym-incline-bb23")

    @Test
    fun v4Exercise0273() = assertDemoRenders("gym-incline-bb23-pause23")

    @Test
    fun v4Exercise0274() = assertDemoRenders("gym-incline-bb23-tempo23")

    @Test
    fun v4Exercise0275() = assertDemoRenders("gym-kickc30")

    @Test
    fun v4Exercise0276() = assertDemoRenders("gym-kickc30-ecc30")

    @Test
    fun v4Exercise0277() = assertDemoRenders("gym-kickc30-hold30")

    @Test
    fun v4Exercise0278() = assertDemoRenders("gym-kickmachine30")

    @Test
    fun v4Exercise0279() = assertDemoRenders("gym-kickmachine30-ecc30")

    @Test
    fun v4Exercise0280() = assertDemoRenders("gym-kickmachine30-hold30")

    @Test
    fun v4Exercise0281() = assertDemoRenders("gym-landmine-press23")

    @Test
    fun v4Exercise0282() = assertDemoRenders("gym-landmine-press23-pause23")

    @Test
    fun v4Exercise0283() = assertDemoRenders("gym-landmine-press23-tempo23")

    @Test
    fun v4Exercise0284() = assertDemoRenders("gym-landmine-row23")

    @Test
    fun v4Exercise0285() = assertDemoRenders("gym-landmine-row23-pause23")

    @Test
    fun v4Exercise0286() = assertDemoRenders("gym-landmine-row23-tempo23")

    @Test
    fun curlClearanceCandidateStation06RendersOffline() = assertDemoRenders("gym-lat-neutral23")

    @Test
    fun curlClearanceCandidateStation07RendersOffline() = assertDemoRenders("gym-lat-neutral23-pause23")

    @Test
    fun curlClearanceCandidateStation08RendersOffline() = assertDemoRenders("gym-lat-neutral23-tempo23")

    @Test
    fun curlClearanceCandidateStation09RendersOffline() = assertDemoRenders("gym-lat-under23")

    @Test
    fun curlClearanceCandidateStation10RendersOffline() = assertDemoRenders("gym-lat-under23-pause23")

    @Test
    fun curlClearanceCandidateStation11RendersOffline() = assertDemoRenders("gym-lat-under23-tempo23")

    @Test
    fun curlClearanceCandidateStation05RendersOffline() = assertDemoRenders("gym-lat-wide23")

    @Test
    fun v4Exercise0294() = assertDemoRenders("gym-lat-wide23-pause23")

    @Test
    fun v4Exercise0295() = assertDemoRenders("gym-lat-wide23-tempo23")

    @Test
    fun v4Exercise0296() = assertDemoRenders("gym-lateralm30")

    @Test
    fun v4Exercise0297() = assertDemoRenders("gym-lateralm30-ecc30")

    @Test
    fun v4Exercise0298() = assertDemoRenders("gym-lateralm30-hold30")

    @Test
    fun v4Exercise0299() = assertDemoRenders("gym-leg-extension23")

    @Test
    fun v4Exercise0300() = assertDemoRenders("gym-leg-extension23-pause23")

    @Test
    fun v4Exercise0301() = assertDemoRenders("gym-leg-extension23-tempo23")

    @Test
    fun v4Exercise0302() = assertDemoRenders("gym-leg-press23")

    @Test
    fun v4Exercise0303() = assertDemoRenders("gym-leg-press23-pause23")

    @Test
    fun v4Exercise0304() = assertDemoRenders("gym-leg-press23-tempo23")

    @Test
    fun v4Exercise0305() = assertDemoRenders("gym-pallof23")

    @Test
    fun v4Exercise0306() = assertDemoRenders("gym-pallof23-pause23")

    @Test
    fun v4Exercise0307() = assertDemoRenders("gym-pallof23-tempo23")

    @Test
    fun v4Exercise0308() = assertDemoRenders("gym-pec-deck23")

    @Test
    fun v4Exercise0309() = assertDemoRenders("gym-pec-deck23-pause23")

    @Test
    fun v4Exercise0310() = assertDemoRenders("gym-pec-deck23-tempo23")

    @Test
    fun v4Exercise0311() = assertDemoRenders("gym-pendlay23")

    @Test
    fun v4Exercise0312() = assertDemoRenders("gym-pendlay23-pause23")

    @Test
    fun v4Exercise0313() = assertDemoRenders("gym-pendlay23-tempo23")

    @Test
    fun v4Exercise0314() = assertDemoRenders("gym-pendulum30")

    @Test
    fun v4Exercise0315() = assertDemoRenders("gym-pendulum30-ecc30")

    @Test
    fun v4Exercise0316() = assertDemoRenders("gym-pendulum30-hold30")

    @Test
    fun v4Exercise0317() = assertDemoRenders("gym-preacher-bb23")

    @Test
    fun v4Exercise0318() = assertDemoRenders("gym-preacher-bb23-pause23")

    @Test
    fun v4Exercise0319() = assertDemoRenders("gym-preacher-bb23-tempo23")

    @Test
    fun v4Exercise0320() = assertDemoRenders("gym-preacherm30")

    @Test
    fun v4Exercise0321() = assertDemoRenders("gym-preacherm30-ecc30")

    @Test
    fun v4Exercise0322() = assertDemoRenders("gym-preacherm30-hold30")

    @Test
    fun v4Exercise0323() = assertDemoRenders("gym-press-bb23")

    @Test
    fun v4Exercise0324() = assertDemoRenders("gym-press-bb23-pause23")

    @Test
    fun v4Exercise0325() = assertDemoRenders("gym-press-bb23-tempo23")

    @Test
    fun v4Exercise0326() = assertDemoRenders("gym-press-seated-bb23")

    @Test
    fun v4Exercise0327() = assertDemoRenders("gym-press-seated-bb23-pause23")

    @Test
    fun v4Exercise0328() = assertDemoRenders("gym-press-seated-bb23-tempo23")

    @Test
    fun v4Exercise0329() = assertDemoRenders("gym-press4530")

    @Test
    fun v4Exercise0330() = assertDemoRenders("gym-press4530-ecc30")

    @Test
    fun v4Exercise0331() = assertDemoRenders("gym-press4530-hold30")

    @Test
    fun v4Exercise0332() = assertDemoRenders("gym-pressincline30")

    @Test
    fun v4Exercise0333() = assertDemoRenders("gym-pressincline30-ecc30")

    @Test
    fun v4Exercise0334() = assertDemoRenders("gym-pressincline30-hold30")

    @Test
    fun v4Exercise0335() = assertDemoRenders("gym-pressone30")

    @Test
    fun v4Exercise0336() = assertDemoRenders("gym-pressone30-ecc30")

    @Test
    fun v4Exercise0337() = assertDemoRenders("gym-pressone30-hold30")

    @Test
    fun v4Exercise0338() = assertDemoRenders("gym-presssingle30")

    @Test
    fun v4Exercise0339() = assertDemoRenders("gym-presssingle30-ecc30")

    @Test
    fun v4Exercise0340() = assertDemoRenders("gym-presssingle30-hold30")

    @Test
    fun v4Exercise0341() = assertDemoRenders("gym-pullassist30")

    @Test
    fun v4Exercise0342() = assertDemoRenders("gym-pullassist30-ecc30")

    @Test
    fun v4Exercise0343() = assertDemoRenders("gym-pullassist30-hold30")

    @Test
    fun v4Exercise0344() = assertDemoRenders("gym-pulloverm30")

    @Test
    fun v4Exercise0345() = assertDemoRenders("gym-pulloverm30-ecc30")

    @Test
    fun v4Exercise0346() = assertDemoRenders("gym-pulloverm30-hold30")

    @Test
    fun curlClearanceCandidateAudit01RendersOffline() = assertDemoRenders("gym-pullthrough30")

    @Test
    fun curlClearanceCandidateAudit03RendersOffline() = assertDemoRenders("gym-pullthrough30-ecc30")

    @Test
    fun curlClearanceCandidateAudit02RendersOffline() = assertDemoRenders("gym-pullthrough30-hold30")

    @Test
    fun v4Exercise0350() = assertDemoRenders("gym-rdl-bb23")

    @Test
    fun v4Exercise0351() = assertDemoRenders("gym-rdl-bb23-pause23")

    @Test
    fun v4Exercise0352() = assertDemoRenders("gym-rdl-bb23-tempo23")

    @Test
    fun v4Exercise0353() = assertDemoRenders("gym-recumbent30")

    @Test
    fun v4Exercise0354() = assertDemoRenders("gym-recumbent30-ecc30")

    @Test
    fun v4Exercise0355() = assertDemoRenders("gym-recumbent30-hold30")

    @Test
    fun curlClearanceCandidateStation01RendersOffline() = assertDemoRenders("gym-reversedeck30")

    @Test
    fun v4Exercise0357() = assertDemoRenders("gym-reversedeck30-ecc30")

    @Test
    fun v4Exercise0358() = assertDemoRenders("gym-reversedeck30-hold30")

    @Test
    fun curlClearanceCandidateCamera03RendersOffline() = assertDemoRenders("gym-rope-tricep23")

    @Test
    fun curlClearanceCandidateCamera04RendersOffline() = assertDemoRenders("gym-rope-tricep23-pause23")

    @Test
    fun curlClearanceCandidateCamera05RendersOffline() = assertDemoRenders("gym-rope-tricep23-tempo23")

    @Test
    fun v4Exercise0362() = assertDemoRenders("gym-rotary30")

    @Test
    fun v4Exercise0363() = assertDemoRenders("gym-rotary30-ecc30")

    @Test
    fun v4Exercise0364() = assertDemoRenders("gym-rotary30-hold30")

    @Test
    fun v4Exercise0365() = assertDemoRenders("gym-row-bb23")

    @Test
    fun v4Exercise0366() = assertDemoRenders("gym-row-bb23-pause23")

    @Test
    fun v4Exercise0367() = assertDemoRenders("gym-row-bb23-tempo23")

    @Test
    fun v4Exercise0368() = assertDemoRenders("gym-row-erg23")

    @Test
    fun v4Exercise0369() = assertDemoRenders("gym-row-erg23-pause23")

    @Test
    fun v4Exercise0370() = assertDemoRenders("gym-row-erg23-tempo23")

    @Test
    fun v4Exercise0371() = assertDemoRenders("gym-row-under-bb23")

    @Test
    fun v4Exercise0372() = assertDemoRenders("gym-row-under-bb23-pause23")

    @Test
    fun v4Exercise0373() = assertDemoRenders("gym-row-under-bb23-tempo23")

    @Test
    fun v4Exercise0374() = assertDemoRenders("gym-shoulderm30")

    @Test
    fun v4Exercise0375() = assertDemoRenders("gym-shoulderm30-ecc30")

    @Test
    fun v4Exercise0376() = assertDemoRenders("gym-shoulderm30-hold30")

    @Test
    fun v4Exercise0377() = assertDemoRenders("gym-skierg30")

    @Test
    fun v4Exercise0378() = assertDemoRenders("gym-skierg30-ecc30")

    @Test
    fun v4Exercise0379() = assertDemoRenders("gym-skierg30-hold30")

    @Test
    fun v4Exercise0380() = assertDemoRenders("gym-smith-calf23")

    @Test
    fun v4Exercise0381() = assertDemoRenders("gym-smith-calf23-pause23")

    @Test
    fun v4Exercise0382() = assertDemoRenders("gym-smith-calf23-tempo23")

    @Test
    fun v4Exercise0383() = assertDemoRenders("gym-smith-squat23")

    @Test
    fun v4Exercise0384() = assertDemoRenders("gym-smith-squat23-pause23")

    @Test
    fun v4Exercise0385() = assertDemoRenders("gym-smith-squat23-tempo23")

    @Test
    fun v4Exercise0386() = assertDemoRenders("gym-smithrdl30")

    @Test
    fun v4Exercise0387() = assertDemoRenders("gym-smithrdl30-ecc30")

    @Test
    fun v4Exercise0388() = assertDemoRenders("gym-smithrdl30-hold30")

    @Test
    fun v4Exercise0389() = assertDemoRenders("gym-smithsplit30")

    @Test
    fun v4Exercise0390() = assertDemoRenders("gym-smithsplit30-ecc30")

    @Test
    fun v4Exercise0391() = assertDemoRenders("gym-smithsplit30-hold30")

    @Test
    fun curlClearanceCandidateStage04RendersOffline() = assertDemoRenders("gym-smiththrust30")

    @Test
    fun curlClearanceCandidateStage06RendersOffline() = assertDemoRenders("gym-smiththrust30-ecc30")

    @Test
    fun curlClearanceCandidateStage05RendersOffline() = assertDemoRenders("gym-smiththrust30-hold30")

    @Test
    fun curlClearanceCandidateGymMachineRendersOffline() = assertDemoRenders("gym-stepmill30")

    @Test
    fun curlClearanceCandidateStage03RendersOffline() = assertDemoRenders("gym-stepmill30-ecc30")

    @Test
    fun curlClearanceCandidateStage02RendersOffline() = assertDemoRenders("gym-stepmill30-hold30")

    @Test
    fun curlClearanceCandidateStation12RendersOffline() = assertDemoRenders("gym-straight-pull23")

    @Test
    fun v4Exercise0399() = assertDemoRenders("gym-straight-pull23-pause23")

    @Test
    fun v4Exercise0400() = assertDemoRenders("gym-straight-pull23-tempo23")

    @Test
    fun v4Exercise0401() = assertDemoRenders("gym-sumo-bb23")

    @Test
    fun v4Exercise0402() = assertDemoRenders("gym-sumo-bb23-pause23")

    @Test
    fun v4Exercise0403() = assertDemoRenders("gym-sumo-bb23-tempo23")

    @Test
    fun v4Exercise0404() = assertDemoRenders("gym-supportrow30")

    @Test
    fun v4Exercise0405() = assertDemoRenders("gym-supportrow30-ecc30")

    @Test
    fun v4Exercise0406() = assertDemoRenders("gym-supportrow30-hold30")

    @Test
    fun curlClearanceCandidateHipContact01RendersOffline() = assertDemoRenders("gym-thrust-bb23")

    @Test
    fun curlClearanceCandidateHipContact02RendersOffline() = assertDemoRenders("gym-thrust-bb23-pause23")

    @Test
    fun curlClearanceCandidateHipContact03RendersOffline() = assertDemoRenders("gym-thrust-bb23-tempo23")

    @Test
    fun curlClearanceCandidateHipContact07RendersOffline() = assertDemoRenders("gym-thrustmachine30")

    @Test
    fun curlClearanceCandidateHipContact09RendersOffline() = assertDemoRenders("gym-thrustmachine30-ecc30")

    @Test
    fun curlClearanceCandidateHipContact08RendersOffline() = assertDemoRenders("gym-thrustmachine30-hold30")

    @Test
    fun v4Exercise0413() = assertDemoRenders("gym-tibialis30")

    @Test
    fun v4Exercise0414() = assertDemoRenders("gym-tibialis30-ecc30")

    @Test
    fun v4Exercise0415() = assertDemoRenders("gym-tibialis30-hold30")

    @Test
    fun v4Exercise0416() = assertDemoRenders("gym-tricepsm30")

    @Test
    fun v4Exercise0417() = assertDemoRenders("gym-tricepsm30-ecc30")

    @Test
    fun v4Exercise0418() = assertDemoRenders("gym-tricepsm30-hold30")

    @Test
    fun v4Exercise0419() = assertDemoRenders("gym-vsquat30")

    @Test
    fun v4Exercise0420() = assertDemoRenders("gym-vsquat30-ecc30")

    @Test
    fun v4Exercise0421() = assertDemoRenders("gym-vsquat30-hold30")

    @Test
    fun v4Exercise0422() = assertDemoRenders("gym-wood-chop23")

    @Test
    fun v4Exercise0423() = assertDemoRenders("gym-wood-chop23-pause23")

    @Test
    fun v4Exercise0424() = assertDemoRenders("gym-wood-chop23-tempo23")

    @Test
    fun catalogFinishHammerGripRendersOffline() = assertDemoRenders("hammer")

    @Test
    fun v4Exercise0426() = assertDemoRenders("hammer-control18")

    @Test
    fun v4Exercise0427() = assertDemoRenders("hammer_pause")

    @Test
    fun v4Exercise0428() = assertDemoRenders("hammer_slow")

    @Test
    fun v4Exercise0429() = assertDemoRenders("hamstretch")

    @Test
    fun v4Exercise0430() = assertDemoRenders("hamstretch_easy")

    @Test
    fun v4Exercise0431() = assertDemoRenders("hamstretch_short")

    @Test
    fun v4Exercise0432() = assertDemoRenders("heel")

    @Test
    fun v4Exercise0433() = assertDemoRenders("heel_pause")

    @Test
    fun v4Exercise0434() = assertDemoRenders("heel_slow")

    @Test
    fun v4Exercise0435() = assertDemoRenders("heelcontrolled")

    @Test
    fun v4Exercise0436() = assertDemoRenders("heeltoe")

    @Test
    fun v4Exercise0437() = assertDemoRenders("heeltoe_pause")

    @Test
    fun v4Exercise0438() = assertDemoRenders("heeltoe_slow")

    @Test
    fun v4Exercise0439() = assertDemoRenders("highknees")

    @Test
    fun v4Exercise0440() = assertDemoRenders("hinge")

    @Test
    fun v4Exercise0441() = assertDemoRenders("hinge_pause")

    @Test
    fun v4Exercise0442() = assertDemoRenders("hinge_slow")

    @Test
    fun v4Exercise0443() = assertDemoRenders("hipcircle")

    @Test
    fun v4Exercise0444() = assertDemoRenders("hipcircle_easy")

    @Test
    fun v4Exercise0445() = assertDemoRenders("hipcircle_short")

    @Test
    fun v4Exercise0446() = assertDemoRenders("hipflex")

    @Test
    fun v4Exercise0447() = assertDemoRenders("hipflex_easy")

    @Test
    fun v4Exercise0448() = assertDemoRenders("hipflex_short")

    @Test
    fun v4Exercise0449() = assertDemoRenders("hipthrust")

    @Test
    fun v4Exercise0450() = assertDemoRenders("home-airplane23")

    @Test
    fun v4Exercise0451() = assertDemoRenders("home-airplane23-pause23")

    @Test
    fun v4Exercise0452() = assertDemoRenders("home-airplane23-tempo23")

    @Test
    fun v4Exercise0453() = assertDemoRenders("home-bear-return23")

    @Test
    fun v4Exercise0454() = assertDemoRenders("home-bear-return23-pause23")

    @Test
    fun v4Exercise0455() = assertDemoRenders("home-bear-return23-tempo23")

    @Test
    fun v4Exercise0456() = assertDemoRenders("home-bear-tap23")

    @Test
    fun v4Exercise0457() = assertDemoRenders("home-bear-tap23-pause23")

    @Test
    fun v4Exercise0458() = assertDemoRenders("home-bear-tap23-tempo23")

    @Test
    fun v4Exercise0459() = assertDemoRenders("home-bearreach30")

    @Test
    fun v4Exercise0460() = assertDemoRenders("home-bearreach30-ecc30")

    @Test
    fun v4Exercise0461() = assertDemoRenders("home-bearreach30-hold30")

    @Test
    fun v4Exercise0462() = assertDemoRenders("home-body-saw23")

    @Test
    fun v4Exercise0463() = assertDemoRenders("home-body-saw23-pause23")

    @Test
    fun v4Exercise0464() = assertDemoRenders("home-body-saw23-tempo23")

    @Test
    fun v4Exercise0465() = assertDemoRenders("home-bridge-long23")

    @Test
    fun v4Exercise0466() = assertDemoRenders("home-bridge-long23-pause23")

    @Test
    fun v4Exercise0467() = assertDemoRenders("home-bridge-long23-tempo23")

    @Test
    fun v4Exercise0468() = assertDemoRenders("home-bridge-walk23")

    @Test
    fun v4Exercise0469() = assertDemoRenders("home-bridge-walk23-pause23")

    @Test
    fun v4Exercise0470() = assertDemoRenders("home-bridge-walk23-tempo23")

    @Test
    fun v4Exercise0471() = assertDemoRenders("home-bridgemarch30")

    @Test
    fun v4Exercise0472() = assertDemoRenders("home-bridgemarch30-ecc30")

    @Test
    fun v4Exercise0473() = assertDemoRenders("home-bridgemarch30-hold30")

    @Test
    fun v4Exercise0474() = assertDemoRenders("home-bridgesqueeze30")

    @Test
    fun v4Exercise0475() = assertDemoRenders("home-bridgesqueeze30-ecc30")

    @Test
    fun v4Exercise0476() = assertDemoRenders("home-bridgesqueeze30-hold30")

    @Test
    fun v4Exercise0477() = assertDemoRenders("home-clean-db23")

    @Test
    fun v4Exercise0478() = assertDemoRenders("home-clean-db23-pause23")

    @Test
    fun v4Exercise0479() = assertDemoRenders("home-clean-db23-tempo23")

    @Test
    fun v4Exercise0480() = assertDemoRenders("home-cossack23")

    @Test
    fun v4Exercise0481() = assertDemoRenders("home-cossack23-pause23")

    @Test
    fun v4Exercise0482() = assertDemoRenders("home-cossack23-tempo23")

    @Test
    fun v4Exercise0483() = assertDemoRenders("home-crab23")

    @Test
    fun v4Exercise0484() = assertDemoRenders("home-crab23-pause23")

    @Test
    fun v4Exercise0485() = assertDemoRenders("home-crab23-tempo23")

    @Test
    fun v4Exercise0486() = assertDemoRenders("home-curtsy23")

    @Test
    fun v4Exercise0487() = assertDemoRenders("home-curtsy23-pause23")

    @Test
    fun v4Exercise0488() = assertDemoRenders("home-curtsy23-tempo23")

    @Test
    fun v4Exercise0489() = assertDemoRenders("home-cyclistdb30")

    @Test
    fun v4Exercise0490() = assertDemoRenders("home-cyclistdb30-ecc30")

    @Test
    fun v4Exercise0491() = assertDemoRenders("home-cyclistdb30-hold30")

    @Test
    fun v4Exercise0492() = assertDemoRenders("home-deadbugpress30")

    @Test
    fun v4Exercise0493() = assertDemoRenders("home-deadbugpress30-ecc30")

    @Test
    fun v4Exercise0494() = assertDemoRenders("home-deadbugpress30-hold30")

    @Test
    fun v4Exercise0495() = assertDemoRenders("home-diamond23")

    @Test
    fun v4Exercise0496() = assertDemoRenders("home-diamond23-pause23")

    @Test
    fun v4Exercise0497() = assertDemoRenders("home-diamond23-tempo23")

    @Test
    fun v4Exercise0498() = assertDemoRenders("home-floor-fly23")

    @Test
    fun v4Exercise0499() = assertDemoRenders("home-floor-fly23-pause23")

    @Test
    fun v4Exercise0500() = assertDemoRenders("home-floor-fly23-tempo23")

    @Test
    fun v4Exercise0501() = assertDemoRenders("home-flutter23")

    @Test
    fun v4Exercise0502() = assertDemoRenders("home-flutter23-pause23")

    @Test
    fun v4Exercise0503() = assertDemoRenders("home-flutter23-tempo23")

    @Test
    fun v4Exercise0504() = assertDemoRenders("home-frog23")

    @Test
    fun v4Exercise0505() = assertDemoRenders("home-frog23-pause23")

    @Test
    fun v4Exercise0506() = assertDemoRenders("home-frog23-tempo23")

    @Test
    fun v4Exercise0507() = assertDemoRenders("home-ham-slide-one23")

    @Test
    fun v4Exercise0508() = assertDemoRenders("home-ham-slide-one23-pause23")

    @Test
    fun v4Exercise0509() = assertDemoRenders("home-ham-slide-one23-tempo23")

    @Test
    fun v4Exercise0510() = assertDemoRenders("home-ham-slide23")

    @Test
    fun v4Exercise0511() = assertDemoRenders("home-ham-slide23-pause23")

    @Test
    fun v4Exercise0512() = assertDemoRenders("home-ham-slide23-tempo23")

    @Test
    fun v4Exercise0513() = assertDemoRenders("home-hammer-cross23")

    @Test
    fun v4Exercise0514() = assertDemoRenders("home-hammer-cross23-pause23")

    @Test
    fun v4Exercise0515() = assertDemoRenders("home-hammer-cross23-tempo23")

    @Test
    fun v4Exercise0516() = assertDemoRenders("home-handrelease23")

    @Test
    fun v4Exercise0517() = assertDemoRenders("home-handrelease23-pause23")

    @Test
    fun v4Exercise0518() = assertDemoRenders("home-handrelease23-tempo23")

    @Test
    fun v4Exercise0519() = assertDemoRenders("home-hindu23")

    @Test
    fun v4Exercise0520() = assertDemoRenders("home-hindu23-pause23")

    @Test
    fun v4Exercise0521() = assertDemoRenders("home-hindu23-tempo23")

    @Test
    fun v4Exercise0522() = assertDemoRenders("home-hip909030")

    @Test
    fun v4Exercise0523() = assertDemoRenders("home-hip909030-ecc30")

    @Test
    fun v4Exercise0524() = assertDemoRenders("home-hip909030-hold30")

    @Test
    fun v4Exercise0525() = assertDemoRenders("home-hollow-rock23")

    @Test
    fun v4Exercise0526() = assertDemoRenders("home-hollow-rock23-pause23")

    @Test
    fun v4Exercise0527() = assertDemoRenders("home-hollow-rock23-tempo23")

    @Test
    fun v4Exercise0528() = assertDemoRenders("home-hollow-tuck23")

    @Test
    fun v4Exercise0529() = assertDemoRenders("home-hollow-tuck23-pause23")

    @Test
    fun v4Exercise0530() = assertDemoRenders("home-hollow-tuck23-tempo23")

    @Test
    fun v4Exercise0531() = assertDemoRenders("home-hopforward30")

    @Test
    fun v4Exercise0532() = assertDemoRenders("home-hopforward30-ecc30")

    @Test
    fun v4Exercise0533() = assertDemoRenders("home-hopforward30-hold30")

    @Test
    fun v4Exercise0534() = assertDemoRenders("home-knee-tuck23")

    @Test
    fun v4Exercise0535() = assertDemoRenders("home-knee-tuck23-pause23")

    @Test
    fun v4Exercise0536() = assertDemoRenders("home-knee-tuck23-tempo23")

    @Test
    fun v4Exercise0537() = assertDemoRenders("home-legraise23")

    @Test
    fun v4Exercise0538() = assertDemoRenders("home-legraise23-pause23")

    @Test
    fun v4Exercise0539() = assertDemoRenders("home-legraise23-tempo23")

    @Test
    fun v4Exercise0540() = assertDemoRenders("home-lunge-front23")

    @Test
    fun v4Exercise0541() = assertDemoRenders("home-lunge-front23-pause23")

    @Test
    fun v4Exercise0542() = assertDemoRenders("home-lunge-front23-tempo23")

    @Test
    fun v4Exercise0543() = assertDemoRenders("home-lungefront30")

    @Test
    fun v4Exercise0544() = assertDemoRenders("home-lungefront30-ecc30")

    @Test
    fun v4Exercise0545() = assertDemoRenders("home-lungefront30-hold30")

    @Test
    fun v4Exercise0546() = assertDemoRenders("home-lungeoffset30")

    @Test
    fun v4Exercise0547() = assertDemoRenders("home-lungeoffset30-ecc30")

    @Test
    fun v4Exercise0548() = assertDemoRenders("home-lungeoffset30-hold30")

    @Test
    fun v4Exercise0549() = assertDemoRenders("home-pike-bench23")

    @Test
    fun v4Exercise0550() = assertDemoRenders("home-pike-bench23-pause23")

    @Test
    fun v4Exercise0551() = assertDemoRenders("home-pike-bench23-tempo23")

    @Test
    fun v4Exercise0552() = assertDemoRenders("home-pikepause30")

    @Test
    fun v4Exercise0553() = assertDemoRenders("home-pikepause30-ecc30")

    @Test
    fun v4Exercise0554() = assertDemoRenders("home-pikepause30-hold30")

    @Test
    fun v4Exercise0555() = assertDemoRenders("home-pistol-box23")

    @Test
    fun v4Exercise0556() = assertDemoRenders("home-pistol-box23-pause23")

    @Test
    fun v4Exercise0557() = assertDemoRenders("home-pistol-box23-tempo23")

    @Test
    fun v4Exercise0558() = assertDemoRenders("home-pistol-db23")

    @Test
    fun v4Exercise0559() = assertDemoRenders("home-pistol-db23-pause23")

    @Test
    fun v4Exercise0560() = assertDemoRenders("home-pistol-db23-tempo23")

    @Test
    fun v4Exercise0561() = assertDemoRenders("home-plank-toe23")

    @Test
    fun v4Exercise0562() = assertDemoRenders("home-plank-toe23-pause23")

    @Test
    fun v4Exercise0563() = assertDemoRenders("home-plank-toe23-tempo23")

    @Test
    fun v4Exercise0564() = assertDemoRenders("home-plankdrag30")

    @Test
    fun v4Exercise0565() = assertDemoRenders("home-plankdrag30-ecc30")

    @Test
    fun v4Exercise0566() = assertDemoRenders("home-plankdrag30-hold30")

    @Test
    fun v4Exercise0567() = assertDemoRenders("home-plankjack30")

    @Test
    fun v4Exercise0568() = assertDemoRenders("home-plankjack30-ecc30")

    @Test
    fun v4Exercise0569() = assertDemoRenders("home-plankjack30-hold30")

    @Test
    fun v4Exercise0570() = assertDemoRenders("home-plankstep30")

    @Test
    fun v4Exercise0571() = assertDemoRenders("home-plankstep30-ecc30")

    @Test
    fun v4Exercise0572() = assertDemoRenders("home-plankstep30-hold30")

    @Test
    fun v4Exercise0573() = assertDemoRenders("home-push-one23")

    @Test
    fun v4Exercise0574() = assertDemoRenders("home-push-one23-pause23")

    @Test
    fun v4Exercise0575() = assertDemoRenders("home-push-one23-tempo23")

    @Test
    fun v4Exercise0576() = assertDemoRenders("home-push-power23")

    @Test
    fun v4Exercise0577() = assertDemoRenders("home-push-power23-pause23")

    @Test
    fun v4Exercise0578() = assertDemoRenders("home-push-power23-tempo23")

    @Test
    fun v4Exercise0579() = assertDemoRenders("home-push-tap23")

    @Test
    fun v4Exercise0580() = assertDemoRenders("home-push-tap23-pause23")

    @Test
    fun v4Exercise0581() = assertDemoRenders("home-push-tap23-tempo23")

    @Test
    fun v4Exercise0582() = assertDemoRenders("home-pushcloseknee30")

    @Test
    fun v4Exercise0583() = assertDemoRenders("home-pushcloseknee30-ecc30")

    @Test
    fun v4Exercise0584() = assertDemoRenders("home-pushcloseknee30-hold30")

    @Test
    fun v4Exercise0585() = assertDemoRenders("home-pushwide30")

    @Test
    fun v4Exercise0586() = assertDemoRenders("home-pushwide30-ecc30")

    @Test
    fun v4Exercise0587() = assertDemoRenders("home-pushwide30-hold30")

    @Test
    fun v4Exercise0588() = assertDemoRenders("home-rack-lunge23")

    @Test
    fun v4Exercise0589() = assertDemoRenders("home-rack-lunge23-pause23")

    @Test
    fun v4Exercise0590() = assertDemoRenders("home-rack-lunge23-tempo23")

    @Test
    fun v4Exercise0591() = assertDemoRenders("home-rdlstagger30")

    @Test
    fun v4Exercise0592() = assertDemoRenders("home-rdlstagger30-ecc30")

    @Test
    fun v4Exercise0593() = assertDemoRenders("home-rdlstagger30-hold30")

    @Test
    fun v4Exercise0594() = assertDemoRenders("home-rdlsuit30")

    @Test
    fun v4Exercise0595() = assertDemoRenders("home-rdlsuit30-ecc30")

    @Test
    fun v4Exercise0596() = assertDemoRenders("home-rdlsuit30-hold30")

    @Test
    fun v4Exercise0597() = assertDemoRenders("home-renegade-knee23")

    @Test
    fun v4Exercise0598() = assertDemoRenders("home-renegade-knee23-pause23")

    @Test
    fun v4Exercise0599() = assertDemoRenders("home-renegade-knee23-tempo23")

    @Test
    fun v4Exercise0600() = assertDemoRenders("home-renegade23")

    @Test
    fun v4Exercise0601() = assertDemoRenders("home-renegade23-pause23")

    @Test
    fun v4Exercise0602() = assertDemoRenders("home-renegade23-tempo23")

    @Test
    fun v4Exercise0603() = assertDemoRenders("home-reverse-knee23")

    @Test
    fun v4Exercise0604() = assertDemoRenders("home-reverse-knee23-pause23")

    @Test
    fun v4Exercise0605() = assertDemoRenders("home-reverse-knee23-tempo23")

    @Test
    fun v4Exercise0606() = assertDemoRenders("home-reverse-plank-lift23")

    @Test
    fun v4Exercise0607() = assertDemoRenders("home-reverse-plank-lift23-pause23")

    @Test
    fun v4Exercise0608() = assertDemoRenders("home-reverse-plank-lift23-tempo23")

    @Test
    fun v4Exercise0609() = assertDemoRenders("home-reversebird30")

    @Test
    fun v4Exercise0610() = assertDemoRenders("home-reversebird30-ecc30")

    @Test
    fun v4Exercise0611() = assertDemoRenders("home-reversebird30-hold30")

    @Test
    fun v4Exercise0612() = assertDemoRenders("home-scappush30")

    @Test
    fun v4Exercise0613() = assertDemoRenders("home-scappush30-ecc30")

    @Test
    fun v4Exercise0614() = assertDemoRenders("home-scappush30-hold30")

    @Test
    fun v4Exercise0615() = assertDemoRenders("home-scissors23")

    @Test
    fun v4Exercise0616() = assertDemoRenders("home-scissors23-pause23")

    @Test
    fun v4Exercise0617() = assertDemoRenders("home-scissors23-tempo23")

    @Test
    fun v4Exercise0618() = assertDemoRenders("home-shrimp23")

    @Test
    fun v4Exercise0619() = assertDemoRenders("home-shrimp23-pause23")

    @Test
    fun v4Exercise0620() = assertDemoRenders("home-shrimp23-tempo23")

    @Test
    fun v4Exercise0621() = assertDemoRenders("home-side-knee23")

    @Test
    fun v4Exercise0622() = assertDemoRenders("home-side-knee23-pause23")

    @Test
    fun v4Exercise0623() = assertDemoRenders("home-side-knee23-tempo23")

    @Test
    fun v4Exercise0624() = assertDemoRenders("home-side-thread23")

    @Test
    fun v4Exercise0625() = assertDemoRenders("home-side-thread23-pause23")

    @Test
    fun v4Exercise0626() = assertDemoRenders("home-side-thread23-tempo23")

    @Test
    fun v4Exercise0627() = assertDemoRenders("home-sideabduct30")

    @Test
    fun v4Exercise0628() = assertDemoRenders("home-sideabduct30-ecc30")

    @Test
    fun v4Exercise0629() = assertDemoRenders("home-sideabduct30-hold30")

    @Test
    fun v4Exercise0630() = assertDemoRenders("home-sidehip30")

    @Test
    fun v4Exercise0631() = assertDemoRenders("home-sidehip30-ecc30")

    @Test
    fun v4Exercise0632() = assertDemoRenders("home-sidehip30-hold30")

    @Test
    fun v4Exercise0633() = assertDemoRenders("home-skater-squat23")

    @Test
    fun v4Exercise0634() = assertDemoRenders("home-skater-squat23-pause23")

    @Test
    fun v4Exercise0635() = assertDemoRenders("home-skater-squat23-tempo23")

    @Test
    fun v4Exercise0636() = assertDemoRenders("home-spiderman23")

    @Test
    fun v4Exercise0637() = assertDemoRenders("home-spiderman23-pause23")

    @Test
    fun v4Exercise0638() = assertDemoRenders("home-spiderman23-tempo23")

    @Test
    fun v4Exercise0639() = assertDemoRenders("home-splithigh30")

    @Test
    fun v4Exercise0640() = assertDemoRenders("home-splithigh30-ecc30")

    @Test
    fun v4Exercise0641() = assertDemoRenders("home-splithigh30-hold30")

    @Test
    fun v4Exercise0642() = assertDemoRenders("home-squat-lunge23")

    @Test
    fun v4Exercise0643() = assertDemoRenders("home-squat-lunge23-pause23")

    @Test
    fun v4Exercise0644() = assertDemoRenders("home-squat-lunge23-tempo23")

    @Test
    fun v4Exercise0645() = assertDemoRenders("home-squatheels30")

    @Test
    fun v4Exercise0646() = assertDemoRenders("home-squatheels30-ecc30")

    @Test
    fun v4Exercise0647() = assertDemoRenders("home-squatheels30-hold30")

    @Test
    fun v4Exercise0648() = assertDemoRenders("home-squatnarrow30")

    @Test
    fun v4Exercise0649() = assertDemoRenders("home-squatnarrow30-ecc30")

    @Test
    fun v4Exercise0650() = assertDemoRenders("home-squatnarrow30-hold30")

    @Test
    fun v4Exercise0651() = assertDemoRenders("home-squatpulse30")

    @Test
    fun v4Exercise0652() = assertDemoRenders("home-squatpulse30-ecc30")

    @Test
    fun v4Exercise0653() = assertDemoRenders("home-squatpulse30-hold30")

    @Test
    fun v4Exercise0654() = assertDemoRenders("home-staggered23")

    @Test
    fun v4Exercise0655() = assertDemoRenders("home-staggered23-pause23")

    @Test
    fun v4Exercise0656() = assertDemoRenders("home-staggered23-tempo23")

    @Test
    fun v4Exercise0657() = assertDemoRenders("home-step-cross23")

    @Test
    fun v4Exercise0658() = assertDemoRenders("home-step-cross23-pause23")

    @Test
    fun v4Exercise0659() = assertDemoRenders("home-step-cross23-tempo23")

    @Test
    fun v4Exercise0660() = assertDemoRenders("home-step-lateral23")

    @Test
    fun v4Exercise0661() = assertDemoRenders("home-step-lateral23-pause23")

    @Test
    fun v4Exercise0662() = assertDemoRenders("home-step-lateral23-tempo23")

    @Test
    fun v4Exercise0663() = assertDemoRenders("home-thruster-db23")

    @Test
    fun v4Exercise0664() = assertDemoRenders("home-thruster-db23-pause23")

    @Test
    fun v4Exercise0665() = assertDemoRenders("home-thruster-db23-tempo23")

    @Test
    fun v4Exercise0666() = assertDemoRenders("home-thrustsingle30")

    @Test
    fun v4Exercise0667() = assertDemoRenders("home-thrustsingle30-ecc30")

    @Test
    fun v4Exercise0668() = assertDemoRenders("home-thrustsingle30-hold30")

    @Test
    fun v4Exercise0669() = assertDemoRenders("home-vup23")

    @Test
    fun v4Exercise0670() = assertDemoRenders("home-vup23-pause23")

    @Test
    fun v4Exercise0671() = assertDemoRenders("home-vup23-tempo23")

    @Test
    fun v4Exercise0672() = assertDemoRenders("home-walking-lunge23")

    @Test
    fun v4Exercise0673() = assertDemoRenders("home-walking-lunge23-pause23")

    @Test
    fun v4Exercise0674() = assertDemoRenders("home-walking-lunge23-tempo23")

    @Test
    fun v4Exercise0675() = assertDemoRenders("home-wallangel30")

    @Test
    fun v4Exercise0676() = assertDemoRenders("home-wallangel30-ecc30")

    @Test
    fun v4Exercise0677() = assertDemoRenders("home-wallangel30-hold30")

    @Test
    fun curlClearanceCandidateVariant6RendersOffline() = assertDemoRenders("home-zottman23")

    @Test
    fun curlClearanceCandidateVariant7RendersOffline() = assertDemoRenders("home-zottman23-pause23")

    @Test
    fun curlClearanceCandidateVariant8RendersOffline() = assertDemoRenders("home-zottman23-tempo23")

    @Test
    fun v4Exercise0681() = assertDemoRenders("hs379-isobiceps")

    @Test
    fun v4Exercise0682() = assertDemoRenders("hs379-palms")

    @Test
    fun v4Exercise0683() = assertDemoRenders("hs379-scapular")

    @Test
    fun v4Exercise0684() = assertDemoRenders("hs379-shoulderset")

    @Test
    fun v4Exercise0685() = assertDemoRenders("incline")

    @Test
    fun v4Exercise0686() = assertDemoRenders("incline-control18")

    @Test
    fun v4Exercise0687() = assertDemoRenders("incline_pause")

    @Test
    fun v4Exercise0688() = assertDemoRenders("incline_slow")

    @Test
    fun v4Exercise0689() = assertDemoRenders("inclinebench")

    @Test
    fun v4Exercise0690() = assertDemoRenders("inclinebench_pause")

    @Test
    fun v4Exercise0691() = assertDemoRenders("inclinebench_slow")

    @Test
    fun v4Exercise0692() = assertDemoRenders("inclinefly")

    @Test
    fun v4Exercise0693() = assertDemoRenders("jog")

    @Test
    fun v4Exercise0694() = assertDemoRenders("jog_short")

    @Test
    fun v4Exercise0695() = assertDemoRenders("jumpjack")

    @Test
    fun v4Exercise0696() = assertDemoRenders("jumpjack_short")

    @Test
    fun v4Exercise0697() = assertDemoRenders("kickback")

    @Test
    fun v4Exercise0698() = assertDemoRenders("kickback_pause")

    @Test
    fun v4Exercise0699() = assertDemoRenders("kickback_slow")

    @Test
    fun v4Exercise0700() = assertDemoRenders("kneelingplank")

    @Test
    fun v4Exercise0701() = assertDemoRenders("kneelingplank_easy")

    @Test
    fun v4Exercise0702() = assertDemoRenders("kneelingplank_short")

    @Test
    fun v4Exercise0703() = assertDemoRenders("kneepush")

    @Test
    fun v4Exercise0704() = assertDemoRenders("kneepush-control18")

    @Test
    fun v4Exercise0705() = assertDemoRenders("kneepush_pause")

    @Test
    fun v4Exercise0706() = assertDemoRenders("kneepush_slow")

    @Test
    fun curlClearanceCandidateLeg7RendersOffline() = assertDemoRenders("lateral")

    @Test
    fun curlClearanceCandidateLeg10RendersOffline() = assertDemoRenders("lateral-pause19")

    @Test
    fun curlClearanceCandidateLeg8RendersOffline() = assertDemoRenders("lateral_pause")

    @Test
    fun curlClearanceCandidateLeg9RendersOffline() = assertDemoRenders("lateral_slow")

    @Test
    fun v4Exercise0711() = assertDemoRenders("lateralunge")

    @Test
    fun v4Exercise0712() = assertDemoRenders("lateralunge_pause")

    @Test
    fun v4Exercise0713() = assertDemoRenders("lateralunge_slow")

    @Test
    fun v4Exercise0714() = assertDemoRenders("latstretch")

    @Test
    fun v4Exercise0715() = assertDemoRenders("legextend")

    @Test
    fun v4Exercise0716() = assertDemoRenders("legextend-control18")

    @Test
    fun v4Exercise0717() = assertDemoRenders("legextend_pause")

    @Test
    fun v4Exercise0718() = assertDemoRenders("legextend_slow")

    @Test
    fun v4Exercise0719() = assertDemoRenders("linehop")

    @Test
    fun v4Exercise0720() = assertDemoRenders("linewalk")

    @Test
    fun v4Exercise0721() = assertDemoRenders("linewalk_easy")

    @Test
    fun v4Exercise0722() = assertDemoRenders("linewalk_short")

    @Test
    fun v4Exercise0723() = assertDemoRenders("lowhop")

    @Test
    fun v4Exercise0724() = assertDemoRenders("lungeknee")

    @Test
    fun v4Exercise0725() = assertDemoRenders("lyingtricep")

    @Test
    fun v4Exercise0726() = assertDemoRenders("lyingtricep_pause")

    @Test
    fun v4Exercise0727() = assertDemoRenders("lyingtricep_slow")

    @Test
    fun v4Exercise0728() = assertDemoRenders("mountain")

    @Test
    fun v4Exercise0729() = assertDemoRenders("mountain_short")

    @Test
    fun v4Exercise0730() = assertDemoRenders("neck")

    @Test
    fun v4Exercise0731() = assertDemoRenders("neck_easy")

    @Test
    fun v4Exercise0732() = assertDemoRenders("neck_short")

    @Test
    fun v4Exercise0733() = assertDemoRenders("neutral")

    @Test
    fun v4Exercise0734() = assertDemoRenders("neutral-control18")

    @Test
    fun v4Exercise0735() = assertDemoRenders("neutral_pause")

    @Test
    fun v4Exercise0736() = assertDemoRenders("neutral_slow")

    @Test
    fun v4Exercise0737() = assertDemoRenders("new46-abwheel")

    @Test
    fun v4Exercise0738() = assertDemoRenders("new46-abwheelstand")

    @Test
    fun v4Exercise0739() = assertDemoRenders("new46-adductorrock")

    @Test
    fun v4Exercise0740() = assertDemoRenders("new46-airplanefree")

    @Test
    fun v4Exercise0741() = assertDemoRenders("new46-ankleevert")

    @Test
    fun v4Exercise0742() = assertDemoRenders("new46-ankleinvert")

    @Test
    fun v4Exercise0743() = assertDemoRenders("new46-askip")

    @Test
    fun v4Exercise0744() = assertDemoRenders("new46-backrun")

    @Test
    fun v4Exercise0745() = assertDemoRenders("new46-ballham")

    @Test
    fun v4Exercise0746() = assertDemoRenders("new46-ballhip")

    @Test
    fun v4Exercise0747() = assertDemoRenders("new46-ballpike")

    @Test
    fun v4Exercise0748() = assertDemoRenders("new46-ballsqueeze")

    @Test
    fun v4Exercise0749() = assertDemoRenders("new46-balltuck")

    @Test
    fun v4Exercise0750() = assertDemoRenders("new46-bandbird")

    @Test
    fun v4Exercise0751() = assertDemoRenders("new46-bandd1")

    @Test
    fun v4Exercise0752() = assertDemoRenders("new46-bandd2")

    @Test
    fun v4Exercise0753() = assertDemoRenders("new46-banddeadbug")

    @Test
    fun v4Exercise0754() = assertDemoRenders("new46-banddiagonal")

    @Test
    fun v4Exercise0755() = assertDemoRenders("new46-bander")

    @Test
    fun v4Exercise0756() = assertDemoRenders("new46-bandir")

    @Test
    fun v4Exercise0757() = assertDemoRenders("new46-bandkick")

    @Test
    fun v4Exercise0758() = assertDemoRenders("new46-bandplantar")

    @Test
    fun v4Exercise0759() = assertDemoRenders("new46-bandpullapart")

    @Test
    fun v4Exercise0760() = assertDemoRenders("new46-bandrow")

    @Test
    fun v4Exercise0761() = assertDemoRenders("new46-benchprayer")

    @Test
    fun v4Exercise0762() = assertDemoRenders("new46-bentcalfstretch")

    @Test
    fun v4Exercise0763() = assertDemoRenders("new46-bottomclean")

    @Test
    fun v4Exercise0764() = assertDemoRenders("new46-bottompress")

    @Test
    fun v4Exercise0765() = assertDemoRenders("new46-boxjump")

    @Test
    fun v4Exercise0766() = assertDemoRenders("new46-burpee")

    @Test
    fun v4Exercise0767() = assertDemoRenders("new46-butterfly")

    @Test
    fun v4Exercise0768() = assertDemoRenders("new46-cableer90")

    @Test
    fun v4Exercise0769() = assertDemoRenders("new46-chairthoracic")

    @Test
    fun v4Exercise0770() = assertDemoRenders("new46-chinretract")

    @Test
    fun v4Exercise0771() = assertDemoRenders("new46-chinup")

    @Test
    fun v4Exercise0772() = assertDemoRenders("new46-commandopull")

    @Test
    fun v4Exercise0773() = assertDemoRenders("new46-copenhagen")

    @Test
    fun v4Exercise0774() = assertDemoRenders("new46-copenhagendyn")

    @Test
    fun v4Exercise0775() = assertDemoRenders("new46-couchstretch")

    @Test
    fun v4Exercise0776() = assertDemoRenders("new46-crosscabletri")

    @Test
    fun v4Exercise0777() = assertDemoRenders("new46-crosshop")

    @Test
    fun v4Exercise0778() = assertDemoRenders("new46-crossshoulder")

    @Test
    fun v4Exercise0779() = assertDemoRenders("new46-cubanpress")

    @Test
    fun v4Exercise0780() = assertDemoRenders("new46-cubanrotation")

    @Test
    fun v4Exercise0781() = assertDemoRenders("new46-dbpushpress")

    @Test
    fun v4Exercise0782() = assertDemoRenders("new46-dbsnatch")

    @Test
    fun v4Exercise0783() = assertDemoRenders("new46-deepshift")

    @Test
    fun v4Exercise0784() = assertDemoRenders("new46-depthjump")

    @Test
    fun v4Exercise0785() = assertDemoRenders("new46-doorpec")

    @Test
    fun v4Exercise0786() = assertDemoRenders("new46-doublepogo")

    @Test
    fun v4Exercise0787() = assertDemoRenders("new46-doublerack")

    @Test
    fun curlClearanceCandidateAudit06RendersOffline() = assertDemoRenders("new46-dragonflag")

    @Test
    fun v4Exercise0789() = assertDemoRenders("new46-droplanding")

    @Test
    fun v4Exercise0790() = assertDemoRenders("new46-faceer")

    @Test
    fun curlClearanceCandidateFigureEightGripRendersOffline() = assertDemoRenders("new46-figureeight")

    @Test
    fun v4Exercise0792() = assertDemoRenders("new46-firehydrant")

    @Test
    fun v4Exercise0793() = assertDemoRenders("new46-foampec")

    @Test
    fun v4Exercise0794() = assertDemoRenders("new46-forearmlever")

    @Test
    fun v4Exercise0795() = assertDemoRenders("new46-forwardhop")

    @Test
    fun v4Exercise0796() = assertDemoRenders("new46-frogrock")

    @Test
    fun v4Exercise0797() = assertDemoRenders("new46-goodmorning")

    @Test
    fun v4Exercise0798() = assertDemoRenders("new46-halfkneellandmine")

    @Test
    fun v4Exercise0799() = assertDemoRenders("new46-halfturkish")

    @Test
    fun v4Exercise0800() = assertDemoRenders("new46-halo")

    @Test
    fun v4Exercise0801() = assertDemoRenders("new46-hangclean")

    @Test
    fun v4Exercise0802() = assertDemoRenders("new46-hangingknee")

    @Test
    fun v4Exercise0803() = assertDemoRenders("new46-hanginglegs")

    @Test
    fun v4Exercise0804() = assertDemoRenders("new46-hangingwiper")

    @Test
    fun v4Exercise0805() = assertDemoRenders("new46-heelwalk")

    @Test
    fun v4Exercise0806() = assertDemoRenders("new46-hexagon")

    @Test
    fun v4Exercise0807() = assertDemoRenders("new46-hip9090lift")

    @Test
    fun v4Exercise0808() = assertDemoRenders("new46-hipcapsule")

    @Test
    fun v4Exercise0809() = assertDemoRenders("new46-hipcarquad")

    @Test
    fun v4Exercise0810() = assertDemoRenders("new46-hiphike")

    @Test
    fun v4Exercise0811() = assertDemoRenders("new46-ickyshuffle")

    @Test
    fun v4Exercise0812() = assertDemoRenders("new46-invertedrow")

    @Test
    fun v4Exercise0813() = assertDemoRenders("new46-jefferson")

    @Test
    fun v4Exercise0814() = assertDemoRenders("new46-jumpropealt")

    @Test
    fun v4Exercise0815() = assertDemoRenders("new46-jumpropeside")

    @Test
    fun curlClearanceCandidateAudit07RendersOffline() = assertDemoRenders("new46-kbswing")

    @Test
    fun v4Exercise0817() = assertDemoRenders("new46-kneelbandlat")

    @Test
    fun v4Exercise0818() = assertDemoRenders("new46-kneelchop")

    @Test
    fun v4Exercise0819() = assertDemoRenders("new46-kneellift")

    @Test
    fun v4Exercise0820() = assertDemoRenders("new46-laddercarioca")

    @Test
    fun v4Exercise0821() = assertDemoRenders("new46-ladderinout")

    @Test
    fun v4Exercise0822() = assertDemoRenders("new46-landminetwist")

    @Test
    fun v4Exercise0823() = assertDemoRenders("new46-lateralbandwalk")

    @Test
    fun v4Exercise0824() = assertDemoRenders("new46-lateralhurdle")

    @Test
    fun v4Exercise0825() = assertDemoRenders("new46-lsit")

    @Test
    fun v4Exercise0826() = assertDemoRenders("new46-lungerotation")

    @Test
    fun v4Exercise0827() = assertDemoRenders("new46-mbcatch")

    @Test
    fun curlClearanceCandidateCamera01RendersOffline() = assertDemoRenders("new46-mbchest")

    @Test
    fun v4Exercise0829() = assertDemoRenders("new46-mboverback")

    @Test
    fun curlClearanceCandidateCamera02RendersOffline() = assertDemoRenders("new46-mbrotation")

    @Test
    fun v4Exercise0831() = assertDemoRenders("new46-mbscoop")

    @Test
    fun v4Exercise0832() = assertDemoRenders("new46-mbslam")

    @Test
    fun v4Exercise0833() = assertDemoRenders("new46-meadowsrow")

    @Test
    fun v4Exercise0834() = assertDemoRenders("new46-mediannerve")

    @Test
    fun v4Exercise0835() = assertDemoRenders("new46-monsterwalk")

    @Test
    fun v4Exercise0836() = assertDemoRenders("new46-mountainfast")

    @Test
    fun v4Exercise0837() = assertDemoRenders("new46-nordic")

    @Test
    fun v4Exercise0838() = assertDemoRenders("new46-overheadsquat")

    @Test
    fun v4Exercise0839() = assertDemoRenders("new46-pallofwalk")

    @Test
    fun v4Exercise0840() = assertDemoRenders("new46-paralleldip")

    @Test
    fun v4Exercise0841() = assertDemoRenders("new46-pelvicclock")

    @Test
    fun v4Exercise0842() = assertDemoRenders("new46-pelvictilt")

    @Test
    fun v4Exercise0843() = assertDemoRenders("new46-peronealnerve")

    @Test
    fun v4Exercise0844() = assertDemoRenders("new46-pivotlunge")

    @Test
    fun v4Exercise0845() = assertDemoRenders("new46-pronehipcontrol")

    @Test
    fun v4Exercise0846() = assertDemoRenders("new46-pronehipir")

    @Test
    fun v4Exercise0847() = assertDemoRenders("new46-pronequad")

    @Test
    fun v4Exercise0848() = assertDemoRenders("new46-pullup")

    @Test
    fun v4Exercise0849() = assertDemoRenders("new46-pushjerk")

    @Test
    fun v4Exercise0850() = assertDemoRenders("new46-quadthoracic")

    @Test
    fun v4Exercise0851() = assertDemoRenders("new46-rackcarry")

    @Test
    fun v4Exercise0852() = assertDemoRenders("new46-resistedsprint")

    @Test
    fun v4Exercise0853() = assertDemoRenders("new46-reverseclam")

    @Test
    fun v4Exercise0854() = assertDemoRenders("new46-reversenordic")

    @Test
    fun v4Exercise0855() = assertDemoRenders("new46-ringlat")

    @Test
    fun v4Exercise0856() = assertDemoRenders("new46-ringsrotation")

    @Test
    fun v4Exercise0857() = assertDemoRenders("new46-ringturnout")

    @Test
    fun v4Exercise0858() = assertDemoRenders("new46-romanknee")

    @Test
    fun v4Exercise0859() = assertDemoRenders("new46-ropealternating")

    @Test
    fun v4Exercise0860() = assertDemoRenders("new46-ropecircles")

    @Test
    fun v4Exercise0861() = assertDemoRenders("new46-ropedouble")

    @Test
    fun v4Exercise0862() = assertDemoRenders("new46-ropeslam")

    @Test
    fun v4Exercise0863() = assertDemoRenders("new46-rotationalrow")

    @Test
    fun v4Exercise0864() = assertDemoRenders("new46-scapcar")

    @Test
    fun v4Exercise0865() = assertDemoRenders("new46-scapdip")

    @Test
    fun v4Exercise0866() = assertDemoRenders("new46-scapularhang")

    @Test
    fun v4Exercise0867() = assertDemoRenders("new46-sciaticnerve")

    @Test
    fun v4Exercise0868() = assertDemoRenders("new46-seatedhinge")

    @Test
    fun v4Exercise0869() = assertDemoRenders("new46-seatedhipir")

    @Test
    fun v4Exercise0870() = assertDemoRenders("new46-seatedpallof")

    @Test
    fun v4Exercise0871() = assertDemoRenders("new46-serratusband")

    @Test
    fun v4Exercise0872() = assertDemoRenders("new46-shouldercar")

    @Test
    fun curlClearanceCandidateStage07RendersOffline() = assertDemoRenders("new46-shuttle")

    @Test
    fun v4Exercise0874() = assertDemoRenders("new46-sideadduct")

    @Test
    fun v4Exercise0875() = assertDemoRenders("new46-sidecrow")

    @Test
    fun v4Exercise0876() = assertDemoRenders("new46-sidepallof")

    @Test
    fun v4Exercise0877() = assertDemoRenders("new46-singlepogo")

    @Test
    fun v4Exercise0878() = assertDemoRenders("new46-sissysquat")

    @Test
    fun v4Exercise0879() = assertDemoRenders("new46-sitthrough")

    @Test
    fun v4Exercise0880() = assertDemoRenders("new46-sledback")

    @Test
    fun v4Exercise0881() = assertDemoRenders("new46-sledlateral")

    @Test
    fun v4Exercise0882() = assertDemoRenders("new46-sledpush")

    @Test
    fun v4Exercise0883() = assertDemoRenders("new46-sledrope")

    @Test
    fun v4Exercise0884() = assertDemoRenders("new46-sleeper")

    @Test
    fun v4Exercise0885() = assertDemoRenders("new46-slidelateral")

    @Test
    fun v4Exercise0886() = assertDemoRenders("new46-slidereverse")

    @Test
    fun v4Exercise0887() = assertDemoRenders("new46-sliderfly")

    @Test
    fun v4Exercise0888() = assertDemoRenders("new46-soleus")

    @Test
    fun v4Exercise0889() = assertDemoRenders("new46-spanishsquat")

    @Test
    fun v4Exercise0890() = assertDemoRenders("new46-splitjump")

    @Test
    fun curlClearanceCandidateStage09RendersOffline() = assertDemoRenders("new46-sprintbrake")

    @Test
    fun v4Exercise0892() = assertDemoRenders("new46-stepdown")

    @Test
    fun v4Exercise0893() = assertDemoRenders("new46-stickextension")

    @Test
    fun v4Exercise0894() = assertDemoRenders("new46-stirpot")

    @Test
    fun v4Exercise0895() = assertDemoRenders("new46-suitcasecarry")

    @Test
    fun v4Exercise0896() = assertDemoRenders("new46-supinebandmarch")

    @Test
    fun v4Exercise0897() = assertDemoRenders("new46-supineshoulderir")

    @Test
    fun curlClearanceCandidateStage08RendersOffline() = assertDemoRenders("new46-tdrill")

    @Test
    fun v4Exercise0899() = assertDemoRenders("new46-tendonglides")

    @Test
    fun v4Exercise0900() = assertDemoRenders("new46-thoracicroller")

    @Test
    fun v4Exercise0901() = assertDemoRenders("new46-thumbopposition")

    @Test
    fun v4Exercise0902() = assertDemoRenders("new46-tke")

    @Test
    fun v4Exercise0903() = assertDemoRenders("new46-toewalk")

    @Test
    fun v4Exercise0904() = assertDemoRenders("new46-tricepsstretch")

    @Test
    fun v4Exercise0905() = assertDemoRenders("new46-trxcurl")

    @Test
    fun v4Exercise0906() = assertDemoRenders("new46-trxfly")

    @Test
    fun v4Exercise0907() = assertDemoRenders("new46-trxhighrow")

    @Test
    fun v4Exercise0908() = assertDemoRenders("new46-trxpike")

    @Test
    fun v4Exercise0909() = assertDemoRenders("new46-trxpress")

    @Test
    fun v4Exercise0910() = assertDemoRenders("new46-trxsplit")

    @Test
    fun v4Exercise0911() = assertDemoRenders("new46-trxsquat")

    @Test
    fun v4Exercise0912() = assertDemoRenders("new46-trxtriceps")

    @Test
    fun v4Exercise0913() = assertDemoRenders("new46-trxtuck")

    @Test
    fun v4Exercise0914() = assertDemoRenders("new46-trxy")

    @Test
    fun v4Exercise0915() = assertDemoRenders("new46-tucklever")

    @Test
    fun v4Exercise0916() = assertDemoRenders("new46-turkish")

    @Test
    fun v4Exercise0917() = assertDemoRenders("new46-turnjump")

    @Test
    fun v4Exercise0918() = assertDemoRenders("new46-ulnarnerve")

    @Test
    fun v4Exercise0919() = assertDemoRenders("new46-waitercarry")

    @Test
    fun v4Exercise0920() = assertDemoRenders("new46-wallhspu")

    @Test
    fun v4Exercise0921() = assertDemoRenders("new46-walltibia")

    @Test
    fun v4Exercise0922() = assertDemoRenders("new46-windmill")

    @Test
    fun v4Exercise0923() = assertDemoRenders("new46-wristcurl")

    @Test
    fun v4Exercise0924() = assertDemoRenders("new46-wristdeviation")

    @Test
    fun v4Exercise0925() = assertDemoRenders("new46-wristexte")

    @Test
    fun v4Exercise0926() = assertDemoRenders("new46-wristrock")

    @Test
    fun v4Exercise0927() = assertDemoRenders("new46-zercher")

    @Test
    fun v4Exercise0928() = assertDemoRenders("new46-zpress")

    @Test
    fun v4Exercise0929() = assertDemoRenders("overhead-15-19")

    @Test
    fun v4Exercise0930() = assertDemoRenders("overheadpress")

    @Test
    fun v4Exercise0931() = assertDemoRenders("overheadpress-control18")

    @Test
    fun v4Exercise0932() = assertDemoRenders("overheadpress_pause")

    @Test
    fun v4Exercise0933() = assertDemoRenders("overheadpress_slow")

    @Test
    fun v4Exercise0934() = assertDemoRenders("pau-altpress")

    @Test
    fun v4Exercise0935() = assertDemoRenders("pau-armcircle-b")

    @Test
    fun v4Exercise0936() = assertDemoRenders("pau-armcircle-f")

    @Test
    fun v4Exercise0937() = assertDemoRenders("pau-armcurl")

    @Test
    fun v4Exercise0938() = assertDemoRenders("pau-armfly")

    @Test
    fun v4Exercise0939() = assertDemoRenders("pau-armpulses")

    @Test
    fun v4Exercise0940() = assertDemoRenders("pau-armraise")

    @Test
    fun v4Exercise0941() = assertDemoRenders("pau-armsback")

    @Test
    fun v4Exercise0942() = assertDemoRenders("pau-armupdown")

    @Test
    fun v4Exercise0943() = assertDemoRenders("pau-armworld")

    @Test
    fun v4Exercise0944() = assertDemoRenders("pau-arnold")

    @Test
    fun curlClearanceCandidateComboRendersOffline() = assertDemoRenders("pau-curlcombo")

    @Test
    fun v4Exercise0946() = assertDemoRenders("pau-kickback")

    @Test
    fun v4Exercise0947() = assertDemoRenders("pau-lateralcurl")

    @Test
    fun v4Exercise0948() = assertDemoRenders("pau-overtriceps")

    @Test
    fun v4Exercise0949() = assertDemoRenders("pau-plankup")

    @Test
    fun v4Exercise0950() = assertDemoRenders("pau-presscombo")

    @Test
    fun v4Exercise0951() = assertDemoRenders("pau-pushchild")

    @Test
    fun v4Exercise0952() = assertDemoRenders("pau-raisecombo")

    @Test
    fun v4Exercise0953() = assertDemoRenders("pau-standingfly")

    @Test
    fun v4Exercise0954() = assertDemoRenders("pike19")

    @Test
    fun catalogFinishCoreRendersOffline() = assertDemoRenders("plank")

    @Test
    fun v4Exercise0956() = assertDemoRenders("plank_easy")

    @Test
    fun v4Exercise0957() = assertDemoRenders("plank_short")

    @Test
    fun v4Exercise0958() = assertDemoRenders("plankreach19")

    @Test
    fun v4Exercise0959() = assertDemoRenders("press")

    @Test
    fun v4Exercise0960() = assertDemoRenders("press-control18")

    @Test
    fun v4Exercise0961() = assertDemoRenders("press_pause")

    @Test
    fun v4Exercise0962() = assertDemoRenders("press_slow")

    @Test
    fun v4Exercise0963() = assertDemoRenders("prone")

    @Test
    fun v4Exercise0964() = assertDemoRenders("prone_pause")

    @Test
    fun v4Exercise0965() = assertDemoRenders("prone_slow")

    @Test
    fun v4Exercise0966() = assertDemoRenders("pullover")

    @Test
    fun v4Exercise0967() = assertDemoRenders("pullover_pause")

    @Test
    fun v4Exercise0968() = assertDemoRenders("pullover_slow")

    @Test
    fun v4Exercise0969() = assertDemoRenders("pushup")

    @Test
    fun v4Exercise0970() = assertDemoRenders("pushup-control19")

    @Test
    fun v4Exercise0971() = assertDemoRenders("pushup_pause")

    @Test
    fun v4Exercise0972() = assertDemoRenders("pushup_slow")

    @Test
    fun curlClearanceCandidateLeg1RendersOffline() = assertDemoRenders("rdl")

    @Test
    fun v4Exercise0974() = assertDemoRenders("rdl-control18")

    @Test
    fun curlClearanceCandidateLeg2RendersOffline() = assertDemoRenders("rdl_pause")

    @Test
    fun curlClearanceCandidateLeg3RendersOffline() = assertDemoRenders("rdl_slow")

    @Test
    fun v4Exercise0977() = assertDemoRenders("reverse")

    @Test
    fun v4Exercise0978() = assertDemoRenders("reverse_pause")

    @Test
    fun v4Exercise0979() = assertDemoRenders("reverse_slow")

    @Test
    fun v4Exercise0980() = assertDemoRenders("reversecrunch")

    @Test
    fun v4Exercise0981() = assertDemoRenders("reversecrunch_pause")

    @Test
    fun v4Exercise0982() = assertDemoRenders("reversecrunch_slow")

    @Test
    fun curlClearanceCandidateVariant3RendersOffline() = assertDemoRenders("reversecurl")

    @Test
    fun curlClearanceCandidateVariant4RendersOffline() = assertDemoRenders("reversecurl_pause")

    @Test
    fun curlClearanceCandidateVariant5RendersOffline() = assertDemoRenders("reversecurl_slow")

    @Test
    fun v4Exercise0986() = assertDemoRenders("reversefly")

    @Test
    fun v4Exercise0987() = assertDemoRenders("reversefly_pause")

    @Test
    fun v4Exercise0988() = assertDemoRenders("reversefly_slow")

    @Test
    fun v4Exercise0989() = assertDemoRenders("reverselunge")

    @Test
    fun v4Exercise0990() = assertDemoRenders("reverselunge_pause")

    @Test
    fun v4Exercise0991() = assertDemoRenders("reverselunge_slow")

    @Test
    fun v4Exercise0992() = assertDemoRenders("rope")

    @Test
    fun v4Exercise0993() = assertDemoRenders("rope_short")

    @Test
    fun v4Exercise0994() = assertDemoRenders("row")

    @Test
    fun v4Exercise0995() = assertDemoRenders("row-15-19")

    @Test
    fun v4Exercise0996() = assertDemoRenders("row-control18")

    @Test
    fun v4Exercise0997() = assertDemoRenders("row_pause")

    @Test
    fun v4Exercise0998() = assertDemoRenders("row_slow")

    @Test
    fun v4Exercise0999() = assertDemoRenders("rowhold")

    @Test
    fun v4Exercise1000() = assertDemoRenders("scapular")

    @Test
    fun v4Exercise1001() = assertDemoRenders("scapular_pause")

    @Test
    fun v4Exercise1002() = assertDemoRenders("scapular_slow")

    @Test
    fun v4Exercise1003() = assertDemoRenders("seatedcalf")

    @Test
    fun v4Exercise1004() = assertDemoRenders("seatedcalf_pause")

    @Test
    fun v4Exercise1005() = assertDemoRenders("seatedcalf_slow")

    @Test
    fun v4Exercise1006() = assertDemoRenders("seatedcurl")

    @Test
    fun v4Exercise1007() = assertDemoRenders("seatedcurl_pause")

    @Test
    fun v4Exercise1008() = assertDemoRenders("seatedcurl_slow")

    @Test
    fun v4Exercise1009() = assertDemoRenders("seatedfly")

    @Test
    fun v4Exercise1010() = assertDemoRenders("seatedfly_pause")

    @Test
    fun v4Exercise1011() = assertDemoRenders("seatedfly_slow")

    @Test
    fun v4Exercise1012() = assertDemoRenders("seatedheel")

    @Test
    fun v4Exercise1013() = assertDemoRenders("seatedheel_pause")

    @Test
    fun v4Exercise1014() = assertDemoRenders("seatedheel_slow")

    @Test
    fun v4Exercise1015() = assertDemoRenders("seatedhip")

    @Test
    fun v4Exercise1016() = assertDemoRenders("seatedhip_pause")

    @Test
    fun v4Exercise1017() = assertDemoRenders("seatedhip_slow")

    @Test
    fun curlClearanceCandidateLeg12RendersOffline() = assertDemoRenders("seatedlateral")

    @Test
    fun curlClearanceCandidateLeg13RendersOffline() = assertDemoRenders("seatedlateral_pause")

    @Test
    fun curlClearanceCandidateLeg14RendersOffline() = assertDemoRenders("seatedlateral_slow")

    @Test
    fun v4Exercise1021() = assertDemoRenders("seatedpress")

    @Test
    fun v4Exercise1022() = assertDemoRenders("seatedpress_pause")

    @Test
    fun v4Exercise1023() = assertDemoRenders("seatedpress_slow")

    @Test
    fun v4Exercise1024() = assertDemoRenders("seatedpunch")

    @Test
    fun v4Exercise1025() = assertDemoRenders("seatedreach")

    @Test
    fun v4Exercise1026() = assertDemoRenders("seatedreach_pause")

    @Test
    fun v4Exercise1027() = assertDemoRenders("seatedreach_slow")

    @Test
    fun v4Exercise1028() = assertDemoRenders("seatedside")

    @Test
    fun v4Exercise1029() = assertDemoRenders("seatedside_pause")

    @Test
    fun v4Exercise1030() = assertDemoRenders("seatedside_slow")

    @Test
    fun v4Exercise1031() = assertDemoRenders("seatedturn")

    @Test
    fun v4Exercise1032() = assertDemoRenders("seatedturn_pause")

    @Test
    fun v4Exercise1033() = assertDemoRenders("seatedturn_slow")

    @Test
    fun v4Exercise1034() = assertDemoRenders("shadowcombo")

    @Test
    fun v4Exercise1035() = assertDemoRenders("shadowcombo_short")

    @Test
    fun v4Exercise1036() = assertDemoRenders("shoulder")

    @Test
    fun v4Exercise1037() = assertDemoRenders("shoulder_easy")

    @Test
    fun v4Exercise1038() = assertDemoRenders("shoulder_short")

    @Test
    fun v4Exercise1039() = assertDemoRenders("shouldertap")

    @Test
    fun v4Exercise1040() = assertDemoRenders("shouldertap_pause")

    @Test
    fun v4Exercise1041() = assertDemoRenders("shouldertap_slow")

    @Test
    fun v4Exercise1042() = assertDemoRenders("shuffle")

    @Test
    fun v4Exercise1043() = assertDemoRenders("shuffle-touch19")

    @Test
    fun v4Exercise1044() = assertDemoRenders("sidebendstand")

    @Test
    fun v4Exercise1045() = assertDemoRenders("sideleg")

    @Test
    fun v4Exercise1046() = assertDemoRenders("sideleg_pause")

    @Test
    fun v4Exercise1047() = assertDemoRenders("sideleg_slow")

    @Test
    fun v4Exercise1048() = assertDemoRenders("sideplank")

    @Test
    fun v4Exercise1049() = assertDemoRenders("sideplank-lift19")

    @Test
    fun v4Exercise1050() = assertDemoRenders("sideplank_easy")

    @Test
    fun v4Exercise1051() = assertDemoRenders("sideplank_short")

    @Test
    fun v4Exercise1052() = assertDemoRenders("single-rdl19")

    @Test
    fun v4Exercise1053() = assertDemoRenders("single-squat19")

    @Test
    fun v4Exercise1054() = assertDemoRenders("singlebridge")

    @Test
    fun v4Exercise1055() = assertDemoRenders("singlebridge-pause19")

    @Test
    fun v4Exercise1056() = assertDemoRenders("singlebridge_pause")

    @Test
    fun v4Exercise1057() = assertDemoRenders("singlebridge_slow")

    @Test
    fun v4Exercise1058() = assertDemoRenders("singlecalf")

    @Test
    fun v4Exercise1059() = assertDemoRenders("singlecalf-pause19")

    @Test
    fun v4Exercise1060() = assertDemoRenders("singlecalf_pause")

    @Test
    fun v4Exercise1061() = assertDemoRenders("singlecalf_slow")

    @Test
    fun v4Exercise1062() = assertDemoRenders("singlefront")

    @Test
    fun v4Exercise1063() = assertDemoRenders("singlehinge")

    @Test
    fun v4Exercise1064() = assertDemoRenders("singlehinge-free19")

    @Test
    fun v4Exercise1065() = assertDemoRenders("singlehinge_pause")

    @Test
    fun v4Exercise1066() = assertDemoRenders("singlehinge_slow")

    @Test
    fun curlClearanceCandidateLeg11RendersOffline() = assertDemoRenders("singlelateral")

    @Test
    fun v4Exercise1068() = assertDemoRenders("singleoverhead")

    @Test
    fun catalogFinishUnilateralGripRendersOffline() = assertDemoRenders("singlepress")

    @Test
    fun v4Exercise1070() = assertDemoRenders("singletricep")

    @Test
    fun v4Exercise1071() = assertDemoRenders("skater-stick19")

    @Test
    fun v4Exercise1072() = assertDemoRenders("skaterhop")

    @Test
    fun v4Exercise1073() = assertDemoRenders("split")

    @Test
    fun v4Exercise1074() = assertDemoRenders("split-15-19")

    @Test
    fun v4Exercise1075() = assertDemoRenders("split-control18")

    @Test
    fun v4Exercise1076() = assertDemoRenders("split_pause")

    @Test
    fun v4Exercise1077() = assertDemoRenders("split_slow")

    @Test
    fun v4Exercise1078() = assertDemoRenders("splitpause")

    @Test
    fun curlClearanceCandidateGymBodyweightRendersOffline() = assertDemoRenders("squat")

    @Test
    fun v4Exercise1080() = assertDemoRenders("squat-15-19")

    @Test
    fun v4Exercise1081() = assertDemoRenders("squat-control18")

    @Test
    fun v4Exercise1082() = assertDemoRenders("squat_pause")

    @Test
    fun v4Exercise1083() = assertDemoRenders("squat_slow")

    @Test
    fun v4Exercise1084() = assertDemoRenders("squathold")

    @Test
    fun v4Exercise1085() = assertDemoRenders("squatjump")

    @Test
    fun v4Exercise1086() = assertDemoRenders("squatstep")

    @Test
    fun v4Exercise1087() = assertDemoRenders("squatstep_short")

    @Test
    fun v4Exercise1088() = assertDemoRenders("squeezepress")

    @Test
    fun v4Exercise1089() = assertDemoRenders("squeezepress_pause")

    @Test
    fun v4Exercise1090() = assertDemoRenders("squeezepress_slow")

    @Test
    fun v4Exercise1091() = assertDemoRenders("standingabduct")

    @Test
    fun v4Exercise1092() = assertDemoRenders("standingabduct-control18")

    @Test
    fun v4Exercise1093() = assertDemoRenders("standingabduct_pause")

    @Test
    fun v4Exercise1094() = assertDemoRenders("standingabduct_slow")

    @Test
    fun v4Exercise1095() = assertDemoRenders("standingcore")

    @Test
    fun v4Exercise1096() = assertDemoRenders("standingcore_pause")

    @Test
    fun v4Exercise1097() = assertDemoRenders("standingcore_slow")

    @Test
    fun v4Exercise1098() = assertDemoRenders("standingcurl")

    @Test
    fun v4Exercise1099() = assertDemoRenders("standingcurl_pause")

    @Test
    fun v4Exercise1100() = assertDemoRenders("standingcurl_slow")

    @Test
    fun v4Exercise1101() = assertDemoRenders("standingextend")

    @Test
    fun v4Exercise1102() = assertDemoRenders("standingextend_pause")

    @Test
    fun v4Exercise1103() = assertDemoRenders("standingextend_slow")

    @Test
    fun v4Exercise1104() = assertDemoRenders("stepup")

    @Test
    fun v4Exercise1105() = assertDemoRenders("stepup_pause")

    @Test
    fun v4Exercise1106() = assertDemoRenders("stepup_slow")

    @Test
    fun v4Exercise1107() = assertDemoRenders("suitcase")

    @Test
    fun v4Exercise1108() = assertDemoRenders("suitcase_easy")

    @Test
    fun v4Exercise1109() = assertDemoRenders("suitcase_short")

    @Test
    fun v4Exercise1110() = assertDemoRenders("suitdead")

    @Test
    fun v4Exercise1111() = assertDemoRenders("suitdead_pause")

    @Test
    fun v4Exercise1112() = assertDemoRenders("suitdead_slow")

    @Test
    fun v4Exercise1113() = assertDemoRenders("sumo")

    @Test
    fun v4Exercise1114() = assertDemoRenders("sumo_pause")

    @Test
    fun v4Exercise1115() = assertDemoRenders("sumo_slow")

    @Test
    fun v4Exercise1116() = assertDemoRenders("sumodead")

    @Test
    fun v4Exercise1117() = assertDemoRenders("sumodead_pause")

    @Test
    fun v4Exercise1118() = assertDemoRenders("sumodead_slow")

    @Test
    fun v4Exercise1119() = assertDemoRenders("supinearms")

    @Test
    fun v4Exercise1120() = assertDemoRenders("supinearms_pause")

    @Test
    fun v4Exercise1121() = assertDemoRenders("supinearms_slow")

    @Test
    fun v4Exercise1122() = assertDemoRenders("tandem")

    @Test
    fun v4Exercise1123() = assertDemoRenders("tandem_easy")

    @Test
    fun v4Exercise1124() = assertDemoRenders("tandem_short")

    @Test
    fun v4Exercise1125() = assertDemoRenders("thoracic")

    @Test
    fun v4Exercise1126() = assertDemoRenders("thoracic_pause")

    @Test
    fun v4Exercise1127() = assertDemoRenders("thoracic_slow")

    @Test
    fun v4Exercise1128() = assertDemoRenders("toelift")

    @Test
    fun v4Exercise1129() = assertDemoRenders("toelift_pause")

    @Test
    fun v4Exercise1130() = assertDemoRenders("toelift_slow")

    @Test
    fun v4Exercise1131() = assertDemoRenders("towelrow")

    @Test
    fun v4Exercise1132() = assertDemoRenders("towelrow_easy")

    @Test
    fun v4Exercise1133() = assertDemoRenders("towelrow_short")

    @Test
    fun v4Exercise1134() = assertDemoRenders("tricep")

    @Test
    fun v4Exercise1135() = assertDemoRenders("tricep_pause")

    @Test
    fun v4Exercise1136() = assertDemoRenders("tricep_slow")

    @Test
    fun v4Exercise1137() = assertDemoRenders("w-t19")

    @Test
    fun v4Exercise1138() = assertDemoRenders("wall")

    @Test
    fun v4Exercise1139() = assertDemoRenders("wall_pause")

    @Test
    fun v4Exercise1140() = assertDemoRenders("wall_slow")

    @Test
    fun v4Exercise1141() = assertDemoRenders("wallcalf")

    @Test
    fun v4Exercise1142() = assertDemoRenders("wallcalf_pause")

    @Test
    fun v4Exercise1143() = assertDemoRenders("wallcalf_slow")

    @Test
    fun v4Exercise1144() = assertDemoRenders("wallplank")

    @Test
    fun v4Exercise1145() = assertDemoRenders("wallplank_easy")

    @Test
    fun v4Exercise1146() = assertDemoRenders("wallplank_short")

    @Test
    fun v4Exercise1147() = assertDemoRenders("wallsit")

    @Test
    fun v4Exercise1148() = assertDemoRenders("wallsit_easy")

    @Test
    fun v4Exercise1149() = assertDemoRenders("wallsit_short")

    @Test
    fun v4Exercise1150() = assertDemoRenders("wallslide")

    @Test
    fun v4Exercise1151() = assertDemoRenders("wallslide_pause")

    @Test
    fun v4Exercise1152() = assertDemoRenders("wallslide_slow")

    @Test
    fun v4Exercise1153() = assertDemoRenders("wrist")

    @Test
    fun v4Exercise1154() = assertDemoRenders("wrist_easy")

    @Test
    fun v4Exercise1155() = assertDemoRenders("wrist_short")

    @Test
    fun v4Exercise1156() = assertDemoRenders("wristmob")

    @Test
    fun v4Exercise1157() = assertDemoRenders("wristmob_pause")

    @Test
    fun v4Exercise1158() = assertDemoRenders("wristmob_slow")

    @Test
    fun v4Exercise1159() = assertDemoRenders("y-t-w19")

    @Test
    fun curlClearanceCandidateGymCurlRendersOffline() = assertDemoRenders("curl")

    @Test
    fun curlClearanceCandidateStage01RendersOffline() = assertDemoRenders("gym-stepmill30")

    @Test
    fun curlClearanceCandidateCamera09RendersOffline() = assertDemoRenders("altfloorpress")

    @Test
    fun curlClearanceCandidateHipContact04RendersOffline() = assertDemoRenders("gym-smiththrust30")

    @Test
    fun curlClearanceCandidateHipContact05RendersOffline() = assertDemoRenders("gym-smiththrust30-hold30")

    @Test
    fun curlClearanceCandidateHipContact06RendersOffline() = assertDemoRenders("gym-smiththrust30-ecc30")

    @Test
    fun catalogFinishSquatRendersOffline() = assertDemoRenders("squat")

    @Test
    fun catalogFinishFloorPressRendersOffline() = assertDemoRenders("altfloorpress")

    @Test
    fun catalogFinishCableRendersOffline() = assertDemoRenders("gym-cable-high-row23")

    @Test
    fun retiredExercisesRemainReadableWithoutOldGlb() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val catalog = NativeStore(context).catalog
        val index = context.assets.open("legacy-history-index.json").bufferedReader().use { JSONObject(it.readText()) }
        val history = index.keys().asSequence().toList()
        var count = 0
        for (key in history) {
            val row = index.getJSONObject(key)
            if (!row.optBoolean("retiredCardio") && !row.optBoolean("retiredV4")) continue
            val id = row.getString("id")
            assertTrue("Historical record remains readable: $id", catalog.byId.containsKey(id))
            assertTrue("Historical record not selectable: $id", catalog.exercises.none { it.id == id })
            assertEquals("Old GLB must be absent: $id", null, MonarcaDemoAssets.find(context, id))
            count++
        }
        assertEquals(62, count)
    }

    private fun assertDemoRenders(id: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = NativeStore(context)
        assertTrue("Exact visible exercise: $id", store.catalog.exercises.any { it.id == id })
        val entry = checkNotNull(MonarcaDemoAssets.find(context, id))
        assertEquals("Exact V4 asset", "v4-$id.json", entry.file)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val ui = NativeUi(store)
                activity.setContent {
                    HunterTheme(store) {
                        CompositionLocalProvider(LocalMonarchMotion provides MonarchMotionSettings(false, false, false, {})) {
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                                ExerciseDetail(ui, id)
                            }
                        }
                    }
                }
            }
            fun js(expression: String): String? {
                val done = CountDownLatch(1)
                val result = AtomicReference<String?>()
                scenario.onActivity { activity ->
                    val web = activity.window.decorView.findViewWithTag<WebView>(MonarcaDemoAssets.VIEW_TAG)
                    if (web == null) done.countDown() else web.evaluateJavascript(expression) {
                        result.set(it); done.countDown()
                    }
                }
                return if (done.await(3, TimeUnit.SECONDS)) result.get() else null
            }
            fun waitFor(ms: Long, condition: () -> Boolean): Boolean {
                val deadline = SystemClock.elapsedRealtime() + ms
                do {
                    if (condition()) return true
                    SystemClock.sleep(100)
                } while (SystemClock.elapsedRealtime() < deadline)
                return false
            }
            val quotedId = JSONObject.quote(id)
            val file = JSONObject.quote(entry.file)
            val clip = JSONObject.quote(entry.clip)
            assertTrue("V4 model and exact route did not load: $id", waitFor(25_000) {
                js("""
                   (()=>{const d=document.documentElement.dataset,p=new URLSearchParams(location.search),c=document.querySelector('canvas');
                   return document.title==='monarca-ready' &&
                     d.catalogAvatar==='v4' && d.assetId===$quotedId && d.circle==='on' &&
                     Number(d.duration)>0 && p.get('file')===$file && p.get('clip')===$clip &&
                     p.get('angle')==='${entry.initialAngle}' && c!=null && c.width>0 && c.height>0;})()
                """.trimIndent()) == "true"
            })
            assertEquals("Control and framebuffer", "true", js("""
                (()=>{const c=document.querySelector('canvas'),gl=c.getContext('webgl2');
                  if(!gl||gl.isContextLost())return false;
                  window.__v4Frame=null;window.monarcaSetControls({playing:false,progress:.37});
                  requestAnimationFrame(()=>{const w=gl.drawingBufferWidth,h=gl.drawingBufferHeight;
                    const p=new Uint8Array(w*h*4);gl.readPixels(0,0,w,h,gl.RGBA,gl.UNSIGNED_BYTE,p);
                    const colors=new Set();for(let i=0;i<p.length;i+=16)colors.add(((p[i]&240)<<8)|((p[i+1]&240)<<4)|(p[i+2]&240));
                    window.__v4Frame=colors.size>12 && gl.getError()===gl.NO_ERROR &&
                      Math.abs(Number(document.documentElement.dataset.progress)-.37)<.025;
                  });return true;})()
            """.trimIndent()))
            assertTrue("No actual V4 pixels or progress: $id", waitFor(6000) { js("window.__v4Frame") == "true" })
        }
    }
}
