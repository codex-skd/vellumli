package com.skd.vellumli.common.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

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
	public static final ResourceLocation GUIDE_BOOK_ID = ResourceLocation.fromNamespaceAndPath(NAMESPACE, GUIDE_BOOK_PATH);
	public static final ResourceLocation BOOK_COMPONENT_ID = ResourceLocation.fromNamespaceAndPath(NAMESPACE, "book");

	public static final boolean ACTIVE = !isRealPatchouliLoaded();

	public static final DataComponentType<ResourceLocation> BOOK_COMPONENT = DataComponentType.<ResourceLocation>builder()
			.persistent(ResourceLocation.CODEC)
			.networkSynchronized(ResourceLocation.STREAM_CODEC)
			.build();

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

	public static void submitDataComponentRegistrations(BiConsumer<ResourceLocation, DataComponentType<?>> consumer) {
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
		return BuiltInRegistries.DATA_COMPONENT_TYPE.getOptional(BOOK_COMPONENT_ID).orElse(null);
	}
}
