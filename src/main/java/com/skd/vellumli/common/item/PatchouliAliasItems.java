package com.skd.vellumli.common.item;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.common.book.PatchouliCompat;
import com.skd.vellumli.xplat.IXplatAbstractions;

import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

/**
 * Alias item and data component in the {@code patchouli} namespace, so that recipes written for
 * Patchouli ({@code patchouli:guide_book} with component {@code patchouli:book}) still load when
 * Patchouli is not installed. Registered only when the mod {@code patchouli} is NOT loaded, because
 * Patchouli registers these same ids itself and a duplicate would crash.
 */
public final class PatchouliAliasItems {

	public static final String NAMESPACE = PatchouliCompat.PATCHOULI_NAMESPACE;
	public static final String GUIDE_BOOK_PATH = "guide_book";
	public static final Identifier BOOK_COMPONENT_ID = Identifier.fromNamespaceAndPath(NAMESPACE, "book");

	public static final boolean ACTIVE = !isRealPatchouliLoaded();

	public static final DataComponentType<Identifier> BOOK_COMPONENT = DataComponentType.<Identifier>builder()
			.persistent(Identifier.CODEC)
			.networkSynchronized(Identifier.STREAM_CODEC)
			.build();

	public static final Holder<Item> GUIDE_BOOK = ACTIVE
			? IXplatAbstractions.INSTANCE.registerAliasItem(GUIDE_BOOK_PATH, ItemModBook::new, p -> p.stacksTo(1).component(DataComponents.ITEM_MODEL, Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, "guide_book")))
			: null;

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

	public static void init() {}

	public static void submitDataComponentRegistrations(BiConsumer<Identifier, DataComponentType<?>> consumer) {
		if (ACTIVE) {
			consumer.accept(BOOK_COMPONENT_ID, BOOK_COMPONENT);
		}
	}

	/**
	 * @return the registered {@code patchouli:book} component type (ours, or Patchouli's if it is
	 *         installed), or {@code null} if none is registered.
	 */
	@Nullable
	public static DataComponentType<?> getBookComponent() {
		return BuiltInRegistries.DATA_COMPONENT_TYPE.getValue(BOOK_COMPONENT_ID);
	}
}
