# Piloto 3D Hunter: sentadilla de catálogo
El movimiento de origen es **squat / Sentadilla sin peso**, 4.1 s; se recuperó del archivo base intacto. Su GLB original tiene SHA-256 15c86afdf41dbaadd1aa0dfb8bbffe2a9cd337b6bdc53ad886dc1c09eaf934e4. El nuevo GLB conserva la malla, materiales, texturas y piel del atleta de 50 huesos. Solo contiene el nuevo clip del piloto.
 
- Requiere Python 3, NumPy y SciPy; no descarga ni requiere una APK.
- Regenerar desde poses incluidas: `python retarget_pilot.py source-poses.json Hunter_3D_para_dot.zip salida`.
- Regenerar poses opcionalmente con checkout exacto de Hunter main 1a3a0ba: `python extract_source_pose.py <checkout>/tools/monarca3d/payload > source-poses.json`.
- Al generar se verifican todas las mallas y 121 claves y 120 mitades de intervalo decodificadas. El HTML usa WebGL 2, no requiere conexión.
- Piloto específico, **no** conversor universal de contactos ni objetos. Búsqueda de apoyos, dedos y deformaciones difíciles debe aceptarse por familia antes de un lote. Las poses incluidas contienen posiciones de articulaciones evaluadas, no la malla vieja.
