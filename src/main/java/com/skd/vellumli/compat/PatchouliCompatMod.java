package com.skd.vellumli.compat;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import com.skd.vellumli.common.book.PatchouliCompat;

/**
 * Entry point of the second mod id {@code patchouli} declared in mods.toml. Forge requires an
 * {@link Mod}-annotated class for every declared mod id. It does nothing: all the work is done by Vellumli.
 */
@Mod(PatchouliCompat.PATCHOULI_NAMESPACE)
public class PatchouliCompatMod {
	public PatchouliCompatMod(FMLJavaModLoadingContext context) {}
}
