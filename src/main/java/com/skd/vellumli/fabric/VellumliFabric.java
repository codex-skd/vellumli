package com.skd.vellumli.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import com.skd.vellumli.Config;
import com.skd.vellumli.VellumliClient;
import com.skd.vellumli.api.VellumliAPI;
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
import com.skd.vellumli.fabric.xplat.FabricXplatImpl;
import com.skd.vellumli.xplat.IXplatAbstractions;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.world.item.CreativeModeTabs;

public class VellumliFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Config.load();

		FabricNetworkHandler.registerPayloads();

		// Registries
		VellumliSounds.submitRegistrations((id, value) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, value));
		VellumliDataComponents.submitDataComponentRegistrations((id, value) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, value));
		PatchouliAliasItems.submitDataComponentRegistrations((id, value) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, value));
		VellumliItems.submitItemRegistrations((id, value) -> Registry.register(BuiltInRegistries.ITEM, id, value));
		PatchouliAliasItems.submitItemRegistrations((id, value) -> Registry.register(BuiltInRegistries.ITEM, id, value));
		VellumliCriteriaTriggers.submitTriggerRegistrations((id, value) -> Registry.register(BuiltInRegistries.TRIGGER_TYPES, id, value));

		BookRegistry.INSTANCE.init();

		// Creative tabs
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SEARCH).register(entries -> {
			BookRegistry.INSTANCE.books.values().forEach(b -> {
				if (!b.noBook) {
					entries.accept(ItemModBook.forBook(b), net.minecraft.world.item.CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
				}
			});
		});
		BookRegistry.INSTANCE.books.values().forEach(b -> {
			if (!b.noBook && b.creativeTab != null) {
				ResourceKey<net.minecraft.world.item.CreativeModeTab> key = ResourceKey.create(Registries.CREATIVE_MODE_TAB, b.creativeTab);
				ItemGroupEvents.modifyEntriesEvent(key).register(entries -> {
					entries.accept(ItemModBook.forBook(b));
				});
			}
		});

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> OpenBookCommand.register(dispatcher));

		UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
			var result = LecternEventHandler.rightClick(player, world, hand, hitResult);
			if (result.consumesAction()) {
				return result;
			}
			return net.minecraft.world.InteractionResult.PASS;
		});

		ServerLifecycleEvents.SERVER_STARTED.register((MinecraftServer server) -> ReloadContentsHandler.dataReloaded(server));

		// ensure xplat impl loaded
		IXplatAbstractions.INSTANCE.toString();
	}
}
