# Coordinador de Hunter System: comparativa y responsabilidades

## Qué incorporar de cada referencia

Estas fuentes describen el comportamiento público, no el código interno ni prueban que un producto sea más eficaz. La última columna es una decisión de diseño de Hunter System.

| Referencia oficial | Decisión que destaca | Aplicación al coordinador |
|---|---|---|
| [Fitbod — selección](https://help.fitbod.me/hc/en-us/articles/43489509474455-How-does-Fitbod-choose-which-exercises-to-give-me) | Filtra por equipo; prioriza por objetivo, recuperación y preferencias. Toma en cuenta omisiones y sustituciones. | Equipo y restricciones son filtros duros. Las omisiones explícitas pierden peso con el tiempo; completar una variante la favorece modestamente. Ninguna de esas señales autoriza una subida de carga. |
| [Freeletics — adaptar la sesión](https://help.freeletics.com/hc/en-us/articles/360003933780-Adapt-your-Bodyweight-training-session) | Replantea una sesión según tiempo, equipo, espacio y otras condiciones del día. | Parte de un plan que cabe y acepta cambios útiles uno a uno. Si no cabe todo, no se fuerza la sesión ni se elimina un descanso requerido. Capacidad de entrenar sin conexión. |
| [RP Hypertrophy — progresión](https://help.rpstrength.com/hc/en-us/articles/43864744488599-Hypertrophy-App-Progressions) | Ajusta series según respuesta; cuando el siguiente peso no encaja usa repeticiones; no extrapola la carga de un ejercicio nuevo. | No subir peso y repeticiones a la vez. Si tu inventario no permite un salto moderado, conservar peso. Una variante nueva empieza con su dosis de ficha. |
| [TrainerRoad — encuesta](https://support.trainerroad.com/hc/trainerroad-support/articles/4404884465563-what-are-post-workout-surveys) | Distingue lo que el usuario hizo de cómo se sintió. | Cantidades confirmadas y esfuerzo por categoría son señales independientes. La misma encuesta incorpora la evaluación de la variante a prueba, sin suponer que el esfuerzo global es su respuesta individual. |
| [Hevy — historial](https://help.hevyapp.com/hc/en-us/articles/34105442929943-Previous-Workout-Values-Vs-Routine-Values-How-to-Adjust-in-Settings) | Distingue prescripción de rutina y valores anteriores del mismo ejercicio. | Guardar como datos distintos lo planificado y lo confirmado; comparar unidades, variantes y equipo relevantes, no equiparar dos movimientos porque se parecen. |
| [TrainingPeaks — ficha de actividad](https://help.trainingpeaks.com/hc/en-us/articles/204861204-Workout-Card-Overview) | Compara explícitamente el entrenamiento realizado con el programado. | La guía y la estimación consumen los mismos pasos. No guardar el tiempo estimado como tiempo real ni interpretar que una sesión sin terminar se hizo entera. |
| [Garmin — sugerencias diarias](https://support.garmin.com/en-IN/?faq=oYknGZ910l1pfBNzkDHX6A&tab=topics) | Combina historial y métricas disponibles de recuperación; un plan programado tiene precedencia. | Dar precedencia al calendario y a sesiones empezadas. Si no se mide sueño o recuperación, no inventar una puntuación clínica ni añadir permisos de sensores. |
| [Polar FitSpark](https://support.polar.com/en/fitspark-daily-training-guide) | Ofrece propuestas diarias según antecedentes y separa tipos de sesión y guía. | Fuerza, cardio y movilidad comparten la decisión contextual sin convertir segundos en repeticiones ni tratar la recuperación como otra sesión de fuerza. |

## Mapa de toda la aplicación

| Módulo | Intercambio con el coordinador | Responsabilidad que conserva |
|---|---|---|
| Perfil, equipos, nivel, rango y restricciones | Proporciona el estado configurado. Cambios replantean solo sesiones no iniciadas. | Editar el perfil y conceder XP. El rango no sustituye evidencia de capacidad ni habilita material. |
| Metas, fechas y misiones personales | Metas activas dan afinidad a la selección. Una fecha no impone más volumen. | Estado y edición de las metas. |
| Panel y planificación semanal | Muestra las sesiones y decisiones del plan. | Navegación, presentación y calendario. |
| Catálogo y demostraciones 3D | Proporcionan ejercicios, unidades, grupo, técnica, límites y compatibilidad. Monarca todavía exige una demostración disponible. | Mantener fichas, material gráfico y reproducción; no generar ejercicios nuevos automáticamente. |
| Plan diario, rutinas y misiones del día | Reciben ejercicios, orden, dosis, carga cuando procede y motivo. | Modo de ejecución, confirmación y registro. |
| Sesión paso a paso, cardio y movilidad | La misma secuencia determina duración y guía; las unidades no se mezclan. El tiempo es un techo, no una meta que se deba llenar. | Reproducción, pausa/reanudación y temporizadores. Ya empezada, no se reconstruye la sesión. |
| Encuesta, carga e historial | Devuelven esfuerzo por categoría, resultado de variantes, series y cargas confirmadas. Las pruebas exitosas se conservan con evidencia; las desfavorables salen de la selección reciente. | Registro real y estadísticas; no convertir una valoración en repeticiones realizadas. |
| Desafío Monarca | Los desafíos ofrecidos en adelante priorizan variantes compatibles por metas e historial. | Duración de cinco días, metas por jefe, cuenta regresiva y progreso de desafíos activos. |
| Evolución, logros y panel de progreso | Leen progreso hecho, no pronósticos ni series sin confirmar. | Desbloqueos, XP y presentación visual. |
| Acompañante y consulta rápida | Consumidor del plan diario para explicar o abrir lo que toca. | Personalidad, apariencia y navegación. No calcula una segunda prescripción. |
| Alarmas y configuración | El plan puede mostrarse como contexto de un recordatorio futuro. | Horarios, permisos y control del usuario. No se cambian alarmas ni ajustes sin su decisión. |
| Generadores de Biblioteca Hunter y Modo gimnasio | **Fuera del coordinador**. Se conservan sus reglas. | Generación, duración y edición de sus rutinas voluntarias. |
| Temas, sonido, tipografías, copias y conectividad | No son datos de rendimiento. | Módulos independientes. No se escriben desde el coordinador. |

### Qué significa aprender con el tiempo

El resultado actual es adaptación local, no reentrenamiento de un modelo. Las decisiones se reconstruyen con datos del propio usuario: valoraciones, series, cargas, ejercicios completados, omisiones y pruebas. El coordinador reduce el peso de una omisión antigua, favorece con moderación lo que se completa y no confunde un día pendiente con un fracaso. No reescribe historial, no actualiza sus límites por sí mismo ni utiliza datos de otros usuarios. Próxima validación: seguir una sesión desde la planificación hasta la nueva propuesta, ensayar los seis presupuestos y contrastar un cambio de meta, falta de equipo, fatiga y resultado de una prueba.
