package com.skd.vellumli.forge.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

import com.skd.vellumli.xplat.IClientXplatAbstractions;

public class ForgeClientXplatImpl implements IClientXplatAbstractions {
	@Override
	public void submitGuiElement(GuiGraphicsExtractor graphics, GuiElementRenderState renderState) {
		graphics.getRenderState().addGuiElement(renderState);
	}
}
