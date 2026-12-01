# Parche de fuentes 1.6.0

Este parche se aplica sobre el proyecto fuente 1.5.0 incluido en la raíz del repositorio.

1. Extraé `Los_Colgantes_1.5.0_onda_invernal_source (2).zip`.
2. Copiá el contenido de esta carpeta `PATCH_1.6.0/src/main/java/` dentro de la carpeta `src/main/java/` del proyecto extraído, aceptando reemplazar los tres archivos.
3. Reemplazá también `gradle.properties` y `build.bat` por las versiones 1.6.0 de la raíz del repositorio, o cambiá manualmente `mod_version=1.6.0` y la ruta del JAR en el BAT.
4. Ejecutá `build.bat` con JDK 17.

Archivos incluidos:
- `com/santy/colgantes/util/FrozenWorldTransition.java`
- `com/santy/colgantes/util/WorldEvents.java`
- `com/santy/colgantes/ColgantesMod.java`

No se modifican la cámara, la retícula ni los recursos de audio.

La compilación Forge no fue ejecutada desde este entorno.

Version 1.6.1: onda acelerada, conversión de bloques sólidos y efectos de audio originales de chillidos y radio.


### 1.6.2
- Overlay de mutaciones orgánicas sobre la textura UV original de 23 especies vanilla.
- Audio ambiental original y voces de horror para Colgantes y Penitente.
- Aparición independiente del Penitente, con validación de 5 bloques libres para su altura real.
