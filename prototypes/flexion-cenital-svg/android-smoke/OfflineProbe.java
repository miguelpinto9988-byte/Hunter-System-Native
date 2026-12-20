package pe.hunter.offlineqa;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.ImageDecoder;
import android.graphics.drawable.AnimatedImageDrawable;
import android.media.MediaMetadataRetriever;
import android.media.MediaExtractor;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaFormat;
import android.media.Image;
import java.nio.ByteBuffer;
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
                checkVideo("codec.mp4");checkWebm();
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
    void checkWebm(){
        MediaExtractor demux=new MediaExtractor();
        MediaCodec decoder=null;
        try(AssetFileDescriptor fd=getAssets().openFd("codec.webm")){
            demux.setDataSource(fd.getFileDescriptor(),fd.getStartOffset(),fd.getLength());
            MediaFormat format=null;
            for(int i=0;i<demux.getTrackCount();i++){
                MediaFormat candidate=demux.getTrackFormat(i);
                if("video/x-vnd.on2.vp9".equals(candidate.getString(MediaFormat.KEY_MIME))){
                    format=candidate;demux.selectTrack(i);break;
                }
            }
            if(format==null)throw new IllegalStateException("VP9 track missing");
            format.setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible);
            decoder=MediaCodec.createDecoderByType("video/x-vnd.on2.vp9");
            decoder.configure(format,null,null,0);
            decoder.start();
            MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
            boolean inputEnded=false, outputEnded=false, blue=false, red=false;
            long deadline=android.os.SystemClock.elapsedRealtime()+6500;
            int frames=0;
            while(!outputEnded&&android.os.SystemClock.elapsedRealtime()<deadline){
                if(!inputEnded){
                    int a=decoder.dequeueInputBuffer(10000);
                    if(a>=0){
                        ByteBuffer in=decoder.getInputBuffer(a);
                        int len=demux.readSampleData(in,0);
                        if(len<0){
                            decoder.queueInputBuffer(a,0,0,0,MediaCodec.BUFFER_FLAG_END_OF_STREAM);
                            inputEnded=true;
                        }else{
                            decoder.queueInputBuffer(a,0,len,demux.getSampleTime(),0);
                            demux.advance();
                        }
                    }
                }
                int b=decoder.dequeueOutputBuffer(info,10000);
                if(b<0)continue;
                outputEnded=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
                if(info.size>0){
                    try(Image image=decoder.getOutputImage(b)){
                        if(image==null||image.getPlanes().length!=3)throw new IllegalStateException("no YUV output image");
                        int u=colorPlane(image.getPlanes()[1]),v=colorPlane(image.getPlanes()[2]);
                        if(info.presentationTimeUs<450000&&u>170&&v<145)blue=true;
                        if(info.presentationTimeUs>550000&&v>170&&u<145)red=true;
                        frames++;
                        if(frames==1||frames==8)Log.i(TAG,"VP9_SAMPLE pts="+info.presentationTimeUs+" U="+u+" V="+v);
                    }
                }
                decoder.releaseOutputBuffer(b,false);
            }
            if(!blue||!red||!outputEnded||frames<10)
                throw new IllegalStateException("frames="+frames+" blue="+blue+" red="+red+" eos="+outputEnded);
            Log.i(TAG,"PASS SYNTHETIC_NATIVE_CONTINUOUS_VP9_TWO_COLORS frames="+frames);
        }catch(Throwable e){Log.e(TAG,"VP9_EXCEPTION",e);miss("synthetic VP9 "+e);}
        finally{
            if(decoder!=null)try{decoder.release();}catch(Exception ignored){}
            demux.release();
        }
    }
    static int colorPlane(Image.Plane plane){
        return plane.getBuffer().get(10*plane.getRowStride()+10*plane.getPixelStride())&255;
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
