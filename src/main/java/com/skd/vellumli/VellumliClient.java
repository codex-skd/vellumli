package com.skd.vellumli;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.skd.vellumli.api.VellumliAPI;
import com.skd.vellumli.client.base.ClientAdvancements;
import com.skd.vellumli.client.base.ClientTicker;
import com.skd.vellumli.client.base.PersistentData;
import com.skd.vellumli.client.book.BookContentResourceListenerLoader;
import com.skd.vellumli.client.book.BookReloadHook;
import com.skd.vellumli.client.book.ClientBookRegistry;
import com.skd.vellumli.client.handler.BookRightClickHandler;
import com.skd.vellumli.client.handler.TooltipHandler;

import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Client-side entry point for Vellumli (Forge).
 *
 * VELLUMLI NOTE: the in-world multiblock visualization is not ported, so those hooks are omitted.
 */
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

	private static List<Identifier> getBookModels() {
		BOOK_LOAD_LOCK.lock();
		try {
			while (!booksLoaded) {
				BOOK_LOAD_CONDITION.awaitUninterruptibly();
			}
			return com.skd.vellumli.common.book.BookRegistry.INSTANCE.books.values().stream().map(b -> b.model).toList();
		} finally {
			BOOK_LOAD_LOCK.unlock();
		}
	}

	/**
	 * Forge exposes no event for custom item model types or range-select properties, so they are put
	 * straight into the vanilla late-bound id mappers (which are only read when item definitions are parsed).
	 */
	private static void registerItemModelTypes() {
		try {
			putId(net.minecraft.client.renderer.item.ItemModels.class, com.skd.vellumli.client.base.BookModel.Unbaked.ID, com.skd.vellumli.client.base.BookModel.Unbaked.MAP_CODEC);
			putId(net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties.class, com.skd.vellumli.client.base.BookCompletionModelProperty.ID, com.skd.vellumli.client.base.BookCompletionModelProperty.MAP_CODEC);
		} catch (ReflectiveOperationException e) {
			VellumliAPI.LOGGER.error("Could not register Vellumli item model types", e);
		}
	}

	@SuppressWarnings("unchecked")
	private static void putId(Class<?> owner, Identifier id, com.mojang.serialization.MapCodec<?> codec) throws ReflectiveOperationException {
		java.lang.reflect.Field field = owner.getDeclaredField("ID_MAPPER");
		field.setAccessible(true);
		((net.minecraft.util.ExtraCodecs.LateBoundIdMapper<Identifier, Object>) field.get(null)).put(id, codec);
	}

	public VellumliClient(FMLJavaModLoadingContext context) {
		if (FMLEnvironment.dist != Dist.CLIENT) {
			return;
		}
		registerItemModelTypes();
		BusGroup modBusGroup = context.getModBusGroup();

		FMLClientSetupEvent.getBus(modBusGroup).addListener((FMLClientSetupEvent evt) -> {
			ClientBookRegistry.INSTANCE.init();
			PersistentData.setup();
		});

		RegisterClientReloadListenersEvent.BUS.addListener((RegisterClientReloadListenersEvent e) -> {
			e.registerReloadListener(BookContentResourceListenerLoader.INSTANCE);
			e.registerReloadListener(BookContentResourceListenerLoader.PATCHOULI_INSTANCE);
			e.registerReloadListener(BookReloadHook.INSTANCE);
		});

		TickEvent.ClientTickEvent.Post.BUS.addListener((TickEvent.ClientTickEvent.Post e) -> {
			ClientTicker.endClientTick(Minecraft.getInstance());
		});
		TickEvent.RenderTickEvent.Pre.BUS.addListener((TickEvent.RenderTickEvent.Pre e) -> {
			ClientTicker.renderTickStart(e.timer().getGameTimeDeltaPartialTick(false));
		});
		TickEvent.RenderTickEvent.Post.BUS.addListener((TickEvent.RenderTickEvent.Post e) -> {
			ClientTicker.renderTickEnd();
		});

		PlayerInteractEvent.RightClickBlock.BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> {
			var result = BookRightClickHandler.onRightClick(e.getEntity(), e.getLevel(), e.getHand(), e.getHitVec());
			if (result.consumesAction()) {
				e.setCancellationResult(result);
				return true;
			}
			return false;
		});
		ClientPlayerNetworkEvent.LoggingOut.BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientAdvancements.playerLogout());
		RenderTooltipEvent.Pre.BUS.addListener((RenderTooltipEvent.Pre e) -> TooltipHandler.onTooltip(e.getGraphics(), e.getItemStack(), e.getX(), e.getY()));
		RecipesUpdatedEvent.BUS.addListener((RecipesUpdatedEvent e) -> {
			// Recipe access API changed in 26.1; client-side recipe map access handled where needed.
		});
	}
}
