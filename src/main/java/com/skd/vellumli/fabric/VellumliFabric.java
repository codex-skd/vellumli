package com.skd.vellumli.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;

import com.skd.vellumli.Config;
import com.skd.vellumli.common.advancement.VellumliCriteriaTriggers;
import com.skd.vellumli.common.base.VellumliSounds;
import com.skd.vellumli.common.book.BookRegistry;
import com.skd.vellumli.common.command.OpenBookCommand;
import com.skd.vellumli.common.handler.LecternEventHandler;
import com.skd.vellumli.common.handler.ReloadContentsHandler;
import com.skd.vellumli.common.item.ItemModBook;
import com.skd.vellumli.common.item.PatchouliAliasItems;
import com.skd.vellumli.common.item.VellumliDataComponents;
import com.skd.vellumli.common.item.VellumliItems;
import com.skd.vellumli.fabric.network.FabricNetworkHandler;
import com.skd.vellumli.xplat.IXplatAbstractions;

public class VellumliFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Config.load();

		FabricNetworkHandler.registerPayloads();

		// Registries
		VellumliSounds.submitRegistrations((id, value) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, value));
		VellumliDataComponents.submitDataComponentRegistrations((id, value) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, value));
		VellumliCriteriaTriggers.submitTriggerRegistrations((id, value) -> Registry.register(BuiltInRegistries.TRIGGER_TYPES, id, value));

		// Item registration happens through IXplatAbstractions#registerItem while the
		// VellumliItems class is initialized.
		VellumliItems.init();

		// Patchouli compatibility: patchouli:book component and patchouli:guide_book alias item
		// (only registered when the real Patchouli is absent).
		PatchouliAliasItems.submitDataComponentRegistrations((id, value) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, value));
		PatchouliAliasItems.init();

		// Enable Fabric recipe sync for the vanilla recipe serializers so book recipe pages
		// can resolve recipes on the client.
		BuiltInRegistries.RECIPE_SERIALIZER.forEach(serializer -> {
			if (serializer.streamCodec() != null) {
				RecipeSynchronization.synchronizeRecipeSerializer(serializer);
			}
		});

		BookRegistry.INSTANCE.init();

		// Creative tabs
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SEARCH).register(output -> {
			BookRegistry.INSTANCE.books.values().forEach(b -> {
				if (!b.noBook) {
					output.accept(ItemModBook.forBook(b), CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
				}
			});
		});
		BookRegistry.INSTANCE.books.values().forEach(b -> {
			if (!b.noBook && b.creativeTab != null) {
				ResourceKey<CreativeModeTab> key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, b.creativeTab);
				CreativeModeTabEvents.modifyOutputEvent(key).register(output -> output.accept(ItemModBook.forBook(b)));
			}
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> OpenBookCommand.register(dispatcher));

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			var result = LecternEventHandler.rightClick(player, world, hand, hitResult);
			return result.consumesAction() ? result : InteractionResult.PASS;
		});

		ServerLifecycleEvents.SERVER_STARTED.register(server -> ReloadContentsHandler.dataReloaded(server));

		// ensure xplat impl loaded
		IXplatAbstractions.INSTANCE.toString();
	}
}
