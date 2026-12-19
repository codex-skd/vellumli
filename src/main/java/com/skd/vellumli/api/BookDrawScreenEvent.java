package com.skd.vellumli.api;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import net.minecraftforge.eventbus.api.bus.EventBus;
import net.minecraftforge.eventbus.api.event.RecordEvent;

/**
 * This event is fired after any
 * book gui draws the content of a book with
 * the book gui scale still applied to the transformation state. This is useful if additional
 * custom components should be drawn independently of what page a book
 * is currently on.
 */
public record BookDrawScreenEvent(Identifier book, Screen screen, int mouseX, int mouseY, float partialTicks, GuiGraphicsExtractor graphics) implements RecordEvent {
	public static final EventBus<BookDrawScreenEvent> BUS = EventBus.create(BookDrawScreenEvent.class);

	public Identifier getBook() {
		return book;
	}

	public Screen getScreen() {
		return screen;
	}

	public int getMouseX() {
		return mouseX;
	}

	public int getMouseY() {
		return mouseY;
	}

	public float getPartialTicks() {
		return partialTicks;
	}

	public GuiGraphicsExtractor getGraphics() {
		return graphics;
	}
}
