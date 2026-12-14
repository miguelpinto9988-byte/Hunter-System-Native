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
    @Test fun realAppSearchAndGenerationAreReachable() = exerciseLibrary(false)
    @Test fun advancedUpperBodyWithoutEquipmentFitsTwentyMinutes() = exerciseLibrary(true)

    private fun exerciseLibrary(advanced:Boolean) {
        val inst=InstrumentationRegistry.getInstrumentation()
        val store=HunterRepository.get(inst.targetContext)
        store.saveProfile(obj("name" to "QA biblioteca","age" to 30,"difficulty" to (if(advanced)"advanced" else "basic"),
            "experience" to (if(advanced)"regular" else "beginner"),
            "trainingMode" to "missions","equipment" to "body","bodyAvailable" to true,
            "modalities" to arr(listOf("body")),"minutes" to 20,"restSeconds" to 60,
            "weeklyCategories" to arr(List(7){0}),"weekPlan" to arr(List(7){"train"}),
            "weekFocus" to arr(List(7){"upper"})))
        store.claimDailyMissionNotice(today())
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
        fun rewindGenerator() {
            val heading=By.text("Genera una rutina")
            repeat(24){
                if(device.hasObject(heading)) return
                val scroll=device.findObjects(By.scrollable(true)).maxByOrNull{it.visibleBounds.height()}
                    ?: error("No se encontró la lista de rutinas para volver al generador")
                val b=scroll.visibleBounds
                check(b.height()>30)
                val x=b.left+b.width()/3
                device.swipe(x,b.top+b.height()/5,x,b.bottom-b.height()/5,35)
                device.waitForIdle(500)
            }
            check(device.hasObject(heading)) {"No se pudo volver al inicio de la lista de rutinas"}
        }
        fun selectOption(current:String,next:String) {
            rewindGenerator()
            val control=By.textContains(current+"  ▾")
            val option=By.text(next)
            tapLabel(control)
            if(!device.wait(Until.hasObject(option),2_000)) tapLabel(control)
            find(option).click()
            find(By.textContains(next+"  ▾"))
        }
        fun enterLibrary(name:String, title:String) {
            val label=scrollTo(By.text(name))
            // The title is at the left; stay clear of the floating assistant.
            device.waitForIdle()
            val bounds=label.visibleBounds
            check(bounds.height()>0 && bounds.width()>0)
            record("before-library-"+if(name=="Modo gimnasio")"gym" else "hunter")
            check(device.click(bounds.left+bounds.width()/3,bounds.centerY()))
            find(By.text(title),20_000)
        }
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            find(By.desc("Rutinas"),30_000).click()
            enterLibrary("Modo gimnasio","Centro de gimnasio")
            find(By.text("Generar"))
            find(By.textContains("VOLVER AL CENTRO")).click()
            enterLibrary("Biblioteca Hunter","Biblioteca de rutinas")
            find(By.text("Buscar")).click()
            scrollTo(By.clazz("android.widget.EditText")).text="zz-rutina-inexistente-zz"
            scenario.onActivity { activity ->
                activity.getSystemService(android.view.inputmethod.InputMethodManager::class.java)
                    ?.hideSoftInputFromWindow(activity.window.decorView.windowToken,0)
            }
            scrollTo(By.text("0 rutinas encontradas"))
            find(By.text("Generar")).click()
            scrollTo(By.textContains("Elige un grupo")).click()
            find(By.text("Tren superior")).click()
            if(advanced){
                selectOption("Avanzado","Avanzado")
                selectOption("20 min","20 min")
                val closed=By.text("Ajustes extra")
                val expanded=By.text("Ocultar ajustes extra")
                tapLabel(closed)
                if(!device.wait(Until.hasObject(expanded),2_000) && device.hasObject(closed)) tapLabel(closed)
                find(expanded)
                val filterLabel="Generar únicamente ejercicios sin equipamiento"
                val noGear=By.text(filterLabel)
                scrollTo(noGear)
                record("before-toggle-no-gear")
                tapLabel(noGear)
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
                    offers=currentUi(activity).generated["offline"].orEmpty().map{it.copyJson()}
                }
                return offers
            }
            fun generateOffers():List<org.json.JSONObject> {
                val generate=By.textContains("GENERAR RUTINAS COMPATIBLES")
                val result=By.textContains("rutinas generadas")
                val running=By.text("GENERANDO…")
                val previous=readOffers().firstOrNull()?.s("id")
                if(previous!=null) rewindGenerator()
                scrollTo(generate)
                val started=android.os.SystemClock.elapsedRealtime()
                tapLabel(generate)
                val active=device.wait(Until.hasObject(running),2_000)
                if(!active&&readOffers().firstOrNull()?.s("id")==previous&&device.hasObject(generate)) tapLabel(generate)
                val deadline=started+45_000L
                var offers=readOffers()
                while((offers.isEmpty()||offers.first().s("id")==previous)&&android.os.SystemClock.elapsedRealtime()<deadline) {
                    android.os.SystemClock.sleep(250)
                    offers=readOffers()
                }
                check(offers.isNotEmpty()&&offers.first().s("id")!=previous) {"Generación no terminó con resultados nuevos"}
                // The notice is below the fold when the optional filters are open.
                val answer=scrollTo(result)
                println("Hunter QA: "+(android.os.SystemClock.elapsedRealtime()-started)+" ms; "+answer.text)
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
            find(By.text("Buscar")).click()
            find(By.text("0 rutinas encontradas"))
        }
    }
}
