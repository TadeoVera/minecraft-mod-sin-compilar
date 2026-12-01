# Modelos y animaciones propios — Los Colgantes 1.4.3

Esta carpeta documenta cómo reemplazar los dos modelos sin perder la IA, los sonidos ni el sistema de agarre.

## Colgante: humanoide alto y demacrado

La silueta actual no representa un wendigo ni un ciervo: no tiene astas, cuernos, hocico animal ni pezuñas. Es una criatura humanoide de cráneo alargado y liso, cuencas profundas, mandíbula estrecha, torso angosto, brazos largos con manos de dedos finos y piernas delgadas con pies articulados. Mantiene el estilo de bloques compatible con Minecraft.

Archivos:
- Modelo: `src/main/java/com/santy/colgantes/client/ColganteModel.java`
- Textura: `src/main/resources/assets/colgantes/textures/entity/colgante.png` (128 × 128)
- Renderer: `src/main/java/com/santy/colgantes/client/ColganteRenderer.java`

La postura usa una inclinación frontal moderada: aproximadamente 9 grados en reposo y 14 grados al perseguir, no los 45 grados de la versión anterior. El torso conserva una leve respiración y movimiento asimétrico, con una pose diferente al saltar o quedar adherido al jugador.

### Jerarquía de articulaciones del Colgante

```text
root
└── torso
    ├── pelvis
    │   ├── left_thigh -> left_knee -> left_shin -> left_ankle -> left_foot -> toes
    │   └── right_thigh -> right_knee -> right_shin -> right_ankle -> right_foot -> toes
    ├── neck -> head -> jaw / eye sockets / nose ridge
    ├── left_arm -> left_elbow -> left_forearm -> left_wrist -> left_claws
    └── right_arm -> right_elbow -> right_forearm -> right_wrist -> right_claws
```

Si cambiás un nombre, actualizá también `getChild(...)` en el constructor de `ColganteModel` y el código de animación `setupAnim(...)`.

## Penitente: humanoide mutado

Archivos:
- Modelo: `src/main/java/com/santy/colgantes/client/PenitenteModel.java`
- Textura: `src/main/resources/assets/colgantes/textures/entity/penitente.png` (256 × 256)
- Renderer: `src/main/java/com/santy/colgantes/client/PenitenteRenderer.java`

La silueta usa una cabeza más estrecha y alargada, cuello estirado, cuencas asimétricas, boca vertical abierta y dientes irregulares. El torso es más estrecho, con costillas y masas de tejido desparejas; los brazos cuelgan largos y fibrosos. La postura se inclina hacia delante y la mandíbula se mueve de forma inquieta.

### Jerarquía principal del Penitente

```text
root
└── body
    ├── neck -> head -> jaw
    ├── right_arm -> right_elbow -> right_forearm -> right_hand -> right_fingers
    ├── left_arm -> left_elbow -> left_forearm -> left_hand -> left_fingers
    ├── right_leg -> right_knee -> right_shin -> right_foot
    └── left_leg -> left_knee -> left_shin -> left_foot
```

## Flujo con Blockbench

1. Creá un proyecto de tipo **Minecraft Entity**.
2. Usá el tamaño de atlas indicado para la criatura (128² Colgante, 256² Penitente).
3. Poné cada pivote justo donde debe doblarse: hombro, codo, muñeca, cadera, rodilla y tobillo.
4. Exportá las cajas y pivotes como referencia y trasladalos a la clase Java correspondiente.
5. Conservá las clases, `LAYER_LOCATION`, el constructor, `createBodyLayer()` y `renderToBuffer()`.
6. Reemplazá la textura PNG en su ruta exacta.
7. Ejecutá `build.bat` y probá primero en una copia del mundo.

El modelo actual usa `EntityModel` vanilla. Un JSON de animación exportado por Blockbench no se reproduce automáticamente; para cargar clips JSON habría que añadir una biblioteca compatible con Forge 1.20.1 y adaptar el código de cada entidad.
