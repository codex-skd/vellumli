package com.skd.vellumli;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.client.base.BookModel;
import com.skd.vellumli.client.base.ClientAdvancements;
import com.skd.vellumli.client.base.ClientTicker;
import com.skd.vellumli.client.base.PersistentData;
import com.skd.vellumli.client.book.BookContentResourceListenerLoader;
import com.skd.vellumli.client.book.BookReloadHook;
import com.skd.vellumli.client.book.ClientBookRegistry;
import com.skd.vellumli.client.handler.BookRightClickHandler;
import com.skd.vellumli.client.handler.TooltipHandler;
import com.skd.vellumli.common.book.BookRegistry;
import com.skd.vellumli.common.item.ItemModBook;
import com.skd.vellumli.common.item.PatchouliAliasItems;
import com.skd.vellumli.common.item.VellumliItems;

import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Client-side entry point for Vellumli (Forge), ported from the NeoForge client initializer.
 *
 * VELLUMLI NOTE: the in-world multiblock visualization is not ported, so those hooks are omitted.
 */
@Mod.EventBusSubscriber(modid = VellumliAPI.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class VellumliClient {
	private static final Lock BOOK_LOAD_LOCK = new ReentrantLock();
	private static final Condition BOOK_LOAD_CONDITION = BOOK_LOAD_LOCK.newCondition();
	private static boolean booksLoaded = false;

	public static void signalBooksLoaded() {
		BOOK_LOAD_LOCK.lock();
		booksLoaded = true;
		BOOK_LOAD_CONDITION.signalAll();
		BOOK_LOAD_LOCK.unlock();
	}

	private static List<ResourceLocation> getBookModels() {
		BOOK_LOAD_LOCK.lock();
		try {
			while (!booksLoaded) {
				BOOK_LOAD_CONDITION.awaitUninterruptibly();
			}
			return BookRegistry.INSTANCE.books.values().stream().map(b -> b.model).toList();
		} finally {
			BOOK_LOAD_LOCK.unlock();
		}
	}

	@SubscribeEvent
	public static void modelRegistry(ModelEvent.RegisterAdditional e) {
		getBookModels()
				.stream()
				.map(id -> new ModelResourceLocation(id, "standalone"))
				.forEach(e::register);

		ItemPropertyFunction prop = (stack, world, entity, seed) -> ItemModBook.getCompletion(stack);
		ResourceLocation completion = ResourceLocation.fromNamespaceAndPath(VellumliAPI.MOD_ID, "completion");
		ItemProperties.register(VellumliItems.BOOK, completion, prop);
		if (PatchouliAliasItems.ACTIVE && PatchouliAliasItems.GUIDE_BOOK != null) {
			ItemProperties.register(PatchouliAliasItems.GUIDE_BOOK, completion, prop);
		}
	}

	@SubscribeEvent
	public static void registerReloadListeners(RegisterClientReloadListenersEvent e) {
		e.registerReloadListener(BookContentResourceListenerLoader.INSTANCE);
		e.registerReloadListener(BookContentResourceListenerLoader.PATCHOULI_INSTANCE);
		e.registerReloadListener(BookReloadHook.INSTANCE);
	}

	@SubscribeEvent
	public static void onInitializeClient(FMLClientSetupEvent evt) {
		ClientBookRegistry.INSTANCE.init();
		PersistentData.setup();
		MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
			if (e.phase == TickEvent.Phase.END) {
				ClientTicker.endClientTick(Minecraft.getInstance());
			}
		});
		MinecraftForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> BookRightClickHandler.onRightClick(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec()));
		MinecraftForge.EVENT_BUS.addListener((TickEvent.RenderTickEvent e) -> {
			if (e.phase == TickEvent.Phase.START) {
				ClientTicker.renderTickStart(e.getTimer().getGameTimeDeltaPartialTick(false));
			} else {
				ClientTicker.renderTickEnd();
			}
		});
		MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> {
			ClientAdvancements.playerLogout();
		});
		MinecraftForge.EVENT_BUS.addListener((RenderTooltipEvent.Pre e) -> {
			TooltipHandler.onTooltip(e.getGraphics(), e.getItemStack(), e.getX(), e.getY());
		});
	}

	@SubscribeEvent
	public static void replaceBookModel(ModelEvent.ModifyBakingResult evt) {
		replaceBookModel(evt, ResourceLocation.fromNamespaceAndPath(VellumliAPI.MOD_ID, "guide_book"));
		if (PatchouliAliasItems.ACTIVE) {
			replaceBookModel(evt, PatchouliAliasItems.GUIDE_BOOK_ID);
		}
	}

	private static void replaceBookModel(ModelEvent.ModifyBakingResult evt, ResourceLocation itemId) {
		evt.getModels().computeIfPresent(
				ModelResourceLocation.inventory(itemId),
				(k, oldModel) -> new BookModel(oldModel, (model) -> Minecraft.getInstance().getModelManager().getModel(new ModelResourceLocation(model, "standalone")))
		);
	}
}
