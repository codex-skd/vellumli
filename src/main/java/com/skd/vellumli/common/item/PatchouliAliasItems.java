package com.skd.vellumli.common.item;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import com.skd.vellumli.common.book.PatchouliCompat;
import com.skd.vellumli.xplat.IXplatAbstractions;

import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

/**
 * Alias item in the {@code patchouli} namespace, so that recipes and loot written for
 * Patchouli ({@code patchouli:guide_book} with NBT {@code patchouli:book}) still load when
 * Patchouli is not installed. Registered only when the mod {@code patchouli} is NOT loaded,
 * because Patchouli registers this same id itself and a duplicate would crash.
 */
public final class PatchouliAliasItems {

	public static final String NAMESPACE = PatchouliCompat.PATCHOULI_NAMESPACE;
	public static final String GUIDE_BOOK_PATH = "guide_book";
	public static final ResourceLocation GUIDE_BOOK_ID = new ResourceLocation(NAMESPACE, GUIDE_BOOK_PATH);

	public static final boolean ACTIVE = !isRealPatchouliLoaded();

	@Nullable
	public static final Item GUIDE_BOOK = ACTIVE ? new ItemModBook() : null;

	private PatchouliAliasItems() {}

	/**
	 * True only for the real Patchouli. The Vellumli Patchouli Bridge also uses the mod id
	 * {@code patchouli}, but it does not register items, so the alias must stay active with it.
	 */
	private static boolean isRealPatchouliLoaded() {
		if (!IXplatAbstractions.INSTANCE.isModLoaded(NAMESPACE)) {
			return false;
		}
		try {
			Class.forName("vazkii.patchouli.common.item.PatchouliItems", false, PatchouliAliasItems.class.getClassLoader());
			return true;
		} catch (ClassNotFoundException | LinkageError e) {
			return false;
		}
	}

	public static void submitItemRegistrations(BiConsumer<ResourceLocation, Item> consumer) {
		if (ACTIVE && GUIDE_BOOK != null) {
			consumer.accept(GUIDE_BOOK_ID, GUIDE_BOOK);
		}
	}
}
