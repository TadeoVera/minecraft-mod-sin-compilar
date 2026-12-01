# Verificación — Los Colgantes 1.6.0

## Cambios de esta versión
- La onda vuelve a centrarse en el jugador al entrar en otro chunk; así continúa durante la exploración y vuelve a revisar el área alrededor del jugador.
- Los chunks no cargados no se fuerzan a cargar ni se procesan.
- El presupuesto se redujo a 24 columnas por jugador y tick para repartir el coste de escanear altura completa.
- Cada columna se escanea desde el fondo hasta el límite superior del mundo: suelo, subsuelo, paredes, techos, troncos, hojas y estructuras compatibles.
- Se añaden variantes oscuras para tablones, ladrillos, piedra labrada, arenisca y algunos cristales.
- Se preservan bloques con block entity (cofres, hornos, máquinas y similares) y se respeta la edición del jugador al restaurar.
- Los animales pasivos no domesticados del Overworld se corrompen por la noche: conservan su entidad y datos, ganan objetivos de ataque cuerpo a cuerpo, más velocidad, daño y partículas de ceniza/humo.
- Los animales domesticados quedan excluidos.
- Se mantienen los sistemas existentes de cámara, retícula, sonidos, Colgante y Penitente.

## Compatibilidad objetivo
- Minecraft 1.20.1
- Forge 47.4.28
- JDK 17

## Pruebas pendientes
- Compilar con ForgeGradle y JDK 17.
- Probar el coste de escanear columnas completas en mundos con altura personalizada y con varios jugadores.
- Probar la IA de cada familia de animales y su comportamiento al descargar/recargar chunks.
- Verificar restauración al amanecer y después de reiniciar el servidor.

Esta rama contiene cambios de código fuente. No se ejecutó una compilación Forge ni una sesión real del juego en este entorno.
