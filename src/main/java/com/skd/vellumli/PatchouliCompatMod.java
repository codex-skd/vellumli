package com.skd.vellumli;

import net.minecraftforge.fml.common.Mod;

/**
 * Empty mod entry for the {@code patchouli} compatibility layer declared in {@code mods.toml}.
 * It only exists so Forge accepts the second mod id; all behaviour lives in Vellumli itself.
 */
@Mod(PatchouliCompatMod.MOD_ID)
public class PatchouliCompatMod {

	public static final String MOD_ID = "patchouli";

	public PatchouliCompatMod() {}
}
