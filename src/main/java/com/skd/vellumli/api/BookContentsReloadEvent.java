package com.skd.vellumli.api;

import net.minecraft.resources.Identifier;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.RecordEvent;

public record BookContentsReloadEvent(Identifier book) implements RecordEvent {
	public static final EventBus<BookContentsReloadEvent> BUS = EventBus.create(BookContentsReloadEvent.class);

	public Identifier getBook() {
		return book;
	}
}
