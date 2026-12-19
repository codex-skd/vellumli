package com.skd.vellumli.fabric.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

import com.skd.vellumli.xplat.IClientXplatAbstractions;

public class FabricClientXplatImpl implements IClientXplatAbstractions {
	@Override
	public void submitGuiElement(GuiGraphicsExtractor graphics, GuiElementRenderState renderState) {
		((com.skd.vellumli.mixin.client.AccessorGuiGraphicsExtractor) graphics).vellumli$getGuiRenderState().addGuiElement(renderState);
	}
}
