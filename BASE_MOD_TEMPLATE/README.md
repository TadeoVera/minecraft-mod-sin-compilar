# Base vacía de mods — Minecraft Forge 1.20.1

Esta carpeta es una plantilla mínima para iniciar cada mod o funcionalidad desde cero.

**No contiene gameplay ni ejemplos:** no hay entidades, ítems, bloques, comandos, sonidos, modelos, texturas, eventos ni sistemas de ejemplo. Solo conserva la configuración técnica fija, los metadatos mínimos de Forge, una clase de entrada vacía obligatoria y las instrucciones para trabajar en chats nuevos sin depender del contexto de conversaciones anteriores.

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

La declaración ForgeGradle conserva el rango del proyecto de referencia. Es un rango de resolución, no una versión puntual. No modificarlo por iniciativa propia.

## Contenido intencionalmente mínimo

- Archivos Gradle: configuración del entorno.
- `build.bat`: comprueba JDK 17 y usa Gradle 8.8.
- `ModBase.java`: clase de entrada vacía para que Forge reconozca el mod. No implementa ninguna función.
- `mods.toml` y `pack.mcmeta`: metadatos mínimos.
- `INSTRUCCIONES_PARA_CADA_CHAT.md`: contexto técnico y reglas persistentes.
- `PROMPT_PARA_NUEVO_CHAT.txt`: mensaje para iniciar una tarea aislada.

## Compilar en Windows

1. Descargá o cloná esta carpeta.
2. Instalá JDK 17 de 64 bits y asegurate de que `java` y `javac` usen Java 17.
3. Ejecutá `build.bat`.
4. En el primer uso se descarga Gradle 8.8 dentro de `.tools/`.
5. El resultado queda en `build/libs/`.

No se incluye Gradle Wrapper; se conserva el método de compilación del proyecto de referencia.

## Uso

Compartí el enlace de esta carpeta con cada chat y pegá el contenido de `PROMPT_PARA_NUEVO_CHAT.txt`, completando el pedido de una única funcionalidad.

Cada chat debe comenzar desde esta base limpia y trabajar solo sobre el pedido de ese chat. No debe importar funciones ni decisiones de otros mods o conversaciones, salvo que las incluyas expresamente.

Para iniciar otro mod independiente, duplicá esta carpeta. No uses como punto de partida el código de Los Colgantes ni otros mods existentes.
