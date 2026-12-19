package com.skd.vellumli.api;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public class BookDrawScreenEvent {
	private final Identifier book;
	private final Screen screen;
	private final int mouseX;
	private final int mouseY;
	private final float partialTicks;
	private final GuiGraphicsExtractor graphics;

	public BookDrawScreenEvent(Identifier book, Screen screen, int mouseX, int mouseY, float partialTicks, GuiGraphicsExtractor graphics) {
		this.book = book;
		this.screen = screen;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		this.partialTicks = partialTicks;
		this.graphics = graphics;
	}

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

	public static final Event<Listener> EVENT = EventFactory.createArrayBacked(Listener.class,
			listeners -> event -> {
				for (Listener listener : listeners) {
					listener.onDraw(event);
				}
			});

	@FunctionalInterface
	public interface Listener {
		void onDraw(BookDrawScreenEvent event);
	}
}
