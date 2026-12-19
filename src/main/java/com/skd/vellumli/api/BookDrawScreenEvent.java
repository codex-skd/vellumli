package com.skd.vellumli.api;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public class BookDrawScreenEvent {
	private final ResourceLocation book;
	private final Screen screen;
	private final int mouseX;
	private final int mouseY;
	private final float partialTicks;
	private final GuiGraphics graphics;

	public BookDrawScreenEvent(ResourceLocation book, Screen screen, int mouseX, int mouseY, float partialTicks, GuiGraphics graphics) {
		this.book = book;
		this.screen = screen;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		this.partialTicks = partialTicks;
		this.graphics = graphics;
	}

	public ResourceLocation getBook() {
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

	public GuiGraphics getGraphics() {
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
