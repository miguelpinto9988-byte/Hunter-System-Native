# Hunter System · Mapa corporal 3D

Abre **hunter-body-map-v1.html** en un navegador con JavaScript. Puedes abrirlo desde Descargas, incluso en modo avión. Si un lector muestra solo la imagen, usa «Abrir con» y elige un navegador. El archivo contiene el modelo completo y el registro anatómico.

- Toca para marcar la cara visible. Cada punto permanece en la superficie. Usa la × de su fila para retirarlo.
- Arrastra para girar, pellizca para ampliar y mueve dos dedos para desplazar. En escritorio usa la rueda y Mayús con arrastre.
- «Perfil» alterna entre lados. «Giro 360°» inicia o pausa la rotación. El botón de flecha circular restablece la cámara y conserva las marcas.
- Izquierda y derecha se refieren al cuerpo representado. De frente, la izquierda del modelo queda a la derecha de la pantalla.
- Los puntos del HTML local se conservan mediante almacenamiento local cuando el navegador lo permite. El visor integrado recibe y devuelve únicamente las marcas del borrador del perfil, que se guardan al confirmar el perfil. No transmite datos por internet ni realiza diagnósticos.

## Recursos

La fuente editable de Blender incluye una jaula de 2.731 cuadriláteros, oculta en la vista inicial, y la superficie final. El control de forma «Relieve atlético» permite variar el detalle muscular de la superficie. La jaula sirve de referencia para editar la topología y el script permite regenerar la versión final.

Durante el movimiento el visor usa 21.848 triángulos. En reposo y para cada selección usa los 87.392 triángulos del GLB. Las dos resoluciones comparten el mismo trazado de celdas. El visor espera bloques consecutivos de 32 triángulos por cuadrilátero original. Si la distribución de UV es incompatible, utiliza la malla completa.

El GLB contiene la malla suavizada, una animación de giro de 12 segundos, material emisivo y textura integrada. La cámara inicial muestra una vista de tres cuartos. El contorno luminoso y los halos de selección son efectos dinámicos del visor HTML. Las coordenadas UV delimitan cada celda de la retícula. El visor dibuja las líneas desde esas mismas UV con Canvas 2D para evitar depender de WebGL o de bibliotecas externas.

En glTF las unidades son metros, +Y es arriba, +Z es anterior y +X es la izquierda anatómica. En la primera primitiva, extras.triangleRegionsView indica la vista binaria que contiene un entero sin signo de 8 bits por triángulo, en el orden de los índices. Cada valor apunta a extras.regionIds. El JSON en español contiene 102 identificadores de superficie y 8 agrupaciones para los dedos. Los límites son aproximados. En zonas centrales la posición del toque aporta el lado. El búfer de profundidad determina la superficie visible.

Los scripts de generación conservan el mapeo anatómico al exportar. Una nueva exportación manual desde Blender requiere regenerar esa tabla si cambia el orden de los triángulos. El proyecto presupone una primitiva, índices de 16 bits, vectores contiguos y un nodo en reposo sin transformaciones.

## Reproducción

Desde la raíz del proyecto, con Blender 4.3, Python 3, Playwright y Chromium disponibles, ejecuta los siguientes comandos. Puedes definir CHROMIUM con la ruta del navegador instalado.

```sh
A=app/src/main/assets/bodymap3d
T=tools/bodymap3d
blender -b -t 4 --python-exit-code 1 -P "$T/generate_body_map.py"
build_viewer() {
  python "$T/build_viewer.py" --glb "$A/hunter-body-map-v1.glb" --regions "$A/regiones-anatomicas-es.json" --template "$T/viewer.template.html" --out "$A/hunter-body-map-v1.html" "$@"
}
build_viewer
python -B "$T/render_preview.py"
build_viewer --poster /tmp/poster.png
python -B "$T/check_body_map.py"
```

El generador comprueba el cierre de la malla y las intersecciones entre caras sin vértices compartidos. El script render_preview.py genera también /tmp/holograma.png, una composición de dos vistas reales con tres marcas de ejemplo. El HTML abre sin marcas. La validación de la geometría exportada y las pruebas de navegador generan validation-report.json. Se comprueban los 20 dedos, las 102 zonas visibles al recorrer diez vistas y la selección después de cambiar de resolución. Se ejecutaron en Chromium con entrada táctil emulada, sin WebGL y sin peticiones HTTP. Falta medir el rendimiento en un Android físico.

## Integración en Perfil (rama de trabajo)

El creador de perfil abre un visor táctil dedicado en «Mapa corporal y restricciones». La aplicación usa sus componentes nativos Hunter (HChip, HPanel, HCheck, HButton y marco de ventana) para el marco con los mismos contornos y cometas, la lista y ficha de condición. No hay botonera de cámara: arrastrar gira, pellizcar acerca o aleja y dos dedos desplazan. El WebView solamente dibuja la figura y recibe gestos: los controles HTML quedan ocultos en modo nativo. El lienzo recibe la paleta activa del perfil; en claro utiliza fondo de panel claro y retícula azul contrastada, en oscuro conserva el efecto luminoso. La ficha de condición es un diálogo nativo que abre al marcar o editar un punto. Cada punto abre una ficha con nombre anatómico y condición declarada (molestia leve, dolor, fractura u otra condición), intensidad si hay dolor y una casilla independiente de lesión reciente. Los puntos exactos se guardan en `bodyMapPointsV1` con ID anatómico, triángulo, coordenadas, condición, intensidad y estado reciente; se ignora un segundo toque a menos de 8 mm en la misma región. El búfer de selección se recalcula antes de resolver cada toque. El puente de Android acepta únicamente el activo local, la paleta y un JSON de marcas, y sincroniza las marcas; no usa red ni permite navegar. Señaliza el primer fotograma renderizado en Compose y registra diagnósticos de carga sin datos personales. El origen virtual HTTPS sirve el HTML y el script empaquetado por separado; si no inicia, intenta el mismo archivo empaquetado de Android, sin acceso a archivos externos ni red. Conserva el borrador hasta confirmar el perfil.

Se muestran tres controles generales: sin saltos ni impactos, sin carga externa y solo sentado. Las preferencias activas antiguas pasan a los controles generales cuando se guarda un perfil. Las preguntas generales de dolor, lesión reciente y condición especial dejan de mostrarse en perfiles nuevos. En los perfiles antiguos, las indicaciones sin punto se conservan hasta una revisión explícita: no se trasladan por suposición a una zona. Las marcas previas no clasificadas conservan posición y quedan pendientes, sin asumir una molestia leve. Las otras restricciones previas y los registros de lesiones se conservan hasta revisión.

Las 102 regiones están vinculadas a un filtro conservador de catálogo, utilizado por las reglas comunes de misiones, generadores automáticos y rutinas voluntarias. Las etiquetas del catálogo no garantizan precisión por músculo, lateralidad o diagnóstico: cuando describen una zona amplia se excluye conservadoramente, y si faltan metadatos no se considera el ejercicio validado. Una molestia leve o dolor moderado declarado excluye movimientos vinculados a la zona y aplica la adaptación conservadora existente. Cuando hay fractura, lesión reciente, dolor intenso, otra condición, dolor en el pecho, cabeza, datos inválidos o condición pendiente, no se generan propuestas automáticas sin revisión individual. No se infiere diagnóstico ni autorización médica. El mapa no autoriza ejercicio ni sustituye una valoración profesional. Referencia general de precaución: [NHS: ejercicio y síntomas](https://www.nhs.uk/live-well/exercise/how-to-warm-up-before-exercising/).

La validación de geometría y Chromium está en validation-report.json y corresponde al visor integrado actualizado: 19 comprobaciones, incluidas las de condiciones por punto, intensidad, lesión reciente, edición independiente, duplicados, cambio de cámara pendiente y modo de lienzo nativo claro/oscuro con edición mediante puente simulado y gestos táctiles en el origen virtual nativo. Queda pendiente la comprobación táctil real en Android y la revisión profesional de las exclusiones anatómicas antes de promover a main.
