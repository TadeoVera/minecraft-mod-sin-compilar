# Verificación — Los Colgantes 1.5.0

## Cambios 1.5.0
- Onda radial determinista desde la posición inicial de cada jugador al comenzar la noche.
- Disco de 96 bloques de radio, ordenado del centro hacia el borde; 240 columnas por jugador y por tick.
- Sin selección aleatoria ni escarcha aislada al 3,5%: la nieve cubre todas las superficies aptas que procesa la onda.
- Altura del terreno calculada sin confundir las copas de hojas con el suelo; hierba y flores se retiran de la superficie para despejar la cobertura.
- Hierba nevada, tierra/podzol, piedra a pizarra profunda, roca a toba, grava/arena a suelo de almas, agua fuente a hielo, troncos a madera oscura y hojas a abeto.
- Niebla exterior azul carbón, gamma ambiental 0.11 y mayor distancia de visibilidad que en 1.4.9.
- Restauración gradual al amanecer: hasta 2.500 bloques por tick. Los cambios que haya hecho el jugador se respetan.
- La retícula y el sistema de apuntado no fueron modificados.

## Compatibilidad objetivo
- Minecraft 1.20.1
- Forge 47.4.28
- JDK 17

## Pruebas pendientes
- Compilar con ForgeGradle y JDK 17.
- Verificar en una sesión real la velocidad de la onda, cobertura en distintos biomas y rendimiento con varios jugadores.
- Verificar restauración al amanecer, en chunks descargados y durante el cierre del servidor.

La compilación de Forge y una sesión real dentro del juego no se ejecutaron en este entorno.
