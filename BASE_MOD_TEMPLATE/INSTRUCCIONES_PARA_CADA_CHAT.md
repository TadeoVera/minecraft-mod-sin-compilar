# INSTRUCCIONES OBLIGATORIAS PARA TRABAJAR SOBRE ESTA BASE

Leé este archivo completo antes de modificar código.

## 1. Rol de este repositorio

Esta carpeta es la base canónica del proyecto. No es una invitación a rediseñar el mod ni a actualizar su entorno. Debés partir de su código y configuración reales, inspeccionar los archivos antes de editar y mantener la estructura existente.

## 2. Versiones BLOQUEADAS

No cambiar, actualizar, sustituir ni migrar por iniciativa propia:

- Minecraft: 1.20.1
- Forge: 47.4.28
- JDK: 17 de 64 bits
- Gradle: 8.8
- ForgeGradle: declaración [6.0,6.2), tal como está escrita en build.gradle
- Mappings: official 1.20.1
- Resource pack format: 15

No cambiar los archivos build.gradle, gradle.properties, settings.gradle ni build.bat salvo que la funcionalidad solicitada lo requiera directamente o el usuario lo ordene expresamente. Un error de compilación no autoriza a actualizar versiones. Primero diagnosticá el error dentro del entorno existente.

No agregar librerías, APIs, loaders ni dependencias nuevas sin autorización expresa. Si una funcionalidad no se puede hacer razonablemente con el entorno actual, explicá el motivo antes de introducir cambios de dependencias.

## 3. Alcance: UNA funcionalidad por chat

El usuario indicará una funcionalidad concreta. Implementá solamente esa funcionalidad.

- No agregues características que el usuario no pidió.
- No aproveches la tarea para rehacer otras partes.
- No cambies mecánicas, balance, controles, sonidos, modelos, texturas o efectos ajenos a la solicitud.
- No hagas refactors generales, limpiezas de código ni renombrados sin necesidad directa.
- No elimines ni reemplaces código existente solo porque preferís otra implementación.
- No inventes requisitos adicionales.
- No mezcles pedidos de otras conversaciones salvo que el usuario los incluya explícitamente en este chat.

Si una mejora secundaria parece conveniente, no la implementes: mencionála como sugerencia separada.

## 4. Antes de editar

1. Inspeccioná el proyecto y sus archivos relevantes.
2. Identificá la clase de entrada, eventos, registros y sistemas que intervienen.
3. Explicá brevemente cómo vas a implementar la funcionalidad pedida.
4. Indicá qué archivos concretos vas a crear o modificar.
5. Conservá todo archivo y comportamiento que no sea necesario tocar.

No supongas que el código está igual al de otra conversación: el repositorio compartido y sus archivos actuales son la fuente de verdad.

## 5. Reglas de implementación

- Integrá la funcionalidad en la arquitectura existente.
- Separá sistemas nuevos cuando tenga sentido, sin crear complejidad innecesaria.
- Registrá correctamente entidades, ítems, bloques, sonidos, eventos, modelos y recursos que realmente se utilicen.
- Incluí todos los recursos necesarios dentro del JAR.
- Evitá tareas por tick costosas, bucles globales innecesarios y operaciones repetidas sobre chunks.
- Respetá el lado lógico/servidor y el lado cliente de Forge.
- Mantené compatibilidad con el multijugador cuando corresponda.
- No simules funcionalidades: deben estar conectadas al juego y ser utilizables.
- No sustituyas una implementación real por placeholders o comentarios TODO.

## 6. Verificación y entrega

- Ejecutá la compilación con JDK 17 y Gradle 8.8 cuando el entorno disponible lo permita.
- No afirmes que compiló si no ejecutaste y verificaste la compilación.
- Si no podés compilar, explicá exactamente qué faltó y entregá el error real.
- Revisá que los recursos se empaqueten y que no haya referencias rotas.
- Entregá el proyecto completo, no solo fragmentos de código.
- Informá qué archivos cambiaste y qué hace cada cambio.
- No borres logs útiles antes de diagnosticar un fallo.

## 7. Protección del preset

La plantilla y sus versiones son la referencia. No normalices ni actualices el proyecto a versiones más nuevas por comodidad, tendencias o recomendaciones automáticas.

Si el usuario solicita explícitamente cambiar una versión, hacé únicamente el cambio autorizado y explicá las consecuencias.

## 8. Regla de prioridad

La solicitud explícita del usuario en el chat actual define la funcionalidad. Estas instrucciones limitan los cambios no solicitados, pero nunca deben impedir cumplir una orden expresa del usuario.

**Objetivo final:** agregar una funcionalidad concreta, mantener intacto todo lo demás y entregar un mod funcional compilable con el mismo entorno base.
