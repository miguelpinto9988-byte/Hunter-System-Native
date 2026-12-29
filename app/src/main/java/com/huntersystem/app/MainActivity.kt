package com.huntersystem.app

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.compose.animation.core.*
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.ByteArrayOutputStream

class MainActivity:ComponentActivity(){
 private var ui:NativeUi?=null
 private var dailyForeground by mutableStateOf<String?>(null)
 private var pendingWindows:Bundle?=null
 private val createBackup=registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")){uri->if(uri!=null)lifecycleScope.launch{runCatching{withContext(Dispatchers.IO){contentResolver.openOutputStream(uri,"wt")!!.use{it.write(ui!!.store.export().toByteArray())}}}.onSuccess{toast("Copia guardada")}.onFailure{toast("No se pudo exportar: ${it.message}")}}}
 private val openBackup=registerForActivityResult(ActivityResultContracts.OpenDocument()){uri->if(uri!=null)lifecycleScope.launch{runCatching{withContext(Dispatchers.IO){contentResolver.openInputStream(uri)!!.use{JSONObject(readBounded(it,40*1024*1024).toString(Charsets.UTF_8))}.let{ui!!.store.validateBackup(it)}}}.onSuccess{ui?.open("confirm-import",it)}.onFailure{toast("No se pudo leer la copia: ${it.message}")}}}
 private val pickAvatar=registerForActivityResult(ActivityResultContracts.GetContent()){uri->if(uri!=null)lifecycleScope.launch{runCatching{withContext(Dispatchers.IO){val bytes=contentResolver.openInputStream(uri)!!.use{readBounded(it,20*1024*1024)};val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true};BitmapFactory.decodeByteArray(bytes,0,bytes.size,bounds);require(bounds.outWidth>0&&bounds.outHeight>0);val sample=BitmapFactory.Options().apply{inSampleSize=(maxOf(bounds.outWidth,bounds.outHeight)/1024).coerceAtLeast(1)};val bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.size,sample)?:error("Imagen inválida");val scale=512f/maxOf(bitmap.width,bitmap.height);val result=if(scale<1)Bitmap.createScaledBitmap(bitmap,(bitmap.width*scale).toInt(),(bitmap.height*scale).toInt(),true) else bitmap;val out=ByteArrayOutputStream();result.compress(Bitmap.CompressFormat.PNG,100,out);if(result!==bitmap)result.recycle();bitmap.recycle();"data:image/png;base64,"+Base64.encodeToString(out.toByteArray(),Base64.NO_WRAP)}}.onSuccess{ui?.pendingAvatar=it}.onFailure{toast("No se pudo abrir la imagen")}}}
 private val notifyPermission=registerForActivityResult(ActivityResultContracts.RequestPermission()){granted->if(!granted)toast("Las alarmas necesitan permiso de notificaciones para mostrar sus avisos")}
 private fun toast(message:String){Toast.makeText(this,message,Toast.LENGTH_LONG).show()}
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  cancelLegacyCreatorFeed(this)
  val openPanelOnLauncher=NativeNavigationSnapshot.opensPanelOnNewLauncherTask(
      intent,savedInstanceState!=null,isTaskRoot)
  pendingWindows=savedInstanceState?.getBundle(NativeNavigationSnapshot.KEY)
  setContent{var repository by remember{mutableStateOf<NativeStore?>(null)};var error by remember{mutableStateOf<String?>(null)};
  var slowLoading by remember{mutableStateOf(false)}
  LaunchedEffect(Unit) {
    delay(10000)
    if(repository==null && error==null) {
      Log.i("HunterStartup","Local catalog or saved state still loading")
      slowLoading=true
    }
  }
  LaunchedEffect(Unit){try{val s=withContext(Dispatchers.IO){Log.i("HunterStartup","Opening local catalog and saved state");HunterRepository.get(this@MainActivity).also{Log.i("HunterStartup","Catalog opened; saved state present: "+(it.profile!=null));if(it.readError==null){
        val started=android.os.SystemClock.elapsedRealtime()
        Log.i("HunterStartup","Preparing the weekly plan")
        it.refreshWeek()
        Log.i("HunterStartup","Weekly plan prepared in "+(android.os.SystemClock.elapsedRealtime()-started)+" ms")
    }}};Log.i("HunterStartup","Repository prepared");val controller=NativeUi(s,automaticTutorial=true,resumeFirstProfile=savedInstanceState?.getBoolean("hunterFirstProfile",false)==true);controller.message={toast(it)};controller.export={createBackup.launch("Hunter-System-Backup-${today()}.json")};controller.import={openBackup.launch(arrayOf("application/json","text/plain","application/octet-stream"))};controller.chooseAvatar={pickAvatar.launch("image/*")};controller.requestNotifications={if(android.os.Build.VERSION.SDK_INT>=33)notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)};controller.openUrl={url->runCatching{val uri=Uri.parse(url);require(uri.scheme=="https");startActivity(Intent(Intent.ACTION_VIEW,uri))}.onFailure{toast("No se pudo abrir el enlace")}};Log.i("HunterStartup","Restoring navigation state");val snapshot=pendingWindows ?: if(savedInstanceState?.containsKey("tab")!=true&&intent?.action!=HunterAlarms.OPEN)withContext(Dispatchers.IO){NativeNavigationSnapshot.readForNextLaunch(this@MainActivity)}else null;if(snapshot!=null){NativeNavigationSnapshot.restore(controller,snapshot,restoreSavedRoute=!openPanelOnLauncher)}else{savedInstanceState?.getString("tab")?.let{if(it=="profile")controller.openProfile() else if(it in MonarchNavigation.routes&&s.profile!=null)controller.tab=it};savedInstanceState?.getString("library")?.let{if(s.profile!=null)controller.library=it};savedInstanceState?.getString("top")?.let{controller.top=it};if(savedInstanceState?.getBoolean("profileOpen")==true)controller.openProfile();};savedInstanceState?.let{b->controller.restoreTutorial(b.getString("hunterTutorialFlow","main")?:"main",b.getInt("hunterTutorialStep",-1))};pendingWindows=null;ui=controller;if(s.readError==null){Log.i("HunterStartup","Restoring saved cardio timer");MonarchCardioTimer.restore(s)};repository=s;error=null;Log.i("HunterStartup","Controller attached");if(savedInstanceState==null&&intent?.action==HunterAlarms.OPEN)controller.open("reminders");if(s.readError==null)HunterAlarms.sync(s) }catch(e:CancellationException){throw e}catch(e:Exception){Log.e("HunterStartup","Startup failed",e);error=e.message?:"No se pudo abrir Hunter System"}}
 val s=repository;MonarchMotionProvider { if(s!=null){HunterTheme(s){FitnessSystemBars();HunterRoot(ui!!,dailyForeground)}}else Box(Modifier.fillMaxSize()){
     MonarchBootScreen(error, animate=!slowLoading && error==null){recreate()}
     if(error==null && slowLoading) Text(
       "Cargando el catálogo y tus datos locales…",
       color=androidx.compose.ui.graphics.Color.White,
       modifier=Modifier.align(Alignment.BottomCenter).padding(bottom=18.dp)
     )
   } }
 }}
 @Suppress("DEPRECATION")
 @Composable
 private fun FitnessSystemBars(){
  val colors=LocalHunter.current
  SideEffect {
   window.statusBarColor=colors.bg.toArgb()
   window.navigationBarColor=colors.panel.toArgb()
   WindowCompat.getInsetsController(window,window.decorView).apply{
    isAppearanceLightStatusBars=colors.isLight
    isAppearanceLightNavigationBars=colors.isLight
   }
  }
 }
 override fun onNewIntent(intent:Intent){super.onNewIntent(intent);setIntent(intent);if(intent.action==HunterAlarms.OPEN)ui?.open("reminders")}
 override fun onStart(){super.onStart();dailyForeground=today();CardioNoticeVisibility.setVisible(true)}
 override fun onStop(){dailyForeground=null;CardioNoticeVisibility.setVisible(false);super.onStop()}
 override fun onResume(){super.onResume();ui?.let{if(it.store.readError==null)runCatching{HunterAlarms.sync(it.store);MonarchCardioTimer.restore(it.store)}}}
 override fun onPause(){
  ui?.takeIf{it.store.readError==null}?.let{NativeNavigationSnapshot.saveForNextLaunch(this,it)}
  super.onPause()
 }
 override fun onSaveInstanceState(outState:Bundle){
  val captured=ui?.let(NativeNavigationSnapshot::capture)?:pendingWindows
  captured?.let{outState.putBundle(NativeNavigationSnapshot.KEY,it)}
  ui?.tutorial?.let{tour->
      outState.putBoolean("hunterFirstProfile",tour.permitFirstUse)
      if(tour.active){
          outState.putInt("hunterTutorialStep",tour.index)
          outState.putString("hunterTutorialFlow",tour.flow.key)
      }
  }
  super.onSaveInstanceState(outState)
 }
}
@Composable
fun HunterRoot(ui:NativeUi,dailyForeground:String?=null){
    HunterShardAtmosphere { HunterRootContent(ui,dailyForeground) }
}

@Composable
private fun HunterRootContent(ui:NativeUi,dailyForeground:String?){
    val store=ui.store
    store.revision.intValue
    val hasProfile=store.profile!=null
    // El perfil se dibuja fuera de las pestañas tanto al crear como al editar.
    val profileStandalone=mustShowStandaloneProfile(
        profileExists=hasProfile,
        editorRequested=ui.profileEditorOpen,
        readError=store.readError!=null
    )
    BackHandler(
        ui.stack.isNotEmpty() ||
        (hasProfile && (profileStandalone || ui.library.isNotBlank() || ui.tab!="home"))
    ){ui.back()}
    val saveableScreens=rememberSaveableStateHolder()
    val showNavigation=hasProfile && !profileStandalone && store.readError==null
    var dailyNoticeDate by rememberSaveable { mutableStateOf<String?>(null) }
    val hasWindow=ui.stack.isNotEmpty()
    val rankPromotion=store.rankPromotion
    val tutorialActive=ui.tutorial.active
    val tutorialWindow=ui.stack.lastOrNull()?.type?.let(ui::tutorialWindowExpected)==true
    LaunchedEffect(ui.tutorial.pending,showNavigation,hasWindow,rankPromotion,dailyForeground) {
        if(showNavigation&&!hasWindow&&rankPromotion==null&&dailyForeground!=null)
            ui.startPendingTutorial()
    }
    LaunchedEffect(tutorialActive,hasWindow,tutorialWindow,rankPromotion,store.readError) {
        // An external alarm, a genuine promotion or recovery wins over the
        // optional introduction. The once-per-install offer remains claimed.
        if(tutorialActive&&((hasWindow&&!tutorialWindow)||rankPromotion!=null||store.readError!=null))ui.stopTutorial()
    }
    LaunchedEffect(dailyForeground,showNavigation,hasWindow,rankPromotion,tutorialActive,store.revision.intValue) {
        val date=dailyForeground ?: return@LaunchedEffect
        if(date!=today() || !ui.hadProfileAtLaunch || !showNavigation || hasWindow || rankPromotion!=null || tutorialActive)
            return@LaunchedEffect
        if(store.claimDailyMissionNotice(date)) dailyNoticeDate=date
    }
    BoxWithConstraints(Modifier.fillMaxSize()){
        HunterFlatBackground(Modifier.matchParentSize())
        val horizontal=hunterUsesSideRail(maxWidth.value,maxHeight.value)
        val shortHorizontal=horizontal && maxHeight<480.dp
        val showRail=horizontal && showNavigation
        val railWide=horizontal && maxWidth>=900.dp && !shortHorizontal
        CompositionLocalProvider(
            LocalHunterLandscape provides horizontal,
            LocalHunterShortLandscape provides shortHorizontal,
            LocalHunterTutorial provides ui.tutorial.takeIf{tutorialActive}
        ) {
            Scaffold(
                modifier=if(tutorialActive&&!ui.tutorial.profileActive)Modifier.clearAndSetSemantics{} else Modifier,
                containerColor=androidx.compose.ui.graphics.Color.Transparent,
                contentWindowInsets=if(horizontal) WindowInsets.safeDrawing else ScaffoldDefaults.contentWindowInsets,
                bottomBar={ if(showNavigation && !showRail) MonarchBottomNavigation(ui) }
            ){insets->
                Box(Modifier.fillMaxSize().padding(insets)){
                    Row(Modifier.fillMaxSize()){
                        if(showRail) MonarchSideNavigation(ui,wide=railWide)
                        Box(Modifier.weight(1f).fillMaxHeight()){
                            when {
                                store.readError!=null -> MonarchRecoveryScreen(ui,store.readError!!)
                                profileStandalone -> ProfileScreen(ui)
                                else -> {
                                    // Missions and both libraries keep the original floating
                                    // companion. Their scroll viewport is never shortened for it.
                                    val interactiveCompanion=ui.tab=="plan" ||
                                        (ui.tab=="routines" && ui.library.isNotBlank())
                                    HunterCompanionSurface(ui,interactiveCompanion,ui.tab !in setOf("book","stats")){
                                        MonarchScreenTransition(ui.tab,Modifier.fillMaxSize()){route->
                                            saveableScreens.SaveableStateProvider(route){
                                                when(route){
                                                    "home"->HomeScreen(ui)
                                                    "plan"->PlanScreen(ui)
                                                    "objectives"->ObjectivesScreen(ui)
                                                    "routines"->RoutinesScreen(ui)
                                                    "book"->ExercisesScreen(ui)
                                                    "stats"->ProgressScreen(ui)
                                                    else->HomeScreen(ui)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Native dialogs inherit the actual viewport, including split-screen windows.
            if(ui.stack.isNotEmpty())OverlayRoot(ui,ui.stack.last())
            if(rankPromotion!=null){
                HunterRankPromotionDialog(rankPromotion) { store.dismissRankPromotion(rankPromotion) }
            }else if(showNavigation && !hasWindow && !tutorialActive){
                dailyNoticeDate?.takeIf { it==today() }?.let { date ->
                    val notice=remember(date,store.revision.intValue){ store.dailyMissionNotice(date) }
                    HunterDailyMissionDialog(notice,onDismiss={dailyNoticeDate=null},onViewRoutine={
                        dailyNoticeDate=null
                        ui.open("mission",obj("date" to date))
                    })
                }
            }
            if(tutorialActive&&!hasWindow&&rankPromotion==null&&store.readError==null)
                HunterTutorialOverlay(ui,Modifier.matchParentSize())
        }
    }
}

/** Extra scrollable bottom space only: no fixed strip and no side rail.
 * The last control can scroll entirely above the unchanged native companion.
 */
@Composable
internal fun HunterCompanionScrollClearance():Dp{
    val tier=LocalVisualTier.current
    if(tier==VisualTier.SAVER)return 0.dp
    val short=LocalHunterShortLandscape.current
    // Shared native artwork height plus margin and floating-motion clearance.
    return floatingCompanionHeight(tier,short).dp + if(short)16.dp else 24.dp
}

@Composable
private fun HunterCompanionSurface(ui:NativeUi,interactive:Boolean,floating:Boolean,content:@Composable ()->Unit){
    Box(Modifier.fillMaxSize().then(if(interactive)Modifier.testTag("floating-companion-surface") else Modifier)){
        Box(Modifier.fillMaxSize().then(if(interactive)Modifier.testTag("floating-companion-content") else Modifier)){
            content()
        }
        if(floating&&!ui.tutorial.active){
            val landscape=LocalHunterLandscape.current
            // All destinations share the exact same native renderer and size.
            // The artwork floats over the available route without reserving height.
            FloatingCompanion(ui,Modifier.align(Alignment.BottomEnd)
                .padding(end=if(landscape)7.dp else 14.dp,bottom=if(landscape)4.dp else 12.dp))
        }
    }
}

@Composable fun BottomNav(ui:NativeUi)=MonarchBottomNavigation(ui)
/** Fachada de navegación: render nativo configurado exclusivamente en Perfil. */
@Composable fun FloatingCompanion(ui:NativeUi,modifier:Modifier=Modifier) {
    MonarchFloatingCompanion(ui,modifier)
}
