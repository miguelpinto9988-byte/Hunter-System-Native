"""Monta un único HTML sin red a partir del visor privado compatible con equipo."""
from pathlib import Path
from atleta import enc, token, digest

VIEW = Path(__file__).with_name("panel.html")

def build(template, motions):
    assert digest(template.encode())=='e17dde2b998f46b98e0a4bdd87c46a4023e591f281bf97449e841de72127a6fb'
    html = VIEW.read_text(encoding='utf8')+'\n'+template[template.index('<script id="binary"'):]
    def edit(old,new):
        nonlocal html
        assert html.count(old)==1, old[:50]
        html = html.replace(old,new)
    edit(token(html,'motions'),enc(motions))
    edit('if(stamp!==null)now=(now+Math.min(.1,(ts-stamp)/1000)*rate)%motion.dur;',"""if(stamp!==null){
        now+=Math.min(.1,(ts-stamp)/1000)*rate;
        if(now>=motion.dur){
            if(motion.once){now=motion.dur;playback(false);return}
            now%=motion.dur;
        }
    }""")
    edit("onclick=()=>playback(!moving)","onclick=()=>{if(!moving&&now>=motion.dur-.00001)now=0;playback(!moving)}")
    edit("if(motion.id==='singlecalf'){camera.yaw=69;camera.pitch=10;renderHere();}","")
    edit("const v={front:[0,8],diag:[38,20],side:[90,3.3],top:[0,89.9]}[key];","""const v={front:[0,5],diag:[[26,14],[60,15],[36,9],[34,12]][current],side:[90,4],top:[0,89.9]}[key];""")
    edit("poseCamera(motion.side_alt?'front':motion.horiz?'side':'diag');","""$('count').textContent=String(index+1).padStart(2,'0')+' / 04';
    $('name').textContent=motion.name;
    pick.selectedIndex=current;
    closeup=false;
    $('closeup').setAttribute('aria-pressed','false');
    $('closeup').textContent='Enfocar brazos';
    settings.centro=[[0,.735,.134],[0,.545,.865],[0,.92,.032],[0,1.105,.02]][index];
    settings.alto=[1.76,1.93,2.15,2.46][index];
    settings.ancho=[1.5,3.57,1.7,1.22][index];
    poseCamera('diag');""")
    edit('pick.onchange=()=>change(pick.selectedIndex);',"""pick.onchange=()=>change(pick.selectedIndex);
    $('prev').onclick=()=>change((current+clips.length-1)%clips.length);
    $('next').onclick=()=>change((current+1)%clips.length);
    """)
    edit("center[1]-=.064*top;", """if (current===1){
        const depth=Math.abs(Math.cos(a)), horizontal=Math.abs(Math.sin(a));
        center[1]=.60;
        center[2]=.940+.235*depth*(1-top);
        span=Math.max(1.73+1.96*top+.67*depth, (1.14+2.44*horizontal)/aspect)/cam.zoom;
    } else {
        center[1]-=.064*top;
        if(current===2)span=Math.max(2.13,Math.max(1.26,1.75*Math.abs(az)+.13*Math.abs(ax))/aspect)/cam.zoom;
        if(current===0)span=Math.max(1.82+.14*top,1.56/aspect)/cam.zoom;
    }""")
    edit('normalize(mat3(propMatrix)*n)','normalize(transpose(inverse(mat3(propMatrix)))*n)')
    edit('col=tone*(.62+.38*max(dot(normal,normalize(vec3(.45,.85,.45))),0.));',"""vec3 L=normalize(vec3(.50,.90,.57));
  vec3 V=normalize(back);
  col=tone*(.52+.52*max(dot(normal,L),0.)) + vec3(.19,.25,.29)*pow(max(0.,dot(normal,normalize(L+V))),30.)
      + vec3(.10,.17,.19)*pow(1.-max(0.,dot(normal,V)),3.);""")
    edit('vec2 plate=(xy-vec2(0.,-.10))*.52;','vec2 plate=(xy-vec2(0.,.91))*vec2(.70,.302);')
    edit('vec2 broad=(xy-vec2(0.,-.19))*vec2(1.1,.32);',"""vec2 broad=(xy-vec2(0.,-.27))*vec2(1.08,.60);
  vec2 chair=(xy-vec2(0.,-.39))*vec2(.88,1.);
  vec2 shoe=(vec2(abs(xy.x),xy.y)-vec2(.207,.49))*vec2(1.3,.61);
  shadow+=.56*exp(-dot(chair,chair)*26.)+.62*exp(-dot(shoe,shoe)*160.);""")
    html = html.replace('==0?-2.:2.', '==0?-3.:3.')
    html = html.replace('.23*ring+.091*groove+.24*ticks','.43*ring+.18*groove+.33*ticks')
    html = html.replace('.23*edge+.091*outside+.24*ticks','.43*edge+.18*outside+.33*ticks')
    edit('gl.uniform1f(floor.u.palmX,settings.palmX??.265);',"""gl.uniform1f(floor.u.palmX,current===1?mixGear(settings.gear.nodes[0].tracks[0],t)[2]:[.308,0,.178,.174][current]);""")
    edit('vec2 d=xy-vec2(.197*s,0.);','vec2 d=xy-vec2(palmX*s,0.);')
    start = html.index('  for(int i=-1;i<=1;i+=2){',html.index('if(invisibleFloor>.5)'))
    end = html.index('  vec2 broad=',start)
    html = html[:start]+html[end:]
    edit('float shadow=0.;',"""vec2 runner=vec2(abs(xy.x)-.170,max(abs(xy.y-palmX)-.205,0.));
  float shadow=.60*exp(-dot(runner,runner)*180.);""")
    edit('vec2 uv=xy-vec2(0.,.032);','vec2 uv=(xy-vec2(0.,.032))*(palmX>.29?.78:1.);')
    edit("function change(index,mirror=false){if(!model||!clips[index])return;", """function change(index,mirror=false){
        if(!model||!clips[index])return;
        if(motion?.once && now>=motion.dur && !matchMedia('(prefers-reduced-motion: reduce)').matches) moving=true;
        """)
    edit('</html>','</body></html>')
    return html
