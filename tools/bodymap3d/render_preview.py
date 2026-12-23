"""Render the actual local viewer, including the fallback image for non-JS previews."""
from pathlib import Path
from playwright.sync_api import sync_playwright
import os

assets=Path(__file__).resolve().parents[2]/'app/src/main/assets/bodymap3d'
url=(assets/'hunter-body-map-v1.html').as_uri()
launch=dict(executable_path=os.getenv('CHROMIUM'),args=['--no-sandbox','--disable-gpu','--disable-webgl','--disable-dev-shm-usage'])

if __name__=='__main__':
    with sync_playwright() as engine:
        browser=engine.chromium.launch(**launch)
        page=browser.new_page(viewport=dict(width=1100,height=900),offline=True)
        page.on('pageerror',lambda error: print(error))
        page.goto(url)
        page.wait_for_selector('#fallback',state='hidden',timeout=5000)
        page.screenshot(path='/tmp/front.png')
        page.screenshot(path='/tmp/poster.png',clip=dict(x=191,y=110,width=410,height=725))
        for key in ['side','back']:
            page.click('#'+key)
            page.wait_for_timeout(180)
            page.screenshot(path='/tmp/'+key+'.png',clip=dict(x=173,y=110,width=450,height=725))
        # Capture two real camera poses using sample picks only in this test instance.
        page.set_viewport_size(dict(width=1120,height=1370))
        style="""
            body{background:radial-gradient(ellipse at 40% 70%,#041d38,#010e21 84%)}
            main,header{display:none}
            #poses{position:absolute;inset:0}
            #poses h1{font:700 32px system-ui;text-align:center;letter-spacing:2px;
                      margin:54px auto;color:#f0f8ff}
            #poses h1:before,#poses h1:after{display:inline-block;content:"";
                      background:linear-gradient(90deg,transparent,#ff3244);
                      width:85px;height:3px;vertical-align:middle;margin:0 25px}
            #poses h1:after{transform:rotate(180deg)}
            #poses canvas{position:absolute;top:79px;left:-60px;width:740px;height:1230px}
            #poses canvas.rear{top:161px;left:514px;width:650px;height:1060px}
        """
        page.evaluate("""css=>{
            const stylesheet=document.createElement('style');
            stylesheet.textContent=css;
            document.head.append(stylesheet);
            const gallery=document.createElement('div');
            gallery.id='poses';
            gallery.innerHTML='<h1>HOLOGRAMA AZUL · RETÍCULA CUADRADA</h1>';
            document.body.append(gallery);
            gallery.append(canvas);
            function tapPoint(x,y,z){
                const [px,py]=project([x,y,z]);
                select(px/ratio,py/ratio);
            }
            yaw=.43;pitch=.045;draw(0);
            tapPoint(-.227,1.416,.04);
            tapPoint(.134,.515,.067);
            if(marks.length!==2) throw Error('Missing picks');
            draw(0);
            const first=canvas.cloneNode();
            first.getContext('2d').drawImage(canvas,0,0);
            gallery.prepend(first);
            canvas.className='rear';
            marks.length=0;
            yaw=Math.PI;pitch=.018;draw(0);
            tapPoint(0,1.115,-.10);
            if(marks.length!==1) throw Error('Missing lumbar pick');
            draw(0);
        }""",style)
        page.wait_for_timeout(200)
        page.screenshot(path='/tmp/holograma.png')
        browser.close()
