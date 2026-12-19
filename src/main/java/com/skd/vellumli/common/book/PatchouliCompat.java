package com.skd.vellumli.common.book;

import net.minecraft.resources.ResourceLocation;

import com.skd.vellumli.api.VellumliAPI;

import org.jetbrains.annotations.Nullable;

/**
 * Helpers for reading books written in the Patchouli layout. Ids in the
 * {@code patchouli} namespace are treated as their {@code vellumli} equivalent.
 */
public final class PatchouliCompat {

	public static final String PATCHOULI_NAMESPACE = "patchouli";

	private PatchouliCompat() {}

	/**
	 * @return the same id with namespace {@code vellumli} if it was {@code patchouli},
	 *         otherwise the id unchanged. {@code null} stays {@code null}.
	 */
	@Nullable
	public static ResourceLocation normalize(@Nullable ResourceLocation id) {
		if (id == null || !id.getNamespace().equals(PATCHOULI_NAMESPACE)) {
			return id;
		}
		return ResourceLocation.fromNamespaceAndPath(VellumliAPI.MOD_ID, id.getPath());
	}
}
