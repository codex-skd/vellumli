package com.skd.vellumli.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.client.base.BookModel;
import com.skd.vellumli.client.base.ClientAdvancements;
import com.skd.vellumli.client.base.ClientRecipes;
import com.skd.vellumli.client.base.ClientTicker;
import com.skd.vellumli.client.base.PersistentData;
import com.skd.vellumli.client.book.BookContentResourceListenerLoader;
import com.skd.vellumli.client.book.BookReloadHook;
import com.skd.vellumli.client.book.ClientBookRegistry;
import com.skd.vellumli.client.handler.BookRightClickHandler;
import com.skd.vellumli.fabric.network.FabricNetworkHandler;

public class VellumliFabricClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		FabricNetworkHandler.registerClientReceivers();

		ClientBookRegistry.INSTANCE.init();
		PersistentData.setup();

		// Recipes synchronized by the server are kept in ClientRecipes for the book recipe pages.
		ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) -> ClientRecipes.INSTANCE.receivedRecipes(recipes.recipes()));

		// Replace the inventory model of vellumli:guide_book with a BookModel that resolves
		// the model of the book stored in the stack's data component.
		ModelLoadingPlugin.register(pluginContext -> {
			pluginContext.modifyItemModelAfterBake().register((model, context) -> {
				if (context.itemId().equals(Identifier.fromNamespaceAndPath(VellumliAPI.MOD_ID, "guide_book"))) {
					return new BookModel(model);
				}
				return model;
			});
		});

		// Reload listeners
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(BookContentResourceListenerLoader.ID, BookContentResourceListenerLoader.INSTANCE);
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(BookContentResourceListenerLoader.PATCHOULI_ID, BookContentResourceListenerLoader.PATCHOULI_INSTANCE);
		ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(BookReloadHook.ID, BookReloadHook.INSTANCE);
		ResourceLoader.get(PackType.CLIENT_RESOURCES).addListenerOrdering(BookContentResourceListenerLoader.ID, BookReloadHook.ID);
		ResourceLoader.get(PackType.CLIENT_RESOURCES).addListenerOrdering(BookContentResourceListenerLoader.PATCHOULI_ID, BookReloadHook.ID);

		// Ticks
		ClientTickEvents.END_CLIENT_TICK.register(ClientTicker::endClientTick);
		// LevelRenderEvents only fire while a world is rendering. Render tick start/end used to run
		// every frame (regardless of world state). This is a known limitation; adding a mixin is avoided as risky.
		LevelRenderEvents.START_MAIN.register(context -> ClientTicker.renderTickStart(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false)));
		LevelRenderEvents.END_MAIN.register(context -> ClientTicker.renderTickEnd());

		// Right click block (client)
		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> BookRightClickHandler.onRightClick(player, world, hand, hitResult));

		// Player disconnect
		ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> ClientAdvancements.playerLogout());
	}
}
