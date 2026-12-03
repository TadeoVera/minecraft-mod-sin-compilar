# Plantilla vacía de mods — Minecraft Forge 1.20.1

## IMPORTANTE: el proyecto es TODO el repositorio

**La raíz del repositorio es la carpeta del proyecto.** No hay que buscar una carpeta interna llamada `BASE_MOD_TEMPLATE`: esta plantilla se publica en la raíz.

Para obtener el proyecto completo:
1. Abrí la página principal del repositorio.
2. Elegí **Code → Download ZIP** (o cloná el repositorio completo).
3. Extraé el ZIP.
4. Abrí la carpeta extraída que contiene directamente `build.gradle`, `settings.gradle`, `gradle.properties` y `build.bat`.
5. Esa carpeta completa es el proyecto. No abras solo `src`, ni descargues archivos individuales.

Esta plantilla no es un mod terminado. Está vacía intencionalmente: solo tiene la configuración de compilación, los metadatos mínimos y la clase de entrada obligatoria para Forge. No contiene entidades, ítems, bloques, comandos, sonidos, texturas, modelos, efectos ni mecánicas de juego.

## Entorno fijo

| Componente | Versión |
|---|---|
| Minecraft Java | 1.20.1 |
| Forge | 47.4.28 |
| JDK | 17 de 64 bits |
| Gradle | 8.8 |
| ForgeGradle | declaración `[6.0,6.2)` |
| Mappings | official 1.20.1 |
| Resource pack format | 15 |

La declaración ForgeGradle mantiene el rango de resolución utilizado por el proyecto de referencia. No modificarlo por iniciativa propia.

## Compilar en Windows

1. Instalá JDK 17 de 64 bits.
2. Confirmá que `java` y `javac` apunten a JDK 17.
3. Ejecutá `build.bat` desde esta carpeta.
4. La primera vez, descarga Gradle 8.8 dentro de `.tools/`.
5. El JAR se genera en `build/libs/`.
6. Si falla, conservá y compartí `compilacion.log`.

No se incluye Gradle Wrapper: el BAT descarga y ejecuta Gradle 8.8, siguiendo el método del proyecto de referencia.

## Para qué sirve esta plantilla

Cada conversación debe comenzar desde una copia nueva de este proyecto y producir **un mod independiente** con la funcionalidad solicitada en esa conversación. No acumular características de otros chats ni importar código, sonidos, texturas o recursos de mods anteriores.

El repositorio es la plantilla original y debe mantenerse limpio. Trabajá sobre una copia descargada/clonada; no conviertas este repositorio en el mod final ni subas aquí las funciones creadas, salvo que el usuario lo pida expresamente.
