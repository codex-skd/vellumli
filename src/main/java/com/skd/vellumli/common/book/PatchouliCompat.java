package com.skd.vellumli.common.book;

import net.minecraft.resources.Identifier;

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
	public static Identifier normalize(@Nullable Identifier id) {
		if (id == null || !id.getNamespace().equals(PATCHOULI_NAMESPACE)) {
			return id;
		}
		return Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, id.getPath());
	}
}
