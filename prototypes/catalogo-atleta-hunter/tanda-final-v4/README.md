# Hunter V4 · Últimas cuatro fichas

El inventario de la rama tenía 1.160 identificadores verificados de 1.164 visibles en el commit `cd560f3`. Esta tanda añade los cuatro restantes. Las 58 fichas ocultas quedan fuera del recuento. El control de cobertura de las 1.164 fichas compara identificadores. La revisión de movimiento de esta entrega abarca las cuatro filas siguientes.

| Ficha | Duración | Qué revisar en el visor |
| --- | ---: | --- |
| `new46-figureeight` | 4,100 s | Los dos relevos entre las piernas cerca de 1,57 s y 3,58 s, desde el frente y en diagonal. |
| `new46-sledrope` | 4,233 s | Los tres tirones, el tramo tenso y los 38,4 cm de avance del trineo, de perfil. La reproducción se detiene al final. |
| `new46-hangclean` | 3,633 s | La extensión alrededor de 0,93 s, la recepción entre 1,2 y 1,45 s y el retorno de la barra. |
| `new46-halo` | 5,633 s | El paso a ambos lados y por detrás de la cabeza, desde arriba y en diagonal. |

Los cuatro archivos de `clips/` contienen pistas locales de los 50 huesos, mallas y movimientos del equipo, junto con el identificador y la huella del GLB de origen. Cada archivo es JSON comprimido con gzip. Se mantiene la malla privada del atleta en el visor de origen. El HTML de esta tanda reúne exclusivamente las cuatro fichas. No modifica la aplicación Android.

## Reproducción y verificación

Con Python 3.10 o posterior, NumPy y SciPy, desde este directorio, ejecutar sin optimización para conservar las comprobaciones.

```sh
python3 comprobar.py
python3 construir.py Hunter_V4_Tanda_7_Remo_Talon_Plancha_Lateral.html Hunter_V4_Cuatro_Animaciones.html
```

El segundo comando utiliza la copia privada del visor V4 con soporte para equipo y genera el HTML para WebGL 2. Al abrirlo, las flechas cambian de ejercicio y el nombre abre el selector. El control de tiempo permite examinar cada fase en pausa.

Para regenerar también los cuatro archivos y `control.json` a partir del catálogo, añadir el primer visor aprobado. Los dos HTML de entrada se suministran por separado.

```sh
python3 construir.py Hunter_V4_Tanda_7_Remo_Talon_Plancha_Lateral.html Hunter_V4_Cuatro_Animaciones.html --regenerar Hunter_V4_Tanda_1_Peinado_Aprobado.html
```

La regeneración reconstruye los GLB a partir del paquete base y los complementos 074, 079 y 080, coteja sus huellas con los descriptores y conserva los tiempos de muestreo. Ajusta la postura, la orientación de la pesa y la trayectoria de los agarres a las proporciones de V4. La cargada, el halo y el ocho cierran el ciclo. El trineo mantiene su desplazamiento final.

El control de esta tanda compara los datos reconstruidos con las curvas guardadas, mide ambos pies y los centros de agarre y comprueba los bucles. El desvío de agarre compara el centro de la mano con el objetivo interpolado en los puntos medios entre claves consecutivas sujetas. El mayor fue de 4,64 mm. Se revisaron las poses con los programas gráficos del visor en OpenGL ES 3.2 y se ejercitaron los controles con JavaScript y un DOM simulado. Queda sin comprobar la ejecución en un teléfono Android físico.
