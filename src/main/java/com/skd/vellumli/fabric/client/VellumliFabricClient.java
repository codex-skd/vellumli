package com.skd.vellumli.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;

import com.skd.vellumli.VellumliClient;
import com.skd.vellumli.client.base.BookModel;
import com.skd.vellumli.client.base.ClientAdvancements;
import com.skd.vellumli.client.base.ClientTicker;
import com.skd.vellumli.client.base.PersistentData;
import com.skd.vellumli.client.book.BookContentResourceListenerLoader;
import com.skd.vellumli.client.book.BookReloadHook;
import com.skd.vellumli.client.book.ClientBookRegistry;
import com.skd.vellumli.client.handler.BookRightClickHandler;
import com.skd.vellumli.common.base.VellumliConfig;
import com.skd.vellumli.common.book.BookRegistry;
import com.skd.vellumli.common.item.ItemModBook;
import com.skd.vellumli.common.item.PatchouliAliasItems;
import com.skd.vellumli.common.item.VellumliItems;
import com.skd.vellumli.fabric.network.FabricNetworkHandler;

import java.util.concurrent.locks.ReentrantLock;

public class VellumliFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FabricNetworkHandler.registerClientReceivers();

		ClientBookRegistry.INSTANCE.init();
		PersistentData.setup();

		// Model loading
		ModelLoadingPlugin.register(pluginContext -> {
			pluginContext.addModels(VellumliClient.getBookModels());
			// Replace the inventory model of vellumli:guide_book with a BookModel that resolves per-book models.
			// Standalone book models are registered via addModels above and fetched from the ModelManager after bake.
			pluginContext.modifyModelAfterBake().register((original, context) -> {
				ModelResourceLocation id = context.topLevelId();
				if (id == null) {
					return original;
				}
				boolean isGuideBookInventory = "guide_book".equals(id.id().getPath()) && "inventory".equals(id.variant())
						&& ("vellumli".equals(id.id().getNamespace())
						|| (PatchouliAliasItems.ACTIVE && PatchouliAliasItems.GUIDE_BOOK_ID.equals(id.id())));
				if (isGuideBookInventory) {
					return new BookModel(original, modelId -> {
						Minecraft mc = Minecraft.getInstance();
						if (mc == null || mc.getModelManager() == null) {
							return original;
						}
						// addModels registers plain ResourceLocations as standalone models in 1.21.1.
						BakedModel standalone = mc.getModelManager().getModel(new ModelResourceLocation(modelId, "standalone"));
						if (standalone == null || standalone == mc.getModelManager().getMissingModel()) {
							standalone = mc.getModelManager().getModel(new ModelResourceLocation(modelId, "inventory"));
						}
						return (standalone == null || standalone == mc.getModelManager().getMissingModel()) ? original : standalone;
					});
				}
				return original;
			});
		});

		ResourceLocation completion = ResourceLocation.fromNamespaceAndPath("vellumli", "completion");
		ClampedItemPropertyFunction completionProp = (stack, world, entity, seed) -> ItemModBook.getCompletion(stack);
		ItemProperties.register(VellumliItems.BOOK, completion, completionProp);
		if (PatchouliAliasItems.ACTIVE && PatchouliAliasItems.GUIDE_BOOK != null) {
			ItemProperties.register(PatchouliAliasItems.GUIDE_BOOK, completion, completionProp);
		}

		// Reload listeners
		ResourceLocation bookContentId = ResourceLocation.fromNamespaceAndPath("vellumli", "book_content");
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
				new IdentifiedReloadListener(bookContentId, BookContentResourceListenerLoader.INSTANCE));
		ResourceLocation patchouliContentId = ResourceLocation.fromNamespaceAndPath("vellumli", "patchouli_book_content");
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
				new IdentifiedReloadListener(patchouliContentId, BookContentResourceListenerLoader.PATCHOULI_INSTANCE));
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
				new IdentifiedReloadListener(ResourceLocation.fromNamespaceAndPath("vellumli", "book_reload_hook"), BookReloadHook.INSTANCE, java.util.List.of(bookContentId, patchouliContentId)));

		// Ticks
		ClientTickEvents.END_CLIENT_TICK.register(client -> com.skd.vellumli.client.base.ClientTicker.endClientTick(client));
		// Note: WorldRenderEvents only fire while a world is rendering. In NeoForge, render tick start/end ran
		// every frame (regardless of world state). This is a known limitation; adding a mixin is avoided as risky.
		WorldRenderEvents.START.register(context -> ClientTicker.renderTickStart(context.tickCounter().getGameTimeDeltaPartialTick(false)));
		WorldRenderEvents.END.register(context -> ClientTicker.renderTickEnd());

		// Right click block (client)
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> BookRightClickHandler.onRightClick(player, world, hand, hitResult));

		// Player disconnect
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientAdvancements.playerLogout());

		// Signal books loaded handled in BookRegistry.init via xplat
	}
}
