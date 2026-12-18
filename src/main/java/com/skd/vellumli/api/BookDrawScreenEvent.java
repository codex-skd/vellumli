package com.skd.vellumli.api;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.Event;

public class BookDrawScreenEvent extends Event {
	public final ResourceLocation book;
	public final Screen gui;
	public final int mouseX, mouseY;
	public final float partialTicks;
	public final GuiGraphics graphics;

	public BookDrawScreenEvent(ResourceLocation book, Screen gui, int mouseX, int mouseY, float partialTicks, GuiGraphics graphics) {
		this.book = book;
		this.gui = gui;
		this.mouseX = mouseX;
		this.mouseY = mouseY;
		this.partialTicks = partialTicks;
		this.graphics = graphics;
	}
}
