# Los Colgantes 1.5.0 — Forge 1.20.1

Mod de horror de supervivencia para Minecraft Java 1.20.1 y Forge 47.4.28.

## Requisitos
- JDK 17 de 64 bits.
- Conexión a Internet durante la primera compilación para descargar Gradle 8.8 y las dependencias ForgeGradle.
- Forge 1.20.1 - 47.4.28 instalado en el cliente.

## Compilar
1. Extraé la carpeta completa.
2. Ejecutá `build.bat`.
3. Si termina correctamente, el JAR estará en `build/libs/colgantes-1.5.0.jar`.
4. Poné ese JAR en `.minecraft/mods` y quitá las versiones antiguas del mismo mod.

El registro de compilación queda en `compilacion.log`.

## Novedades 1.5.0
- La transformación nocturna ahora es una onda real: parte de la posición de cada jugador y completa el área desde el centro hacia afuera, sin muestreo de columnas al azar.
- Radio de 96 bloques por jugador (192 de diámetro). El frente procesa 240 columnas por tick para completar la zona en pocos segundos, según los chunks cargados.
- El suelo se localiza ignorando las copas de los árboles; también se limpian hierbas y flores de la superficie para que la nieve no quede tapada.
- Cobertura de nieve uniforme en superficies aptas; hierba con textura nevada, suelos y rocas oscurecidos, agua congelada y follaje cambiado a hojas de abeto.
- Niebla exterior más fría y azul carbón, gamma ambiental más baja y distancia de niebla más amplia para conservar visibilidad de la linterna.
- La restauración al amanecer se reparte entre varios ticks para evitar un pico grande de trabajo en el servidor. Los cambios del jugador siguen respetándose.
- Se mantiene intacta la retícula de la versión anterior.

## Novedades 1.4.8 (histórico)
- Crosshair reconstruida con cuatro brazos geométricamente idénticos (misma separación en horizontal y vertical), grosor de 2 px y sin punto central.
- Mayor detección: Colgantes inician persecución hasta 64 bloques y la mantienen hasta 72; el Penitente usa FOLLOW_RANGE 128.
- En la noche, el terreno cercano empieza a mutar progresivamente: pasto/tierra, piedra, arena, agua, troncos y follaje pasan a variantes más frías y corruptas; aparecen vetas raras de hielo compacto y hielo azul en la roca.
- La mutación anterior crecía hasta 42 bloques por jugador y tenía escarcha dispersa; fue reemplazada en 1.5.0 por una onda continua con nieve extendida.
- Los bloques cambiados se registran y se restauran al amanecer o al cerrar limpiamente el servidor. Si el jugador modifica un bloque durante la noche, el mod no lo pisa al restaurar.
- La conversión es temporal, pero puede afectar construcciones cercanas hechas con los mismos bloques vanilla que usa el terreno; se recomienda hacer copia de seguridad del mundo.
- La niebla de la versión anterior tenía una distancia final de 17 bloques en exterior y 22 en cuevas.
- La paleta de niebla anterior era más neutra y menos fría.
- En 1.5.0 la gamma ambiental mínima se redujo a 0.11 para una noche más sombría.
- No se añadió una dependencia directa de Flashbeam: la niebla de Minecraft sigue siendo una mezcla por distancia y no puede abrirse en forma de cono de luz sin integración con el mod de linterna o un shader compatible.

## Novedades 1.4.6
- Retícula ajustada con redondeo del punto de apuntado y cuatro marcas construidas con separación, longitud y grosor idénticos; el centro queda vacío.
- Niebla algo más alejada que en 1.4.5: 9.5 bloques en exterior y 12.5 en cuevas durante la noche.
- Niebla más oscura y fría para reforzar la visibilidad del haz de linterna.
- Oscurecimiento ambiental temporal: la gamma baja durante la noche y en cuevas sin luz de bloque, y vuelve al valor original al salir de esas condiciones o desconectarse.
- No requiere ni modifica un mod de linterna específico; la prueba de contraste debe hacerse con la linterna instalada por separado.

## Novedades 1.4.4
- Apuntado de tercera persona desde el origen real de la cámara. La retícula permanece centrada y representa ese mismo rayo.
- El rayo suma el tramo cámara-ojos del jugador al alcance normal, descontando la separación lateral del hombro para no aumentar artificialmente el alcance efectivo.
- La selección de entidades y bloques usa el mismo rayo al atacar, interactuar o elegir un bloque.
- Retícula de cuatro marcas separadas, sin punto central.
- Texturas orgánicas en tonos de piel para ambas criaturas, con variación de color, hematomas, venas finas, poros y cicatrices.
- Rediseño del Penitente: cabeza más estrecha y alargada, cuencas desiguales, boca vertical abierta, dientes irregulares y anatomía más encorvada y fibrosa. Se elimina la cara de estatua cuadrada.

## Novedades 1.4.2
- Cámara de hombro invertida al lado correcto: el personaje queda a la izquierda del centro.
- Mira minimalista para la cámara de hombro.
- El Colgante pierde las astas/cuernos y el hocico de ciervo.

## Novedades 1.4.1
- Cámara en tercera persona tipo hombro, acercamiento gradual al esprintar y movimiento sutil al caminar/correr.
- La cámara reduce el desplazamiento lateral cuando detecta una pared cercana.

## Novedades 1.4.0
- Modelos articulados para el Colgante y el Penitente.
- Sonidos personalizados por evento, con variaciones aleatorias y carpetas editables en `CUSTOM_SONIDOS`.

## Personalización
- `CUSTOM_SONIDOS/`: copia editable de los OGG. La copia que Forge empaqueta está en `src/main/resources/assets/colgantes/sounds/`; al reemplazar un audio, actualizá ambas.
- `CUSTOMIZACION_MODELOS/`: guías para editar modelos y animaciones.
- Modelos Java: `src/main/java/com/santy/colgantes/client/ColganteModel.java` y `PenitenteModel.java`.
- Texturas: `src/main/resources/assets/colgantes/textures/entity/`.

## Controles
- `V`: alterna cámara cinematográfica y primera persona. La cámara de hombro, el apuntado desde cámara y la retícula se aplican cuando está activa.
- Clic izquierdo repetido: forcejea para quitarte los Colgantes adheridos.

Hacé una copia de seguridad de tus mundos antes de actualizar el mod.


## Transición del mundo congelado (1.5.0)
- La noche lanza una onda centrada en la posición de cada jugador.
- El frente cubre el disco hasta 96 bloques de radio, sin columnas escogidas al azar.
- La superficie apta queda cubierta de nieve, con suelos oscuros, agua congelada y vegetación más apagada.
- Los cambios son temporales y se restauran progresivamente al amanecer, sin pisar bloques que el jugador haya editado.
- Los Colgantes detectan desde más lejos (inicio de persecución 64 bloques; continuidad 72).
- El Penitente tiene un radio de seguimiento de 128 bloques.
- La retícula utiliza cuatro brazos con geometría rectangular rotacionalmente simétrica y sin punto central.
