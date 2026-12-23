# Mapa corporal 3D · Monarch Eclipse

Prototipo autónomo para registrar regiones corporales afectadas. No realiza diagnósticos ni aplica todavía reglas de exclusión de ejercicios.

## Entregables

- `hunter-body-map-v1.glb` contiene el modelo, el material azul y la textura de retícula incorporada.
- `hunter-body-map-v1.blend` es el proyecto editable de origen.
- `regiones-anatomicas-es.json` define 70 identificadores estables en español.
- `hunter-body-map-v1.html` incorpora dentro del mismo archivo el GLB, el registro anatómico y el visor WebGL 2. No carga recursos de red.
- `reticula-cuadrada.png` es la textura editable de la cuadrícula.

El HTML admite rotación de 360 grados, zoom, desplazamiento de cámara, vistas cardinales, selección múltiple, etiquetas anatómicas y eliminación individual. El raycast descarta las caras posteriores, evitando seleccionar una región situada al otro lado del cuerpo.

## Integración posterior

El estado previsto almacenará los IDs anatómicos seleccionados y mantendrá únicamente estos interruptores generales:

- Sin saltos ni impactos.
- Sin mancuernas ni carga externa.
- Solo ejercicios sentado.

La conversión de regiones seleccionadas a restricciones de ejercicios se implementará y validará por separado.

## Regeneración y validación

```bash
blender --background --python tools/bodymap3d/generate_body_map.py -- \
  --blend app/src/main/assets/bodymap3d/hunter-body-map-v1.blend \
  --glb app/src/main/assets/bodymap3d/hunter-body-map-v1.glb \
  --texture app/src/main/assets/bodymap3d/reticula-cuadrada.png

python tools/bodymap3d/build_viewer.py \
  --template tools/bodymap3d/viewer.template.html \
  --glb app/src/main/assets/bodymap3d/hunter-body-map-v1.glb \
  --regions app/src/main/assets/bodymap3d/regiones-anatomicas-es.json \
  --out app/src/main/assets/bodymap3d/hunter-body-map-v1.html

python tools/bodymap3d/check_body_map.py \
  --glb app/src/main/assets/bodymap3d/hunter-body-map-v1.glb \
  --blend app/src/main/assets/bodymap3d/hunter-body-map-v1.blend \
  --regions app/src/main/assets/bodymap3d/regiones-anatomicas-es.json \
  --html app/src/main/assets/bodymap3d/hunter-body-map-v1.html
```
