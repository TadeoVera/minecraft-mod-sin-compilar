# CONTEXTO TÉCNICO Y REGLAS OBLIGATORIAS PARA CADA CHAT

Este documento existe para que puedas trabajar sin historial de otras conversaciones. Leelo completo antes de modificar el repositorio. El estado actual de los archivos de esta carpeta es la única fuente de verdad del proyecto.

## 1. Qué es esta carpeta

Es una base vacía para iniciar un mod desde cero.

No contiene funcionalidades de juego ni ejemplos. La única clase Java, `ModBase.java`, es el punto de entrada mínimo requerido para que Forge reconozca el mod. Su constructor está vacío deliberadamente.

No hay que conservar ni recrear sistemas de Los Colgantes, linterna, terror, entidades, efectos ambientales ni ningún otro proyecto anterior. No asumas que existen.

## 2. Entorno BLOQUEADO

No cambiar, actualizar, sustituir ni migrar por iniciativa propia:

- Minecraft Java: 1.20.1
- Forge: 47.4.28
- JDK: 17 de 64 bits
- Gradle: 8.8
- ForgeGradle: declaración `[6.0,6.2)` en `build.gradle`
- Mappings: `official` 1.20.1
- Resource pack format: 15

ForgeGradle está declarado con un rango, igual que en el proyecto de referencia. No resolverlo a otro rango ni fijar una versión distinta por iniciativa propia.

No cambiar `build.gradle`, `gradle.properties`, `settings.gradle` ni `build.bat`, salvo que el usuario lo ordene expresamente o la funcionalidad solicitada sea imposible sin un cambio. Un error de compilación no autoriza una actualización: primero diagnosticá el error dentro del entorno existente.

No agregar librerías, APIs, loaders ni dependencias nuevas sin autorización expresa. Si una función requiere una dependencia externa, explicá por qué y esperá autorización antes de agregarla.

## 3. Alcance: un pedido por chat

El usuario va a describir una funcionalidad concreta. Implementá solamente esa funcionalidad.

- No agregues características que el usuario no pidió.
- No adelantes ideas de otros chats.
- No inventes requisitos ni sistemas auxiliares.
- No hagas refactors generales, limpiezas, renombrados o mejoras estéticas que no sean necesarios.
- No generes entidades, sonidos, texturas, menús, comandos ni otros recursos si no forman parte del pedido.
- Si una mejora secundaria parece conveniente, no la implementes: mencionála aparte.

El alcance lo define exclusivamente el pedido del chat actual.

## 4. Antes de escribir código

1. Inspeccioná la estructura y los archivos existentes.
2. Identificá qué necesita la funcionalidad solicitada.
3. Resumí brevemente el enfoque.
4. Enumerá los archivos que vas a crear o modificar.
5. No agregues archivos ni sistemas no relacionados.

No supongas que tenés contexto de otras conversaciones. No digas que recordás decisiones anteriores si no aparecen en este repositorio o en el pedido actual.

## 5. Implementación

- Escribí la funcionalidad real, integrada con Forge 1.20.1.
- Mantené el proyecto simple; no agregues arquitectura innecesaria.
- Registrá recursos y componentes solo cuando los requiera el pedido.
- Incluí en el JAR todos los recursos usados por la función.
- Respetá la separación entre lógica de servidor y cliente.
- Considerá multijugador cuando corresponda.
- Evitá tareas por tick costosas y operaciones repetidas sobre chunks.
- No dejes pseudocódigo, placeholders ni TODOs en lugar de la funcionalidad pedida.

La clase de entrada vacía puede ampliarse o complementarse solo en la medida necesaria para implementar la función solicitada.

## 6. Verificación y entrega

- Compilá con JDK 17 y Gradle 8.8 cuando el entorno lo permita.
- No afirmes que compiló si no ejecutaste y verificaste la compilación.
- Si no podés compilar, informá la limitación y entregá el error real.
- Revisá que los recursos se empaqueten y que no haya referencias rotas.
- Entregá el proyecto completo, no solo fragmentos.
- Informá qué archivos creaste o cambiaste y qué hace cada uno.
- No borres logs útiles antes de diagnosticar un fallo.

## 7. Regla final

La plantilla establece el entorno; el usuario establece la funcionalidad. Conservá las versiones, empezá desde el esqueleto vacío e implementá únicamente el pedido actual.

Solo el usuario puede autorizar cambios de alcance, dependencias o versiones.
