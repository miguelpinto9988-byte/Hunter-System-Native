package com.huntersystem.app

import android.annotation.SuppressLint
import android.util.Log
import android.view.MotionEvent
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.RenderProcessGoneDetail
import android.webkit.ConsoleMessage
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayInputStream
import kotlin.math.abs

private const val BODY_MAP_URL = "https://hunter-body-map.local/viewer.html"
private const val BODY_MAP_ASSET = "bodymap3d/hunter-body-map-v1.html"
private const val BODY_MAP_SCRIPT_URL = "https://hunter-body-map.local/native.js"
private const val BODY_MAP_SCRIPT_ASSET = "bodymap3d/hunter-body-map-native.js"
private const val BODY_MAP_PAGE_ASSET = "bodymap3d/hunter-body-map-native.html"
private const val BODY_MAP_LOCAL_URL = "file:///android_asset/bodymap3d/hunter-body-map-v1.html"
private const val TAG = "HunterBodyMap"

/** Native Hunter controls, cards, typography and theme; the isolated WebView draws only the model. */
@SuppressLint("SetJavaScriptEnabled", "AddJavascriptInterface")
@Composable
internal fun BodyMapProfileViewer(registration: ProfileRegistration, modifier: Modifier) {
    val theme = LocalHunter.current
    val state = remember { mutableIntStateOf(0) }
    val web = remember { mutableStateOf<WebView?>(null) }
    var generation by remember { mutableIntStateOf(0) }
    var usedLocalFallback by remember { mutableStateOf(false) }
    var active by remember { mutableIntStateOf(0) }
    var editOpen by remember { mutableStateOf(false) }
    val registry = remember(registration) {
        JSONObject(registration.store.catalog.text("bodymap3d/regiones-anatomicas-es.json"))
            .a("regions").objects().associateBy { it.s("id") }
    }
    val rows = remember(registration.bodyMapPayload) { JSONArray(registration.bodyMapPayload).objects() }
    fun command(action: String, payload: String = "null") {
        web.value?.takeIf { state.intValue == 1 }?.evaluateJavascript(
            "window.hunterBodyMapControl&&window.hunterBodyMapControl("+JSONObject.quote(action)+","+payload+")", null)
    }
    fun replace(points: List<JSONObject>) {
        registration.updateBodyMap(arr(points).toString())
        command("replace",registration.bodyMapPayload)
    }
    fun update(index: Int, edit: (JSONObject)->Unit) {
        val current = JSONArray(registration.bodyMapPayload).objects()
        if(index !in current.indices)return
        replace(current.mapIndexed { i,p -> p.copyJson().also { if(i==index)edit(it) } })
    }
    fun tryLocal(view:WebView):Boolean{
        if(usedLocalFallback||state.intValue!=0)return false
        usedLocalFallback=true
        Log.i(TAG,"Retrying bundled asset without virtual HTTPS origin")
        view.loadUrl(BODY_MAP_LOCAL_URL)
        return true
    }
    LaunchedEffect(web.value,generation) {
        if(web.value==null)return@LaunchedEffect
        delay(10_000)
        if(state.intValue==0)web.value?.let(::tryLocal)
        delay(20_000)
        if (state.intValue == 0) {
            Log.w(TAG,"Viewer did not signal first render")
            state.intValue = -1
        }
    }
    fun renderViewport(view:WebView,w:Int=view.width,h:Int=view.height) {
        if(w<=0||h<=0)return
        val density=view.resources.displayMetrics.density.coerceAtLeast(1f)
        val cssWidth=(w/density).toInt().coerceAtLeast(1)
        val cssHeight=(h/density).toInt().coerceAtLeast(1)
        view.evaluateJavascript("window.hunterBodyMapDraw&&window.hunterBodyMapDraw($cssWidth,$cssHeight)",null)
    }
    @Composable fun ModelSurface(mod:Modifier) {
        Box(mod.clip(RoundedCornerShape(14.dp)).background(theme.panel)
            .border(1.dp,theme.line,RoundedCornerShape(14.dp))
            .semantics { contentDescription="Superficie del mapa corporal" },
            contentAlignment=Alignment.Center) {
            if(state.intValue<0){
                Column(Modifier.padding(12.dp),horizontalAlignment=Alignment.CenterHorizontally){
                    HText("No se pudo abrir el mapa. Tus zonas se conservan.",size=15)
                    HButton("Reintentar",Modifier.fillMaxWidth()) { state.intValue=0;generation++ }
                }
            }else key(generation) {
              AndroidView(modifier=Modifier.fillMaxSize().padding(2.dp),factory={ context ->
                object : WebView(context) {
                    override fun onTouchEvent(event: MotionEvent): Boolean {
                        parent?.requestDisallowInterceptTouchEvent(event.actionMasked != MotionEvent.ACTION_UP &&
                            event.actionMasked != MotionEvent.ACTION_CANCEL)
                        return super.onTouchEvent(event)
                    }
                    override fun onSizeChanged(w:Int,h:Int,oldw:Int,oldh:Int){
                        super.onSizeChanged(w,h,oldw,oldh)
                        if(w>0&&h>0)post{ if(web.value===this)renderViewport(this,w,h) }
                    }
                }.apply {
                    state.intValue=0;usedLocalFallback=false;web.value=this
                    setBackgroundColor(theme.panel.toArgb())
                    settings.apply {
                        javaScriptEnabled=true;allowFileAccess=false;allowContentAccess=false
                        allowFileAccessFromFileURLs=false;allowUniversalAccessFromFileURLs=false
                        domStorageEnabled=false;javaScriptCanOpenWindowsAutomatically=false
                        setSupportMultipleWindows(false);mixedContentMode=WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        blockNetworkLoads=true
                    }
                    val last=registration.bodyMapPayload
                    val palette=obj("light" to theme.isLight,"bg" to theme.hex("panel"),"text" to theme.hex("text")).toString()
                    fun markReady(){if(state.intValue==0){state.intValue=1;Log.i(TAG,"First model frame rendered")}}
                    addJavascriptInterface(object {
                        @JavascriptInterface fun snapshot():String=last
                        @JavascriptInterface fun nativeUi():Boolean=true
                        @JavascriptInterface fun palette():String=palette
                        @JavascriptInterface fun ready(){post { markReady() }}
                        @JavascriptInterface fun changed(payload:String){
                            if(payload.length<=256_000)post { registration.updateBodyMap(payload) }
                        }
                        @JavascriptInterface fun focus(index:Int){post { if(index>=0){active=index;editOpen=true} }}
                    },"HunterBodyMap")
                    webViewClient=object:WebViewClient(){
                        override fun shouldOverrideUrlLoading(view:WebView,request:WebResourceRequest)=true
                        override fun shouldInterceptRequest(view:WebView,request:WebResourceRequest):WebResourceResponse {
                            val url=request.url.toString()
                            val asset=when {
                                request.isForMainFrame&&url==BODY_MAP_URL -> BODY_MAP_PAGE_ASSET
                                request.isForMainFrame&&url==BODY_MAP_LOCAL_URL -> BODY_MAP_ASSET
                                !request.isForMainFrame&&url==BODY_MAP_SCRIPT_URL -> BODY_MAP_SCRIPT_ASSET
                                else -> null
                            }
                            if(request.method=="GET"&&asset!=null){
                                return try {
                                    Log.i(TAG,"Serving bundled viewer")
                                    WebResourceResponse(if(asset==BODY_MAP_SCRIPT_ASSET)"application/javascript" else "text/html","UTF-8",200,"OK",mapOf(
                                        "Cache-Control" to "no-store","X-Content-Type-Options" to "nosniff",
                                        "Content-Security-Policy" to "default-src 'none'; script-src 'self' 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; connect-src 'none'; frame-src 'none'; form-action 'none'; base-uri 'none'"
                                    ),context.assets.open(asset))
                                }catch(_:Exception){Log.w(TAG,"Bundled viewer missing");blocked(404)}
                            }
                            return blocked(403)
                        }
                        override fun onPageFinished(view:WebView,url:String){
                            if(url !in setOf(BODY_MAP_URL,BODY_MAP_LOCAL_URL))return
                            Log.i(TAG,"Bundled viewer load finished")
                            // Layout can settle after the WebView's first animation callback.
                            // Request an initial frame once attached, without treating page load as ready.
                            view.postDelayed({
                                if(state.intValue==0&&web.value===view){
                                    Log.i(TAG,"Native viewport px: "+view.width+"x"+view.height)
                                    renderViewport(view)
                                    view.evaluateJavascript("(()=>{const c=document.getElementById('model');return [typeof window.hunterBodyMapControl,typeof window.HunterBodyMap,c?.clientWidth||0,c?.clientHeight||0,innerWidth,innerHeight,document.title]})()"){
                                        Log.i(TAG,"Viewer bootstrap: "+it.take(180))
                                    }
                                }
                            },500)
                        }
                        override fun onReceivedError(view:WebView,request:WebResourceRequest,error:android.webkit.WebResourceError){
                            if(request.isForMainFrame&&state.intValue==0){
                                if(request.url.toString()==BODY_MAP_URL&&usedLocalFallback)return
                                Log.w(TAG,"Viewer load failed, code="+error.errorCode)
                                if(!tryLocal(view))state.intValue=-1
                            }
                        }
                        override fun onRenderProcessGone(view:WebView,detail:RenderProcessGoneDetail):Boolean{
                            Log.w(TAG,"Viewer render process ended");state.intValue=-1;return true
                        }
                    }
                    webChromeClient=object:WebChromeClient(){
                        override fun onReceivedTitle(view:WebView,title:String?){if(title=="hunter-body-map-ready")markReady()}
                        override fun onConsoleMessage(message:ConsoleMessage):Boolean{
                            if(message.messageLevel()==ConsoleMessage.MessageLevel.ERROR)Log.w(TAG,"Viewer script error at line "+message.lineNumber())
                            return true
                        }
                    }
                    loadUrl(BODY_MAP_URL)
                }
              },onRelease={view->
                if(web.value===view)web.value=null
                view.removeJavascriptInterface("HunterBodyMap")
                runCatching{view.stopLoading()}
                view.webChromeClient=null;view.webViewClient=WebViewClient();view.destroy()
              })
            }
            if(state.intValue==0)HText("Cargando mapa corporal…",size=14,color=theme.muted)
        }
    }
    @Composable fun PointList(mod:Modifier){
        Column(mod,verticalArrangement=Arrangement.spacedBy(5.dp)){
            Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
                HText("Mis puntos · ${rows.size}",Modifier.weight(1f),size=17,bold=true)
                HButton("Limpiar",enabled=rows.isNotEmpty()){replace(emptyList());active=0}
            }
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement=Arrangement.spacedBy(6.dp)){
                if(rows.isEmpty())HText("Toca una zona del cuerpo para marcarla.",size=15,color=theme.muted)
                rows.forEachIndexed{index,p->
                    val name=bodyPointName(registry,p)
                    val selected=index==active
                    HPanel(padding=8,decor=false){
                        Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,
                            horizontalArrangement=Arrangement.spacedBy(6.dp)){
                            Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFFF384E)))
                            Column(Modifier.weight(1f)){
                                HText(name,size=16,bold=true)
                                HText(bodyPointSummary(p),size=13,color=theme.muted)
                            }
                            HChip("Editar",selected=selected) { active=index;editOpen=true }
                            HChip("×"){replace(rows.filterIndexed{i,_->i!=index});active=if(index==active)-1 else if(index<active)active-1 else active}
                        }
                    }
                }
            }
        }
    }
    val focused=rows.getOrNull(active)
    if(editOpen&&focused!=null){
        val name=bodyPointName(registry,focused)
        Dialog(onDismissRequest={editOpen=false}){
            Column(Modifier.widthIn(max=480.dp).fillMaxWidth().padding(8.dp).hunterSystemWindowFrame().padding(14.dp)
                .verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(8.dp)){
                HunterCenteredWindowBanner("Condición de la zona")
                HPanel(padding=10,decor=false){
                    Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                        Box(Modifier.size(10.dp).clip(RoundedCornerShape(5.dp)).background(Color(0xFFFF384E)))
                        HText(name,size=19,bold=true)
                    }
                    HText("¿Qué presenta esta zona?",size=14,color=theme.muted)
                    for(group in listOf(listOf("mild" to "Molestia leve","pain" to "Dolor"),
                        listOf("fracture" to "Fractura","other" to "Otra condición"))){
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                            group.forEach{(condition,label)->HChip(label,focused.s("condition")==condition,
                                Modifier.weight(1f).semantics { contentDescription="$label en $name" }){
                                update(active){it.put("condition",condition);if(condition!="pain")it.put("painLevel","")}
                            }}
                        }
                    }
                    if(focused.s("condition")=="pain"){
                        HText("Intensidad del dolor",size=14,color=theme.muted)
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)){
                            listOf("moderate" to "Moderado","strong" to "Intenso").forEach{(level,label)->
                                HChip(label,focused.s("painLevel")==level,Modifier.weight(1f)){
                                    update(active){it.put("painLevel",level)}
                                }
                            }
                        }
                    }
                    HCheck("Lesión reciente",focused.b("recent")){update(active){it.put("recent",!it.b("recent"))}}
                    when{
                        !BodyMapRestrictions.complete(focused)->HText("Completa la condición para guardar.",size=13,color=theme.muted)
                        focused.b("recent")||focused.s("condition") in setOf("fracture","other")||focused.s("painLevel")=="strong"->
                            HText("Requiere valoración individual antes de generar ejercicios.",size=13,color=theme.muted)
                    }
                }
                HButton("Listo",Modifier.fillMaxWidth(),primary=true,
                    enabled=BodyMapRestrictions.complete(focused)){editOpen=false}
            }
        }
    }
    BoxWithConstraints(modifier) {
        val availableHeight=maxHeight
        if(maxWidth>=570.dp)Row(Modifier.fillMaxSize(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            Column(Modifier.weight(1f).fillMaxHeight(),verticalArrangement=Arrangement.spacedBy(5.dp)){
                HText(if(state.intValue==1)"Mapa listo · toca para marcar" else "Mapa corporal",size=13,color=theme.muted)
                ModelSurface(Modifier.fillMaxWidth().weight(1f))
            HText("Arrastra para girar · pellizca para acercar · dos dedos para mover",size=12,color=theme.muted)
            }
            PointList(Modifier.weight(1f).fillMaxHeight())
        }else Column(Modifier.fillMaxSize(),verticalArrangement=Arrangement.spacedBy(5.dp)){
            HText(if(state.intValue==1)"Mapa listo · toca para marcar" else "Mapa corporal",size=13,color=theme.muted)
            ModelSurface(Modifier.fillMaxWidth().weight(1f))
            HText("Arrastra para girar · pellizca para acercar · dos dedos para mover",size=12,color=theme.muted)
            PointList(Modifier.fillMaxWidth().height((availableHeight*.27f).coerceIn(116.dp,180.dp)))
        }
    }
}

private fun bodyPointName(registry:Map<String,JSONObject>,point:JSONObject):String{
    val region=registry[point.s("id")] ?: return point.s("id")
    val xyz=point.a("xyz");val x=xyz.optDouble(0);val z=xyz.optDouble(2)
    var name=region.s("name",point.s("id"))
    if(region.s("side").isBlank())name+=" · "+if(abs(x)<.004)"centro" else if(x>=0)"izquierda" else "derecha"
    val mid=when(region.s("part")){"wrist"->.06;"ankle"->-.012;else->0.0}
    if(region.s("surface").isBlank())name+=" · "+if(z>=mid)"anterior" else "posterior"
    return name
}

private fun bodyPointSummary(point:JSONObject):String{
    var label=when(point.s("condition","pending")){
        "mild"->"Molestia leve";"pain"->"Dolor";"fracture"->"Fractura";"other"->"Otra condición";else->"Seleccionar condición"
    }
    if(point.s("condition")=="pain")label+=when(point.s("painLevel")){"moderate"->" · moderado";"strong"->" · intenso";else->""}
    if(point.b("recent"))label+=" · Lesión reciente"
    return label
}

private fun blocked(status:Int)=WebResourceResponse("text/plain","UTF-8",status,
    if(status==404)"Not Found" else "Forbidden",emptyMap(),ByteArrayInputStream(byteArrayOf()))
