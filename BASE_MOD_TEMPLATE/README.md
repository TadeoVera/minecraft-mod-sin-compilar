# Plantilla base de mods — Minecraft Forge 1.20.1

Esta carpeta es una plantilla limpia para iniciar mods independientes. Está basada en la configuración de compilación del proyecto Los Colgantes 1.5.0 que ya utilizás.

## Versiones que no se deben cambiar

| Componente | Valor fijado |
|---|---|
| Minecraft Java | 1.20.1 |
| Forge | 47.4.28 |
| JDK | 17 de 64 bits |
| Gradle | 8.8 |
| ForgeGradle | declaración original: [6.0,6.2) |
| Mappings | official 1.20.1 |
| Resource pack format | 15 |

La declaración de ForgeGradle conserva exactamente el rango usado por el proyecto de referencia. Es un rango de resolución, no una versión puntual; no lo cambies por iniciativa propia. Si en el futuro se quiere fijar también esa dependencia transitiva, primero hay que identificar la versión exacta resuelta por una compilación conocida como correcta.

## Cómo compilar en Windows

1. Extraé esta carpeta.
2. Asegurate de tener JDK 17 de 64 bits instalado y que tanto `java` como `javac` apunten a Java 17.
3. Ejecutá `build.bat`.
4. En el primer uso, el BAT descarga Gradle 8.8 dentro de `.tools/`.
5. El JAR queda en `build/libs/`.
6. Ante un error, adjuntá `compilacion.log` al chat.

No se incluye Gradle Wrapper: se conserva el método del proyecto de referencia, que descarga y ejecuta Gradle 8.8 desde `build.bat`.

## Estructura

- `build.gradle`, `gradle.properties`, `settings.gradle`: configuración fija del entorno.
- `src/main/java/com/tadeovera/modbase/`: código Java.
- `src/main/resources/META-INF/mods.toml`: metadatos de Forge.
- `src/main/resources/pack.mcmeta`: metadatos de recursos.
- `INSTRUCCIONES_PARA_CADA_CHAT.md`: reglas obligatorias para cada conversación.

## Uso recomendado

Copiá esta carpeta para cada mod nuevo. En cada chat compartí el enlace de GitHub a esta plantilla, pegá las instrucciones de `INSTRUCCIONES_PARA_CADA_CHAT.md` y describí una sola funcionalidad.

No uses esta carpeta como si fuera el proyecto de Los Colgantes: es una base nueva y limpia. Los mods existentes deben conservarse por separado.
