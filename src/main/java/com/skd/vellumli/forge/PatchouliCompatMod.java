package com.skd.vellumli.forge;

import net.minecraftforge.fml.common.Mod;

import com.skd.vellumli.common.book.PatchouliCompat;

/**
 * Empty entry point for the "patchouli" mod id declared in mods.toml.
 *
 * Forge requires every mod id in a jar to have an @Mod class. This one does nothing;
 * it only makes the Patchouli compatibility layer (mod id check + PatchouliAPI) load.
 */
@Mod(PatchouliCompat.PATCHOULI_NAMESPACE)
public class PatchouliCompatMod {
	public PatchouliCompatMod() {
	}
}
