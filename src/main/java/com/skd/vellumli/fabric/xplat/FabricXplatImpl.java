package com.skd.vellumli.fabric.xplat;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.recipe.v1.ingredient.DefaultCustomIngredients;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import com.skd.vellumli.api.BookContentsReloadEvent;
import com.skd.vellumli.api.BookDrawScreenEvent;
import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.common.book.PatchouliCompat;
import com.skd.vellumli.fabric.network.FabricNetworkHandler;
import com.skd.vellumli.xplat.IXplatAbstractions;
import com.skd.vellumli.xplat.XplatModContainer;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public class FabricXplatImpl implements IXplatAbstractions {
	private final Map<String, FabricXplatModContainer> modCache = new HashMap<>();

	@Override
	public void fireDrawBookScreen(Identifier book, Screen gui, int mouseX, int mouseY, float partialTicks, GuiGraphicsExtractor graphics) {
		BookDrawScreenEvent.EVENT.invoker().onDraw(new BookDrawScreenEvent(book, gui, mouseX, mouseY, partialTicks, graphics));
	}

	@Override
	public void fireBookReload(Identifier book) {
		BookContentsReloadEvent.EVENT.invoker().onReload(new BookContentsReloadEvent(book));
	}

	@Override
	public void sendReloadContentsMessage(MinecraftServer server) {
		FabricNetworkHandler.sendReloadBookContents(server);
	}

	@Override
	public void sendOpenBookGui(ServerPlayer player, Identifier book, @Nullable Identifier entry, int page) {
		FabricNetworkHandler.sendOpenBook(player, book, entry, page);
	}

	@Override
	public Collection<XplatModContainer> getAllMods() {
		List<XplatModContainer> ret = new ArrayList<>();
		for (var info : FabricLoader.getInstance().getAllMods()) {
			ret.add(getModContainer(info.getMetadata().getId()));
		}
		return ret;
	}

	@Override
	public XplatModContainer getModContainer(String modId) {
		return modCache.computeIfAbsent(modId, id -> new FabricXplatModContainer(
				FabricLoader.getInstance().getModContainer(id).orElseThrow()));
	}

	@Override
	public boolean isModLoaded(String modId) {
		return FabricLoader.getInstance().isModLoaded(modId);
	}

	@Override
	public boolean isDevEnvironment() {
		return FabricLoader.getInstance().isDevelopmentEnvironment();
	}

	@Override
	public boolean isPhysicalClient() {
		return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
	}

	@Override
	public void signalBooksLoaded() {
		if (isPhysicalClient()) {
			com.skd.vellumli.VellumliClient.signalBooksLoaded();
		}
	}

	@Override
	public boolean handleRecipeKeybind(int keyCode, int scanCode, @Nullable ItemStack stack) {
		if (!FabricLoader.getInstance().isModLoaded("jei")) {
			return false;
		}
		try {
			return (boolean) Class.forName("com.skd.vellumli.compat.jei.VellumliJeiPlugin")
					.getMethod("handleRecipeKeybind", int.class, int.class, ItemStack.class)
					.invoke(null, keyCode, scanCode, stack);
		} catch (ReflectiveOperationException e) {
			return false;
		}
	}

	@Override
	public Ingredient createComponentIngredient(ItemStack itemStack) {
		if (itemStack.getComponents().isEmpty()) {
			return Ingredient.of(itemStack.getItem());
		}
		return DefaultCustomIngredients.components(itemStack);
	}

	@Override
	public Ingredient createCompoundIngredient(Ingredient[] ingredients) {
		return DefaultCustomIngredients.any(ingredients);
	}

	@Override
	public <T extends Item> Holder<Item> registerItem(String name, Function<Item.Properties, T> factory, UnaryOperator<Item.Properties> operator) {
		Identifier id = Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, name);
		T item = factory.apply(operator.apply(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id))));
		Registry.register(BuiltInRegistries.ITEM, id, item);
		return BuiltInRegistries.ITEM.wrapAsHolder(item);
	}

	@Override
	public <T extends Item> Holder<Item> registerAliasItem(String name, Function<Item.Properties, T> factory, UnaryOperator<Item.Properties> operator) {
		Identifier id = Identifier.fromNamespaceAndPath(PatchouliCompat.PATCHOULI_NAMESPACE, name);
		T item = factory.apply(operator.apply(new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, id))));
		Registry.register(BuiltInRegistries.ITEM, id, item);
		return BuiltInRegistries.ITEM.wrapAsHolder(item);
	}
}
