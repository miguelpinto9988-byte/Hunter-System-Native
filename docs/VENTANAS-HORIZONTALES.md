# Ventanas adaptables de Hunter System
- La referencia visual no forma parte de la aplicación. No se agregan imágenes, pantallas duplicadas, tarjetas ficticias ni datos de ejemplo.
- En apaisado, los avisos se ajustan a su contenido y las ventanas largas usan un ancho acotado y desplazamiento. El encabezado y los controles de cierre conservan su acción existente.
- Formularios y contenido relacionados usan dos columnas cuando caben; si no, mantienen una columna. Las listas de tarjetas conservan el orden y el último elemento impar ocupa el ancho disponible.
- Misiones, registro, rutinas, metas, historial y recursos reutilizan sus tarjetas. Perfil, encuesta, generadores, alarmas, acompañante, color y reto mantienen sus estados y modelos. Ficha de ejercicio y sesión guiada usan la misma demostración; el temporizador, la carga y el botón de registro siguen usando sus callbacks originales.
- Los selectores del sistema y los avisos nativos conservan su comportamiento. No se cambia el diseño vertical ni se añaden nuevos destinos de navegación.

## Validación previa a publicar (pendiente de autorización)
1. En teléfono horizontal estrecho, teléfono ancho y tablet, abrir misión, calendario, rutina, ficha de ejercicio, registro y encuesta. Todas las acciones deben seguir accesibles, también con teclado.
2. Girar con una sesión en marcha y con una entrada sin guardar: comprobar temporizador, orden, carga, avance y retroceso.
3. Probar ambos generadores, filtros activos, regreso desde una demo, edición del perfil, estados de alarmas y reloj de 12 horas, rueda de color, objetivo y confirmaciones. No se debe perder el estado ni tapar controles.
4. Volver a vertical y revisar que se mantiene la barra inferior y el orden original. Probar claro y oscuro. Compilar y ejecutar solo en el flujo autorizado de main.
