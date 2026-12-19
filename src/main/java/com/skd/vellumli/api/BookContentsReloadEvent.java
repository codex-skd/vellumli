package com.skd.vellumli.api;

import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public class BookContentsReloadEvent {
	private final Identifier book;

	public BookContentsReloadEvent(Identifier book) {
		this.book = book;
	}

	public Identifier getBook() {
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
