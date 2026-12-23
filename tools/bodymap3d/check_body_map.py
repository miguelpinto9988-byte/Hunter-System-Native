"""Offline regression checks for the shipped GLB and the viewer. No HTTP server."""
import base64
import json
import struct
import math
import re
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
# Validate exported triangles, including UV seams where glTF duplicates vertices.
def read(accessor):
    a=doc['accessors'][accessor]
    v=doc['bufferViews'][a['bufferView']]
    pos=28+length+v.get('byteOffset',0)+a.get('byteOffset',0)
    fmt={5123:'H',5125:'I',5126:'f'}[a['componentType']]
    dim={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4}[a['type']]
    size=struct.calcsize('<'+fmt)*a['count']*dim
    return list(struct.iter_unpack('<'+str(dim)+fmt,blob[pos:pos+size]))

positions=read(mesh['attributes']['POSITION'])
uv=read(mesh['attributes']['TEXCOORD_0'])
ix=[v for v, in read(mesh['indices'])]
assert len(positions)<65536 and doc['accessors'][mesh['indices']]['componentType']==5123
unique={}
vtx=[unique.setdefault(p,len(unique)) for p in positions]
edges=set()
for i in range(0,len(ix),3):
    a,b,c=(vtx[j] for j in ix[i:i+3])
    for p,q in ((a,b),(b,c),(c,a)):
        assert p!=q and (p,q) not in edges
        edges.add((p,q))
assert all((q,p) in edges for p,q in edges)
assert len(unique)-len(edges)//2+triangles==2
report['checks'].append('Superficie cerrada y consistente en el GLB exportado')
lattice={(u/4,v/4) for u in range(5) for v in range(5)}
for start in range(0,len(ix),96):
    block=ix[start:start+96]
    assert {uv[j] for j in block}==lattice
    for k in range(0,96,3):
        (u,v),(s,t),(x,y)=(uv[j] for j in block[k:k+3])
        assert abs((s-u)*(y-v)-(t-v)*(x-u))==1/16
report['quadrangularCells']=len(ix)//96
report['checks'].append('Retícula completa de celdas UV y subdivisiones sin colapsos')
turn=doc['animations'][0]['samplers'][0]
times=read(turn['input'])
rotations=read(turn['output'])
assert len(times)==len(rotations) and all(b>a for a,b in zip(times,times[1:]))
total=0
for a,b in zip(rotations,rotations[1:]):
    dot=sum(x*y for x,y in zip(a,b))
    total+=2*math.acos(min(1,abs(dot)))
assert abs(total-2*math.pi)<.02
assert abs(sum(x*y for x,y in zip(rotations[0],rotations[-1])))>.99999
report['turnSeconds']=round(times[-1][0]-times[0][0],3)
report['checks'].append('Giro de 360 grados con retorno a la orientación inicial')
def wait_for_value(page,expression,timeout=8):
    # Strict CSP forbids eval inside Playwright wait_for_function. Direct
    # evaluations through the test protocol do not weaken the shipped policy.
    import time
    deadline=time.monotonic()+timeout
    while time.monotonic()<deadline:
        if page.evaluate(expression):return
        time.sleep(.05)
    raise AssertionError("Timed out: "+expression)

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
    assert tap(.05,1.35)=='chest_anterior'
    assert js('marks.length===3')
    assert js("""()=>{
        const original=marks.slice();
        marks.length=0;
        const [x,y]=project([-.12,.52,0]);
        setView(Math.PI);  // no animation frame in between
        select(x/ratio,y/ratio);
        const ok=marks[0]?.id==='knee_left_posterior';
        marks.splice(0,marks.length,...original);
        setView(0);refresh();
        return ok;
    }""")
    settle()
    check('Sin duplicado exacto ni selección de un fotograma anterior')
    assert js('marks.every(p=>p.condition==="pending"&&!conditionComplete(p))')
    def edit_point(index, condition, intensity=None, recent=False):
        entry=page.locator('.entry').nth(index)
        toggle=entry.locator('.point-toggle')
        if toggle.get_attribute('aria-expanded')=='false': toggle.tap()
        entry.get_by_text(condition,exact=True).tap()
        if intensity: entry.get_by_text(intensity,exact=True).tap()
        if recent: entry.locator('input[type=checkbox]').check()
        settle()
    edit_point(0,'Molestia leve')
    edit_point(1,'Dolor','Moderado')
    edit_point(2,'Fractura',recent=True)
    assert js("""marks.map(p=>[p.condition,p.painLevel,p.recent]).join(';') ===
        'mild,,false;pain,moderate,false;fracture,,true'""")
    assert js('marks.every(conditionComplete)')
    check('Cada punto conserva su tipo, intensidad y lesión reciente por separado')
    snapshot=js('JSON.stringify(marks)')
    native=browser.new_page(viewport=dict(width=390,height=844),has_touch=True,
                             device_scale_factor=2,is_mobile=True,offline=True)
    native.add_init_script(script="window.HunterBodyMap={snapshot:()=>"+json.dumps(snapshot)+
                                ",changed:p=>{window.nativeSaved=JSON.parse(p)}}")
    native.goto(url)
    wait_for_value(native,'document.title==="hunter-body-map-ready"')
    assert native.evaluate('marks.length===3&&marks.every(p=>validSaved(p))')
    assert native.evaluate('marks[0].condition==="mild"&&marks[1].painLevel==="moderate"&&marks[2].condition==="fracture"&&marks[2].recent')
    entry=native.locator('.entry').first
    entry.locator('.point-toggle').tap()
    entry.get_by_text('Otra condición',exact=True).tap()
    assert native.evaluate('nativeSaved[0].condition==="other"&&nativeSaved[1].condition==="pain"')
    native.screenshot(path='/tmp/bodymap-per-point-native.png')
    check('Otra condición editada sin alterar los otros dos puntos')
    native.locator('#clear').tap()
    assert native.evaluate('nativeSaved.length===0')
    native.close()
    check('Restauración de coordenadas y guardado por el puente nativo')
    # Native controls mode exposes only the model and obeys the profile's palette.
    for light,palette in [(True,dict(light=True,bg="#F2F5F9",text="#142439")),
                          (False,dict(light=False,bg="#1B1E23",text="#F1F4FA"))]:
        surface=browser.new_page(viewport=dict(width=390,height=480),has_touch=True,
            device_scale_factor=2,is_mobile=True,offline=True)
        surface.add_init_script(script="window.HunterBodyMap={nativeUi:()=>true,palette:()=>"+
            json.dumps(json.dumps(palette))+",snapshot:()=> '[]',ready:()=>window.rendered=true,"+
            "changed:p=>window.nativeRows=JSON.parse(p),focus:i=>window.nativeFocus=i,camera:(v,p,s)=>window.nativeCamera=[v,p,s]}")
        surface.goto(url)
        wait_for_value(surface,'window.rendered===true')
        assert surface.evaluate('document.body.classList.contains("native-controls")&&getComputedStyle(document.querySelector("aside")).display==="none"')
        assert surface.evaluate('getComputedStyle(document.querySelector("nav")).display==="none"&&lightModel')==light
        assert surface.evaluate('getComputedStyle(document.querySelector("section")).backgroundColor')==(
            "rgb(242, 245, 249)" if light else "rgb(27, 30, 35)")
        surface.evaluate('hunterBodyMapControl("front")')
        wait_for_value(surface,'nativeCamera?.[0]==="front"')
        x,y=surface.evaluate('()=>{const [x,y]=project([.12,.52,0]);return [x/ratio,y/ratio]}')
        surface.touchscreen.tap(x,y)
        wait_for_value(surface,'nativeRows?.length===1&&nativeFocus===0')
        assert surface.evaluate('nativeRows[0].id==="knee_left_anterior"&&nativeRows[0].condition==="pending"')
        surface.evaluate('()=>{const p=nativeRows[0];hunterBodyMapControl("replace",[{...p,condition:"mild",painLevel:"",recent:false}])}')
        assert surface.evaluate('marks[0].condition==="mild"&&nativeRows[0].condition==="pending"')
        surface.evaluate('hunterBodyMapControl("back")')
        wait_for_value(surface,'nativeCamera?.[0]==="back"')
        surface.evaluate('hunterBodyMapControl("front")')
        wait_for_value(surface,'nativeCamera?.[0]==="front"')
        surface.screenshot(path=("/tmp/bodymap-native-light.png" if light else "/tmp/bodymap-native-dark.png"))
        surface.close()
    check('Lienzo nativo claro y oscuro sin controles HTML; cámara, enfoque y edición desde Compose simulados')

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
    assert js('zoom>2.7 && !marks.length')
    # The zoom anchor depends on panel height. Test pure translation separately,
    # with identical separation before and after the gesture.
    before=js('[zoom,dx,dy]')
    touches('Start',(150,280),(230,280))
    touches('Move',(150,322),(230,322))
    touches('End')
    settle()
    after=js('[zoom,dx,dy]')
    assert abs(after[0]-before[0])<.03 and after[2]-before[2]>35 and js('!marks.length'), (before,after)
    touches('Start',(120,330))
    touches('Move',(200,355))
    touches('End')
    settle()
    assert js('yaw>.6 && pitch>.1 && !marks.length')
    button('home')
    button('spin')
    wait_for_value(page,'yaw>0.05')
    button('spin')
    assert js('!spin')
    check('Pinza, desplazamiento, giro táctil, giro automático y ausencia de toques fantasma')
    button('front')
    def focus(side,x,y,scale,angle=0,tilt=0):
        js('''([x,y,f,a,b])=>{
            zoom=f;yaw=a;pitch=b;dx=dy=0;allocate();
            const [px,py]=project([x,y,0]);dx=(cx-px)/ratio;dy=(cy-py)/ratio;
            if(b)dy=-S*.17*Math.sin(b)/ratio;
            request()
        }''',[side*x,y,scale,angle,tilt])
        settle()
    for s,lateral in [(1,'left'),(-1,'right')]:
        focus(s,.41,.81,6)
        for digit,x,y in [('thumb',.362,.852),('finger0',.395,.776),('finger1',.412,.763),
                          ('finger2',.429,.768),('finger3',.443,.772)]:
            actual=tap(x*s,y)
            assert actual==f'{digit}_{lateral}_dorsal', (digit,actual)
        if s==1:
            page.screenshot(path='/tmp/hand.png')
        assert tap(.407*s,.848)==f'hand_{lateral}_dorsal'
        focus(s,.41,.81,6,3.14159265)
        assert tap(.416*s,.846)==f'hand_{lateral}_palm'
        for sign,face in [(1,'dorsal'),(-1,'plantar')]:
            focus(s,.228,.02,7,0,sign*1.5707963)
            for j,(x,z) in enumerate([(.268,.146),(.251,.157),(.233,.168),(.214,.18),(.191,.19)]):
                actual=tap(s*x,.02,z)
                assert actual==f'toe{j}_{lateral}_{face}',(j,actual)
            if s==sign==1:
                page.screenshot(path='/tmp/foot.png')
        button('clear')
    check('Los 20 dedos por separado, palma y dorso, vista superior y plantar de los pies')
    button('home')
    detail=js('''()=>{
        const visible=new Set();
        for(const [a,b] of [[0,0],[Math.PI,0],[-1.57,0],[1.57,0],[0,1.57],[0,-1.57],[.7,0],[-.7,0],[2.3,0],[-2.3,0]]){
            yaw=a; pitch=b;draw(0);
            for(const tri of hit)if(tri>=0)visible.add(R[tri]);
        }
        return [visible.size,quick.length/3];
    }''')
    report['visibleIds'],report['movingTriangles']=detail
    assert detail==[len(used),triangles//4],detail
    check('Cobertura de todos los identificadores de superficie desde diez vistas')
    button('home')
    # Compare the visible fragment with the 3D position kept after returning from a spin.
    button('spin')
    wait_for_value(page,'coarse && yaw>.05')
    button('spin')
    settle()
    assert js('!coarse && !spin')
    assert tap(.055,1.375,.13)=='chest_anterior'
    check('Selección sobre la geometría completa después del giro simplificado')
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
    # Mirror the exact Android allowlisted virtual assets: no external network.
    nativeHtml=(assets/'hunter-body-map-native.html').read_text()
    nativeScript=(assets/'hunter-body-map-native.js').read_text()
    assert re.search(r'<script>\n(.*?)\n</script>',html,re.S)[1]+'\n'==nativeScript
    assert '<script src="native.js"></script>' in nativeHtml
    for light in [True,False]:
        v=browser.new_page(viewport=dict(width=282,height=330),has_touch=True,device_scale_factor=2,is_mobile=True,offline=True)
        origin='https://hunter-body-map.local/'
        def local(route):
            endings={'viewer.html':(nativeHtml,'text/html'),'native.js':(nativeScript,'application/javascript')}
            ending=route.request.url.removeprefix(origin)
            if ending in endings:
                body,mime=endings[ending]
                route.fulfill(status=200,body=body,content_type=mime)
            else: route.abort()
        v.route('**/*',local)
        palette=dict(light=light,bg='#F2F5F9' if light else '#1B1E23',text='#142439' if light else '#F1F4FA')
        v.add_init_script(script="window.HunterBodyMap={nativeUi:()=>true,palette:()=>"+json.dumps(json.dumps(palette))+
            ",snapshot:()=> '[]',ready:()=>window.rendered=true,changed:p=>window.nativeRows=JSON.parse(p),focus:i=>window.nativeFocus=i}")
        v.goto(origin+'viewer.html')
        wait_for_value(v,'window.rendered===true')
        assert v.evaluate('hit.some(i=>i>=0)&&canvas.clientHeight>300')
        v.evaluate('()=>{canvas.parentElement.style.height="0px";hunterBodyMapDraw(282,330)}')
        assert v.evaluate('canvas.clientHeight===330&&hit.some(i=>i>=0)')
        assert v.evaluate('getComputedStyle(document.querySelector("nav")).display==="none"&&getComputedStyle(document.querySelector(".stack")).display==="none"')
        cd=v.context.new_cdp_session(v)
        def gesture(kind,*points):
            cd.send('Input.dispatchTouchEvent',dict(type='touch'+kind,touchPoints=[dict(x=x,y=y,id=i+1) for i,(x,y) in enumerate(points)]))
        old=v.evaluate('yaw')
        gesture('Start',(105,155));gesture('Move',(170,155));gesture('End')
        assert v.evaluate('Math.abs(yaw-'+str(old)+')>.5 && marks.length===0')
        gesture('Start',(110,160),(170,160));gesture('Move',(80,168),(202,168));gesture('End')
        assert v.evaluate('zoom>1.8&&marks.length===0')
        before=v.evaluate('[zoom,dx,dy]')
        gesture('Start',(100,130),(180,130));gesture('Move',(100,170),(180,170));gesture('End')
        after=v.evaluate('[zoom,dx,dy]')
        assert abs(after[0]-before[0])<.03 and after[2]-before[2]>30 and v.evaluate('marks.length===0')
        v.evaluate('()=>{setView(0);zoom=1;dx=dy=0;hunterBodyMapDraw()}')
        x,y=v.evaluate('()=>{const [x,y]=project([.12,.52,0]);return [x/ratio,y/ratio]}')
        v.touchscreen.tap(x,y)
        wait_for_value(v,'nativeRows?.length===1&&nativeFocus===0')
        v.close()
    check('Arrastre, pellizco y desplazamiento multitáctil sin marcas falsas en origen Android nativo; selección exacta posterior')
    browser.close()
(assets/'validation-report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n')
