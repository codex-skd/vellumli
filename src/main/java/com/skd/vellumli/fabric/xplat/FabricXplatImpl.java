package com.skd.vellumli.fabric.xplat;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.api.EnvType;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import com.skd.vellumli.VellumliClient;
import com.skd.vellumli.api.BookContentsReloadEvent;
import com.skd.vellumli.api.BookDrawScreenEvent;
import com.skd.vellumli.fabric.network.FabricNetworkHandler;
import com.skd.vellumli.xplat.IXplatAbstractions;
import com.skd.vellumli.xplat.XplatModContainer;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FabricXplatImpl implements IXplatAbstractions {
	private final Map<String, FabricXplatModContainer> modCache = new HashMap<>();

	@Override
	public void fireDrawBookScreen(ResourceLocation book, Screen gui, int mouseX, int mouseY, float partialTicks, GuiGraphics graphics) {
		BookDrawScreenEvent.EVENT.invoker().onDraw(new BookDrawScreenEvent(book, gui, mouseX, mouseY, partialTicks, graphics));
	}

	@Override
	public void fireBookReload(ResourceLocation book) {
		BookContentsReloadEvent.EVENT.invoker().onReload(new BookContentsReloadEvent(book));
	}

	@Override
	public void sendReloadContentsMessage(MinecraftServer server) {
		FabricNetworkHandler.sendReloadBookContents(server);
	}

	@Override
	public void sendOpenBookGui(ServerPlayer player, ResourceLocation book, @Nullable ResourceLocation entry, int page) {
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
}
