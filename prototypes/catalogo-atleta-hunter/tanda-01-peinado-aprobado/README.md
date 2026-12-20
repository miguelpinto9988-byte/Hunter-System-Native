# Tanda 1 con el peinado aprobado

Prototipo fuera de la APK. Conserva las seis animaciones y la referencia separada, los controles, el círculo y los agarres. Solo sustituye el modelo del visor; las curvas se conservan byte a byte. El archivo GLB aprobado se suministra por separado y no se publica en este repositorio.

Con Python y NumPy:

```sh
python adaptar_tanda.py Tanda_1_Pulida.html Atleta_V4_Aprobado.glb Tanda_1_Peinado_Aprobado.html
```

El regenerador valida los modelos por hash. Compacta atributos gráficos del cabello para mantener el HTML por debajo de 5 MiB; no altera posiciones. El visor funciona sin videos ni descargas en tiempo de ejecución.
