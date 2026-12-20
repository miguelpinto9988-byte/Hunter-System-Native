# Flexión cenital 2D — registro de validación

Prototipo aislado. No cambia el entrenamiento, el APK ni `main`. Los valores son coordenadas o unidades del modelo, no mediciones clínicas de una persona.

| Revisión | Cambio aceptado | Evidencia |
|---|---|---|
| C0 · `85384af` | Referencia visual SVG | Ciclo cerrado; pie dibujado sin giro durante la animación. |
| C1 · `f4dd7fa` | Antepié fijo, talón basculante y proyección común de tronco y piernas | 361 posiciones. Deriva de apoyos: 0; error proyectado del eje de 5,07 a prácticamente 0 unidades SVG. |
| C2 · `a3319a7` | Trayectoria de codos con dos segmentos de longitud constante | 361 posiciones. Muñecas fijas y sin cambio en el apoyo de pies. |
| C3 · `64e212e` | Sombras y pliegues que distinguen el descenso | Tres fases inspeccionadas a tamaño móvil; la pose no varió en 361 muestras. |
| C4 · `81a228c` | Perfil lateral técnico opcional y sincronizado | Muestra palma, dedos del pie, codo y talón sin alterar la vista cenital. |
| C5–7 | Menos escrituras DOM, control de movimiento reducido y corrección del deslizador | Chromium de escritorio con tamaños móviles, toque y teclado, sin red. |
| `66c716a` | Compatibilidad del SVG con WebView antiguo | Ambos HTML pasan controles en Android 8 y 15 emulados. Geometría sin cambios en las 361 muestras. |
| `7e76ba4` | Pausar ante eventos de salida y ocultación | Chrome: horizontal 800×360, zoom 150 %, dos vueltas, toque, teclado y pausa; sin prueba de un segundo plano físico. |

Muestreo de la misma ecuación a 15, 20, 24, 30, 60, 90 y 120 puntos por segundo: retorno exacto de la pose al cerrar el ciclo y apoyos fijos. Es una comprobación de continuidad, no un resultado de FPS de un dispositivo.

## Formatos y alternativas

- `index.html`: ilustración con volumen y textura, vista técnica opcional; editable.
- `canvas-study.html`: representación técnica original dibujada en Canvas, sin SVG ni imágenes externas; conserva el mismo modelo de movimiento.
- MP4 HD: 800×1000, 30 fps, 3,6 s, 276 678 bytes. Es un clip para revisión, no el original editable.
- WebM VP9: 64 520 bytes a 400×500; para una vista lineal más ligera.
- WebP, APNG y atlas PNG se probaron como alternativas. El atlas conserva píxeles y permite recorrer cuadros, pero pesa más.

Los archivos de vídeo finales se decodificaron en escritorio. Los decodificadores Android usaron **muestras sintéticas distintas**: VP9 completo en Android 8 y 15; H.264 completo en Android 15, incompleto en el invitado de Android 8; reconocimiento de WebP animado nativo en Android 15. No se probó un teléfono físico.

## Referencias de movimiento

- [ACE: flexión](https://www.acefitness.org/resources/everyone/exercise-library/41/push-up/) y [Blender: rig con cinemática inversa](https://docs.blender.org/manual/en/4.5/animation/constraints/tracking/ik_solver.html).
- [Taco Fleur, Interval Push-ups](https://commons.wikimedia.org/wiki/File:Interval_Push-ups.webm), CC BY-SA 4.0: MediaPipe local procesó 163 cuadros. Apoyos elevados y referencias de pies demasiado inestables para imponer cotas humanas al dibujo.
- [Danielflefil, Narrow Push Ups](https://commons.wikimedia.org/wiki/File:Narrow_Push_Ups.gif), CC BY-SA 4.0: apoyo de manos y descenso coordinado visibles; los pies se salen del cuadro y la colocación estrecha no es la de la flexión estándar.

No se incorporó material de los videos de referencia.
