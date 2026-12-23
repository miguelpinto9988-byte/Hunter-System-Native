"""Offline regression checks for the shipped GLB and the viewer. No HTTP server."""
import base64
import json
import struct
from render_preview import assets, launch, sync_playwright, url

blob=(assets/'hunter-body-map-v1.glb').read_bytes()
html=(assets/'hunter-body-map-v1.html').read_text()
assert base64.b64encode(blob).decode() in html
magic,version,size,length=struct.unpack_from('<4sIII',blob)
assert (magic,version,size)==(b'glTF',2,len(blob))
doc=json.loads(blob[20:20+length])
assert len(doc['meshes'])==1 and len(doc['meshes'][0]['primitives'])==1
assert all('uri' not in x for x in doc['images']+doc['buffers'])
mesh=doc['meshes'][0]['primitives'][0]
assert 'emissiveTexture' in doc['materials'][mesh['material']]
triangles=doc['accessors'][mesh['indices']]['count']//3
index=doc['bufferViews'][mesh['extras']['triangleRegionsView']]
assert index['byteLength']==triangles
start=28+length+index['byteOffset']
used=set(blob[start:start+triangles])
ids=mesh['extras']['regionIds']
regions=json.loads((assets/'regiones-anatomicas-es.json').read_text())['regions']
assert {ids[i] for i in used}=={r['id'] for r in regions if not r.get('aggregate')}
assert len(ids)==len(set(ids))==len(regions)
report=dict(triangles=triangles,selectableIds=len(used),aggregateIds=len(ids)-len(used),
            glbBytes=size,htmlBytes=len(html.encode()),checks=[])
with sync_playwright() as engine:
    browser=engine.chromium.launch(**launch)
    report['chromium']=browser.version
    page=browser.new_page(viewport=dict(width=390,height=844),has_touch=True,
                          device_scale_factor=2,is_mobile=True,offline=True)
    errors=[]
    page.on('pageerror',lambda error: errors.append(str(error)))
    page.on('request',lambda r: errors.append(r.url) if r.url.startswith('http') else None)
    page.context.set_offline(True)
    session=page.context.new_cdp_session(page)
    session.send('Network.enable')
    session.send('Network.emulateNetworkConditions',dict(offline=True,latency=0,downloadThroughput=0,uploadThroughput=0))
    page.goto(url)
    page.wait_for_selector('#fallback',state='hidden',timeout=6000)
    js=page.evaluate
    assert js('location.protocol==="file:" && hit.some(i=>i>=0)')
    def settle():
        js('new Promise(r=>requestAnimationFrame(()=>requestAnimationFrame(()=>r(true))))')
    def tap(x,y,z=0):
        a,b=js('p=>{let [x,y]=project(p),r=canvas.getBoundingClientRect();return [r.x+x/ratio,r.y+y/ratio]}',[x,y,z])
        page.touchscreen.tap(a,b)
        settle()
        return js('marks[0]?.id')
    def button(key):
        page.tap('#'+key)
        settle()
    def check(name):
        print(name,flush=True)
        report['checks'].append(name)
    check('Apertura local sin WebGL y sin conexión')
    assert js('yaw>0 && yaw<1')
    button('front')
    assert tap(-.12,.52)=='knee_right_anterior'
    assert tap(.12,.52)=='knee_left_anterior'
    assert tap(.05,1.35)=='chest_anterior'
    assert js('marks.length===3 && marks.every(p=>{let [x,y]=project(p.xyz);return ctx.getImageData(x,y,1,1).data[0]>230})')
    page.screenshot(path='/tmp/mobile.png')
    button('plus')
    js('()=>{yaw=.32;request()}')
    settle()
    assert js('marks.every(p=>{let [x,y]=project(p.xyz);return ctx.getImageData(x,y,1,1).data[0]>230})')
    check('Puntos adheridos tras rotación parcial y aumento')
    button('back')
    assert js('marks.every(p=>{let [x,y]=project(p.xyz);return ctx.getImageData(x,y,1,1).data[0]<200})')
    assert tap(.12,.52)=='knee_left_posterior'
    assert tap(0,.99)=='sacrum'
    page.locator('.remove').first.tap()
    assert js('marks.length===4 && marks[0].id==="knee_left_posterior"')
    check('Selección múltiple, lateralidad, oclusión tras giro y eliminación individual')
    button('clear')
    button('side')
    assert tap(0,1.25,0)=='upper_arm_right_anterior' or js('marks[0].id==="upper_arm_right_posterior"')
    assert js('marks[0].xyz[0]<-.25')
    check('El brazo visible tiene prioridad sobre el torso y el brazo opuesto')
    button('clear')
    button('home')
    def touches(kind,*points):
        session.send('Input.dispatchTouchEvent',dict(type='touch'+kind,
                     touchPoints=[dict(x=x,y=y,id=i+1) for i,(x,y) in enumerate(points)]))
    touches('Start',(150,300),(230,300))
    for i in range(1,6):
        touches('Move',(150-15*i,300+8*i),(230+15*i,300+8*i))
    touches('End')
    settle()
    assert js('zoom>2.7 && dy>35 && !marks.length')
    touches('Start',(120,330))
    touches('Move',(200,355))
    touches('End')
    settle()
    assert js('yaw>.6 && pitch>.1 && !marks.length')
    button('home')
    button('spin')
    page.wait_for_function('yaw>0.05')
    button('spin')
    assert js('!spin')
    check('Pinza, desplazamiento, giro táctil, giro automático y ausencia de toques fantasma')
    button('front')
    js('()=>{zoom=9;allocate();dx=-S*.435/ratio;dy=-S*.10/ratio;request()}')
    settle()
    assert tap(.434,.763) in ('finger1_left_palm','finger1_left_dorsal')
    page.screenshot(path='/tmp/hand.png')
    button('home')
    js('()=>{pitch=Math.PI/2;zoom=8;allocate();dx=-S*.228/ratio;dy=-S*.14/ratio;request()}')
    settle()
    assert tap(.194,.02,.18)=='toe4_left_dorsal'
    page.screenshot(path='/tmp/foot.png')
    check('Selección ampliada de dedos de mano y pie')
    page.set_viewport_size(dict(width=844,height=390))
    settle()
    button('home')
    assert js('canvas.width>0 && document.documentElement.scrollWidth===innerWidth')
    assert not errors,errors
    check('Orientación horizontal, sin peticiones web ni errores de JavaScript')
    if 'data:image/png;base64,iVBOR' in html:
        static=browser.new_page(java_script_enabled=False,offline=True)
        static.goto(url)
        assert static.locator('#fallback img').evaluate('img=>img.naturalWidth')>0
        check('Imagen integrada en lectores sin JavaScript')
    browser.close()
(assets/'validation-report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
