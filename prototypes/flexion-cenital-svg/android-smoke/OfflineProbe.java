package pe.hunter.offlineqa;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.media.MediaMetadataRetriever;
import android.content.res.AssetFileDescriptor;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;

public final class OfflineProbe extends Activity {
    static final String TAG="HunterOfflineQA";
    final Handler ui=new Handler(Looper.getMainLooper());
    final ArrayList<String> errors=new ArrayList<>();
    WebView view;
    int stage=0, external=0;
    boolean finished=false;
    static final String ROOT="file:///android_asset/";
    static final String SVG=ROOT+"index.html";
    static final String CANVAS=ROOT+"canvas-study.html";

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        view=new WebView(this);
        setContentView(view);
        view.getSettings().setJavaScriptEnabled(true);
        view.getSettings().setAllowFileAccess(false);
        view.getSettings().setAllowContentAccess(false);
        view.getSettings().setBlockNetworkLoads(true);
        view.setWebChromeClient(new WebChromeClient(){
            @Override public boolean onConsoleMessage(ConsoleMessage m) {
                if(m.messageLevel()==ConsoleMessage.MessageLevel.ERROR)
                    Log.i(TAG,"JS_ERROR "+m.lineNumber()+" "+m.message());
                return true;
            }
        });
        view.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){
                String url=r.getUrl().toString();
                if(url.startsWith(ROOT))return null;
                external++;
                Log.e(TAG,"EXTERNAL_BLOCKED "+url);
                return new WebResourceResponse("text/plain","utf-8",new ByteArrayInputStream(new byte[0]));
            }
            @Override public void onPageFinished(WebView w,String url){
                if(url.equals(SVG)&&stage==0){stage=1;runSvg();}
                else if(url.equals(CANVAS)&&stage==2){stage=3;runCanvas();}
            }
        });
        String ua=view.getSettings().getUserAgentString();
        Log.i(TAG,"SDK="+Build.VERSION.SDK_INT+" UA="+ua);
        if(Build.VERSION.SDK_INT>=26&&WebView.getCurrentWebViewPackage()!=null)
            Log.i(TAG,"WEBVIEW="+WebView.getCurrentWebViewPackage().versionName);
        if(checkSelfPermission(android.Manifest.permission.INTERNET)!=android.content.pm.PackageManager.PERMISSION_DENIED)
            miss("Internet permission must be absent");
        ui.postDelayed(()->{if(!finished){miss("watchdog; stage="+stage);finishReport();}},45000);
        view.loadUrl(SVG);
    }
    void miss(String message){errors.add(message);Log.e(TAG,"FAIL "+message);}
    void expect(String label,String js,Runnable next){
        view.evaluateJavascript(js,val->{
            if("true".equals(val))Log.i(TAG,"PASS "+label);
            else miss(label+" returned "+val);
            if(!finished)next.run();
        });
    }
    void runSvg(){
        String js="(function(){try{"+
            "var range=document.getElementById('range'), panel=document.getElementById('techProfile');"+
            "var play=document.getElementById('play'), phase=document.getElementById('phase');"+
            "panel.open=true; range.value='500'; range.dispatchEvent(new Event('input'));"+
            "var down=phase.textContent.indexOf('Punto m')>=0 && !!document.getElementById('techBody').getAttribute('d');"+
            "var shirt=document.getElementById('shirt').getAttribute('d');"+
            "document.getElementById('restart').click();"+
            "var reset=range.value==='0' && shirt!==document.getElementById('shirt').getAttribute('d');"+
            "play.click(); var playing=play.textContent==='Pausar';play.click();"+
            "return down&&reset&&playing&&play.textContent==='Reproducir';"+
            "}catch(e){console.error(String(e));return false;}})()";
        expect("SVG_SEEK_PROFILE_PLAY_PAUSE_RESET",js,()->{stage=2;view.loadUrl(CANVAS);});
    }
    void runCanvas(){
        String js="(function(){try{"+
            "var seek=document.getElementById('seek'), phase=document.getElementById('phase');"+
            "var cv=document.getElementById('cv'), play=document.getElementById('play');"+
            "var initial=cv.toDataURL();seek.value='500';seek.dispatchEvent(new Event('input'));"+
            "var down=phase.textContent.indexOf('Punto m')>=0 && initial!==cv.toDataURL();"+
            "var top=cv.toDataURL();document.getElementById('side').click();"+
            "var profile=top!==cv.toDataURL()&&document.getElementById('side').getAttribute('aria-pressed')==='true';"+
            "document.getElementById('top').click();document.getElementById('reset').click();"+
            "var reset=seek.value==='0'&&initial===cv.toDataURL();"+
            "play.click();var playing=play.textContent==='Pausar';play.click();"+
            "return down&&profile&&reset&&playing&&play.textContent==='Reproducir';"+
            "}catch(e){console.error(String(e));return false;}})()";
        expect("CANVAS_SEEK_PROFILE_PLAY_PAUSE_RESET",js,()->{
            stage=4;
            new Thread(()->{
                checkVideo("codec.mp4");checkVideo("codec.webm");
                if(Build.VERSION.SDK_INT>=28){
                    try{Api28.webp(this);Log.i(TAG,"PASS SYNTHETIC_NATIVE_WEBP_ANIMATED_DECODER");}
                    catch(Throwable e){Log.e(TAG,"WEBP_EXCEPTION",e);miss("synthetic animated WebP "+e);}
                }else Log.i(TAG,"NOT_AVAILABLE NATIVE_WEBP_IMAGEDECODER_API_28_MIN");
                ui.post(this::finishReport);
            },"native-codecs").start();
        });
    }
    void checkVideo(String asset){
        MediaMetadataRetriever r=new MediaMetadataRetriever();
        try(AssetFileDescriptor fd=getAssets().openFd(asset)){
            r.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
            Bitmap first=r.getFrameAtTime(150000,MediaMetadataRetriever.OPTION_CLOSEST);
            Bitmap second=r.getFrameAtTime(850000,MediaMetadataRetriever.OPTION_CLOSEST);
            if(first==null||second==null)throw new IllegalStateException("no decoded frames");
            int blue=first.getPixel(20,20), red=second.getPixel(20,20);
            if(Color.blue(blue)<100||Color.red(red)<100||Color.red(blue)>100||Color.blue(red)>100)
                throw new IllegalStateException("two different timed colors not observed");
            first.recycle();second.recycle();
            Log.i(TAG,"PASS SYNTHETIC_NATIVE_TWO_COLOR_FRAMES "+asset);
        }catch(Throwable e){Log.e(TAG,"VIDEO_EXCEPTION",e);miss("synthetic "+asset+" "+e);}
        finally{try{r.release();}catch(Exception ignored){}}
    }
    void finishReport(){
        if(finished)return;
        finished=true;
        if(external!=0)miss("asset content attempted "+external+" external requests");
        else Log.i(TAG,"PASS NO_EXTERNAL_REQUESTS_AND_NO_INTERNET_PERMISSION");
        if(errors.isEmpty())Log.i(TAG,"HUNTER_OFFLINE_QA_PASS sdk="+Build.VERSION.SDK_INT);
        else Log.e(TAG,"HUNTER_OFFLINE_QA_FAIL sdk="+Build.VERSION.SDK_INT+" "+errors);
    }
    static class Api28 {
        static void webp(Activity a) throws Exception {
            android.graphics.drawable.Drawable d=ImageDecoder.decodeDrawable(ImageDecoder.createSource(a.getAssets(),"codec.webp"));
            if(!(d instanceof AnimatedImageDrawable)||d.getIntrinsicWidth()!=64||d.getIntrinsicHeight()!=64)
                throw new IllegalStateException("no matching animated drawable");
        }
    }
}
