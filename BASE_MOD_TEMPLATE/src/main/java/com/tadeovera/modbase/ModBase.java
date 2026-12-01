package com.tadeovera.modbase;

import net.minecraftforge.fml.common.Mod;

/**
 * Punto de entrada de la plantilla base.
 * Al crear un mod nuevo, mantener MOD_ID sincronizado con gradle.properties y mods.toml.
 */
@Mod(ModBase.MOD_ID)
public class ModBase {
    public static final String MOD_ID = "modbase";

    public ModBase() {
        // Registrar aquí únicamente los sistemas necesarios del mod.
    }
}
