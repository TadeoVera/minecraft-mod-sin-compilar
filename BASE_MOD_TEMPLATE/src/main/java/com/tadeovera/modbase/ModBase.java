package com.tadeovera.modbase;

import net.minecraftforge.fml.common.Mod;

/**
 * Punto de entrada mínimo requerido por Forge.
 * Se mantiene vacío intencionalmente: no contiene funcionalidades de juego.
 */
@Mod(ModBase.MOD_ID)
public class ModBase {
    public static final String MOD_ID = "modbase";

    public ModBase() {
        // Sin funciones: cada chat implementa desde cero únicamente el pedido actual.
    }
}
