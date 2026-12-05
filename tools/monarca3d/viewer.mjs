import * as THREE from 'three';
import {GLTFLoader} from 'three/addons/loaders/GLTFLoader.js';
import {OrbitControls} from 'three/addons/controls/OrbitControls.js';
const q = new URLSearchParams(location.search);
const filename = q.get('file') || '', clipName = q.get('clip') || '';
const asset = '[a-z0-9_-]+\\.json';
const safeFile = new RegExp('^'+asset+'$');
const handsCloseup = filename === "apertura-cierre-dedos-fb75602b1b79.json" && ["Apertura y cierre suave de manos", "Apertura y cierre suave de manos · pausa de control", "Apertura y cierre suave de manos · retorno lento"].includes(clipName);
const pelvisCloseup = filename === "reloj-pelvico-5b2835083637.json" && clipName === "Reloj pélvico tumbado";
const wristCloseup = filename === "muneca-mancuerna-apoyo-94dfffb81355.json" && ["Flexión de muñeca con antebrazo apoyado", "Extensión de muñeca con antebrazo apoyado"].includes(clipName);
const wristDeviationCloseup = filename === "desviacion-muneca-palanca-40ce4f44423d.json" && clipName === "Desviación radial y cubital con carga ligera";
const restrictedDetails = {"new46-doorpec": ["estiramiento-pectoral-marco-16f419ba55ee.json", "Estiramiento pectoral en marco con codo a 90 grados"], "new46-bandplantar": ["flexion-plantar-banda-46a869f9c10b.json", "Flexión plantar sentado contra banda"], "new46-ankleinvert": ["inversion-tobillo-banda-2926e54d8f0c.json", "Inversión de tobillo contra banda"], "new46-ankleevert": ["eversion-tobillo-banda-5f01ec1c13b1.json", "Eversión de tobillo contra banda"]};
const detailId=Object.keys(restrictedDetails).find(k=>restrictedDetails[k][0]===filename && restrictedDetails[k][1]===clipName);
const lungeObliqueClips = {"zancada-frontal-ritmos-de47a2380424.json": ["Zancada hacia delante", "Zancada hacia delante · con pausa de dos segundos", "Zancada hacia delante · con retorno de tres segundos"], "zancada-frontal-mancuernas-5f54ef75b282.json": ["Zancada al frente con mancuernas", "Zancada al frente con mancuernas · pausa de dos segundos", "Zancada al frente con mancuernas · retorno de tres segundos"], "zancada-posterior-carga-asimetrica-9ba96dc5d23b.json": ["Zancada atrás con mancuerna en un lado", "Zancada atrás con mancuerna en un lado · pausa de dos segundos", "Zancada atrás con mancuerna en un lado · retorno de tres segundos"], "zancada-posterior-dos-mancuernas-7bc75eefd5f9.json": ["Zancada hacia atrás con mancuernas", "Zancada hacia atrás con mancuernas · pausa de control", "Zancada hacia atrás con mancuernas · retorno lento"], "zancada-mancuernas-rack-ed76b7fb5080.json": ["Zancada con mancuernas en posición frontal", "Zancada con mancuernas en posición frontal · con pausa de dos segundos", "Zancada con mancuernas en posición frontal · con retorno de tres segundos"], "zancada-rodilla-equilibrio-7c28ed03a7be.json": ["Zancada atrás y elevación de rodilla"], "sentadilla-zancada-alterna-b64fa9e1d065.json": ["Sentadilla y zancada posterior alternadas", "Sentadilla y zancada posterior alternadas · con pausa de dos segundos", "Sentadilla y zancada posterior alternadas · con retorno de tres segundos"]};
const lungeOblique = Object.prototype.hasOwnProperty.call(lungeObliqueClips,filename) && lungeObliqueClips[filename].includes(clipName);
const curtsyDiagonal = filename==="zancada-posterior-cruzada-813e3e6b91eb.json" && ["Zancada cruzada posterior", "Zancada cruzada posterior · con pausa de dos segundos", "Zancada cruzada posterior · con retorno de tres segundos"].includes(clipName);
const bridgeObliqueClips = {"puente-una-pierna-ritmos-a49d9bda6d3a.json": ["Puente de glúteo a una pierna", "Puente de glúteo a una pierna · pausa de control", "Puente de glúteo a una pierna · retorno lento", "Puente a una pierna con pausa de dos segundos"], "puente-marcha-alterna-f62e2bcc2f4c.json": ["Puente de glúteos con marcha alterna", "Puente de glúteos con marcha alterna · pausa de dos segundos", "Puente de glúteos con marcha alterna · retorno de tres segundos"], "balanceo-rana-06a2dfccb4e8.json": ["Balanceo de aductores en posición rana"]};
const bridgeOblique = Object.prototype.hasOwnProperty.call(bridgeObliqueClips,filename) && bridgeObliqueClips[filename].includes(clipName);
const frogSupportOblique = filename==="balanceo-rana-06a2dfccb4e8.json" && clipName==="Balanceo de aductores en posición rana";
const exactPosePresets = {"puente-plantas-juntas-8daadebbe22e.json": [2, [0.65, 0.78, 0.58], ["Puente de glúteos con plantas juntas", "Puente de glúteos con plantas juntas · con pausa de dos segundos", "Puente de glúteos con plantas juntas · con retorno de tres segundos"]], "rotacion-cadera-prona-e5101876990f.json": [2, [0.68, 0.73, -0.61], ["Rotación interna de cadera boca abajo"]], "control-cadera-prona-2099ceb9b88c.json": [2, [0.82, 0.62, -0.56], ["Extensión corta de cadera boca abajo con rodilla flexionada"]], "cadera-balanceo-diagonal-f1ffa4212310.json": [1, [1, 0.51, 0.56], ["Balanceo posterior de cadera en apoyo diagonal"]], "cadera-elevacion-posterior-a200a4e8070b.json": [3, [-0.76, 0.62, -0.83], ["Despegue activo de pierna en posición 90–90"]], "cadera-abduccion-cuadrupedia-325811077296.json": [2, [0.72, 0.69, 0.63], ["Abducción de cadera en cuadrupedia"]], "flexor-cadera-pie-pared-2b5674e0a154.json": [1, [1, 0.27, 0.28], ["Estiramiento de flexor de cadera con pie en pared"]], "zancada-rotacion-toracica-039bfdf466fd.json": [0, [0.61, 0.51, 1.0], ["Rotación torácica en zancada con mano apoyada"]], "bisagra-apertura-apoyo-eb8b0e85ce1f.json": [1, [0.94, 0.39, 0.43], ["Bisagra con apertura de cadera y apoyo", "Bisagra con apertura de cadera y apoyo · con pausa de dos segundos", "Bisagra con apertura de cadera y apoyo · con retorno de tres segundos"]], "zancada-salto-cambio-a8dd5a95ec68.json": [1, [1, 0.2, 0.4], ["Zancada con cambio de piernas en salto"]], "press-cubano-mancuernas-eed94c66dfe9.json": [0, [0.37, 0.23, 1], ["Press cubano con mancuernas"]], "circulo-hombro-unilateral-91ca38ebb705.json": [1, [0.88, 0.29, 0.66], ["CAR de hombro unilateral"]], "descenso-lateral-escalon-1df0b0c7b5cb.json": [0, [0.29, 0.22, 1], ["Descenso lateral de escalón con toque de talón"]], "elevacion-pelvis-escalon-f52a67e733e3.json": [0, [0.28, 0.3, 1], ["Elevación lateral de pelvis en escalón"]], "patadas-cortas-tumbado-0663ed088bf2.json": [1, [1, 0.86, 0.51], ["Patadas alternas cortas tumbado", "Patadas alternas cortas tumbado · con pausa de dos segundos", "Patadas alternas cortas tumbado · con retorno de tres segundos"]], "cruces-piernas-tumbado-9a8afcf646d5.json": [1, [0.345, 1, 0.621], ["Cruces controlados de piernas tumbado", "Cruces controlados de piernas tumbado · con pausa de dos segundos", "Cruces controlados de piernas tumbado · con retorno de tres segundos"]], "abduccion-lateral-suelo-bab7127807eb.json": [1, [-1, 0.58, 0.72], ["Abducción lateral", "Abducción lateral · pausa de control", "Abducción lateral · retorno lento"]], "apertura-cadera-lateral-43b595ff41a1.json": [2, [-0.77, 0.97, -1], ["Apertura de cadera de lado", "Apertura de cadera de lado · pausa de control", "Apertura de cadera de lado · retorno lento"]], "cuadrupedia-extension-cadera-e33544984516.json": [1, [1, 0.54, 0.51], ["Extensión de cadera en cuadrupedia", "Extensión de cadera en cuadrupedia · pausa de control", "Extensión de cadera en cuadrupedia · retorno lento"]], "sosten-oso-52b7b9325c9a.json": [1, [1, 0.36, 0.44], ["Cuadrupedia con rodillas suspendidas"]], "plancha-toque-lateral-punta-7216b8e73ef8.json": [2, [1, 0.84, -0.79], ["Plancha alta con toque lateral de punta", "Plancha alta con toque lateral de punta · con pausa de dos segundos", "Plancha alta con toque lateral de punta · con retorno de tres segundos"]], "plancha-toque-hombros-d9a880c5b0ec.json": [2, [0.86, 0.64, 1], ["Toque alterno de hombros", "Toque alterno de hombros · pausa de control", "Toque alterno de hombros · retorno lento"]], "talones-con-mancuernas-1ec8d706cbfa.json": [1, [1, 0.51, 0.65], ["Talones con mancuernas", "Talones con mancuernas · pausa de control", "Talones con mancuernas · retorno lento"]], "extension-rodilla-dos-segundos-60b1cfc0e08d.json": [1, [1, 0.4, 0.41], ["Extensión de rodilla sentada con pausa"]], "sentadilla-dividida-ritmos-1f55190f5fe5.json": [1, [1, 0.52, 0.36], ["Sentadilla dividida con descenso controlado", "Sentadilla dividida con pausa inferior"]], "sentadilla-dividida-repeticion-y-media-1f1f8cece058.json": [1, [1, 0.52, 0.36], ["Sentadilla dividida de una repetición y media"]], "sentadilla-goblet-repeticion-y-media-24563dba30c6.json": [0, [0.62, 0.59, 1], ["Sentadilla goblet de una repetición y media"]], "sentadilla-goblet-ritmos-240837afa80e.json": [0, [0.62, 0.59, 1], ["Sentadilla goblet con descenso controlado", "Sentadilla goblet con pausa inferior"]], "press-hombros-repeticion-y-media-00c8fba14cc2.json": [0, [0.49, 0.51, 1], ["Press de hombros de una repetición y media"]], "sentadilla-postura-estrecha-5a65d0beb52a.json": [1, [0.194, 0.167, 1], ["Sentadilla con postura estrecha", "Sentadilla con postura estrecha · pausa de dos segundos", "Sentadilla con postura estrecha · retorno de tres segundos"]], "sentadilla-postura-amplia-d0ca2610d0c7.json": [1, [0.194, 0.167, 1], ["Sentadilla con postura amplia", "Sentadilla con postura amplia · pausa de control", "Sentadilla con postura amplia · retorno lento"]], "sentadilla-dos-mancuernas-pecho-f5cc03b47da0.json": [1, [0.358, 0.186, 1], ["Sentadilla con dos mancuernas al pecho", "Sentadilla con dos mancuernas al pecho · pausa de control", "Sentadilla con dos mancuernas al pecho · retorno lento"]], "sentadilla-a-silla-5a71fdfef371.json": [1, [1, 0.209, 0.711], ["Sentadilla a silla", "Sentadilla a silla · pausa de control", "Sentadilla a silla · retorno lento"]], "sentadilla-cuna-talones-0c8aeee82b5f.json": [1, [0.973, 0.229, 1], ["Sentadilla con talones sobre cuña de ejercicio", "Sentadilla con talones sobre cuña de ejercicio · pausa de dos segundos", "Sentadilla con talones sobre cuña de ejercicio · retorno de tres segundos"]], "sentadilla-ciclista-mancuerna-d0903aa0009c.json": [1, [0.654, 0.214, 1], ["Sentadilla ciclista con mancuerna al pecho", "Sentadilla ciclista con mancuerna al pecho · pausa de dos segundos", "Sentadilla ciclista con mancuerna al pecho · retorno de tres segundos"]], "sentadilla-trasera-barra-12d935d214ef.json": [1, [0.589, 0.202, 1], ["Sentadilla trasera con barra", "Sentadilla trasera con barra · con pausa de dos segundos", "Sentadilla trasera con barra · con retorno de tres segundos"]], "sentadilla-barra-hasta-banco-2e8e30ff58ab.json": [1, [0.701, 0.188, 1], ["Sentadilla con barra hasta banco", "Sentadilla con barra hasta banco · con pausa de dos segundos", "Sentadilla con barra hasta banco · con retorno de tres segundos"]], "sentadilla-frontal-barra-c57ac750c78a.json": [1, [0.537, 0.182, 1], ["Sentadilla frontal con barra", "Sentadilla frontal con barra · con pausa de dos segundos", "Sentadilla frontal con barra · con retorno de tres segundos"]], "sentadilla-zercher-barra-cc0480d3ece2.json": [1, [0.597, 0.206, 1], ["Sentadilla Zercher con barra"]], "sentadilla-profunda-traslado-peso-a4eb3c00bfdb.json": [1, [0.416, 0.18, 1], ["Sentadilla profunda sostenida con traslado de peso"]], "sentadilla-una-pierna-283e92db17db.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla a una pierna"]], "sentadilla-pistol-libre-2be92745b8b4.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol libre"]], "sentadilla-pistol-contrapeso-5d8db3786d32.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol con contrapeso de mancuerna"]], "sentadilla-pistol-contrapeso-ritmos-6c6a92df4f60.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol con contrapeso de mancuerna · con pausa de dos segundos", "Sentadilla pistol con contrapeso de mancuerna · con retorno de tres segundos"]], "sentadilla-pistol-banco-3cfd7f9c1bd7.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol hasta banco"]], "sentadilla-pistol-banco-ritmos-f2377675b1ea.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla pistol hasta banco · con pausa de dos segundos", "Sentadilla pistol hasta banco · con retorno de tres segundos"]], "sentadilla-patinador-d61aa26cc8b6.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla de patinador a una pierna"]], "sentadilla-patinador-ritmos-61d8fe6db622.json": [1, [1.68, 1.39, 2.77, 0.14, 0.87, 0.12], ["Sentadilla de patinador a una pierna · con pausa de dos segundos", "Sentadilla de patinador a una pierna · con retorno de tres segundos"]], "sentadilla-amplia-mancuerna-d2a2ca29aa2c.json": [1, [1.5, 1.51, 3.12, 0.14, 0.9, 0.08], ["Sentadilla amplia con mancuerna", "Sentadilla amplia con mancuerna · pausa de control", "Sentadilla amplia con mancuerna · retorno lento"]], "sentadilla-barra-sobre-cabeza-8937ab553a68.json": [1, [1.25, 1.64, 3.78, 0.14, 1.08, 0.08], ["Sentadilla con barra sobre la cabeza"]], "zancada-caminando-ritmos-3712631e606d.json": [1, [2.46, 1.42, 2.76], ["Zancadas caminando", "Zancadas caminando · con pausa de dos segundos", "Zancadas caminando · con retorno de tres segundos"]], "sentadilla-paso-lateral-568a4fc666eb.json": [1, [0.62, 1.43, 3.16], ["Sentadilla y paso lateral · intervalos breves"]], "caminata-puntas-096377ebbf03.json": [1, [2.94, 1.27, 2.69], ["Caminata sobre puntas"]], "caminata-talones-170958dce45d.json": [1, [2.94, 1.27, 2.69], ["Caminata sobre talones"]], "sentadilla-camaron-apoyo-1f03115d5faa.json": [1, [2.72, 1.42, 1.95, 0.14, 0.87, 0.12], ["Sentadilla camarón con apoyo auxiliar"]], "sentadilla-camaron-apoyo-ritmos-6437b18a64a6.json": [1, [2.72, 1.42, 1.95, 0.14, 0.87, 0.12], ["Sentadilla camarón con apoyo auxiliar · con pausa de dos segundos", "Sentadilla camarón con apoyo auxiliar · con retorno de tres segundos"]], "sentadilla-sissy-apoyo-4e4508dde613.json": [1, [2.9, 1.22, 1.58, 0.14, 0.87, 0.12], ["Sentadilla sissy con apoyo de mano"]], "subida-lateral-plataforma-41f7efb6a1b0.json": [1, [1.65, 1.35, 3.18, 0.27, 0.9, 0.08], ["Subida lateral a plataforma"]], "subida-lateral-plataforma-ritmos-cc12d1e9c93a.json": [1, [1.65, 1.35, 3.18, 0.27, 0.9, 0.08], ["Subida lateral a plataforma · con pausa de dos segundos", "Subida lateral a plataforma · con retorno de tres segundos"]], "subida-cruzada-plataforma-306f0d84d7eb.json": [1, [1.25, 1.62, 3.49, 0.27, 0.9, 0.28], ["Subida cruzada a plataforma"]], "subida-cruzada-plataforma-ritmos-76d37864b0b7.json": [1, [1.25, 1.62, 3.49, 0.27, 0.9, 0.28], ["Subida cruzada a plataforma · con pausa de dos segundos", "Subida cruzada a plataforma · con retorno de tres segundos"]], "sentadilla-dividida-pie-elevado-eb5fa87bff57.json": [1, [2.89, 1.49, 2.19, 0, 0.89, 0.12], ["Sentadilla dividida con pie delantero en plataforma"]], "sentadilla-dividida-pie-elevado-ritmos-876cd29d0fd8.json": [1, [2.89, 1.49, 2.19, 0, 0.89, 0.12], ["Sentadilla dividida con pie delantero en plataforma · retorno de tres segundos", "Sentadilla dividida con pie delantero en plataforma · pausa de dos segundos"]], "sentadilla-dividida-mancuernas-9207b7e0e028.json": [1, [2.89, 1.49, 2.19, 0, 0.89, 0.12], ["Sentadilla dividida con mancuernas · retorno lento", "Sentadilla dividida con mancuernas · pausa de control", "Sentadilla dividida con mancuernas"]], "sentadilla-bulgara-mancuerna-b7894c057881.json": [1, [2.78, 1.45, 2.25, 0, 0.89, -0.13], ["Sentadilla búlgara con mancuerna"]], "peso-muerto-rumano-apoyo-b-0a2b49b08670.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto rumano con apoyo en B · retorno de tres segundos", "Peso muerto rumano con apoyo en B · pausa de dos segundos", "Peso muerto rumano con apoyo en B"]], "peso-muerto-rumano-carga-unilateral-4eded6570999.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto rumano con carga unilateral · retorno de tres segundos", "Peso muerto rumano con carga unilateral · pausa de dos segundos", "Peso muerto rumano con carga unilateral"]], "peso-muerto-mancuernas-laterales-0da83fe9f004.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto con mancuernas a los lados", "Peso muerto con mancuernas a los lados · pausa de control", "Peso muerto con mancuernas a los lados · retorno lento"]], "peso-muerto-convencional-barra-1b32ea5acb1b.json": [1, [2.45, 1.41, 2.87, 0, 0.89, 0.12], ["Peso muerto convencional con barra · con retorno de tres segundos", "Peso muerto convencional con barra · con pausa de dos segundos", "Peso muerto convencional con barra"]], "peso-muerto-sumo-barra-34d0750ef5d6.json": [1, [2.45, 1.41, 2.87, 0, 0.89, 0.12], ["Peso muerto sumo con barra · con retorno de tres segundos", "Peso muerto sumo con barra · con pausa de dos segundos", "Peso muerto sumo con barra"]], "peso-muerto-barra-hexagonal-583a01a39b7b.json": [1, [2.45, 1.41, 2.87, 0, 0.89, 0.12], ["Peso muerto con barra hexagonal"]], "peso-muerto-amplio-mancuerna-f095c700b947.json": [1, [2.64, 1.4, 2.43, 0, 0.89, 0.12], ["Peso muerto con postura amplia", "Peso muerto con postura amplia · pausa de control", "Peso muerto con postura amplia · retorno lento"]], "piloto-341-12d732664809.json": [1, [0.88, 0.26, 0.68], ["Rueda abdominal desde rodillas"]], "piloto-338-1921784ae367.json": [1, [0.95, 0.52, 0.53], ["Plancha alta con arrastre lateral de mancuerna"]], "piloto-339-1efdc23577f0.json": [1, [0.95, 0.52, 0.53], ["Plancha alta con arrastre lateral de mancuerna · pausa de dos segundos"]], "piloto-347-4b4e89e4b5dd.json": [1, [-0.23, 0.27, 1], ["Elevación de pelvis en plancha lateral"]], "piloto-346-54034be7c7bc.json": [1, [-0.23, 0.27, 1], ["Plancha lateral con piernas extendidas"]], "piloto-342-6b9ab1d7b1d8.json": [1, [0.88, 0.26, 0.68], ["Rueda abdominal de pie con recorrido parcial"]], "piloto-348-7aae2a8d6f08.json": [1, [-0.21, 0.22, 1], ["Plancha Copenhagen de aductores"]], "piloto-349-a0abb6d02c8a.json": [1, [-0.21, 0.22, 1], ["Aducción de pierna inferior en Copenhagen"]], "piloto-345-a839e6391b2d.json": [1, [0.8, 0.47, 0.66], ["Plancha abdominal · ritmo suave"]], "piloto-340-ae323fcce72d.json": [1, [0.95, 0.52, 0.53], ["Plancha alta con arrastre lateral de mancuerna · retorno de tres segundos"]], "piloto-344-c6d0cc571f6f.json": [1, [0.8, 0.47, 0.66], ["Plancha abdominal · intervalos breves"]], "piloto-343-d5a8f7cb3d51.json": [1, [0.8, 0.47, 0.66], ["Plancha alta con alcance alterno"]], "piloto-357-08ce739782e1.json": [1, [0.98, 0.41, 0.36], ["Bisagra de cadera a una pierna sin apoyo"]], "piloto-361-0aeeb25cd93e.json": [1, [-2.75, 1.52, -0.93], ["Bisagra de cadera con apoyo"]], "piloto-355-16fa42545e47.json": [1, [0.94, 0.4, 0.58], ["Bisagra de cadera · retorno lento"]], "piloto-352-3fe8a311f241.json": [1, [0.83, 0.4, 0.87], ["Extensión torácica sobre rodillo"]], "piloto-351-4bd31d88a5cf.json": [1, [0.83, 0.4, 0.87], ["Press Pallof sentado sin respaldo"]], "piloto-360-4eb9fd100cf6.json": [1, [3.25, 1.55, 2.72], ["Paseo unilateral en rack frontal"]], "piloto-354-59da6aa97027.json": [1, [0.94, 0.4, 0.58], ["Bisagra de cadera · pausa de control"]], "piloto-359-686e9d41c33f.json": [1, [3.25, 1.55, 2.72], ["Paseo de maleta unilateral"]], "piloto-353-a97346438131.json": [1, [0.94, 0.4, 0.58], ["Bisagra de cadera"]], "piloto-350-b12f05acf727.json": [1, [0.83, 0.4, 0.87], ["Plancha lateral con alcance antirrotación de banda"]], "piloto-358-f02d3c5aaf7d.json": [1, [3.25, 1.55, 2.72], ["Paseo con dos kettlebells en rack frontal"]], "piloto-356-f39995370bb4.json": [1, [-0.23, 0.27, 1], ["Elevación de pierna inferior de lado"]], "piloto-363-072b20d207fc.json": [1, [-2.75, 1.52, -0.93], ["Bisagra de cadera con apoyo · retorno lento"]], "piloto-362-10d52e50bf49.json": [1, [-2.75, 1.52, -0.93], ["Bisagra de cadera con apoyo · pausa de control"]], "piloto-373-2a12af1d4572.json": [1, [2.12, 1.42, 2.39], ["Flexión de bíceps sentado"]], "piloto-372-37abae83db9a.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre prono · retorno lento"]], "piloto-365-5bd27102c682.json": [1, [2.05, 1.47, 2.32], ["Curl Zottman con mancuernas · con pausa de dos segundos"]], "piloto-368-658d2e93e0b9.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre martillo"]], "piloto-366-78df3397ee54.json": [1, [2.05, 1.47, 2.32], ["Curl Zottman con mancuernas · con retorno de tres segundos"]], "piloto-369-7c28d74cb74a.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre martillo · pausa de control"]], "piloto-364-9060eb4b1800.json": [1, [2.05, 1.47, 2.32], ["Curl Zottman con mancuernas"]], "piloto-371-9585c610f40e.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre prono · pausa de control"]], "piloto-370-9807155e9310.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre martillo · retorno lento"]], "piloto-367-b34b76511fc7.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps con agarre prono"]], "piloto-385-072060f00f3d.json": [1, [2.1, 1.43, 2.1], ["Rotación de caderas sentado en posición 90–90 · retorno de tres segundos"]], "piloto-376-2d76b8acb1c2.json": [1, [2.05, 1.47, 2.32], ["Sujeción de bíceps a medio recorrido"]], "piloto-378-32ae1c6b352d.json": [1, [2.05, 1.47, 2.32], ["Sujeción de bíceps a medio recorrido · ritmo suave"]], "piloto-374-3c2e90212ad3.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps sentado · pausa de control"]], "piloto-380-5dbed0e9184f.json": [1, [0.08, 1.47, 3.07], ["Ángel de pared con brazos y codos apoyados · pausa de dos segundos"]], "piloto-384-8f2754b58031.json": [1, [2.1, 1.43, 2.1], ["Rotación de caderas sentado en posición 90–90 · pausa de dos segundos"]], "piloto-377-a7bc26f302a0.json": [1, [2.05, 1.47, 2.32], ["Sujeción de bíceps a medio recorrido · intervalos breves"]], "piloto-382-adffaaa99869.json": [1, [2.1, 1.43, 2.1], ["Balanceo de aductores con una pierna extendida"]], "piloto-383-af245475990d.json": [1, [2.1, 1.43, 2.1], ["Rotación de caderas sentado en posición 90–90"]], "piloto-381-bbe82b3d81d6.json": [1, [0.08, 1.47, 3.07], ["Ángel de pared con brazos y codos apoyados · retorno de tres segundos"]], "piloto-375-cad9cd558ab8.json": [1, [2.05, 1.47, 2.32], ["Flexión de bíceps sentado · retorno lento"]], "piloto-379-e6dd34dc91f5.json": [1, [0.08, 1.47, 3.07], ["Ángel de pared con brazos y codos apoyados"]], "piloto-408-0369c3b7335f.json": [1, [1.75, 1.42, 2.62], ["Saltos bajos con aterrizaje controlado"]], "piloto-395-05b13feab601.json": [1, [1.35, 1.38, 2.7], ["Paso en V sin salto"]], "piloto-388-0a93986a1ae5.json": [1, [-2.86, 1.52, 2.33], ["Caminata de pasos cortos junto a pared"]], "piloto-393-0c6c1083cce5.json": [1, [1.35, 1.38, 2.7], ["Paso de patinador sin salto · ritmo suave"]], "piloto-406-0dd401dd27cf.json": [1, [1.68, 1.42, 2.7], ["Desplazamiento lateral con cambio de dirección"]], "piloto-390-1e65dd8917ce.json": [1, [-2.86, 1.52, 2.33], ["Caminata de pasos cortos junto a pared · ritmo suave"]], "piloto-400-2701d5143f99.json": [1, [1.68, 1.42, 2.7], ["Rodillas alternas sin salto · ritmo suave"]], "piloto-386-289fc0c5f858.json": [1, [2.68, 1.48, 2.55], ["Estiramiento dorsal con apoyo"]], "piloto-399-2cc5b5e2eb1c.json": [1, [1.68, 1.42, 2.7], ["Rodillas alternas sin salto · intervalos breves"]], "piloto-404-346cdf1b7164.json": [1, [1.68, 1.42, 2.7], ["Paso lateral con alcance contralateral"]], "piloto-392-34de23e0a5c7.json": [1, [1.35, 1.38, 2.7], ["Paso de patinador sin salto · intervalos breves"]], "piloto-397-38324b573833.json": [1, [1.35, 1.38, 2.7], ["Paso adelante y atrás"]], "piloto-398-5982631e26e7.json": [1, [1.68, 1.42, 2.7], ["Rodillas alternas sin salto"]], "piloto-396-5a43b0f10569.json": [1, [1.35, 1.38, 2.7], ["Doble paso lateral"]], "piloto-389-70532fcda920.json": [1, [-2.86, 1.52, 2.33], ["Caminata de pasos cortos junto a pared · intervalos breves"]], "piloto-401-8193ed936244.json": [1, [2.38, 1.52, 2.63], ["Caminata continua en casa"]], "piloto-405-832bdd67e56d.json": [1, [1.68, 1.42, 2.7], ["Desplazamiento lateral de agilidad"]], "piloto-394-89ed6f7d6ea9.json": [1, [1.35, 1.38, 2.7], ["Paso lateral con alcance frontal"]], "piloto-402-93cb4fea42a6.json": [1, [2.38, 1.52, 2.63], ["Caminata continua en casa · intervalos breves"]], "piloto-387-944a4ad6540f.json": [1, [2.1, 1.43, 2.1], ["Postura del niño"]], "piloto-403-a26374126941.json": [1, [2.38, 1.52, 2.63], ["Caminata continua en casa · ritmo suave"]], "piloto-407-c5eccde6b807.json": [1, [1.68, 1.42, 2.7], ["Pasos cruzados de coordinación"]], "piloto-409-c81d2f4b1877.json": [1, [1.75, 1.42, 2.62], ["Saltos con apertura de piernas"]], "piloto-391-ecef08a52e7e.json": [1, [1.35, 1.38, 2.7], ["Paso de patinador sin salto"]], "piloto-429-0078bb8bb18d.json": [1, [2.75, 1.55, 2.75], ["Marcha del granjero con mancuernas"]], "piloto-432-0e463ed84bea.json": [1, [2.36, 2.45, 3.66], ["Cruce carioca lateral en escalera"]], "piloto-418-11c43d605d8f.json": [1, [2.05, 1.61, 2.8], ["Salto corto hacia delante con aterrizaje estable"]], "piloto-411-1572b4ad566c.json": [1, [1.75, 1.42, 2.62], ["Saltos con apertura de piernas · ritmo suave"]], "piloto-410-159cd1c20adc.json": [1, [1.75, 1.42, 2.62], ["Saltos con apertura de piernas · intervalos breves"]], "piloto-421-1ad491ab8fff.json": [1, [3.19, 1.65, 2.4], ["Salto al cajón con recepción estable"]], "piloto-417-2c7db62825d0.json": [1, [1.75, 1.42, 2.62], ["Salto adelante a una pierna con estabilización"]], "piloto-420-2d15a521f1a8.json": [1, [2.05, 1.61, 2.8], ["Salto corto hacia delante con aterrizaje estable · retorno de tres segundos"]], "piloto-433-3b0ffcff5737.json": [1, [1.95, 1.56, 2.61], ["Carrera en el lugar con rodillas altas"]], "piloto-426-3dd71b0a9c83.json": [1, [1.8, 2.4, 2.82], ["Saltos sobre trazado hexagonal"]], "piloto-430-4470056572b3.json": [1, [2.36, 2.45, 3.66], ["Escalera de agilidad dentro-dentro-fuera-fuera"]], "piloto-419-630a9fc61ca0.json": [1, [2.05, 1.61, 2.8], ["Salto corto hacia delante con aterrizaje estable · pausa de dos segundos"]], "piloto-412-64bf9aa5f62a.json": [1, [1.75, 1.42, 2.62], ["Saltos cortos sobre una línea"]], "piloto-424-6d967cc02b2a.json": [1, [2.05, 1.61, 2.8], ["Saltos laterales sobre valla baja"]], "piloto-415-72b3f5d26bf3.json": [1, [1.75, 1.42, 2.62], ["Salto lateral de patinador"]], "piloto-413-812ca7c24e08.json": [1, [1.75, 1.42, 2.62], ["Saltos pogo bilaterales"]], "piloto-422-98a660c66218.json": [1, [3.19, 1.65, 2.4], ["Recepción desde cajón bajo sin rebote"]], "piloto-427-c96cd131027d.json": [1, [3.19, 1.65, 2.4], ["Salto reactivo desde cajón bajo"]], "piloto-428-ca83fb277fe7.json": [1, [2.75, 1.55, 2.75], ["Caminata del granjero con mancuernas"]], "piloto-431-d8334df0bf89.json": [1, [2.36, 2.45, 3.66], ["Icky shuffle en escalera de agilidad"]], "piloto-414-dd635473828d.json": [1, [1.75, 1.42, 2.62], ["Saltos pogo unipodales"]], "piloto-416-e87184ea24b3.json": [1, [1.75, 1.42, 2.62], ["Salto de patinador con pausa de equilibrio"]], "piloto-425-f985f6362689.json": [1, [1.8, 2.4, 2.82], ["Saltos unipodales en cruz"]], "piloto-423-fefc194c5073.json": [1, [2.18, 1.63, 2.78], ["Salto con giro de 180 grados"]], "piloto-452-09bcd167a252.json": [1, [1.73, 1.67, 3.12], ["Press de hombro unilateral"]], "piloto-437-10dd6272745a.json": [1, [1.79, 1.56, 2.76], ["Trote suave en el lugar · ritmo suave"]], "piloto-440-1221295525d4.json": [1, [-1.45, 1.39, 2.06], ["Flexión de bíceps con apoyo · retorno lento"]], "piloto-445-24292990d789.json": [1, [1.69, 1.59, 3.18], ["Sujeción bilateral de mancuernas · intervalos breves"]], "piloto-446-3911723d72a5.json": [1, [1.69, 1.59, 3.18], ["Sujeción bilateral de mancuernas · ritmo suave"]], "piloto-451-3e9fd2759dc5.json": [1, [1.58, 1.49, 2.56], ["Press alterno sentado"]], "piloto-447-41f1eac79e46.json": [1, [1.73, 1.67, 3.12], ["Elevación diagonal con mancuerna"]], "piloto-434-435b698986ea.json": [1, [1.79, 1.56, 2.76], ["Pasos rápidos en el lugar"]], "piloto-455-43f25f4277b2.json": [1, [2.42, 1.32, 2.14], ["Elevación de cadera con espalda en banco"]], "piloto-457-4861a0e195f3.json": [1, [1.73, 1.67, 3.12], ["Paseo del camarero con carga elevada"]], "piloto-436-50906995fae7.json": [1, [1.79, 1.56, 2.76], ["Trote suave en el lugar · intervalos breves"]], "piloto-441-5a7ae4ab11b8.json": [1, [2.42, 1.32, 2.14], ["Puente de glúteos con mancuerna"]], "piloto-444-61473f0f5332.json": [1, [1.69, 1.59, 3.18], ["Sujeción bilateral de mancuernas"]], "piloto-448-649899fbc1fe.json": [1, [1.58, 1.49, 2.56], ["Press de hombros sentado"]], "piloto-454-7b94587a5603.json": [1, [1.73, 1.67, 3.12], ["Push press con mancuernas"]], "piloto-449-8018088f253f.json": [1, [1.58, 1.49, 2.56], ["Press de hombros sentado · pausa de control"]], "piloto-453-8620cf4f4406.json": [1, [1.58, 1.49, 2.56], ["Press Z sentado en el suelo"]], "piloto-439-a4b2dc9c501a.json": [1, [-1.45, 1.39, 2.06], ["Flexión de bíceps con apoyo · pausa de control"]], "piloto-438-b050315eee46.json": [1, [-1.45, 1.39, 2.06], ["Flexión de bíceps con apoyo"]], "piloto-435-d2239948de48.json": [1, [1.79, 1.56, 2.76], ["Trote suave en el lugar"]], "piloto-450-d3319411e74d.json": [1, [1.58, 1.49, 2.56], ["Press de hombros sentado · retorno lento"]], "piloto-442-e7393ae95832.json": [1, [2.42, 1.32, 2.14], ["Puente de glúteos con mancuerna · pausa de control"]], "piloto-456-f09061875817.json": [1, [1.73, 1.67, 3.12], ["Peso muerto rumano a una pierna con mancuerna"]], "piloto-443-f34c0c3f48cc.json": [1, [2.42, 1.32, 2.14], ["Puente de glúteos con mancuerna · retorno lento"]]};
const oneShotDurations = {"zancada-caminando-ritmos-3712631e606d.json": {"Zancadas caminando": 8.133333333333333, "Zancadas caminando · con pausa de dos segundos": 12.133333333333333, "Zancadas caminando · con retorno de tres segundos": 10.866666666666667}, "sentadilla-paso-lateral-568a4fc666eb.json": {"Sentadilla y paso lateral · intervalos breves": 16.0}, "caminata-puntas-096377ebbf03.json": {"Caminata sobre puntas": 5.466666666666667}, "caminata-talones-170958dce45d.json": {"Caminata sobre talones": 5.466666666666667}, "piloto-360-4eb9fd100cf6.json": {"Paseo unilateral en rack frontal": 5.033333333333333}, "piloto-359-686e9d41c33f.json": {"Paseo de maleta unilateral": 5.033333333333333}, "piloto-358-f02d3c5aaf7d.json": {"Paseo con dos kettlebells en rack frontal": 5.033333333333333}, "piloto-388-0a93986a1ae5.json": {"Caminata de pasos cortos junto a pared": 15.5}, "piloto-390-1e65dd8917ce.json": {"Caminata de pasos cortos junto a pared · ritmo suave": 18.1}, "piloto-389-70532fcda920.json": {"Caminata de pasos cortos junto a pared · intervalos breves": 13.566666666666666}, "piloto-401-8193ed936244.json": {"Caminata continua en casa": 9.233333333333333}, "piloto-402-93cb4fea42a6.json": {"Caminata continua en casa · intervalos breves": 7.333333333333333}, "piloto-403-a26374126941.json": {"Caminata continua en casa · ritmo suave": 12.233333333333333}, "piloto-432-0e463ed84bea.json": {"Cruce carioca lateral en escalera": 6.133333333333334}, "piloto-418-11c43d605d8f.json": {"Salto corto hacia delante con aterrizaje estable": 4.566666666666666}, "piloto-420-2d15a521f1a8.json": {"Salto corto hacia delante con aterrizaje estable · retorno de tres segundos": 5.433333333333334}, "piloto-430-4470056572b3.json": {"Escalera de agilidad dentro-dentro-fuera-fuera": 7.866666666666666}, "piloto-419-630a9fc61ca0.json": {"Salto corto hacia delante con aterrizaje estable · pausa de dos segundos": 6.133333333333334}, "piloto-428-ca83fb277fe7.json": {"Caminata del granjero con mancuernas": 6.466666666666667}, "piloto-431-d8334df0bf89.json": {"Icky shuffle en escalera de agilidad": 8.166666666666666}, "piloto-445-24292990d789.json": {"Sujeción bilateral de mancuernas · intervalos breves": 10.4}, "piloto-446-3911723d72a5.json": {"Sujeción bilateral de mancuernas · ritmo suave": 6.4}, "piloto-457-4861a0e195f3.json": {"Paseo del camarero con carga elevada": 6.466666666666667}, "piloto-444-61473f0f5332.json": {"Sujeción bilateral de mancuernas": 7.266666666666667}};
const oneShotDuration = Object.hasOwn(oneShotDurations,filename) && Object.hasOwn(oneShotDurations[filename],clipName)
  ? oneShotDurations[filename][clipName] : null;
const oneShot=oneShotDuration!==null;
let cursor=0, ended=false, freshFiniteClock=false;
function setFiniteEnd(value){
  if(ended===value)return;
  ended=value;
  if(presented)document.title=ended?'monarca-ended':'monarca-ready';
}
const posePreset=Object.prototype.hasOwnProperty.call(exactPosePresets,filename) && exactPosePresets[filename][2].includes(clipName)?exactPosePresets[filename]:null;
const safeHash = /^[a-f0-9]{64}$/;
const startupAngle = q.getAll('angle');
const initialAngle = startupAngle.length === 1 && startupAngle[0].length === 1 && /^[0-3]$/.test(startupAngle[0]) ? Number(startupAngle[0]) : 0;
const config = {playing: false, speed: 1, angle: initialAngle, mirror: false};
let mixer, action, model, camera, controls, clip, origin, radius, presented;
let requestRender = ()=>{};
const stage = new THREE.Scene();
function valid(x,n){return Number.isSafeInteger(x)&&x>=0&&x<=n;}
async function fetchLocal(path, mode) {
  const x = await fetch(path,{credentials:'omit',redirect:'error'});
  if(!x.ok) throw new Error('No se encuentra la demostración');
  return await x[mode]();
}
function assemble(data, packs) {
  const json = new TextEncoder().encode(data.json);
  if (json.length%4!==0 || json.length>3000000 || !valid(data.bytes,20000000)) throw new Error('Modelo inválido');
  const all=new Uint8Array(28+json.length+data.bytes), view=new DataView(all.buffer), start=28+json.length;
  for(const [position,group,offset,bytes] of data.parts){
    if(!valid(group,1)||!valid(offset,packs[group].length)||!valid(bytes,packs[group].length-offset)||
       !valid(position,data.bytes)||bytes>data.bytes-position) throw new Error('Segmento inválido');
    all.set(packs[group].subarray(offset,offset+bytes), start+position);
  }
  view.setUint32(0,0x46546c67,true);view.setUint32(4,2,true);view.setUint32(8,all.length,true);
  view.setUint32(12,json.length,true);view.setUint32(16,0x4e4f534a,true);all.set(json,20);
  view.setUint32(start-8,data.bytes,true);view.setUint32(start-4,0x004e4942,true);
  return all.buffer;
}
function steer(angle) {
  if(!controls || !origin || !radius) return;
  if(handsCloseup && angle===0) {
    controls.target.set(0,.77,.20);
    const fit=Math.max(1,1.12*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(.13,.43,.95),fit);
    controls.update();
    return;
  }
  if(pelvisCloseup && angle===1) {
    controls.target.set(0,.22,-.03);
    const fit=Math.max(1,1.05*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(1,1.09,.90),fit);
    controls.update();
    return;
  }
  if((wristCloseup || wristDeviationCloseup) && angle===2) {
    controls.target.set(.235,wristDeviationCloseup?.805:.754,.15);
    const fit=Math.max(1,1.10*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(.77,.30,wristDeviationCloseup?.57:.68),fit);
    controls.update();
    return;
  }
  if(detailId==='new46-doorpec' && angle===3) {
    controls.target.set(.03,1.06,0);
    const fit=Math.max(1,1.07*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(-.68,.42,3.48),fit);
    controls.update();
    return;
  }
  if(detailId && detailId!=='new46-doorpec' && angle===2) {
    const plantar=detailId==='new46-bandplantar';
    controls.target.set(0,plantar?.38:.34,.65);
    const fit=Math.max(1,1.08*window.innerHeight/Math.max(1,window.innerWidth));
    camera.position.copy(controls.target).addScaledVector(new THREE.Vector3(plantar?.63:.08,plantar?.46:.46,plantar?1.15:1.94),fit);
    controls.update();
    return;
  }
  const vectors=[[.12,.22,1],[1,.19,.08],[.12,1,.16],[.10,.21,-1]];
  const a=posePreset?.[0]===angle?posePreset[1]:bridgeOblique && angle===1?(frogSupportOblique?[.60,.85,.72]:[.85,.34,.64]):lungeOblique && angle===1?[.78,.18,.76]:curtsyDiagonal && angle===0?[.43,.18,.91]:(vectors[angle]||vectors[0]);
  camera.position.copy(origin).addScaledVector(new THREE.Vector3(...a).normalize(),radius);
  controls.target.copy(origin);controls.update();
}
window.monarcaSetControls = next => {
  if(!next || typeof next!=='object')return;
  // A terminal pose never implicitly rewinds when external UI repeats Play.
  const wasPlaying=config.playing;
  if(typeof next.playing==='boolean') config.playing=next.playing && !(oneShot && ended);
  if(oneShot && config.playing && !wasPlaying)freshFiniteClock=true;
  if(Number.isFinite(next.speed))config.speed=Math.max(.1,Math.min(2,next.speed));
  if(typeof next.mirror==='boolean') config.mirror=next.mirror;
  if(Number.isInteger(next.angle) && next.angle>=0 && next.angle<=3 && next.angle!==config.angle){
    config.angle=next.angle;steer(config.angle);
  }
  if(model)model.scale.x=config.mirror?-1:1;
  if(action && Number.isFinite(next.progress)) {
    if(oneShot){
      const p=Math.max(0,Math.min(1,next.progress));
      if(!ended || next.progress===0){
        cursor=clip.duration*p;
        setFiniteEnd(p===1);
        if(p===0 && next.playing===true){config.playing=true;freshFiniteClock=true;}
        if(ended)config.playing=false;
        poseAt(cursor);
      }
    }else{
      action.time=Math.max(0,Math.min(1,next.progress))*(clip.duration-.0001);
      mixer.update(0);
    }
  }
  requestRender();
};
function poseAt(seconds) {
  action.enabled=true;
  action.paused=false;
  action.time=seconds;
  mixer.update(0);
}
async function initialize(){
  if(!safeFile.test(filename)||!clipName||clipName.length>240)throw new Error('Ficha inválida');
  const data = await fetchLocal('models/'+filename,'json');
  if(!Array.isArray(data.pack)||data.pack.length!==2||!data.pack.every(v=>safeHash.test(v)))throw new Error('Paquete inválido');
  const chunks=await Promise.all(data.pack.map(async key=>new Uint8Array(await fetchLocal('chunks/'+key+'.bin','arrayBuffer'))));
  const loader=new GLTFLoader();
  const gltf=await loader.parseAsync(assemble(data,chunks), new URL('./',location).href);
  clip=gltf.animations.find(a=>a.name===clipName);
  if(!clip)throw new Error('El clip no coincide');
  model=gltf.scene;stage.add(model);
  if(oneShot && Math.abs(clip.duration-oneShotDuration)>.035)throw new Error('La duración del movimiento finito no coincide');
  mixer=new THREE.AnimationMixer(model);
  action=mixer.clipAction(clip).setLoop(oneShot?THREE.LoopOnce:THREE.LoopRepeat,oneShot?1:Infinity);
  action.clampWhenFinished=oneShot;
  action.play();
  const renderer=new THREE.WebGLRenderer({alpha:false,antialias:false,powerPreference:'low-power'});
  renderer.setPixelRatio(Math.min(devicePixelRatio,1.15));
  renderer.setClearColor(0x171e29);renderer.toneMapping=THREE.ACESFilmicToneMapping;renderer.toneMappingExposure=1.22;
  document.body.append(renderer.domElement);
  renderer.domElement.addEventListener('webglcontextlost',()=>{document.title='monarca-error';presented=false;});
  camera=new THREE.PerspectiveCamera(43,1,.025,45);
  controls=new OrbitControls(camera,renderer.domElement);controls.enableDamping=!oneShot; // Retain the exact manual orbit during finite rewinds.controls.enablePan=false;
  stage.add(new THREE.HemisphereLight(0xddeaff,0x526279,2.2));
  const light=new THREE.DirectionalLight(0xffeee2,2.15);light.position.set(2,4,3);stage.add(light);
  const rl=new THREE.DirectionalLight(0x8cb9ee,1.25);rl.position.set(-3,1.9,-2);stage.add(rl);
  const floor=new THREE.GridHelper(8,24,0x506579,0x354350);floor.position.y=-.006;stage.add(floor);
  const bounds=new THREE.Box3();
  const exactHighReach = filename==='press-hombros-repeticion-y-media-00c8fba14cc2.json' && clipName==='Press de hombros de una repetición y media';
  // Include both top positions when fitting this exact clip. At half height the
  // dumbbells are lower than the fit sample used by the usual neutral view.
  const exactChairSquat = filename==='sentadilla-a-silla-5a71fdfef371.json' && posePreset!==null;
  const fitPhases = oneShot?[0,.16,.33,.5,.66,.83,1]:exactHighReach?[0,.314,.44,.707]:exactChairSquat?[0,.38,.50,.60]:[0,.44];
  for(const fraction of fitPhases){
    action.time=clip.duration*fraction;mixer.update(0);
    model.updateMatrixWorld(true);bounds.union(new THREE.Box3().setFromObject(model,oneShot));
  }
  if(bounds.isEmpty())throw new Error('Modelo sin malla');
  action.time=0;mixer.update(0);
  model.scale.x=config.mirror?-1:1;
  origin=bounds.getCenter(new THREE.Vector3());
  const size=bounds.getSize(new THREE.Vector3());
  radius=Math.max(size.y*1.80,size.x*1.78,size.z*1.60,2.15);
  if (exactChairSquat) { radius *= 1.20; origin.y += .06; } // Keep head, chair and both shoes within the first view.
  if (oneShot) radius *= 1.13;
  if (exactHighReach) radius *= 1.09; // Preserve a margin over the dumbbells at full reach.
  controls.minDistance=(handsCloseup || pelvisCloseup || wristCloseup || wristDeviationCloseup || detailId)?.38:radius*.42;controls.maxDistance=radius*3.0;steer(config.angle);
  let frame=0,last=0,dirty=true;
  requestRender=()=>{
    dirty=true;
    if(presented&&!frame)frame=requestAnimationFrame(render);
  };
  function render(now){
    frame=0;
    if(!presented)return;
    if(!dirty&&now-last<32){
      if(config.playing)frame=requestAnimationFrame(render);
      return;
    }
    const dt=last?Math.min(.10,(now-last)/1000):0;
    last=now; dirty=false;
    if(config.playing){
      if(oneShot){
        cursor=Math.min(clip.duration,cursor+(freshFiniteClock?0:dt)*config.speed);
        freshFiniteClock=false;
        poseAt(cursor);
        if(cursor===clip.duration){setFiniteEnd(true);config.playing=false;}
      }else mixer.update(dt*config.speed);
    }
    controls.update();
    renderer.render(stage,camera);
    if(config.playing&&!frame)frame=requestAnimationFrame(render);
  }
  const resize=()=>{
    const w=document.documentElement.clientWidth,h=document.documentElement.clientHeight;
    if(w&&h){camera.aspect=w/h;camera.updateProjectionMatrix();renderer.setSize(w,h,false);requestRender();}
  };
  controls.addEventListener('change',requestRender);
  window.addEventListener('resize',resize);
  resize();
  presented=true;render(performance.now());document.title=ended?'monarca-ended':'monarca-ready';

}
initialize().catch(e => { console.error('Monarca3D: '+String(e)); document.title='monarca-error'; });
