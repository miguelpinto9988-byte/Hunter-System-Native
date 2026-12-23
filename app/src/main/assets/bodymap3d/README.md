# Hunter System · Mapa corporal 3D

Abre **hunter-body-map-v1.html** en un navegador con JavaScript. Puedes abrirlo desde Descargas, incluso en modo avión. Si un lector muestra solo la imagen, usa «Abrir con» y elige un navegador. El archivo contiene el modelo completo y el registro anatómico.

- Toca para marcar la cara visible. Cada punto permanece en la superficie. Usa la × de su fila para retirarlo.
- Arrastra para girar, pellizca para ampliar y mueve dos dedos para desplazar. En escritorio usa la rueda y Mayús con arrastre.
- «Perfil» alterna entre lados. «Giro 360°» inicia o pausa la rotación. El botón de flecha circular restablece la cámara y conserva las marcas.
- Izquierda y derecha se refieren al cuerpo representado. De frente, la izquierda del modelo queda a la derecha de la pantalla.
- Los puntos viven en memoria hasta recargar o cerrar el archivo. El visor no realiza diagnósticos ni filtra ejercicios.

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

## Integración posterior

El alcance es el visor de prueba independiente. Los tres interruptores generales previstos son «Sin saltos ni impactos», «Sin mancuernas ni carga externa» y «Solo ejercicios sentado». La lógica de restricciones, su validación y la persistencia de selecciones quedan para otra etapa.
