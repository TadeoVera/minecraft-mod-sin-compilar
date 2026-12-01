# Animaciones de Los Colgantes 1.4.3

## Colgante

Editar `ColganteModel.setupAnim(...)`.

- `torso.xRot`: 0.16 rad (~9°) en reposo; 0.25 rad (~14°) en persecución; cerca de 0 al saltar.
- `neck.xRot`, `head.xRot`, `head.yRot`: retraso del cuello y seguimiento de la cabeza.
- `jaw.xRot`: respiración / apertura de mandíbula.
- `left_arm`, `right_arm`: balanceo largo de brazos.
- `left_forearm`, `right_forearm`: flexión de codos.
- `left_thigh`, `right_thigh`: fase de piernas.
- `left_shin`, `right_shin`: flexión de rodillas.
- `entity.isLatched()`: pose de enganche.

Los ángulos se expresan en radianes. `Mth.PI / 4.0F` equivale a 45 grados. `limbSwing` controla fase de paso y `limbSwingAmount` su intensidad. `ageInTicks` se puede usar para respiración o temblores.

## Penitente

Editar `PenitenteModel.setupAnim(...)`. La pose se mantiene encorvada y asimétrica: torso, cuello, mandíbula, brazos y piernas tienen movimientos separados. El cuello y la mandíbula usan `ageInTicks` para evitar una pose inmóvil; el avance se controla con `limbSwing` y `limbSwingAmount`.

## Texturas

- `src/main/resources/assets/colgantes/textures/entity/colgante.png`: atlas 128×128 del Colgante.
- `src/main/resources/assets/colgantes/textures/entity/penitente.png`: atlas 256×256 del Penitente.
- Las paletas actuales son piel cálida apagada con hematomas, capilares, poros y heridas. Conservá las dimensiones del atlas al editarlo para no desajustar las coordenadas UV del modelo.

## Consejos

1. Asigná los ángulos completos cada tick; evitá usar `+=`, porque acumula rotación.
2. Animá hombro y codo por separado, igual que cadera y rodilla.
3. Usá amplitudes pequeñas en reposo y más grandes al caminar.
4. Al modificar el modelo, mantené la jerarquía o actualizá las llamadas `getChild(...)`.
5. Respaldá el proyecto antes de reemplazar clases.
