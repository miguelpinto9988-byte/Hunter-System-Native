# Arte de la tarjeta de cazador — Monarca Eclipse V43.12

Las ocho opciones vigentes tienen seis variantes, una por rango E, D, C, B, A y S:

- `app/src/main/assets/hunter-card-evolution/`: 36 imágenes de Cazador Azul, Cazadora Plateada, Cazadora Violeta, Guardiana, Explorador y Centinela.
- `app/src/main/assets/hunter-evolutions-v43/`: 12 imágenes de Lector y Regresor.

El selector, la vista previa y el Panel Monarca resuelven la misma ilustración por personaje y rango. Los perfiles con selecciones antiguas conservan el personaje o la rotación según corresponda y resuelven a los recursos vigentes, sin modificar sus datos. Los recursos `ui34` aún utilizados por otras vistas se mantienen.

Las 12 imágenes archivadas `hunter-male-*` y `hunter-female-*` de las láminas antiguas fueron reemplazadas por Cazador Azul y Cazadora Plateada. También se retiraron las cuatro miniaturas de respaldo de `hunter-profile-portraits-v43`, que no usa ninguna vista. No se deben reponer en los recursos de la app. Si es necesario reprocesar las láminas originales con `tools/restore_evolution_art_v43.py`, generar en un directorio temporal y copiar únicamente los archivos vigentes pertinentes.

Verificación estática: `python tools/check_profile_redesign_v43.py`. La prueba Android `HunterCardArtOnDeviceTest` verifica las opciones y rangos, el formato y las rutas heredadas.
