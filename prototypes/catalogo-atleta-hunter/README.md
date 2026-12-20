# Catálogo — atleta Hunter de 50 huesos

Base auditada: `1a3a0bab1d96dcdb9ccae38edd4ad694ae1e5caa`, sin editar la app ni `main`.

- 1.222 fichas y 1.222 pares únicos descriptor/clip, con correspondencia uno a uno por ID. 805 descriptores, 634 familias según `baseId`.
- La regla vigente de visibilidad deja 1.164 fichas de 610 familias; quedan 58 fichas ocultas por reglas vigentes. No confundir visibilidad con elegibilidad para rutinas automáticas.
- Los clips 3D de origen contienen curvas recuperables (payload por fragmentos). Los clips verificados de muestra tienen 164 huesos humanos frente a 50 del atleta aprobado. No copiar curvas locales directamente ni sustituir la malla sin verificar.
- Piloto: `squat` / `Sentadilla sin peso` / `sentadilla-caida-baja-15c86afdf41d.json`. Debe salir de esa curva de catálogo, no de la sentadilla incluida en el ZIP. Revisar su variante de pausa/retorno por separado, conservando tiempos y técnica. La sentadilla propia y la flexión propia ya son referencias; no se cuentan como conversiones de catálogo.
- Criterio para contar una conversión: ID y curva de origen comprobables, jerarquía y materiales del atleta conservados, recorrido y ritmo conservados, apoyos/agarres y equipo verificados, cierre si aplica, y evidencia visual de fases. Los ejercicios no compatibles quedan pendientes, no se sustituyen con un movimiento genérico.
