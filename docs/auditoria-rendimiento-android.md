# Hunter System · Auditoría de pantallas y rendimiento

**14 de diciembre de 2026.** Inventario extraído de la navegación, el anfitrión de ventanas y los módulos visibles de `main`. Las correcciones y pruebas se mantienen en QA; no se publica ni se distribuye una APK de prueba. Un aprobado anterior no certifica otras rutas, más tamaños de pantalla ni el teléfono de Miky.

## Cómo se califica
- **Verificado:** el recorrido concreto terminó en un emulador. **Pendiente:** todavía no se ha verificado ese recorrido completo. **Fallo reportado:** observado en el teléfono, aunque aún no se reproduzca en el emulador.
- Medir desde el toque hasta que aparezca el contenido y responda a una acción; registrar arranques fríos y reaperturas por separado. Para animaciones, grabar por separado claro/oscuro y móvil/tablet; comprobar orientación, marcos y fluidez durante la interacción.
- Metas iniciales internas, no resultados: panel utilizable en **≤5 s en frío** y **≤2 s al reabrir**, pantallas ligeras **≤1 s**, guías y fichas **≤2 s**, generación habitual **≤5 s** con opción de cancelar búsquedas más largas. Ajustar las metas con mediciones de un teléfono representativo y registrar varias ejecuciones; no comparar directamente cifras de emulador y teléfono.

## Comprobaciones de rendimiento que faltan en varias pantallas
- **Imágenes y memoria:** medir tiempo de decodificación y pico de memoria en arranque, Panel, retratos, catálogo y ficha; comparar caché fría/caliente sin cambiar resolución, tamaño de decodificación, compresión, formato, calidad ni archivos de imagen.
- **Fluidez y trabajo en pantalla:** medir fotogramas lentos durante scroll, apertura/cierre de ventanas, cambio de tema y cometas. Separar carga de imagen o animación de cálculos de catálogo, sesión y plan. Registrar pausas al pulsar y fugas tras repetir recorridos.
- **Almacenamiento después de instalar:** medir por separado APK instalada, datos persistentes, caché regenerable y RAM. No imponer un límite artificial al progreso guardado ni tratarlo como caché descartable. Permitir que el almacenamiento crezca según los registros reales. Limpiar solo temporales regenerables bajo presión de espacio y comprobar que el historial, las sesiones y las gráficas sobrevivan a borrar caché, reabrir y reiniciar. Probar poco espacio sin perder registros.
- **Persistencia y recursos:** medir varias reaperturas, segundo plano y regreso, sin conexión, con historial amplio y un dispositivo de memoria limitada. Probar actualización sobre datos guardados, copia y restauración o fallo sin descartar datos.
- **Cobertura y comparación:** registrar emulador y teléfono por separado, con vertical/horizontal, claro/oscuro y varias ejecuciones; usar el mismo escenario antes y después de cada optimización. Una prueba que solo comprueba que la pantalla abre no acredita su fluidez.

## Método de medición para Kotlin y Compose
1. Medir por separado primer dibujo, pantalla lista para responder y elementos secundarios completos. Para Panel, incluir cabecera e imágenes, tarjeta de entrenamiento, resumen de progreso, gráfica semanal y accesos; usar tiempos y conteos de ejecución por bloque, no solo un cronómetro global. Repetir con historial corto y largo y tras abrir/cerrar sin cambiar datos, luego cambiar solo un dato y comprobar que se actualiza la parte correcta.
2. Usar [Macrobenchmark y métricas de arranque y fotogramas](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-metrics) y trazas de Compose para detectar cálculo repetido, trabajo paralelo duplicado y bloqueos de interfaz. Medir en compilación representativa; marcar al emulador como control, no como sustituto de medir en teléfono.
3. Aplicar [buenas prácticas de rendimiento de Compose](https://developer.android.com/develop/ui/compose/performance/bestpractices) a los cuellos de botella observados y [coroutines de Kotlin en Android](https://developer.android.com/kotlin/coroutines/coroutines-best-practices) para sacar trabajo pesado de la interfaz sin accesos concurrentes no controlados a datos mutables.
4. Primer candidato localizado por lectura de código, no medido todavía: `HomeScreen` lee `store.stats()` además del cálculo resumido de `MonarchHomeProgressStrip`. Contar ejecuciones y medir las dos lecturas antes de decidir si conviene compartir un resumen o conservar dos resultados con invalidaciones separadas. Confirmar cambio de día y actualización después de registrar una sesión.

## Optimizaciones priorizadas pendientes de medición
1. **Carga diferida:** en arranque separar catálogo imprescindible, estado guardado y recuperación de sesión de tareas que pueden esperar (días siguientes y áreas no visibles). No disparar un segundo cálculo al abrir Panel o volver a primer plano. Validar mismo día, lunes con ciclo nuevo, sin conexión y con sesión en curso. [Inicialización diferida en Android](https://developer.android.com/topic/libraries/app-startup).
2. **Resumen compartido y actualizado:** medir recorridos de historial y trabajo por redibujado; reutilizar cálculos iguales solo mientras no cambien los datos o la fecha. Una misma solicitud de generación no debería arrancar otra búsqueda mientras está activa; comprobar cancelación y botón repetido.
3. **Animaciones y marcos:** medir memoria de las imágenes solo como diagnóstico, sin cambiar cómo se cargan ni su calidad, tamaño, formato o resolución. Con trazas de fotogramas, verificar si solo se redibuja el borde animado o también contenido que no cambia; conservar aspecto y brillo aprobados. [Optimización de imágenes de Compose](https://developer.android.com/develop/ui/compose/graphics/images/optimization).
4. **Perfil de referencia:** probar Baseline Profile en compilación representativa con inicio, Panel y navegación común; medir con y sin perfil. Evaluar Startup Profile/R8 después de medir el arranque y validar los recorridos existentes. No atribuirle mejoras del algoritmo ni asegurar una cifra de antemano. [Perfiles de referencia de Android](https://developer.android.com/topic/performance/baselineprofiles/overview).

### Hallazgos de código, aún sin medición
- La imagen local del arranque se decodifica en segundo plano; medir su lectura, decodificación y primer dibujo por separado del catálogo y la preparación de la semana. Panel ya usa caché de imágenes; el avatar personalizado convierte a bitmap en el hilo de interfaz, un candidato a medir con un perfil de prueba. No cambiar archivos, formato, dimensiones ni calidad de imágenes.
- La fase de cometas se lee en la etapa de dibujo, no durante la composición. Queda medir el trabajo de dibujo y los fotogramas al abrir y mantener la misma ventana, sin cambiar su aspecto.
- Se añadieron marcas de traza para el resumen y la gráfica semanal del Panel. La primera traza arrancó en la ruta guardada de Misiones: no hubo marcas del Panel. La instantánea de esa ejecución registró 181.057 KiB PSS del proceso completo; no es memoria del Panel ni de las imágenes. Se ajustó la prueba para tocar Panel antes de cerrar la traza. Todavía no hay cifras ni un conteo del Panel.

## Inventario y pruebas
| Apartado | Qué se comprueba | Estado inicial / evidencia |
|---|---|---|
| Arranque sin perfil | Desde proceso sin catálogo cargado hasta el primer paso utilizable; animación y vuelta desde segundo plano | 3,5–4,4 s hasta el primer paso, tres ejecuciones de emulador |
| Arranque con perfil | Leer datos, preparar plan, restaurar ventana y temporizador; medir cada fase | Fallo reportado: abrió tras ~2–3 min. Emulador, perfil guardado con primera sesión registrada el día anterior y semana sin caché: 4,7 s hasta Misiones; 2,3 s preparar la semana y 1,3 s catálogo/datos. Se conservó la sesión. Sin historial: 3,7 s en otra ejecución. Simulando perfil del domingo y sin ciclo del lunes: 5,2 s; se crearon siete días y se conservó la sesión anterior. Misma ejecución del proceso con repositorio reiniciado, no un arranque de proceso en frío. Arranque con proceso detenido y perfil guardado: Android midió 5,286 s en el lanzamiento y la primera captura de la interfaz mostró navegación a los 9,098 s (incluye el tiempo de captura). En esa medición la semana ya estaba creada. No se reprodujo la demora del teléfono |
| Recuperación local | Estado inválido, reintentar y preservar el archivo original | Pendiente en copia aislada |
| Perfil, pasos 1–4 | Crear, teclado, filtros de salud, equipo, objetivo/tiempo, guardar y reabrir | Recorrido de perfil pasó en Android; faltan tiempos y tamaños |
| Apariencia y tarjeta | Tema claro/oscuro, avatares, fondos, rangos y cambio de orientación | Tema verificado en prueba de perfil; resto pendiente |
| Panel | Entrenamiento de hoy, estado real, tarjetas, scroll y accesos | Navegación probada como parte de otros flujos; falta tiempo propio |
| Objetivos / Mis metas | Abrir lista, crear, editar, registrar y eliminar una meta de prueba | En el emulador, 0,17 s desde la navegación interna hasta la vista y se abrió el editor. Crear, editar, marcar y eliminar verificados con una meta de prueba en Android. |
| Progreso | Estadísticas, gráficas por periodos, historial y registro sin duplicados | En emulador: 0,80 s desde la navegación interna y la gráfica de sesiones cambió en 0,81 s. Faltan otros períodos y navegación desde el panel |
| Misiones | Desafíos diarios, rutinas completas, cambiar entre secciones | Ruta abre en emulador; falta medir cambios de sección |
| Misión del día | Abrir, cerrar, reanudar tras salir y no reaparecer tras cerrar | Verificado en emulador |
| Calendario de Misiones | Abrir Revisar otras fechas, retroceder mes, abrir fecha vacía, regresar | Verificado en la tanda que midió el arranque |
| Historial y revisión semanal | Fecha con registro, fecha vacía, resumen, conservar decisión | Fecha vacía verificada; falta recorrido con historial realista y revisión |
| Sesión paso a paso | Abrir, registrar una serie, descanso, interrumpir y volver del fondo | Restauración de serie/descanso verificadas; falta medir cada acción |
| Registro, editor de series y carga | Abrir registro, editar serie/peso y distinguir registrar de saltar | Registro de reanudación probado; flujos de edición pendientes |
| Encuesta, molestias y progresión | Encuesta única, guardar dificultad, detener por molestias, ajuste en siguiente sesión | Pendiente como recorrido completo |
| Misiones Monarca y desafío | Ventanas del desafío/ejercicio, temporizador, bloqueo y restauración | Pendiente |
| Centro de Rutinas | Abrir desde navegación, volver, ir a Biblioteca y a Gimnasio | Ambas entradas verificadas |
| Biblioteca Hunter · Buscar | Escribir, filtrar y conservar estado entre Generar y Buscar | Verificado; tiempos de búsqueda pendientes |
| Biblioteca Hunter · Generar | Avanzado, superior, 20 min sin equipo: abrir guía, regenerar y cambiar a 15 min Intermedio | Verificado en dos ejecuciones de emulador. Última: 6,161 s primera (6 rutinas), 2,800 s al regenerar con variedad y 2,169 s al cambiar a 15 min Intermedio; equipo y rango comprobados. Recorrido en ventana de 480 × 920 |
| Modo Gimnasio | Buscar, generar con equipo declarado, cambiar grupo y abrir guía | Android: entrada 3,2 s incluyendo navegación; superior básico de 20 min, 6 rutinas de 5 ejercicios en 5,7 s; guía y equipo validados |
| Perfil · Rutina coordinada | Abrir rutina programada y contrastar tiempo, nivel y equipo | Motor con catálogo evaluado; medición de pantalla pendiente |
| Secuencia, asignación y editor | Abrir guía, asignar rutina, editar, guardar, volver y reabrir | Guía de Biblioteca verificada; asignación y edición pendientes |
| Cardio y movilidad | Complementos en guía, módulo independiente, contador y pausa | Sin equipo incluido para complementos de Biblioteca probado; otros recorridos pendientes |
| Ejercicios | Catálogo, categorías, buscador y ficha original/histórica | Pantalla abierta en 0,16–0,27 s en dos ejecuciones; búsqueda y ficha de Flexión en pared verificadas |
| Demostraciones 3D | Abrir sin internet, controles, repetición, espejo, orientación y vuelta | La ficha de Flexión en pared abrió y su demostración 3D quedó lista en 4,6 s; quedan otras fichas, controles y orientación |
| Academia, guías, cuerpo y fuentes | Abrir cada sección, cambiar ficha y regresar | Pendiente |
| Contenido del creador | Abrir detalle, actualización con y sin conexión y fallback | Pendiente |
| Asistente local | Abrir y cerrar desde panel, misión y rutina sin interceptar botones | Pendiente |
| Recordatorios | Abrir, permitir o denegar avisos, programar y abrir desde notificación | Restauración conserva avisos válidos y cancela los quitados; faltan permisos y apertura |
| Copia y restauración | Exportar, validar, cancelar y restaurar solo en datos de prueba | Android: rechazar inválida, cancelar y restaurar pasaron con archivo de prueba. Falta el selector de archivos y exportar por interfaz |
| Avisos y marcos | Cometas y esquinas en claro/oscuro, subida de rango, proporciones verticales y horizontales | Las comprobaciones de geometría y brillo de las cuatro esquinas pasaron en claro/oscuro, móvil/tablet y ambas orientaciones. Pendientes grabación y fluidez real, y subida de rango |
 
## Incidencias y orden de corrección
1. **Arranque (bloqueante para usar la app).** En `main`, la pantalla inicial espera la carga local y la preparación semanal antes de dejar entrar. Se añadió medición por etapa y una prueba que no precarga el catálogo. No se ha aislado aún el punto que consumió 2–3 minutos en el teléfono.
2. **Bloqueo al abrir calendario.** Se quitó el cálculo repetido de misiones por fecha en la rama QA. El recorrido volvió a pasar en el emulador. No está instalado ni verificado en el teléfono.
3. **Biblioteca que se queda generando.** Optimización verificada para la configuración reportada. No repetir la matriz completa a menos que un cambio toque el motor; comprobar cancelar/reintentar y el recorrido de Gimnasio.
4. **Veinte configuraciones sin propuesta.** Cuatro diagnósticos con cota de tiempo bajo los filtros y dosis actuales: Gimnasio central básico de 20 y 60 min (1 candidato técnico; cotas 6:22 y 7:42); Biblioteca central básico de 45 min (37:11) y superior básico de 60 min (41:01). Son casos que no alcanzan el tiempo, no cierres. Falta clasificar el resto sin desactivar restricciones ni cambiar descansos.
5. **Animaciones y demás pantallas.** No se registra un fallo como confirmado sin observarlo. Completar la tabla con mediciones, síntoma, pasos de reproducción y resultado posterior al arreglo.

### Primera traza del Panel: selección explícita (15 dic., UTC)

En la ejecución Android 49446766751, artefacto Calendar 16837165598, el volcado identifica al Panel real por «Bienvenido, QA», «ENTRENAMIENTO DE HOY» y la navegación. Al emparejar inicio y fin de los marcadores en el mismo hilo, se observó una invocación de `Hunter.Panel.Stats` (0,314 ms) y una de `Hunter.Panel.WeeklyGraph` (27,251 ms). Es una muestra con datos del emulador, no una medida de primera interacción, trabajo duplicado, ni una mejora antes/después. `TOTAL PSS` de 132106 KiB corresponde al proceso, no a estas vistas ni a las imágenes. Verificar con historial extenso, entradas/salidas repetidas y métricas de fotogramas antes de atribuir un cuello de botella. Las imágenes no se modificaron.

### Decisión sobre la capa experimental del marco

QA 49518356482, mismo escenario con cometas activos, emulador Android 35 y SwiftShader. Medianas del fotograma en pares alternados: base/capa 97,03/66,80 ms; capa/base 66,78/66,78 ms; base/capa 66,80/66,85 ms. La diferencia aparece solo en el primer par; no promover la capa a producción. Un reintento anterior registró 99,39 ms con el ajuste aritmético y 133,56 ms en una ejecución previa; la variación entre ejecuciones impide atribuir esa diferencia de manera firme. Se conserva validación geométrica y sigue pendiente dispositivo físico. No son tiempos de apertura o respuesta al toque.

### Preparación de la compilación final (sin publicar)

- Comparación `main` → QA: 31 archivos, 13 de código de aplicación y ninguno en los recursos de imágenes o el catálogo de datos. La rama de QA incluye pruebas, trazas y un brazo experimental de cometas; no promoverla en bloque sin clasificar esos cambios. Excluir de la candidata el control experimental de capa/fase aunque esté inactivo por defecto; conservar solo el ajuste aritmético con validación geométrica y las correcciones verificadas de calendario, Biblioteca, historial y restauración.
- Para la candidata: revisar navegación/Perfil, arranque en frío, reanudación, historial, alarmas, restauración, rutina avanzada y los temas de cometas con los cambios juntos. Ejecutar separadamente la matriz de rutinas del catálogo. Una aprobación de la compilación no sustituye esas verificaciones.
- Usar la firma oficial y verificar paquete, certificado compatible, versión ascendente y catálogo antes de entregar. La cadena existente lo verifica en CI; no instala la APK firmada sobre un teléfono físico.
- Verificación física pendiente: Android autorizado, perfil ficticio con una rutina previa, instalación de la última oficial y actualización sin borrar datos. Medir hasta que el Panel responda, incluyendo un arranque en frío con historial y navegación repetida. No borrar progreso ni usar el teléfono del usuario como dispositivo de pruebas sin su consentimiento.

### Instalación y pruebas físicas de 43.12.136

Actualización firmada con el mismo certificado y paquete, código 268, instalada sobre 267, sin borrar datos. Con el plan ya guardado, navegación visible a 2,83 y 2,94 s en dos arranques de proceso. El calendario abrió a 3,35 s y cambió de mes a 3,37 s hasta la primera constatación, sin cierre. Biblioteca, superior avanzado, 20 min sin equipo: una propuesta de cinco ejercicios a 12,91 s en la primera comprobación; no se guardó ni inició. Progreso abrió. El teléfono conservó sus datos y volvió al Panel; se restauró el ajuste temporal de pantalla. No se cambió fecha ni se forzó semana nueva en el teléfono.

El fixture `e3aa83d` para un arranque sin ciclo semanal precargado corre en emulador y apunta a la rama QA, etiquetada 43.12.135 progress-qa. Se comprobaron hashes idénticos de MainActivity, NativeStore, Planner, Catalog, MonarchDashboardV42, MonarchMissionsV42 y Screens frente al commit instalado `173e61621`. Aun así, la medición debe identificarse como emulador/QA, no como APK 43.12.136 física. En martes–domingo mide caché ausente, no un lunes natural; el código genera menos días conforme avanza la semana. No trasladar `refreshWeek()` sin más: el Panel puede generar sincrónicamente desde `day()` cuando falta el plan.
