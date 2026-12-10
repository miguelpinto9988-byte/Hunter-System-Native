# Presupuesto de tiempo del coordinador

- Perfil: minutos y cantidad de ejercicios del día. Si la dosis compatible no llena los minutos, se muestra el total estimado y se explica la diferencia.
- Generar: el tiempo y la cantidad elegidos allí prevalecen sobre la duración del Perfil para esa propuesta. Selección y dosis son decisiones distintas: el generador actual ofrece alternativas; el coordinador busca series y repeticiones admisibles que se acerquen al tiempo sin superar el historial medido, el catálogo, el nivel, el rango ni la recuperación. Con cantidad fija se conserva la misma semilla al variar el tiempo. Si esa cantidad no puede ocupar el tiempo, no se agregan ejercicios sin autorización.
- Guía: el presupuesto usa exactamente sus pasos (trabajo, descansos, calentamiento, transiciones y cierre), con ambos lados cuando corresponde. La guía ya iniciada conserva sus pasos y su punto de reanudación.
- Cardio: conserva límites propios de continuo e intervalos. El ajuste trabaja en segundos, nunca convierte su dosis a repeticiones. El tiempo del plan no se cuenta como tiempo de ejercicio ejecutado.
- Rutinas guardadas y Monarca: no se reescribe lo guardado o iniciado; el plazo de cinco días y el temporizador acumulado de Monarca no se usan como minutos diarios.

Casos de control: 60 minutos y tres ejercicios, tiempos de 10/15/20/30/45/60, recuperación, descanso configurado y discrepancia entre duración del Perfil y Generar. Cumplir el máximo no basta para ocultar un desajuste; 14 de 60 se muestra como duración real estimada y no como estimación de una hora.

## Modelo ligero en el teléfono

El coordinador no usa un chat, una API ni un segundo generador. Un modelo local de estadísticas robustas aporta dos señales:
1. Conserva la estimación del catálogo hasta reunir mediciones de una serie corporal confirmada en tres fechas del mismo ejercicio. Solo mide el tiempo mientras se usa el reloj de la guía; fuera de pantalla, series agrupadas sin medición individual, datos extremos e intentos interrumpidos no se usan. Si el ritmo observado es más lento, reserva más presupuesto al preparar la próxima guía; no cambia el reloj iniciado ni presupone que un usuario puede entrenar más rápido.
2. Con tres resultados comparables puede ordenar mejor variantes de la misma categoría y banda de tiempo. A partir de seis, considera la duración elegida con más precisión si hay al menos tres resultados cercanos. Usa registros recientes y distingue valores desconocidos de omisiones o esfuerzo alto.

No modifica límites ni incrementa por sí solo carga o volumen. Los filtros de seguridad y equipo preceden la clasificación; no se exporta información del perfil y no se consulta internet durante la planificación.
