package com.skd.vellumli;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.common.advancement.VellumliCriteriaTriggers;
import com.skd.vellumli.common.base.VellumliSounds;
import com.skd.vellumli.common.book.BookRegistry;
import com.skd.vellumli.common.command.OpenBookCommand;
import com.skd.vellumli.common.handler.LecternEventHandler;
import com.skd.vellumli.common.handler.ReloadContentsHandler;
import com.skd.vellumli.common.item.ItemModBook;
import com.skd.vellumli.common.item.PatchouliAliasItems;
import com.skd.vellumli.common.item.VellumliItems;
import com.skd.vellumli.forge.network.ForgeNetworkHandler;

/**
 * Main entry point for Vellumli (Forge 1.20.1).
 */
@Mod(VellumliAPI.MOD_ID)
public class Vellumli {
	public Vellumli() {
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		Config.setup();

		ForgeNetworkHandler.setupPackets();

		modBus.addListener((RegisterEvent evt) -> {
			evt.register(Registries.SOUND_EVENT, rh -> VellumliSounds.submitRegistrations(rh::register));
			evt.register(Registries.ITEM, rh -> {
				VellumliItems.submitItemRegistrations(rh::register);
				PatchouliAliasItems.submitItemRegistrations(rh::register);
			});
		});
		modBus.addListener((BuildCreativeModeTabContentsEvent evt) -> {
			BookRegistry.INSTANCE.books.values().forEach(b -> {
				if (!b.noBook) {
					ItemStack book = ItemModBook.forBook(b);
					if (evt.getTabKey() == CreativeModeTabs.SEARCH) {
						evt.accept(book);
					} else if (b.creativeTab != null && evt.getTabKey().location().equals(b.creativeTab)) {
						evt.accept(book);
					}
				}
			});
		});
		modBus.addListener((FMLCommonSetupEvent evt) -> { VellumliCriteriaTriggers.register(); BookRegistry.INSTANCE.init(); });
		MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> OpenBookCommand.register(e.getDispatcher()));
		MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> {
			var result = LecternEventHandler.rightClick(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec());
			if (result.consumesAction()) {
				e.setCanceled(true);
				e.setCancellationResult(result);
			}
		});
		MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) -> ReloadContentsHandler.dataReloaded(e.getServer()));
	}
}
