(()=>{var xi={LEFT:0,MIDDLE:1,RIGHT:2,ROTATE:0,DOLLY:1,PAN:2},yi={ROTATE:0,PAN:1,DOLLY_PAN:2,DOLLY_ROTATE:3},zd=0,Rc=1,kd=2;var Pr=1,Hd=2,zn=3,En=0,Wt=1,mn=2,ni=0,Di=1,Cc=2,Pc=3,Ic=4,Vd=5,hi=100,Gd=101,jd=102,Wd=103,Xd=104,qd=200,Yd=201,Zd=202,Kd=203,go=204,_o=205,Jd=206,$d=207,Qd=208,eu=209,tu=210,nu=211,iu=212,su=213,ru=214,Fo=0,Oo=1,Bo=2,Ni=3,zo=4,ko=5,Ho=6,Vo=7,Lc=0,ou=1,au=2,ii=0,cu=1,lu=2,du=3,Go=4,uu=5,hu=6,fu=7,vc="attached",pu="detached",Dc=300,ji=301,Wi=302,jo=303,Wo=304,Ir=306,fi=1e3,Dn=1001,ys=1002,Lt=1003,Xo=1004;var Xi=1005;var Vt=1006,Ns=1007;var Rn=1008;var Cn=1009,Nc=1010,Uc=1011,Us=1012,qo=1013,vi=1014,gn=1015,Fs=1016,Yo=1017,Zo=1018,Os=1020,Fc=35902,Oc=35899,Bc=1021,zc=1022,on=1023,vs=1026,Bs=1027,Ko=1028,Jo=1029,kc=1030,$o=1031;var Qo=1033,Lr=33776,Dr=33777,Nr=33778,Ur=33779,ea=35840,ta=35841,na=35842,ia=35843,sa=36196,ra=37492,oa=37496,aa=37808,ca=37809,la=37810,da=37811,ua=37812,ha=37813,fa=37814,pa=37815,ma=37816,ga=37817,_a=37818,xa=37819,ya=37820,va=37821,ba=36492,Ma=36494,Sa=36495,Ea=36283,Ta=36284,wa=36285,Aa=36286,qi=2200,Ra=2201,mu=2202,Ui=2300,Fi=2301,mo=2302,Ii=2400,Li=2401,sr=2402,Ca=2500,gu=2501,Hc=0,Fr=1,zs=2,_u=3200,xu=3201;var Vc=0,yu=1,si="",Mt="srgb",Dt="srgb-linear",rr="linear",st="srgb";var Pi=7680;var bc=519,vu=512,bu=513,Mu=514,Gc=515,Su=516,Eu=517,Tu=518,wu=519,xo=35044;var jc="300 es",Mn=2e3,or=2001;var Tn=class{addEventListener(e,t){this._listeners===void 0&&(this._listeners={});let n=this._listeners;n[e]===void 0&&(n[e]=[]),n[e].indexOf(t)===-1&&n[e].push(t)}hasEventListener(e,t){let n=this._listeners;return n===void 0?!1:n[e]!==void 0&&n[e].indexOf(t)!==-1}removeEventListener(e,t){let n=this._listeners;if(n===void 0)return;let i=n[e];if(i!==void 0){let r=i.indexOf(t);r!==-1&&i.splice(r,1)}}dispatchEvent(e){let t=this._listeners;if(t===void 0)return;let n=t[e.type];if(n!==void 0){e.target=this;let i=n.slice(0);for(let r=0,o=i.length;r<o;r++)i[r].call(this,e);e.target=null}}},Ft=["00","01","02","03","04","05","06","07","08","09","0a","0b","0c","0d","0e","0f","10","11","12","13","14","15","16","17","18","19","1a","1b","1c","1d","1e","1f","20","21","22","23","24","25","26","27","28","29","2a","2b","2c","2d","2e","2f","30","31","32","33","34","35","36","37","38","39","3a","3b","3c","3d","3e","3f","40","41","42","43","44","45","46","47","48","49","4a","4b","4c","4d","4e","4f","50","51","52","53","54","55","56","57","58","59","5a","5b","5c","5d","5e","5f","60","61","62","63","64","65","66","67","68","69","6a","6b","6c","6d","6e","6f","70","71","72","73","74","75","76","77","78","79","7a","7b","7c","7d","7e","7f","80","81","82","83","84","85","86","87","88","89","8a","8b","8c","8d","8e","8f","90","91","92","93","94","95","96","97","98","99","9a","9b","9c","9d","9e","9f","a0","a1","a2","a3","a4","a5","a6","a7","a8","a9","aa","ab","ac","ad","ae","af","b0","b1","b2","b3","b4","b5","b6","b7","b8","b9","ba","bb","bc","bd","be","bf","c0","c1","c2","c3","c4","c5","c6","c7","c8","c9","ca","cb","cc","cd","ce","cf","d0","d1","d2","d3","d4","d5","d6","d7","d8","d9","da","db","dc","dd","de","df","e0","e1","e2","e3","e4","e5","e6","e7","e8","e9","ea","eb","ec","ed","ee","ef","f0","f1","f2","f3","f4","f5","f6","f7","f8","f9","fa","fb","fc","fd","fe","ff"],id=1234567,nr=Math.PI/180,Oi=180/Math.PI;function Sn(){let s=Math.random()*4294967295|0,e=Math.random()*4294967295|0,t=Math.random()*4294967295|0,n=Math.random()*4294967295|0;return(Ft[s&255]+Ft[s>>8&255]+Ft[s>>16&255]+Ft[s>>24&255]+"-"+Ft[e&255]+Ft[e>>8&255]+"-"+Ft[e>>16&15|64]+Ft[e>>24&255]+"-"+Ft[t&63|128]+Ft[t>>8&255]+"-"+Ft[t>>16&255]+Ft[t>>24&255]+Ft[n&255]+Ft[n>>8&255]+Ft[n>>16&255]+Ft[n>>24&255]).toLowerCase()}function Ze(s,e,t){return Math.max(e,Math.min(t,s))}function Wc(s,e){return(s%e+e)%e}function Oh(s,e,t,n,i){return n+(s-e)*(i-n)/(t-e)}function Bh(s,e,t){return s!==e?(t-s)/(e-s):0}function ir(s,e,t){return(1-t)*s+t*e}function zh(s,e,t,n){return ir(s,e,1-Math.exp(-t*n))}function kh(s,e=1){return e-Math.abs(Wc(s,e*2)-e)}function Hh(s,e,t){return s<=e?0:s>=t?1:(s=(s-e)/(t-e),s*s*(3-2*s))}function Vh(s,e,t){return s<=e?0:s>=t?1:(s=(s-e)/(t-e),s*s*s*(s*(s*6-15)+10))}function Gh(s,e){return s+Math.floor(Math.random()*(e-s+1))}function jh(s,e){return s+Math.random()*(e-s)}function Wh(s){return s*(.5-Math.random())}function Xh(s){s!==void 0&&(id=s);let e=id+=1831565813;return e=Math.imul(e^e>>>15,e|1),e^=e+Math.imul(e^e>>>7,e|61),((e^e>>>14)>>>0)/4294967296}function qh(s){return s*nr}function Yh(s){return s*Oi}function Zh(s){return(s&s-1)===0&&s!==0}function Kh(s){return Math.pow(2,Math.ceil(Math.log(s)/Math.LN2))}function Jh(s){return Math.pow(2,Math.floor(Math.log(s)/Math.LN2))}function $h(s,e,t,n,i){let r=Math.cos,o=Math.sin,a=r(t/2),c=o(t/2),l=r((e+n)/2),d=o((e+n)/2),u=r((e-n)/2),h=o((e-n)/2),p=r((n-e)/2),g=o((n-e)/2);switch(i){case"XYX":s.set(a*d,c*u,c*h,a*l);break;case"YZY":s.set(c*h,a*d,c*u,a*l);break;case"ZXZ":s.set(c*u,c*h,a*d,a*l);break;case"XZX":s.set(a*d,c*g,c*p,a*l);break;case"YXY":s.set(c*p,a*d,c*g,a*l);break;case"ZYZ":s.set(c*g,c*p,a*d,a*l);break;default:console.warn("THREE.MathUtils: .setQuaternionFromProperEuler() encountered an unknown order: "+i)}}function bn(s,e){switch(e.constructor){case Float32Array:return s;case Uint32Array:return s/4294967295;case Uint16Array:return s/65535;case Uint8Array:return s/255;case Int32Array:return Math.max(s/2147483647,-1);case Int16Array:return Math.max(s/32767,-1);case Int8Array:return Math.max(s/127,-1);default:throw new Error("Invalid component type.")}}function it(s,e){switch(e.constructor){case Float32Array:return s;case Uint32Array:return Math.round(s*4294967295);case Uint16Array:return Math.round(s*65535);case Uint8Array:return Math.round(s*255);case Int32Array:return Math.round(s*2147483647);case Int16Array:return Math.round(s*32767);case Int8Array:return Math.round(s*127);default:throw new Error("Invalid component type.")}}var an={DEG2RAD:nr,RAD2DEG:Oi,generateUUID:Sn,clamp:Ze,euclideanModulo:Wc,mapLinear:Oh,inverseLerp:Bh,lerp:ir,damp:zh,pingpong:kh,smoothstep:Hh,smootherstep:Vh,randInt:Gh,randFloat:jh,randFloatSpread:Wh,seededRandom:Xh,degToRad:qh,radToDeg:Yh,isPowerOfTwo:Zh,ceilPowerOfTwo:Kh,floorPowerOfTwo:Jh,setQuaternionFromProperEuler:$h,normalize:it,denormalize:bn},Fe=class s{constructor(e=0,t=0){s.prototype.isVector2=!0,this.x=e,this.y=t}get width(){return this.x}set width(e){this.x=e}get height(){return this.y}set height(e){this.y=e}set(e,t){return this.x=e,this.y=t,this}setScalar(e){return this.x=e,this.y=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y)}copy(e){return this.x=e.x,this.y=e.y,this}add(e){return this.x+=e.x,this.y+=e.y,this}addScalar(e){return this.x+=e,this.y+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this}subScalar(e){return this.x-=e,this.y-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this}multiply(e){return this.x*=e.x,this.y*=e.y,this}multiplyScalar(e){return this.x*=e,this.y*=e,this}divide(e){return this.x/=e.x,this.y/=e.y,this}divideScalar(e){return this.multiplyScalar(1/e)}applyMatrix3(e){let t=this.x,n=this.y,i=e.elements;return this.x=i[0]*t+i[3]*n+i[6],this.y=i[1]*t+i[4]*n+i[7],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this}clamp(e,t){return this.x=Ze(this.x,e.x,t.x),this.y=Ze(this.y,e.y,t.y),this}clampScalar(e,t){return this.x=Ze(this.x,e,t),this.y=Ze(this.y,e,t),this}clampLength(e,t){let n=this.length();return this.divideScalar(n||1).multiplyScalar(Ze(n,e,t))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this}negate(){return this.x=-this.x,this.y=-this.y,this}dot(e){return this.x*e.x+this.y*e.y}cross(e){return this.x*e.y-this.y*e.x}lengthSq(){return this.x*this.x+this.y*this.y}length(){return Math.sqrt(this.x*this.x+this.y*this.y)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)}normalize(){return this.divideScalar(this.length()||1)}angle(){return Math.atan2(-this.y,-this.x)+Math.PI}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let n=this.dot(e)/t;return Math.acos(Ze(n,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,n=this.y-e.y;return t*t+n*n}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this}lerpVectors(e,t,n){return this.x=e.x+(t.x-e.x)*n,this.y=e.y+(t.y-e.y)*n,this}equals(e){return e.x===this.x&&e.y===this.y}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this}rotateAround(e,t){let n=Math.cos(t),i=Math.sin(t),r=this.x-e.x,o=this.y-e.y;return this.x=r*n-o*i+e.x,this.y=r*i+o*n+e.y,this}random(){return this.x=Math.random(),this.y=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y}},qe=class{constructor(e=0,t=0,n=0,i=1){this.isQuaternion=!0,this._x=e,this._y=t,this._z=n,this._w=i}static slerpFlat(e,t,n,i,r,o,a){let c=n[i+0],l=n[i+1],d=n[i+2],u=n[i+3],h=r[o+0],p=r[o+1],g=r[o+2],_=r[o+3];if(a===0){e[t+0]=c,e[t+1]=l,e[t+2]=d,e[t+3]=u;return}if(a===1){e[t+0]=h,e[t+1]=p,e[t+2]=g,e[t+3]=_;return}if(u!==_||c!==h||l!==p||d!==g){let m=1-a,f=c*h+l*p+d*g+u*_,T=f>=0?1:-1,S=1-f*f;if(S>Number.EPSILON){let w=Math.sqrt(S),A=Math.atan2(w,f*T);m=Math.sin(m*A)/w,a=Math.sin(a*A)/w}let v=a*T;if(c=c*m+h*v,l=l*m+p*v,d=d*m+g*v,u=u*m+_*v,m===1-a){let w=1/Math.sqrt(c*c+l*l+d*d+u*u);c*=w,l*=w,d*=w,u*=w}}e[t]=c,e[t+1]=l,e[t+2]=d,e[t+3]=u}static multiplyQuaternionsFlat(e,t,n,i,r,o){let a=n[i],c=n[i+1],l=n[i+2],d=n[i+3],u=r[o],h=r[o+1],p=r[o+2],g=r[o+3];return e[t]=a*g+d*u+c*p-l*h,e[t+1]=c*g+d*h+l*u-a*p,e[t+2]=l*g+d*p+a*h-c*u,e[t+3]=d*g-a*u-c*h-l*p,e}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get w(){return this._w}set w(e){this._w=e,this._onChangeCallback()}set(e,t,n,i){return this._x=e,this._y=t,this._z=n,this._w=i,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._w)}copy(e){return this._x=e.x,this._y=e.y,this._z=e.z,this._w=e.w,this._onChangeCallback(),this}setFromEuler(e,t=!0){let n=e._x,i=e._y,r=e._z,o=e._order,a=Math.cos,c=Math.sin,l=a(n/2),d=a(i/2),u=a(r/2),h=c(n/2),p=c(i/2),g=c(r/2);switch(o){case"XYZ":this._x=h*d*u+l*p*g,this._y=l*p*u-h*d*g,this._z=l*d*g+h*p*u,this._w=l*d*u-h*p*g;break;case"YXZ":this._x=h*d*u+l*p*g,this._y=l*p*u-h*d*g,this._z=l*d*g-h*p*u,this._w=l*d*u+h*p*g;break;case"ZXY":this._x=h*d*u-l*p*g,this._y=l*p*u+h*d*g,this._z=l*d*g+h*p*u,this._w=l*d*u-h*p*g;break;case"ZYX":this._x=h*d*u-l*p*g,this._y=l*p*u+h*d*g,this._z=l*d*g-h*p*u,this._w=l*d*u+h*p*g;break;case"YZX":this._x=h*d*u+l*p*g,this._y=l*p*u+h*d*g,this._z=l*d*g-h*p*u,this._w=l*d*u-h*p*g;break;case"XZY":this._x=h*d*u-l*p*g,this._y=l*p*u-h*d*g,this._z=l*d*g+h*p*u,this._w=l*d*u+h*p*g;break;default:console.warn("THREE.Quaternion: .setFromEuler() encountered an unknown order: "+o)}return t===!0&&this._onChangeCallback(),this}setFromAxisAngle(e,t){let n=t/2,i=Math.sin(n);return this._x=e.x*i,this._y=e.y*i,this._z=e.z*i,this._w=Math.cos(n),this._onChangeCallback(),this}setFromRotationMatrix(e){let t=e.elements,n=t[0],i=t[4],r=t[8],o=t[1],a=t[5],c=t[9],l=t[2],d=t[6],u=t[10],h=n+a+u;if(h>0){let p=.5/Math.sqrt(h+1);this._w=.25/p,this._x=(d-c)*p,this._y=(r-l)*p,this._z=(o-i)*p}else if(n>a&&n>u){let p=2*Math.sqrt(1+n-a-u);this._w=(d-c)/p,this._x=.25*p,this._y=(i+o)/p,this._z=(r+l)/p}else if(a>u){let p=2*Math.sqrt(1+a-n-u);this._w=(r-l)/p,this._x=(i+o)/p,this._y=.25*p,this._z=(c+d)/p}else{let p=2*Math.sqrt(1+u-n-a);this._w=(o-i)/p,this._x=(r+l)/p,this._y=(c+d)/p,this._z=.25*p}return this._onChangeCallback(),this}setFromUnitVectors(e,t){let n=e.dot(t)+1;return n<1e-8?(n=0,Math.abs(e.x)>Math.abs(e.z)?(this._x=-e.y,this._y=e.x,this._z=0,this._w=n):(this._x=0,this._y=-e.z,this._z=e.y,this._w=n)):(this._x=e.y*t.z-e.z*t.y,this._y=e.z*t.x-e.x*t.z,this._z=e.x*t.y-e.y*t.x,this._w=n),this.normalize()}angleTo(e){return 2*Math.acos(Math.abs(Ze(this.dot(e),-1,1)))}rotateTowards(e,t){let n=this.angleTo(e);if(n===0)return this;let i=Math.min(1,t/n);return this.slerp(e,i),this}identity(){return this.set(0,0,0,1)}invert(){return this.conjugate()}conjugate(){return this._x*=-1,this._y*=-1,this._z*=-1,this._onChangeCallback(),this}dot(e){return this._x*e._x+this._y*e._y+this._z*e._z+this._w*e._w}lengthSq(){return this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w}length(){return Math.sqrt(this._x*this._x+this._y*this._y+this._z*this._z+this._w*this._w)}normalize(){let e=this.length();return e===0?(this._x=0,this._y=0,this._z=0,this._w=1):(e=1/e,this._x=this._x*e,this._y=this._y*e,this._z=this._z*e,this._w=this._w*e),this._onChangeCallback(),this}multiply(e){return this.multiplyQuaternions(this,e)}premultiply(e){return this.multiplyQuaternions(e,this)}multiplyQuaternions(e,t){let n=e._x,i=e._y,r=e._z,o=e._w,a=t._x,c=t._y,l=t._z,d=t._w;return this._x=n*d+o*a+i*l-r*c,this._y=i*d+o*c+r*a-n*l,this._z=r*d+o*l+n*c-i*a,this._w=o*d-n*a-i*c-r*l,this._onChangeCallback(),this}slerp(e,t){if(t===0)return this;if(t===1)return this.copy(e);let n=this._x,i=this._y,r=this._z,o=this._w,a=o*e._w+n*e._x+i*e._y+r*e._z;if(a<0?(this._w=-e._w,this._x=-e._x,this._y=-e._y,this._z=-e._z,a=-a):this.copy(e),a>=1)return this._w=o,this._x=n,this._y=i,this._z=r,this;let c=1-a*a;if(c<=Number.EPSILON){let p=1-t;return this._w=p*o+t*this._w,this._x=p*n+t*this._x,this._y=p*i+t*this._y,this._z=p*r+t*this._z,this.normalize(),this}let l=Math.sqrt(c),d=Math.atan2(l,a),u=Math.sin((1-t)*d)/l,h=Math.sin(t*d)/l;return this._w=o*u+this._w*h,this._x=n*u+this._x*h,this._y=i*u+this._y*h,this._z=r*u+this._z*h,this._onChangeCallback(),this}slerpQuaternions(e,t,n){return this.copy(e).slerp(t,n)}random(){let e=2*Math.PI*Math.random(),t=2*Math.PI*Math.random(),n=Math.random(),i=Math.sqrt(1-n),r=Math.sqrt(n);return this.set(i*Math.sin(e),i*Math.cos(e),r*Math.sin(t),r*Math.cos(t))}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._w===this._w}fromArray(e,t=0){return this._x=e[t],this._y=e[t+1],this._z=e[t+2],this._w=e[t+3],this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._w,e}fromBufferAttribute(e,t){return this._x=e.getX(t),this._y=e.getY(t),this._z=e.getZ(t),this._w=e.getW(t),this._onChangeCallback(),this}toJSON(){return this.toArray()}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._w}},I=class s{constructor(e=0,t=0,n=0){s.prototype.isVector3=!0,this.x=e,this.y=t,this.z=n}set(e,t,n){return n===void 0&&(n=this.z),this.x=e,this.y=t,this.z=n,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this}multiplyVectors(e,t){return this.x=e.x*t.x,this.y=e.y*t.y,this.z=e.z*t.z,this}applyEuler(e){return this.applyQuaternion(sd.setFromEuler(e))}applyAxisAngle(e,t){return this.applyQuaternion(sd.setFromAxisAngle(e,t))}applyMatrix3(e){let t=this.x,n=this.y,i=this.z,r=e.elements;return this.x=r[0]*t+r[3]*n+r[6]*i,this.y=r[1]*t+r[4]*n+r[7]*i,this.z=r[2]*t+r[5]*n+r[8]*i,this}applyNormalMatrix(e){return this.applyMatrix3(e).normalize()}applyMatrix4(e){let t=this.x,n=this.y,i=this.z,r=e.elements,o=1/(r[3]*t+r[7]*n+r[11]*i+r[15]);return this.x=(r[0]*t+r[4]*n+r[8]*i+r[12])*o,this.y=(r[1]*t+r[5]*n+r[9]*i+r[13])*o,this.z=(r[2]*t+r[6]*n+r[10]*i+r[14])*o,this}applyQuaternion(e){let t=this.x,n=this.y,i=this.z,r=e.x,o=e.y,a=e.z,c=e.w,l=2*(o*i-a*n),d=2*(a*t-r*i),u=2*(r*n-o*t);return this.x=t+c*l+o*u-a*d,this.y=n+c*d+a*l-r*u,this.z=i+c*u+r*d-o*l,this}project(e){return this.applyMatrix4(e.matrixWorldInverse).applyMatrix4(e.projectionMatrix)}unproject(e){return this.applyMatrix4(e.projectionMatrixInverse).applyMatrix4(e.matrixWorld)}transformDirection(e){let t=this.x,n=this.y,i=this.z,r=e.elements;return this.x=r[0]*t+r[4]*n+r[8]*i,this.y=r[1]*t+r[5]*n+r[9]*i,this.z=r[2]*t+r[6]*n+r[10]*i,this.normalize()}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this}divideScalar(e){return this.multiplyScalar(1/e)}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this}clamp(e,t){return this.x=Ze(this.x,e.x,t.x),this.y=Ze(this.y,e.y,t.y),this.z=Ze(this.z,e.z,t.z),this}clampScalar(e,t){return this.x=Ze(this.x,e,t),this.y=Ze(this.y,e,t),this.z=Ze(this.z,e,t),this}clampLength(e,t){let n=this.length();return this.divideScalar(n||1).multiplyScalar(Ze(n,e,t))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this}lerpVectors(e,t,n){return this.x=e.x+(t.x-e.x)*n,this.y=e.y+(t.y-e.y)*n,this.z=e.z+(t.z-e.z)*n,this}cross(e){return this.crossVectors(this,e)}crossVectors(e,t){let n=e.x,i=e.y,r=e.z,o=t.x,a=t.y,c=t.z;return this.x=i*c-r*a,this.y=r*o-n*c,this.z=n*a-i*o,this}projectOnVector(e){let t=e.lengthSq();if(t===0)return this.set(0,0,0);let n=e.dot(this)/t;return this.copy(e).multiplyScalar(n)}projectOnPlane(e){return qa.copy(this).projectOnVector(e),this.sub(qa)}reflect(e){return this.sub(qa.copy(e).multiplyScalar(2*this.dot(e)))}angleTo(e){let t=Math.sqrt(this.lengthSq()*e.lengthSq());if(t===0)return Math.PI/2;let n=this.dot(e)/t;return Math.acos(Ze(n,-1,1))}distanceTo(e){return Math.sqrt(this.distanceToSquared(e))}distanceToSquared(e){let t=this.x-e.x,n=this.y-e.y,i=this.z-e.z;return t*t+n*n+i*i}manhattanDistanceTo(e){return Math.abs(this.x-e.x)+Math.abs(this.y-e.y)+Math.abs(this.z-e.z)}setFromSpherical(e){return this.setFromSphericalCoords(e.radius,e.phi,e.theta)}setFromSphericalCoords(e,t,n){let i=Math.sin(t)*e;return this.x=i*Math.sin(n),this.y=Math.cos(t)*e,this.z=i*Math.cos(n),this}setFromCylindrical(e){return this.setFromCylindricalCoords(e.radius,e.theta,e.y)}setFromCylindricalCoords(e,t,n){return this.x=e*Math.sin(t),this.y=n,this.z=e*Math.cos(t),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this}setFromMatrixScale(e){let t=this.setFromMatrixColumn(e,0).length(),n=this.setFromMatrixColumn(e,1).length(),i=this.setFromMatrixColumn(e,2).length();return this.x=t,this.y=n,this.z=i,this}setFromMatrixColumn(e,t){return this.fromArray(e.elements,t*4)}setFromMatrix3Column(e,t){return this.fromArray(e.elements,t*3)}setFromEuler(e){return this.x=e._x,this.y=e._y,this.z=e._z,this}setFromColor(e){return this.x=e.r,this.y=e.g,this.z=e.b,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this}randomDirection(){let e=Math.random()*Math.PI*2,t=Math.random()*2-1,n=Math.sqrt(1-t*t);return this.x=n*Math.cos(e),this.y=t,this.z=n*Math.sin(e),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z}},qa=new I,sd=new qe,je=class s{constructor(e,t,n,i,r,o,a,c,l){s.prototype.isMatrix3=!0,this.elements=[1,0,0,0,1,0,0,0,1],e!==void 0&&this.set(e,t,n,i,r,o,a,c,l)}set(e,t,n,i,r,o,a,c,l){let d=this.elements;return d[0]=e,d[1]=i,d[2]=a,d[3]=t,d[4]=r,d[5]=c,d[6]=n,d[7]=o,d[8]=l,this}identity(){return this.set(1,0,0,0,1,0,0,0,1),this}copy(e){let t=this.elements,n=e.elements;return t[0]=n[0],t[1]=n[1],t[2]=n[2],t[3]=n[3],t[4]=n[4],t[5]=n[5],t[6]=n[6],t[7]=n[7],t[8]=n[8],this}extractBasis(e,t,n){return e.setFromMatrix3Column(this,0),t.setFromMatrix3Column(this,1),n.setFromMatrix3Column(this,2),this}setFromMatrix4(e){let t=e.elements;return this.set(t[0],t[4],t[8],t[1],t[5],t[9],t[2],t[6],t[10]),this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let n=e.elements,i=t.elements,r=this.elements,o=n[0],a=n[3],c=n[6],l=n[1],d=n[4],u=n[7],h=n[2],p=n[5],g=n[8],_=i[0],m=i[3],f=i[6],T=i[1],S=i[4],v=i[7],w=i[2],A=i[5],L=i[8];return r[0]=o*_+a*T+c*w,r[3]=o*m+a*S+c*A,r[6]=o*f+a*v+c*L,r[1]=l*_+d*T+u*w,r[4]=l*m+d*S+u*A,r[7]=l*f+d*v+u*L,r[2]=h*_+p*T+g*w,r[5]=h*m+p*S+g*A,r[8]=h*f+p*v+g*L,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[3]*=e,t[6]*=e,t[1]*=e,t[4]*=e,t[7]*=e,t[2]*=e,t[5]*=e,t[8]*=e,this}determinant(){let e=this.elements,t=e[0],n=e[1],i=e[2],r=e[3],o=e[4],a=e[5],c=e[6],l=e[7],d=e[8];return t*o*d-t*a*l-n*r*d+n*a*c+i*r*l-i*o*c}invert(){let e=this.elements,t=e[0],n=e[1],i=e[2],r=e[3],o=e[4],a=e[5],c=e[6],l=e[7],d=e[8],u=d*o-a*l,h=a*c-d*r,p=l*r-o*c,g=t*u+n*h+i*p;if(g===0)return this.set(0,0,0,0,0,0,0,0,0);let _=1/g;return e[0]=u*_,e[1]=(i*l-d*n)*_,e[2]=(a*n-i*o)*_,e[3]=h*_,e[4]=(d*t-i*c)*_,e[5]=(i*r-a*t)*_,e[6]=p*_,e[7]=(n*c-l*t)*_,e[8]=(o*t-n*r)*_,this}transpose(){let e,t=this.elements;return e=t[1],t[1]=t[3],t[3]=e,e=t[2],t[2]=t[6],t[6]=e,e=t[5],t[5]=t[7],t[7]=e,this}getNormalMatrix(e){return this.setFromMatrix4(e).invert().transpose()}transposeIntoArray(e){let t=this.elements;return e[0]=t[0],e[1]=t[3],e[2]=t[6],e[3]=t[1],e[4]=t[4],e[5]=t[7],e[6]=t[2],e[7]=t[5],e[8]=t[8],this}setUvTransform(e,t,n,i,r,o,a){let c=Math.cos(r),l=Math.sin(r);return this.set(n*c,n*l,-n*(c*o+l*a)+o+e,-i*l,i*c,-i*(-l*o+c*a)+a+t,0,0,1),this}scale(e,t){return this.premultiply(Ya.makeScale(e,t)),this}rotate(e){return this.premultiply(Ya.makeRotation(-e)),this}translate(e,t){return this.premultiply(Ya.makeTranslation(e,t)),this}makeTranslation(e,t){return e.isVector2?this.set(1,0,e.x,0,1,e.y,0,0,1):this.set(1,0,e,0,1,t,0,0,1),this}makeRotation(e){let t=Math.cos(e),n=Math.sin(e);return this.set(t,-n,0,n,t,0,0,0,1),this}makeScale(e,t){return this.set(e,0,0,0,t,0,0,0,1),this}equals(e){let t=this.elements,n=e.elements;for(let i=0;i<9;i++)if(t[i]!==n[i])return!1;return!0}fromArray(e,t=0){for(let n=0;n<9;n++)this.elements[n]=e[n+t];return this}toArray(e=[],t=0){let n=this.elements;return e[t]=n[0],e[t+1]=n[1],e[t+2]=n[2],e[t+3]=n[3],e[t+4]=n[4],e[t+5]=n[5],e[t+6]=n[6],e[t+7]=n[7],e[t+8]=n[8],e}clone(){return new this.constructor().fromArray(this.elements)}},Ya=new je;function Xc(s){for(let e=s.length-1;e>=0;--e)if(s[e]>=65535)return!0;return!1}function bs(s){return document.createElementNS("http://www.w3.org/1999/xhtml",s)}function Au(){let s=bs("canvas");return s.style.display="block",s}var rd={};function Ms(s){s in rd||(rd[s]=!0,console.warn(s))}function Ru(s,e,t){return new Promise(function(n,i){function r(){switch(s.clientWaitSync(e,s.SYNC_FLUSH_COMMANDS_BIT,0)){case s.WAIT_FAILED:i();break;case s.TIMEOUT_EXPIRED:setTimeout(r,t);break;default:n()}}setTimeout(r,t)})}var od=new je().set(.4123908,.3575843,.1804808,.212639,.7151687,.0721923,.0193308,.1191948,.9505322),ad=new je().set(3.2409699,-1.5373832,-.4986108,-.9692436,1.8759675,.0415551,.0556301,-.203977,1.0569715);function Qh(){let s={enabled:!0,workingColorSpace:Dt,spaces:{},convert:function(i,r,o){return this.enabled===!1||r===o||!r||!o||(this.spaces[r].transfer===st&&(i.r=Zn(i.r),i.g=Zn(i.g),i.b=Zn(i.b)),this.spaces[r].primaries!==this.spaces[o].primaries&&(i.applyMatrix3(this.spaces[r].toXYZ),i.applyMatrix3(this.spaces[o].fromXYZ)),this.spaces[o].transfer===st&&(i.r=xs(i.r),i.g=xs(i.g),i.b=xs(i.b))),i},workingToColorSpace:function(i,r){return this.convert(i,this.workingColorSpace,r)},colorSpaceToWorking:function(i,r){return this.convert(i,r,this.workingColorSpace)},getPrimaries:function(i){return this.spaces[i].primaries},getTransfer:function(i){return i===si?rr:this.spaces[i].transfer},getToneMappingMode:function(i){return this.spaces[i].outputColorSpaceConfig.toneMappingMode||"standard"},getLuminanceCoefficients:function(i,r=this.workingColorSpace){return i.fromArray(this.spaces[r].luminanceCoefficients)},define:function(i){Object.assign(this.spaces,i)},_getMatrix:function(i,r,o){return i.copy(this.spaces[r].toXYZ).multiply(this.spaces[o].fromXYZ)},_getDrawingBufferColorSpace:function(i){return this.spaces[i].outputColorSpaceConfig.drawingBufferColorSpace},_getUnpackColorSpace:function(i=this.workingColorSpace){return this.spaces[i].workingColorSpaceConfig.unpackColorSpace},fromWorkingColorSpace:function(i,r){return Ms("THREE.ColorManagement: .fromWorkingColorSpace() has been renamed to .workingToColorSpace()."),s.workingToColorSpace(i,r)},toWorkingColorSpace:function(i,r){return Ms("THREE.ColorManagement: .toWorkingColorSpace() has been renamed to .colorSpaceToWorking()."),s.colorSpaceToWorking(i,r)}},e=[.64,.33,.3,.6,.15,.06],t=[.2126,.7152,.0722],n=[.3127,.329];return s.define({[Dt]:{primaries:e,whitePoint:n,transfer:rr,toXYZ:od,fromXYZ:ad,luminanceCoefficients:t,workingColorSpaceConfig:{unpackColorSpace:Mt},outputColorSpaceConfig:{drawingBufferColorSpace:Mt}},[Mt]:{primaries:e,whitePoint:n,transfer:st,toXYZ:od,fromXYZ:ad,luminanceCoefficients:t,outputColorSpaceConfig:{drawingBufferColorSpace:Mt}}}),s}var $e=Qh();function Zn(s){return s<.04045?s*.0773993808:Math.pow(s*.9478672986+.0521327014,2.4)}function xs(s){return s<.0031308?s*12.92:1.055*Math.pow(s,.41666)-.055}var ss,yo=class{static getDataURL(e,t="image/png"){if(/^data:/i.test(e.src)||typeof HTMLCanvasElement>"u")return e.src;let n;if(e instanceof HTMLCanvasElement)n=e;else{ss===void 0&&(ss=bs("canvas")),ss.width=e.width,ss.height=e.height;let i=ss.getContext("2d");e instanceof ImageData?i.putImageData(e,0,0):i.drawImage(e,0,0,e.width,e.height),n=ss}return n.toDataURL(t)}static sRGBToLinear(e){if(typeof HTMLImageElement<"u"&&e instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&e instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&e instanceof ImageBitmap){let t=bs("canvas");t.width=e.width,t.height=e.height;let n=t.getContext("2d");n.drawImage(e,0,0,e.width,e.height);let i=n.getImageData(0,0,e.width,e.height),r=i.data;for(let o=0;o<r.length;o++)r[o]=Zn(r[o]/255)*255;return n.putImageData(i,0,0),t}else if(e.data){let t=e.data.slice(0);for(let n=0;n<t.length;n++)t instanceof Uint8Array||t instanceof Uint8ClampedArray?t[n]=Math.floor(Zn(t[n]/255)*255):t[n]=Zn(t[n]);return{data:t,width:e.width,height:e.height}}else return console.warn("THREE.ImageUtils.sRGBToLinear(): Unsupported image type. No color space conversion applied."),e}},ef=0,Ss=class{constructor(e=null){this.isSource=!0,Object.defineProperty(this,"id",{value:ef++}),this.uuid=Sn(),this.data=e,this.dataReady=!0,this.version=0}getSize(e){let t=this.data;return typeof HTMLVideoElement<"u"&&t instanceof HTMLVideoElement?e.set(t.videoWidth,t.videoHeight,0):t instanceof VideoFrame?e.set(t.displayHeight,t.displayWidth,0):t!==null?e.set(t.width,t.height,t.depth||0):e.set(0,0,0),e}set needsUpdate(e){e===!0&&this.version++}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.images[this.uuid]!==void 0)return e.images[this.uuid];let n={uuid:this.uuid,url:""},i=this.data;if(i!==null){let r;if(Array.isArray(i)){r=[];for(let o=0,a=i.length;o<a;o++)i[o].isDataTexture?r.push(Za(i[o].image)):r.push(Za(i[o]))}else r=Za(i);n.url=r}return t||(e.images[this.uuid]=n),n}};function Za(s){return typeof HTMLImageElement<"u"&&s instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&s instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&s instanceof ImageBitmap?yo.getDataURL(s):s.data?{data:Array.from(s.data),width:s.width,height:s.height,type:s.data.constructor.name}:(console.warn("THREE.Texture: Unable to serialize Texture."),{})}var tf=0,Ka=new I,Tt=class s extends Tn{constructor(e=s.DEFAULT_IMAGE,t=s.DEFAULT_MAPPING,n=Dn,i=Dn,r=Vt,o=Rn,a=on,c=Cn,l=s.DEFAULT_ANISOTROPY,d=si){super(),this.isTexture=!0,Object.defineProperty(this,"id",{value:tf++}),this.uuid=Sn(),this.name="",this.source=new Ss(e),this.mipmaps=[],this.mapping=t,this.channel=0,this.wrapS=n,this.wrapT=i,this.magFilter=r,this.minFilter=o,this.anisotropy=l,this.format=a,this.internalFormat=null,this.type=c,this.offset=new Fe(0,0),this.repeat=new Fe(1,1),this.center=new Fe(0,0),this.rotation=0,this.matrixAutoUpdate=!0,this.matrix=new je,this.generateMipmaps=!0,this.premultiplyAlpha=!1,this.flipY=!0,this.unpackAlignment=4,this.colorSpace=d,this.userData={},this.updateRanges=[],this.version=0,this.onUpdate=null,this.renderTarget=null,this.isRenderTargetTexture=!1,this.isArrayTexture=!!(e&&e.depth&&e.depth>1),this.pmremVersion=0}get width(){return this.source.getSize(Ka).x}get height(){return this.source.getSize(Ka).y}get depth(){return this.source.getSize(Ka).z}get image(){return this.source.data}set image(e=null){this.source.data=e}updateMatrix(){this.matrix.setUvTransform(this.offset.x,this.offset.y,this.repeat.x,this.repeat.y,this.rotation,this.center.x,this.center.y)}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}clone(){return new this.constructor().copy(this)}copy(e){return this.name=e.name,this.source=e.source,this.mipmaps=e.mipmaps.slice(0),this.mapping=e.mapping,this.channel=e.channel,this.wrapS=e.wrapS,this.wrapT=e.wrapT,this.magFilter=e.magFilter,this.minFilter=e.minFilter,this.anisotropy=e.anisotropy,this.format=e.format,this.internalFormat=e.internalFormat,this.type=e.type,this.offset.copy(e.offset),this.repeat.copy(e.repeat),this.center.copy(e.center),this.rotation=e.rotation,this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrix.copy(e.matrix),this.generateMipmaps=e.generateMipmaps,this.premultiplyAlpha=e.premultiplyAlpha,this.flipY=e.flipY,this.unpackAlignment=e.unpackAlignment,this.colorSpace=e.colorSpace,this.renderTarget=e.renderTarget,this.isRenderTargetTexture=e.isRenderTargetTexture,this.isArrayTexture=e.isArrayTexture,this.userData=JSON.parse(JSON.stringify(e.userData)),this.needsUpdate=!0,this}setValues(e){for(let t in e){let n=e[t];if(n===void 0){console.warn(`THREE.Texture.setValues(): parameter '${t}' has value of undefined.`);continue}let i=this[t];if(i===void 0){console.warn(`THREE.Texture.setValues(): property '${t}' does not exist.`);continue}i&&n&&i.isVector2&&n.isVector2||i&&n&&i.isVector3&&n.isVector3||i&&n&&i.isMatrix3&&n.isMatrix3?i.copy(n):this[t]=n}}toJSON(e){let t=e===void 0||typeof e=="string";if(!t&&e.textures[this.uuid]!==void 0)return e.textures[this.uuid];let n={metadata:{version:4.7,type:"Texture",generator:"Texture.toJSON"},uuid:this.uuid,name:this.name,image:this.source.toJSON(e).uuid,mapping:this.mapping,channel:this.channel,repeat:[this.repeat.x,this.repeat.y],offset:[this.offset.x,this.offset.y],center:[this.center.x,this.center.y],rotation:this.rotation,wrap:[this.wrapS,this.wrapT],format:this.format,internalFormat:this.internalFormat,type:this.type,colorSpace:this.colorSpace,minFilter:this.minFilter,magFilter:this.magFilter,anisotropy:this.anisotropy,flipY:this.flipY,generateMipmaps:this.generateMipmaps,premultiplyAlpha:this.premultiplyAlpha,unpackAlignment:this.unpackAlignment};return Object.keys(this.userData).length>0&&(n.userData=this.userData),t||(e.textures[this.uuid]=n),n}dispose(){this.dispatchEvent({type:"dispose"})}transformUv(e){if(this.mapping!==Dc)return e;if(e.applyMatrix3(this.matrix),e.x<0||e.x>1)switch(this.wrapS){case fi:e.x=e.x-Math.floor(e.x);break;case Dn:e.x=e.x<0?0:1;break;case ys:Math.abs(Math.floor(e.x)%2)===1?e.x=Math.ceil(e.x)-e.x:e.x=e.x-Math.floor(e.x);break}if(e.y<0||e.y>1)switch(this.wrapT){case fi:e.y=e.y-Math.floor(e.y);break;case Dn:e.y=e.y<0?0:1;break;case ys:Math.abs(Math.floor(e.y)%2)===1?e.y=Math.ceil(e.y)-e.y:e.y=e.y-Math.floor(e.y);break}return this.flipY&&(e.y=1-e.y),e}set needsUpdate(e){e===!0&&(this.version++,this.source.needsUpdate=!0)}set needsPMREMUpdate(e){e===!0&&this.pmremVersion++}};Tt.DEFAULT_IMAGE=null;Tt.DEFAULT_MAPPING=Dc;Tt.DEFAULT_ANISOTROPY=1;var et=class s{constructor(e=0,t=0,n=0,i=1){s.prototype.isVector4=!0,this.x=e,this.y=t,this.z=n,this.w=i}get width(){return this.z}set width(e){this.z=e}get height(){return this.w}set height(e){this.w=e}set(e,t,n,i){return this.x=e,this.y=t,this.z=n,this.w=i,this}setScalar(e){return this.x=e,this.y=e,this.z=e,this.w=e,this}setX(e){return this.x=e,this}setY(e){return this.y=e,this}setZ(e){return this.z=e,this}setW(e){return this.w=e,this}setComponent(e,t){switch(e){case 0:this.x=t;break;case 1:this.y=t;break;case 2:this.z=t;break;case 3:this.w=t;break;default:throw new Error("index is out of range: "+e)}return this}getComponent(e){switch(e){case 0:return this.x;case 1:return this.y;case 2:return this.z;case 3:return this.w;default:throw new Error("index is out of range: "+e)}}clone(){return new this.constructor(this.x,this.y,this.z,this.w)}copy(e){return this.x=e.x,this.y=e.y,this.z=e.z,this.w=e.w!==void 0?e.w:1,this}add(e){return this.x+=e.x,this.y+=e.y,this.z+=e.z,this.w+=e.w,this}addScalar(e){return this.x+=e,this.y+=e,this.z+=e,this.w+=e,this}addVectors(e,t){return this.x=e.x+t.x,this.y=e.y+t.y,this.z=e.z+t.z,this.w=e.w+t.w,this}addScaledVector(e,t){return this.x+=e.x*t,this.y+=e.y*t,this.z+=e.z*t,this.w+=e.w*t,this}sub(e){return this.x-=e.x,this.y-=e.y,this.z-=e.z,this.w-=e.w,this}subScalar(e){return this.x-=e,this.y-=e,this.z-=e,this.w-=e,this}subVectors(e,t){return this.x=e.x-t.x,this.y=e.y-t.y,this.z=e.z-t.z,this.w=e.w-t.w,this}multiply(e){return this.x*=e.x,this.y*=e.y,this.z*=e.z,this.w*=e.w,this}multiplyScalar(e){return this.x*=e,this.y*=e,this.z*=e,this.w*=e,this}applyMatrix4(e){let t=this.x,n=this.y,i=this.z,r=this.w,o=e.elements;return this.x=o[0]*t+o[4]*n+o[8]*i+o[12]*r,this.y=o[1]*t+o[5]*n+o[9]*i+o[13]*r,this.z=o[2]*t+o[6]*n+o[10]*i+o[14]*r,this.w=o[3]*t+o[7]*n+o[11]*i+o[15]*r,this}divide(e){return this.x/=e.x,this.y/=e.y,this.z/=e.z,this.w/=e.w,this}divideScalar(e){return this.multiplyScalar(1/e)}setAxisAngleFromQuaternion(e){this.w=2*Math.acos(e.w);let t=Math.sqrt(1-e.w*e.w);return t<1e-4?(this.x=1,this.y=0,this.z=0):(this.x=e.x/t,this.y=e.y/t,this.z=e.z/t),this}setAxisAngleFromRotationMatrix(e){let t,n,i,r,c=e.elements,l=c[0],d=c[4],u=c[8],h=c[1],p=c[5],g=c[9],_=c[2],m=c[6],f=c[10];if(Math.abs(d-h)<.01&&Math.abs(u-_)<.01&&Math.abs(g-m)<.01){if(Math.abs(d+h)<.1&&Math.abs(u+_)<.1&&Math.abs(g+m)<.1&&Math.abs(l+p+f-3)<.1)return this.set(1,0,0,0),this;t=Math.PI;let S=(l+1)/2,v=(p+1)/2,w=(f+1)/2,A=(d+h)/4,L=(u+_)/4,D=(g+m)/4;return S>v&&S>w?S<.01?(n=0,i=.707106781,r=.707106781):(n=Math.sqrt(S),i=A/n,r=L/n):v>w?v<.01?(n=.707106781,i=0,r=.707106781):(i=Math.sqrt(v),n=A/i,r=D/i):w<.01?(n=.707106781,i=.707106781,r=0):(r=Math.sqrt(w),n=L/r,i=D/r),this.set(n,i,r,t),this}let T=Math.sqrt((m-g)*(m-g)+(u-_)*(u-_)+(h-d)*(h-d));return Math.abs(T)<.001&&(T=1),this.x=(m-g)/T,this.y=(u-_)/T,this.z=(h-d)/T,this.w=Math.acos((l+p+f-1)/2),this}setFromMatrixPosition(e){let t=e.elements;return this.x=t[12],this.y=t[13],this.z=t[14],this.w=t[15],this}min(e){return this.x=Math.min(this.x,e.x),this.y=Math.min(this.y,e.y),this.z=Math.min(this.z,e.z),this.w=Math.min(this.w,e.w),this}max(e){return this.x=Math.max(this.x,e.x),this.y=Math.max(this.y,e.y),this.z=Math.max(this.z,e.z),this.w=Math.max(this.w,e.w),this}clamp(e,t){return this.x=Ze(this.x,e.x,t.x),this.y=Ze(this.y,e.y,t.y),this.z=Ze(this.z,e.z,t.z),this.w=Ze(this.w,e.w,t.w),this}clampScalar(e,t){return this.x=Ze(this.x,e,t),this.y=Ze(this.y,e,t),this.z=Ze(this.z,e,t),this.w=Ze(this.w,e,t),this}clampLength(e,t){let n=this.length();return this.divideScalar(n||1).multiplyScalar(Ze(n,e,t))}floor(){return this.x=Math.floor(this.x),this.y=Math.floor(this.y),this.z=Math.floor(this.z),this.w=Math.floor(this.w),this}ceil(){return this.x=Math.ceil(this.x),this.y=Math.ceil(this.y),this.z=Math.ceil(this.z),this.w=Math.ceil(this.w),this}round(){return this.x=Math.round(this.x),this.y=Math.round(this.y),this.z=Math.round(this.z),this.w=Math.round(this.w),this}roundToZero(){return this.x=Math.trunc(this.x),this.y=Math.trunc(this.y),this.z=Math.trunc(this.z),this.w=Math.trunc(this.w),this}negate(){return this.x=-this.x,this.y=-this.y,this.z=-this.z,this.w=-this.w,this}dot(e){return this.x*e.x+this.y*e.y+this.z*e.z+this.w*e.w}lengthSq(){return this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w}length(){return Math.sqrt(this.x*this.x+this.y*this.y+this.z*this.z+this.w*this.w)}manhattanLength(){return Math.abs(this.x)+Math.abs(this.y)+Math.abs(this.z)+Math.abs(this.w)}normalize(){return this.divideScalar(this.length()||1)}setLength(e){return this.normalize().multiplyScalar(e)}lerp(e,t){return this.x+=(e.x-this.x)*t,this.y+=(e.y-this.y)*t,this.z+=(e.z-this.z)*t,this.w+=(e.w-this.w)*t,this}lerpVectors(e,t,n){return this.x=e.x+(t.x-e.x)*n,this.y=e.y+(t.y-e.y)*n,this.z=e.z+(t.z-e.z)*n,this.w=e.w+(t.w-e.w)*n,this}equals(e){return e.x===this.x&&e.y===this.y&&e.z===this.z&&e.w===this.w}fromArray(e,t=0){return this.x=e[t],this.y=e[t+1],this.z=e[t+2],this.w=e[t+3],this}toArray(e=[],t=0){return e[t]=this.x,e[t+1]=this.y,e[t+2]=this.z,e[t+3]=this.w,e}fromBufferAttribute(e,t){return this.x=e.getX(t),this.y=e.getY(t),this.z=e.getZ(t),this.w=e.getW(t),this}random(){return this.x=Math.random(),this.y=Math.random(),this.z=Math.random(),this.w=Math.random(),this}*[Symbol.iterator](){yield this.x,yield this.y,yield this.z,yield this.w}},vo=class extends Tn{constructor(e=1,t=1,n={}){super(),n=Object.assign({generateMipmaps:!1,internalFormat:null,minFilter:Vt,depthBuffer:!0,stencilBuffer:!1,resolveDepthBuffer:!0,resolveStencilBuffer:!0,depthTexture:null,samples:0,count:1,depth:1,multiview:!1},n),this.isRenderTarget=!0,this.width=e,this.height=t,this.depth=n.depth,this.scissor=new et(0,0,e,t),this.scissorTest=!1,this.viewport=new et(0,0,e,t);let i={width:e,height:t,depth:n.depth},r=new Tt(i);this.textures=[];let o=n.count;for(let a=0;a<o;a++)this.textures[a]=r.clone(),this.textures[a].isRenderTargetTexture=!0,this.textures[a].renderTarget=this;this._setTextureOptions(n),this.depthBuffer=n.depthBuffer,this.stencilBuffer=n.stencilBuffer,this.resolveDepthBuffer=n.resolveDepthBuffer,this.resolveStencilBuffer=n.resolveStencilBuffer,this._depthTexture=null,this.depthTexture=n.depthTexture,this.samples=n.samples,this.multiview=n.multiview}_setTextureOptions(e={}){let t={minFilter:Vt,generateMipmaps:!1,flipY:!1,internalFormat:null};e.mapping!==void 0&&(t.mapping=e.mapping),e.wrapS!==void 0&&(t.wrapS=e.wrapS),e.wrapT!==void 0&&(t.wrapT=e.wrapT),e.wrapR!==void 0&&(t.wrapR=e.wrapR),e.magFilter!==void 0&&(t.magFilter=e.magFilter),e.minFilter!==void 0&&(t.minFilter=e.minFilter),e.format!==void 0&&(t.format=e.format),e.type!==void 0&&(t.type=e.type),e.anisotropy!==void 0&&(t.anisotropy=e.anisotropy),e.colorSpace!==void 0&&(t.colorSpace=e.colorSpace),e.flipY!==void 0&&(t.flipY=e.flipY),e.generateMipmaps!==void 0&&(t.generateMipmaps=e.generateMipmaps),e.internalFormat!==void 0&&(t.internalFormat=e.internalFormat);for(let n=0;n<this.textures.length;n++)this.textures[n].setValues(t)}get texture(){return this.textures[0]}set texture(e){this.textures[0]=e}set depthTexture(e){this._depthTexture!==null&&(this._depthTexture.renderTarget=null),e!==null&&(e.renderTarget=this),this._depthTexture=e}get depthTexture(){return this._depthTexture}setSize(e,t,n=1){if(this.width!==e||this.height!==t||this.depth!==n){this.width=e,this.height=t,this.depth=n;for(let i=0,r=this.textures.length;i<r;i++)this.textures[i].image.width=e,this.textures[i].image.height=t,this.textures[i].image.depth=n,this.textures[i].isArrayTexture=this.textures[i].image.depth>1;this.dispose()}this.viewport.set(0,0,e,t),this.scissor.set(0,0,e,t)}clone(){return new this.constructor().copy(this)}copy(e){this.width=e.width,this.height=e.height,this.depth=e.depth,this.scissor.copy(e.scissor),this.scissorTest=e.scissorTest,this.viewport.copy(e.viewport),this.textures.length=0;for(let t=0,n=e.textures.length;t<n;t++){this.textures[t]=e.textures[t].clone(),this.textures[t].isRenderTargetTexture=!0,this.textures[t].renderTarget=this;let i=Object.assign({},e.textures[t].image);this.textures[t].source=new Ss(i)}return this.depthBuffer=e.depthBuffer,this.stencilBuffer=e.stencilBuffer,this.resolveDepthBuffer=e.resolveDepthBuffer,this.resolveStencilBuffer=e.resolveStencilBuffer,e.depthTexture!==null&&(this.depthTexture=e.depthTexture.clone()),this.samples=e.samples,this}dispose(){this.dispatchEvent({type:"dispose"})}},Un=class extends vo{constructor(e=1,t=1,n={}){super(e,t,n),this.isWebGLRenderTarget=!0}},ar=class extends Tt{constructor(e=null,t=1,n=1,i=1){super(null),this.isDataArrayTexture=!0,this.image={data:e,width:t,height:n,depth:i},this.magFilter=Lt,this.minFilter=Lt,this.wrapR=Dn,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1,this.layerUpdates=new Set}addLayerUpdate(e){this.layerUpdates.add(e)}clearLayerUpdates(){this.layerUpdates.clear()}};var bo=class extends Tt{constructor(e=null,t=1,n=1,i=1){super(null),this.isData3DTexture=!0,this.image={data:e,width:t,height:n,depth:i},this.magFilter=Lt,this.minFilter=Lt,this.wrapR=Dn,this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}};var Nt=class{constructor(e=new I(1/0,1/0,1/0),t=new I(-1/0,-1/0,-1/0)){this.isBox3=!0,this.min=e,this.max=t}set(e,t){return this.min.copy(e),this.max.copy(t),this}setFromArray(e){this.makeEmpty();for(let t=0,n=e.length;t<n;t+=3)this.expandByPoint(xn.fromArray(e,t));return this}setFromBufferAttribute(e){this.makeEmpty();for(let t=0,n=e.count;t<n;t++)this.expandByPoint(xn.fromBufferAttribute(e,t));return this}setFromPoints(e){this.makeEmpty();for(let t=0,n=e.length;t<n;t++)this.expandByPoint(e[t]);return this}setFromCenterAndSize(e,t){let n=xn.copy(t).multiplyScalar(.5);return this.min.copy(e).sub(n),this.max.copy(e).add(n),this}setFromObject(e,t=!1){return this.makeEmpty(),this.expandByObject(e,t)}clone(){return new this.constructor().copy(this)}copy(e){return this.min.copy(e.min),this.max.copy(e.max),this}makeEmpty(){return this.min.x=this.min.y=this.min.z=1/0,this.max.x=this.max.y=this.max.z=-1/0,this}isEmpty(){return this.max.x<this.min.x||this.max.y<this.min.y||this.max.z<this.min.z}getCenter(e){return this.isEmpty()?e.set(0,0,0):e.addVectors(this.min,this.max).multiplyScalar(.5)}getSize(e){return this.isEmpty()?e.set(0,0,0):e.subVectors(this.max,this.min)}expandByPoint(e){return this.min.min(e),this.max.max(e),this}expandByVector(e){return this.min.sub(e),this.max.add(e),this}expandByScalar(e){return this.min.addScalar(-e),this.max.addScalar(e),this}expandByObject(e,t=!1){e.updateWorldMatrix(!1,!1);let n=e.geometry;if(n!==void 0){let r=n.getAttribute("position");if(t===!0&&r!==void 0&&e.isInstancedMesh!==!0)for(let o=0,a=r.count;o<a;o++)e.isMesh===!0?e.getVertexPosition(o,xn):xn.fromBufferAttribute(r,o),xn.applyMatrix4(e.matrixWorld),this.expandByPoint(xn);else e.boundingBox!==void 0?(e.boundingBox===null&&e.computeBoundingBox(),jr.copy(e.boundingBox)):(n.boundingBox===null&&n.computeBoundingBox(),jr.copy(n.boundingBox)),jr.applyMatrix4(e.matrixWorld),this.union(jr)}let i=e.children;for(let r=0,o=i.length;r<o;r++)this.expandByObject(i[r],t);return this}containsPoint(e){return e.x>=this.min.x&&e.x<=this.max.x&&e.y>=this.min.y&&e.y<=this.max.y&&e.z>=this.min.z&&e.z<=this.max.z}containsBox(e){return this.min.x<=e.min.x&&e.max.x<=this.max.x&&this.min.y<=e.min.y&&e.max.y<=this.max.y&&this.min.z<=e.min.z&&e.max.z<=this.max.z}getParameter(e,t){return t.set((e.x-this.min.x)/(this.max.x-this.min.x),(e.y-this.min.y)/(this.max.y-this.min.y),(e.z-this.min.z)/(this.max.z-this.min.z))}intersectsBox(e){return e.max.x>=this.min.x&&e.min.x<=this.max.x&&e.max.y>=this.min.y&&e.min.y<=this.max.y&&e.max.z>=this.min.z&&e.min.z<=this.max.z}intersectsSphere(e){return this.clampPoint(e.center,xn),xn.distanceToSquared(e.center)<=e.radius*e.radius}intersectsPlane(e){let t,n;return e.normal.x>0?(t=e.normal.x*this.min.x,n=e.normal.x*this.max.x):(t=e.normal.x*this.max.x,n=e.normal.x*this.min.x),e.normal.y>0?(t+=e.normal.y*this.min.y,n+=e.normal.y*this.max.y):(t+=e.normal.y*this.max.y,n+=e.normal.y*this.min.y),e.normal.z>0?(t+=e.normal.z*this.min.z,n+=e.normal.z*this.max.z):(t+=e.normal.z*this.max.z,n+=e.normal.z*this.min.z),t<=-e.constant&&n>=-e.constant}intersectsTriangle(e){if(this.isEmpty())return!1;this.getCenter(Ys),Wr.subVectors(this.max,Ys),rs.subVectors(e.a,Ys),os.subVectors(e.b,Ys),as.subVectors(e.c,Ys),ri.subVectors(os,rs),oi.subVectors(as,os),wi.subVectors(rs,as);let t=[0,-ri.z,ri.y,0,-oi.z,oi.y,0,-wi.z,wi.y,ri.z,0,-ri.x,oi.z,0,-oi.x,wi.z,0,-wi.x,-ri.y,ri.x,0,-oi.y,oi.x,0,-wi.y,wi.x,0];return!Ja(t,rs,os,as,Wr)||(t=[1,0,0,0,1,0,0,0,1],!Ja(t,rs,os,as,Wr))?!1:(Xr.crossVectors(ri,oi),t=[Xr.x,Xr.y,Xr.z],Ja(t,rs,os,as,Wr))}clampPoint(e,t){return t.copy(e).clamp(this.min,this.max)}distanceToPoint(e){return this.clampPoint(e,xn).distanceTo(e)}getBoundingSphere(e){return this.isEmpty()?e.makeEmpty():(this.getCenter(e.center),e.radius=this.getSize(xn).length()*.5),e}intersect(e){return this.min.max(e.min),this.max.min(e.max),this.isEmpty()&&this.makeEmpty(),this}union(e){return this.min.min(e.min),this.max.max(e.max),this}applyMatrix4(e){return this.isEmpty()?this:(Gn[0].set(this.min.x,this.min.y,this.min.z).applyMatrix4(e),Gn[1].set(this.min.x,this.min.y,this.max.z).applyMatrix4(e),Gn[2].set(this.min.x,this.max.y,this.min.z).applyMatrix4(e),Gn[3].set(this.min.x,this.max.y,this.max.z).applyMatrix4(e),Gn[4].set(this.max.x,this.min.y,this.min.z).applyMatrix4(e),Gn[5].set(this.max.x,this.min.y,this.max.z).applyMatrix4(e),Gn[6].set(this.max.x,this.max.y,this.min.z).applyMatrix4(e),Gn[7].set(this.max.x,this.max.y,this.max.z).applyMatrix4(e),this.setFromPoints(Gn),this)}translate(e){return this.min.add(e),this.max.add(e),this}equals(e){return e.min.equals(this.min)&&e.max.equals(this.max)}toJSON(){return{min:this.min.toArray(),max:this.max.toArray()}}fromJSON(e){return this.min.fromArray(e.min),this.max.fromArray(e.max),this}},Gn=[new I,new I,new I,new I,new I,new I,new I,new I],xn=new I,jr=new Nt,rs=new I,os=new I,as=new I,ri=new I,oi=new I,wi=new I,Ys=new I,Wr=new I,Xr=new I,Ai=new I;function Ja(s,e,t,n,i){for(let r=0,o=s.length-3;r<=o;r+=3){Ai.fromArray(s,r);let a=i.x*Math.abs(Ai.x)+i.y*Math.abs(Ai.y)+i.z*Math.abs(Ai.z),c=e.dot(Ai),l=t.dot(Ai),d=n.dot(Ai);if(Math.max(-Math.max(c,l,d),Math.min(c,l,d))>a)return!1}return!0}var nf=new Nt,Zs=new I,$a=new I,qt=class{constructor(e=new I,t=-1){this.isSphere=!0,this.center=e,this.radius=t}set(e,t){return this.center.copy(e),this.radius=t,this}setFromPoints(e,t){let n=this.center;t!==void 0?n.copy(t):nf.setFromPoints(e).getCenter(n);let i=0;for(let r=0,o=e.length;r<o;r++)i=Math.max(i,n.distanceToSquared(e[r]));return this.radius=Math.sqrt(i),this}copy(e){return this.center.copy(e.center),this.radius=e.radius,this}isEmpty(){return this.radius<0}makeEmpty(){return this.center.set(0,0,0),this.radius=-1,this}containsPoint(e){return e.distanceToSquared(this.center)<=this.radius*this.radius}distanceToPoint(e){return e.distanceTo(this.center)-this.radius}intersectsSphere(e){let t=this.radius+e.radius;return e.center.distanceToSquared(this.center)<=t*t}intersectsBox(e){return e.intersectsSphere(this)}intersectsPlane(e){return Math.abs(e.distanceToPoint(this.center))<=this.radius}clampPoint(e,t){let n=this.center.distanceToSquared(e);return t.copy(e),n>this.radius*this.radius&&(t.sub(this.center).normalize(),t.multiplyScalar(this.radius).add(this.center)),t}getBoundingBox(e){return this.isEmpty()?(e.makeEmpty(),e):(e.set(this.center,this.center),e.expandByScalar(this.radius),e)}applyMatrix4(e){return this.center.applyMatrix4(e),this.radius=this.radius*e.getMaxScaleOnAxis(),this}translate(e){return this.center.add(e),this}expandByPoint(e){if(this.isEmpty())return this.center.copy(e),this.radius=0,this;Zs.subVectors(e,this.center);let t=Zs.lengthSq();if(t>this.radius*this.radius){let n=Math.sqrt(t),i=(n-this.radius)*.5;this.center.addScaledVector(Zs,i/n),this.radius+=i}return this}union(e){return e.isEmpty()?this:this.isEmpty()?(this.copy(e),this):(this.center.equals(e.center)===!0?this.radius=Math.max(this.radius,e.radius):($a.subVectors(e.center,this.center).setLength(e.radius),this.expandByPoint(Zs.copy(e.center).add($a)),this.expandByPoint(Zs.copy(e.center).sub($a))),this)}equals(e){return e.center.equals(this.center)&&e.radius===this.radius}clone(){return new this.constructor().copy(this)}toJSON(){return{radius:this.radius,center:this.center.toArray()}}fromJSON(e){return this.radius=e.radius,this.center.fromArray(e.center),this}},jn=new I,Qa=new I,qr=new I,ai=new I,ec=new I,Yr=new I,tc=new I,Kn=class{constructor(e=new I,t=new I(0,0,-1)){this.origin=e,this.direction=t}set(e,t){return this.origin.copy(e),this.direction.copy(t),this}copy(e){return this.origin.copy(e.origin),this.direction.copy(e.direction),this}at(e,t){return t.copy(this.origin).addScaledVector(this.direction,e)}lookAt(e){return this.direction.copy(e).sub(this.origin).normalize(),this}recast(e){return this.origin.copy(this.at(e,jn)),this}closestPointToPoint(e,t){t.subVectors(e,this.origin);let n=t.dot(this.direction);return n<0?t.copy(this.origin):t.copy(this.origin).addScaledVector(this.direction,n)}distanceToPoint(e){return Math.sqrt(this.distanceSqToPoint(e))}distanceSqToPoint(e){let t=jn.subVectors(e,this.origin).dot(this.direction);return t<0?this.origin.distanceToSquared(e):(jn.copy(this.origin).addScaledVector(this.direction,t),jn.distanceToSquared(e))}distanceSqToSegment(e,t,n,i){Qa.copy(e).add(t).multiplyScalar(.5),qr.copy(t).sub(e).normalize(),ai.copy(this.origin).sub(Qa);let r=e.distanceTo(t)*.5,o=-this.direction.dot(qr),a=ai.dot(this.direction),c=-ai.dot(qr),l=ai.lengthSq(),d=Math.abs(1-o*o),u,h,p,g;if(d>0)if(u=o*c-a,h=o*a-c,g=r*d,u>=0)if(h>=-g)if(h<=g){let _=1/d;u*=_,h*=_,p=u*(u+o*h+2*a)+h*(o*u+h+2*c)+l}else h=r,u=Math.max(0,-(o*h+a)),p=-u*u+h*(h+2*c)+l;else h=-r,u=Math.max(0,-(o*h+a)),p=-u*u+h*(h+2*c)+l;else h<=-g?(u=Math.max(0,-(-o*r+a)),h=u>0?-r:Math.min(Math.max(-r,-c),r),p=-u*u+h*(h+2*c)+l):h<=g?(u=0,h=Math.min(Math.max(-r,-c),r),p=h*(h+2*c)+l):(u=Math.max(0,-(o*r+a)),h=u>0?r:Math.min(Math.max(-r,-c),r),p=-u*u+h*(h+2*c)+l);else h=o>0?-r:r,u=Math.max(0,-(o*h+a)),p=-u*u+h*(h+2*c)+l;return n&&n.copy(this.origin).addScaledVector(this.direction,u),i&&i.copy(Qa).addScaledVector(qr,h),p}intersectSphere(e,t){jn.subVectors(e.center,this.origin);let n=jn.dot(this.direction),i=jn.dot(jn)-n*n,r=e.radius*e.radius;if(i>r)return null;let o=Math.sqrt(r-i),a=n-o,c=n+o;return c<0?null:a<0?this.at(c,t):this.at(a,t)}intersectsSphere(e){return e.radius<0?!1:this.distanceSqToPoint(e.center)<=e.radius*e.radius}distanceToPlane(e){let t=e.normal.dot(this.direction);if(t===0)return e.distanceToPoint(this.origin)===0?0:null;let n=-(this.origin.dot(e.normal)+e.constant)/t;return n>=0?n:null}intersectPlane(e,t){let n=this.distanceToPlane(e);return n===null?null:this.at(n,t)}intersectsPlane(e){let t=e.distanceToPoint(this.origin);return t===0||e.normal.dot(this.direction)*t<0}intersectBox(e,t){let n,i,r,o,a,c,l=1/this.direction.x,d=1/this.direction.y,u=1/this.direction.z,h=this.origin;return l>=0?(n=(e.min.x-h.x)*l,i=(e.max.x-h.x)*l):(n=(e.max.x-h.x)*l,i=(e.min.x-h.x)*l),d>=0?(r=(e.min.y-h.y)*d,o=(e.max.y-h.y)*d):(r=(e.max.y-h.y)*d,o=(e.min.y-h.y)*d),n>o||r>i||((r>n||isNaN(n))&&(n=r),(o<i||isNaN(i))&&(i=o),u>=0?(a=(e.min.z-h.z)*u,c=(e.max.z-h.z)*u):(a=(e.max.z-h.z)*u,c=(e.min.z-h.z)*u),n>c||a>i)||((a>n||n!==n)&&(n=a),(c<i||i!==i)&&(i=c),i<0)?null:this.at(n>=0?n:i,t)}intersectsBox(e){return this.intersectBox(e,jn)!==null}intersectTriangle(e,t,n,i,r){ec.subVectors(t,e),Yr.subVectors(n,e),tc.crossVectors(ec,Yr);let o=this.direction.dot(tc),a;if(o>0){if(i)return null;a=1}else if(o<0)a=-1,o=-o;else return null;ai.subVectors(this.origin,e);let c=a*this.direction.dot(Yr.crossVectors(ai,Yr));if(c<0)return null;let l=a*this.direction.dot(ec.cross(ai));if(l<0||c+l>o)return null;let d=-a*ai.dot(tc);return d<0?null:this.at(d/o,r)}applyMatrix4(e){return this.origin.applyMatrix4(e),this.direction.transformDirection(e),this}equals(e){return e.origin.equals(this.origin)&&e.direction.equals(this.direction)}clone(){return new this.constructor().copy(this)}},Ve=class s{constructor(e,t,n,i,r,o,a,c,l,d,u,h,p,g,_,m){s.prototype.isMatrix4=!0,this.elements=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1],e!==void 0&&this.set(e,t,n,i,r,o,a,c,l,d,u,h,p,g,_,m)}set(e,t,n,i,r,o,a,c,l,d,u,h,p,g,_,m){let f=this.elements;return f[0]=e,f[4]=t,f[8]=n,f[12]=i,f[1]=r,f[5]=o,f[9]=a,f[13]=c,f[2]=l,f[6]=d,f[10]=u,f[14]=h,f[3]=p,f[7]=g,f[11]=_,f[15]=m,this}identity(){return this.set(1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1),this}clone(){return new s().fromArray(this.elements)}copy(e){let t=this.elements,n=e.elements;return t[0]=n[0],t[1]=n[1],t[2]=n[2],t[3]=n[3],t[4]=n[4],t[5]=n[5],t[6]=n[6],t[7]=n[7],t[8]=n[8],t[9]=n[9],t[10]=n[10],t[11]=n[11],t[12]=n[12],t[13]=n[13],t[14]=n[14],t[15]=n[15],this}copyPosition(e){let t=this.elements,n=e.elements;return t[12]=n[12],t[13]=n[13],t[14]=n[14],this}setFromMatrix3(e){let t=e.elements;return this.set(t[0],t[3],t[6],0,t[1],t[4],t[7],0,t[2],t[5],t[8],0,0,0,0,1),this}extractBasis(e,t,n){return e.setFromMatrixColumn(this,0),t.setFromMatrixColumn(this,1),n.setFromMatrixColumn(this,2),this}makeBasis(e,t,n){return this.set(e.x,t.x,n.x,0,e.y,t.y,n.y,0,e.z,t.z,n.z,0,0,0,0,1),this}extractRotation(e){let t=this.elements,n=e.elements,i=1/cs.setFromMatrixColumn(e,0).length(),r=1/cs.setFromMatrixColumn(e,1).length(),o=1/cs.setFromMatrixColumn(e,2).length();return t[0]=n[0]*i,t[1]=n[1]*i,t[2]=n[2]*i,t[3]=0,t[4]=n[4]*r,t[5]=n[5]*r,t[6]=n[6]*r,t[7]=0,t[8]=n[8]*o,t[9]=n[9]*o,t[10]=n[10]*o,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromEuler(e){let t=this.elements,n=e.x,i=e.y,r=e.z,o=Math.cos(n),a=Math.sin(n),c=Math.cos(i),l=Math.sin(i),d=Math.cos(r),u=Math.sin(r);if(e.order==="XYZ"){let h=o*d,p=o*u,g=a*d,_=a*u;t[0]=c*d,t[4]=-c*u,t[8]=l,t[1]=p+g*l,t[5]=h-_*l,t[9]=-a*c,t[2]=_-h*l,t[6]=g+p*l,t[10]=o*c}else if(e.order==="YXZ"){let h=c*d,p=c*u,g=l*d,_=l*u;t[0]=h+_*a,t[4]=g*a-p,t[8]=o*l,t[1]=o*u,t[5]=o*d,t[9]=-a,t[2]=p*a-g,t[6]=_+h*a,t[10]=o*c}else if(e.order==="ZXY"){let h=c*d,p=c*u,g=l*d,_=l*u;t[0]=h-_*a,t[4]=-o*u,t[8]=g+p*a,t[1]=p+g*a,t[5]=o*d,t[9]=_-h*a,t[2]=-o*l,t[6]=a,t[10]=o*c}else if(e.order==="ZYX"){let h=o*d,p=o*u,g=a*d,_=a*u;t[0]=c*d,t[4]=g*l-p,t[8]=h*l+_,t[1]=c*u,t[5]=_*l+h,t[9]=p*l-g,t[2]=-l,t[6]=a*c,t[10]=o*c}else if(e.order==="YZX"){let h=o*c,p=o*l,g=a*c,_=a*l;t[0]=c*d,t[4]=_-h*u,t[8]=g*u+p,t[1]=u,t[5]=o*d,t[9]=-a*d,t[2]=-l*d,t[6]=p*u+g,t[10]=h-_*u}else if(e.order==="XZY"){let h=o*c,p=o*l,g=a*c,_=a*l;t[0]=c*d,t[4]=-u,t[8]=l*d,t[1]=h*u+_,t[5]=o*d,t[9]=p*u-g,t[2]=g*u-p,t[6]=a*d,t[10]=_*u+h}return t[3]=0,t[7]=0,t[11]=0,t[12]=0,t[13]=0,t[14]=0,t[15]=1,this}makeRotationFromQuaternion(e){return this.compose(sf,e,rf)}lookAt(e,t,n){let i=this.elements;return sn.subVectors(e,t),sn.lengthSq()===0&&(sn.z=1),sn.normalize(),ci.crossVectors(n,sn),ci.lengthSq()===0&&(Math.abs(n.z)===1?sn.x+=1e-4:sn.z+=1e-4,sn.normalize(),ci.crossVectors(n,sn)),ci.normalize(),Zr.crossVectors(sn,ci),i[0]=ci.x,i[4]=Zr.x,i[8]=sn.x,i[1]=ci.y,i[5]=Zr.y,i[9]=sn.y,i[2]=ci.z,i[6]=Zr.z,i[10]=sn.z,this}multiply(e){return this.multiplyMatrices(this,e)}premultiply(e){return this.multiplyMatrices(e,this)}multiplyMatrices(e,t){let n=e.elements,i=t.elements,r=this.elements,o=n[0],a=n[4],c=n[8],l=n[12],d=n[1],u=n[5],h=n[9],p=n[13],g=n[2],_=n[6],m=n[10],f=n[14],T=n[3],S=n[7],v=n[11],w=n[15],A=i[0],L=i[4],D=i[8],y=i[12],b=i[1],C=i[5],F=i[9],H=i[13],V=i[2],P=i[6],N=i[10],G=i[14],z=i[3],K=i[7],te=i[11],ue=i[15];return r[0]=o*A+a*b+c*V+l*z,r[4]=o*L+a*C+c*P+l*K,r[8]=o*D+a*F+c*N+l*te,r[12]=o*y+a*H+c*G+l*ue,r[1]=d*A+u*b+h*V+p*z,r[5]=d*L+u*C+h*P+p*K,r[9]=d*D+u*F+h*N+p*te,r[13]=d*y+u*H+h*G+p*ue,r[2]=g*A+_*b+m*V+f*z,r[6]=g*L+_*C+m*P+f*K,r[10]=g*D+_*F+m*N+f*te,r[14]=g*y+_*H+m*G+f*ue,r[3]=T*A+S*b+v*V+w*z,r[7]=T*L+S*C+v*P+w*K,r[11]=T*D+S*F+v*N+w*te,r[15]=T*y+S*H+v*G+w*ue,this}multiplyScalar(e){let t=this.elements;return t[0]*=e,t[4]*=e,t[8]*=e,t[12]*=e,t[1]*=e,t[5]*=e,t[9]*=e,t[13]*=e,t[2]*=e,t[6]*=e,t[10]*=e,t[14]*=e,t[3]*=e,t[7]*=e,t[11]*=e,t[15]*=e,this}determinant(){let e=this.elements,t=e[0],n=e[4],i=e[8],r=e[12],o=e[1],a=e[5],c=e[9],l=e[13],d=e[2],u=e[6],h=e[10],p=e[14],g=e[3],_=e[7],m=e[11],f=e[15];return g*(+r*c*u-i*l*u-r*a*h+n*l*h+i*a*p-n*c*p)+_*(+t*c*p-t*l*h+r*o*h-i*o*p+i*l*d-r*c*d)+m*(+t*l*u-t*a*p-r*o*u+n*o*p+r*a*d-n*l*d)+f*(-i*a*d-t*c*u+t*a*h+i*o*u-n*o*h+n*c*d)}transpose(){let e=this.elements,t;return t=e[1],e[1]=e[4],e[4]=t,t=e[2],e[2]=e[8],e[8]=t,t=e[6],e[6]=e[9],e[9]=t,t=e[3],e[3]=e[12],e[12]=t,t=e[7],e[7]=e[13],e[13]=t,t=e[11],e[11]=e[14],e[14]=t,this}setPosition(e,t,n){let i=this.elements;return e.isVector3?(i[12]=e.x,i[13]=e.y,i[14]=e.z):(i[12]=e,i[13]=t,i[14]=n),this}invert(){let e=this.elements,t=e[0],n=e[1],i=e[2],r=e[3],o=e[4],a=e[5],c=e[6],l=e[7],d=e[8],u=e[9],h=e[10],p=e[11],g=e[12],_=e[13],m=e[14],f=e[15],T=u*m*l-_*h*l+_*c*p-a*m*p-u*c*f+a*h*f,S=g*h*l-d*m*l-g*c*p+o*m*p+d*c*f-o*h*f,v=d*_*l-g*u*l+g*a*p-o*_*p-d*a*f+o*u*f,w=g*u*c-d*_*c-g*a*h+o*_*h+d*a*m-o*u*m,A=t*T+n*S+i*v+r*w;if(A===0)return this.set(0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0);let L=1/A;return e[0]=T*L,e[1]=(_*h*r-u*m*r-_*i*p+n*m*p+u*i*f-n*h*f)*L,e[2]=(a*m*r-_*c*r+_*i*l-n*m*l-a*i*f+n*c*f)*L,e[3]=(u*c*r-a*h*r-u*i*l+n*h*l+a*i*p-n*c*p)*L,e[4]=S*L,e[5]=(d*m*r-g*h*r+g*i*p-t*m*p-d*i*f+t*h*f)*L,e[6]=(g*c*r-o*m*r-g*i*l+t*m*l+o*i*f-t*c*f)*L,e[7]=(o*h*r-d*c*r+d*i*l-t*h*l-o*i*p+t*c*p)*L,e[8]=v*L,e[9]=(g*u*r-d*_*r-g*n*p+t*_*p+d*n*f-t*u*f)*L,e[10]=(o*_*r-g*a*r+g*n*l-t*_*l-o*n*f+t*a*f)*L,e[11]=(d*a*r-o*u*r-d*n*l+t*u*l+o*n*p-t*a*p)*L,e[12]=w*L,e[13]=(d*_*i-g*u*i+g*n*h-t*_*h-d*n*m+t*u*m)*L,e[14]=(g*a*i-o*_*i-g*n*c+t*_*c+o*n*m-t*a*m)*L,e[15]=(o*u*i-d*a*i+d*n*c-t*u*c-o*n*h+t*a*h)*L,this}scale(e){let t=this.elements,n=e.x,i=e.y,r=e.z;return t[0]*=n,t[4]*=i,t[8]*=r,t[1]*=n,t[5]*=i,t[9]*=r,t[2]*=n,t[6]*=i,t[10]*=r,t[3]*=n,t[7]*=i,t[11]*=r,this}getMaxScaleOnAxis(){let e=this.elements,t=e[0]*e[0]+e[1]*e[1]+e[2]*e[2],n=e[4]*e[4]+e[5]*e[5]+e[6]*e[6],i=e[8]*e[8]+e[9]*e[9]+e[10]*e[10];return Math.sqrt(Math.max(t,n,i))}makeTranslation(e,t,n){return e.isVector3?this.set(1,0,0,e.x,0,1,0,e.y,0,0,1,e.z,0,0,0,1):this.set(1,0,0,e,0,1,0,t,0,0,1,n,0,0,0,1),this}makeRotationX(e){let t=Math.cos(e),n=Math.sin(e);return this.set(1,0,0,0,0,t,-n,0,0,n,t,0,0,0,0,1),this}makeRotationY(e){let t=Math.cos(e),n=Math.sin(e);return this.set(t,0,n,0,0,1,0,0,-n,0,t,0,0,0,0,1),this}makeRotationZ(e){let t=Math.cos(e),n=Math.sin(e);return this.set(t,-n,0,0,n,t,0,0,0,0,1,0,0,0,0,1),this}makeRotationAxis(e,t){let n=Math.cos(t),i=Math.sin(t),r=1-n,o=e.x,a=e.y,c=e.z,l=r*o,d=r*a;return this.set(l*o+n,l*a-i*c,l*c+i*a,0,l*a+i*c,d*a+n,d*c-i*o,0,l*c-i*a,d*c+i*o,r*c*c+n,0,0,0,0,1),this}makeScale(e,t,n){return this.set(e,0,0,0,0,t,0,0,0,0,n,0,0,0,0,1),this}makeShear(e,t,n,i,r,o){return this.set(1,n,r,0,e,1,o,0,t,i,1,0,0,0,0,1),this}compose(e,t,n){let i=this.elements,r=t._x,o=t._y,a=t._z,c=t._w,l=r+r,d=o+o,u=a+a,h=r*l,p=r*d,g=r*u,_=o*d,m=o*u,f=a*u,T=c*l,S=c*d,v=c*u,w=n.x,A=n.y,L=n.z;return i[0]=(1-(_+f))*w,i[1]=(p+v)*w,i[2]=(g-S)*w,i[3]=0,i[4]=(p-v)*A,i[5]=(1-(h+f))*A,i[6]=(m+T)*A,i[7]=0,i[8]=(g+S)*L,i[9]=(m-T)*L,i[10]=(1-(h+_))*L,i[11]=0,i[12]=e.x,i[13]=e.y,i[14]=e.z,i[15]=1,this}decompose(e,t,n){let i=this.elements,r=cs.set(i[0],i[1],i[2]).length(),o=cs.set(i[4],i[5],i[6]).length(),a=cs.set(i[8],i[9],i[10]).length();this.determinant()<0&&(r=-r),e.x=i[12],e.y=i[13],e.z=i[14],yn.copy(this);let l=1/r,d=1/o,u=1/a;return yn.elements[0]*=l,yn.elements[1]*=l,yn.elements[2]*=l,yn.elements[4]*=d,yn.elements[5]*=d,yn.elements[6]*=d,yn.elements[8]*=u,yn.elements[9]*=u,yn.elements[10]*=u,t.setFromRotationMatrix(yn),n.x=r,n.y=o,n.z=a,this}makePerspective(e,t,n,i,r,o,a=Mn,c=!1){let l=this.elements,d=2*r/(t-e),u=2*r/(n-i),h=(t+e)/(t-e),p=(n+i)/(n-i),g,_;if(c)g=r/(o-r),_=o*r/(o-r);else if(a===Mn)g=-(o+r)/(o-r),_=-2*o*r/(o-r);else if(a===or)g=-o/(o-r),_=-o*r/(o-r);else throw new Error("THREE.Matrix4.makePerspective(): Invalid coordinate system: "+a);return l[0]=d,l[4]=0,l[8]=h,l[12]=0,l[1]=0,l[5]=u,l[9]=p,l[13]=0,l[2]=0,l[6]=0,l[10]=g,l[14]=_,l[3]=0,l[7]=0,l[11]=-1,l[15]=0,this}makeOrthographic(e,t,n,i,r,o,a=Mn,c=!1){let l=this.elements,d=2/(t-e),u=2/(n-i),h=-(t+e)/(t-e),p=-(n+i)/(n-i),g,_;if(c)g=1/(o-r),_=o/(o-r);else if(a===Mn)g=-2/(o-r),_=-(o+r)/(o-r);else if(a===or)g=-1/(o-r),_=-r/(o-r);else throw new Error("THREE.Matrix4.makeOrthographic(): Invalid coordinate system: "+a);return l[0]=d,l[4]=0,l[8]=0,l[12]=h,l[1]=0,l[5]=u,l[9]=0,l[13]=p,l[2]=0,l[6]=0,l[10]=g,l[14]=_,l[3]=0,l[7]=0,l[11]=0,l[15]=1,this}equals(e){let t=this.elements,n=e.elements;for(let i=0;i<16;i++)if(t[i]!==n[i])return!1;return!0}fromArray(e,t=0){for(let n=0;n<16;n++)this.elements[n]=e[n+t];return this}toArray(e=[],t=0){let n=this.elements;return e[t]=n[0],e[t+1]=n[1],e[t+2]=n[2],e[t+3]=n[3],e[t+4]=n[4],e[t+5]=n[5],e[t+6]=n[6],e[t+7]=n[7],e[t+8]=n[8],e[t+9]=n[9],e[t+10]=n[10],e[t+11]=n[11],e[t+12]=n[12],e[t+13]=n[13],e[t+14]=n[14],e[t+15]=n[15],e}},cs=new I,yn=new Ve,sf=new I(0,0,0),rf=new I(1,1,1),ci=new I,Zr=new I,sn=new I,cd=new Ve,ld=new qe,wn=class s{constructor(e=0,t=0,n=0,i=s.DEFAULT_ORDER){this.isEuler=!0,this._x=e,this._y=t,this._z=n,this._order=i}get x(){return this._x}set x(e){this._x=e,this._onChangeCallback()}get y(){return this._y}set y(e){this._y=e,this._onChangeCallback()}get z(){return this._z}set z(e){this._z=e,this._onChangeCallback()}get order(){return this._order}set order(e){this._order=e,this._onChangeCallback()}set(e,t,n,i=this._order){return this._x=e,this._y=t,this._z=n,this._order=i,this._onChangeCallback(),this}clone(){return new this.constructor(this._x,this._y,this._z,this._order)}copy(e){return this._x=e._x,this._y=e._y,this._z=e._z,this._order=e._order,this._onChangeCallback(),this}setFromRotationMatrix(e,t=this._order,n=!0){let i=e.elements,r=i[0],o=i[4],a=i[8],c=i[1],l=i[5],d=i[9],u=i[2],h=i[6],p=i[10];switch(t){case"XYZ":this._y=Math.asin(Ze(a,-1,1)),Math.abs(a)<.9999999?(this._x=Math.atan2(-d,p),this._z=Math.atan2(-o,r)):(this._x=Math.atan2(h,l),this._z=0);break;case"YXZ":this._x=Math.asin(-Ze(d,-1,1)),Math.abs(d)<.9999999?(this._y=Math.atan2(a,p),this._z=Math.atan2(c,l)):(this._y=Math.atan2(-u,r),this._z=0);break;case"ZXY":this._x=Math.asin(Ze(h,-1,1)),Math.abs(h)<.9999999?(this._y=Math.atan2(-u,p),this._z=Math.atan2(-o,l)):(this._y=0,this._z=Math.atan2(c,r));break;case"ZYX":this._y=Math.asin(-Ze(u,-1,1)),Math.abs(u)<.9999999?(this._x=Math.atan2(h,p),this._z=Math.atan2(c,r)):(this._x=0,this._z=Math.atan2(-o,l));break;case"YZX":this._z=Math.asin(Ze(c,-1,1)),Math.abs(c)<.9999999?(this._x=Math.atan2(-d,l),this._y=Math.atan2(-u,r)):(this._x=0,this._y=Math.atan2(a,p));break;case"XZY":this._z=Math.asin(-Ze(o,-1,1)),Math.abs(o)<.9999999?(this._x=Math.atan2(h,l),this._y=Math.atan2(a,r)):(this._x=Math.atan2(-d,p),this._y=0);break;default:console.warn("THREE.Euler: .setFromRotationMatrix() encountered an unknown order: "+t)}return this._order=t,n===!0&&this._onChangeCallback(),this}setFromQuaternion(e,t,n){return cd.makeRotationFromQuaternion(e),this.setFromRotationMatrix(cd,t,n)}setFromVector3(e,t=this._order){return this.set(e.x,e.y,e.z,t)}reorder(e){return ld.setFromEuler(this),this.setFromQuaternion(ld,e)}equals(e){return e._x===this._x&&e._y===this._y&&e._z===this._z&&e._order===this._order}fromArray(e){return this._x=e[0],this._y=e[1],this._z=e[2],e[3]!==void 0&&(this._order=e[3]),this._onChangeCallback(),this}toArray(e=[],t=0){return e[t]=this._x,e[t+1]=this._y,e[t+2]=this._z,e[t+3]=this._order,e}_onChange(e){return this._onChangeCallback=e,this}_onChangeCallback(){}*[Symbol.iterator](){yield this._x,yield this._y,yield this._z,yield this._order}};wn.DEFAULT_ORDER="XYZ";var cr=class{constructor(){this.mask=1}set(e){this.mask=(1<<e|0)>>>0}enable(e){this.mask|=1<<e|0}enableAll(){this.mask=-1}toggle(e){this.mask^=1<<e|0}disable(e){this.mask&=~(1<<e|0)}disableAll(){this.mask=0}test(e){return(this.mask&e.mask)!==0}isEnabled(e){return(this.mask&(1<<e|0))!==0}},of=0,dd=new I,ls=new qe,Wn=new Ve,Kr=new I,Ks=new I,af=new I,cf=new qe,ud=new I(1,0,0),hd=new I(0,1,0),fd=new I(0,0,1),pd={type:"added"},lf={type:"removed"},ds={type:"childadded",child:null},nc={type:"childremoved",child:null},mt=class s extends Tn{constructor(){super(),this.isObject3D=!0,Object.defineProperty(this,"id",{value:of++}),this.uuid=Sn(),this.name="",this.type="Object3D",this.parent=null,this.children=[],this.up=s.DEFAULT_UP.clone();let e=new I,t=new wn,n=new qe,i=new I(1,1,1);function r(){n.setFromEuler(t,!1)}function o(){t.setFromQuaternion(n,void 0,!1)}t._onChange(r),n._onChange(o),Object.defineProperties(this,{position:{configurable:!0,enumerable:!0,value:e},rotation:{configurable:!0,enumerable:!0,value:t},quaternion:{configurable:!0,enumerable:!0,value:n},scale:{configurable:!0,enumerable:!0,value:i},modelViewMatrix:{value:new Ve},normalMatrix:{value:new je}}),this.matrix=new Ve,this.matrixWorld=new Ve,this.matrixAutoUpdate=s.DEFAULT_MATRIX_AUTO_UPDATE,this.matrixWorldAutoUpdate=s.DEFAULT_MATRIX_WORLD_AUTO_UPDATE,this.matrixWorldNeedsUpdate=!1,this.layers=new cr,this.visible=!0,this.castShadow=!1,this.receiveShadow=!1,this.frustumCulled=!0,this.renderOrder=0,this.animations=[],this.customDepthMaterial=void 0,this.customDistanceMaterial=void 0,this.userData={}}onBeforeShadow(){}onAfterShadow(){}onBeforeRender(){}onAfterRender(){}applyMatrix4(e){this.matrixAutoUpdate&&this.updateMatrix(),this.matrix.premultiply(e),this.matrix.decompose(this.position,this.quaternion,this.scale)}applyQuaternion(e){return this.quaternion.premultiply(e),this}setRotationFromAxisAngle(e,t){this.quaternion.setFromAxisAngle(e,t)}setRotationFromEuler(e){this.quaternion.setFromEuler(e,!0)}setRotationFromMatrix(e){this.quaternion.setFromRotationMatrix(e)}setRotationFromQuaternion(e){this.quaternion.copy(e)}rotateOnAxis(e,t){return ls.setFromAxisAngle(e,t),this.quaternion.multiply(ls),this}rotateOnWorldAxis(e,t){return ls.setFromAxisAngle(e,t),this.quaternion.premultiply(ls),this}rotateX(e){return this.rotateOnAxis(ud,e)}rotateY(e){return this.rotateOnAxis(hd,e)}rotateZ(e){return this.rotateOnAxis(fd,e)}translateOnAxis(e,t){return dd.copy(e).applyQuaternion(this.quaternion),this.position.add(dd.multiplyScalar(t)),this}translateX(e){return this.translateOnAxis(ud,e)}translateY(e){return this.translateOnAxis(hd,e)}translateZ(e){return this.translateOnAxis(fd,e)}localToWorld(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(this.matrixWorld)}worldToLocal(e){return this.updateWorldMatrix(!0,!1),e.applyMatrix4(Wn.copy(this.matrixWorld).invert())}lookAt(e,t,n){e.isVector3?Kr.copy(e):Kr.set(e,t,n);let i=this.parent;this.updateWorldMatrix(!0,!1),Ks.setFromMatrixPosition(this.matrixWorld),this.isCamera||this.isLight?Wn.lookAt(Ks,Kr,this.up):Wn.lookAt(Kr,Ks,this.up),this.quaternion.setFromRotationMatrix(Wn),i&&(Wn.extractRotation(i.matrixWorld),ls.setFromRotationMatrix(Wn),this.quaternion.premultiply(ls.invert()))}add(e){if(arguments.length>1){for(let t=0;t<arguments.length;t++)this.add(arguments[t]);return this}return e===this?(console.error("THREE.Object3D.add: object can't be added as a child of itself.",e),this):(e&&e.isObject3D?(e.removeFromParent(),e.parent=this,this.children.push(e),e.dispatchEvent(pd),ds.child=e,this.dispatchEvent(ds),ds.child=null):console.error("THREE.Object3D.add: object not an instance of THREE.Object3D.",e),this)}remove(e){if(arguments.length>1){for(let n=0;n<arguments.length;n++)this.remove(arguments[n]);return this}let t=this.children.indexOf(e);return t!==-1&&(e.parent=null,this.children.splice(t,1),e.dispatchEvent(lf),nc.child=e,this.dispatchEvent(nc),nc.child=null),this}removeFromParent(){let e=this.parent;return e!==null&&e.remove(this),this}clear(){return this.remove(...this.children)}attach(e){return this.updateWorldMatrix(!0,!1),Wn.copy(this.matrixWorld).invert(),e.parent!==null&&(e.parent.updateWorldMatrix(!0,!1),Wn.multiply(e.parent.matrixWorld)),e.applyMatrix4(Wn),e.removeFromParent(),e.parent=this,this.children.push(e),e.updateWorldMatrix(!1,!0),e.dispatchEvent(pd),ds.child=e,this.dispatchEvent(ds),ds.child=null,this}getObjectById(e){return this.getObjectByProperty("id",e)}getObjectByName(e){return this.getObjectByProperty("name",e)}getObjectByProperty(e,t){if(this[e]===t)return this;for(let n=0,i=this.children.length;n<i;n++){let o=this.children[n].getObjectByProperty(e,t);if(o!==void 0)return o}}getObjectsByProperty(e,t,n=[]){this[e]===t&&n.push(this);let i=this.children;for(let r=0,o=i.length;r<o;r++)i[r].getObjectsByProperty(e,t,n);return n}getWorldPosition(e){return this.updateWorldMatrix(!0,!1),e.setFromMatrixPosition(this.matrixWorld)}getWorldQuaternion(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Ks,e,af),e}getWorldScale(e){return this.updateWorldMatrix(!0,!1),this.matrixWorld.decompose(Ks,cf,e),e}getWorldDirection(e){this.updateWorldMatrix(!0,!1);let t=this.matrixWorld.elements;return e.set(t[8],t[9],t[10]).normalize()}raycast(){}traverse(e){e(this);let t=this.children;for(let n=0,i=t.length;n<i;n++)t[n].traverse(e)}traverseVisible(e){if(this.visible===!1)return;e(this);let t=this.children;for(let n=0,i=t.length;n<i;n++)t[n].traverseVisible(e)}traverseAncestors(e){let t=this.parent;t!==null&&(e(t),t.traverseAncestors(e))}updateMatrix(){this.matrix.compose(this.position,this.quaternion,this.scale),this.matrixWorldNeedsUpdate=!0}updateMatrixWorld(e){this.matrixAutoUpdate&&this.updateMatrix(),(this.matrixWorldNeedsUpdate||e)&&(this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),this.matrixWorldNeedsUpdate=!1,e=!0);let t=this.children;for(let n=0,i=t.length;n<i;n++)t[n].updateMatrixWorld(e)}updateWorldMatrix(e,t){let n=this.parent;if(e===!0&&n!==null&&n.updateWorldMatrix(!0,!1),this.matrixAutoUpdate&&this.updateMatrix(),this.matrixWorldAutoUpdate===!0&&(this.parent===null?this.matrixWorld.copy(this.matrix):this.matrixWorld.multiplyMatrices(this.parent.matrixWorld,this.matrix)),t===!0){let i=this.children;for(let r=0,o=i.length;r<o;r++)i[r].updateWorldMatrix(!1,!0)}}toJSON(e){let t=e===void 0||typeof e=="string",n={};t&&(e={geometries:{},materials:{},textures:{},images:{},shapes:{},skeletons:{},animations:{},nodes:{}},n.metadata={version:4.7,type:"Object",generator:"Object3D.toJSON"});let i={};i.uuid=this.uuid,i.type=this.type,this.name!==""&&(i.name=this.name),this.castShadow===!0&&(i.castShadow=!0),this.receiveShadow===!0&&(i.receiveShadow=!0),this.visible===!1&&(i.visible=!1),this.frustumCulled===!1&&(i.frustumCulled=!1),this.renderOrder!==0&&(i.renderOrder=this.renderOrder),Object.keys(this.userData).length>0&&(i.userData=this.userData),i.layers=this.layers.mask,i.matrix=this.matrix.toArray(),i.up=this.up.toArray(),this.matrixAutoUpdate===!1&&(i.matrixAutoUpdate=!1),this.isInstancedMesh&&(i.type="InstancedMesh",i.count=this.count,i.instanceMatrix=this.instanceMatrix.toJSON(),this.instanceColor!==null&&(i.instanceColor=this.instanceColor.toJSON())),this.isBatchedMesh&&(i.type="BatchedMesh",i.perObjectFrustumCulled=this.perObjectFrustumCulled,i.sortObjects=this.sortObjects,i.drawRanges=this._drawRanges,i.reservedRanges=this._reservedRanges,i.geometryInfo=this._geometryInfo.map(a=>({...a,boundingBox:a.boundingBox?a.boundingBox.toJSON():void 0,boundingSphere:a.boundingSphere?a.boundingSphere.toJSON():void 0})),i.instanceInfo=this._instanceInfo.map(a=>({...a})),i.availableInstanceIds=this._availableInstanceIds.slice(),i.availableGeometryIds=this._availableGeometryIds.slice(),i.nextIndexStart=this._nextIndexStart,i.nextVertexStart=this._nextVertexStart,i.geometryCount=this._geometryCount,i.maxInstanceCount=this._maxInstanceCount,i.maxVertexCount=this._maxVertexCount,i.maxIndexCount=this._maxIndexCount,i.geometryInitialized=this._geometryInitialized,i.matricesTexture=this._matricesTexture.toJSON(e),i.indirectTexture=this._indirectTexture.toJSON(e),this._colorsTexture!==null&&(i.colorsTexture=this._colorsTexture.toJSON(e)),this.boundingSphere!==null&&(i.boundingSphere=this.boundingSphere.toJSON()),this.boundingBox!==null&&(i.boundingBox=this.boundingBox.toJSON()));function r(a,c){return a[c.uuid]===void 0&&(a[c.uuid]=c.toJSON(e)),c.uuid}if(this.isScene)this.background&&(this.background.isColor?i.background=this.background.toJSON():this.background.isTexture&&(i.background=this.background.toJSON(e).uuid)),this.environment&&this.environment.isTexture&&this.environment.isRenderTargetTexture!==!0&&(i.environment=this.environment.toJSON(e).uuid);else if(this.isMesh||this.isLine||this.isPoints){i.geometry=r(e.geometries,this.geometry);let a=this.geometry.parameters;if(a!==void 0&&a.shapes!==void 0){let c=a.shapes;if(Array.isArray(c))for(let l=0,d=c.length;l<d;l++){let u=c[l];r(e.shapes,u)}else r(e.shapes,c)}}if(this.isSkinnedMesh&&(i.bindMode=this.bindMode,i.bindMatrix=this.bindMatrix.toArray(),this.skeleton!==void 0&&(r(e.skeletons,this.skeleton),i.skeleton=this.skeleton.uuid)),this.material!==void 0)if(Array.isArray(this.material)){let a=[];for(let c=0,l=this.material.length;c<l;c++)a.push(r(e.materials,this.material[c]));i.material=a}else i.material=r(e.materials,this.material);if(this.children.length>0){i.children=[];for(let a=0;a<this.children.length;a++)i.children.push(this.children[a].toJSON(e).object)}if(this.animations.length>0){i.animations=[];for(let a=0;a<this.animations.length;a++){let c=this.animations[a];i.animations.push(r(e.animations,c))}}if(t){let a=o(e.geometries),c=o(e.materials),l=o(e.textures),d=o(e.images),u=o(e.shapes),h=o(e.skeletons),p=o(e.animations),g=o(e.nodes);a.length>0&&(n.geometries=a),c.length>0&&(n.materials=c),l.length>0&&(n.textures=l),d.length>0&&(n.images=d),u.length>0&&(n.shapes=u),h.length>0&&(n.skeletons=h),p.length>0&&(n.animations=p),g.length>0&&(n.nodes=g)}return n.object=i,n;function o(a){let c=[];for(let l in a){let d=a[l];delete d.metadata,c.push(d)}return c}}clone(e){return new this.constructor().copy(this,e)}copy(e,t=!0){if(this.name=e.name,this.up.copy(e.up),this.position.copy(e.position),this.rotation.order=e.rotation.order,this.quaternion.copy(e.quaternion),this.scale.copy(e.scale),this.matrix.copy(e.matrix),this.matrixWorld.copy(e.matrixWorld),this.matrixAutoUpdate=e.matrixAutoUpdate,this.matrixWorldAutoUpdate=e.matrixWorldAutoUpdate,this.matrixWorldNeedsUpdate=e.matrixWorldNeedsUpdate,this.layers.mask=e.layers.mask,this.visible=e.visible,this.castShadow=e.castShadow,this.receiveShadow=e.receiveShadow,this.frustumCulled=e.frustumCulled,this.renderOrder=e.renderOrder,this.animations=e.animations.slice(),this.userData=JSON.parse(JSON.stringify(e.userData)),t===!0)for(let n=0;n<e.children.length;n++){let i=e.children[n];this.add(i.clone())}return this}};mt.DEFAULT_UP=new I(0,1,0);mt.DEFAULT_MATRIX_AUTO_UPDATE=!0;mt.DEFAULT_MATRIX_WORLD_AUTO_UPDATE=!0;var vn=new I,Xn=new I,ic=new I,qn=new I,us=new I,hs=new I,md=new I,sc=new I,rc=new I,oc=new I,ac=new et,cc=new et,lc=new et,ui=class s{constructor(e=new I,t=new I,n=new I){this.a=e,this.b=t,this.c=n}static getNormal(e,t,n,i){i.subVectors(n,t),vn.subVectors(e,t),i.cross(vn);let r=i.lengthSq();return r>0?i.multiplyScalar(1/Math.sqrt(r)):i.set(0,0,0)}static getBarycoord(e,t,n,i,r){vn.subVectors(i,t),Xn.subVectors(n,t),ic.subVectors(e,t);let o=vn.dot(vn),a=vn.dot(Xn),c=vn.dot(ic),l=Xn.dot(Xn),d=Xn.dot(ic),u=o*l-a*a;if(u===0)return r.set(0,0,0),null;let h=1/u,p=(l*c-a*d)*h,g=(o*d-a*c)*h;return r.set(1-p-g,g,p)}static containsPoint(e,t,n,i){return this.getBarycoord(e,t,n,i,qn)===null?!1:qn.x>=0&&qn.y>=0&&qn.x+qn.y<=1}static getInterpolation(e,t,n,i,r,o,a,c){return this.getBarycoord(e,t,n,i,qn)===null?(c.x=0,c.y=0,"z"in c&&(c.z=0),"w"in c&&(c.w=0),null):(c.setScalar(0),c.addScaledVector(r,qn.x),c.addScaledVector(o,qn.y),c.addScaledVector(a,qn.z),c)}static getInterpolatedAttribute(e,t,n,i,r,o){return ac.setScalar(0),cc.setScalar(0),lc.setScalar(0),ac.fromBufferAttribute(e,t),cc.fromBufferAttribute(e,n),lc.fromBufferAttribute(e,i),o.setScalar(0),o.addScaledVector(ac,r.x),o.addScaledVector(cc,r.y),o.addScaledVector(lc,r.z),o}static isFrontFacing(e,t,n,i){return vn.subVectors(n,t),Xn.subVectors(e,t),vn.cross(Xn).dot(i)<0}set(e,t,n){return this.a.copy(e),this.b.copy(t),this.c.copy(n),this}setFromPointsAndIndices(e,t,n,i){return this.a.copy(e[t]),this.b.copy(e[n]),this.c.copy(e[i]),this}setFromAttributeAndIndices(e,t,n,i){return this.a.fromBufferAttribute(e,t),this.b.fromBufferAttribute(e,n),this.c.fromBufferAttribute(e,i),this}clone(){return new this.constructor().copy(this)}copy(e){return this.a.copy(e.a),this.b.copy(e.b),this.c.copy(e.c),this}getArea(){return vn.subVectors(this.c,this.b),Xn.subVectors(this.a,this.b),vn.cross(Xn).length()*.5}getMidpoint(e){return e.addVectors(this.a,this.b).add(this.c).multiplyScalar(1/3)}getNormal(e){return s.getNormal(this.a,this.b,this.c,e)}getPlane(e){return e.setFromCoplanarPoints(this.a,this.b,this.c)}getBarycoord(e,t){return s.getBarycoord(e,this.a,this.b,this.c,t)}getInterpolation(e,t,n,i,r){return s.getInterpolation(e,this.a,this.b,this.c,t,n,i,r)}containsPoint(e){return s.containsPoint(e,this.a,this.b,this.c)}isFrontFacing(e){return s.isFrontFacing(this.a,this.b,this.c,e)}intersectsBox(e){return e.intersectsTriangle(this)}closestPointToPoint(e,t){let n=this.a,i=this.b,r=this.c,o,a;us.subVectors(i,n),hs.subVectors(r,n),sc.subVectors(e,n);let c=us.dot(sc),l=hs.dot(sc);if(c<=0&&l<=0)return t.copy(n);rc.subVectors(e,i);let d=us.dot(rc),u=hs.dot(rc);if(d>=0&&u<=d)return t.copy(i);let h=c*u-d*l;if(h<=0&&c>=0&&d<=0)return o=c/(c-d),t.copy(n).addScaledVector(us,o);oc.subVectors(e,r);let p=us.dot(oc),g=hs.dot(oc);if(g>=0&&p<=g)return t.copy(r);let _=p*l-c*g;if(_<=0&&l>=0&&g<=0)return a=l/(l-g),t.copy(n).addScaledVector(hs,a);let m=d*g-p*u;if(m<=0&&u-d>=0&&p-g>=0)return md.subVectors(r,i),a=(u-d)/(u-d+(p-g)),t.copy(i).addScaledVector(md,a);let f=1/(m+_+h);return o=_*f,a=h*f,t.copy(n).addScaledVector(us,o).addScaledVector(hs,a)}equals(e){return e.a.equals(this.a)&&e.b.equals(this.b)&&e.c.equals(this.c)}},Cu={aliceblue:15792383,antiquewhite:16444375,aqua:65535,aquamarine:8388564,azure:15794175,beige:16119260,bisque:16770244,black:0,blanchedalmond:16772045,blue:255,blueviolet:9055202,brown:10824234,burlywood:14596231,cadetblue:6266528,chartreuse:8388352,chocolate:13789470,coral:16744272,cornflowerblue:6591981,cornsilk:16775388,crimson:14423100,cyan:65535,darkblue:139,darkcyan:35723,darkgoldenrod:12092939,darkgray:11119017,darkgreen:25600,darkgrey:11119017,darkkhaki:12433259,darkmagenta:9109643,darkolivegreen:5597999,darkorange:16747520,darkorchid:10040012,darkred:9109504,darksalmon:15308410,darkseagreen:9419919,darkslateblue:4734347,darkslategray:3100495,darkslategrey:3100495,darkturquoise:52945,darkviolet:9699539,deeppink:16716947,deepskyblue:49151,dimgray:6908265,dimgrey:6908265,dodgerblue:2003199,firebrick:11674146,floralwhite:16775920,forestgreen:2263842,fuchsia:16711935,gainsboro:14474460,ghostwhite:16316671,gold:16766720,goldenrod:14329120,gray:8421504,green:32768,greenyellow:11403055,grey:8421504,honeydew:15794160,hotpink:16738740,indianred:13458524,indigo:4915330,ivory:16777200,khaki:15787660,lavender:15132410,lavenderblush:16773365,lawngreen:8190976,lemonchiffon:16775885,lightblue:11393254,lightcoral:15761536,lightcyan:14745599,lightgoldenrodyellow:16448210,lightgray:13882323,lightgreen:9498256,lightgrey:13882323,lightpink:16758465,lightsalmon:16752762,lightseagreen:2142890,lightskyblue:8900346,lightslategray:7833753,lightslategrey:7833753,lightsteelblue:11584734,lightyellow:16777184,lime:65280,limegreen:3329330,linen:16445670,magenta:16711935,maroon:8388608,mediumaquamarine:6737322,mediumblue:205,mediumorchid:12211667,mediumpurple:9662683,mediumseagreen:3978097,mediumslateblue:8087790,mediumspringgreen:64154,mediumturquoise:4772300,mediumvioletred:13047173,midnightblue:1644912,mintcream:16121850,mistyrose:16770273,moccasin:16770229,navajowhite:16768685,navy:128,oldlace:16643558,olive:8421376,olivedrab:7048739,orange:16753920,orangered:16729344,orchid:14315734,palegoldenrod:15657130,palegreen:10025880,paleturquoise:11529966,palevioletred:14381203,papayawhip:16773077,peachpuff:16767673,peru:13468991,pink:16761035,plum:14524637,powderblue:11591910,purple:8388736,rebeccapurple:6697881,red:16711680,rosybrown:12357519,royalblue:4286945,saddlebrown:9127187,salmon:16416882,sandybrown:16032864,seagreen:3050327,seashell:16774638,sienna:10506797,silver:12632256,skyblue:8900331,slateblue:6970061,slategray:7372944,slategrey:7372944,snow:16775930,springgreen:65407,steelblue:4620980,tan:13808780,teal:32896,thistle:14204888,tomato:16737095,turquoise:4251856,violet:15631086,wheat:16113331,white:16777215,whitesmoke:16119285,yellow:16776960,yellowgreen:10145074},li={h:0,s:0,l:0},Jr={h:0,s:0,l:0};function dc(s,e,t){return t<0&&(t+=1),t>1&&(t-=1),t<1/6?s+(e-s)*6*t:t<1/2?e:t<2/3?s+(e-s)*6*(2/3-t):s}var Be=class{constructor(e,t,n){return this.isColor=!0,this.r=1,this.g=1,this.b=1,this.set(e,t,n)}set(e,t,n){if(t===void 0&&n===void 0){let i=e;i&&i.isColor?this.copy(i):typeof i=="number"?this.setHex(i):typeof i=="string"&&this.setStyle(i)}else this.setRGB(e,t,n);return this}setScalar(e){return this.r=e,this.g=e,this.b=e,this}setHex(e,t=Mt){return e=Math.floor(e),this.r=(e>>16&255)/255,this.g=(e>>8&255)/255,this.b=(e&255)/255,$e.colorSpaceToWorking(this,t),this}setRGB(e,t,n,i=$e.workingColorSpace){return this.r=e,this.g=t,this.b=n,$e.colorSpaceToWorking(this,i),this}setHSL(e,t,n,i=$e.workingColorSpace){if(e=Wc(e,1),t=Ze(t,0,1),n=Ze(n,0,1),t===0)this.r=this.g=this.b=n;else{let r=n<=.5?n*(1+t):n+t-n*t,o=2*n-r;this.r=dc(o,r,e+1/3),this.g=dc(o,r,e),this.b=dc(o,r,e-1/3)}return $e.colorSpaceToWorking(this,i),this}setStyle(e,t=Mt){function n(r){r!==void 0&&parseFloat(r)<1&&console.warn("THREE.Color: Alpha component of "+e+" will be ignored.")}let i;if(i=/^(\w+)\(([^\)]*)\)/.exec(e)){let r,o=i[1],a=i[2];switch(o){case"rgb":case"rgba":if(r=/^\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return n(r[4]),this.setRGB(Math.min(255,parseInt(r[1],10))/255,Math.min(255,parseInt(r[2],10))/255,Math.min(255,parseInt(r[3],10))/255,t);if(r=/^\s*(\d+)\%\s*,\s*(\d+)\%\s*,\s*(\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return n(r[4]),this.setRGB(Math.min(100,parseInt(r[1],10))/100,Math.min(100,parseInt(r[2],10))/100,Math.min(100,parseInt(r[3],10))/100,t);break;case"hsl":case"hsla":if(r=/^\s*(\d*\.?\d+)\s*,\s*(\d*\.?\d+)\%\s*,\s*(\d*\.?\d+)\%\s*(?:,\s*(\d*\.?\d+)\s*)?$/.exec(a))return n(r[4]),this.setHSL(parseFloat(r[1])/360,parseFloat(r[2])/100,parseFloat(r[3])/100,t);break;default:console.warn("THREE.Color: Unknown color model "+e)}}else if(i=/^\#([A-Fa-f\d]+)$/.exec(e)){let r=i[1],o=r.length;if(o===3)return this.setRGB(parseInt(r.charAt(0),16)/15,parseInt(r.charAt(1),16)/15,parseInt(r.charAt(2),16)/15,t);if(o===6)return this.setHex(parseInt(r,16),t);console.warn("THREE.Color: Invalid hex color "+e)}else if(e&&e.length>0)return this.setColorName(e,t);return this}setColorName(e,t=Mt){let n=Cu[e.toLowerCase()];return n!==void 0?this.setHex(n,t):console.warn("THREE.Color: Unknown color "+e),this}clone(){return new this.constructor(this.r,this.g,this.b)}copy(e){return this.r=e.r,this.g=e.g,this.b=e.b,this}copySRGBToLinear(e){return this.r=Zn(e.r),this.g=Zn(e.g),this.b=Zn(e.b),this}copyLinearToSRGB(e){return this.r=xs(e.r),this.g=xs(e.g),this.b=xs(e.b),this}convertSRGBToLinear(){return this.copySRGBToLinear(this),this}convertLinearToSRGB(){return this.copyLinearToSRGB(this),this}getHex(e=Mt){return $e.workingToColorSpace(Ot.copy(this),e),Math.round(Ze(Ot.r*255,0,255))*65536+Math.round(Ze(Ot.g*255,0,255))*256+Math.round(Ze(Ot.b*255,0,255))}getHexString(e=Mt){return("000000"+this.getHex(e).toString(16)).slice(-6)}getHSL(e,t=$e.workingColorSpace){$e.workingToColorSpace(Ot.copy(this),t);let n=Ot.r,i=Ot.g,r=Ot.b,o=Math.max(n,i,r),a=Math.min(n,i,r),c,l,d=(a+o)/2;if(a===o)c=0,l=0;else{let u=o-a;switch(l=d<=.5?u/(o+a):u/(2-o-a),o){case n:c=(i-r)/u+(i<r?6:0);break;case i:c=(r-n)/u+2;break;case r:c=(n-i)/u+4;break}c/=6}return e.h=c,e.s=l,e.l=d,e}getRGB(e,t=$e.workingColorSpace){return $e.workingToColorSpace(Ot.copy(this),t),e.r=Ot.r,e.g=Ot.g,e.b=Ot.b,e}getStyle(e=Mt){$e.workingToColorSpace(Ot.copy(this),e);let t=Ot.r,n=Ot.g,i=Ot.b;return e!==Mt?`color(${e} ${t.toFixed(3)} ${n.toFixed(3)} ${i.toFixed(3)})`:`rgb(${Math.round(t*255)},${Math.round(n*255)},${Math.round(i*255)})`}offsetHSL(e,t,n){return this.getHSL(li),this.setHSL(li.h+e,li.s+t,li.l+n)}add(e){return this.r+=e.r,this.g+=e.g,this.b+=e.b,this}addColors(e,t){return this.r=e.r+t.r,this.g=e.g+t.g,this.b=e.b+t.b,this}addScalar(e){return this.r+=e,this.g+=e,this.b+=e,this}sub(e){return this.r=Math.max(0,this.r-e.r),this.g=Math.max(0,this.g-e.g),this.b=Math.max(0,this.b-e.b),this}multiply(e){return this.r*=e.r,this.g*=e.g,this.b*=e.b,this}multiplyScalar(e){return this.r*=e,this.g*=e,this.b*=e,this}lerp(e,t){return this.r+=(e.r-this.r)*t,this.g+=(e.g-this.g)*t,this.b+=(e.b-this.b)*t,this}lerpColors(e,t,n){return this.r=e.r+(t.r-e.r)*n,this.g=e.g+(t.g-e.g)*n,this.b=e.b+(t.b-e.b)*n,this}lerpHSL(e,t){this.getHSL(li),e.getHSL(Jr);let n=ir(li.h,Jr.h,t),i=ir(li.s,Jr.s,t),r=ir(li.l,Jr.l,t);return this.setHSL(n,i,r),this}setFromVector3(e){return this.r=e.x,this.g=e.y,this.b=e.z,this}applyMatrix3(e){let t=this.r,n=this.g,i=this.b,r=e.elements;return this.r=r[0]*t+r[3]*n+r[6]*i,this.g=r[1]*t+r[4]*n+r[7]*i,this.b=r[2]*t+r[5]*n+r[8]*i,this}equals(e){return e.r===this.r&&e.g===this.g&&e.b===this.b}fromArray(e,t=0){return this.r=e[t],this.g=e[t+1],this.b=e[t+2],this}toArray(e=[],t=0){return e[t]=this.r,e[t+1]=this.g,e[t+2]=this.b,e}fromBufferAttribute(e,t){return this.r=e.getX(t),this.g=e.getY(t),this.b=e.getZ(t),this}toJSON(){return this.getHex()}*[Symbol.iterator](){yield this.r,yield this.g,yield this.b}},Ot=new Be;Be.NAMES=Cu;var df=0,Yt=class extends Tn{constructor(){super(),this.isMaterial=!0,Object.defineProperty(this,"id",{value:df++}),this.uuid=Sn(),this.name="",this.type="Material",this.blending=Di,this.side=En,this.vertexColors=!1,this.opacity=1,this.transparent=!1,this.alphaHash=!1,this.blendSrc=go,this.blendDst=_o,this.blendEquation=hi,this.blendSrcAlpha=null,this.blendDstAlpha=null,this.blendEquationAlpha=null,this.blendColor=new Be(0,0,0),this.blendAlpha=0,this.depthFunc=Ni,this.depthTest=!0,this.depthWrite=!0,this.stencilWriteMask=255,this.stencilFunc=bc,this.stencilRef=0,this.stencilFuncMask=255,this.stencilFail=Pi,this.stencilZFail=Pi,this.stencilZPass=Pi,this.stencilWrite=!1,this.clippingPlanes=null,this.clipIntersection=!1,this.clipShadows=!1,this.shadowSide=null,this.colorWrite=!0,this.precision=null,this.polygonOffset=!1,this.polygonOffsetFactor=0,this.polygonOffsetUnits=0,this.dithering=!1,this.alphaToCoverage=!1,this.premultipliedAlpha=!1,this.forceSinglePass=!1,this.allowOverride=!0,this.visible=!0,this.toneMapped=!0,this.userData={},this.version=0,this._alphaTest=0}get alphaTest(){return this._alphaTest}set alphaTest(e){this._alphaTest>0!=e>0&&this.version++,this._alphaTest=e}onBeforeRender(){}onBeforeCompile(){}customProgramCacheKey(){return this.onBeforeCompile.toString()}setValues(e){if(e!==void 0)for(let t in e){let n=e[t];if(n===void 0){console.warn(`THREE.Material: parameter '${t}' has value of undefined.`);continue}let i=this[t];if(i===void 0){console.warn(`THREE.Material: '${t}' is not a property of THREE.${this.type}.`);continue}i&&i.isColor?i.set(n):i&&i.isVector3&&n&&n.isVector3?i.copy(n):this[t]=n}}toJSON(e){let t=e===void 0||typeof e=="string";t&&(e={textures:{},images:{}});let n={metadata:{version:4.7,type:"Material",generator:"Material.toJSON"}};n.uuid=this.uuid,n.type=this.type,this.name!==""&&(n.name=this.name),this.color&&this.color.isColor&&(n.color=this.color.getHex()),this.roughness!==void 0&&(n.roughness=this.roughness),this.metalness!==void 0&&(n.metalness=this.metalness),this.sheen!==void 0&&(n.sheen=this.sheen),this.sheenColor&&this.sheenColor.isColor&&(n.sheenColor=this.sheenColor.getHex()),this.sheenRoughness!==void 0&&(n.sheenRoughness=this.sheenRoughness),this.emissive&&this.emissive.isColor&&(n.emissive=this.emissive.getHex()),this.emissiveIntensity!==void 0&&this.emissiveIntensity!==1&&(n.emissiveIntensity=this.emissiveIntensity),this.specular&&this.specular.isColor&&(n.specular=this.specular.getHex()),this.specularIntensity!==void 0&&(n.specularIntensity=this.specularIntensity),this.specularColor&&this.specularColor.isColor&&(n.specularColor=this.specularColor.getHex()),this.shininess!==void 0&&(n.shininess=this.shininess),this.clearcoat!==void 0&&(n.clearcoat=this.clearcoat),this.clearcoatRoughness!==void 0&&(n.clearcoatRoughness=this.clearcoatRoughness),this.clearcoatMap&&this.clearcoatMap.isTexture&&(n.clearcoatMap=this.clearcoatMap.toJSON(e).uuid),this.clearcoatRoughnessMap&&this.clearcoatRoughnessMap.isTexture&&(n.clearcoatRoughnessMap=this.clearcoatRoughnessMap.toJSON(e).uuid),this.clearcoatNormalMap&&this.clearcoatNormalMap.isTexture&&(n.clearcoatNormalMap=this.clearcoatNormalMap.toJSON(e).uuid,n.clearcoatNormalScale=this.clearcoatNormalScale.toArray()),this.sheenColorMap&&this.sheenColorMap.isTexture&&(n.sheenColorMap=this.sheenColorMap.toJSON(e).uuid),this.sheenRoughnessMap&&this.sheenRoughnessMap.isTexture&&(n.sheenRoughnessMap=this.sheenRoughnessMap.toJSON(e).uuid),this.dispersion!==void 0&&(n.dispersion=this.dispersion),this.iridescence!==void 0&&(n.iridescence=this.iridescence),this.iridescenceIOR!==void 0&&(n.iridescenceIOR=this.iridescenceIOR),this.iridescenceThicknessRange!==void 0&&(n.iridescenceThicknessRange=this.iridescenceThicknessRange),this.iridescenceMap&&this.iridescenceMap.isTexture&&(n.iridescenceMap=this.iridescenceMap.toJSON(e).uuid),this.iridescenceThicknessMap&&this.iridescenceThicknessMap.isTexture&&(n.iridescenceThicknessMap=this.iridescenceThicknessMap.toJSON(e).uuid),this.anisotropy!==void 0&&(n.anisotropy=this.anisotropy),this.anisotropyRotation!==void 0&&(n.anisotropyRotation=this.anisotropyRotation),this.anisotropyMap&&this.anisotropyMap.isTexture&&(n.anisotropyMap=this.anisotropyMap.toJSON(e).uuid),this.map&&this.map.isTexture&&(n.map=this.map.toJSON(e).uuid),this.matcap&&this.matcap.isTexture&&(n.matcap=this.matcap.toJSON(e).uuid),this.alphaMap&&this.alphaMap.isTexture&&(n.alphaMap=this.alphaMap.toJSON(e).uuid),this.lightMap&&this.lightMap.isTexture&&(n.lightMap=this.lightMap.toJSON(e).uuid,n.lightMapIntensity=this.lightMapIntensity),this.aoMap&&this.aoMap.isTexture&&(n.aoMap=this.aoMap.toJSON(e).uuid,n.aoMapIntensity=this.aoMapIntensity),this.bumpMap&&this.bumpMap.isTexture&&(n.bumpMap=this.bumpMap.toJSON(e).uuid,n.bumpScale=this.bumpScale),this.normalMap&&this.normalMap.isTexture&&(n.normalMap=this.normalMap.toJSON(e).uuid,n.normalMapType=this.normalMapType,n.normalScale=this.normalScale.toArray()),this.displacementMap&&this.displacementMap.isTexture&&(n.displacementMap=this.displacementMap.toJSON(e).uuid,n.displacementScale=this.displacementScale,n.displacementBias=this.displacementBias),this.roughnessMap&&this.roughnessMap.isTexture&&(n.roughnessMap=this.roughnessMap.toJSON(e).uuid),this.metalnessMap&&this.metalnessMap.isTexture&&(n.metalnessMap=this.metalnessMap.toJSON(e).uuid),this.emissiveMap&&this.emissiveMap.isTexture&&(n.emissiveMap=this.emissiveMap.toJSON(e).uuid),this.specularMap&&this.specularMap.isTexture&&(n.specularMap=this.specularMap.toJSON(e).uuid),this.specularIntensityMap&&this.specularIntensityMap.isTexture&&(n.specularIntensityMap=this.specularIntensityMap.toJSON(e).uuid),this.specularColorMap&&this.specularColorMap.isTexture&&(n.specularColorMap=this.specularColorMap.toJSON(e).uuid),this.envMap&&this.envMap.isTexture&&(n.envMap=this.envMap.toJSON(e).uuid,this.combine!==void 0&&(n.combine=this.combine)),this.envMapRotation!==void 0&&(n.envMapRotation=this.envMapRotation.toArray()),this.envMapIntensity!==void 0&&(n.envMapIntensity=this.envMapIntensity),this.reflectivity!==void 0&&(n.reflectivity=this.reflectivity),this.refractionRatio!==void 0&&(n.refractionRatio=this.refractionRatio),this.gradientMap&&this.gradientMap.isTexture&&(n.gradientMap=this.gradientMap.toJSON(e).uuid),this.transmission!==void 0&&(n.transmission=this.transmission),this.transmissionMap&&this.transmissionMap.isTexture&&(n.transmissionMap=this.transmissionMap.toJSON(e).uuid),this.thickness!==void 0&&(n.thickness=this.thickness),this.thicknessMap&&this.thicknessMap.isTexture&&(n.thicknessMap=this.thicknessMap.toJSON(e).uuid),this.attenuationDistance!==void 0&&this.attenuationDistance!==1/0&&(n.attenuationDistance=this.attenuationDistance),this.attenuationColor!==void 0&&(n.attenuationColor=this.attenuationColor.getHex()),this.size!==void 0&&(n.size=this.size),this.shadowSide!==null&&(n.shadowSide=this.shadowSide),this.sizeAttenuation!==void 0&&(n.sizeAttenuation=this.sizeAttenuation),this.blending!==Di&&(n.blending=this.blending),this.side!==En&&(n.side=this.side),this.vertexColors===!0&&(n.vertexColors=!0),this.opacity<1&&(n.opacity=this.opacity),this.transparent===!0&&(n.transparent=!0),this.blendSrc!==go&&(n.blendSrc=this.blendSrc),this.blendDst!==_o&&(n.blendDst=this.blendDst),this.blendEquation!==hi&&(n.blendEquation=this.blendEquation),this.blendSrcAlpha!==null&&(n.blendSrcAlpha=this.blendSrcAlpha),this.blendDstAlpha!==null&&(n.blendDstAlpha=this.blendDstAlpha),this.blendEquationAlpha!==null&&(n.blendEquationAlpha=this.blendEquationAlpha),this.blendColor&&this.blendColor.isColor&&(n.blendColor=this.blendColor.getHex()),this.blendAlpha!==0&&(n.blendAlpha=this.blendAlpha),this.depthFunc!==Ni&&(n.depthFunc=this.depthFunc),this.depthTest===!1&&(n.depthTest=this.depthTest),this.depthWrite===!1&&(n.depthWrite=this.depthWrite),this.colorWrite===!1&&(n.colorWrite=this.colorWrite),this.stencilWriteMask!==255&&(n.stencilWriteMask=this.stencilWriteMask),this.stencilFunc!==bc&&(n.stencilFunc=this.stencilFunc),this.stencilRef!==0&&(n.stencilRef=this.stencilRef),this.stencilFuncMask!==255&&(n.stencilFuncMask=this.stencilFuncMask),this.stencilFail!==Pi&&(n.stencilFail=this.stencilFail),this.stencilZFail!==Pi&&(n.stencilZFail=this.stencilZFail),this.stencilZPass!==Pi&&(n.stencilZPass=this.stencilZPass),this.stencilWrite===!0&&(n.stencilWrite=this.stencilWrite),this.rotation!==void 0&&this.rotation!==0&&(n.rotation=this.rotation),this.polygonOffset===!0&&(n.polygonOffset=!0),this.polygonOffsetFactor!==0&&(n.polygonOffsetFactor=this.polygonOffsetFactor),this.polygonOffsetUnits!==0&&(n.polygonOffsetUnits=this.polygonOffsetUnits),this.linewidth!==void 0&&this.linewidth!==1&&(n.linewidth=this.linewidth),this.dashSize!==void 0&&(n.dashSize=this.dashSize),this.gapSize!==void 0&&(n.gapSize=this.gapSize),this.scale!==void 0&&(n.scale=this.scale),this.dithering===!0&&(n.dithering=!0),this.alphaTest>0&&(n.alphaTest=this.alphaTest),this.alphaHash===!0&&(n.alphaHash=!0),this.alphaToCoverage===!0&&(n.alphaToCoverage=!0),this.premultipliedAlpha===!0&&(n.premultipliedAlpha=!0),this.forceSinglePass===!0&&(n.forceSinglePass=!0),this.wireframe===!0&&(n.wireframe=!0),this.wireframeLinewidth>1&&(n.wireframeLinewidth=this.wireframeLinewidth),this.wireframeLinecap!=="round"&&(n.wireframeLinecap=this.wireframeLinecap),this.wireframeLinejoin!=="round"&&(n.wireframeLinejoin=this.wireframeLinejoin),this.flatShading===!0&&(n.flatShading=!0),this.visible===!1&&(n.visible=!1),this.toneMapped===!1&&(n.toneMapped=!1),this.fog===!1&&(n.fog=!1),Object.keys(this.userData).length>0&&(n.userData=this.userData);function i(r){let o=[];for(let a in r){let c=r[a];delete c.metadata,o.push(c)}return o}if(t){let r=i(e.textures),o=i(e.images);r.length>0&&(n.textures=r),o.length>0&&(n.images=o)}return n}clone(){return new this.constructor().copy(this)}copy(e){this.name=e.name,this.blending=e.blending,this.side=e.side,this.vertexColors=e.vertexColors,this.opacity=e.opacity,this.transparent=e.transparent,this.blendSrc=e.blendSrc,this.blendDst=e.blendDst,this.blendEquation=e.blendEquation,this.blendSrcAlpha=e.blendSrcAlpha,this.blendDstAlpha=e.blendDstAlpha,this.blendEquationAlpha=e.blendEquationAlpha,this.blendColor.copy(e.blendColor),this.blendAlpha=e.blendAlpha,this.depthFunc=e.depthFunc,this.depthTest=e.depthTest,this.depthWrite=e.depthWrite,this.stencilWriteMask=e.stencilWriteMask,this.stencilFunc=e.stencilFunc,this.stencilRef=e.stencilRef,this.stencilFuncMask=e.stencilFuncMask,this.stencilFail=e.stencilFail,this.stencilZFail=e.stencilZFail,this.stencilZPass=e.stencilZPass,this.stencilWrite=e.stencilWrite;let t=e.clippingPlanes,n=null;if(t!==null){let i=t.length;n=new Array(i);for(let r=0;r!==i;++r)n[r]=t[r].clone()}return this.clippingPlanes=n,this.clipIntersection=e.clipIntersection,this.clipShadows=e.clipShadows,this.shadowSide=e.shadowSide,this.colorWrite=e.colorWrite,this.precision=e.precision,this.polygonOffset=e.polygonOffset,this.polygonOffsetFactor=e.polygonOffsetFactor,this.polygonOffsetUnits=e.polygonOffsetUnits,this.dithering=e.dithering,this.alphaTest=e.alphaTest,this.alphaHash=e.alphaHash,this.alphaToCoverage=e.alphaToCoverage,this.premultipliedAlpha=e.premultipliedAlpha,this.forceSinglePass=e.forceSinglePass,this.visible=e.visible,this.toneMapped=e.toneMapped,this.userData=JSON.parse(JSON.stringify(e.userData)),this}dispose(){this.dispatchEvent({type:"dispose"})}set needsUpdate(e){e===!0&&this.version++}},Ut=class extends Yt{constructor(e){super(),this.isMeshBasicMaterial=!0,this.type="MeshBasicMaterial",this.color=new Be(16777215),this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.specularMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new wn,this.combine=Lc,this.reflectivity=1,this.refractionRatio=.98,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.specularMap=e.specularMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.combine=e.combine,this.reflectivity=e.reflectivity,this.refractionRatio=e.refractionRatio,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.fog=e.fog,this}};var St=new I,$r=new Fe,uf=0,yt=class{constructor(e,t,n=!1){if(Array.isArray(e))throw new TypeError("THREE.BufferAttribute: array should be a Typed Array.");this.isBufferAttribute=!0,Object.defineProperty(this,"id",{value:uf++}),this.name="",this.array=e,this.itemSize=t,this.count=e!==void 0?e.length/t:0,this.normalized=n,this.usage=xo,this.updateRanges=[],this.gpuType=gn,this.version=0}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.name=e.name,this.array=new e.array.constructor(e.array),this.itemSize=e.itemSize,this.count=e.count,this.normalized=e.normalized,this.usage=e.usage,this.gpuType=e.gpuType,this}copyAt(e,t,n){e*=this.itemSize,n*=t.itemSize;for(let i=0,r=this.itemSize;i<r;i++)this.array[e+i]=t.array[n+i];return this}copyArray(e){return this.array.set(e),this}applyMatrix3(e){if(this.itemSize===2)for(let t=0,n=this.count;t<n;t++)$r.fromBufferAttribute(this,t),$r.applyMatrix3(e),this.setXY(t,$r.x,$r.y);else if(this.itemSize===3)for(let t=0,n=this.count;t<n;t++)St.fromBufferAttribute(this,t),St.applyMatrix3(e),this.setXYZ(t,St.x,St.y,St.z);return this}applyMatrix4(e){for(let t=0,n=this.count;t<n;t++)St.fromBufferAttribute(this,t),St.applyMatrix4(e),this.setXYZ(t,St.x,St.y,St.z);return this}applyNormalMatrix(e){for(let t=0,n=this.count;t<n;t++)St.fromBufferAttribute(this,t),St.applyNormalMatrix(e),this.setXYZ(t,St.x,St.y,St.z);return this}transformDirection(e){for(let t=0,n=this.count;t<n;t++)St.fromBufferAttribute(this,t),St.transformDirection(e),this.setXYZ(t,St.x,St.y,St.z);return this}set(e,t=0){return this.array.set(e,t),this}getComponent(e,t){let n=this.array[e*this.itemSize+t];return this.normalized&&(n=bn(n,this.array)),n}setComponent(e,t,n){return this.normalized&&(n=it(n,this.array)),this.array[e*this.itemSize+t]=n,this}getX(e){let t=this.array[e*this.itemSize];return this.normalized&&(t=bn(t,this.array)),t}setX(e,t){return this.normalized&&(t=it(t,this.array)),this.array[e*this.itemSize]=t,this}getY(e){let t=this.array[e*this.itemSize+1];return this.normalized&&(t=bn(t,this.array)),t}setY(e,t){return this.normalized&&(t=it(t,this.array)),this.array[e*this.itemSize+1]=t,this}getZ(e){let t=this.array[e*this.itemSize+2];return this.normalized&&(t=bn(t,this.array)),t}setZ(e,t){return this.normalized&&(t=it(t,this.array)),this.array[e*this.itemSize+2]=t,this}getW(e){let t=this.array[e*this.itemSize+3];return this.normalized&&(t=bn(t,this.array)),t}setW(e,t){return this.normalized&&(t=it(t,this.array)),this.array[e*this.itemSize+3]=t,this}setXY(e,t,n){return e*=this.itemSize,this.normalized&&(t=it(t,this.array),n=it(n,this.array)),this.array[e+0]=t,this.array[e+1]=n,this}setXYZ(e,t,n,i){return e*=this.itemSize,this.normalized&&(t=it(t,this.array),n=it(n,this.array),i=it(i,this.array)),this.array[e+0]=t,this.array[e+1]=n,this.array[e+2]=i,this}setXYZW(e,t,n,i,r){return e*=this.itemSize,this.normalized&&(t=it(t,this.array),n=it(n,this.array),i=it(i,this.array),r=it(r,this.array)),this.array[e+0]=t,this.array[e+1]=n,this.array[e+2]=i,this.array[e+3]=r,this}onUpload(e){return this.onUploadCallback=e,this}clone(){return new this.constructor(this.array,this.itemSize).copy(this)}toJSON(){let e={itemSize:this.itemSize,type:this.array.constructor.name,array:Array.from(this.array),normalized:this.normalized};return this.name!==""&&(e.name=this.name),this.usage!==xo&&(e.usage=this.usage),e}};var Bi=class extends yt{constructor(e,t,n){super(new Uint16Array(e),t,n)}};var lr=class extends yt{constructor(e,t,n){super(new Uint32Array(e),t,n)}};var Pt=class extends yt{constructor(e,t,n){super(new Float32Array(e),t,n)}},hf=0,un=new Ve,uc=new mt,fs=new I,rn=new Nt,Js=new Nt,Ct=new I,Gt=class s extends Tn{constructor(){super(),this.isBufferGeometry=!0,Object.defineProperty(this,"id",{value:hf++}),this.uuid=Sn(),this.name="",this.type="BufferGeometry",this.index=null,this.indirect=null,this.attributes={},this.morphAttributes={},this.morphTargetsRelative=!1,this.groups=[],this.boundingBox=null,this.boundingSphere=null,this.drawRange={start:0,count:1/0},this.userData={}}getIndex(){return this.index}setIndex(e){return Array.isArray(e)?this.index=new(Xc(e)?lr:Bi)(e,1):this.index=e,this}setIndirect(e){return this.indirect=e,this}getIndirect(){return this.indirect}getAttribute(e){return this.attributes[e]}setAttribute(e,t){return this.attributes[e]=t,this}deleteAttribute(e){return delete this.attributes[e],this}hasAttribute(e){return this.attributes[e]!==void 0}addGroup(e,t,n=0){this.groups.push({start:e,count:t,materialIndex:n})}clearGroups(){this.groups=[]}setDrawRange(e,t){this.drawRange.start=e,this.drawRange.count=t}applyMatrix4(e){let t=this.attributes.position;t!==void 0&&(t.applyMatrix4(e),t.needsUpdate=!0);let n=this.attributes.normal;if(n!==void 0){let r=new je().getNormalMatrix(e);n.applyNormalMatrix(r),n.needsUpdate=!0}let i=this.attributes.tangent;return i!==void 0&&(i.transformDirection(e),i.needsUpdate=!0),this.boundingBox!==null&&this.computeBoundingBox(),this.boundingSphere!==null&&this.computeBoundingSphere(),this}applyQuaternion(e){return un.makeRotationFromQuaternion(e),this.applyMatrix4(un),this}rotateX(e){return un.makeRotationX(e),this.applyMatrix4(un),this}rotateY(e){return un.makeRotationY(e),this.applyMatrix4(un),this}rotateZ(e){return un.makeRotationZ(e),this.applyMatrix4(un),this}translate(e,t,n){return un.makeTranslation(e,t,n),this.applyMatrix4(un),this}scale(e,t,n){return un.makeScale(e,t,n),this.applyMatrix4(un),this}lookAt(e){return uc.lookAt(e),uc.updateMatrix(),this.applyMatrix4(uc.matrix),this}center(){return this.computeBoundingBox(),this.boundingBox.getCenter(fs).negate(),this.translate(fs.x,fs.y,fs.z),this}setFromPoints(e){let t=this.getAttribute("position");if(t===void 0){let n=[];for(let i=0,r=e.length;i<r;i++){let o=e[i];n.push(o.x,o.y,o.z||0)}this.setAttribute("position",new Pt(n,3))}else{let n=Math.min(e.length,t.count);for(let i=0;i<n;i++){let r=e[i];t.setXYZ(i,r.x,r.y,r.z||0)}e.length>t.count&&console.warn("THREE.BufferGeometry: Buffer size too small for points data. Use .dispose() and create a new geometry."),t.needsUpdate=!0}return this}computeBoundingBox(){this.boundingBox===null&&(this.boundingBox=new Nt);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute){console.error("THREE.BufferGeometry.computeBoundingBox(): GLBufferAttribute requires a manual bounding box.",this),this.boundingBox.set(new I(-1/0,-1/0,-1/0),new I(1/0,1/0,1/0));return}if(e!==void 0){if(this.boundingBox.setFromBufferAttribute(e),t)for(let n=0,i=t.length;n<i;n++){let r=t[n];rn.setFromBufferAttribute(r),this.morphTargetsRelative?(Ct.addVectors(this.boundingBox.min,rn.min),this.boundingBox.expandByPoint(Ct),Ct.addVectors(this.boundingBox.max,rn.max),this.boundingBox.expandByPoint(Ct)):(this.boundingBox.expandByPoint(rn.min),this.boundingBox.expandByPoint(rn.max))}}else this.boundingBox.makeEmpty();(isNaN(this.boundingBox.min.x)||isNaN(this.boundingBox.min.y)||isNaN(this.boundingBox.min.z))&&console.error('THREE.BufferGeometry.computeBoundingBox(): Computed min/max have NaN values. The "position" attribute is likely to have NaN values.',this)}computeBoundingSphere(){this.boundingSphere===null&&(this.boundingSphere=new qt);let e=this.attributes.position,t=this.morphAttributes.position;if(e&&e.isGLBufferAttribute){console.error("THREE.BufferGeometry.computeBoundingSphere(): GLBufferAttribute requires a manual bounding sphere.",this),this.boundingSphere.set(new I,1/0);return}if(e){let n=this.boundingSphere.center;if(rn.setFromBufferAttribute(e),t)for(let r=0,o=t.length;r<o;r++){let a=t[r];Js.setFromBufferAttribute(a),this.morphTargetsRelative?(Ct.addVectors(rn.min,Js.min),rn.expandByPoint(Ct),Ct.addVectors(rn.max,Js.max),rn.expandByPoint(Ct)):(rn.expandByPoint(Js.min),rn.expandByPoint(Js.max))}rn.getCenter(n);let i=0;for(let r=0,o=e.count;r<o;r++)Ct.fromBufferAttribute(e,r),i=Math.max(i,n.distanceToSquared(Ct));if(t)for(let r=0,o=t.length;r<o;r++){let a=t[r],c=this.morphTargetsRelative;for(let l=0,d=a.count;l<d;l++)Ct.fromBufferAttribute(a,l),c&&(fs.fromBufferAttribute(e,l),Ct.add(fs)),i=Math.max(i,n.distanceToSquared(Ct))}this.boundingSphere.radius=Math.sqrt(i),isNaN(this.boundingSphere.radius)&&console.error('THREE.BufferGeometry.computeBoundingSphere(): Computed radius is NaN. The "position" attribute is likely to have NaN values.',this)}}computeTangents(){let e=this.index,t=this.attributes;if(e===null||t.position===void 0||t.normal===void 0||t.uv===void 0){console.error("THREE.BufferGeometry: .computeTangents() failed. Missing required attributes (index, position, normal or uv)");return}let n=t.position,i=t.normal,r=t.uv;this.hasAttribute("tangent")===!1&&this.setAttribute("tangent",new yt(new Float32Array(4*n.count),4));let o=this.getAttribute("tangent"),a=[],c=[];for(let D=0;D<n.count;D++)a[D]=new I,c[D]=new I;let l=new I,d=new I,u=new I,h=new Fe,p=new Fe,g=new Fe,_=new I,m=new I;function f(D,y,b){l.fromBufferAttribute(n,D),d.fromBufferAttribute(n,y),u.fromBufferAttribute(n,b),h.fromBufferAttribute(r,D),p.fromBufferAttribute(r,y),g.fromBufferAttribute(r,b),d.sub(l),u.sub(l),p.sub(h),g.sub(h);let C=1/(p.x*g.y-g.x*p.y);isFinite(C)&&(_.copy(d).multiplyScalar(g.y).addScaledVector(u,-p.y).multiplyScalar(C),m.copy(u).multiplyScalar(p.x).addScaledVector(d,-g.x).multiplyScalar(C),a[D].add(_),a[y].add(_),a[b].add(_),c[D].add(m),c[y].add(m),c[b].add(m))}let T=this.groups;T.length===0&&(T=[{start:0,count:e.count}]);for(let D=0,y=T.length;D<y;++D){let b=T[D],C=b.start,F=b.count;for(let H=C,V=C+F;H<V;H+=3)f(e.getX(H+0),e.getX(H+1),e.getX(H+2))}let S=new I,v=new I,w=new I,A=new I;function L(D){w.fromBufferAttribute(i,D),A.copy(w);let y=a[D];S.copy(y),S.sub(w.multiplyScalar(w.dot(y))).normalize(),v.crossVectors(A,y);let C=v.dot(c[D])<0?-1:1;o.setXYZW(D,S.x,S.y,S.z,C)}for(let D=0,y=T.length;D<y;++D){let b=T[D],C=b.start,F=b.count;for(let H=C,V=C+F;H<V;H+=3)L(e.getX(H+0)),L(e.getX(H+1)),L(e.getX(H+2))}}computeVertexNormals(){let e=this.index,t=this.getAttribute("position");if(t!==void 0){let n=this.getAttribute("normal");if(n===void 0)n=new yt(new Float32Array(t.count*3),3),this.setAttribute("normal",n);else for(let h=0,p=n.count;h<p;h++)n.setXYZ(h,0,0,0);let i=new I,r=new I,o=new I,a=new I,c=new I,l=new I,d=new I,u=new I;if(e)for(let h=0,p=e.count;h<p;h+=3){let g=e.getX(h+0),_=e.getX(h+1),m=e.getX(h+2);i.fromBufferAttribute(t,g),r.fromBufferAttribute(t,_),o.fromBufferAttribute(t,m),d.subVectors(o,r),u.subVectors(i,r),d.cross(u),a.fromBufferAttribute(n,g),c.fromBufferAttribute(n,_),l.fromBufferAttribute(n,m),a.add(d),c.add(d),l.add(d),n.setXYZ(g,a.x,a.y,a.z),n.setXYZ(_,c.x,c.y,c.z),n.setXYZ(m,l.x,l.y,l.z)}else for(let h=0,p=t.count;h<p;h+=3)i.fromBufferAttribute(t,h+0),r.fromBufferAttribute(t,h+1),o.fromBufferAttribute(t,h+2),d.subVectors(o,r),u.subVectors(i,r),d.cross(u),n.setXYZ(h+0,d.x,d.y,d.z),n.setXYZ(h+1,d.x,d.y,d.z),n.setXYZ(h+2,d.x,d.y,d.z);this.normalizeNormals(),n.needsUpdate=!0}}normalizeNormals(){let e=this.attributes.normal;for(let t=0,n=e.count;t<n;t++)Ct.fromBufferAttribute(e,t),Ct.normalize(),e.setXYZ(t,Ct.x,Ct.y,Ct.z)}toNonIndexed(){function e(a,c){let l=a.array,d=a.itemSize,u=a.normalized,h=new l.constructor(c.length*d),p=0,g=0;for(let _=0,m=c.length;_<m;_++){a.isInterleavedBufferAttribute?p=c[_]*a.data.stride+a.offset:p=c[_]*d;for(let f=0;f<d;f++)h[g++]=l[p++]}return new yt(h,d,u)}if(this.index===null)return console.warn("THREE.BufferGeometry.toNonIndexed(): BufferGeometry is already non-indexed."),this;let t=new s,n=this.index.array,i=this.attributes;for(let a in i){let c=i[a],l=e(c,n);t.setAttribute(a,l)}let r=this.morphAttributes;for(let a in r){let c=[],l=r[a];for(let d=0,u=l.length;d<u;d++){let h=l[d],p=e(h,n);c.push(p)}t.morphAttributes[a]=c}t.morphTargetsRelative=this.morphTargetsRelative;let o=this.groups;for(let a=0,c=o.length;a<c;a++){let l=o[a];t.addGroup(l.start,l.count,l.materialIndex)}return t}toJSON(){let e={metadata:{version:4.7,type:"BufferGeometry",generator:"BufferGeometry.toJSON"}};if(e.uuid=this.uuid,e.type=this.type,this.name!==""&&(e.name=this.name),Object.keys(this.userData).length>0&&(e.userData=this.userData),this.parameters!==void 0){let c=this.parameters;for(let l in c)c[l]!==void 0&&(e[l]=c[l]);return e}e.data={attributes:{}};let t=this.index;t!==null&&(e.data.index={type:t.array.constructor.name,array:Array.prototype.slice.call(t.array)});let n=this.attributes;for(let c in n){let l=n[c];e.data.attributes[c]=l.toJSON(e.data)}let i={},r=!1;for(let c in this.morphAttributes){let l=this.morphAttributes[c],d=[];for(let u=0,h=l.length;u<h;u++){let p=l[u];d.push(p.toJSON(e.data))}d.length>0&&(i[c]=d,r=!0)}r&&(e.data.morphAttributes=i,e.data.morphTargetsRelative=this.morphTargetsRelative);let o=this.groups;o.length>0&&(e.data.groups=JSON.parse(JSON.stringify(o)));let a=this.boundingSphere;return a!==null&&(e.data.boundingSphere=a.toJSON()),e}clone(){return new this.constructor().copy(this)}copy(e){this.index=null,this.attributes={},this.morphAttributes={},this.groups=[],this.boundingBox=null,this.boundingSphere=null;let t={};this.name=e.name;let n=e.index;n!==null&&this.setIndex(n.clone());let i=e.attributes;for(let l in i){let d=i[l];this.setAttribute(l,d.clone(t))}let r=e.morphAttributes;for(let l in r){let d=[],u=r[l];for(let h=0,p=u.length;h<p;h++)d.push(u[h].clone(t));this.morphAttributes[l]=d}this.morphTargetsRelative=e.morphTargetsRelative;let o=e.groups;for(let l=0,d=o.length;l<d;l++){let u=o[l];this.addGroup(u.start,u.count,u.materialIndex)}let a=e.boundingBox;a!==null&&(this.boundingBox=a.clone());let c=e.boundingSphere;return c!==null&&(this.boundingSphere=c.clone()),this.drawRange.start=e.drawRange.start,this.drawRange.count=e.drawRange.count,this.userData=e.userData,this}dispose(){this.dispatchEvent({type:"dispose"})}},gd=new Ve,Ri=new Kn,Qr=new qt,_d=new I,eo=new I,to=new I,no=new I,hc=new I,io=new I,xd=new I,so=new I,gt=class extends mt{constructor(e=new Gt,t=new Ut){super(),this.isMesh=!0,this.type="Mesh",this.geometry=e,this.material=t,this.morphTargetDictionary=void 0,this.morphTargetInfluences=void 0,this.count=1,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),e.morphTargetInfluences!==void 0&&(this.morphTargetInfluences=e.morphTargetInfluences.slice()),e.morphTargetDictionary!==void 0&&(this.morphTargetDictionary=Object.assign({},e.morphTargetDictionary)),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}updateMorphTargets(){let t=this.geometry.morphAttributes,n=Object.keys(t);if(n.length>0){let i=t[n[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let r=0,o=i.length;r<o;r++){let a=i[r].name||String(r);this.morphTargetInfluences.push(0),this.morphTargetDictionary[a]=r}}}}getVertexPosition(e,t){let n=this.geometry,i=n.attributes.position,r=n.morphAttributes.position,o=n.morphTargetsRelative;t.fromBufferAttribute(i,e);let a=this.morphTargetInfluences;if(r&&a){io.set(0,0,0);for(let c=0,l=r.length;c<l;c++){let d=a[c],u=r[c];d!==0&&(hc.fromBufferAttribute(u,e),o?io.addScaledVector(hc,d):io.addScaledVector(hc.sub(t),d))}t.add(io)}return t}raycast(e,t){let n=this.geometry,i=this.material,r=this.matrixWorld;i!==void 0&&(n.boundingSphere===null&&n.computeBoundingSphere(),Qr.copy(n.boundingSphere),Qr.applyMatrix4(r),Ri.copy(e.ray).recast(e.near),!(Qr.containsPoint(Ri.origin)===!1&&(Ri.intersectSphere(Qr,_d)===null||Ri.origin.distanceToSquared(_d)>(e.far-e.near)**2))&&(gd.copy(r).invert(),Ri.copy(e.ray).applyMatrix4(gd),!(n.boundingBox!==null&&Ri.intersectsBox(n.boundingBox)===!1)&&this._computeIntersections(e,t,Ri)))}_computeIntersections(e,t,n){let i,r=this.geometry,o=this.material,a=r.index,c=r.attributes.position,l=r.attributes.uv,d=r.attributes.uv1,u=r.attributes.normal,h=r.groups,p=r.drawRange;if(a!==null)if(Array.isArray(o))for(let g=0,_=h.length;g<_;g++){let m=h[g],f=o[m.materialIndex],T=Math.max(m.start,p.start),S=Math.min(a.count,Math.min(m.start+m.count,p.start+p.count));for(let v=T,w=S;v<w;v+=3){let A=a.getX(v),L=a.getX(v+1),D=a.getX(v+2);i=ro(this,f,e,n,l,d,u,A,L,D),i&&(i.faceIndex=Math.floor(v/3),i.face.materialIndex=m.materialIndex,t.push(i))}}else{let g=Math.max(0,p.start),_=Math.min(a.count,p.start+p.count);for(let m=g,f=_;m<f;m+=3){let T=a.getX(m),S=a.getX(m+1),v=a.getX(m+2);i=ro(this,o,e,n,l,d,u,T,S,v),i&&(i.faceIndex=Math.floor(m/3),t.push(i))}}else if(c!==void 0)if(Array.isArray(o))for(let g=0,_=h.length;g<_;g++){let m=h[g],f=o[m.materialIndex],T=Math.max(m.start,p.start),S=Math.min(c.count,Math.min(m.start+m.count,p.start+p.count));for(let v=T,w=S;v<w;v+=3){let A=v,L=v+1,D=v+2;i=ro(this,f,e,n,l,d,u,A,L,D),i&&(i.faceIndex=Math.floor(v/3),i.face.materialIndex=m.materialIndex,t.push(i))}}else{let g=Math.max(0,p.start),_=Math.min(c.count,p.start+p.count);for(let m=g,f=_;m<f;m+=3){let T=m,S=m+1,v=m+2;i=ro(this,o,e,n,l,d,u,T,S,v),i&&(i.faceIndex=Math.floor(m/3),t.push(i))}}}};function ff(s,e,t,n,i,r,o,a){let c;if(e.side===Wt?c=n.intersectTriangle(o,r,i,!0,a):c=n.intersectTriangle(i,r,o,e.side===En,a),c===null)return null;so.copy(a),so.applyMatrix4(s.matrixWorld);let l=t.ray.origin.distanceTo(so);return l<t.near||l>t.far?null:{distance:l,point:so.clone(),object:s}}function ro(s,e,t,n,i,r,o,a,c,l){s.getVertexPosition(a,eo),s.getVertexPosition(c,to),s.getVertexPosition(l,no);let d=ff(s,e,t,n,eo,to,no,xd);if(d){let u=new I;ui.getBarycoord(xd,eo,to,no,u),i&&(d.uv=ui.getInterpolatedAttribute(i,a,c,l,u,new Fe)),r&&(d.uv1=ui.getInterpolatedAttribute(r,a,c,l,u,new Fe)),o&&(d.normal=ui.getInterpolatedAttribute(o,a,c,l,u,new I),d.normal.dot(n.direction)>0&&d.normal.multiplyScalar(-1));let h={a,b:c,c:l,normal:new I,materialIndex:0};ui.getNormal(eo,to,no,h.normal),d.face=h,d.barycoord=u}return d}var Jn=class s extends Gt{constructor(e=1,t=1,n=1,i=1,r=1,o=1){super(),this.type="BoxGeometry",this.parameters={width:e,height:t,depth:n,widthSegments:i,heightSegments:r,depthSegments:o};let a=this;i=Math.floor(i),r=Math.floor(r),o=Math.floor(o);let c=[],l=[],d=[],u=[],h=0,p=0;g("z","y","x",-1,-1,n,t,e,o,r,0),g("z","y","x",1,-1,n,t,-e,o,r,1),g("x","z","y",1,1,e,n,t,i,o,2),g("x","z","y",1,-1,e,n,-t,i,o,3),g("x","y","z",1,-1,e,t,n,i,r,4),g("x","y","z",-1,-1,e,t,-n,i,r,5),this.setIndex(c),this.setAttribute("position",new Pt(l,3)),this.setAttribute("normal",new Pt(d,3)),this.setAttribute("uv",new Pt(u,2));function g(_,m,f,T,S,v,w,A,L,D,y){let b=v/L,C=w/D,F=v/2,H=w/2,V=A/2,P=L+1,N=D+1,G=0,z=0,K=new I;for(let te=0;te<N;te++){let ue=te*C-H;for(let ve=0;ve<P;ve++){let Ee=ve*b-F;K[_]=Ee*T,K[m]=ue*S,K[f]=V,l.push(K.x,K.y,K.z),K[_]=0,K[m]=0,K[f]=A>0?1:-1,d.push(K.x,K.y,K.z),u.push(ve/L),u.push(1-te/D),G+=1}}for(let te=0;te<D;te++)for(let ue=0;ue<L;ue++){let ve=h+ue+P*te,Ee=h+ue+P*(te+1),Le=h+(ue+1)+P*(te+1),Ie=h+(ue+1)+P*te;c.push(ve,Ee,Ie),c.push(Ee,Le,Ie),z+=6}a.addGroup(p,z,y),p+=z,h+=G}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new s(e.width,e.height,e.depth,e.widthSegments,e.heightSegments,e.depthSegments)}};function Yi(s){let e={};for(let t in s){e[t]={};for(let n in s[t]){let i=s[t][n];i&&(i.isColor||i.isMatrix3||i.isMatrix4||i.isVector2||i.isVector3||i.isVector4||i.isTexture||i.isQuaternion)?i.isRenderTargetTexture?(console.warn("UniformsUtils: Textures of render targets cannot be cloned via cloneUniforms() or mergeUniforms()."),e[t][n]=null):e[t][n]=i.clone():Array.isArray(i)?e[t][n]=i.slice():e[t][n]=i}}return e}function zt(s){let e={};for(let t=0;t<s.length;t++){let n=Yi(s[t]);for(let i in n)e[i]=n[i]}return e}function pf(s){let e=[];for(let t=0;t<s.length;t++)e.push(s[t].clone());return e}function qc(s){let e=s.getRenderTarget();return e===null?s.outputColorSpace:e.isXRRenderTarget===!0?e.texture.colorSpace:$e.workingColorSpace}var Pu={clone:Yi,merge:zt},mf=`void main() {
	gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`,gf=`void main() {
	gl_FragColor = vec4( 1.0, 0.0, 0.0, 1.0 );
}`,An=class extends Yt{constructor(e){super(),this.isShaderMaterial=!0,this.type="ShaderMaterial",this.defines={},this.uniforms={},this.uniformsGroups=[],this.vertexShader=mf,this.fragmentShader=gf,this.linewidth=1,this.wireframe=!1,this.wireframeLinewidth=1,this.fog=!1,this.lights=!1,this.clipping=!1,this.forceSinglePass=!0,this.extensions={clipCullDistance:!1,multiDraw:!1},this.defaultAttributeValues={color:[1,1,1],uv:[0,0],uv1:[0,0]},this.index0AttributeName=void 0,this.uniformsNeedUpdate=!1,this.glslVersion=null,e!==void 0&&this.setValues(e)}copy(e){return super.copy(e),this.fragmentShader=e.fragmentShader,this.vertexShader=e.vertexShader,this.uniforms=Yi(e.uniforms),this.uniformsGroups=pf(e.uniformsGroups),this.defines=Object.assign({},e.defines),this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.fog=e.fog,this.lights=e.lights,this.clipping=e.clipping,this.extensions=Object.assign({},e.extensions),this.glslVersion=e.glslVersion,this}toJSON(e){let t=super.toJSON(e);t.glslVersion=this.glslVersion,t.uniforms={};for(let i in this.uniforms){let o=this.uniforms[i].value;o&&o.isTexture?t.uniforms[i]={type:"t",value:o.toJSON(e).uuid}:o&&o.isColor?t.uniforms[i]={type:"c",value:o.getHex()}:o&&o.isVector2?t.uniforms[i]={type:"v2",value:o.toArray()}:o&&o.isVector3?t.uniforms[i]={type:"v3",value:o.toArray()}:o&&o.isVector4?t.uniforms[i]={type:"v4",value:o.toArray()}:o&&o.isMatrix3?t.uniforms[i]={type:"m3",value:o.toArray()}:o&&o.isMatrix4?t.uniforms[i]={type:"m4",value:o.toArray()}:t.uniforms[i]={value:o}}Object.keys(this.defines).length>0&&(t.defines=this.defines),t.vertexShader=this.vertexShader,t.fragmentShader=this.fragmentShader,t.lights=this.lights,t.clipping=this.clipping;let n={};for(let i in this.extensions)this.extensions[i]===!0&&(n[i]=!0);return Object.keys(n).length>0&&(t.extensions=n),t}},dr=class extends mt{constructor(){super(),this.isCamera=!0,this.type="Camera",this.matrixWorldInverse=new Ve,this.projectionMatrix=new Ve,this.projectionMatrixInverse=new Ve,this.coordinateSystem=Mn,this._reversedDepth=!1}get reversedDepth(){return this._reversedDepth}copy(e,t){return super.copy(e,t),this.matrixWorldInverse.copy(e.matrixWorldInverse),this.projectionMatrix.copy(e.projectionMatrix),this.projectionMatrixInverse.copy(e.projectionMatrixInverse),this.coordinateSystem=e.coordinateSystem,this}getWorldDirection(e){return super.getWorldDirection(e).negate()}updateMatrixWorld(e){super.updateMatrixWorld(e),this.matrixWorldInverse.copy(this.matrixWorld).invert()}updateWorldMatrix(e,t){super.updateWorldMatrix(e,t),this.matrixWorldInverse.copy(this.matrixWorld).invert()}clone(){return new this.constructor().copy(this)}},di=new I,yd=new Fe,vd=new Fe,Et=class extends dr{constructor(e=50,t=1,n=.1,i=2e3){super(),this.isPerspectiveCamera=!0,this.type="PerspectiveCamera",this.fov=e,this.zoom=1,this.near=n,this.far=i,this.focus=10,this.aspect=t,this.view=null,this.filmGauge=35,this.filmOffset=0,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.fov=e.fov,this.zoom=e.zoom,this.near=e.near,this.far=e.far,this.focus=e.focus,this.aspect=e.aspect,this.view=e.view===null?null:Object.assign({},e.view),this.filmGauge=e.filmGauge,this.filmOffset=e.filmOffset,this}setFocalLength(e){let t=.5*this.getFilmHeight()/e;this.fov=Oi*2*Math.atan(t),this.updateProjectionMatrix()}getFocalLength(){let e=Math.tan(nr*.5*this.fov);return .5*this.getFilmHeight()/e}getEffectiveFOV(){return Oi*2*Math.atan(Math.tan(nr*.5*this.fov)/this.zoom)}getFilmWidth(){return this.filmGauge*Math.min(this.aspect,1)}getFilmHeight(){return this.filmGauge/Math.max(this.aspect,1)}getViewBounds(e,t,n){di.set(-1,-1,.5).applyMatrix4(this.projectionMatrixInverse),t.set(di.x,di.y).multiplyScalar(-e/di.z),di.set(1,1,.5).applyMatrix4(this.projectionMatrixInverse),n.set(di.x,di.y).multiplyScalar(-e/di.z)}getViewSize(e,t){return this.getViewBounds(e,yd,vd),t.subVectors(vd,yd)}setViewOffset(e,t,n,i,r,o){this.aspect=e/t,this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=n,this.view.offsetY=i,this.view.width=r,this.view.height=o,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=this.near,t=e*Math.tan(nr*.5*this.fov)/this.zoom,n=2*t,i=this.aspect*n,r=-.5*i,o=this.view;if(this.view!==null&&this.view.enabled){let c=o.fullWidth,l=o.fullHeight;r+=o.offsetX*i/c,t-=o.offsetY*n/l,i*=o.width/c,n*=o.height/l}let a=this.filmOffset;a!==0&&(r+=e*a/this.getFilmWidth()),this.projectionMatrix.makePerspective(r,r+i,t,t-n,e,this.far,this.coordinateSystem,this.reversedDepth),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.fov=this.fov,t.object.zoom=this.zoom,t.object.near=this.near,t.object.far=this.far,t.object.focus=this.focus,t.object.aspect=this.aspect,this.view!==null&&(t.object.view=Object.assign({},this.view)),t.object.filmGauge=this.filmGauge,t.object.filmOffset=this.filmOffset,t}},ps=-90,ms=1,Mo=class extends mt{constructor(e,t,n){super(),this.type="CubeCamera",this.renderTarget=n,this.coordinateSystem=null,this.activeMipmapLevel=0;let i=new Et(ps,ms,e,t);i.layers=this.layers,this.add(i);let r=new Et(ps,ms,e,t);r.layers=this.layers,this.add(r);let o=new Et(ps,ms,e,t);o.layers=this.layers,this.add(o);let a=new Et(ps,ms,e,t);a.layers=this.layers,this.add(a);let c=new Et(ps,ms,e,t);c.layers=this.layers,this.add(c);let l=new Et(ps,ms,e,t);l.layers=this.layers,this.add(l)}updateCoordinateSystem(){let e=this.coordinateSystem,t=this.children.concat(),[n,i,r,o,a,c]=t;for(let l of t)this.remove(l);if(e===Mn)n.up.set(0,1,0),n.lookAt(1,0,0),i.up.set(0,1,0),i.lookAt(-1,0,0),r.up.set(0,0,-1),r.lookAt(0,1,0),o.up.set(0,0,1),o.lookAt(0,-1,0),a.up.set(0,1,0),a.lookAt(0,0,1),c.up.set(0,1,0),c.lookAt(0,0,-1);else if(e===or)n.up.set(0,-1,0),n.lookAt(-1,0,0),i.up.set(0,-1,0),i.lookAt(1,0,0),r.up.set(0,0,1),r.lookAt(0,1,0),o.up.set(0,0,-1),o.lookAt(0,-1,0),a.up.set(0,-1,0),a.lookAt(0,0,1),c.up.set(0,-1,0),c.lookAt(0,0,-1);else throw new Error("THREE.CubeCamera.updateCoordinateSystem(): Invalid coordinate system: "+e);for(let l of t)this.add(l),l.updateMatrixWorld()}update(e,t){this.parent===null&&this.updateMatrixWorld();let{renderTarget:n,activeMipmapLevel:i}=this;this.coordinateSystem!==e.coordinateSystem&&(this.coordinateSystem=e.coordinateSystem,this.updateCoordinateSystem());let[r,o,a,c,l,d]=this.children,u=e.getRenderTarget(),h=e.getActiveCubeFace(),p=e.getActiveMipmapLevel(),g=e.xr.enabled;e.xr.enabled=!1;let _=n.texture.generateMipmaps;n.texture.generateMipmaps=!1,e.setRenderTarget(n,0,i),e.render(t,r),e.setRenderTarget(n,1,i),e.render(t,o),e.setRenderTarget(n,2,i),e.render(t,a),e.setRenderTarget(n,3,i),e.render(t,c),e.setRenderTarget(n,4,i),e.render(t,l),n.texture.generateMipmaps=_,e.setRenderTarget(n,5,i),e.render(t,d),e.setRenderTarget(u,h,p),e.xr.enabled=g,n.texture.needsPMREMUpdate=!0}},ur=class extends Tt{constructor(e=[],t=ji,n,i,r,o,a,c,l,d){super(e,t,n,i,r,o,a,c,l,d),this.isCubeTexture=!0,this.flipY=!1}get images(){return this.image}set images(e){this.image=e}},So=class extends Un{constructor(e=1,t={}){super(e,e,t),this.isWebGLCubeRenderTarget=!0;let n={width:e,height:e,depth:1},i=[n,n,n,n,n,n];this.texture=new ur(i),this._setTextureOptions(t),this.texture.isRenderTargetTexture=!0}fromEquirectangularTexture(e,t){this.texture.type=t.type,this.texture.colorSpace=t.colorSpace,this.texture.generateMipmaps=t.generateMipmaps,this.texture.minFilter=t.minFilter,this.texture.magFilter=t.magFilter;let n={uniforms:{tEquirect:{value:null}},vertexShader:`

				varying vec3 vWorldDirection;

				vec3 transformDirection( in vec3 dir, in mat4 matrix ) {

					return normalize( ( matrix * vec4( dir, 0.0 ) ).xyz );

				}

				void main() {

					vWorldDirection = transformDirection( position, modelMatrix );

					#include <begin_vertex>
					#include <project_vertex>

				}
			`,fragmentShader:`

				uniform sampler2D tEquirect;

				varying vec3 vWorldDirection;

				#include <common>

				void main() {

					vec3 direction = normalize( vWorldDirection );

					vec2 sampleUV = equirectUv( direction );

					gl_FragColor = texture2D( tEquirect, sampleUV );

				}
			`},i=new Jn(5,5,5),r=new An({name:"CubemapFromEquirect",uniforms:Yi(n.uniforms),vertexShader:n.vertexShader,fragmentShader:n.fragmentShader,side:Wt,blending:ni});r.uniforms.tEquirect.value=t;let o=new gt(i,r),a=t.minFilter;return t.minFilter===Rn&&(t.minFilter=Vt),new Mo(1,10,this).update(e,o),t.minFilter=a,o.geometry.dispose(),o.material.dispose(),this}clear(e,t=!0,n=!0,i=!0){let r=e.getRenderTarget();for(let o=0;o<6;o++)e.setRenderTarget(this,o),e.clear(t,n,i);e.setRenderTarget(r)}},Bt=class extends mt{constructor(){super(),this.isGroup=!0,this.type="Group"}},_f={type:"move"},Es=class{constructor(){this._targetRay=null,this._grip=null,this._hand=null}getHandSpace(){return this._hand===null&&(this._hand=new Bt,this._hand.matrixAutoUpdate=!1,this._hand.visible=!1,this._hand.joints={},this._hand.inputState={pinching:!1}),this._hand}getTargetRaySpace(){return this._targetRay===null&&(this._targetRay=new Bt,this._targetRay.matrixAutoUpdate=!1,this._targetRay.visible=!1,this._targetRay.hasLinearVelocity=!1,this._targetRay.linearVelocity=new I,this._targetRay.hasAngularVelocity=!1,this._targetRay.angularVelocity=new I),this._targetRay}getGripSpace(){return this._grip===null&&(this._grip=new Bt,this._grip.matrixAutoUpdate=!1,this._grip.visible=!1,this._grip.hasLinearVelocity=!1,this._grip.linearVelocity=new I,this._grip.hasAngularVelocity=!1,this._grip.angularVelocity=new I),this._grip}dispatchEvent(e){return this._targetRay!==null&&this._targetRay.dispatchEvent(e),this._grip!==null&&this._grip.dispatchEvent(e),this._hand!==null&&this._hand.dispatchEvent(e),this}connect(e){if(e&&e.hand){let t=this._hand;if(t)for(let n of e.hand.values())this._getHandJoint(t,n)}return this.dispatchEvent({type:"connected",data:e}),this}disconnect(e){return this.dispatchEvent({type:"disconnected",data:e}),this._targetRay!==null&&(this._targetRay.visible=!1),this._grip!==null&&(this._grip.visible=!1),this._hand!==null&&(this._hand.visible=!1),this}update(e,t,n){let i=null,r=null,o=null,a=this._targetRay,c=this._grip,l=this._hand;if(e&&t.session.visibilityState!=="visible-blurred"){if(l&&e.hand){o=!0;for(let _ of e.hand.values()){let m=t.getJointPose(_,n),f=this._getHandJoint(l,_);m!==null&&(f.matrix.fromArray(m.transform.matrix),f.matrix.decompose(f.position,f.rotation,f.scale),f.matrixWorldNeedsUpdate=!0,f.jointRadius=m.radius),f.visible=m!==null}let d=l.joints["index-finger-tip"],u=l.joints["thumb-tip"],h=d.position.distanceTo(u.position),p=.02,g=.005;l.inputState.pinching&&h>p+g?(l.inputState.pinching=!1,this.dispatchEvent({type:"pinchend",handedness:e.handedness,target:this})):!l.inputState.pinching&&h<=p-g&&(l.inputState.pinching=!0,this.dispatchEvent({type:"pinchstart",handedness:e.handedness,target:this}))}else c!==null&&e.gripSpace&&(r=t.getPose(e.gripSpace,n),r!==null&&(c.matrix.fromArray(r.transform.matrix),c.matrix.decompose(c.position,c.rotation,c.scale),c.matrixWorldNeedsUpdate=!0,r.linearVelocity?(c.hasLinearVelocity=!0,c.linearVelocity.copy(r.linearVelocity)):c.hasLinearVelocity=!1,r.angularVelocity?(c.hasAngularVelocity=!0,c.angularVelocity.copy(r.angularVelocity)):c.hasAngularVelocity=!1));a!==null&&(i=t.getPose(e.targetRaySpace,n),i===null&&r!==null&&(i=r),i!==null&&(a.matrix.fromArray(i.transform.matrix),a.matrix.decompose(a.position,a.rotation,a.scale),a.matrixWorldNeedsUpdate=!0,i.linearVelocity?(a.hasLinearVelocity=!0,a.linearVelocity.copy(i.linearVelocity)):a.hasLinearVelocity=!1,i.angularVelocity?(a.hasAngularVelocity=!0,a.angularVelocity.copy(i.angularVelocity)):a.hasAngularVelocity=!1,this.dispatchEvent(_f)))}return a!==null&&(a.visible=i!==null),c!==null&&(c.visible=r!==null),l!==null&&(l.visible=o!==null),this}_getHandJoint(e,t){if(e.joints[t.jointName]===void 0){let n=new Bt;n.matrixAutoUpdate=!1,n.visible=!1,e.joints[t.jointName]=n,e.add(n)}return e.joints[t.jointName]}};var Ts=class s{constructor(e,t=1,n=1e3){this.isFog=!0,this.name="",this.color=new Be(e),this.near=t,this.far=n}clone(){return new s(this.color,this.near,this.far)}toJSON(){return{type:"Fog",name:this.name,color:this.color.getHex(),near:this.near,far:this.far}}},hr=class extends mt{constructor(){super(),this.isScene=!0,this.type="Scene",this.background=null,this.environment=null,this.fog=null,this.backgroundBlurriness=0,this.backgroundIntensity=1,this.backgroundRotation=new wn,this.environmentIntensity=1,this.environmentRotation=new wn,this.overrideMaterial=null,typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}copy(e,t){return super.copy(e,t),e.background!==null&&(this.background=e.background.clone()),e.environment!==null&&(this.environment=e.environment.clone()),e.fog!==null&&(this.fog=e.fog.clone()),this.backgroundBlurriness=e.backgroundBlurriness,this.backgroundIntensity=e.backgroundIntensity,this.backgroundRotation.copy(e.backgroundRotation),this.environmentIntensity=e.environmentIntensity,this.environmentRotation.copy(e.environmentRotation),e.overrideMaterial!==null&&(this.overrideMaterial=e.overrideMaterial.clone()),this.matrixAutoUpdate=e.matrixAutoUpdate,this}toJSON(e){let t=super.toJSON(e);return this.fog!==null&&(t.object.fog=this.fog.toJSON()),this.backgroundBlurriness>0&&(t.object.backgroundBlurriness=this.backgroundBlurriness),this.backgroundIntensity!==1&&(t.object.backgroundIntensity=this.backgroundIntensity),t.object.backgroundRotation=this.backgroundRotation.toArray(),this.environmentIntensity!==1&&(t.object.environmentIntensity=this.environmentIntensity),t.object.environmentRotation=this.environmentRotation.toArray(),t}},ws=class{constructor(e,t){this.isInterleavedBuffer=!0,this.array=e,this.stride=t,this.count=e!==void 0?e.length/t:0,this.usage=xo,this.updateRanges=[],this.version=0,this.uuid=Sn()}onUploadCallback(){}set needsUpdate(e){e===!0&&this.version++}setUsage(e){return this.usage=e,this}addUpdateRange(e,t){this.updateRanges.push({start:e,count:t})}clearUpdateRanges(){this.updateRanges.length=0}copy(e){return this.array=new e.array.constructor(e.array),this.count=e.count,this.stride=e.stride,this.usage=e.usage,this}copyAt(e,t,n){e*=this.stride,n*=t.stride;for(let i=0,r=this.stride;i<r;i++)this.array[e+i]=t.array[n+i];return this}set(e,t=0){return this.array.set(e,t),this}clone(e){e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Sn()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=this.array.slice(0).buffer);let t=new this.array.constructor(e.arrayBuffers[this.array.buffer._uuid]),n=new this.constructor(t,this.stride);return n.setUsage(this.usage),n}onUpload(e){return this.onUploadCallback=e,this}toJSON(e){return e.arrayBuffers===void 0&&(e.arrayBuffers={}),this.array.buffer._uuid===void 0&&(this.array.buffer._uuid=Sn()),e.arrayBuffers[this.array.buffer._uuid]===void 0&&(e.arrayBuffers[this.array.buffer._uuid]=Array.from(new Uint32Array(this.array.buffer))),{uuid:this.uuid,buffer:this.array.buffer._uuid,type:this.array.constructor.name,stride:this.stride}}},Ht=new I,As=class s{constructor(e,t,n,i=!1){this.isInterleavedBufferAttribute=!0,this.name="",this.data=e,this.itemSize=t,this.offset=n,this.normalized=i}get count(){return this.data.count}get array(){return this.data.array}set needsUpdate(e){this.data.needsUpdate=e}applyMatrix4(e){for(let t=0,n=this.data.count;t<n;t++)Ht.fromBufferAttribute(this,t),Ht.applyMatrix4(e),this.setXYZ(t,Ht.x,Ht.y,Ht.z);return this}applyNormalMatrix(e){for(let t=0,n=this.count;t<n;t++)Ht.fromBufferAttribute(this,t),Ht.applyNormalMatrix(e),this.setXYZ(t,Ht.x,Ht.y,Ht.z);return this}transformDirection(e){for(let t=0,n=this.count;t<n;t++)Ht.fromBufferAttribute(this,t),Ht.transformDirection(e),this.setXYZ(t,Ht.x,Ht.y,Ht.z);return this}getComponent(e,t){let n=this.array[e*this.data.stride+this.offset+t];return this.normalized&&(n=bn(n,this.array)),n}setComponent(e,t,n){return this.normalized&&(n=it(n,this.array)),this.data.array[e*this.data.stride+this.offset+t]=n,this}setX(e,t){return this.normalized&&(t=it(t,this.array)),this.data.array[e*this.data.stride+this.offset]=t,this}setY(e,t){return this.normalized&&(t=it(t,this.array)),this.data.array[e*this.data.stride+this.offset+1]=t,this}setZ(e,t){return this.normalized&&(t=it(t,this.array)),this.data.array[e*this.data.stride+this.offset+2]=t,this}setW(e,t){return this.normalized&&(t=it(t,this.array)),this.data.array[e*this.data.stride+this.offset+3]=t,this}getX(e){let t=this.data.array[e*this.data.stride+this.offset];return this.normalized&&(t=bn(t,this.array)),t}getY(e){let t=this.data.array[e*this.data.stride+this.offset+1];return this.normalized&&(t=bn(t,this.array)),t}getZ(e){let t=this.data.array[e*this.data.stride+this.offset+2];return this.normalized&&(t=bn(t,this.array)),t}getW(e){let t=this.data.array[e*this.data.stride+this.offset+3];return this.normalized&&(t=bn(t,this.array)),t}setXY(e,t,n){return e=e*this.data.stride+this.offset,this.normalized&&(t=it(t,this.array),n=it(n,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=n,this}setXYZ(e,t,n,i){return e=e*this.data.stride+this.offset,this.normalized&&(t=it(t,this.array),n=it(n,this.array),i=it(i,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=n,this.data.array[e+2]=i,this}setXYZW(e,t,n,i,r){return e=e*this.data.stride+this.offset,this.normalized&&(t=it(t,this.array),n=it(n,this.array),i=it(i,this.array),r=it(r,this.array)),this.data.array[e+0]=t,this.data.array[e+1]=n,this.data.array[e+2]=i,this.data.array[e+3]=r,this}clone(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.clone(): Cloning an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let n=0;n<this.count;n++){let i=n*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[i+r])}return new yt(new this.array.constructor(t),this.itemSize,this.normalized)}else return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.clone(e)),new s(e.interleavedBuffers[this.data.uuid],this.itemSize,this.offset,this.normalized)}toJSON(e){if(e===void 0){console.log("THREE.InterleavedBufferAttribute.toJSON(): Serializing an interleaved buffer attribute will de-interleave buffer data.");let t=[];for(let n=0;n<this.count;n++){let i=n*this.data.stride+this.offset;for(let r=0;r<this.itemSize;r++)t.push(this.data.array[i+r])}return{itemSize:this.itemSize,type:this.array.constructor.name,array:t,normalized:this.normalized}}else return e.interleavedBuffers===void 0&&(e.interleavedBuffers={}),e.interleavedBuffers[this.data.uuid]===void 0&&(e.interleavedBuffers[this.data.uuid]=this.data.toJSON(e)),{isInterleavedBufferAttribute:!0,itemSize:this.itemSize,data:this.data.uuid,offset:this.offset,normalized:this.normalized}}};var bd=new I,Md=new et,Sd=new et,xf=new I,Ed=new Ve,oo=new I,fc=new qt,Td=new Ve,pc=new Kn,fr=class extends gt{constructor(e,t){super(e,t),this.isSkinnedMesh=!0,this.type="SkinnedMesh",this.bindMode=vc,this.bindMatrix=new Ve,this.bindMatrixInverse=new Ve,this.boundingBox=null,this.boundingSphere=null}computeBoundingBox(){let e=this.geometry;this.boundingBox===null&&(this.boundingBox=new Nt),this.boundingBox.makeEmpty();let t=e.getAttribute("position");for(let n=0;n<t.count;n++)this.getVertexPosition(n,oo),this.boundingBox.expandByPoint(oo)}computeBoundingSphere(){let e=this.geometry;this.boundingSphere===null&&(this.boundingSphere=new qt),this.boundingSphere.makeEmpty();let t=e.getAttribute("position");for(let n=0;n<t.count;n++)this.getVertexPosition(n,oo),this.boundingSphere.expandByPoint(oo)}copy(e,t){return super.copy(e,t),this.bindMode=e.bindMode,this.bindMatrix.copy(e.bindMatrix),this.bindMatrixInverse.copy(e.bindMatrixInverse),this.skeleton=e.skeleton,e.boundingBox!==null&&(this.boundingBox=e.boundingBox.clone()),e.boundingSphere!==null&&(this.boundingSphere=e.boundingSphere.clone()),this}raycast(e,t){let n=this.material,i=this.matrixWorld;n!==void 0&&(this.boundingSphere===null&&this.computeBoundingSphere(),fc.copy(this.boundingSphere),fc.applyMatrix4(i),e.ray.intersectsSphere(fc)!==!1&&(Td.copy(i).invert(),pc.copy(e.ray).applyMatrix4(Td),!(this.boundingBox!==null&&pc.intersectsBox(this.boundingBox)===!1)&&this._computeIntersections(e,t,pc)))}getVertexPosition(e,t){return super.getVertexPosition(e,t),this.applyBoneTransform(e,t),t}bind(e,t){this.skeleton=e,t===void 0&&(this.updateMatrixWorld(!0),this.skeleton.calculateInverses(),t=this.matrixWorld),this.bindMatrix.copy(t),this.bindMatrixInverse.copy(t).invert()}pose(){this.skeleton.pose()}normalizeSkinWeights(){let e=new et,t=this.geometry.attributes.skinWeight;for(let n=0,i=t.count;n<i;n++){e.fromBufferAttribute(t,n);let r=1/e.manhattanLength();r!==1/0?e.multiplyScalar(r):e.set(1,0,0,0),t.setXYZW(n,e.x,e.y,e.z,e.w)}}updateMatrixWorld(e){super.updateMatrixWorld(e),this.bindMode===vc?this.bindMatrixInverse.copy(this.matrixWorld).invert():this.bindMode===pu?this.bindMatrixInverse.copy(this.bindMatrix).invert():console.warn("THREE.SkinnedMesh: Unrecognized bindMode: "+this.bindMode)}applyBoneTransform(e,t){let n=this.skeleton,i=this.geometry;Md.fromBufferAttribute(i.attributes.skinIndex,e),Sd.fromBufferAttribute(i.attributes.skinWeight,e),bd.copy(t).applyMatrix4(this.bindMatrix),t.set(0,0,0);for(let r=0;r<4;r++){let o=Sd.getComponent(r);if(o!==0){let a=Md.getComponent(r);Ed.multiplyMatrices(n.bones[a].matrixWorld,n.boneInverses[a]),t.addScaledVector(xf.copy(bd).applyMatrix4(Ed),o)}}return t.applyMatrix4(this.bindMatrixInverse)}},pi=class extends mt{constructor(){super(),this.isBone=!0,this.type="Bone"}},pr=class extends Tt{constructor(e=null,t=1,n=1,i,r,o,a,c,l=Lt,d=Lt,u,h){super(null,o,a,c,l,d,i,r,u,h),this.isDataTexture=!0,this.image={data:e,width:t,height:n},this.generateMipmaps=!1,this.flipY=!1,this.unpackAlignment=1}},wd=new Ve,yf=new Ve,zi=class s{constructor(e=[],t=[]){this.uuid=Sn(),this.bones=e.slice(0),this.boneInverses=t,this.boneMatrices=null,this.boneTexture=null,this.init()}init(){let e=this.bones,t=this.boneInverses;if(this.boneMatrices=new Float32Array(e.length*16),t.length===0)this.calculateInverses();else if(e.length!==t.length){console.warn("THREE.Skeleton: Number of inverse bone matrices does not match amount of bones."),this.boneInverses=[];for(let n=0,i=this.bones.length;n<i;n++)this.boneInverses.push(new Ve)}}calculateInverses(){this.boneInverses.length=0;for(let e=0,t=this.bones.length;e<t;e++){let n=new Ve;this.bones[e]&&n.copy(this.bones[e].matrixWorld).invert(),this.boneInverses.push(n)}}pose(){for(let e=0,t=this.bones.length;e<t;e++){let n=this.bones[e];n&&n.matrixWorld.copy(this.boneInverses[e]).invert()}for(let e=0,t=this.bones.length;e<t;e++){let n=this.bones[e];n&&(n.parent&&n.parent.isBone?(n.matrix.copy(n.parent.matrixWorld).invert(),n.matrix.multiply(n.matrixWorld)):n.matrix.copy(n.matrixWorld),n.matrix.decompose(n.position,n.quaternion,n.scale))}}update(){let e=this.bones,t=this.boneInverses,n=this.boneMatrices,i=this.boneTexture;for(let r=0,o=e.length;r<o;r++){let a=e[r]?e[r].matrixWorld:yf;wd.multiplyMatrices(a,t[r]),wd.toArray(n,r*16)}i!==null&&(i.needsUpdate=!0)}clone(){return new s(this.bones,this.boneInverses)}computeBoneTexture(){let e=Math.sqrt(this.bones.length*4);e=Math.ceil(e/4)*4,e=Math.max(e,4);let t=new Float32Array(e*e*4);t.set(this.boneMatrices);let n=new pr(t,e,e,on,gn);return n.needsUpdate=!0,this.boneMatrices=t,this.boneTexture=n,this}getBoneByName(e){for(let t=0,n=this.bones.length;t<n;t++){let i=this.bones[t];if(i.name===e)return i}}dispose(){this.boneTexture!==null&&(this.boneTexture.dispose(),this.boneTexture=null)}fromJSON(e,t){this.uuid=e.uuid;for(let n=0,i=e.bones.length;n<i;n++){let r=e.bones[n],o=t[r];o===void 0&&(console.warn("THREE.Skeleton: No bone found with UUID:",r),o=new pi),this.bones.push(o),this.boneInverses.push(new Ve().fromArray(e.boneInverses[n]))}return this.init(),this}toJSON(){let e={metadata:{version:4.7,type:"Skeleton",generator:"Skeleton.toJSON"},bones:[],boneInverses:[]};e.uuid=this.uuid;let t=this.bones,n=this.boneInverses;for(let i=0,r=t.length;i<r;i++){let o=t[i];e.bones.push(o.uuid);let a=n[i];e.boneInverses.push(a.toArray())}return e}},mi=class extends yt{constructor(e,t,n,i=1){super(e,t,n),this.isInstancedBufferAttribute=!0,this.meshPerAttribute=i}copy(e){return super.copy(e),this.meshPerAttribute=e.meshPerAttribute,this}toJSON(){let e=super.toJSON();return e.meshPerAttribute=this.meshPerAttribute,e.isInstancedBufferAttribute=!0,e}},gs=new Ve,Ad=new Ve,ao=[],Rd=new Nt,vf=new Ve,$s=new gt,Qs=new qt,mr=class extends gt{constructor(e,t,n){super(e,t),this.isInstancedMesh=!0,this.instanceMatrix=new mi(new Float32Array(n*16),16),this.instanceColor=null,this.morphTexture=null,this.count=n,this.boundingBox=null,this.boundingSphere=null;for(let i=0;i<n;i++)this.setMatrixAt(i,vf)}computeBoundingBox(){let e=this.geometry,t=this.count;this.boundingBox===null&&(this.boundingBox=new Nt),e.boundingBox===null&&e.computeBoundingBox(),this.boundingBox.makeEmpty();for(let n=0;n<t;n++)this.getMatrixAt(n,gs),Rd.copy(e.boundingBox).applyMatrix4(gs),this.boundingBox.union(Rd)}computeBoundingSphere(){let e=this.geometry,t=this.count;this.boundingSphere===null&&(this.boundingSphere=new qt),e.boundingSphere===null&&e.computeBoundingSphere(),this.boundingSphere.makeEmpty();for(let n=0;n<t;n++)this.getMatrixAt(n,gs),Qs.copy(e.boundingSphere).applyMatrix4(gs),this.boundingSphere.union(Qs)}copy(e,t){return super.copy(e,t),this.instanceMatrix.copy(e.instanceMatrix),e.morphTexture!==null&&(this.morphTexture=e.morphTexture.clone()),e.instanceColor!==null&&(this.instanceColor=e.instanceColor.clone()),this.count=e.count,e.boundingBox!==null&&(this.boundingBox=e.boundingBox.clone()),e.boundingSphere!==null&&(this.boundingSphere=e.boundingSphere.clone()),this}getColorAt(e,t){t.fromArray(this.instanceColor.array,e*3)}getMatrixAt(e,t){t.fromArray(this.instanceMatrix.array,e*16)}getMorphAt(e,t){let n=t.morphTargetInfluences,i=this.morphTexture.source.data.data,r=n.length+1,o=e*r+1;for(let a=0;a<n.length;a++)n[a]=i[o+a]}raycast(e,t){let n=this.matrixWorld,i=this.count;if($s.geometry=this.geometry,$s.material=this.material,$s.material!==void 0&&(this.boundingSphere===null&&this.computeBoundingSphere(),Qs.copy(this.boundingSphere),Qs.applyMatrix4(n),e.ray.intersectsSphere(Qs)!==!1))for(let r=0;r<i;r++){this.getMatrixAt(r,gs),Ad.multiplyMatrices(n,gs),$s.matrixWorld=Ad,$s.raycast(e,ao);for(let o=0,a=ao.length;o<a;o++){let c=ao[o];c.instanceId=r,c.object=this,t.push(c)}ao.length=0}}setColorAt(e,t){this.instanceColor===null&&(this.instanceColor=new mi(new Float32Array(this.instanceMatrix.count*3).fill(1),3)),t.toArray(this.instanceColor.array,e*3)}setMatrixAt(e,t){t.toArray(this.instanceMatrix.array,e*16)}setMorphAt(e,t){let n=t.morphTargetInfluences,i=n.length+1;this.morphTexture===null&&(this.morphTexture=new pr(new Float32Array(i*this.count),i,this.count,Ko,gn));let r=this.morphTexture.source.data.data,o=0;for(let l=0;l<n.length;l++)o+=n[l];let a=this.geometry.morphTargetsRelative?1:1-o,c=i*e;r[c]=a,r.set(n,c+1)}updateMorphTargets(){}dispose(){this.dispatchEvent({type:"dispose"}),this.morphTexture!==null&&(this.morphTexture.dispose(),this.morphTexture=null)}},mc=new I,bf=new I,Mf=new je,hn=class{constructor(e=new I(1,0,0),t=0){this.isPlane=!0,this.normal=e,this.constant=t}set(e,t){return this.normal.copy(e),this.constant=t,this}setComponents(e,t,n,i){return this.normal.set(e,t,n),this.constant=i,this}setFromNormalAndCoplanarPoint(e,t){return this.normal.copy(e),this.constant=-t.dot(this.normal),this}setFromCoplanarPoints(e,t,n){let i=mc.subVectors(n,t).cross(bf.subVectors(e,t)).normalize();return this.setFromNormalAndCoplanarPoint(i,e),this}copy(e){return this.normal.copy(e.normal),this.constant=e.constant,this}normalize(){let e=1/this.normal.length();return this.normal.multiplyScalar(e),this.constant*=e,this}negate(){return this.constant*=-1,this.normal.negate(),this}distanceToPoint(e){return this.normal.dot(e)+this.constant}distanceToSphere(e){return this.distanceToPoint(e.center)-e.radius}projectPoint(e,t){return t.copy(e).addScaledVector(this.normal,-this.distanceToPoint(e))}intersectLine(e,t){let n=e.delta(mc),i=this.normal.dot(n);if(i===0)return this.distanceToPoint(e.start)===0?t.copy(e.start):null;let r=-(e.start.dot(this.normal)+this.constant)/i;return r<0||r>1?null:t.copy(e.start).addScaledVector(n,r)}intersectsLine(e){let t=this.distanceToPoint(e.start),n=this.distanceToPoint(e.end);return t<0&&n>0||n<0&&t>0}intersectsBox(e){return e.intersectsPlane(this)}intersectsSphere(e){return e.intersectsPlane(this)}coplanarPoint(e){return e.copy(this.normal).multiplyScalar(-this.constant)}applyMatrix4(e,t){let n=t||Mf.getNormalMatrix(e),i=this.coplanarPoint(mc).applyMatrix4(e),r=this.normal.applyMatrix3(n).normalize();return this.constant=-i.dot(r),this}translate(e){return this.constant-=e.dot(this.normal),this}equals(e){return e.normal.equals(this.normal)&&e.constant===this.constant}clone(){return new this.constructor().copy(this)}},Ci=new qt,Sf=new Fe(.5,.5),co=new I,Rs=class{constructor(e=new hn,t=new hn,n=new hn,i=new hn,r=new hn,o=new hn){this.planes=[e,t,n,i,r,o]}set(e,t,n,i,r,o){let a=this.planes;return a[0].copy(e),a[1].copy(t),a[2].copy(n),a[3].copy(i),a[4].copy(r),a[5].copy(o),this}copy(e){let t=this.planes;for(let n=0;n<6;n++)t[n].copy(e.planes[n]);return this}setFromProjectionMatrix(e,t=Mn,n=!1){let i=this.planes,r=e.elements,o=r[0],a=r[1],c=r[2],l=r[3],d=r[4],u=r[5],h=r[6],p=r[7],g=r[8],_=r[9],m=r[10],f=r[11],T=r[12],S=r[13],v=r[14],w=r[15];if(i[0].setComponents(l-o,p-d,f-g,w-T).normalize(),i[1].setComponents(l+o,p+d,f+g,w+T).normalize(),i[2].setComponents(l+a,p+u,f+_,w+S).normalize(),i[3].setComponents(l-a,p-u,f-_,w-S).normalize(),n)i[4].setComponents(c,h,m,v).normalize(),i[5].setComponents(l-c,p-h,f-m,w-v).normalize();else if(i[4].setComponents(l-c,p-h,f-m,w-v).normalize(),t===Mn)i[5].setComponents(l+c,p+h,f+m,w+v).normalize();else if(t===or)i[5].setComponents(c,h,m,v).normalize();else throw new Error("THREE.Frustum.setFromProjectionMatrix(): Invalid coordinate system: "+t);return this}intersectsObject(e){if(e.boundingSphere!==void 0)e.boundingSphere===null&&e.computeBoundingSphere(),Ci.copy(e.boundingSphere).applyMatrix4(e.matrixWorld);else{let t=e.geometry;t.boundingSphere===null&&t.computeBoundingSphere(),Ci.copy(t.boundingSphere).applyMatrix4(e.matrixWorld)}return this.intersectsSphere(Ci)}intersectsSprite(e){Ci.center.set(0,0,0);let t=Sf.distanceTo(e.center);return Ci.radius=.7071067811865476+t,Ci.applyMatrix4(e.matrixWorld),this.intersectsSphere(Ci)}intersectsSphere(e){let t=this.planes,n=e.center,i=-e.radius;for(let r=0;r<6;r++)if(t[r].distanceToPoint(n)<i)return!1;return!0}intersectsBox(e){let t=this.planes;for(let n=0;n<6;n++){let i=t[n];if(co.x=i.normal.x>0?e.max.x:e.min.x,co.y=i.normal.y>0?e.max.y:e.min.y,co.z=i.normal.z>0?e.max.z:e.min.z,i.distanceToPoint(co)<0)return!1}return!0}containsPoint(e){let t=this.planes;for(let n=0;n<6;n++)if(t[n].distanceToPoint(e)<0)return!1;return!0}clone(){return new this.constructor().copy(this)}};var Cs=class extends Yt{constructor(e){super(),this.isLineBasicMaterial=!0,this.type="LineBasicMaterial",this.color=new Be(16777215),this.map=null,this.linewidth=1,this.linecap="round",this.linejoin="round",this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.linewidth=e.linewidth,this.linecap=e.linecap,this.linejoin=e.linejoin,this.fog=e.fog,this}},Eo=new I,To=new I,Cd=new Ve,er=new Kn,lo=new qt,gc=new I,Pd=new I,ki=class extends mt{constructor(e=new Gt,t=new Cs){super(),this.isLine=!0,this.type="Line",this.geometry=e,this.material=t,this.morphTargetDictionary=void 0,this.morphTargetInfluences=void 0,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,n=[0];for(let i=1,r=t.count;i<r;i++)Eo.fromBufferAttribute(t,i-1),To.fromBufferAttribute(t,i),n[i]=n[i-1],n[i]+=Eo.distanceTo(To);e.setAttribute("lineDistance",new Pt(n,1))}else console.warn("THREE.Line.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}raycast(e,t){let n=this.geometry,i=this.matrixWorld,r=e.params.Line.threshold,o=n.drawRange;if(n.boundingSphere===null&&n.computeBoundingSphere(),lo.copy(n.boundingSphere),lo.applyMatrix4(i),lo.radius+=r,e.ray.intersectsSphere(lo)===!1)return;Cd.copy(i).invert(),er.copy(e.ray).applyMatrix4(Cd);let a=r/((this.scale.x+this.scale.y+this.scale.z)/3),c=a*a,l=this.isLineSegments?2:1,d=n.index,h=n.attributes.position;if(d!==null){let p=Math.max(0,o.start),g=Math.min(d.count,o.start+o.count);for(let _=p,m=g-1;_<m;_+=l){let f=d.getX(_),T=d.getX(_+1),S=uo(this,e,er,c,f,T,_);S&&t.push(S)}if(this.isLineLoop){let _=d.getX(g-1),m=d.getX(p),f=uo(this,e,er,c,_,m,g-1);f&&t.push(f)}}else{let p=Math.max(0,o.start),g=Math.min(h.count,o.start+o.count);for(let _=p,m=g-1;_<m;_+=l){let f=uo(this,e,er,c,_,_+1,_);f&&t.push(f)}if(this.isLineLoop){let _=uo(this,e,er,c,g-1,p,g-1);_&&t.push(_)}}}updateMorphTargets(){let t=this.geometry.morphAttributes,n=Object.keys(t);if(n.length>0){let i=t[n[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let r=0,o=i.length;r<o;r++){let a=i[r].name||String(r);this.morphTargetInfluences.push(0),this.morphTargetDictionary[a]=r}}}}};function uo(s,e,t,n,i,r,o){let a=s.geometry.attributes.position;if(Eo.fromBufferAttribute(a,i),To.fromBufferAttribute(a,r),t.distanceSqToSegment(Eo,To,gc,Pd)>n)return;gc.applyMatrix4(s.matrixWorld);let l=e.ray.origin.distanceTo(gc);if(!(l<e.near||l>e.far))return{distance:l,point:Pd.clone().applyMatrix4(s.matrixWorld),index:o,face:null,faceIndex:null,barycoord:null,object:s}}var Id=new I,Ld=new I,gr=class extends ki{constructor(e,t){super(e,t),this.isLineSegments=!0,this.type="LineSegments"}computeLineDistances(){let e=this.geometry;if(e.index===null){let t=e.attributes.position,n=[];for(let i=0,r=t.count;i<r;i+=2)Id.fromBufferAttribute(t,i),Ld.fromBufferAttribute(t,i+1),n[i]=i===0?0:n[i-1],n[i+1]=n[i]+Id.distanceTo(Ld);e.setAttribute("lineDistance",new Pt(n,1))}else console.warn("THREE.LineSegments.computeLineDistances(): Computation only possible with non-indexed BufferGeometry.");return this}},_r=class extends ki{constructor(e,t){super(e,t),this.isLineLoop=!0,this.type="LineLoop"}},Ps=class extends Yt{constructor(e){super(),this.isPointsMaterial=!0,this.type="PointsMaterial",this.color=new Be(16777215),this.map=null,this.alphaMap=null,this.size=1,this.sizeAttenuation=!0,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.color.copy(e.color),this.map=e.map,this.alphaMap=e.alphaMap,this.size=e.size,this.sizeAttenuation=e.sizeAttenuation,this.fog=e.fog,this}},Dd=new Ve,Mc=new Kn,ho=new qt,fo=new I,xr=class extends mt{constructor(e=new Gt,t=new Ps){super(),this.isPoints=!0,this.type="Points",this.geometry=e,this.material=t,this.morphTargetDictionary=void 0,this.morphTargetInfluences=void 0,this.updateMorphTargets()}copy(e,t){return super.copy(e,t),this.material=Array.isArray(e.material)?e.material.slice():e.material,this.geometry=e.geometry,this}raycast(e,t){let n=this.geometry,i=this.matrixWorld,r=e.params.Points.threshold,o=n.drawRange;if(n.boundingSphere===null&&n.computeBoundingSphere(),ho.copy(n.boundingSphere),ho.applyMatrix4(i),ho.radius+=r,e.ray.intersectsSphere(ho)===!1)return;Dd.copy(i).invert(),Mc.copy(e.ray).applyMatrix4(Dd);let a=r/((this.scale.x+this.scale.y+this.scale.z)/3),c=a*a,l=n.index,u=n.attributes.position;if(l!==null){let h=Math.max(0,o.start),p=Math.min(l.count,o.start+o.count);for(let g=h,_=p;g<_;g++){let m=l.getX(g);fo.fromBufferAttribute(u,m),Nd(fo,m,c,i,e,t,this)}}else{let h=Math.max(0,o.start),p=Math.min(u.count,o.start+o.count);for(let g=h,_=p;g<_;g++)fo.fromBufferAttribute(u,g),Nd(fo,g,c,i,e,t,this)}}updateMorphTargets(){let t=this.geometry.morphAttributes,n=Object.keys(t);if(n.length>0){let i=t[n[0]];if(i!==void 0){this.morphTargetInfluences=[],this.morphTargetDictionary={};for(let r=0,o=i.length;r<o;r++){let a=i[r].name||String(r);this.morphTargetInfluences.push(0),this.morphTargetDictionary[a]=r}}}}};function Nd(s,e,t,n,i,r,o){let a=Mc.distanceSqToPoint(s);if(a<t){let c=new I;Mc.closestPointToPoint(s,c),c.applyMatrix4(n);let l=i.ray.origin.distanceTo(c);if(l<i.near||l>i.far)return;r.push({distance:l,distanceToRay:Math.sqrt(a),point:c,index:e,face:null,faceIndex:null,barycoord:null,object:o})}}var Is=class extends Tt{constructor(e,t,n,i,r,o,a,c,l){super(e,t,n,i,r,o,a,c,l),this.isCanvasTexture=!0,this.needsUpdate=!0}},yr=class extends Tt{constructor(e,t,n=vi,i,r,o,a=Lt,c=Lt,l,d=vs,u=1){if(d!==vs&&d!==Bs)throw new Error("DepthTexture format must be either THREE.DepthFormat or THREE.DepthStencilFormat");let h={width:e,height:t,depth:u};super(h,i,r,o,a,c,d,n,l),this.isDepthTexture=!0,this.flipY=!1,this.generateMipmaps=!1,this.compareFunction=null}copy(e){return super.copy(e),this.source=new Ss(Object.assign({},e.image)),this.compareFunction=e.compareFunction,this}toJSON(e){let t=super.toJSON(e);return this.compareFunction!==null&&(t.compareFunction=this.compareFunction),t}},vr=class extends Tt{constructor(e=null){super(),this.sourceTexture=e,this.isExternalTexture=!0}copy(e){return super.copy(e),this.sourceTexture=e.sourceTexture,this}};var br=class s extends Gt{constructor(e=1,t=1,n=1,i=32,r=1,o=!1,a=0,c=Math.PI*2){super(),this.type="CylinderGeometry",this.parameters={radiusTop:e,radiusBottom:t,height:n,radialSegments:i,heightSegments:r,openEnded:o,thetaStart:a,thetaLength:c};let l=this;i=Math.floor(i),r=Math.floor(r);let d=[],u=[],h=[],p=[],g=0,_=[],m=n/2,f=0;T(),o===!1&&(e>0&&S(!0),t>0&&S(!1)),this.setIndex(d),this.setAttribute("position",new Pt(u,3)),this.setAttribute("normal",new Pt(h,3)),this.setAttribute("uv",new Pt(p,2));function T(){let v=new I,w=new I,A=0,L=(t-e)/n;for(let D=0;D<=r;D++){let y=[],b=D/r,C=b*(t-e)+e;for(let F=0;F<=i;F++){let H=F/i,V=H*c+a,P=Math.sin(V),N=Math.cos(V);w.x=C*P,w.y=-b*n+m,w.z=C*N,u.push(w.x,w.y,w.z),v.set(P,L,N).normalize(),h.push(v.x,v.y,v.z),p.push(H,1-b),y.push(g++)}_.push(y)}for(let D=0;D<i;D++)for(let y=0;y<r;y++){let b=_[y][D],C=_[y+1][D],F=_[y+1][D+1],H=_[y][D+1];(e>0||y!==0)&&(d.push(b,C,H),A+=3),(t>0||y!==r-1)&&(d.push(C,F,H),A+=3)}l.addGroup(f,A,0),f+=A}function S(v){let w=g,A=new Fe,L=new I,D=0,y=v===!0?e:t,b=v===!0?1:-1;for(let F=1;F<=i;F++)u.push(0,m*b,0),h.push(0,b,0),p.push(.5,.5),g++;let C=g;for(let F=0;F<=i;F++){let V=F/i*c+a,P=Math.cos(V),N=Math.sin(V);L.x=y*N,L.y=m*b,L.z=y*P,u.push(L.x,L.y,L.z),h.push(0,b,0),A.x=P*.5+.5,A.y=N*.5*b+.5,p.push(A.x,A.y),g++}for(let F=0;F<i;F++){let H=w+F,V=C+F;v===!0?d.push(V,V+1,H):d.push(V+1,V,H),D+=3}l.addGroup(f,D,v===!0?1:2),f+=D}}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new s(e.radiusTop,e.radiusBottom,e.height,e.radialSegments,e.heightSegments,e.openEnded,e.thetaStart,e.thetaLength)}};var gi=class s extends Gt{constructor(e=1,t=1,n=1,i=1){super(),this.type="PlaneGeometry",this.parameters={width:e,height:t,widthSegments:n,heightSegments:i};let r=e/2,o=t/2,a=Math.floor(n),c=Math.floor(i),l=a+1,d=c+1,u=e/a,h=t/c,p=[],g=[],_=[],m=[];for(let f=0;f<d;f++){let T=f*h-o;for(let S=0;S<l;S++){let v=S*u-r;g.push(v,-T,0),_.push(0,0,1),m.push(S/a),m.push(1-f/c)}}for(let f=0;f<c;f++)for(let T=0;T<a;T++){let S=T+l*f,v=T+l*(f+1),w=T+1+l*(f+1),A=T+1+l*f;p.push(S,v,A),p.push(v,w,A)}this.setIndex(p),this.setAttribute("position",new Pt(g,3)),this.setAttribute("normal",new Pt(_,3)),this.setAttribute("uv",new Pt(m,2))}copy(e){return super.copy(e),this.parameters=Object.assign({},e.parameters),this}static fromJSON(e){return new s(e.width,e.height,e.widthSegments,e.heightSegments)}};var Fn=class extends Yt{constructor(e){super(),this.isMeshStandardMaterial=!0,this.type="MeshStandardMaterial",this.defines={STANDARD:""},this.color=new Be(16777215),this.roughness=1,this.metalness=0,this.map=null,this.lightMap=null,this.lightMapIntensity=1,this.aoMap=null,this.aoMapIntensity=1,this.emissive=new Be(0),this.emissiveIntensity=1,this.emissiveMap=null,this.bumpMap=null,this.bumpScale=1,this.normalMap=null,this.normalMapType=Vc,this.normalScale=new Fe(1,1),this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.roughnessMap=null,this.metalnessMap=null,this.alphaMap=null,this.envMap=null,this.envMapRotation=new wn,this.envMapIntensity=1,this.wireframe=!1,this.wireframeLinewidth=1,this.wireframeLinecap="round",this.wireframeLinejoin="round",this.flatShading=!1,this.fog=!0,this.setValues(e)}copy(e){return super.copy(e),this.defines={STANDARD:""},this.color.copy(e.color),this.roughness=e.roughness,this.metalness=e.metalness,this.map=e.map,this.lightMap=e.lightMap,this.lightMapIntensity=e.lightMapIntensity,this.aoMap=e.aoMap,this.aoMapIntensity=e.aoMapIntensity,this.emissive.copy(e.emissive),this.emissiveMap=e.emissiveMap,this.emissiveIntensity=e.emissiveIntensity,this.bumpMap=e.bumpMap,this.bumpScale=e.bumpScale,this.normalMap=e.normalMap,this.normalMapType=e.normalMapType,this.normalScale.copy(e.normalScale),this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.roughnessMap=e.roughnessMap,this.metalnessMap=e.metalnessMap,this.alphaMap=e.alphaMap,this.envMap=e.envMap,this.envMapRotation.copy(e.envMapRotation),this.envMapIntensity=e.envMapIntensity,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this.wireframeLinecap=e.wireframeLinecap,this.wireframeLinejoin=e.wireframeLinejoin,this.flatShading=e.flatShading,this.fog=e.fog,this}},Zt=class extends Fn{constructor(e){super(),this.isMeshPhysicalMaterial=!0,this.defines={STANDARD:"",PHYSICAL:""},this.type="MeshPhysicalMaterial",this.anisotropyRotation=0,this.anisotropyMap=null,this.clearcoatMap=null,this.clearcoatRoughness=0,this.clearcoatRoughnessMap=null,this.clearcoatNormalScale=new Fe(1,1),this.clearcoatNormalMap=null,this.ior=1.5,Object.defineProperty(this,"reflectivity",{get:function(){return Ze(2.5*(this.ior-1)/(this.ior+1),0,1)},set:function(t){this.ior=(1+.4*t)/(1-.4*t)}}),this.iridescenceMap=null,this.iridescenceIOR=1.3,this.iridescenceThicknessRange=[100,400],this.iridescenceThicknessMap=null,this.sheenColor=new Be(0),this.sheenColorMap=null,this.sheenRoughness=1,this.sheenRoughnessMap=null,this.transmissionMap=null,this.thickness=0,this.thicknessMap=null,this.attenuationDistance=1/0,this.attenuationColor=new Be(1,1,1),this.specularIntensity=1,this.specularIntensityMap=null,this.specularColor=new Be(1,1,1),this.specularColorMap=null,this._anisotropy=0,this._clearcoat=0,this._dispersion=0,this._iridescence=0,this._sheen=0,this._transmission=0,this.setValues(e)}get anisotropy(){return this._anisotropy}set anisotropy(e){this._anisotropy>0!=e>0&&this.version++,this._anisotropy=e}get clearcoat(){return this._clearcoat}set clearcoat(e){this._clearcoat>0!=e>0&&this.version++,this._clearcoat=e}get iridescence(){return this._iridescence}set iridescence(e){this._iridescence>0!=e>0&&this.version++,this._iridescence=e}get dispersion(){return this._dispersion}set dispersion(e){this._dispersion>0!=e>0&&this.version++,this._dispersion=e}get sheen(){return this._sheen}set sheen(e){this._sheen>0!=e>0&&this.version++,this._sheen=e}get transmission(){return this._transmission}set transmission(e){this._transmission>0!=e>0&&this.version++,this._transmission=e}copy(e){return super.copy(e),this.defines={STANDARD:"",PHYSICAL:""},this.anisotropy=e.anisotropy,this.anisotropyRotation=e.anisotropyRotation,this.anisotropyMap=e.anisotropyMap,this.clearcoat=e.clearcoat,this.clearcoatMap=e.clearcoatMap,this.clearcoatRoughness=e.clearcoatRoughness,this.clearcoatRoughnessMap=e.clearcoatRoughnessMap,this.clearcoatNormalMap=e.clearcoatNormalMap,this.clearcoatNormalScale.copy(e.clearcoatNormalScale),this.dispersion=e.dispersion,this.ior=e.ior,this.iridescence=e.iridescence,this.iridescenceMap=e.iridescenceMap,this.iridescenceIOR=e.iridescenceIOR,this.iridescenceThicknessRange=[...e.iridescenceThicknessRange],this.iridescenceThicknessMap=e.iridescenceThicknessMap,this.sheen=e.sheen,this.sheenColor.copy(e.sheenColor),this.sheenColorMap=e.sheenColorMap,this.sheenRoughness=e.sheenRoughness,this.sheenRoughnessMap=e.sheenRoughnessMap,this.transmission=e.transmission,this.transmissionMap=e.transmissionMap,this.thickness=e.thickness,this.thicknessMap=e.thicknessMap,this.attenuationDistance=e.attenuationDistance,this.attenuationColor.copy(e.attenuationColor),this.specularIntensity=e.specularIntensity,this.specularIntensityMap=e.specularIntensityMap,this.specularColor.copy(e.specularColor),this.specularColorMap=e.specularColorMap,this}};var wo=class extends Yt{constructor(e){super(),this.isMeshDepthMaterial=!0,this.type="MeshDepthMaterial",this.depthPacking=_u,this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.wireframe=!1,this.wireframeLinewidth=1,this.setValues(e)}copy(e){return super.copy(e),this.depthPacking=e.depthPacking,this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this.wireframe=e.wireframe,this.wireframeLinewidth=e.wireframeLinewidth,this}},Ao=class extends Yt{constructor(e){super(),this.isMeshDistanceMaterial=!0,this.type="MeshDistanceMaterial",this.map=null,this.alphaMap=null,this.displacementMap=null,this.displacementScale=1,this.displacementBias=0,this.setValues(e)}copy(e){return super.copy(e),this.map=e.map,this.alphaMap=e.alphaMap,this.displacementMap=e.displacementMap,this.displacementScale=e.displacementScale,this.displacementBias=e.displacementBias,this}};function po(s,e){return!s||s.constructor===e?s:typeof e.BYTES_PER_ELEMENT=="number"?new e(s):Array.prototype.slice.call(s)}function Ef(s){return ArrayBuffer.isView(s)&&!(s instanceof DataView)}function Tf(s){function e(i,r){return s[i]-s[r]}let t=s.length,n=new Array(t);for(let i=0;i!==t;++i)n[i]=i;return n.sort(e),n}function Ud(s,e,t){let n=s.length,i=new s.constructor(n);for(let r=0,o=0;o!==n;++r){let a=t[r]*e;for(let c=0;c!==e;++c)i[o++]=s[a+c]}return i}function Iu(s,e,t,n){let i=1,r=s[0];for(;r!==void 0&&r[n]===void 0;)r=s[i++];if(r===void 0)return;let o=r[n];if(o!==void 0)if(Array.isArray(o))do o=r[n],o!==void 0&&(e.push(r.time),t.push(...o)),r=s[i++];while(r!==void 0);else if(o.toArray!==void 0)do o=r[n],o!==void 0&&(e.push(r.time),o.toArray(t,t.length)),r=s[i++];while(r!==void 0);else do o=r[n],o!==void 0&&(e.push(r.time),t.push(o)),r=s[i++];while(r!==void 0)}var $n=class{constructor(e,t,n,i){this.parameterPositions=e,this._cachedIndex=0,this.resultBuffer=i!==void 0?i:new t.constructor(n),this.sampleValues=t,this.valueSize=n,this.settings=null,this.DefaultSettings_={}}evaluate(e){let t=this.parameterPositions,n=this._cachedIndex,i=t[n],r=t[n-1];e:{t:{let o;n:{i:if(!(e<i)){for(let a=n+2;;){if(i===void 0){if(e<r)break i;return n=t.length,this._cachedIndex=n,this.copySampleValue_(n-1)}if(n===a)break;if(r=i,i=t[++n],e<i)break t}o=t.length;break n}if(!(e>=r)){let a=t[1];e<a&&(n=2,r=a);for(let c=n-2;;){if(r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(n===c)break;if(i=r,r=t[--n-1],e>=r)break t}o=n,n=0;break n}break e}for(;n<o;){let a=n+o>>>1;e<t[a]?o=a:n=a+1}if(i=t[n],r=t[n-1],r===void 0)return this._cachedIndex=0,this.copySampleValue_(0);if(i===void 0)return n=t.length,this._cachedIndex=n,this.copySampleValue_(n-1)}this._cachedIndex=n,this.intervalChanged_(n,r,i)}return this.interpolate_(n,r,e,i)}getSettings_(){return this.settings||this.DefaultSettings_}copySampleValue_(e){let t=this.resultBuffer,n=this.sampleValues,i=this.valueSize,r=e*i;for(let o=0;o!==i;++o)t[o]=n[r+o];return t}interpolate_(){throw new Error("call to abstract method")}intervalChanged_(){}},Ro=class extends $n{constructor(e,t,n,i){super(e,t,n,i),this._weightPrev=-0,this._offsetPrev=-0,this._weightNext=-0,this._offsetNext=-0,this.DefaultSettings_={endingStart:Ii,endingEnd:Ii}}intervalChanged_(e,t,n){let i=this.parameterPositions,r=e-2,o=e+1,a=i[r],c=i[o];if(a===void 0)switch(this.getSettings_().endingStart){case Li:r=e,a=2*t-n;break;case sr:r=i.length-2,a=t+i[r]-i[r+1];break;default:r=e,a=n}if(c===void 0)switch(this.getSettings_().endingEnd){case Li:o=e,c=2*n-t;break;case sr:o=1,c=n+i[1]-i[0];break;default:o=e-1,c=t}let l=(n-t)*.5,d=this.valueSize;this._weightPrev=l/(t-a),this._weightNext=l/(c-n),this._offsetPrev=r*d,this._offsetNext=o*d}interpolate_(e,t,n,i){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=e*a,l=c-a,d=this._offsetPrev,u=this._offsetNext,h=this._weightPrev,p=this._weightNext,g=(n-t)/(i-t),_=g*g,m=_*g,f=-h*m+2*h*_-h*g,T=(1+h)*m+(-1.5-2*h)*_+(-.5+h)*g+1,S=(-1-p)*m+(1.5+p)*_+.5*g,v=p*m-p*_;for(let w=0;w!==a;++w)r[w]=f*o[d+w]+T*o[l+w]+S*o[c+w]+v*o[u+w];return r}},Mr=class extends $n{constructor(e,t,n,i){super(e,t,n,i)}interpolate_(e,t,n,i){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=e*a,l=c-a,d=(n-t)/(i-t),u=1-d;for(let h=0;h!==a;++h)r[h]=o[l+h]*u+o[c+h]*d;return r}},Co=class extends $n{constructor(e,t,n,i){super(e,t,n,i)}interpolate_(e){return this.copySampleValue_(e-1)}},Kt=class{constructor(e,t,n,i){if(e===void 0)throw new Error("THREE.KeyframeTrack: track name is undefined");if(t===void 0||t.length===0)throw new Error("THREE.KeyframeTrack: no keyframes in track named "+e);this.name=e,this.times=po(t,this.TimeBufferType),this.values=po(n,this.ValueBufferType),this.setInterpolation(i||this.DefaultInterpolation)}static toJSON(e){let t=e.constructor,n;if(t.toJSON!==this.toJSON)n=t.toJSON(e);else{n={name:e.name,times:po(e.times,Array),values:po(e.values,Array)};let i=e.getInterpolation();i!==e.DefaultInterpolation&&(n.interpolation=i)}return n.type=e.ValueTypeName,n}InterpolantFactoryMethodDiscrete(e){return new Co(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodLinear(e){return new Mr(this.times,this.values,this.getValueSize(),e)}InterpolantFactoryMethodSmooth(e){return new Ro(this.times,this.values,this.getValueSize(),e)}setInterpolation(e){let t;switch(e){case Ui:t=this.InterpolantFactoryMethodDiscrete;break;case Fi:t=this.InterpolantFactoryMethodLinear;break;case mo:t=this.InterpolantFactoryMethodSmooth;break}if(t===void 0){let n="unsupported interpolation for "+this.ValueTypeName+" keyframe track named "+this.name;if(this.createInterpolant===void 0)if(e!==this.DefaultInterpolation)this.setInterpolation(this.DefaultInterpolation);else throw new Error(n);return console.warn("THREE.KeyframeTrack:",n),this}return this.createInterpolant=t,this}getInterpolation(){switch(this.createInterpolant){case this.InterpolantFactoryMethodDiscrete:return Ui;case this.InterpolantFactoryMethodLinear:return Fi;case this.InterpolantFactoryMethodSmooth:return mo}}getValueSize(){return this.values.length/this.times.length}shift(e){if(e!==0){let t=this.times;for(let n=0,i=t.length;n!==i;++n)t[n]+=e}return this}scale(e){if(e!==1){let t=this.times;for(let n=0,i=t.length;n!==i;++n)t[n]*=e}return this}trim(e,t){let n=this.times,i=n.length,r=0,o=i-1;for(;r!==i&&n[r]<e;)++r;for(;o!==-1&&n[o]>t;)--o;if(++o,r!==0||o!==i){r>=o&&(o=Math.max(o,1),r=o-1);let a=this.getValueSize();this.times=n.slice(r,o),this.values=this.values.slice(r*a,o*a)}return this}validate(){let e=!0,t=this.getValueSize();t-Math.floor(t)!==0&&(console.error("THREE.KeyframeTrack: Invalid value size in track.",this),e=!1);let n=this.times,i=this.values,r=n.length;r===0&&(console.error("THREE.KeyframeTrack: Track is empty.",this),e=!1);let o=null;for(let a=0;a!==r;a++){let c=n[a];if(typeof c=="number"&&isNaN(c)){console.error("THREE.KeyframeTrack: Time is not a valid number.",this,a,c),e=!1;break}if(o!==null&&o>c){console.error("THREE.KeyframeTrack: Out of order keys.",this,a,c,o),e=!1;break}o=c}if(i!==void 0&&Ef(i))for(let a=0,c=i.length;a!==c;++a){let l=i[a];if(isNaN(l)){console.error("THREE.KeyframeTrack: Value is not a valid number.",this,a,l),e=!1;break}}return e}optimize(){let e=this.times.slice(),t=this.values.slice(),n=this.getValueSize(),i=this.getInterpolation()===mo,r=e.length-1,o=1;for(let a=1;a<r;++a){let c=!1,l=e[a],d=e[a+1];if(l!==d&&(a!==1||l!==e[0]))if(i)c=!0;else{let u=a*n,h=u-n,p=u+n;for(let g=0;g!==n;++g){let _=t[u+g];if(_!==t[h+g]||_!==t[p+g]){c=!0;break}}}if(c){if(a!==o){e[o]=e[a];let u=a*n,h=o*n;for(let p=0;p!==n;++p)t[h+p]=t[u+p]}++o}}if(r>0){e[o]=e[r];for(let a=r*n,c=o*n,l=0;l!==n;++l)t[c+l]=t[a+l];++o}return o!==e.length?(this.times=e.slice(0,o),this.values=t.slice(0,o*n)):(this.times=e,this.values=t),this}clone(){let e=this.times.slice(),t=this.values.slice(),n=this.constructor,i=new n(this.name,e,t);return i.createInterpolant=this.createInterpolant,i}};Kt.prototype.ValueTypeName="";Kt.prototype.TimeBufferType=Float32Array;Kt.prototype.ValueBufferType=Float32Array;Kt.prototype.DefaultInterpolation=Fi;var Qn=class extends Kt{constructor(e,t,n){super(e,t,n)}};Qn.prototype.ValueTypeName="bool";Qn.prototype.ValueBufferType=Array;Qn.prototype.DefaultInterpolation=Ui;Qn.prototype.InterpolantFactoryMethodLinear=void 0;Qn.prototype.InterpolantFactoryMethodSmooth=void 0;var Sr=class extends Kt{constructor(e,t,n,i){super(e,t,n,i)}};Sr.prototype.ValueTypeName="color";var On=class extends Kt{constructor(e,t,n,i){super(e,t,n,i)}};On.prototype.ValueTypeName="number";var Po=class extends $n{constructor(e,t,n,i){super(e,t,n,i)}interpolate_(e,t,n,i){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=(n-t)/(i-t),l=e*a;for(let d=l+a;l!==d;l+=4)qe.slerpFlat(r,0,o,l-a,o,l,c);return r}},jt=class extends Kt{constructor(e,t,n,i){super(e,t,n,i)}InterpolantFactoryMethodLinear(e){return new Po(this.times,this.values,this.getValueSize(),e)}};jt.prototype.ValueTypeName="quaternion";jt.prototype.InterpolantFactoryMethodSmooth=void 0;var ei=class extends Kt{constructor(e,t,n){super(e,t,n)}};ei.prototype.ValueTypeName="string";ei.prototype.ValueBufferType=Array;ei.prototype.DefaultInterpolation=Ui;ei.prototype.InterpolantFactoryMethodLinear=void 0;ei.prototype.InterpolantFactoryMethodSmooth=void 0;var Jt=class extends Kt{constructor(e,t,n,i){super(e,t,n,i)}};Jt.prototype.ValueTypeName="vector";var fn=class{constructor(e="",t=-1,n=[],i=Ca){this.name=e,this.tracks=n,this.duration=t,this.blendMode=i,this.uuid=Sn(),this.userData={},this.duration<0&&this.resetDuration()}static parse(e){let t=[],n=e.tracks,i=1/(e.fps||1);for(let o=0,a=n.length;o!==a;++o)t.push(Af(n[o]).scale(i));let r=new this(e.name,e.duration,t,e.blendMode);return r.uuid=e.uuid,r.userData=JSON.parse(e.userData||"{}"),r}static toJSON(e){let t=[],n=e.tracks,i={name:e.name,duration:e.duration,tracks:t,uuid:e.uuid,blendMode:e.blendMode,userData:JSON.stringify(e.userData)};for(let r=0,o=n.length;r!==o;++r)t.push(Kt.toJSON(n[r]));return i}static CreateFromMorphTargetSequence(e,t,n,i){let r=t.length,o=[];for(let a=0;a<r;a++){let c=[],l=[];c.push((a+r-1)%r,a,(a+1)%r),l.push(0,1,0);let d=Tf(c);c=Ud(c,1,d),l=Ud(l,1,d),!i&&c[0]===0&&(c.push(r),l.push(l[0])),o.push(new On(".morphTargetInfluences["+t[a].name+"]",c,l).scale(1/n))}return new this(e,-1,o)}static findByName(e,t){let n=e;if(!Array.isArray(e)){let i=e;n=i.geometry&&i.geometry.animations||i.animations}for(let i=0;i<n.length;i++)if(n[i].name===t)return n[i];return null}static CreateClipsFromMorphTargetSequences(e,t,n){let i={},r=/^([\w-]*?)([\d]+)$/;for(let a=0,c=e.length;a<c;a++){let l=e[a],d=l.name.match(r);if(d&&d.length>1){let u=d[1],h=i[u];h||(i[u]=h=[]),h.push(l)}}let o=[];for(let a in i)o.push(this.CreateFromMorphTargetSequence(a,i[a],t,n));return o}static parseAnimation(e,t){if(console.warn("THREE.AnimationClip: parseAnimation() is deprecated and will be removed with r185"),!e)return console.error("THREE.AnimationClip: No animation in JSONLoader data."),null;let n=function(u,h,p,g,_){if(p.length!==0){let m=[],f=[];Iu(p,m,f,g),m.length!==0&&_.push(new u(h,m,f))}},i=[],r=e.name||"default",o=e.fps||30,a=e.blendMode,c=e.length||-1,l=e.hierarchy||[];for(let u=0;u<l.length;u++){let h=l[u].keys;if(!(!h||h.length===0))if(h[0].morphTargets){let p={},g;for(g=0;g<h.length;g++)if(h[g].morphTargets)for(let _=0;_<h[g].morphTargets.length;_++)p[h[g].morphTargets[_]]=-1;for(let _ in p){let m=[],f=[];for(let T=0;T!==h[g].morphTargets.length;++T){let S=h[g];m.push(S.time),f.push(S.morphTarget===_?1:0)}i.push(new On(".morphTargetInfluence["+_+"]",m,f))}c=p.length*o}else{let p=".bones["+t[u].name+"]";n(Jt,p+".position",h,"pos",i),n(jt,p+".quaternion",h,"rot",i),n(Jt,p+".scale",h,"scl",i)}}return i.length===0?null:new this(r,c,i,a)}resetDuration(){let e=this.tracks,t=0;for(let n=0,i=e.length;n!==i;++n){let r=this.tracks[n];t=Math.max(t,r.times[r.times.length-1])}return this.duration=t,this}trim(){for(let e=0;e<this.tracks.length;e++)this.tracks[e].trim(0,this.duration);return this}validate(){let e=!0;for(let t=0;t<this.tracks.length;t++)e=e&&this.tracks[t].validate();return e}optimize(){for(let e=0;e<this.tracks.length;e++)this.tracks[e].optimize();return this}clone(){let e=[];for(let n=0;n<this.tracks.length;n++)e.push(this.tracks[n].clone());let t=new this.constructor(this.name,this.duration,e,this.blendMode);return t.userData=JSON.parse(JSON.stringify(this.userData)),t}toJSON(){return this.constructor.toJSON(this)}};function wf(s){switch(s.toLowerCase()){case"scalar":case"double":case"float":case"number":case"integer":return On;case"vector":case"vector2":case"vector3":case"vector4":return Jt;case"color":return Sr;case"quaternion":return jt;case"bool":case"boolean":return Qn;case"string":return ei}throw new Error("THREE.KeyframeTrack: Unsupported typeName: "+s)}function Af(s){if(s.type===void 0)throw new Error("THREE.KeyframeTrack: track type undefined, can not parse");let e=wf(s.type);if(s.times===void 0){let t=[],n=[];Iu(s.keys,t,n,"value"),s.times=t,s.values=n}return e.parse!==void 0?e.parse(s):new e(s.name,s.times,s.values,s.interpolation)}var Nn={enabled:!1,files:{},add:function(s,e){this.enabled!==!1&&(this.files[s]=e)},get:function(s){if(this.enabled!==!1)return this.files[s]},remove:function(s){delete this.files[s]},clear:function(){this.files={}}},Io=class{constructor(e,t,n){let i=this,r=!1,o=0,a=0,c,l=[];this.onStart=void 0,this.onLoad=e,this.onProgress=t,this.onError=n,this.abortController=new AbortController,this.itemStart=function(d){a++,r===!1&&i.onStart!==void 0&&i.onStart(d,o,a),r=!0},this.itemEnd=function(d){o++,i.onProgress!==void 0&&i.onProgress(d,o,a),o===a&&(r=!1,i.onLoad!==void 0&&i.onLoad())},this.itemError=function(d){i.onError!==void 0&&i.onError(d)},this.resolveURL=function(d){return c?c(d):d},this.setURLModifier=function(d){return c=d,this},this.addHandler=function(d,u){return l.push(d,u),this},this.removeHandler=function(d){let u=l.indexOf(d);return u!==-1&&l.splice(u,2),this},this.getHandler=function(d){for(let u=0,h=l.length;u<h;u+=2){let p=l[u],g=l[u+1];if(p.global&&(p.lastIndex=0),p.test(d))return g}return null},this.abort=function(){return this.abortController.abort(),this.abortController=new AbortController,this}}},Lu=new Io,Bn=class{constructor(e){this.manager=e!==void 0?e:Lu,this.crossOrigin="anonymous",this.withCredentials=!1,this.path="",this.resourcePath="",this.requestHeader={}}load(){}loadAsync(e,t){let n=this;return new Promise(function(i,r){n.load(e,i,t,r)})}parse(){}setCrossOrigin(e){return this.crossOrigin=e,this}setWithCredentials(e){return this.withCredentials=e,this}setPath(e){return this.path=e,this}setResourcePath(e){return this.resourcePath=e,this}setRequestHeader(e){return this.requestHeader=e,this}abort(){return this}};Bn.DEFAULT_MATERIAL_NAME="__DEFAULT";var Yn={},Sc=class extends Error{constructor(e,t){super(e),this.response=t}},Ls=class extends Bn{constructor(e){super(e),this.mimeType="",this.responseType="",this._abortController=new AbortController}load(e,t,n,i){e===void 0&&(e=""),this.path!==void 0&&(e=this.path+e),e=this.manager.resolveURL(e);let r=Nn.get(`file:${e}`);if(r!==void 0)return this.manager.itemStart(e),setTimeout(()=>{t&&t(r),this.manager.itemEnd(e)},0),r;if(Yn[e]!==void 0){Yn[e].push({onLoad:t,onProgress:n,onError:i});return}Yn[e]=[],Yn[e].push({onLoad:t,onProgress:n,onError:i});let o=new Request(e,{headers:new Headers(this.requestHeader),credentials:this.withCredentials?"include":"same-origin",signal:typeof AbortSignal.any=="function"?AbortSignal.any([this._abortController.signal,this.manager.abortController.signal]):this._abortController.signal}),a=this.mimeType,c=this.responseType;fetch(o).then(l=>{if(l.status===200||l.status===0){if(l.status===0&&console.warn("THREE.FileLoader: HTTP Status 0 received."),typeof ReadableStream>"u"||l.body===void 0||l.body.getReader===void 0)return l;let d=Yn[e],u=l.body.getReader(),h=l.headers.get("X-File-Size")||l.headers.get("Content-Length"),p=h?parseInt(h):0,g=p!==0,_=0,m=new ReadableStream({start(f){T();function T(){u.read().then(({done:S,value:v})=>{if(S)f.close();else{_+=v.byteLength;let w=new ProgressEvent("progress",{lengthComputable:g,loaded:_,total:p});for(let A=0,L=d.length;A<L;A++){let D=d[A];D.onProgress&&D.onProgress(w)}f.enqueue(v),T()}},S=>{f.error(S)})}}});return new Response(m)}else throw new Sc(`fetch for "${l.url}" responded with ${l.status}: ${l.statusText}`,l)}).then(l=>{switch(c){case"arraybuffer":return l.arrayBuffer();case"blob":return l.blob();case"document":return l.text().then(d=>new DOMParser().parseFromString(d,a));case"json":return l.json();default:if(a==="")return l.text();{let u=/charset="?([^;"\s]*)"?/i.exec(a),h=u&&u[1]?u[1].toLowerCase():void 0,p=new TextDecoder(h);return l.arrayBuffer().then(g=>p.decode(g))}}}).then(l=>{Nn.add(`file:${e}`,l);let d=Yn[e];delete Yn[e];for(let u=0,h=d.length;u<h;u++){let p=d[u];p.onLoad&&p.onLoad(l)}}).catch(l=>{let d=Yn[e];if(d===void 0)throw this.manager.itemError(e),l;delete Yn[e];for(let u=0,h=d.length;u<h;u++){let p=d[u];p.onError&&p.onError(l)}this.manager.itemError(e)}).finally(()=>{this.manager.itemEnd(e)}),this.manager.itemStart(e)}setResponseType(e){return this.responseType=e,this}setMimeType(e){return this.mimeType=e,this}abort(){return this._abortController.abort(),this._abortController=new AbortController,this}};var _s=new WeakMap,Lo=class extends Bn{constructor(e){super(e)}load(e,t,n,i){this.path!==void 0&&(e=this.path+e),e=this.manager.resolveURL(e);let r=this,o=Nn.get(`image:${e}`);if(o!==void 0){if(o.complete===!0)r.manager.itemStart(e),setTimeout(function(){t&&t(o),r.manager.itemEnd(e)},0);else{let u=_s.get(o);u===void 0&&(u=[],_s.set(o,u)),u.push({onLoad:t,onError:i})}return o}let a=bs("img");function c(){d(),t&&t(this);let u=_s.get(this)||[];for(let h=0;h<u.length;h++){let p=u[h];p.onLoad&&p.onLoad(this)}_s.delete(this),r.manager.itemEnd(e)}function l(u){d(),i&&i(u),Nn.remove(`image:${e}`);let h=_s.get(this)||[];for(let p=0;p<h.length;p++){let g=h[p];g.onError&&g.onError(u)}_s.delete(this),r.manager.itemError(e),r.manager.itemEnd(e)}function d(){a.removeEventListener("load",c,!1),a.removeEventListener("error",l,!1)}return a.addEventListener("load",c,!1),a.addEventListener("error",l,!1),e.slice(0,5)!=="data:"&&this.crossOrigin!==void 0&&(a.crossOrigin=this.crossOrigin),Nn.add(`image:${e}`,a),r.manager.itemStart(e),a.src=e,a}};var Er=class extends Bn{constructor(e){super(e)}load(e,t,n,i){let r=new Tt,o=new Lo(this.manager);return o.setCrossOrigin(this.crossOrigin),o.setPath(this.path),o.load(e,function(a){r.image=a,r.needsUpdate=!0,t!==void 0&&t(r)},n,i),r}},Hi=class extends mt{constructor(e,t=1){super(),this.isLight=!0,this.type="Light",this.color=new Be(e),this.intensity=t}dispose(){}copy(e,t){return super.copy(e,t),this.color.copy(e.color),this.intensity=e.intensity,this}toJSON(e){let t=super.toJSON(e);return t.object.color=this.color.getHex(),t.object.intensity=this.intensity,this.groundColor!==void 0&&(t.object.groundColor=this.groundColor.getHex()),this.distance!==void 0&&(t.object.distance=this.distance),this.angle!==void 0&&(t.object.angle=this.angle),this.decay!==void 0&&(t.object.decay=this.decay),this.penumbra!==void 0&&(t.object.penumbra=this.penumbra),this.shadow!==void 0&&(t.object.shadow=this.shadow.toJSON()),this.target!==void 0&&(t.object.target=this.target.uuid),t}},Vi=class extends Hi{constructor(e,t,n){super(e,n),this.isHemisphereLight=!0,this.type="HemisphereLight",this.position.copy(mt.DEFAULT_UP),this.updateMatrix(),this.groundColor=new Be(t)}copy(e,t){return super.copy(e,t),this.groundColor.copy(e.groundColor),this}},_c=new Ve,Fd=new I,Od=new I,Tr=class{constructor(e){this.camera=e,this.intensity=1,this.bias=0,this.normalBias=0,this.radius=1,this.blurSamples=8,this.mapSize=new Fe(512,512),this.mapType=Cn,this.map=null,this.mapPass=null,this.matrix=new Ve,this.autoUpdate=!0,this.needsUpdate=!1,this._frustum=new Rs,this._frameExtents=new Fe(1,1),this._viewportCount=1,this._viewports=[new et(0,0,1,1)]}getViewportCount(){return this._viewportCount}getFrustum(){return this._frustum}updateMatrices(e){let t=this.camera,n=this.matrix;Fd.setFromMatrixPosition(e.matrixWorld),t.position.copy(Fd),Od.setFromMatrixPosition(e.target.matrixWorld),t.lookAt(Od),t.updateMatrixWorld(),_c.multiplyMatrices(t.projectionMatrix,t.matrixWorldInverse),this._frustum.setFromProjectionMatrix(_c,t.coordinateSystem,t.reversedDepth),t.reversedDepth?n.set(.5,0,0,.5,0,.5,0,.5,0,0,1,0,0,0,0,1):n.set(.5,0,0,.5,0,.5,0,.5,0,0,.5,.5,0,0,0,1),n.multiply(_c)}getViewport(e){return this._viewports[e]}getFrameExtents(){return this._frameExtents}dispose(){this.map&&this.map.dispose(),this.mapPass&&this.mapPass.dispose()}copy(e){return this.camera=e.camera.clone(),this.intensity=e.intensity,this.bias=e.bias,this.radius=e.radius,this.autoUpdate=e.autoUpdate,this.needsUpdate=e.needsUpdate,this.normalBias=e.normalBias,this.blurSamples=e.blurSamples,this.mapSize.copy(e.mapSize),this}clone(){return new this.constructor().copy(this)}toJSON(){let e={};return this.intensity!==1&&(e.intensity=this.intensity),this.bias!==0&&(e.bias=this.bias),this.normalBias!==0&&(e.normalBias=this.normalBias),this.radius!==1&&(e.radius=this.radius),(this.mapSize.x!==512||this.mapSize.y!==512)&&(e.mapSize=this.mapSize.toArray()),e.camera=this.camera.toJSON(!1).object,delete e.camera.matrix,e}},Ec=class extends Tr{constructor(){super(new Et(50,1,.5,500)),this.isSpotLightShadow=!0,this.focus=1,this.aspect=1}updateMatrices(e){let t=this.camera,n=Oi*2*e.angle*this.focus,i=this.mapSize.width/this.mapSize.height*this.aspect,r=e.distance||t.far;(n!==t.fov||i!==t.aspect||r!==t.far)&&(t.fov=n,t.aspect=i,t.far=r,t.updateProjectionMatrix()),super.updateMatrices(e)}copy(e){return super.copy(e),this.focus=e.focus,this}},wr=class extends Hi{constructor(e,t,n=0,i=Math.PI/3,r=0,o=2){super(e,t),this.isSpotLight=!0,this.type="SpotLight",this.position.copy(mt.DEFAULT_UP),this.updateMatrix(),this.target=new mt,this.distance=n,this.angle=i,this.penumbra=r,this.decay=o,this.map=null,this.shadow=new Ec}get power(){return this.intensity*Math.PI}set power(e){this.intensity=e/Math.PI}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.angle=e.angle,this.penumbra=e.penumbra,this.decay=e.decay,this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}},Bd=new Ve,tr=new I,xc=new I,Tc=class extends Tr{constructor(){super(new Et(90,1,.5,500)),this.isPointLightShadow=!0,this._frameExtents=new Fe(4,2),this._viewportCount=6,this._viewports=[new et(2,1,1,1),new et(0,1,1,1),new et(3,1,1,1),new et(1,1,1,1),new et(3,0,1,1),new et(1,0,1,1)],this._cubeDirections=[new I(1,0,0),new I(-1,0,0),new I(0,0,1),new I(0,0,-1),new I(0,1,0),new I(0,-1,0)],this._cubeUps=[new I(0,1,0),new I(0,1,0),new I(0,1,0),new I(0,1,0),new I(0,0,1),new I(0,0,-1)]}updateMatrices(e,t=0){let n=this.camera,i=this.matrix,r=e.distance||n.far;r!==n.far&&(n.far=r,n.updateProjectionMatrix()),tr.setFromMatrixPosition(e.matrixWorld),n.position.copy(tr),xc.copy(n.position),xc.add(this._cubeDirections[t]),n.up.copy(this._cubeUps[t]),n.lookAt(xc),n.updateMatrixWorld(),i.makeTranslation(-tr.x,-tr.y,-tr.z),Bd.multiplyMatrices(n.projectionMatrix,n.matrixWorldInverse),this._frustum.setFromProjectionMatrix(Bd,n.coordinateSystem,n.reversedDepth)}},Ar=class extends Hi{constructor(e,t,n=0,i=2){super(e,t),this.isPointLight=!0,this.type="PointLight",this.distance=n,this.decay=i,this.shadow=new Tc}get power(){return this.intensity*4*Math.PI}set power(e){this.intensity=e/(4*Math.PI)}dispose(){this.shadow.dispose()}copy(e,t){return super.copy(e,t),this.distance=e.distance,this.decay=e.decay,this.shadow=e.shadow.clone(),this}},Gi=class extends dr{constructor(e=-1,t=1,n=1,i=-1,r=.1,o=2e3){super(),this.isOrthographicCamera=!0,this.type="OrthographicCamera",this.zoom=1,this.view=null,this.left=e,this.right=t,this.top=n,this.bottom=i,this.near=r,this.far=o,this.updateProjectionMatrix()}copy(e,t){return super.copy(e,t),this.left=e.left,this.right=e.right,this.top=e.top,this.bottom=e.bottom,this.near=e.near,this.far=e.far,this.zoom=e.zoom,this.view=e.view===null?null:Object.assign({},e.view),this}setViewOffset(e,t,n,i,r,o){this.view===null&&(this.view={enabled:!0,fullWidth:1,fullHeight:1,offsetX:0,offsetY:0,width:1,height:1}),this.view.enabled=!0,this.view.fullWidth=e,this.view.fullHeight=t,this.view.offsetX=n,this.view.offsetY=i,this.view.width=r,this.view.height=o,this.updateProjectionMatrix()}clearViewOffset(){this.view!==null&&(this.view.enabled=!1),this.updateProjectionMatrix()}updateProjectionMatrix(){let e=(this.right-this.left)/(2*this.zoom),t=(this.top-this.bottom)/(2*this.zoom),n=(this.right+this.left)/2,i=(this.top+this.bottom)/2,r=n-e,o=n+e,a=i+t,c=i-t;if(this.view!==null&&this.view.enabled){let l=(this.right-this.left)/this.view.fullWidth/this.zoom,d=(this.top-this.bottom)/this.view.fullHeight/this.zoom;r+=l*this.view.offsetX,o=r+l*this.view.width,a-=d*this.view.offsetY,c=a-d*this.view.height}this.projectionMatrix.makeOrthographic(r,o,a,c,this.near,this.far,this.coordinateSystem,this.reversedDepth),this.projectionMatrixInverse.copy(this.projectionMatrix).invert()}toJSON(e){let t=super.toJSON(e);return t.object.zoom=this.zoom,t.object.left=this.left,t.object.right=this.right,t.object.top=this.top,t.object.bottom=this.bottom,t.object.near=this.near,t.object.far=this.far,this.view!==null&&(t.object.view=Object.assign({},this.view)),t}},wc=class extends Tr{constructor(){super(new Gi(-5,5,5,-5,.5,500)),this.isDirectionalLightShadow=!0}},pn=class extends Hi{constructor(e,t){super(e,t),this.isDirectionalLight=!0,this.type="DirectionalLight",this.position.copy(mt.DEFAULT_UP),this.updateMatrix(),this.target=new mt,this.shadow=new wc}dispose(){this.shadow.dispose()}copy(e){return super.copy(e),this.target=e.target.clone(),this.shadow=e.shadow.clone(),this}};var ti=class{static extractUrlBase(e){let t=e.lastIndexOf("/");return t===-1?"./":e.slice(0,t+1)}static resolveURL(e,t){return typeof e!="string"||e===""?"":(/^https?:\/\//i.test(t)&&/^\//.test(e)&&(t=t.replace(/(^https?:\/\/[^\/]+).*/i,"$1")),/^(https?:)?\/\//i.test(e)||/^data:.*,.*$/i.test(e)||/^blob:.*$/i.test(e)?e:t+e)}};var yc=new WeakMap,Rr=class extends Bn{constructor(e){super(e),this.isImageBitmapLoader=!0,typeof createImageBitmap>"u"&&console.warn("THREE.ImageBitmapLoader: createImageBitmap() not supported."),typeof fetch>"u"&&console.warn("THREE.ImageBitmapLoader: fetch() not supported."),this.options={premultiplyAlpha:"none"},this._abortController=new AbortController}setOptions(e){return this.options=e,this}load(e,t,n,i){e===void 0&&(e=""),this.path!==void 0&&(e=this.path+e),e=this.manager.resolveURL(e);let r=this,o=Nn.get(`image-bitmap:${e}`);if(o!==void 0){if(r.manager.itemStart(e),o.then){o.then(l=>{if(yc.has(o)===!0)i&&i(yc.get(o)),r.manager.itemError(e),r.manager.itemEnd(e);else return t&&t(l),r.manager.itemEnd(e),l});return}return setTimeout(function(){t&&t(o),r.manager.itemEnd(e)},0),o}let a={};a.credentials=this.crossOrigin==="anonymous"?"same-origin":"include",a.headers=this.requestHeader,a.signal=typeof AbortSignal.any=="function"?AbortSignal.any([this._abortController.signal,this.manager.abortController.signal]):this._abortController.signal;let c=fetch(e,a).then(function(l){return l.blob()}).then(function(l){return createImageBitmap(l,Object.assign(r.options,{colorSpaceConversion:"none"}))}).then(function(l){return Nn.add(`image-bitmap:${e}`,l),t&&t(l),r.manager.itemEnd(e),l}).catch(function(l){i&&i(l),yc.set(c,l),Nn.remove(`image-bitmap:${e}`),r.manager.itemError(e),r.manager.itemEnd(e)});Nn.add(`image-bitmap:${e}`,c),r.manager.itemStart(e)}abort(){return this._abortController.abort(),this._abortController=new AbortController,this}};var Do=class extends Et{constructor(e=[]){super(),this.isArrayCamera=!0,this.isMultiViewCamera=!1,this.cameras=e}};var No=class{constructor(e,t,n){this.binding=e,this.valueSize=n;let i,r,o;switch(t){case"quaternion":i=this._slerp,r=this._slerpAdditive,o=this._setAdditiveIdentityQuaternion,this.buffer=new Float64Array(n*6),this._workIndex=5;break;case"string":case"bool":i=this._select,r=this._select,o=this._setAdditiveIdentityOther,this.buffer=new Array(n*5);break;default:i=this._lerp,r=this._lerpAdditive,o=this._setAdditiveIdentityNumeric,this.buffer=new Float64Array(n*5)}this._mixBufferRegion=i,this._mixBufferRegionAdditive=r,this._setIdentity=o,this._origIndex=3,this._addIndex=4,this.cumulativeWeight=0,this.cumulativeWeightAdditive=0,this.useCount=0,this.referenceCount=0}accumulate(e,t){let n=this.buffer,i=this.valueSize,r=e*i+i,o=this.cumulativeWeight;if(o===0){for(let a=0;a!==i;++a)n[r+a]=n[a];o=t}else{o+=t;let a=t/o;this._mixBufferRegion(n,r,0,a,i)}this.cumulativeWeight=o}accumulateAdditive(e){let t=this.buffer,n=this.valueSize,i=n*this._addIndex;this.cumulativeWeightAdditive===0&&this._setIdentity(),this._mixBufferRegionAdditive(t,i,0,e,n),this.cumulativeWeightAdditive+=e}apply(e){let t=this.valueSize,n=this.buffer,i=e*t+t,r=this.cumulativeWeight,o=this.cumulativeWeightAdditive,a=this.binding;if(this.cumulativeWeight=0,this.cumulativeWeightAdditive=0,r<1){let c=t*this._origIndex;this._mixBufferRegion(n,i,c,1-r,t)}o>0&&this._mixBufferRegionAdditive(n,i,this._addIndex*t,1,t);for(let c=t,l=t+t;c!==l;++c)if(n[c]!==n[c+t]){a.setValue(n,i);break}}saveOriginalState(){let e=this.binding,t=this.buffer,n=this.valueSize,i=n*this._origIndex;e.getValue(t,i);for(let r=n,o=i;r!==o;++r)t[r]=t[i+r%n];this._setIdentity(),this.cumulativeWeight=0,this.cumulativeWeightAdditive=0}restoreOriginalState(){let e=this.valueSize*3;this.binding.setValue(this.buffer,e)}_setAdditiveIdentityNumeric(){let e=this._addIndex*this.valueSize,t=e+this.valueSize;for(let n=e;n<t;n++)this.buffer[n]=0}_setAdditiveIdentityQuaternion(){this._setAdditiveIdentityNumeric(),this.buffer[this._addIndex*this.valueSize+3]=1}_setAdditiveIdentityOther(){let e=this._origIndex*this.valueSize,t=this._addIndex*this.valueSize;for(let n=0;n<this.valueSize;n++)this.buffer[t+n]=this.buffer[e+n]}_select(e,t,n,i,r){if(i>=.5)for(let o=0;o!==r;++o)e[t+o]=e[n+o]}_slerp(e,t,n,i){qe.slerpFlat(e,t,e,t,e,n,i)}_slerpAdditive(e,t,n,i,r){let o=this._workIndex*r;qe.multiplyQuaternionsFlat(e,o,e,t,e,n),qe.slerpFlat(e,t,e,t,e,o,i)}_lerp(e,t,n,i,r){let o=1-i;for(let a=0;a!==r;++a){let c=t+a;e[c]=e[c]*o+e[n+a]*i}}_lerpAdditive(e,t,n,i,r){for(let o=0;o!==r;++o){let a=t+o;e[a]=e[a]+e[n+o]*i}}},Yc="\\[\\]\\.:\\/",Rf=new RegExp("["+Yc+"]","g"),Zc="[^"+Yc+"]",Cf="[^"+Yc.replace("\\.","")+"]",Pf=/((?:WC+[\/:])*)/.source.replace("WC",Zc),If=/(WCOD+)?/.source.replace("WCOD",Cf),Lf=/(?:\.(WC+)(?:\[(.+)\])?)?/.source.replace("WC",Zc),Df=/\.(WC+)(?:\[(.+)\])?/.source.replace("WC",Zc),Nf=new RegExp("^"+Pf+If+Lf+Df+"$"),Uf=["material","materials","bones","map"],Ac=class{constructor(e,t,n){let i=n||at.parseTrackName(t);this._targetGroup=e,this._bindings=e.subscribe_(t,i)}getValue(e,t){this.bind();let n=this._targetGroup.nCachedObjects_,i=this._bindings[n];i!==void 0&&i.getValue(e,t)}setValue(e,t){let n=this._bindings;for(let i=this._targetGroup.nCachedObjects_,r=n.length;i!==r;++i)n[i].setValue(e,t)}bind(){let e=this._bindings;for(let t=this._targetGroup.nCachedObjects_,n=e.length;t!==n;++t)e[t].bind()}unbind(){let e=this._bindings;for(let t=this._targetGroup.nCachedObjects_,n=e.length;t!==n;++t)e[t].unbind()}},at=class s{constructor(e,t,n){this.path=t,this.parsedPath=n||s.parseTrackName(t),this.node=s.findNode(e,this.parsedPath.nodeName),this.rootNode=e,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}static create(e,t,n){return e&&e.isAnimationObjectGroup?new s.Composite(e,t,n):new s(e,t,n)}static sanitizeNodeName(e){return e.replace(/\s/g,"_").replace(Rf,"")}static parseTrackName(e){let t=Nf.exec(e);if(t===null)throw new Error("PropertyBinding: Cannot parse trackName: "+e);let n={nodeName:t[2],objectName:t[3],objectIndex:t[4],propertyName:t[5],propertyIndex:t[6]},i=n.nodeName&&n.nodeName.lastIndexOf(".");if(i!==void 0&&i!==-1){let r=n.nodeName.substring(i+1);Uf.indexOf(r)!==-1&&(n.nodeName=n.nodeName.substring(0,i),n.objectName=r)}if(n.propertyName===null||n.propertyName.length===0)throw new Error("PropertyBinding: can not parse propertyName from trackName: "+e);return n}static findNode(e,t){if(t===void 0||t===""||t==="."||t===-1||t===e.name||t===e.uuid)return e;if(e.skeleton){let n=e.skeleton.getBoneByName(t);if(n!==void 0)return n}if(e.children){let n=function(r){for(let o=0;o<r.length;o++){let a=r[o];if(a.name===t||a.uuid===t)return a;let c=n(a.children);if(c)return c}return null},i=n(e.children);if(i)return i}return null}_getValue_unavailable(){}_setValue_unavailable(){}_getValue_direct(e,t){e[t]=this.targetObject[this.propertyName]}_getValue_array(e,t){let n=this.resolvedProperty;for(let i=0,r=n.length;i!==r;++i)e[t++]=n[i]}_getValue_arrayElement(e,t){e[t]=this.resolvedProperty[this.propertyIndex]}_getValue_toArray(e,t){this.resolvedProperty.toArray(e,t)}_setValue_direct(e,t){this.targetObject[this.propertyName]=e[t]}_setValue_direct_setNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.needsUpdate=!0}_setValue_direct_setMatrixWorldNeedsUpdate(e,t){this.targetObject[this.propertyName]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_array(e,t){let n=this.resolvedProperty;for(let i=0,r=n.length;i!==r;++i)n[i]=e[t++]}_setValue_array_setNeedsUpdate(e,t){let n=this.resolvedProperty;for(let i=0,r=n.length;i!==r;++i)n[i]=e[t++];this.targetObject.needsUpdate=!0}_setValue_array_setMatrixWorldNeedsUpdate(e,t){let n=this.resolvedProperty;for(let i=0,r=n.length;i!==r;++i)n[i]=e[t++];this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_arrayElement(e,t){this.resolvedProperty[this.propertyIndex]=e[t]}_setValue_arrayElement_setNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.needsUpdate=!0}_setValue_arrayElement_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty[this.propertyIndex]=e[t],this.targetObject.matrixWorldNeedsUpdate=!0}_setValue_fromArray(e,t){this.resolvedProperty.fromArray(e,t)}_setValue_fromArray_setNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.needsUpdate=!0}_setValue_fromArray_setMatrixWorldNeedsUpdate(e,t){this.resolvedProperty.fromArray(e,t),this.targetObject.matrixWorldNeedsUpdate=!0}_getValue_unbound(e,t){this.bind(),this.getValue(e,t)}_setValue_unbound(e,t){this.bind(),this.setValue(e,t)}bind(){let e=this.node,t=this.parsedPath,n=t.objectName,i=t.propertyName,r=t.propertyIndex;if(e||(e=s.findNode(this.rootNode,t.nodeName),this.node=e),this.getValue=this._getValue_unavailable,this.setValue=this._setValue_unavailable,!e){console.warn("THREE.PropertyBinding: No target node found for track: "+this.path+".");return}if(n){let l=t.objectIndex;switch(n){case"materials":if(!e.material){console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);return}if(!e.material.materials){console.error("THREE.PropertyBinding: Can not bind to material.materials as node.material does not have a materials array.",this);return}e=e.material.materials;break;case"bones":if(!e.skeleton){console.error("THREE.PropertyBinding: Can not bind to bones as node does not have a skeleton.",this);return}e=e.skeleton.bones;for(let d=0;d<e.length;d++)if(e[d].name===l){l=d;break}break;case"map":if("map"in e){e=e.map;break}if(!e.material){console.error("THREE.PropertyBinding: Can not bind to material as node does not have a material.",this);return}if(!e.material.map){console.error("THREE.PropertyBinding: Can not bind to material.map as node.material does not have a map.",this);return}e=e.material.map;break;default:if(e[n]===void 0){console.error("THREE.PropertyBinding: Can not bind to objectName of node undefined.",this);return}e=e[n]}if(l!==void 0){if(e[l]===void 0){console.error("THREE.PropertyBinding: Trying to bind to objectIndex of objectName, but is undefined.",this,e);return}e=e[l]}}let o=e[i];if(o===void 0){let l=t.nodeName;console.error("THREE.PropertyBinding: Trying to update property for track: "+l+"."+i+" but it wasn't found.",e);return}let a=this.Versioning.None;this.targetObject=e,e.isMaterial===!0?a=this.Versioning.NeedsUpdate:e.isObject3D===!0&&(a=this.Versioning.MatrixWorldNeedsUpdate);let c=this.BindingType.Direct;if(r!==void 0){if(i==="morphTargetInfluences"){if(!e.geometry){console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.",this);return}if(!e.geometry.morphAttributes){console.error("THREE.PropertyBinding: Can not bind to morphTargetInfluences because node does not have a geometry.morphAttributes.",this);return}e.morphTargetDictionary[r]!==void 0&&(r=e.morphTargetDictionary[r])}c=this.BindingType.ArrayElement,this.resolvedProperty=o,this.propertyIndex=r}else o.fromArray!==void 0&&o.toArray!==void 0?(c=this.BindingType.HasFromToArray,this.resolvedProperty=o):Array.isArray(o)?(c=this.BindingType.EntireArray,this.resolvedProperty=o):this.propertyName=i;this.getValue=this.GetterByBindingType[c],this.setValue=this.SetterByBindingTypeAndVersioning[c][a]}unbind(){this.node=null,this.getValue=this._getValue_unbound,this.setValue=this._setValue_unbound}};at.Composite=Ac;at.prototype.BindingType={Direct:0,EntireArray:1,ArrayElement:2,HasFromToArray:3};at.prototype.Versioning={None:0,NeedsUpdate:1,MatrixWorldNeedsUpdate:2};at.prototype.GetterByBindingType=[at.prototype._getValue_direct,at.prototype._getValue_array,at.prototype._getValue_arrayElement,at.prototype._getValue_toArray];at.prototype.SetterByBindingTypeAndVersioning=[[at.prototype._setValue_direct,at.prototype._setValue_direct_setNeedsUpdate,at.prototype._setValue_direct_setMatrixWorldNeedsUpdate],[at.prototype._setValue_array,at.prototype._setValue_array_setNeedsUpdate,at.prototype._setValue_array_setMatrixWorldNeedsUpdate],[at.prototype._setValue_arrayElement,at.prototype._setValue_arrayElement_setNeedsUpdate,at.prototype._setValue_arrayElement_setMatrixWorldNeedsUpdate],[at.prototype._setValue_fromArray,at.prototype._setValue_fromArray_setNeedsUpdate,at.prototype._setValue_fromArray_setMatrixWorldNeedsUpdate]];var Uo=class{constructor(e,t,n=null,i=t.blendMode){this._mixer=e,this._clip=t,this._localRoot=n,this.blendMode=i;let r=t.tracks,o=r.length,a=new Array(o),c={endingStart:Ii,endingEnd:Ii};for(let l=0;l!==o;++l){let d=r[l].createInterpolant(null);a[l]=d,d.settings=c}this._interpolantSettings=c,this._interpolants=a,this._propertyBindings=new Array(o),this._cacheIndex=null,this._byClipCacheIndex=null,this._timeScaleInterpolant=null,this._weightInterpolant=null,this.loop=Ra,this._loopCount=-1,this._startTime=null,this.time=0,this.timeScale=1,this._effectiveTimeScale=1,this.weight=1,this._effectiveWeight=1,this.repetitions=1/0,this.paused=!1,this.enabled=!0,this.clampWhenFinished=!1,this.zeroSlopeAtStart=!0,this.zeroSlopeAtEnd=!0}play(){return this._mixer._activateAction(this),this}stop(){return this._mixer._deactivateAction(this),this.reset()}reset(){return this.paused=!1,this.enabled=!0,this.time=0,this._loopCount=-1,this._startTime=null,this.stopFading().stopWarping()}isRunning(){return this.enabled&&!this.paused&&this.timeScale!==0&&this._startTime===null&&this._mixer._isActiveAction(this)}isScheduled(){return this._mixer._isActiveAction(this)}startAt(e){return this._startTime=e,this}setLoop(e,t){return this.loop=e,this.repetitions=t,this}setEffectiveWeight(e){return this.weight=e,this._effectiveWeight=this.enabled?e:0,this.stopFading()}getEffectiveWeight(){return this._effectiveWeight}fadeIn(e){return this._scheduleFading(e,0,1)}fadeOut(e){return this._scheduleFading(e,1,0)}crossFadeFrom(e,t,n=!1){if(e.fadeOut(t),this.fadeIn(t),n===!0){let i=this._clip.duration,r=e._clip.duration,o=r/i,a=i/r;e.warp(1,o,t),this.warp(a,1,t)}return this}crossFadeTo(e,t,n=!1){return e.crossFadeFrom(this,t,n)}stopFading(){let e=this._weightInterpolant;return e!==null&&(this._weightInterpolant=null,this._mixer._takeBackControlInterpolant(e)),this}setEffectiveTimeScale(e){return this.timeScale=e,this._effectiveTimeScale=this.paused?0:e,this.stopWarping()}getEffectiveTimeScale(){return this._effectiveTimeScale}setDuration(e){return this.timeScale=this._clip.duration/e,this.stopWarping()}syncWith(e){return this.time=e.time,this.timeScale=e.timeScale,this.stopWarping()}halt(e){return this.warp(this._effectiveTimeScale,0,e)}warp(e,t,n){let i=this._mixer,r=i.time,o=this.timeScale,a=this._timeScaleInterpolant;a===null&&(a=i._lendControlInterpolant(),this._timeScaleInterpolant=a);let c=a.parameterPositions,l=a.sampleValues;return c[0]=r,c[1]=r+n,l[0]=e/o,l[1]=t/o,this}stopWarping(){let e=this._timeScaleInterpolant;return e!==null&&(this._timeScaleInterpolant=null,this._mixer._takeBackControlInterpolant(e)),this}getMixer(){return this._mixer}getClip(){return this._clip}getRoot(){return this._localRoot||this._mixer._root}_update(e,t,n,i){if(!this.enabled){this._updateWeight(e);return}let r=this._startTime;if(r!==null){let c=(e-r)*n;c<0||n===0?t=0:(this._startTime=null,t=n*c)}t*=this._updateTimeScale(e);let o=this._updateTime(t),a=this._updateWeight(e);if(a>0){let c=this._interpolants,l=this._propertyBindings;switch(this.blendMode){case gu:for(let d=0,u=c.length;d!==u;++d)c[d].evaluate(o),l[d].accumulateAdditive(a);break;case Ca:default:for(let d=0,u=c.length;d!==u;++d)c[d].evaluate(o),l[d].accumulate(i,a)}}}_updateWeight(e){let t=0;if(this.enabled){t=this.weight;let n=this._weightInterpolant;if(n!==null){let i=n.evaluate(e)[0];t*=i,e>n.parameterPositions[1]&&(this.stopFading(),i===0&&(this.enabled=!1))}}return this._effectiveWeight=t,t}_updateTimeScale(e){let t=0;if(!this.paused){t=this.timeScale;let n=this._timeScaleInterpolant;if(n!==null){let i=n.evaluate(e)[0];t*=i,e>n.parameterPositions[1]&&(this.stopWarping(),t===0?this.paused=!0:this.timeScale=t)}}return this._effectiveTimeScale=t,t}_updateTime(e){let t=this._clip.duration,n=this.loop,i=this.time+e,r=this._loopCount,o=n===mu;if(e===0)return r===-1?i:o&&(r&1)===1?t-i:i;if(n===qi){r===-1&&(this._loopCount=0,this._setEndings(!0,!0,!1));e:{if(i>=t)i=t;else if(i<0)i=0;else{this.time=i;break e}this.clampWhenFinished?this.paused=!0:this.enabled=!1,this.time=i,this._mixer.dispatchEvent({type:"finished",action:this,direction:e<0?-1:1})}}else{if(r===-1&&(e>=0?(r=0,this._setEndings(!0,this.repetitions===0,o)):this._setEndings(this.repetitions===0,!0,o)),i>=t||i<0){let a=Math.floor(i/t);i-=t*a,r+=Math.abs(a);let c=this.repetitions-r;if(c<=0)this.clampWhenFinished?this.paused=!0:this.enabled=!1,i=e>0?t:0,this.time=i,this._mixer.dispatchEvent({type:"finished",action:this,direction:e>0?1:-1});else{if(c===1){let l=e<0;this._setEndings(l,!l,o)}else this._setEndings(!1,!1,o);this._loopCount=r,this.time=i,this._mixer.dispatchEvent({type:"loop",action:this,loopDelta:a})}}else this.time=i;if(o&&(r&1)===1)return t-i}return i}_setEndings(e,t,n){let i=this._interpolantSettings;n?(i.endingStart=Li,i.endingEnd=Li):(e?i.endingStart=this.zeroSlopeAtStart?Li:Ii:i.endingStart=sr,t?i.endingEnd=this.zeroSlopeAtEnd?Li:Ii:i.endingEnd=sr)}_scheduleFading(e,t,n){let i=this._mixer,r=i.time,o=this._weightInterpolant;o===null&&(o=i._lendControlInterpolant(),this._weightInterpolant=o);let a=o.parameterPositions,c=o.sampleValues;return a[0]=r,c[0]=t,a[1]=r+e,c[1]=n,this}},Ff=new Float32Array(1),_i=class extends Tn{constructor(e){super(),this._root=e,this._initMemoryManager(),this._accuIndex=0,this.time=0,this.timeScale=1}_bindAction(e,t){let n=e._localRoot||this._root,i=e._clip.tracks,r=i.length,o=e._propertyBindings,a=e._interpolants,c=n.uuid,l=this._bindingsByRootAndName,d=l[c];d===void 0&&(d={},l[c]=d);for(let u=0;u!==r;++u){let h=i[u],p=h.name,g=d[p];if(g!==void 0)++g.referenceCount,o[u]=g;else{if(g=o[u],g!==void 0){g._cacheIndex===null&&(++g.referenceCount,this._addInactiveBinding(g,c,p));continue}let _=t&&t._propertyBindings[u].binding.parsedPath;g=new No(at.create(n,p,_),h.ValueTypeName,h.getValueSize()),++g.referenceCount,this._addInactiveBinding(g,c,p),o[u]=g}a[u].resultBuffer=g.buffer}}_activateAction(e){if(!this._isActiveAction(e)){if(e._cacheIndex===null){let n=(e._localRoot||this._root).uuid,i=e._clip.uuid,r=this._actionsByClip[i];this._bindAction(e,r&&r.knownActions[0]),this._addInactiveAction(e,i,n)}let t=e._propertyBindings;for(let n=0,i=t.length;n!==i;++n){let r=t[n];r.useCount++===0&&(this._lendBinding(r),r.saveOriginalState())}this._lendAction(e)}}_deactivateAction(e){if(this._isActiveAction(e)){let t=e._propertyBindings;for(let n=0,i=t.length;n!==i;++n){let r=t[n];--r.useCount===0&&(r.restoreOriginalState(),this._takeBackBinding(r))}this._takeBackAction(e)}}_initMemoryManager(){this._actions=[],this._nActiveActions=0,this._actionsByClip={},this._bindings=[],this._nActiveBindings=0,this._bindingsByRootAndName={},this._controlInterpolants=[],this._nActiveControlInterpolants=0;let e=this;this.stats={actions:{get total(){return e._actions.length},get inUse(){return e._nActiveActions}},bindings:{get total(){return e._bindings.length},get inUse(){return e._nActiveBindings}},controlInterpolants:{get total(){return e._controlInterpolants.length},get inUse(){return e._nActiveControlInterpolants}}}}_isActiveAction(e){let t=e._cacheIndex;return t!==null&&t<this._nActiveActions}_addInactiveAction(e,t,n){let i=this._actions,r=this._actionsByClip,o=r[t];if(o===void 0)o={knownActions:[e],actionByRoot:{}},e._byClipCacheIndex=0,r[t]=o;else{let a=o.knownActions;e._byClipCacheIndex=a.length,a.push(e)}e._cacheIndex=i.length,i.push(e),o.actionByRoot[n]=e}_removeInactiveAction(e){let t=this._actions,n=t[t.length-1],i=e._cacheIndex;n._cacheIndex=i,t[i]=n,t.pop(),e._cacheIndex=null;let r=e._clip.uuid,o=this._actionsByClip,a=o[r],c=a.knownActions,l=c[c.length-1],d=e._byClipCacheIndex;l._byClipCacheIndex=d,c[d]=l,c.pop(),e._byClipCacheIndex=null;let u=a.actionByRoot,h=(e._localRoot||this._root).uuid;delete u[h],c.length===0&&delete o[r],this._removeInactiveBindingsForAction(e)}_removeInactiveBindingsForAction(e){let t=e._propertyBindings;for(let n=0,i=t.length;n!==i;++n){let r=t[n];--r.referenceCount===0&&this._removeInactiveBinding(r)}}_lendAction(e){let t=this._actions,n=e._cacheIndex,i=this._nActiveActions++,r=t[i];e._cacheIndex=i,t[i]=e,r._cacheIndex=n,t[n]=r}_takeBackAction(e){let t=this._actions,n=e._cacheIndex,i=--this._nActiveActions,r=t[i];e._cacheIndex=i,t[i]=e,r._cacheIndex=n,t[n]=r}_addInactiveBinding(e,t,n){let i=this._bindingsByRootAndName,r=this._bindings,o=i[t];o===void 0&&(o={},i[t]=o),o[n]=e,e._cacheIndex=r.length,r.push(e)}_removeInactiveBinding(e){let t=this._bindings,n=e.binding,i=n.rootNode.uuid,r=n.path,o=this._bindingsByRootAndName,a=o[i],c=t[t.length-1],l=e._cacheIndex;c._cacheIndex=l,t[l]=c,t.pop(),delete a[r],Object.keys(a).length===0&&delete o[i]}_lendBinding(e){let t=this._bindings,n=e._cacheIndex,i=this._nActiveBindings++,r=t[i];e._cacheIndex=i,t[i]=e,r._cacheIndex=n,t[n]=r}_takeBackBinding(e){let t=this._bindings,n=e._cacheIndex,i=--this._nActiveBindings,r=t[i];e._cacheIndex=i,t[i]=e,r._cacheIndex=n,t[n]=r}_lendControlInterpolant(){let e=this._controlInterpolants,t=this._nActiveControlInterpolants++,n=e[t];return n===void 0&&(n=new Mr(new Float32Array(2),new Float32Array(2),1,Ff),n.__cacheIndex=t,e[t]=n),n}_takeBackControlInterpolant(e){let t=this._controlInterpolants,n=e.__cacheIndex,i=--this._nActiveControlInterpolants,r=t[i];e.__cacheIndex=i,t[i]=e,r.__cacheIndex=n,t[n]=r}clipAction(e,t,n){let i=t||this._root,r=i.uuid,o=typeof e=="string"?fn.findByName(i,e):e,a=o!==null?o.uuid:e,c=this._actionsByClip[a],l=null;if(n===void 0&&(o!==null?n=o.blendMode:n=Ca),c!==void 0){let u=c.actionByRoot[r];if(u!==void 0&&u.blendMode===n)return u;l=c.knownActions[0],o===null&&(o=l._clip)}if(o===null)return null;let d=new Uo(this,o,t,n);return this._bindAction(d,l),this._addInactiveAction(d,a,r),d}existingAction(e,t){let n=t||this._root,i=n.uuid,r=typeof e=="string"?fn.findByName(n,e):e,o=r?r.uuid:e,a=this._actionsByClip[o];return a!==void 0&&a.actionByRoot[i]||null}stopAllAction(){let e=this._actions,t=this._nActiveActions;for(let n=t-1;n>=0;--n)e[n].stop();return this}update(e){e*=this.timeScale;let t=this._actions,n=this._nActiveActions,i=this.time+=e,r=Math.sign(e),o=this._accuIndex^=1;for(let l=0;l!==n;++l)t[l]._update(i,e,r,o);let a=this._bindings,c=this._nActiveBindings;for(let l=0;l!==c;++l)a[l].apply(o);return this}setTime(e){this.time=0;for(let t=0;t<this._actions.length;t++)this._actions[t].time=0;return this.update(e)}getRoot(){return this._root}uncacheClip(e){let t=this._actions,n=e.uuid,i=this._actionsByClip,r=i[n];if(r!==void 0){let o=r.knownActions;for(let a=0,c=o.length;a!==c;++a){let l=o[a];this._deactivateAction(l);let d=l._cacheIndex,u=t[t.length-1];l._cacheIndex=null,l._byClipCacheIndex=null,u._cacheIndex=d,t[d]=u,t.pop(),this._removeInactiveBindingsForAction(l)}delete i[n]}}uncacheRoot(e){let t=e.uuid,n=this._actionsByClip;for(let o in n){let a=n[o].actionByRoot,c=a[t];c!==void 0&&(this._deactivateAction(c),this._removeInactiveAction(c))}let i=this._bindingsByRootAndName,r=i[t];if(r!==void 0)for(let o in r){let a=r[o];a.restoreOriginalState(),this._removeInactiveBinding(a)}}uncacheAction(e,t){let n=this.existingAction(e,t);n!==null&&(this._deactivateAction(n),this._removeInactiveAction(n))}};var Ds=class{constructor(e=1,t=0,n=0){this.radius=e,this.phi=t,this.theta=n}set(e,t,n){return this.radius=e,this.phi=t,this.theta=n,this}copy(e){return this.radius=e.radius,this.phi=e.phi,this.theta=e.theta,this}makeSafe(){return this.phi=Ze(this.phi,1e-6,Math.PI-1e-6),this}setFromVector3(e){return this.setFromCartesianCoords(e.x,e.y,e.z)}setFromCartesianCoords(e,t,n){return this.radius=Math.sqrt(e*e+t*t+n*n),this.radius===0?(this.theta=0,this.phi=0):(this.theta=Math.atan2(e,n),this.phi=Math.acos(Ze(t/this.radius,-1,1))),this}clone(){return new this.constructor().copy(this)}};var Cr=class extends Tn{constructor(e,t=null){super(),this.object=e,this.domElement=t,this.enabled=!0,this.state=-1,this.keys={},this.mouseButtons={LEFT:null,MIDDLE:null,RIGHT:null},this.touches={ONE:null,TWO:null}}connect(e){if(e===void 0){console.warn("THREE.Controls: connect() now requires an element.");return}this.domElement!==null&&this.disconnect(),this.domElement=e}disconnect(){}dispose(){}update(){}};function Kc(s,e,t,n){let i=Of(n);switch(t){case Bc:return s*e;case Ko:return s*e/i.components*i.byteLength;case Jo:return s*e/i.components*i.byteLength;case kc:return s*e*2/i.components*i.byteLength;case $o:return s*e*2/i.components*i.byteLength;case zc:return s*e*3/i.components*i.byteLength;case on:return s*e*4/i.components*i.byteLength;case Qo:return s*e*4/i.components*i.byteLength;case Lr:case Dr:return Math.floor((s+3)/4)*Math.floor((e+3)/4)*8;case Nr:case Ur:return Math.floor((s+3)/4)*Math.floor((e+3)/4)*16;case ta:case ia:return Math.max(s,16)*Math.max(e,8)/4;case ea:case na:return Math.max(s,8)*Math.max(e,8)/2;case sa:case ra:return Math.floor((s+3)/4)*Math.floor((e+3)/4)*8;case oa:return Math.floor((s+3)/4)*Math.floor((e+3)/4)*16;case aa:return Math.floor((s+3)/4)*Math.floor((e+3)/4)*16;case ca:return Math.floor((s+4)/5)*Math.floor((e+3)/4)*16;case la:return Math.floor((s+4)/5)*Math.floor((e+4)/5)*16;case da:return Math.floor((s+5)/6)*Math.floor((e+4)/5)*16;case ua:return Math.floor((s+5)/6)*Math.floor((e+5)/6)*16;case ha:return Math.floor((s+7)/8)*Math.floor((e+4)/5)*16;case fa:return Math.floor((s+7)/8)*Math.floor((e+5)/6)*16;case pa:return Math.floor((s+7)/8)*Math.floor((e+7)/8)*16;case ma:return Math.floor((s+9)/10)*Math.floor((e+4)/5)*16;case ga:return Math.floor((s+9)/10)*Math.floor((e+5)/6)*16;case _a:return Math.floor((s+9)/10)*Math.floor((e+7)/8)*16;case xa:return Math.floor((s+9)/10)*Math.floor((e+9)/10)*16;case ya:return Math.floor((s+11)/12)*Math.floor((e+9)/10)*16;case va:return Math.floor((s+11)/12)*Math.floor((e+11)/12)*16;case ba:case Ma:case Sa:return Math.ceil(s/4)*Math.ceil(e/4)*16;case Ea:case Ta:return Math.ceil(s/4)*Math.ceil(e/4)*8;case wa:case Aa:return Math.ceil(s/4)*Math.ceil(e/4)*16}throw new Error(`Unable to determine texture byte length for ${t} format.`)}function Of(s){switch(s){case Cn:case Nc:return{byteLength:1,components:1};case Us:case Uc:case Fs:return{byteLength:2,components:1};case Yo:case Zo:return{byteLength:2,components:4};case vi:case qo:case gn:return{byteLength:4,components:1};case Fc:case Oc:return{byteLength:4,components:3}}throw new Error(`Unknown texture type ${s}.`)}typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("register",{detail:{revision:"180"}}));typeof window<"u"&&(window.__THREE__?console.warn("WARNING: Multiple instances of Three.js being imported."):window.__THREE__="180");function nh(){let s=null,e=!1,t=null,n=null;function i(r,o){t(r,o),n=s.requestAnimationFrame(i)}return{start:function(){e!==!0&&t!==null&&(n=s.requestAnimationFrame(i),e=!0)},stop:function(){s.cancelAnimationFrame(n),e=!1},setAnimationLoop:function(r){t=r},setContext:function(r){s=r}}}function zf(s){let e=new WeakMap;function t(a,c){let l=a.array,d=a.usage,u=l.byteLength,h=s.createBuffer();s.bindBuffer(c,h),s.bufferData(c,l,d),a.onUploadCallback();let p;if(l instanceof Float32Array)p=s.FLOAT;else if(typeof Float16Array<"u"&&l instanceof Float16Array)p=s.HALF_FLOAT;else if(l instanceof Uint16Array)a.isFloat16BufferAttribute?p=s.HALF_FLOAT:p=s.UNSIGNED_SHORT;else if(l instanceof Int16Array)p=s.SHORT;else if(l instanceof Uint32Array)p=s.UNSIGNED_INT;else if(l instanceof Int32Array)p=s.INT;else if(l instanceof Int8Array)p=s.BYTE;else if(l instanceof Uint8Array)p=s.UNSIGNED_BYTE;else if(l instanceof Uint8ClampedArray)p=s.UNSIGNED_BYTE;else throw new Error("THREE.WebGLAttributes: Unsupported buffer data format: "+l);return{buffer:h,type:p,bytesPerElement:l.BYTES_PER_ELEMENT,version:a.version,size:u}}function n(a,c,l){let d=c.array,u=c.updateRanges;if(s.bindBuffer(l,a),u.length===0)s.bufferSubData(l,0,d);else{u.sort((p,g)=>p.start-g.start);let h=0;for(let p=1;p<u.length;p++){let g=u[h],_=u[p];_.start<=g.start+g.count+1?g.count=Math.max(g.count,_.start+_.count-g.start):(++h,u[h]=_)}u.length=h+1;for(let p=0,g=u.length;p<g;p++){let _=u[p];s.bufferSubData(l,_.start*d.BYTES_PER_ELEMENT,d,_.start,_.count)}c.clearUpdateRanges()}c.onUploadCallback()}function i(a){return a.isInterleavedBufferAttribute&&(a=a.data),e.get(a)}function r(a){a.isInterleavedBufferAttribute&&(a=a.data);let c=e.get(a);c&&(s.deleteBuffer(c.buffer),e.delete(a))}function o(a,c){if(a.isInterleavedBufferAttribute&&(a=a.data),a.isGLBufferAttribute){let d=e.get(a);(!d||d.version<a.version)&&e.set(a,{buffer:a.buffer,type:a.type,bytesPerElement:a.elementSize,version:a.version});return}let l=e.get(a);if(l===void 0)e.set(a,t(a,c));else if(l.version<a.version){if(l.size!==a.array.byteLength)throw new Error("THREE.WebGLAttributes: The size of the buffer attribute's array buffer does not match the original size. Resizing buffer attributes is not supported.");n(l.buffer,a,c),l.version=a.version}}return{get:i,remove:r,update:o}}var kf=`#ifdef USE_ALPHAHASH
	if ( diffuseColor.a < getAlphaHashThreshold( vPosition ) ) discard;
#endif`,Hf=`#ifdef USE_ALPHAHASH
	const float ALPHA_HASH_SCALE = 0.05;
	float hash2D( vec2 value ) {
		return fract( 1.0e4 * sin( 17.0 * value.x + 0.1 * value.y ) * ( 0.1 + abs( sin( 13.0 * value.y + value.x ) ) ) );
	}
	float hash3D( vec3 value ) {
		return hash2D( vec2( hash2D( value.xy ), value.z ) );
	}
	float getAlphaHashThreshold( vec3 position ) {
		float maxDeriv = max(
			length( dFdx( position.xyz ) ),
			length( dFdy( position.xyz ) )
		);
		float pixScale = 1.0 / ( ALPHA_HASH_SCALE * maxDeriv );
		vec2 pixScales = vec2(
			exp2( floor( log2( pixScale ) ) ),
			exp2( ceil( log2( pixScale ) ) )
		);
		vec2 alpha = vec2(
			hash3D( floor( pixScales.x * position.xyz ) ),
			hash3D( floor( pixScales.y * position.xyz ) )
		);
		float lerpFactor = fract( log2( pixScale ) );
		float x = ( 1.0 - lerpFactor ) * alpha.x + lerpFactor * alpha.y;
		float a = min( lerpFactor, 1.0 - lerpFactor );
		vec3 cases = vec3(
			x * x / ( 2.0 * a * ( 1.0 - a ) ),
			( x - 0.5 * a ) / ( 1.0 - a ),
			1.0 - ( ( 1.0 - x ) * ( 1.0 - x ) / ( 2.0 * a * ( 1.0 - a ) ) )
		);
		float threshold = ( x < ( 1.0 - a ) )
			? ( ( x < a ) ? cases.x : cases.y )
			: cases.z;
		return clamp( threshold , 1.0e-6, 1.0 );
	}
#endif`,Vf=`#ifdef USE_ALPHAMAP
	diffuseColor.a *= texture2D( alphaMap, vAlphaMapUv ).g;
#endif`,Gf=`#ifdef USE_ALPHAMAP
	uniform sampler2D alphaMap;
#endif`,jf=`#ifdef USE_ALPHATEST
	#ifdef ALPHA_TO_COVERAGE
	diffuseColor.a = smoothstep( alphaTest, alphaTest + fwidth( diffuseColor.a ), diffuseColor.a );
	if ( diffuseColor.a == 0.0 ) discard;
	#else
	if ( diffuseColor.a < alphaTest ) discard;
	#endif
#endif`,Wf=`#ifdef USE_ALPHATEST
	uniform float alphaTest;
#endif`,Xf=`#ifdef USE_AOMAP
	float ambientOcclusion = ( texture2D( aoMap, vAoMapUv ).r - 1.0 ) * aoMapIntensity + 1.0;
	reflectedLight.indirectDiffuse *= ambientOcclusion;
	#if defined( USE_CLEARCOAT ) 
		clearcoatSpecularIndirect *= ambientOcclusion;
	#endif
	#if defined( USE_SHEEN ) 
		sheenSpecularIndirect *= ambientOcclusion;
	#endif
	#if defined( USE_ENVMAP ) && defined( STANDARD )
		float dotNV = saturate( dot( geometryNormal, geometryViewDir ) );
		reflectedLight.indirectSpecular *= computeSpecularOcclusion( dotNV, ambientOcclusion, material.roughness );
	#endif
#endif`,qf=`#ifdef USE_AOMAP
	uniform sampler2D aoMap;
	uniform float aoMapIntensity;
#endif`,Yf=`#ifdef USE_BATCHING
	#if ! defined( GL_ANGLE_multi_draw )
	#define gl_DrawID _gl_DrawID
	uniform int _gl_DrawID;
	#endif
	uniform highp sampler2D batchingTexture;
	uniform highp usampler2D batchingIdTexture;
	mat4 getBatchingMatrix( const in float i ) {
		int size = textureSize( batchingTexture, 0 ).x;
		int j = int( i ) * 4;
		int x = j % size;
		int y = j / size;
		vec4 v1 = texelFetch( batchingTexture, ivec2( x, y ), 0 );
		vec4 v2 = texelFetch( batchingTexture, ivec2( x + 1, y ), 0 );
		vec4 v3 = texelFetch( batchingTexture, ivec2( x + 2, y ), 0 );
		vec4 v4 = texelFetch( batchingTexture, ivec2( x + 3, y ), 0 );
		return mat4( v1, v2, v3, v4 );
	}
	float getIndirectIndex( const in int i ) {
		int size = textureSize( batchingIdTexture, 0 ).x;
		int x = i % size;
		int y = i / size;
		return float( texelFetch( batchingIdTexture, ivec2( x, y ), 0 ).r );
	}
#endif
#ifdef USE_BATCHING_COLOR
	uniform sampler2D batchingColorTexture;
	vec3 getBatchingColor( const in float i ) {
		int size = textureSize( batchingColorTexture, 0 ).x;
		int j = int( i );
		int x = j % size;
		int y = j / size;
		return texelFetch( batchingColorTexture, ivec2( x, y ), 0 ).rgb;
	}
#endif`,Zf=`#ifdef USE_BATCHING
	mat4 batchingMatrix = getBatchingMatrix( getIndirectIndex( gl_DrawID ) );
#endif`,Kf=`vec3 transformed = vec3( position );
#ifdef USE_ALPHAHASH
	vPosition = vec3( position );
#endif`,Jf=`vec3 objectNormal = vec3( normal );
#ifdef USE_TANGENT
	vec3 objectTangent = vec3( tangent.xyz );
#endif`,$f=`float G_BlinnPhong_Implicit( ) {
	return 0.25;
}
float D_BlinnPhong( const in float shininess, const in float dotNH ) {
	return RECIPROCAL_PI * ( shininess * 0.5 + 1.0 ) * pow( dotNH, shininess );
}
vec3 BRDF_BlinnPhong( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in vec3 specularColor, const in float shininess ) {
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNH = saturate( dot( normal, halfDir ) );
	float dotVH = saturate( dot( viewDir, halfDir ) );
	vec3 F = F_Schlick( specularColor, 1.0, dotVH );
	float G = G_BlinnPhong_Implicit( );
	float D = D_BlinnPhong( shininess, dotNH );
	return F * ( G * D );
} // validated`,Qf=`#ifdef USE_IRIDESCENCE
	const mat3 XYZ_TO_REC709 = mat3(
		 3.2404542, -0.9692660,  0.0556434,
		-1.5371385,  1.8760108, -0.2040259,
		-0.4985314,  0.0415560,  1.0572252
	);
	vec3 Fresnel0ToIor( vec3 fresnel0 ) {
		vec3 sqrtF0 = sqrt( fresnel0 );
		return ( vec3( 1.0 ) + sqrtF0 ) / ( vec3( 1.0 ) - sqrtF0 );
	}
	vec3 IorToFresnel0( vec3 transmittedIor, float incidentIor ) {
		return pow2( ( transmittedIor - vec3( incidentIor ) ) / ( transmittedIor + vec3( incidentIor ) ) );
	}
	float IorToFresnel0( float transmittedIor, float incidentIor ) {
		return pow2( ( transmittedIor - incidentIor ) / ( transmittedIor + incidentIor ));
	}
	vec3 evalSensitivity( float OPD, vec3 shift ) {
		float phase = 2.0 * PI * OPD * 1.0e-9;
		vec3 val = vec3( 5.4856e-13, 4.4201e-13, 5.2481e-13 );
		vec3 pos = vec3( 1.6810e+06, 1.7953e+06, 2.2084e+06 );
		vec3 var = vec3( 4.3278e+09, 9.3046e+09, 6.6121e+09 );
		vec3 xyz = val * sqrt( 2.0 * PI * var ) * cos( pos * phase + shift ) * exp( - pow2( phase ) * var );
		xyz.x += 9.7470e-14 * sqrt( 2.0 * PI * 4.5282e+09 ) * cos( 2.2399e+06 * phase + shift[ 0 ] ) * exp( - 4.5282e+09 * pow2( phase ) );
		xyz /= 1.0685e-7;
		vec3 rgb = XYZ_TO_REC709 * xyz;
		return rgb;
	}
	vec3 evalIridescence( float outsideIOR, float eta2, float cosTheta1, float thinFilmThickness, vec3 baseF0 ) {
		vec3 I;
		float iridescenceIOR = mix( outsideIOR, eta2, smoothstep( 0.0, 0.03, thinFilmThickness ) );
		float sinTheta2Sq = pow2( outsideIOR / iridescenceIOR ) * ( 1.0 - pow2( cosTheta1 ) );
		float cosTheta2Sq = 1.0 - sinTheta2Sq;
		if ( cosTheta2Sq < 0.0 ) {
			return vec3( 1.0 );
		}
		float cosTheta2 = sqrt( cosTheta2Sq );
		float R0 = IorToFresnel0( iridescenceIOR, outsideIOR );
		float R12 = F_Schlick( R0, 1.0, cosTheta1 );
		float T121 = 1.0 - R12;
		float phi12 = 0.0;
		if ( iridescenceIOR < outsideIOR ) phi12 = PI;
		float phi21 = PI - phi12;
		vec3 baseIOR = Fresnel0ToIor( clamp( baseF0, 0.0, 0.9999 ) );		vec3 R1 = IorToFresnel0( baseIOR, iridescenceIOR );
		vec3 R23 = F_Schlick( R1, 1.0, cosTheta2 );
		vec3 phi23 = vec3( 0.0 );
		if ( baseIOR[ 0 ] < iridescenceIOR ) phi23[ 0 ] = PI;
		if ( baseIOR[ 1 ] < iridescenceIOR ) phi23[ 1 ] = PI;
		if ( baseIOR[ 2 ] < iridescenceIOR ) phi23[ 2 ] = PI;
		float OPD = 2.0 * iridescenceIOR * thinFilmThickness * cosTheta2;
		vec3 phi = vec3( phi21 ) + phi23;
		vec3 R123 = clamp( R12 * R23, 1e-5, 0.9999 );
		vec3 r123 = sqrt( R123 );
		vec3 Rs = pow2( T121 ) * R23 / ( vec3( 1.0 ) - R123 );
		vec3 C0 = R12 + Rs;
		I = C0;
		vec3 Cm = Rs - T121;
		for ( int m = 1; m <= 2; ++ m ) {
			Cm *= r123;
			vec3 Sm = 2.0 * evalSensitivity( float( m ) * OPD, float( m ) * phi );
			I += Cm * Sm;
		}
		return max( I, vec3( 0.0 ) );
	}
#endif`,ep=`#ifdef USE_BUMPMAP
	uniform sampler2D bumpMap;
	uniform float bumpScale;
	vec2 dHdxy_fwd() {
		vec2 dSTdx = dFdx( vBumpMapUv );
		vec2 dSTdy = dFdy( vBumpMapUv );
		float Hll = bumpScale * texture2D( bumpMap, vBumpMapUv ).x;
		float dBx = bumpScale * texture2D( bumpMap, vBumpMapUv + dSTdx ).x - Hll;
		float dBy = bumpScale * texture2D( bumpMap, vBumpMapUv + dSTdy ).x - Hll;
		return vec2( dBx, dBy );
	}
	vec3 perturbNormalArb( vec3 surf_pos, vec3 surf_norm, vec2 dHdxy, float faceDirection ) {
		vec3 vSigmaX = normalize( dFdx( surf_pos.xyz ) );
		vec3 vSigmaY = normalize( dFdy( surf_pos.xyz ) );
		vec3 vN = surf_norm;
		vec3 R1 = cross( vSigmaY, vN );
		vec3 R2 = cross( vN, vSigmaX );
		float fDet = dot( vSigmaX, R1 ) * faceDirection;
		vec3 vGrad = sign( fDet ) * ( dHdxy.x * R1 + dHdxy.y * R2 );
		return normalize( abs( fDet ) * surf_norm - vGrad );
	}
#endif`,tp=`#if NUM_CLIPPING_PLANES > 0
	vec4 plane;
	#ifdef ALPHA_TO_COVERAGE
		float distanceToPlane, distanceGradient;
		float clipOpacity = 1.0;
		#pragma unroll_loop_start
		for ( int i = 0; i < UNION_CLIPPING_PLANES; i ++ ) {
			plane = clippingPlanes[ i ];
			distanceToPlane = - dot( vClipPosition, plane.xyz ) + plane.w;
			distanceGradient = fwidth( distanceToPlane ) / 2.0;
			clipOpacity *= smoothstep( - distanceGradient, distanceGradient, distanceToPlane );
			if ( clipOpacity == 0.0 ) discard;
		}
		#pragma unroll_loop_end
		#if UNION_CLIPPING_PLANES < NUM_CLIPPING_PLANES
			float unionClipOpacity = 1.0;
			#pragma unroll_loop_start
			for ( int i = UNION_CLIPPING_PLANES; i < NUM_CLIPPING_PLANES; i ++ ) {
				plane = clippingPlanes[ i ];
				distanceToPlane = - dot( vClipPosition, plane.xyz ) + plane.w;
				distanceGradient = fwidth( distanceToPlane ) / 2.0;
				unionClipOpacity *= 1.0 - smoothstep( - distanceGradient, distanceGradient, distanceToPlane );
			}
			#pragma unroll_loop_end
			clipOpacity *= 1.0 - unionClipOpacity;
		#endif
		diffuseColor.a *= clipOpacity;
		if ( diffuseColor.a == 0.0 ) discard;
	#else
		#pragma unroll_loop_start
		for ( int i = 0; i < UNION_CLIPPING_PLANES; i ++ ) {
			plane = clippingPlanes[ i ];
			if ( dot( vClipPosition, plane.xyz ) > plane.w ) discard;
		}
		#pragma unroll_loop_end
		#if UNION_CLIPPING_PLANES < NUM_CLIPPING_PLANES
			bool clipped = true;
			#pragma unroll_loop_start
			for ( int i = UNION_CLIPPING_PLANES; i < NUM_CLIPPING_PLANES; i ++ ) {
				plane = clippingPlanes[ i ];
				clipped = ( dot( vClipPosition, plane.xyz ) > plane.w ) && clipped;
			}
			#pragma unroll_loop_end
			if ( clipped ) discard;
		#endif
	#endif
#endif`,np=`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
	uniform vec4 clippingPlanes[ NUM_CLIPPING_PLANES ];
#endif`,ip=`#if NUM_CLIPPING_PLANES > 0
	varying vec3 vClipPosition;
#endif`,sp=`#if NUM_CLIPPING_PLANES > 0
	vClipPosition = - mvPosition.xyz;
#endif`,rp=`#if defined( USE_COLOR_ALPHA )
	diffuseColor *= vColor;
#elif defined( USE_COLOR )
	diffuseColor.rgb *= vColor;
#endif`,op=`#if defined( USE_COLOR_ALPHA )
	varying vec4 vColor;
#elif defined( USE_COLOR )
	varying vec3 vColor;
#endif`,ap=`#if defined( USE_COLOR_ALPHA )
	varying vec4 vColor;
#elif defined( USE_COLOR ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	varying vec3 vColor;
#endif`,cp=`#if defined( USE_COLOR_ALPHA )
	vColor = vec4( 1.0 );
#elif defined( USE_COLOR ) || defined( USE_INSTANCING_COLOR ) || defined( USE_BATCHING_COLOR )
	vColor = vec3( 1.0 );
#endif
#ifdef USE_COLOR
	vColor *= color;
#endif
#ifdef USE_INSTANCING_COLOR
	vColor.xyz *= instanceColor.xyz;
#endif
#ifdef USE_BATCHING_COLOR
	vec3 batchingColor = getBatchingColor( getIndirectIndex( gl_DrawID ) );
	vColor.xyz *= batchingColor.xyz;
#endif`,lp=`#define PI 3.141592653589793
#define PI2 6.283185307179586
#define PI_HALF 1.5707963267948966
#define RECIPROCAL_PI 0.3183098861837907
#define RECIPROCAL_PI2 0.15915494309189535
#define EPSILON 1e-6
#ifndef saturate
#define saturate( a ) clamp( a, 0.0, 1.0 )
#endif
#define whiteComplement( a ) ( 1.0 - saturate( a ) )
float pow2( const in float x ) { return x*x; }
vec3 pow2( const in vec3 x ) { return x*x; }
float pow3( const in float x ) { return x*x*x; }
float pow4( const in float x ) { float x2 = x*x; return x2*x2; }
float max3( const in vec3 v ) { return max( max( v.x, v.y ), v.z ); }
float average( const in vec3 v ) { return dot( v, vec3( 0.3333333 ) ); }
highp float rand( const in vec2 uv ) {
	const highp float a = 12.9898, b = 78.233, c = 43758.5453;
	highp float dt = dot( uv.xy, vec2( a,b ) ), sn = mod( dt, PI );
	return fract( sin( sn ) * c );
}
#ifdef HIGH_PRECISION
	float precisionSafeLength( vec3 v ) { return length( v ); }
#else
	float precisionSafeLength( vec3 v ) {
		float maxComponent = max3( abs( v ) );
		return length( v / maxComponent ) * maxComponent;
	}
#endif
struct IncidentLight {
	vec3 color;
	vec3 direction;
	bool visible;
};
struct ReflectedLight {
	vec3 directDiffuse;
	vec3 directSpecular;
	vec3 indirectDiffuse;
	vec3 indirectSpecular;
};
#ifdef USE_ALPHAHASH
	varying vec3 vPosition;
#endif
vec3 transformDirection( in vec3 dir, in mat4 matrix ) {
	return normalize( ( matrix * vec4( dir, 0.0 ) ).xyz );
}
vec3 inverseTransformDirection( in vec3 dir, in mat4 matrix ) {
	return normalize( ( vec4( dir, 0.0 ) * matrix ).xyz );
}
mat3 transposeMat3( const in mat3 m ) {
	mat3 tmp;
	tmp[ 0 ] = vec3( m[ 0 ].x, m[ 1 ].x, m[ 2 ].x );
	tmp[ 1 ] = vec3( m[ 0 ].y, m[ 1 ].y, m[ 2 ].y );
	tmp[ 2 ] = vec3( m[ 0 ].z, m[ 1 ].z, m[ 2 ].z );
	return tmp;
}
bool isPerspectiveMatrix( mat4 m ) {
	return m[ 2 ][ 3 ] == - 1.0;
}
vec2 equirectUv( in vec3 dir ) {
	float u = atan( dir.z, dir.x ) * RECIPROCAL_PI2 + 0.5;
	float v = asin( clamp( dir.y, - 1.0, 1.0 ) ) * RECIPROCAL_PI + 0.5;
	return vec2( u, v );
}
vec3 BRDF_Lambert( const in vec3 diffuseColor ) {
	return RECIPROCAL_PI * diffuseColor;
}
vec3 F_Schlick( const in vec3 f0, const in float f90, const in float dotVH ) {
	float fresnel = exp2( ( - 5.55473 * dotVH - 6.98316 ) * dotVH );
	return f0 * ( 1.0 - fresnel ) + ( f90 * fresnel );
}
float F_Schlick( const in float f0, const in float f90, const in float dotVH ) {
	float fresnel = exp2( ( - 5.55473 * dotVH - 6.98316 ) * dotVH );
	return f0 * ( 1.0 - fresnel ) + ( f90 * fresnel );
} // validated`,dp=`#ifdef ENVMAP_TYPE_CUBE_UV
	#define cubeUV_minMipLevel 4.0
	#define cubeUV_minTileSize 16.0
	float getFace( vec3 direction ) {
		vec3 absDirection = abs( direction );
		float face = - 1.0;
		if ( absDirection.x > absDirection.z ) {
			if ( absDirection.x > absDirection.y )
				face = direction.x > 0.0 ? 0.0 : 3.0;
			else
				face = direction.y > 0.0 ? 1.0 : 4.0;
		} else {
			if ( absDirection.z > absDirection.y )
				face = direction.z > 0.0 ? 2.0 : 5.0;
			else
				face = direction.y > 0.0 ? 1.0 : 4.0;
		}
		return face;
	}
	vec2 getUV( vec3 direction, float face ) {
		vec2 uv;
		if ( face == 0.0 ) {
			uv = vec2( direction.z, direction.y ) / abs( direction.x );
		} else if ( face == 1.0 ) {
			uv = vec2( - direction.x, - direction.z ) / abs( direction.y );
		} else if ( face == 2.0 ) {
			uv = vec2( - direction.x, direction.y ) / abs( direction.z );
		} else if ( face == 3.0 ) {
			uv = vec2( - direction.z, direction.y ) / abs( direction.x );
		} else if ( face == 4.0 ) {
			uv = vec2( - direction.x, direction.z ) / abs( direction.y );
		} else {
			uv = vec2( direction.x, direction.y ) / abs( direction.z );
		}
		return 0.5 * ( uv + 1.0 );
	}
	vec3 bilinearCubeUV( sampler2D envMap, vec3 direction, float mipInt ) {
		float face = getFace( direction );
		float filterInt = max( cubeUV_minMipLevel - mipInt, 0.0 );
		mipInt = max( mipInt, cubeUV_minMipLevel );
		float faceSize = exp2( mipInt );
		highp vec2 uv = getUV( direction, face ) * ( faceSize - 2.0 ) + 1.0;
		if ( face > 2.0 ) {
			uv.y += faceSize;
			face -= 3.0;
		}
		uv.x += face * faceSize;
		uv.x += filterInt * 3.0 * cubeUV_minTileSize;
		uv.y += 4.0 * ( exp2( CUBEUV_MAX_MIP ) - faceSize );
		uv.x *= CUBEUV_TEXEL_WIDTH;
		uv.y *= CUBEUV_TEXEL_HEIGHT;
		#ifdef texture2DGradEXT
			return texture2DGradEXT( envMap, uv, vec2( 0.0 ), vec2( 0.0 ) ).rgb;
		#else
			return texture2D( envMap, uv ).rgb;
		#endif
	}
	#define cubeUV_r0 1.0
	#define cubeUV_m0 - 2.0
	#define cubeUV_r1 0.8
	#define cubeUV_m1 - 1.0
	#define cubeUV_r4 0.4
	#define cubeUV_m4 2.0
	#define cubeUV_r5 0.305
	#define cubeUV_m5 3.0
	#define cubeUV_r6 0.21
	#define cubeUV_m6 4.0
	float roughnessToMip( float roughness ) {
		float mip = 0.0;
		if ( roughness >= cubeUV_r1 ) {
			mip = ( cubeUV_r0 - roughness ) * ( cubeUV_m1 - cubeUV_m0 ) / ( cubeUV_r0 - cubeUV_r1 ) + cubeUV_m0;
		} else if ( roughness >= cubeUV_r4 ) {
			mip = ( cubeUV_r1 - roughness ) * ( cubeUV_m4 - cubeUV_m1 ) / ( cubeUV_r1 - cubeUV_r4 ) + cubeUV_m1;
		} else if ( roughness >= cubeUV_r5 ) {
			mip = ( cubeUV_r4 - roughness ) * ( cubeUV_m5 - cubeUV_m4 ) / ( cubeUV_r4 - cubeUV_r5 ) + cubeUV_m4;
		} else if ( roughness >= cubeUV_r6 ) {
			mip = ( cubeUV_r5 - roughness ) * ( cubeUV_m6 - cubeUV_m5 ) / ( cubeUV_r5 - cubeUV_r6 ) + cubeUV_m5;
		} else {
			mip = - 2.0 * log2( 1.16 * roughness );		}
		return mip;
	}
	vec4 textureCubeUV( sampler2D envMap, vec3 sampleDir, float roughness ) {
		float mip = clamp( roughnessToMip( roughness ), cubeUV_m0, CUBEUV_MAX_MIP );
		float mipF = fract( mip );
		float mipInt = floor( mip );
		vec3 color0 = bilinearCubeUV( envMap, sampleDir, mipInt );
		if ( mipF == 0.0 ) {
			return vec4( color0, 1.0 );
		} else {
			vec3 color1 = bilinearCubeUV( envMap, sampleDir, mipInt + 1.0 );
			return vec4( mix( color0, color1, mipF ), 1.0 );
		}
	}
#endif`,up=`vec3 transformedNormal = objectNormal;
#ifdef USE_TANGENT
	vec3 transformedTangent = objectTangent;
#endif
#ifdef USE_BATCHING
	mat3 bm = mat3( batchingMatrix );
	transformedNormal /= vec3( dot( bm[ 0 ], bm[ 0 ] ), dot( bm[ 1 ], bm[ 1 ] ), dot( bm[ 2 ], bm[ 2 ] ) );
	transformedNormal = bm * transformedNormal;
	#ifdef USE_TANGENT
		transformedTangent = bm * transformedTangent;
	#endif
#endif
#ifdef USE_INSTANCING
	mat3 im = mat3( instanceMatrix );
	transformedNormal /= vec3( dot( im[ 0 ], im[ 0 ] ), dot( im[ 1 ], im[ 1 ] ), dot( im[ 2 ], im[ 2 ] ) );
	transformedNormal = im * transformedNormal;
	#ifdef USE_TANGENT
		transformedTangent = im * transformedTangent;
	#endif
#endif
transformedNormal = normalMatrix * transformedNormal;
#ifdef FLIP_SIDED
	transformedNormal = - transformedNormal;
#endif
#ifdef USE_TANGENT
	transformedTangent = ( modelViewMatrix * vec4( transformedTangent, 0.0 ) ).xyz;
	#ifdef FLIP_SIDED
		transformedTangent = - transformedTangent;
	#endif
#endif`,hp=`#ifdef USE_DISPLACEMENTMAP
	uniform sampler2D displacementMap;
	uniform float displacementScale;
	uniform float displacementBias;
#endif`,fp=`#ifdef USE_DISPLACEMENTMAP
	transformed += normalize( objectNormal ) * ( texture2D( displacementMap, vDisplacementMapUv ).x * displacementScale + displacementBias );
#endif`,pp=`#ifdef USE_EMISSIVEMAP
	vec4 emissiveColor = texture2D( emissiveMap, vEmissiveMapUv );
	#ifdef DECODE_VIDEO_TEXTURE_EMISSIVE
		emissiveColor = sRGBTransferEOTF( emissiveColor );
	#endif
	totalEmissiveRadiance *= emissiveColor.rgb;
#endif`,mp=`#ifdef USE_EMISSIVEMAP
	uniform sampler2D emissiveMap;
#endif`,gp="gl_FragColor = linearToOutputTexel( gl_FragColor );",_p=`vec4 LinearTransferOETF( in vec4 value ) {
	return value;
}
vec4 sRGBTransferEOTF( in vec4 value ) {
	return vec4( mix( pow( value.rgb * 0.9478672986 + vec3( 0.0521327014 ), vec3( 2.4 ) ), value.rgb * 0.0773993808, vec3( lessThanEqual( value.rgb, vec3( 0.04045 ) ) ) ), value.a );
}
vec4 sRGBTransferOETF( in vec4 value ) {
	return vec4( mix( pow( value.rgb, vec3( 0.41666 ) ) * 1.055 - vec3( 0.055 ), value.rgb * 12.92, vec3( lessThanEqual( value.rgb, vec3( 0.0031308 ) ) ) ), value.a );
}`,xp=`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vec3 cameraToFrag;
		if ( isOrthographic ) {
			cameraToFrag = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToFrag = normalize( vWorldPosition - cameraPosition );
		}
		vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vec3 reflectVec = reflect( cameraToFrag, worldNormal );
		#else
			vec3 reflectVec = refract( cameraToFrag, worldNormal, refractionRatio );
		#endif
	#else
		vec3 reflectVec = vReflect;
	#endif
	#ifdef ENVMAP_TYPE_CUBE
		vec4 envColor = textureCube( envMap, envMapRotation * vec3( flipEnvMap * reflectVec.x, reflectVec.yz ) );
	#else
		vec4 envColor = vec4( 0.0 );
	#endif
	#ifdef ENVMAP_BLENDING_MULTIPLY
		outgoingLight = mix( outgoingLight, outgoingLight * envColor.xyz, specularStrength * reflectivity );
	#elif defined( ENVMAP_BLENDING_MIX )
		outgoingLight = mix( outgoingLight, envColor.xyz, specularStrength * reflectivity );
	#elif defined( ENVMAP_BLENDING_ADD )
		outgoingLight += envColor.xyz * specularStrength * reflectivity;
	#endif
#endif`,yp=`#ifdef USE_ENVMAP
	uniform float envMapIntensity;
	uniform float flipEnvMap;
	uniform mat3 envMapRotation;
	#ifdef ENVMAP_TYPE_CUBE
		uniform samplerCube envMap;
	#else
		uniform sampler2D envMap;
	#endif
	
#endif`,vp=`#ifdef USE_ENVMAP
	uniform float reflectivity;
	#if defined( USE_BUMPMAP ) || defined( USE_NORMALMAP ) || defined( PHONG ) || defined( LAMBERT )
		#define ENV_WORLDPOS
	#endif
	#ifdef ENV_WORLDPOS
		varying vec3 vWorldPosition;
		uniform float refractionRatio;
	#else
		varying vec3 vReflect;
	#endif
#endif`,bp=`#ifdef USE_ENVMAP
	#if defined( USE_BUMPMAP ) || defined( USE_NORMALMAP ) || defined( PHONG ) || defined( LAMBERT )
		#define ENV_WORLDPOS
	#endif
	#ifdef ENV_WORLDPOS
		
		varying vec3 vWorldPosition;
	#else
		varying vec3 vReflect;
		uniform float refractionRatio;
	#endif
#endif`,Mp=`#ifdef USE_ENVMAP
	#ifdef ENV_WORLDPOS
		vWorldPosition = worldPosition.xyz;
	#else
		vec3 cameraToVertex;
		if ( isOrthographic ) {
			cameraToVertex = normalize( vec3( - viewMatrix[ 0 ][ 2 ], - viewMatrix[ 1 ][ 2 ], - viewMatrix[ 2 ][ 2 ] ) );
		} else {
			cameraToVertex = normalize( worldPosition.xyz - cameraPosition );
		}
		vec3 worldNormal = inverseTransformDirection( transformedNormal, viewMatrix );
		#ifdef ENVMAP_MODE_REFLECTION
			vReflect = reflect( cameraToVertex, worldNormal );
		#else
			vReflect = refract( cameraToVertex, worldNormal, refractionRatio );
		#endif
	#endif
#endif`,Sp=`#ifdef USE_FOG
	vFogDepth = - mvPosition.z;
#endif`,Ep=`#ifdef USE_FOG
	varying float vFogDepth;
#endif`,Tp=`#ifdef USE_FOG
	#ifdef FOG_EXP2
		float fogFactor = 1.0 - exp( - fogDensity * fogDensity * vFogDepth * vFogDepth );
	#else
		float fogFactor = smoothstep( fogNear, fogFar, vFogDepth );
	#endif
	gl_FragColor.rgb = mix( gl_FragColor.rgb, fogColor, fogFactor );
#endif`,wp=`#ifdef USE_FOG
	uniform vec3 fogColor;
	varying float vFogDepth;
	#ifdef FOG_EXP2
		uniform float fogDensity;
	#else
		uniform float fogNear;
		uniform float fogFar;
	#endif
#endif`,Ap=`#ifdef USE_GRADIENTMAP
	uniform sampler2D gradientMap;
#endif
vec3 getGradientIrradiance( vec3 normal, vec3 lightDirection ) {
	float dotNL = dot( normal, lightDirection );
	vec2 coord = vec2( dotNL * 0.5 + 0.5, 0.0 );
	#ifdef USE_GRADIENTMAP
		return vec3( texture2D( gradientMap, coord ).r );
	#else
		vec2 fw = fwidth( coord ) * 0.5;
		return mix( vec3( 0.7 ), vec3( 1.0 ), smoothstep( 0.7 - fw.x, 0.7 + fw.x, coord.x ) );
	#endif
}`,Rp=`#ifdef USE_LIGHTMAP
	uniform sampler2D lightMap;
	uniform float lightMapIntensity;
#endif`,Cp=`LambertMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularStrength = specularStrength;`,Pp=`varying vec3 vViewPosition;
struct LambertMaterial {
	vec3 diffuseColor;
	float specularStrength;
};
void RE_Direct_Lambert( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in LambertMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Lambert( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in LambertMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_Lambert
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Lambert`,Ip=`uniform bool receiveShadow;
uniform vec3 ambientLightColor;
#if defined( USE_LIGHT_PROBES )
	uniform vec3 lightProbe[ 9 ];
#endif
vec3 shGetIrradianceAt( in vec3 normal, in vec3 shCoefficients[ 9 ] ) {
	float x = normal.x, y = normal.y, z = normal.z;
	vec3 result = shCoefficients[ 0 ] * 0.886227;
	result += shCoefficients[ 1 ] * 2.0 * 0.511664 * y;
	result += shCoefficients[ 2 ] * 2.0 * 0.511664 * z;
	result += shCoefficients[ 3 ] * 2.0 * 0.511664 * x;
	result += shCoefficients[ 4 ] * 2.0 * 0.429043 * x * y;
	result += shCoefficients[ 5 ] * 2.0 * 0.429043 * y * z;
	result += shCoefficients[ 6 ] * ( 0.743125 * z * z - 0.247708 );
	result += shCoefficients[ 7 ] * 2.0 * 0.429043 * x * z;
	result += shCoefficients[ 8 ] * 0.429043 * ( x * x - y * y );
	return result;
}
vec3 getLightProbeIrradiance( const in vec3 lightProbe[ 9 ], const in vec3 normal ) {
	vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
	vec3 irradiance = shGetIrradianceAt( worldNormal, lightProbe );
	return irradiance;
}
vec3 getAmbientLightIrradiance( const in vec3 ambientLightColor ) {
	vec3 irradiance = ambientLightColor;
	return irradiance;
}
float getDistanceAttenuation( const in float lightDistance, const in float cutoffDistance, const in float decayExponent ) {
	float distanceFalloff = 1.0 / max( pow( lightDistance, decayExponent ), 0.01 );
	if ( cutoffDistance > 0.0 ) {
		distanceFalloff *= pow2( saturate( 1.0 - pow4( lightDistance / cutoffDistance ) ) );
	}
	return distanceFalloff;
}
float getSpotAttenuation( const in float coneCosine, const in float penumbraCosine, const in float angleCosine ) {
	return smoothstep( coneCosine, penumbraCosine, angleCosine );
}
#if NUM_DIR_LIGHTS > 0
	struct DirectionalLight {
		vec3 direction;
		vec3 color;
	};
	uniform DirectionalLight directionalLights[ NUM_DIR_LIGHTS ];
	void getDirectionalLightInfo( const in DirectionalLight directionalLight, out IncidentLight light ) {
		light.color = directionalLight.color;
		light.direction = directionalLight.direction;
		light.visible = true;
	}
#endif
#if NUM_POINT_LIGHTS > 0
	struct PointLight {
		vec3 position;
		vec3 color;
		float distance;
		float decay;
	};
	uniform PointLight pointLights[ NUM_POINT_LIGHTS ];
	void getPointLightInfo( const in PointLight pointLight, const in vec3 geometryPosition, out IncidentLight light ) {
		vec3 lVector = pointLight.position - geometryPosition;
		light.direction = normalize( lVector );
		float lightDistance = length( lVector );
		light.color = pointLight.color;
		light.color *= getDistanceAttenuation( lightDistance, pointLight.distance, pointLight.decay );
		light.visible = ( light.color != vec3( 0.0 ) );
	}
#endif
#if NUM_SPOT_LIGHTS > 0
	struct SpotLight {
		vec3 position;
		vec3 direction;
		vec3 color;
		float distance;
		float decay;
		float coneCos;
		float penumbraCos;
	};
	uniform SpotLight spotLights[ NUM_SPOT_LIGHTS ];
	void getSpotLightInfo( const in SpotLight spotLight, const in vec3 geometryPosition, out IncidentLight light ) {
		vec3 lVector = spotLight.position - geometryPosition;
		light.direction = normalize( lVector );
		float angleCos = dot( light.direction, spotLight.direction );
		float spotAttenuation = getSpotAttenuation( spotLight.coneCos, spotLight.penumbraCos, angleCos );
		if ( spotAttenuation > 0.0 ) {
			float lightDistance = length( lVector );
			light.color = spotLight.color * spotAttenuation;
			light.color *= getDistanceAttenuation( lightDistance, spotLight.distance, spotLight.decay );
			light.visible = ( light.color != vec3( 0.0 ) );
		} else {
			light.color = vec3( 0.0 );
			light.visible = false;
		}
	}
#endif
#if NUM_RECT_AREA_LIGHTS > 0
	struct RectAreaLight {
		vec3 color;
		vec3 position;
		vec3 halfWidth;
		vec3 halfHeight;
	};
	uniform sampler2D ltc_1;	uniform sampler2D ltc_2;
	uniform RectAreaLight rectAreaLights[ NUM_RECT_AREA_LIGHTS ];
#endif
#if NUM_HEMI_LIGHTS > 0
	struct HemisphereLight {
		vec3 direction;
		vec3 skyColor;
		vec3 groundColor;
	};
	uniform HemisphereLight hemisphereLights[ NUM_HEMI_LIGHTS ];
	vec3 getHemisphereLightIrradiance( const in HemisphereLight hemiLight, const in vec3 normal ) {
		float dotNL = dot( normal, hemiLight.direction );
		float hemiDiffuseWeight = 0.5 * dotNL + 0.5;
		vec3 irradiance = mix( hemiLight.groundColor, hemiLight.skyColor, hemiDiffuseWeight );
		return irradiance;
	}
#endif`,Lp=`#ifdef USE_ENVMAP
	vec3 getIBLIrradiance( const in vec3 normal ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 worldNormal = inverseTransformDirection( normal, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * worldNormal, 1.0 );
			return PI * envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	vec3 getIBLRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness ) {
		#ifdef ENVMAP_TYPE_CUBE_UV
			vec3 reflectVec = reflect( - viewDir, normal );
			reflectVec = normalize( mix( reflectVec, normal, roughness * roughness) );
			reflectVec = inverseTransformDirection( reflectVec, viewMatrix );
			vec4 envMapColor = textureCubeUV( envMap, envMapRotation * reflectVec, roughness );
			return envMapColor.rgb * envMapIntensity;
		#else
			return vec3( 0.0 );
		#endif
	}
	#ifdef USE_ANISOTROPY
		vec3 getIBLAnisotropyRadiance( const in vec3 viewDir, const in vec3 normal, const in float roughness, const in vec3 bitangent, const in float anisotropy ) {
			#ifdef ENVMAP_TYPE_CUBE_UV
				vec3 bentNormal = cross( bitangent, viewDir );
				bentNormal = normalize( cross( bentNormal, bitangent ) );
				bentNormal = normalize( mix( bentNormal, normal, pow2( pow2( 1.0 - anisotropy * ( 1.0 - roughness ) ) ) ) );
				return getIBLRadiance( viewDir, bentNormal, roughness );
			#else
				return vec3( 0.0 );
			#endif
		}
	#endif
#endif`,Dp=`ToonMaterial material;
material.diffuseColor = diffuseColor.rgb;`,Np=`varying vec3 vViewPosition;
struct ToonMaterial {
	vec3 diffuseColor;
};
void RE_Direct_Toon( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in ToonMaterial material, inout ReflectedLight reflectedLight ) {
	vec3 irradiance = getGradientIrradiance( geometryNormal, directLight.direction ) * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Toon( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in ToonMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_Toon
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Toon`,Up=`BlinnPhongMaterial material;
material.diffuseColor = diffuseColor.rgb;
material.specularColor = specular;
material.specularShininess = shininess;
material.specularStrength = specularStrength;`,Fp=`varying vec3 vViewPosition;
struct BlinnPhongMaterial {
	vec3 diffuseColor;
	vec3 specularColor;
	float specularShininess;
	float specularStrength;
};
void RE_Direct_BlinnPhong( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in BlinnPhongMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
	reflectedLight.directSpecular += irradiance * BRDF_BlinnPhong( directLight.direction, geometryViewDir, geometryNormal, material.specularColor, material.specularShininess ) * material.specularStrength;
}
void RE_IndirectDiffuse_BlinnPhong( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in BlinnPhongMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
#define RE_Direct				RE_Direct_BlinnPhong
#define RE_IndirectDiffuse		RE_IndirectDiffuse_BlinnPhong`,Op=`PhysicalMaterial material;
material.diffuseColor = diffuseColor.rgb * ( 1.0 - metalnessFactor );
vec3 dxy = max( abs( dFdx( nonPerturbedNormal ) ), abs( dFdy( nonPerturbedNormal ) ) );
float geometryRoughness = max( max( dxy.x, dxy.y ), dxy.z );
material.roughness = max( roughnessFactor, 0.0525 );material.roughness += geometryRoughness;
material.roughness = min( material.roughness, 1.0 );
#ifdef IOR
	material.ior = ior;
	#ifdef USE_SPECULAR
		float specularIntensityFactor = specularIntensity;
		vec3 specularColorFactor = specularColor;
		#ifdef USE_SPECULAR_COLORMAP
			specularColorFactor *= texture2D( specularColorMap, vSpecularColorMapUv ).rgb;
		#endif
		#ifdef USE_SPECULAR_INTENSITYMAP
			specularIntensityFactor *= texture2D( specularIntensityMap, vSpecularIntensityMapUv ).a;
		#endif
		material.specularF90 = mix( specularIntensityFactor, 1.0, metalnessFactor );
	#else
		float specularIntensityFactor = 1.0;
		vec3 specularColorFactor = vec3( 1.0 );
		material.specularF90 = 1.0;
	#endif
	material.specularColor = mix( min( pow2( ( material.ior - 1.0 ) / ( material.ior + 1.0 ) ) * specularColorFactor, vec3( 1.0 ) ) * specularIntensityFactor, diffuseColor.rgb, metalnessFactor );
#else
	material.specularColor = mix( vec3( 0.04 ), diffuseColor.rgb, metalnessFactor );
	material.specularF90 = 1.0;
#endif
#ifdef USE_CLEARCOAT
	material.clearcoat = clearcoat;
	material.clearcoatRoughness = clearcoatRoughness;
	material.clearcoatF0 = vec3( 0.04 );
	material.clearcoatF90 = 1.0;
	#ifdef USE_CLEARCOATMAP
		material.clearcoat *= texture2D( clearcoatMap, vClearcoatMapUv ).x;
	#endif
	#ifdef USE_CLEARCOAT_ROUGHNESSMAP
		material.clearcoatRoughness *= texture2D( clearcoatRoughnessMap, vClearcoatRoughnessMapUv ).y;
	#endif
	material.clearcoat = saturate( material.clearcoat );	material.clearcoatRoughness = max( material.clearcoatRoughness, 0.0525 );
	material.clearcoatRoughness += geometryRoughness;
	material.clearcoatRoughness = min( material.clearcoatRoughness, 1.0 );
#endif
#ifdef USE_DISPERSION
	material.dispersion = dispersion;
#endif
#ifdef USE_IRIDESCENCE
	material.iridescence = iridescence;
	material.iridescenceIOR = iridescenceIOR;
	#ifdef USE_IRIDESCENCEMAP
		material.iridescence *= texture2D( iridescenceMap, vIridescenceMapUv ).r;
	#endif
	#ifdef USE_IRIDESCENCE_THICKNESSMAP
		material.iridescenceThickness = (iridescenceThicknessMaximum - iridescenceThicknessMinimum) * texture2D( iridescenceThicknessMap, vIridescenceThicknessMapUv ).g + iridescenceThicknessMinimum;
	#else
		material.iridescenceThickness = iridescenceThicknessMaximum;
	#endif
#endif
#ifdef USE_SHEEN
	material.sheenColor = sheenColor;
	#ifdef USE_SHEEN_COLORMAP
		material.sheenColor *= texture2D( sheenColorMap, vSheenColorMapUv ).rgb;
	#endif
	material.sheenRoughness = clamp( sheenRoughness, 0.07, 1.0 );
	#ifdef USE_SHEEN_ROUGHNESSMAP
		material.sheenRoughness *= texture2D( sheenRoughnessMap, vSheenRoughnessMapUv ).a;
	#endif
#endif
#ifdef USE_ANISOTROPY
	#ifdef USE_ANISOTROPYMAP
		mat2 anisotropyMat = mat2( anisotropyVector.x, anisotropyVector.y, - anisotropyVector.y, anisotropyVector.x );
		vec3 anisotropyPolar = texture2D( anisotropyMap, vAnisotropyMapUv ).rgb;
		vec2 anisotropyV = anisotropyMat * normalize( 2.0 * anisotropyPolar.rg - vec2( 1.0 ) ) * anisotropyPolar.b;
	#else
		vec2 anisotropyV = anisotropyVector;
	#endif
	material.anisotropy = length( anisotropyV );
	if( material.anisotropy == 0.0 ) {
		anisotropyV = vec2( 1.0, 0.0 );
	} else {
		anisotropyV /= material.anisotropy;
		material.anisotropy = saturate( material.anisotropy );
	}
	material.alphaT = mix( pow2( material.roughness ), 1.0, pow2( material.anisotropy ) );
	material.anisotropyT = tbn[ 0 ] * anisotropyV.x + tbn[ 1 ] * anisotropyV.y;
	material.anisotropyB = tbn[ 1 ] * anisotropyV.x - tbn[ 0 ] * anisotropyV.y;
#endif`,Bp=`struct PhysicalMaterial {
	vec3 diffuseColor;
	float roughness;
	vec3 specularColor;
	float specularF90;
	float dispersion;
	#ifdef USE_CLEARCOAT
		float clearcoat;
		float clearcoatRoughness;
		vec3 clearcoatF0;
		float clearcoatF90;
	#endif
	#ifdef USE_IRIDESCENCE
		float iridescence;
		float iridescenceIOR;
		float iridescenceThickness;
		vec3 iridescenceFresnel;
		vec3 iridescenceF0;
	#endif
	#ifdef USE_SHEEN
		vec3 sheenColor;
		float sheenRoughness;
	#endif
	#ifdef IOR
		float ior;
	#endif
	#ifdef USE_TRANSMISSION
		float transmission;
		float transmissionAlpha;
		float thickness;
		float attenuationDistance;
		vec3 attenuationColor;
	#endif
	#ifdef USE_ANISOTROPY
		float anisotropy;
		float alphaT;
		vec3 anisotropyT;
		vec3 anisotropyB;
	#endif
};
vec3 clearcoatSpecularDirect = vec3( 0.0 );
vec3 clearcoatSpecularIndirect = vec3( 0.0 );
vec3 sheenSpecularDirect = vec3( 0.0 );
vec3 sheenSpecularIndirect = vec3(0.0 );
vec3 Schlick_to_F0( const in vec3 f, const in float f90, const in float dotVH ) {
    float x = clamp( 1.0 - dotVH, 0.0, 1.0 );
    float x2 = x * x;
    float x5 = clamp( x * x2 * x2, 0.0, 0.9999 );
    return ( f - vec3( f90 ) * x5 ) / ( 1.0 - x5 );
}
float V_GGX_SmithCorrelated( const in float alpha, const in float dotNL, const in float dotNV ) {
	float a2 = pow2( alpha );
	float gv = dotNL * sqrt( a2 + ( 1.0 - a2 ) * pow2( dotNV ) );
	float gl = dotNV * sqrt( a2 + ( 1.0 - a2 ) * pow2( dotNL ) );
	return 0.5 / max( gv + gl, EPSILON );
}
float D_GGX( const in float alpha, const in float dotNH ) {
	float a2 = pow2( alpha );
	float denom = pow2( dotNH ) * ( a2 - 1.0 ) + 1.0;
	return RECIPROCAL_PI * a2 / pow2( denom );
}
#ifdef USE_ANISOTROPY
	float V_GGX_SmithCorrelated_Anisotropic( const in float alphaT, const in float alphaB, const in float dotTV, const in float dotBV, const in float dotTL, const in float dotBL, const in float dotNV, const in float dotNL ) {
		float gv = dotNL * length( vec3( alphaT * dotTV, alphaB * dotBV, dotNV ) );
		float gl = dotNV * length( vec3( alphaT * dotTL, alphaB * dotBL, dotNL ) );
		float v = 0.5 / ( gv + gl );
		return saturate(v);
	}
	float D_GGX_Anisotropic( const in float alphaT, const in float alphaB, const in float dotNH, const in float dotTH, const in float dotBH ) {
		float a2 = alphaT * alphaB;
		highp vec3 v = vec3( alphaB * dotTH, alphaT * dotBH, a2 * dotNH );
		highp float v2 = dot( v, v );
		float w2 = a2 / v2;
		return RECIPROCAL_PI * a2 * pow2 ( w2 );
	}
#endif
#ifdef USE_CLEARCOAT
	vec3 BRDF_GGX_Clearcoat( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in PhysicalMaterial material) {
		vec3 f0 = material.clearcoatF0;
		float f90 = material.clearcoatF90;
		float roughness = material.clearcoatRoughness;
		float alpha = pow2( roughness );
		vec3 halfDir = normalize( lightDir + viewDir );
		float dotNL = saturate( dot( normal, lightDir ) );
		float dotNV = saturate( dot( normal, viewDir ) );
		float dotNH = saturate( dot( normal, halfDir ) );
		float dotVH = saturate( dot( viewDir, halfDir ) );
		vec3 F = F_Schlick( f0, f90, dotVH );
		float V = V_GGX_SmithCorrelated( alpha, dotNL, dotNV );
		float D = D_GGX( alpha, dotNH );
		return F * ( V * D );
	}
#endif
vec3 BRDF_GGX( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, const in PhysicalMaterial material ) {
	vec3 f0 = material.specularColor;
	float f90 = material.specularF90;
	float roughness = material.roughness;
	float alpha = pow2( roughness );
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNL = saturate( dot( normal, lightDir ) );
	float dotNV = saturate( dot( normal, viewDir ) );
	float dotNH = saturate( dot( normal, halfDir ) );
	float dotVH = saturate( dot( viewDir, halfDir ) );
	vec3 F = F_Schlick( f0, f90, dotVH );
	#ifdef USE_IRIDESCENCE
		F = mix( F, material.iridescenceFresnel, material.iridescence );
	#endif
	#ifdef USE_ANISOTROPY
		float dotTL = dot( material.anisotropyT, lightDir );
		float dotTV = dot( material.anisotropyT, viewDir );
		float dotTH = dot( material.anisotropyT, halfDir );
		float dotBL = dot( material.anisotropyB, lightDir );
		float dotBV = dot( material.anisotropyB, viewDir );
		float dotBH = dot( material.anisotropyB, halfDir );
		float V = V_GGX_SmithCorrelated_Anisotropic( material.alphaT, alpha, dotTV, dotBV, dotTL, dotBL, dotNV, dotNL );
		float D = D_GGX_Anisotropic( material.alphaT, alpha, dotNH, dotTH, dotBH );
	#else
		float V = V_GGX_SmithCorrelated( alpha, dotNL, dotNV );
		float D = D_GGX( alpha, dotNH );
	#endif
	return F * ( V * D );
}
vec2 LTC_Uv( const in vec3 N, const in vec3 V, const in float roughness ) {
	const float LUT_SIZE = 64.0;
	const float LUT_SCALE = ( LUT_SIZE - 1.0 ) / LUT_SIZE;
	const float LUT_BIAS = 0.5 / LUT_SIZE;
	float dotNV = saturate( dot( N, V ) );
	vec2 uv = vec2( roughness, sqrt( 1.0 - dotNV ) );
	uv = uv * LUT_SCALE + LUT_BIAS;
	return uv;
}
float LTC_ClippedSphereFormFactor( const in vec3 f ) {
	float l = length( f );
	return max( ( l * l + f.z ) / ( l + 1.0 ), 0.0 );
}
vec3 LTC_EdgeVectorFormFactor( const in vec3 v1, const in vec3 v2 ) {
	float x = dot( v1, v2 );
	float y = abs( x );
	float a = 0.8543985 + ( 0.4965155 + 0.0145206 * y ) * y;
	float b = 3.4175940 + ( 4.1616724 + y ) * y;
	float v = a / b;
	float theta_sintheta = ( x > 0.0 ) ? v : 0.5 * inversesqrt( max( 1.0 - x * x, 1e-7 ) ) - v;
	return cross( v1, v2 ) * theta_sintheta;
}
vec3 LTC_Evaluate( const in vec3 N, const in vec3 V, const in vec3 P, const in mat3 mInv, const in vec3 rectCoords[ 4 ] ) {
	vec3 v1 = rectCoords[ 1 ] - rectCoords[ 0 ];
	vec3 v2 = rectCoords[ 3 ] - rectCoords[ 0 ];
	vec3 lightNormal = cross( v1, v2 );
	if( dot( lightNormal, P - rectCoords[ 0 ] ) < 0.0 ) return vec3( 0.0 );
	vec3 T1, T2;
	T1 = normalize( V - N * dot( V, N ) );
	T2 = - cross( N, T1 );
	mat3 mat = mInv * transposeMat3( mat3( T1, T2, N ) );
	vec3 coords[ 4 ];
	coords[ 0 ] = mat * ( rectCoords[ 0 ] - P );
	coords[ 1 ] = mat * ( rectCoords[ 1 ] - P );
	coords[ 2 ] = mat * ( rectCoords[ 2 ] - P );
	coords[ 3 ] = mat * ( rectCoords[ 3 ] - P );
	coords[ 0 ] = normalize( coords[ 0 ] );
	coords[ 1 ] = normalize( coords[ 1 ] );
	coords[ 2 ] = normalize( coords[ 2 ] );
	coords[ 3 ] = normalize( coords[ 3 ] );
	vec3 vectorFormFactor = vec3( 0.0 );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 0 ], coords[ 1 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 1 ], coords[ 2 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 2 ], coords[ 3 ] );
	vectorFormFactor += LTC_EdgeVectorFormFactor( coords[ 3 ], coords[ 0 ] );
	float result = LTC_ClippedSphereFormFactor( vectorFormFactor );
	return vec3( result );
}
#if defined( USE_SHEEN )
float D_Charlie( float roughness, float dotNH ) {
	float alpha = pow2( roughness );
	float invAlpha = 1.0 / alpha;
	float cos2h = dotNH * dotNH;
	float sin2h = max( 1.0 - cos2h, 0.0078125 );
	return ( 2.0 + invAlpha ) * pow( sin2h, invAlpha * 0.5 ) / ( 2.0 * PI );
}
float V_Neubelt( float dotNV, float dotNL ) {
	return saturate( 1.0 / ( 4.0 * ( dotNL + dotNV - dotNL * dotNV ) ) );
}
vec3 BRDF_Sheen( const in vec3 lightDir, const in vec3 viewDir, const in vec3 normal, vec3 sheenColor, const in float sheenRoughness ) {
	vec3 halfDir = normalize( lightDir + viewDir );
	float dotNL = saturate( dot( normal, lightDir ) );
	float dotNV = saturate( dot( normal, viewDir ) );
	float dotNH = saturate( dot( normal, halfDir ) );
	float D = D_Charlie( sheenRoughness, dotNH );
	float V = V_Neubelt( dotNV, dotNL );
	return sheenColor * ( D * V );
}
#endif
float IBLSheenBRDF( const in vec3 normal, const in vec3 viewDir, const in float roughness ) {
	float dotNV = saturate( dot( normal, viewDir ) );
	float r2 = roughness * roughness;
	float a = roughness < 0.25 ? -339.2 * r2 + 161.4 * roughness - 25.9 : -8.48 * r2 + 14.3 * roughness - 9.95;
	float b = roughness < 0.25 ? 44.0 * r2 - 23.7 * roughness + 3.26 : 1.97 * r2 - 3.27 * roughness + 0.72;
	float DG = exp( a * dotNV + b ) + ( roughness < 0.25 ? 0.0 : 0.1 * ( roughness - 0.25 ) );
	return saturate( DG * RECIPROCAL_PI );
}
vec2 DFGApprox( const in vec3 normal, const in vec3 viewDir, const in float roughness ) {
	float dotNV = saturate( dot( normal, viewDir ) );
	const vec4 c0 = vec4( - 1, - 0.0275, - 0.572, 0.022 );
	const vec4 c1 = vec4( 1, 0.0425, 1.04, - 0.04 );
	vec4 r = roughness * c0 + c1;
	float a004 = min( r.x * r.x, exp2( - 9.28 * dotNV ) ) * r.x + r.y;
	vec2 fab = vec2( - 1.04, 1.04 ) * a004 + r.zw;
	return fab;
}
vec3 EnvironmentBRDF( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float roughness ) {
	vec2 fab = DFGApprox( normal, viewDir, roughness );
	return specularColor * fab.x + specularF90 * fab.y;
}
#ifdef USE_IRIDESCENCE
void computeMultiscatteringIridescence( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float iridescence, const in vec3 iridescenceF0, const in float roughness, inout vec3 singleScatter, inout vec3 multiScatter ) {
#else
void computeMultiscattering( const in vec3 normal, const in vec3 viewDir, const in vec3 specularColor, const in float specularF90, const in float roughness, inout vec3 singleScatter, inout vec3 multiScatter ) {
#endif
	vec2 fab = DFGApprox( normal, viewDir, roughness );
	#ifdef USE_IRIDESCENCE
		vec3 Fr = mix( specularColor, iridescenceF0, iridescence );
	#else
		vec3 Fr = specularColor;
	#endif
	vec3 FssEss = Fr * fab.x + specularF90 * fab.y;
	float Ess = fab.x + fab.y;
	float Ems = 1.0 - Ess;
	vec3 Favg = Fr + ( 1.0 - Fr ) * 0.047619;	vec3 Fms = FssEss * Favg / ( 1.0 - Ems * Favg );
	singleScatter += FssEss;
	multiScatter += Fms * Ems;
}
#if NUM_RECT_AREA_LIGHTS > 0
	void RE_Direct_RectArea_Physical( const in RectAreaLight rectAreaLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
		vec3 normal = geometryNormal;
		vec3 viewDir = geometryViewDir;
		vec3 position = geometryPosition;
		vec3 lightPos = rectAreaLight.position;
		vec3 halfWidth = rectAreaLight.halfWidth;
		vec3 halfHeight = rectAreaLight.halfHeight;
		vec3 lightColor = rectAreaLight.color;
		float roughness = material.roughness;
		vec3 rectCoords[ 4 ];
		rectCoords[ 0 ] = lightPos + halfWidth - halfHeight;		rectCoords[ 1 ] = lightPos - halfWidth - halfHeight;
		rectCoords[ 2 ] = lightPos - halfWidth + halfHeight;
		rectCoords[ 3 ] = lightPos + halfWidth + halfHeight;
		vec2 uv = LTC_Uv( normal, viewDir, roughness );
		vec4 t1 = texture2D( ltc_1, uv );
		vec4 t2 = texture2D( ltc_2, uv );
		mat3 mInv = mat3(
			vec3( t1.x, 0, t1.y ),
			vec3(    0, 1,    0 ),
			vec3( t1.z, 0, t1.w )
		);
		vec3 fresnel = ( material.specularColor * t2.x + ( vec3( 1.0 ) - material.specularColor ) * t2.y );
		reflectedLight.directSpecular += lightColor * fresnel * LTC_Evaluate( normal, viewDir, position, mInv, rectCoords );
		reflectedLight.directDiffuse += lightColor * material.diffuseColor * LTC_Evaluate( normal, viewDir, position, mat3( 1.0 ), rectCoords );
	}
#endif
void RE_Direct_Physical( const in IncidentLight directLight, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
	float dotNL = saturate( dot( geometryNormal, directLight.direction ) );
	vec3 irradiance = dotNL * directLight.color;
	#ifdef USE_CLEARCOAT
		float dotNLcc = saturate( dot( geometryClearcoatNormal, directLight.direction ) );
		vec3 ccIrradiance = dotNLcc * directLight.color;
		clearcoatSpecularDirect += ccIrradiance * BRDF_GGX_Clearcoat( directLight.direction, geometryViewDir, geometryClearcoatNormal, material );
	#endif
	#ifdef USE_SHEEN
		sheenSpecularDirect += irradiance * BRDF_Sheen( directLight.direction, geometryViewDir, geometryNormal, material.sheenColor, material.sheenRoughness );
	#endif
	reflectedLight.directSpecular += irradiance * BRDF_GGX( directLight.direction, geometryViewDir, geometryNormal, material );
	reflectedLight.directDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectDiffuse_Physical( const in vec3 irradiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight ) {
	reflectedLight.indirectDiffuse += irradiance * BRDF_Lambert( material.diffuseColor );
}
void RE_IndirectSpecular_Physical( const in vec3 radiance, const in vec3 irradiance, const in vec3 clearcoatRadiance, const in vec3 geometryPosition, const in vec3 geometryNormal, const in vec3 geometryViewDir, const in vec3 geometryClearcoatNormal, const in PhysicalMaterial material, inout ReflectedLight reflectedLight) {
	#ifdef USE_CLEARCOAT
		clearcoatSpecularIndirect += clearcoatRadiance * EnvironmentBRDF( geometryClearcoatNormal, geometryViewDir, material.clearcoatF0, material.clearcoatF90, material.clearcoatRoughness );
	#endif
	#ifdef USE_SHEEN
		sheenSpecularIndirect += irradiance * material.sheenColor * IBLSheenBRDF( geometryNormal, geometryViewDir, material.sheenRoughness );
	#endif
	vec3 singleScattering = vec3( 0.0 );
	vec3 multiScattering = vec3( 0.0 );
	vec3 cosineWeightedIrradiance = irradiance * RECIPROCAL_PI;
	#ifdef USE_IRIDESCENCE
		computeMultiscatteringIridescence( geometryNormal, geometryViewDir, material.specularColor, material.specularF90, material.iridescence, material.iridescenceFresnel, material.roughness, singleScattering, multiScattering );
	#else
		computeMultiscattering( geometryNormal, geometryViewDir, material.specularColor, material.specularF90, material.roughness, singleScattering, multiScattering );
	#endif
	vec3 totalScattering = singleScattering + multiScattering;
	vec3 diffuse = material.diffuseColor * ( 1.0 - max( max( totalScattering.r, totalScattering.g ), totalScattering.b ) );
	reflectedLight.indirectSpecular += radiance * singleScattering;
	reflectedLight.indirectSpecular += multiScattering * cosineWeightedIrradiance;
	reflectedLight.indirectDiffuse += diffuse * cosineWeightedIrradiance;
}
#define RE_Direct				RE_Direct_Physical
#define RE_Direct_RectArea		RE_Direct_RectArea_Physical
#define RE_IndirectDiffuse		RE_IndirectDiffuse_Physical
#define RE_IndirectSpecular		RE_IndirectSpecular_Physical
float computeSpecularOcclusion( const in float dotNV, const in float ambientOcclusion, const in float roughness ) {
	return saturate( pow( dotNV + ambientOcclusion, exp2( - 16.0 * roughness - 1.0 ) ) - 1.0 + ambientOcclusion );
}`,zp=`
vec3 geometryPosition = - vViewPosition;
vec3 geometryNormal = normal;
vec3 geometryViewDir = ( isOrthographic ) ? vec3( 0, 0, 1 ) : normalize( vViewPosition );
vec3 geometryClearcoatNormal = vec3( 0.0 );
#ifdef USE_CLEARCOAT
	geometryClearcoatNormal = clearcoatNormal;
#endif
#ifdef USE_IRIDESCENCE
	float dotNVi = saturate( dot( normal, geometryViewDir ) );
	if ( material.iridescenceThickness == 0.0 ) {
		material.iridescence = 0.0;
	} else {
		material.iridescence = saturate( material.iridescence );
	}
	if ( material.iridescence > 0.0 ) {
		material.iridescenceFresnel = evalIridescence( 1.0, material.iridescenceIOR, dotNVi, material.iridescenceThickness, material.specularColor );
		material.iridescenceF0 = Schlick_to_F0( material.iridescenceFresnel, 1.0, dotNVi );
	}
#endif
IncidentLight directLight;
#if ( NUM_POINT_LIGHTS > 0 ) && defined( RE_Direct )
	PointLight pointLight;
	#if defined( USE_SHADOWMAP ) && NUM_POINT_LIGHT_SHADOWS > 0
	PointLightShadow pointLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_POINT_LIGHTS; i ++ ) {
		pointLight = pointLights[ i ];
		getPointLightInfo( pointLight, geometryPosition, directLight );
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_POINT_LIGHT_SHADOWS )
		pointLightShadow = pointLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getPointShadow( pointShadowMap[ i ], pointLightShadow.shadowMapSize, pointLightShadow.shadowIntensity, pointLightShadow.shadowBias, pointLightShadow.shadowRadius, vPointShadowCoord[ i ], pointLightShadow.shadowCameraNear, pointLightShadow.shadowCameraFar ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_SPOT_LIGHTS > 0 ) && defined( RE_Direct )
	SpotLight spotLight;
	vec4 spotColor;
	vec3 spotLightCoord;
	bool inSpotLightMap;
	#if defined( USE_SHADOWMAP ) && NUM_SPOT_LIGHT_SHADOWS > 0
	SpotLightShadow spotLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHTS; i ++ ) {
		spotLight = spotLights[ i ];
		getSpotLightInfo( spotLight, geometryPosition, directLight );
		#if ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS )
		#define SPOT_LIGHT_MAP_INDEX UNROLLED_LOOP_INDEX
		#elif ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
		#define SPOT_LIGHT_MAP_INDEX NUM_SPOT_LIGHT_MAPS
		#else
		#define SPOT_LIGHT_MAP_INDEX ( UNROLLED_LOOP_INDEX - NUM_SPOT_LIGHT_SHADOWS + NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS )
		#endif
		#if ( SPOT_LIGHT_MAP_INDEX < NUM_SPOT_LIGHT_MAPS )
			spotLightCoord = vSpotLightCoord[ i ].xyz / vSpotLightCoord[ i ].w;
			inSpotLightMap = all( lessThan( abs( spotLightCoord * 2. - 1. ), vec3( 1.0 ) ) );
			spotColor = texture2D( spotLightMap[ SPOT_LIGHT_MAP_INDEX ], spotLightCoord.xy );
			directLight.color = inSpotLightMap ? directLight.color * spotColor.rgb : directLight.color;
		#endif
		#undef SPOT_LIGHT_MAP_INDEX
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
		spotLightShadow = spotLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getShadow( spotShadowMap[ i ], spotLightShadow.shadowMapSize, spotLightShadow.shadowIntensity, spotLightShadow.shadowBias, spotLightShadow.shadowRadius, vSpotLightCoord[ i ] ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_DIR_LIGHTS > 0 ) && defined( RE_Direct )
	DirectionalLight directionalLight;
	#if defined( USE_SHADOWMAP ) && NUM_DIR_LIGHT_SHADOWS > 0
	DirectionalLightShadow directionalLightShadow;
	#endif
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_DIR_LIGHTS; i ++ ) {
		directionalLight = directionalLights[ i ];
		getDirectionalLightInfo( directionalLight, directLight );
		#if defined( USE_SHADOWMAP ) && ( UNROLLED_LOOP_INDEX < NUM_DIR_LIGHT_SHADOWS )
		directionalLightShadow = directionalLightShadows[ i ];
		directLight.color *= ( directLight.visible && receiveShadow ) ? getShadow( directionalShadowMap[ i ], directionalLightShadow.shadowMapSize, directionalLightShadow.shadowIntensity, directionalLightShadow.shadowBias, directionalLightShadow.shadowRadius, vDirectionalShadowCoord[ i ] ) : 1.0;
		#endif
		RE_Direct( directLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if ( NUM_RECT_AREA_LIGHTS > 0 ) && defined( RE_Direct_RectArea )
	RectAreaLight rectAreaLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_RECT_AREA_LIGHTS; i ++ ) {
		rectAreaLight = rectAreaLights[ i ];
		RE_Direct_RectArea( rectAreaLight, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
	}
	#pragma unroll_loop_end
#endif
#if defined( RE_IndirectDiffuse )
	vec3 iblIrradiance = vec3( 0.0 );
	vec3 irradiance = getAmbientLightIrradiance( ambientLightColor );
	#if defined( USE_LIGHT_PROBES )
		irradiance += getLightProbeIrradiance( lightProbe, geometryNormal );
	#endif
	#if ( NUM_HEMI_LIGHTS > 0 )
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_HEMI_LIGHTS; i ++ ) {
			irradiance += getHemisphereLightIrradiance( hemisphereLights[ i ], geometryNormal );
		}
		#pragma unroll_loop_end
	#endif
#endif
#if defined( RE_IndirectSpecular )
	vec3 radiance = vec3( 0.0 );
	vec3 clearcoatRadiance = vec3( 0.0 );
#endif`,kp=`#if defined( RE_IndirectDiffuse )
	#ifdef USE_LIGHTMAP
		vec4 lightMapTexel = texture2D( lightMap, vLightMapUv );
		vec3 lightMapIrradiance = lightMapTexel.rgb * lightMapIntensity;
		irradiance += lightMapIrradiance;
	#endif
	#if defined( USE_ENVMAP ) && defined( STANDARD ) && defined( ENVMAP_TYPE_CUBE_UV )
		iblIrradiance += getIBLIrradiance( geometryNormal );
	#endif
#endif
#if defined( USE_ENVMAP ) && defined( RE_IndirectSpecular )
	#ifdef USE_ANISOTROPY
		radiance += getIBLAnisotropyRadiance( geometryViewDir, geometryNormal, material.roughness, material.anisotropyB, material.anisotropy );
	#else
		radiance += getIBLRadiance( geometryViewDir, geometryNormal, material.roughness );
	#endif
	#ifdef USE_CLEARCOAT
		clearcoatRadiance += getIBLRadiance( geometryViewDir, geometryClearcoatNormal, material.clearcoatRoughness );
	#endif
#endif`,Hp=`#if defined( RE_IndirectDiffuse )
	RE_IndirectDiffuse( irradiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif
#if defined( RE_IndirectSpecular )
	RE_IndirectSpecular( radiance, iblIrradiance, clearcoatRadiance, geometryPosition, geometryNormal, geometryViewDir, geometryClearcoatNormal, material, reflectedLight );
#endif`,Vp=`#if defined( USE_LOGARITHMIC_DEPTH_BUFFER )
	gl_FragDepth = vIsPerspective == 0.0 ? gl_FragCoord.z : log2( vFragDepth ) * logDepthBufFC * 0.5;
#endif`,Gp=`#if defined( USE_LOGARITHMIC_DEPTH_BUFFER )
	uniform float logDepthBufFC;
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,jp=`#ifdef USE_LOGARITHMIC_DEPTH_BUFFER
	varying float vFragDepth;
	varying float vIsPerspective;
#endif`,Wp=`#ifdef USE_LOGARITHMIC_DEPTH_BUFFER
	vFragDepth = 1.0 + gl_Position.w;
	vIsPerspective = float( isPerspectiveMatrix( projectionMatrix ) );
#endif`,Xp=`#ifdef USE_MAP
	vec4 sampledDiffuseColor = texture2D( map, vMapUv );
	#ifdef DECODE_VIDEO_TEXTURE
		sampledDiffuseColor = sRGBTransferEOTF( sampledDiffuseColor );
	#endif
	diffuseColor *= sampledDiffuseColor;
#endif`,qp=`#ifdef USE_MAP
	uniform sampler2D map;
#endif`,Yp=`#if defined( USE_MAP ) || defined( USE_ALPHAMAP )
	#if defined( USE_POINTS_UV )
		vec2 uv = vUv;
	#else
		vec2 uv = ( uvTransform * vec3( gl_PointCoord.x, 1.0 - gl_PointCoord.y, 1 ) ).xy;
	#endif
#endif
#ifdef USE_MAP
	diffuseColor *= texture2D( map, uv );
#endif
#ifdef USE_ALPHAMAP
	diffuseColor.a *= texture2D( alphaMap, uv ).g;
#endif`,Zp=`#if defined( USE_POINTS_UV )
	varying vec2 vUv;
#else
	#if defined( USE_MAP ) || defined( USE_ALPHAMAP )
		uniform mat3 uvTransform;
	#endif
#endif
#ifdef USE_MAP
	uniform sampler2D map;
#endif
#ifdef USE_ALPHAMAP
	uniform sampler2D alphaMap;
#endif`,Kp=`float metalnessFactor = metalness;
#ifdef USE_METALNESSMAP
	vec4 texelMetalness = texture2D( metalnessMap, vMetalnessMapUv );
	metalnessFactor *= texelMetalness.b;
#endif`,Jp=`#ifdef USE_METALNESSMAP
	uniform sampler2D metalnessMap;
#endif`,$p=`#ifdef USE_INSTANCING_MORPH
	float morphTargetInfluences[ MORPHTARGETS_COUNT ];
	float morphTargetBaseInfluence = texelFetch( morphTexture, ivec2( 0, gl_InstanceID ), 0 ).r;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		morphTargetInfluences[i] =  texelFetch( morphTexture, ivec2( i + 1, gl_InstanceID ), 0 ).r;
	}
#endif`,Qp=`#if defined( USE_MORPHCOLORS )
	vColor *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		#if defined( USE_COLOR_ALPHA )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ) * morphTargetInfluences[ i ];
		#elif defined( USE_COLOR )
			if ( morphTargetInfluences[ i ] != 0.0 ) vColor += getMorph( gl_VertexID, i, 2 ).rgb * morphTargetInfluences[ i ];
		#endif
	}
#endif`,em=`#ifdef USE_MORPHNORMALS
	objectNormal *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) objectNormal += getMorph( gl_VertexID, i, 1 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,tm=`#ifdef USE_MORPHTARGETS
	#ifndef USE_INSTANCING_MORPH
		uniform float morphTargetBaseInfluence;
		uniform float morphTargetInfluences[ MORPHTARGETS_COUNT ];
	#endif
	uniform sampler2DArray morphTargetsTexture;
	uniform ivec2 morphTargetsTextureSize;
	vec4 getMorph( const in int vertexIndex, const in int morphTargetIndex, const in int offset ) {
		int texelIndex = vertexIndex * MORPHTARGETS_TEXTURE_STRIDE + offset;
		int y = texelIndex / morphTargetsTextureSize.x;
		int x = texelIndex - y * morphTargetsTextureSize.x;
		ivec3 morphUV = ivec3( x, y, morphTargetIndex );
		return texelFetch( morphTargetsTexture, morphUV, 0 );
	}
#endif`,nm=`#ifdef USE_MORPHTARGETS
	transformed *= morphTargetBaseInfluence;
	for ( int i = 0; i < MORPHTARGETS_COUNT; i ++ ) {
		if ( morphTargetInfluences[ i ] != 0.0 ) transformed += getMorph( gl_VertexID, i, 0 ).xyz * morphTargetInfluences[ i ];
	}
#endif`,im=`float faceDirection = gl_FrontFacing ? 1.0 : - 1.0;
#ifdef FLAT_SHADED
	vec3 fdx = dFdx( vViewPosition );
	vec3 fdy = dFdy( vViewPosition );
	vec3 normal = normalize( cross( fdx, fdy ) );
#else
	vec3 normal = normalize( vNormal );
	#ifdef DOUBLE_SIDED
		normal *= faceDirection;
	#endif
#endif
#if defined( USE_NORMALMAP_TANGENTSPACE ) || defined( USE_CLEARCOAT_NORMALMAP ) || defined( USE_ANISOTROPY )
	#ifdef USE_TANGENT
		mat3 tbn = mat3( normalize( vTangent ), normalize( vBitangent ), normal );
	#else
		mat3 tbn = getTangentFrame( - vViewPosition, normal,
		#if defined( USE_NORMALMAP )
			vNormalMapUv
		#elif defined( USE_CLEARCOAT_NORMALMAP )
			vClearcoatNormalMapUv
		#else
			vUv
		#endif
		);
	#endif
	#if defined( DOUBLE_SIDED ) && ! defined( FLAT_SHADED )
		tbn[0] *= faceDirection;
		tbn[1] *= faceDirection;
	#endif
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	#ifdef USE_TANGENT
		mat3 tbn2 = mat3( normalize( vTangent ), normalize( vBitangent ), normal );
	#else
		mat3 tbn2 = getTangentFrame( - vViewPosition, normal, vClearcoatNormalMapUv );
	#endif
	#if defined( DOUBLE_SIDED ) && ! defined( FLAT_SHADED )
		tbn2[0] *= faceDirection;
		tbn2[1] *= faceDirection;
	#endif
#endif
vec3 nonPerturbedNormal = normal;`,sm=`#ifdef USE_NORMALMAP_OBJECTSPACE
	normal = texture2D( normalMap, vNormalMapUv ).xyz * 2.0 - 1.0;
	#ifdef FLIP_SIDED
		normal = - normal;
	#endif
	#ifdef DOUBLE_SIDED
		normal = normal * faceDirection;
	#endif
	normal = normalize( normalMatrix * normal );
#elif defined( USE_NORMALMAP_TANGENTSPACE )
	vec3 mapN = texture2D( normalMap, vNormalMapUv ).xyz * 2.0 - 1.0;
	mapN.xy *= normalScale;
	normal = normalize( tbn * mapN );
#elif defined( USE_BUMPMAP )
	normal = perturbNormalArb( - vViewPosition, normal, dHdxy_fwd(), faceDirection );
#endif`,rm=`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,om=`#ifndef FLAT_SHADED
	varying vec3 vNormal;
	#ifdef USE_TANGENT
		varying vec3 vTangent;
		varying vec3 vBitangent;
	#endif
#endif`,am=`#ifndef FLAT_SHADED
	vNormal = normalize( transformedNormal );
	#ifdef USE_TANGENT
		vTangent = normalize( transformedTangent );
		vBitangent = normalize( cross( vNormal, vTangent ) * tangent.w );
	#endif
#endif`,cm=`#ifdef USE_NORMALMAP
	uniform sampler2D normalMap;
	uniform vec2 normalScale;
#endif
#ifdef USE_NORMALMAP_OBJECTSPACE
	uniform mat3 normalMatrix;
#endif
#if ! defined ( USE_TANGENT ) && ( defined ( USE_NORMALMAP_TANGENTSPACE ) || defined ( USE_CLEARCOAT_NORMALMAP ) || defined( USE_ANISOTROPY ) )
	mat3 getTangentFrame( vec3 eye_pos, vec3 surf_norm, vec2 uv ) {
		vec3 q0 = dFdx( eye_pos.xyz );
		vec3 q1 = dFdy( eye_pos.xyz );
		vec2 st0 = dFdx( uv.st );
		vec2 st1 = dFdy( uv.st );
		vec3 N = surf_norm;
		vec3 q1perp = cross( q1, N );
		vec3 q0perp = cross( N, q0 );
		vec3 T = q1perp * st0.x + q0perp * st1.x;
		vec3 B = q1perp * st0.y + q0perp * st1.y;
		float det = max( dot( T, T ), dot( B, B ) );
		float scale = ( det == 0.0 ) ? 0.0 : inversesqrt( det );
		return mat3( T * scale, B * scale, N );
	}
#endif`,lm=`#ifdef USE_CLEARCOAT
	vec3 clearcoatNormal = nonPerturbedNormal;
#endif`,dm=`#ifdef USE_CLEARCOAT_NORMALMAP
	vec3 clearcoatMapN = texture2D( clearcoatNormalMap, vClearcoatNormalMapUv ).xyz * 2.0 - 1.0;
	clearcoatMapN.xy *= clearcoatNormalScale;
	clearcoatNormal = normalize( tbn2 * clearcoatMapN );
#endif`,um=`#ifdef USE_CLEARCOATMAP
	uniform sampler2D clearcoatMap;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	uniform sampler2D clearcoatNormalMap;
	uniform vec2 clearcoatNormalScale;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	uniform sampler2D clearcoatRoughnessMap;
#endif`,hm=`#ifdef USE_IRIDESCENCEMAP
	uniform sampler2D iridescenceMap;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	uniform sampler2D iridescenceThicknessMap;
#endif`,fm=`#ifdef OPAQUE
diffuseColor.a = 1.0;
#endif
#ifdef USE_TRANSMISSION
diffuseColor.a *= material.transmissionAlpha;
#endif
gl_FragColor = vec4( outgoingLight, diffuseColor.a );`,pm=`vec3 packNormalToRGB( const in vec3 normal ) {
	return normalize( normal ) * 0.5 + 0.5;
}
vec3 unpackRGBToNormal( const in vec3 rgb ) {
	return 2.0 * rgb.xyz - 1.0;
}
const float PackUpscale = 256. / 255.;const float UnpackDownscale = 255. / 256.;const float ShiftRight8 = 1. / 256.;
const float Inv255 = 1. / 255.;
const vec4 PackFactors = vec4( 1.0, 256.0, 256.0 * 256.0, 256.0 * 256.0 * 256.0 );
const vec2 UnpackFactors2 = vec2( UnpackDownscale, 1.0 / PackFactors.g );
const vec3 UnpackFactors3 = vec3( UnpackDownscale / PackFactors.rg, 1.0 / PackFactors.b );
const vec4 UnpackFactors4 = vec4( UnpackDownscale / PackFactors.rgb, 1.0 / PackFactors.a );
vec4 packDepthToRGBA( const in float v ) {
	if( v <= 0.0 )
		return vec4( 0., 0., 0., 0. );
	if( v >= 1.0 )
		return vec4( 1., 1., 1., 1. );
	float vuf;
	float af = modf( v * PackFactors.a, vuf );
	float bf = modf( vuf * ShiftRight8, vuf );
	float gf = modf( vuf * ShiftRight8, vuf );
	return vec4( vuf * Inv255, gf * PackUpscale, bf * PackUpscale, af );
}
vec3 packDepthToRGB( const in float v ) {
	if( v <= 0.0 )
		return vec3( 0., 0., 0. );
	if( v >= 1.0 )
		return vec3( 1., 1., 1. );
	float vuf;
	float bf = modf( v * PackFactors.b, vuf );
	float gf = modf( vuf * ShiftRight8, vuf );
	return vec3( vuf * Inv255, gf * PackUpscale, bf );
}
vec2 packDepthToRG( const in float v ) {
	if( v <= 0.0 )
		return vec2( 0., 0. );
	if( v >= 1.0 )
		return vec2( 1., 1. );
	float vuf;
	float gf = modf( v * 256., vuf );
	return vec2( vuf * Inv255, gf );
}
float unpackRGBAToDepth( const in vec4 v ) {
	return dot( v, UnpackFactors4 );
}
float unpackRGBToDepth( const in vec3 v ) {
	return dot( v, UnpackFactors3 );
}
float unpackRGToDepth( const in vec2 v ) {
	return v.r * UnpackFactors2.r + v.g * UnpackFactors2.g;
}
vec4 pack2HalfToRGBA( const in vec2 v ) {
	vec4 r = vec4( v.x, fract( v.x * 255.0 ), v.y, fract( v.y * 255.0 ) );
	return vec4( r.x - r.y / 255.0, r.y, r.z - r.w / 255.0, r.w );
}
vec2 unpackRGBATo2Half( const in vec4 v ) {
	return vec2( v.x + ( v.y / 255.0 ), v.z + ( v.w / 255.0 ) );
}
float viewZToOrthographicDepth( const in float viewZ, const in float near, const in float far ) {
	return ( viewZ + near ) / ( near - far );
}
float orthographicDepthToViewZ( const in float depth, const in float near, const in float far ) {
	return depth * ( near - far ) - near;
}
float viewZToPerspectiveDepth( const in float viewZ, const in float near, const in float far ) {
	return ( ( near + viewZ ) * far ) / ( ( far - near ) * viewZ );
}
float perspectiveDepthToViewZ( const in float depth, const in float near, const in float far ) {
	return ( near * far ) / ( ( far - near ) * depth - far );
}`,mm=`#ifdef PREMULTIPLIED_ALPHA
	gl_FragColor.rgb *= gl_FragColor.a;
#endif`,gm=`vec4 mvPosition = vec4( transformed, 1.0 );
#ifdef USE_BATCHING
	mvPosition = batchingMatrix * mvPosition;
#endif
#ifdef USE_INSTANCING
	mvPosition = instanceMatrix * mvPosition;
#endif
mvPosition = modelViewMatrix * mvPosition;
gl_Position = projectionMatrix * mvPosition;`,_m=`#ifdef DITHERING
	gl_FragColor.rgb = dithering( gl_FragColor.rgb );
#endif`,xm=`#ifdef DITHERING
	vec3 dithering( vec3 color ) {
		float grid_position = rand( gl_FragCoord.xy );
		vec3 dither_shift_RGB = vec3( 0.25 / 255.0, -0.25 / 255.0, 0.25 / 255.0 );
		dither_shift_RGB = mix( 2.0 * dither_shift_RGB, -2.0 * dither_shift_RGB, grid_position );
		return color + dither_shift_RGB;
	}
#endif`,ym=`float roughnessFactor = roughness;
#ifdef USE_ROUGHNESSMAP
	vec4 texelRoughness = texture2D( roughnessMap, vRoughnessMapUv );
	roughnessFactor *= texelRoughness.g;
#endif`,vm=`#ifdef USE_ROUGHNESSMAP
	uniform sampler2D roughnessMap;
#endif`,bm=`#if NUM_SPOT_LIGHT_COORDS > 0
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#if NUM_SPOT_LIGHT_MAPS > 0
	uniform sampler2D spotLightMap[ NUM_SPOT_LIGHT_MAPS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
		uniform sampler2D directionalShadowMap[ NUM_DIR_LIGHT_SHADOWS ];
		varying vec4 vDirectionalShadowCoord[ NUM_DIR_LIGHT_SHADOWS ];
		struct DirectionalLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform DirectionalLightShadow directionalLightShadows[ NUM_DIR_LIGHT_SHADOWS ];
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
		uniform sampler2D spotShadowMap[ NUM_SPOT_LIGHT_SHADOWS ];
		struct SpotLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform SpotLightShadow spotLightShadows[ NUM_SPOT_LIGHT_SHADOWS ];
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		uniform sampler2D pointShadowMap[ NUM_POINT_LIGHT_SHADOWS ];
		varying vec4 vPointShadowCoord[ NUM_POINT_LIGHT_SHADOWS ];
		struct PointLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
			float shadowCameraNear;
			float shadowCameraFar;
		};
		uniform PointLightShadow pointLightShadows[ NUM_POINT_LIGHT_SHADOWS ];
	#endif
	float texture2DCompare( sampler2D depths, vec2 uv, float compare ) {
		float depth = unpackRGBAToDepth( texture2D( depths, uv ) );
		#ifdef USE_REVERSED_DEPTH_BUFFER
			return step( depth, compare );
		#else
			return step( compare, depth );
		#endif
	}
	vec2 texture2DDistribution( sampler2D shadow, vec2 uv ) {
		return unpackRGBATo2Half( texture2D( shadow, uv ) );
	}
	float VSMShadow( sampler2D shadow, vec2 uv, float compare ) {
		float occlusion = 1.0;
		vec2 distribution = texture2DDistribution( shadow, uv );
		#ifdef USE_REVERSED_DEPTH_BUFFER
			float hard_shadow = step( distribution.x, compare );
		#else
			float hard_shadow = step( compare, distribution.x );
		#endif
		if ( hard_shadow != 1.0 ) {
			float distance = compare - distribution.x;
			float variance = max( 0.00000, distribution.y * distribution.y );
			float softness_probability = variance / (variance + distance * distance );			softness_probability = clamp( ( softness_probability - 0.3 ) / ( 0.95 - 0.3 ), 0.0, 1.0 );			occlusion = clamp( max( hard_shadow, softness_probability ), 0.0, 1.0 );
		}
		return occlusion;
	}
	float getShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord ) {
		float shadow = 1.0;
		shadowCoord.xyz /= shadowCoord.w;
		shadowCoord.z += shadowBias;
		bool inFrustum = shadowCoord.x >= 0.0 && shadowCoord.x <= 1.0 && shadowCoord.y >= 0.0 && shadowCoord.y <= 1.0;
		bool frustumTest = inFrustum && shadowCoord.z <= 1.0;
		if ( frustumTest ) {
		#if defined( SHADOWMAP_TYPE_PCF )
			vec2 texelSize = vec2( 1.0 ) / shadowMapSize;
			float dx0 = - texelSize.x * shadowRadius;
			float dy0 = - texelSize.y * shadowRadius;
			float dx1 = + texelSize.x * shadowRadius;
			float dy1 = + texelSize.y * shadowRadius;
			float dx2 = dx0 / 2.0;
			float dy2 = dy0 / 2.0;
			float dx3 = dx1 / 2.0;
			float dy3 = dy1 / 2.0;
			shadow = (
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, dy0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, dy2 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy, shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx2, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx3, dy3 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx0, dy1 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( 0.0, dy1 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, shadowCoord.xy + vec2( dx1, dy1 ), shadowCoord.z )
			) * ( 1.0 / 17.0 );
		#elif defined( SHADOWMAP_TYPE_PCF_SOFT )
			vec2 texelSize = vec2( 1.0 ) / shadowMapSize;
			float dx = texelSize.x;
			float dy = texelSize.y;
			vec2 uv = shadowCoord.xy;
			vec2 f = fract( uv * shadowMapSize + 0.5 );
			uv -= f * texelSize;
			shadow = (
				texture2DCompare( shadowMap, uv, shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + vec2( dx, 0.0 ), shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + vec2( 0.0, dy ), shadowCoord.z ) +
				texture2DCompare( shadowMap, uv + texelSize, shadowCoord.z ) +
				mix( texture2DCompare( shadowMap, uv + vec2( -dx, 0.0 ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, 0.0 ), shadowCoord.z ),
					 f.x ) +
				mix( texture2DCompare( shadowMap, uv + vec2( -dx, dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, dy ), shadowCoord.z ),
					 f.x ) +
				mix( texture2DCompare( shadowMap, uv + vec2( 0.0, -dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( 0.0, 2.0 * dy ), shadowCoord.z ),
					 f.y ) +
				mix( texture2DCompare( shadowMap, uv + vec2( dx, -dy ), shadowCoord.z ),
					 texture2DCompare( shadowMap, uv + vec2( dx, 2.0 * dy ), shadowCoord.z ),
					 f.y ) +
				mix( mix( texture2DCompare( shadowMap, uv + vec2( -dx, -dy ), shadowCoord.z ),
						  texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, -dy ), shadowCoord.z ),
						  f.x ),
					 mix( texture2DCompare( shadowMap, uv + vec2( -dx, 2.0 * dy ), shadowCoord.z ),
						  texture2DCompare( shadowMap, uv + vec2( 2.0 * dx, 2.0 * dy ), shadowCoord.z ),
						  f.x ),
					 f.y )
			) * ( 1.0 / 9.0 );
		#elif defined( SHADOWMAP_TYPE_VSM )
			shadow = VSMShadow( shadowMap, shadowCoord.xy, shadowCoord.z );
		#else
			shadow = texture2DCompare( shadowMap, shadowCoord.xy, shadowCoord.z );
		#endif
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
	vec2 cubeToUV( vec3 v, float texelSizeY ) {
		vec3 absV = abs( v );
		float scaleToCube = 1.0 / max( absV.x, max( absV.y, absV.z ) );
		absV *= scaleToCube;
		v *= scaleToCube * ( 1.0 - 2.0 * texelSizeY );
		vec2 planar = v.xy;
		float almostATexel = 1.5 * texelSizeY;
		float almostOne = 1.0 - almostATexel;
		if ( absV.z >= almostOne ) {
			if ( v.z > 0.0 )
				planar.x = 4.0 - v.x;
		} else if ( absV.x >= almostOne ) {
			float signX = sign( v.x );
			planar.x = v.z * signX + 2.0 * signX;
		} else if ( absV.y >= almostOne ) {
			float signY = sign( v.y );
			planar.x = v.x + 2.0 * signY + 2.0;
			planar.y = v.z * signY - 2.0;
		}
		return vec2( 0.125, 0.25 ) * planar + vec2( 0.375, 0.75 );
	}
	float getPointShadow( sampler2D shadowMap, vec2 shadowMapSize, float shadowIntensity, float shadowBias, float shadowRadius, vec4 shadowCoord, float shadowCameraNear, float shadowCameraFar ) {
		float shadow = 1.0;
		vec3 lightToPosition = shadowCoord.xyz;
		
		float lightToPositionLength = length( lightToPosition );
		if ( lightToPositionLength - shadowCameraFar <= 0.0 && lightToPositionLength - shadowCameraNear >= 0.0 ) {
			float dp = ( lightToPositionLength - shadowCameraNear ) / ( shadowCameraFar - shadowCameraNear );			dp += shadowBias;
			vec3 bd3D = normalize( lightToPosition );
			vec2 texelSize = vec2( 1.0 ) / ( shadowMapSize * vec2( 4.0, 2.0 ) );
			#if defined( SHADOWMAP_TYPE_PCF ) || defined( SHADOWMAP_TYPE_PCF_SOFT ) || defined( SHADOWMAP_TYPE_VSM )
				vec2 offset = vec2( - 1, 1 ) * shadowRadius * texelSize.y;
				shadow = (
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xyy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yyy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xyx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yyx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xxy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yxy, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.xxx, texelSize.y ), dp ) +
					texture2DCompare( shadowMap, cubeToUV( bd3D + offset.yxx, texelSize.y ), dp )
				) * ( 1.0 / 9.0 );
			#else
				shadow = texture2DCompare( shadowMap, cubeToUV( bd3D, texelSize.y ), dp );
			#endif
		}
		return mix( 1.0, shadow, shadowIntensity );
	}
#endif`,Mm=`#if NUM_SPOT_LIGHT_COORDS > 0
	uniform mat4 spotLightMatrix[ NUM_SPOT_LIGHT_COORDS ];
	varying vec4 vSpotLightCoord[ NUM_SPOT_LIGHT_COORDS ];
#endif
#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
		uniform mat4 directionalShadowMatrix[ NUM_DIR_LIGHT_SHADOWS ];
		varying vec4 vDirectionalShadowCoord[ NUM_DIR_LIGHT_SHADOWS ];
		struct DirectionalLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform DirectionalLightShadow directionalLightShadows[ NUM_DIR_LIGHT_SHADOWS ];
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
		struct SpotLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
		};
		uniform SpotLightShadow spotLightShadows[ NUM_SPOT_LIGHT_SHADOWS ];
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		uniform mat4 pointShadowMatrix[ NUM_POINT_LIGHT_SHADOWS ];
		varying vec4 vPointShadowCoord[ NUM_POINT_LIGHT_SHADOWS ];
		struct PointLightShadow {
			float shadowIntensity;
			float shadowBias;
			float shadowNormalBias;
			float shadowRadius;
			vec2 shadowMapSize;
			float shadowCameraNear;
			float shadowCameraFar;
		};
		uniform PointLightShadow pointLightShadows[ NUM_POINT_LIGHT_SHADOWS ];
	#endif
#endif`,Sm=`#if ( defined( USE_SHADOWMAP ) && ( NUM_DIR_LIGHT_SHADOWS > 0 || NUM_POINT_LIGHT_SHADOWS > 0 ) ) || ( NUM_SPOT_LIGHT_COORDS > 0 )
	vec3 shadowWorldNormal = inverseTransformDirection( transformedNormal, viewMatrix );
	vec4 shadowWorldPosition;
#endif
#if defined( USE_SHADOWMAP )
	#if NUM_DIR_LIGHT_SHADOWS > 0
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_DIR_LIGHT_SHADOWS; i ++ ) {
			shadowWorldPosition = worldPosition + vec4( shadowWorldNormal * directionalLightShadows[ i ].shadowNormalBias, 0 );
			vDirectionalShadowCoord[ i ] = directionalShadowMatrix[ i ] * shadowWorldPosition;
		}
		#pragma unroll_loop_end
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
		#pragma unroll_loop_start
		for ( int i = 0; i < NUM_POINT_LIGHT_SHADOWS; i ++ ) {
			shadowWorldPosition = worldPosition + vec4( shadowWorldNormal * pointLightShadows[ i ].shadowNormalBias, 0 );
			vPointShadowCoord[ i ] = pointShadowMatrix[ i ] * shadowWorldPosition;
		}
		#pragma unroll_loop_end
	#endif
#endif
#if NUM_SPOT_LIGHT_COORDS > 0
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHT_COORDS; i ++ ) {
		shadowWorldPosition = worldPosition;
		#if ( defined( USE_SHADOWMAP ) && UNROLLED_LOOP_INDEX < NUM_SPOT_LIGHT_SHADOWS )
			shadowWorldPosition.xyz += shadowWorldNormal * spotLightShadows[ i ].shadowNormalBias;
		#endif
		vSpotLightCoord[ i ] = spotLightMatrix[ i ] * shadowWorldPosition;
	}
	#pragma unroll_loop_end
#endif`,Em=`float getShadowMask() {
	float shadow = 1.0;
	#ifdef USE_SHADOWMAP
	#if NUM_DIR_LIGHT_SHADOWS > 0
	DirectionalLightShadow directionalLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_DIR_LIGHT_SHADOWS; i ++ ) {
		directionalLight = directionalLightShadows[ i ];
		shadow *= receiveShadow ? getShadow( directionalShadowMap[ i ], directionalLight.shadowMapSize, directionalLight.shadowIntensity, directionalLight.shadowBias, directionalLight.shadowRadius, vDirectionalShadowCoord[ i ] ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#if NUM_SPOT_LIGHT_SHADOWS > 0
	SpotLightShadow spotLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_SPOT_LIGHT_SHADOWS; i ++ ) {
		spotLight = spotLightShadows[ i ];
		shadow *= receiveShadow ? getShadow( spotShadowMap[ i ], spotLight.shadowMapSize, spotLight.shadowIntensity, spotLight.shadowBias, spotLight.shadowRadius, vSpotLightCoord[ i ] ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#if NUM_POINT_LIGHT_SHADOWS > 0
	PointLightShadow pointLight;
	#pragma unroll_loop_start
	for ( int i = 0; i < NUM_POINT_LIGHT_SHADOWS; i ++ ) {
		pointLight = pointLightShadows[ i ];
		shadow *= receiveShadow ? getPointShadow( pointShadowMap[ i ], pointLight.shadowMapSize, pointLight.shadowIntensity, pointLight.shadowBias, pointLight.shadowRadius, vPointShadowCoord[ i ], pointLight.shadowCameraNear, pointLight.shadowCameraFar ) : 1.0;
	}
	#pragma unroll_loop_end
	#endif
	#endif
	return shadow;
}`,Tm=`#ifdef USE_SKINNING
	mat4 boneMatX = getBoneMatrix( skinIndex.x );
	mat4 boneMatY = getBoneMatrix( skinIndex.y );
	mat4 boneMatZ = getBoneMatrix( skinIndex.z );
	mat4 boneMatW = getBoneMatrix( skinIndex.w );
#endif`,wm=`#ifdef USE_SKINNING
	uniform mat4 bindMatrix;
	uniform mat4 bindMatrixInverse;
	uniform highp sampler2D boneTexture;
	mat4 getBoneMatrix( const in float i ) {
		int size = textureSize( boneTexture, 0 ).x;
		int j = int( i ) * 4;
		int x = j % size;
		int y = j / size;
		vec4 v1 = texelFetch( boneTexture, ivec2( x, y ), 0 );
		vec4 v2 = texelFetch( boneTexture, ivec2( x + 1, y ), 0 );
		vec4 v3 = texelFetch( boneTexture, ivec2( x + 2, y ), 0 );
		vec4 v4 = texelFetch( boneTexture, ivec2( x + 3, y ), 0 );
		return mat4( v1, v2, v3, v4 );
	}
#endif`,Am=`#ifdef USE_SKINNING
	vec4 skinVertex = bindMatrix * vec4( transformed, 1.0 );
	vec4 skinned = vec4( 0.0 );
	skinned += boneMatX * skinVertex * skinWeight.x;
	skinned += boneMatY * skinVertex * skinWeight.y;
	skinned += boneMatZ * skinVertex * skinWeight.z;
	skinned += boneMatW * skinVertex * skinWeight.w;
	transformed = ( bindMatrixInverse * skinned ).xyz;
#endif`,Rm=`#ifdef USE_SKINNING
	mat4 skinMatrix = mat4( 0.0 );
	skinMatrix += skinWeight.x * boneMatX;
	skinMatrix += skinWeight.y * boneMatY;
	skinMatrix += skinWeight.z * boneMatZ;
	skinMatrix += skinWeight.w * boneMatW;
	skinMatrix = bindMatrixInverse * skinMatrix * bindMatrix;
	objectNormal = vec4( skinMatrix * vec4( objectNormal, 0.0 ) ).xyz;
	#ifdef USE_TANGENT
		objectTangent = vec4( skinMatrix * vec4( objectTangent, 0.0 ) ).xyz;
	#endif
#endif`,Cm=`float specularStrength;
#ifdef USE_SPECULARMAP
	vec4 texelSpecular = texture2D( specularMap, vSpecularMapUv );
	specularStrength = texelSpecular.r;
#else
	specularStrength = 1.0;
#endif`,Pm=`#ifdef USE_SPECULARMAP
	uniform sampler2D specularMap;
#endif`,Im=`#if defined( TONE_MAPPING )
	gl_FragColor.rgb = toneMapping( gl_FragColor.rgb );
#endif`,Lm=`#ifndef saturate
#define saturate( a ) clamp( a, 0.0, 1.0 )
#endif
uniform float toneMappingExposure;
vec3 LinearToneMapping( vec3 color ) {
	return saturate( toneMappingExposure * color );
}
vec3 ReinhardToneMapping( vec3 color ) {
	color *= toneMappingExposure;
	return saturate( color / ( vec3( 1.0 ) + color ) );
}
vec3 CineonToneMapping( vec3 color ) {
	color *= toneMappingExposure;
	color = max( vec3( 0.0 ), color - 0.004 );
	return pow( ( color * ( 6.2 * color + 0.5 ) ) / ( color * ( 6.2 * color + 1.7 ) + 0.06 ), vec3( 2.2 ) );
}
vec3 RRTAndODTFit( vec3 v ) {
	vec3 a = v * ( v + 0.0245786 ) - 0.000090537;
	vec3 b = v * ( 0.983729 * v + 0.4329510 ) + 0.238081;
	return a / b;
}
vec3 ACESFilmicToneMapping( vec3 color ) {
	const mat3 ACESInputMat = mat3(
		vec3( 0.59719, 0.07600, 0.02840 ),		vec3( 0.35458, 0.90834, 0.13383 ),
		vec3( 0.04823, 0.01566, 0.83777 )
	);
	const mat3 ACESOutputMat = mat3(
		vec3(  1.60475, -0.10208, -0.00327 ),		vec3( -0.53108,  1.10813, -0.07276 ),
		vec3( -0.07367, -0.00605,  1.07602 )
	);
	color *= toneMappingExposure / 0.6;
	color = ACESInputMat * color;
	color = RRTAndODTFit( color );
	color = ACESOutputMat * color;
	return saturate( color );
}
const mat3 LINEAR_REC2020_TO_LINEAR_SRGB = mat3(
	vec3( 1.6605, - 0.1246, - 0.0182 ),
	vec3( - 0.5876, 1.1329, - 0.1006 ),
	vec3( - 0.0728, - 0.0083, 1.1187 )
);
const mat3 LINEAR_SRGB_TO_LINEAR_REC2020 = mat3(
	vec3( 0.6274, 0.0691, 0.0164 ),
	vec3( 0.3293, 0.9195, 0.0880 ),
	vec3( 0.0433, 0.0113, 0.8956 )
);
vec3 agxDefaultContrastApprox( vec3 x ) {
	vec3 x2 = x * x;
	vec3 x4 = x2 * x2;
	return + 15.5 * x4 * x2
		- 40.14 * x4 * x
		+ 31.96 * x4
		- 6.868 * x2 * x
		+ 0.4298 * x2
		+ 0.1191 * x
		- 0.00232;
}
vec3 AgXToneMapping( vec3 color ) {
	const mat3 AgXInsetMatrix = mat3(
		vec3( 0.856627153315983, 0.137318972929847, 0.11189821299995 ),
		vec3( 0.0951212405381588, 0.761241990602591, 0.0767994186031903 ),
		vec3( 0.0482516061458583, 0.101439036467562, 0.811302368396859 )
	);
	const mat3 AgXOutsetMatrix = mat3(
		vec3( 1.1271005818144368, - 0.1413297634984383, - 0.14132976349843826 ),
		vec3( - 0.11060664309660323, 1.157823702216272, - 0.11060664309660294 ),
		vec3( - 0.016493938717834573, - 0.016493938717834257, 1.2519364065950405 )
	);
	const float AgxMinEv = - 12.47393;	const float AgxMaxEv = 4.026069;
	color *= toneMappingExposure;
	color = LINEAR_SRGB_TO_LINEAR_REC2020 * color;
	color = AgXInsetMatrix * color;
	color = max( color, 1e-10 );	color = log2( color );
	color = ( color - AgxMinEv ) / ( AgxMaxEv - AgxMinEv );
	color = clamp( color, 0.0, 1.0 );
	color = agxDefaultContrastApprox( color );
	color = AgXOutsetMatrix * color;
	color = pow( max( vec3( 0.0 ), color ), vec3( 2.2 ) );
	color = LINEAR_REC2020_TO_LINEAR_SRGB * color;
	color = clamp( color, 0.0, 1.0 );
	return color;
}
vec3 NeutralToneMapping( vec3 color ) {
	const float StartCompression = 0.8 - 0.04;
	const float Desaturation = 0.15;
	color *= toneMappingExposure;
	float x = min( color.r, min( color.g, color.b ) );
	float offset = x < 0.08 ? x - 6.25 * x * x : 0.04;
	color -= offset;
	float peak = max( color.r, max( color.g, color.b ) );
	if ( peak < StartCompression ) return color;
	float d = 1. - StartCompression;
	float newPeak = 1. - d * d / ( peak + d - StartCompression );
	color *= newPeak / peak;
	float g = 1. - 1. / ( Desaturation * ( peak - newPeak ) + 1. );
	return mix( color, vec3( newPeak ), g );
}
vec3 CustomToneMapping( vec3 color ) { return color; }`,Dm=`#ifdef USE_TRANSMISSION
	material.transmission = transmission;
	material.transmissionAlpha = 1.0;
	material.thickness = thickness;
	material.attenuationDistance = attenuationDistance;
	material.attenuationColor = attenuationColor;
	#ifdef USE_TRANSMISSIONMAP
		material.transmission *= texture2D( transmissionMap, vTransmissionMapUv ).r;
	#endif
	#ifdef USE_THICKNESSMAP
		material.thickness *= texture2D( thicknessMap, vThicknessMapUv ).g;
	#endif
	vec3 pos = vWorldPosition;
	vec3 v = normalize( cameraPosition - pos );
	vec3 n = inverseTransformDirection( normal, viewMatrix );
	vec4 transmitted = getIBLVolumeRefraction(
		n, v, material.roughness, material.diffuseColor, material.specularColor, material.specularF90,
		pos, modelMatrix, viewMatrix, projectionMatrix, material.dispersion, material.ior, material.thickness,
		material.attenuationColor, material.attenuationDistance );
	material.transmissionAlpha = mix( material.transmissionAlpha, transmitted.a, material.transmission );
	totalDiffuse = mix( totalDiffuse, transmitted.rgb, material.transmission );
#endif`,Nm=`#ifdef USE_TRANSMISSION
	uniform float transmission;
	uniform float thickness;
	uniform float attenuationDistance;
	uniform vec3 attenuationColor;
	#ifdef USE_TRANSMISSIONMAP
		uniform sampler2D transmissionMap;
	#endif
	#ifdef USE_THICKNESSMAP
		uniform sampler2D thicknessMap;
	#endif
	uniform vec2 transmissionSamplerSize;
	uniform sampler2D transmissionSamplerMap;
	uniform mat4 modelMatrix;
	uniform mat4 projectionMatrix;
	varying vec3 vWorldPosition;
	float w0( float a ) {
		return ( 1.0 / 6.0 ) * ( a * ( a * ( - a + 3.0 ) - 3.0 ) + 1.0 );
	}
	float w1( float a ) {
		return ( 1.0 / 6.0 ) * ( a *  a * ( 3.0 * a - 6.0 ) + 4.0 );
	}
	float w2( float a ){
		return ( 1.0 / 6.0 ) * ( a * ( a * ( - 3.0 * a + 3.0 ) + 3.0 ) + 1.0 );
	}
	float w3( float a ) {
		return ( 1.0 / 6.0 ) * ( a * a * a );
	}
	float g0( float a ) {
		return w0( a ) + w1( a );
	}
	float g1( float a ) {
		return w2( a ) + w3( a );
	}
	float h0( float a ) {
		return - 1.0 + w1( a ) / ( w0( a ) + w1( a ) );
	}
	float h1( float a ) {
		return 1.0 + w3( a ) / ( w2( a ) + w3( a ) );
	}
	vec4 bicubic( sampler2D tex, vec2 uv, vec4 texelSize, float lod ) {
		uv = uv * texelSize.zw + 0.5;
		vec2 iuv = floor( uv );
		vec2 fuv = fract( uv );
		float g0x = g0( fuv.x );
		float g1x = g1( fuv.x );
		float h0x = h0( fuv.x );
		float h1x = h1( fuv.x );
		float h0y = h0( fuv.y );
		float h1y = h1( fuv.y );
		vec2 p0 = ( vec2( iuv.x + h0x, iuv.y + h0y ) - 0.5 ) * texelSize.xy;
		vec2 p1 = ( vec2( iuv.x + h1x, iuv.y + h0y ) - 0.5 ) * texelSize.xy;
		vec2 p2 = ( vec2( iuv.x + h0x, iuv.y + h1y ) - 0.5 ) * texelSize.xy;
		vec2 p3 = ( vec2( iuv.x + h1x, iuv.y + h1y ) - 0.5 ) * texelSize.xy;
		return g0( fuv.y ) * ( g0x * textureLod( tex, p0, lod ) + g1x * textureLod( tex, p1, lod ) ) +
			g1( fuv.y ) * ( g0x * textureLod( tex, p2, lod ) + g1x * textureLod( tex, p3, lod ) );
	}
	vec4 textureBicubic( sampler2D sampler, vec2 uv, float lod ) {
		vec2 fLodSize = vec2( textureSize( sampler, int( lod ) ) );
		vec2 cLodSize = vec2( textureSize( sampler, int( lod + 1.0 ) ) );
		vec2 fLodSizeInv = 1.0 / fLodSize;
		vec2 cLodSizeInv = 1.0 / cLodSize;
		vec4 fSample = bicubic( sampler, uv, vec4( fLodSizeInv, fLodSize ), floor( lod ) );
		vec4 cSample = bicubic( sampler, uv, vec4( cLodSizeInv, cLodSize ), ceil( lod ) );
		return mix( fSample, cSample, fract( lod ) );
	}
	vec3 getVolumeTransmissionRay( const in vec3 n, const in vec3 v, const in float thickness, const in float ior, const in mat4 modelMatrix ) {
		vec3 refractionVector = refract( - v, normalize( n ), 1.0 / ior );
		vec3 modelScale;
		modelScale.x = length( vec3( modelMatrix[ 0 ].xyz ) );
		modelScale.y = length( vec3( modelMatrix[ 1 ].xyz ) );
		modelScale.z = length( vec3( modelMatrix[ 2 ].xyz ) );
		return normalize( refractionVector ) * thickness * modelScale;
	}
	float applyIorToRoughness( const in float roughness, const in float ior ) {
		return roughness * clamp( ior * 2.0 - 2.0, 0.0, 1.0 );
	}
	vec4 getTransmissionSample( const in vec2 fragCoord, const in float roughness, const in float ior ) {
		float lod = log2( transmissionSamplerSize.x ) * applyIorToRoughness( roughness, ior );
		return textureBicubic( transmissionSamplerMap, fragCoord.xy, lod );
	}
	vec3 volumeAttenuation( const in float transmissionDistance, const in vec3 attenuationColor, const in float attenuationDistance ) {
		if ( isinf( attenuationDistance ) ) {
			return vec3( 1.0 );
		} else {
			vec3 attenuationCoefficient = -log( attenuationColor ) / attenuationDistance;
			vec3 transmittance = exp( - attenuationCoefficient * transmissionDistance );			return transmittance;
		}
	}
	vec4 getIBLVolumeRefraction( const in vec3 n, const in vec3 v, const in float roughness, const in vec3 diffuseColor,
		const in vec3 specularColor, const in float specularF90, const in vec3 position, const in mat4 modelMatrix,
		const in mat4 viewMatrix, const in mat4 projMatrix, const in float dispersion, const in float ior, const in float thickness,
		const in vec3 attenuationColor, const in float attenuationDistance ) {
		vec4 transmittedLight;
		vec3 transmittance;
		#ifdef USE_DISPERSION
			float halfSpread = ( ior - 1.0 ) * 0.025 * dispersion;
			vec3 iors = vec3( ior - halfSpread, ior, ior + halfSpread );
			for ( int i = 0; i < 3; i ++ ) {
				vec3 transmissionRay = getVolumeTransmissionRay( n, v, thickness, iors[ i ], modelMatrix );
				vec3 refractedRayExit = position + transmissionRay;
				vec4 ndcPos = projMatrix * viewMatrix * vec4( refractedRayExit, 1.0 );
				vec2 refractionCoords = ndcPos.xy / ndcPos.w;
				refractionCoords += 1.0;
				refractionCoords /= 2.0;
				vec4 transmissionSample = getTransmissionSample( refractionCoords, roughness, iors[ i ] );
				transmittedLight[ i ] = transmissionSample[ i ];
				transmittedLight.a += transmissionSample.a;
				transmittance[ i ] = diffuseColor[ i ] * volumeAttenuation( length( transmissionRay ), attenuationColor, attenuationDistance )[ i ];
			}
			transmittedLight.a /= 3.0;
		#else
			vec3 transmissionRay = getVolumeTransmissionRay( n, v, thickness, ior, modelMatrix );
			vec3 refractedRayExit = position + transmissionRay;
			vec4 ndcPos = projMatrix * viewMatrix * vec4( refractedRayExit, 1.0 );
			vec2 refractionCoords = ndcPos.xy / ndcPos.w;
			refractionCoords += 1.0;
			refractionCoords /= 2.0;
			transmittedLight = getTransmissionSample( refractionCoords, roughness, ior );
			transmittance = diffuseColor * volumeAttenuation( length( transmissionRay ), attenuationColor, attenuationDistance );
		#endif
		vec3 attenuatedColor = transmittance * transmittedLight.rgb;
		vec3 F = EnvironmentBRDF( n, v, specularColor, specularF90, roughness );
		float transmittanceFactor = ( transmittance.r + transmittance.g + transmittance.b ) / 3.0;
		return vec4( ( 1.0 - F ) * attenuatedColor, 1.0 - ( 1.0 - transmittedLight.a ) * transmittanceFactor );
	}
#endif`,Um=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	varying vec2 vUv;
#endif
#ifdef USE_MAP
	varying vec2 vMapUv;
#endif
#ifdef USE_ALPHAMAP
	varying vec2 vAlphaMapUv;
#endif
#ifdef USE_LIGHTMAP
	varying vec2 vLightMapUv;
#endif
#ifdef USE_AOMAP
	varying vec2 vAoMapUv;
#endif
#ifdef USE_BUMPMAP
	varying vec2 vBumpMapUv;
#endif
#ifdef USE_NORMALMAP
	varying vec2 vNormalMapUv;
#endif
#ifdef USE_EMISSIVEMAP
	varying vec2 vEmissiveMapUv;
#endif
#ifdef USE_METALNESSMAP
	varying vec2 vMetalnessMapUv;
#endif
#ifdef USE_ROUGHNESSMAP
	varying vec2 vRoughnessMapUv;
#endif
#ifdef USE_ANISOTROPYMAP
	varying vec2 vAnisotropyMapUv;
#endif
#ifdef USE_CLEARCOATMAP
	varying vec2 vClearcoatMapUv;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	varying vec2 vClearcoatNormalMapUv;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	varying vec2 vClearcoatRoughnessMapUv;
#endif
#ifdef USE_IRIDESCENCEMAP
	varying vec2 vIridescenceMapUv;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	varying vec2 vIridescenceThicknessMapUv;
#endif
#ifdef USE_SHEEN_COLORMAP
	varying vec2 vSheenColorMapUv;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	varying vec2 vSheenRoughnessMapUv;
#endif
#ifdef USE_SPECULARMAP
	varying vec2 vSpecularMapUv;
#endif
#ifdef USE_SPECULAR_COLORMAP
	varying vec2 vSpecularColorMapUv;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	varying vec2 vSpecularIntensityMapUv;
#endif
#ifdef USE_TRANSMISSIONMAP
	uniform mat3 transmissionMapTransform;
	varying vec2 vTransmissionMapUv;
#endif
#ifdef USE_THICKNESSMAP
	uniform mat3 thicknessMapTransform;
	varying vec2 vThicknessMapUv;
#endif`,Fm=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	varying vec2 vUv;
#endif
#ifdef USE_MAP
	uniform mat3 mapTransform;
	varying vec2 vMapUv;
#endif
#ifdef USE_ALPHAMAP
	uniform mat3 alphaMapTransform;
	varying vec2 vAlphaMapUv;
#endif
#ifdef USE_LIGHTMAP
	uniform mat3 lightMapTransform;
	varying vec2 vLightMapUv;
#endif
#ifdef USE_AOMAP
	uniform mat3 aoMapTransform;
	varying vec2 vAoMapUv;
#endif
#ifdef USE_BUMPMAP
	uniform mat3 bumpMapTransform;
	varying vec2 vBumpMapUv;
#endif
#ifdef USE_NORMALMAP
	uniform mat3 normalMapTransform;
	varying vec2 vNormalMapUv;
#endif
#ifdef USE_DISPLACEMENTMAP
	uniform mat3 displacementMapTransform;
	varying vec2 vDisplacementMapUv;
#endif
#ifdef USE_EMISSIVEMAP
	uniform mat3 emissiveMapTransform;
	varying vec2 vEmissiveMapUv;
#endif
#ifdef USE_METALNESSMAP
	uniform mat3 metalnessMapTransform;
	varying vec2 vMetalnessMapUv;
#endif
#ifdef USE_ROUGHNESSMAP
	uniform mat3 roughnessMapTransform;
	varying vec2 vRoughnessMapUv;
#endif
#ifdef USE_ANISOTROPYMAP
	uniform mat3 anisotropyMapTransform;
	varying vec2 vAnisotropyMapUv;
#endif
#ifdef USE_CLEARCOATMAP
	uniform mat3 clearcoatMapTransform;
	varying vec2 vClearcoatMapUv;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	uniform mat3 clearcoatNormalMapTransform;
	varying vec2 vClearcoatNormalMapUv;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	uniform mat3 clearcoatRoughnessMapTransform;
	varying vec2 vClearcoatRoughnessMapUv;
#endif
#ifdef USE_SHEEN_COLORMAP
	uniform mat3 sheenColorMapTransform;
	varying vec2 vSheenColorMapUv;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	uniform mat3 sheenRoughnessMapTransform;
	varying vec2 vSheenRoughnessMapUv;
#endif
#ifdef USE_IRIDESCENCEMAP
	uniform mat3 iridescenceMapTransform;
	varying vec2 vIridescenceMapUv;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	uniform mat3 iridescenceThicknessMapTransform;
	varying vec2 vIridescenceThicknessMapUv;
#endif
#ifdef USE_SPECULARMAP
	uniform mat3 specularMapTransform;
	varying vec2 vSpecularMapUv;
#endif
#ifdef USE_SPECULAR_COLORMAP
	uniform mat3 specularColorMapTransform;
	varying vec2 vSpecularColorMapUv;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	uniform mat3 specularIntensityMapTransform;
	varying vec2 vSpecularIntensityMapUv;
#endif
#ifdef USE_TRANSMISSIONMAP
	uniform mat3 transmissionMapTransform;
	varying vec2 vTransmissionMapUv;
#endif
#ifdef USE_THICKNESSMAP
	uniform mat3 thicknessMapTransform;
	varying vec2 vThicknessMapUv;
#endif`,Om=`#if defined( USE_UV ) || defined( USE_ANISOTROPY )
	vUv = vec3( uv, 1 ).xy;
#endif
#ifdef USE_MAP
	vMapUv = ( mapTransform * vec3( MAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ALPHAMAP
	vAlphaMapUv = ( alphaMapTransform * vec3( ALPHAMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_LIGHTMAP
	vLightMapUv = ( lightMapTransform * vec3( LIGHTMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_AOMAP
	vAoMapUv = ( aoMapTransform * vec3( AOMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_BUMPMAP
	vBumpMapUv = ( bumpMapTransform * vec3( BUMPMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_NORMALMAP
	vNormalMapUv = ( normalMapTransform * vec3( NORMALMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_DISPLACEMENTMAP
	vDisplacementMapUv = ( displacementMapTransform * vec3( DISPLACEMENTMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_EMISSIVEMAP
	vEmissiveMapUv = ( emissiveMapTransform * vec3( EMISSIVEMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_METALNESSMAP
	vMetalnessMapUv = ( metalnessMapTransform * vec3( METALNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ROUGHNESSMAP
	vRoughnessMapUv = ( roughnessMapTransform * vec3( ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_ANISOTROPYMAP
	vAnisotropyMapUv = ( anisotropyMapTransform * vec3( ANISOTROPYMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOATMAP
	vClearcoatMapUv = ( clearcoatMapTransform * vec3( CLEARCOATMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOAT_NORMALMAP
	vClearcoatNormalMapUv = ( clearcoatNormalMapTransform * vec3( CLEARCOAT_NORMALMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_CLEARCOAT_ROUGHNESSMAP
	vClearcoatRoughnessMapUv = ( clearcoatRoughnessMapTransform * vec3( CLEARCOAT_ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_IRIDESCENCEMAP
	vIridescenceMapUv = ( iridescenceMapTransform * vec3( IRIDESCENCEMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_IRIDESCENCE_THICKNESSMAP
	vIridescenceThicknessMapUv = ( iridescenceThicknessMapTransform * vec3( IRIDESCENCE_THICKNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SHEEN_COLORMAP
	vSheenColorMapUv = ( sheenColorMapTransform * vec3( SHEEN_COLORMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SHEEN_ROUGHNESSMAP
	vSheenRoughnessMapUv = ( sheenRoughnessMapTransform * vec3( SHEEN_ROUGHNESSMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULARMAP
	vSpecularMapUv = ( specularMapTransform * vec3( SPECULARMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULAR_COLORMAP
	vSpecularColorMapUv = ( specularColorMapTransform * vec3( SPECULAR_COLORMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_SPECULAR_INTENSITYMAP
	vSpecularIntensityMapUv = ( specularIntensityMapTransform * vec3( SPECULAR_INTENSITYMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_TRANSMISSIONMAP
	vTransmissionMapUv = ( transmissionMapTransform * vec3( TRANSMISSIONMAP_UV, 1 ) ).xy;
#endif
#ifdef USE_THICKNESSMAP
	vThicknessMapUv = ( thicknessMapTransform * vec3( THICKNESSMAP_UV, 1 ) ).xy;
#endif`,Bm=`#if defined( USE_ENVMAP ) || defined( DISTANCE ) || defined ( USE_SHADOWMAP ) || defined ( USE_TRANSMISSION ) || NUM_SPOT_LIGHT_COORDS > 0
	vec4 worldPosition = vec4( transformed, 1.0 );
	#ifdef USE_BATCHING
		worldPosition = batchingMatrix * worldPosition;
	#endif
	#ifdef USE_INSTANCING
		worldPosition = instanceMatrix * worldPosition;
	#endif
	worldPosition = modelMatrix * worldPosition;
#endif`,zm=`varying vec2 vUv;
uniform mat3 uvTransform;
void main() {
	vUv = ( uvTransform * vec3( uv, 1 ) ).xy;
	gl_Position = vec4( position.xy, 1.0, 1.0 );
}`,km=`uniform sampler2D t2D;
uniform float backgroundIntensity;
varying vec2 vUv;
void main() {
	vec4 texColor = texture2D( t2D, vUv );
	#ifdef DECODE_VIDEO_TEXTURE
		texColor = vec4( mix( pow( texColor.rgb * 0.9478672986 + vec3( 0.0521327014 ), vec3( 2.4 ) ), texColor.rgb * 0.0773993808, vec3( lessThanEqual( texColor.rgb, vec3( 0.04045 ) ) ) ), texColor.w );
	#endif
	texColor.rgb *= backgroundIntensity;
	gl_FragColor = texColor;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,Hm=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,Vm=`#ifdef ENVMAP_TYPE_CUBE
	uniform samplerCube envMap;
#elif defined( ENVMAP_TYPE_CUBE_UV )
	uniform sampler2D envMap;
#endif
uniform float flipEnvMap;
uniform float backgroundBlurriness;
uniform float backgroundIntensity;
uniform mat3 backgroundRotation;
varying vec3 vWorldDirection;
#include <cube_uv_reflection_fragment>
void main() {
	#ifdef ENVMAP_TYPE_CUBE
		vec4 texColor = textureCube( envMap, backgroundRotation * vec3( flipEnvMap * vWorldDirection.x, vWorldDirection.yz ) );
	#elif defined( ENVMAP_TYPE_CUBE_UV )
		vec4 texColor = textureCubeUV( envMap, backgroundRotation * vWorldDirection, backgroundBlurriness );
	#else
		vec4 texColor = vec4( 0.0, 0.0, 0.0, 1.0 );
	#endif
	texColor.rgb *= backgroundIntensity;
	gl_FragColor = texColor;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,Gm=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
	gl_Position.z = gl_Position.w;
}`,jm=`uniform samplerCube tCube;
uniform float tFlip;
uniform float opacity;
varying vec3 vWorldDirection;
void main() {
	vec4 texColor = textureCube( tCube, vec3( tFlip * vWorldDirection.x, vWorldDirection.yz ) );
	gl_FragColor = texColor;
	gl_FragColor.a *= opacity;
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,Wm=`#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
varying vec2 vHighPrecisionZW;
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <skinbase_vertex>
	#include <morphinstance_vertex>
	#ifdef USE_DISPLACEMENTMAP
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vHighPrecisionZW = gl_Position.zw;
}`,Xm=`#if DEPTH_PACKING == 3200
	uniform float opacity;
#endif
#include <common>
#include <packing>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
varying vec2 vHighPrecisionZW;
void main() {
	vec4 diffuseColor = vec4( 1.0 );
	#include <clipping_planes_fragment>
	#if DEPTH_PACKING == 3200
		diffuseColor.a = opacity;
	#endif
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <logdepthbuf_fragment>
	#ifdef USE_REVERSED_DEPTH_BUFFER
		float fragCoordZ = vHighPrecisionZW[ 0 ] / vHighPrecisionZW[ 1 ];
	#else
		float fragCoordZ = 0.5 * vHighPrecisionZW[ 0 ] / vHighPrecisionZW[ 1 ] + 0.5;
	#endif
	#if DEPTH_PACKING == 3200
		gl_FragColor = vec4( vec3( 1.0 - fragCoordZ ), opacity );
	#elif DEPTH_PACKING == 3201
		gl_FragColor = packDepthToRGBA( fragCoordZ );
	#elif DEPTH_PACKING == 3202
		gl_FragColor = vec4( packDepthToRGB( fragCoordZ ), 1.0 );
	#elif DEPTH_PACKING == 3203
		gl_FragColor = vec4( packDepthToRG( fragCoordZ ), 0.0, 1.0 );
	#endif
}`,qm=`#define DISTANCE
varying vec3 vWorldPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <skinbase_vertex>
	#include <morphinstance_vertex>
	#ifdef USE_DISPLACEMENTMAP
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <worldpos_vertex>
	#include <clipping_planes_vertex>
	vWorldPosition = worldPosition.xyz;
}`,Ym=`#define DISTANCE
uniform vec3 referencePosition;
uniform float nearDistance;
uniform float farDistance;
varying vec3 vWorldPosition;
#include <common>
#include <packing>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <clipping_planes_pars_fragment>
void main () {
	vec4 diffuseColor = vec4( 1.0 );
	#include <clipping_planes_fragment>
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	float dist = length( vWorldPosition - referencePosition );
	dist = ( dist - nearDistance ) / ( farDistance - nearDistance );
	dist = saturate( dist );
	gl_FragColor = packDepthToRGBA( dist );
}`,Zm=`varying vec3 vWorldDirection;
#include <common>
void main() {
	vWorldDirection = transformDirection( position, modelMatrix );
	#include <begin_vertex>
	#include <project_vertex>
}`,Km=`uniform sampler2D tEquirect;
varying vec3 vWorldDirection;
#include <common>
void main() {
	vec3 direction = normalize( vWorldDirection );
	vec2 sampleUV = equirectUv( direction );
	gl_FragColor = texture2D( tEquirect, sampleUV );
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
}`,Jm=`uniform float scale;
attribute float lineDistance;
varying float vLineDistance;
#include <common>
#include <uv_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	vLineDistance = scale * lineDistance;
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
}`,$m=`uniform vec3 diffuse;
uniform float opacity;
uniform float dashSize;
uniform float totalSize;
varying float vLineDistance;
#include <common>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	if ( mod( vLineDistance, totalSize ) > dashSize ) {
		discard;
	}
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
}`,Qm=`#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#if defined ( USE_ENVMAP ) || defined ( USE_SKINNING )
		#include <beginnormal_vertex>
		#include <morphnormal_vertex>
		#include <skinbase_vertex>
		#include <skinnormal_vertex>
		#include <defaultnormal_vertex>
	#endif
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <fog_vertex>
}`,e0=`uniform vec3 diffuse;
uniform float opacity;
#ifndef FLAT_SHADED
	varying vec3 vNormal;
#endif
#include <common>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	#ifdef USE_LIGHTMAP
		vec4 lightMapTexel = texture2D( lightMap, vLightMapUv );
		reflectedLight.indirectDiffuse += lightMapTexel.rgb * lightMapIntensity * RECIPROCAL_PI;
	#else
		reflectedLight.indirectDiffuse += vec3( 1.0 );
	#endif
	#include <aomap_fragment>
	reflectedLight.indirectDiffuse *= diffuseColor.rgb;
	vec3 outgoingLight = reflectedLight.indirectDiffuse;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,t0=`#define LAMBERT
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,n0=`#define LAMBERT
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_lambert_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_lambert_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + totalEmissiveRadiance;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,i0=`#define MATCAP
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <color_pars_vertex>
#include <displacementmap_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
	vViewPosition = - mvPosition.xyz;
}`,s0=`#define MATCAP
uniform vec3 diffuse;
uniform float opacity;
uniform sampler2D matcap;
varying vec3 vViewPosition;
#include <common>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <normal_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	vec3 viewDir = normalize( vViewPosition );
	vec3 x = normalize( vec3( viewDir.z, 0.0, - viewDir.x ) );
	vec3 y = cross( viewDir, x );
	vec2 uv = vec2( dot( x, normal ), dot( y, normal ) ) * 0.495 + 0.5;
	#ifdef USE_MATCAP
		vec4 matcapColor = texture2D( matcap, uv );
	#else
		vec4 matcapColor = vec4( vec3( mix( 0.2, 0.8, uv.y ) ), 1.0 );
	#endif
	vec3 outgoingLight = diffuseColor.rgb * matcapColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,r0=`#define NORMAL
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	varying vec3 vViewPosition;
#endif
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	vViewPosition = - mvPosition.xyz;
#endif
}`,o0=`#define NORMAL
uniform float opacity;
#if defined( FLAT_SHADED ) || defined( USE_BUMPMAP ) || defined( USE_NORMALMAP_TANGENTSPACE )
	varying vec3 vViewPosition;
#endif
#include <packing>
#include <uv_pars_fragment>
#include <normal_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( 0.0, 0.0, 0.0, opacity );
	#include <clipping_planes_fragment>
	#include <logdepthbuf_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	gl_FragColor = vec4( packNormalToRGB( normal ), diffuseColor.a );
	#ifdef OPAQUE
		gl_FragColor.a = 1.0;
	#endif
}`,a0=`#define PHONG
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <envmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <envmap_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,c0=`#define PHONG
uniform vec3 diffuse;
uniform vec3 emissive;
uniform vec3 specular;
uniform float shininess;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_phong_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <specularmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <specularmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_phong_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + reflectedLight.directSpecular + reflectedLight.indirectSpecular + totalEmissiveRadiance;
	#include <envmap_fragment>
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,l0=`#define STANDARD
varying vec3 vViewPosition;
#ifdef USE_TRANSMISSION
	varying vec3 vWorldPosition;
#endif
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
#ifdef USE_TRANSMISSION
	vWorldPosition = worldPosition.xyz;
#endif
}`,d0=`#define STANDARD
#ifdef PHYSICAL
	#define IOR
	#define USE_SPECULAR
#endif
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float roughness;
uniform float metalness;
uniform float opacity;
#ifdef IOR
	uniform float ior;
#endif
#ifdef USE_SPECULAR
	uniform float specularIntensity;
	uniform vec3 specularColor;
	#ifdef USE_SPECULAR_COLORMAP
		uniform sampler2D specularColorMap;
	#endif
	#ifdef USE_SPECULAR_INTENSITYMAP
		uniform sampler2D specularIntensityMap;
	#endif
#endif
#ifdef USE_CLEARCOAT
	uniform float clearcoat;
	uniform float clearcoatRoughness;
#endif
#ifdef USE_DISPERSION
	uniform float dispersion;
#endif
#ifdef USE_IRIDESCENCE
	uniform float iridescence;
	uniform float iridescenceIOR;
	uniform float iridescenceThicknessMinimum;
	uniform float iridescenceThicknessMaximum;
#endif
#ifdef USE_SHEEN
	uniform vec3 sheenColor;
	uniform float sheenRoughness;
	#ifdef USE_SHEEN_COLORMAP
		uniform sampler2D sheenColorMap;
	#endif
	#ifdef USE_SHEEN_ROUGHNESSMAP
		uniform sampler2D sheenRoughnessMap;
	#endif
#endif
#ifdef USE_ANISOTROPY
	uniform vec2 anisotropyVector;
	#ifdef USE_ANISOTROPYMAP
		uniform sampler2D anisotropyMap;
	#endif
#endif
varying vec3 vViewPosition;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <iridescence_fragment>
#include <cube_uv_reflection_fragment>
#include <envmap_common_pars_fragment>
#include <envmap_physical_pars_fragment>
#include <fog_pars_fragment>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_physical_pars_fragment>
#include <transmission_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <clearcoat_pars_fragment>
#include <iridescence_pars_fragment>
#include <roughnessmap_pars_fragment>
#include <metalnessmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <roughnessmap_fragment>
	#include <metalnessmap_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <clearcoat_normal_fragment_begin>
	#include <clearcoat_normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_physical_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 totalDiffuse = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse;
	vec3 totalSpecular = reflectedLight.directSpecular + reflectedLight.indirectSpecular;
	#include <transmission_fragment>
	vec3 outgoingLight = totalDiffuse + totalSpecular + totalEmissiveRadiance;
	#ifdef USE_SHEEN
		float sheenEnergyComp = 1.0 - 0.157 * max3( material.sheenColor );
		outgoingLight = outgoingLight * sheenEnergyComp + sheenSpecularDirect + sheenSpecularIndirect;
	#endif
	#ifdef USE_CLEARCOAT
		float dotNVcc = saturate( dot( geometryClearcoatNormal, geometryViewDir ) );
		vec3 Fcc = F_Schlick( material.clearcoatF0, material.clearcoatF90, dotNVcc );
		outgoingLight = outgoingLight * ( 1.0 - material.clearcoat * Fcc ) + ( clearcoatSpecularDirect + clearcoatSpecularIndirect ) * material.clearcoat;
	#endif
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,u0=`#define TOON
varying vec3 vViewPosition;
#include <common>
#include <batching_pars_vertex>
#include <uv_pars_vertex>
#include <displacementmap_pars_vertex>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <normal_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <shadowmap_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <normal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <displacementmap_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	vViewPosition = - mvPosition.xyz;
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,h0=`#define TOON
uniform vec3 diffuse;
uniform vec3 emissive;
uniform float opacity;
#include <common>
#include <packing>
#include <dithering_pars_fragment>
#include <color_pars_fragment>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <aomap_pars_fragment>
#include <lightmap_pars_fragment>
#include <emissivemap_pars_fragment>
#include <gradientmap_pars_fragment>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <normal_pars_fragment>
#include <lights_toon_pars_fragment>
#include <shadowmap_pars_fragment>
#include <bumpmap_pars_fragment>
#include <normalmap_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	ReflectedLight reflectedLight = ReflectedLight( vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ), vec3( 0.0 ) );
	vec3 totalEmissiveRadiance = emissive;
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <color_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	#include <normal_fragment_begin>
	#include <normal_fragment_maps>
	#include <emissivemap_fragment>
	#include <lights_toon_fragment>
	#include <lights_fragment_begin>
	#include <lights_fragment_maps>
	#include <lights_fragment_end>
	#include <aomap_fragment>
	vec3 outgoingLight = reflectedLight.directDiffuse + reflectedLight.indirectDiffuse + totalEmissiveRadiance;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
	#include <dithering_fragment>
}`,f0=`uniform float size;
uniform float scale;
#include <common>
#include <color_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
#ifdef USE_POINTS_UV
	varying vec2 vUv;
	uniform mat3 uvTransform;
#endif
void main() {
	#ifdef USE_POINTS_UV
		vUv = ( uvTransform * vec3( uv, 1 ) ).xy;
	#endif
	#include <color_vertex>
	#include <morphinstance_vertex>
	#include <morphcolor_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <project_vertex>
	gl_PointSize = size;
	#ifdef USE_SIZEATTENUATION
		bool isPerspective = isPerspectiveMatrix( projectionMatrix );
		if ( isPerspective ) gl_PointSize *= ( scale / - mvPosition.z );
	#endif
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <worldpos_vertex>
	#include <fog_vertex>
}`,p0=`uniform vec3 diffuse;
uniform float opacity;
#include <common>
#include <color_pars_fragment>
#include <map_particle_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_particle_fragment>
	#include <color_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
	#include <premultiplied_alpha_fragment>
}`,m0=`#include <common>
#include <batching_pars_vertex>
#include <fog_pars_vertex>
#include <morphtarget_pars_vertex>
#include <skinning_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <shadowmap_pars_vertex>
void main() {
	#include <batching_vertex>
	#include <beginnormal_vertex>
	#include <morphinstance_vertex>
	#include <morphnormal_vertex>
	#include <skinbase_vertex>
	#include <skinnormal_vertex>
	#include <defaultnormal_vertex>
	#include <begin_vertex>
	#include <morphtarget_vertex>
	#include <skinning_vertex>
	#include <project_vertex>
	#include <logdepthbuf_vertex>
	#include <worldpos_vertex>
	#include <shadowmap_vertex>
	#include <fog_vertex>
}`,g0=`uniform vec3 color;
uniform float opacity;
#include <common>
#include <packing>
#include <fog_pars_fragment>
#include <bsdfs>
#include <lights_pars_begin>
#include <logdepthbuf_pars_fragment>
#include <shadowmap_pars_fragment>
#include <shadowmask_pars_fragment>
void main() {
	#include <logdepthbuf_fragment>
	gl_FragColor = vec4( color, opacity * ( 1.0 - getShadowMask() ) );
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
}`,_0=`uniform float rotation;
uniform vec2 center;
#include <common>
#include <uv_pars_vertex>
#include <fog_pars_vertex>
#include <logdepthbuf_pars_vertex>
#include <clipping_planes_pars_vertex>
void main() {
	#include <uv_vertex>
	vec4 mvPosition = modelViewMatrix[ 3 ];
	vec2 scale = vec2( length( modelMatrix[ 0 ].xyz ), length( modelMatrix[ 1 ].xyz ) );
	#ifndef USE_SIZEATTENUATION
		bool isPerspective = isPerspectiveMatrix( projectionMatrix );
		if ( isPerspective ) scale *= - mvPosition.z;
	#endif
	vec2 alignedPosition = ( position.xy - ( center - vec2( 0.5 ) ) ) * scale;
	vec2 rotatedPosition;
	rotatedPosition.x = cos( rotation ) * alignedPosition.x - sin( rotation ) * alignedPosition.y;
	rotatedPosition.y = sin( rotation ) * alignedPosition.x + cos( rotation ) * alignedPosition.y;
	mvPosition.xy += rotatedPosition;
	gl_Position = projectionMatrix * mvPosition;
	#include <logdepthbuf_vertex>
	#include <clipping_planes_vertex>
	#include <fog_vertex>
}`,x0=`uniform vec3 diffuse;
uniform float opacity;
#include <common>
#include <uv_pars_fragment>
#include <map_pars_fragment>
#include <alphamap_pars_fragment>
#include <alphatest_pars_fragment>
#include <alphahash_pars_fragment>
#include <fog_pars_fragment>
#include <logdepthbuf_pars_fragment>
#include <clipping_planes_pars_fragment>
void main() {
	vec4 diffuseColor = vec4( diffuse, opacity );
	#include <clipping_planes_fragment>
	vec3 outgoingLight = vec3( 0.0 );
	#include <logdepthbuf_fragment>
	#include <map_fragment>
	#include <alphamap_fragment>
	#include <alphatest_fragment>
	#include <alphahash_fragment>
	outgoingLight = diffuseColor.rgb;
	#include <opaque_fragment>
	#include <tonemapping_fragment>
	#include <colorspace_fragment>
	#include <fog_fragment>
}`,Ye={alphahash_fragment:kf,alphahash_pars_fragment:Hf,alphamap_fragment:Vf,alphamap_pars_fragment:Gf,alphatest_fragment:jf,alphatest_pars_fragment:Wf,aomap_fragment:Xf,aomap_pars_fragment:qf,batching_pars_vertex:Yf,batching_vertex:Zf,begin_vertex:Kf,beginnormal_vertex:Jf,bsdfs:$f,iridescence_fragment:Qf,bumpmap_pars_fragment:ep,clipping_planes_fragment:tp,clipping_planes_pars_fragment:np,clipping_planes_pars_vertex:ip,clipping_planes_vertex:sp,color_fragment:rp,color_pars_fragment:op,color_pars_vertex:ap,color_vertex:cp,common:lp,cube_uv_reflection_fragment:dp,defaultnormal_vertex:up,displacementmap_pars_vertex:hp,displacementmap_vertex:fp,emissivemap_fragment:pp,emissivemap_pars_fragment:mp,colorspace_fragment:gp,colorspace_pars_fragment:_p,envmap_fragment:xp,envmap_common_pars_fragment:yp,envmap_pars_fragment:vp,envmap_pars_vertex:bp,envmap_physical_pars_fragment:Lp,envmap_vertex:Mp,fog_vertex:Sp,fog_pars_vertex:Ep,fog_fragment:Tp,fog_pars_fragment:wp,gradientmap_pars_fragment:Ap,lightmap_pars_fragment:Rp,lights_lambert_fragment:Cp,lights_lambert_pars_fragment:Pp,lights_pars_begin:Ip,lights_toon_fragment:Dp,lights_toon_pars_fragment:Np,lights_phong_fragment:Up,lights_phong_pars_fragment:Fp,lights_physical_fragment:Op,lights_physical_pars_fragment:Bp,lights_fragment_begin:zp,lights_fragment_maps:kp,lights_fragment_end:Hp,logdepthbuf_fragment:Vp,logdepthbuf_pars_fragment:Gp,logdepthbuf_pars_vertex:jp,logdepthbuf_vertex:Wp,map_fragment:Xp,map_pars_fragment:qp,map_particle_fragment:Yp,map_particle_pars_fragment:Zp,metalnessmap_fragment:Kp,metalnessmap_pars_fragment:Jp,morphinstance_vertex:$p,morphcolor_vertex:Qp,morphnormal_vertex:em,morphtarget_pars_vertex:tm,morphtarget_vertex:nm,normal_fragment_begin:im,normal_fragment_maps:sm,normal_pars_fragment:rm,normal_pars_vertex:om,normal_vertex:am,normalmap_pars_fragment:cm,clearcoat_normal_fragment_begin:lm,clearcoat_normal_fragment_maps:dm,clearcoat_pars_fragment:um,iridescence_pars_fragment:hm,opaque_fragment:fm,packing:pm,premultiplied_alpha_fragment:mm,project_vertex:gm,dithering_fragment:_m,dithering_pars_fragment:xm,roughnessmap_fragment:ym,roughnessmap_pars_fragment:vm,shadowmap_pars_fragment:bm,shadowmap_pars_vertex:Mm,shadowmap_vertex:Sm,shadowmask_pars_fragment:Em,skinbase_vertex:Tm,skinning_pars_vertex:wm,skinning_vertex:Am,skinnormal_vertex:Rm,specularmap_fragment:Cm,specularmap_pars_fragment:Pm,tonemapping_fragment:Im,tonemapping_pars_fragment:Lm,transmission_fragment:Dm,transmission_pars_fragment:Nm,uv_pars_fragment:Um,uv_pars_vertex:Fm,uv_vertex:Om,worldpos_vertex:Bm,background_vert:zm,background_frag:km,backgroundCube_vert:Hm,backgroundCube_frag:Vm,cube_vert:Gm,cube_frag:jm,depth_vert:Wm,depth_frag:Xm,distanceRGBA_vert:qm,distanceRGBA_frag:Ym,equirect_vert:Zm,equirect_frag:Km,linedashed_vert:Jm,linedashed_frag:$m,meshbasic_vert:Qm,meshbasic_frag:e0,meshlambert_vert:t0,meshlambert_frag:n0,meshmatcap_vert:i0,meshmatcap_frag:s0,meshnormal_vert:r0,meshnormal_frag:o0,meshphong_vert:a0,meshphong_frag:c0,meshphysical_vert:l0,meshphysical_frag:d0,meshtoon_vert:u0,meshtoon_frag:h0,points_vert:f0,points_frag:p0,shadow_vert:m0,shadow_frag:g0,sprite_vert:_0,sprite_frag:x0},pe={common:{diffuse:{value:new Be(16777215)},opacity:{value:1},map:{value:null},mapTransform:{value:new je},alphaMap:{value:null},alphaMapTransform:{value:new je},alphaTest:{value:0}},specularmap:{specularMap:{value:null},specularMapTransform:{value:new je}},envmap:{envMap:{value:null},envMapRotation:{value:new je},flipEnvMap:{value:-1},reflectivity:{value:1},ior:{value:1.5},refractionRatio:{value:.98}},aomap:{aoMap:{value:null},aoMapIntensity:{value:1},aoMapTransform:{value:new je}},lightmap:{lightMap:{value:null},lightMapIntensity:{value:1},lightMapTransform:{value:new je}},bumpmap:{bumpMap:{value:null},bumpMapTransform:{value:new je},bumpScale:{value:1}},normalmap:{normalMap:{value:null},normalMapTransform:{value:new je},normalScale:{value:new Fe(1,1)}},displacementmap:{displacementMap:{value:null},displacementMapTransform:{value:new je},displacementScale:{value:1},displacementBias:{value:0}},emissivemap:{emissiveMap:{value:null},emissiveMapTransform:{value:new je}},metalnessmap:{metalnessMap:{value:null},metalnessMapTransform:{value:new je}},roughnessmap:{roughnessMap:{value:null},roughnessMapTransform:{value:new je}},gradientmap:{gradientMap:{value:null}},fog:{fogDensity:{value:25e-5},fogNear:{value:1},fogFar:{value:2e3},fogColor:{value:new Be(16777215)}},lights:{ambientLightColor:{value:[]},lightProbe:{value:[]},directionalLights:{value:[],properties:{direction:{},color:{}}},directionalLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},directionalShadowMap:{value:[]},directionalShadowMatrix:{value:[]},spotLights:{value:[],properties:{color:{},position:{},direction:{},distance:{},coneCos:{},penumbraCos:{},decay:{}}},spotLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{}}},spotLightMap:{value:[]},spotShadowMap:{value:[]},spotLightMatrix:{value:[]},pointLights:{value:[],properties:{color:{},position:{},decay:{},distance:{}}},pointLightShadows:{value:[],properties:{shadowIntensity:1,shadowBias:{},shadowNormalBias:{},shadowRadius:{},shadowMapSize:{},shadowCameraNear:{},shadowCameraFar:{}}},pointShadowMap:{value:[]},pointShadowMatrix:{value:[]},hemisphereLights:{value:[],properties:{direction:{},skyColor:{},groundColor:{}}},rectAreaLights:{value:[],properties:{color:{},position:{},width:{},height:{}}},ltc_1:{value:null},ltc_2:{value:null}},points:{diffuse:{value:new Be(16777215)},opacity:{value:1},size:{value:1},scale:{value:1},map:{value:null},alphaMap:{value:null},alphaMapTransform:{value:new je},alphaTest:{value:0},uvTransform:{value:new je}},sprite:{diffuse:{value:new Be(16777215)},opacity:{value:1},center:{value:new Fe(.5,.5)},rotation:{value:0},map:{value:null},mapTransform:{value:new je},alphaMap:{value:null},alphaMapTransform:{value:new je},alphaTest:{value:0}}},kn={basic:{uniforms:zt([pe.common,pe.specularmap,pe.envmap,pe.aomap,pe.lightmap,pe.fog]),vertexShader:Ye.meshbasic_vert,fragmentShader:Ye.meshbasic_frag},lambert:{uniforms:zt([pe.common,pe.specularmap,pe.envmap,pe.aomap,pe.lightmap,pe.emissivemap,pe.bumpmap,pe.normalmap,pe.displacementmap,pe.fog,pe.lights,{emissive:{value:new Be(0)}}]),vertexShader:Ye.meshlambert_vert,fragmentShader:Ye.meshlambert_frag},phong:{uniforms:zt([pe.common,pe.specularmap,pe.envmap,pe.aomap,pe.lightmap,pe.emissivemap,pe.bumpmap,pe.normalmap,pe.displacementmap,pe.fog,pe.lights,{emissive:{value:new Be(0)},specular:{value:new Be(1118481)},shininess:{value:30}}]),vertexShader:Ye.meshphong_vert,fragmentShader:Ye.meshphong_frag},standard:{uniforms:zt([pe.common,pe.envmap,pe.aomap,pe.lightmap,pe.emissivemap,pe.bumpmap,pe.normalmap,pe.displacementmap,pe.roughnessmap,pe.metalnessmap,pe.fog,pe.lights,{emissive:{value:new Be(0)},roughness:{value:1},metalness:{value:0},envMapIntensity:{value:1}}]),vertexShader:Ye.meshphysical_vert,fragmentShader:Ye.meshphysical_frag},toon:{uniforms:zt([pe.common,pe.aomap,pe.lightmap,pe.emissivemap,pe.bumpmap,pe.normalmap,pe.displacementmap,pe.gradientmap,pe.fog,pe.lights,{emissive:{value:new Be(0)}}]),vertexShader:Ye.meshtoon_vert,fragmentShader:Ye.meshtoon_frag},matcap:{uniforms:zt([pe.common,pe.bumpmap,pe.normalmap,pe.displacementmap,pe.fog,{matcap:{value:null}}]),vertexShader:Ye.meshmatcap_vert,fragmentShader:Ye.meshmatcap_frag},points:{uniforms:zt([pe.points,pe.fog]),vertexShader:Ye.points_vert,fragmentShader:Ye.points_frag},dashed:{uniforms:zt([pe.common,pe.fog,{scale:{value:1},dashSize:{value:1},totalSize:{value:2}}]),vertexShader:Ye.linedashed_vert,fragmentShader:Ye.linedashed_frag},depth:{uniforms:zt([pe.common,pe.displacementmap]),vertexShader:Ye.depth_vert,fragmentShader:Ye.depth_frag},normal:{uniforms:zt([pe.common,pe.bumpmap,pe.normalmap,pe.displacementmap,{opacity:{value:1}}]),vertexShader:Ye.meshnormal_vert,fragmentShader:Ye.meshnormal_frag},sprite:{uniforms:zt([pe.sprite,pe.fog]),vertexShader:Ye.sprite_vert,fragmentShader:Ye.sprite_frag},background:{uniforms:{uvTransform:{value:new je},t2D:{value:null},backgroundIntensity:{value:1}},vertexShader:Ye.background_vert,fragmentShader:Ye.background_frag},backgroundCube:{uniforms:{envMap:{value:null},flipEnvMap:{value:-1},backgroundBlurriness:{value:0},backgroundIntensity:{value:1},backgroundRotation:{value:new je}},vertexShader:Ye.backgroundCube_vert,fragmentShader:Ye.backgroundCube_frag},cube:{uniforms:{tCube:{value:null},tFlip:{value:-1},opacity:{value:1}},vertexShader:Ye.cube_vert,fragmentShader:Ye.cube_frag},equirect:{uniforms:{tEquirect:{value:null}},vertexShader:Ye.equirect_vert,fragmentShader:Ye.equirect_frag},distanceRGBA:{uniforms:zt([pe.common,pe.displacementmap,{referencePosition:{value:new I},nearDistance:{value:1},farDistance:{value:1e3}}]),vertexShader:Ye.distanceRGBA_vert,fragmentShader:Ye.distanceRGBA_frag},shadow:{uniforms:zt([pe.lights,pe.fog,{color:{value:new Be(0)},opacity:{value:1}}]),vertexShader:Ye.shadow_vert,fragmentShader:Ye.shadow_frag}};kn.physical={uniforms:zt([kn.standard.uniforms,{clearcoat:{value:0},clearcoatMap:{value:null},clearcoatMapTransform:{value:new je},clearcoatNormalMap:{value:null},clearcoatNormalMapTransform:{value:new je},clearcoatNormalScale:{value:new Fe(1,1)},clearcoatRoughness:{value:0},clearcoatRoughnessMap:{value:null},clearcoatRoughnessMapTransform:{value:new je},dispersion:{value:0},iridescence:{value:0},iridescenceMap:{value:null},iridescenceMapTransform:{value:new je},iridescenceIOR:{value:1.3},iridescenceThicknessMinimum:{value:100},iridescenceThicknessMaximum:{value:400},iridescenceThicknessMap:{value:null},iridescenceThicknessMapTransform:{value:new je},sheen:{value:0},sheenColor:{value:new Be(0)},sheenColorMap:{value:null},sheenColorMapTransform:{value:new je},sheenRoughness:{value:1},sheenRoughnessMap:{value:null},sheenRoughnessMapTransform:{value:new je},transmission:{value:0},transmissionMap:{value:null},transmissionMapTransform:{value:new je},transmissionSamplerSize:{value:new Fe},transmissionSamplerMap:{value:null},thickness:{value:0},thicknessMap:{value:null},thicknessMapTransform:{value:new je},attenuationDistance:{value:0},attenuationColor:{value:new Be(0)},specularColor:{value:new Be(1,1,1)},specularColorMap:{value:null},specularColorMapTransform:{value:new je},specularIntensity:{value:1},specularIntensityMap:{value:null},specularIntensityMapTransform:{value:new je},anisotropyVector:{value:new Fe},anisotropyMap:{value:null},anisotropyMapTransform:{value:new je}}]),vertexShader:Ye.meshphysical_vert,fragmentShader:Ye.meshphysical_frag};var Pa={r:0,b:0,g:0},Zi=new wn,y0=new Ve;function v0(s,e,t,n,i,r,o){let a=new Be(0),c=r===!0?0:1,l,d,u=null,h=0,p=null;function g(S){let v=S.isScene===!0?S.background:null;return v&&v.isTexture&&(v=(S.backgroundBlurriness>0?t:e).get(v)),v}function _(S){let v=!1,w=g(S);w===null?f(a,c):w&&w.isColor&&(f(w,1),v=!0);let A=s.xr.getEnvironmentBlendMode();A==="additive"?n.buffers.color.setClear(0,0,0,1,o):A==="alpha-blend"&&n.buffers.color.setClear(0,0,0,0,o),(s.autoClear||v)&&(n.buffers.depth.setTest(!0),n.buffers.depth.setMask(!0),n.buffers.color.setMask(!0),s.clear(s.autoClearColor,s.autoClearDepth,s.autoClearStencil))}function m(S,v){let w=g(v);w&&(w.isCubeTexture||w.mapping===Ir)?(d===void 0&&(d=new gt(new Jn(1,1,1),new An({name:"BackgroundCubeMaterial",uniforms:Yi(kn.backgroundCube.uniforms),vertexShader:kn.backgroundCube.vertexShader,fragmentShader:kn.backgroundCube.fragmentShader,side:Wt,depthTest:!1,depthWrite:!1,fog:!1,allowOverride:!1})),d.geometry.deleteAttribute("normal"),d.geometry.deleteAttribute("uv"),d.onBeforeRender=function(A,L,D){this.matrixWorld.copyPosition(D.matrixWorld)},Object.defineProperty(d.material,"envMap",{get:function(){return this.uniforms.envMap.value}}),i.update(d)),Zi.copy(v.backgroundRotation),Zi.x*=-1,Zi.y*=-1,Zi.z*=-1,w.isCubeTexture&&w.isRenderTargetTexture===!1&&(Zi.y*=-1,Zi.z*=-1),d.material.uniforms.envMap.value=w,d.material.uniforms.flipEnvMap.value=w.isCubeTexture&&w.isRenderTargetTexture===!1?-1:1,d.material.uniforms.backgroundBlurriness.value=v.backgroundBlurriness,d.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,d.material.uniforms.backgroundRotation.value.setFromMatrix4(y0.makeRotationFromEuler(Zi)),d.material.toneMapped=$e.getTransfer(w.colorSpace)!==st,(u!==w||h!==w.version||p!==s.toneMapping)&&(d.material.needsUpdate=!0,u=w,h=w.version,p=s.toneMapping),d.layers.enableAll(),S.unshift(d,d.geometry,d.material,0,0,null)):w&&w.isTexture&&(l===void 0&&(l=new gt(new gi(2,2),new An({name:"BackgroundMaterial",uniforms:Yi(kn.background.uniforms),vertexShader:kn.background.vertexShader,fragmentShader:kn.background.fragmentShader,side:En,depthTest:!1,depthWrite:!1,fog:!1,allowOverride:!1})),l.geometry.deleteAttribute("normal"),Object.defineProperty(l.material,"map",{get:function(){return this.uniforms.t2D.value}}),i.update(l)),l.material.uniforms.t2D.value=w,l.material.uniforms.backgroundIntensity.value=v.backgroundIntensity,l.material.toneMapped=$e.getTransfer(w.colorSpace)!==st,w.matrixAutoUpdate===!0&&w.updateMatrix(),l.material.uniforms.uvTransform.value.copy(w.matrix),(u!==w||h!==w.version||p!==s.toneMapping)&&(l.material.needsUpdate=!0,u=w,h=w.version,p=s.toneMapping),l.layers.enableAll(),S.unshift(l,l.geometry,l.material,0,0,null))}function f(S,v){S.getRGB(Pa,qc(s)),n.buffers.color.setClear(Pa.r,Pa.g,Pa.b,v,o)}function T(){d!==void 0&&(d.geometry.dispose(),d.material.dispose(),d=void 0),l!==void 0&&(l.geometry.dispose(),l.material.dispose(),l=void 0)}return{getClearColor:function(){return a},setClearColor:function(S,v=1){a.set(S),c=v,f(a,c)},getClearAlpha:function(){return c},setClearAlpha:function(S){c=S,f(a,c)},render:_,addToRenderList:m,dispose:T}}function b0(s,e){let t=s.getParameter(s.MAX_VERTEX_ATTRIBS),n={},i=h(null),r=i,o=!1;function a(b,C,F,H,V){let P=!1,N=u(H,F,C);r!==N&&(r=N,l(r.object)),P=p(b,H,F,V),P&&g(b,H,F,V),V!==null&&e.update(V,s.ELEMENT_ARRAY_BUFFER),(P||o)&&(o=!1,v(b,C,F,H),V!==null&&s.bindBuffer(s.ELEMENT_ARRAY_BUFFER,e.get(V).buffer))}function c(){return s.createVertexArray()}function l(b){return s.bindVertexArray(b)}function d(b){return s.deleteVertexArray(b)}function u(b,C,F){let H=F.wireframe===!0,V=n[b.id];V===void 0&&(V={},n[b.id]=V);let P=V[C.id];P===void 0&&(P={},V[C.id]=P);let N=P[H];return N===void 0&&(N=h(c()),P[H]=N),N}function h(b){let C=[],F=[],H=[];for(let V=0;V<t;V++)C[V]=0,F[V]=0,H[V]=0;return{geometry:null,program:null,wireframe:!1,newAttributes:C,enabledAttributes:F,attributeDivisors:H,object:b,attributes:{},index:null}}function p(b,C,F,H){let V=r.attributes,P=C.attributes,N=0,G=F.getAttributes();for(let z in G)if(G[z].location>=0){let te=V[z],ue=P[z];if(ue===void 0&&(z==="instanceMatrix"&&b.instanceMatrix&&(ue=b.instanceMatrix),z==="instanceColor"&&b.instanceColor&&(ue=b.instanceColor)),te===void 0||te.attribute!==ue||ue&&te.data!==ue.data)return!0;N++}return r.attributesNum!==N||r.index!==H}function g(b,C,F,H){let V={},P=C.attributes,N=0,G=F.getAttributes();for(let z in G)if(G[z].location>=0){let te=P[z];te===void 0&&(z==="instanceMatrix"&&b.instanceMatrix&&(te=b.instanceMatrix),z==="instanceColor"&&b.instanceColor&&(te=b.instanceColor));let ue={};ue.attribute=te,te&&te.data&&(ue.data=te.data),V[z]=ue,N++}r.attributes=V,r.attributesNum=N,r.index=H}function _(){let b=r.newAttributes;for(let C=0,F=b.length;C<F;C++)b[C]=0}function m(b){f(b,0)}function f(b,C){let F=r.newAttributes,H=r.enabledAttributes,V=r.attributeDivisors;F[b]=1,H[b]===0&&(s.enableVertexAttribArray(b),H[b]=1),V[b]!==C&&(s.vertexAttribDivisor(b,C),V[b]=C)}function T(){let b=r.newAttributes,C=r.enabledAttributes;for(let F=0,H=C.length;F<H;F++)C[F]!==b[F]&&(s.disableVertexAttribArray(F),C[F]=0)}function S(b,C,F,H,V,P,N){N===!0?s.vertexAttribIPointer(b,C,F,V,P):s.vertexAttribPointer(b,C,F,H,V,P)}function v(b,C,F,H){_();let V=H.attributes,P=F.getAttributes(),N=C.defaultAttributeValues;for(let G in P){let z=P[G];if(z.location>=0){let K=V[G];if(K===void 0&&(G==="instanceMatrix"&&b.instanceMatrix&&(K=b.instanceMatrix),G==="instanceColor"&&b.instanceColor&&(K=b.instanceColor)),K!==void 0){let te=K.normalized,ue=K.itemSize,ve=e.get(K);if(ve===void 0)continue;let Ee=ve.buffer,Le=ve.type,Ie=ve.bytesPerElement,Y=Le===s.INT||Le===s.UNSIGNED_INT||K.gpuType===qo;if(K.isInterleavedBufferAttribute){let J=K.data,se=J.stride,me=K.offset;if(J.isInstancedInterleavedBuffer){for(let X=0;X<z.locationSize;X++)f(z.location+X,J.meshPerAttribute);b.isInstancedMesh!==!0&&H._maxInstanceCount===void 0&&(H._maxInstanceCount=J.meshPerAttribute*J.count)}else for(let X=0;X<z.locationSize;X++)m(z.location+X);s.bindBuffer(s.ARRAY_BUFFER,Ee);for(let X=0;X<z.locationSize;X++)S(z.location+X,ue/z.locationSize,Le,te,se*Ie,(me+ue/z.locationSize*X)*Ie,Y)}else{if(K.isInstancedBufferAttribute){for(let J=0;J<z.locationSize;J++)f(z.location+J,K.meshPerAttribute);b.isInstancedMesh!==!0&&H._maxInstanceCount===void 0&&(H._maxInstanceCount=K.meshPerAttribute*K.count)}else for(let J=0;J<z.locationSize;J++)m(z.location+J);s.bindBuffer(s.ARRAY_BUFFER,Ee);for(let J=0;J<z.locationSize;J++)S(z.location+J,ue/z.locationSize,Le,te,ue*Ie,ue/z.locationSize*J*Ie,Y)}}else if(N!==void 0){let te=N[G];if(te!==void 0)switch(te.length){case 2:s.vertexAttrib2fv(z.location,te);break;case 3:s.vertexAttrib3fv(z.location,te);break;case 4:s.vertexAttrib4fv(z.location,te);break;default:s.vertexAttrib1fv(z.location,te)}}}}T()}function w(){D();for(let b in n){let C=n[b];for(let F in C){let H=C[F];for(let V in H)d(H[V].object),delete H[V];delete C[F]}delete n[b]}}function A(b){if(n[b.id]===void 0)return;let C=n[b.id];for(let F in C){let H=C[F];for(let V in H)d(H[V].object),delete H[V];delete C[F]}delete n[b.id]}function L(b){for(let C in n){let F=n[C];if(F[b.id]===void 0)continue;let H=F[b.id];for(let V in H)d(H[V].object),delete H[V];delete F[b.id]}}function D(){y(),o=!0,r!==i&&(r=i,l(r.object))}function y(){i.geometry=null,i.program=null,i.wireframe=!1}return{setup:a,reset:D,resetDefaultState:y,dispose:w,releaseStatesOfGeometry:A,releaseStatesOfProgram:L,initAttributes:_,enableAttribute:m,disableUnusedAttributes:T}}function M0(s,e,t){let n;function i(l){n=l}function r(l,d){s.drawArrays(n,l,d),t.update(d,n,1)}function o(l,d,u){u!==0&&(s.drawArraysInstanced(n,l,d,u),t.update(d,n,u))}function a(l,d,u){if(u===0)return;e.get("WEBGL_multi_draw").multiDrawArraysWEBGL(n,l,0,d,0,u);let p=0;for(let g=0;g<u;g++)p+=d[g];t.update(p,n,1)}function c(l,d,u,h){if(u===0)return;let p=e.get("WEBGL_multi_draw");if(p===null)for(let g=0;g<l.length;g++)o(l[g],d[g],h[g]);else{p.multiDrawArraysInstancedWEBGL(n,l,0,d,0,h,0,u);let g=0;for(let _=0;_<u;_++)g+=d[_]*h[_];t.update(g,n,1)}}this.setMode=i,this.render=r,this.renderInstances=o,this.renderMultiDraw=a,this.renderMultiDrawInstances=c}function S0(s,e,t,n){let i;function r(){if(i!==void 0)return i;if(e.has("EXT_texture_filter_anisotropic")===!0){let L=e.get("EXT_texture_filter_anisotropic");i=s.getParameter(L.MAX_TEXTURE_MAX_ANISOTROPY_EXT)}else i=0;return i}function o(L){return!(L!==on&&n.convert(L)!==s.getParameter(s.IMPLEMENTATION_COLOR_READ_FORMAT))}function a(L){let D=L===Fs&&(e.has("EXT_color_buffer_half_float")||e.has("EXT_color_buffer_float"));return!(L!==Cn&&n.convert(L)!==s.getParameter(s.IMPLEMENTATION_COLOR_READ_TYPE)&&L!==gn&&!D)}function c(L){if(L==="highp"){if(s.getShaderPrecisionFormat(s.VERTEX_SHADER,s.HIGH_FLOAT).precision>0&&s.getShaderPrecisionFormat(s.FRAGMENT_SHADER,s.HIGH_FLOAT).precision>0)return"highp";L="mediump"}return L==="mediump"&&s.getShaderPrecisionFormat(s.VERTEX_SHADER,s.MEDIUM_FLOAT).precision>0&&s.getShaderPrecisionFormat(s.FRAGMENT_SHADER,s.MEDIUM_FLOAT).precision>0?"mediump":"lowp"}let l=t.precision!==void 0?t.precision:"highp",d=c(l);d!==l&&(console.warn("THREE.WebGLRenderer:",l,"not supported, using",d,"instead."),l=d);let u=t.logarithmicDepthBuffer===!0,h=t.reversedDepthBuffer===!0&&e.has("EXT_clip_control"),p=s.getParameter(s.MAX_TEXTURE_IMAGE_UNITS),g=s.getParameter(s.MAX_VERTEX_TEXTURE_IMAGE_UNITS),_=s.getParameter(s.MAX_TEXTURE_SIZE),m=s.getParameter(s.MAX_CUBE_MAP_TEXTURE_SIZE),f=s.getParameter(s.MAX_VERTEX_ATTRIBS),T=s.getParameter(s.MAX_VERTEX_UNIFORM_VECTORS),S=s.getParameter(s.MAX_VARYING_VECTORS),v=s.getParameter(s.MAX_FRAGMENT_UNIFORM_VECTORS),w=g>0,A=s.getParameter(s.MAX_SAMPLES);return{isWebGL2:!0,getMaxAnisotropy:r,getMaxPrecision:c,textureFormatReadable:o,textureTypeReadable:a,precision:l,logarithmicDepthBuffer:u,reversedDepthBuffer:h,maxTextures:p,maxVertexTextures:g,maxTextureSize:_,maxCubemapSize:m,maxAttributes:f,maxVertexUniforms:T,maxVaryings:S,maxFragmentUniforms:v,vertexTextures:w,maxSamples:A}}function E0(s){let e=this,t=null,n=0,i=!1,r=!1,o=new hn,a=new je,c={value:null,needsUpdate:!1};this.uniform=c,this.numPlanes=0,this.numIntersection=0,this.init=function(u,h){let p=u.length!==0||h||n!==0||i;return i=h,n=u.length,p},this.beginShadows=function(){r=!0,d(null)},this.endShadows=function(){r=!1},this.setGlobalState=function(u,h){t=d(u,h,0)},this.setState=function(u,h,p){let g=u.clippingPlanes,_=u.clipIntersection,m=u.clipShadows,f=s.get(u);if(!i||g===null||g.length===0||r&&!m)r?d(null):l();else{let T=r?0:n,S=T*4,v=f.clippingState||null;c.value=v,v=d(g,h,S,p);for(let w=0;w!==S;++w)v[w]=t[w];f.clippingState=v,this.numIntersection=_?this.numPlanes:0,this.numPlanes+=T}};function l(){c.value!==t&&(c.value=t,c.needsUpdate=n>0),e.numPlanes=n,e.numIntersection=0}function d(u,h,p,g){let _=u!==null?u.length:0,m=null;if(_!==0){if(m=c.value,g!==!0||m===null){let f=p+_*4,T=h.matrixWorldInverse;a.getNormalMatrix(T),(m===null||m.length<f)&&(m=new Float32Array(f));for(let S=0,v=p;S!==_;++S,v+=4)o.copy(u[S]).applyMatrix4(T,a),o.normal.toArray(m,v),m[v+3]=o.constant}c.value=m,c.needsUpdate=!0}return e.numPlanes=_,e.numIntersection=0,m}}function T0(s){let e=new WeakMap;function t(o,a){return a===jo?o.mapping=ji:a===Wo&&(o.mapping=Wi),o}function n(o){if(o&&o.isTexture){let a=o.mapping;if(a===jo||a===Wo)if(e.has(o)){let c=e.get(o).texture;return t(c,o.mapping)}else{let c=o.image;if(c&&c.height>0){let l=new So(c.height);return l.fromEquirectangularTexture(s,o),e.set(o,l),o.addEventListener("dispose",i),t(l.texture,o.mapping)}else return null}}return o}function i(o){let a=o.target;a.removeEventListener("dispose",i);let c=e.get(a);c!==void 0&&(e.delete(a),c.dispose())}function r(){e=new WeakMap}return{get:n,dispose:r}}var Hs=4,Du=[.125,.215,.35,.446,.526,.582],$i=20,Jc=new Gi,Nu=new Be,$c=null,Qc=0,el=0,tl=!1,Ji=(1+Math.sqrt(5))/2,ks=1/Ji,Uu=[new I(-Ji,ks,0),new I(Ji,ks,0),new I(-ks,0,Ji),new I(ks,0,Ji),new I(0,Ji,-ks),new I(0,Ji,ks),new I(-1,1,-1),new I(1,1,-1),new I(-1,1,1),new I(1,1,1)],w0=new I,Da=class{constructor(e){this._renderer=e,this._pingPongRenderTarget=null,this._lodMax=0,this._cubeSize=0,this._lodPlanes=[],this._sizeLods=[],this._sigmas=[],this._blurMaterial=null,this._cubemapMaterial=null,this._equirectMaterial=null,this._compileMaterial(this._blurMaterial)}fromScene(e,t=0,n=.1,i=100,r={}){let{size:o=256,position:a=w0}=r;$c=this._renderer.getRenderTarget(),Qc=this._renderer.getActiveCubeFace(),el=this._renderer.getActiveMipmapLevel(),tl=this._renderer.xr.enabled,this._renderer.xr.enabled=!1,this._setSize(o);let c=this._allocateTargets();return c.depthBuffer=!0,this._sceneToCubeUV(e,n,i,c,a),t>0&&this._blur(c,0,0,t),this._applyPMREM(c),this._cleanup(c),c}fromEquirectangular(e,t=null){return this._fromTexture(e,t)}fromCubemap(e,t=null){return this._fromTexture(e,t)}compileCubemapShader(){this._cubemapMaterial===null&&(this._cubemapMaterial=Bu(),this._compileMaterial(this._cubemapMaterial))}compileEquirectangularShader(){this._equirectMaterial===null&&(this._equirectMaterial=Ou(),this._compileMaterial(this._equirectMaterial))}dispose(){this._dispose(),this._cubemapMaterial!==null&&this._cubemapMaterial.dispose(),this._equirectMaterial!==null&&this._equirectMaterial.dispose()}_setSize(e){this._lodMax=Math.floor(Math.log2(e)),this._cubeSize=Math.pow(2,this._lodMax)}_dispose(){this._blurMaterial!==null&&this._blurMaterial.dispose(),this._pingPongRenderTarget!==null&&this._pingPongRenderTarget.dispose();for(let e=0;e<this._lodPlanes.length;e++)this._lodPlanes[e].dispose()}_cleanup(e){this._renderer.setRenderTarget($c,Qc,el),this._renderer.xr.enabled=tl,e.scissorTest=!1,Ia(e,0,0,e.width,e.height)}_fromTexture(e,t){e.mapping===ji||e.mapping===Wi?this._setSize(e.image.length===0?16:e.image[0].width||e.image[0].image.width):this._setSize(e.image.width/4),$c=this._renderer.getRenderTarget(),Qc=this._renderer.getActiveCubeFace(),el=this._renderer.getActiveMipmapLevel(),tl=this._renderer.xr.enabled,this._renderer.xr.enabled=!1;let n=t||this._allocateTargets();return this._textureToCubeUV(e,n),this._applyPMREM(n),this._cleanup(n),n}_allocateTargets(){let e=3*Math.max(this._cubeSize,112),t=4*this._cubeSize,n={magFilter:Vt,minFilter:Vt,generateMipmaps:!1,type:Fs,format:on,colorSpace:Dt,depthBuffer:!1},i=Fu(e,t,n);if(this._pingPongRenderTarget===null||this._pingPongRenderTarget.width!==e||this._pingPongRenderTarget.height!==t){this._pingPongRenderTarget!==null&&this._dispose(),this._pingPongRenderTarget=Fu(e,t,n);let{_lodMax:r}=this;({sizeLods:this._sizeLods,lodPlanes:this._lodPlanes,sigmas:this._sigmas}=A0(r)),this._blurMaterial=R0(r,e,t)}return i}_compileMaterial(e){let t=new gt(this._lodPlanes[0],e);this._renderer.compile(t,Jc)}_sceneToCubeUV(e,t,n,i,r){let c=new Et(90,1,t,n),l=[1,-1,1,1,1,1],d=[1,1,1,-1,-1,-1],u=this._renderer,h=u.autoClear,p=u.toneMapping;u.getClearColor(Nu),u.toneMapping=ii,u.autoClear=!1,u.state.buffers.depth.getReversed()&&(u.setRenderTarget(i),u.clearDepth(),u.setRenderTarget(null));let _=new Ut({name:"PMREM.Background",side:Wt,depthWrite:!1,depthTest:!1}),m=new gt(new Jn,_),f=!1,T=e.background;T?T.isColor&&(_.color.copy(T),e.background=null,f=!0):(_.color.copy(Nu),f=!0);for(let S=0;S<6;S++){let v=S%3;v===0?(c.up.set(0,l[S],0),c.position.set(r.x,r.y,r.z),c.lookAt(r.x+d[S],r.y,r.z)):v===1?(c.up.set(0,0,l[S]),c.position.set(r.x,r.y,r.z),c.lookAt(r.x,r.y+d[S],r.z)):(c.up.set(0,l[S],0),c.position.set(r.x,r.y,r.z),c.lookAt(r.x,r.y,r.z+d[S]));let w=this._cubeSize;Ia(i,v*w,S>2?w:0,w,w),u.setRenderTarget(i),f&&u.render(m,c),u.render(e,c)}m.geometry.dispose(),m.material.dispose(),u.toneMapping=p,u.autoClear=h,e.background=T}_textureToCubeUV(e,t){let n=this._renderer,i=e.mapping===ji||e.mapping===Wi;i?(this._cubemapMaterial===null&&(this._cubemapMaterial=Bu()),this._cubemapMaterial.uniforms.flipEnvMap.value=e.isRenderTargetTexture===!1?-1:1):this._equirectMaterial===null&&(this._equirectMaterial=Ou());let r=i?this._cubemapMaterial:this._equirectMaterial,o=new gt(this._lodPlanes[0],r),a=r.uniforms;a.envMap.value=e;let c=this._cubeSize;Ia(t,0,0,3*c,2*c),n.setRenderTarget(t),n.render(o,Jc)}_applyPMREM(e){let t=this._renderer,n=t.autoClear;t.autoClear=!1;let i=this._lodPlanes.length;for(let r=1;r<i;r++){let o=Math.sqrt(this._sigmas[r]*this._sigmas[r]-this._sigmas[r-1]*this._sigmas[r-1]),a=Uu[(i-r-1)%Uu.length];this._blur(e,r-1,r,o,a)}t.autoClear=n}_blur(e,t,n,i,r){let o=this._pingPongRenderTarget;this._halfBlur(e,o,t,n,i,"latitudinal",r),this._halfBlur(o,e,n,n,i,"longitudinal",r)}_halfBlur(e,t,n,i,r,o,a){let c=this._renderer,l=this._blurMaterial;o!=="latitudinal"&&o!=="longitudinal"&&console.error("blur direction must be either latitudinal or longitudinal!");let d=3,u=new gt(this._lodPlanes[i],l),h=l.uniforms,p=this._sizeLods[n]-1,g=isFinite(r)?Math.PI/(2*p):2*Math.PI/(2*$i-1),_=r/g,m=isFinite(r)?1+Math.floor(d*_):$i;m>$i&&console.warn(`sigmaRadians, ${r}, is too large and will clip, as it requested ${m} samples when the maximum is set to ${$i}`);let f=[],T=0;for(let L=0;L<$i;++L){let D=L/_,y=Math.exp(-D*D/2);f.push(y),L===0?T+=y:L<m&&(T+=2*y)}for(let L=0;L<f.length;L++)f[L]=f[L]/T;h.envMap.value=e.texture,h.samples.value=m,h.weights.value=f,h.latitudinal.value=o==="latitudinal",a&&(h.poleAxis.value=a);let{_lodMax:S}=this;h.dTheta.value=g,h.mipInt.value=S-n;let v=this._sizeLods[i],w=3*v*(i>S-Hs?i-S+Hs:0),A=4*(this._cubeSize-v);Ia(t,w,A,3*v,2*v),c.setRenderTarget(t),c.render(u,Jc)}};function A0(s){let e=[],t=[],n=[],i=s,r=s-Hs+1+Du.length;for(let o=0;o<r;o++){let a=Math.pow(2,i);t.push(a);let c=1/a;o>s-Hs?c=Du[o-s+Hs-1]:o===0&&(c=0),n.push(c);let l=1/(a-2),d=-l,u=1+l,h=[d,d,u,d,u,u,d,d,u,u,d,u],p=6,g=6,_=3,m=2,f=1,T=new Float32Array(_*g*p),S=new Float32Array(m*g*p),v=new Float32Array(f*g*p);for(let A=0;A<p;A++){let L=A%3*2/3-1,D=A>2?0:-1,y=[L,D,0,L+2/3,D,0,L+2/3,D+1,0,L,D,0,L+2/3,D+1,0,L,D+1,0];T.set(y,_*g*A),S.set(h,m*g*A);let b=[A,A,A,A,A,A];v.set(b,f*g*A)}let w=new Gt;w.setAttribute("position",new yt(T,_)),w.setAttribute("uv",new yt(S,m)),w.setAttribute("faceIndex",new yt(v,f)),e.push(w),i>Hs&&i--}return{lodPlanes:e,sizeLods:t,sigmas:n}}function Fu(s,e,t){let n=new Un(s,e,t);return n.texture.mapping=Ir,n.texture.name="PMREM.cubeUv",n.scissorTest=!0,n}function Ia(s,e,t,n,i){s.viewport.set(e,t,n,i),s.scissor.set(e,t,n,i)}function R0(s,e,t){let n=new Float32Array($i),i=new I(0,1,0);return new An({name:"SphericalGaussianBlur",defines:{n:$i,CUBEUV_TEXEL_WIDTH:1/e,CUBEUV_TEXEL_HEIGHT:1/t,CUBEUV_MAX_MIP:`${s}.0`},uniforms:{envMap:{value:null},samples:{value:1},weights:{value:n},latitudinal:{value:!1},dTheta:{value:0},mipInt:{value:0},poleAxis:{value:i}},vertexShader:ul(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;
			uniform int samples;
			uniform float weights[ n ];
			uniform bool latitudinal;
			uniform float dTheta;
			uniform float mipInt;
			uniform vec3 poleAxis;

			#define ENVMAP_TYPE_CUBE_UV
			#include <cube_uv_reflection_fragment>

			vec3 getSample( float theta, vec3 axis ) {

				float cosTheta = cos( theta );
				// Rodrigues' axis-angle rotation
				vec3 sampleDirection = vOutputDirection * cosTheta
					+ cross( axis, vOutputDirection ) * sin( theta )
					+ axis * dot( axis, vOutputDirection ) * ( 1.0 - cosTheta );

				return bilinearCubeUV( envMap, sampleDirection, mipInt );

			}

			void main() {

				vec3 axis = latitudinal ? poleAxis : cross( poleAxis, vOutputDirection );

				if ( all( equal( axis, vec3( 0.0 ) ) ) ) {

					axis = vec3( vOutputDirection.z, 0.0, - vOutputDirection.x );

				}

				axis = normalize( axis );

				gl_FragColor = vec4( 0.0, 0.0, 0.0, 1.0 );
				gl_FragColor.rgb += weights[ 0 ] * getSample( 0.0, axis );

				for ( int i = 1; i < n; i++ ) {

					if ( i >= samples ) {

						break;

					}

					float theta = dTheta * float( i );
					gl_FragColor.rgb += weights[ i ] * getSample( -1.0 * theta, axis );
					gl_FragColor.rgb += weights[ i ] * getSample( theta, axis );

				}

			}
		`,blending:ni,depthTest:!1,depthWrite:!1})}function Ou(){return new An({name:"EquirectangularToCubeUV",uniforms:{envMap:{value:null}},vertexShader:ul(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			varying vec3 vOutputDirection;

			uniform sampler2D envMap;

			#include <common>

			void main() {

				vec3 outputDirection = normalize( vOutputDirection );
				vec2 uv = equirectUv( outputDirection );

				gl_FragColor = vec4( texture2D ( envMap, uv ).rgb, 1.0 );

			}
		`,blending:ni,depthTest:!1,depthWrite:!1})}function Bu(){return new An({name:"CubemapToCubeUV",uniforms:{envMap:{value:null},flipEnvMap:{value:-1}},vertexShader:ul(),fragmentShader:`

			precision mediump float;
			precision mediump int;

			uniform float flipEnvMap;

			varying vec3 vOutputDirection;

			uniform samplerCube envMap;

			void main() {

				gl_FragColor = textureCube( envMap, vec3( flipEnvMap * vOutputDirection.x, vOutputDirection.yz ) );

			}
		`,blending:ni,depthTest:!1,depthWrite:!1})}function ul(){return`

		precision mediump float;
		precision mediump int;

		attribute float faceIndex;

		varying vec3 vOutputDirection;

		// RH coordinate system; PMREM face-indexing convention
		vec3 getDirection( vec2 uv, float face ) {

			uv = 2.0 * uv - 1.0;

			vec3 direction = vec3( uv, 1.0 );

			if ( face == 0.0 ) {

				direction = direction.zyx; // ( 1, v, u ) pos x

			} else if ( face == 1.0 ) {

				direction = direction.xzy;
				direction.xz *= -1.0; // ( -u, 1, -v ) pos y

			} else if ( face == 2.0 ) {

				direction.x *= -1.0; // ( -u, v, 1 ) pos z

			} else if ( face == 3.0 ) {

				direction = direction.zyx;
				direction.xz *= -1.0; // ( -1, v, -u ) neg x

			} else if ( face == 4.0 ) {

				direction = direction.xzy;
				direction.xy *= -1.0; // ( -u, -1, v ) neg y

			} else if ( face == 5.0 ) {

				direction.z *= -1.0; // ( u, v, -1 ) neg z

			}

			return direction;

		}

		void main() {

			vOutputDirection = getDirection( uv, faceIndex );
			gl_Position = vec4( position, 1.0 );

		}
	`}function C0(s){let e=new WeakMap,t=null;function n(a){if(a&&a.isTexture){let c=a.mapping,l=c===jo||c===Wo,d=c===ji||c===Wi;if(l||d){let u=e.get(a),h=u!==void 0?u.texture.pmremVersion:0;if(a.isRenderTargetTexture&&a.pmremVersion!==h)return t===null&&(t=new Da(s)),u=l?t.fromEquirectangular(a,u):t.fromCubemap(a,u),u.texture.pmremVersion=a.pmremVersion,e.set(a,u),u.texture;if(u!==void 0)return u.texture;{let p=a.image;return l&&p&&p.height>0||d&&p&&i(p)?(t===null&&(t=new Da(s)),u=l?t.fromEquirectangular(a):t.fromCubemap(a),u.texture.pmremVersion=a.pmremVersion,e.set(a,u),a.addEventListener("dispose",r),u.texture):null}}}return a}function i(a){let c=0,l=6;for(let d=0;d<l;d++)a[d]!==void 0&&c++;return c===l}function r(a){let c=a.target;c.removeEventListener("dispose",r);let l=e.get(c);l!==void 0&&(e.delete(c),l.dispose())}function o(){e=new WeakMap,t!==null&&(t.dispose(),t=null)}return{get:n,dispose:o}}function P0(s){let e={};function t(n){if(e[n]!==void 0)return e[n];let i;switch(n){case"WEBGL_depth_texture":i=s.getExtension("WEBGL_depth_texture")||s.getExtension("MOZ_WEBGL_depth_texture")||s.getExtension("WEBKIT_WEBGL_depth_texture");break;case"EXT_texture_filter_anisotropic":i=s.getExtension("EXT_texture_filter_anisotropic")||s.getExtension("MOZ_EXT_texture_filter_anisotropic")||s.getExtension("WEBKIT_EXT_texture_filter_anisotropic");break;case"WEBGL_compressed_texture_s3tc":i=s.getExtension("WEBGL_compressed_texture_s3tc")||s.getExtension("MOZ_WEBGL_compressed_texture_s3tc")||s.getExtension("WEBKIT_WEBGL_compressed_texture_s3tc");break;case"WEBGL_compressed_texture_pvrtc":i=s.getExtension("WEBGL_compressed_texture_pvrtc")||s.getExtension("WEBKIT_WEBGL_compressed_texture_pvrtc");break;default:i=s.getExtension(n)}return e[n]=i,i}return{has:function(n){return t(n)!==null},init:function(){t("EXT_color_buffer_float"),t("WEBGL_clip_cull_distance"),t("OES_texture_float_linear"),t("EXT_color_buffer_half_float"),t("WEBGL_multisampled_render_to_texture"),t("WEBGL_render_shared_exponent")},get:function(n){let i=t(n);return i===null&&Ms("THREE.WebGLRenderer: "+n+" extension not supported."),i}}}function I0(s,e,t,n){let i={},r=new WeakMap;function o(u){let h=u.target;h.index!==null&&e.remove(h.index);for(let g in h.attributes)e.remove(h.attributes[g]);h.removeEventListener("dispose",o),delete i[h.id];let p=r.get(h);p&&(e.remove(p),r.delete(h)),n.releaseStatesOfGeometry(h),h.isInstancedBufferGeometry===!0&&delete h._maxInstanceCount,t.memory.geometries--}function a(u,h){return i[h.id]===!0||(h.addEventListener("dispose",o),i[h.id]=!0,t.memory.geometries++),h}function c(u){let h=u.attributes;for(let p in h)e.update(h[p],s.ARRAY_BUFFER)}function l(u){let h=[],p=u.index,g=u.attributes.position,_=0;if(p!==null){let T=p.array;_=p.version;for(let S=0,v=T.length;S<v;S+=3){let w=T[S+0],A=T[S+1],L=T[S+2];h.push(w,A,A,L,L,w)}}else if(g!==void 0){let T=g.array;_=g.version;for(let S=0,v=T.length/3-1;S<v;S+=3){let w=S+0,A=S+1,L=S+2;h.push(w,A,A,L,L,w)}}else return;let m=new(Xc(h)?lr:Bi)(h,1);m.version=_;let f=r.get(u);f&&e.remove(f),r.set(u,m)}function d(u){let h=r.get(u);if(h){let p=u.index;p!==null&&h.version<p.version&&l(u)}else l(u);return r.get(u)}return{get:a,update:c,getWireframeAttribute:d}}function L0(s,e,t){let n;function i(h){n=h}let r,o;function a(h){r=h.type,o=h.bytesPerElement}function c(h,p){s.drawElements(n,p,r,h*o),t.update(p,n,1)}function l(h,p,g){g!==0&&(s.drawElementsInstanced(n,p,r,h*o,g),t.update(p,n,g))}function d(h,p,g){if(g===0)return;e.get("WEBGL_multi_draw").multiDrawElementsWEBGL(n,p,0,r,h,0,g);let m=0;for(let f=0;f<g;f++)m+=p[f];t.update(m,n,1)}function u(h,p,g,_){if(g===0)return;let m=e.get("WEBGL_multi_draw");if(m===null)for(let f=0;f<h.length;f++)l(h[f]/o,p[f],_[f]);else{m.multiDrawElementsInstancedWEBGL(n,p,0,r,h,0,_,0,g);let f=0;for(let T=0;T<g;T++)f+=p[T]*_[T];t.update(f,n,1)}}this.setMode=i,this.setIndex=a,this.render=c,this.renderInstances=l,this.renderMultiDraw=d,this.renderMultiDrawInstances=u}function D0(s){let e={geometries:0,textures:0},t={frame:0,calls:0,triangles:0,points:0,lines:0};function n(r,o,a){switch(t.calls++,o){case s.TRIANGLES:t.triangles+=a*(r/3);break;case s.LINES:t.lines+=a*(r/2);break;case s.LINE_STRIP:t.lines+=a*(r-1);break;case s.LINE_LOOP:t.lines+=a*r;break;case s.POINTS:t.points+=a*r;break;default:console.error("THREE.WebGLInfo: Unknown draw mode:",o);break}}function i(){t.calls=0,t.triangles=0,t.points=0,t.lines=0}return{memory:e,render:t,programs:null,autoReset:!0,reset:i,update:n}}function N0(s,e,t){let n=new WeakMap,i=new et;function r(o,a,c){let l=o.morphTargetInfluences,d=a.morphAttributes.position||a.morphAttributes.normal||a.morphAttributes.color,u=d!==void 0?d.length:0,h=n.get(a);if(h===void 0||h.count!==u){let y=function(){L.dispose(),n.delete(a),a.removeEventListener("dispose",y)};h!==void 0&&h.texture.dispose();let p=a.morphAttributes.position!==void 0,g=a.morphAttributes.normal!==void 0,_=a.morphAttributes.color!==void 0,m=a.morphAttributes.position||[],f=a.morphAttributes.normal||[],T=a.morphAttributes.color||[],S=0;p===!0&&(S=1),g===!0&&(S=2),_===!0&&(S=3);let v=a.attributes.position.count*S,w=1;v>e.maxTextureSize&&(w=Math.ceil(v/e.maxTextureSize),v=e.maxTextureSize);let A=new Float32Array(v*w*4*u),L=new ar(A,v,w,u);L.type=gn,L.needsUpdate=!0;let D=S*4;for(let b=0;b<u;b++){let C=m[b],F=f[b],H=T[b],V=v*w*4*b;for(let P=0;P<C.count;P++){let N=P*D;p===!0&&(i.fromBufferAttribute(C,P),A[V+N+0]=i.x,A[V+N+1]=i.y,A[V+N+2]=i.z,A[V+N+3]=0),g===!0&&(i.fromBufferAttribute(F,P),A[V+N+4]=i.x,A[V+N+5]=i.y,A[V+N+6]=i.z,A[V+N+7]=0),_===!0&&(i.fromBufferAttribute(H,P),A[V+N+8]=i.x,A[V+N+9]=i.y,A[V+N+10]=i.z,A[V+N+11]=H.itemSize===4?i.w:1)}}h={count:u,texture:L,size:new Fe(v,w)},n.set(a,h),a.addEventListener("dispose",y)}if(o.isInstancedMesh===!0&&o.morphTexture!==null)c.getUniforms().setValue(s,"morphTexture",o.morphTexture,t);else{let p=0;for(let _=0;_<l.length;_++)p+=l[_];let g=a.morphTargetsRelative?1:1-p;c.getUniforms().setValue(s,"morphTargetBaseInfluence",g),c.getUniforms().setValue(s,"morphTargetInfluences",l)}c.getUniforms().setValue(s,"morphTargetsTexture",h.texture,t),c.getUniforms().setValue(s,"morphTargetsTextureSize",h.size)}return{update:r}}function U0(s,e,t,n){let i=new WeakMap;function r(c){let l=n.render.frame,d=c.geometry,u=e.get(c,d);if(i.get(u)!==l&&(e.update(u),i.set(u,l)),c.isInstancedMesh&&(c.hasEventListener("dispose",a)===!1&&c.addEventListener("dispose",a),i.get(c)!==l&&(t.update(c.instanceMatrix,s.ARRAY_BUFFER),c.instanceColor!==null&&t.update(c.instanceColor,s.ARRAY_BUFFER),i.set(c,l))),c.isSkinnedMesh){let h=c.skeleton;i.get(h)!==l&&(h.update(),i.set(h,l))}return u}function o(){i=new WeakMap}function a(c){let l=c.target;l.removeEventListener("dispose",a),t.remove(l.instanceMatrix),l.instanceColor!==null&&t.remove(l.instanceColor)}return{update:r,dispose:o}}var ih=new Tt,zu=new yr(1,1),sh=new ar,rh=new bo,oh=new ur,ku=[],Hu=[],Vu=new Float32Array(16),Gu=new Float32Array(9),ju=new Float32Array(4);function Gs(s,e,t){let n=s[0];if(n<=0||n>0)return s;let i=e*t,r=ku[i];if(r===void 0&&(r=new Float32Array(i),ku[i]=r),e!==0){n.toArray(r,0);for(let o=1,a=0;o!==e;++o)a+=t,s[o].toArray(r,a)}return r}function wt(s,e){if(s.length!==e.length)return!1;for(let t=0,n=s.length;t<n;t++)if(s[t]!==e[t])return!1;return!0}function At(s,e){for(let t=0,n=e.length;t<n;t++)s[t]=e[t]}function Ua(s,e){let t=Hu[e];t===void 0&&(t=new Int32Array(e),Hu[e]=t);for(let n=0;n!==e;++n)t[n]=s.allocateTextureUnit();return t}function F0(s,e){let t=this.cache;t[0]!==e&&(s.uniform1f(this.addr,e),t[0]=e)}function O0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y)&&(s.uniform2f(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(wt(t,e))return;s.uniform2fv(this.addr,e),At(t,e)}}function B0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y||t[2]!==e.z)&&(s.uniform3f(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else if(e.r!==void 0)(t[0]!==e.r||t[1]!==e.g||t[2]!==e.b)&&(s.uniform3f(this.addr,e.r,e.g,e.b),t[0]=e.r,t[1]=e.g,t[2]=e.b);else{if(wt(t,e))return;s.uniform3fv(this.addr,e),At(t,e)}}function z0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y||t[2]!==e.z||t[3]!==e.w)&&(s.uniform4f(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(wt(t,e))return;s.uniform4fv(this.addr,e),At(t,e)}}function k0(s,e){let t=this.cache,n=e.elements;if(n===void 0){if(wt(t,e))return;s.uniformMatrix2fv(this.addr,!1,e),At(t,e)}else{if(wt(t,n))return;ju.set(n),s.uniformMatrix2fv(this.addr,!1,ju),At(t,n)}}function H0(s,e){let t=this.cache,n=e.elements;if(n===void 0){if(wt(t,e))return;s.uniformMatrix3fv(this.addr,!1,e),At(t,e)}else{if(wt(t,n))return;Gu.set(n),s.uniformMatrix3fv(this.addr,!1,Gu),At(t,n)}}function V0(s,e){let t=this.cache,n=e.elements;if(n===void 0){if(wt(t,e))return;s.uniformMatrix4fv(this.addr,!1,e),At(t,e)}else{if(wt(t,n))return;Vu.set(n),s.uniformMatrix4fv(this.addr,!1,Vu),At(t,n)}}function G0(s,e){let t=this.cache;t[0]!==e&&(s.uniform1i(this.addr,e),t[0]=e)}function j0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y)&&(s.uniform2i(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(wt(t,e))return;s.uniform2iv(this.addr,e),At(t,e)}}function W0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y||t[2]!==e.z)&&(s.uniform3i(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(wt(t,e))return;s.uniform3iv(this.addr,e),At(t,e)}}function X0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y||t[2]!==e.z||t[3]!==e.w)&&(s.uniform4i(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(wt(t,e))return;s.uniform4iv(this.addr,e),At(t,e)}}function q0(s,e){let t=this.cache;t[0]!==e&&(s.uniform1ui(this.addr,e),t[0]=e)}function Y0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y)&&(s.uniform2ui(this.addr,e.x,e.y),t[0]=e.x,t[1]=e.y);else{if(wt(t,e))return;s.uniform2uiv(this.addr,e),At(t,e)}}function Z0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y||t[2]!==e.z)&&(s.uniform3ui(this.addr,e.x,e.y,e.z),t[0]=e.x,t[1]=e.y,t[2]=e.z);else{if(wt(t,e))return;s.uniform3uiv(this.addr,e),At(t,e)}}function K0(s,e){let t=this.cache;if(e.x!==void 0)(t[0]!==e.x||t[1]!==e.y||t[2]!==e.z||t[3]!==e.w)&&(s.uniform4ui(this.addr,e.x,e.y,e.z,e.w),t[0]=e.x,t[1]=e.y,t[2]=e.z,t[3]=e.w);else{if(wt(t,e))return;s.uniform4uiv(this.addr,e),At(t,e)}}function J0(s,e,t){let n=this.cache,i=t.allocateTextureUnit();n[0]!==i&&(s.uniform1i(this.addr,i),n[0]=i);let r;this.type===s.SAMPLER_2D_SHADOW?(zu.compareFunction=Gc,r=zu):r=ih,t.setTexture2D(e||r,i)}function $0(s,e,t){let n=this.cache,i=t.allocateTextureUnit();n[0]!==i&&(s.uniform1i(this.addr,i),n[0]=i),t.setTexture3D(e||rh,i)}function Q0(s,e,t){let n=this.cache,i=t.allocateTextureUnit();n[0]!==i&&(s.uniform1i(this.addr,i),n[0]=i),t.setTextureCube(e||oh,i)}function e1(s,e,t){let n=this.cache,i=t.allocateTextureUnit();n[0]!==i&&(s.uniform1i(this.addr,i),n[0]=i),t.setTexture2DArray(e||sh,i)}function t1(s){switch(s){case 5126:return F0;case 35664:return O0;case 35665:return B0;case 35666:return z0;case 35674:return k0;case 35675:return H0;case 35676:return V0;case 5124:case 35670:return G0;case 35667:case 35671:return j0;case 35668:case 35672:return W0;case 35669:case 35673:return X0;case 5125:return q0;case 36294:return Y0;case 36295:return Z0;case 36296:return K0;case 35678:case 36198:case 36298:case 36306:case 35682:return J0;case 35679:case 36299:case 36307:return $0;case 35680:case 36300:case 36308:case 36293:return Q0;case 36289:case 36303:case 36311:case 36292:return e1}}function n1(s,e){s.uniform1fv(this.addr,e)}function i1(s,e){let t=Gs(e,this.size,2);s.uniform2fv(this.addr,t)}function s1(s,e){let t=Gs(e,this.size,3);s.uniform3fv(this.addr,t)}function r1(s,e){let t=Gs(e,this.size,4);s.uniform4fv(this.addr,t)}function o1(s,e){let t=Gs(e,this.size,4);s.uniformMatrix2fv(this.addr,!1,t)}function a1(s,e){let t=Gs(e,this.size,9);s.uniformMatrix3fv(this.addr,!1,t)}function c1(s,e){let t=Gs(e,this.size,16);s.uniformMatrix4fv(this.addr,!1,t)}function l1(s,e){s.uniform1iv(this.addr,e)}function d1(s,e){s.uniform2iv(this.addr,e)}function u1(s,e){s.uniform3iv(this.addr,e)}function h1(s,e){s.uniform4iv(this.addr,e)}function f1(s,e){s.uniform1uiv(this.addr,e)}function p1(s,e){s.uniform2uiv(this.addr,e)}function m1(s,e){s.uniform3uiv(this.addr,e)}function g1(s,e){s.uniform4uiv(this.addr,e)}function _1(s,e,t){let n=this.cache,i=e.length,r=Ua(t,i);wt(n,r)||(s.uniform1iv(this.addr,r),At(n,r));for(let o=0;o!==i;++o)t.setTexture2D(e[o]||ih,r[o])}function x1(s,e,t){let n=this.cache,i=e.length,r=Ua(t,i);wt(n,r)||(s.uniform1iv(this.addr,r),At(n,r));for(let o=0;o!==i;++o)t.setTexture3D(e[o]||rh,r[o])}function y1(s,e,t){let n=this.cache,i=e.length,r=Ua(t,i);wt(n,r)||(s.uniform1iv(this.addr,r),At(n,r));for(let o=0;o!==i;++o)t.setTextureCube(e[o]||oh,r[o])}function v1(s,e,t){let n=this.cache,i=e.length,r=Ua(t,i);wt(n,r)||(s.uniform1iv(this.addr,r),At(n,r));for(let o=0;o!==i;++o)t.setTexture2DArray(e[o]||sh,r[o])}function b1(s){switch(s){case 5126:return n1;case 35664:return i1;case 35665:return s1;case 35666:return r1;case 35674:return o1;case 35675:return a1;case 35676:return c1;case 5124:case 35670:return l1;case 35667:case 35671:return d1;case 35668:case 35672:return u1;case 35669:case 35673:return h1;case 5125:return f1;case 36294:return p1;case 36295:return m1;case 36296:return g1;case 35678:case 36198:case 36298:case 36306:case 35682:return _1;case 35679:case 36299:case 36307:return x1;case 35680:case 36300:case 36308:case 36293:return y1;case 36289:case 36303:case 36311:case 36292:return v1}}var il=class{constructor(e,t,n){this.id=e,this.addr=n,this.cache=[],this.type=t.type,this.setValue=t1(t.type)}},sl=class{constructor(e,t,n){this.id=e,this.addr=n,this.cache=[],this.type=t.type,this.size=t.size,this.setValue=b1(t.type)}},rl=class{constructor(e){this.id=e,this.seq=[],this.map={}}setValue(e,t,n){let i=this.seq;for(let r=0,o=i.length;r!==o;++r){let a=i[r];a.setValue(e,t[a.id],n)}}},nl=/(\w+)(\])?(\[|\.)?/g;function Wu(s,e){s.seq.push(e),s.map[e.id]=e}function M1(s,e,t){let n=s.name,i=n.length;for(nl.lastIndex=0;;){let r=nl.exec(n),o=nl.lastIndex,a=r[1],c=r[2]==="]",l=r[3];if(c&&(a=a|0),l===void 0||l==="["&&o+2===i){Wu(t,l===void 0?new il(a,s,e):new sl(a,s,e));break}else{let u=t.map[a];u===void 0&&(u=new rl(a),Wu(t,u)),t=u}}}var Vs=class{constructor(e,t){this.seq=[],this.map={};let n=e.getProgramParameter(t,e.ACTIVE_UNIFORMS);for(let i=0;i<n;++i){let r=e.getActiveUniform(t,i),o=e.getUniformLocation(t,r.name);M1(r,o,this)}}setValue(e,t,n,i){let r=this.map[t];r!==void 0&&r.setValue(e,n,i)}setOptional(e,t,n){let i=t[n];i!==void 0&&this.setValue(e,n,i)}static upload(e,t,n,i){for(let r=0,o=t.length;r!==o;++r){let a=t[r],c=n[a.id];c.needsUpdate!==!1&&a.setValue(e,c.value,i)}}static seqWithValue(e,t){let n=[];for(let i=0,r=e.length;i!==r;++i){let o=e[i];o.id in t&&n.push(o)}return n}};function Xu(s,e,t){let n=s.createShader(e);return s.shaderSource(n,t),s.compileShader(n),n}var S1=37297,E1=0;function T1(s,e){let t=s.split(`
`),n=[],i=Math.max(e-6,0),r=Math.min(e+6,t.length);for(let o=i;o<r;o++){let a=o+1;n.push(`${a===e?">":" "} ${a}: ${t[o]}`)}return n.join(`
`)}var qu=new je;function w1(s){$e._getMatrix(qu,$e.workingColorSpace,s);let e=`mat3( ${qu.elements.map(t=>t.toFixed(4))} )`;switch($e.getTransfer(s)){case rr:return[e,"LinearTransferOETF"];case st:return[e,"sRGBTransferOETF"];default:return console.warn("THREE.WebGLProgram: Unsupported color space: ",s),[e,"LinearTransferOETF"]}}function Yu(s,e,t){let n=s.getShaderParameter(e,s.COMPILE_STATUS),r=(s.getShaderInfoLog(e)||"").trim();if(n&&r==="")return"";let o=/ERROR: 0:(\d+)/.exec(r);if(o){let a=parseInt(o[1]);return t.toUpperCase()+`

`+r+`

`+T1(s.getShaderSource(e),a)}else return r}function A1(s,e){let t=w1(e);return[`vec4 ${s}( vec4 value ) {`,`	return ${t[1]}( vec4( value.rgb * ${t[0]}, value.a ) );`,"}"].join(`
`)}function R1(s,e){let t;switch(e){case cu:t="Linear";break;case lu:t="Reinhard";break;case du:t="Cineon";break;case Go:t="ACESFilmic";break;case hu:t="AgX";break;case fu:t="Neutral";break;case uu:t="Custom";break;default:console.warn("THREE.WebGLProgram: Unsupported toneMapping:",e),t="Linear"}return"vec3 "+s+"( vec3 color ) { return "+t+"ToneMapping( color ); }"}var La=new I;function C1(){$e.getLuminanceCoefficients(La);let s=La.x.toFixed(4),e=La.y.toFixed(4),t=La.z.toFixed(4);return["float luminance( const in vec3 rgb ) {",`	const vec3 weights = vec3( ${s}, ${e}, ${t} );`,"	return dot( weights, rgb );","}"].join(`
`)}function P1(s){return[s.extensionClipCullDistance?"#extension GL_ANGLE_clip_cull_distance : require":"",s.extensionMultiDraw?"#extension GL_ANGLE_multi_draw : require":""].filter(Or).join(`
`)}function I1(s){let e=[];for(let t in s){let n=s[t];n!==!1&&e.push("#define "+t+" "+n)}return e.join(`
`)}function L1(s,e){let t={},n=s.getProgramParameter(e,s.ACTIVE_ATTRIBUTES);for(let i=0;i<n;i++){let r=s.getActiveAttrib(e,i),o=r.name,a=1;r.type===s.FLOAT_MAT2&&(a=2),r.type===s.FLOAT_MAT3&&(a=3),r.type===s.FLOAT_MAT4&&(a=4),t[o]={type:r.type,location:s.getAttribLocation(e,o),locationSize:a}}return t}function Or(s){return s!==""}function Zu(s,e){let t=e.numSpotLightShadows+e.numSpotLightMaps-e.numSpotLightShadowsWithMaps;return s.replace(/NUM_DIR_LIGHTS/g,e.numDirLights).replace(/NUM_SPOT_LIGHTS/g,e.numSpotLights).replace(/NUM_SPOT_LIGHT_MAPS/g,e.numSpotLightMaps).replace(/NUM_SPOT_LIGHT_COORDS/g,t).replace(/NUM_RECT_AREA_LIGHTS/g,e.numRectAreaLights).replace(/NUM_POINT_LIGHTS/g,e.numPointLights).replace(/NUM_HEMI_LIGHTS/g,e.numHemiLights).replace(/NUM_DIR_LIGHT_SHADOWS/g,e.numDirLightShadows).replace(/NUM_SPOT_LIGHT_SHADOWS_WITH_MAPS/g,e.numSpotLightShadowsWithMaps).replace(/NUM_SPOT_LIGHT_SHADOWS/g,e.numSpotLightShadows).replace(/NUM_POINT_LIGHT_SHADOWS/g,e.numPointLightShadows)}function Ku(s,e){return s.replace(/NUM_CLIPPING_PLANES/g,e.numClippingPlanes).replace(/UNION_CLIPPING_PLANES/g,e.numClippingPlanes-e.numClipIntersection)}var D1=/^[ \t]*#include +<([\w\d./]+)>/gm;function ol(s){return s.replace(D1,U1)}var N1=new Map;function U1(s,e){let t=Ye[e];if(t===void 0){let n=N1.get(e);if(n!==void 0)t=Ye[n],console.warn('THREE.WebGLRenderer: Shader chunk "%s" has been deprecated. Use "%s" instead.',e,n);else throw new Error("Can not resolve #include <"+e+">")}return ol(t)}var F1=/#pragma unroll_loop_start\s+for\s*\(\s*int\s+i\s*=\s*(\d+)\s*;\s*i\s*<\s*(\d+)\s*;\s*i\s*\+\+\s*\)\s*{([\s\S]+?)}\s+#pragma unroll_loop_end/g;function Ju(s){return s.replace(F1,O1)}function O1(s,e,t,n){let i="";for(let r=parseInt(e);r<parseInt(t);r++)i+=n.replace(/\[\s*i\s*\]/g,"[ "+r+" ]").replace(/UNROLLED_LOOP_INDEX/g,r);return i}function $u(s){let e=`precision ${s.precision} float;
	precision ${s.precision} int;
	precision ${s.precision} sampler2D;
	precision ${s.precision} samplerCube;
	precision ${s.precision} sampler3D;
	precision ${s.precision} sampler2DArray;
	precision ${s.precision} sampler2DShadow;
	precision ${s.precision} samplerCubeShadow;
	precision ${s.precision} sampler2DArrayShadow;
	precision ${s.precision} isampler2D;
	precision ${s.precision} isampler3D;
	precision ${s.precision} isamplerCube;
	precision ${s.precision} isampler2DArray;
	precision ${s.precision} usampler2D;
	precision ${s.precision} usampler3D;
	precision ${s.precision} usamplerCube;
	precision ${s.precision} usampler2DArray;
	`;return s.precision==="highp"?e+=`
#define HIGH_PRECISION`:s.precision==="mediump"?e+=`
#define MEDIUM_PRECISION`:s.precision==="lowp"&&(e+=`
#define LOW_PRECISION`),e}function B1(s){let e="SHADOWMAP_TYPE_BASIC";return s.shadowMapType===Pr?e="SHADOWMAP_TYPE_PCF":s.shadowMapType===Hd?e="SHADOWMAP_TYPE_PCF_SOFT":s.shadowMapType===zn&&(e="SHADOWMAP_TYPE_VSM"),e}function z1(s){let e="ENVMAP_TYPE_CUBE";if(s.envMap)switch(s.envMapMode){case ji:case Wi:e="ENVMAP_TYPE_CUBE";break;case Ir:e="ENVMAP_TYPE_CUBE_UV";break}return e}function k1(s){let e="ENVMAP_MODE_REFLECTION";if(s.envMap)switch(s.envMapMode){case Wi:e="ENVMAP_MODE_REFRACTION";break}return e}function H1(s){let e="ENVMAP_BLENDING_NONE";if(s.envMap)switch(s.combine){case Lc:e="ENVMAP_BLENDING_MULTIPLY";break;case ou:e="ENVMAP_BLENDING_MIX";break;case au:e="ENVMAP_BLENDING_ADD";break}return e}function V1(s){let e=s.envMapCubeUVHeight;if(e===null)return null;let t=Math.log2(e)-2,n=1/e;return{texelWidth:1/(3*Math.max(Math.pow(2,t),112)),texelHeight:n,maxMip:t}}function G1(s,e,t,n){let i=s.getContext(),r=t.defines,o=t.vertexShader,a=t.fragmentShader,c=B1(t),l=z1(t),d=k1(t),u=H1(t),h=V1(t),p=P1(t),g=I1(r),_=i.createProgram(),m,f,T=t.glslVersion?"#version "+t.glslVersion+`
`:"";t.isRawShaderMaterial?(m=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,g].filter(Or).join(`
`),m.length>0&&(m+=`
`),f=["#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,g].filter(Or).join(`
`),f.length>0&&(f+=`
`)):(m=[$u(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,g,t.extensionClipCullDistance?"#define USE_CLIP_DISTANCE":"",t.batching?"#define USE_BATCHING":"",t.batchingColor?"#define USE_BATCHING_COLOR":"",t.instancing?"#define USE_INSTANCING":"",t.instancingColor?"#define USE_INSTANCING_COLOR":"",t.instancingMorph?"#define USE_INSTANCING_MORPH":"",t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.map?"#define USE_MAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+d:"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.displacementMap?"#define USE_DISPLACEMENTMAP":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.mapUv?"#define MAP_UV "+t.mapUv:"",t.alphaMapUv?"#define ALPHAMAP_UV "+t.alphaMapUv:"",t.lightMapUv?"#define LIGHTMAP_UV "+t.lightMapUv:"",t.aoMapUv?"#define AOMAP_UV "+t.aoMapUv:"",t.emissiveMapUv?"#define EMISSIVEMAP_UV "+t.emissiveMapUv:"",t.bumpMapUv?"#define BUMPMAP_UV "+t.bumpMapUv:"",t.normalMapUv?"#define NORMALMAP_UV "+t.normalMapUv:"",t.displacementMapUv?"#define DISPLACEMENTMAP_UV "+t.displacementMapUv:"",t.metalnessMapUv?"#define METALNESSMAP_UV "+t.metalnessMapUv:"",t.roughnessMapUv?"#define ROUGHNESSMAP_UV "+t.roughnessMapUv:"",t.anisotropyMapUv?"#define ANISOTROPYMAP_UV "+t.anisotropyMapUv:"",t.clearcoatMapUv?"#define CLEARCOATMAP_UV "+t.clearcoatMapUv:"",t.clearcoatNormalMapUv?"#define CLEARCOAT_NORMALMAP_UV "+t.clearcoatNormalMapUv:"",t.clearcoatRoughnessMapUv?"#define CLEARCOAT_ROUGHNESSMAP_UV "+t.clearcoatRoughnessMapUv:"",t.iridescenceMapUv?"#define IRIDESCENCEMAP_UV "+t.iridescenceMapUv:"",t.iridescenceThicknessMapUv?"#define IRIDESCENCE_THICKNESSMAP_UV "+t.iridescenceThicknessMapUv:"",t.sheenColorMapUv?"#define SHEEN_COLORMAP_UV "+t.sheenColorMapUv:"",t.sheenRoughnessMapUv?"#define SHEEN_ROUGHNESSMAP_UV "+t.sheenRoughnessMapUv:"",t.specularMapUv?"#define SPECULARMAP_UV "+t.specularMapUv:"",t.specularColorMapUv?"#define SPECULAR_COLORMAP_UV "+t.specularColorMapUv:"",t.specularIntensityMapUv?"#define SPECULAR_INTENSITYMAP_UV "+t.specularIntensityMapUv:"",t.transmissionMapUv?"#define TRANSMISSIONMAP_UV "+t.transmissionMapUv:"",t.thicknessMapUv?"#define THICKNESSMAP_UV "+t.thicknessMapUv:"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.flatShading?"#define FLAT_SHADED":"",t.skinning?"#define USE_SKINNING":"",t.morphTargets?"#define USE_MORPHTARGETS":"",t.morphNormals&&t.flatShading===!1?"#define USE_MORPHNORMALS":"",t.morphColors?"#define USE_MORPHCOLORS":"",t.morphTargetsCount>0?"#define MORPHTARGETS_TEXTURE_STRIDE "+t.morphTextureStride:"",t.morphTargetsCount>0?"#define MORPHTARGETS_COUNT "+t.morphTargetsCount:"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+c:"",t.sizeAttenuation?"#define USE_SIZEATTENUATION":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.logarithmicDepthBuffer?"#define USE_LOGARITHMIC_DEPTH_BUFFER":"",t.reversedDepthBuffer?"#define USE_REVERSED_DEPTH_BUFFER":"","uniform mat4 modelMatrix;","uniform mat4 modelViewMatrix;","uniform mat4 projectionMatrix;","uniform mat4 viewMatrix;","uniform mat3 normalMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;","#ifdef USE_INSTANCING","	attribute mat4 instanceMatrix;","#endif","#ifdef USE_INSTANCING_COLOR","	attribute vec3 instanceColor;","#endif","#ifdef USE_INSTANCING_MORPH","	uniform sampler2D morphTexture;","#endif","attribute vec3 position;","attribute vec3 normal;","attribute vec2 uv;","#ifdef USE_UV1","	attribute vec2 uv1;","#endif","#ifdef USE_UV2","	attribute vec2 uv2;","#endif","#ifdef USE_UV3","	attribute vec2 uv3;","#endif","#ifdef USE_TANGENT","	attribute vec4 tangent;","#endif","#if defined( USE_COLOR_ALPHA )","	attribute vec4 color;","#elif defined( USE_COLOR )","	attribute vec3 color;","#endif","#ifdef USE_SKINNING","	attribute vec4 skinIndex;","	attribute vec4 skinWeight;","#endif",`
`].filter(Or).join(`
`),f=[$u(t),"#define SHADER_TYPE "+t.shaderType,"#define SHADER_NAME "+t.shaderName,g,t.useFog&&t.fog?"#define USE_FOG":"",t.useFog&&t.fogExp2?"#define FOG_EXP2":"",t.alphaToCoverage?"#define ALPHA_TO_COVERAGE":"",t.map?"#define USE_MAP":"",t.matcap?"#define USE_MATCAP":"",t.envMap?"#define USE_ENVMAP":"",t.envMap?"#define "+l:"",t.envMap?"#define "+d:"",t.envMap?"#define "+u:"",h?"#define CUBEUV_TEXEL_WIDTH "+h.texelWidth:"",h?"#define CUBEUV_TEXEL_HEIGHT "+h.texelHeight:"",h?"#define CUBEUV_MAX_MIP "+h.maxMip+".0":"",t.lightMap?"#define USE_LIGHTMAP":"",t.aoMap?"#define USE_AOMAP":"",t.bumpMap?"#define USE_BUMPMAP":"",t.normalMap?"#define USE_NORMALMAP":"",t.normalMapObjectSpace?"#define USE_NORMALMAP_OBJECTSPACE":"",t.normalMapTangentSpace?"#define USE_NORMALMAP_TANGENTSPACE":"",t.emissiveMap?"#define USE_EMISSIVEMAP":"",t.anisotropy?"#define USE_ANISOTROPY":"",t.anisotropyMap?"#define USE_ANISOTROPYMAP":"",t.clearcoat?"#define USE_CLEARCOAT":"",t.clearcoatMap?"#define USE_CLEARCOATMAP":"",t.clearcoatRoughnessMap?"#define USE_CLEARCOAT_ROUGHNESSMAP":"",t.clearcoatNormalMap?"#define USE_CLEARCOAT_NORMALMAP":"",t.dispersion?"#define USE_DISPERSION":"",t.iridescence?"#define USE_IRIDESCENCE":"",t.iridescenceMap?"#define USE_IRIDESCENCEMAP":"",t.iridescenceThicknessMap?"#define USE_IRIDESCENCE_THICKNESSMAP":"",t.specularMap?"#define USE_SPECULARMAP":"",t.specularColorMap?"#define USE_SPECULAR_COLORMAP":"",t.specularIntensityMap?"#define USE_SPECULAR_INTENSITYMAP":"",t.roughnessMap?"#define USE_ROUGHNESSMAP":"",t.metalnessMap?"#define USE_METALNESSMAP":"",t.alphaMap?"#define USE_ALPHAMAP":"",t.alphaTest?"#define USE_ALPHATEST":"",t.alphaHash?"#define USE_ALPHAHASH":"",t.sheen?"#define USE_SHEEN":"",t.sheenColorMap?"#define USE_SHEEN_COLORMAP":"",t.sheenRoughnessMap?"#define USE_SHEEN_ROUGHNESSMAP":"",t.transmission?"#define USE_TRANSMISSION":"",t.transmissionMap?"#define USE_TRANSMISSIONMAP":"",t.thicknessMap?"#define USE_THICKNESSMAP":"",t.vertexTangents&&t.flatShading===!1?"#define USE_TANGENT":"",t.vertexColors||t.instancingColor||t.batchingColor?"#define USE_COLOR":"",t.vertexAlphas?"#define USE_COLOR_ALPHA":"",t.vertexUv1s?"#define USE_UV1":"",t.vertexUv2s?"#define USE_UV2":"",t.vertexUv3s?"#define USE_UV3":"",t.pointsUvs?"#define USE_POINTS_UV":"",t.gradientMap?"#define USE_GRADIENTMAP":"",t.flatShading?"#define FLAT_SHADED":"",t.doubleSided?"#define DOUBLE_SIDED":"",t.flipSided?"#define FLIP_SIDED":"",t.shadowMapEnabled?"#define USE_SHADOWMAP":"",t.shadowMapEnabled?"#define "+c:"",t.premultipliedAlpha?"#define PREMULTIPLIED_ALPHA":"",t.numLightProbes>0?"#define USE_LIGHT_PROBES":"",t.decodeVideoTexture?"#define DECODE_VIDEO_TEXTURE":"",t.decodeVideoTextureEmissive?"#define DECODE_VIDEO_TEXTURE_EMISSIVE":"",t.logarithmicDepthBuffer?"#define USE_LOGARITHMIC_DEPTH_BUFFER":"",t.reversedDepthBuffer?"#define USE_REVERSED_DEPTH_BUFFER":"","uniform mat4 viewMatrix;","uniform vec3 cameraPosition;","uniform bool isOrthographic;",t.toneMapping!==ii?"#define TONE_MAPPING":"",t.toneMapping!==ii?Ye.tonemapping_pars_fragment:"",t.toneMapping!==ii?R1("toneMapping",t.toneMapping):"",t.dithering?"#define DITHERING":"",t.opaque?"#define OPAQUE":"",Ye.colorspace_pars_fragment,A1("linearToOutputTexel",t.outputColorSpace),C1(),t.useDepthPacking?"#define DEPTH_PACKING "+t.depthPacking:"",`
`].filter(Or).join(`
`)),o=ol(o),o=Zu(o,t),o=Ku(o,t),a=ol(a),a=Zu(a,t),a=Ku(a,t),o=Ju(o),a=Ju(a),t.isRawShaderMaterial!==!0&&(T=`#version 300 es
`,m=[p,"#define attribute in","#define varying out","#define texture2D texture"].join(`
`)+`
`+m,f=["#define varying in",t.glslVersion===jc?"":"layout(location = 0) out highp vec4 pc_fragColor;",t.glslVersion===jc?"":"#define gl_FragColor pc_fragColor","#define gl_FragDepthEXT gl_FragDepth","#define texture2D texture","#define textureCube texture","#define texture2DProj textureProj","#define texture2DLodEXT textureLod","#define texture2DProjLodEXT textureProjLod","#define textureCubeLodEXT textureLod","#define texture2DGradEXT textureGrad","#define texture2DProjGradEXT textureProjGrad","#define textureCubeGradEXT textureGrad"].join(`
`)+`
`+f);let S=T+m+o,v=T+f+a,w=Xu(i,i.VERTEX_SHADER,S),A=Xu(i,i.FRAGMENT_SHADER,v);i.attachShader(_,w),i.attachShader(_,A),t.index0AttributeName!==void 0?i.bindAttribLocation(_,0,t.index0AttributeName):t.morphTargets===!0&&i.bindAttribLocation(_,0,"position"),i.linkProgram(_);function L(C){if(s.debug.checkShaderErrors){let F=i.getProgramInfoLog(_)||"",H=i.getShaderInfoLog(w)||"",V=i.getShaderInfoLog(A)||"",P=F.trim(),N=H.trim(),G=V.trim(),z=!0,K=!0;if(i.getProgramParameter(_,i.LINK_STATUS)===!1)if(z=!1,typeof s.debug.onShaderError=="function")s.debug.onShaderError(i,_,w,A);else{let te=Yu(i,w,"vertex"),ue=Yu(i,A,"fragment");console.error("THREE.WebGLProgram: Shader Error "+i.getError()+" - VALIDATE_STATUS "+i.getProgramParameter(_,i.VALIDATE_STATUS)+`

Material Name: `+C.name+`
Material Type: `+C.type+`

Program Info Log: `+P+`
`+te+`
`+ue)}else P!==""?console.warn("THREE.WebGLProgram: Program Info Log:",P):(N===""||G==="")&&(K=!1);K&&(C.diagnostics={runnable:z,programLog:P,vertexShader:{log:N,prefix:m},fragmentShader:{log:G,prefix:f}})}i.deleteShader(w),i.deleteShader(A),D=new Vs(i,_),y=L1(i,_)}let D;this.getUniforms=function(){return D===void 0&&L(this),D};let y;this.getAttributes=function(){return y===void 0&&L(this),y};let b=t.rendererExtensionParallelShaderCompile===!1;return this.isReady=function(){return b===!1&&(b=i.getProgramParameter(_,S1)),b},this.destroy=function(){n.releaseStatesOfProgram(this),i.deleteProgram(_),this.program=void 0},this.type=t.shaderType,this.name=t.shaderName,this.id=E1++,this.cacheKey=e,this.usedTimes=1,this.program=_,this.vertexShader=w,this.fragmentShader=A,this}var j1=0,al=class{constructor(){this.shaderCache=new Map,this.materialCache=new Map}update(e){let t=e.vertexShader,n=e.fragmentShader,i=this._getShaderStage(t),r=this._getShaderStage(n),o=this._getShaderCacheForMaterial(e);return o.has(i)===!1&&(o.add(i),i.usedTimes++),o.has(r)===!1&&(o.add(r),r.usedTimes++),this}remove(e){let t=this.materialCache.get(e);for(let n of t)n.usedTimes--,n.usedTimes===0&&this.shaderCache.delete(n.code);return this.materialCache.delete(e),this}getVertexShaderID(e){return this._getShaderStage(e.vertexShader).id}getFragmentShaderID(e){return this._getShaderStage(e.fragmentShader).id}dispose(){this.shaderCache.clear(),this.materialCache.clear()}_getShaderCacheForMaterial(e){let t=this.materialCache,n=t.get(e);return n===void 0&&(n=new Set,t.set(e,n)),n}_getShaderStage(e){let t=this.shaderCache,n=t.get(e);return n===void 0&&(n=new cl(e),t.set(e,n)),n}},cl=class{constructor(e){this.id=j1++,this.code=e,this.usedTimes=0}};function W1(s,e,t,n,i,r,o){let a=new cr,c=new al,l=new Set,d=[],u=i.logarithmicDepthBuffer,h=i.vertexTextures,p=i.precision,g={MeshDepthMaterial:"depth",MeshDistanceMaterial:"distanceRGBA",MeshNormalMaterial:"normal",MeshBasicMaterial:"basic",MeshLambertMaterial:"lambert",MeshPhongMaterial:"phong",MeshToonMaterial:"toon",MeshStandardMaterial:"physical",MeshPhysicalMaterial:"physical",MeshMatcapMaterial:"matcap",LineBasicMaterial:"basic",LineDashedMaterial:"dashed",PointsMaterial:"points",ShadowMaterial:"shadow",SpriteMaterial:"sprite"};function _(y){return l.add(y),y===0?"uv":`uv${y}`}function m(y,b,C,F,H){let V=F.fog,P=H.geometry,N=y.isMeshStandardMaterial?F.environment:null,G=(y.isMeshStandardMaterial?t:e).get(y.envMap||N),z=G&&G.mapping===Ir?G.image.height:null,K=g[y.type];y.precision!==null&&(p=i.getMaxPrecision(y.precision),p!==y.precision&&console.warn("THREE.WebGLProgram.getParameters:",y.precision,"not supported, using",p,"instead."));let te=P.morphAttributes.position||P.morphAttributes.normal||P.morphAttributes.color,ue=te!==void 0?te.length:0,ve=0;P.morphAttributes.position!==void 0&&(ve=1),P.morphAttributes.normal!==void 0&&(ve=2),P.morphAttributes.color!==void 0&&(ve=3);let Ee,Le,Ie,Y;if(K){let nt=kn[K];Ee=nt.vertexShader,Le=nt.fragmentShader}else Ee=y.vertexShader,Le=y.fragmentShader,c.update(y),Ie=c.getVertexShaderID(y),Y=c.getFragmentShaderID(y);let J=s.getRenderTarget(),se=s.state.buffers.depth.getReversed(),me=H.isInstancedMesh===!0,X=H.isBatchedMesh===!0,Q=!!y.map,Ae=!!y.matcap,E=!!G,ce=!!y.aoMap,fe=!!y.lightMap,he=!!y.bumpMap,ge=!!y.normalMap,Ne=!!y.displacementMap,le=!!y.emissiveMap,ze=!!y.metalnessMap,rt=!!y.roughnessMap,tt=y.anisotropy>0,R=y.clearcoat>0,x=y.dispersion>0,k=y.iridescence>0,Z=y.sheen>0,ee=y.transmission>0,q=tt&&!!y.anisotropyMap,we=R&&!!y.clearcoatMap,ae=R&&!!y.clearcoatNormalMap,Re=R&&!!y.clearcoatRoughnessMap,Ce=k&&!!y.iridescenceMap,re=k&&!!y.iridescenceThicknessMap,ye=Z&&!!y.sheenColorMap,ke=Z&&!!y.sheenRoughnessMap,Pe=!!y.specularMap,_e=!!y.specularColorMap,We=!!y.specularIntensityMap,U=ee&&!!y.transmissionMap,oe=ee&&!!y.thicknessMap,de=!!y.gradientMap,Me=!!y.alphaMap,ne=y.alphaTest>0,$=!!y.alphaHash,Te=!!y.extensions,Ge=ii;y.toneMapped&&(J===null||J.isXRRenderTarget===!0)&&(Ge=s.toneMapping);let ht={shaderID:K,shaderType:y.type,shaderName:y.name,vertexShader:Ee,fragmentShader:Le,defines:y.defines,customVertexShaderID:Ie,customFragmentShaderID:Y,isRawShaderMaterial:y.isRawShaderMaterial===!0,glslVersion:y.glslVersion,precision:p,batching:X,batchingColor:X&&H._colorsTexture!==null,instancing:me,instancingColor:me&&H.instanceColor!==null,instancingMorph:me&&H.morphTexture!==null,supportsVertexTextures:h,outputColorSpace:J===null?s.outputColorSpace:J.isXRRenderTarget===!0?J.texture.colorSpace:Dt,alphaToCoverage:!!y.alphaToCoverage,map:Q,matcap:Ae,envMap:E,envMapMode:E&&G.mapping,envMapCubeUVHeight:z,aoMap:ce,lightMap:fe,bumpMap:he,normalMap:ge,displacementMap:h&&Ne,emissiveMap:le,normalMapObjectSpace:ge&&y.normalMapType===yu,normalMapTangentSpace:ge&&y.normalMapType===Vc,metalnessMap:ze,roughnessMap:rt,anisotropy:tt,anisotropyMap:q,clearcoat:R,clearcoatMap:we,clearcoatNormalMap:ae,clearcoatRoughnessMap:Re,dispersion:x,iridescence:k,iridescenceMap:Ce,iridescenceThicknessMap:re,sheen:Z,sheenColorMap:ye,sheenRoughnessMap:ke,specularMap:Pe,specularColorMap:_e,specularIntensityMap:We,transmission:ee,transmissionMap:U,thicknessMap:oe,gradientMap:de,opaque:y.transparent===!1&&y.blending===Di&&y.alphaToCoverage===!1,alphaMap:Me,alphaTest:ne,alphaHash:$,combine:y.combine,mapUv:Q&&_(y.map.channel),aoMapUv:ce&&_(y.aoMap.channel),lightMapUv:fe&&_(y.lightMap.channel),bumpMapUv:he&&_(y.bumpMap.channel),normalMapUv:ge&&_(y.normalMap.channel),displacementMapUv:Ne&&_(y.displacementMap.channel),emissiveMapUv:le&&_(y.emissiveMap.channel),metalnessMapUv:ze&&_(y.metalnessMap.channel),roughnessMapUv:rt&&_(y.roughnessMap.channel),anisotropyMapUv:q&&_(y.anisotropyMap.channel),clearcoatMapUv:we&&_(y.clearcoatMap.channel),clearcoatNormalMapUv:ae&&_(y.clearcoatNormalMap.channel),clearcoatRoughnessMapUv:Re&&_(y.clearcoatRoughnessMap.channel),iridescenceMapUv:Ce&&_(y.iridescenceMap.channel),iridescenceThicknessMapUv:re&&_(y.iridescenceThicknessMap.channel),sheenColorMapUv:ye&&_(y.sheenColorMap.channel),sheenRoughnessMapUv:ke&&_(y.sheenRoughnessMap.channel),specularMapUv:Pe&&_(y.specularMap.channel),specularColorMapUv:_e&&_(y.specularColorMap.channel),specularIntensityMapUv:We&&_(y.specularIntensityMap.channel),transmissionMapUv:U&&_(y.transmissionMap.channel),thicknessMapUv:oe&&_(y.thicknessMap.channel),alphaMapUv:Me&&_(y.alphaMap.channel),vertexTangents:!!P.attributes.tangent&&(ge||tt),vertexColors:y.vertexColors,vertexAlphas:y.vertexColors===!0&&!!P.attributes.color&&P.attributes.color.itemSize===4,pointsUvs:H.isPoints===!0&&!!P.attributes.uv&&(Q||Me),fog:!!V,useFog:y.fog===!0,fogExp2:!!V&&V.isFogExp2,flatShading:y.flatShading===!0&&y.wireframe===!1,sizeAttenuation:y.sizeAttenuation===!0,logarithmicDepthBuffer:u,reversedDepthBuffer:se,skinning:H.isSkinnedMesh===!0,morphTargets:P.morphAttributes.position!==void 0,morphNormals:P.morphAttributes.normal!==void 0,morphColors:P.morphAttributes.color!==void 0,morphTargetsCount:ue,morphTextureStride:ve,numDirLights:b.directional.length,numPointLights:b.point.length,numSpotLights:b.spot.length,numSpotLightMaps:b.spotLightMap.length,numRectAreaLights:b.rectArea.length,numHemiLights:b.hemi.length,numDirLightShadows:b.directionalShadowMap.length,numPointLightShadows:b.pointShadowMap.length,numSpotLightShadows:b.spotShadowMap.length,numSpotLightShadowsWithMaps:b.numSpotLightShadowsWithMaps,numLightProbes:b.numLightProbes,numClippingPlanes:o.numPlanes,numClipIntersection:o.numIntersection,dithering:y.dithering,shadowMapEnabled:s.shadowMap.enabled&&C.length>0,shadowMapType:s.shadowMap.type,toneMapping:Ge,decodeVideoTexture:Q&&y.map.isVideoTexture===!0&&$e.getTransfer(y.map.colorSpace)===st,decodeVideoTextureEmissive:le&&y.emissiveMap.isVideoTexture===!0&&$e.getTransfer(y.emissiveMap.colorSpace)===st,premultipliedAlpha:y.premultipliedAlpha,doubleSided:y.side===mn,flipSided:y.side===Wt,useDepthPacking:y.depthPacking>=0,depthPacking:y.depthPacking||0,index0AttributeName:y.index0AttributeName,extensionClipCullDistance:Te&&y.extensions.clipCullDistance===!0&&n.has("WEBGL_clip_cull_distance"),extensionMultiDraw:(Te&&y.extensions.multiDraw===!0||X)&&n.has("WEBGL_multi_draw"),rendererExtensionParallelShaderCompile:n.has("KHR_parallel_shader_compile"),customProgramCacheKey:y.customProgramCacheKey()};return ht.vertexUv1s=l.has(1),ht.vertexUv2s=l.has(2),ht.vertexUv3s=l.has(3),l.clear(),ht}function f(y){let b=[];if(y.shaderID?b.push(y.shaderID):(b.push(y.customVertexShaderID),b.push(y.customFragmentShaderID)),y.defines!==void 0)for(let C in y.defines)b.push(C),b.push(y.defines[C]);return y.isRawShaderMaterial===!1&&(T(b,y),S(b,y),b.push(s.outputColorSpace)),b.push(y.customProgramCacheKey),b.join()}function T(y,b){y.push(b.precision),y.push(b.outputColorSpace),y.push(b.envMapMode),y.push(b.envMapCubeUVHeight),y.push(b.mapUv),y.push(b.alphaMapUv),y.push(b.lightMapUv),y.push(b.aoMapUv),y.push(b.bumpMapUv),y.push(b.normalMapUv),y.push(b.displacementMapUv),y.push(b.emissiveMapUv),y.push(b.metalnessMapUv),y.push(b.roughnessMapUv),y.push(b.anisotropyMapUv),y.push(b.clearcoatMapUv),y.push(b.clearcoatNormalMapUv),y.push(b.clearcoatRoughnessMapUv),y.push(b.iridescenceMapUv),y.push(b.iridescenceThicknessMapUv),y.push(b.sheenColorMapUv),y.push(b.sheenRoughnessMapUv),y.push(b.specularMapUv),y.push(b.specularColorMapUv),y.push(b.specularIntensityMapUv),y.push(b.transmissionMapUv),y.push(b.thicknessMapUv),y.push(b.combine),y.push(b.fogExp2),y.push(b.sizeAttenuation),y.push(b.morphTargetsCount),y.push(b.morphAttributeCount),y.push(b.numDirLights),y.push(b.numPointLights),y.push(b.numSpotLights),y.push(b.numSpotLightMaps),y.push(b.numHemiLights),y.push(b.numRectAreaLights),y.push(b.numDirLightShadows),y.push(b.numPointLightShadows),y.push(b.numSpotLightShadows),y.push(b.numSpotLightShadowsWithMaps),y.push(b.numLightProbes),y.push(b.shadowMapType),y.push(b.toneMapping),y.push(b.numClippingPlanes),y.push(b.numClipIntersection),y.push(b.depthPacking)}function S(y,b){a.disableAll(),b.supportsVertexTextures&&a.enable(0),b.instancing&&a.enable(1),b.instancingColor&&a.enable(2),b.instancingMorph&&a.enable(3),b.matcap&&a.enable(4),b.envMap&&a.enable(5),b.normalMapObjectSpace&&a.enable(6),b.normalMapTangentSpace&&a.enable(7),b.clearcoat&&a.enable(8),b.iridescence&&a.enable(9),b.alphaTest&&a.enable(10),b.vertexColors&&a.enable(11),b.vertexAlphas&&a.enable(12),b.vertexUv1s&&a.enable(13),b.vertexUv2s&&a.enable(14),b.vertexUv3s&&a.enable(15),b.vertexTangents&&a.enable(16),b.anisotropy&&a.enable(17),b.alphaHash&&a.enable(18),b.batching&&a.enable(19),b.dispersion&&a.enable(20),b.batchingColor&&a.enable(21),b.gradientMap&&a.enable(22),y.push(a.mask),a.disableAll(),b.fog&&a.enable(0),b.useFog&&a.enable(1),b.flatShading&&a.enable(2),b.logarithmicDepthBuffer&&a.enable(3),b.reversedDepthBuffer&&a.enable(4),b.skinning&&a.enable(5),b.morphTargets&&a.enable(6),b.morphNormals&&a.enable(7),b.morphColors&&a.enable(8),b.premultipliedAlpha&&a.enable(9),b.shadowMapEnabled&&a.enable(10),b.doubleSided&&a.enable(11),b.flipSided&&a.enable(12),b.useDepthPacking&&a.enable(13),b.dithering&&a.enable(14),b.transmission&&a.enable(15),b.sheen&&a.enable(16),b.opaque&&a.enable(17),b.pointsUvs&&a.enable(18),b.decodeVideoTexture&&a.enable(19),b.decodeVideoTextureEmissive&&a.enable(20),b.alphaToCoverage&&a.enable(21),y.push(a.mask)}function v(y){let b=g[y.type],C;if(b){let F=kn[b];C=Pu.clone(F.uniforms)}else C=y.uniforms;return C}function w(y,b){let C;for(let F=0,H=d.length;F<H;F++){let V=d[F];if(V.cacheKey===b){C=V,++C.usedTimes;break}}return C===void 0&&(C=new G1(s,b,y,r),d.push(C)),C}function A(y){if(--y.usedTimes===0){let b=d.indexOf(y);d[b]=d[d.length-1],d.pop(),y.destroy()}}function L(y){c.remove(y)}function D(){c.dispose()}return{getParameters:m,getProgramCacheKey:f,getUniforms:v,acquireProgram:w,releaseProgram:A,releaseShaderCache:L,programs:d,dispose:D}}function X1(){let s=new WeakMap;function e(o){return s.has(o)}function t(o){let a=s.get(o);return a===void 0&&(a={},s.set(o,a)),a}function n(o){s.delete(o)}function i(o,a,c){s.get(o)[a]=c}function r(){s=new WeakMap}return{has:e,get:t,remove:n,update:i,dispose:r}}function q1(s,e){return s.groupOrder!==e.groupOrder?s.groupOrder-e.groupOrder:s.renderOrder!==e.renderOrder?s.renderOrder-e.renderOrder:s.material.id!==e.material.id?s.material.id-e.material.id:s.z!==e.z?s.z-e.z:s.id-e.id}function Qu(s,e){return s.groupOrder!==e.groupOrder?s.groupOrder-e.groupOrder:s.renderOrder!==e.renderOrder?s.renderOrder-e.renderOrder:s.z!==e.z?e.z-s.z:s.id-e.id}function eh(){let s=[],e=0,t=[],n=[],i=[];function r(){e=0,t.length=0,n.length=0,i.length=0}function o(u,h,p,g,_,m){let f=s[e];return f===void 0?(f={id:u.id,object:u,geometry:h,material:p,groupOrder:g,renderOrder:u.renderOrder,z:_,group:m},s[e]=f):(f.id=u.id,f.object=u,f.geometry=h,f.material=p,f.groupOrder=g,f.renderOrder=u.renderOrder,f.z=_,f.group=m),e++,f}function a(u,h,p,g,_,m){let f=o(u,h,p,g,_,m);p.transmission>0?n.push(f):p.transparent===!0?i.push(f):t.push(f)}function c(u,h,p,g,_,m){let f=o(u,h,p,g,_,m);p.transmission>0?n.unshift(f):p.transparent===!0?i.unshift(f):t.unshift(f)}function l(u,h){t.length>1&&t.sort(u||q1),n.length>1&&n.sort(h||Qu),i.length>1&&i.sort(h||Qu)}function d(){for(let u=e,h=s.length;u<h;u++){let p=s[u];if(p.id===null)break;p.id=null,p.object=null,p.geometry=null,p.material=null,p.group=null}}return{opaque:t,transmissive:n,transparent:i,init:r,push:a,unshift:c,finish:d,sort:l}}function Y1(){let s=new WeakMap;function e(n,i){let r=s.get(n),o;return r===void 0?(o=new eh,s.set(n,[o])):i>=r.length?(o=new eh,r.push(o)):o=r[i],o}function t(){s=new WeakMap}return{get:e,dispose:t}}function Z1(){let s={};return{get:function(e){if(s[e.id]!==void 0)return s[e.id];let t;switch(e.type){case"DirectionalLight":t={direction:new I,color:new Be};break;case"SpotLight":t={position:new I,direction:new I,color:new Be,distance:0,coneCos:0,penumbraCos:0,decay:0};break;case"PointLight":t={position:new I,color:new Be,distance:0,decay:0};break;case"HemisphereLight":t={direction:new I,skyColor:new Be,groundColor:new Be};break;case"RectAreaLight":t={color:new Be,position:new I,halfWidth:new I,halfHeight:new I};break}return s[e.id]=t,t}}}function K1(){let s={};return{get:function(e){if(s[e.id]!==void 0)return s[e.id];let t;switch(e.type){case"DirectionalLight":t={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new Fe};break;case"SpotLight":t={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new Fe};break;case"PointLight":t={shadowIntensity:1,shadowBias:0,shadowNormalBias:0,shadowRadius:1,shadowMapSize:new Fe,shadowCameraNear:1,shadowCameraFar:1e3};break}return s[e.id]=t,t}}}var J1=0;function $1(s,e){return(e.castShadow?2:0)-(s.castShadow?2:0)+(e.map?1:0)-(s.map?1:0)}function Q1(s){let e=new Z1,t=K1(),n={version:0,hash:{directionalLength:-1,pointLength:-1,spotLength:-1,rectAreaLength:-1,hemiLength:-1,numDirectionalShadows:-1,numPointShadows:-1,numSpotShadows:-1,numSpotMaps:-1,numLightProbes:-1},ambient:[0,0,0],probe:[],directional:[],directionalShadow:[],directionalShadowMap:[],directionalShadowMatrix:[],spot:[],spotLightMap:[],spotShadow:[],spotShadowMap:[],spotLightMatrix:[],rectArea:[],rectAreaLTC1:null,rectAreaLTC2:null,point:[],pointShadow:[],pointShadowMap:[],pointShadowMatrix:[],hemi:[],numSpotLightShadowsWithMaps:0,numLightProbes:0};for(let l=0;l<9;l++)n.probe.push(new I);let i=new I,r=new Ve,o=new Ve;function a(l){let d=0,u=0,h=0;for(let y=0;y<9;y++)n.probe[y].set(0,0,0);let p=0,g=0,_=0,m=0,f=0,T=0,S=0,v=0,w=0,A=0,L=0;l.sort($1);for(let y=0,b=l.length;y<b;y++){let C=l[y],F=C.color,H=C.intensity,V=C.distance,P=C.shadow&&C.shadow.map?C.shadow.map.texture:null;if(C.isAmbientLight)d+=F.r*H,u+=F.g*H,h+=F.b*H;else if(C.isLightProbe){for(let N=0;N<9;N++)n.probe[N].addScaledVector(C.sh.coefficients[N],H);L++}else if(C.isDirectionalLight){let N=e.get(C);if(N.color.copy(C.color).multiplyScalar(C.intensity),C.castShadow){let G=C.shadow,z=t.get(C);z.shadowIntensity=G.intensity,z.shadowBias=G.bias,z.shadowNormalBias=G.normalBias,z.shadowRadius=G.radius,z.shadowMapSize=G.mapSize,n.directionalShadow[p]=z,n.directionalShadowMap[p]=P,n.directionalShadowMatrix[p]=C.shadow.matrix,T++}n.directional[p]=N,p++}else if(C.isSpotLight){let N=e.get(C);N.position.setFromMatrixPosition(C.matrixWorld),N.color.copy(F).multiplyScalar(H),N.distance=V,N.coneCos=Math.cos(C.angle),N.penumbraCos=Math.cos(C.angle*(1-C.penumbra)),N.decay=C.decay,n.spot[_]=N;let G=C.shadow;if(C.map&&(n.spotLightMap[w]=C.map,w++,G.updateMatrices(C),C.castShadow&&A++),n.spotLightMatrix[_]=G.matrix,C.castShadow){let z=t.get(C);z.shadowIntensity=G.intensity,z.shadowBias=G.bias,z.shadowNormalBias=G.normalBias,z.shadowRadius=G.radius,z.shadowMapSize=G.mapSize,n.spotShadow[_]=z,n.spotShadowMap[_]=P,v++}_++}else if(C.isRectAreaLight){let N=e.get(C);N.color.copy(F).multiplyScalar(H),N.halfWidth.set(C.width*.5,0,0),N.halfHeight.set(0,C.height*.5,0),n.rectArea[m]=N,m++}else if(C.isPointLight){let N=e.get(C);if(N.color.copy(C.color).multiplyScalar(C.intensity),N.distance=C.distance,N.decay=C.decay,C.castShadow){let G=C.shadow,z=t.get(C);z.shadowIntensity=G.intensity,z.shadowBias=G.bias,z.shadowNormalBias=G.normalBias,z.shadowRadius=G.radius,z.shadowMapSize=G.mapSize,z.shadowCameraNear=G.camera.near,z.shadowCameraFar=G.camera.far,n.pointShadow[g]=z,n.pointShadowMap[g]=P,n.pointShadowMatrix[g]=C.shadow.matrix,S++}n.point[g]=N,g++}else if(C.isHemisphereLight){let N=e.get(C);N.skyColor.copy(C.color).multiplyScalar(H),N.groundColor.copy(C.groundColor).multiplyScalar(H),n.hemi[f]=N,f++}}m>0&&(s.has("OES_texture_float_linear")===!0?(n.rectAreaLTC1=pe.LTC_FLOAT_1,n.rectAreaLTC2=pe.LTC_FLOAT_2):(n.rectAreaLTC1=pe.LTC_HALF_1,n.rectAreaLTC2=pe.LTC_HALF_2)),n.ambient[0]=d,n.ambient[1]=u,n.ambient[2]=h;let D=n.hash;(D.directionalLength!==p||D.pointLength!==g||D.spotLength!==_||D.rectAreaLength!==m||D.hemiLength!==f||D.numDirectionalShadows!==T||D.numPointShadows!==S||D.numSpotShadows!==v||D.numSpotMaps!==w||D.numLightProbes!==L)&&(n.directional.length=p,n.spot.length=_,n.rectArea.length=m,n.point.length=g,n.hemi.length=f,n.directionalShadow.length=T,n.directionalShadowMap.length=T,n.pointShadow.length=S,n.pointShadowMap.length=S,n.spotShadow.length=v,n.spotShadowMap.length=v,n.directionalShadowMatrix.length=T,n.pointShadowMatrix.length=S,n.spotLightMatrix.length=v+w-A,n.spotLightMap.length=w,n.numSpotLightShadowsWithMaps=A,n.numLightProbes=L,D.directionalLength=p,D.pointLength=g,D.spotLength=_,D.rectAreaLength=m,D.hemiLength=f,D.numDirectionalShadows=T,D.numPointShadows=S,D.numSpotShadows=v,D.numSpotMaps=w,D.numLightProbes=L,n.version=J1++)}function c(l,d){let u=0,h=0,p=0,g=0,_=0,m=d.matrixWorldInverse;for(let f=0,T=l.length;f<T;f++){let S=l[f];if(S.isDirectionalLight){let v=n.directional[u];v.direction.setFromMatrixPosition(S.matrixWorld),i.setFromMatrixPosition(S.target.matrixWorld),v.direction.sub(i),v.direction.transformDirection(m),u++}else if(S.isSpotLight){let v=n.spot[p];v.position.setFromMatrixPosition(S.matrixWorld),v.position.applyMatrix4(m),v.direction.setFromMatrixPosition(S.matrixWorld),i.setFromMatrixPosition(S.target.matrixWorld),v.direction.sub(i),v.direction.transformDirection(m),p++}else if(S.isRectAreaLight){let v=n.rectArea[g];v.position.setFromMatrixPosition(S.matrixWorld),v.position.applyMatrix4(m),o.identity(),r.copy(S.matrixWorld),r.premultiply(m),o.extractRotation(r),v.halfWidth.set(S.width*.5,0,0),v.halfHeight.set(0,S.height*.5,0),v.halfWidth.applyMatrix4(o),v.halfHeight.applyMatrix4(o),g++}else if(S.isPointLight){let v=n.point[h];v.position.setFromMatrixPosition(S.matrixWorld),v.position.applyMatrix4(m),h++}else if(S.isHemisphereLight){let v=n.hemi[_];v.direction.setFromMatrixPosition(S.matrixWorld),v.direction.transformDirection(m),_++}}}return{setup:a,setupView:c,state:n}}function th(s){let e=new Q1(s),t=[],n=[];function i(d){l.camera=d,t.length=0,n.length=0}function r(d){t.push(d)}function o(d){n.push(d)}function a(){e.setup(t)}function c(d){e.setupView(t,d)}let l={lightsArray:t,shadowsArray:n,camera:null,lights:e,transmissionRenderTarget:{}};return{init:i,state:l,setupLights:a,setupLightsView:c,pushLight:r,pushShadow:o}}function eg(s){let e=new WeakMap;function t(i,r=0){let o=e.get(i),a;return o===void 0?(a=new th(s),e.set(i,[a])):r>=o.length?(a=new th(s),o.push(a)):a=o[r],a}function n(){e=new WeakMap}return{get:t,dispose:n}}var tg=`void main() {
	gl_Position = vec4( position, 1.0 );
}`,ng=`uniform sampler2D shadow_pass;
uniform vec2 resolution;
uniform float radius;
#include <packing>
void main() {
	const float samples = float( VSM_SAMPLES );
	float mean = 0.0;
	float squared_mean = 0.0;
	float uvStride = samples <= 1.0 ? 0.0 : 2.0 / ( samples - 1.0 );
	float uvStart = samples <= 1.0 ? 0.0 : - 1.0;
	for ( float i = 0.0; i < samples; i ++ ) {
		float uvOffset = uvStart + i * uvStride;
		#ifdef HORIZONTAL_PASS
			vec2 distribution = unpackRGBATo2Half( texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( uvOffset, 0.0 ) * radius ) / resolution ) );
			mean += distribution.x;
			squared_mean += distribution.y * distribution.y + distribution.x * distribution.x;
		#else
			float depth = unpackRGBAToDepth( texture2D( shadow_pass, ( gl_FragCoord.xy + vec2( 0.0, uvOffset ) * radius ) / resolution ) );
			mean += depth;
			squared_mean += depth * depth;
		#endif
	}
	mean = mean / samples;
	squared_mean = squared_mean / samples;
	float std_dev = sqrt( squared_mean - mean * mean );
	gl_FragColor = pack2HalfToRGBA( vec2( mean, std_dev ) );
}`;function ig(s,e,t){let n=new Rs,i=new Fe,r=new Fe,o=new et,a=new wo({depthPacking:xu}),c=new Ao,l={},d=t.maxTextureSize,u={[En]:Wt,[Wt]:En,[mn]:mn},h=new An({defines:{VSM_SAMPLES:8},uniforms:{shadow_pass:{value:null},resolution:{value:new Fe},radius:{value:4}},vertexShader:tg,fragmentShader:ng}),p=h.clone();p.defines.HORIZONTAL_PASS=1;let g=new Gt;g.setAttribute("position",new yt(new Float32Array([-1,-1,.5,3,-1,.5,-1,3,.5]),3));let _=new gt(g,h),m=this;this.enabled=!1,this.autoUpdate=!0,this.needsUpdate=!1,this.type=Pr;let f=this.type;this.render=function(A,L,D){if(m.enabled===!1||m.autoUpdate===!1&&m.needsUpdate===!1||A.length===0)return;let y=s.getRenderTarget(),b=s.getActiveCubeFace(),C=s.getActiveMipmapLevel(),F=s.state;F.setBlending(ni),F.buffers.depth.getReversed()===!0?F.buffers.color.setClear(0,0,0,0):F.buffers.color.setClear(1,1,1,1),F.buffers.depth.setTest(!0),F.setScissorTest(!1);let H=f!==zn&&this.type===zn,V=f===zn&&this.type!==zn;for(let P=0,N=A.length;P<N;P++){let G=A[P],z=G.shadow;if(z===void 0){console.warn("THREE.WebGLShadowMap:",G,"has no shadow.");continue}if(z.autoUpdate===!1&&z.needsUpdate===!1)continue;i.copy(z.mapSize);let K=z.getFrameExtents();if(i.multiply(K),r.copy(z.mapSize),(i.x>d||i.y>d)&&(i.x>d&&(r.x=Math.floor(d/K.x),i.x=r.x*K.x,z.mapSize.x=r.x),i.y>d&&(r.y=Math.floor(d/K.y),i.y=r.y*K.y,z.mapSize.y=r.y)),z.map===null||H===!0||V===!0){let ue=this.type!==zn?{minFilter:Lt,magFilter:Lt}:{};z.map!==null&&z.map.dispose(),z.map=new Un(i.x,i.y,ue),z.map.texture.name=G.name+".shadowMap",z.camera.updateProjectionMatrix()}s.setRenderTarget(z.map),s.clear();let te=z.getViewportCount();for(let ue=0;ue<te;ue++){let ve=z.getViewport(ue);o.set(r.x*ve.x,r.y*ve.y,r.x*ve.z,r.y*ve.w),F.viewport(o),z.updateMatrices(G,ue),n=z.getFrustum(),v(L,D,z.camera,G,this.type)}z.isPointLightShadow!==!0&&this.type===zn&&T(z,D),z.needsUpdate=!1}f=this.type,m.needsUpdate=!1,s.setRenderTarget(y,b,C)};function T(A,L){let D=e.update(_);h.defines.VSM_SAMPLES!==A.blurSamples&&(h.defines.VSM_SAMPLES=A.blurSamples,p.defines.VSM_SAMPLES=A.blurSamples,h.needsUpdate=!0,p.needsUpdate=!0),A.mapPass===null&&(A.mapPass=new Un(i.x,i.y)),h.uniforms.shadow_pass.value=A.map.texture,h.uniforms.resolution.value=A.mapSize,h.uniforms.radius.value=A.radius,s.setRenderTarget(A.mapPass),s.clear(),s.renderBufferDirect(L,null,D,h,_,null),p.uniforms.shadow_pass.value=A.mapPass.texture,p.uniforms.resolution.value=A.mapSize,p.uniforms.radius.value=A.radius,s.setRenderTarget(A.map),s.clear(),s.renderBufferDirect(L,null,D,p,_,null)}function S(A,L,D,y){let b=null,C=D.isPointLight===!0?A.customDistanceMaterial:A.customDepthMaterial;if(C!==void 0)b=C;else if(b=D.isPointLight===!0?c:a,s.localClippingEnabled&&L.clipShadows===!0&&Array.isArray(L.clippingPlanes)&&L.clippingPlanes.length!==0||L.displacementMap&&L.displacementScale!==0||L.alphaMap&&L.alphaTest>0||L.map&&L.alphaTest>0||L.alphaToCoverage===!0){let F=b.uuid,H=L.uuid,V=l[F];V===void 0&&(V={},l[F]=V);let P=V[H];P===void 0&&(P=b.clone(),V[H]=P,L.addEventListener("dispose",w)),b=P}if(b.visible=L.visible,b.wireframe=L.wireframe,y===zn?b.side=L.shadowSide!==null?L.shadowSide:L.side:b.side=L.shadowSide!==null?L.shadowSide:u[L.side],b.alphaMap=L.alphaMap,b.alphaTest=L.alphaToCoverage===!0?.5:L.alphaTest,b.map=L.map,b.clipShadows=L.clipShadows,b.clippingPlanes=L.clippingPlanes,b.clipIntersection=L.clipIntersection,b.displacementMap=L.displacementMap,b.displacementScale=L.displacementScale,b.displacementBias=L.displacementBias,b.wireframeLinewidth=L.wireframeLinewidth,b.linewidth=L.linewidth,D.isPointLight===!0&&b.isMeshDistanceMaterial===!0){let F=s.properties.get(b);F.light=D}return b}function v(A,L,D,y,b){if(A.visible===!1)return;if(A.layers.test(L.layers)&&(A.isMesh||A.isLine||A.isPoints)&&(A.castShadow||A.receiveShadow&&b===zn)&&(!A.frustumCulled||n.intersectsObject(A))){A.modelViewMatrix.multiplyMatrices(D.matrixWorldInverse,A.matrixWorld);let H=e.update(A),V=A.material;if(Array.isArray(V)){let P=H.groups;for(let N=0,G=P.length;N<G;N++){let z=P[N],K=V[z.materialIndex];if(K&&K.visible){let te=S(A,K,y,b);A.onBeforeShadow(s,A,L,D,H,te,z),s.renderBufferDirect(D,null,H,te,A,z),A.onAfterShadow(s,A,L,D,H,te,z)}}}else if(V.visible){let P=S(A,V,y,b);A.onBeforeShadow(s,A,L,D,H,P,null),s.renderBufferDirect(D,null,H,P,A,null),A.onAfterShadow(s,A,L,D,H,P,null)}}let F=A.children;for(let H=0,V=F.length;H<V;H++)v(F[H],L,D,y,b)}function w(A){A.target.removeEventListener("dispose",w);for(let D in l){let y=l[D],b=A.target.uuid;b in y&&(y[b].dispose(),delete y[b])}}}var sg={[Fo]:Oo,[Bo]:Ho,[zo]:Vo,[Ni]:ko,[Oo]:Fo,[Ho]:Bo,[Vo]:zo,[ko]:Ni};function rg(s,e){function t(){let U=!1,oe=new et,de=null,Me=new et(0,0,0,0);return{setMask:function(ne){de!==ne&&!U&&(s.colorMask(ne,ne,ne,ne),de=ne)},setLocked:function(ne){U=ne},setClear:function(ne,$,Te,Ge,ht){ht===!0&&(ne*=Ge,$*=Ge,Te*=Ge),oe.set(ne,$,Te,Ge),Me.equals(oe)===!1&&(s.clearColor(ne,$,Te,Ge),Me.copy(oe))},reset:function(){U=!1,de=null,Me.set(-1,0,0,0)}}}function n(){let U=!1,oe=!1,de=null,Me=null,ne=null;return{setReversed:function($){if(oe!==$){let Te=e.get("EXT_clip_control");$?Te.clipControlEXT(Te.LOWER_LEFT_EXT,Te.ZERO_TO_ONE_EXT):Te.clipControlEXT(Te.LOWER_LEFT_EXT,Te.NEGATIVE_ONE_TO_ONE_EXT),oe=$;let Ge=ne;ne=null,this.setClear(Ge)}},getReversed:function(){return oe},setTest:function($){$?J(s.DEPTH_TEST):se(s.DEPTH_TEST)},setMask:function($){de!==$&&!U&&(s.depthMask($),de=$)},setFunc:function($){if(oe&&($=sg[$]),Me!==$){switch($){case Fo:s.depthFunc(s.NEVER);break;case Oo:s.depthFunc(s.ALWAYS);break;case Bo:s.depthFunc(s.LESS);break;case Ni:s.depthFunc(s.LEQUAL);break;case zo:s.depthFunc(s.EQUAL);break;case ko:s.depthFunc(s.GEQUAL);break;case Ho:s.depthFunc(s.GREATER);break;case Vo:s.depthFunc(s.NOTEQUAL);break;default:s.depthFunc(s.LEQUAL)}Me=$}},setLocked:function($){U=$},setClear:function($){ne!==$&&(oe&&($=1-$),s.clearDepth($),ne=$)},reset:function(){U=!1,de=null,Me=null,ne=null,oe=!1}}}function i(){let U=!1,oe=null,de=null,Me=null,ne=null,$=null,Te=null,Ge=null,ht=null;return{setTest:function(nt){U||(nt?J(s.STENCIL_TEST):se(s.STENCIL_TEST))},setMask:function(nt){oe!==nt&&!U&&(s.stencilMask(nt),oe=nt)},setFunc:function(nt,Vn,Ln){(de!==nt||Me!==Vn||ne!==Ln)&&(s.stencilFunc(nt,Vn,Ln),de=nt,Me=Vn,ne=Ln)},setOp:function(nt,Vn,Ln){($!==nt||Te!==Vn||Ge!==Ln)&&(s.stencilOp(nt,Vn,Ln),$=nt,Te=Vn,Ge=Ln)},setLocked:function(nt){U=nt},setClear:function(nt){ht!==nt&&(s.clearStencil(nt),ht=nt)},reset:function(){U=!1,oe=null,de=null,Me=null,ne=null,$=null,Te=null,Ge=null,ht=null}}}let r=new t,o=new n,a=new i,c=new WeakMap,l=new WeakMap,d={},u={},h=new WeakMap,p=[],g=null,_=!1,m=null,f=null,T=null,S=null,v=null,w=null,A=null,L=new Be(0,0,0),D=0,y=!1,b=null,C=null,F=null,H=null,V=null,P=s.getParameter(s.MAX_COMBINED_TEXTURE_IMAGE_UNITS),N=!1,G=0,z=s.getParameter(s.VERSION);z.indexOf("WebGL")!==-1?(G=parseFloat(/^WebGL (\d)/.exec(z)[1]),N=G>=1):z.indexOf("OpenGL ES")!==-1&&(G=parseFloat(/^OpenGL ES (\d)/.exec(z)[1]),N=G>=2);let K=null,te={},ue=s.getParameter(s.SCISSOR_BOX),ve=s.getParameter(s.VIEWPORT),Ee=new et().fromArray(ue),Le=new et().fromArray(ve);function Ie(U,oe,de,Me){let ne=new Uint8Array(4),$=s.createTexture();s.bindTexture(U,$),s.texParameteri(U,s.TEXTURE_MIN_FILTER,s.NEAREST),s.texParameteri(U,s.TEXTURE_MAG_FILTER,s.NEAREST);for(let Te=0;Te<de;Te++)U===s.TEXTURE_3D||U===s.TEXTURE_2D_ARRAY?s.texImage3D(oe,0,s.RGBA,1,1,Me,0,s.RGBA,s.UNSIGNED_BYTE,ne):s.texImage2D(oe+Te,0,s.RGBA,1,1,0,s.RGBA,s.UNSIGNED_BYTE,ne);return $}let Y={};Y[s.TEXTURE_2D]=Ie(s.TEXTURE_2D,s.TEXTURE_2D,1),Y[s.TEXTURE_CUBE_MAP]=Ie(s.TEXTURE_CUBE_MAP,s.TEXTURE_CUBE_MAP_POSITIVE_X,6),Y[s.TEXTURE_2D_ARRAY]=Ie(s.TEXTURE_2D_ARRAY,s.TEXTURE_2D_ARRAY,1,1),Y[s.TEXTURE_3D]=Ie(s.TEXTURE_3D,s.TEXTURE_3D,1,1),r.setClear(0,0,0,1),o.setClear(1),a.setClear(0),J(s.DEPTH_TEST),o.setFunc(Ni),he(!1),ge(Rc),J(s.CULL_FACE),ce(ni);function J(U){d[U]!==!0&&(s.enable(U),d[U]=!0)}function se(U){d[U]!==!1&&(s.disable(U),d[U]=!1)}function me(U,oe){return u[U]!==oe?(s.bindFramebuffer(U,oe),u[U]=oe,U===s.DRAW_FRAMEBUFFER&&(u[s.FRAMEBUFFER]=oe),U===s.FRAMEBUFFER&&(u[s.DRAW_FRAMEBUFFER]=oe),!0):!1}function X(U,oe){let de=p,Me=!1;if(U){de=h.get(oe),de===void 0&&(de=[],h.set(oe,de));let ne=U.textures;if(de.length!==ne.length||de[0]!==s.COLOR_ATTACHMENT0){for(let $=0,Te=ne.length;$<Te;$++)de[$]=s.COLOR_ATTACHMENT0+$;de.length=ne.length,Me=!0}}else de[0]!==s.BACK&&(de[0]=s.BACK,Me=!0);Me&&s.drawBuffers(de)}function Q(U){return g!==U?(s.useProgram(U),g=U,!0):!1}let Ae={[hi]:s.FUNC_ADD,[Gd]:s.FUNC_SUBTRACT,[jd]:s.FUNC_REVERSE_SUBTRACT};Ae[Wd]=s.MIN,Ae[Xd]=s.MAX;let E={[qd]:s.ZERO,[Yd]:s.ONE,[Zd]:s.SRC_COLOR,[go]:s.SRC_ALPHA,[tu]:s.SRC_ALPHA_SATURATE,[Qd]:s.DST_COLOR,[Jd]:s.DST_ALPHA,[Kd]:s.ONE_MINUS_SRC_COLOR,[_o]:s.ONE_MINUS_SRC_ALPHA,[eu]:s.ONE_MINUS_DST_COLOR,[$d]:s.ONE_MINUS_DST_ALPHA,[nu]:s.CONSTANT_COLOR,[iu]:s.ONE_MINUS_CONSTANT_COLOR,[su]:s.CONSTANT_ALPHA,[ru]:s.ONE_MINUS_CONSTANT_ALPHA};function ce(U,oe,de,Me,ne,$,Te,Ge,ht,nt){if(U===ni){_===!0&&(se(s.BLEND),_=!1);return}if(_===!1&&(J(s.BLEND),_=!0),U!==Vd){if(U!==m||nt!==y){if((f!==hi||v!==hi)&&(s.blendEquation(s.FUNC_ADD),f=hi,v=hi),nt)switch(U){case Di:s.blendFuncSeparate(s.ONE,s.ONE_MINUS_SRC_ALPHA,s.ONE,s.ONE_MINUS_SRC_ALPHA);break;case Cc:s.blendFunc(s.ONE,s.ONE);break;case Pc:s.blendFuncSeparate(s.ZERO,s.ONE_MINUS_SRC_COLOR,s.ZERO,s.ONE);break;case Ic:s.blendFuncSeparate(s.DST_COLOR,s.ONE_MINUS_SRC_ALPHA,s.ZERO,s.ONE);break;default:console.error("THREE.WebGLState: Invalid blending: ",U);break}else switch(U){case Di:s.blendFuncSeparate(s.SRC_ALPHA,s.ONE_MINUS_SRC_ALPHA,s.ONE,s.ONE_MINUS_SRC_ALPHA);break;case Cc:s.blendFuncSeparate(s.SRC_ALPHA,s.ONE,s.ONE,s.ONE);break;case Pc:console.error("THREE.WebGLState: SubtractiveBlending requires material.premultipliedAlpha = true");break;case Ic:console.error("THREE.WebGLState: MultiplyBlending requires material.premultipliedAlpha = true");break;default:console.error("THREE.WebGLState: Invalid blending: ",U);break}T=null,S=null,w=null,A=null,L.set(0,0,0),D=0,m=U,y=nt}return}ne=ne||oe,$=$||de,Te=Te||Me,(oe!==f||ne!==v)&&(s.blendEquationSeparate(Ae[oe],Ae[ne]),f=oe,v=ne),(de!==T||Me!==S||$!==w||Te!==A)&&(s.blendFuncSeparate(E[de],E[Me],E[$],E[Te]),T=de,S=Me,w=$,A=Te),(Ge.equals(L)===!1||ht!==D)&&(s.blendColor(Ge.r,Ge.g,Ge.b,ht),L.copy(Ge),D=ht),m=U,y=!1}function fe(U,oe){U.side===mn?se(s.CULL_FACE):J(s.CULL_FACE);let de=U.side===Wt;oe&&(de=!de),he(de),U.blending===Di&&U.transparent===!1?ce(ni):ce(U.blending,U.blendEquation,U.blendSrc,U.blendDst,U.blendEquationAlpha,U.blendSrcAlpha,U.blendDstAlpha,U.blendColor,U.blendAlpha,U.premultipliedAlpha),o.setFunc(U.depthFunc),o.setTest(U.depthTest),o.setMask(U.depthWrite),r.setMask(U.colorWrite);let Me=U.stencilWrite;a.setTest(Me),Me&&(a.setMask(U.stencilWriteMask),a.setFunc(U.stencilFunc,U.stencilRef,U.stencilFuncMask),a.setOp(U.stencilFail,U.stencilZFail,U.stencilZPass)),le(U.polygonOffset,U.polygonOffsetFactor,U.polygonOffsetUnits),U.alphaToCoverage===!0?J(s.SAMPLE_ALPHA_TO_COVERAGE):se(s.SAMPLE_ALPHA_TO_COVERAGE)}function he(U){b!==U&&(U?s.frontFace(s.CW):s.frontFace(s.CCW),b=U)}function ge(U){U!==zd?(J(s.CULL_FACE),U!==C&&(U===Rc?s.cullFace(s.BACK):U===kd?s.cullFace(s.FRONT):s.cullFace(s.FRONT_AND_BACK))):se(s.CULL_FACE),C=U}function Ne(U){U!==F&&(N&&s.lineWidth(U),F=U)}function le(U,oe,de){U?(J(s.POLYGON_OFFSET_FILL),(H!==oe||V!==de)&&(s.polygonOffset(oe,de),H=oe,V=de)):se(s.POLYGON_OFFSET_FILL)}function ze(U){U?J(s.SCISSOR_TEST):se(s.SCISSOR_TEST)}function rt(U){U===void 0&&(U=s.TEXTURE0+P-1),K!==U&&(s.activeTexture(U),K=U)}function tt(U,oe,de){de===void 0&&(K===null?de=s.TEXTURE0+P-1:de=K);let Me=te[de];Me===void 0&&(Me={type:void 0,texture:void 0},te[de]=Me),(Me.type!==U||Me.texture!==oe)&&(K!==de&&(s.activeTexture(de),K=de),s.bindTexture(U,oe||Y[U]),Me.type=U,Me.texture=oe)}function R(){let U=te[K];U!==void 0&&U.type!==void 0&&(s.bindTexture(U.type,null),U.type=void 0,U.texture=void 0)}function x(){try{s.compressedTexImage2D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function k(){try{s.compressedTexImage3D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function Z(){try{s.texSubImage2D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function ee(){try{s.texSubImage3D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function q(){try{s.compressedTexSubImage2D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function we(){try{s.compressedTexSubImage3D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function ae(){try{s.texStorage2D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function Re(){try{s.texStorage3D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function Ce(){try{s.texImage2D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function re(){try{s.texImage3D(...arguments)}catch(U){console.error("THREE.WebGLState:",U)}}function ye(U){Ee.equals(U)===!1&&(s.scissor(U.x,U.y,U.z,U.w),Ee.copy(U))}function ke(U){Le.equals(U)===!1&&(s.viewport(U.x,U.y,U.z,U.w),Le.copy(U))}function Pe(U,oe){let de=l.get(oe);de===void 0&&(de=new WeakMap,l.set(oe,de));let Me=de.get(U);Me===void 0&&(Me=s.getUniformBlockIndex(oe,U.name),de.set(U,Me))}function _e(U,oe){let Me=l.get(oe).get(U);c.get(oe)!==Me&&(s.uniformBlockBinding(oe,Me,U.__bindingPointIndex),c.set(oe,Me))}function We(){s.disable(s.BLEND),s.disable(s.CULL_FACE),s.disable(s.DEPTH_TEST),s.disable(s.POLYGON_OFFSET_FILL),s.disable(s.SCISSOR_TEST),s.disable(s.STENCIL_TEST),s.disable(s.SAMPLE_ALPHA_TO_COVERAGE),s.blendEquation(s.FUNC_ADD),s.blendFunc(s.ONE,s.ZERO),s.blendFuncSeparate(s.ONE,s.ZERO,s.ONE,s.ZERO),s.blendColor(0,0,0,0),s.colorMask(!0,!0,!0,!0),s.clearColor(0,0,0,0),s.depthMask(!0),s.depthFunc(s.LESS),o.setReversed(!1),s.clearDepth(1),s.stencilMask(4294967295),s.stencilFunc(s.ALWAYS,0,4294967295),s.stencilOp(s.KEEP,s.KEEP,s.KEEP),s.clearStencil(0),s.cullFace(s.BACK),s.frontFace(s.CCW),s.polygonOffset(0,0),s.activeTexture(s.TEXTURE0),s.bindFramebuffer(s.FRAMEBUFFER,null),s.bindFramebuffer(s.DRAW_FRAMEBUFFER,null),s.bindFramebuffer(s.READ_FRAMEBUFFER,null),s.useProgram(null),s.lineWidth(1),s.scissor(0,0,s.canvas.width,s.canvas.height),s.viewport(0,0,s.canvas.width,s.canvas.height),d={},K=null,te={},u={},h=new WeakMap,p=[],g=null,_=!1,m=null,f=null,T=null,S=null,v=null,w=null,A=null,L=new Be(0,0,0),D=0,y=!1,b=null,C=null,F=null,H=null,V=null,Ee.set(0,0,s.canvas.width,s.canvas.height),Le.set(0,0,s.canvas.width,s.canvas.height),r.reset(),o.reset(),a.reset()}return{buffers:{color:r,depth:o,stencil:a},enable:J,disable:se,bindFramebuffer:me,drawBuffers:X,useProgram:Q,setBlending:ce,setMaterial:fe,setFlipSided:he,setCullFace:ge,setLineWidth:Ne,setPolygonOffset:le,setScissorTest:ze,activeTexture:rt,bindTexture:tt,unbindTexture:R,compressedTexImage2D:x,compressedTexImage3D:k,texImage2D:Ce,texImage3D:re,updateUBOMapping:Pe,uniformBlockBinding:_e,texStorage2D:ae,texStorage3D:Re,texSubImage2D:Z,texSubImage3D:ee,compressedTexSubImage2D:q,compressedTexSubImage3D:we,scissor:ye,viewport:ke,reset:We}}function og(s,e,t,n,i,r,o){let a=e.has("WEBGL_multisampled_render_to_texture")?e.get("WEBGL_multisampled_render_to_texture"):null,c=typeof navigator>"u"?!1:/OculusBrowser/g.test(navigator.userAgent),l=new Fe,d=new WeakMap,u,h=new WeakMap,p=!1;try{p=typeof OffscreenCanvas<"u"&&new OffscreenCanvas(1,1).getContext("2d")!==null}catch{}function g(R,x){return p?new OffscreenCanvas(R,x):bs("canvas")}function _(R,x,k){let Z=1,ee=tt(R);if((ee.width>k||ee.height>k)&&(Z=k/Math.max(ee.width,ee.height)),Z<1)if(typeof HTMLImageElement<"u"&&R instanceof HTMLImageElement||typeof HTMLCanvasElement<"u"&&R instanceof HTMLCanvasElement||typeof ImageBitmap<"u"&&R instanceof ImageBitmap||typeof VideoFrame<"u"&&R instanceof VideoFrame){let q=Math.floor(Z*ee.width),we=Math.floor(Z*ee.height);u===void 0&&(u=g(q,we));let ae=x?g(q,we):u;return ae.width=q,ae.height=we,ae.getContext("2d").drawImage(R,0,0,q,we),console.warn("THREE.WebGLRenderer: Texture has been resized from ("+ee.width+"x"+ee.height+") to ("+q+"x"+we+")."),ae}else return"data"in R&&console.warn("THREE.WebGLRenderer: Image in DataTexture is too big ("+ee.width+"x"+ee.height+")."),R;return R}function m(R){return R.generateMipmaps}function f(R){s.generateMipmap(R)}function T(R){return R.isWebGLCubeRenderTarget?s.TEXTURE_CUBE_MAP:R.isWebGL3DRenderTarget?s.TEXTURE_3D:R.isWebGLArrayRenderTarget||R.isCompressedArrayTexture?s.TEXTURE_2D_ARRAY:s.TEXTURE_2D}function S(R,x,k,Z,ee=!1){if(R!==null){if(s[R]!==void 0)return s[R];console.warn("THREE.WebGLRenderer: Attempt to use non-existing WebGL internal format '"+R+"'")}let q=x;if(x===s.RED&&(k===s.FLOAT&&(q=s.R32F),k===s.HALF_FLOAT&&(q=s.R16F),k===s.UNSIGNED_BYTE&&(q=s.R8)),x===s.RED_INTEGER&&(k===s.UNSIGNED_BYTE&&(q=s.R8UI),k===s.UNSIGNED_SHORT&&(q=s.R16UI),k===s.UNSIGNED_INT&&(q=s.R32UI),k===s.BYTE&&(q=s.R8I),k===s.SHORT&&(q=s.R16I),k===s.INT&&(q=s.R32I)),x===s.RG&&(k===s.FLOAT&&(q=s.RG32F),k===s.HALF_FLOAT&&(q=s.RG16F),k===s.UNSIGNED_BYTE&&(q=s.RG8)),x===s.RG_INTEGER&&(k===s.UNSIGNED_BYTE&&(q=s.RG8UI),k===s.UNSIGNED_SHORT&&(q=s.RG16UI),k===s.UNSIGNED_INT&&(q=s.RG32UI),k===s.BYTE&&(q=s.RG8I),k===s.SHORT&&(q=s.RG16I),k===s.INT&&(q=s.RG32I)),x===s.RGB_INTEGER&&(k===s.UNSIGNED_BYTE&&(q=s.RGB8UI),k===s.UNSIGNED_SHORT&&(q=s.RGB16UI),k===s.UNSIGNED_INT&&(q=s.RGB32UI),k===s.BYTE&&(q=s.RGB8I),k===s.SHORT&&(q=s.RGB16I),k===s.INT&&(q=s.RGB32I)),x===s.RGBA_INTEGER&&(k===s.UNSIGNED_BYTE&&(q=s.RGBA8UI),k===s.UNSIGNED_SHORT&&(q=s.RGBA16UI),k===s.UNSIGNED_INT&&(q=s.RGBA32UI),k===s.BYTE&&(q=s.RGBA8I),k===s.SHORT&&(q=s.RGBA16I),k===s.INT&&(q=s.RGBA32I)),x===s.RGB&&(k===s.UNSIGNED_INT_5_9_9_9_REV&&(q=s.RGB9_E5),k===s.UNSIGNED_INT_10F_11F_11F_REV&&(q=s.R11F_G11F_B10F)),x===s.RGBA){let we=ee?rr:$e.getTransfer(Z);k===s.FLOAT&&(q=s.RGBA32F),k===s.HALF_FLOAT&&(q=s.RGBA16F),k===s.UNSIGNED_BYTE&&(q=we===st?s.SRGB8_ALPHA8:s.RGBA8),k===s.UNSIGNED_SHORT_4_4_4_4&&(q=s.RGBA4),k===s.UNSIGNED_SHORT_5_5_5_1&&(q=s.RGB5_A1)}return(q===s.R16F||q===s.R32F||q===s.RG16F||q===s.RG32F||q===s.RGBA16F||q===s.RGBA32F)&&e.get("EXT_color_buffer_float"),q}function v(R,x){let k;return R?x===null||x===vi||x===Os?k=s.DEPTH24_STENCIL8:x===gn?k=s.DEPTH32F_STENCIL8:x===Us&&(k=s.DEPTH24_STENCIL8,console.warn("DepthTexture: 16 bit depth attachment is not supported with stencil. Using 24-bit attachment.")):x===null||x===vi||x===Os?k=s.DEPTH_COMPONENT24:x===gn?k=s.DEPTH_COMPONENT32F:x===Us&&(k=s.DEPTH_COMPONENT16),k}function w(R,x){return m(R)===!0||R.isFramebufferTexture&&R.minFilter!==Lt&&R.minFilter!==Vt?Math.log2(Math.max(x.width,x.height))+1:R.mipmaps!==void 0&&R.mipmaps.length>0?R.mipmaps.length:R.isCompressedTexture&&Array.isArray(R.image)?x.mipmaps.length:1}function A(R){let x=R.target;x.removeEventListener("dispose",A),D(x),x.isVideoTexture&&d.delete(x)}function L(R){let x=R.target;x.removeEventListener("dispose",L),b(x)}function D(R){let x=n.get(R);if(x.__webglInit===void 0)return;let k=R.source,Z=h.get(k);if(Z){let ee=Z[x.__cacheKey];ee.usedTimes--,ee.usedTimes===0&&y(R),Object.keys(Z).length===0&&h.delete(k)}n.remove(R)}function y(R){let x=n.get(R);s.deleteTexture(x.__webglTexture);let k=R.source,Z=h.get(k);delete Z[x.__cacheKey],o.memory.textures--}function b(R){let x=n.get(R);if(R.depthTexture&&(R.depthTexture.dispose(),n.remove(R.depthTexture)),R.isWebGLCubeRenderTarget)for(let Z=0;Z<6;Z++){if(Array.isArray(x.__webglFramebuffer[Z]))for(let ee=0;ee<x.__webglFramebuffer[Z].length;ee++)s.deleteFramebuffer(x.__webglFramebuffer[Z][ee]);else s.deleteFramebuffer(x.__webglFramebuffer[Z]);x.__webglDepthbuffer&&s.deleteRenderbuffer(x.__webglDepthbuffer[Z])}else{if(Array.isArray(x.__webglFramebuffer))for(let Z=0;Z<x.__webglFramebuffer.length;Z++)s.deleteFramebuffer(x.__webglFramebuffer[Z]);else s.deleteFramebuffer(x.__webglFramebuffer);if(x.__webglDepthbuffer&&s.deleteRenderbuffer(x.__webglDepthbuffer),x.__webglMultisampledFramebuffer&&s.deleteFramebuffer(x.__webglMultisampledFramebuffer),x.__webglColorRenderbuffer)for(let Z=0;Z<x.__webglColorRenderbuffer.length;Z++)x.__webglColorRenderbuffer[Z]&&s.deleteRenderbuffer(x.__webglColorRenderbuffer[Z]);x.__webglDepthRenderbuffer&&s.deleteRenderbuffer(x.__webglDepthRenderbuffer)}let k=R.textures;for(let Z=0,ee=k.length;Z<ee;Z++){let q=n.get(k[Z]);q.__webglTexture&&(s.deleteTexture(q.__webglTexture),o.memory.textures--),n.remove(k[Z])}n.remove(R)}let C=0;function F(){C=0}function H(){let R=C;return R>=i.maxTextures&&console.warn("THREE.WebGLTextures: Trying to use "+R+" texture units while this GPU supports only "+i.maxTextures),C+=1,R}function V(R){let x=[];return x.push(R.wrapS),x.push(R.wrapT),x.push(R.wrapR||0),x.push(R.magFilter),x.push(R.minFilter),x.push(R.anisotropy),x.push(R.internalFormat),x.push(R.format),x.push(R.type),x.push(R.generateMipmaps),x.push(R.premultiplyAlpha),x.push(R.flipY),x.push(R.unpackAlignment),x.push(R.colorSpace),x.join()}function P(R,x){let k=n.get(R);if(R.isVideoTexture&&ze(R),R.isRenderTargetTexture===!1&&R.isExternalTexture!==!0&&R.version>0&&k.__version!==R.version){let Z=R.image;if(Z===null)console.warn("THREE.WebGLRenderer: Texture marked for update but no image data found.");else if(Z.complete===!1)console.warn("THREE.WebGLRenderer: Texture marked for update but image is incomplete");else{Y(k,R,x);return}}else R.isExternalTexture&&(k.__webglTexture=R.sourceTexture?R.sourceTexture:null);t.bindTexture(s.TEXTURE_2D,k.__webglTexture,s.TEXTURE0+x)}function N(R,x){let k=n.get(R);if(R.isRenderTargetTexture===!1&&R.version>0&&k.__version!==R.version){Y(k,R,x);return}t.bindTexture(s.TEXTURE_2D_ARRAY,k.__webglTexture,s.TEXTURE0+x)}function G(R,x){let k=n.get(R);if(R.isRenderTargetTexture===!1&&R.version>0&&k.__version!==R.version){Y(k,R,x);return}t.bindTexture(s.TEXTURE_3D,k.__webglTexture,s.TEXTURE0+x)}function z(R,x){let k=n.get(R);if(R.version>0&&k.__version!==R.version){J(k,R,x);return}t.bindTexture(s.TEXTURE_CUBE_MAP,k.__webglTexture,s.TEXTURE0+x)}let K={[fi]:s.REPEAT,[Dn]:s.CLAMP_TO_EDGE,[ys]:s.MIRRORED_REPEAT},te={[Lt]:s.NEAREST,[Xo]:s.NEAREST_MIPMAP_NEAREST,[Xi]:s.NEAREST_MIPMAP_LINEAR,[Vt]:s.LINEAR,[Ns]:s.LINEAR_MIPMAP_NEAREST,[Rn]:s.LINEAR_MIPMAP_LINEAR},ue={[vu]:s.NEVER,[wu]:s.ALWAYS,[bu]:s.LESS,[Gc]:s.LEQUAL,[Mu]:s.EQUAL,[Tu]:s.GEQUAL,[Su]:s.GREATER,[Eu]:s.NOTEQUAL};function ve(R,x){if(x.type===gn&&e.has("OES_texture_float_linear")===!1&&(x.magFilter===Vt||x.magFilter===Ns||x.magFilter===Xi||x.magFilter===Rn||x.minFilter===Vt||x.minFilter===Ns||x.minFilter===Xi||x.minFilter===Rn)&&console.warn("THREE.WebGLRenderer: Unable to use linear filtering with floating point textures. OES_texture_float_linear not supported on this device."),s.texParameteri(R,s.TEXTURE_WRAP_S,K[x.wrapS]),s.texParameteri(R,s.TEXTURE_WRAP_T,K[x.wrapT]),(R===s.TEXTURE_3D||R===s.TEXTURE_2D_ARRAY)&&s.texParameteri(R,s.TEXTURE_WRAP_R,K[x.wrapR]),s.texParameteri(R,s.TEXTURE_MAG_FILTER,te[x.magFilter]),s.texParameteri(R,s.TEXTURE_MIN_FILTER,te[x.minFilter]),x.compareFunction&&(s.texParameteri(R,s.TEXTURE_COMPARE_MODE,s.COMPARE_REF_TO_TEXTURE),s.texParameteri(R,s.TEXTURE_COMPARE_FUNC,ue[x.compareFunction])),e.has("EXT_texture_filter_anisotropic")===!0){if(x.magFilter===Lt||x.minFilter!==Xi&&x.minFilter!==Rn||x.type===gn&&e.has("OES_texture_float_linear")===!1)return;if(x.anisotropy>1||n.get(x).__currentAnisotropy){let k=e.get("EXT_texture_filter_anisotropic");s.texParameterf(R,k.TEXTURE_MAX_ANISOTROPY_EXT,Math.min(x.anisotropy,i.getMaxAnisotropy())),n.get(x).__currentAnisotropy=x.anisotropy}}}function Ee(R,x){let k=!1;R.__webglInit===void 0&&(R.__webglInit=!0,x.addEventListener("dispose",A));let Z=x.source,ee=h.get(Z);ee===void 0&&(ee={},h.set(Z,ee));let q=V(x);if(q!==R.__cacheKey){ee[q]===void 0&&(ee[q]={texture:s.createTexture(),usedTimes:0},o.memory.textures++,k=!0),ee[q].usedTimes++;let we=ee[R.__cacheKey];we!==void 0&&(ee[R.__cacheKey].usedTimes--,we.usedTimes===0&&y(x)),R.__cacheKey=q,R.__webglTexture=ee[q].texture}return k}function Le(R,x,k){return Math.floor(Math.floor(R/k)/x)}function Ie(R,x,k,Z){let q=R.updateRanges;if(q.length===0)t.texSubImage2D(s.TEXTURE_2D,0,0,0,x.width,x.height,k,Z,x.data);else{q.sort((re,ye)=>re.start-ye.start);let we=0;for(let re=1;re<q.length;re++){let ye=q[we],ke=q[re],Pe=ye.start+ye.count,_e=Le(ke.start,x.width,4),We=Le(ye.start,x.width,4);ke.start<=Pe+1&&_e===We&&Le(ke.start+ke.count-1,x.width,4)===_e?ye.count=Math.max(ye.count,ke.start+ke.count-ye.start):(++we,q[we]=ke)}q.length=we+1;let ae=s.getParameter(s.UNPACK_ROW_LENGTH),Re=s.getParameter(s.UNPACK_SKIP_PIXELS),Ce=s.getParameter(s.UNPACK_SKIP_ROWS);s.pixelStorei(s.UNPACK_ROW_LENGTH,x.width);for(let re=0,ye=q.length;re<ye;re++){let ke=q[re],Pe=Math.floor(ke.start/4),_e=Math.ceil(ke.count/4),We=Pe%x.width,U=Math.floor(Pe/x.width),oe=_e,de=1;s.pixelStorei(s.UNPACK_SKIP_PIXELS,We),s.pixelStorei(s.UNPACK_SKIP_ROWS,U),t.texSubImage2D(s.TEXTURE_2D,0,We,U,oe,de,k,Z,x.data)}R.clearUpdateRanges(),s.pixelStorei(s.UNPACK_ROW_LENGTH,ae),s.pixelStorei(s.UNPACK_SKIP_PIXELS,Re),s.pixelStorei(s.UNPACK_SKIP_ROWS,Ce)}}function Y(R,x,k){let Z=s.TEXTURE_2D;(x.isDataArrayTexture||x.isCompressedArrayTexture)&&(Z=s.TEXTURE_2D_ARRAY),x.isData3DTexture&&(Z=s.TEXTURE_3D);let ee=Ee(R,x),q=x.source;t.bindTexture(Z,R.__webglTexture,s.TEXTURE0+k);let we=n.get(q);if(q.version!==we.__version||ee===!0){t.activeTexture(s.TEXTURE0+k);let ae=$e.getPrimaries($e.workingColorSpace),Re=x.colorSpace===si?null:$e.getPrimaries(x.colorSpace),Ce=x.colorSpace===si||ae===Re?s.NONE:s.BROWSER_DEFAULT_WEBGL;s.pixelStorei(s.UNPACK_FLIP_Y_WEBGL,x.flipY),s.pixelStorei(s.UNPACK_PREMULTIPLY_ALPHA_WEBGL,x.premultiplyAlpha),s.pixelStorei(s.UNPACK_ALIGNMENT,x.unpackAlignment),s.pixelStorei(s.UNPACK_COLORSPACE_CONVERSION_WEBGL,Ce);let re=_(x.image,!1,i.maxTextureSize);re=rt(x,re);let ye=r.convert(x.format,x.colorSpace),ke=r.convert(x.type),Pe=S(x.internalFormat,ye,ke,x.colorSpace,x.isVideoTexture);ve(Z,x);let _e,We=x.mipmaps,U=x.isVideoTexture!==!0,oe=we.__version===void 0||ee===!0,de=q.dataReady,Me=w(x,re);if(x.isDepthTexture)Pe=v(x.format===Bs,x.type),oe&&(U?t.texStorage2D(s.TEXTURE_2D,1,Pe,re.width,re.height):t.texImage2D(s.TEXTURE_2D,0,Pe,re.width,re.height,0,ye,ke,null));else if(x.isDataTexture)if(We.length>0){U&&oe&&t.texStorage2D(s.TEXTURE_2D,Me,Pe,We[0].width,We[0].height);for(let ne=0,$=We.length;ne<$;ne++)_e=We[ne],U?de&&t.texSubImage2D(s.TEXTURE_2D,ne,0,0,_e.width,_e.height,ye,ke,_e.data):t.texImage2D(s.TEXTURE_2D,ne,Pe,_e.width,_e.height,0,ye,ke,_e.data);x.generateMipmaps=!1}else U?(oe&&t.texStorage2D(s.TEXTURE_2D,Me,Pe,re.width,re.height),de&&Ie(x,re,ye,ke)):t.texImage2D(s.TEXTURE_2D,0,Pe,re.width,re.height,0,ye,ke,re.data);else if(x.isCompressedTexture)if(x.isCompressedArrayTexture){U&&oe&&t.texStorage3D(s.TEXTURE_2D_ARRAY,Me,Pe,We[0].width,We[0].height,re.depth);for(let ne=0,$=We.length;ne<$;ne++)if(_e=We[ne],x.format!==on)if(ye!==null)if(U){if(de)if(x.layerUpdates.size>0){let Te=Kc(_e.width,_e.height,x.format,x.type);for(let Ge of x.layerUpdates){let ht=_e.data.subarray(Ge*Te/_e.data.BYTES_PER_ELEMENT,(Ge+1)*Te/_e.data.BYTES_PER_ELEMENT);t.compressedTexSubImage3D(s.TEXTURE_2D_ARRAY,ne,0,0,Ge,_e.width,_e.height,1,ye,ht)}x.clearLayerUpdates()}else t.compressedTexSubImage3D(s.TEXTURE_2D_ARRAY,ne,0,0,0,_e.width,_e.height,re.depth,ye,_e.data)}else t.compressedTexImage3D(s.TEXTURE_2D_ARRAY,ne,Pe,_e.width,_e.height,re.depth,0,_e.data,0,0);else console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()");else U?de&&t.texSubImage3D(s.TEXTURE_2D_ARRAY,ne,0,0,0,_e.width,_e.height,re.depth,ye,ke,_e.data):t.texImage3D(s.TEXTURE_2D_ARRAY,ne,Pe,_e.width,_e.height,re.depth,0,ye,ke,_e.data)}else{U&&oe&&t.texStorage2D(s.TEXTURE_2D,Me,Pe,We[0].width,We[0].height);for(let ne=0,$=We.length;ne<$;ne++)_e=We[ne],x.format!==on?ye!==null?U?de&&t.compressedTexSubImage2D(s.TEXTURE_2D,ne,0,0,_e.width,_e.height,ye,_e.data):t.compressedTexImage2D(s.TEXTURE_2D,ne,Pe,_e.width,_e.height,0,_e.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .uploadTexture()"):U?de&&t.texSubImage2D(s.TEXTURE_2D,ne,0,0,_e.width,_e.height,ye,ke,_e.data):t.texImage2D(s.TEXTURE_2D,ne,Pe,_e.width,_e.height,0,ye,ke,_e.data)}else if(x.isDataArrayTexture)if(U){if(oe&&t.texStorage3D(s.TEXTURE_2D_ARRAY,Me,Pe,re.width,re.height,re.depth),de)if(x.layerUpdates.size>0){let ne=Kc(re.width,re.height,x.format,x.type);for(let $ of x.layerUpdates){let Te=re.data.subarray($*ne/re.data.BYTES_PER_ELEMENT,($+1)*ne/re.data.BYTES_PER_ELEMENT);t.texSubImage3D(s.TEXTURE_2D_ARRAY,0,0,0,$,re.width,re.height,1,ye,ke,Te)}x.clearLayerUpdates()}else t.texSubImage3D(s.TEXTURE_2D_ARRAY,0,0,0,0,re.width,re.height,re.depth,ye,ke,re.data)}else t.texImage3D(s.TEXTURE_2D_ARRAY,0,Pe,re.width,re.height,re.depth,0,ye,ke,re.data);else if(x.isData3DTexture)U?(oe&&t.texStorage3D(s.TEXTURE_3D,Me,Pe,re.width,re.height,re.depth),de&&t.texSubImage3D(s.TEXTURE_3D,0,0,0,0,re.width,re.height,re.depth,ye,ke,re.data)):t.texImage3D(s.TEXTURE_3D,0,Pe,re.width,re.height,re.depth,0,ye,ke,re.data);else if(x.isFramebufferTexture){if(oe)if(U)t.texStorage2D(s.TEXTURE_2D,Me,Pe,re.width,re.height);else{let ne=re.width,$=re.height;for(let Te=0;Te<Me;Te++)t.texImage2D(s.TEXTURE_2D,Te,Pe,ne,$,0,ye,ke,null),ne>>=1,$>>=1}}else if(We.length>0){if(U&&oe){let ne=tt(We[0]);t.texStorage2D(s.TEXTURE_2D,Me,Pe,ne.width,ne.height)}for(let ne=0,$=We.length;ne<$;ne++)_e=We[ne],U?de&&t.texSubImage2D(s.TEXTURE_2D,ne,0,0,ye,ke,_e):t.texImage2D(s.TEXTURE_2D,ne,Pe,ye,ke,_e);x.generateMipmaps=!1}else if(U){if(oe){let ne=tt(re);t.texStorage2D(s.TEXTURE_2D,Me,Pe,ne.width,ne.height)}de&&t.texSubImage2D(s.TEXTURE_2D,0,0,0,ye,ke,re)}else t.texImage2D(s.TEXTURE_2D,0,Pe,ye,ke,re);m(x)&&f(Z),we.__version=q.version,x.onUpdate&&x.onUpdate(x)}R.__version=x.version}function J(R,x,k){if(x.image.length!==6)return;let Z=Ee(R,x),ee=x.source;t.bindTexture(s.TEXTURE_CUBE_MAP,R.__webglTexture,s.TEXTURE0+k);let q=n.get(ee);if(ee.version!==q.__version||Z===!0){t.activeTexture(s.TEXTURE0+k);let we=$e.getPrimaries($e.workingColorSpace),ae=x.colorSpace===si?null:$e.getPrimaries(x.colorSpace),Re=x.colorSpace===si||we===ae?s.NONE:s.BROWSER_DEFAULT_WEBGL;s.pixelStorei(s.UNPACK_FLIP_Y_WEBGL,x.flipY),s.pixelStorei(s.UNPACK_PREMULTIPLY_ALPHA_WEBGL,x.premultiplyAlpha),s.pixelStorei(s.UNPACK_ALIGNMENT,x.unpackAlignment),s.pixelStorei(s.UNPACK_COLORSPACE_CONVERSION_WEBGL,Re);let Ce=x.isCompressedTexture||x.image[0].isCompressedTexture,re=x.image[0]&&x.image[0].isDataTexture,ye=[];for(let $=0;$<6;$++)!Ce&&!re?ye[$]=_(x.image[$],!0,i.maxCubemapSize):ye[$]=re?x.image[$].image:x.image[$],ye[$]=rt(x,ye[$]);let ke=ye[0],Pe=r.convert(x.format,x.colorSpace),_e=r.convert(x.type),We=S(x.internalFormat,Pe,_e,x.colorSpace),U=x.isVideoTexture!==!0,oe=q.__version===void 0||Z===!0,de=ee.dataReady,Me=w(x,ke);ve(s.TEXTURE_CUBE_MAP,x);let ne;if(Ce){U&&oe&&t.texStorage2D(s.TEXTURE_CUBE_MAP,Me,We,ke.width,ke.height);for(let $=0;$<6;$++){ne=ye[$].mipmaps;for(let Te=0;Te<ne.length;Te++){let Ge=ne[Te];x.format!==on?Pe!==null?U?de&&t.compressedTexSubImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te,0,0,Ge.width,Ge.height,Pe,Ge.data):t.compressedTexImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te,We,Ge.width,Ge.height,0,Ge.data):console.warn("THREE.WebGLRenderer: Attempt to load unsupported compressed texture format in .setTextureCube()"):U?de&&t.texSubImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te,0,0,Ge.width,Ge.height,Pe,_e,Ge.data):t.texImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te,We,Ge.width,Ge.height,0,Pe,_e,Ge.data)}}}else{if(ne=x.mipmaps,U&&oe){ne.length>0&&Me++;let $=tt(ye[0]);t.texStorage2D(s.TEXTURE_CUBE_MAP,Me,We,$.width,$.height)}for(let $=0;$<6;$++)if(re){U?de&&t.texSubImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,0,0,0,ye[$].width,ye[$].height,Pe,_e,ye[$].data):t.texImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,0,We,ye[$].width,ye[$].height,0,Pe,_e,ye[$].data);for(let Te=0;Te<ne.length;Te++){let ht=ne[Te].image[$].image;U?de&&t.texSubImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te+1,0,0,ht.width,ht.height,Pe,_e,ht.data):t.texImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te+1,We,ht.width,ht.height,0,Pe,_e,ht.data)}}else{U?de&&t.texSubImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,0,0,0,Pe,_e,ye[$]):t.texImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,0,We,Pe,_e,ye[$]);for(let Te=0;Te<ne.length;Te++){let Ge=ne[Te];U?de&&t.texSubImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te+1,0,0,Pe,_e,Ge.image[$]):t.texImage2D(s.TEXTURE_CUBE_MAP_POSITIVE_X+$,Te+1,We,Pe,_e,Ge.image[$])}}}m(x)&&f(s.TEXTURE_CUBE_MAP),q.__version=ee.version,x.onUpdate&&x.onUpdate(x)}R.__version=x.version}function se(R,x,k,Z,ee,q){let we=r.convert(k.format,k.colorSpace),ae=r.convert(k.type),Re=S(k.internalFormat,we,ae,k.colorSpace),Ce=n.get(x),re=n.get(k);if(re.__renderTarget=x,!Ce.__hasExternalTextures){let ye=Math.max(1,x.width>>q),ke=Math.max(1,x.height>>q);ee===s.TEXTURE_3D||ee===s.TEXTURE_2D_ARRAY?t.texImage3D(ee,q,Re,ye,ke,x.depth,0,we,ae,null):t.texImage2D(ee,q,Re,ye,ke,0,we,ae,null)}t.bindFramebuffer(s.FRAMEBUFFER,R),le(x)?a.framebufferTexture2DMultisampleEXT(s.FRAMEBUFFER,Z,ee,re.__webglTexture,0,Ne(x)):(ee===s.TEXTURE_2D||ee>=s.TEXTURE_CUBE_MAP_POSITIVE_X&&ee<=s.TEXTURE_CUBE_MAP_NEGATIVE_Z)&&s.framebufferTexture2D(s.FRAMEBUFFER,Z,ee,re.__webglTexture,q),t.bindFramebuffer(s.FRAMEBUFFER,null)}function me(R,x,k){if(s.bindRenderbuffer(s.RENDERBUFFER,R),x.depthBuffer){let Z=x.depthTexture,ee=Z&&Z.isDepthTexture?Z.type:null,q=v(x.stencilBuffer,ee),we=x.stencilBuffer?s.DEPTH_STENCIL_ATTACHMENT:s.DEPTH_ATTACHMENT,ae=Ne(x);le(x)?a.renderbufferStorageMultisampleEXT(s.RENDERBUFFER,ae,q,x.width,x.height):k?s.renderbufferStorageMultisample(s.RENDERBUFFER,ae,q,x.width,x.height):s.renderbufferStorage(s.RENDERBUFFER,q,x.width,x.height),s.framebufferRenderbuffer(s.FRAMEBUFFER,we,s.RENDERBUFFER,R)}else{let Z=x.textures;for(let ee=0;ee<Z.length;ee++){let q=Z[ee],we=r.convert(q.format,q.colorSpace),ae=r.convert(q.type),Re=S(q.internalFormat,we,ae,q.colorSpace),Ce=Ne(x);k&&le(x)===!1?s.renderbufferStorageMultisample(s.RENDERBUFFER,Ce,Re,x.width,x.height):le(x)?a.renderbufferStorageMultisampleEXT(s.RENDERBUFFER,Ce,Re,x.width,x.height):s.renderbufferStorage(s.RENDERBUFFER,Re,x.width,x.height)}}s.bindRenderbuffer(s.RENDERBUFFER,null)}function X(R,x){if(x&&x.isWebGLCubeRenderTarget)throw new Error("Depth Texture with cube render targets is not supported");if(t.bindFramebuffer(s.FRAMEBUFFER,R),!(x.depthTexture&&x.depthTexture.isDepthTexture))throw new Error("renderTarget.depthTexture must be an instance of THREE.DepthTexture");let Z=n.get(x.depthTexture);Z.__renderTarget=x,(!Z.__webglTexture||x.depthTexture.image.width!==x.width||x.depthTexture.image.height!==x.height)&&(x.depthTexture.image.width=x.width,x.depthTexture.image.height=x.height,x.depthTexture.needsUpdate=!0),P(x.depthTexture,0);let ee=Z.__webglTexture,q=Ne(x);if(x.depthTexture.format===vs)le(x)?a.framebufferTexture2DMultisampleEXT(s.FRAMEBUFFER,s.DEPTH_ATTACHMENT,s.TEXTURE_2D,ee,0,q):s.framebufferTexture2D(s.FRAMEBUFFER,s.DEPTH_ATTACHMENT,s.TEXTURE_2D,ee,0);else if(x.depthTexture.format===Bs)le(x)?a.framebufferTexture2DMultisampleEXT(s.FRAMEBUFFER,s.DEPTH_STENCIL_ATTACHMENT,s.TEXTURE_2D,ee,0,q):s.framebufferTexture2D(s.FRAMEBUFFER,s.DEPTH_STENCIL_ATTACHMENT,s.TEXTURE_2D,ee,0);else throw new Error("Unknown depthTexture format")}function Q(R){let x=n.get(R),k=R.isWebGLCubeRenderTarget===!0;if(x.__boundDepthTexture!==R.depthTexture){let Z=R.depthTexture;if(x.__depthDisposeCallback&&x.__depthDisposeCallback(),Z){let ee=()=>{delete x.__boundDepthTexture,delete x.__depthDisposeCallback,Z.removeEventListener("dispose",ee)};Z.addEventListener("dispose",ee),x.__depthDisposeCallback=ee}x.__boundDepthTexture=Z}if(R.depthTexture&&!x.__autoAllocateDepthBuffer){if(k)throw new Error("target.depthTexture not supported in Cube render targets");let Z=R.texture.mipmaps;Z&&Z.length>0?X(x.__webglFramebuffer[0],R):X(x.__webglFramebuffer,R)}else if(k){x.__webglDepthbuffer=[];for(let Z=0;Z<6;Z++)if(t.bindFramebuffer(s.FRAMEBUFFER,x.__webglFramebuffer[Z]),x.__webglDepthbuffer[Z]===void 0)x.__webglDepthbuffer[Z]=s.createRenderbuffer(),me(x.__webglDepthbuffer[Z],R,!1);else{let ee=R.stencilBuffer?s.DEPTH_STENCIL_ATTACHMENT:s.DEPTH_ATTACHMENT,q=x.__webglDepthbuffer[Z];s.bindRenderbuffer(s.RENDERBUFFER,q),s.framebufferRenderbuffer(s.FRAMEBUFFER,ee,s.RENDERBUFFER,q)}}else{let Z=R.texture.mipmaps;if(Z&&Z.length>0?t.bindFramebuffer(s.FRAMEBUFFER,x.__webglFramebuffer[0]):t.bindFramebuffer(s.FRAMEBUFFER,x.__webglFramebuffer),x.__webglDepthbuffer===void 0)x.__webglDepthbuffer=s.createRenderbuffer(),me(x.__webglDepthbuffer,R,!1);else{let ee=R.stencilBuffer?s.DEPTH_STENCIL_ATTACHMENT:s.DEPTH_ATTACHMENT,q=x.__webglDepthbuffer;s.bindRenderbuffer(s.RENDERBUFFER,q),s.framebufferRenderbuffer(s.FRAMEBUFFER,ee,s.RENDERBUFFER,q)}}t.bindFramebuffer(s.FRAMEBUFFER,null)}function Ae(R,x,k){let Z=n.get(R);x!==void 0&&se(Z.__webglFramebuffer,R,R.texture,s.COLOR_ATTACHMENT0,s.TEXTURE_2D,0),k!==void 0&&Q(R)}function E(R){let x=R.texture,k=n.get(R),Z=n.get(x);R.addEventListener("dispose",L);let ee=R.textures,q=R.isWebGLCubeRenderTarget===!0,we=ee.length>1;if(we||(Z.__webglTexture===void 0&&(Z.__webglTexture=s.createTexture()),Z.__version=x.version,o.memory.textures++),q){k.__webglFramebuffer=[];for(let ae=0;ae<6;ae++)if(x.mipmaps&&x.mipmaps.length>0){k.__webglFramebuffer[ae]=[];for(let Re=0;Re<x.mipmaps.length;Re++)k.__webglFramebuffer[ae][Re]=s.createFramebuffer()}else k.__webglFramebuffer[ae]=s.createFramebuffer()}else{if(x.mipmaps&&x.mipmaps.length>0){k.__webglFramebuffer=[];for(let ae=0;ae<x.mipmaps.length;ae++)k.__webglFramebuffer[ae]=s.createFramebuffer()}else k.__webglFramebuffer=s.createFramebuffer();if(we)for(let ae=0,Re=ee.length;ae<Re;ae++){let Ce=n.get(ee[ae]);Ce.__webglTexture===void 0&&(Ce.__webglTexture=s.createTexture(),o.memory.textures++)}if(R.samples>0&&le(R)===!1){k.__webglMultisampledFramebuffer=s.createFramebuffer(),k.__webglColorRenderbuffer=[],t.bindFramebuffer(s.FRAMEBUFFER,k.__webglMultisampledFramebuffer);for(let ae=0;ae<ee.length;ae++){let Re=ee[ae];k.__webglColorRenderbuffer[ae]=s.createRenderbuffer(),s.bindRenderbuffer(s.RENDERBUFFER,k.__webglColorRenderbuffer[ae]);let Ce=r.convert(Re.format,Re.colorSpace),re=r.convert(Re.type),ye=S(Re.internalFormat,Ce,re,Re.colorSpace,R.isXRRenderTarget===!0),ke=Ne(R);s.renderbufferStorageMultisample(s.RENDERBUFFER,ke,ye,R.width,R.height),s.framebufferRenderbuffer(s.FRAMEBUFFER,s.COLOR_ATTACHMENT0+ae,s.RENDERBUFFER,k.__webglColorRenderbuffer[ae])}s.bindRenderbuffer(s.RENDERBUFFER,null),R.depthBuffer&&(k.__webglDepthRenderbuffer=s.createRenderbuffer(),me(k.__webglDepthRenderbuffer,R,!0)),t.bindFramebuffer(s.FRAMEBUFFER,null)}}if(q){t.bindTexture(s.TEXTURE_CUBE_MAP,Z.__webglTexture),ve(s.TEXTURE_CUBE_MAP,x);for(let ae=0;ae<6;ae++)if(x.mipmaps&&x.mipmaps.length>0)for(let Re=0;Re<x.mipmaps.length;Re++)se(k.__webglFramebuffer[ae][Re],R,x,s.COLOR_ATTACHMENT0,s.TEXTURE_CUBE_MAP_POSITIVE_X+ae,Re);else se(k.__webglFramebuffer[ae],R,x,s.COLOR_ATTACHMENT0,s.TEXTURE_CUBE_MAP_POSITIVE_X+ae,0);m(x)&&f(s.TEXTURE_CUBE_MAP),t.unbindTexture()}else if(we){for(let ae=0,Re=ee.length;ae<Re;ae++){let Ce=ee[ae],re=n.get(Ce),ye=s.TEXTURE_2D;(R.isWebGL3DRenderTarget||R.isWebGLArrayRenderTarget)&&(ye=R.isWebGL3DRenderTarget?s.TEXTURE_3D:s.TEXTURE_2D_ARRAY),t.bindTexture(ye,re.__webglTexture),ve(ye,Ce),se(k.__webglFramebuffer,R,Ce,s.COLOR_ATTACHMENT0+ae,ye,0),m(Ce)&&f(ye)}t.unbindTexture()}else{let ae=s.TEXTURE_2D;if((R.isWebGL3DRenderTarget||R.isWebGLArrayRenderTarget)&&(ae=R.isWebGL3DRenderTarget?s.TEXTURE_3D:s.TEXTURE_2D_ARRAY),t.bindTexture(ae,Z.__webglTexture),ve(ae,x),x.mipmaps&&x.mipmaps.length>0)for(let Re=0;Re<x.mipmaps.length;Re++)se(k.__webglFramebuffer[Re],R,x,s.COLOR_ATTACHMENT0,ae,Re);else se(k.__webglFramebuffer,R,x,s.COLOR_ATTACHMENT0,ae,0);m(x)&&f(ae),t.unbindTexture()}R.depthBuffer&&Q(R)}function ce(R){let x=R.textures;for(let k=0,Z=x.length;k<Z;k++){let ee=x[k];if(m(ee)){let q=T(R),we=n.get(ee).__webglTexture;t.bindTexture(q,we),f(q),t.unbindTexture()}}}let fe=[],he=[];function ge(R){if(R.samples>0){if(le(R)===!1){let x=R.textures,k=R.width,Z=R.height,ee=s.COLOR_BUFFER_BIT,q=R.stencilBuffer?s.DEPTH_STENCIL_ATTACHMENT:s.DEPTH_ATTACHMENT,we=n.get(R),ae=x.length>1;if(ae)for(let Ce=0;Ce<x.length;Ce++)t.bindFramebuffer(s.FRAMEBUFFER,we.__webglMultisampledFramebuffer),s.framebufferRenderbuffer(s.FRAMEBUFFER,s.COLOR_ATTACHMENT0+Ce,s.RENDERBUFFER,null),t.bindFramebuffer(s.FRAMEBUFFER,we.__webglFramebuffer),s.framebufferTexture2D(s.DRAW_FRAMEBUFFER,s.COLOR_ATTACHMENT0+Ce,s.TEXTURE_2D,null,0);t.bindFramebuffer(s.READ_FRAMEBUFFER,we.__webglMultisampledFramebuffer);let Re=R.texture.mipmaps;Re&&Re.length>0?t.bindFramebuffer(s.DRAW_FRAMEBUFFER,we.__webglFramebuffer[0]):t.bindFramebuffer(s.DRAW_FRAMEBUFFER,we.__webglFramebuffer);for(let Ce=0;Ce<x.length;Ce++){if(R.resolveDepthBuffer&&(R.depthBuffer&&(ee|=s.DEPTH_BUFFER_BIT),R.stencilBuffer&&R.resolveStencilBuffer&&(ee|=s.STENCIL_BUFFER_BIT)),ae){s.framebufferRenderbuffer(s.READ_FRAMEBUFFER,s.COLOR_ATTACHMENT0,s.RENDERBUFFER,we.__webglColorRenderbuffer[Ce]);let re=n.get(x[Ce]).__webglTexture;s.framebufferTexture2D(s.DRAW_FRAMEBUFFER,s.COLOR_ATTACHMENT0,s.TEXTURE_2D,re,0)}s.blitFramebuffer(0,0,k,Z,0,0,k,Z,ee,s.NEAREST),c===!0&&(fe.length=0,he.length=0,fe.push(s.COLOR_ATTACHMENT0+Ce),R.depthBuffer&&R.resolveDepthBuffer===!1&&(fe.push(q),he.push(q),s.invalidateFramebuffer(s.DRAW_FRAMEBUFFER,he)),s.invalidateFramebuffer(s.READ_FRAMEBUFFER,fe))}if(t.bindFramebuffer(s.READ_FRAMEBUFFER,null),t.bindFramebuffer(s.DRAW_FRAMEBUFFER,null),ae)for(let Ce=0;Ce<x.length;Ce++){t.bindFramebuffer(s.FRAMEBUFFER,we.__webglMultisampledFramebuffer),s.framebufferRenderbuffer(s.FRAMEBUFFER,s.COLOR_ATTACHMENT0+Ce,s.RENDERBUFFER,we.__webglColorRenderbuffer[Ce]);let re=n.get(x[Ce]).__webglTexture;t.bindFramebuffer(s.FRAMEBUFFER,we.__webglFramebuffer),s.framebufferTexture2D(s.DRAW_FRAMEBUFFER,s.COLOR_ATTACHMENT0+Ce,s.TEXTURE_2D,re,0)}t.bindFramebuffer(s.DRAW_FRAMEBUFFER,we.__webglMultisampledFramebuffer)}else if(R.depthBuffer&&R.resolveDepthBuffer===!1&&c){let x=R.stencilBuffer?s.DEPTH_STENCIL_ATTACHMENT:s.DEPTH_ATTACHMENT;s.invalidateFramebuffer(s.DRAW_FRAMEBUFFER,[x])}}}function Ne(R){return Math.min(i.maxSamples,R.samples)}function le(R){let x=n.get(R);return R.samples>0&&e.has("WEBGL_multisampled_render_to_texture")===!0&&x.__useRenderToTexture!==!1}function ze(R){let x=o.render.frame;d.get(R)!==x&&(d.set(R,x),R.update())}function rt(R,x){let k=R.colorSpace,Z=R.format,ee=R.type;return R.isCompressedTexture===!0||R.isVideoTexture===!0||k!==Dt&&k!==si&&($e.getTransfer(k)===st?(Z!==on||ee!==Cn)&&console.warn("THREE.WebGLTextures: sRGB encoded textures have to use RGBAFormat and UnsignedByteType."):console.error("THREE.WebGLTextures: Unsupported texture color space:",k)),x}function tt(R){return typeof HTMLImageElement<"u"&&R instanceof HTMLImageElement?(l.width=R.naturalWidth||R.width,l.height=R.naturalHeight||R.height):typeof VideoFrame<"u"&&R instanceof VideoFrame?(l.width=R.displayWidth,l.height=R.displayHeight):(l.width=R.width,l.height=R.height),l}this.allocateTextureUnit=H,this.resetTextureUnits=F,this.setTexture2D=P,this.setTexture2DArray=N,this.setTexture3D=G,this.setTextureCube=z,this.rebindTextures=Ae,this.setupRenderTarget=E,this.updateRenderTargetMipmap=ce,this.updateMultisampleRenderTarget=ge,this.setupDepthRenderbuffer=Q,this.setupFrameBufferTexture=se,this.useMultisampledRTT=le}function ag(s,e){function t(n,i=si){let r,o=$e.getTransfer(i);if(n===Cn)return s.UNSIGNED_BYTE;if(n===Yo)return s.UNSIGNED_SHORT_4_4_4_4;if(n===Zo)return s.UNSIGNED_SHORT_5_5_5_1;if(n===Fc)return s.UNSIGNED_INT_5_9_9_9_REV;if(n===Oc)return s.UNSIGNED_INT_10F_11F_11F_REV;if(n===Nc)return s.BYTE;if(n===Uc)return s.SHORT;if(n===Us)return s.UNSIGNED_SHORT;if(n===qo)return s.INT;if(n===vi)return s.UNSIGNED_INT;if(n===gn)return s.FLOAT;if(n===Fs)return s.HALF_FLOAT;if(n===Bc)return s.ALPHA;if(n===zc)return s.RGB;if(n===on)return s.RGBA;if(n===vs)return s.DEPTH_COMPONENT;if(n===Bs)return s.DEPTH_STENCIL;if(n===Ko)return s.RED;if(n===Jo)return s.RED_INTEGER;if(n===kc)return s.RG;if(n===$o)return s.RG_INTEGER;if(n===Qo)return s.RGBA_INTEGER;if(n===Lr||n===Dr||n===Nr||n===Ur)if(o===st)if(r=e.get("WEBGL_compressed_texture_s3tc_srgb"),r!==null){if(n===Lr)return r.COMPRESSED_SRGB_S3TC_DXT1_EXT;if(n===Dr)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT1_EXT;if(n===Nr)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT3_EXT;if(n===Ur)return r.COMPRESSED_SRGB_ALPHA_S3TC_DXT5_EXT}else return null;else if(r=e.get("WEBGL_compressed_texture_s3tc"),r!==null){if(n===Lr)return r.COMPRESSED_RGB_S3TC_DXT1_EXT;if(n===Dr)return r.COMPRESSED_RGBA_S3TC_DXT1_EXT;if(n===Nr)return r.COMPRESSED_RGBA_S3TC_DXT3_EXT;if(n===Ur)return r.COMPRESSED_RGBA_S3TC_DXT5_EXT}else return null;if(n===ea||n===ta||n===na||n===ia)if(r=e.get("WEBGL_compressed_texture_pvrtc"),r!==null){if(n===ea)return r.COMPRESSED_RGB_PVRTC_4BPPV1_IMG;if(n===ta)return r.COMPRESSED_RGB_PVRTC_2BPPV1_IMG;if(n===na)return r.COMPRESSED_RGBA_PVRTC_4BPPV1_IMG;if(n===ia)return r.COMPRESSED_RGBA_PVRTC_2BPPV1_IMG}else return null;if(n===sa||n===ra||n===oa)if(r=e.get("WEBGL_compressed_texture_etc"),r!==null){if(n===sa||n===ra)return o===st?r.COMPRESSED_SRGB8_ETC2:r.COMPRESSED_RGB8_ETC2;if(n===oa)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ETC2_EAC:r.COMPRESSED_RGBA8_ETC2_EAC}else return null;if(n===aa||n===ca||n===la||n===da||n===ua||n===ha||n===fa||n===pa||n===ma||n===ga||n===_a||n===xa||n===ya||n===va)if(r=e.get("WEBGL_compressed_texture_astc"),r!==null){if(n===aa)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_4x4_KHR:r.COMPRESSED_RGBA_ASTC_4x4_KHR;if(n===ca)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_5x4_KHR:r.COMPRESSED_RGBA_ASTC_5x4_KHR;if(n===la)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_5x5_KHR:r.COMPRESSED_RGBA_ASTC_5x5_KHR;if(n===da)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_6x5_KHR:r.COMPRESSED_RGBA_ASTC_6x5_KHR;if(n===ua)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_6x6_KHR:r.COMPRESSED_RGBA_ASTC_6x6_KHR;if(n===ha)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x5_KHR:r.COMPRESSED_RGBA_ASTC_8x5_KHR;if(n===fa)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x6_KHR:r.COMPRESSED_RGBA_ASTC_8x6_KHR;if(n===pa)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_8x8_KHR:r.COMPRESSED_RGBA_ASTC_8x8_KHR;if(n===ma)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x5_KHR:r.COMPRESSED_RGBA_ASTC_10x5_KHR;if(n===ga)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x6_KHR:r.COMPRESSED_RGBA_ASTC_10x6_KHR;if(n===_a)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x8_KHR:r.COMPRESSED_RGBA_ASTC_10x8_KHR;if(n===xa)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_10x10_KHR:r.COMPRESSED_RGBA_ASTC_10x10_KHR;if(n===ya)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_12x10_KHR:r.COMPRESSED_RGBA_ASTC_12x10_KHR;if(n===va)return o===st?r.COMPRESSED_SRGB8_ALPHA8_ASTC_12x12_KHR:r.COMPRESSED_RGBA_ASTC_12x12_KHR}else return null;if(n===ba||n===Ma||n===Sa)if(r=e.get("EXT_texture_compression_bptc"),r!==null){if(n===ba)return o===st?r.COMPRESSED_SRGB_ALPHA_BPTC_UNORM_EXT:r.COMPRESSED_RGBA_BPTC_UNORM_EXT;if(n===Ma)return r.COMPRESSED_RGB_BPTC_SIGNED_FLOAT_EXT;if(n===Sa)return r.COMPRESSED_RGB_BPTC_UNSIGNED_FLOAT_EXT}else return null;if(n===Ea||n===Ta||n===wa||n===Aa)if(r=e.get("EXT_texture_compression_rgtc"),r!==null){if(n===Ea)return r.COMPRESSED_RED_RGTC1_EXT;if(n===Ta)return r.COMPRESSED_SIGNED_RED_RGTC1_EXT;if(n===wa)return r.COMPRESSED_RED_GREEN_RGTC2_EXT;if(n===Aa)return r.COMPRESSED_SIGNED_RED_GREEN_RGTC2_EXT}else return null;return n===Os?s.UNSIGNED_INT_24_8:s[n]!==void 0?s[n]:null}return{convert:t}}var cg=`
void main() {

	gl_Position = vec4( position, 1.0 );

}`,lg=`
uniform sampler2DArray depthColor;
uniform float depthWidth;
uniform float depthHeight;

void main() {

	vec2 coord = vec2( gl_FragCoord.x / depthWidth, gl_FragCoord.y / depthHeight );

	if ( coord.x >= 1.0 ) {

		gl_FragDepth = texture( depthColor, vec3( coord.x - 1.0, coord.y, 1 ) ).r;

	} else {

		gl_FragDepth = texture( depthColor, vec3( coord.x, coord.y, 0 ) ).r;

	}

}`,ll=class{constructor(){this.texture=null,this.mesh=null,this.depthNear=0,this.depthFar=0}init(e,t){if(this.texture===null){let n=new vr(e.texture);(e.depthNear!==t.depthNear||e.depthFar!==t.depthFar)&&(this.depthNear=e.depthNear,this.depthFar=e.depthFar),this.texture=n}}getMesh(e){if(this.texture!==null&&this.mesh===null){let t=e.cameras[0].viewport,n=new An({vertexShader:cg,fragmentShader:lg,uniforms:{depthColor:{value:this.texture},depthWidth:{value:t.z},depthHeight:{value:t.w}}});this.mesh=new gt(new gi(20,20),n)}return this.mesh}reset(){this.texture=null,this.mesh=null}getDepthTexture(){return this.texture}},dl=class extends Tn{constructor(e,t){super();let n=this,i=null,r=1,o=null,a="local-floor",c=1,l=null,d=null,u=null,h=null,p=null,g=null,_=typeof XRWebGLBinding<"u",m=new ll,f={},T=t.getContextAttributes(),S=null,v=null,w=[],A=[],L=new Fe,D=null,y=new Et;y.viewport=new et;let b=new Et;b.viewport=new et;let C=[y,b],F=new Do,H=null,V=null;this.cameraAutoUpdate=!0,this.enabled=!1,this.isPresenting=!1,this.getController=function(Y){let J=w[Y];return J===void 0&&(J=new Es,w[Y]=J),J.getTargetRaySpace()},this.getControllerGrip=function(Y){let J=w[Y];return J===void 0&&(J=new Es,w[Y]=J),J.getGripSpace()},this.getHand=function(Y){let J=w[Y];return J===void 0&&(J=new Es,w[Y]=J),J.getHandSpace()};function P(Y){let J=A.indexOf(Y.inputSource);if(J===-1)return;let se=w[J];se!==void 0&&(se.update(Y.inputSource,Y.frame,l||o),se.dispatchEvent({type:Y.type,data:Y.inputSource}))}function N(){i.removeEventListener("select",P),i.removeEventListener("selectstart",P),i.removeEventListener("selectend",P),i.removeEventListener("squeeze",P),i.removeEventListener("squeezestart",P),i.removeEventListener("squeezeend",P),i.removeEventListener("end",N),i.removeEventListener("inputsourceschange",G);for(let Y=0;Y<w.length;Y++){let J=A[Y];J!==null&&(A[Y]=null,w[Y].disconnect(J))}H=null,V=null,m.reset();for(let Y in f)delete f[Y];e.setRenderTarget(S),p=null,h=null,u=null,i=null,v=null,Ie.stop(),n.isPresenting=!1,e.setPixelRatio(D),e.setSize(L.width,L.height,!1),n.dispatchEvent({type:"sessionend"})}this.setFramebufferScaleFactor=function(Y){r=Y,n.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change framebuffer scale while presenting.")},this.setReferenceSpaceType=function(Y){a=Y,n.isPresenting===!0&&console.warn("THREE.WebXRManager: Cannot change reference space type while presenting.")},this.getReferenceSpace=function(){return l||o},this.setReferenceSpace=function(Y){l=Y},this.getBaseLayer=function(){return h!==null?h:p},this.getBinding=function(){return u===null&&_&&(u=new XRWebGLBinding(i,t)),u},this.getFrame=function(){return g},this.getSession=function(){return i},this.setSession=async function(Y){if(i=Y,i!==null){if(S=e.getRenderTarget(),i.addEventListener("select",P),i.addEventListener("selectstart",P),i.addEventListener("selectend",P),i.addEventListener("squeeze",P),i.addEventListener("squeezestart",P),i.addEventListener("squeezeend",P),i.addEventListener("end",N),i.addEventListener("inputsourceschange",G),T.xrCompatible!==!0&&await t.makeXRCompatible(),D=e.getPixelRatio(),e.getSize(L),_&&"createProjectionLayer"in XRWebGLBinding.prototype){let se=null,me=null,X=null;T.depth&&(X=T.stencil?t.DEPTH24_STENCIL8:t.DEPTH_COMPONENT24,se=T.stencil?Bs:vs,me=T.stencil?Os:vi);let Q={colorFormat:t.RGBA8,depthFormat:X,scaleFactor:r};u=this.getBinding(),h=u.createProjectionLayer(Q),i.updateRenderState({layers:[h]}),e.setPixelRatio(1),e.setSize(h.textureWidth,h.textureHeight,!1),v=new Un(h.textureWidth,h.textureHeight,{format:on,type:Cn,depthTexture:new yr(h.textureWidth,h.textureHeight,me,void 0,void 0,void 0,void 0,void 0,void 0,se),stencilBuffer:T.stencil,colorSpace:e.outputColorSpace,samples:T.antialias?4:0,resolveDepthBuffer:h.ignoreDepthValues===!1,resolveStencilBuffer:h.ignoreDepthValues===!1})}else{let se={antialias:T.antialias,alpha:!0,depth:T.depth,stencil:T.stencil,framebufferScaleFactor:r};p=new XRWebGLLayer(i,t,se),i.updateRenderState({baseLayer:p}),e.setPixelRatio(1),e.setSize(p.framebufferWidth,p.framebufferHeight,!1),v=new Un(p.framebufferWidth,p.framebufferHeight,{format:on,type:Cn,colorSpace:e.outputColorSpace,stencilBuffer:T.stencil,resolveDepthBuffer:p.ignoreDepthValues===!1,resolveStencilBuffer:p.ignoreDepthValues===!1})}v.isXRRenderTarget=!0,this.setFoveation(c),l=null,o=await i.requestReferenceSpace(a),Ie.setContext(i),Ie.start(),n.isPresenting=!0,n.dispatchEvent({type:"sessionstart"})}},this.getEnvironmentBlendMode=function(){if(i!==null)return i.environmentBlendMode},this.getDepthTexture=function(){return m.getDepthTexture()};function G(Y){for(let J=0;J<Y.removed.length;J++){let se=Y.removed[J],me=A.indexOf(se);me>=0&&(A[me]=null,w[me].disconnect(se))}for(let J=0;J<Y.added.length;J++){let se=Y.added[J],me=A.indexOf(se);if(me===-1){for(let Q=0;Q<w.length;Q++)if(Q>=A.length){A.push(se),me=Q;break}else if(A[Q]===null){A[Q]=se,me=Q;break}if(me===-1)break}let X=w[me];X&&X.connect(se)}}let z=new I,K=new I;function te(Y,J,se){z.setFromMatrixPosition(J.matrixWorld),K.setFromMatrixPosition(se.matrixWorld);let me=z.distanceTo(K),X=J.projectionMatrix.elements,Q=se.projectionMatrix.elements,Ae=X[14]/(X[10]-1),E=X[14]/(X[10]+1),ce=(X[9]+1)/X[5],fe=(X[9]-1)/X[5],he=(X[8]-1)/X[0],ge=(Q[8]+1)/Q[0],Ne=Ae*he,le=Ae*ge,ze=me/(-he+ge),rt=ze*-he;if(J.matrixWorld.decompose(Y.position,Y.quaternion,Y.scale),Y.translateX(rt),Y.translateZ(ze),Y.matrixWorld.compose(Y.position,Y.quaternion,Y.scale),Y.matrixWorldInverse.copy(Y.matrixWorld).invert(),X[10]===-1)Y.projectionMatrix.copy(J.projectionMatrix),Y.projectionMatrixInverse.copy(J.projectionMatrixInverse);else{let tt=Ae+ze,R=E+ze,x=Ne-rt,k=le+(me-rt),Z=ce*E/R*tt,ee=fe*E/R*tt;Y.projectionMatrix.makePerspective(x,k,Z,ee,tt,R),Y.projectionMatrixInverse.copy(Y.projectionMatrix).invert()}}function ue(Y,J){J===null?Y.matrixWorld.copy(Y.matrix):Y.matrixWorld.multiplyMatrices(J.matrixWorld,Y.matrix),Y.matrixWorldInverse.copy(Y.matrixWorld).invert()}this.updateCamera=function(Y){if(i===null)return;let J=Y.near,se=Y.far;m.texture!==null&&(m.depthNear>0&&(J=m.depthNear),m.depthFar>0&&(se=m.depthFar)),F.near=b.near=y.near=J,F.far=b.far=y.far=se,(H!==F.near||V!==F.far)&&(i.updateRenderState({depthNear:F.near,depthFar:F.far}),H=F.near,V=F.far),F.layers.mask=Y.layers.mask|6,y.layers.mask=F.layers.mask&3,b.layers.mask=F.layers.mask&5;let me=Y.parent,X=F.cameras;ue(F,me);for(let Q=0;Q<X.length;Q++)ue(X[Q],me);X.length===2?te(F,y,b):F.projectionMatrix.copy(y.projectionMatrix),ve(Y,F,me)};function ve(Y,J,se){se===null?Y.matrix.copy(J.matrixWorld):(Y.matrix.copy(se.matrixWorld),Y.matrix.invert(),Y.matrix.multiply(J.matrixWorld)),Y.matrix.decompose(Y.position,Y.quaternion,Y.scale),Y.updateMatrixWorld(!0),Y.projectionMatrix.copy(J.projectionMatrix),Y.projectionMatrixInverse.copy(J.projectionMatrixInverse),Y.isPerspectiveCamera&&(Y.fov=Oi*2*Math.atan(1/Y.projectionMatrix.elements[5]),Y.zoom=1)}this.getCamera=function(){return F},this.getFoveation=function(){if(!(h===null&&p===null))return c},this.setFoveation=function(Y){c=Y,h!==null&&(h.fixedFoveation=Y),p!==null&&p.fixedFoveation!==void 0&&(p.fixedFoveation=Y)},this.hasDepthSensing=function(){return m.texture!==null},this.getDepthSensingMesh=function(){return m.getMesh(F)},this.getCameraTexture=function(Y){return f[Y]};let Ee=null;function Le(Y,J){if(d=J.getViewerPose(l||o),g=J,d!==null){let se=d.views;p!==null&&(e.setRenderTargetFramebuffer(v,p.framebuffer),e.setRenderTarget(v));let me=!1;se.length!==F.cameras.length&&(F.cameras.length=0,me=!0);for(let E=0;E<se.length;E++){let ce=se[E],fe=null;if(p!==null)fe=p.getViewport(ce);else{let ge=u.getViewSubImage(h,ce);fe=ge.viewport,E===0&&(e.setRenderTargetTextures(v,ge.colorTexture,ge.depthStencilTexture),e.setRenderTarget(v))}let he=C[E];he===void 0&&(he=new Et,he.layers.enable(E),he.viewport=new et,C[E]=he),he.matrix.fromArray(ce.transform.matrix),he.matrix.decompose(he.position,he.quaternion,he.scale),he.projectionMatrix.fromArray(ce.projectionMatrix),he.projectionMatrixInverse.copy(he.projectionMatrix).invert(),he.viewport.set(fe.x,fe.y,fe.width,fe.height),E===0&&(F.matrix.copy(he.matrix),F.matrix.decompose(F.position,F.quaternion,F.scale)),me===!0&&F.cameras.push(he)}let X=i.enabledFeatures;if(X&&X.includes("depth-sensing")&&i.depthUsage=="gpu-optimized"&&_){u=n.getBinding();let E=u.getDepthInformation(se[0]);E&&E.isValid&&E.texture&&m.init(E,i.renderState)}if(X&&X.includes("camera-access")&&_){e.state.unbindTexture(),u=n.getBinding();for(let E=0;E<se.length;E++){let ce=se[E].camera;if(ce){let fe=f[ce];fe||(fe=new vr,f[ce]=fe);let he=u.getCameraImage(ce);fe.sourceTexture=he}}}}for(let se=0;se<w.length;se++){let me=A[se],X=w[se];me!==null&&X!==void 0&&X.update(me,J,l||o)}Ee&&Ee(Y,J),J.detectedPlanes&&n.dispatchEvent({type:"planesdetected",data:J}),g=null}let Ie=new nh;Ie.setAnimationLoop(Le),this.setAnimationLoop=function(Y){Ee=Y},this.dispose=function(){}}},Ki=new wn,dg=new Ve;function ug(s,e){function t(m,f){m.matrixAutoUpdate===!0&&m.updateMatrix(),f.value.copy(m.matrix)}function n(m,f){f.color.getRGB(m.fogColor.value,qc(s)),f.isFog?(m.fogNear.value=f.near,m.fogFar.value=f.far):f.isFogExp2&&(m.fogDensity.value=f.density)}function i(m,f,T,S,v){f.isMeshBasicMaterial||f.isMeshLambertMaterial?r(m,f):f.isMeshToonMaterial?(r(m,f),u(m,f)):f.isMeshPhongMaterial?(r(m,f),d(m,f)):f.isMeshStandardMaterial?(r(m,f),h(m,f),f.isMeshPhysicalMaterial&&p(m,f,v)):f.isMeshMatcapMaterial?(r(m,f),g(m,f)):f.isMeshDepthMaterial?r(m,f):f.isMeshDistanceMaterial?(r(m,f),_(m,f)):f.isMeshNormalMaterial?r(m,f):f.isLineBasicMaterial?(o(m,f),f.isLineDashedMaterial&&a(m,f)):f.isPointsMaterial?c(m,f,T,S):f.isSpriteMaterial?l(m,f):f.isShadowMaterial?(m.color.value.copy(f.color),m.opacity.value=f.opacity):f.isShaderMaterial&&(f.uniformsNeedUpdate=!1)}function r(m,f){m.opacity.value=f.opacity,f.color&&m.diffuse.value.copy(f.color),f.emissive&&m.emissive.value.copy(f.emissive).multiplyScalar(f.emissiveIntensity),f.map&&(m.map.value=f.map,t(f.map,m.mapTransform)),f.alphaMap&&(m.alphaMap.value=f.alphaMap,t(f.alphaMap,m.alphaMapTransform)),f.bumpMap&&(m.bumpMap.value=f.bumpMap,t(f.bumpMap,m.bumpMapTransform),m.bumpScale.value=f.bumpScale,f.side===Wt&&(m.bumpScale.value*=-1)),f.normalMap&&(m.normalMap.value=f.normalMap,t(f.normalMap,m.normalMapTransform),m.normalScale.value.copy(f.normalScale),f.side===Wt&&m.normalScale.value.negate()),f.displacementMap&&(m.displacementMap.value=f.displacementMap,t(f.displacementMap,m.displacementMapTransform),m.displacementScale.value=f.displacementScale,m.displacementBias.value=f.displacementBias),f.emissiveMap&&(m.emissiveMap.value=f.emissiveMap,t(f.emissiveMap,m.emissiveMapTransform)),f.specularMap&&(m.specularMap.value=f.specularMap,t(f.specularMap,m.specularMapTransform)),f.alphaTest>0&&(m.alphaTest.value=f.alphaTest);let T=e.get(f),S=T.envMap,v=T.envMapRotation;S&&(m.envMap.value=S,Ki.copy(v),Ki.x*=-1,Ki.y*=-1,Ki.z*=-1,S.isCubeTexture&&S.isRenderTargetTexture===!1&&(Ki.y*=-1,Ki.z*=-1),m.envMapRotation.value.setFromMatrix4(dg.makeRotationFromEuler(Ki)),m.flipEnvMap.value=S.isCubeTexture&&S.isRenderTargetTexture===!1?-1:1,m.reflectivity.value=f.reflectivity,m.ior.value=f.ior,m.refractionRatio.value=f.refractionRatio),f.lightMap&&(m.lightMap.value=f.lightMap,m.lightMapIntensity.value=f.lightMapIntensity,t(f.lightMap,m.lightMapTransform)),f.aoMap&&(m.aoMap.value=f.aoMap,m.aoMapIntensity.value=f.aoMapIntensity,t(f.aoMap,m.aoMapTransform))}function o(m,f){m.diffuse.value.copy(f.color),m.opacity.value=f.opacity,f.map&&(m.map.value=f.map,t(f.map,m.mapTransform))}function a(m,f){m.dashSize.value=f.dashSize,m.totalSize.value=f.dashSize+f.gapSize,m.scale.value=f.scale}function c(m,f,T,S){m.diffuse.value.copy(f.color),m.opacity.value=f.opacity,m.size.value=f.size*T,m.scale.value=S*.5,f.map&&(m.map.value=f.map,t(f.map,m.uvTransform)),f.alphaMap&&(m.alphaMap.value=f.alphaMap,t(f.alphaMap,m.alphaMapTransform)),f.alphaTest>0&&(m.alphaTest.value=f.alphaTest)}function l(m,f){m.diffuse.value.copy(f.color),m.opacity.value=f.opacity,m.rotation.value=f.rotation,f.map&&(m.map.value=f.map,t(f.map,m.mapTransform)),f.alphaMap&&(m.alphaMap.value=f.alphaMap,t(f.alphaMap,m.alphaMapTransform)),f.alphaTest>0&&(m.alphaTest.value=f.alphaTest)}function d(m,f){m.specular.value.copy(f.specular),m.shininess.value=Math.max(f.shininess,1e-4)}function u(m,f){f.gradientMap&&(m.gradientMap.value=f.gradientMap)}function h(m,f){m.metalness.value=f.metalness,f.metalnessMap&&(m.metalnessMap.value=f.metalnessMap,t(f.metalnessMap,m.metalnessMapTransform)),m.roughness.value=f.roughness,f.roughnessMap&&(m.roughnessMap.value=f.roughnessMap,t(f.roughnessMap,m.roughnessMapTransform)),f.envMap&&(m.envMapIntensity.value=f.envMapIntensity)}function p(m,f,T){m.ior.value=f.ior,f.sheen>0&&(m.sheenColor.value.copy(f.sheenColor).multiplyScalar(f.sheen),m.sheenRoughness.value=f.sheenRoughness,f.sheenColorMap&&(m.sheenColorMap.value=f.sheenColorMap,t(f.sheenColorMap,m.sheenColorMapTransform)),f.sheenRoughnessMap&&(m.sheenRoughnessMap.value=f.sheenRoughnessMap,t(f.sheenRoughnessMap,m.sheenRoughnessMapTransform))),f.clearcoat>0&&(m.clearcoat.value=f.clearcoat,m.clearcoatRoughness.value=f.clearcoatRoughness,f.clearcoatMap&&(m.clearcoatMap.value=f.clearcoatMap,t(f.clearcoatMap,m.clearcoatMapTransform)),f.clearcoatRoughnessMap&&(m.clearcoatRoughnessMap.value=f.clearcoatRoughnessMap,t(f.clearcoatRoughnessMap,m.clearcoatRoughnessMapTransform)),f.clearcoatNormalMap&&(m.clearcoatNormalMap.value=f.clearcoatNormalMap,t(f.clearcoatNormalMap,m.clearcoatNormalMapTransform),m.clearcoatNormalScale.value.copy(f.clearcoatNormalScale),f.side===Wt&&m.clearcoatNormalScale.value.negate())),f.dispersion>0&&(m.dispersion.value=f.dispersion),f.iridescence>0&&(m.iridescence.value=f.iridescence,m.iridescenceIOR.value=f.iridescenceIOR,m.iridescenceThicknessMinimum.value=f.iridescenceThicknessRange[0],m.iridescenceThicknessMaximum.value=f.iridescenceThicknessRange[1],f.iridescenceMap&&(m.iridescenceMap.value=f.iridescenceMap,t(f.iridescenceMap,m.iridescenceMapTransform)),f.iridescenceThicknessMap&&(m.iridescenceThicknessMap.value=f.iridescenceThicknessMap,t(f.iridescenceThicknessMap,m.iridescenceThicknessMapTransform))),f.transmission>0&&(m.transmission.value=f.transmission,m.transmissionSamplerMap.value=T.texture,m.transmissionSamplerSize.value.set(T.width,T.height),f.transmissionMap&&(m.transmissionMap.value=f.transmissionMap,t(f.transmissionMap,m.transmissionMapTransform)),m.thickness.value=f.thickness,f.thicknessMap&&(m.thicknessMap.value=f.thicknessMap,t(f.thicknessMap,m.thicknessMapTransform)),m.attenuationDistance.value=f.attenuationDistance,m.attenuationColor.value.copy(f.attenuationColor)),f.anisotropy>0&&(m.anisotropyVector.value.set(f.anisotropy*Math.cos(f.anisotropyRotation),f.anisotropy*Math.sin(f.anisotropyRotation)),f.anisotropyMap&&(m.anisotropyMap.value=f.anisotropyMap,t(f.anisotropyMap,m.anisotropyMapTransform))),m.specularIntensity.value=f.specularIntensity,m.specularColor.value.copy(f.specularColor),f.specularColorMap&&(m.specularColorMap.value=f.specularColorMap,t(f.specularColorMap,m.specularColorMapTransform)),f.specularIntensityMap&&(m.specularIntensityMap.value=f.specularIntensityMap,t(f.specularIntensityMap,m.specularIntensityMapTransform))}function g(m,f){f.matcap&&(m.matcap.value=f.matcap)}function _(m,f){let T=e.get(f).light;m.referencePosition.value.setFromMatrixPosition(T.matrixWorld),m.nearDistance.value=T.shadow.camera.near,m.farDistance.value=T.shadow.camera.far}return{refreshFogUniforms:n,refreshMaterialUniforms:i}}function hg(s,e,t,n){let i={},r={},o=[],a=s.getParameter(s.MAX_UNIFORM_BUFFER_BINDINGS);function c(T,S){let v=S.program;n.uniformBlockBinding(T,v)}function l(T,S){let v=i[T.id];v===void 0&&(g(T),v=d(T),i[T.id]=v,T.addEventListener("dispose",m));let w=S.program;n.updateUBOMapping(T,w);let A=e.render.frame;r[T.id]!==A&&(h(T),r[T.id]=A)}function d(T){let S=u();T.__bindingPointIndex=S;let v=s.createBuffer(),w=T.__size,A=T.usage;return s.bindBuffer(s.UNIFORM_BUFFER,v),s.bufferData(s.UNIFORM_BUFFER,w,A),s.bindBuffer(s.UNIFORM_BUFFER,null),s.bindBufferBase(s.UNIFORM_BUFFER,S,v),v}function u(){for(let T=0;T<a;T++)if(o.indexOf(T)===-1)return o.push(T),T;return console.error("THREE.WebGLRenderer: Maximum number of simultaneously usable uniforms groups reached."),0}function h(T){let S=i[T.id],v=T.uniforms,w=T.__cache;s.bindBuffer(s.UNIFORM_BUFFER,S);for(let A=0,L=v.length;A<L;A++){let D=Array.isArray(v[A])?v[A]:[v[A]];for(let y=0,b=D.length;y<b;y++){let C=D[y];if(p(C,A,y,w)===!0){let F=C.__offset,H=Array.isArray(C.value)?C.value:[C.value],V=0;for(let P=0;P<H.length;P++){let N=H[P],G=_(N);typeof N=="number"||typeof N=="boolean"?(C.__data[0]=N,s.bufferSubData(s.UNIFORM_BUFFER,F+V,C.__data)):N.isMatrix3?(C.__data[0]=N.elements[0],C.__data[1]=N.elements[1],C.__data[2]=N.elements[2],C.__data[3]=0,C.__data[4]=N.elements[3],C.__data[5]=N.elements[4],C.__data[6]=N.elements[5],C.__data[7]=0,C.__data[8]=N.elements[6],C.__data[9]=N.elements[7],C.__data[10]=N.elements[8],C.__data[11]=0):(N.toArray(C.__data,V),V+=G.storage/Float32Array.BYTES_PER_ELEMENT)}s.bufferSubData(s.UNIFORM_BUFFER,F,C.__data)}}}s.bindBuffer(s.UNIFORM_BUFFER,null)}function p(T,S,v,w){let A=T.value,L=S+"_"+v;if(w[L]===void 0)return typeof A=="number"||typeof A=="boolean"?w[L]=A:w[L]=A.clone(),!0;{let D=w[L];if(typeof A=="number"||typeof A=="boolean"){if(D!==A)return w[L]=A,!0}else if(D.equals(A)===!1)return D.copy(A),!0}return!1}function g(T){let S=T.uniforms,v=0,w=16;for(let L=0,D=S.length;L<D;L++){let y=Array.isArray(S[L])?S[L]:[S[L]];for(let b=0,C=y.length;b<C;b++){let F=y[b],H=Array.isArray(F.value)?F.value:[F.value];for(let V=0,P=H.length;V<P;V++){let N=H[V],G=_(N),z=v%w,K=z%G.boundary,te=z+K;v+=K,te!==0&&w-te<G.storage&&(v+=w-te),F.__data=new Float32Array(G.storage/Float32Array.BYTES_PER_ELEMENT),F.__offset=v,v+=G.storage}}}let A=v%w;return A>0&&(v+=w-A),T.__size=v,T.__cache={},this}function _(T){let S={boundary:0,storage:0};return typeof T=="number"||typeof T=="boolean"?(S.boundary=4,S.storage=4):T.isVector2?(S.boundary=8,S.storage=8):T.isVector3||T.isColor?(S.boundary=16,S.storage=12):T.isVector4?(S.boundary=16,S.storage=16):T.isMatrix3?(S.boundary=48,S.storage=48):T.isMatrix4?(S.boundary=64,S.storage=64):T.isTexture?console.warn("THREE.WebGLRenderer: Texture samplers can not be part of an uniforms group."):console.warn("THREE.WebGLRenderer: Unsupported uniform value type.",T),S}function m(T){let S=T.target;S.removeEventListener("dispose",m);let v=o.indexOf(S.__bindingPointIndex);o.splice(v,1),s.deleteBuffer(i[S.id]),delete i[S.id],delete r[S.id]}function f(){for(let T in i)s.deleteBuffer(i[T]);o=[],i={},r={}}return{bind:c,update:l,dispose:f}}var Na=class{constructor(e={}){let{canvas:t=Au(),context:n=null,depth:i=!0,stencil:r=!1,alpha:o=!1,antialias:a=!1,premultipliedAlpha:c=!0,preserveDrawingBuffer:l=!1,powerPreference:d="default",failIfMajorPerformanceCaveat:u=!1,reversedDepthBuffer:h=!1}=e;this.isWebGLRenderer=!0;let p;if(n!==null){if(typeof WebGLRenderingContext<"u"&&n instanceof WebGLRenderingContext)throw new Error("THREE.WebGLRenderer: WebGL 1 is not supported since r163.");p=n.getContextAttributes().alpha}else p=o;let g=new Uint32Array(4),_=new Int32Array(4),m=null,f=null,T=[],S=[];this.domElement=t,this.debug={checkShaderErrors:!0,onShaderError:null},this.autoClear=!0,this.autoClearColor=!0,this.autoClearDepth=!0,this.autoClearStencil=!0,this.sortObjects=!0,this.clippingPlanes=[],this.localClippingEnabled=!1,this.toneMapping=ii,this.toneMappingExposure=1,this.transmissionResolutionScale=1;let v=this,w=!1;this._outputColorSpace=Mt;let A=0,L=0,D=null,y=-1,b=null,C=new et,F=new et,H=null,V=new Be(0),P=0,N=t.width,G=t.height,z=1,K=null,te=null,ue=new et(0,0,N,G),ve=new et(0,0,N,G),Ee=!1,Le=new Rs,Ie=!1,Y=!1,J=new Ve,se=new I,me=new et,X={background:null,fog:null,environment:null,overrideMaterial:null,isScene:!0},Q=!1;function Ae(){return D===null?z:1}let E=n;function ce(M,O){return t.getContext(M,O)}try{let M={alpha:!0,depth:i,stencil:r,antialias:a,premultipliedAlpha:c,preserveDrawingBuffer:l,powerPreference:d,failIfMajorPerformanceCaveat:u};if("setAttribute"in t&&t.setAttribute("data-engine",`three.js r${"180"}`),t.addEventListener("webglcontextlost",de,!1),t.addEventListener("webglcontextrestored",Me,!1),t.addEventListener("webglcontextcreationerror",ne,!1),E===null){let O="webgl2";if(E=ce(O,M),E===null)throw ce(O)?new Error("Error creating WebGL context with your selected attributes."):new Error("Error creating WebGL context.")}}catch(M){throw console.error("THREE.WebGLRenderer: "+M.message),M}let fe,he,ge,Ne,le,ze,rt,tt,R,x,k,Z,ee,q,we,ae,Re,Ce,re,ye,ke,Pe,_e,We;function U(){fe=new P0(E),fe.init(),Pe=new ag(E,fe),he=new S0(E,fe,e,Pe),ge=new rg(E,fe),he.reversedDepthBuffer&&h&&ge.buffers.depth.setReversed(!0),Ne=new D0(E),le=new X1,ze=new og(E,fe,ge,le,he,Pe,Ne),rt=new T0(v),tt=new C0(v),R=new zf(E),_e=new b0(E,R),x=new I0(E,R,Ne,_e),k=new U0(E,x,R,Ne),re=new N0(E,he,ze),ae=new E0(le),Z=new W1(v,rt,tt,fe,he,_e,ae),ee=new ug(v,le),q=new Y1,we=new eg(fe),Ce=new v0(v,rt,tt,ge,k,p,c),Re=new ig(v,k,he),We=new hg(E,Ne,he,ge),ye=new M0(E,fe,Ne),ke=new L0(E,fe,Ne),Ne.programs=Z.programs,v.capabilities=he,v.extensions=fe,v.properties=le,v.renderLists=q,v.shadowMap=Re,v.state=ge,v.info=Ne}U();let oe=new dl(v,E);this.xr=oe,this.getContext=function(){return E},this.getContextAttributes=function(){return E.getContextAttributes()},this.forceContextLoss=function(){let M=fe.get("WEBGL_lose_context");M&&M.loseContext()},this.forceContextRestore=function(){let M=fe.get("WEBGL_lose_context");M&&M.restoreContext()},this.getPixelRatio=function(){return z},this.setPixelRatio=function(M){M!==void 0&&(z=M,this.setSize(N,G,!1))},this.getSize=function(M){return M.set(N,G)},this.setSize=function(M,O,j=!0){if(oe.isPresenting){console.warn("THREE.WebGLRenderer: Can't change size while VR device is presenting.");return}N=M,G=O,t.width=Math.floor(M*z),t.height=Math.floor(O*z),j===!0&&(t.style.width=M+"px",t.style.height=O+"px"),this.setViewport(0,0,M,O)},this.getDrawingBufferSize=function(M){return M.set(N*z,G*z).floor()},this.setDrawingBufferSize=function(M,O,j){N=M,G=O,z=j,t.width=Math.floor(M*j),t.height=Math.floor(O*j),this.setViewport(0,0,M,O)},this.getCurrentViewport=function(M){return M.copy(C)},this.getViewport=function(M){return M.copy(ue)},this.setViewport=function(M,O,j,W){M.isVector4?ue.set(M.x,M.y,M.z,M.w):ue.set(M,O,j,W),ge.viewport(C.copy(ue).multiplyScalar(z).round())},this.getScissor=function(M){return M.copy(ve)},this.setScissor=function(M,O,j,W){M.isVector4?ve.set(M.x,M.y,M.z,M.w):ve.set(M,O,j,W),ge.scissor(F.copy(ve).multiplyScalar(z).round())},this.getScissorTest=function(){return Ee},this.setScissorTest=function(M){ge.setScissorTest(Ee=M)},this.setOpaqueSort=function(M){K=M},this.setTransparentSort=function(M){te=M},this.getClearColor=function(M){return M.copy(Ce.getClearColor())},this.setClearColor=function(){Ce.setClearColor(...arguments)},this.getClearAlpha=function(){return Ce.getClearAlpha()},this.setClearAlpha=function(){Ce.setClearAlpha(...arguments)},this.clear=function(M=!0,O=!0,j=!0){let W=0;if(M){let B=!1;if(D!==null){let ie=D.texture.format;B=ie===Qo||ie===$o||ie===Jo}if(B){let ie=D.texture.type,xe=ie===Cn||ie===vi||ie===Us||ie===Os||ie===Yo||ie===Zo,Se=Ce.getClearColor(),be=Ce.getClearAlpha(),Oe=Se.r,He=Se.g,De=Se.b;xe?(g[0]=Oe,g[1]=He,g[2]=De,g[3]=be,E.clearBufferuiv(E.COLOR,0,g)):(_[0]=Oe,_[1]=He,_[2]=De,_[3]=be,E.clearBufferiv(E.COLOR,0,_))}else W|=E.COLOR_BUFFER_BIT}O&&(W|=E.DEPTH_BUFFER_BIT),j&&(W|=E.STENCIL_BUFFER_BIT,this.state.buffers.stencil.setMask(4294967295)),E.clear(W)},this.clearColor=function(){this.clear(!0,!1,!1)},this.clearDepth=function(){this.clear(!1,!0,!1)},this.clearStencil=function(){this.clear(!1,!1,!0)},this.dispose=function(){t.removeEventListener("webglcontextlost",de,!1),t.removeEventListener("webglcontextrestored",Me,!1),t.removeEventListener("webglcontextcreationerror",ne,!1),Ce.dispose(),q.dispose(),we.dispose(),le.dispose(),rt.dispose(),tt.dispose(),k.dispose(),_e.dispose(),We.dispose(),Z.dispose(),oe.dispose(),oe.removeEventListener("sessionstart",Ln),oe.removeEventListener("sessionend",Jl),Ei.stop()};function de(M){M.preventDefault(),console.log("THREE.WebGLRenderer: Context Lost."),w=!0}function Me(){console.log("THREE.WebGLRenderer: Context Restored."),w=!1;let M=Ne.autoReset,O=Re.enabled,j=Re.autoUpdate,W=Re.needsUpdate,B=Re.type;U(),Ne.autoReset=M,Re.enabled=O,Re.autoUpdate=j,Re.needsUpdate=W,Re.type=B}function ne(M){console.error("THREE.WebGLRenderer: A WebGL context could not be created. Reason: ",M.statusMessage)}function $(M){let O=M.target;O.removeEventListener("dispose",$),Te(O)}function Te(M){Ge(M),le.remove(M)}function Ge(M){let O=le.get(M).programs;O!==void 0&&(O.forEach(function(j){Z.releaseProgram(j)}),M.isShaderMaterial&&Z.releaseShaderCache(M))}this.renderBufferDirect=function(M,O,j,W,B,ie){O===null&&(O=X);let xe=B.isMesh&&B.matrixWorld.determinant()<0,Se=Ih(M,O,j,W,B);ge.setMaterial(W,xe);let be=j.index,Oe=1;if(W.wireframe===!0){if(be=x.getWireframeAttribute(j),be===void 0)return;Oe=2}let He=j.drawRange,De=j.attributes.position,Je=He.start*Oe,ot=(He.start+He.count)*Oe;ie!==null&&(Je=Math.max(Je,ie.start*Oe),ot=Math.min(ot,(ie.start+ie.count)*Oe)),be!==null?(Je=Math.max(Je,0),ot=Math.min(ot,be.count)):De!=null&&(Je=Math.max(Je,0),ot=Math.min(ot,De.count));let vt=ot-Je;if(vt<0||vt===1/0)return;_e.setup(B,W,Se,j,be);let ft,dt=ye;if(be!==null&&(ft=R.get(be),dt=ke,dt.setIndex(ft)),B.isMesh)W.wireframe===!0?(ge.setLineWidth(W.wireframeLinewidth*Ae()),dt.setMode(E.LINES)):dt.setMode(E.TRIANGLES);else if(B.isLine){let Ue=W.linewidth;Ue===void 0&&(Ue=1),ge.setLineWidth(Ue*Ae()),B.isLineSegments?dt.setMode(E.LINES):B.isLineLoop?dt.setMode(E.LINE_LOOP):dt.setMode(E.LINE_STRIP)}else B.isPoints?dt.setMode(E.POINTS):B.isSprite&&dt.setMode(E.TRIANGLES);if(B.isBatchedMesh)if(B._multiDrawInstances!==null)Ms("THREE.WebGLRenderer: renderMultiDrawInstances has been deprecated and will be removed in r184. Append to renderMultiDraw arguments and use indirection."),dt.renderMultiDrawInstances(B._multiDrawStarts,B._multiDrawCounts,B._multiDrawCount,B._multiDrawInstances);else if(fe.get("WEBGL_multi_draw"))dt.renderMultiDraw(B._multiDrawStarts,B._multiDrawCounts,B._multiDrawCount);else{let Ue=B._multiDrawStarts,_t=B._multiDrawCounts,Qe=B._multiDrawCount,tn=be?R.get(be).bytesPerElement:1,is=le.get(W).currentProgram.getUniforms();for(let nn=0;nn<Qe;nn++)is.setValue(E,"_gl_DrawID",nn),dt.render(Ue[nn]/tn,_t[nn])}else if(B.isInstancedMesh)dt.renderInstances(Je,vt,B.count);else if(j.isInstancedBufferGeometry){let Ue=j._maxInstanceCount!==void 0?j._maxInstanceCount:1/0,_t=Math.min(j.instanceCount,Ue);dt.renderInstances(Je,vt,_t)}else dt.render(Je,vt)};function ht(M,O,j){M.transparent===!0&&M.side===mn&&M.forceSinglePass===!1?(M.side=Wt,M.needsUpdate=!0,Gr(M,O,j),M.side=En,M.needsUpdate=!0,Gr(M,O,j),M.side=mn):Gr(M,O,j)}this.compile=function(M,O,j=null){j===null&&(j=M),f=we.get(j),f.init(O),S.push(f),j.traverseVisible(function(B){B.isLight&&B.layers.test(O.layers)&&(f.pushLight(B),B.castShadow&&f.pushShadow(B))}),M!==j&&M.traverseVisible(function(B){B.isLight&&B.layers.test(O.layers)&&(f.pushLight(B),B.castShadow&&f.pushShadow(B))}),f.setupLights();let W=new Set;return M.traverse(function(B){if(!(B.isMesh||B.isPoints||B.isLine||B.isSprite))return;let ie=B.material;if(ie)if(Array.isArray(ie))for(let xe=0;xe<ie.length;xe++){let Se=ie[xe];ht(Se,j,B),W.add(Se)}else ht(ie,j,B),W.add(ie)}),f=S.pop(),W},this.compileAsync=function(M,O,j=null){let W=this.compile(M,O,j);return new Promise(B=>{function ie(){if(W.forEach(function(xe){le.get(xe).currentProgram.isReady()&&W.delete(xe)}),W.size===0){B(M);return}setTimeout(ie,10)}fe.get("KHR_parallel_shader_compile")!==null?ie():setTimeout(ie,10)})};let nt=null;function Vn(M){nt&&nt(M)}function Ln(){Ei.stop()}function Jl(){Ei.start()}let Ei=new nh;Ei.setAnimationLoop(Vn),typeof self<"u"&&Ei.setContext(self),this.setAnimationLoop=function(M){nt=M,oe.setAnimationLoop(M),M===null?Ei.stop():Ei.start()},oe.addEventListener("sessionstart",Ln),oe.addEventListener("sessionend",Jl),this.render=function(M,O){if(O!==void 0&&O.isCamera!==!0){console.error("THREE.WebGLRenderer.render: camera is not an instance of THREE.Camera.");return}if(w===!0)return;if(M.matrixWorldAutoUpdate===!0&&M.updateMatrixWorld(),O.parent===null&&O.matrixWorldAutoUpdate===!0&&O.updateMatrixWorld(),oe.enabled===!0&&oe.isPresenting===!0&&(oe.cameraAutoUpdate===!0&&oe.updateCamera(O),O=oe.getCamera()),M.isScene===!0&&M.onBeforeRender(v,M,O,D),f=we.get(M,S.length),f.init(O),S.push(f),J.multiplyMatrices(O.projectionMatrix,O.matrixWorldInverse),Le.setFromProjectionMatrix(J,Mn,O.reversedDepth),Y=this.localClippingEnabled,Ie=ae.init(this.clippingPlanes,Y),m=q.get(M,T.length),m.init(),T.push(m),oe.enabled===!0&&oe.isPresenting===!0){let ie=v.xr.getDepthSensingMesh();ie!==null&&Wa(ie,O,-1/0,v.sortObjects)}Wa(M,O,0,v.sortObjects),m.finish(),v.sortObjects===!0&&m.sort(K,te),Q=oe.enabled===!1||oe.isPresenting===!1||oe.hasDepthSensing()===!1,Q&&Ce.addToRenderList(m,M),this.info.render.frame++,Ie===!0&&ae.beginShadows();let j=f.state.shadowsArray;Re.render(j,M,O),Ie===!0&&ae.endShadows(),this.info.autoReset===!0&&this.info.reset();let W=m.opaque,B=m.transmissive;if(f.setupLights(),O.isArrayCamera){let ie=O.cameras;if(B.length>0)for(let xe=0,Se=ie.length;xe<Se;xe++){let be=ie[xe];Ql(W,B,M,be)}Q&&Ce.render(M);for(let xe=0,Se=ie.length;xe<Se;xe++){let be=ie[xe];$l(m,M,be,be.viewport)}}else B.length>0&&Ql(W,B,M,O),Q&&Ce.render(M),$l(m,M,O);D!==null&&L===0&&(ze.updateMultisampleRenderTarget(D),ze.updateRenderTargetMipmap(D)),M.isScene===!0&&M.onAfterRender(v,M,O),_e.resetDefaultState(),y=-1,b=null,S.pop(),S.length>0?(f=S[S.length-1],Ie===!0&&ae.setGlobalState(v.clippingPlanes,f.state.camera)):f=null,T.pop(),T.length>0?m=T[T.length-1]:m=null};function Wa(M,O,j,W){if(M.visible===!1)return;if(M.layers.test(O.layers)){if(M.isGroup)j=M.renderOrder;else if(M.isLOD)M.autoUpdate===!0&&M.update(O);else if(M.isLight)f.pushLight(M),M.castShadow&&f.pushShadow(M);else if(M.isSprite){if(!M.frustumCulled||Le.intersectsSprite(M)){W&&me.setFromMatrixPosition(M.matrixWorld).applyMatrix4(J);let xe=k.update(M),Se=M.material;Se.visible&&m.push(M,xe,Se,j,me.z,null)}}else if((M.isMesh||M.isLine||M.isPoints)&&(!M.frustumCulled||Le.intersectsObject(M))){let xe=k.update(M),Se=M.material;if(W&&(M.boundingSphere!==void 0?(M.boundingSphere===null&&M.computeBoundingSphere(),me.copy(M.boundingSphere.center)):(xe.boundingSphere===null&&xe.computeBoundingSphere(),me.copy(xe.boundingSphere.center)),me.applyMatrix4(M.matrixWorld).applyMatrix4(J)),Array.isArray(Se)){let be=xe.groups;for(let Oe=0,He=be.length;Oe<He;Oe++){let De=be[Oe],Je=Se[De.materialIndex];Je&&Je.visible&&m.push(M,xe,Je,j,me.z,De)}}else Se.visible&&m.push(M,xe,Se,j,me.z,null)}}let ie=M.children;for(let xe=0,Se=ie.length;xe<Se;xe++)Wa(ie[xe],O,j,W)}function $l(M,O,j,W){let B=M.opaque,ie=M.transmissive,xe=M.transparent;f.setupLightsView(j),Ie===!0&&ae.setGlobalState(v.clippingPlanes,j),W&&ge.viewport(C.copy(W)),B.length>0&&Vr(B,O,j),ie.length>0&&Vr(ie,O,j),xe.length>0&&Vr(xe,O,j),ge.buffers.depth.setTest(!0),ge.buffers.depth.setMask(!0),ge.buffers.color.setMask(!0),ge.setPolygonOffset(!1)}function Ql(M,O,j,W){if((j.isScene===!0?j.overrideMaterial:null)!==null)return;f.state.transmissionRenderTarget[W.id]===void 0&&(f.state.transmissionRenderTarget[W.id]=new Un(1,1,{generateMipmaps:!0,type:fe.has("EXT_color_buffer_half_float")||fe.has("EXT_color_buffer_float")?Fs:Cn,minFilter:Rn,samples:4,stencilBuffer:r,resolveDepthBuffer:!1,resolveStencilBuffer:!1,colorSpace:$e.workingColorSpace}));let ie=f.state.transmissionRenderTarget[W.id],xe=W.viewport||C;ie.setSize(xe.z*v.transmissionResolutionScale,xe.w*v.transmissionResolutionScale);let Se=v.getRenderTarget(),be=v.getActiveCubeFace(),Oe=v.getActiveMipmapLevel();v.setRenderTarget(ie),v.getClearColor(V),P=v.getClearAlpha(),P<1&&v.setClearColor(16777215,.5),v.clear(),Q&&Ce.render(j);let He=v.toneMapping;v.toneMapping=ii;let De=W.viewport;if(W.viewport!==void 0&&(W.viewport=void 0),f.setupLightsView(W),Ie===!0&&ae.setGlobalState(v.clippingPlanes,W),Vr(M,j,W),ze.updateMultisampleRenderTarget(ie),ze.updateRenderTargetMipmap(ie),fe.has("WEBGL_multisampled_render_to_texture")===!1){let Je=!1;for(let ot=0,vt=O.length;ot<vt;ot++){let ft=O[ot],dt=ft.object,Ue=ft.geometry,_t=ft.material,Qe=ft.group;if(_t.side===mn&&dt.layers.test(W.layers)){let tn=_t.side;_t.side=Wt,_t.needsUpdate=!0,ed(dt,j,W,Ue,_t,Qe),_t.side=tn,_t.needsUpdate=!0,Je=!0}}Je===!0&&(ze.updateMultisampleRenderTarget(ie),ze.updateRenderTargetMipmap(ie))}v.setRenderTarget(Se,be,Oe),v.setClearColor(V,P),De!==void 0&&(W.viewport=De),v.toneMapping=He}function Vr(M,O,j){let W=O.isScene===!0?O.overrideMaterial:null;for(let B=0,ie=M.length;B<ie;B++){let xe=M[B],Se=xe.object,be=xe.geometry,Oe=xe.group,He=xe.material;He.allowOverride===!0&&W!==null&&(He=W),Se.layers.test(j.layers)&&ed(Se,O,j,be,He,Oe)}}function ed(M,O,j,W,B,ie){M.onBeforeRender(v,O,j,W,B,ie),M.modelViewMatrix.multiplyMatrices(j.matrixWorldInverse,M.matrixWorld),M.normalMatrix.getNormalMatrix(M.modelViewMatrix),B.onBeforeRender(v,O,j,W,M,ie),B.transparent===!0&&B.side===mn&&B.forceSinglePass===!1?(B.side=Wt,B.needsUpdate=!0,v.renderBufferDirect(j,O,W,B,M,ie),B.side=En,B.needsUpdate=!0,v.renderBufferDirect(j,O,W,B,M,ie),B.side=mn):v.renderBufferDirect(j,O,W,B,M,ie),M.onAfterRender(v,O,j,W,B,ie)}function Gr(M,O,j){O.isScene!==!0&&(O=X);let W=le.get(M),B=f.state.lights,ie=f.state.shadowsArray,xe=B.state.version,Se=Z.getParameters(M,B.state,ie,O,j),be=Z.getProgramCacheKey(Se),Oe=W.programs;W.environment=M.isMeshStandardMaterial?O.environment:null,W.fog=O.fog,W.envMap=(M.isMeshStandardMaterial?tt:rt).get(M.envMap||W.environment),W.envMapRotation=W.environment!==null&&M.envMap===null?O.environmentRotation:M.envMapRotation,Oe===void 0&&(M.addEventListener("dispose",$),Oe=new Map,W.programs=Oe);let He=Oe.get(be);if(He!==void 0){if(W.currentProgram===He&&W.lightsStateVersion===xe)return nd(M,Se),He}else Se.uniforms=Z.getUniforms(M),M.onBeforeCompile(Se,v),He=Z.acquireProgram(Se,be),Oe.set(be,He),W.uniforms=Se.uniforms;let De=W.uniforms;return(!M.isShaderMaterial&&!M.isRawShaderMaterial||M.clipping===!0)&&(De.clippingPlanes=ae.uniform),nd(M,Se),W.needsLights=Dh(M),W.lightsStateVersion=xe,W.needsLights&&(De.ambientLightColor.value=B.state.ambient,De.lightProbe.value=B.state.probe,De.directionalLights.value=B.state.directional,De.directionalLightShadows.value=B.state.directionalShadow,De.spotLights.value=B.state.spot,De.spotLightShadows.value=B.state.spotShadow,De.rectAreaLights.value=B.state.rectArea,De.ltc_1.value=B.state.rectAreaLTC1,De.ltc_2.value=B.state.rectAreaLTC2,De.pointLights.value=B.state.point,De.pointLightShadows.value=B.state.pointShadow,De.hemisphereLights.value=B.state.hemi,De.directionalShadowMap.value=B.state.directionalShadowMap,De.directionalShadowMatrix.value=B.state.directionalShadowMatrix,De.spotShadowMap.value=B.state.spotShadowMap,De.spotLightMatrix.value=B.state.spotLightMatrix,De.spotLightMap.value=B.state.spotLightMap,De.pointShadowMap.value=B.state.pointShadowMap,De.pointShadowMatrix.value=B.state.pointShadowMatrix),W.currentProgram=He,W.uniformsList=null,He}function td(M){if(M.uniformsList===null){let O=M.currentProgram.getUniforms();M.uniformsList=Vs.seqWithValue(O.seq,M.uniforms)}return M.uniformsList}function nd(M,O){let j=le.get(M);j.outputColorSpace=O.outputColorSpace,j.batching=O.batching,j.batchingColor=O.batchingColor,j.instancing=O.instancing,j.instancingColor=O.instancingColor,j.instancingMorph=O.instancingMorph,j.skinning=O.skinning,j.morphTargets=O.morphTargets,j.morphNormals=O.morphNormals,j.morphColors=O.morphColors,j.morphTargetsCount=O.morphTargetsCount,j.numClippingPlanes=O.numClippingPlanes,j.numIntersection=O.numClipIntersection,j.vertexAlphas=O.vertexAlphas,j.vertexTangents=O.vertexTangents,j.toneMapping=O.toneMapping}function Ih(M,O,j,W,B){O.isScene!==!0&&(O=X),ze.resetTextureUnits();let ie=O.fog,xe=W.isMeshStandardMaterial?O.environment:null,Se=D===null?v.outputColorSpace:D.isXRRenderTarget===!0?D.texture.colorSpace:Dt,be=(W.isMeshStandardMaterial?tt:rt).get(W.envMap||xe),Oe=W.vertexColors===!0&&!!j.attributes.color&&j.attributes.color.itemSize===4,He=!!j.attributes.tangent&&(!!W.normalMap||W.anisotropy>0),De=!!j.morphAttributes.position,Je=!!j.morphAttributes.normal,ot=!!j.morphAttributes.color,vt=ii;W.toneMapped&&(D===null||D.isXRRenderTarget===!0)&&(vt=v.toneMapping);let ft=j.morphAttributes.position||j.morphAttributes.normal||j.morphAttributes.color,dt=ft!==void 0?ft.length:0,Ue=le.get(W),_t=f.state.lights;if(Ie===!0&&(Y===!0||M!==b)){let kt=M===b&&W.id===y;ae.setState(W,M,kt)}let Qe=!1;W.version===Ue.__version?(Ue.needsLights&&Ue.lightsStateVersion!==_t.state.version||Ue.outputColorSpace!==Se||B.isBatchedMesh&&Ue.batching===!1||!B.isBatchedMesh&&Ue.batching===!0||B.isBatchedMesh&&Ue.batchingColor===!0&&B.colorTexture===null||B.isBatchedMesh&&Ue.batchingColor===!1&&B.colorTexture!==null||B.isInstancedMesh&&Ue.instancing===!1||!B.isInstancedMesh&&Ue.instancing===!0||B.isSkinnedMesh&&Ue.skinning===!1||!B.isSkinnedMesh&&Ue.skinning===!0||B.isInstancedMesh&&Ue.instancingColor===!0&&B.instanceColor===null||B.isInstancedMesh&&Ue.instancingColor===!1&&B.instanceColor!==null||B.isInstancedMesh&&Ue.instancingMorph===!0&&B.morphTexture===null||B.isInstancedMesh&&Ue.instancingMorph===!1&&B.morphTexture!==null||Ue.envMap!==be||W.fog===!0&&Ue.fog!==ie||Ue.numClippingPlanes!==void 0&&(Ue.numClippingPlanes!==ae.numPlanes||Ue.numIntersection!==ae.numIntersection)||Ue.vertexAlphas!==Oe||Ue.vertexTangents!==He||Ue.morphTargets!==De||Ue.morphNormals!==Je||Ue.morphColors!==ot||Ue.toneMapping!==vt||Ue.morphTargetsCount!==dt)&&(Qe=!0):(Qe=!0,Ue.__version=W.version);let tn=Ue.currentProgram;Qe===!0&&(tn=Gr(W,O,B));let is=!1,nn=!1,qs=!1,xt=tn.getUniforms(),ln=Ue.uniforms;if(ge.useProgram(tn.program)&&(is=!0,nn=!0,qs=!0),W.id!==y&&(y=W.id,nn=!0),is||b!==M){ge.buffers.depth.getReversed()&&M.reversedDepth!==!0&&(M._reversedDepth=!0,M.updateProjectionMatrix()),xt.setValue(E,"projectionMatrix",M.projectionMatrix),xt.setValue(E,"viewMatrix",M.matrixWorldInverse);let Xt=xt.map.cameraPosition;Xt!==void 0&&Xt.setValue(E,se.setFromMatrixPosition(M.matrixWorld)),he.logarithmicDepthBuffer&&xt.setValue(E,"logDepthBufFC",2/(Math.log(M.far+1)/Math.LN2)),(W.isMeshPhongMaterial||W.isMeshToonMaterial||W.isMeshLambertMaterial||W.isMeshBasicMaterial||W.isMeshStandardMaterial||W.isShaderMaterial)&&xt.setValue(E,"isOrthographic",M.isOrthographicCamera===!0),b!==M&&(b=M,nn=!0,qs=!0)}if(B.isSkinnedMesh){xt.setOptional(E,B,"bindMatrix"),xt.setOptional(E,B,"bindMatrixInverse");let kt=B.skeleton;kt&&(kt.boneTexture===null&&kt.computeBoneTexture(),xt.setValue(E,"boneTexture",kt.boneTexture,ze))}B.isBatchedMesh&&(xt.setOptional(E,B,"batchingTexture"),xt.setValue(E,"batchingTexture",B._matricesTexture,ze),xt.setOptional(E,B,"batchingIdTexture"),xt.setValue(E,"batchingIdTexture",B._indirectTexture,ze),xt.setOptional(E,B,"batchingColorTexture"),B._colorsTexture!==null&&xt.setValue(E,"batchingColorTexture",B._colorsTexture,ze));let dn=j.morphAttributes;if((dn.position!==void 0||dn.normal!==void 0||dn.color!==void 0)&&re.update(B,j,tn),(nn||Ue.receiveShadow!==B.receiveShadow)&&(Ue.receiveShadow=B.receiveShadow,xt.setValue(E,"receiveShadow",B.receiveShadow)),W.isMeshGouraudMaterial&&W.envMap!==null&&(ln.envMap.value=be,ln.flipEnvMap.value=be.isCubeTexture&&be.isRenderTargetTexture===!1?-1:1),W.isMeshStandardMaterial&&W.envMap===null&&O.environment!==null&&(ln.envMapIntensity.value=O.environmentIntensity),nn&&(xt.setValue(E,"toneMappingExposure",v.toneMappingExposure),Ue.needsLights&&Lh(ln,qs),ie&&W.fog===!0&&ee.refreshFogUniforms(ln,ie),ee.refreshMaterialUniforms(ln,W,z,G,f.state.transmissionRenderTarget[M.id]),Vs.upload(E,td(Ue),ln,ze)),W.isShaderMaterial&&W.uniformsNeedUpdate===!0&&(Vs.upload(E,td(Ue),ln,ze),W.uniformsNeedUpdate=!1),W.isSpriteMaterial&&xt.setValue(E,"center",B.center),xt.setValue(E,"modelViewMatrix",B.modelViewMatrix),xt.setValue(E,"normalMatrix",B.normalMatrix),xt.setValue(E,"modelMatrix",B.matrixWorld),W.isShaderMaterial||W.isRawShaderMaterial){let kt=W.uniformsGroups;for(let Xt=0,Xa=kt.length;Xt<Xa;Xt++){let Ti=kt[Xt];We.update(Ti,tn),We.bind(Ti,tn)}}return tn}function Lh(M,O){M.ambientLightColor.needsUpdate=O,M.lightProbe.needsUpdate=O,M.directionalLights.needsUpdate=O,M.directionalLightShadows.needsUpdate=O,M.pointLights.needsUpdate=O,M.pointLightShadows.needsUpdate=O,M.spotLights.needsUpdate=O,M.spotLightShadows.needsUpdate=O,M.rectAreaLights.needsUpdate=O,M.hemisphereLights.needsUpdate=O}function Dh(M){return M.isMeshLambertMaterial||M.isMeshToonMaterial||M.isMeshPhongMaterial||M.isMeshStandardMaterial||M.isShadowMaterial||M.isShaderMaterial&&M.lights===!0}this.getActiveCubeFace=function(){return A},this.getActiveMipmapLevel=function(){return L},this.getRenderTarget=function(){return D},this.setRenderTargetTextures=function(M,O,j){let W=le.get(M);W.__autoAllocateDepthBuffer=M.resolveDepthBuffer===!1,W.__autoAllocateDepthBuffer===!1&&(W.__useRenderToTexture=!1),le.get(M.texture).__webglTexture=O,le.get(M.depthTexture).__webglTexture=W.__autoAllocateDepthBuffer?void 0:j,W.__hasExternalTextures=!0},this.setRenderTargetFramebuffer=function(M,O){let j=le.get(M);j.__webglFramebuffer=O,j.__useDefaultFramebuffer=O===void 0};let Nh=E.createFramebuffer();this.setRenderTarget=function(M,O=0,j=0){D=M,A=O,L=j;let W=!0,B=null,ie=!1,xe=!1;if(M){let be=le.get(M);if(be.__useDefaultFramebuffer!==void 0)ge.bindFramebuffer(E.FRAMEBUFFER,null),W=!1;else if(be.__webglFramebuffer===void 0)ze.setupRenderTarget(M);else if(be.__hasExternalTextures)ze.rebindTextures(M,le.get(M.texture).__webglTexture,le.get(M.depthTexture).__webglTexture);else if(M.depthBuffer){let De=M.depthTexture;if(be.__boundDepthTexture!==De){if(De!==null&&le.has(De)&&(M.width!==De.image.width||M.height!==De.image.height))throw new Error("WebGLRenderTarget: Attached DepthTexture is initialized to the incorrect size.");ze.setupDepthRenderbuffer(M)}}let Oe=M.texture;(Oe.isData3DTexture||Oe.isDataArrayTexture||Oe.isCompressedArrayTexture)&&(xe=!0);let He=le.get(M).__webglFramebuffer;M.isWebGLCubeRenderTarget?(Array.isArray(He[O])?B=He[O][j]:B=He[O],ie=!0):M.samples>0&&ze.useMultisampledRTT(M)===!1?B=le.get(M).__webglMultisampledFramebuffer:Array.isArray(He)?B=He[j]:B=He,C.copy(M.viewport),F.copy(M.scissor),H=M.scissorTest}else C.copy(ue).multiplyScalar(z).floor(),F.copy(ve).multiplyScalar(z).floor(),H=Ee;if(j!==0&&(B=Nh),ge.bindFramebuffer(E.FRAMEBUFFER,B)&&W&&ge.drawBuffers(M,B),ge.viewport(C),ge.scissor(F),ge.setScissorTest(H),ie){let be=le.get(M.texture);E.framebufferTexture2D(E.FRAMEBUFFER,E.COLOR_ATTACHMENT0,E.TEXTURE_CUBE_MAP_POSITIVE_X+O,be.__webglTexture,j)}else if(xe){let be=O;for(let Oe=0;Oe<M.textures.length;Oe++){let He=le.get(M.textures[Oe]);E.framebufferTextureLayer(E.FRAMEBUFFER,E.COLOR_ATTACHMENT0+Oe,He.__webglTexture,j,be)}}else if(M!==null&&j!==0){let be=le.get(M.texture);E.framebufferTexture2D(E.FRAMEBUFFER,E.COLOR_ATTACHMENT0,E.TEXTURE_2D,be.__webglTexture,j)}y=-1},this.readRenderTargetPixels=function(M,O,j,W,B,ie,xe,Se=0){if(!(M&&M.isWebGLRenderTarget)){console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");return}let be=le.get(M).__webglFramebuffer;if(M.isWebGLCubeRenderTarget&&xe!==void 0&&(be=be[xe]),be){ge.bindFramebuffer(E.FRAMEBUFFER,be);try{let Oe=M.textures[Se],He=Oe.format,De=Oe.type;if(!he.textureFormatReadable(He)){console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in RGBA or implementation defined format.");return}if(!he.textureTypeReadable(De)){console.error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not in UnsignedByteType or implementation defined type.");return}O>=0&&O<=M.width-W&&j>=0&&j<=M.height-B&&(M.textures.length>1&&E.readBuffer(E.COLOR_ATTACHMENT0+Se),E.readPixels(O,j,W,B,Pe.convert(He),Pe.convert(De),ie))}finally{let Oe=D!==null?le.get(D).__webglFramebuffer:null;ge.bindFramebuffer(E.FRAMEBUFFER,Oe)}}},this.readRenderTargetPixelsAsync=async function(M,O,j,W,B,ie,xe,Se=0){if(!(M&&M.isWebGLRenderTarget))throw new Error("THREE.WebGLRenderer.readRenderTargetPixels: renderTarget is not THREE.WebGLRenderTarget.");let be=le.get(M).__webglFramebuffer;if(M.isWebGLCubeRenderTarget&&xe!==void 0&&(be=be[xe]),be)if(O>=0&&O<=M.width-W&&j>=0&&j<=M.height-B){ge.bindFramebuffer(E.FRAMEBUFFER,be);let Oe=M.textures[Se],He=Oe.format,De=Oe.type;if(!he.textureFormatReadable(He))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in RGBA or implementation defined format.");if(!he.textureTypeReadable(De))throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: renderTarget is not in UnsignedByteType or implementation defined type.");let Je=E.createBuffer();E.bindBuffer(E.PIXEL_PACK_BUFFER,Je),E.bufferData(E.PIXEL_PACK_BUFFER,ie.byteLength,E.STREAM_READ),M.textures.length>1&&E.readBuffer(E.COLOR_ATTACHMENT0+Se),E.readPixels(O,j,W,B,Pe.convert(He),Pe.convert(De),0);let ot=D!==null?le.get(D).__webglFramebuffer:null;ge.bindFramebuffer(E.FRAMEBUFFER,ot);let vt=E.fenceSync(E.SYNC_GPU_COMMANDS_COMPLETE,0);return E.flush(),await Ru(E,vt,4),E.bindBuffer(E.PIXEL_PACK_BUFFER,Je),E.getBufferSubData(E.PIXEL_PACK_BUFFER,0,ie),E.deleteBuffer(Je),E.deleteSync(vt),ie}else throw new Error("THREE.WebGLRenderer.readRenderTargetPixelsAsync: requested read bounds are out of range.")},this.copyFramebufferToTexture=function(M,O=null,j=0){let W=Math.pow(2,-j),B=Math.floor(M.image.width*W),ie=Math.floor(M.image.height*W),xe=O!==null?O.x:0,Se=O!==null?O.y:0;ze.setTexture2D(M,0),E.copyTexSubImage2D(E.TEXTURE_2D,j,0,0,xe,Se,B,ie),ge.unbindTexture()};let Uh=E.createFramebuffer(),Fh=E.createFramebuffer();this.copyTextureToTexture=function(M,O,j=null,W=null,B=0,ie=null){ie===null&&(B!==0?(Ms("WebGLRenderer: copyTextureToTexture function signature has changed to support src and dst mipmap levels."),ie=B,B=0):ie=0);let xe,Se,be,Oe,He,De,Je,ot,vt,ft=M.isCompressedTexture?M.mipmaps[ie]:M.image;if(j!==null)xe=j.max.x-j.min.x,Se=j.max.y-j.min.y,be=j.isBox3?j.max.z-j.min.z:1,Oe=j.min.x,He=j.min.y,De=j.isBox3?j.min.z:0;else{let dn=Math.pow(2,-B);xe=Math.floor(ft.width*dn),Se=Math.floor(ft.height*dn),M.isDataArrayTexture?be=ft.depth:M.isData3DTexture?be=Math.floor(ft.depth*dn):be=1,Oe=0,He=0,De=0}W!==null?(Je=W.x,ot=W.y,vt=W.z):(Je=0,ot=0,vt=0);let dt=Pe.convert(O.format),Ue=Pe.convert(O.type),_t;O.isData3DTexture?(ze.setTexture3D(O,0),_t=E.TEXTURE_3D):O.isDataArrayTexture||O.isCompressedArrayTexture?(ze.setTexture2DArray(O,0),_t=E.TEXTURE_2D_ARRAY):(ze.setTexture2D(O,0),_t=E.TEXTURE_2D),E.pixelStorei(E.UNPACK_FLIP_Y_WEBGL,O.flipY),E.pixelStorei(E.UNPACK_PREMULTIPLY_ALPHA_WEBGL,O.premultiplyAlpha),E.pixelStorei(E.UNPACK_ALIGNMENT,O.unpackAlignment);let Qe=E.getParameter(E.UNPACK_ROW_LENGTH),tn=E.getParameter(E.UNPACK_IMAGE_HEIGHT),is=E.getParameter(E.UNPACK_SKIP_PIXELS),nn=E.getParameter(E.UNPACK_SKIP_ROWS),qs=E.getParameter(E.UNPACK_SKIP_IMAGES);E.pixelStorei(E.UNPACK_ROW_LENGTH,ft.width),E.pixelStorei(E.UNPACK_IMAGE_HEIGHT,ft.height),E.pixelStorei(E.UNPACK_SKIP_PIXELS,Oe),E.pixelStorei(E.UNPACK_SKIP_ROWS,He),E.pixelStorei(E.UNPACK_SKIP_IMAGES,De);let xt=M.isDataArrayTexture||M.isData3DTexture,ln=O.isDataArrayTexture||O.isData3DTexture;if(M.isDepthTexture){let dn=le.get(M),kt=le.get(O),Xt=le.get(dn.__renderTarget),Xa=le.get(kt.__renderTarget);ge.bindFramebuffer(E.READ_FRAMEBUFFER,Xt.__webglFramebuffer),ge.bindFramebuffer(E.DRAW_FRAMEBUFFER,Xa.__webglFramebuffer);for(let Ti=0;Ti<be;Ti++)xt&&(E.framebufferTextureLayer(E.READ_FRAMEBUFFER,E.COLOR_ATTACHMENT0,le.get(M).__webglTexture,B,De+Ti),E.framebufferTextureLayer(E.DRAW_FRAMEBUFFER,E.COLOR_ATTACHMENT0,le.get(O).__webglTexture,ie,vt+Ti)),E.blitFramebuffer(Oe,He,xe,Se,Je,ot,xe,Se,E.DEPTH_BUFFER_BIT,E.NEAREST);ge.bindFramebuffer(E.READ_FRAMEBUFFER,null),ge.bindFramebuffer(E.DRAW_FRAMEBUFFER,null)}else if(B!==0||M.isRenderTargetTexture||le.has(M)){let dn=le.get(M),kt=le.get(O);ge.bindFramebuffer(E.READ_FRAMEBUFFER,Uh),ge.bindFramebuffer(E.DRAW_FRAMEBUFFER,Fh);for(let Xt=0;Xt<be;Xt++)xt?E.framebufferTextureLayer(E.READ_FRAMEBUFFER,E.COLOR_ATTACHMENT0,dn.__webglTexture,B,De+Xt):E.framebufferTexture2D(E.READ_FRAMEBUFFER,E.COLOR_ATTACHMENT0,E.TEXTURE_2D,dn.__webglTexture,B),ln?E.framebufferTextureLayer(E.DRAW_FRAMEBUFFER,E.COLOR_ATTACHMENT0,kt.__webglTexture,ie,vt+Xt):E.framebufferTexture2D(E.DRAW_FRAMEBUFFER,E.COLOR_ATTACHMENT0,E.TEXTURE_2D,kt.__webglTexture,ie),B!==0?E.blitFramebuffer(Oe,He,xe,Se,Je,ot,xe,Se,E.COLOR_BUFFER_BIT,E.NEAREST):ln?E.copyTexSubImage3D(_t,ie,Je,ot,vt+Xt,Oe,He,xe,Se):E.copyTexSubImage2D(_t,ie,Je,ot,Oe,He,xe,Se);ge.bindFramebuffer(E.READ_FRAMEBUFFER,null),ge.bindFramebuffer(E.DRAW_FRAMEBUFFER,null)}else ln?M.isDataTexture||M.isData3DTexture?E.texSubImage3D(_t,ie,Je,ot,vt,xe,Se,be,dt,Ue,ft.data):O.isCompressedArrayTexture?E.compressedTexSubImage3D(_t,ie,Je,ot,vt,xe,Se,be,dt,ft.data):E.texSubImage3D(_t,ie,Je,ot,vt,xe,Se,be,dt,Ue,ft):M.isDataTexture?E.texSubImage2D(E.TEXTURE_2D,ie,Je,ot,xe,Se,dt,Ue,ft.data):M.isCompressedTexture?E.compressedTexSubImage2D(E.TEXTURE_2D,ie,Je,ot,ft.width,ft.height,dt,ft.data):E.texSubImage2D(E.TEXTURE_2D,ie,Je,ot,xe,Se,dt,Ue,ft);E.pixelStorei(E.UNPACK_ROW_LENGTH,Qe),E.pixelStorei(E.UNPACK_IMAGE_HEIGHT,tn),E.pixelStorei(E.UNPACK_SKIP_PIXELS,is),E.pixelStorei(E.UNPACK_SKIP_ROWS,nn),E.pixelStorei(E.UNPACK_SKIP_IMAGES,qs),ie===0&&O.generateMipmaps&&E.generateMipmap(_t),ge.unbindTexture()},this.initRenderTarget=function(M){le.get(M).__webglFramebuffer===void 0&&ze.setupRenderTarget(M)},this.initTexture=function(M){M.isCubeTexture?ze.setTextureCube(M,0):M.isData3DTexture?ze.setTexture3D(M,0):M.isDataArrayTexture||M.isCompressedArrayTexture?ze.setTexture2DArray(M,0):ze.setTexture2D(M,0),ge.unbindTexture()},this.resetState=function(){A=0,L=0,D=null,ge.reset(),_e.reset()},typeof __THREE_DEVTOOLS__<"u"&&__THREE_DEVTOOLS__.dispatchEvent(new CustomEvent("observe",{detail:this}))}get coordinateSystem(){return Mn}get outputColorSpace(){return this._outputColorSpace}set outputColorSpace(e){this._outputColorSpace=e;let t=this.getContext();t.drawingBufferColorSpace=$e._getDrawingBufferColorSpace(e),t.unpackColorSpace=$e._getUnpackColorSpace()}};async function ch(s,e,t,n,i){if(t==="singletricep-8ac924855dfa.json"&&n==="Extensi\xF3n de tr\xEDceps tumbado unilateral"){let v=await i("avatar/pilot.json","json");if(!Array.isArray(v.pack)||v.pack.length!==2||v.pack[0]!==s.pack[0]||!/^[a-f0-9]{64}$/.test(v.pack[1]))throw Error("Piloto 3D inv\xE1lido");return[v,[e[0],new Uint8Array(await i("avatar/"+v.pack[1]+".bin","arrayBuffer"))],"pilot"]}let r=await i("avatar/map.json","json");if(!Object.hasOwn(r.files,t))return[s,e,"original"];let o=r.codecs[r.files[t]],a=new Uint8Array(await i("avatar/mesh.bin","arrayBuffer")),c=JSON.parse(s.json),l=new Map(c.nodes.map(v=>[v.name,v])),d=c.meshes[l.get("Polo deportivo").mesh],u=c.meshes[l.get("Piel visible").mesh],h=c.images.find(v=>v.name==="polo-textil");if(d.primitives.length!==o.shirt.length||u.primitives.length!==1||!h)throw Error("Malla 3D incompatible");let p=s.parts.slice(),g=s.bytes;function _(v,w){let[A,L]=v;if(!Number.isSafeInteger(A)||!Number.isSafeInteger(L)||A<0||L<1||A+L>a.length)throw Error("Segmento de avatar inv\xE1lido");g=g+3&-4;let D={buffer:0,byteOffset:g,byteLength:L};return w&&(D.target=w),p.push([g,2,A,L]),g+=L,c.bufferViews.push(D)-1}function m(v,w=!1){let{src:A,...L}=v;return L.bufferView=_(A,w?34963:34962),c.accessors.push(L)-1}function f(v){return Object.fromEntries(Object.entries(v).map(([w,A])=>[w,m(A)]))}for(let[v,w]of d.primitives.entries())o.shirt[v].indices&&(w.indices=m(o.shirt[v].indices,!0)),Object.assign(w.attributes,f(o.shirt[v].attrs));Object.assign(u.primitives[0].attributes,f(o.skin)),u.primitives.push({material:u.primitives[0].material,indices:m(o.liner.indices,!0),attributes:f(o.liner.attrs)}),h.bufferView=_(r.texture);let T=g+3&-4;c.buffers[0].byteLength=T;let S=JSON.stringify(c);return S+=" ".repeat((4-new TextEncoder().encode(S).length%4)%4),[{...s,parts:p,bytes:T,json:S},[...e,a],"torso"]}function lh(s){let e=[];if(s.traverse(C=>{C.isSkinnedMesh&&/^Piel uniforme/.test(C.material?.name??"")&&C.geometry.getAttribute("position")?.count===8439&&e.push(C)}),e.length!==1)return null;let t=e[0],n=t.skeleton,i=t.geometry.getAttribute("position"),r=t.geometry.getAttribute("skinIndex"),o=t.geometry.getAttribute("skinWeight"),a=new Uint16Array(r.count*4),c=new Float32Array(o.count*4),l=[],d=n.bones.slice(),u=n.boneInverses.slice(),h=new I,p=C=>(C=an.clamp(C,0,1),C*C*(3-2*C));for(let C=0;C<i.count;C++)for(let F=0;F<4;F++)a[C*4+F]=r.getComponent(C,F),c[C*4+F]=o.getComponent(C,F);for(let C of["L","R"]){let F=n.bones.findIndex(ve=>ve.name==="wrist"+C),H=n.bones.findIndex(ve=>ve.name==="lowerarm02"+C);if(F<0||H<0)return null;let V=u[F],P=V.clone().invert(),N=.022,G=-.064,z=14,K=(N-G)/(z-1),te=d.length,ue=[];for(let ve=0;ve<z;ve++){let Ee=G+ve*K,Le=p((Ee-G)/(N-G)),Ie=(C==="L"?1:-1)*an.lerp(-.051,.005,p((Ee-G)/(N-G))),Y=new I(0,Ee,Ie).applyMatrix4(P),J=new pi;J.name="hammerWrist"+C+ve,d[F].add(J),d.push(J),u.push(V),ue.push({b:J,anchor:Y,f:Le})}l.push({wrist:F,fore:H,wBind:P,refs:ue});for(let ve=0;ve<i.count;ve++){if(h.fromBufferAttribute(i,ve),(C==="L"?1:-1)*h.x<=.31)continue;h.applyMatrix4(V);let Ee=h.y;if(Ee<=G||Ee>=N)continue;let Le=(Ee-G)/K,Ie=Math.min(z-2,Math.floor(Le)),Y=Le-Ie,J=p((Ee-G)/.02)*p((N-Ee)/.012),se=Array.from({length:4},(Q,Ae)=>[a[ve*4+Ae],(1-J)*c[ve*4+Ae]]);se.push([te+Ie,J*(1-Y)],[te+Ie+1,J*Y]);let me=se.sort((Q,Ae)=>Ae[1]-Q[1]).slice(0,4),X=me.reduce((Q,Ae)=>Q+Ae[1],0);for(let Q=0;Q<4;Q++)a[ve*4+Q]=me[Q][0],c[ve*4+Q]=me[Q][1]/X}}t.geometry=t.geometry.clone(),t.geometry.setAttribute("skinIndex",new Bi(a,4)),t.geometry.setAttribute("skinWeight",new Pt(c,4)),t.bind(new zi(d,u),t.bindMatrix);let g=new Ve,_=new Ve,m=new Ve,f=new Ve,T=new Ve,S=new qe,v=new qe,w=new qe,A=new I,L=new I,D=new I,y=new I,b=new I(1,1,1);return()=>{s.updateMatrixWorld(!0),g.copy(s.matrixWorld).invert();for(let C of l){_.multiplyMatrices(g,d[C.wrist].matrixWorld).multiply(u[C.wrist]),m.multiplyMatrices(g,d[C.fore].matrixWorld).multiply(u[C.fore]),_.decompose(D,S,y),m.decompose(D,v,y),f.multiplyMatrices(g,d[C.wrist].matrixWorld).invert();for(let{b:F,anchor:H,f:V}of C.refs)w.copy(v).slerp(S,V),A.copy(H).applyMatrix4(m).lerp(L.copy(H).applyMatrix4(_),V),D.copy(H).applyQuaternion(w).negate().add(A),T.compose(D,w,b).premultiply(f).multiply(C.wBind).decompose(F.position,F.quaternion,F.scale)}s.updateMatrixWorld(!0)}}function uh(s,e=!1){let t=s[0].index!==null,n=new Set(Object.keys(s[0].attributes)),i=new Set(Object.keys(s[0].morphAttributes)),r={},o={},a=s[0].morphTargetsRelative,c=new Gt,l=0;for(let d=0;d<s.length;++d){let u=s[d],h=0;if(t!==(u.index!==null))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+d+". All geometries must have compatible attributes; make sure index attribute exists among all geometries, or in none of them."),null;for(let p in u.attributes){if(!n.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+d+'. All geometries must have compatible attributes; make sure "'+p+'" attribute exists among all geometries, or in none of them.'),null;r[p]===void 0&&(r[p]=[]),r[p].push(u.attributes[p]),h++}if(h!==n.size)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+d+". Make sure all geometries have the same number of attributes."),null;if(a!==u.morphTargetsRelative)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+d+". .morphTargetsRelative must be consistent throughout all geometries."),null;for(let p in u.morphAttributes){if(!i.has(p))return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+d+".  .morphAttributes must be consistent throughout all geometries."),null;o[p]===void 0&&(o[p]=[]),o[p].push(u.morphAttributes[p])}if(e){let p;if(t)p=u.index.count;else if(u.attributes.position!==void 0)p=u.attributes.position.count;else return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed with geometry at index "+d+". The geometry must have either an index or a position attribute"),null;c.addGroup(l,p,d),l+=p}}if(t){let d=0,u=[];for(let h=0;h<s.length;++h){let p=s[h].index;for(let g=0;g<p.count;++g)u.push(p.getX(g)+d);d+=s[h].attributes.position.count}c.setIndex(u)}for(let d in r){let u=dh(r[d]);if(!u)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+d+" attribute."),null;c.setAttribute(d,u)}for(let d in o){let u=o[d][0].length;if(u===0)break;c.morphAttributes=c.morphAttributes||{},c.morphAttributes[d]=[];for(let h=0;h<u;++h){let p=[];for(let _=0;_<o[d].length;++_)p.push(o[d][_][h]);let g=dh(p);if(!g)return console.error("THREE.BufferGeometryUtils: .mergeGeometries() failed while trying to merge the "+d+" morphAttribute."),null;c.morphAttributes[d].push(g)}}return c}function dh(s){let e,t,n,i=-1,r=0;for(let l=0;l<s.length;++l){let d=s[l];if(e===void 0&&(e=d.array.constructor),e!==d.array.constructor)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.array must be of consistent array types across matching attributes."),null;if(t===void 0&&(t=d.itemSize),t!==d.itemSize)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.itemSize must be consistent across matching attributes."),null;if(n===void 0&&(n=d.normalized),n!==d.normalized)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.normalized must be consistent across matching attributes."),null;if(i===-1&&(i=d.gpuType),i!==d.gpuType)return console.error("THREE.BufferGeometryUtils: .mergeAttributes() failed. BufferAttribute.gpuType must be consistent across matching attributes."),null;r+=d.count*t}let o=new e(r),a=new yt(o,t,n),c=0;for(let l=0;l<s.length;++l){let d=s[l];if(d.isInterleavedBufferAttribute){let u=c/t;for(let h=0,p=d.count;h<p;h++)for(let g=0;g<t;g++){let _=d.getComponent(h,g);a.setComponent(h+u,g,_)}}else o.set(d.array,c);c+=d.count*t}return i!==void 0&&(a.gpuType=i),a}function hl(s,e){if(e===Hc)return console.warn("THREE.BufferGeometryUtils.toTrianglesDrawMode(): Geometry already defined as triangles."),s;if(e===zs||e===Fr){let t=s.getIndex();if(t===null){let o=[],a=s.getAttribute("position");if(a!==void 0){for(let c=0;c<a.count;c++)o.push(c);s.setIndex(o),t=s.getIndex()}else return console.error("THREE.BufferGeometryUtils.toTrianglesDrawMode(): Undefined position attribute. Processing not possible."),s}let n=t.count-2,i=[];if(e===zs)for(let o=1;o<=n;o++)i.push(t.getX(0)),i.push(t.getX(o)),i.push(t.getX(o+1));else for(let o=0;o<n;o++)o%2===0?(i.push(t.getX(o)),i.push(t.getX(o+1)),i.push(t.getX(o+2))):(i.push(t.getX(o+2)),i.push(t.getX(o+1)),i.push(t.getX(o)));i.length/3!==n&&console.error("THREE.BufferGeometryUtils.toTrianglesDrawMode(): Unable to generate correct amount of triangles.");let r=s.clone();return r.setIndex(i),r.clearGroups(),r}else return console.error("THREE.BufferGeometryUtils.toTrianglesDrawMode(): Unknown draw mode:",e),s}var Fa=class extends Bn{constructor(e){super(e),this.dracoLoader=null,this.ktx2Loader=null,this.meshoptDecoder=null,this.pluginCallbacks=[],this.register(function(t){return new yl(t)}),this.register(function(t){return new vl(t)}),this.register(function(t){return new Cl(t)}),this.register(function(t){return new Pl(t)}),this.register(function(t){return new Il(t)}),this.register(function(t){return new Ml(t)}),this.register(function(t){return new Sl(t)}),this.register(function(t){return new El(t)}),this.register(function(t){return new Tl(t)}),this.register(function(t){return new xl(t)}),this.register(function(t){return new wl(t)}),this.register(function(t){return new bl(t)}),this.register(function(t){return new Rl(t)}),this.register(function(t){return new Al(t)}),this.register(function(t){return new gl(t)}),this.register(function(t){return new Ll(t)}),this.register(function(t){return new Dl(t)})}load(e,t,n,i){let r=this,o;if(this.resourcePath!=="")o=this.resourcePath;else if(this.path!==""){let l=ti.extractUrlBase(e);o=ti.resolveURL(l,this.path)}else o=ti.extractUrlBase(e);this.manager.itemStart(e);let a=function(l){i?i(l):console.error(l),r.manager.itemError(e),r.manager.itemEnd(e)},c=new Ls(this.manager);c.setPath(this.path),c.setResponseType("arraybuffer"),c.setRequestHeader(this.requestHeader),c.setWithCredentials(this.withCredentials),c.load(e,function(l){try{r.parse(l,o,function(d){t(d),r.manager.itemEnd(e)},a)}catch(d){a(d)}},n,a)}setDRACOLoader(e){return this.dracoLoader=e,this}setKTX2Loader(e){return this.ktx2Loader=e,this}setMeshoptDecoder(e){return this.meshoptDecoder=e,this}register(e){return this.pluginCallbacks.indexOf(e)===-1&&this.pluginCallbacks.push(e),this}unregister(e){return this.pluginCallbacks.indexOf(e)!==-1&&this.pluginCallbacks.splice(this.pluginCallbacks.indexOf(e),1),this}parse(e,t,n,i){let r,o={},a={},c=new TextDecoder;if(typeof e=="string")r=JSON.parse(e);else if(e instanceof ArrayBuffer)if(c.decode(new Uint8Array(e,0,4))===gh){try{o[Ke.KHR_BINARY_GLTF]=new Nl(e)}catch(u){i&&i(u);return}r=JSON.parse(o[Ke.KHR_BINARY_GLTF].content)}else r=JSON.parse(c.decode(e));else r=e;if(r.asset===void 0||r.asset.version[0]<2){i&&i(new Error("THREE.GLTFLoader: Unsupported asset. glTF versions >=2.0 are supported."));return}let l=new Hl(r,{path:t||this.resourcePath||"",crossOrigin:this.crossOrigin,requestHeader:this.requestHeader,manager:this.manager,ktx2Loader:this.ktx2Loader,meshoptDecoder:this.meshoptDecoder});l.fileLoader.setRequestHeader(this.requestHeader);for(let d=0;d<this.pluginCallbacks.length;d++){let u=this.pluginCallbacks[d](l);u.name||console.error("THREE.GLTFLoader: Invalid plugin found: missing name"),a[u.name]=u,o[u.name]=!0}if(r.extensionsUsed)for(let d=0;d<r.extensionsUsed.length;++d){let u=r.extensionsUsed[d],h=r.extensionsRequired||[];switch(u){case Ke.KHR_MATERIALS_UNLIT:o[u]=new _l;break;case Ke.KHR_DRACO_MESH_COMPRESSION:o[u]=new Ul(r,this.dracoLoader);break;case Ke.KHR_TEXTURE_TRANSFORM:o[u]=new Fl;break;case Ke.KHR_MESH_QUANTIZATION:o[u]=new Ol;break;default:h.indexOf(u)>=0&&a[u]===void 0&&console.warn('THREE.GLTFLoader: Unknown extension "'+u+'".')}}l.setExtensions(o),l.setPlugins(a),l.parse(n,i)}parseAsync(e,t){let n=this;return new Promise(function(i,r){n.parse(e,t,i,r)})}};function fg(){let s={};return{get:function(e){return s[e]},add:function(e,t){s[e]=t},remove:function(e){delete s[e]},removeAll:function(){s={}}}}var Ke={KHR_BINARY_GLTF:"KHR_binary_glTF",KHR_DRACO_MESH_COMPRESSION:"KHR_draco_mesh_compression",KHR_LIGHTS_PUNCTUAL:"KHR_lights_punctual",KHR_MATERIALS_CLEARCOAT:"KHR_materials_clearcoat",KHR_MATERIALS_DISPERSION:"KHR_materials_dispersion",KHR_MATERIALS_IOR:"KHR_materials_ior",KHR_MATERIALS_SHEEN:"KHR_materials_sheen",KHR_MATERIALS_SPECULAR:"KHR_materials_specular",KHR_MATERIALS_TRANSMISSION:"KHR_materials_transmission",KHR_MATERIALS_IRIDESCENCE:"KHR_materials_iridescence",KHR_MATERIALS_ANISOTROPY:"KHR_materials_anisotropy",KHR_MATERIALS_UNLIT:"KHR_materials_unlit",KHR_MATERIALS_VOLUME:"KHR_materials_volume",KHR_TEXTURE_BASISU:"KHR_texture_basisu",KHR_TEXTURE_TRANSFORM:"KHR_texture_transform",KHR_MESH_QUANTIZATION:"KHR_mesh_quantization",KHR_MATERIALS_EMISSIVE_STRENGTH:"KHR_materials_emissive_strength",EXT_MATERIALS_BUMP:"EXT_materials_bump",EXT_TEXTURE_WEBP:"EXT_texture_webp",EXT_TEXTURE_AVIF:"EXT_texture_avif",EXT_MESHOPT_COMPRESSION:"EXT_meshopt_compression",EXT_MESH_GPU_INSTANCING:"EXT_mesh_gpu_instancing"},gl=class{constructor(e){this.parser=e,this.name=Ke.KHR_LIGHTS_PUNCTUAL,this.cache={refs:{},uses:{}}}_markDefs(){let e=this.parser,t=this.parser.json.nodes||[];for(let n=0,i=t.length;n<i;n++){let r=t[n];r.extensions&&r.extensions[this.name]&&r.extensions[this.name].light!==void 0&&e._addNodeRef(this.cache,r.extensions[this.name].light)}}_loadLight(e){let t=this.parser,n="light:"+e,i=t.cache.get(n);if(i)return i;let r=t.json,c=((r.extensions&&r.extensions[this.name]||{}).lights||[])[e],l,d=new Be(16777215);c.color!==void 0&&d.setRGB(c.color[0],c.color[1],c.color[2],Dt);let u=c.range!==void 0?c.range:0;switch(c.type){case"directional":l=new pn(d),l.target.position.set(0,0,-1),l.add(l.target);break;case"point":l=new Ar(d),l.distance=u;break;case"spot":l=new wr(d),l.distance=u,c.spot=c.spot||{},c.spot.innerConeAngle=c.spot.innerConeAngle!==void 0?c.spot.innerConeAngle:0,c.spot.outerConeAngle=c.spot.outerConeAngle!==void 0?c.spot.outerConeAngle:Math.PI/4,l.angle=c.spot.outerConeAngle,l.penumbra=1-c.spot.innerConeAngle/c.spot.outerConeAngle,l.target.position.set(0,0,-1),l.add(l.target);break;default:throw new Error("THREE.GLTFLoader: Unexpected light type: "+c.type)}return l.position.set(0,0,0),Hn(l,c),c.intensity!==void 0&&(l.intensity=c.intensity),l.name=t.createUniqueName(c.name||"light_"+e),i=Promise.resolve(l),t.cache.add(n,i),i}getDependency(e,t){if(e==="light")return this._loadLight(t)}createNodeAttachment(e){let t=this,n=this.parser,r=n.json.nodes[e],a=(r.extensions&&r.extensions[this.name]||{}).light;return a===void 0?null:this._loadLight(a).then(function(c){return n._getNodeRef(t.cache,a,c)})}},_l=class{constructor(){this.name=Ke.KHR_MATERIALS_UNLIT}getMaterialType(){return Ut}extendParams(e,t,n){let i=[];e.color=new Be(1,1,1),e.opacity=1;let r=t.pbrMetallicRoughness;if(r){if(Array.isArray(r.baseColorFactor)){let o=r.baseColorFactor;e.color.setRGB(o[0],o[1],o[2],Dt),e.opacity=o[3]}r.baseColorTexture!==void 0&&i.push(n.assignTexture(e,"map",r.baseColorTexture,Mt))}return Promise.all(i)}},xl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_EMISSIVE_STRENGTH}extendMaterialParams(e,t){let i=this.parser.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=i.extensions[this.name].emissiveStrength;return r!==void 0&&(t.emissiveIntensity=r),Promise.resolve()}},yl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_CLEARCOAT}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[],o=i.extensions[this.name];if(o.clearcoatFactor!==void 0&&(t.clearcoat=o.clearcoatFactor),o.clearcoatTexture!==void 0&&r.push(n.assignTexture(t,"clearcoatMap",o.clearcoatTexture)),o.clearcoatRoughnessFactor!==void 0&&(t.clearcoatRoughness=o.clearcoatRoughnessFactor),o.clearcoatRoughnessTexture!==void 0&&r.push(n.assignTexture(t,"clearcoatRoughnessMap",o.clearcoatRoughnessTexture)),o.clearcoatNormalTexture!==void 0&&(r.push(n.assignTexture(t,"clearcoatNormalMap",o.clearcoatNormalTexture)),o.clearcoatNormalTexture.scale!==void 0)){let a=o.clearcoatNormalTexture.scale;t.clearcoatNormalScale=new Fe(a,a)}return Promise.all(r)}},vl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_DISPERSION}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let i=this.parser.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=i.extensions[this.name];return t.dispersion=r.dispersion!==void 0?r.dispersion:0,Promise.resolve()}},bl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_IRIDESCENCE}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[],o=i.extensions[this.name];return o.iridescenceFactor!==void 0&&(t.iridescence=o.iridescenceFactor),o.iridescenceTexture!==void 0&&r.push(n.assignTexture(t,"iridescenceMap",o.iridescenceTexture)),o.iridescenceIor!==void 0&&(t.iridescenceIOR=o.iridescenceIor),t.iridescenceThicknessRange===void 0&&(t.iridescenceThicknessRange=[100,400]),o.iridescenceThicknessMinimum!==void 0&&(t.iridescenceThicknessRange[0]=o.iridescenceThicknessMinimum),o.iridescenceThicknessMaximum!==void 0&&(t.iridescenceThicknessRange[1]=o.iridescenceThicknessMaximum),o.iridescenceThicknessTexture!==void 0&&r.push(n.assignTexture(t,"iridescenceThicknessMap",o.iridescenceThicknessTexture)),Promise.all(r)}},Ml=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_SHEEN}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[];t.sheenColor=new Be(0,0,0),t.sheenRoughness=0,t.sheen=1;let o=i.extensions[this.name];if(o.sheenColorFactor!==void 0){let a=o.sheenColorFactor;t.sheenColor.setRGB(a[0],a[1],a[2],Dt)}return o.sheenRoughnessFactor!==void 0&&(t.sheenRoughness=o.sheenRoughnessFactor),o.sheenColorTexture!==void 0&&r.push(n.assignTexture(t,"sheenColorMap",o.sheenColorTexture,Mt)),o.sheenRoughnessTexture!==void 0&&r.push(n.assignTexture(t,"sheenRoughnessMap",o.sheenRoughnessTexture)),Promise.all(r)}},Sl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_TRANSMISSION}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[],o=i.extensions[this.name];return o.transmissionFactor!==void 0&&(t.transmission=o.transmissionFactor),o.transmissionTexture!==void 0&&r.push(n.assignTexture(t,"transmissionMap",o.transmissionTexture)),Promise.all(r)}},El=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_VOLUME}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[],o=i.extensions[this.name];t.thickness=o.thicknessFactor!==void 0?o.thicknessFactor:0,o.thicknessTexture!==void 0&&r.push(n.assignTexture(t,"thicknessMap",o.thicknessTexture)),t.attenuationDistance=o.attenuationDistance||1/0;let a=o.attenuationColor||[1,1,1];return t.attenuationColor=new Be().setRGB(a[0],a[1],a[2],Dt),Promise.all(r)}},Tl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_IOR}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let i=this.parser.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=i.extensions[this.name];return t.ior=r.ior!==void 0?r.ior:1.5,Promise.resolve()}},wl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_SPECULAR}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[],o=i.extensions[this.name];t.specularIntensity=o.specularFactor!==void 0?o.specularFactor:1,o.specularTexture!==void 0&&r.push(n.assignTexture(t,"specularIntensityMap",o.specularTexture));let a=o.specularColorFactor||[1,1,1];return t.specularColor=new Be().setRGB(a[0],a[1],a[2],Dt),o.specularColorTexture!==void 0&&r.push(n.assignTexture(t,"specularColorMap",o.specularColorTexture,Mt)),Promise.all(r)}},Al=class{constructor(e){this.parser=e,this.name=Ke.EXT_MATERIALS_BUMP}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[],o=i.extensions[this.name];return t.bumpScale=o.bumpFactor!==void 0?o.bumpFactor:1,o.bumpTexture!==void 0&&r.push(n.assignTexture(t,"bumpMap",o.bumpTexture)),Promise.all(r)}},Rl=class{constructor(e){this.parser=e,this.name=Ke.KHR_MATERIALS_ANISOTROPY}getMaterialType(e){let n=this.parser.json.materials[e];return!n.extensions||!n.extensions[this.name]?null:Zt}extendMaterialParams(e,t){let n=this.parser,i=n.json.materials[e];if(!i.extensions||!i.extensions[this.name])return Promise.resolve();let r=[],o=i.extensions[this.name];return o.anisotropyStrength!==void 0&&(t.anisotropy=o.anisotropyStrength),o.anisotropyRotation!==void 0&&(t.anisotropyRotation=o.anisotropyRotation),o.anisotropyTexture!==void 0&&r.push(n.assignTexture(t,"anisotropyMap",o.anisotropyTexture)),Promise.all(r)}},Cl=class{constructor(e){this.parser=e,this.name=Ke.KHR_TEXTURE_BASISU}loadTexture(e){let t=this.parser,n=t.json,i=n.textures[e];if(!i.extensions||!i.extensions[this.name])return null;let r=i.extensions[this.name],o=t.options.ktx2Loader;if(!o){if(n.extensionsRequired&&n.extensionsRequired.indexOf(this.name)>=0)throw new Error("THREE.GLTFLoader: setKTX2Loader must be called before loading KTX2 textures");return null}return t.loadTextureImage(e,r.source,o)}},Pl=class{constructor(e){this.parser=e,this.name=Ke.EXT_TEXTURE_WEBP}loadTexture(e){let t=this.name,n=this.parser,i=n.json,r=i.textures[e];if(!r.extensions||!r.extensions[t])return null;let o=r.extensions[t],a=i.images[o.source],c=n.textureLoader;if(a.uri){let l=n.options.manager.getHandler(a.uri);l!==null&&(c=l)}return n.loadTextureImage(e,o.source,c)}},Il=class{constructor(e){this.parser=e,this.name=Ke.EXT_TEXTURE_AVIF}loadTexture(e){let t=this.name,n=this.parser,i=n.json,r=i.textures[e];if(!r.extensions||!r.extensions[t])return null;let o=r.extensions[t],a=i.images[o.source],c=n.textureLoader;if(a.uri){let l=n.options.manager.getHandler(a.uri);l!==null&&(c=l)}return n.loadTextureImage(e,o.source,c)}},Ll=class{constructor(e){this.name=Ke.EXT_MESHOPT_COMPRESSION,this.parser=e}loadBufferView(e){let t=this.parser.json,n=t.bufferViews[e];if(n.extensions&&n.extensions[this.name]){let i=n.extensions[this.name],r=this.parser.getDependency("buffer",i.buffer),o=this.parser.options.meshoptDecoder;if(!o||!o.supported){if(t.extensionsRequired&&t.extensionsRequired.indexOf(this.name)>=0)throw new Error("THREE.GLTFLoader: setMeshoptDecoder must be called before loading compressed files");return null}return r.then(function(a){let c=i.byteOffset||0,l=i.byteLength||0,d=i.count,u=i.byteStride,h=new Uint8Array(a,c,l);return o.decodeGltfBufferAsync?o.decodeGltfBufferAsync(d,u,h,i.mode,i.filter).then(function(p){return p.buffer}):o.ready.then(function(){let p=new ArrayBuffer(d*u);return o.decodeGltfBuffer(new Uint8Array(p),d,u,h,i.mode,i.filter),p})})}else return null}},Dl=class{constructor(e){this.name=Ke.EXT_MESH_GPU_INSTANCING,this.parser=e}createNodeMesh(e){let t=this.parser.json,n=t.nodes[e];if(!n.extensions||!n.extensions[this.name]||n.mesh===void 0)return null;let i=t.meshes[n.mesh];for(let l of i.primitives)if(l.mode!==_n.TRIANGLES&&l.mode!==_n.TRIANGLE_STRIP&&l.mode!==_n.TRIANGLE_FAN&&l.mode!==void 0)return null;let o=n.extensions[this.name].attributes,a=[],c={};for(let l in o)a.push(this.parser.getDependency("accessor",o[l]).then(d=>(c[l]=d,c[l])));return a.length<1?null:(a.push(this.parser.createNodeMesh(e)),Promise.all(a).then(l=>{let d=l.pop(),u=d.isGroup?d.children:[d],h=l[0].count,p=[];for(let g of u){let _=new Ve,m=new I,f=new qe,T=new I(1,1,1),S=new mr(g.geometry,g.material,h);for(let v=0;v<h;v++)c.TRANSLATION&&m.fromBufferAttribute(c.TRANSLATION,v),c.ROTATION&&f.fromBufferAttribute(c.ROTATION,v),c.SCALE&&T.fromBufferAttribute(c.SCALE,v),S.setMatrixAt(v,_.compose(m,f,T));for(let v in c)if(v==="_COLOR_0"){let w=c[v];S.instanceColor=new mi(w.array,w.itemSize,w.normalized)}else v!=="TRANSLATION"&&v!=="ROTATION"&&v!=="SCALE"&&g.geometry.setAttribute(v,c[v]);mt.prototype.copy.call(S,g),this.parser.assignFinalMaterial(S),p.push(S)}return d.isGroup?(d.clear(),d.add(...p),d):p[0]}))}},gh="glTF",Br=12,hh={JSON:1313821514,BIN:5130562},Nl=class{constructor(e){this.name=Ke.KHR_BINARY_GLTF,this.content=null,this.body=null;let t=new DataView(e,0,Br),n=new TextDecoder;if(this.header={magic:n.decode(new Uint8Array(e.slice(0,4))),version:t.getUint32(4,!0),length:t.getUint32(8,!0)},this.header.magic!==gh)throw new Error("THREE.GLTFLoader: Unsupported glTF-Binary header.");if(this.header.version<2)throw new Error("THREE.GLTFLoader: Legacy binary file detected.");let i=this.header.length-Br,r=new DataView(e,Br),o=0;for(;o<i;){let a=r.getUint32(o,!0);o+=4;let c=r.getUint32(o,!0);if(o+=4,c===hh.JSON){let l=new Uint8Array(e,Br+o,a);this.content=n.decode(l)}else if(c===hh.BIN){let l=Br+o;this.body=e.slice(l,l+a)}o+=a}if(this.content===null)throw new Error("THREE.GLTFLoader: JSON content not found.")}},Ul=class{constructor(e,t){if(!t)throw new Error("THREE.GLTFLoader: No DRACOLoader instance provided.");this.name=Ke.KHR_DRACO_MESH_COMPRESSION,this.json=e,this.dracoLoader=t,this.dracoLoader.preload()}decodePrimitive(e,t){let n=this.json,i=this.dracoLoader,r=e.extensions[this.name].bufferView,o=e.extensions[this.name].attributes,a={},c={},l={};for(let d in o){let u=zl[d]||d.toLowerCase();a[u]=o[d]}for(let d in e.attributes){let u=zl[d]||d.toLowerCase();if(o[d]!==void 0){let h=n.accessors[e.attributes[d]],p=js[h.componentType];l[u]=p.name,c[u]=h.normalized===!0}}return t.getDependency("bufferView",r).then(function(d){return new Promise(function(u,h){i.decodeDracoFile(d,function(p){for(let g in p.attributes){let _=p.attributes[g],m=c[g];m!==void 0&&(_.normalized=m)}u(p)},a,l,Dt,h)})})}},Fl=class{constructor(){this.name=Ke.KHR_TEXTURE_TRANSFORM}extendTexture(e,t){return(t.texCoord===void 0||t.texCoord===e.channel)&&t.offset===void 0&&t.rotation===void 0&&t.scale===void 0||(e=e.clone(),t.texCoord!==void 0&&(e.channel=t.texCoord),t.offset!==void 0&&e.offset.fromArray(t.offset),t.rotation!==void 0&&(e.rotation=t.rotation),t.scale!==void 0&&e.repeat.fromArray(t.scale),e.needsUpdate=!0),e}},Ol=class{constructor(){this.name=Ke.KHR_MESH_QUANTIZATION}},Oa=class extends $n{constructor(e,t,n,i){super(e,t,n,i)}copySampleValue_(e){let t=this.resultBuffer,n=this.sampleValues,i=this.valueSize,r=e*i*3+i;for(let o=0;o!==i;o++)t[o]=n[r+o];return t}interpolate_(e,t,n,i){let r=this.resultBuffer,o=this.sampleValues,a=this.valueSize,c=a*2,l=a*3,d=i-t,u=(n-t)/d,h=u*u,p=h*u,g=e*l,_=g-l,m=-2*p+3*h,f=p-h,T=1-m,S=f-h+u;for(let v=0;v!==a;v++){let w=o[_+v+a],A=o[_+v+c]*d,L=o[g+v+a],D=o[g+v]*d;r[v]=T*w+S*A+m*L+f*D}return r}},pg=new qe,Bl=class extends Oa{interpolate_(e,t,n,i){let r=super.interpolate_(e,t,n,i);return pg.fromArray(r).normalize().toArray(r),r}},_n={FLOAT:5126,FLOAT_MAT3:35675,FLOAT_MAT4:35676,FLOAT_VEC2:35664,FLOAT_VEC3:35665,FLOAT_VEC4:35666,LINEAR:9729,REPEAT:10497,SAMPLER_2D:35678,POINTS:0,LINES:1,LINE_LOOP:2,LINE_STRIP:3,TRIANGLES:4,TRIANGLE_STRIP:5,TRIANGLE_FAN:6,UNSIGNED_BYTE:5121,UNSIGNED_SHORT:5123},js={5120:Int8Array,5121:Uint8Array,5122:Int16Array,5123:Uint16Array,5125:Uint32Array,5126:Float32Array},fh={9728:Lt,9729:Vt,9984:Xo,9985:Ns,9986:Xi,9987:Rn},ph={33071:Dn,33648:ys,10497:fi},fl={SCALAR:1,VEC2:2,VEC3:3,VEC4:4,MAT2:4,MAT3:9,MAT4:16},zl={POSITION:"position",NORMAL:"normal",TANGENT:"tangent",TEXCOORD_0:"uv",TEXCOORD_1:"uv1",TEXCOORD_2:"uv2",TEXCOORD_3:"uv3",COLOR_0:"color",WEIGHTS_0:"skinWeight",JOINTS_0:"skinIndex"},bi={scale:"scale",translation:"position",rotation:"quaternion",weights:"morphTargetInfluences"},mg={CUBICSPLINE:void 0,LINEAR:Fi,STEP:Ui},pl={OPAQUE:"OPAQUE",MASK:"MASK",BLEND:"BLEND"};function gg(s){return s.DefaultMaterial===void 0&&(s.DefaultMaterial=new Fn({color:16777215,emissive:0,metalness:1,roughness:1,transparent:!1,depthTest:!0,side:En})),s.DefaultMaterial}function Qi(s,e,t){for(let n in t.extensions)s[n]===void 0&&(e.userData.gltfExtensions=e.userData.gltfExtensions||{},e.userData.gltfExtensions[n]=t.extensions[n])}function Hn(s,e){e.extras!==void 0&&(typeof e.extras=="object"?Object.assign(s.userData,e.extras):console.warn("THREE.GLTFLoader: Ignoring primitive type .extras, "+e.extras))}function _g(s,e,t){let n=!1,i=!1,r=!1;for(let l=0,d=e.length;l<d;l++){let u=e[l];if(u.POSITION!==void 0&&(n=!0),u.NORMAL!==void 0&&(i=!0),u.COLOR_0!==void 0&&(r=!0),n&&i&&r)break}if(!n&&!i&&!r)return Promise.resolve(s);let o=[],a=[],c=[];for(let l=0,d=e.length;l<d;l++){let u=e[l];if(n){let h=u.POSITION!==void 0?t.getDependency("accessor",u.POSITION):s.attributes.position;o.push(h)}if(i){let h=u.NORMAL!==void 0?t.getDependency("accessor",u.NORMAL):s.attributes.normal;a.push(h)}if(r){let h=u.COLOR_0!==void 0?t.getDependency("accessor",u.COLOR_0):s.attributes.color;c.push(h)}}return Promise.all([Promise.all(o),Promise.all(a),Promise.all(c)]).then(function(l){let d=l[0],u=l[1],h=l[2];return n&&(s.morphAttributes.position=d),i&&(s.morphAttributes.normal=u),r&&(s.morphAttributes.color=h),s.morphTargetsRelative=!0,s})}function xg(s,e){if(s.updateMorphTargets(),e.weights!==void 0)for(let t=0,n=e.weights.length;t<n;t++)s.morphTargetInfluences[t]=e.weights[t];if(e.extras&&Array.isArray(e.extras.targetNames)){let t=e.extras.targetNames;if(s.morphTargetInfluences.length===t.length){s.morphTargetDictionary={};for(let n=0,i=t.length;n<i;n++)s.morphTargetDictionary[t[n]]=n}else console.warn("THREE.GLTFLoader: Invalid extras.targetNames length. Ignoring names.")}}function yg(s){let e,t=s.extensions&&s.extensions[Ke.KHR_DRACO_MESH_COMPRESSION];if(t?e="draco:"+t.bufferView+":"+t.indices+":"+ml(t.attributes):e=s.indices+":"+ml(s.attributes)+":"+s.mode,s.targets!==void 0)for(let n=0,i=s.targets.length;n<i;n++)e+=":"+ml(s.targets[n]);return e}function ml(s){let e="",t=Object.keys(s).sort();for(let n=0,i=t.length;n<i;n++)e+=t[n]+":"+s[t[n]]+";";return e}function kl(s){switch(s){case Int8Array:return 1/127;case Uint8Array:return 1/255;case Int16Array:return 1/32767;case Uint16Array:return 1/65535;default:throw new Error("THREE.GLTFLoader: Unsupported normalized accessor component type.")}}function vg(s){return s.search(/\.jpe?g($|\?)/i)>0||s.search(/^data\:image\/jpeg/)===0?"image/jpeg":s.search(/\.webp($|\?)/i)>0||s.search(/^data\:image\/webp/)===0?"image/webp":s.search(/\.ktx2($|\?)/i)>0||s.search(/^data\:image\/ktx2/)===0?"image/ktx2":"image/png"}var bg=new Ve,Hl=class{constructor(e={},t={}){this.json=e,this.extensions={},this.plugins={},this.options=t,this.cache=new fg,this.associations=new Map,this.primitiveCache={},this.nodeCache={},this.meshCache={refs:{},uses:{}},this.cameraCache={refs:{},uses:{}},this.lightCache={refs:{},uses:{}},this.sourceCache={},this.textureCache={},this.nodeNamesUsed={};let n=!1,i=-1,r=!1,o=-1;if(typeof navigator<"u"){let a=navigator.userAgent;n=/^((?!chrome|android).)*safari/i.test(a)===!0;let c=a.match(/Version\/(\d+)/);i=n&&c?parseInt(c[1],10):-1,r=a.indexOf("Firefox")>-1,o=r?a.match(/Firefox\/([0-9]+)\./)[1]:-1}typeof createImageBitmap>"u"||n&&i<17||r&&o<98?this.textureLoader=new Er(this.options.manager):this.textureLoader=new Rr(this.options.manager),this.textureLoader.setCrossOrigin(this.options.crossOrigin),this.textureLoader.setRequestHeader(this.options.requestHeader),this.fileLoader=new Ls(this.options.manager),this.fileLoader.setResponseType("arraybuffer"),this.options.crossOrigin==="use-credentials"&&this.fileLoader.setWithCredentials(!0)}setExtensions(e){this.extensions=e}setPlugins(e){this.plugins=e}parse(e,t){let n=this,i=this.json,r=this.extensions;this.cache.removeAll(),this.nodeCache={},this._invokeAll(function(o){return o._markDefs&&o._markDefs()}),Promise.all(this._invokeAll(function(o){return o.beforeRoot&&o.beforeRoot()})).then(function(){return Promise.all([n.getDependencies("scene"),n.getDependencies("animation"),n.getDependencies("camera")])}).then(function(o){let a={scene:o[0][i.scene||0],scenes:o[0],animations:o[1],cameras:o[2],asset:i.asset,parser:n,userData:{}};return Qi(r,a,i),Hn(a,i),Promise.all(n._invokeAll(function(c){return c.afterRoot&&c.afterRoot(a)})).then(function(){for(let c of a.scenes)c.updateMatrixWorld();e(a)})}).catch(t)}_markDefs(){let e=this.json.nodes||[],t=this.json.skins||[],n=this.json.meshes||[];for(let i=0,r=t.length;i<r;i++){let o=t[i].joints;for(let a=0,c=o.length;a<c;a++)e[o[a]].isBone=!0}for(let i=0,r=e.length;i<r;i++){let o=e[i];o.mesh!==void 0&&(this._addNodeRef(this.meshCache,o.mesh),o.skin!==void 0&&(n[o.mesh].isSkinnedMesh=!0)),o.camera!==void 0&&this._addNodeRef(this.cameraCache,o.camera)}}_addNodeRef(e,t){t!==void 0&&(e.refs[t]===void 0&&(e.refs[t]=e.uses[t]=0),e.refs[t]++)}_getNodeRef(e,t,n){if(e.refs[t]<=1)return n;let i=n.clone(),r=(o,a)=>{let c=this.associations.get(o);c!=null&&this.associations.set(a,c);for(let[l,d]of o.children.entries())r(d,a.children[l])};return r(n,i),i.name+="_instance_"+e.uses[t]++,i}_invokeOne(e){let t=Object.values(this.plugins);t.push(this);for(let n=0;n<t.length;n++){let i=e(t[n]);if(i)return i}return null}_invokeAll(e){let t=Object.values(this.plugins);t.unshift(this);let n=[];for(let i=0;i<t.length;i++){let r=e(t[i]);r&&n.push(r)}return n}getDependency(e,t){let n=e+":"+t,i=this.cache.get(n);if(!i){switch(e){case"scene":i=this.loadScene(t);break;case"node":i=this._invokeOne(function(r){return r.loadNode&&r.loadNode(t)});break;case"mesh":i=this._invokeOne(function(r){return r.loadMesh&&r.loadMesh(t)});break;case"accessor":i=this.loadAccessor(t);break;case"bufferView":i=this._invokeOne(function(r){return r.loadBufferView&&r.loadBufferView(t)});break;case"buffer":i=this.loadBuffer(t);break;case"material":i=this._invokeOne(function(r){return r.loadMaterial&&r.loadMaterial(t)});break;case"texture":i=this._invokeOne(function(r){return r.loadTexture&&r.loadTexture(t)});break;case"skin":i=this.loadSkin(t);break;case"animation":i=this._invokeOne(function(r){return r.loadAnimation&&r.loadAnimation(t)});break;case"camera":i=this.loadCamera(t);break;default:if(i=this._invokeOne(function(r){return r!=this&&r.getDependency&&r.getDependency(e,t)}),!i)throw new Error("Unknown type: "+e);break}this.cache.add(n,i)}return i}getDependencies(e){let t=this.cache.get(e);if(!t){let n=this,i=this.json[e+(e==="mesh"?"es":"s")]||[];t=Promise.all(i.map(function(r,o){return n.getDependency(e,o)})),this.cache.add(e,t)}return t}loadBuffer(e){let t=this.json.buffers[e],n=this.fileLoader;if(t.type&&t.type!=="arraybuffer")throw new Error("THREE.GLTFLoader: "+t.type+" buffer type is not supported.");if(t.uri===void 0&&e===0)return Promise.resolve(this.extensions[Ke.KHR_BINARY_GLTF].body);let i=this.options;return new Promise(function(r,o){n.load(ti.resolveURL(t.uri,i.path),r,void 0,function(){o(new Error('THREE.GLTFLoader: Failed to load buffer "'+t.uri+'".'))})})}loadBufferView(e){let t=this.json.bufferViews[e];return this.getDependency("buffer",t.buffer).then(function(n){let i=t.byteLength||0,r=t.byteOffset||0;return n.slice(r,r+i)})}loadAccessor(e){let t=this,n=this.json,i=this.json.accessors[e];if(i.bufferView===void 0&&i.sparse===void 0){let o=fl[i.type],a=js[i.componentType],c=i.normalized===!0,l=new a(i.count*o);return Promise.resolve(new yt(l,o,c))}let r=[];return i.bufferView!==void 0?r.push(this.getDependency("bufferView",i.bufferView)):r.push(null),i.sparse!==void 0&&(r.push(this.getDependency("bufferView",i.sparse.indices.bufferView)),r.push(this.getDependency("bufferView",i.sparse.values.bufferView))),Promise.all(r).then(function(o){let a=o[0],c=fl[i.type],l=js[i.componentType],d=l.BYTES_PER_ELEMENT,u=d*c,h=i.byteOffset||0,p=i.bufferView!==void 0?n.bufferViews[i.bufferView].byteStride:void 0,g=i.normalized===!0,_,m;if(p&&p!==u){let f=Math.floor(h/p),T="InterleavedBuffer:"+i.bufferView+":"+i.componentType+":"+f+":"+i.count,S=t.cache.get(T);S||(_=new l(a,f*p,i.count*p/d),S=new ws(_,p/d),t.cache.add(T,S)),m=new As(S,c,h%p/d,g)}else a===null?_=new l(i.count*c):_=new l(a,h,i.count*c),m=new yt(_,c,g);if(i.sparse!==void 0){let f=fl.SCALAR,T=js[i.sparse.indices.componentType],S=i.sparse.indices.byteOffset||0,v=i.sparse.values.byteOffset||0,w=new T(o[1],S,i.sparse.count*f),A=new l(o[2],v,i.sparse.count*c);a!==null&&(m=new yt(m.array.slice(),m.itemSize,m.normalized)),m.normalized=!1;for(let L=0,D=w.length;L<D;L++){let y=w[L];if(m.setX(y,A[L*c]),c>=2&&m.setY(y,A[L*c+1]),c>=3&&m.setZ(y,A[L*c+2]),c>=4&&m.setW(y,A[L*c+3]),c>=5)throw new Error("THREE.GLTFLoader: Unsupported itemSize in sparse BufferAttribute.")}m.normalized=g}return m})}loadTexture(e){let t=this.json,n=this.options,r=t.textures[e].source,o=t.images[r],a=this.textureLoader;if(o.uri){let c=n.manager.getHandler(o.uri);c!==null&&(a=c)}return this.loadTextureImage(e,r,a)}loadTextureImage(e,t,n){let i=this,r=this.json,o=r.textures[e],a=r.images[t],c=(a.uri||a.bufferView)+":"+o.sampler;if(this.textureCache[c])return this.textureCache[c];let l=this.loadImageSource(t,n).then(function(d){d.flipY=!1,d.name=o.name||a.name||"",d.name===""&&typeof a.uri=="string"&&a.uri.startsWith("data:image/")===!1&&(d.name=a.uri);let h=(r.samplers||{})[o.sampler]||{};return d.magFilter=fh[h.magFilter]||Vt,d.minFilter=fh[h.minFilter]||Rn,d.wrapS=ph[h.wrapS]||fi,d.wrapT=ph[h.wrapT]||fi,d.generateMipmaps=!d.isCompressedTexture&&d.minFilter!==Lt&&d.minFilter!==Vt,i.associations.set(d,{textures:e}),d}).catch(function(){return null});return this.textureCache[c]=l,l}loadImageSource(e,t){let n=this,i=this.json,r=this.options;if(this.sourceCache[e]!==void 0)return this.sourceCache[e].then(u=>u.clone());let o=i.images[e],a=self.URL||self.webkitURL,c=o.uri||"",l=!1;if(o.bufferView!==void 0)c=n.getDependency("bufferView",o.bufferView).then(function(u){l=!0;let h=new Blob([u],{type:o.mimeType});return c=a.createObjectURL(h),c});else if(o.uri===void 0)throw new Error("THREE.GLTFLoader: Image "+e+" is missing URI and bufferView");let d=Promise.resolve(c).then(function(u){return new Promise(function(h,p){let g=h;t.isImageBitmapLoader===!0&&(g=function(_){let m=new Tt(_);m.needsUpdate=!0,h(m)}),t.load(ti.resolveURL(u,r.path),g,void 0,p)})}).then(function(u){return l===!0&&a.revokeObjectURL(c),Hn(u,o),u.userData.mimeType=o.mimeType||vg(o.uri),u}).catch(function(u){throw console.error("THREE.GLTFLoader: Couldn't load texture",c),u});return this.sourceCache[e]=d,d}assignTexture(e,t,n,i){let r=this;return this.getDependency("texture",n.index).then(function(o){if(!o)return null;if(n.texCoord!==void 0&&n.texCoord>0&&(o=o.clone(),o.channel=n.texCoord),r.extensions[Ke.KHR_TEXTURE_TRANSFORM]){let a=n.extensions!==void 0?n.extensions[Ke.KHR_TEXTURE_TRANSFORM]:void 0;if(a){let c=r.associations.get(o);o=r.extensions[Ke.KHR_TEXTURE_TRANSFORM].extendTexture(o,a),r.associations.set(o,c)}}return i!==void 0&&(o.colorSpace=i),e[t]=o,o})}assignFinalMaterial(e){let t=e.geometry,n=e.material,i=t.attributes.tangent===void 0,r=t.attributes.color!==void 0,o=t.attributes.normal===void 0;if(e.isPoints){let a="PointsMaterial:"+n.uuid,c=this.cache.get(a);c||(c=new Ps,Yt.prototype.copy.call(c,n),c.color.copy(n.color),c.map=n.map,c.sizeAttenuation=!1,this.cache.add(a,c)),n=c}else if(e.isLine){let a="LineBasicMaterial:"+n.uuid,c=this.cache.get(a);c||(c=new Cs,Yt.prototype.copy.call(c,n),c.color.copy(n.color),c.map=n.map,this.cache.add(a,c)),n=c}if(i||r||o){let a="ClonedMaterial:"+n.uuid+":";i&&(a+="derivative-tangents:"),r&&(a+="vertex-colors:"),o&&(a+="flat-shading:");let c=this.cache.get(a);c||(c=n.clone(),r&&(c.vertexColors=!0),o&&(c.flatShading=!0),i&&(c.normalScale&&(c.normalScale.y*=-1),c.clearcoatNormalScale&&(c.clearcoatNormalScale.y*=-1)),this.cache.add(a,c),this.associations.set(c,this.associations.get(n))),n=c}e.material=n}getMaterialType(){return Fn}loadMaterial(e){let t=this,n=this.json,i=this.extensions,r=n.materials[e],o,a={},c=r.extensions||{},l=[];if(c[Ke.KHR_MATERIALS_UNLIT]){let u=i[Ke.KHR_MATERIALS_UNLIT];o=u.getMaterialType(),l.push(u.extendParams(a,r,t))}else{let u=r.pbrMetallicRoughness||{};if(a.color=new Be(1,1,1),a.opacity=1,Array.isArray(u.baseColorFactor)){let h=u.baseColorFactor;a.color.setRGB(h[0],h[1],h[2],Dt),a.opacity=h[3]}u.baseColorTexture!==void 0&&l.push(t.assignTexture(a,"map",u.baseColorTexture,Mt)),a.metalness=u.metallicFactor!==void 0?u.metallicFactor:1,a.roughness=u.roughnessFactor!==void 0?u.roughnessFactor:1,u.metallicRoughnessTexture!==void 0&&(l.push(t.assignTexture(a,"metalnessMap",u.metallicRoughnessTexture)),l.push(t.assignTexture(a,"roughnessMap",u.metallicRoughnessTexture))),o=this._invokeOne(function(h){return h.getMaterialType&&h.getMaterialType(e)}),l.push(Promise.all(this._invokeAll(function(h){return h.extendMaterialParams&&h.extendMaterialParams(e,a)})))}r.doubleSided===!0&&(a.side=mn);let d=r.alphaMode||pl.OPAQUE;if(d===pl.BLEND?(a.transparent=!0,a.depthWrite=!1):(a.transparent=!1,d===pl.MASK&&(a.alphaTest=r.alphaCutoff!==void 0?r.alphaCutoff:.5)),r.normalTexture!==void 0&&o!==Ut&&(l.push(t.assignTexture(a,"normalMap",r.normalTexture)),a.normalScale=new Fe(1,1),r.normalTexture.scale!==void 0)){let u=r.normalTexture.scale;a.normalScale.set(u,u)}if(r.occlusionTexture!==void 0&&o!==Ut&&(l.push(t.assignTexture(a,"aoMap",r.occlusionTexture)),r.occlusionTexture.strength!==void 0&&(a.aoMapIntensity=r.occlusionTexture.strength)),r.emissiveFactor!==void 0&&o!==Ut){let u=r.emissiveFactor;a.emissive=new Be().setRGB(u[0],u[1],u[2],Dt)}return r.emissiveTexture!==void 0&&o!==Ut&&l.push(t.assignTexture(a,"emissiveMap",r.emissiveTexture,Mt)),Promise.all(l).then(function(){let u=new o(a);return r.name&&(u.name=r.name),Hn(u,r),t.associations.set(u,{materials:e}),r.extensions&&Qi(i,u,r),u})}createUniqueName(e){let t=at.sanitizeNodeName(e||"");return t in this.nodeNamesUsed?t+"_"+ ++this.nodeNamesUsed[t]:(this.nodeNamesUsed[t]=0,t)}loadGeometries(e){let t=this,n=this.extensions,i=this.primitiveCache;function r(a){return n[Ke.KHR_DRACO_MESH_COMPRESSION].decodePrimitive(a,t).then(function(c){return mh(c,a,t)})}let o=[];for(let a=0,c=e.length;a<c;a++){let l=e[a],d=yg(l),u=i[d];if(u)o.push(u.promise);else{let h;l.extensions&&l.extensions[Ke.KHR_DRACO_MESH_COMPRESSION]?h=r(l):h=mh(new Gt,l,t),i[d]={primitive:l,promise:h},o.push(h)}}return Promise.all(o)}loadMesh(e){let t=this,n=this.json,i=this.extensions,r=n.meshes[e],o=r.primitives,a=[];for(let c=0,l=o.length;c<l;c++){let d=o[c].material===void 0?gg(this.cache):this.getDependency("material",o[c].material);a.push(d)}return a.push(t.loadGeometries(o)),Promise.all(a).then(function(c){let l=c.slice(0,c.length-1),d=c[c.length-1],u=[];for(let p=0,g=d.length;p<g;p++){let _=d[p],m=o[p],f,T=l[p];if(m.mode===_n.TRIANGLES||m.mode===_n.TRIANGLE_STRIP||m.mode===_n.TRIANGLE_FAN||m.mode===void 0)f=r.isSkinnedMesh===!0?new fr(_,T):new gt(_,T),f.isSkinnedMesh===!0&&f.normalizeSkinWeights(),m.mode===_n.TRIANGLE_STRIP?f.geometry=hl(f.geometry,Fr):m.mode===_n.TRIANGLE_FAN&&(f.geometry=hl(f.geometry,zs));else if(m.mode===_n.LINES)f=new gr(_,T);else if(m.mode===_n.LINE_STRIP)f=new ki(_,T);else if(m.mode===_n.LINE_LOOP)f=new _r(_,T);else if(m.mode===_n.POINTS)f=new xr(_,T);else throw new Error("THREE.GLTFLoader: Primitive mode unsupported: "+m.mode);Object.keys(f.geometry.morphAttributes).length>0&&xg(f,r),f.name=t.createUniqueName(r.name||"mesh_"+e),Hn(f,r),m.extensions&&Qi(i,f,m),t.assignFinalMaterial(f),u.push(f)}for(let p=0,g=u.length;p<g;p++)t.associations.set(u[p],{meshes:e,primitives:p});if(u.length===1)return r.extensions&&Qi(i,u[0],r),u[0];let h=new Bt;r.extensions&&Qi(i,h,r),t.associations.set(h,{meshes:e});for(let p=0,g=u.length;p<g;p++)h.add(u[p]);return h})}loadCamera(e){let t,n=this.json.cameras[e],i=n[n.type];if(!i){console.warn("THREE.GLTFLoader: Missing camera parameters.");return}return n.type==="perspective"?t=new Et(an.radToDeg(i.yfov),i.aspectRatio||1,i.znear||1,i.zfar||2e6):n.type==="orthographic"&&(t=new Gi(-i.xmag,i.xmag,i.ymag,-i.ymag,i.znear,i.zfar)),n.name&&(t.name=this.createUniqueName(n.name)),Hn(t,n),Promise.resolve(t)}loadSkin(e){let t=this.json.skins[e],n=[];for(let i=0,r=t.joints.length;i<r;i++)n.push(this._loadNodeShallow(t.joints[i]));return t.inverseBindMatrices!==void 0?n.push(this.getDependency("accessor",t.inverseBindMatrices)):n.push(null),Promise.all(n).then(function(i){let r=i.pop(),o=i,a=[],c=[];for(let l=0,d=o.length;l<d;l++){let u=o[l];if(u){a.push(u);let h=new Ve;r!==null&&h.fromArray(r.array,l*16),c.push(h)}else console.warn('THREE.GLTFLoader: Joint "%s" could not be found.',t.joints[l])}return new zi(a,c)})}loadAnimation(e){let t=this.json,n=this,i=t.animations[e],r=i.name?i.name:"animation_"+e,o=[],a=[],c=[],l=[],d=[];for(let u=0,h=i.channels.length;u<h;u++){let p=i.channels[u],g=i.samplers[p.sampler],_=p.target,m=_.node,f=i.parameters!==void 0?i.parameters[g.input]:g.input,T=i.parameters!==void 0?i.parameters[g.output]:g.output;_.node!==void 0&&(o.push(this.getDependency("node",m)),a.push(this.getDependency("accessor",f)),c.push(this.getDependency("accessor",T)),l.push(g),d.push(_))}return Promise.all([Promise.all(o),Promise.all(a),Promise.all(c),Promise.all(l),Promise.all(d)]).then(function(u){let h=u[0],p=u[1],g=u[2],_=u[3],m=u[4],f=[];for(let S=0,v=h.length;S<v;S++){let w=h[S],A=p[S],L=g[S],D=_[S],y=m[S];if(w===void 0)continue;w.updateMatrix&&w.updateMatrix();let b=n._createAnimationTracks(w,A,L,D,y);if(b)for(let C=0;C<b.length;C++)f.push(b[C])}let T=new fn(r,void 0,f);return Hn(T,i),T})}createNodeMesh(e){let t=this.json,n=this,i=t.nodes[e];return i.mesh===void 0?null:n.getDependency("mesh",i.mesh).then(function(r){let o=n._getNodeRef(n.meshCache,i.mesh,r);return i.weights!==void 0&&o.traverse(function(a){if(a.isMesh)for(let c=0,l=i.weights.length;c<l;c++)a.morphTargetInfluences[c]=i.weights[c]}),o})}loadNode(e){let t=this.json,n=this,i=t.nodes[e],r=n._loadNodeShallow(e),o=[],a=i.children||[];for(let l=0,d=a.length;l<d;l++)o.push(n.getDependency("node",a[l]));let c=i.skin===void 0?Promise.resolve(null):n.getDependency("skin",i.skin);return Promise.all([r,Promise.all(o),c]).then(function(l){let d=l[0],u=l[1],h=l[2];h!==null&&d.traverse(function(p){p.isSkinnedMesh&&p.bind(h,bg)});for(let p=0,g=u.length;p<g;p++)d.add(u[p]);return d})}_loadNodeShallow(e){let t=this.json,n=this.extensions,i=this;if(this.nodeCache[e]!==void 0)return this.nodeCache[e];let r=t.nodes[e],o=r.name?i.createUniqueName(r.name):"",a=[],c=i._invokeOne(function(l){return l.createNodeMesh&&l.createNodeMesh(e)});return c&&a.push(c),r.camera!==void 0&&a.push(i.getDependency("camera",r.camera).then(function(l){return i._getNodeRef(i.cameraCache,r.camera,l)})),i._invokeAll(function(l){return l.createNodeAttachment&&l.createNodeAttachment(e)}).forEach(function(l){a.push(l)}),this.nodeCache[e]=Promise.all(a).then(function(l){let d;if(r.isBone===!0?d=new pi:l.length>1?d=new Bt:l.length===1?d=l[0]:d=new mt,d!==l[0])for(let u=0,h=l.length;u<h;u++)d.add(l[u]);if(r.name&&(d.userData.name=r.name,d.name=o),Hn(d,r),r.extensions&&Qi(n,d,r),r.matrix!==void 0){let u=new Ve;u.fromArray(r.matrix),d.applyMatrix4(u)}else r.translation!==void 0&&d.position.fromArray(r.translation),r.rotation!==void 0&&d.quaternion.fromArray(r.rotation),r.scale!==void 0&&d.scale.fromArray(r.scale);if(!i.associations.has(d))i.associations.set(d,{});else if(r.mesh!==void 0&&i.meshCache.refs[r.mesh]>1){let u=i.associations.get(d);i.associations.set(d,{...u})}return i.associations.get(d).nodes=e,d}),this.nodeCache[e]}loadScene(e){let t=this.extensions,n=this.json.scenes[e],i=this,r=new Bt;n.name&&(r.name=i.createUniqueName(n.name)),Hn(r,n),n.extensions&&Qi(t,r,n);let o=n.nodes||[],a=[];for(let c=0,l=o.length;c<l;c++)a.push(i.getDependency("node",o[c]));return Promise.all(a).then(function(c){for(let d=0,u=c.length;d<u;d++)r.add(c[d]);let l=d=>{let u=new Map;for(let[h,p]of i.associations)(h instanceof Yt||h instanceof Tt)&&u.set(h,p);return d.traverse(h=>{let p=i.associations.get(h);p!=null&&u.set(h,p)}),u};return i.associations=l(r),r})}_createAnimationTracks(e,t,n,i,r){let o=[],a=e.name?e.name:e.uuid,c=[];bi[r.path]===bi.weights?e.traverse(function(h){h.morphTargetInfluences&&c.push(h.name?h.name:h.uuid)}):c.push(a);let l;switch(bi[r.path]){case bi.weights:l=On;break;case bi.rotation:l=jt;break;case bi.translation:case bi.scale:l=Jt;break;default:switch(n.itemSize){case 1:l=On;break;case 2:case 3:default:l=Jt;break}break}let d=i.interpolation!==void 0?mg[i.interpolation]:Fi,u=this._getArrayFromAccessor(n);for(let h=0,p=c.length;h<p;h++){let g=new l(c[h]+"."+bi[r.path],t.array,u,d);i.interpolation==="CUBICSPLINE"&&this._createCubicSplineTrackInterpolant(g),o.push(g)}return o}_getArrayFromAccessor(e){let t=e.array;if(e.normalized){let n=kl(t.constructor),i=new Float32Array(t.length);for(let r=0,o=t.length;r<o;r++)i[r]=t[r]*n;t=i}return t}_createCubicSplineTrackInterpolant(e){e.createInterpolant=function(n){let i=this instanceof jt?Bl:Oa;return new i(this.times,this.values,this.getValueSize()/3,n)},e.createInterpolant.isInterpolantFactoryMethodGLTFCubicSpline=!0}};function Mg(s,e,t){let n=e.attributes,i=new Nt;if(n.POSITION!==void 0){let a=t.json.accessors[n.POSITION],c=a.min,l=a.max;if(c!==void 0&&l!==void 0){if(i.set(new I(c[0],c[1],c[2]),new I(l[0],l[1],l[2])),a.normalized){let d=kl(js[a.componentType]);i.min.multiplyScalar(d),i.max.multiplyScalar(d)}}else{console.warn("THREE.GLTFLoader: Missing min/max properties for accessor POSITION.");return}}else return;let r=e.targets;if(r!==void 0){let a=new I,c=new I;for(let l=0,d=r.length;l<d;l++){let u=r[l];if(u.POSITION!==void 0){let h=t.json.accessors[u.POSITION],p=h.min,g=h.max;if(p!==void 0&&g!==void 0){if(c.setX(Math.max(Math.abs(p[0]),Math.abs(g[0]))),c.setY(Math.max(Math.abs(p[1]),Math.abs(g[1]))),c.setZ(Math.max(Math.abs(p[2]),Math.abs(g[2]))),h.normalized){let _=kl(js[h.componentType]);c.multiplyScalar(_)}a.max(c)}else console.warn("THREE.GLTFLoader: Missing min/max properties for accessor POSITION.")}}i.expandByVector(a)}s.boundingBox=i;let o=new qt;i.getCenter(o.center),o.radius=i.min.distanceTo(i.max)/2,s.boundingSphere=o}function mh(s,e,t){let n=e.attributes,i=[];function r(o,a){return t.getDependency("accessor",o).then(function(c){s.setAttribute(a,c)})}for(let o in n){let a=zl[o]||o.toLowerCase();a in s.attributes||i.push(r(n[o],a))}if(e.indices!==void 0&&!s.index){let o=t.getDependency("accessor",e.indices).then(function(a){s.setIndex(a)});i.push(o)}return $e.workingColorSpace!==Dt&&"COLOR_0"in n&&console.warn(`THREE.GLTFLoader: Converting vertex colors from "srgb-linear" to "${$e.workingColorSpace}" not supported.`),Hn(s,e),Mg(s,e,t),Promise.all(i).then(function(){return e.targets!==void 0?_g(s,e.targets,t):s})}var _h={type:"change"},Gl={type:"start"},yh={type:"end"},Ba=new Kn,xh=new hn,Sg=Math.cos(70*an.DEG2RAD),Rt=new I,$t=2*Math.PI,ct={NONE:-1,ROTATE:0,DOLLY:1,PAN:2,TOUCH_ROTATE:3,TOUCH_PAN:4,TOUCH_DOLLY_PAN:5,TOUCH_DOLLY_ROTATE:6},Vl=1e-6,za=class extends Cr{constructor(e,t=null){super(e,t),this.state=ct.NONE,this.target=new I,this.cursor=new I,this.minDistance=0,this.maxDistance=1/0,this.minZoom=0,this.maxZoom=1/0,this.minTargetRadius=0,this.maxTargetRadius=1/0,this.minPolarAngle=0,this.maxPolarAngle=Math.PI,this.minAzimuthAngle=-1/0,this.maxAzimuthAngle=1/0,this.enableDamping=!1,this.dampingFactor=.05,this.enableZoom=!0,this.zoomSpeed=1,this.enableRotate=!0,this.rotateSpeed=1,this.keyRotateSpeed=1,this.enablePan=!0,this.panSpeed=1,this.screenSpacePanning=!0,this.keyPanSpeed=7,this.zoomToCursor=!1,this.autoRotate=!1,this.autoRotateSpeed=2,this.keys={LEFT:"ArrowLeft",UP:"ArrowUp",RIGHT:"ArrowRight",BOTTOM:"ArrowDown"},this.mouseButtons={LEFT:xi.ROTATE,MIDDLE:xi.DOLLY,RIGHT:xi.PAN},this.touches={ONE:yi.ROTATE,TWO:yi.DOLLY_PAN},this.target0=this.target.clone(),this.position0=this.object.position.clone(),this.zoom0=this.object.zoom,this._domElementKeyEvents=null,this._lastPosition=new I,this._lastQuaternion=new qe,this._lastTargetPosition=new I,this._quat=new qe().setFromUnitVectors(e.up,new I(0,1,0)),this._quatInverse=this._quat.clone().invert(),this._spherical=new Ds,this._sphericalDelta=new Ds,this._scale=1,this._panOffset=new I,this._rotateStart=new Fe,this._rotateEnd=new Fe,this._rotateDelta=new Fe,this._panStart=new Fe,this._panEnd=new Fe,this._panDelta=new Fe,this._dollyStart=new Fe,this._dollyEnd=new Fe,this._dollyDelta=new Fe,this._dollyDirection=new I,this._mouse=new Fe,this._performCursorZoom=!1,this._pointers=[],this._pointerPositions={},this._controlActive=!1,this._onPointerMove=Tg.bind(this),this._onPointerDown=Eg.bind(this),this._onPointerUp=wg.bind(this),this._onContextMenu=Dg.bind(this),this._onMouseWheel=Cg.bind(this),this._onKeyDown=Pg.bind(this),this._onTouchStart=Ig.bind(this),this._onTouchMove=Lg.bind(this),this._onMouseDown=Ag.bind(this),this._onMouseMove=Rg.bind(this),this._interceptControlDown=Ng.bind(this),this._interceptControlUp=Ug.bind(this),this.domElement!==null&&this.connect(this.domElement),this.update()}connect(e){super.connect(e),this.domElement.addEventListener("pointerdown",this._onPointerDown),this.domElement.addEventListener("pointercancel",this._onPointerUp),this.domElement.addEventListener("contextmenu",this._onContextMenu),this.domElement.addEventListener("wheel",this._onMouseWheel,{passive:!1}),this.domElement.getRootNode().addEventListener("keydown",this._interceptControlDown,{passive:!0,capture:!0}),this.domElement.style.touchAction="none"}disconnect(){this.domElement.removeEventListener("pointerdown",this._onPointerDown),this.domElement.removeEventListener("pointermove",this._onPointerMove),this.domElement.removeEventListener("pointerup",this._onPointerUp),this.domElement.removeEventListener("pointercancel",this._onPointerUp),this.domElement.removeEventListener("wheel",this._onMouseWheel),this.domElement.removeEventListener("contextmenu",this._onContextMenu),this.stopListenToKeyEvents(),this.domElement.getRootNode().removeEventListener("keydown",this._interceptControlDown,{capture:!0}),this.domElement.style.touchAction="auto"}dispose(){this.disconnect()}getPolarAngle(){return this._spherical.phi}getAzimuthalAngle(){return this._spherical.theta}getDistance(){return this.object.position.distanceTo(this.target)}listenToKeyEvents(e){e.addEventListener("keydown",this._onKeyDown),this._domElementKeyEvents=e}stopListenToKeyEvents(){this._domElementKeyEvents!==null&&(this._domElementKeyEvents.removeEventListener("keydown",this._onKeyDown),this._domElementKeyEvents=null)}saveState(){this.target0.copy(this.target),this.position0.copy(this.object.position),this.zoom0=this.object.zoom}reset(){this.target.copy(this.target0),this.object.position.copy(this.position0),this.object.zoom=this.zoom0,this.object.updateProjectionMatrix(),this.dispatchEvent(_h),this.update(),this.state=ct.NONE}update(e=null){let t=this.object.position;Rt.copy(t).sub(this.target),Rt.applyQuaternion(this._quat),this._spherical.setFromVector3(Rt),this.autoRotate&&this.state===ct.NONE&&this._rotateLeft(this._getAutoRotationAngle(e)),this.enableDamping?(this._spherical.theta+=this._sphericalDelta.theta*this.dampingFactor,this._spherical.phi+=this._sphericalDelta.phi*this.dampingFactor):(this._spherical.theta+=this._sphericalDelta.theta,this._spherical.phi+=this._sphericalDelta.phi);let n=this.minAzimuthAngle,i=this.maxAzimuthAngle;isFinite(n)&&isFinite(i)&&(n<-Math.PI?n+=$t:n>Math.PI&&(n-=$t),i<-Math.PI?i+=$t:i>Math.PI&&(i-=$t),n<=i?this._spherical.theta=Math.max(n,Math.min(i,this._spherical.theta)):this._spherical.theta=this._spherical.theta>(n+i)/2?Math.max(n,this._spherical.theta):Math.min(i,this._spherical.theta)),this._spherical.phi=Math.max(this.minPolarAngle,Math.min(this.maxPolarAngle,this._spherical.phi)),this._spherical.makeSafe(),this.enableDamping===!0?this.target.addScaledVector(this._panOffset,this.dampingFactor):this.target.add(this._panOffset),this.target.sub(this.cursor),this.target.clampLength(this.minTargetRadius,this.maxTargetRadius),this.target.add(this.cursor);let r=!1;if(this.zoomToCursor&&this._performCursorZoom||this.object.isOrthographicCamera)this._spherical.radius=this._clampDistance(this._spherical.radius);else{let o=this._spherical.radius;this._spherical.radius=this._clampDistance(this._spherical.radius*this._scale),r=o!=this._spherical.radius}if(Rt.setFromSpherical(this._spherical),Rt.applyQuaternion(this._quatInverse),t.copy(this.target).add(Rt),this.object.lookAt(this.target),this.enableDamping===!0?(this._sphericalDelta.theta*=1-this.dampingFactor,this._sphericalDelta.phi*=1-this.dampingFactor,this._panOffset.multiplyScalar(1-this.dampingFactor)):(this._sphericalDelta.set(0,0,0),this._panOffset.set(0,0,0)),this.zoomToCursor&&this._performCursorZoom){let o=null;if(this.object.isPerspectiveCamera){let a=Rt.length();o=this._clampDistance(a*this._scale);let c=a-o;this.object.position.addScaledVector(this._dollyDirection,c),this.object.updateMatrixWorld(),r=!!c}else if(this.object.isOrthographicCamera){let a=new I(this._mouse.x,this._mouse.y,0);a.unproject(this.object);let c=this.object.zoom;this.object.zoom=Math.max(this.minZoom,Math.min(this.maxZoom,this.object.zoom/this._scale)),this.object.updateProjectionMatrix(),r=c!==this.object.zoom;let l=new I(this._mouse.x,this._mouse.y,0);l.unproject(this.object),this.object.position.sub(l).add(a),this.object.updateMatrixWorld(),o=Rt.length()}else console.warn("WARNING: OrbitControls.js encountered an unknown camera type - zoom to cursor disabled."),this.zoomToCursor=!1;o!==null&&(this.screenSpacePanning?this.target.set(0,0,-1).transformDirection(this.object.matrix).multiplyScalar(o).add(this.object.position):(Ba.origin.copy(this.object.position),Ba.direction.set(0,0,-1).transformDirection(this.object.matrix),Math.abs(this.object.up.dot(Ba.direction))<Sg?this.object.lookAt(this.target):(xh.setFromNormalAndCoplanarPoint(this.object.up,this.target),Ba.intersectPlane(xh,this.target))))}else if(this.object.isOrthographicCamera){let o=this.object.zoom;this.object.zoom=Math.max(this.minZoom,Math.min(this.maxZoom,this.object.zoom/this._scale)),o!==this.object.zoom&&(this.object.updateProjectionMatrix(),r=!0)}return this._scale=1,this._performCursorZoom=!1,r||this._lastPosition.distanceToSquared(this.object.position)>Vl||8*(1-this._lastQuaternion.dot(this.object.quaternion))>Vl||this._lastTargetPosition.distanceToSquared(this.target)>Vl?(this.dispatchEvent(_h),this._lastPosition.copy(this.object.position),this._lastQuaternion.copy(this.object.quaternion),this._lastTargetPosition.copy(this.target),!0):!1}_getAutoRotationAngle(e){return e!==null?$t/60*this.autoRotateSpeed*e:$t/60/60*this.autoRotateSpeed}_getZoomScale(e){let t=Math.abs(e*.01);return Math.pow(.95,this.zoomSpeed*t)}_rotateLeft(e){this._sphericalDelta.theta-=e}_rotateUp(e){this._sphericalDelta.phi-=e}_panLeft(e,t){Rt.setFromMatrixColumn(t,0),Rt.multiplyScalar(-e),this._panOffset.add(Rt)}_panUp(e,t){this.screenSpacePanning===!0?Rt.setFromMatrixColumn(t,1):(Rt.setFromMatrixColumn(t,0),Rt.crossVectors(this.object.up,Rt)),Rt.multiplyScalar(e),this._panOffset.add(Rt)}_pan(e,t){let n=this.domElement;if(this.object.isPerspectiveCamera){let i=this.object.position;Rt.copy(i).sub(this.target);let r=Rt.length();r*=Math.tan(this.object.fov/2*Math.PI/180),this._panLeft(2*e*r/n.clientHeight,this.object.matrix),this._panUp(2*t*r/n.clientHeight,this.object.matrix)}else this.object.isOrthographicCamera?(this._panLeft(e*(this.object.right-this.object.left)/this.object.zoom/n.clientWidth,this.object.matrix),this._panUp(t*(this.object.top-this.object.bottom)/this.object.zoom/n.clientHeight,this.object.matrix)):(console.warn("WARNING: OrbitControls.js encountered an unknown camera type - pan disabled."),this.enablePan=!1)}_dollyOut(e){this.object.isPerspectiveCamera||this.object.isOrthographicCamera?this._scale/=e:(console.warn("WARNING: OrbitControls.js encountered an unknown camera type - dolly/zoom disabled."),this.enableZoom=!1)}_dollyIn(e){this.object.isPerspectiveCamera||this.object.isOrthographicCamera?this._scale*=e:(console.warn("WARNING: OrbitControls.js encountered an unknown camera type - dolly/zoom disabled."),this.enableZoom=!1)}_updateZoomParameters(e,t){if(!this.zoomToCursor)return;this._performCursorZoom=!0;let n=this.domElement.getBoundingClientRect(),i=e-n.left,r=t-n.top,o=n.width,a=n.height;this._mouse.x=i/o*2-1,this._mouse.y=-(r/a)*2+1,this._dollyDirection.set(this._mouse.x,this._mouse.y,1).unproject(this.object).sub(this.object.position).normalize()}_clampDistance(e){return Math.max(this.minDistance,Math.min(this.maxDistance,e))}_handleMouseDownRotate(e){this._rotateStart.set(e.clientX,e.clientY)}_handleMouseDownDolly(e){this._updateZoomParameters(e.clientX,e.clientX),this._dollyStart.set(e.clientX,e.clientY)}_handleMouseDownPan(e){this._panStart.set(e.clientX,e.clientY)}_handleMouseMoveRotate(e){this._rotateEnd.set(e.clientX,e.clientY),this._rotateDelta.subVectors(this._rotateEnd,this._rotateStart).multiplyScalar(this.rotateSpeed);let t=this.domElement;this._rotateLeft($t*this._rotateDelta.x/t.clientHeight),this._rotateUp($t*this._rotateDelta.y/t.clientHeight),this._rotateStart.copy(this._rotateEnd),this.update()}_handleMouseMoveDolly(e){this._dollyEnd.set(e.clientX,e.clientY),this._dollyDelta.subVectors(this._dollyEnd,this._dollyStart),this._dollyDelta.y>0?this._dollyOut(this._getZoomScale(this._dollyDelta.y)):this._dollyDelta.y<0&&this._dollyIn(this._getZoomScale(this._dollyDelta.y)),this._dollyStart.copy(this._dollyEnd),this.update()}_handleMouseMovePan(e){this._panEnd.set(e.clientX,e.clientY),this._panDelta.subVectors(this._panEnd,this._panStart).multiplyScalar(this.panSpeed),this._pan(this._panDelta.x,this._panDelta.y),this._panStart.copy(this._panEnd),this.update()}_handleMouseWheel(e){this._updateZoomParameters(e.clientX,e.clientY),e.deltaY<0?this._dollyIn(this._getZoomScale(e.deltaY)):e.deltaY>0&&this._dollyOut(this._getZoomScale(e.deltaY)),this.update()}_handleKeyDown(e){let t=!1;switch(e.code){case this.keys.UP:e.ctrlKey||e.metaKey||e.shiftKey?this.enableRotate&&this._rotateUp($t*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(0,this.keyPanSpeed),t=!0;break;case this.keys.BOTTOM:e.ctrlKey||e.metaKey||e.shiftKey?this.enableRotate&&this._rotateUp(-$t*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(0,-this.keyPanSpeed),t=!0;break;case this.keys.LEFT:e.ctrlKey||e.metaKey||e.shiftKey?this.enableRotate&&this._rotateLeft($t*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(this.keyPanSpeed,0),t=!0;break;case this.keys.RIGHT:e.ctrlKey||e.metaKey||e.shiftKey?this.enableRotate&&this._rotateLeft(-$t*this.keyRotateSpeed/this.domElement.clientHeight):this.enablePan&&this._pan(-this.keyPanSpeed,0),t=!0;break}t&&(e.preventDefault(),this.update())}_handleTouchStartRotate(e){if(this._pointers.length===1)this._rotateStart.set(e.pageX,e.pageY);else{let t=this._getSecondPointerPosition(e),n=.5*(e.pageX+t.x),i=.5*(e.pageY+t.y);this._rotateStart.set(n,i)}}_handleTouchStartPan(e){if(this._pointers.length===1)this._panStart.set(e.pageX,e.pageY);else{let t=this._getSecondPointerPosition(e),n=.5*(e.pageX+t.x),i=.5*(e.pageY+t.y);this._panStart.set(n,i)}}_handleTouchStartDolly(e){let t=this._getSecondPointerPosition(e),n=e.pageX-t.x,i=e.pageY-t.y,r=Math.sqrt(n*n+i*i);this._dollyStart.set(0,r)}_handleTouchStartDollyPan(e){this.enableZoom&&this._handleTouchStartDolly(e),this.enablePan&&this._handleTouchStartPan(e)}_handleTouchStartDollyRotate(e){this.enableZoom&&this._handleTouchStartDolly(e),this.enableRotate&&this._handleTouchStartRotate(e)}_handleTouchMoveRotate(e){if(this._pointers.length==1)this._rotateEnd.set(e.pageX,e.pageY);else{let n=this._getSecondPointerPosition(e),i=.5*(e.pageX+n.x),r=.5*(e.pageY+n.y);this._rotateEnd.set(i,r)}this._rotateDelta.subVectors(this._rotateEnd,this._rotateStart).multiplyScalar(this.rotateSpeed);let t=this.domElement;this._rotateLeft($t*this._rotateDelta.x/t.clientHeight),this._rotateUp($t*this._rotateDelta.y/t.clientHeight),this._rotateStart.copy(this._rotateEnd)}_handleTouchMovePan(e){if(this._pointers.length===1)this._panEnd.set(e.pageX,e.pageY);else{let t=this._getSecondPointerPosition(e),n=.5*(e.pageX+t.x),i=.5*(e.pageY+t.y);this._panEnd.set(n,i)}this._panDelta.subVectors(this._panEnd,this._panStart).multiplyScalar(this.panSpeed),this._pan(this._panDelta.x,this._panDelta.y),this._panStart.copy(this._panEnd)}_handleTouchMoveDolly(e){let t=this._getSecondPointerPosition(e),n=e.pageX-t.x,i=e.pageY-t.y,r=Math.sqrt(n*n+i*i);this._dollyEnd.set(0,r),this._dollyDelta.set(0,Math.pow(this._dollyEnd.y/this._dollyStart.y,this.zoomSpeed)),this._dollyOut(this._dollyDelta.y),this._dollyStart.copy(this._dollyEnd);let o=(e.pageX+t.x)*.5,a=(e.pageY+t.y)*.5;this._updateZoomParameters(o,a)}_handleTouchMoveDollyPan(e){this.enableZoom&&this._handleTouchMoveDolly(e),this.enablePan&&this._handleTouchMovePan(e)}_handleTouchMoveDollyRotate(e){this.enableZoom&&this._handleTouchMoveDolly(e),this.enableRotate&&this._handleTouchMoveRotate(e)}_addPointer(e){this._pointers.push(e.pointerId)}_removePointer(e){delete this._pointerPositions[e.pointerId];for(let t=0;t<this._pointers.length;t++)if(this._pointers[t]==e.pointerId){this._pointers.splice(t,1);return}}_isTrackingPointer(e){for(let t=0;t<this._pointers.length;t++)if(this._pointers[t]==e.pointerId)return!0;return!1}_trackPointer(e){let t=this._pointerPositions[e.pointerId];t===void 0&&(t=new Fe,this._pointerPositions[e.pointerId]=t),t.set(e.pageX,e.pageY)}_getSecondPointerPosition(e){let t=e.pointerId===this._pointers[0]?this._pointers[1]:this._pointers[0];return this._pointerPositions[t]}_customWheelEvent(e){let t=e.deltaMode,n={clientX:e.clientX,clientY:e.clientY,deltaY:e.deltaY};switch(t){case 1:n.deltaY*=16;break;case 2:n.deltaY*=100;break}return e.ctrlKey&&!this._controlActive&&(n.deltaY*=10),n}};function Eg(s){this.enabled!==!1&&(this._pointers.length===0&&(this.domElement.setPointerCapture(s.pointerId),this.domElement.addEventListener("pointermove",this._onPointerMove),this.domElement.addEventListener("pointerup",this._onPointerUp)),!this._isTrackingPointer(s)&&(this._addPointer(s),s.pointerType==="touch"?this._onTouchStart(s):this._onMouseDown(s)))}function Tg(s){this.enabled!==!1&&(s.pointerType==="touch"?this._onTouchMove(s):this._onMouseMove(s))}function wg(s){switch(this._removePointer(s),this._pointers.length){case 0:this.domElement.releasePointerCapture(s.pointerId),this.domElement.removeEventListener("pointermove",this._onPointerMove),this.domElement.removeEventListener("pointerup",this._onPointerUp),this.dispatchEvent(yh),this.state=ct.NONE;break;case 1:let e=this._pointers[0],t=this._pointerPositions[e];this._onTouchStart({pointerId:e,pageX:t.x,pageY:t.y});break}}function Ag(s){let e;switch(s.button){case 0:e=this.mouseButtons.LEFT;break;case 1:e=this.mouseButtons.MIDDLE;break;case 2:e=this.mouseButtons.RIGHT;break;default:e=-1}switch(e){case xi.DOLLY:if(this.enableZoom===!1)return;this._handleMouseDownDolly(s),this.state=ct.DOLLY;break;case xi.ROTATE:if(s.ctrlKey||s.metaKey||s.shiftKey){if(this.enablePan===!1)return;this._handleMouseDownPan(s),this.state=ct.PAN}else{if(this.enableRotate===!1)return;this._handleMouseDownRotate(s),this.state=ct.ROTATE}break;case xi.PAN:if(s.ctrlKey||s.metaKey||s.shiftKey){if(this.enableRotate===!1)return;this._handleMouseDownRotate(s),this.state=ct.ROTATE}else{if(this.enablePan===!1)return;this._handleMouseDownPan(s),this.state=ct.PAN}break;default:this.state=ct.NONE}this.state!==ct.NONE&&this.dispatchEvent(Gl)}function Rg(s){switch(this.state){case ct.ROTATE:if(this.enableRotate===!1)return;this._handleMouseMoveRotate(s);break;case ct.DOLLY:if(this.enableZoom===!1)return;this._handleMouseMoveDolly(s);break;case ct.PAN:if(this.enablePan===!1)return;this._handleMouseMovePan(s);break}}function Cg(s){this.enabled===!1||this.enableZoom===!1||this.state!==ct.NONE||(s.preventDefault(),this.dispatchEvent(Gl),this._handleMouseWheel(this._customWheelEvent(s)),this.dispatchEvent(yh))}function Pg(s){this.enabled!==!1&&this._handleKeyDown(s)}function Ig(s){switch(this._trackPointer(s),this._pointers.length){case 1:switch(this.touches.ONE){case yi.ROTATE:if(this.enableRotate===!1)return;this._handleTouchStartRotate(s),this.state=ct.TOUCH_ROTATE;break;case yi.PAN:if(this.enablePan===!1)return;this._handleTouchStartPan(s),this.state=ct.TOUCH_PAN;break;default:this.state=ct.NONE}break;case 2:switch(this.touches.TWO){case yi.DOLLY_PAN:if(this.enableZoom===!1&&this.enablePan===!1)return;this._handleTouchStartDollyPan(s),this.state=ct.TOUCH_DOLLY_PAN;break;case yi.DOLLY_ROTATE:if(this.enableZoom===!1&&this.enableRotate===!1)return;this._handleTouchStartDollyRotate(s),this.state=ct.TOUCH_DOLLY_ROTATE;break;default:this.state=ct.NONE}break;default:this.state=ct.NONE}this.state!==ct.NONE&&this.dispatchEvent(Gl)}function Lg(s){switch(this._trackPointer(s),this.state){case ct.TOUCH_ROTATE:if(this.enableRotate===!1)return;this._handleTouchMoveRotate(s),this.update();break;case ct.TOUCH_PAN:if(this.enablePan===!1)return;this._handleTouchMovePan(s),this.update();break;case ct.TOUCH_DOLLY_PAN:if(this.enableZoom===!1&&this.enablePan===!1)return;this._handleTouchMoveDollyPan(s),this.update();break;case ct.TOUCH_DOLLY_ROTATE:if(this.enableZoom===!1&&this.enableRotate===!1)return;this._handleTouchMoveDollyRotate(s),this.update();break;default:this.state=ct.NONE}}function Dg(s){this.enabled!==!1&&s.preventDefault()}function Ng(s){s.key==="Control"&&(this._controlActive=!0,this.domElement.getRootNode().addEventListener("keyup",this._interceptControlUp,{passive:!0,capture:!0}))}function Ug(s){s.key==="Control"&&(this._controlActive=!1,this.domElement.getRootNode().removeEventListener("keyup",this._interceptControlUp,{passive:!0,capture:!0}))}function Fg(s,e){let t=s.getObjectByName("Pesa_rusa_\xB7_traslaci\xF3n"),n=s.getObjectByName("wristR");if(!t||!n)throw new Error("Figure-eight grip nodes are missing");let i=e.tracks.find(w=>w.name===t.name+".position"),r=e.tracks.find(w=>w.name===t.name+".quaternion");if(!i||!r)throw new Error("Figure-eight grip tracks are missing");let o=new _i(s),a=o.clipAction(e).setLoop(qi,1).play();function c(w){a.time=Math.min(w,e.duration-1e-7),o.update(0),s.updateMatrixWorld(!0)}function l(w){c(w*e.duration);let A=n.getWorldQuaternion(new qe).invert();return{p:n.worldToLocal(t.getWorldPosition(new I)),q:A.multiply(t.getWorldQuaternion(new qe))}}let d=l(.803),u=l(.825),h=Array.from(new Set([...i.times,...r.times,...Array.from({length:Math.ceil(e.duration*240)+1},(w,A)=>Math.min(A/240,e.duration))])).sort((w,A)=>w-A),p=i.createInterpolant(),g=r.createInterpolant(),_=[],m=[],f=w=>(w=Math.min(1,Math.max(0,w)),w*w*(3-2*w));for(let w of h){let A=w/e.duration,L=new I().fromArray(p.evaluate(w)),D=new qe().fromArray(g.evaluate(w)).normalize();if(A>.787&&A<.849){c(w);let y=f((A-.803)/.022),b=f((A-.787)/.018)*f((.849-A)/.03),C=d.p.clone().lerp(u.p,y),F=d.q.clone().slerp(u.q,y),H=t.parent.worldToLocal(n.localToWorld(C)),V=t.parent.getWorldQuaternion(new qe).invert().multiply(n.getWorldQuaternion(new qe).multiply(F));L.lerp(H,b),D.slerp(V,b)}_.push(...L.toArray()),m.push(...D.toArray())}o.stopAllAction(),o.uncacheRoot(s);let T=.045,S=w=>w+T*f((w/e.duration-.795)/.04),v=e.tracks.map(w=>w===i?new Jt(w.name,h,_):w===r?new jt(w.name,h,m):w.clone());for(let w of v)w.times=w.times.map(S);return new fn(e.name,e.duration+T,v)}function Og(s,e){let t=[];s.traverse(P=>t.push(P));let n=t.find(P=>/(?:Barra_olímpica_·_almohadilla_central|Máquina_de_glúteos_·_almohadilla_de_cadera)/.test(P.name)),i=t.filter(P=>P.isSkinnedMesh&&/^Buzo/.test(P.material?.name??""));if(!n?.isMesh||!i.length)throw new Error("Piezas de empuje de cadera no encontradas");let r=n.parent,o=n.name.startsWith("M\xE1quina_de_gl\xFAteos"),a=o?.018:.014,c=o?["","001"].map(P=>{let N=ue=>s.getObjectByName("M\xE1quina_de_gl\xFAteos_\xB7_"+ue+P),G=N("camisa_del_brazo"),z=N("v\xE1stago"),K=N("pivote");if(!G?.isMesh||!z?.isMesh||!K?.isMesh)throw Error("Falta un brazo de la m\xE1quina");let te=ue=>(ue.geometry.computeBoundingBox(),ue.geometry.boundingBox.getSize(new I).y);return{sleeve:G,rod:z,pivot:K,sleeveLen:te(G),rodLen:te(z)}}):[],l=new Map(c.flatMap(({sleeve:P,rod:N})=>[P,N]).map(P=>[P,{position:[],quaternion:[],scale:[]}])),d=t.find(P=>/Smith_·_guía_vertical$/.test(P.name)),u=["L","R"].map(P=>{let N=s.getObjectByName("wrist"+P),G=s.getObjectByName("lowerarm01"+P);if(!N||!G?.parent?.parent)throw Error("Brazo del empuje no encontrado");return{w:N,a:G,u:G.parent.parent,hip:s.getObjectByName("upperleg01"+P),shoulder:s.getObjectByName("upperarm01"+P)}});n.geometry.computeBoundingBox();let h=n.geometry.boundingBox.clone(),p=h.getCenter(new I),g=P=>P.getWorldQuaternion(new qe),_=P=>P.getWorldPosition(new I),m=new I,f=new _i(s),T=f.clipAction(e).setLoop(qi,1);T.clampWhenFinished=!0,T.play();let S=t.find(P=>P.isSkinnedMesh&&/^Piel uniforme/.test(P.material?.name??"")),v=S.geometry.attributes.skinIndex,w=S.geometry.attributes.skinWeight;T.time=e.duration*.5,f.update(0),s.updateMatrixWorld(!0);let A=n.localToWorld(p.clone()),L=new Map;for(let P of u){let N=P.w.name.at(-1),G=(Ee,Le)=>t.find(Ie=>Ie.isBone&&Ie.name.replace(/[^a-zA-Z0-9]/g,"")==="finger"+Ee+Le+N),z=_(G(2,1)).sub(_(G(5,1))).normalize(),te=_(G(3,2)).sub(_(G(3,1))).normalize().clone().cross(z).normalize(),ue=_(G(3,1)),ve=new I(ue.x,A.y,A.z).sub(ue).normalize();te.dot(ve)<0&&te.negate();for(let Ee=2;Ee<=5;Ee++)for(let Le=1;Le<=3;Le++){let Ie=G(Ee,Le);if(!Ie)throw Error("Falta el hueso de un dedo");let Y=z.clone().applyQuaternion(g(Ie.parent).invert()),J=(Le===3?_(Ie).sub(_(G(Ee,2))):_(G(Ee,Le+1)).sub(_(Ie))).normalize(),se=z.clone().cross(J).dot(te)>0?1:-1,me=[.27,.55,.42][Le-1]*(Ee===5?.73:1),X=new qe().setFromAxisAngle(Y,me*se).multiply(Ie.quaternion).normalize();Ie.quaternion.copy(X),Ie.updateWorldMatrix(!1,!0),L.set(Ie,X)}}for(let P of u){let N=P.w.name.at(-1),G=null,z=1/0;for(let te=0;te<v.count;te++){let ue=0;for(let Ee=0;Ee<4;Ee++){let Le=S.skeleton.bones[v.getComponent(te,Ee)]?.name;Le?.startsWith("finger")&&Le.endsWith(N)&&/[23][LR]$/.test(Le)&&(ue+=w.getComponent(te,Ee))}if(ue<.7||(S.getVertexPosition(te,m),S.localToWorld(m),Math.abs(m.x)<.224||Math.abs(m.x)>.56))continue;let ve=Math.abs(Math.hypot(m.y-A.y,m.z-A.z)-a);ve<z&&(z=ve,G=m.clone())}if(!G)throw Error("No se encontr\xF3 un dedo de apoyo en la barra");P.contact=P.w.worldToLocal(G.clone()),P.gripX=Math.max(.235,Math.min(.48,Math.abs(G.x)))*Math.sign(G.x);let K=new I(0,G.y-A.y,G.z-A.z).normalize();P.radial=K.multiplyScalar(a+.001)}let D=(P,N,G)=>{let z=new qe().setFromUnitVectors(N.normalize(),G.normalize());P.quaternion.copy(g(P.parent).invert().multiply(z).multiply(g(P))).normalize(),P.updateWorldMatrix(!1,!0)},y=[],b=[],C=new Map([...u.flatMap(({u:P,a:N,w:G})=>[P,N,G]),...L.keys()].map(P=>[P,[]])),F=Math.ceil(e.duration*30-.001);for(let P=0;P<=F;P++){let N=P===F?e.duration:P/30;T.time=Math.min(e.duration-1e-6,N),f.update(0),s.updateMatrixWorld(!0),y.push(N);let G=_(u[0].hip).add(_(u[1].hip)).multiplyScalar(.5),z=_(u[0].shoulder).add(_(u[1].shoulder)).multiplyScalar(.5),K=n.localToWorld(p.clone()),te=h.clone().applyMatrix4(n.matrixWorld).getSize(new I),ue=Math.max(te.y,te.z)*.5,ve=.5*te.x,Ee=d?_(d).z:G.z+.02*Math.sign(z.z-G.z),Le=-1/0;for(let se of i)for(let me=0;me<se.geometry.attributes.position.count;me++){se.getVertexPosition(me,m),se.localToWorld(m);let X=m.z-Ee;Math.abs(m.x-K.x)<ve&&Math.abs(X)<ue&&(Le=Math.max(Le,m.y+Math.sqrt(ue*ue-X*X)))}if(!Number.isFinite(Le))throw new Error("No se encontr\xF3 la superficie de cadera");let Ie=new I(0,Le+.003-K.y,Ee-K.z),Y=r.position.clone(),J=[...C.keys()].map(se=>[se,se.quaternion.clone()]);for(let[se,me]of L)se.quaternion.copy(me),C.get(se).push(...me.toArray());if(s.updateMatrixWorld(!0),r.position.copy(r.parent.worldToLocal(_(r).add(Ie))),b.push(...r.position.toArray()),o)for(let{sleeve:se,rod:me,pivot:X,sleeveLen:Q,rodLen:Ae}of c){let E=_(X),fe=new I(E.x,Le+.003,Ee).clone().sub(E),he=fe.length();fe.normalize();let ge=.038,Ne=Math.max(ge,he-Ae);if(he<.3||ge+Q-Ne<.028)throw Error("Recorrido fuera de la gu\xEDa telesc\xF3pica");let le=new qe().setFromUnitVectors(new I(0,1,0),fe),ze=(rt,tt,R,x)=>{let k=l.get(rt),Z=E.clone().addScaledVector(fe,tt+R/2);k.position.push(...rt.parent.worldToLocal(Z).toArray()),k.quaternion.push(...g(rt.parent).invert().multiply(le).toArray()),k.scale.push(rt.scale.x,x,rt.scale.z)};ze(se,ge,Q,1),ze(me,Ne,he-Ne,(he-Ne)/Ae)}for(let{u:se,a:me,w:X,contact:Q,gripX:Ae,radial:E}of u){let ce=_(X),fe=_(me),he=_(se),ge=g(X),Ne=he.distanceTo(fe),le=fe.distanceTo(ce),ze=X.localToWorld(Q.clone()).sub(ce),tt=new I(Ae,Le+.003,Ee).add(E).sub(ze).sub(he),R=an.clamp(tt.length(),Math.abs(Ne-le)+1e-5,Ne+le-1e-5);tt.normalize();let x=fe.clone().sub(he);x.addScaledVector(tt,-x.dot(tt)).normalize();let k=(Ne*Ne-le*le+R*R)/(2*R),Z=he.clone().addScaledVector(tt,k).addScaledVector(x,Math.sqrt(Math.max(0,Ne*Ne-k*k))),ee=he.clone().addScaledVector(tt,R);D(se,fe.clone().sub(he),Z.sub(he));let q=_(me);D(me,_(X).sub(q),ee.sub(q)),X.quaternion.copy(g(X.parent).invert().multiply(ge)).normalize();for(let we of[se,me,X])C.get(we).push(...we.quaternion.toArray())}r.position.copy(Y);for(let[se,me]of J)se.quaternion.copy(me);s.updateMatrixWorld(!0)}f.stopAllAction(),f.uncacheRoot(s);let H=new Set([...C.keys()].map(P=>P.name+".quaternion"));H.add(r.name+".position");for(let P of l.keys())for(let N of["position","quaternion","scale"])H.add(P.name+"."+N);let V=e.tracks.filter(P=>!H.has(P.name));V.push(new Jt(r.name+".position",y,b));for(let[P,N]of C)V.push(new jt(P.name+".quaternion",y,N));for(let[P,N]of l)for(let G of["position","quaternion","scale"]){let z=G==="quaternion"?jt:Jt;V.push(new z(P.name+"."+G,y,N[G]))}return new fn(e.name,e.duration,V,e.blendMode)}var Bg={"piloto-558-4e32c686f210.json":"Hip thrust con barra y banco","piloto-559-3998119e2fab.json":"Hip thrust con barra y banco \xB7 con pausa de dos segundos","piloto-560-43dd36af4eb3.json":"Hip thrust con barra y banco \xB7 con retorno de tres segundos","piloto-561-7612e2b7b4d1.json":"Hip thrust en m\xE1quina Smith","piloto-562-d5e0c653233c.json":"Hip thrust en m\xE1quina Smith \xB7 pausa de dos segundos","piloto-563-211eb47a9e5c.json":"Hip thrust en m\xE1quina Smith \xB7 retorno de tres segundos","piloto-564-e7146931fe3d.json":"Hip thrust en m\xE1quina de gl\xFAteo","piloto-565-00ea95caffb0.json":"Hip thrust en m\xE1quina de gl\xFAteo \xB7 pausa de dos segundos","piloto-566-bf0ec48e75f0.json":"Hip thrust en m\xE1quina de gl\xFAteo \xB7 retorno de tres segundos"},zg={"piloto-561-7612e2b7b4d1.json":["Hip thrust en m\xE1quina Smith",27,261],"piloto-562-d5e0c653233c.json":["Hip thrust en m\xE1quina Smith \xB7 pausa de dos segundos",27,353],"piloto-563-211eb47a9e5c.json":["Hip thrust en m\xE1quina Smith \xB7 retorno de tres segundos",26,337],"piloto-613-cea981d4b92b.json":["Subida continua en escaladora de pelda\xF1os",21,194],"piloto-614-b7403b46bc4f.json":["Subida continua en escaladora de pelda\xF1os \xB7 pausa de dos segundos",29,314],"piloto-615-26405f0c8390.json":["Subida continua en escaladora de pelda\xF1os \xB7 retorno de tres segundos",59,361]};function kg(s,e,t){let n=e/60,i=t/60,r=s.tracks.map(o=>{let a=o.getValueSize();if(!Number.isInteger(a)||a<=0)throw new Error("Pista inv\xE1lida");let c=o.createInterpolant(),l=[0],d=[...c.evaluate(n)];for(let u=0;u<o.times.length;u++){let h=o.times[u];h<=n+1e-6||h>=i-1e-6||(l.push(h-n),d.push(...o.values.subarray(u*a,(u+1)*a)))}return l.push(i-n),d.push(...c.evaluate(i)),new o.constructor(o.name,l,d,o.getInterpolation())});return new fn(s.name,i-n,r,s.blendMode)}function Hg(s,e){let t=_=>s.getObjectByName(_),n=t("Polea_\xB7_empu\xF1adura"),i=["L","R"].map(_=>{let m=t("wrist"+_),f=t("lowerarm01"+_);return{w:m,a:f,u:f?.parent?.parent}});if(!n||i.some(({w:_,a:m,u:f})=>!_||!m||!f))throw new Error("Esqueleto de polea inesperado");let r=new _i(s),o=r.clipAction(e).setLoop(qi,1);o.play();let a=_=>_.getWorldQuaternion(new qe),c=_=>_.getWorldPosition(new I),l=(_,m,f)=>{let T=new qe().setFromUnitVectors(m.normalize(),f.normalize());_.quaternion.copy(a(_.parent).invert().multiply(T).multiply(a(_))).normalize(),_.updateWorldMatrix(!1,!0)},d=[],u=new Map(i.flatMap(({u:_,a:m,w:f})=>[_,m,f]).map(_=>[_,[]])),h=Math.ceil(e.duration*30-.001);for(let _=0;_<=h;_++){let m=_===h?e.duration:_/30;o.time=Math.min(m,e.duration-1e-6),r.update(0),s.updateMatrixWorld(!0),d.push(m);for(let f of i){let{w:T,a:S,u:v}=f,w=c(T),A=c(v),L=c(S),D=n.worldToLocal(w.clone());f.lock||(f.lock={relative:a(n).invert().multiply(a(T)),point:D.clone()});let y=f.lock.point.clone();y.y=D.y,y.x-=.01;let b=n.localToWorld(y),C=A.distanceTo(L),F=L.distanceTo(w),H=b.sub(A),V=an.clamp(H.length(),Math.abs(C-F)+1e-5,C+F-1e-5);H.normalize();let P=L.clone().sub(A);P.addScaledVector(H,-P.dot(H)).normalize();let N=(C*C-F*F+V*V)/(2*V),G=A.clone().addScaledVector(H,N).addScaledVector(P,Math.sqrt(Math.max(0,C*C-N*N))),z=A.clone().addScaledVector(H,V);l(v,L.clone().sub(A),G.sub(A));let K=c(S);l(S,c(T).sub(K),z.sub(K)),T.quaternion.copy(a(T.parent).invert().multiply(a(n)).multiply(f.lock.relative)).normalize();for(let te of[v,S,T])u.get(te).push(...te.quaternion.toArray())}}r.stopAllAction(),r.uncacheRoot(s);let p=new Set([...u.keys()].map(_=>_.name+".quaternion")),g=e.tracks.filter(_=>!p.has(_.name));for(let[_,m]of u)g.push(new jt(_.name+".quaternion",d,m));return new fn(e.name,e.duration,g,e.blendMode)}function Vg(s,e,t,n){let i=new Bt,r=Math.max(Math.abs(e.min.x),Math.abs(e.min.z),Math.abs(e.max.x),Math.abs(e.max.z)),o=e.getCenter(new I),a=n+Math.max(Math.abs(o.x),Math.abs(o.z)),c=Math.max(0,r-2.65),l=a>8.5+c?Math.max(c,a+.7-5.6):c;document.documentElement.dataset.gymWideFraming=String(l>c);let d=(X,Q)=>{X.rotation.y=Q*Math.PI/2,X.position.set(-Math.sin(X.rotation.y)*l,0,-Math.cos(X.rotation.y)*l)},u=23+2*l,h=X=>new Fn({color:X,roughness:.84}),p=h(2634554),g=h(3687757),_=h(5398890),m=h(2107440),f=h(4478560),T=new Ut({color:10532287}),S=(X,Q,Ae,E,ce,fe,he,ge=i)=>{let Ne=new gt(new Jn(X,Q,Ae),he);return Ne.position.set(E,ce,fe),ge.add(Ne),Ne};S(u,.045,u,0,-.032,0,p);let v=h(2502969);for(let X=-8;X<=8;X+=2)for(let Q=-8;Q<=8;Q+=2)(X+Q)%4===0&&S(1.982,.003,1.982,X,-.007,Q,v);let w=[],A=(X,Q,Ae,E)=>{let ce=new Bt;return ce.name=Q,ce.position.set(Ae,0,E),X.add(ce),w.push(ce),ce},L=(X,Q,Ae)=>{let E=A(X,"rack",Q,Ae);for(let ce of[-1.19,1.19])S(.09,1.05,.54,ce,.52,0,_,E),S(.23,.12,.72,ce,.07,0,m,E);for(let ce of[.47,.92]){S(2.52,.075,.52,0,ce-.09,0,_,E);for(let fe=0;fe<6;fe++){let he=(fe-2.5)*.39;N(.032,.2,he,ce,0,_,"x",E);for(let ge of[-1,1])N(.076+fe*.0053,.078,he+ge*.12,ce,0,m,"x",E)}}};for(let X=0;X<4;X++){let Q=new Bt;d(Q,X),i.add(Q),S(21,4.4,.16,0,2.17,-9,g,Q),S(21,.15,.19,0,.1,-8.88,_,Q);for(let Ae of[-7.3,-3.65,0,3.65,7.3])S(3.42,1.24,.035,Ae,1.72,-8.89,f,Q)}let D=h(8020814),y=h(3489863),b=h(8556698),C=h(7035208),F=new Ut({color:16767403}),H=new Ut({color:9944008}),V=h(5268853),P=h(9149343),N=(X,Q,Ae,E,ce,fe,he,ge=i)=>{let Ne=new gt(new br(X,X,Q,15),fe);return Ne.position.set(Ae,E,ce),he==="x"&&(Ne.rotation.z=Math.PI/2),he==="z"&&(Ne.rotation.x=Math.PI/2),ge.add(Ne),Ne},G=(X,Q,Ae,E,ce,fe,he,ge)=>{let Ne=document.createElement("canvas");Ne.width=512,Ne.height=128;let le=Ne.getContext("2d");le.fillStyle="#28353b",le.fillRect(0,0,512,128),le.fillStyle="#c6a57e",le.fillRect(0,8,512,3),le.fillRect(0,118,512,3),le.textAlign="center",le.fillStyle="#e8ded0",le.font="600 43px sans-serif",le.fillText(Q,256,64),le.fillStyle="#b7c5cc",le.font="500 17px sans-serif",le.fillText(Ae,256,94);let ze=new Is(Ne);ze.colorSpace=Mt;let rt=new gt(new gi(he,ge),new Ut({map:ze}));rt.position.set(E,ce,fe),X.add(rt)},z=(X,Q,Ae,E=0)=>{let ce=A(X,"banco",Q,Ae);ce.rotation.y=E,S(.42,.12,1.14,0,.5,.23,m,ce);let fe=S(.45,.13,.82,0,.64,-.48,m,ce);fe.rotation.x=.38,S(.08,.37,1.14,0,.28,0,_,ce);for(let he of[-.43,.43])S(.77,.085,.16,0,.043,he,_,ce)},K=(X,Q,Ae)=>{let E=A(X,"jaula",Q,Ae);for(let ce of[-.73,.73])for(let fe of[-.61,.61]){S(.085,2.4,.094,ce,1.2,fe,y,E),S(.38,.11,.28,ce,.08,fe,_,E);for(let he=0;he<13;he++)S(.033,.035,.007,ce,.58+he*.085,fe+.051,m,E)}for(let ce of[-.73,.73])S(.085,.11,1.31,ce,2.35,0,_,E);for(let ce of[-.61,.61])S(1.52,.095,.1,0,2.34,ce,D,E);N(.026,1.95,0,1.39,.57,b,"x",E);for(let ce of[-1,1])N(.219,.081,ce*.85,1.39,.57,m,"x",E),N(.187,.046,ce*.91,1.39,.57,C,"x",E),N(.045,.36,ce*.88,.55,-.61,b,"x",E),N(.222,.085,ce*1,.55,-.61,m,"x",E);S(1.85,.011,1.9,0,-.003,0,p,E)},te=(X,Q,Ae)=>{let E=A(X,"poleas",Q,Ae);for(let ce of[-.67,.67]){S(.14,2.36,.19,ce,1.18,0,_,E),S(.33,1.48,.4,ce,.82,-.24,y,E),S(.21,.99,.022,ce,.73,-.025,V,E);for(let fe=0;fe<9;fe++)S(.18,.027,.035,ce,.31+fe*.067,-.006,m,E);N(.011,1.26,ce,.71,.13,P,"y",E),N(.075,.099,ce,1.35,.11,m,"x",E),N(.01,.4,ce,1.14,.24,P,"y",E),S(.18,.045,.05,ce,.94,.26,b,E),S(.48,.09,.9,ce,.055,0,y,E)}S(1.53,.13,.19,0,2.3,0,C,E),S(.36,.085,.15,0,2.22,.04,f,E)};for(let X=0;X<4;X++){let Q=new Bt;d(Q,X),i.add(Q);for(let Ae of[-6.2,6.2])for(let E=-6;E<=6;E++)S(.035,2.42,.05,Ae+E*.115,1.3,-8.8,C,Q);for(let Ae of[-2.1,2.1])S(.1,3.1,.28,Ae,1.58,-8.76,_,Q),S(.024,1.83,.025,Ae,1.69,-8.6,X%2?H:F,Q);S(8,.028,.055,0,2.58,-8.8,X%2?H:F,Q),X===0||X===2?(K(Q,-3.9,-6.55),te(Q,3.55,-6.8),G(Q,"ZONA DE FUERZA","PESO LIBRE  /  POLEAS",0,2.45,-8.78,2.75,.69)):(L(Q,-3.85,-6.95),z(Q,3.4,-6.36,.24),G(Q,"MONARCA FITNESS","FUERZA  /  ENTRENAMIENTO",0,2.22,-8.78,3,.75))}i.updateMatrixWorld(!0);let ue=w.map(X=>new Nt().setFromObject(X,!0)),ve=1/0;for(let X=0;X<ue.length;X++)for(let Q=X+1;Q<ue.length;Q++){let Ae=ue[X],E=ue[Q],ce=Math.max(Ae.min.x-E.max.x,E.min.x-Ae.max.x,0),fe=Math.max(Ae.min.z-E.max.z,E.min.z-Ae.max.z,0);ve=Math.min(ve,Math.hypot(ce,fe))}document.documentElement.dataset.gymClearance=ve.toFixed(3);let Ee=document.createElement("canvas");Ee.width=Ee.height=96;let Le=Ee.getContext("2d"),Ie=Le.createRadialGradient(48,48,3,48,48,46);Ie.addColorStop(0,"rgba(5,11,16,0.48)"),Ie.addColorStop(.52,"rgba(5,11,16,0.25)"),Ie.addColorStop(1,"rgba(5,11,16,0)"),Le.fillStyle=Ie,Le.fillRect(0,0,96,96);let Y=new Is(Ee),J=new gt(new gi(1.42,.94),new Ut({map:Y,transparent:!0,depthWrite:!1,polygonOffset:!0,polygonOffsetFactor:-1}));J.rotation.x=-Math.PI/2,J.position.set(0,-.003,-.05);let se=e.getSize(new I);se.y>1.4&&se.x<1&&se.z<.8&&Math.abs(e.min.y)<.09&&i.add(J);let me=new Map;i.updateMatrixWorld(!0),i.traverse(X=>{if(!X.isMesh)return;let Q=X.material;me.has(Q)||me.set(Q,[]),me.get(Q).push(X.geometry.clone().applyMatrix4(X.matrixWorld)),X.geometry.dispose()});for(let[X,Q]of me){let Ae=uh(Q,!1);Q.forEach(ce=>ce.dispose());let E=new gt(Ae,X);(X===p||X===v)&&(E.receiveShadow=!0),s.add(E)}document.documentElement.dataset.gymDrawMeshes=String(me.size),s.fog=new Ts(2503486,5+l,19+2*l),document.documentElement.dataset.gymBackdrop="on"}function Gg(s){let e=new Map,t=/^(Polo|Buzo) · /;function n(o,a){let c=o.geometry.getAttribute("skinIndex"),l=o.geometry.getAttribute("skinWeight"),d=o.geometry.getAttribute("position"),u=o.skeleton?.bones;if(!c||!l||!u||!d)return 0;let h=new Set(u.map((m,f)=>[/^(finger|wrist|lowerarm)/i.test(m.name),f]).filter(m=>m[0]).map(m=>m[1])),p=new Float32Array(c.count),g=0;for(let m=0;m<c.count;m++){if(d.getY(m)>=.66)continue;let f=0;for(let T=0;T<4;T++)h.has(c.getComponent(m,T))&&(f+=l.getComponent(m,T));p[m]=Math.min(1,f),f>.1&&g++}if(!g)return 0;o.geometry=o.geometry.clone(),o.geometry.setAttribute("handDetailWeight",new yt(p,1));let _=m=>{if(!m.isMeshStandardMaterial)return m;if(e.has(m))return e.get(m);let f=m.clone();return f.customProgramCacheKey=()=>"body-hand-surface-v1",f.onBeforeCompile=T=>{let S=`varying vec4 handBodySurface;
`;T.vertexShader=`attribute float handDetailWeight;
`+S+T.vertexShader.replace("#include <begin_vertex>",`#include <begin_vertex>
handBodySurface=vec4(position,handDetailWeight);`),T.fragmentShader=S+T.fragmentShader.replace("#include <color_fragment>",`#include <color_fragment>
vec3 handP=handBodySurface.xyz*138.0;
float hm=smoothstep(.25,.84,handBodySurface.w)*(1.0-smoothstep(.54,.66,handBodySurface.y));
float hdetail=1.0-smoothstep(.35,1.70,max(length(dFdx(handP)),length(dFdy(handP))));
float handGrain=sin(handP.x+handP.y*.26)*sin(handP.z-handP.y*1.83);
diffuseColor.rgb*=1.+(handGrain*hdetail*.027-.011)*hm;`).replace("#include <roughnessmap_fragment>",`#include <roughnessmap_fragment>
roughnessFactor=mix(roughnessFactor,max(roughnessFactor,.77),hm*.75);`)},e.set(m,f),f};return o.material=Array.isArray(o.material)?a.map(_):_(o.material),g}function i(o){let a=o?.name??"";if(!o?.isMeshStandardMaterial||!t.test(a))return o;if(e.has(o))return e.get(o);let c=o.clone(),l=a.startsWith("Polo"),d=/petróleo|grafito/.test(a);return c.roughness=d?l?.9:.95:.82,c.metalness=0,d&&(c.customProgramCacheKey=()=>l?"body-cotton-v1":"body-knit-v1",c.onBeforeCompile=u=>{let h=l?"296.0":"245.0",p=l?"0.037":"0.028";u.vertexShader=`varying vec3 bodyFabricPosition;
`+u.vertexShader.replace("#include <begin_vertex>",`#include <begin_vertex>
bodyFabricPosition=position;`),u.fragmentShader=`varying vec3 bodyFabricPosition;
`+u.fragmentShader.replace("#include <color_fragment>",`#include <color_fragment>
vec3 knit=bodyFabricPosition*`+h+`;
float strands=sin(knit.x+knit.z*.44)*sin(knit.y*.81-knit.z*.33);
float sf=1.0-smoothstep(.42,1.85,max(length(dFdx(knit)),length(dFdy(knit))));
diffuseColor.rgb *= 1.0+strands*sf*`+p+";").replace("#include <roughnessmap_fragment>",`#include <roughnessmap_fragment>
roughnessFactor=clamp(roughnessFactor+strands*sf*.023,.60,1.0);`).replace("#include <normal_fragment_maps>",`#include <normal_fragment_maps>
            vec3 dPdx=dFdx(-vViewPosition), dPdy=dFdy(-vViewPosition);
            vec3 r1=cross(dPdy,normal),r2=cross(normal,dPdx);
            float det=dot(dPdx,r1)*faceDirection;
            float h=strands*sf*.000028;
            if(abs(det)>1e-7) normal=normalize(abs(det)*normal-sign(det)*(dFdx(h)*r1+dFdy(h)*r2));
          `)}),e.set(o,c),c}let r={garments:0,handVertices:0};return s.traverse(o=>{if(!o.isSkinnedMesh)return;let a=Array.isArray(o.material)?o.material:[o.material],c=a.some(d=>t.test(d?.name??"")),l=a.every(d=>/^Piel · |^Piel uniforme · /.test(d?.name??""));c?(r.garments++,o.material=Array.isArray(o.material)?a.map(i):i(o.material)):l&&(r.handVertices+=n(o,a))}),r}var jl={"altfloorpress-f24996c19ed0.json":{"Press de suelo alterno":{L:{offset:[0,.01,.006],digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]}},R:{offset:[0,.01,.006],digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]}}}},"singlepress-af21ee09d3b2.json":{"Press de suelo unilateral":{R:{offset:[0,.01,.006],digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]}}}},"althammer-6a363c0627ff.json":{"Curl martillo alterno":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"hammer-control18-c959bf9cf493.json":{"Curl martillo con descenso controlado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"home-hammer-cross23-8f8b0e48d43e.json":{"Curl martillo hacia el hombro contrario":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Curl martillo hacia el hombro contrario \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Curl martillo hacia el hombro contrario \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"bentrow-control18-c32d150d2d32.json":{"Remo bilateral con retorno controlado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"curl-alterno-mancuernas-ef1c18527a5a.json":{"Curl alterno con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"curl-biceps-descenso-tres-segundos-37552c834b04.json":{"Curl de b\xEDceps con descenso de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"curl-biceps-pausa-descenso-c7e2d6db0fb4.json":{"Curl de b\xEDceps con pausa y descenso controlado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"curl-alterno-sentado-a62d18a3431f.json":{"Curl alterno sentado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"curls-laterales-pausa-40eadf83e2d3.json":{"Curl lateral y curl martillo":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Curl de b\xEDceps lateral":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"elevacion-frontal-tres-variantes-bbf6ea500432.json":{"Elevaci\xF3n frontal con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Elevaci\xF3n frontal con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Elevaci\xF3n frontal con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"elevacion-lateral-variantes-fe2935c5f6d1.json":{"Elevaci\xF3n lateral ligera":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Elevaci\xF3n lateral con pausa y descenso controlado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Elevaci\xF3n lateral ligera \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Elevaci\xF3n lateral ligera \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"singlelateral-2b719381d6f2.json":{"Elevaci\xF3n lateral unilateral":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"elevacion-sentada-variantes-2fbbf1450800.json":{"Elevaci\xF3n lateral sentado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Elevaci\xF3n lateral sentado \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Elevaci\xF3n lateral sentado \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"elite4120-seal-row-ebcc53b05df8.json":{"Remo Seal con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"front-seated-reference-3050e8ca9584.json":{"Elevaci\xF3n frontal con mancuernas sentado en banco":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"home-floor-fly23-4fcdb3507168.json":{"Apertura de pecho con mancuernas en suelo":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"home-floor-fly23-910042b525db.json":{"Apertura de pecho con mancuernas en suelo \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Apertura de pecho con mancuernas en suelo \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"home-renegade-knee23-c14bb64042f1.json":{"Remo en plancha con rodillas apoyadas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo en plancha con rodillas apoyadas \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo en plancha con rodillas apoyadas \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"home-renegade23-bd1ff424b077.json":{"Remo en plancha con mancuerna":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo en plancha con mancuerna \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo en plancha con mancuerna \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"inclinefly-b9d95093983c.json":{"Apertura posterior con apoyo en banco":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"lyingtricep-b46d0c34379c.json":{"Extensi\xF3n de tr\xEDceps en suelo":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Extensi\xF3n de tr\xEDceps en suelo \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Extensi\xF3n de tr\xEDceps en suelo \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"singletricep-8ac924855dfa.json":{"Extensi\xF3n de tr\xEDceps tumbado unilateral":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"mancuernas-0f1c8c1ac4f0.json":{"Curl con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de hombros con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto rumano con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"mancuernas-tempo-98841d0f1686.json":{"Flexi\xF3n de b\xEDceps con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Flexi\xF3n de b\xEDceps con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de hombros con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de hombros con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto rumano con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto rumano con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"overheadpress-control18-e789ee066864.json":{"Press de hombros con descenso controlado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-hombros-repeticion-y-media-00c8fba14cc2.json":{"Press de hombros de una repetici\xF3n y media":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"muneca-mancuerna-apoyo-94dfffb81355.json":{"Flexi\xF3n de mu\xF1eca con antebrazo apoyado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.81,1.79,1.08],3:[1.69,1.91,1.17],4:[1.69,1.85,1.08],5:[1.5,1.4,1.08]},offset:[-4e-4,.01,.0064]}},"Extensi\xF3n de mu\xF1eca con antebrazo apoyado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.81,1.79,1.08],3:[1.69,1.91,1.17],4:[1.69,1.85,1.08],5:[1.5,1.4,1.08]},offset:[-4e-4,.01,.0064]}}},"neutral-control18-97b6df3a4991.json":{"Press neutro con retorno controlado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-neutro-tres-variantes-a7a2c5060a7e.json":{"Press de pecho con agarre neutro":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de pecho con agarre neutro \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de pecho con agarre neutro \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"pau-kickback-e3dcc7f03453.json":{"Patada de tr\xEDceps con ambas mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"pau-raisecombo-58cec37b1d28.json":{"Elevaci\xF3n lateral y frontal":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"singlefront-719081ffbf1f.json":{"Elevaci\xF3n frontal unilateral":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"pau-standingfly-f9e9ac30d0cf.json":{"Apertura y cierre de pecho de pie con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"peso-muerto-mancuernas-laterales-0da83fe9f004.json":{"Peso muerto con mancuernas a los lados":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto con mancuernas a los lados \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto con mancuernas a los lados \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"peso-muerto-rumano-apoyo-b-0a2b49b08670.json":{"Peso muerto rumano con apoyo en B":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto rumano con apoyo en B \xB7 pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto rumano con apoyo en B \xB7 retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"peso-muerto-rumano-carga-unilateral-4eded6570999.json":{"Peso muerto rumano con carga unilateral":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto rumano con carga unilateral \xB7 pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Peso muerto rumano con carga unilateral \xB7 retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"peso-muerto-rumano-descenso-3s-25a2c0899cab.json":{"Peso muerto rumano con descenso de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-364-9060eb4b1800.json":{"Curl Zottman con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-365-5bd27102c682.json":{"Curl Zottman con mancuernas \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-366-78df3397ee54.json":{"Curl Zottman con mancuernas \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-367-b34b76511fc7.json":{"Flexi\xF3n de b\xEDceps con agarre prono":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-371-9585c610f40e.json":{"Flexi\xF3n de b\xEDceps con agarre prono \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-372-37abae83db9a.json":{"Flexi\xF3n de b\xEDceps con agarre prono \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-368-658d2e93e0b9.json":{"Flexi\xF3n de b\xEDceps con agarre martillo":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-369-7c28d74cb74a.json":{"Flexi\xF3n de b\xEDceps con agarre martillo \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-370-9807155e9310.json":{"Flexi\xF3n de b\xEDceps con agarre martillo \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-376-2d76b8acb1c2.json":{"Sujeci\xF3n de b\xEDceps a medio recorrido":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-377-a7bc26f302a0.json":{"Sujeci\xF3n de b\xEDceps a medio recorrido \xB7 intervalos breves":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-378-32ae1c6b352d.json":{"Sujeci\xF3n de b\xEDceps a medio recorrido \xB7 ritmo suave":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-373-2a12af1d4572.json":{"Flexi\xF3n de b\xEDceps sentado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-374-3c2e90212ad3.json":{"Flexi\xF3n de b\xEDceps sentado \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-375-cad9cd558ab8.json":{"Flexi\xF3n de b\xEDceps sentado \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-438-b050315eee46.json":{"Flexi\xF3n de b\xEDceps con apoyo":{R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-439-a4b2dc9c501a.json":{"Flexi\xF3n de b\xEDceps con apoyo \xB7 pausa de control":{R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-440-1221295525d4.json":{"Flexi\xF3n de b\xEDceps con apoyo \xB7 retorno lento":{R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-447-41f1eac79e46.json":{"Elevaci\xF3n diagonal con mancuerna":{R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-448-649899fbc1fe.json":{"Press de hombros sentado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-449-8018088f253f.json":{"Press de hombros sentado \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-450-d3319411e74d.json":{"Press de hombros sentado \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-451-3e9fd2759dc5.json":{"Press alterno sentado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-452-09bcd167a252.json":{"Press de hombro unilateral":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-454-7b94587a5603.json":{"Push press con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-453-8620cf4f4406.json":{"Press Z sentado en el suelo":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-458-41974397535f.json":{"Cargada de mancuernas hasta los hombros":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-459-a4992edb2821.json":{"Cargada de mancuernas hasta los hombros \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-460-365ba1659d66.json":{"Cargada de mancuernas hasta los hombros \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-461-af10f03abe8a.json":{"Sentadilla y press con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-462-0849afd71507.json":{"Sentadilla y press con mancuernas \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-463-fd26f84d48a9.json":{"Sentadilla y press con mancuernas \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"piloto-467-249cc17c20c7.json":{"Arrancada unilateral con mancuerna":{R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-banca-cuatro-variantes-2b87bc104035.json":{"Press de banca con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de banca con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de banca con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de banca con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-control18-58836745eee2.json":{"Press de suelo con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-suelo-tres-variantes-78c691c76a82.json":{"Press de pecho en suelo":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de pecho en suelo \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de pecho en suelo \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-cubano-mancuernas-eed94c66dfe9.json":{"Press cubano con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-inclinado-tres-variantes-54788bd551a1.json":{"Press inclinado con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press inclinado con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press inclinado con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-juntas-tres-variantes-f3ec02e7c156.json":{"Press de pecho con mancuernas juntas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de pecho con mancuernas juntas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press de pecho con mancuernas juntas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"press-mancuernas-pausa-59bd0ada0049.json":{"Press de hombros alterno":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press Arnold":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Press frontal y press lateral":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"remo-inclinado-db709f991a93.json":{"Remo inclinado con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"remo-tempo-151fd814eccb.json":{"Remo inclinado con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo inclinado con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"reversefly-59d8afffaa11.json":{"Apertura posterior con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Apertura posterior con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Apertura posterior con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"rotacion-cubana-mancuernas-b9613e701f08.json":{"Rotaci\xF3n cubana con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"row-fdd40d77f351.json":{"Remo unilateral con mancuerna":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo unilateral de una repetici\xF3n y media":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo unilateral con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo unilateral con mancuerna \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo unilateral con mancuerna \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Remo unilateral con pausa junto a la cadera":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"seatedfly-8c2f750ce890.json":{"Apertura posterior sentado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Apertura posterior sentado \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Apertura posterior sentado \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"sentadilla-dividida-mancuernas-9207b7e0e028.json":{"Sentadilla dividida con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Sentadilla dividida con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Sentadilla dividida con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"sentadilla-dividida-pie-elevado-eb5fa87bff57.json":{"Sentadilla dividida con pie delantero en plataforma":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"sentadilla-dividida-pie-elevado-ritmos-876cd29d0fd8.json":{"Sentadilla dividida con pie delantero en plataforma \xB7 pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Sentadilla dividida con pie delantero en plataforma \xB7 retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"sentadilla-dos-mancuernas-pecho-f5cc03b47da0.json":{"Sentadilla con dos mancuernas al pecho":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Sentadilla con dos mancuernas al pecho \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Sentadilla con dos mancuernas al pecho \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"talones-con-mancuernas-1ec8d706cbfa.json":{"Talones con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Talones con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Talones con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"tricep-7fe2979d0306.json":{"Extensi\xF3n de tr\xEDceps inclinada":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Extensi\xF3n de tr\xEDceps inclinada \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Extensi\xF3n de tr\xEDceps inclinada \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"zancada-frontal-mancuernas-5f54ef75b282.json":{"Zancada al frente con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada al frente con mancuernas \xB7 retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada al frente con mancuernas \xB7 pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"zancada-posterior-carga-asimetrica-9ba96dc5d23b.json":{"Zancada atr\xE1s con mancuerna en un lado":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada atr\xE1s con mancuerna en un lado \xB7 retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada atr\xE1s con mancuerna en un lado \xB7 pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"zancada-posterior-dos-mancuernas-7bc75eefd5f9.json":{"Zancada hacia atr\xE1s con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada hacia atr\xE1s con mancuernas \xB7 retorno lento":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada hacia atr\xE1s con mancuernas \xB7 pausa de control":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"zancada-lateral-mancuernas-d28bd58f3df5.json":{"Zancada lateral con mancuernas":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}},"zancada-mancuernas-rack-ed76b7fb5080.json":{"Zancada con mancuernas en posici\xF3n frontal":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada con mancuernas en posici\xF3n frontal \xB7 con pausa de dos segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}},"Zancada con mancuernas en posici\xF3n frontal \xB7 con retorno de tres segundos":{L:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.6,1.33],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]},R:{digits:{1:[2.06,1.91,1.33],2:[1.94,1.66,1.17],3:[2,1.85,.83],4:[1.56,1.85,1],5:[.94,1.66,.92]},offset:[0,.01,.006]}}}};function jg(s,e){let t=[];s.traverse(c=>t.push(c));let n=t.find(c=>c.isSkinnedMesh&&/^Piel uniforme/.test(c.material?.name??""));if(!n)return null;let i=c=>c.normalize("NFD").toLowerCase().replace(/[^a-z0-9]/g,""),r=n.skeleton.boneInverses,o=n.skeleton.bones,a=[];for(let[c,l]of Object.entries(e)){let d=y=>o.findIndex(b=>i(b.name)===i(y+"."+c)),u=["wrist","finger3-1","finger2-1","finger5-1"].map(d);if(u.some(y=>y<0))continue;let h=t.find(y=>i(y.name)==="mancuerna"+(c==="L"?"izquierda":"derecha")),p=h?.children.find(y=>y.isSkinnedMesh&&/acero cepillado/.test(y.material?.name??""));if(!p)continue;let[g,_,m,f]=u.map(y=>new I().setFromMatrixPosition(r[y].clone().invert())),T=_.clone().sub(g).normalize(),S=m.clone().sub(f);S.addScaledVector(T,-S.dot(T)).normalize();let v=T.clone().cross(S).normalize(),w=new I,A=p.geometry.attributes.position,L=new I;for(let y=0;y<A.count;y++)w.add(L.fromBufferAttribute(A,y));w.divideScalar(A.count),w.sub(g).dot(v)<0&&v.negate();let D=T.multiplyScalar(l.offset[0]).addScaledVector(v,l.offset[1]).addScaledVector(S,l.offset[2]);for(let y of h.children)if(y.isSkinnedMesh){y.frustumCulled=!1,y.geometry=y.geometry.clone();let b=y.geometry.attributes.position;for(let C=0;C<b.count;C++)b.setXYZ(C,b.getX(C)+D.x,b.getY(C)+D.y,b.getZ(C)+D.z);b.needsUpdate=!0,y.geometry.computeBoundingBox(),y.geometry.computeBoundingSphere(),y.boundingBox=null,y.boundingSphere=null}for(let[y,b]of Object.entries(l.digits))for(let C=0;C<b.length;C++){let F=d("finger"+y+"-"+(C+1));if(F<0)continue;let H=o[F],V=o.indexOf(H.parent);if(V<0)continue;let P=r[V].clone().multiply(r[F].clone().invert()),N=new qe().setFromRotationMatrix(P).normalize().slerp(H.quaternion,b[C]).normalize();a.push([H,N])}}return a.length?()=>{for(let[c,l]of a)c.quaternion.copy(l)}:null}function Wg(s){let e=[],t=a=>a.replace(/[^a-zA-Z0-9]/g,""),n=new Map;s.traverse(a=>{a.isBone&&n.set(t(a.name),a)});for(let[a,c]of[["L",1],["R",-1]]){let l=n.get("upperarm01"+a),d=n.get("wrist"+a),u=n.get("lowerarm01"+a);if(!l?.parent||!d||!u)continue;let h=l.parent.getWorldQuaternion(new qe).invert(),p=new I(0,0,c).applyQuaternion(h).normalize();e.push({upper:l,wrist:d,elbow:u,axis:p,neutral:l.quaternion.clone()})}if(e.length!==2)return null;let i=new qe,r=new I,o=new I;return()=>{for(let a of e)a.upper.quaternion.copy(a.neutral);s.updateMatrixWorld(!0);for(let a of e){a.wrist.getWorldPosition(r),a.elbow.getWorldPosition(o);let c=o.y-r.y,l=an.smoothstep(c,.1,.222);a.upper.quaternion.premultiply(i.setFromAxisAngle(a.axis,l*.2)).normalize()}}}var Xg={"mancuernas-0f1c8c1ac4f0.json":{"Peso muerto rumano con mancuernas":{side:0,front:.08,fade:[-.22,.015],reverse:!0}},"mancuernas-tempo-98841d0f1686.json":{"Peso muerto rumano con mancuernas \xB7 pausa de control":{side:0,front:.08,fade:[-.22,.015],reverse:!0},"Peso muerto rumano con mancuernas \xB7 retorno lento":{side:0,front:.08,fade:[-.22,.015],reverse:!0}},"remo-tempo-151fd814eccb.json":{"Remo inclinado con mancuernas \xB7 pausa de control":{side:.15,front:0,fade:[-.38,-.19],reverse:!0},"Remo inclinado con mancuernas \xB7 retorno lento":{side:.15,front:0,fade:[-.38,-.19],reverse:!0}},"remo-inclinado-db709f991a93.json":{"Remo inclinado con mancuernas":{side:.15,front:0,fade:[-.38,-.19],reverse:!0}},"elevacion-lateral-variantes-fe2935c5f6d1.json":{"Elevaci\xF3n lateral con pausa y descenso controlado":{side:.2,front:0,fade:[-.1,.14]},"Elevaci\xF3n lateral ligera":{side:.2,front:0,fade:[-.1,.14]},"Elevaci\xF3n lateral ligera \xB7 pausa de control":{side:.2,front:0,fade:[-.1,.14]},"Elevaci\xF3n lateral ligera \xB7 retorno lento":{side:.2,front:0,fade:[-.1,.14]}},"singlelateral-2b719381d6f2.json":{"Elevaci\xF3n lateral unilateral":{side:.2,front:0,fade:[-.1,.14]}},"elevacion-sentada-variantes-2fbbf1450800.json":{"Elevaci\xF3n lateral sentado":{side:.1,front:0,fade:[-.1,.14]},"Elevaci\xF3n lateral sentado \xB7 pausa de control":{side:.1,front:0,fade:[-.1,.14]},"Elevaci\xF3n lateral sentado \xB7 retorno lento":{side:.1,front:0,fade:[-.1,.14]}},"curls-laterales-pausa-40eadf83e2d3.json":{"Curl lateral y curl martillo":{side:.14,front:0,fade:[.065,.18]}}};function qg(s,e,t){let n=p=>p.replace(/[^a-zA-Z0-9]/g,""),i=new Map;s.traverse(p=>{p.isBone&&i.set(n(p.name),p)});let r=[];for(let[p,g]of[["L",1],["R",-1]]){let _=i.get("upperarm01"+p),m=i.get("wrist"+p),f=i.get("upperleg01"+p);if(!_?.parent||!m||!f)continue;let T=e.tracks.find(S=>S.name.endsWith(".quaternion")&&n(S.name.slice(0,-11))===n(_.name));T&&r.push({upper:_,wrist:m,hip:f,track:T.createInterpolant(),sign:g})}if(!r.length)return null;let o=new I,a=new I,c=new qe,l=new I,d=new I,u=new qe,h=new qe;return p=>{let g=s.scale.x;s.scale.x=Math.abs(g);for(let _ of r)_.upper.quaternion.fromArray(_.track.evaluate(p));s.updateMatrixWorld(!0);for(let _ of r){_.wrist.getWorldPosition(o),_.hip.getWorldPosition(a);let m=1-an.smoothstep(o.y-a.y,...t.fade);t.reverse&&(m=1-m),_.upper.parent.getWorldQuaternion(c).invert(),l.set(-1,0,0).applyQuaternion(c).normalize(),d.set(0,0,_.sign).applyQuaternion(c).normalize(),u.setFromAxisAngle(d,t.side*m),h.setFromAxisAngle(l,t.front*m),_.upper.quaternion.premultiply(u.multiply(h)).normalize()}s.scale.x=g}}var ja=new URLSearchParams(location.search),Xe=ja.get("file")||"",lt=ja.get("clip")||"",Mi=ja.get("appearance")!=="original",Ws=Mi&&Xe==="altfloorpress-f24996c19ed0.json"&&lt==="Press de suelo alterno",Yg="[a-z0-9_-]+\\.json",Zg=new RegExp("^"+Yg+"$"),Sh=Xe==="apertura-cierre-dedos-fb75602b1b79.json"&&["Apertura y cierre suave de manos","Apertura y cierre suave de manos \xB7 pausa de control","Apertura y cierre suave de manos \xB7 retorno lento"].includes(lt),Eh=Xe==="reloj-pelvico-5b2835083637.json"&&lt==="Reloj p\xE9lvico tumbado",Th=Xe==="muneca-mancuerna-apoyo-94dfffb81355.json"&&["Flexi\xF3n de mu\xF1eca con antebrazo apoyado","Extensi\xF3n de mu\xF1eca con antebrazo apoyado"].includes(lt),Ha=Xe==="desviacion-muneca-palanca-40ce4f44423d.json"&&lt==="Desviaci\xF3n radial y cubital con carga ligera",Wl={"new46-doorpec":["estiramiento-pectoral-marco-16f419ba55ee.json","Estiramiento pectoral en marco con codo a 90 grados"],"new46-bandplantar":["flexion-plantar-banda-46a869f9c10b.json","Flexi\xF3n plantar sentado contra banda"],"new46-ankleinvert":["inversion-tobillo-banda-2926e54d8f0c.json","Inversi\xF3n de tobillo contra banda"],"new46-ankleevert":["eversion-tobillo-banda-5f01ec1c13b1.json","Eversi\xF3n de tobillo contra banda"]},kr=Object.keys(Wl).find(s=>Wl[s][0]===Xe&&Wl[s][1]===lt),vh={"zancada-frontal-ritmos-de47a2380424.json":["Zancada hacia delante","Zancada hacia delante \xB7 con pausa de dos segundos","Zancada hacia delante \xB7 con retorno de tres segundos"],"zancada-frontal-mancuernas-5f54ef75b282.json":["Zancada al frente con mancuernas","Zancada al frente con mancuernas \xB7 pausa de dos segundos","Zancada al frente con mancuernas \xB7 retorno de tres segundos"],"zancada-posterior-carga-asimetrica-9ba96dc5d23b.json":["Zancada atr\xE1s con mancuerna en un lado","Zancada atr\xE1s con mancuerna en un lado \xB7 pausa de dos segundos","Zancada atr\xE1s con mancuerna en un lado \xB7 retorno de tres segundos"],"zancada-posterior-dos-mancuernas-7bc75eefd5f9.json":["Zancada hacia atr\xE1s con mancuernas","Zancada hacia atr\xE1s con mancuernas \xB7 pausa de control","Zancada hacia atr\xE1s con mancuernas \xB7 retorno lento"],"zancada-mancuernas-rack-ed76b7fb5080.json":["Zancada con mancuernas en posici\xF3n frontal","Zancada con mancuernas en posici\xF3n frontal \xB7 con pausa de dos segundos","Zancada con mancuernas en posici\xF3n frontal \xB7 con retorno de tres segundos"],"zancada-rodilla-equilibrio-7c28ed03a7be.json":["Zancada atr\xE1s y elevaci\xF3n de rodilla"],"sentadilla-zancada-alterna-b64fa9e1d065.json":["Sentadilla y zancada posterior alternadas","Sentadilla y zancada posterior alternadas \xB7 con pausa de dos segundos","Sentadilla y zancada posterior alternadas \xB7 con retorno de tres segundos"]},Kg=Object.prototype.hasOwnProperty.call(vh,Xe)&&vh[Xe].includes(lt),Jg=Xe==="zancada-posterior-cruzada-813e3e6b91eb.json"&&["Zancada cruzada posterior","Zancada cruzada posterior \xB7 con pausa de dos segundos","Zancada cruzada posterior \xB7 con retorno de tres segundos"].includes(lt),bh={"puente-una-pierna-ritmos-a49d9bda6d3a.json":["Puente de gl\xFAteo a una pierna","Puente de gl\xFAteo a una pierna \xB7 pausa de control","Puente de gl\xFAteo a una pierna \xB7 retorno lento","Puente a una pierna con pausa de dos segundos"],"puente-marcha-alterna-f62e2bcc2f4c.json":["Puente de gl\xFAteos con marcha alterna","Puente de gl\xFAteos con marcha alterna \xB7 pausa de dos segundos","Puente de gl\xFAteos con marcha alterna \xB7 retorno de tres segundos"],"balanceo-rana-06a2dfccb4e8.json":["Balanceo de aductores en posici\xF3n rana"]},$g=Object.prototype.hasOwnProperty.call(bh,Xe)&&bh[Xe].includes(lt),Qg=Xe==="balanceo-rana-06a2dfccb4e8.json"&&lt==="Balanceo de aductores en posici\xF3n rana",Xl={"puente-plantas-juntas-8daadebbe22e.json":[2,[.65,.78,.58],["Puente de gl\xFAteos con plantas juntas","Puente de gl\xFAteos con plantas juntas \xB7 con pausa de dos segundos","Puente de gl\xFAteos con plantas juntas \xB7 con retorno de tres segundos"]],"rotacion-cadera-prona-e5101876990f.json":[2,[.68,.73,-.61],["Rotaci\xF3n interna de cadera boca abajo"]],"control-cadera-prona-2099ceb9b88c.json":[2,[.82,.62,-.56],["Extensi\xF3n corta de cadera boca abajo con rodilla flexionada"]],"cadera-balanceo-diagonal-f1ffa4212310.json":[1,[1,.51,.56],["Balanceo posterior de cadera en apoyo diagonal"]],"cadera-elevacion-posterior-a200a4e8070b.json":[3,[-.76,.62,-.83],["Despegue activo de pierna en posici\xF3n 90\u201390"]],"cadera-abduccion-cuadrupedia-325811077296.json":[2,[.72,.69,.63],["Abducci\xF3n de cadera en cuadrupedia"]],"flexor-cadera-pie-pared-2b5674e0a154.json":[1,[1,.27,.28],["Estiramiento de flexor de cadera con pie en pared"]],"zancada-rotacion-toracica-039bfdf466fd.json":[0,[.61,.51,1],["Rotaci\xF3n tor\xE1cica en zancada con mano apoyada"]],"bisagra-apertura-apoyo-eb8b0e85ce1f.json":[1,[.94,.39,.43],["Bisagra con apertura de cadera y apoyo","Bisagra con apertura de cadera y apoyo \xB7 con pausa de dos segundos","Bisagra con apertura de cadera y apoyo \xB7 con retorno de tres segundos"]],"zancada-salto-cambio-a8dd5a95ec68.json":[1,[1,.2,.4],["Zancada con cambio de piernas en salto"]],"press-cubano-mancuernas-eed94c66dfe9.json":[0,[.37,.23,1],["Press cubano con mancuernas"]],"circulo-hombro-unilateral-91ca38ebb705.json":[1,[.88,.29,.66],["CAR de hombro unilateral"]],"descenso-lateral-escalon-1df0b0c7b5cb.json":[0,[.29,.22,1],["Descenso lateral de escal\xF3n con toque de tal\xF3n"]],"elevacion-pelvis-escalon-f52a67e733e3.json":[0,[.28,.3,1],["Elevaci\xF3n lateral de pelvis en escal\xF3n"]],"patadas-cortas-tumbado-0663ed088bf2.json":[1,[1,.86,.51],["Patadas alternas cortas tumbado","Patadas alternas cortas tumbado \xB7 con pausa de dos segundos","Patadas alternas cortas tumbado \xB7 con retorno de tres segundos"]],"cruces-piernas-tumbado-9a8afcf646d5.json":[1,[.345,1,.621],["Cruces controlados de piernas tumbado","Cruces controlados de piernas tumbado \xB7 con pausa de dos segundos","Cruces controlados de piernas tumbado \xB7 con retorno de tres segundos"]],"abduccion-lateral-suelo-bab7127807eb.json":[1,[-1,.58,.72],["Abducci\xF3n lateral","Abducci\xF3n lateral \xB7 pausa de control","Abducci\xF3n lateral \xB7 retorno lento"]],"apertura-cadera-lateral-43b595ff41a1.json":[2,[-.77,.97,-1],["Apertura de cadera de lado","Apertura de cadera de lado \xB7 pausa de control","Apertura de cadera de lado \xB7 retorno lento"]],"cuadrupedia-extension-cadera-e33544984516.json":[1,[1,.54,.51],["Extensi\xF3n de cadera en cuadrupedia","Extensi\xF3n de cadera en cuadrupedia \xB7 pausa de control","Extensi\xF3n de cadera en cuadrupedia \xB7 retorno lento"]],"sosten-oso-52b7b9325c9a.json":[1,[1,.36,.44],["Cuadrupedia con rodillas suspendidas"]],"plancha-toque-lateral-punta-7216b8e73ef8.json":[2,[1,.84,-.79],["Plancha alta con toque lateral de punta","Plancha alta con toque lateral de punta \xB7 con pausa de dos segundos","Plancha alta con toque lateral de punta \xB7 con retorno de tres segundos"]],"plancha-toque-hombros-d9a880c5b0ec.json":[2,[.86,.64,1],["Toque alterno de hombros","Toque alterno de hombros \xB7 pausa de control","Toque alterno de hombros \xB7 retorno lento"]],"talones-con-mancuernas-1ec8d706cbfa.json":[1,[1,.51,.65],["Talones con mancuernas","Talones con mancuernas \xB7 pausa de control","Talones con mancuernas \xB7 retorno lento"]],"extension-rodilla-dos-segundos-60b1cfc0e08d.json":[1,[1,.4,.41],["Extensi\xF3n de rodilla sentada con pausa"]],"sentadilla-dividida-ritmos-1f55190f5fe5.json":[1,[1,.52,.36],["Sentadilla dividida con descenso controlado","Sentadilla dividida con pausa inferior"]],"sentadilla-dividida-repeticion-y-media-1f1f8cece058.json":[1,[1,.52,.36],["Sentadilla dividida de una repetici\xF3n y media"]],"sentadilla-goblet-repeticion-y-media-24563dba30c6.json":[0,[.62,.59,1],["Sentadilla goblet de una repetici\xF3n y media"]],"sentadilla-goblet-ritmos-240837afa80e.json":[0,[.62,.59,1],["Sentadilla goblet con descenso controlado","Sentadilla goblet con pausa inferior"]],"press-hombros-repeticion-y-media-00c8fba14cc2.json":[0,[.49,.51,1],["Press de hombros de una repetici\xF3n y media"]],"sentadilla-postura-estrecha-5a65d0beb52a.json":[1,[.194,.167,1],["Sentadilla con postura estrecha","Sentadilla con postura estrecha \xB7 pausa de dos segundos","Sentadilla con postura estrecha \xB7 retorno de tres segundos"]],"sentadilla-postura-amplia-d0ca2610d0c7.json":[1,[.194,.167,1],["Sentadilla con postura amplia","Sentadilla con postura amplia \xB7 pausa de control","Sentadilla con postura amplia \xB7 retorno lento"]],"sentadilla-dos-mancuernas-pecho-f5cc03b47da0.json":[1,[.358,.186,1],["Sentadilla con dos mancuernas al pecho","Sentadilla con dos mancuernas al pecho \xB7 pausa de control","Sentadilla con dos mancuernas al pecho \xB7 retorno lento"]],"sentadilla-a-silla-5a71fdfef371.json":[1,[1,.209,.711],["Sentadilla a silla","Sentadilla a silla \xB7 pausa de control","Sentadilla a silla \xB7 retorno lento"]],"sentadilla-cuna-talones-0c8aeee82b5f.json":[1,[.973,.229,1],["Sentadilla con talones sobre cu\xF1a de ejercicio","Sentadilla con talones sobre cu\xF1a de ejercicio \xB7 pausa de dos segundos","Sentadilla con talones sobre cu\xF1a de ejercicio \xB7 retorno de tres segundos"]],"sentadilla-ciclista-mancuerna-d0903aa0009c.json":[1,[.654,.214,1],["Sentadilla ciclista con mancuerna al pecho","Sentadilla ciclista con mancuerna al pecho \xB7 pausa de dos segundos","Sentadilla ciclista con mancuerna al pecho \xB7 retorno de tres segundos"]],"sentadilla-trasera-barra-12d935d214ef.json":[1,[.589,.202,1],["Sentadilla trasera con barra","Sentadilla trasera con barra \xB7 con pausa de dos segundos","Sentadilla trasera con barra \xB7 con retorno de tres segundos"]],"sentadilla-barra-hasta-banco-2e8e30ff58ab.json":[1,[.701,.188,1],["Sentadilla con barra hasta banco","Sentadilla con barra hasta banco \xB7 con pausa de dos segundos","Sentadilla con barra hasta banco \xB7 con retorno de tres segundos"]],"sentadilla-frontal-barra-c57ac750c78a.json":[1,[.537,.182,1],["Sentadilla frontal con barra","Sentadilla frontal con barra \xB7 con pausa de dos segundos","Sentadilla frontal con barra \xB7 con retorno de tres segundos"]],"sentadilla-zercher-barra-cc0480d3ece2.json":[1,[.597,.206,1],["Sentadilla Zercher con barra"]],"sentadilla-profunda-traslado-peso-a4eb3c00bfdb.json":[1,[.416,.18,1],["Sentadilla profunda sostenida con traslado de peso"]],"sentadilla-una-pierna-283e92db17db.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla a una pierna"]],"sentadilla-pistol-libre-2be92745b8b4.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla pistol libre"]],"sentadilla-pistol-contrapeso-5d8db3786d32.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla pistol con contrapeso de mancuerna"]],"sentadilla-pistol-contrapeso-ritmos-6c6a92df4f60.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla pistol con contrapeso de mancuerna \xB7 con pausa de dos segundos","Sentadilla pistol con contrapeso de mancuerna \xB7 con retorno de tres segundos"]],"sentadilla-pistol-banco-3cfd7f9c1bd7.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla pistol hasta banco"]],"sentadilla-pistol-banco-ritmos-f2377675b1ea.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla pistol hasta banco \xB7 con pausa de dos segundos","Sentadilla pistol hasta banco \xB7 con retorno de tres segundos"]],"sentadilla-patinador-d61aa26cc8b6.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla de patinador a una pierna"]],"sentadilla-patinador-ritmos-61d8fe6db622.json":[1,[1.68,1.39,2.77,.14,.87,.12],["Sentadilla de patinador a una pierna \xB7 con pausa de dos segundos","Sentadilla de patinador a una pierna \xB7 con retorno de tres segundos"]],"sentadilla-amplia-mancuerna-d2a2ca29aa2c.json":[1,[1.5,1.51,3.12,.14,.9,.08],["Sentadilla amplia con mancuerna","Sentadilla amplia con mancuerna \xB7 pausa de control","Sentadilla amplia con mancuerna \xB7 retorno lento"]],"sentadilla-barra-sobre-cabeza-8937ab553a68.json":[1,[1.25,1.64,3.78,.14,1.08,.08],["Sentadilla con barra sobre la cabeza"]],"zancada-caminando-ritmos-3712631e606d.json":[1,[2.46,1.42,2.76],["Zancadas caminando","Zancadas caminando \xB7 con pausa de dos segundos","Zancadas caminando \xB7 con retorno de tres segundos"]],"sentadilla-paso-lateral-568a4fc666eb.json":[1,[.62,1.43,3.16],["Sentadilla y paso lateral \xB7 intervalos breves"]],"caminata-puntas-096377ebbf03.json":[1,[2.94,1.27,2.69],["Caminata sobre puntas"]],"caminata-talones-170958dce45d.json":[1,[2.94,1.27,2.69],["Caminata sobre talones"]],"sentadilla-camaron-apoyo-1f03115d5faa.json":[1,[2.72,1.42,1.95,.14,.87,.12],["Sentadilla camar\xF3n con apoyo auxiliar"]],"sentadilla-camaron-apoyo-ritmos-6437b18a64a6.json":[1,[2.72,1.42,1.95,.14,.87,.12],["Sentadilla camar\xF3n con apoyo auxiliar \xB7 con pausa de dos segundos","Sentadilla camar\xF3n con apoyo auxiliar \xB7 con retorno de tres segundos"]],"sentadilla-sissy-apoyo-4e4508dde613.json":[1,[2.9,1.22,1.58,.14,.87,.12],["Sentadilla sissy con apoyo de mano"]],"subida-lateral-plataforma-41f7efb6a1b0.json":[1,[1.65,1.35,3.18,.27,.9,.08],["Subida lateral a plataforma"]],"subida-lateral-plataforma-ritmos-cc12d1e9c93a.json":[1,[1.65,1.35,3.18,.27,.9,.08],["Subida lateral a plataforma \xB7 con pausa de dos segundos","Subida lateral a plataforma \xB7 con retorno de tres segundos"]],"subida-cruzada-plataforma-306f0d84d7eb.json":[1,[1.25,1.62,3.49,.27,.9,.28],["Subida cruzada a plataforma"]],"subida-cruzada-plataforma-ritmos-76d37864b0b7.json":[1,[1.25,1.62,3.49,.27,.9,.28],["Subida cruzada a plataforma \xB7 con pausa de dos segundos","Subida cruzada a plataforma \xB7 con retorno de tres segundos"]],"sentadilla-dividida-pie-elevado-eb5fa87bff57.json":[1,[2.89,1.49,2.19,0,.89,.12],["Sentadilla dividida con pie delantero en plataforma"]],"sentadilla-dividida-pie-elevado-ritmos-876cd29d0fd8.json":[1,[2.89,1.49,2.19,0,.89,.12],["Sentadilla dividida con pie delantero en plataforma \xB7 retorno de tres segundos","Sentadilla dividida con pie delantero en plataforma \xB7 pausa de dos segundos"]],"sentadilla-dividida-mancuernas-9207b7e0e028.json":[1,[2.89,1.49,2.19,0,.89,.12],["Sentadilla dividida con mancuernas \xB7 retorno lento","Sentadilla dividida con mancuernas \xB7 pausa de control","Sentadilla dividida con mancuernas"]],"sentadilla-bulgara-mancuerna-b7894c057881.json":[1,[2.78,1.45,2.25,0,.89,-.13],["Sentadilla b\xFAlgara con mancuerna"]],"peso-muerto-rumano-apoyo-b-0a2b49b08670.json":[1,[2.64,1.4,2.43,0,.89,.12],["Peso muerto rumano con apoyo en B \xB7 retorno de tres segundos","Peso muerto rumano con apoyo en B \xB7 pausa de dos segundos","Peso muerto rumano con apoyo en B"]],"peso-muerto-rumano-carga-unilateral-4eded6570999.json":[1,[2.64,1.4,2.43,0,.89,.12],["Peso muerto rumano con carga unilateral \xB7 retorno de tres segundos","Peso muerto rumano con carga unilateral \xB7 pausa de dos segundos","Peso muerto rumano con carga unilateral"]],"peso-muerto-mancuernas-laterales-0da83fe9f004.json":[1,[2.64,1.4,2.43,0,.89,.12],["Peso muerto con mancuernas a los lados","Peso muerto con mancuernas a los lados \xB7 pausa de control","Peso muerto con mancuernas a los lados \xB7 retorno lento"]],"peso-muerto-convencional-barra-1b32ea5acb1b.json":[1,[2.45,1.41,2.87,0,.89,.12],["Peso muerto convencional con barra \xB7 con retorno de tres segundos","Peso muerto convencional con barra \xB7 con pausa de dos segundos","Peso muerto convencional con barra"]],"peso-muerto-sumo-barra-34d0750ef5d6.json":[1,[2.45,1.41,2.87,0,.89,.12],["Peso muerto sumo con barra \xB7 con retorno de tres segundos","Peso muerto sumo con barra \xB7 con pausa de dos segundos","Peso muerto sumo con barra"]],"peso-muerto-barra-hexagonal-583a01a39b7b.json":[1,[2.45,1.41,2.87,0,.89,.12],["Peso muerto con barra hexagonal"]],"peso-muerto-amplio-mancuerna-f095c700b947.json":[1,[2.64,1.4,2.43,0,.89,.12],["Peso muerto con postura amplia","Peso muerto con postura amplia \xB7 pausa de control","Peso muerto con postura amplia \xB7 retorno lento"]],"piloto-341-12d732664809.json":[1,[.88,.26,.68],["Rueda abdominal desde rodillas"]],"piloto-338-1921784ae367.json":[1,[.95,.52,.53],["Plancha alta con arrastre lateral de mancuerna"]],"piloto-339-1efdc23577f0.json":[1,[.95,.52,.53],["Plancha alta con arrastre lateral de mancuerna \xB7 pausa de dos segundos"]],"piloto-347-4b4e89e4b5dd.json":[1,[-.23,.27,1],["Elevaci\xF3n de pelvis en plancha lateral"]],"piloto-346-54034be7c7bc.json":[1,[-.23,.27,1],["Plancha lateral con piernas extendidas"]],"piloto-342-6b9ab1d7b1d8.json":[1,[.88,.26,.68],["Rueda abdominal de pie con recorrido parcial"]],"piloto-348-7aae2a8d6f08.json":[1,[-.21,.22,1],["Plancha Copenhagen de aductores"]],"piloto-349-a0abb6d02c8a.json":[1,[-.21,.22,1],["Aducci\xF3n de pierna inferior en Copenhagen"]],"piloto-345-a839e6391b2d.json":[1,[.8,.47,.66],["Plancha abdominal \xB7 ritmo suave"]],"piloto-340-ae323fcce72d.json":[1,[.95,.52,.53],["Plancha alta con arrastre lateral de mancuerna \xB7 retorno de tres segundos"]],"piloto-344-c6d0cc571f6f.json":[1,[.8,.47,.66],["Plancha abdominal \xB7 intervalos breves"]],"piloto-343-d5a8f7cb3d51.json":[1,[.8,.47,.66],["Plancha alta con alcance alterno"]],"piloto-357-08ce739782e1.json":[1,[.98,.41,.36],["Bisagra de cadera a una pierna sin apoyo"]],"piloto-361-0aeeb25cd93e.json":[1,[-2.75,1.52,-.93],["Bisagra de cadera con apoyo"]],"piloto-355-16fa42545e47.json":[1,[.94,.4,.58],["Bisagra de cadera \xB7 retorno lento"]],"piloto-352-3fe8a311f241.json":[1,[.83,.4,.87],["Extensi\xF3n tor\xE1cica sobre rodillo"]],"piloto-351-4bd31d88a5cf.json":[1,[.83,.4,.87],["Press Pallof sentado sin respaldo"]],"piloto-360-4eb9fd100cf6.json":[1,[3.25,1.55,2.72],["Paseo unilateral en rack frontal"]],"piloto-354-59da6aa97027.json":[1,[.94,.4,.58],["Bisagra de cadera \xB7 pausa de control"]],"piloto-359-686e9d41c33f.json":[1,[3.25,1.55,2.72],["Paseo de maleta unilateral"]],"piloto-353-a97346438131.json":[1,[.94,.4,.58],["Bisagra de cadera"]],"piloto-350-b12f05acf727.json":[1,[.83,.4,.87],["Plancha lateral con alcance antirrotaci\xF3n de banda"]],"piloto-358-f02d3c5aaf7d.json":[1,[3.25,1.55,2.72],["Paseo con dos kettlebells en rack frontal"]],"piloto-356-f39995370bb4.json":[1,[-.23,.27,1],["Elevaci\xF3n de pierna inferior de lado"]],"piloto-363-072b20d207fc.json":[1,[-2.75,1.52,-.93],["Bisagra de cadera con apoyo \xB7 retorno lento"]],"piloto-362-10d52e50bf49.json":[1,[-2.75,1.52,-.93],["Bisagra de cadera con apoyo \xB7 pausa de control"]],"piloto-373-2a12af1d4572.json":[1,[2.12,1.42,2.39],["Flexi\xF3n de b\xEDceps sentado"]],"piloto-372-37abae83db9a.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps con agarre prono \xB7 retorno lento"]],"piloto-365-5bd27102c682.json":[1,[2.05,1.47,2.32],["Curl Zottman con mancuernas \xB7 con pausa de dos segundos"]],"piloto-368-658d2e93e0b9.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps con agarre martillo"]],"piloto-366-78df3397ee54.json":[1,[2.05,1.47,2.32],["Curl Zottman con mancuernas \xB7 con retorno de tres segundos"]],"piloto-369-7c28d74cb74a.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps con agarre martillo \xB7 pausa de control"]],"piloto-364-9060eb4b1800.json":[1,[2.05,1.47,2.32],["Curl Zottman con mancuernas"]],"piloto-371-9585c610f40e.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps con agarre prono \xB7 pausa de control"]],"piloto-370-9807155e9310.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps con agarre martillo \xB7 retorno lento"]],"piloto-367-b34b76511fc7.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps con agarre prono"]],"piloto-385-072060f00f3d.json":[1,[2.1,1.43,2.1],["Rotaci\xF3n de caderas sentado en posici\xF3n 90\u201390 \xB7 retorno de tres segundos"]],"piloto-376-2d76b8acb1c2.json":[1,[2.05,1.47,2.32],["Sujeci\xF3n de b\xEDceps a medio recorrido"]],"piloto-378-32ae1c6b352d.json":[1,[2.05,1.47,2.32],["Sujeci\xF3n de b\xEDceps a medio recorrido \xB7 ritmo suave"]],"piloto-374-3c2e90212ad3.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps sentado \xB7 pausa de control"]],"piloto-380-5dbed0e9184f.json":[1,[.08,1.47,3.07],["\xC1ngel de pared con brazos y codos apoyados \xB7 pausa de dos segundos"]],"piloto-384-8f2754b58031.json":[1,[2.1,1.43,2.1],["Rotaci\xF3n de caderas sentado en posici\xF3n 90\u201390 \xB7 pausa de dos segundos"]],"piloto-377-a7bc26f302a0.json":[1,[2.05,1.47,2.32],["Sujeci\xF3n de b\xEDceps a medio recorrido \xB7 intervalos breves"]],"piloto-382-adffaaa99869.json":[1,[2.1,1.43,2.1],["Balanceo de aductores con una pierna extendida"]],"piloto-383-af245475990d.json":[1,[2.1,1.43,2.1],["Rotaci\xF3n de caderas sentado en posici\xF3n 90\u201390"]],"piloto-381-bbe82b3d81d6.json":[1,[.08,1.47,3.07],["\xC1ngel de pared con brazos y codos apoyados \xB7 retorno de tres segundos"]],"piloto-375-cad9cd558ab8.json":[1,[2.05,1.47,2.32],["Flexi\xF3n de b\xEDceps sentado \xB7 retorno lento"]],"piloto-379-e6dd34dc91f5.json":[1,[.08,1.47,3.07],["\xC1ngel de pared con brazos y codos apoyados"]],"piloto-408-0369c3b7335f.json":[1,[1.75,1.42,2.62],["Saltos bajos con aterrizaje controlado"]],"piloto-395-05b13feab601.json":[1,[1.35,1.38,2.7],["Paso en V sin salto"]],"piloto-388-0a93986a1ae5.json":[1,[-2.86,1.52,2.33],["Caminata de pasos cortos junto a pared"]],"piloto-393-0c6c1083cce5.json":[1,[1.35,1.38,2.7],["Paso de patinador sin salto \xB7 ritmo suave"]],"piloto-406-0dd401dd27cf.json":[1,[1.68,1.42,2.7],["Desplazamiento lateral con cambio de direcci\xF3n"]],"piloto-390-1e65dd8917ce.json":[1,[-2.86,1.52,2.33],["Caminata de pasos cortos junto a pared \xB7 ritmo suave"]],"piloto-400-2701d5143f99.json":[1,[1.68,1.42,2.7],["Rodillas alternas sin salto \xB7 ritmo suave"]],"piloto-386-289fc0c5f858.json":[1,[2.68,1.48,2.55],["Estiramiento dorsal con apoyo"]],"piloto-399-2cc5b5e2eb1c.json":[1,[1.68,1.42,2.7],["Rodillas alternas sin salto \xB7 intervalos breves"]],"piloto-404-346cdf1b7164.json":[1,[1.68,1.42,2.7],["Paso lateral con alcance contralateral"]],"piloto-392-34de23e0a5c7.json":[1,[1.35,1.38,2.7],["Paso de patinador sin salto \xB7 intervalos breves"]],"piloto-397-38324b573833.json":[1,[1.35,1.38,2.7],["Paso adelante y atr\xE1s"]],"piloto-398-5982631e26e7.json":[1,[1.68,1.42,2.7],["Rodillas alternas sin salto"]],"piloto-396-5a43b0f10569.json":[1,[1.35,1.38,2.7],["Doble paso lateral"]],"piloto-389-70532fcda920.json":[1,[-2.86,1.52,2.33],["Caminata de pasos cortos junto a pared \xB7 intervalos breves"]],"piloto-401-8193ed936244.json":[1,[2.38,1.52,2.63],["Caminata continua en casa"]],"piloto-405-832bdd67e56d.json":[1,[1.68,1.42,2.7],["Desplazamiento lateral de agilidad"]],"piloto-394-89ed6f7d6ea9.json":[1,[1.35,1.38,2.7],["Paso lateral con alcance frontal"]],"piloto-402-93cb4fea42a6.json":[1,[2.38,1.52,2.63],["Caminata continua en casa \xB7 intervalos breves"]],"piloto-387-944a4ad6540f.json":[1,[2.1,1.43,2.1],["Postura del ni\xF1o"]],"piloto-403-a26374126941.json":[1,[2.38,1.52,2.63],["Caminata continua en casa \xB7 ritmo suave"]],"piloto-407-c5eccde6b807.json":[1,[1.68,1.42,2.7],["Pasos cruzados de coordinaci\xF3n"]],"piloto-409-c81d2f4b1877.json":[1,[1.75,1.42,2.62],["Saltos con apertura de piernas"]],"piloto-391-ecef08a52e7e.json":[1,[1.35,1.38,2.7],["Paso de patinador sin salto"]],"piloto-429-0078bb8bb18d.json":[1,[2.75,1.55,2.75],["Marcha del granjero con mancuernas"]],"piloto-432-0e463ed84bea.json":[1,[2.36,2.45,3.66],["Cruce carioca lateral en escalera"]],"piloto-418-11c43d605d8f.json":[1,[2.05,1.61,2.8],["Salto corto hacia delante con aterrizaje estable"]],"piloto-411-1572b4ad566c.json":[1,[1.75,1.42,2.62],["Saltos con apertura de piernas \xB7 ritmo suave"]],"piloto-410-159cd1c20adc.json":[1,[1.75,1.42,2.62],["Saltos con apertura de piernas \xB7 intervalos breves"]],"piloto-421-1ad491ab8fff.json":[1,[3.19,1.65,2.4],["Salto al caj\xF3n con recepci\xF3n estable"]],"piloto-417-2c7db62825d0.json":[1,[1.75,1.42,2.62],["Salto adelante a una pierna con estabilizaci\xF3n"]],"piloto-420-2d15a521f1a8.json":[1,[2.05,1.61,2.8],["Salto corto hacia delante con aterrizaje estable \xB7 retorno de tres segundos"]],"piloto-433-3b0ffcff5737.json":[1,[1.95,1.56,2.61],["Carrera en el lugar con rodillas altas"]],"piloto-426-3dd71b0a9c83.json":[1,[1.8,2.4,2.82],["Saltos sobre trazado hexagonal"]],"piloto-430-4470056572b3.json":[1,[2.36,2.45,3.66],["Escalera de agilidad dentro-dentro-fuera-fuera"]],"piloto-419-630a9fc61ca0.json":[1,[2.05,1.61,2.8],["Salto corto hacia delante con aterrizaje estable \xB7 pausa de dos segundos"]],"piloto-412-64bf9aa5f62a.json":[1,[1.75,1.42,2.62],["Saltos cortos sobre una l\xEDnea"]],"piloto-424-6d967cc02b2a.json":[1,[2.05,1.61,2.8],["Saltos laterales sobre valla baja"]],"piloto-415-72b3f5d26bf3.json":[1,[1.75,1.42,2.62],["Salto lateral de patinador"]],"piloto-413-812ca7c24e08.json":[1,[1.75,1.42,2.62],["Saltos pogo bilaterales"]],"piloto-422-98a660c66218.json":[1,[3.19,1.65,2.4],["Recepci\xF3n desde caj\xF3n bajo sin rebote"]],"piloto-427-c96cd131027d.json":[1,[3.19,1.65,2.4],["Salto reactivo desde caj\xF3n bajo"]],"piloto-428-ca83fb277fe7.json":[1,[2.75,1.55,2.75],["Caminata del granjero con mancuernas"]],"piloto-431-d8334df0bf89.json":[1,[2.36,2.45,3.66],["Icky shuffle en escalera de agilidad"]],"piloto-414-dd635473828d.json":[1,[1.75,1.42,2.62],["Saltos pogo unipodales"]],"piloto-416-e87184ea24b3.json":[1,[1.75,1.42,2.62],["Salto de patinador con pausa de equilibrio"]],"piloto-425-f985f6362689.json":[1,[1.8,2.4,2.82],["Saltos unipodales en cruz"]],"piloto-423-fefc194c5073.json":[1,[2.18,1.63,2.78],["Salto con giro de 180 grados"]],"piloto-452-09bcd167a252.json":[1,[1.73,1.67,3.12],["Press de hombro unilateral"]],"piloto-437-10dd6272745a.json":[1,[1.79,1.56,2.76],["Trote suave en el lugar \xB7 ritmo suave"]],"piloto-440-1221295525d4.json":[1,[-1.45,1.39,2.06],["Flexi\xF3n de b\xEDceps con apoyo \xB7 retorno lento"]],"piloto-445-24292990d789.json":[1,[1.69,1.59,3.18],["Sujeci\xF3n bilateral de mancuernas \xB7 intervalos breves"]],"piloto-446-3911723d72a5.json":[1,[1.69,1.59,3.18],["Sujeci\xF3n bilateral de mancuernas \xB7 ritmo suave"]],"piloto-451-3e9fd2759dc5.json":[1,[1.58,1.49,2.56],["Press alterno sentado"]],"piloto-447-41f1eac79e46.json":[1,[1.73,1.67,3.12],["Elevaci\xF3n diagonal con mancuerna"]],"piloto-434-435b698986ea.json":[1,[1.79,1.56,2.76],["Pasos r\xE1pidos en el lugar"]],"piloto-455-43f25f4277b2.json":[1,[2.42,1.32,2.14],["Elevaci\xF3n de cadera con espalda en banco"]],"piloto-457-4861a0e195f3.json":[1,[1.73,1.67,3.12],["Paseo del camarero con carga elevada"]],"piloto-436-50906995fae7.json":[1,[1.79,1.56,2.76],["Trote suave en el lugar \xB7 intervalos breves"]],"piloto-441-5a7ae4ab11b8.json":[1,[2.42,1.32,2.14],["Puente de gl\xFAteos con mancuerna"]],"piloto-444-61473f0f5332.json":[1,[1.69,1.59,3.18],["Sujeci\xF3n bilateral de mancuernas"]],"piloto-448-649899fbc1fe.json":[1,[1.58,1.49,2.56],["Press de hombros sentado"]],"piloto-454-7b94587a5603.json":[1,[1.73,1.67,3.12],["Push press con mancuernas"]],"piloto-449-8018088f253f.json":[1,[1.58,1.49,2.56],["Press de hombros sentado \xB7 pausa de control"]],"piloto-453-8620cf4f4406.json":[1,[1.58,1.49,2.56],["Press Z sentado en el suelo"]],"piloto-439-a4b2dc9c501a.json":[1,[-1.45,1.39,2.06],["Flexi\xF3n de b\xEDceps con apoyo \xB7 pausa de control"]],"piloto-438-b050315eee46.json":[1,[-1.45,1.39,2.06],["Flexi\xF3n de b\xEDceps con apoyo"]],"piloto-435-d2239948de48.json":[1,[1.79,1.56,2.76],["Trote suave en el lugar"]],"piloto-450-d3319411e74d.json":[1,[1.58,1.49,2.56],["Press de hombros sentado \xB7 retorno lento"]],"piloto-442-e7393ae95832.json":[1,[2.42,1.32,2.14],["Puente de gl\xFAteos con mancuerna \xB7 pausa de control"]],"piloto-456-f09061875817.json":[1,[1.73,1.67,3.12],["Peso muerto rumano a una pierna con mancuerna"]],"piloto-443-f34c0c3f48cc.json":[1,[2.42,1.32,2.14],["Puente de gl\xFAteos con mancuerna \xB7 retorno lento"]],"piloto-473-023b69e52f9a.json":[1,[1.82,1.65,2.88],["Paso lateral sobre l\xEDnea con rodilla alta"]],"piloto-480-071860916d5d.json":[1,[2.19,1.42,2.62],["Caminata de cangrejo"]],"piloto-462-0849afd71507.json":[1,[2.04,1.55,3.03],["Sentadilla y press con mancuernas \xB7 con pausa de dos segundos"]],"piloto-477-0d333ad8cead.json":[1,[1.76,1.62,3.04],["Hip airplane a una pierna sin apoyo"]],"piloto-465-11c5d637f122.json":[1,[2.55,1.62,3.87],["Sujeci\xF3n unilateral de mancuerna \xB7 intervalos breves"]],"piloto-464-24801f11e766.json":[1,[2.55,1.62,3.87],["Sujeci\xF3n unilateral de mancuerna"]],"piloto-467-249cc17c20c7.json":[1,[1.87,1.7,3.33],["Arrancada unilateral con mancuerna"]],"piloto-470-2faac5d2614e.json":[1,[2.5,1.47,2.4],["Hip thrust a una pierna con banco"]],"piloto-475-30843080b88f.json":[1,[1.82,1.65,2.88],["Paso lateral sobre l\xEDnea con rodilla alta \xB7 retorno de tres segundos"]],"piloto-460-365ba1659d66.json":[1,[2.04,1.55,3.03],["Cargada de mancuernas hasta los hombros \xB7 con retorno de tres segundos"]],"piloto-476-37d827229d03.json":[1,[1.76,1.62,3.04],["Abducci\xF3n con apoyo y retorno lento"]],"piloto-458-41974397535f.json":[1,[2.04,1.55,3.03],["Cargada de mancuernas hasta los hombros"]],"piloto-479-488d6e5e72a6.json":[1,[2.19,1.42,2.62],["Marcha diagonal con minibanda"]],"piloto-474-7166fa788b66.json":[1,[1.82,1.65,2.88],["Paso lateral sobre l\xEDnea con rodilla alta \xB7 pausa de dos segundos"]],"piloto-472-89bc05c91d19.json":[1,[2.5,1.47,2.4],["Hip thrust a una pierna con banco \xB7 retorno de tres segundos"]],"piloto-469-a35b594f8197.json":[1,[2.5,1.47,2.4],["Flexi\xF3n de rodilla boca abajo con correa"]],"piloto-459-a4992edb2821.json":[1,[2.04,1.55,3.03],["Cargada de mancuernas hasta los hombros \xB7 con pausa de dos segundos"]],"piloto-471-ab42c6a95cc1.json":[1,[2.5,1.47,2.4],["Hip thrust a una pierna con banco \xB7 pausa de dos segundos"]],"piloto-461-af10f03abe8a.json":[1,[2.04,1.55,3.03],["Sentadilla y press con mancuernas"]],"piloto-478-b19ac015e7e5.json":[1,[1.76,1.62,3.04],["Caminata lateral con minibanda"]],"piloto-481-de1cb75815a0.json":[1,[2.19,1.42,2.62],["Caminata de cangrejo \xB7 con pausa de dos segundos"]],"piloto-468-df285917dfe7.json":[1,[2.5,1.47,2.4],["Apertura de pecho sobre rodillo longitudinal"]],"piloto-466-ecdea9d89a44.json":[1,[2.55,1.62,3.87],["Sujeci\xF3n unilateral de mancuerna \xB7 ritmo suave"]],"piloto-463-fd26f84d48a9.json":[1,[2.04,1.55,3.03],["Sentadilla y press con mancuernas \xB7 con retorno de tres segundos"]],"piloto-509-010a8239168c.json":[1,[1.34,1.46,2.85],["Boxeo al aire suave \xB7 intervalos breves"]],"piloto-515-1836e3d6f0bf.json":[1,[1.1,1.47,2.71],["Boxeo al aire con pasos \xB7 intervalos breves"]],"piloto-505-1a79ceb42906.json":[1,[1.69,1.4,2.2],["Marcha supina con banda entre pies"]],"piloto-494-1c006c464484.json":[1,[-2.16,1.37,2.16],["Flexi\xF3n de recorrido ondulado"]],"piloto-491-22436e4053c6.json":[1,[-2.24,1.24,2.18],["Flexi\xF3n con empuje explosivo"]],"piloto-522-2bb4a863de49.json":[1,[1.76,1.45,2.76],["Salto de cuerda con desplazamiento lateral"]],"piloto-497-30592bd62e8b.json":[1,[2.04,1.57,2.85],["Burpee completo con transici\xF3n al suelo"]],"piloto-502-330378a0fa56.json":[1,[-1.49,1.75,3.46],["Windmill con kettlebell elevada"]],"piloto-517-3375eadd557e.json":[1,[1.34,1.46,2.85],["Golpes ascendentes al aire sin carga"]],"piloto-483-34f17a1189ad.json":[1,[2.03,1.38,2.65],["Escalador lento"]],"piloto-487-37f8702dee1c.json":[1,[2.03,1.38,2.65],["Caminata de oso"]],"piloto-490-3f1f408a6dd7.json":[1,[-2.24,1.24,2.18],["Flexi\xF3n unilateral con apoyo de mano auxiliar \xB7 con retorno de tres segundos"]],"piloto-510-45378ab1d01a.json":[1,[1.34,1.46,2.85],["Boxeo al aire suave \xB7 ritmo suave"]],"piloto-493-4ed591164690.json":[1,[-2.24,1.24,2.18],["Flexi\xF3n con empuje explosivo \xB7 con retorno de tres segundos"]],"piloto-482-52b920e5b4f7.json":[1,[2.03,1.38,2.65],["Caminata de cangrejo \xB7 con retorno de tres segundos"]],"piloto-523-5b40b4eb8832.json":[1,[-3.08,2.08,3.94],["Skipping A con impulso alterno"]],"piloto-501-6187ce004bb6.json":[1,[-1.49,1.75,3.46],["Halo con kettlebell alrededor de la cabeza"]],"piloto-521-6250d73cbbb6.json":[1,[1.76,1.45,2.76],["Salto de cuerda alternando apoyos"]],"piloto-485-6b2db24fa06a.json":[1,[2.03,1.38,2.65],["Escalador lento \xB7 ritmo suave"]],"piloto-519-6dc131fbf57a.json":[1,[1.76,1.45,2.76],["Salto de cuerda simulado \xB7 intervalos breves"]],"piloto-508-6e4ed1acdd30.json":[1,[1.34,1.46,2.85],["Boxeo al aire suave"]],"piloto-529-7b3a4f7592c7.json":[1,[-2,1.56,3.12],["Abducci\xF3n de cadera en polea con tobillera \xB7 pausa de dos segundos"]],"piloto-513-7fe5982b918b.json":[1,[1.4,1.38,2.25],["Boxeo al aire sentado \xB7 ritmo suave"]],"piloto-520-8d9542c1a400.json":[1,[1.76,1.45,2.76],["Salto de cuerda simulado \xB7 ritmo suave"]],"piloto-528-8fb1f56953dc.json":[1,[-2,1.56,3.12],["Abducci\xF3n de cadera en polea con tobillera"]],"piloto-518-915e0f5b5034.json":[1,[1.76,1.45,2.76],["Salto de cuerda simulado"]],"piloto-514-9241241681a8.json":[1,[1.1,1.47,2.71],["Boxeo al aire con pasos"]],"piloto-492-98244f36c8bd.json":[1,[-2.24,1.24,2.18],["Flexi\xF3n con empuje explosivo \xB7 con pausa de dos segundos"]],"piloto-516-98479ba5fe6f.json":[1,[1.1,1.47,2.71],["Boxeo al aire con pasos \xB7 ritmo suave"]],"piloto-488-98a864f992ba.json":[1,[-2.24,1.24,2.18],["Flexi\xF3n unilateral con apoyo de mano auxiliar"]],"piloto-496-9fe5e1769104.json":[1,[-2.16,1.37,2.16],["Flexi\xF3n de recorrido ondulado \xB7 con retorno de tres segundos"]],"piloto-506-9ffc715baba8.json":[1,[-.53,1.5,1.02],["Secuencia de deslizamiento tendinoso de dedos"]],"piloto-504-a65e33abbb35.json":[1,[-1.85,1.32,2.52],["Tracci\xF3n diagonal alta en media rodilla"]],"piloto-511-a6d5da99d270.json":[1,[1.4,1.38,2.25],["Boxeo al aire sentado"]],"piloto-526-a6f1f1aa97a2.json":[1,[1.35,4.74,11.14],["Carrera shuttle 5\u201310\u20135"]],"piloto-486-b2a6c8731c67.json":[1,[2.03,1.38,2.65],["Escalador con cambio de pies en vuelo"]],"piloto-527-baa6d56f5665.json":[1,[2.21,5.14,11.58],["Recorrido de agilidad en T"]],"piloto-525-bf897ed4f402.json":[1,[-5.81,3.5,5.8],["Sprint corto con aceleraci\xF3n y frenada"]],"piloto-500-c25ba56f26fd.json":[1,[-1.49,1.75,3.46],["Balanceo de kettlebell a dos manos"]],"piloto-503-c806b5fb0b6c.json":[1,[-1.85,1.32,2.52],["Elevaci\xF3n diagonal baja en media rodilla"]],"piloto-484-cdba28b17cda.json":[1,[2.03,1.38,2.65],["Escalador lento \xB7 intervalos breves"]],"piloto-495-cf3ba396ed10.json":[1,[-2.16,1.37,2.16],["Flexi\xF3n de recorrido ondulado \xB7 con pausa de dos segundos"]],"piloto-507-d67bbbfbbc2d.json":[1,[2.03,1.38,2.65],["Paso de pierna bajo el tronco desde cuadrupedia"]],"piloto-499-e50ca00d6577.json":[1,[-1.49,1.75,3.46],["Cargada de kettlebell con base invertida"]],"piloto-498-e68f0697dfd6.json":[1,[-1.49,1.75,3.46],["Press de kettlebell con base invertida"]],"piloto-489-f2086b078943.json":[1,[-2.24,1.24,2.18],["Flexi\xF3n unilateral con apoyo de mano auxiliar \xB7 con pausa de dos segundos"]],"piloto-524-fee3514b06c9.json":[1,[-3.43,2.04,2.53],["Carrera hacia atr\xE1s controlada"]],"piloto-512-ffd452eee8eb.json":[1,[1.4,1.38,2.25],["Boxeo al aire sentado \xB7 intervalos breves"]],"piloto-565-00ea95caffb0.json":[1,[2.38,1.59,3.09],["Hip thrust en m\xE1quina de gl\xFAteo \xB7 pausa de dos segundos"]],"piloto-575-018d7ed589d1.json":[1,[1.64,1.45,2.1],["Rotaci\xF3n controlada en m\xE1quina de torso \xB7 pausa de dos segundos"]],"piloto-568-077ca88ddb2c.json":[1,[1.64,1.45,2.1],["Flexi\xF3n abdominal en m\xE1quina"]],"piloto-548-0a6ba36d69dd.json":[1,[1.52,1.55,3.05],["Flexi\xF3n de cadera en polea con tobillera \xB7 pausa de dos segundos"]],"piloto-549-1449df41eeae.json":[1,[1.52,1.55,3.05],["Flexi\xF3n de cadera en polea con tobillera \xB7 retorno de tres segundos"]],"piloto-567-1c481d4d9dde.json":[1,[1.63,1.61,3.24],["Sost\xE9n en anillas con giro externo"]],"piloto-563-211eb47a9e5c.json":[1,[2.38,1.59,3.09],["Hip thrust en m\xE1quina Smith \xB7 retorno de tres segundos"]],"piloto-547-2381324cecbc.json":[1,[2.48,1.5,2.28],["Buenos d\xEDas con barra en espalda alta"]],"piloto-574-2383be2aacdb.json":[1,[1.64,1.45,2.1],["Rotaci\xF3n controlada en m\xE1quina de torso"]],"piloto-569-31f757d47467.json":[1,[1.64,1.45,2.1],["Flexi\xF3n abdominal en m\xE1quina \xB7 pausa de dos segundos"]],"piloto-555-36f6c4c8a60b.json":[1,[2.4,1.61,2.55],["Extensi\xF3n de cadera entre piernas en polea \xB7 retorno de tres segundos"]],"piloto-559-3998119e2fab.json":[1,[2.47,1.31,2.38],["Hip thrust con barra y banco \xB7 con pausa de dos segundos"]],"piloto-532-3cfbc775f59e.json":[1,[-2,1.56,3.12],["Aducci\xF3n de cadera en polea con tobillera \xB7 pausa de dos segundos"]],"piloto-560-43dd36af4eb3.json":[1,[2.47,1.31,2.38],["Hip thrust con barra y banco \xB7 con retorno de tres segundos"]],"piloto-576-451c76757747.json":[1,[1.64,1.45,2.1],["Rotaci\xF3n controlada en m\xE1quina de torso \xB7 retorno de tres segundos"]],"piloto-557-48eb182903c1.json":[1,[1.34,1.46,2.85],["Boxeo al aire por intervalos"]],"piloto-573-499555e176b8.json":[1,[1.64,1.45,2.1],["Extensi\xF3n de tronco sentado en m\xE1quina \xB7 retorno de tres segundos"]],"piloto-558-4e32c686f210.json":[1,[2.47,1.31,2.38],["Hip thrust con barra y banco"]],"piloto-577-523e6dfc06d1.json":[1,[-.53,1.5,1.02],["Oposici\xF3n del pulgar a cada dedo"]],"piloto-570-526388f773c1.json":[1,[1.64,1.45,2.1],["Flexi\xF3n abdominal en m\xE1quina \xB7 retorno de tres segundos"]],"piloto-552-54ec082245b5.json":[1,[-1.84,1.6,3.13],["Tracci\xF3n diagonal de tronco en polea \xB7 con retorno de tres segundos"]],"piloto-537-5b2c11b05bf6.json":[1,[1.52,1.55,3.05],["Flexi\xF3n de cadera en polea con tobillera"]],"piloto-541-64d990e4fbe9.json":[1,[1.65,1.48,2.76],["Press de hombros sentado con barra"]],"piloto-535-665e61dd52a9.json":[1,[2.53,1.48,2.16],["Extensi\xF3n de cadera en polea con tobillera \xB7 pausa de dos segundos"]],"piloto-554-69d84a80f5f3.json":[1,[2.4,1.61,2.55],["Extensi\xF3n de cadera entre piernas en polea \xB7 pausa de dos segundos"]],"piloto-530-6cb171c981b6.json":[1,[1.52,1.55,3.05],["Abducci\xF3n de cadera en polea con tobillera \xB7 retorno de tres segundos"]],"piloto-534-6f3cbd2d556e.json":[1,[2.53,1.48,2.16],["Extensi\xF3n de cadera en polea con tobillera"]],"piloto-561-7612e2b7b4d1.json":[1,[2.38,1.59,3.09],["Hip thrust en m\xE1quina Smith"]],"piloto-556-89c4f4d28eeb.json":[1,[-1.31,1.36,2.05],["Flexi\xF3n de codo con resistencia propia sentado"]],"piloto-546-8f85a08536ce.json":[1,[2.31,1.43,2.48],["Press de banca con barra y agarre cerrado \xB7 con retorno de tres segundos"]],"piloto-542-a060ae8bcc7b.json":[1,[1.65,1.48,2.76],["Press de hombros sentado con barra \xB7 con pausa de dos segundos"]],"piloto-536-a5463a6f2f5f.json":[1,[2.53,1.48,2.16],["Extensi\xF3n de cadera en polea con tobillera \xB7 retorno de tres segundos"]],"piloto-540-ad7931da69af.json":[1,[1.71,1.59,3.34],["Press militar de pie con barra \xB7 con retorno de tres segundos"]],"piloto-550-ae96804078b8.json":[1,[-1.84,1.6,3.13],["Tracci\xF3n diagonal de tronco en polea"]],"piloto-539-b612f508ca9c.json":[1,[1.71,1.59,3.34],["Press militar de pie con barra \xB7 con pausa de dos segundos"]],"piloto-551-b644f7841e4c.json":[1,[-1.84,1.6,3.13],["Tracci\xF3n diagonal de tronco en polea \xB7 con pausa de dos segundos"]],"piloto-543-b898b0f80ff2.json":[1,[1.65,1.48,2.76],["Press de hombros sentado con barra \xB7 con retorno de tres segundos"]],"piloto-544-bb5d31aa3c41.json":[1,[2.31,1.43,2.48],["Press de banca con barra y agarre cerrado"]],"piloto-566-bf0ec48e75f0.json":[1,[2.38,1.59,3.09],["Hip thrust en m\xE1quina de gl\xFAteo \xB7 retorno de tres segundos"]],"piloto-545-c7ea02a5bec1.json":[1,[2.31,1.43,2.48],["Press de banca con barra y agarre cerrado \xB7 con pausa de dos segundos"]],"piloto-571-caf8c10dfdf2.json":[1,[1.64,1.45,2.1],["Extensi\xF3n de tronco sentado en m\xE1quina"]],"piloto-533-cb34873b83be.json":[1,[-2,1.56,3.12],["Aducci\xF3n de cadera en polea con tobillera \xB7 retorno de tres segundos"]],"piloto-553-d13da12101bc.json":[1,[2.4,1.61,2.55],["Extensi\xF3n de cadera entre piernas en polea"]],"piloto-562-d5e0c653233c.json":[1,[2.38,1.59,3.09],["Hip thrust en m\xE1quina Smith \xB7 pausa de dos segundos"]],"piloto-572-d76aea3bfe76.json":[1,[1.64,1.45,2.1],["Extensi\xF3n de tronco sentado en m\xE1quina \xB7 pausa de dos segundos"]],"piloto-564-e7146931fe3d.json":[1,[2.38,1.59,3.09],["Hip thrust en m\xE1quina de gl\xFAteo"]],"piloto-538-ee0e5a2ecdc5.json":[1,[1.71,1.59,3.34],["Press militar de pie con barra"]],"piloto-531-fda7e695769d.json":[1,[-2,1.56,3.12],["Aducci\xF3n de cadera en polea con tobillera"]],"piloto-578-054fe6b4e83a.json":[1,[2.28,1.48,2.53],["Press declinado con barra"]],"piloto-603-07b589f89c4b.json":[1,[2.27,1.45,2.43],["Pedaleo en bicicleta reclinada \xB7 retorno de tres segundos"]],"piloto-622-088f17d40290.json":[1,[1.74,1.74,3.1],["Dominada en m\xE1quina asistida"]],"piloto-601-0cb73b1393c4.json":[1,[2.27,1.45,2.43],["Pedaleo en bicicleta reclinada"]],"piloto-602-1606260107bc.json":[1,[2.27,1.45,2.43],["Pedaleo en bicicleta reclinada \xB7 pausa de dos segundos"]],"piloto-593-1906d767e8b5.json":[1,[1.21,1.5,2.51],["Aducci\xF3n de cadera en m\xE1quina \xB7 retorno de tres segundos"]],"piloto-615-26405f0c8390.json":[1,[3.23,2.02,2.43],["Subida continua en escaladora de pelda\xF1os \xB7 retorno de tres segundos"]],"piloto-625-2f677dc9444b.json":[1,[2.23,1.65,2.76],["Sentadilla dividida en Smith"]],"piloto-608-338024a868a9.json":[1,[2.48,1.67,2.28],["Caminata r\xE1pida en cinta de gimnasio \xB7 con pausa de dos segundos"]],"piloto-617-3bf49a1f3533.json":[1,[2.32,1.63,2.55],["Tracci\xF3n en erg\xF3metro de esqu\xED \xB7 pausa de dos segundos"]],"piloto-587-3c597f02e750.json":[1,[2,1.5,2.47],["Elevaci\xF3n de rodillas en silla romana"]],"piloto-580-40ff547cd7e6.json":[1,[2.28,1.48,2.53],["Press declinado con barra \xB7 con retorno de tres segundos"]],"piloto-592-453d0af40a63.json":[1,[1.21,1.5,2.51],["Aducci\xF3n de cadera en m\xE1quina \xB7 pausa de dos segundos"]],"piloto-589-46a5348bc31b.json":[1,[1.21,1.5,2.51],["Abducci\xF3n de cadera en m\xE1quina \xB7 con pausa de dos segundos"]],"piloto-618-4d2dbb4e9e3a.json":[1,[2.32,1.63,2.55],["Tracci\xF3n en erg\xF3metro de esqu\xED \xB7 retorno de tres segundos"]],"piloto-584-4dacd0879114.json":[1,[1.56,1.35,2.21],["Curl predicador en m\xE1quina"]],"piloto-606-53a04ec64810.json":[1,[2.3,1.61,2.44],["Pedaleo y empuje alterno en bicicleta de aire \xB7 retorno de tres segundos"]],"piloto-621-6597d92f92db.json":[1,[-2.49,1.55,2.18],["Press unilateral en landmine \xB7 con retorno de tres segundos"]],"piloto-607-710a0065149d.json":[1,[2.48,1.67,2.28],["Caminata r\xE1pida en cinta de gimnasio"]],"piloto-590-76aadf422465.json":[1,[1.21,1.5,2.51],["Abducci\xF3n de cadera en m\xE1quina \xB7 con retorno de tres segundos"]],"piloto-581-86e8c495f197.json":[1,[1.56,1.35,2.21],["Curl predicador con barra EZ"]],"piloto-611-882775179a55.json":[1,[2.48,1.67,2.28],["Paso coordinado en el\xEDptica \xB7 pausa de dos segundos"]],"piloto-595-9218426d18e4.json":[1,[-2.36,1.46,1.4],["Extensi\xF3n de cadera en m\xE1quina de gl\xFAteo \xB7 pausa de dos segundos"]],"piloto-623-94cf3a780006.json":[1,[1.74,1.74,3.1],["Dominada en m\xE1quina asistida \xB7 pausa de dos segundos"]],"piloto-598-9c6e9a085632.json":[1,[2.26,1.62,2.34],["Pedaleo en bicicleta est\xE1tica"]],"piloto-599-9f0ff863b2de.json":[1,[2.26,1.62,2.34],["Pedaleo en bicicleta est\xE1tica \xB7 pausa de dos segundos"]],"piloto-605-afe0c7a536c0.json":[1,[2.3,1.61,2.44],["Pedaleo y empuje alterno en bicicleta de aire \xB7 pausa de dos segundos"]],"piloto-585-b1a0e0786958.json":[1,[1.56,1.35,2.21],["Curl predicador en m\xE1quina \xB7 pausa de dos segundos"]],"piloto-612-b40574ab7a53.json":[1,[2.48,1.67,2.28],["Paso coordinado en el\xEDptica \xB7 retorno de tres segundos"]],"piloto-614-b7403b46bc4f.json":[1,[3.23,2.02,2.43],["Subida continua en escaladora de pelda\xF1os \xB7 pausa de dos segundos"]],"piloto-591-bab852af1f30.json":[1,[1.21,1.5,2.51],["Aducci\xF3n de cadera en m\xE1quina"]],"piloto-582-baf7fd094990.json":[1,[1.56,1.35,2.21],["Curl predicador con barra EZ \xB7 con pausa de dos segundos"]],"piloto-594-bc38898b71ad.json":[1,[-2.36,1.46,1.4],["Extensi\xF3n de cadera en m\xE1quina de gl\xFAteo"]],"piloto-596-bcd0157621be.json":[1,[-2.36,1.46,1.4],["Extensi\xF3n de cadera en m\xE1quina de gl\xFAteo \xB7 retorno de tres segundos"]],"piloto-600-c35b8e27da0e.json":[1,[2.26,1.62,2.34],["Pedaleo en bicicleta est\xE1tica \xB7 retorno de tres segundos"]],"piloto-613-cea981d4b92b.json":[1,[3.23,2.02,2.43],["Subida continua en escaladora de pelda\xF1os"]],"piloto-597-d3089b98d624.json":[1,[4.18,2.01,2.18],["Arrastre de trineo hacia atr\xE1s"]],"piloto-586-d3379a7ef65a.json":[1,[1.56,1.35,2.21],["Curl predicador en m\xE1quina \xB7 retorno de tres segundos"]],"piloto-610-dbdc41b015dd.json":[1,[2.48,1.67,2.28],["Paso coordinado en el\xEDptica"]],"piloto-604-e09de8aa998b.json":[1,[2.3,1.61,2.44],["Pedaleo y empuje alterno en bicicleta de aire"]],"piloto-588-e221ebf5a65f.json":[1,[1.21,1.5,2.51],["Abducci\xF3n de cadera en m\xE1quina"]],"piloto-620-e273f23a2da2.json":[1,[-2.49,1.55,2.18],["Press unilateral en landmine \xB7 con pausa de dos segundos"]],"piloto-619-e38dde3eb1d5.json":[1,[-2.49,1.55,2.18],["Press unilateral en landmine"]],"piloto-579-e44edbf98648.json":[1,[2.28,1.48,2.53],["Press declinado con barra \xB7 con pausa de dos segundos"]],"piloto-583-e6fc931f9954.json":[1,[1.56,1.35,2.21],["Curl predicador con barra EZ \xB7 con retorno de tres segundos"]],"piloto-609-ef3ed31c5b3e.json":[1,[2.48,1.67,2.28],["Caminata r\xE1pida en cinta de gimnasio \xB7 con retorno de tres segundos"]],"piloto-616-f07d35bf689e.json":[1,[2.32,1.63,2.55],["Tracci\xF3n en erg\xF3metro de esqu\xED"]],"piloto-624-f5858d33941e.json":[1,[1.74,1.74,3.1],["Dominada en m\xE1quina asistida \xB7 retorno de tres segundos"]],"piloto-652-047f317ef08d.json":[1,[-2.13,1.45,2.42],["Prensa de piernas unilateral"]],"piloto-666-04af19c9b425.json":[1,[1.94,1.33,1.81],["Dorsiflexi\xF3n en m\xE1quina de tibial anterior \xB7 retorno de tres segundos"]],"piloto-655-05738f8974d0.json":[1,[-2.58,1.44,1.27],["Curl femoral de pie en m\xE1quina"]],"piloto-635-05e7019c56a1.json":[1,[2.48,1.71,2.38],["Sentadilla en m\xE1quina de palanca en V \xB7 pausa de dos segundos"]],"piloto-667-085811bfaf7e.json":[1,[1.93,1.22,2.12],["Curl n\xF3rdico femoral exc\xE9ntrico"]],"piloto-656-0cf80c8d5645.json":[1,[-2.58,1.44,1.27],["Curl femoral de pie en m\xE1quina \xB7 pausa de dos segundos"]],"piloto-653-193a1296a82a.json":[1,[-2.13,1.45,2.42],["Prensa de piernas unilateral \xB7 pausa de dos segundos"]],"piloto-639-1b35f047e1f3.json":[1,[2.17,1.55,2.58],["Sentadilla en m\xE1quina con cintur\xF3n \xB7 retorno de tres segundos"]],"piloto-658-1b994878bef7.json":[1,[2.69,1.57,2.23],["Elevaci\xF3n de talones en m\xE1quina Smith"]],"piloto-645-1c2e8512076f.json":[1,[1.86,1.45,2.26],["Curl femoral sentado en m\xE1quina \xB7 con retorno de tres segundos"]],"piloto-627-1ca01fefc545.json":[1,[2.23,1.65,2.76],["Sentadilla dividida en Smith \xB7 retorno de tres segundos"]],"piloto-626-1de9c6dcffff.json":[1,[2.23,1.65,2.76],["Sentadilla dividida en Smith \xB7 pausa de dos segundos"]],"piloto-664-2d1b3cd0a1e1.json":[1,[1.94,1.33,1.81],["Dorsiflexi\xF3n en m\xE1quina de tibial anterior"]],"piloto-661-33bf25cb1ec2.json":[1,[1.94,1.33,1.81],["Elevaci\xF3n de talones en m\xE1quina sentado"]],"piloto-628-38cbe8055c15.json":[1,[2.22,1.65,2.71],["Sentadilla en m\xE1quina Smith"]],"piloto-650-3b313535c7ad.json":[1,[2.32,1.57,2.29],["Prensa de piernas a 45 grados \xB7 pausa de dos segundos"]],"piloto-663-450b24d65161.json":[1,[1.94,1.33,1.81],["Elevaci\xF3n de talones en m\xE1quina sentado \xB7 retorno de tres segundos"]],"piloto-651-482d79cf2055.json":[1,[2.32,1.57,2.29],["Prensa de piernas a 45 grados \xB7 retorno de tres segundos"]],"piloto-673-52e9cbec8124.json":[1,[1.88,1.25,2.25],["Curl femoral tumbado en m\xE1quina \xB7 con retorno de tres segundos"]],"piloto-630-5e87d208114f.json":[1,[2.22,1.65,2.71],["Sentadilla en m\xE1quina Smith \xB7 con retorno de tres segundos"]],"piloto-670-62e67ad9e681.json":[1,[1.92,1.42,2.03],["Extensi\xF3n de rodillas en m\xE1quina \xB7 con retorno de tres segundos"]],"piloto-657-7211fec34cdd.json":[1,[-2.58,1.44,1.27],["Curl femoral de pie en m\xE1quina \xB7 retorno de tres segundos"]],"piloto-634-744fa75f9825.json":[1,[2.48,1.71,2.38],["Sentadilla en m\xE1quina de palanca en V"]],"piloto-636-7fe6ff5b1a4c.json":[1,[2.48,1.71,2.38],["Sentadilla en m\xE1quina de palanca en V \xB7 retorno de tres segundos"]],"piloto-669-801a98771ef9.json":[1,[1.92,1.42,2.03],["Extensi\xF3n de rodillas en m\xE1quina \xB7 con pausa de dos segundos"]],"piloto-631-8856244a71c1.json":[1,[2.48,1.71,2.38],["Sentadilla en m\xE1quina hack"]],"piloto-672-88d19653b049.json":[1,[1.88,1.25,2.25],["Curl femoral tumbado en m\xE1quina \xB7 con pausa de dos segundos"]],"piloto-649-90a06d239167.json":[1,[2.32,1.57,2.29],["Prensa de piernas a 45 grados"]],"piloto-662-919ac26891da.json":[1,[1.94,1.33,1.81],["Elevaci\xF3n de talones en m\xE1quina sentado \xB7 pausa de dos segundos"]],"piloto-632-95280c0b7e78.json":[1,[2.48,1.71,2.38],["Sentadilla en m\xE1quina hack \xB7 con pausa de dos segundos"]],"piloto-629-95afcddde358.json":[1,[2.22,1.65,2.71],["Sentadilla en m\xE1quina Smith \xB7 con pausa de dos segundos"]],"piloto-659-99b322956028.json":[1,[2.69,1.57,2.23],["Elevaci\xF3n de talones en m\xE1quina Smith \xB7 con pausa de dos segundos"]],"piloto-637-a692b50ab635.json":[1,[2.17,1.55,2.58],["Sentadilla en m\xE1quina con cintur\xF3n"]],"piloto-640-aaba64a9f7f1.json":[1,[2.76,1.77,2.62],["Sentadilla en m\xE1quina p\xE9ndulo"]],"piloto-643-ad9d81ca1813.json":[1,[1.86,1.45,2.26],["Curl femoral sentado en m\xE1quina"]],"piloto-641-aef22e61fde4.json":[1,[2.76,1.77,2.62],["Sentadilla en m\xE1quina p\xE9ndulo \xB7 pausa de dos segundos"]],"piloto-642-afd3161664a9.json":[1,[2.76,1.77,2.62],["Sentadilla en m\xE1quina p\xE9ndulo \xB7 retorno de tres segundos"]],"piloto-654-bdfb4e045320.json":[1,[-2.13,1.45,2.42],["Prensa de piernas unilateral \xB7 retorno de tres segundos"]],"piloto-671-bf885fca9e7c.json":[1,[1.88,1.25,2.25],["Curl femoral tumbado en m\xE1quina"]],"piloto-646-c0fb5b22ec02.json":[1,[2.22,1.45,2.44],["Prensa de piernas horizontal"]],"piloto-648-d78ec8aa4280.json":[1,[2.22,1.45,2.44],["Prensa de piernas horizontal \xB7 con retorno de tres segundos"]],"piloto-633-dd55fe52c129.json":[1,[2.48,1.71,2.38],["Sentadilla en m\xE1quina hack \xB7 con retorno de tres segundos"]],"piloto-644-edcd0384b5b6.json":[1,[1.86,1.45,2.26],["Curl femoral sentado en m\xE1quina \xB7 con pausa de dos segundos"]],"piloto-647-f351226f7230.json":[1,[2.22,1.45,2.44],["Prensa de piernas horizontal \xB7 con pausa de dos segundos"]],"piloto-665-f39cdaec9a7d.json":[1,[1.94,1.33,1.81],["Dorsiflexi\xF3n en m\xE1quina de tibial anterior \xB7 pausa de dos segundos"]],"piloto-660-f637a436b01b.json":[1,[2.69,1.57,2.23],["Elevaci\xF3n de talones en m\xE1quina Smith \xB7 con retorno de tres segundos"]],"piloto-668-fc8d943d567b.json":[1,[1.92,1.42,2.03],["Extensi\xF3n de rodillas en m\xE1quina"]],"piloto-638-ff02b0dafa13.json":[1,[2.17,1.55,2.58],["Sentadilla en m\xE1quina con cintur\xF3n \xB7 pausa de dos segundos"]],"piloto-674-067c28fbee70.json":[1,[2.33,1.51,2.15],["Elevaci\xF3n de talones en m\xE1quina burro"]],"piloto-675-d921815e52b0.json":[1,[2.33,1.51,2.15],["Elevaci\xF3n de talones en m\xE1quina burro \xB7 pausa de dos segundos"]],"piloto-676-3f0f3a51198d.json":[1,[2.33,1.51,2.15],["Elevaci\xF3n de talones en m\xE1quina burro \xB7 retorno de tres segundos"]],"piloto-677-2407bbab5c33.json":[1,[2.08,1.44,2.22],["Glute Ham Raise"]],"piloto-678-facca327e0be.json":[1,[4.28,2.03,2.29],["Empuje de trineo lastrado"]],"piloto-679-823370c6b4d1.json":[1,[3.48,2.3,2.94],["Ondas alternas con cuerdas de batalla"]],"piloto-680-2e4ccffe9dba.json":[1,[3.48,2.3,2.94],["Ondas simult\xE1neas con cuerdas de batalla"]],"piloto-681-b7b686bcf174.json":[1,[3.48,2.3,2.94],["Golpes de potencia con cuerdas de batalla"]],"piloto-682-3fa9cea114db.json":[1,[3.48,2.3,2.94],["C\xEDrculos externos con cuerdas de batalla"]],"piloto-683-984789519e42.json":[1,[3.37,1.71,2.87],["Pase de pecho con bal\xF3n medicinal a pared"]],"piloto-684-d7abf966cafc.json":[1,[2.5,1.58,2.46],["Golpe descendente de bal\xF3n medicinal"]],"piloto-685-b0a46b2b0d85.json":[1,[2.91,1.78,2.57],["Lanzamiento de bal\xF3n por debajo de la cintura"]],"piloto-686-91fa6b7d8855.json":[1,[2.5,1.58,2.46],["Recepci\xF3n lateral amortiguada de bal\xF3n"]],"piloto-687-d909a0b18d94.json":[1,[3.37,1.71,2.87],["Lanzamiento rotacional de bal\xF3n a pared"]],"piloto-688-8865d6f14520.json":[1,[3.1,1.74,2.86],["Flexiones en anillas"]],"piloto-689-6b8f9637dc64.json":[1,[2.35,1.49,2.47],["Press landmine en media rodilla"]],"piloto-690-210fcbfba82a.json":[1,[3.21,1.93,3.49],["Arrastre lateral de trineo"]],"piloto-691-cc2368c8f706.json":[1,[3.25,1.65,2.4],["Tracci\xF3n de trineo con cuerda sentado"]],"piloto-692-68a1d4c96ef6.json":[1,[2.6,1.7,2.8],["Rotaci\xF3n de barra en landmine con pivote"]],"piloto-693-85af34a34e46.json":[1,[3.43,2.24,2.72],["Lanzamiento posterior de bal\xF3n sobre la cabeza"]],"piloto-694-ad6067961bd6.json":[1,[2.59,1.63,2.59],["Hiperextensi\xF3n inversa en m\xE1quina"]],"piloto-695-f8f8355b4fb0.json":[1,[2.89,1.73,2.55],["Dragon flag completo"]],"piloto-696-e49aa9156b7c.json":[1,[2.89,1.73,2.55],["Descenso de dragon flag con rodillas flexionadas"]],"piloto-697-153cf8cc8ae5.json":[1,[3.06,1.72,2.84],["Extensi\xF3n de hombros en suspensi\xF3n con brazos rectos"]],"piloto-698-52e9e49bee0c.json":[1,[2.33,1.62,2.34],["Deslizamiento neural cubital de brazo"]],"piloto-699-6cf5b01acbad.json":[1,[2.33,1.62,2.34],["Deslizamiento neural mediano de brazo"]],"piloto-700-3289122945fc.json":[1,[2.17,1.36,1.98],["Deslizamiento neural ci\xE1tico sentado"]],"piloto-701-3c85b1c322ec.json":[1,[2.69,1.4,1.89],["Deslizamiento neural peroneo tumbado"]],"piloto-702-e10dac7af531.json":[1,[.45,.31,.57],["Elevaci\xF3n disociada del dedo gordo"]],"piloto-703-b154cf4dda02.json":[1,[.45,.31,.57],["Acortamiento activo del arco plantar"]],"piloto-704-8552a86e6ac3.json":[1,[.45,.31,.57],["Recogida de toalla con los dedos del pie"]],"piloto-705-b01bae2a1377.json":[1,[-.71,.34,.34],["Extensi\xF3n del dedo gordo en media rodilla"]],"piloto-706-42b6f292022b.json":[1,[2.5,1.58,2.46],["Cargada de potencia con barra desde suspensi\xF3n"]],"piloto-707-3457b222744a.json":[1,[2.5,1.58,2.46],["Push jerk con barra"]],"piloto-708-c56ff96ef485.json":[1,[2.5,1.58,2.46],["Flexi\xF3n vertical de pino asistida contra pared"]],"piloto-709-ebf92f556846.json":[1,[4.34,2.08,2.95],["Carrera corta resistida con arn\xE9s"]],"piloto-710-921f44bfe368.json":[1,[2.36,1.6,2.41],["Peso muerto Jefferson con barra entre piernas"]],"piloto-711-479f24194702.json":[1,[3.44,2.13,2.84],["Muscle-up estricto en barra"]],"piloto-712-214115886e98.json":[1,[-2.54,1.49,2.61],["Medio levantamiento turco hasta puente"]],"piloto-713-b7555e747972.json":[1,[-2.54,1.49,2.61],["Levantamiento turco completo"]],"piloto-714-abcf43010afe.json":[1,[2.51,1.73,2.56],["Paso de kettlebell en figura de ocho"]],"zancada-lateral-deslizante-a9c28b41b1e0.json":[1,[3.04,1.38,2.47],["Zancada lateral con disco deslizante"]],"soleo-con-apoyo-47596b6b8ede.json":[1,[3.04,1.38,2.47],["Elevaci\xF3n de talones con rodillas flexionadas"]],"plancha-balanceo-pausa-dos-segundos-e68a397cf453.json":[1,[3.04,1.38,2.47],["Plancha de antebrazos con balanceo corto \xB7 con pausa de dos segundos"]],"plancha-balanceo-retorno-tres-segundos-e79c0b831ee6.json":[1,[3.04,1.38,2.47],["Plancha de antebrazos con balanceo corto \xB7 con retorno de tres segundos"]],"piloto-310-6c62ae1b0b0a.json":[1,[3.04,1.38,2.47],["Recogida de rodillas sentado con apoyo"]],"piloto-311-4cafca9e3cfb.json":[1,[3.04,1.38,2.47],["Recogida de rodillas sentado con apoyo \xB7 con pausa de dos segundos"]],"piloto-312-fe424825a6e6.json":[1,[3.04,1.38,2.47],["Recogida de rodillas sentado con apoyo \xB7 con retorno de tres segundos"]],"piloto-313-c41a4aa1e2a2.json":[1,[3.04,1.38,2.47],["Elevaci\xF3n abdominal en V"]],"piloto-314-6792d3aac19b.json":[1,[3.04,1.38,2.47],["Elevaci\xF3n abdominal en V \xB7 con pausa de dos segundos"]],"piloto-315-962d55941903.json":[1,[3.04,1.38,2.47],["Elevaci\xF3n abdominal en V \xB7 con retorno de tres segundos"]],"piloto-316-87b723bb8237.json":[1,[3.04,1.38,2.47],["Plancha lateral con paso del brazo bajo el torso"]],"piloto-317-35d09a8c3280.json":[1,[3.04,1.38,2.47],["Plancha lateral con paso del brazo bajo el torso \xB7 con pausa de dos segundos"]],"piloto-318-961a4af3684a.json":[1,[3.04,1.38,2.47],["Plancha lateral con paso del brazo bajo el torso \xB7 con retorno de tres segundos"]],"piloto-319-8e7a4f0ae330.json":[1,[3.04,1.38,2.47],["Plancha lateral con recogida de rodilla"]],"piloto-320-4fb5d9bbefa5.json":[1,[3.04,1.38,2.47],["Plancha lateral con recogida de rodilla \xB7 con pausa de dos segundos"]],"piloto-321-31e3ae1d5551.json":[1,[3.04,1.38,2.47],["Plancha lateral con recogida de rodilla \xB7 con retorno de tres segundos"]],"piloto-322-ae358cbfd491.json":[1,[3.04,1.38,2.47],["Plancha lateral con abducci\xF3n de pierna"]],"piloto-323-4966a989af02.json":[1,[3.04,1.38,2.47],["Plancha lateral con abducci\xF3n de pierna \xB7 pausa de dos segundos"]],"piloto-324-cc34f0f0b5be.json":[1,[3.04,1.38,2.47],["Plancha lateral con abducci\xF3n de pierna \xB7 retorno de tres segundos"]],"piloto-325-7d1c8b7aa439.json":[1,[3.04,1.38,2.47],["Plancha lateral corta con elevaci\xF3n de pelvis"]],"piloto-326-6bf0bda54c4f.json":[1,[3.04,1.38,2.47],["Plancha lateral corta con elevaci\xF3n de pelvis \xB7 pausa de dos segundos"]],"piloto-327-52c7c29274be.json":[1,[3.04,1.38,2.47],["Plancha lateral corta con elevaci\xF3n de pelvis \xB7 retorno de tres segundos"]],"piloto-328-81ba8fe4837f.json":[1,[3.04,1.38,2.47],["Plancha alta con saltos de apertura de pies"]],"piloto-329-f37e2f9ac23b.json":[1,[3.04,1.38,2.47],["Plancha alta con saltos de apertura de pies \xB7 pausa de dos segundos"]],"piloto-330-977c6a5fd930.json":[1,[3.04,1.38,2.47],["Plancha alta con saltos de apertura de pies \xB7 retorno de tres segundos"]],"piloto-331-cc3b2580a538.json":[1,[3.04,1.38,2.47],["Apertura de manos sobre discos en plancha de rodillas"]],"piloto-332-0bbf0d1d3afe.json":[1,[3.04,1.38,2.47],["Elevaci\xF3n de pelvis en plancha invertida"]],"piloto-333-7637f8214388.json":[1,[3.04,1.38,2.47],["Elevaci\xF3n de pelvis en plancha invertida \xB7 con pausa de dos segundos"]],"piloto-334-3baa7c8f4488.json":[1,[3.04,1.38,2.47],["Elevaci\xF3n de pelvis en plancha invertida \xB7 con retorno de tres segundos"]],"piloto-335-6bc8e858c8ff.json":[1,[3.04,1.38,2.47],["Plancha invertida con rodilla alterna"]],"piloto-336-d226a93cef53.json":[1,[3.04,1.38,2.47],["Plancha invertida con rodilla alterna \xB7 con pausa de dos segundos"]],"piloto-337-84b41220e473.json":[1,[3.04,1.38,2.47],["Plancha invertida con rodilla alterna \xB7 con retorno de tres segundos"]]},ql={"zancada-caminando-ritmos-3712631e606d.json":{"Zancadas caminando":8.133333333333333,"Zancadas caminando \xB7 con pausa de dos segundos":12.133333333333333,"Zancadas caminando \xB7 con retorno de tres segundos":10.866666666666667},"sentadilla-paso-lateral-568a4fc666eb.json":{"Sentadilla y paso lateral \xB7 intervalos breves":16},"caminata-puntas-096377ebbf03.json":{"Caminata sobre puntas":5.466666666666667},"caminata-talones-170958dce45d.json":{"Caminata sobre talones":5.466666666666667},"piloto-360-4eb9fd100cf6.json":{"Paseo unilateral en rack frontal":5.033333333333333},"piloto-359-686e9d41c33f.json":{"Paseo de maleta unilateral":5.033333333333333},"piloto-358-f02d3c5aaf7d.json":{"Paseo con dos kettlebells en rack frontal":5.033333333333333},"piloto-388-0a93986a1ae5.json":{"Caminata de pasos cortos junto a pared":15.5},"piloto-390-1e65dd8917ce.json":{"Caminata de pasos cortos junto a pared \xB7 ritmo suave":18.1},"piloto-389-70532fcda920.json":{"Caminata de pasos cortos junto a pared \xB7 intervalos breves":13.566666666666666},"piloto-401-8193ed936244.json":{"Caminata continua en casa":9.233333333333333},"piloto-402-93cb4fea42a6.json":{"Caminata continua en casa \xB7 intervalos breves":7.333333333333333},"piloto-403-a26374126941.json":{"Caminata continua en casa \xB7 ritmo suave":12.233333333333333},"piloto-432-0e463ed84bea.json":{"Cruce carioca lateral en escalera":6.133333333333334},"piloto-418-11c43d605d8f.json":{"Salto corto hacia delante con aterrizaje estable":4.566666666666666},"piloto-420-2d15a521f1a8.json":{"Salto corto hacia delante con aterrizaje estable \xB7 retorno de tres segundos":5.433333333333334},"piloto-430-4470056572b3.json":{"Escalera de agilidad dentro-dentro-fuera-fuera":7.866666666666666},"piloto-419-630a9fc61ca0.json":{"Salto corto hacia delante con aterrizaje estable \xB7 pausa de dos segundos":6.133333333333334},"piloto-428-ca83fb277fe7.json":{"Caminata del granjero con mancuernas":6.466666666666667},"piloto-431-d8334df0bf89.json":{"Icky shuffle en escalera de agilidad":8.166666666666666},"piloto-445-24292990d789.json":{"Sujeci\xF3n bilateral de mancuernas \xB7 intervalos breves":10.4},"piloto-446-3911723d72a5.json":{"Sujeci\xF3n bilateral de mancuernas \xB7 ritmo suave":6.4},"piloto-457-4861a0e195f3.json":{"Paseo del camarero con carga elevada":6.466666666666667},"piloto-444-61473f0f5332.json":{"Sujeci\xF3n bilateral de mancuernas":7.266666666666667},"piloto-480-071860916d5d.json":{"Caminata de cangrejo":6.2},"piloto-465-11c5d637f122.json":{"Sujeci\xF3n unilateral de mancuerna \xB7 intervalos breves":10.4},"piloto-464-24801f11e766.json":{"Sujeci\xF3n unilateral de mancuerna":7.266666666666667},"piloto-479-488d6e5e72a6.json":{"Marcha diagonal con minibanda":5.133333333333334},"piloto-478-b19ac015e7e5.json":{"Caminata lateral con minibanda":6.5},"piloto-481-de1cb75815a0.json":{"Caminata de cangrejo \xB7 con pausa de dos segundos":8.2},"piloto-466-ecdea9d89a44.json":{"Sujeci\xF3n unilateral de mancuerna \xB7 ritmo suave":6.4},"piloto-491-22436e4053c6.json":{"Flexi\xF3n con empuje explosivo":3.8},"piloto-497-30592bd62e8b.json":{"Burpee completo con transici\xF3n al suelo":5.7},"piloto-487-37f8702dee1c.json":{"Caminata de oso":5.866666666666666},"piloto-490-3f1f408a6dd7.json":{"Flexi\xF3n unilateral con apoyo de mano auxiliar \xB7 con retorno de tres segundos":5.333333333333333},"piloto-493-4ed591164690.json":{"Flexi\xF3n con empuje explosivo \xB7 con retorno de tres segundos":6.766666666666667},"piloto-482-52b920e5b4f7.json":{"Caminata de cangrejo \xB7 con retorno de tres segundos":8.2},"piloto-492-98244f36c8bd.json":{"Flexi\xF3n con empuje explosivo \xB7 con pausa de dos segundos":5.7},"piloto-488-98a864f992ba.json":{"Flexi\xF3n unilateral con apoyo de mano auxiliar":3.8},"piloto-526-a6f1f1aa97a2.json":{"Carrera shuttle 5\u201310\u20135":12.266666666666667},"piloto-527-baa6d56f5665.json":{"Recorrido de agilidad en T":20.3},"piloto-525-bf897ed4f402.json":{"Sprint corto con aceleraci\xF3n y frenada":5.866666666666666},"piloto-489-f2086b078943.json":{"Flexi\xF3n unilateral con apoyo de mano auxiliar \xB7 con pausa de dos segundos":5.7},"piloto-597-d3089b98d624.json":{"Arrastre de trineo hacia atr\xE1s":5.733333333333333},"piloto-678-facca327e0be.json":{"Empuje de trineo lastrado":6.2},"piloto-683-984789519e42.json":{"Pase de pecho con bal\xF3n medicinal a pared":3.033333333333333},"piloto-684-d7abf966cafc.json":{"Golpe descendente de bal\xF3n medicinal":3.033333333333333},"piloto-685-b0a46b2b0d85.json":{"Lanzamiento de bal\xF3n por debajo de la cintura":3.033333333333333},"piloto-686-91fa6b7d8855.json":{"Recepci\xF3n lateral amortiguada de bal\xF3n":3.033333333333333},"piloto-687-d909a0b18d94.json":{"Lanzamiento rotacional de bal\xF3n a pared":3.033333333333333},"piloto-690-210fcbfba82a.json":{"Arrastre lateral de trineo":4.633333333333334},"piloto-691-cc2368c8f706.json":{"Tracci\xF3n de trineo con cuerda sentado":4.233333333333333},"piloto-693-85af34a34e46.json":{"Lanzamiento posterior de bal\xF3n sobre la cabeza":3.033333333333333},"piloto-709-ebf92f556846.json":{"Carrera corta resistida con arn\xE9s":2.966666666666667},"piloto-713-b7555e747972.json":{"Levantamiento turco completo":6.233333333333333}},wh=Object.hasOwn(ql,Xe)&&Object.hasOwn(ql[Xe],lt)?ql[Xe][lt]:null,cn=wh!==null,Si=0,ns=!1,Ga=!1;function Ah(s){ns!==s&&(ns=s,Xs&&(document.title=ns?"monarca-ended":"monarca-ready"))}var e_={"piloto-683-984789519e42.json":["Pase de pecho con bal\xF3n medicinal a pared"],"gym-rope-tricep23-9a0b4859cbc7.json":["Extensi\xF3n de tr\xEDceps con cuerda en polea","Extensi\xF3n de tr\xEDceps con cuerda en polea \xB7 con pausa de dos segundos","Extensi\xF3n de tr\xEDceps con cuerda en polea \xB7 con retorno de tres segundos"],"gym-cable-one-tricep23-3c694868a114.json":["Extensi\xF3n unilateral de tr\xEDceps en polea","Extensi\xF3n unilateral de tr\xEDceps en polea \xB7 con pausa de dos segundos","Extensi\xF3n unilateral de tr\xEDceps en polea \xB7 con retorno de tres segundos"],"piloto-687-d909a0b18d94.json":["Lanzamiento rotacional de bal\xF3n a pared"],"gym-reversedeck30-5b8cf65d1200.json":["Apertura posterior en m\xE1quina pec deck"],"gym-face-pull23-0ef95c80fedc.json":["Face pull con cuerda en polea","Face pull con cuerda en polea \xB7 con pausa de dos segundos","Face pull con cuerda en polea \xB7 con retorno de tres segundos"],"gym-lat-wide23-c91faf64fa29.json":["Jal\xF3n al pecho con agarre ancho"],"gym-lat-neutral23-867cc20d63e6.json":["Jal\xF3n al pecho con agarre neutro","Jal\xF3n al pecho con agarre neutro \xB7 con pausa de dos segundos","Jal\xF3n al pecho con agarre neutro \xB7 con retorno de tres segundos"],"gym-lat-under23-00efd9a1db66.json":["Jal\xF3n al pecho con agarre supino","Jal\xF3n al pecho con agarre supino \xB7 con pausa de dos segundos","Jal\xF3n al pecho con agarre supino \xB7 con retorno de tres segundos"],"gym-straight-pull23-2269f1342e1b.json":["Jal\xF3n con brazos rectos en polea"],"gym-cable-high-row23-e209ea3238c9.json":["Remo alto sentado en polea"],"gym-cable-row23-b2151534f3b9.json":["Remo sentado en polea con agarre neutro","Remo sentado en polea con agarre neutro \xB7 con pausa de dos segundos","Remo sentado en polea con agarre neutro \xB7 con retorno de tres segundos"],"gym-cable-one-row23-f1fdad756526.json":["Remo unilateral en polea de pie","Remo unilateral en polea de pie \xB7 con pausa de dos segundos","Remo unilateral en polea de pie \xB7 con retorno de tres segundos"]},Rh=e_[Xe]?.includes(lt),t_={"dead-bug-ritmos-7c0c33966dc4.json":["Dead bug con extensi\xF3n controlada","Extensi\xF3n alterna de brazo y pierna \xB7 pausa de control","Extensi\xF3n alterna de brazo y pierna \xB7 retorno lento"],"deadbug-639f99b51e8f.json":["Extensi\xF3n alterna de brazo y pierna"],"altfloorpress-f24996c19ed0.json":["Press de suelo alterno"]},Mh=t_[Xe]?.includes(lt),Kl=Object.prototype.hasOwnProperty.call(Xl,Xe)&&Xl[Xe][2].includes(lt)?Xl[Xe]:null,n_=/^[a-f0-9]{64}$/,ka=ja.getAll("angle"),i_=ka.length===1&&ka[0].length===1&&/^[0-3]$/.test(ka[0])?Number(ka[0]):0,bt={playing:!1,speed:1,angle:i_,mirror:!1},es,In,It,en,ut,pt,ts,Pn,Xs,Hr=()=>{},Qt=new hr;function zr(s,e){return Number.isSafeInteger(s)&&s>=0&&s<=e}async function Yl(s,e){let t=await fetch(s,{credentials:"omit",redirect:"error"});if(!t.ok)throw new Error("No se encuentra la demostraci\xF3n");return await t[e]()}function s_(s,e){let t=new TextEncoder().encode(s.json);if(t.length%4!==0||t.length>3e6||!zr(s.bytes,2e7))throw new Error("Modelo inv\xE1lido");let n=new Uint8Array(28+t.length+s.bytes),i=new DataView(n.buffer),r=28+t.length;for(let[o,a,c,l]of s.parts){if(!zr(a,e.length-1)||!zr(c,e[a].length)||!zr(l,e[a].length-c)||!zr(o,s.bytes)||l>s.bytes-o)throw new Error("Segmento inv\xE1lido");n.set(e[a].subarray(c,c+l),r+o)}return i.setUint32(0,1179937895,!0),i.setUint32(4,2,!0),i.setUint32(8,n.length,!0),i.setUint32(12,t.length,!0),i.setUint32(16,1313821514,!0),n.set(t,20),i.setUint32(r-8,s.bytes,!0),i.setUint32(r-4,5130562,!0),n.buffer}var Zl={"piloto-702-e10dac7af531.json":["Elevaci\xF3n disociada del dedo gordo",[.14,.068,.05],[.31,.242,.52]],"piloto-703-b154cf4dda02.json":["Acortamiento activo del arco plantar",[.14,.068,.05],[.31,.242,.52]],"piloto-704-8552a86e6ac3.json":["Recogida de toalla con los dedos del pie",[.14,.068,.05],[.31,.242,.52]],"piloto-705-b01bae2a1377.json":["Extensi\xF3n del dedo gordo en media rodilla",[-.12,.24,-.4],[-.59,.1,.74]]},Va=Object.hasOwn(Zl,Xe)&&Zl[Xe][0]===lt?Zl[Xe]:null;function Ch(s){if(!ut||!ts||!Pn)return;if(Va&&s===1){let n=Va[1].slice();bt.mirror&&(n[0]*=-1),ut.target.set(...n);let i=Math.max(1,1.08*window.innerHeight/Math.max(1,window.innerWidth)),r=Va[2].slice();bt.mirror&&(r[0]*=-1),en.position.copy(ut.target).addScaledVector(new I(...r),i),ut.update();return}if(Sh&&s===0){ut.target.set(0,.77,.2);let n=Math.max(1,1.12*window.innerHeight/Math.max(1,window.innerWidth));en.position.copy(ut.target).addScaledVector(new I(.13,.43,.95),n),ut.update();return}if(Eh&&s===1){ut.target.set(0,.22,-.03);let n=Math.max(1,1.05*window.innerHeight/Math.max(1,window.innerWidth));en.position.copy(ut.target).addScaledVector(new I(1,1.09,.9),n),ut.update();return}if((Th||Ha)&&s===2){ut.target.set(.235,Ha?.805:.754,.15);let n=Math.max(1,1.1*window.innerHeight/Math.max(1,window.innerWidth));en.position.copy(ut.target).addScaledVector(new I(.77,.3,Ha?.57:.68),n),ut.update();return}if(kr==="new46-doorpec"&&s===3){ut.target.set(.03,1.06,0);let n=Math.max(1,1.07*window.innerHeight/Math.max(1,window.innerWidth));en.position.copy(ut.target).addScaledVector(new I(-.68,.42,3.48),n),ut.update();return}if(kr&&kr!=="new46-doorpec"&&s===2){let n=kr==="new46-bandplantar";ut.target.set(0,n?.38:.34,.65);let i=Math.max(1,1.08*window.innerHeight/Math.max(1,window.innerWidth));en.position.copy(ut.target).addScaledVector(new I(n?.63:.08,.46,n?1.15:1.94),i),ut.update();return}let e=[[.12,.22,1],[1,.19,.08],[.12,1,.16],[.1,.21,-1]],t=Rh&&s===0?[.92,.29,.46]:Ws&&s===0?[1,.44,.72]:Kl?.[0]===s?Kl[1]:$g&&s===1?Qg?[.6,.85,.72]:[.85,.34,.64]:Kg&&s===1?[.78,.18,.76]:Jg&&s===0?[.43,.18,.91]:e[s]||e[0];en.position.copy(ts).addScaledVector(new I(...t).normalize(),Pn),ut.target.copy(ts),ut.update()}window.monarcaSetControls=s=>{if(!s||typeof s!="object")return;let e=bt.playing;if(typeof s.playing=="boolean"&&(bt.playing=s.playing&&!(cn&&(ns||pt&&Si===pt.duration))),cn&&bt.playing&&!e&&(Ga=!0),Number.isFinite(s.speed)&&(bt.speed=Math.max(.1,Math.min(2,s.speed))),typeof s.mirror=="boolean"&&(bt.mirror=s.mirror),Number.isInteger(s.angle)&&s.angle>=0&&s.angle<=3&&s.angle!==bt.angle&&(bt.angle=s.angle,Ch(bt.angle)),It&&(It.scale.x=bt.mirror?-1:1),In&&Number.isFinite(s.progress))if(cn){let t=Math.max(0,Math.min(1,s.progress));(!ns||s.progress===0)&&(Si=pt.duration*t,Ah(t===1),t===0&&s.playing===!0&&(bt.playing=!0,Ga=!0),ns&&(bt.playing=!1),Ph(Si))}else In.time=Math.max(0,Math.min(1,s.progress))*(pt.duration-1e-4),es.update(0);Hr()};function Ph(s){In.enabled=!0,In.paused=!1,In.time=s,es.update(0)}async function r_(){if(!Zg.test(Xe)||!lt||lt.length>240)throw new Error("Ficha inv\xE1lida");let s=await Yl("models/"+Xe,"json");if(!Array.isArray(s.pack)||s.pack.length!==2||!s.pack.every(P=>n_.test(P)))throw new Error("Paquete inv\xE1lido");let e=await Promise.all(s.pack.map(async P=>new Uint8Array(await Yl("chunks/"+P+".bin","arrayBuffer")))),t=new Fa,[n,i,r]=await ch(s,e,Xe,lt,Yl),o=await t.parseAsync(s_(n,i),new URL("./",location).href);if(document.documentElement.dataset.catalogAvatar=r,pt=o.animations.find(P=>P.name===lt),!pt)throw new Error("El clip no coincide");It=o.scene,r==="pilot"&&It.traverse(P=>{P.isSkinnedMesh&&(P.name.startsWith("Mancuerna")||P.parent?.name.startsWith("Mancuerna"))&&(P.frustumCulled=!1)}),Xe==="piloto-714-abcf43010afe.json"&&pt.name==="Paso de kettlebell en figura de ocho"&&(pt=Fg(It,pt),document.documentElement.dataset.figureEightGrip="on"),Bg[Xe]===pt.name&&(pt=Og(It,pt),document.documentElement.dataset.hipBarContact="on");let a=zg[Xe];!cn&&a?.[0]===pt.name&&(pt=kg(pt,a[1],a[2]),document.documentElement.dataset.loopWindow="on"),{"piloto-553-d13da12101bc.json":"Extensi\xF3n de cadera entre piernas en polea","piloto-554-69d84a80f5f3.json":"Extensi\xF3n de cadera entre piernas en polea \xB7 pausa de dos segundos","piloto-555-36f6c4c8a60b.json":"Extensi\xF3n de cadera entre piernas en polea \xB7 retorno de tres segundos"}[Xe]===pt.name&&(pt=Hg(It,pt),document.documentElement.dataset.pullGripContinuity="on"),Rh&&(document.documentElement.dataset.frontOblique="on"),Mh&&(document.documentElement.dataset.portraitFit="on"),Mi&&Gg(It).garments>0&&(document.documentElement.dataset.bodyFinish="on"),Qt.add(It);function l(P,N,G,z){return P.customProgramCacheKey=()=>N,P.onBeforeCompile=K=>{let te=`varying vec3 pressSurface;
`;K.vertexShader=te+K.vertexShader.replace("#include <begin_vertex>",`#include <begin_vertex>
pressSurface=position;`),K.fragmentShader=te+K.fragmentShader.replace("#include <color_fragment>",`#include <color_fragment>
vec3 ps=pressSurface*`+G+`;
float fade=1.-smoothstep(.24,1.9,max(length(dFdx(ps)),length(dFdy(ps))));
float stipple=cos(ps.x+sin(ps.y*.39))*sin(ps.y+cos(ps.z*.91))*cos(ps.z+ps.x*.42);
diffuseColor.rgb*=1.+stipple*fade*`+z+";")},P}if(Mi&&It.traverse(P=>{if(!P.isMesh)return;P.castShadow=!0;let N=G=>{let z=G?.name??"";if(!/^(Mancuerna|Zapatilla|Banco|Colchoneta|Agarre|Kettlebell|Polea|Paralelas) · |acero|caucho|goma|tapizado|empuñadura/i.test(z)||!G.isMeshStandardMaterial)return G;let K=G.clone();return z.includes("acero cepillado")&&(K.metalness=.36,K.roughness=.43,K.color.set(11712700),l(K,"press-brushed-steel-r2","1850.0","0.13")),z.includes("caucho")&&(K.metalness=0,K.roughness=.89,l(K,"press-rubber-r2","1160.0","0.08")),(z.includes("entresuela")||z.includes("tapizado"))&&(K.metalness=0,K.roughness=.89),z.startsWith("Colchoneta")?(K.roughness=.93,l(K,"catalog-mat-v1","1600.0","0.065")):!/^Mancuerna · /.test(z)&&/acero|metal|barra eje|barra camisa/i.test(z)?(K.roughness=Math.max(.45,Math.min(.82,K.roughness)),l(K,"catalog-steel-v1","1400.0","0.065")):!/^Mancuerna · |^Zapatilla · /.test(z)&&/caucho|goma|agarre mate/i.test(z)&&(K.metalness=0,K.roughness=.92,l(K,"catalog-rubber-v1","1300.0","0.062")),K};P.material=Array.isArray(P.material)?P.material.map(N):N(P.material)}),cn&&Math.abs(pt.duration-wh)>.035)throw new Error("La duraci\xF3n del movimiento finito no coincide");es=new _i(It),In=es.clipAction(pt).setLoop(cn?qi:Ra,cn?1:1/0),In.clampWhenFinished=cn,In.play();let d=new Na({alpha:!1,antialias:Ws,powerPreference:"low-power"});d.setPixelRatio(Math.min(devicePixelRatio,1.15)),Ws&&(d.shadowMap.enabled=!0,d.shadowMap.type=Pr),d.setClearColor(Mi?1713200:1515049),d.toneMapping=Go,d.toneMappingExposure=Mi?1.15:1.22,document.body.append(d.domElement),d.domElement.addEventListener("webglcontextlost",()=>{document.title="monarca-error",Xs=!1}),en=new Et(43,1,.025,45),ut=new za(en,d.domElement),ut.enableDamping=!cn;let u;if(Ws){Qt.add(new Vi(15069182,5923438,1.86));let P=new pn(16772832,2.22);P.position.set(2.6,4.5,2),Qt.add(P),P.castShadow=!0,P.shadow.mapSize.set(1024,1024),P.shadow.radius=2.3,P.shadow.bias=-34e-5,P.shadow.normalBias=.012,P.shadow.camera.left=-1.8,P.shadow.camera.right=1.8,P.shadow.camera.top=1.7,P.shadow.camera.bottom=-1.7,P.shadow.camera.near=.1,P.shadow.camera.far=9;let N=new pn(12506873,1.1);N.position.set(-2,2,-2),Qt.add(N),Qt.fog=new Ts(1713200,4.5,13);let G=l(new Fn({color:3426645,roughness:.94}),"press-mat-r2","1830.0","0.065");u=new gt(new Jn(1,.01,1),G),u.receiveShadow=!0,u.position.y=-.0065,Qt.add(u)}else if(Mi){Qt.add(new Vi(15069182,5923438,1.86));let P=new pn(16772832,2.22);P.position.set(2.6,4.5,2),Qt.add(P);let N=new pn(12506873,1.1);N.position.set(-2,2,-2),Qt.add(N)}else{Qt.add(new Vi(14543615,5399161,2.2));let P=new pn(16772834,2.15);P.position.set(2,4,3),Qt.add(P);let N=new pn(9222638,1.25);N.position.set(-3,1.9,-2),Qt.add(N)}let h=new Nt,p=Xe==="press-hombros-repeticion-y-media-00c8fba14cc2.json"&&lt==="Press de hombros de una repetici\xF3n y media",g=Xe==="sentadilla-a-silla-5a71fdfef371.json"&&Kl!==null,_={"piloto-695-f8f8355b4fb0.json":"Dragon flag completo","piloto-711-479f24194702.json":"Muscle-up estricto en barra","piloto-696-e49aa9156b7c.json":"Descenso de dragon flag con rodillas flexionadas","piloto-500-c25ba56f26fd.json":"Balanceo de kettlebell a dos manos"}[Xe]===lt,m=_?[0,.08,.16,.24,.32,.4,.48,.56,.64,.72,.8,.88,.96]:Ws?[0,.13,.26,.39,.52,.65,.78,.91]:cn?[0,.16,.33,.5,.66,.83,1]:p?[0,.314,.44,.707]:g?[0,.38,.5,.6]:[0,.44];for(let P of m)In.time=pt.duration*P,es.update(0),It.updateMatrixWorld(!0),h.union(new Nt().setFromObject(It,cn||_));if(h.isEmpty())throw new Error("Modelo sin malla");d.setClearColor(2503486),In.time=0,es.update(0),It.scale.x=bt.mirror?-1:1,ts=h.getCenter(new I);let f=h.getSize(new I);u&&(u.scale.set(Math.max(f.x+.12,.92),1,Math.max(f.z+.14,1.92)),u.position.x=ts.x,u.position.z=ts.z),Pn=Math.max(f.y*1.8,f.x*1.78,f.z*1.6,2.15),_&&(Pn*=1.08,document.documentElement.dataset.fullFrame="on"),Ws&&(Pn*=.99),g&&(Pn*=1.2,ts.y+=.06),cn&&(Pn*=1.13),p&&(Pn*=1.09),Vg(Qt,h,Mi,Pn),ut.minDistance=Sh||Eh||Th||Ha||kr||Va?.38:Pn*.42,ut.maxDistance=Pn*3,Ch(bt.angle);let T=r!=="pilot"&&Mi&&Object.hasOwn(jl,Xe)&&Object.hasOwn(jl[Xe],lt)?jl[Xe][lt]:null,S=T?jg(It,T):null,v=Xe==="mancuernas-0f1c8c1ac4f0.json"&&lt==="Curl con mancuernas"||Xe==="mancuernas-tempo-98841d0f1686.json"&&["Flexi\xF3n de b\xEDceps con mancuernas \xB7 pausa de control","Flexi\xF3n de b\xEDceps con mancuernas \xB7 retorno lento"].includes(lt),A={"piloto-368-658d2e93e0b9.json":"Flexi\xF3n de b\xEDceps con agarre martillo","piloto-369-7c28d74cb74a.json":"Flexi\xF3n de b\xEDceps con agarre martillo \xB7 pausa de control","piloto-370-9807155e9310.json":"Flexi\xF3n de b\xEDceps con agarre martillo \xB7 retorno lento"}[Xe]===lt?lh(It):null;A&&(document.documentElement.dataset.hammerWrist="on");let L=v?Wg(It):null;L&&(document.documentElement.dataset.curlClearance="on");let D=Xg[Xe]?.[lt],y=D?qg(It,pt,D):null;y&&(document.documentElement.dataset.legClearance="on"),S&&(document.documentElement.dataset.gripFinish="on");let b=0,C=0,F=!0;Hr=()=>{F=!0,Xs&&!b&&(b=requestAnimationFrame(H))};function H(P){if(b=0,!Xs)return;if(!F&&P-C<32){bt.playing&&(b=requestAnimationFrame(H));return}let N=C?Math.min(.1,(P-C)/1e3):0;C=P,F=!1;let G=!1;bt.playing&&(cn?(Si=Math.min(pt.duration,Si+(Ga?0:N)*bt.speed),Ga=!1,Ph(Si),Si===pt.duration&&(G=!0,bt.playing=!1)):es.update(N*bt.speed)),L&&L(),y&&y(In.time),S&&S(),A&&A(),ut.update(),d.render(Qt,en),G&&requestAnimationFrame(()=>{!Xs||Si!==pt.duration||bt.playing||(Ah(!0),Hr())}),bt.playing&&!b&&(b=requestAnimationFrame(H))}let V=()=>{let P=document.documentElement.clientWidth,N=document.documentElement.clientHeight;P&&N&&(en.aspect=P/N,Mh&&(en.zoom=Math.min(1,en.aspect/(Xe==="altfloorpress-f24996c19ed0.json"?.94:1.62))),en.updateProjectionMatrix(),document.documentElement.style.height=N+"px",document.body.style.height=N+"px",d.setSize(P,N,!0),Hr())};ut.addEventListener("change",Hr),window.addEventListener("resize",V),V(),Xs=!0,H(performance.now()),document.title=ns?"monarca-ended":"monarca-ready"}r_().catch(s=>{console.error("Monarca3D: "+String(s)),document.title="monarca-error"});})();
/*! Bundled license information:

three/build/three.core.js:
three/build/three.module.js:
  (**
   * @license
   * Copyright 2010-2025 Three.js Authors
   * SPDX-License-Identifier: MIT
   *)
*/
