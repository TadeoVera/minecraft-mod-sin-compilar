# INSTRUCCIONES PARA TRABAJAR CON ESTA PLANTILLA

## 0. Identificación del proyecto: leer antes de hacer nada

El usuario te compartió el repositorio:

https://github.com/TadeoVera/minecraft-mod-sin-compilar

**El proyecto completo es la raíz de ese repositorio.** No busques una carpeta interna llamada `BASE_MOD_TEMPLATE`, porque la plantilla vive directamente en la raíz. Tampoco interpretes que el enlace apunta a un mod ya hecho.

Para descargarlo correctamente, se debe usar **Code → Download ZIP** desde la página principal o clonar el repositorio entero. Después de extraerlo, la carpeta correcta del proyecto es la que contiene directamente estos archivos: `build.gradle`, `settings.gradle`, `gradle.properties` y `build.bat`. Esa carpeta completa es la raíz del proyecto.

No trabajes únicamente con un archivo suelto, con la carpeta `src` ni con una subcarpeta arbitraria. Inspeccioná la totalidad de los archivos de configuración y el esqueleto fuente.

## 1. Qué contiene esta plantilla

Esta es una base vacía de Forge. No hay un mod terminado ni funcionalidades de ejemplo. Contiene solamente:
- Configuración del entorno de compilación.
- Metadatos mínimos para que Forge cargue un mod vacío.
- Una clase de entrada obligatoria con constructor vacío.
- Estas instrucciones y el prompt de inicio.

No hay entidades, ítems, bloques, sonidos, texturas, modelos, comandos, efectos, animaciones ni mecánicas de juego. **No inventes que existen y no agregues sistemas de ejemplo.**

## 2. Entorno BLOQUEADO

No cambiar, actualizar, sustituir ni migrar por iniciativa propia:
- Minecraft Java: 1.20.1
- Forge: 47.4.28
- JDK: 17 de 64 bits
- Gradle: 8.8
- ForgeGradle: declaración `[6.0,6.2)` en `build.gradle`
- Mappings: `official` 1.20.1
- Resource pack format: 15

ForgeGradle está declarado como un rango de resolución, igual que en el proyecto de referencia. No cambiarlo ni fijar otra versión por iniciativa propia.

No cambiar `build.gradle`, `gradle.properties`, `settings.gradle` ni `build.bat`, salvo que el usuario lo ordene expresamente o la funcionalidad pedida no pueda implementarse de otra manera. Un error de compilación no autoriza a actualizar versiones: primero diagnosticálo dentro del entorno actual.

No agregar dependencias, librerías, APIs ni loaders nuevos sin autorización expresa. Si una función parece requerir una dependencia adicional, explicá el motivo antes de agregarla.

## 3. Un chat = un mod independiente

El pedido de este chat define el único mod que se debe construir.

- Empezá desde una copia nueva de esta plantilla vacía.
- Implementá únicamente la funcionalidad solicitada en esta conversación.
- El resultado debe ser un mod independiente, con su propio identificador, nombre y recursos.
- No lo conviertas en una continuación de Los Colgantes, Flashbeam ni ningún otro proyecto anterior.
- No importes código, sonidos, texturas, modelos, archivos o decisiones de otras conversaciones.
- No unas funcionalidades de distintos chats en un mismo mod.
- No agregues características que el usuario no haya pedido.
- No hagas refactors, limpiezas, renombrados o mejoras generales ajenas al pedido.

Si el usuario expresa que esta conversación debe continuar un mod ya existente, pedile que proporcione ese proyecto concreto. No asumas que el repositorio base contiene ese mod.

## 4. Alcance y criterio de implementación

Desarrollá la funcionalidad pedida de forma completa y real. Podés crear las clases, registros y recursos técnicos indispensables para que esa única funcionalidad funcione; eso no autoriza a sumar características independientes.

Antes de editar:
1. Identificá el pedido exacto.
2. Inspeccioná los archivos completos relevantes.
3. Resumí brevemente la solución y los archivos que vas a crear o modificar.
4. No agregues elementos que no sean necesarios para ese pedido.

Durante la implementación:
- Integrá correctamente el código con Forge 1.20.1.
- Respetá la separación entre cliente y servidor.
- Considerá multijugador cuando corresponda.
- Registrá correctamente solo los componentes que la función necesite.
- Incluí en el JAR todos los recursos realmente utilizados.
- Evitá operaciones costosas por tick y trabajo innecesario en chunks.
- No dejes pseudocódigo, placeholders ni comentarios TODO en lugar de la función solicitada.

Si detectás una mejora adicional, no la implementes: informala como sugerencia separada.

## 5. Repositorio original y entregables

El repositorio de GitHub es una **plantilla maestra limpia**, no el lugar para acumular mods terminados.

Trabajá sobre una copia independiente descargada/clonada. No subas commits, no modifiques la plantilla maestra ni reemplaces sus archivos con el mod final, salvo que el usuario lo solicite expresamente.

Entregá el proyecto completo e independiente de esta conversación, no solamente fragmentos de código. Incluí los archivos fuente, recursos requeridos y configuración necesaria para compilar.

## 6. Compilación y verificación

- Usá JDK 17 de 64 bits y Gradle 8.8.
- Ejecutá `build.bat` o el equivalente con ese entorno cuando esté disponible.
- No afirmes que compiló si no ejecutaste y verificaste la compilación.
- Si no podés compilar, indicá exactamente qué faltó y no inventes un resultado exitoso.
- Revisá que los recursos se empaqueten y que no queden referencias rotas.
- Informá qué archivos creaste/modificaste y qué hace cada uno.
- Conservá el log de error si la compilación falla.

## 7. Regla de prioridad

La plantilla fija el entorno técnico. El usuario de este chat define el mod y su funcionalidad. No hay contexto heredado de otros chats: trabajá exclusivamente con lo que el usuario describa aquí y con los archivos reales de esta plantilla.

**Objetivo:** entregar un mod individual, funcional y compilable, creado desde esta base vacía, sin cambiar versiones ni agregar funciones no solicitadas.
