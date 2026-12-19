package com.skd.vellumli.api;

import net.minecraft.resources.ResourceLocation;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public class BookContentsReloadEvent {
	private final ResourceLocation book;

	public BookContentsReloadEvent(ResourceLocation book) {
		this.book = book;
	}

	public ResourceLocation getBook() {
		return book;
	}

	public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
			listeners -> event -> {
				for (Listener listener : listeners) {
					listener.onReload(event);
				}
			});

	@FunctionalInterface
	public interface Listener {
		void onReload(BookContentsReloadEvent event);
	}
}
