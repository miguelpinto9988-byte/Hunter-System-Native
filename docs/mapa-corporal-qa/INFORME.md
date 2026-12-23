# Hunter System / Monarch Eclipse — entrega de revisión del mapa corporal 3D

**Fecha:** 23/12/2026, 15:38 Perú. **Rama de trabajo:** `feature/mapa-corporal-3d-restricciones`. No fusionar a `main` ni publicar APK por este encargo. El usuario quiere continuar las correcciones con otro modelo de IA. No modificar motores de progresión ni catálogo sin revisar los requisitos que indique. El GLB aprobado y los puntos/condiciones se conservan.

## 1. Estado de la interfaz y marco de ventanas

- El mapa conserva el holograma azul de retícula cuadrangular y múltiples marcas rojas adheridas a superficie. Cada marca tiene región anatómica, condición (molestia leve, dolor moderado/intenso, fractura u otra condición) y lesión reciente independiente.
- Se retiraron los botones Frente, Espalda, Perfil, Girar, +, −, Mover y Centrar. Arrastrar gira, pellizcar acerca/aleja y dos dedos desplazan; tocar selecciona. No volver a agregar dicha botonera.
- La superficie cambia según el tema de Hunter; ficha y lista son Compose nativas. Mantener los tres interruptores generales: sin saltos ni impactos, sin carga externa y solo sentado.
- **El usuario observó que la maqueta enviada no parece reproducir exactamente el marco de la última APK.** No tomar la maqueta gráfica como prueba del marco. Comparar capturas de la ventana REAL del mapa y ficha contra ventanas de la última versión de la aplicación, en los temas claro y oscuro, incluyendo esquinas, contorno fijo doble, luz, cometas animados, recorte y márgenes. Usar el mismo componente y estilo, no un borde aproximado. Los archivos `HunterMissionWindow.kt` y `HunterWindowComets.kt` son byte a byte iguales a los de main al momento de la revisión (blobs 607a3222184b7aaa94a8860a3d6c6c1ac2f78f58 y 2a7e4f5bdf15b44b63ac4524d4e25500dc733bfa). `Profile.kt` y `BodyMapProfileViewer.kt` llaman a `hunterSystemWindowFrame()`; verificar visualmente su render, no deducirlo solo del código.

### QA de Android
- [51424390286](https://github.com/miguelpinto9988-byte/Hunter-System-Native/actions/runs/51424390286): navegador/unitarias pasan; Android abrió el diálogo pero WebView no señaló primera imagen. Se observó carga de origen virtual, reintento con activo local y timeout, sin error JS registrado. No se confirmó la causa raíz.
- [51426408119](https://github.com/miguelpinto9988-byte/Hunter-System-Native/actions/runs/51426408119), commit d16c06c68a0ff68ccf9dc0aaf15e35a58c4f0cbf: 19 comprobaciones Chromium aprobadas, 9/9 pruebas unitarias y compilación correctas. Se separaron HTML/JS nativos con origen local permitido, red bloqueada y render explícito al terminar layout; la prueba Android falló antes del visor: `Missing Compose control: Abrir mapa corporal 3D` (ProfileOnDeviceTest.kt:176). No confirma ni invalida la corrección del WebView.
- [51432734010](https://github.com/miguelpinto9988-byte/Hunter-System-Native/actions/runs/51432734010), commit 84933025173715b9bc1ae83ed792b525fb02da55: prueba robustecida para pulsar la entrada una vez visible y no parcialmente tapada por el pie fijo, con captura de diagnóstico. En curso al entregar. Es una corrección de prueba, no de motor ni de modelo. Revisar los logs y capturas reales, no imágenes de maqueta. No afirmar que Android funciona hasta conseguir prueba de apertura, gestos, guardado y reapertura.

## 2. Reproducción solicitada: generador básico, tren superior, 20 minutos

Se ejecutó `Planner.generateRoutineOptions` (punto de entrada de Biblioteca de rutinas, no una lista inventada de ejercicios), con perfil sintético adulto de 28 años, objetivo bienestar general, nivel básico, intensidad baja, descanso 30 s, sin historial, categoría upper, selección automática de cantidad, fecha 2026-12-23, recursos declarados según modo y sin marcas previas. Se usó el código del branch y catálogo del checkout de compilación local; faltaba el banco opcional de textos de evidencia de ranking en esta copia (puede cambiar el orden/ejercicios concretos del caso sin marcas). Los filtros de seguridad y dosificación se ejecutaron sin modificar los motores. Repetir en checkout completo con el banco de evidencia y material real para corroborar. Los datos son sintéticos, no recomendaciones médicas.

| Zona/condición | Candidatos elegibles nivel básico sin conexión | Candidatos gimnasio | Propuestas 20 min (sin conexión / gym) |
|---|---:|---:|---:|
| Sin marcas | 11 | 16 | 6 / 6 |
| Rodilla izquierda, molestia leve | 2 | 6 | 0 / 0 |
| Muñeca izquierda, molestia leve | 0 | 0 | 0 / 0 |
| Hombro izquierdo, molestia leve | 0 | 0 | 0 / 0 |
| Lumbar, dolor moderado | 1 | 0 | 0 / 0 |
| Rodilla y muñeca, molestia leve | 0 | 0 | 0 / 0 |
| Muñeca, fractura | 0 | 0 | 0 / 0 (bloqueo) |
| Hombro, lesión reciente | 0 | 0 | 0 / 0 (bloqueo) |

Incluso en 10 y 15 minutos, todas las configuraciones con marcas devolvieron cero propuestas. Se probaron 8 casos × 2 modos × 3 duraciones (48 combinaciones). Guardamos los resultados y el probe reproducible junto con este informe. No se modificó el generador.

**Ejemplo de salida real sin marcas, sin conexión:** 19:14, 6 ejercicios, cada uno 2 series: elevación corta de hombros sentado 14 rep., flexión en pared 14, juntar omóplatos sentado 14, flexión de manos próximas con rodillas apoyadas 12, rotación interna supina con hombro separado 6, flexión con rodillas y descenso controlado 14. La guía añade complementos y descansos; la duración del coordinador coincide con los pasos renderizados. En gimnasio: 18:52, 7 ejercicios de 2×12, press banca barra, pec deck, jalón ancho, apertura poleas, apertura posterior pec deck, remo con apoyo pecho y press sentado máquina. En las doce ofertas de 20 min sin marcas se verificó que no había IDs que el propio Rules considerara incompatibles (no equivale a validación clínica).

### Causa del comportamiento observado

1. `BodyMapRestrictions.reason` agrupa muchas zonas anatómicas en familias amplias y usa etiquetas gruesas del catálogo. Para HAND y SHOULDER, `upper` descarta todos los grupos superiores (no solo la estructura afectada). La selección localizada de muñeca/hombro leves acaba agotando todo el conjunto upper. No es suficiente cambiar el tiempo.
2. Rodilla leve: la puerta de `Rules.gate` permite un modo reducido, pero el filtro general de riesgo `clinicalReasons` también excluye variantes, movimientos complejos y posturas globalmente. Solo quedan 2 movimientos sin conexión: juntar omóplatos sentado y elevación corta hombros sentado, 1×6 cada uno. Gimnasio: 6 candidatos (curl predicador máquina, elevación lateral máquina, press hombros máquina, apertura de pecho en poleas de pie, pec deck, press pecho sentado), 1×5; estos son candidatos según el código, no ejercicios médicamente aprobados. Lumbar deja solo elevación corta hombros sentado, 1×6. El generador exige el rango temporal y no amplía volumen en modo conservador; por eso no alcanza ni diez minutos, aunque haya candidatos.
3. Las condiciones declaradas de fractura, dolor intenso, lesión reciente, otra condición, punto incompleto o dolor en regiones de alto riesgo bloquean la generación automática. No relajar estos bloqueos ni inventar diagnósticos o autorización médica.
4. Localización conserva lateralidad, anterior/posterior y coordenadas en perfil, pero la metadata de movimiento no tiene cobertura anatómica precisa; no afirmar que distinguir la coordenada implica distinguir funcionalmente todos los movimientos.

### Próximos pasos sugeridos (pendientes de decisión del usuario)

- Diseñar una matriz validada por región anatómica × condición × acciones biomecánicas (movilidad, carga, impacto, apoyo, compresión, agarre, articulación y lateralidad); integrar en el filtro común de misiones y los generadores de biblioteca/sin conexión/gimnasio. Primero auditar calidad y cobertura real de metadatos. No permitir por defecto un ejercicio con etiquetas faltantes ni usar reglas médicas inventadas; revisar profesionalmente exclusiones antes de publicación.
- Para una molestia leve aislada, probar si hay movimientos de grupos realmente alejados sin participación de la región y mantener dosis conservadora. Cuando no se pueda completar el tiempo solicitado, considerar mostrar claramente una propuesta compatible de menor duración (con duración real) o indicar que no hay suficientes movimientos, sin forzar series/repeticiones, sin añadir trabajo de relleno ni disfrazar la sesión como 20 minutos. Es una propuesta; el comportamiento no está implementado.
- Validar candidatos y guía completa, incluidas movilidad/calentamiento/enfriamiento, tanto sin conexión como gimnasio, todos los niveles y las tres categorías temporizadas. Mantener máximo 10 ejercicios y variantes distintas por ID, excepto limitaciones conservadoras justificadas. Repetir 20 min básico upper con todas las condiciones y combinaciones de puntos; probar además persistencia/edición y perfil anterior.
- No fusionar hasta que el usuario indique que está conforme. No se publicó APK en esta revisión.

## 3. Material de reproducción

`GeneratorProbeTest.kt.txt`: probe temporal (no forma parte de producción) ejecutado en el checkout Kotlin de compilación. Revisar el lector de binarios del banco de evidencia antes de repetir con el repositorio completo. `resultados-resumen.json`: resultados de las 48 combinaciones, conteos de candidatos, primera propuesta nominal y motivos de bloqueo; las demás ofertas se pueden reproducir ejecutando el probe. No contiene perfil real.

## 4. Segunda revisión: el usuario solicitó corregir generadores y misiones sin limitar el tiempo elegido

Se preservan las opciones de duración 10–60 minutos, categoría y nivel explícitos. Ninguna sesión recibe volumen, descanso o peso extra artificialmente para llenar el tiempo. La salida identifica el tiempo real alcanzado, conservando como objetivo el tiempo elegido. Si no existe una alternativa que cumpla toda la duración y hay ejercicios compatibles, se muestra la alternativa alcanzable, con advertencia explícita. Si no existe ningún movimiento compatible, se informa, sin sustituir automáticamente la categoría ni quitar restricciones. No se fusionó a main.

Separación de selección y dosis:
- El filtro compartido continúa aplicando las condiciones por punto del perfil y los tres interruptores, bloqueos de revisión y seguridad. Las molestias leves localizadas, únicamente en adultos sin otros indicadores de riesgo, pueden usar la dosis inicial ya prevista en el catálogo para ejercicios compatibles y de baja demanda, sin progresión técnica ni incremento automático de carga. Dolor moderado, historial reciente de esfuerzo alto, lesión reciente u otros indicadores conservan la reducción o el bloqueo previo.
- Excepciones anatómicas acotadas a IDs y metadatos de movimientos existentes y descritos: hombros/omóplatos sentado con brazos relajados para restricciones de mano/muñeca/antebrazo/codo; tobillo sentado sin carga y sin flexión repetida de rodilla para molestia leve de rodilla; desplazamientos supinos de talón sin apoyo de mano para molestia leve localizada de muñeca/antebrazo. No se generalizan a movimientos no revisados, no se cambian IDs ni categorías ni se elimina el etiquetado. La comprobación de compatibilidad siempre se hace sobre el perfil original, nunca el perfil de referencia para leer la dosis.
- Se mantiene la selección de ejercicios por ID y el máximo de 10; no se altera el motor general de progresión. Con puntos activos, el plan diario no selecciona un escalón técnico superior al nivel actual.
- Biblioteca, plan diario de rutinas, misiones y ruta legacy reciben la misma información. Se actualiza la clave de planificación solo para perfiles con mapa para que un plan previamente vacío se regenere, conservando registros terminados o en curso.
- El emulador 51432734010 confirmó causa del fallo anterior: el JS local estaba cargado y el puente nativo disponible, pero el canvas tenía ancho 272 y altura CSS **0**, por lo que nunca se dibujaba. Se vincula el tamaño de la superficie medida por Android al CSS del lienzo. La comprobación en Chromium simula explícitamente altura inicial cero; queda por verificar en emulador Android.

La revisión no constituye diagnóstico médico ni validación clínica de todas las regiones posibles. Criterios generales de prudencia, consulta por lesiones y evitar actividad que empeora síntomas: Newcastle Hospitals NHS, https://www.newcastle-hospitals.nhs.uk/services/newcastle-occupational-health-service/information-for-staff/physiotherapy/self-help-leaflets/exercise-and-your-health-a-guide-to-getting-started/ . La matriz anatómica completa sigue necesitando revisión profesional antes de una publicación.

Resultados locales de ejemplo, con objetivo 20 min básico superior y perfil sintético del apartado 2 (sin banco opcional de evidencia en la copia local):
- Rodilla leve, peso corporal: dos movimientos elegibles, 5:14 de guía.
- Rodilla leve, gimnasio declarado: seis movimientos elegibles, 15:26.
- Rodilla leve, mancuernas declaradas: cuatro movimientos elegibles, 11:08.
- Misiones y rutinas de calendario: generan movimientos elegibles con rodilla, muñeca y lumbar leves. Condiciones graves siguen bloqueadas.
- El límite de tiempo elegido no cambia: se comprueban 20/30/45/60 y tiempo de guía real. No se afirma que todas las zonas y combinaciones permitan llenar todos los minutos. Si no hay más movimientos apropiados del nivel elegido en el catálogo, la app no inventará ejercicios ni forzará dosis.

Pruebas reproducibles: BodyMapGeneratorIntegrationTest + BodyMapRestrictionsTest en JVM, ProfileFiltersOnDeviceTest para guardar el perfil sintético y regenerar. Ejecutar también las regresiones completas de planificación y recuperar evidencia Android; no publicar la APK sin autorización del usuario.

## 5. Contraste para publicación 43.12.142 (274)

El usuario autorizó la integración a main y publicación oficial de V43.12.142, partiendo de main 43.12.141 (46cc821ddcbad7e3bb5b7e05936d0319c02dcc31). No reemplazar Releases anteriores. La última Release antes de esta publicación era .140.

- El interruptor original "Filtros opcionales" (ACTIVOS / PAUSADOS) conserva su diseño, estado y dos preferencias originales de main. Pausar preferencias no elimina ni desactiva las restricciones clínicas, las zonas ni condiciones del mapa. No se migra una preferencia opcional a una restricción permanente; se preservan las restricciones permanentes ya guardadas. Un cambio de preferencias vuelve a planificar solo el trabajo no iniciado.
- El mapa 3D abrió y renderizó realmente en Android en el run 51437335720; el registro de bootstrap mostró 272×235 y título hunter-body-map-ready, tanto en primera apertura como al reabrir. Se confirmó selección, ficha y restauración; el test restante de regreso al perfil falló localizando un encabezado fuera del área desplazada. El marco y los cometas se renderizaron con el componente nativo real.
- El contraste ampliado local evaluó 23 regiones representativas × 5 categorías × 2 modos = 230 casos. Se obtuvieron propuestas en 76, de las que 18 alcanzaron 18–20 minutos, y no se detectó ninguna propuesta que violara las reglas evaluadas; las otras 154 no tenían combinación aceptable. No se promete completar todos los tiempos ni generar si no hay candidatos compatibles.
- La suite de .141 había bloqueado el release (run 51327978622): dos fallos de fase de enfriamiento porque los IDs ligeros se retiraron, una expectativa de unidades desactualizada por los cuatro IDs de dedos retirados, y seis fallos de captura de framebuffer al terminar reproducción finita (título monarca-ended pero RAF sin callback). En esta versión se restablece el enfriamiento con una recuperación suave existente, comprobando restricciones y evitando IDs retirados; se corrige únicamente la expectativa de cantidades aprobadas de unidades; y se verifica la reproducción finita con la imagen real del compositor Android. Los intentos con readPixels sincrónico causaron bloqueos del renderizador en el emulador, por lo que se conserva el visor de producción original byte por byte; no se modifica geometría, esqueleto, animaciones, cámaras ni duraciones. La prueba toma capturas de la región visible del WebView, valida fondo y píxeles del modelo, y contrasta inicio, fin, reposo, rotación y repetición.
- Se ejecuta comparación unitaria de las dos revisiones, pruebas de perfil/interruptor/mapa Android y reproducción finita. La publicación de .142 exige además las verificaciones antiguas de firma, APK completa y las seis particiones de demostraciones y pruebas de Release. No se desactivan ni se omiten pruebas para publicar.

### Contraste de regresiones en CI, primera ejecución completa

Run 51440040579: base .141, 401 aprobadas / 404; candidata .142, 421 aprobadas / 422. Se resolvieron los tres fallos previos. El único fallo nuevo fue `NativeStoreTest.changedRestrictionsBlockMarkingAnIncompatibleManualMission`: la regeneración añadida por cambios de restricciones reemplazaba una rutina escogida manualmente, en lugar de conservarla e impedir el registro incompatible. Se restringe esa nueva regeneración a planes automáticos no bloqueados, dejando intacta la conducta anterior para cambios de planificación explícitos. Se añade una prueba equivalente con punto anatómico. La compatibilidad se sigue comprobando al registrar, y no se otorga progreso.

### Comprobación de la imagen realmente mostrada

Run 51446119893: las siete capturas de Android del visor de .141 (mismos hashes de JavaScript) quedaron con el fondo HTML `#171e29` y sin ningún píxel del modelo, aun cuando WebGL informó que había dibujado el primer fotograma y el título decía listo. Por tanto, la comprobación de imagen real detecta un fallo previo que no debe ocultarse cambiando el umbral. Se prueba conservar el framebuffer de WebGL para que Android WebView mantenga la imagen cuando se pausa o termina la reproducción. No se modifica el modelo, la cámara, el ritmo ni los movimientos. El resultado visual se debe comprobar en Android antes de publicar.
