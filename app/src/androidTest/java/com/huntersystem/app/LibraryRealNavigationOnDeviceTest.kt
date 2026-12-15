package com.huntersystem.app

import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import java.io.ByteArrayOutputStream
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LibraryRealNavigationOnDeviceTest {
    @Test fun realAppSearchAndGenerationAreReachable() {
        exerciseLibrary(false)
        exerciseLibrary(false,gym=true)
    }
    @Test fun advancedUpperBodyWithoutEquipmentFitsTwentyMinutes() = exerciseLibrary(true)

    private fun exerciseLibrary(advanced:Boolean,gym:Boolean=false) {
        val inst=InstrumentationRegistry.getInstrumentation()
        val store=HunterRepository.get(inst.targetContext)
        store.saveProfile(obj("name" to "QA biblioteca","age" to 30,"difficulty" to (if(advanced)"advanced" else "basic"),
            "experience" to (if(advanced)"regular" else "beginner"),
            "trainingMode" to "missions","equipment" to (if(gym)"gym" else "body"),"bodyAvailable" to true,
            "gymEquipment23" to arr(if(gym)listOf("barbell","cable","machine","smith","bench","cardio") else emptyList<String>()),
            "modalities" to arr(if(gym)listOf("gym","body") else listOf("body")),"minutes" to 20,"restSeconds" to 60,
            "weeklyCategories" to arr(List(7){0}),"weekPlan" to arr(List(7){"train"}),
            "weekFocus" to arr(List(7){"upper"})))
        store.claimDailyMissionNotice(today())
        if(gym) NativeNavigationSnapshot.saveForNextLaunch(inst.targetContext,NativeUi(store))
        val device=UiDevice.getInstance(inst)
        fun record(name:String) {
            val base=java.io.File(inst.targetContext.getExternalFilesDir(null),"hunter-qa")
            base.mkdirs()
            device.takeScreenshot(java.io.File(base,"$name.png"))
            device.dumpWindowHierarchy(java.io.File(base,"$name.xml"))
        }
        fun find(selector:BySelector,timeout:Long=8_000):androidx.test.uiautomator.UiObject2 {
            device.wait(Until.findObject(selector),timeout)?.let{return it}
            val state=ByteArrayOutputStream()
            runCatching{device.dumpWindowHierarchy(state)}
            runCatching{record("library-failure")}
            error("No se encontró "+selector+"; UI="+state.toString("UTF-8").takeLast(25_000))
        }
        fun scrollTo(selector:BySelector):androidx.test.uiautomator.UiObject2 {
            // Slow, short drags keep each card reachable; fast swipes fling past it.
            repeat(22){
                device.wait(Until.findObject(selector),400)?.let{
                    val y=it.visibleBounds.centerY()
                    if(y in (device.displayHeight/5)..(device.displayHeight*4/5)) return it
                    if(y<device.displayHeight/5){
                        device.swipe(device.displayWidth/4,device.displayHeight*2/5,
                            device.displayWidth/4,device.displayHeight*3/5,40)
                        return@repeat
                    }
                }
                device.swipe(device.displayWidth/4,device.displayHeight*7/10,
                    device.displayWidth/4,device.displayHeight/2,40)
            }
            return find(selector)
        }
        fun tapLabel(selector:BySelector) {
            scrollTo(selector)
            device.waitForIdle(1_500)
            val b=find(selector).visibleBounds
            check(b.height()>0 && b.width()>0)
            check(device.click(b.left+b.width()/3,b.centerY()))
        }
        fun revealGeneratorControl(selector:BySelector): androidx.test.uiautomator.UiObject2 {
            fun current(): androidx.test.uiautomator.UiObject2? =
                device.findObject(selector)?.takeIf { it.visibleBounds.height() >= 16 }
            fun move(towardTop: Boolean): Boolean {
                val panel=device.findObjects(By.scrollable(true)).maxByOrNull{it.visibleBounds.height()}
                    ?: error("No se encontró la lista del generador")
                val direction=if(towardTop) androidx.test.uiautomator.Direction.UP
                    else androidx.test.uiautomator.Direction.DOWN
                val canContinue=panel.scroll(direction,0.32f)
                device.waitForIdle(700)
                return canContinue
            }
            for(attempt in 1..42) {
                current()?.let { return it }
                move(true)
                if(device.hasObject(By.text("Genera una rutina"))) break
            }
            for(attempt in 1..42) {
                current()?.let { return it }
                move(false)
            }
            return find(selector)
        }
        fun tapGeneratorControl(selector:BySelector) {
            val b=revealGeneratorControl(selector).visibleBounds
            check(device.click(b.left+b.width()/3,b.centerY()))
        }
        fun selectOption(current:String,next:String) {
            val control=By.textContains(current+"  ▾")
            val option=By.text(next)
            repeat(3){
                if(!device.hasObject(option)) {
                    val b=revealGeneratorControl(control).visibleBounds
                    device.click(b.left+b.width()/3,b.centerY())
                    device.wait(Until.hasObject(option),1_500)
                }
            }
            val bounds=find(option).visibleBounds
            device.click(bounds.left+bounds.width()/3,bounds.centerY())
            find(By.textContains(next+"  ▾"))
        }
        fun enterLibrary(name:String, title:String) {
            val label=By.text(name)
            val card=By.descStartsWith("$name,")
            val destination=By.text(title)
            scrollTo(label)
            record("before-library-"+if(name=="Modo gimnasio")"gym" else "hunter")
            repeat(3){
                if(device.hasObject(destination)) return
                device.waitForIdle(1_500)
                val target=device.findObject(card) ?: scrollTo(label)
                val bounds=target.visibleBounds
                check(bounds.height()>0 && bounds.width()>0)
                // Tap the actionable card on the left, away from the floating assistant.
                check(device.click(bounds.left+bounds.width()/4,bounds.centerY()))
                if(device.wait(Until.hasObject(destination),2_500)) return
            }
            find(destination,10_000)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            find(By.desc("Rutinas"),30_000).click()
            if(gym){
                val started=android.os.SystemClock.elapsedRealtime()
                enterLibrary("Modo gimnasio","Centro de gimnasio")
                println("Hunter QA: entrada a Gimnasio en "+(android.os.SystemClock.elapsedRealtime()-started)+" ms")
                scrollTo(By.textContains("Elige un grupo")).click()
                find(By.text("Tren superior")).click()
            }else{
                enterLibrary("Modo gimnasio","Centro de gimnasio")
                find(By.text("Generar"))
                find(By.textContains("VOLVER AL CENTRO")).click()
                enterLibrary("Biblioteca Hunter","Biblioteca de rutinas")
                // Keep the search/IME regression in the general navigation test.
                // The exact advanced scenario should start from a fresh generator.
                if(!advanced){
                    find(By.text("Buscar")).click()
                    scrollTo(By.clazz("android.widget.EditText")).text="zz-rutina-inexistente-zz"
                    scenario.onActivity { activity ->
                        activity.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
                            ?.hideSoftInputFromWindow(activity.window.decorView.windowToken,0)
                    }
                    scrollTo(By.text("0 rutinas encontradas"))
                    find(By.text("Generar")).click()
                }
                scrollTo(By.textContains("Elige un grupo")).click()
                find(By.text("Tren superior")).click()
            }
            if(advanced){
                selectOption("Avanzado","Avanzado")
                selectOption("20 min","20 min")
                val closed=By.text("Ajustes extra")
                val expanded=By.text("Ocultar ajustes extra")
                tapGeneratorControl(closed)
                if(!device.wait(Until.hasObject(expanded),2_000)) tapGeneratorControl(closed)
                revealGeneratorControl(expanded)
                val filterLabel="Generar únicamente ejercicios sin equipamiento"
                val noGear=By.text(filterLabel)
                revealGeneratorControl(noGear)
                record("before-toggle-no-gear")
                tapGeneratorControl(noGear)
                fun equipmentCheckbox():androidx.test.uiautomator.UiObject2 {
                    var node=find(noGear)
                    while(!node.isCheckable) {
                        node=node.parent ?: error("El filtro sin equipo no tiene control seleccionable")
                    }
                    return node
                }
                device.waitForIdle(1_500)
                if(!equipmentCheckbox().isChecked) {
                    record("after-toggle-no-gear")
                    equipmentCheckbox().click()
                    device.waitForIdle(1_500)
                }
                check(equipmentCheckbox().isChecked) {"No se activó el filtro sin equipamiento"}
                record("confirmed-no-gear")
            }
            val uiField=MainActivity::class.java.getDeclaredField("ui").apply { isAccessible=true }
            fun currentUi(activity:MainActivity)=uiField.get(activity) as NativeUi
            fun readOffers():List<org.json.JSONObject> {
                var offers=emptyList<org.json.JSONObject>()
                scenario.onActivity { activity ->
                    offers=currentUi(activity).generated[if(gym)"gym" else "offline"].orEmpty().map{it.copyJson()}
                }
                return offers
            }
            fun generateOffers():List<org.json.JSONObject> {
                val generate=By.textContains("GENERAR RUTINAS COMPATIBLES")
                val result=By.textContains("rutinas generadas")
                val running=By.text("GENERANDO…")
                val previous=readOffers().firstOrNull()?.s("id")
                revealGeneratorControl(generate)
                val started=android.os.SystemClock.elapsedRealtime()
                tapGeneratorControl(generate)
                val active=device.wait(Until.hasObject(running),2_000)
                if(!active&&readOffers().firstOrNull()?.s("id")==previous&&device.hasObject(generate)) tapGeneratorControl(generate)
                val deadline=started+45_000L
                var offers=readOffers()
                while((offers.isEmpty()||offers.first().s("id")==previous)&&android.os.SystemClock.elapsedRealtime()<deadline) {
                    android.os.SystemClock.sleep(250)
                    offers=readOffers()
                }
                check(offers.isNotEmpty()&&offers.first().s("id")!=previous) {"Generación no terminó con resultados nuevos"}
                // The notice is below the fold when the optional filters are open.
                val answer=scrollTo(result)
                println("Hunter QA: "+(if(gym)"Gimnasio " else "Biblioteca ")+(android.os.SystemClock.elapsedRealtime()-started)+" ms; "+answer.text)
                return offers
            }
            fun validate(offers:List<org.json.JSONObject>,minutes:Int,rank:Int):Set<Set<String>> =
                offers.map{routine->
                    check(routine.i("availableMinutes")==minutes&&routine.i("level")==rank)
                    check(routine.s("focus3845")=="upper"&&routine.b("optionalBodyOnly"))
                    val profile=store.adjusted()
                    val guide=store.planner.steps(routine,profile)
                    val duration=guide.sumOf{it.i("seconds")}
                    check(duration in ((minutes-2)*60)..(minutes*60)) {"Guía de $duration s fuera del rango de $minutes min"}
                    check(guide.mapNotNull{store.catalog.byId[it.s("id")]}.all{it.equipmentKeys.isEmpty()}) {
                        "El filtro sin equipo debe aplicarse también a los complementos"
                    }
                    val ids=routine.a("items").objects().map{it.s("id")}
                    check(ids.size in 1..10&&ids.toSet().size==ids.size)
                    ids.toSet()
                }.toSet()
            val first=generateOffers()
            if(advanced){
                val initial=validate(first,20,2)
                val sequence=By.textContains("VER SECUENCIA Y EJERCICIOS")
                fun guideOpen():Boolean {
                    var open=false
                    scenario.onActivity { activity -> open=currentUi(activity).stack.isNotEmpty() }
                    return open
                }
                // A tap during LazyColumn settling may only stop the scroll.
                // Keep the check on the actual navigation state of the activity.
                repeat(3){
                    if(!guideOpen()){
                        scrollTo(sequence)
                        device.waitForIdle(1_500)
                        find(sequence).click()
                        repeat(6){if(!guideOpen()) android.os.SystemClock.sleep(150)}
                    }
                }
                if(!guideOpen()) record("sequence-did-not-open")
                check(guideOpen()) {"No abrió la guía al pulsar Ver secuencia y ejercicios"}
                device.pressBack()
                val next=validate(generateOffers(),20,2)
                check(next.any{it !in initial}) {"No varió la combinación de ejercicios"}
                selectOption("20 min","15 min")
                selectOption("Avanzado","Intermedio")
                validate(generateOffers(),15,1)
            }
            if(gym){
                first.forEach{ offer ->
                    check(offer.s("mode3845")=="gym"&&offer.i("availableMinutes")==20)
                    val guide=store.planner.steps(offer,store.adjusted())
                    check(guide.sumOf{it.i("seconds")} in 1080..1200)
                    val exercises=offer.a("items").objects().map { store.catalog.byId.getValue(it.s("id")) }
                    check(exercises.isNotEmpty()&&exercises.all{it.gym&&store.rules.compatible(it,store.adjusted())})
                }
                val sequence=By.textContains("VER SECUENCIA Y EJERCICIOS")
                val openedAt=android.os.SystemClock.elapsedRealtime()
                fun isGuideOpen():Boolean {
                    var open=false
                    scenario.onActivity { open=currentUi(it).stack.lastOrNull()?.type=="routine" }
                    return open
                }
                repeat(3){
                    if(!isGuideOpen()){
                        scrollTo(sequence); device.waitForIdle(1_500); find(sequence).click()
                        repeat(6){if(!isGuideOpen()) android.os.SystemClock.sleep(150)}
                    }
                }
                check(isGuideOpen()) {"No abrió la guía de Gimnasio"}
                println("Hunter QA: guía de Gimnasio en "+(android.os.SystemClock.elapsedRealtime()-openedAt)+" ms incluyendo desplazamiento")
                device.pressBack()
                val catalogAt=android.os.SystemClock.elapsedRealtime()
                find(By.descStartsWith("Ejercicios")).click()
                find(By.text("Catálogo de ejercicios"),20_000)
                println("Hunter QA: catálogo de Ejercicios en "+(android.os.SystemClock.elapsedRealtime()-catalogAt)+" ms")
                val chosen=store.catalog.activeExercises.firstOrNull { it.id=="wall" }
                    ?: error("Missing wall demo exercise for the catalog test")
                val search=scrollTo(By.clazz("android.widget.EditText"))
                search.text=chosen.name
                scenario.onActivity { activity ->
                    activity.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
                        ?.hideSoftInputFromWindow(activity.window.decorView.windowToken,0)
                }
                val demo=By.desc("Abrir ejercicio: "+chosen.name)
                scrollTo(demo)
                fun exerciseIsOpen():Boolean {
                    var open=false
                    scenario.onActivity { activity ->
                        val route=currentUi(activity).stack.lastOrNull()
                        open=route?.type=="exercise"&&route.data.s("id")==chosen.id
                    }
                    return open
                }
                val demoAt=android.os.SystemClock.elapsedRealtime()
                repeat(3){
                    if(!exerciseIsOpen()){
                        device.waitForIdle(1_500)
                        val bounds=find(demo).visibleBounds
                        check(device.click(bounds.left+bounds.width()/3,bounds.centerY()))
                        repeat(6){ if(!exerciseIsOpen()) android.os.SystemClock.sleep(150) }
                    }
                }
                if(!exerciseIsOpen()) record("exercise-catalog-navigation-failed")
                check(exerciseIsOpen()) {"El toque no abrió la ficha desde el catálogo"}
                var ready=false
                val deadline=demoAt+35_000L
                do{
                    scenario.onActivity { activity ->
                        val roots=if(android.os.Build.VERSION.SDK_INT>=29)
                            android.view.inspector.WindowInspector.getGlobalWindowViews()
                        else listOf(activity.window.decorView)
                        ready=roots.any { root ->
                            root.findViewWithTag<android.webkit.WebView>(MonarcaDemoAssets.VIEW_TAG)?.title==MonarcaDemoAssets.READY_TITLE
                        }
                    }
                    if(!ready) android.os.SystemClock.sleep(250)
                }while(!ready&&android.os.SystemClock.elapsedRealtime()<deadline)
                if(!ready) record("exercise-demo-not-ready")
                check(ready) {"No se confirmó la primera imagen de la demostración desde el catálogo"}
                println("Hunter QA: demostración 3D lista en "+(android.os.SystemClock.elapsedRealtime()-demoAt)+" ms")
            }else if(!advanced){
                // Verify that general navigation preserves the search entered above.
                find(By.text("Buscar")).click()
                find(By.text("0 rutinas encontradas"))
            }
        }
    }
}
