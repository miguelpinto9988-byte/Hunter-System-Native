package com.huntersystem.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.MotionEvent
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.RenderProcessGoneDetail
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import java.io.ByteArrayInputStream

private const val BODY_MAP_URL = "https://hunter-body-map.local/viewer.html"
private const val BODY_MAP_ASSET = "bodymap3d/hunter-body-map-v1.html"

/** A single offline origin; the JS bridge cannot read any other profile information. */
@SuppressLint("SetJavaScriptEnabled", "AddJavascriptInterface")
@Composable
internal fun BodyMapProfileViewer(registration: ProfileRegistration, modifier: Modifier) {
    val state = remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        delay(15_000)
        if (state.value == 0) state.value = -1
    }
    Column(modifier) {
        if(state.value<0) {
            HNotice("No se pudo abrir el mapa. Las zonas guardadas se conservan. Cierra y vuelve a abrir esta ventana.")
        } else {
            AndroidView(modifier = Modifier.fillMaxSize(), factory = { context ->
                object : WebView(context) {
                    override fun onTouchEvent(event: MotionEvent): Boolean {
                        parent?.requestDisallowInterceptTouchEvent(
                            event.actionMasked != MotionEvent.ACTION_UP && event.actionMasked != MotionEvent.ACTION_CANCEL)
                        return super.onTouchEvent(event)
                    }
                }.apply {
                    contentDescription = "Mapa corporal 3D interactivo"
                    setBackgroundColor(Color.rgb(5,12,23))
                    settings.apply {
                        javaScriptEnabled = true
                        allowFileAccess = false
                        allowContentAccess = false
                        domStorageEnabled = false
                        javaScriptCanOpenWindowsAutomatically = false
                        setSupportMultipleWindows(false)
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        blockNetworkLoads = true
                    }
                    val last = registration.bodyMapPayload
                    addJavascriptInterface(object {
                        @JavascriptInterface fun snapshot(): String = last
                        @JavascriptInterface fun changed(payload: String) {
                            if(payload.length <= 256_000) post { registration.updateBodyMap(payload) }
                        }
                    }, "HunterBodyMap")
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) = true
                        override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse {
                            if (request.isForMainFrame && request.method == "GET" &&
                                request.url.toString() == BODY_MAP_URL) {
                                return try {
                                    WebResourceResponse("text/html", "UTF-8", 200, "OK", mapOf(
                                        "Cache-Control" to "no-store",
                                        "X-Content-Type-Options" to "nosniff",
                                        "Content-Security-Policy" to "default-src 'none'; script-src 'unsafe-inline'; style-src 'unsafe-inline'; img-src data:; connect-src 'none'; frame-src 'none'; form-action 'none'; base-uri 'none'"
                                    ), context.assets.open(BODY_MAP_ASSET))
                                } catch (_: Exception) { blocked(404) }
                            }
                            return blocked(403)
                        }
                        override fun onReceivedError(view:WebView,request:WebResourceRequest,error:android.webkit.WebResourceError) {
                            if(request.isForMainFrame) state.value=-1
                        }
                        override fun onRenderProcessGone(view:WebView,detail:RenderProcessGoneDetail):Boolean {
                            state.value=-1
                            return true
                        }
                    }
                    webChromeClient=object:WebChromeClient(){
                        override fun onReceivedTitle(view:WebView,title:String?){
                            if(title=="hunter-body-map-ready"){view.contentDescription="Mapa corporal 3D listo";state.value=1}
                        }
                    }
                    loadUrl(BODY_MAP_URL)
                }
            }, onRelease = { view ->
                view.removeJavascriptInterface("HunterBodyMap")
                runCatching { view.stopLoading() }
                view.webChromeClient=null
                view.webViewClient=WebViewClient()
                view.destroy()
            })
        }
    }
}

private fun blocked(status:Int) = WebResourceResponse("text/plain","UTF-8",status,
    if(status==404)"Not Found" else "Forbidden",emptyMap(),ByteArrayInputStream(byteArrayOf()))
