package com.skd.vellumli.forge.xplat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.crafting.ingredients.CompoundIngredient;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.RegistryObject;

import com.skd.vellumli.VellumliClient;
import com.skd.vellumli.api.BookContentsReloadEvent;
import com.skd.vellumli.api.BookDrawScreenEvent;
import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.common.book.PatchouliCompat;
import com.skd.vellumli.forge.network.ForgeNetworkHandler;
import com.skd.vellumli.xplat.IXplatAbstractions;
import com.skd.vellumli.xplat.XplatModContainer;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class ForgeXplatImpl implements IXplatAbstractions {
	private final Map<String, ForgeXplatModContainer> modCache = new HashMap<>();
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, VellumliAPI.MOD_ID);
	public static final DeferredRegister<Item> ALIAS_ITEMS = DeferredRegister.create(Registries.ITEM, PatchouliCompat.PATCHOULI_NAMESPACE);

	@Override
	public void fireDrawBookScreen(Identifier book, Screen gui, int mouseX, int mouseY, float partialTicks, GuiGraphicsExtractor graphics) {
		BookDrawScreenEvent.BUS.post(new BookDrawScreenEvent(book, gui, mouseX, mouseY, partialTicks, graphics));
	}

	@Override
	public void fireBookReload(Identifier book) {
		BookContentsReloadEvent.BUS.post(new BookContentsReloadEvent(book));
	}

	@Override
	public void sendReloadContentsMessage(MinecraftServer server) {
		ForgeNetworkHandler.sendReloadBookContents(server);
	}

	@Override
	public void sendOpenBookGui(ServerPlayer player, Identifier book, @Nullable Identifier entry, int page) {
		ForgeNetworkHandler.sendOpenBook(player, book, entry, page);
	}

	@Override
	public Collection<XplatModContainer> getAllMods() {
		List<XplatModContainer> ret = new ArrayList<>();
		for (var info : ModList.getMods()) {
			ret.add(getModContainer(info.getModId()));
		}
		return ret;
	}

	@Override
	public XplatModContainer getModContainer(String modId) {
		return modCache.computeIfAbsent(modId, id -> new ForgeXplatModContainer(ModList.getModContainerById(id).orElseThrow()));
	}

	@Override
	public boolean isModLoaded(String modId) {
		return ModList.isLoaded(modId);
	}

	@Override
	public boolean isDevEnvironment() {
		return !FMLEnvironment.production;
	}

	@Override
	public boolean isPhysicalClient() {
		return FMLEnvironment.dist == Dist.CLIENT;
	}

	@Override
	public void signalBooksLoaded() {
		if (isPhysicalClient()) {
			VellumliClient.signalBooksLoaded();
		}
	}

	@Override
	public boolean handleRecipeKeybind(int keyCode, int scanCode, @Nullable ItemStack stack) {
		return false;
	}

	@Override
	public Ingredient createComponentIngredient(ItemStack itemStack) {
		return Ingredient.of(itemStack.getItem());
	}

	@Override
	public Ingredient createCompoundIngredient(Ingredient[] ingredients) {
		return CompoundIngredient.of(ingredients);
	}

	@Override
	public <T extends Item> Holder<Item> registerItem(String name, Function<Item.Properties, T> factory, UnaryOperator<Item.Properties> operator) {
		return lazyHolder(ITEMS.register(name, () -> factory.apply(operator.apply(new Item.Properties().setId(ITEMS.key(name))))));
	}

	@Override
	public <T extends Item> Holder<Item> registerAliasItem(String name, Function<Item.Properties, T> factory, UnaryOperator<Item.Properties> operator) {
		return lazyHolder(ALIAS_ITEMS.register(name, () -> factory.apply(operator.apply(new Item.Properties().setId(ALIAS_ITEMS.key(name))))));
	}

	/**
	 * Items are registered through an intrusive registry, so Forge only provides the holder of a
	 * RegistryObject after the registry event has run. Items are declared in static fields before that,
	 * so hand out a holder that resolves the real item (and its tags/components) on first use.
	 */
	private static Holder<Item> lazyHolder(RegistryObject<? extends Item> object) {
		return new LazyItemHolder(object);
	}

	private static final class LazyItemHolder extends Holder.Reference<Item> {
		private final RegistryObject<? extends Item> object;

		LazyItemHolder(RegistryObject<? extends Item> object) {
			super(Holder.Reference.Type.STAND_ALONE, BuiltInRegistries.ITEM, (net.minecraft.resources.ResourceKey<Item>) (net.minecraft.resources.ResourceKey<?>) object.getKey(), null);
			this.object = object;
		}

		private Holder.Reference<Item> real() {
			return object.get().builtInRegistryHolder();
		}

		@Override
		public Item value() {
			return object.get();
		}

		@Override
		public boolean isBound() {
			return object.isPresent();
		}

		@Override
		public boolean is(TagKey<Item> tag) {
			return real().is(tag);
		}

		@Override
		public Stream<TagKey<Item>> tags() {
			return real().tags();
		}

		@Override
		public boolean areComponentsBound() {
			return object.isPresent() && real().areComponentsBound();
		}

		@Override
		public DataComponentMap components() {
			return real().components();
		}
	}
}
