package com.skd.vellumli;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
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
import com.skd.vellumli.common.item.VellumliDataComponents;
import com.skd.vellumli.common.item.VellumliItems;
import com.skd.vellumli.forge.network.ForgeNetworkHandler;
import com.skd.vellumli.forge.xplat.ForgeXplatImpl;

/**
 * Main entry point for Vellumli (Forge).
 *
 * Registers the guide book item, the book data component, sounds, advancement triggers,
 * network payloads, datapack reload handling, the /open-vellumli-book command and the
 * lectern interaction handler.
 */
@Mod(VellumliAPI.MOD_ID)
public class Vellumli {
	public Vellumli(FMLJavaModLoadingContext context) {
		BusGroup modBusGroup = context.getModBusGroup();
		if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
			new VellumliClient(context);
		}
		Config.setup(context);

		ForgeNetworkHandler.setupPackets();

		ForgeXplatImpl.ITEMS.register(modBusGroup);
		ForgeXplatImpl.ALIAS_ITEMS.register(modBusGroup);
		VellumliItems.init();
		PatchouliAliasItems.init();

		RegisterEvent.getBus(modBusGroup).addListener((RegisterEvent evt) -> {
			evt.register(Registries.SOUND_EVENT, rh -> {
				VellumliSounds.submitRegistrations(rh::register);
			});
			evt.register(Registries.DATA_COMPONENT_TYPE, rh -> {
				VellumliDataComponents.submitDataComponentRegistrations(rh::register);
				PatchouliAliasItems.submitDataComponentRegistrations(rh::register);
			});
			evt.register(Registries.TRIGGER_TYPE, rh -> VellumliCriteriaTriggers.submitTriggerRegistrations(rh::register));
		});
		BuildCreativeModeTabContentsEvent.BUS.addListener((BuildCreativeModeTabContentsEvent evt) -> {
			BookRegistry.INSTANCE.books.values().forEach(b -> {
				if (!b.noBook) {
					ItemStack book = ItemModBook.forBook(b);
					if (evt.getTabKey() == CreativeModeTabs.SEARCH) {
						if (!evt.getEntries().contains(book)) {
							evt.accept(book, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
						}
					} else if (b.creativeTab != null) {
						if (evt.getTabKey().identifier().equals(b.creativeTab)) {
							evt.accept(book);
						}
					}
				}
			});
		});
		FMLCommonSetupEvent.getBus(modBusGroup).addListener((FMLCommonSetupEvent evt) -> BookRegistry.INSTANCE.init());
		RegisterCommandsEvent.BUS.addListener((RegisterCommandsEvent e) -> OpenBookCommand.register(e.getDispatcher()));
		PlayerInteractEvent.RightClickBlock.BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> {
			var result = LecternEventHandler.rightClick(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec());
			if (result.consumesAction()) {
				e.setCancellationResult(result);
				return true;
			}
			return false;
		});
		ServerStartedEvent.BUS.addListener((ServerStartedEvent e) -> ReloadContentsHandler.dataReloaded(e.getServer()));
	}
}
